package patterns.structural;

import api.MuseumDataAPI;
import patterns.creational.TicketFactory;
import patterns.behavioral.PricingStrategy;
import patterns.behavioral.AuditCommand;

/**
 * STRUCTURAL PATTERN 1: FACADE
 *
 * Problem: A complete "visit workflow" — creating a patron, applying a pricing
 * policy, issuing a ticket, recording payment, and starting a session — requires
 * calling 5+ API methods in the right order. This complexity is repeated wherever
 * ticket purchase is needed.
 *
 * Solution: MuseumFacade provides simple, high-level methods like
 * processVisitorArrival() that internally orchestrate all the low-level calls.
 * Controllers interact with the Facade, not the raw MuseumDataAPI.
 *
 * MVC Role: The Facade sits between Controllers and the MuseumDataAPI Model layer,
 * simplifying controller code significantly.
 */
public class MuseumFacade {

    private final MuseumDataAPI api;
    private final AuditCommand.CommandHistory commandHistory;

    public MuseumFacade(MuseumDataAPI api) {
        this.api            = api;
        this.commandHistory = new AuditCommand.CommandHistory();
    }

    // ── High-Level Visitor Flow ──────────────────────────────────────────────

    /**
     * FACADE METHOD: Complete ticket purchase flow.
     * Internally: creates patron → creates pricing policy → issues ticket → records payment.
     *
     * @return ticketID or null if any step fails
     */
    public String processTicketPurchase(String patronName, String ageGroup,
                                        String accessibilityNeeds, String ticketType,
                                        String season, double basePrice, String validDate,
                                        String paymentMethod) {

        System.out.println("\n[Facade] ═══ Starting Ticket Purchase Flow ═══");

        // Step 1: Register patron
        String patronID = api.createPatron(patronName, ageGroup, accessibilityNeeds);
        if (patronID == null) {
            System.out.println("[Facade] Failed at patron creation. Aborting.");
            return null;
        }

        // Step 2: Apply seasonal pricing strategy
        PricingStrategy.IPricingStrategy strategy = PricingStrategy.forSeason(season);
        PricingStrategy.PricingContext pricingCtx = new PricingStrategy.PricingContext(strategy);
        double seasonalPrice = pricingCtx.getFinalPrice(basePrice);

        // Step 3: Create pricing policy in DB
        String policyID = api.createPricingPolicy(season, basePrice,
            season.equalsIgnoreCase("Winter") ? 0.15 : 0.0, "");
        if (policyID == null) {
            System.out.println("[Facade] Failed at pricing policy creation. Aborting.");
            return null;
        }

        // Step 4: Use Factory to issue correctly-typed ticket
        TicketFactory.TicketProduct ticketProduct = TicketFactory.createTicket(ticketType);
        double finalPrice = ticketProduct.calculatePrice(seasonalPrice);
        String ticketID   = ticketProduct.issue(api, patronID, policyID, seasonalPrice, validDate);
        if (ticketID == null) {
            System.out.println("[Facade] Failed at ticket issuance. Aborting.");
            return null;
        }

        // Step 5: Record payment
        api.recordPayment(ticketID, finalPrice, paymentMethod);

        System.out.println("[Facade] ✅ Ticket purchase complete. TicketID=" + ticketID
            + ", FinalPrice=₹" + finalPrice);
        return ticketID;
    }

    /**
     * FACADE METHOD: Complete artefact addition flow.
     * Internally: creates exhibit (if needed) → adds artefact → creates tracking record
     * → logs to audit trail using the Command pattern.
     *
     * @return artefactID or null if any step fails
     */
    public String addNewArtefact(String exhibitID, String artefactName, String description,
                                 String origin, double estimatedValue,
                                 String initialLocation, String condition,
                                 String addedBy) {

        System.out.println("\n[Facade] ═══ Starting Artefact Addition Flow ═══");

        // Step 1: Add artefact
        String artefactID = api.addArtefact(exhibitID, artefactName, description,
                                            origin, estimatedValue);
        if (artefactID == null) {
            System.out.println("[Facade] Failed at artefact creation. Aborting.");
            return null;
        }

        // Step 2: Create tracking record
        api.createArtefactTracking(artefactID, initialLocation, condition);

        // Step 3: Record initial condition
        api.recordConditionUpdate(artefactID, condition, "Initial intake condition");

        // Step 4: Use Command pattern to log the audit entry (undoable)
        AuditCommand.ICommand auditCmd = new AuditCommand.CreateAuditLogCommand(
            api, artefactID, "ARTEFACT ADDED to exhibit " + exhibitID, addedBy
        );
        commandHistory.executeCommand(auditCmd);

        System.out.println("[Facade] ✅ Artefact added. ArtefactID=" + artefactID);
        return artefactID;
    }

    /**
     * FACADE METHOD: Move artefact with full command-tracked audit trail.
     * Undo is available via undoLastArtefactOperation().
     */
    public void moveArtefact(String artefactID, String fromLocation, String toLocation) {
        System.out.println("\n[Facade] ═══ Moving Artefact ═══");
        AuditCommand.ICommand cmd = new AuditCommand.MoveArtefactCommand(
            api, artefactID, toLocation, fromLocation
        );
        commandHistory.executeCommand(cmd);
    }

    /**
     * FACADE METHOD: Register employee with role and credentials in one call.
     */
    public String registerEmployee(String roleName, String permissions,
                                   String name, String department, String shiftTiming,
                                   String username, String passwordHash) {

        System.out.println("\n[Facade] ═══ Registering Employee ═══");

        String roleID     = api.createRole(roleName, permissions);
        String employeeID = api.createEmployee(roleID, name, department, shiftTiming);
        api.createLoginCredentials(username, employeeID, passwordHash, "", "");

        System.out.println("[Facade] ✅ Employee registered. EmployeeID=" + employeeID);
        return employeeID;
    }

    /**
     * FACADE METHOD: Complete event creation flow.
     */
    public String createEventWithTickets(String hallName, int venueCapacity,
                                          String eventName, String eventDate,
                                          int ticketCount, double ticketPrice,
                                          String description) {

        System.out.println("\n[Facade] ═══ Creating Event ═══");

        String venueID = api.createVenue(hallName, venueCapacity);
        String eventID = api.createEvent(venueID, eventName, eventDate,
                                         ticketCount, description);

        for (int i = 0; i < ticketCount; i++) {
            api.createEventTicket(eventID, ticketPrice);
        }

        System.out.println("[Facade] ✅ Event created with " + ticketCount + " tickets. EventID=" + eventID);
        return eventID;
    }

    /** Undo the last artefact command (move, condition update, etc.). */
    public void undoLastArtefactOperation() {
        commandHistory.undoLast();
    }

    /** Show full audit command history. */
    public void showCommandHistory() {
        commandHistory.printHistory();
    }
}
