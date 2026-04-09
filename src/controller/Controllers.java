package controller;

// Add these:
import model.Artefact;
import model.Patron;
import model.Ticket;
import model.Event;
import model.Employee;
import model.Incident;
import api.MuseumDataAPI;
import patterns.structural.MuseumFacade;
import patterns.structural.TicketDecorator;
import patterns.structural.PaymentGatewayAdapter;
import patterns.behavioral.TicketValidationChain;
import patterns.behavioral.IncidentObserver;
import patterns.behavioral.AuditCommand;
import view.ConsoleViews;

/**
 * CONTROLLER LAYER
 *
 * Controllers sit between the View and the Model (API + patterns).
 * They receive user requests, invoke the correct patterns/API calls,
 * and pass results to Views for display.
 *
 * Each controller owns one major use case (one per team member as required).
 */
public class Controllers {

    // ═══════════════════════════════════════════════════════════════════════
    // TICKET CONTROLLER
    // Use Case Owner: Team Member 1
    // Patterns used: Factory Method, Strategy, Decorator, Chain of Responsibility, Adapter
    // ═══════════════════════════════════════════════════════════════════════

    public static class TicketController {
        private final MuseumFacade facade;
        private final MuseumDataAPI api;
        private final ConsoleViews.TicketView view;
        private PaymentGatewayAdapter.PaymentProcessor paymentProcessor;

        public TicketController(MuseumDataAPI api, MuseumFacade facade) {
            this.api    = api;
            this.facade = facade;
            this.view   = new ConsoleViews.TicketView();
            // Default: use internal payment adapter
            this.paymentProcessor = new PaymentGatewayAdapter.PaymentProcessor(
                new PaymentGatewayAdapter.InternalPaymentAdapter(api)
            );
        }

        /** Switch payment gateway (Adapter pattern) */
        public void setPaymentGateway(PaymentGatewayAdapter.IPaymentGateway gateway) {
            paymentProcessor.setGateway(gateway);
        }

        /**
         * MAIN USE CASE: Purchase a ticket with add-ons.
         * Uses: Factory (ticket type) + Strategy (pricing) + Decorator (add-ons)
         *       + Adapter (payment) + Facade (orchestration)
         */
        public void purchaseTicket(String patronName, String ageGroup,
                                   String accessibilityNeeds, String ticketType,
                                   String season, double basePrice, String validDate,
                                   String paymentMethod, String... addOns) {

            System.out.println("\n[TicketController] Processing purchase for: " + patronName);

            // Build decorated ticket to compute correct final price (Decorator pattern)
            TicketDecorator.TicketComponent decoratedTicket =
                TicketDecorator.buildDecoratedTicket(ticketType, basePrice, addOns);

            double finalPrice = decoratedTicket.getPrice();
            view.showAddOns(decoratedTicket.getDescription(), finalPrice);

            // Process payment via Adapter
            boolean paid = paymentProcessor.charge("TEMP-" + System.currentTimeMillis(),
                                                    finalPrice, "INR");
            if (!paid) {
                view.showError("Payment failed. Ticket not issued.");
                return;
            }

            // Use Facade to complete the full flow (Factory + Strategy inside)
            String ticketID = facade.processTicketPurchase(
                patronName, ageGroup, accessibilityNeeds,
                ticketType, season, finalPrice, validDate, paymentMethod
            );

            if (ticketID != null) {
                view.showTicketIssued(ticketID, patronName, ticketType, finalPrice, validDate);
            } else {
                view.showError("Ticket issuance failed after payment.");
            }
        }

        /**
         * USE CASE: Validate a ticket at the entry gate.
         * Uses: Chain of Responsibility pattern.
         */
        public void validateTicketEntry(String ticketID, String gateID,
                                        String ticketStatus, String validDate,
                                        int currentCount, int maxCapacity) {

            System.out.println("\n[TicketController] Validating ticket: " + ticketID);

            // Build validation chain: Status → Date → Capacity
            TicketValidationChain.ValidationHandler chain = TicketValidationChain.buildChain();
            TicketValidationChain.ValidationRequest  request = new TicketValidationChain.ValidationRequest(
                ticketID, ticketStatus, validDate, currentCount, maxCapacity
            );

            TicketValidationChain.ValidationResult result = chain.handle(request);
            view.showValidationResult(result.approved, result.message);

            // If approved, update DB record
            if (result.approved) {
                api.validateTicketAtGate(ticketID, gateID);
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ARTEFACT CONTROLLER
    // Use Case Owner: Team Member 2
    // Patterns used: Builder, Command, Facade
    // ═══════════════════════════════════════════════════════════════════════

    public static class ArtefactController {
        private final MuseumFacade facade;
        private final MuseumDataAPI api;
        private final ConsoleViews.ArtefactView view;

        public ArtefactController(MuseumDataAPI api, MuseumFacade facade) {
            this.api    = api;
            this.facade = facade;
            this.view   = new ConsoleViews.ArtefactView();
        }

        /**
         * USE CASE: Add a new artefact using the Builder pattern.
         * Builder constructs the artefact object; Facade persists it with full tracking.
         */
        public void addArtefact(String exhibitID, String name, String description,
                                String origin, double value, String securityLevel,
                                String ownershipStatus, String initialLocation,
                                String condition, String addedBy) {

            System.out.println("\n[ArtefactController] Adding artefact: " + name);

            // Builder pattern: construct the artefact model with optional fields
            // (the Builder validates required fields before build())
            Artefact artefact = new Artefact.Builder()
                .exhibitID(exhibitID)
                .name(name)
                .description(description)
                .origin(origin)
                .estimatedValue(value)
                .securityLevel(securityLevel)
                .ownershipStatus(ownershipStatus)
                .build();

            // Facade persists all related records (artefact + tracking + audit)
            String artefactID = facade.addNewArtefact(
                exhibitID, artefact.getName(), artefact.getDescription(),
                artefact.getOrigin(), artefact.getEstimatedValue(),
                initialLocation, condition, addedBy
            );

            if (artefactID != null) {
                view.showArtefactAdded(artefactID, name, initialLocation);
            } else {
                view.showError("Failed to add artefact: " + name);
            }
        }

        /**
         * USE CASE: Move artefact — uses Command pattern (supports undo).
         */
        public void moveArtefact(String artefactID, String fromLocation, String toLocation) {
            System.out.println("\n[ArtefactController] Moving: " + artefactID);
            facade.moveArtefact(artefactID, fromLocation, toLocation);
            view.showLocationUpdated(artefactID, fromLocation, toLocation);
        }

        /** USE CASE: Undo last artefact operation (Command undo). */
        public void undoLastOperation() {
            facade.undoLastArtefactOperation();
            view.showUndoSuccess();
        }

        /** USE CASE: Show command history. */
        public void showHistory() {
            facade.showCommandHistory();
        }

        /**
         * USE CASE: Update artefact condition with Command + audit log.
         */
        public void updateCondition(String artefactID, String newCondition,
                                    String previousCondition, String notes) {
            System.out.println("\n[ArtefactController] Updating condition: " + artefactID);
            AuditCommand.CommandHistory history = new AuditCommand.CommandHistory();
            AuditCommand.ICommand cmd = new AuditCommand.UpdateConditionCommand(
                api, artefactID, newCondition, previousCondition, notes
            );
            history.executeCommand(cmd);
            view.showConditionUpdated(artefactID, newCondition);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // SECURITY CONTROLLER
    // Use Case Owner: Team Member 3
    // Patterns used: Observer, Singleton (DB)
    // ═══════════════════════════════════════════════════════════════════════

    public static class SecurityController {
        private final MuseumDataAPI api;
        private final ConsoleViews.SecurityView view;
        private final IncidentObserver.IncidentNotifier notifier;

        public SecurityController(MuseumDataAPI api) {
            this.api      = api;
            this.view     = new ConsoleViews.SecurityView();
            this.notifier = new IncidentObserver.IncidentNotifier();

            // Register default observers (Observer pattern)
            notifier.subscribe(new IncidentObserver.CCTVHQAlert("Main HQ"));
            notifier.subscribe(new IncidentObserver.SecuritySupervisorNotifier("Chief Hassan"));
            notifier.subscribe(new IncidentObserver.SystemAuditLogger());
            notifier.subscribe(new IncidentObserver.EmailAlertService("admin@museum.in"));
        }

        /** Add a custom observer (e.g., SMS service). */
        public void addObserver(IncidentObserver.IIncidentObserver observer) {
            notifier.subscribe(observer);
        }

        /**
         * MAIN USE CASE: Record a security incident and notify all parties.
         * Uses: Observer pattern (notifier broadcasts to all subscribers).
         */
        public void recordIncident(String cameraID, String employeeID,
                                   String incidentType, String severity, String description) {

            System.out.println("\n[SecurityController] Recording incident...");

            // Persist to DB (uses Singleton DB connection internally)
            String incidentID = api.createIncident(
                cameraID, employeeID, incidentType, severity, description
            );

            if (incidentID == null) {
                view.showError("Failed to record incident in database.");
                return;
            }

            // Observer pattern: notify all registered observers
            notifier.notifyAll(incidentID, incidentType, severity, description);

            view.showIncidentRecorded(incidentID, incidentType, severity);
        }

        /**
         * USE CASE: Add a camera to the security network.
         */
        public String addCamera(String location, String status) {
            System.out.println("\n[SecurityController] Adding camera at: " + location);
            return api.createCamera(location, status);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // EVENT CONTROLLER
    // Use Case Owner: Team Member 4
    // Patterns used: Facade
    // ═══════════════════════════════════════════════════════════════════════

    public static class EventController {
        private final MuseumFacade facade;
        private final MuseumDataAPI api;
        private final ConsoleViews.EventView view;

        public EventController(MuseumDataAPI api, MuseumFacade facade) {
            this.api    = api;
            this.facade = facade;
            this.view   = new ConsoleViews.EventView();
        }

        /**
         * MAIN USE CASE: Create an event with venue and tickets.
         * Uses: Facade pattern to orchestrate venue + event + ticket creation.
         */
        public void createEvent(String hallName, int venueCapacity, String eventName,
                                String eventDate, int ticketCount, double ticketPrice,
                                String description) {

            System.out.println("\n[EventController] Creating event: " + eventName);

            String eventID = facade.createEventWithTickets(
                hallName, venueCapacity, eventName, eventDate,
                ticketCount, ticketPrice, description
            );

            if (eventID != null) {
                view.showEventCreated(eventID, eventName, eventDate, ticketCount);
            } else {
                view.showError("Event creation failed.");
            }
        }

        /**
         * USE CASE: Submit feedback for an event.
         */
        public void submitFeedback(String eventID, int rating, String comments) {
            System.out.println("\n[EventController] Submitting feedback for: " + eventID);
            String feedbackID = api.submitEventFeedback(eventID, rating, comments);
            if (feedbackID != null) {
                view.showFeedbackSubmitted(feedbackID);
            } else {
                view.showError("Feedback submission failed.");
            }
        }
    }
}
