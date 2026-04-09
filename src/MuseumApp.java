import db.DatabaseConnection;
import api.MuseumDatabaseInit;
import api.MuseumDataAPI;
import patterns.structural.MuseumFacade;
import patterns.structural.PaymentGatewayAdapter;
import controller.Controllers;

/**
 * MAIN APPLICATION ENTRY POINT
 *
 * Demonstrates all design patterns integrated with the museum database.
 * Run MuseumDatabaseInit.initializeDatabase() once before this.
 *
 * Architecture: MVC
 * ┌──────────────┐     ┌──────────────────┐     ┌───────────────────────┐
 * │    VIEW      │ ←── │   CONTROLLER     │ ──→ │  MODEL (API+Patterns) │
 * │ ConsoleViews │     │ TicketController │     │ MuseumDataAPI         │
 * │              │     │ ArtefactCtrl     │     │ MuseumFacade          │
 * │              │     │ SecurityCtrl     │     │ Design Patterns       │
 * │              │     │ EventController  │     │ DatabaseConnection     │
 * └──────────────┘     └──────────────────┘     └───────────────────────┘
 *
 * Design Patterns Applied:
 * ── Creational ──────────────────────────────────────────────────────────
 *  1. Singleton    → DatabaseConnection (single DB instance)
 *  2. Factory      → TicketFactory (General/Student/Senior/VIP tickets)
 *  3. Builder      → Artefact.Builder (flexible artefact construction)
 * ── Structural ──────────────────────────────────────────────────────────
 *  4. Facade       → MuseumFacade (simplified high-level operations)
 *  5. Decorator    → TicketDecorator (add-ons: AudioGuide, GuidedTour…)
 *  6. Adapter      → PaymentGatewayAdapter (Razorpay / PayPal / Internal)
 * ── Behavioral ──────────────────────────────────────────────────────────
 *  7. Observer     → IncidentObserver (CCTV, Supervisor, Email alerts)
 *  8. Strategy     → PricingStrategy (Summer/Winter/Holiday/Regular)
 *  9. Command      → AuditCommand (undoable artefact operations)
 * 10. Chain of Resp→ TicketValidationChain (Status → Date → Capacity)
 */
public class MuseumApp {

    public static void main(String[] args) {

        // ── STEP 0: Initialize DB (only needed once) ─────────────────────────
        System.out.println("════════════════════════════════════════════════════");
        System.out.println("    MUSEUM MANAGEMENT & OPERATIONS SYSTEM");
        System.out.println("════════════════════════════════════════════════════");
        MuseumDatabaseInit.initializeDatabase();

        // ── STEP 1: Bootstrap shared objects (Singleton pattern in use) ───────
        System.out.println("\n[App] Singleton DB instance: "
            + DatabaseConnection.getInstance().getConnection());

        MuseumDataAPI      api    = new MuseumDataAPI();
        MuseumFacade       facade = new MuseumFacade(api);

        // ── STEP 2: Create controllers ────────────────────────────────────────
        Controllers.TicketController   ticketCtrl   = new Controllers.TicketController(api, facade);
        Controllers.ArtefactController artefactCtrl = new Controllers.ArtefactController(api, facade);
        Controllers.SecurityController securityCtrl = new Controllers.SecurityController(api);
        Controllers.EventController    eventCtrl    = new Controllers.EventController(api, facade);

        // ════════════════════════════════════════════════════════════════════
        // DEMO 1: TICKET PURCHASE
        // Patterns: Factory + Strategy + Decorator + Adapter + Facade
        // ════════════════════════════════════════════════════════════════════
        System.out.println("\n\n★★★ DEMO 1: Ticket Purchase Flow ★★★");

        // Switch to Razorpay for this demo (Adapter pattern)
        ticketCtrl.setPaymentGateway(new PaymentGatewayAdapter.RazorpayAdapter());

        // Purchase a student ticket in Winter with Audio Guide add-on
        // Factory → creates StudentTicket; Strategy → applies winter discount
        // Decorator → adds Audio Guide cost; Adapter → charges via Razorpay
        ticketCtrl.purchaseTicket(
            "Priya Sharma",          // patron name
            "Youth",                 // age group
            "None",                  // accessibility needs
            "Student",               // ticket type (Factory creates StudentTicket)
            "Winter",                // season (Strategy: 15% off)
            500.0,                   // base price
            "2026-12-31",            // valid date
            "Razorpay",              // payment method
            "AudioGuide", "GuidedTour" // Decorator add-ons
        );

        // ════════════════════════════════════════════════════════════════════
        // DEMO 2: TICKET VALIDATION
        // Pattern: Chain of Responsibility
        // ════════════════════════════════════════════════════════════════════
        System.out.println("\n\n★★★ DEMO 2: Ticket Validation Chain ★★★");

        // Valid ticket
        ticketCtrl.validateTicketEntry(
            "TKT-SAMPLE01", "GATE-A",
            "Active",           // status check → passes
            "2026-12-31",       // date check → passes  
            45, 100             // capacity: 45/100 → passes
        );

        // Expired ticket
        ticketCtrl.validateTicketEntry(
            "TKT-EXPIRED", "GATE-A",
            "Active",
            "2025-01-01",       // expired date → REJECTED at handler 2
            10, 100
        );

        // Full capacity
        ticketCtrl.validateTicketEntry(
            "TKT-FULL", "GATE-B",
            "Active",
            "2026-12-31",
            100, 100            // at max capacity → REJECTED at handler 3
        );

        // ════════════════════════════════════════════════════════════════════
        // DEMO 3: ARTEFACT MANAGEMENT
        // Patterns: Builder + Command (with Undo) + Facade
        // ════════════════════════════════════════════════════════════════════
        System.out.println("\n\n★★★ DEMO 3: Artefact Builder + Command Pattern ★★★");

        // Create an exhibit first
        String exhibitID = api.createExhibit(
            "Ancient India",
            "History", "3000 BCE - 600 CE",
            "Artifacts from the Indus Valley Civilization",
            "High"
        );

        // Add artefact (Builder + Facade)
        artefactCtrl.addArtefact(
            exhibitID,
            "Indus Valley Seal",
            "Square steatite seal with animal motif",
            "Mohenjo-daro, Pakistan",
            15000000.0,           // ₹1.5 crore estimated value
            "Maximum",            // security level
            "Museum Collection",  // ownership
            "Gallery A - Cabinet 3",
            "Good",
            "Dr. Lakshmi Narayan"
        );

        // Move artefact (Command pattern — undoable)
        artefactCtrl.moveArtefact(
            "ART-SAMPLE01",           // replace with actual ID from above
            "Gallery A - Cabinet 3",
            "Restoration Room B"
        );

        // Show history and undo
        artefactCtrl.showHistory();
        artefactCtrl.undoLastOperation(); // UNDO the move

        // ════════════════════════════════════════════════════════════════════
        // DEMO 4: SECURITY INCIDENT
        // Pattern: Observer
        // ════════════════════════════════════════════════════════════════════
        System.out.println("\n\n★★★ DEMO 4: Security Incident Observer ★★★");

        String cameraID = securityCtrl.addCamera("Main Entrance", "Active");

        // Simulate a high-severity incident — Observer broadcasts to all subscribers
        securityCtrl.recordIncident(
            cameraID,
            "EMP-GUARD01",          // security employee handling it
            "Unauthorized Access",
            "High",
            "Individual attempted to bypass turnstile at Main Entrance"
        );

        // ════════════════════════════════════════════════════════════════════
        // DEMO 5: EVENT MANAGEMENT
        // Pattern: Facade
        // ════════════════════════════════════════════════════════════════════
        System.out.println("\n\n★★★ DEMO 5: Event Creation via Facade ★★★");

        eventCtrl.createEvent(
            "Nehru Hall",      // venue/hall name
            200,               // venue capacity
            "Ancient Art of the Subcontinent — Special Lecture",
            "2026-05-15",      // event date
            80,                // number of tickets to create
            350.0,             // price per ticket
            "Annual curator lecture on Indus Valley art traditions"
        );

        // Submit feedback (simulate post-event)
        eventCtrl.submitFeedback("EVT-SAMPLE01", 5, "Outstanding presentation!");

        // ════════════════════════════════════════════════════════════════════
        // CLEANUP
        // ════════════════════════════════════════════════════════════════════
        System.out.println("\n\n════════════════════════════════════════════════════");
        System.out.println("    All demos complete. Closing DB connection.");
        System.out.println("════════════════════════════════════════════════════");
        DatabaseConnection.getInstance().close();
    }
}
