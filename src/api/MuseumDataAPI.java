package api;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class MuseumDataAPI {

    private static final String DB_URL = "jdbc:sqlite:museum.db";

    // Helper method to establish a fresh connection
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // ==========================================
    // MODULE 1: PATRON & TICKETING APIs
    // ==========================================

    /**
     * Registers a new Patron in the system.
     * Corresponds to API: POST /api/patrons
     */
    public String createPatron(String name, String ageGroup, String accessibilityNeeds) {
        String patronID = "PAT-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO Patron (patronID, name, ageGroup, accessibilityNeeds) VALUES (?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, patronID);
            pstmt.setString(2, name);
            pstmt.setString(3, ageGroup);
            pstmt.setString(4, accessibilityNeeds);
            pstmt.executeUpdate();
            
            System.out.println("Patron created successfully: " + patronID);
            return patronID;
        } catch (SQLException e) {
            System.out.println("Error creating patron: " + e.getMessage());
            return null;
        }
    }

    /**
     * Issues a new ticket for a patron.
     * Corresponds to API: POST /api/tickets/purchase
     */
    public String issueTicket(String patronID, String policyID, String ticketType, double price, String validDate) {
        String ticketID = "TKT-" + UUID.randomUUID().toString().substring(0, 8);
        String issueDate = java.time.LocalDate.now().toString();
        // Generating a dummy QR code string for the example
        String qrCode = "QR-" + ticketID; 
        
        String sql = "INSERT INTO Ticket (ticketID, patronID, policyID, ticketType, price, issueDate, validDate, qrCode, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Active')";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, ticketID);
            pstmt.setString(2, patronID);
            pstmt.setString(3, policyID);
            pstmt.setString(4, ticketType);
            pstmt.setDouble(5, price);
            pstmt.setString(6, issueDate);
            pstmt.setString(7, validDate);
            pstmt.setString(8, qrCode);
            pstmt.executeUpdate();
            
            System.out.println("Ticket issued successfully: " + ticketID);
            return ticketID;
        } catch (SQLException e) {
            System.out.println("Error issuing ticket: " + e.getMessage());
            return null;
        }
    }

    /**
     * Retrieves ticket details by ID.
     * Corresponds to API: GET /api/tickets/{ticketID}
     */
    public void getTicketDetails(String ticketID) {
        String sql = "SELECT t.ticketID, t.status, t.price, p.name AS patronName " +
                     "FROM Ticket t JOIN Patron p ON t.patronID = p.patronID " +
                     "WHERE t.ticketID = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, ticketID);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                System.out.println("--- Ticket Details ---");
                System.out.println("Ticket ID: " + rs.getString("ticketID"));
                System.out.println("Patron: " + rs.getString("patronName"));
                System.out.println("Price: $" + rs.getDouble("price"));
                System.out.println("Status: " + rs.getString("status"));
            } else {
                System.out.println("Ticket not found.");
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving ticket: " + e.getMessage());
        }
    }

    // ==========================================
    // MODULE 2: ARTEFACT & EXHIBIT APIs
    // ==========================================

    /**
     * Adds a new artefact to the database.
     * Corresponds to API: POST /api/artefacts
     */
    public String addArtefact(String exhibitID, String name, String description, String origin, double estimatedValue) {
        String artefactID = "ART-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO Artefact (artefactID, exhibitID, name, description, origin, estimatedValue, ownershipStatus, securityLevel) " +
                     "VALUES (?, ?, ?, ?, ?, ?, 'Owned', 'High')";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, artefactID);
            pstmt.setString(2, exhibitID);
            pstmt.setString(3, name);
            pstmt.setString(4, description);
            pstmt.setString(5, origin);
            pstmt.setDouble(6, estimatedValue);
            pstmt.executeUpdate();
            
            System.out.println("Artefact added successfully: " + artefactID);
            return artefactID;
        } catch (SQLException e) {
            System.out.println("Error adding artefact: " + e.getMessage());
            return null;
        }
    }

    /**
     * Updates the location of an artefact and logs the movement.
     * Corresponds to API: PATCH /api/artefacts/{artefactID}/location
     */
    public void updateArtefactLocation(String artefactID, String newLocation) {
        // This requires two queries: Update the tracking table, and insert a log into MovementHistory
        String updateLocationSQL = "UPDATE ArtefactTracking SET currentLocation = ?, lastUpdated = ? WHERE artefactID = ?";
        String getFromLocationSQL = "SELECT currentLocation FROM ArtefactTracking WHERE artefactID = ?";
        String logMovementSQL = "INSERT INTO MovementHistory (movementID, trackingID, fromLocation, toLocation, timestamp) VALUES (?, (SELECT trackingID FROM ArtefactTracking WHERE artefactID = ?), ?, ?, ?)";
        
        String timestamp = java.time.LocalDateTime.now().toString();
        String movementID = "MOV-" + UUID.randomUUID().toString().substring(0, 8);

        try (Connection conn = connect()) {
            // Turn off auto-commit to handle both queries as a single transaction
            conn.setAutoCommit(false); 

            try (PreparedStatement updateStmt = conn.prepareStatement(updateLocationSQL);
                 PreparedStatement logStmt = conn.prepareStatement(logMovementSQL);
                 PreparedStatement fromLocationStmt = conn.prepareStatement(getFromLocationSQL)) {

                String fromLocation = "Unknown";
                fromLocationStmt.setString(1, artefactID);
                ResultSet fromRs = fromLocationStmt.executeQuery();
                if (fromRs.next() && fromRs.getString("currentLocation") != null) {
                    fromLocation = fromRs.getString("currentLocation");
                }
                
                // 1. Update Current Location
                updateStmt.setString(1, newLocation);
                updateStmt.setString(2, timestamp);
                updateStmt.setString(3, artefactID);
                updateStmt.executeUpdate();

                // 2. Log Movement
                logStmt.setString(1, movementID);
                logStmt.setString(2, artefactID);
                logStmt.setString(3, fromLocation);
                logStmt.setString(4, newLocation);
                logStmt.setString(5, timestamp);
                logStmt.executeUpdate();

                // Commit the transaction
                conn.commit(); 
                System.out.println("Artefact location updated and logged successfully.");
                
            } catch (SQLException e) {
                conn.rollback(); // If anything fails, undo changes
                System.out.println("Transaction failed, rolled back. Error: " + e.getMessage());
            } finally {
                conn.setAutoCommit(true); // Restore default behavior
            }
        } catch (SQLException e) {
            System.out.println("Database connection error: " + e.getMessage());
        }
    }

    /**
     * Creates a pricing policy.
     * Corresponds to API: POST /api/pricing-policies
     */
    public String createPricingPolicy(String season, double basePrice, double discountRate, String promoCode) {
        String policyID = "POL-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO PricingPolicy (policyID, season, basePrice, discountRate, promoCode) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, policyID);
            pstmt.setString(2, season);
            pstmt.setDouble(3, basePrice);
            pstmt.setDouble(4, discountRate);
            pstmt.setString(5, promoCode);
            pstmt.executeUpdate();

            System.out.println("Pricing policy created: " + policyID);
            return policyID;
        } catch (SQLException e) {
            System.out.println("Error creating pricing policy: " + e.getMessage());
            return null;
        }
    }

    /**
     * Records payment for a ticket.
     * Corresponds to API: POST /api/payments
     */
    public String recordPayment(String ticketID, double amount, String paymentMethod) {
        String paymentID = "PAY-" + UUID.randomUUID().toString().substring(0, 8);
        String paymentDate = java.time.LocalDateTime.now().toString();
        String sql = "INSERT INTO Payment (paymentID, ticketID, amount, paymentMethod, paymentDate, status) VALUES (?, ?, ?, ?, ?, 'Completed')";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, paymentID);
            pstmt.setString(2, ticketID);
            pstmt.setDouble(3, amount);
            pstmt.setString(4, paymentMethod);
            pstmt.setString(5, paymentDate);
            pstmt.executeUpdate();

            System.out.println("Payment recorded: " + paymentID);
            return paymentID;
        } catch (SQLException e) {
            System.out.println("Error recording payment: " + e.getMessage());
            return null;
        }
    }

    /**
     * Validates a ticket at an entry gate and stores visit history.
     * Corresponds to API: POST /api/tickets/{ticketID}/validate
     */
    public boolean validateTicketAtGate(String ticketID, String gateID) {
        String historyID = "HIS-" + UUID.randomUUID().toString().substring(0, 8);
        String now = java.time.LocalDateTime.now().toString();
        String updateTicketSql = "UPDATE Ticket SET status = 'Used' WHERE ticketID = ? AND status = 'Active'";
        String insertHistorySql = "INSERT INTO TicketHistory (historyID, ticketID, gateID, purchaseDate, reEntryCount, lastValidationTime) VALUES (?, ?, ?, ?, 0, ?)";

        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement updateStmt = conn.prepareStatement(updateTicketSql);
                 PreparedStatement historyStmt = conn.prepareStatement(insertHistorySql)) {

                updateStmt.setString(1, ticketID);
                int updatedRows = updateStmt.executeUpdate();
                if (updatedRows == 0) {
                    conn.rollback();
                    System.out.println("Ticket validation failed. Ticket not active or not found.");
                    return false;
                }

                historyStmt.setString(1, historyID);
                historyStmt.setString(2, ticketID);
                historyStmt.setString(3, gateID);
                historyStmt.setString(4, now);
                historyStmt.setString(5, now);
                historyStmt.executeUpdate();

                conn.commit();
                System.out.println("Ticket validated successfully at gate " + gateID);
                return true;
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Validation transaction failed: " + e.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Error validating ticket: " + e.getMessage());
            return false;
        }
    }

    /**
     * Starts a visit session for a patron.
     * Corresponds to API: POST /api/visit-sessions/start
     */
    public String startVisitSession(String patronID, String currentSection) {
        String sessionID = "SES-" + UUID.randomUUID().toString().substring(0, 8);
        String entryTime = java.time.LocalDateTime.now().toString();
        String sql = "INSERT INTO VisitSession (sessionID, patronID, entryTime, currentSection, visitDuration, evacuationStatus) VALUES (?, ?, ?, ?, 0, 'Safe')";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, sessionID);
            pstmt.setString(2, patronID);
            pstmt.setString(3, entryTime);
            pstmt.setString(4, currentSection);
            pstmt.executeUpdate();

            System.out.println("Visit session started: " + sessionID);
            return sessionID;
        } catch (SQLException e) {
            System.out.println("Error starting visit session: " + e.getMessage());
            return null;
        }
    }

    /**
     * Ends a visit session and updates duration in minutes.
     * Corresponds to API: PATCH /api/visit-sessions/{sessionID}/end
     */
    public void endVisitSession(String sessionID) {
        String getEntrySql = "SELECT entryTime FROM VisitSession WHERE sessionID = ?";
        String updateSql = "UPDATE VisitSession SET exitTime = ?, visitDuration = ? WHERE sessionID = ?";
        String exitTime = java.time.LocalDateTime.now().toString();

        try (Connection conn = connect();
             PreparedStatement getStmt = conn.prepareStatement(getEntrySql);
             PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {

            getStmt.setString(1, sessionID);
            ResultSet rs = getStmt.executeQuery();
            if (!rs.next()) {
                System.out.println("Session not found.");
                return;
            }

            java.time.LocalDateTime entry = java.time.LocalDateTime.parse(rs.getString("entryTime"));
            java.time.LocalDateTime exit = java.time.LocalDateTime.parse(exitTime);
            long minutes = java.time.Duration.between(entry, exit).toMinutes();

            updateStmt.setString(1, exitTime);
            updateStmt.setLong(2, Math.max(minutes, 0));
            updateStmt.setString(3, sessionID);
            updateStmt.executeUpdate();

            System.out.println("Visit session ended: " + sessionID);
        } catch (SQLException e) {
            System.out.println("Error ending visit session: " + e.getMessage());
        }
    }

    // ==========================================
    // MODULE 3: PARKING APIs
    // ==========================================

    /**
     * Registers a vehicle for a patron.
     * Corresponds to API: POST /api/vehicles
     */
    public String registerVehicle(String patronID, String vehicleType, String licenseNumber) {
        String vehicleID = "VEH-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO Vehicle (vehicleID, patronID, vehicleType, licenseNumber) VALUES (?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, vehicleID);
            pstmt.setString(2, patronID);
            pstmt.setString(3, vehicleType);
            pstmt.setString(4, licenseNumber);
            pstmt.executeUpdate();

            System.out.println("Vehicle registered: " + vehicleID);
            return vehicleID;
        } catch (SQLException e) {
            System.out.println("Error registering vehicle: " + e.getMessage());
            return null;
        }
    }

    /**
     * Assigns a parking slot to a vehicle.
     * Corresponds to API: PATCH /api/parking-slots/{slotID}/assign
     */
    public void assignParkingSlot(String slotID, String vehicleID) {
        String sql = "UPDATE ParkingSlot SET vehicleID = ?, availabilityStatus = 'Occupied' WHERE slotID = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, vehicleID);
            pstmt.setString(2, slotID);
            int updated = pstmt.executeUpdate();
            if (updated > 0) {
                System.out.println("Parking slot assigned successfully.");
            } else {
                System.out.println("Parking slot not found.");
            }
        } catch (SQLException e) {
            System.out.println("Error assigning parking slot: " + e.getMessage());
        }
    }

    /**
     * Creates a parking ticket at entry.
     * Corresponds to API: POST /api/parking-tickets/start
     */
    public String createParkingTicket() {
        String parkingTicketID = "PKT-" + UUID.randomUUID().toString().substring(0, 8);
        String entryTime = java.time.LocalDateTime.now().toString();
        String sql = "INSERT INTO ParkingTicket (parkingTicketID, entryTime, overstayPenalty) VALUES (?, ?, 0)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, parkingTicketID);
            pstmt.setString(2, entryTime);
            pstmt.executeUpdate();

            System.out.println("Parking ticket created: " + parkingTicketID);
            return parkingTicketID;
        } catch (SQLException e) {
            System.out.println("Error creating parking ticket: " + e.getMessage());
            return null;
        }
    }

    /**
     * Closes a parking ticket and computes overstay penalty.
     * Corresponds to API: PATCH /api/parking-tickets/{parkingTicketID}/close
     */
    public void closeParkingTicket(String parkingTicketID, int freeMinutes, double penaltyPerExtraHour) {
        String getSql = "SELECT entryTime FROM ParkingTicket WHERE parkingTicketID = ?";
        String updateSql = "UPDATE ParkingTicket SET exitTime = ?, overstayPenalty = ? WHERE parkingTicketID = ?";

        try (Connection conn = connect();
             PreparedStatement getStmt = conn.prepareStatement(getSql);
             PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {

            getStmt.setString(1, parkingTicketID);
            ResultSet rs = getStmt.executeQuery();
            if (!rs.next()) {
                System.out.println("Parking ticket not found.");
                return;
            }

            java.time.LocalDateTime entry = java.time.LocalDateTime.parse(rs.getString("entryTime"));
            java.time.LocalDateTime exit = java.time.LocalDateTime.now();
            long totalMinutes = java.time.Duration.between(entry, exit).toMinutes();
            long extraMinutes = Math.max(totalMinutes - freeMinutes, 0);
            double penalty = (extraMinutes / 60.0) * penaltyPerExtraHour;

            updateStmt.setString(1, exit.toString());
            updateStmt.setDouble(2, penalty);
            updateStmt.setString(3, parkingTicketID);
            updateStmt.executeUpdate();

            System.out.println("Parking ticket closed. Penalty: $" + penalty);
        } catch (SQLException e) {
            System.out.println("Error closing parking ticket: " + e.getMessage());
        }
    }

    // ==========================================
    // MODULE 4: EXHIBIT APIs (additional)
    // ==========================================

    /**
     * Creates a new exhibit.
     * Corresponds to API: POST /api/exhibits
     */
    public String createExhibit(String name, String theme, String timePeriod, String culturalSignificance, String riskLevel) {
        String exhibitID = "EXH-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO Exhibit (exhibitID, name, theme, timePeriod, culturalSignificance, riskLevel) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, exhibitID);
            pstmt.setString(2, name);
            pstmt.setString(3, theme);
            pstmt.setString(4, timePeriod);
            pstmt.setString(5, culturalSignificance);
            pstmt.setString(6, riskLevel);
            pstmt.executeUpdate();

            System.out.println("Exhibit created: " + exhibitID);
            return exhibitID;
        } catch (SQLException e) {
            System.out.println("Error creating exhibit: " + e.getMessage());
            return null;
        }
    }

    /**
     * Adds a document record for an artefact.
     * Corresponds to API: POST /api/artefacts/{artefactID}/documents
     */
    public String addArtefactDocument(String artefactID, String imageURL, String scan3DLink, String legalDoc, String insuranceDoc) {
        String documentID = "DOC-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO ArtefactDocument (documentID, artefactID, imageURL, scan3DLink, legalDoc, insuranceDoc) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, documentID);
            pstmt.setString(2, artefactID);
            pstmt.setString(3, imageURL);
            pstmt.setString(4, scan3DLink);
            pstmt.setString(5, legalDoc);
            pstmt.setString(6, insuranceDoc);
            pstmt.executeUpdate();

            System.out.println("Artefact document added: " + documentID);
            return documentID;
        } catch (SQLException e) {
            System.out.println("Error adding artefact document: " + e.getMessage());
            return null;
        }
    }

    /**
     * Initializes tracking details for an artefact.
     * Corresponds to API: POST /api/artefacts/{artefactID}/tracking
     */
    public String createArtefactTracking(String artefactID, String currentLocation, String condition) {
        String trackingID = "TRK-" + UUID.randomUUID().toString().substring(0, 8);
        String now = java.time.LocalDateTime.now().toString();
        String sql = "INSERT INTO ArtefactTracking (trackingID, artefactID, currentLocation, condition, lastUpdated) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, trackingID);
            pstmt.setString(2, artefactID);
            pstmt.setString(3, currentLocation);
            pstmt.setString(4, condition);
            pstmt.setString(5, now);
            pstmt.executeUpdate();

            System.out.println("Tracking initialized: " + trackingID);
            return trackingID;
        } catch (SQLException e) {
            System.out.println("Error initializing tracking: " + e.getMessage());
            return null;
        }
    }

    /**
     * Records condition update in history and tracking.
     * Corresponds to API: POST /api/artefacts/{artefactID}/condition
     */
    public void recordConditionUpdate(String artefactID, String conditionStatus, String restorationNotes) {
        String getTrackingSql = "SELECT trackingID FROM ArtefactTracking WHERE artefactID = ?";
        String updateTrackingSql = "UPDATE ArtefactTracking SET condition = ?, lastUpdated = ? WHERE artefactID = ?";
        String insertHistorySql = "INSERT INTO ConditionHistory (recordID, trackingID, conditionStatus, restorationNotes, date) VALUES (?, ?, ?, ?, ?)";

        String now = java.time.LocalDateTime.now().toString();
        String recordID = "COND-" + UUID.randomUUID().toString().substring(0, 8);

        try (Connection conn = connect()) {
            conn.setAutoCommit(false);

            try (PreparedStatement getStmt = conn.prepareStatement(getTrackingSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateTrackingSql);
                 PreparedStatement insertStmt = conn.prepareStatement(insertHistorySql)) {

                getStmt.setString(1, artefactID);
                ResultSet rs = getStmt.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    System.out.println("No tracking record found for artefact.");
                    return;
                }

                String trackingID = rs.getString("trackingID");

                updateStmt.setString(1, conditionStatus);
                updateStmt.setString(2, now);
                updateStmt.setString(3, artefactID);
                updateStmt.executeUpdate();

                insertStmt.setString(1, recordID);
                insertStmt.setString(2, trackingID);
                insertStmt.setString(3, conditionStatus);
                insertStmt.setString(4, restorationNotes);
                insertStmt.setString(5, now);
                insertStmt.executeUpdate();

                conn.commit();
                System.out.println("Condition update recorded.");
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Condition update transaction failed: " + e.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Error recording condition update: " + e.getMessage());
        }
    }

    /**
     * Records environmental data for an artefact.
     * Corresponds to API: POST /api/artefacts/{artefactID}/environment
     */
    public String recordEnvironmentData(String artefactID, double temperature, double humidity) {
        String recordID = "ENV-" + UUID.randomUUID().toString().substring(0, 8);
        String now = java.time.LocalDateTime.now().toString();
        String sql = "INSERT INTO EnvironmentData (recordID, trackingID, temperature, humidity, recordedTime) VALUES (?, (SELECT trackingID FROM ArtefactTracking WHERE artefactID = ?), ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, recordID);
            pstmt.setString(2, artefactID);
            pstmt.setDouble(3, temperature);
            pstmt.setDouble(4, humidity);
            pstmt.setString(5, now);
            pstmt.executeUpdate();

            System.out.println("Environment data recorded: " + recordID);
            return recordID;
        } catch (SQLException e) {
            System.out.println("Error recording environment data: " + e.getMessage());
            return null;
        }
    }

    /**
     * Appends an artefact audit record.
     * Corresponds to API: POST /api/artefacts/{artefactID}/audit
     */
    public String createAuditLog(String artefactID, String action, String verifiedBy) {
        String auditID = "AUD-" + UUID.randomUUID().toString().substring(0, 8);
        String now = java.time.LocalDateTime.now().toString();
        String sql = "INSERT INTO AuditLog (auditID, artefactID, action, timestamp, verifiedBy) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, auditID);
            pstmt.setString(2, artefactID);
            pstmt.setString(3, action);
            pstmt.setString(4, now);
            pstmt.setString(5, verifiedBy);
            pstmt.executeUpdate();

            System.out.println("Audit logged: " + auditID);
            return auditID;
        } catch (SQLException e) {
            System.out.println("Error creating audit log: " + e.getMessage());
            return null;
        }
    }

    // ==========================================
    // MODULE 5: EVENTS APIs
    // ==========================================

    /**
     * Creates a venue.
     * Corresponds to API: POST /api/venues
     */
    public String createVenue(String hallName, int maxCapacity) {
        String venueID = "VEN-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO Venue (venueID, hallName, maxCapacity) VALUES (?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, venueID);
            pstmt.setString(2, hallName);
            pstmt.setInt(3, maxCapacity);
            pstmt.executeUpdate();

            System.out.println("Venue created: " + venueID);
            return venueID;
        } catch (SQLException e) {
            System.out.println("Error creating venue: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates an event.
     * Corresponds to API: POST /api/events
     */
    public String createEvent(String venueID, String eventName, String eventDate, int capacity, String description) {
        String eventID = "EVT-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO Event (eventID, venueID, eventName, eventDate, capacity, description) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, eventID);
            pstmt.setString(2, venueID);
            pstmt.setString(3, eventName);
            pstmt.setString(4, eventDate);
            pstmt.setInt(5, capacity);
            pstmt.setString(6, description);
            pstmt.executeUpdate();

            System.out.println("Event created: " + eventID);
            return eventID;
        } catch (SQLException e) {
            System.out.println("Error creating event: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates an event ticket.
     * Corresponds to API: POST /api/events/{eventID}/tickets
     */
    public String createEventTicket(String eventID, double price) {
        String eventTicketID = "ETK-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO EventTicket (eventTicketID, eventID, price, availabilityStatus) VALUES (?, ?, ?, 'Available')";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, eventTicketID);
            pstmt.setString(2, eventID);
            pstmt.setDouble(3, price);
            pstmt.executeUpdate();

            System.out.println("Event ticket created: " + eventTicketID);
            return eventTicketID;
        } catch (SQLException e) {
            System.out.println("Error creating event ticket: " + e.getMessage());
            return null;
        }
    }

    /**
     * Stores feedback for an event.
     * Corresponds to API: POST /api/events/{eventID}/feedback
     */
    public String submitEventFeedback(String eventID, int rating, String comments) {
        String feedbackID = "FDB-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO EventFeedback (feedbackID, eventID, rating, comments) VALUES (?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, feedbackID);
            pstmt.setString(2, eventID);
            pstmt.setInt(3, rating);
            pstmt.setString(4, comments);
            pstmt.executeUpdate();

            System.out.println("Event feedback submitted: " + feedbackID);
            return feedbackID;
        } catch (SQLException e) {
            System.out.println("Error submitting feedback: " + e.getMessage());
            return null;
        }
    }

    // ==========================================
    // MODULE 6: STAFF & SECURITY APIs
    // ==========================================

    /**
     * Creates a role.
     * Corresponds to API: POST /api/roles
     */
    public String createRole(String roleName, String permissions) {
        String roleID = "ROL-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO Role (roleID, roleName, permissions) VALUES (?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roleID);
            pstmt.setString(2, roleName);
            pstmt.setString(3, permissions);
            pstmt.executeUpdate();

            System.out.println("Role created: " + roleID);
            return roleID;
        } catch (SQLException e) {
            System.out.println("Error creating role: " + e.getMessage());
            return null;
        }
    }

    /**
     * Adds an employee.
     * Corresponds to API: POST /api/employees
     */
    public String createEmployee(String roleID, String name, String department, String shiftTiming) {
        String employeeID = "EMP-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO Employee (employeeID, roleID, name, department, shiftTiming) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, employeeID);
            pstmt.setString(2, roleID);
            pstmt.setString(3, name);
            pstmt.setString(4, department);
            pstmt.setString(5, shiftTiming);
            pstmt.executeUpdate();

            System.out.println("Employee created: " + employeeID);
            return employeeID;
        } catch (SQLException e) {
            System.out.println("Error creating employee: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates login credentials for an employee.
     * Corresponds to API: POST /api/security/credentials
     */
    public void createLoginCredentials(String username, String employeeID, String passwordHash, String biometricID, String rfidTag) {
        String sql = "INSERT INTO LoginCredentials (username, employeeID, passwordHash, biometricID, rfidTag) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, employeeID);
            pstmt.setString(3, passwordHash);
            pstmt.setString(4, biometricID);
            pstmt.setString(5, rfidTag);
            pstmt.executeUpdate();
            System.out.println("Login credentials created for user " + username);
        } catch (SQLException e) {
            System.out.println("Error creating login credentials: " + e.getMessage());
        }
    }

    /**
     * Marks attendance login time.
     * Corresponds to API: POST /api/attendance/login
     */
    public String markAttendanceLogin(String employeeID) {
        String attendanceID = "ATD-" + UUID.randomUUID().toString().substring(0, 8);
        String loginTime = java.time.LocalDateTime.now().toString();
        String sql = "INSERT INTO Attendance (attendanceID, employeeID, loginTime) VALUES (?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, attendanceID);
            pstmt.setString(2, employeeID);
            pstmt.setString(3, loginTime);
            pstmt.executeUpdate();

            System.out.println("Attendance login marked: " + attendanceID);
            return attendanceID;
        } catch (SQLException e) {
            System.out.println("Error marking login attendance: " + e.getMessage());
            return null;
        }
    }

    /**
     * Marks attendance logout time.
     * Corresponds to API: PATCH /api/attendance/{attendanceID}/logout
     */
    public void markAttendanceLogout(String attendanceID) {
        String logoutTime = java.time.LocalDateTime.now().toString();
        String sql = "UPDATE Attendance SET logoutTime = ? WHERE attendanceID = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, logoutTime);
            pstmt.setString(2, attendanceID);
            int updated = pstmt.executeUpdate();

            if (updated > 0) {
                System.out.println("Attendance logout marked.");
            } else {
                System.out.println("Attendance record not found.");
            }
        } catch (SQLException e) {
            System.out.println("Error marking logout attendance: " + e.getMessage());
        }
    }

    /**
     * Adds a camera to the security network.
     * Corresponds to API: POST /api/cameras
     */
    public String createCamera(String location, String status) {
        String cameraID = "CAM-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO Camera (cameraID, location, status) VALUES (?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cameraID);
            pstmt.setString(2, location);
            pstmt.setString(3, status);
            pstmt.executeUpdate();

            System.out.println("Camera created: " + cameraID);
            return cameraID;
        } catch (SQLException e) {
            System.out.println("Error creating camera: " + e.getMessage());
            return null;
        }
    }

    /**
     * Records a security incident.
     * Corresponds to API: POST /api/incidents
     */
    public String createIncident(String cameraID, String employeeID, String incidentType, String severity, String description) {
        String incidentID = "INC-" + UUID.randomUUID().toString().substring(0, 8);
        String now = java.time.LocalDateTime.now().toString();
        String sql = "INSERT INTO Incident (incidentID, cameraID, employeeID, incidentType, timestamp, severity, description) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, incidentID);
            pstmt.setString(2, cameraID);
            pstmt.setString(3, employeeID);
            pstmt.setString(4, incidentType);
            pstmt.setString(5, now);
            pstmt.setString(6, severity);
            pstmt.setString(7, description);
            pstmt.executeUpdate();

            System.out.println("Incident recorded: " + incidentID);
            return incidentID;
        } catch (SQLException e) {
            System.out.println("Error creating incident: " + e.getMessage());
            return null;
        }
    }
}