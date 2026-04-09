package api;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class MuseumDatabaseInit {

    // SQLite connection string
    private static final String DB_URL = "jdbc:sqlite:museum.db";

    public static void main(String[] args) {
        initializeDatabase();
    }

    public static void initializeDatabase() {
        // Array containing all table creation SQL statements
        String[] tableCreationSQL = {
            // --- PATRONS & TICKETING ---
            "CREATE TABLE IF NOT EXISTS Patron (" +
                "patronID TEXT PRIMARY KEY," +
                "name TEXT NOT NULL," +
                "ageGroup TEXT," +
                "accessibilityNeeds TEXT" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS PricingPolicy (" +
                "policyID TEXT PRIMARY KEY," +
                "season TEXT," +
                "basePrice REAL," +
                "discountRate REAL," +
                "promoCode TEXT" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS Ticket (" +
                "ticketID TEXT PRIMARY KEY," +
                "patronID TEXT," +
                "policyID TEXT," +
                "ticketType TEXT," +
                "price REAL," +
                "issueDate TEXT," +
                "validDate TEXT," +
                "qrCode TEXT," +
                "status TEXT," +
                "FOREIGN KEY(patronID) REFERENCES Patron(patronID)," +
                "FOREIGN KEY(policyID) REFERENCES PricingPolicy(policyID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS Payment (" +
                "paymentID TEXT PRIMARY KEY," +
                "ticketID TEXT," +
                "amount REAL," +
                "paymentMethod TEXT," +
                "paymentDate TEXT," +
                "status TEXT," +
                "FOREIGN KEY(ticketID) REFERENCES Ticket(ticketID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS EntryGate (" +
                "gateID TEXT PRIMARY KEY," +
                "location TEXT," +
                "gateStatus TEXT" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS TicketHistory (" +
                "historyID TEXT PRIMARY KEY," +
                "ticketID TEXT," +
                "gateID TEXT," +
                "purchaseDate TEXT," +
                "reEntryCount INTEGER," +
                "lastValidationTime TEXT," +
                "FOREIGN KEY(ticketID) REFERENCES Ticket(ticketID)," +
                "FOREIGN KEY(gateID) REFERENCES EntryGate(gateID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS VisitSession (" +
                "sessionID TEXT PRIMARY KEY," +
                "patronID TEXT," +
                "entryTime TEXT," +
                "exitTime TEXT," +
                "currentSection TEXT," +
                "visitDuration INTEGER," +
                "evacuationStatus TEXT," +
                "FOREIGN KEY(patronID) REFERENCES Patron(patronID)" +
            ");",

            // --- PARKING MANAGEMENT ---
            "CREATE TABLE IF NOT EXISTS Vehicle (" +
                "vehicleID TEXT PRIMARY KEY," +
                "patronID TEXT," +
                "vehicleType TEXT," +
                "licenseNumber TEXT," +
                "FOREIGN KEY(patronID) REFERENCES Patron(patronID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS ParkingSlot (" +
                "slotID TEXT PRIMARY KEY," +
                "vehicleID TEXT," +
                "availabilityStatus TEXT," +
                "location TEXT," +
                "FOREIGN KEY(vehicleID) REFERENCES Vehicle(vehicleID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS ParkingTicket (" +
                "parkingTicketID TEXT PRIMARY KEY," +
                "entryTime TEXT," +
                "exitTime TEXT," +
                "overstayPenalty REAL" +
            ");",

            // --- ARTEFACTS & EXHIBITS ---
            "CREATE TABLE IF NOT EXISTS Exhibit (" +
                "exhibitID TEXT PRIMARY KEY," +
                "name TEXT," +
                "theme TEXT," +
                "timePeriod TEXT," +
                "culturalSignificance TEXT," +
                "riskLevel TEXT" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS Artefact (" +
                "artefactID TEXT PRIMARY KEY," +
                "exhibitID TEXT," +
                "name TEXT," +
                "description TEXT," +
                "origin TEXT," +
                "estimatedValue REAL," +
                "ownershipStatus TEXT," +
                "securityLevel TEXT," +
                "FOREIGN KEY(exhibitID) REFERENCES Exhibit(exhibitID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS ArtefactDocument (" +
                "documentID TEXT PRIMARY KEY," +
                "artefactID TEXT," +
                "imageURL TEXT," +
                "scan3DLink TEXT," +
                "legalDoc TEXT," +
                "insuranceDoc TEXT," +
                "FOREIGN KEY(artefactID) REFERENCES Artefact(artefactID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS ArtefactTracking (" +
                "trackingID TEXT PRIMARY KEY," +
                "artefactID TEXT," +
                "currentLocation TEXT," +
                "condition TEXT," +
                "lastUpdated TEXT," +
                "FOREIGN KEY(artefactID) REFERENCES Artefact(artefactID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS ConditionHistory (" +
                "recordID TEXT PRIMARY KEY," +
                "trackingID TEXT," +
                "conditionStatus TEXT," +
                "restorationNotes TEXT," +
                "date TEXT," +
                "FOREIGN KEY(trackingID) REFERENCES ArtefactTracking(trackingID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS MovementHistory (" +
                "movementID TEXT PRIMARY KEY," +
                "trackingID TEXT," +
                "fromLocation TEXT," +
                "toLocation TEXT," +
                "timestamp TEXT," +
                "FOREIGN KEY(trackingID) REFERENCES ArtefactTracking(trackingID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS EnvironmentData (" +
                "recordID TEXT PRIMARY KEY," +
                "trackingID TEXT," +
                "temperature REAL," +
                "humidity REAL," +
                "recordedTime TEXT," +
                "FOREIGN KEY(trackingID) REFERENCES ArtefactTracking(trackingID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS AuditLog (" +
                "auditID TEXT PRIMARY KEY," +
                "artefactID TEXT," +
                "action TEXT," +
                "timestamp TEXT," +
                "verifiedBy TEXT," +
                "FOREIGN KEY(artefactID) REFERENCES Artefact(artefactID)" +
            ");",

            // --- EVENTS MANAGEMENT ---
            "CREATE TABLE IF NOT EXISTS Venue (" +
                "venueID TEXT PRIMARY KEY," +
                "hallName TEXT," +
                "maxCapacity INTEGER" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS Event (" +
                "eventID TEXT PRIMARY KEY," +
                "venueID TEXT," +
                "eventName TEXT," +
                "eventDate TEXT," +
                "capacity INTEGER," +
                "description TEXT," +
                "FOREIGN KEY(venueID) REFERENCES Venue(venueID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS EventTicket (" +
                "eventTicketID TEXT PRIMARY KEY," +
                "eventID TEXT," +
                "price REAL," +
                "availabilityStatus TEXT," +
                "FOREIGN KEY(eventID) REFERENCES Event(eventID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS EventFeedback (" +
                "feedbackID TEXT PRIMARY KEY," +
                "eventID TEXT," +
                "rating INTEGER," +
                "comments TEXT," +
                "FOREIGN KEY(eventID) REFERENCES Event(eventID)" +
            ");",

            // --- STAFF, ADMIN & SECURITY ---
            "CREATE TABLE IF NOT EXISTS Role (" +
                "roleID TEXT PRIMARY KEY," +
                "roleName TEXT," +
                "permissions TEXT" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS Employee (" +
                "employeeID TEXT PRIMARY KEY," +
                "roleID TEXT," +
                "name TEXT," +
                "department TEXT," +
                "shiftTiming TEXT," +
                "FOREIGN KEY(roleID) REFERENCES Role(roleID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS LoginCredentials (" +
                "username TEXT PRIMARY KEY," +
                "employeeID TEXT," +
                "passwordHash TEXT," +
                "biometricID TEXT," +
                "rfidTag TEXT," +
                "FOREIGN KEY(employeeID) REFERENCES Employee(employeeID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS Attendance (" +
                "attendanceID TEXT PRIMARY KEY," +
                "employeeID TEXT," +
                "loginTime TEXT," +
                "logoutTime TEXT," +
                "FOREIGN KEY(employeeID) REFERENCES Employee(employeeID)" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS Camera (" +
                "cameraID TEXT PRIMARY KEY," +
                "location TEXT," +
                "status TEXT" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS CCTVHQ (" +
                "hqID TEXT PRIMARY KEY," +
                "operatorName TEXT" +
            ");",
            
            "CREATE TABLE IF NOT EXISTS Incident (" +
                "incidentID TEXT PRIMARY KEY," +
                "cameraID TEXT," +
                "employeeID TEXT," +
                "incidentType TEXT," +
                "timestamp TEXT," +
                "severity TEXT," +
                "description TEXT," +
                "FOREIGN KEY(cameraID) REFERENCES Camera(cameraID)," +
                "FOREIGN KEY(employeeID) REFERENCES Employee(employeeID)" +
            ");"
        };

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            
            // SQLite by default doesn't enforce foreign keys, this turns it on
            stmt.execute("PRAGMA foreign_keys = ON;");

            System.out.println("Connected to SQLite database successfully.");
            System.out.println("Creating tables...");

            for (String sql : tableCreationSQL) {
                stmt.execute(sql);
            }

            System.out.println("All tables created successfully!");

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}
