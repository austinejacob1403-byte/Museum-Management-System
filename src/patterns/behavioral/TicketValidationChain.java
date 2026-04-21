package patterns.behavioral;

/**
 * BEHAVIORAL PATTERN 4: CHAIN OF RESPONSIBILITY
 *
 * Problem: Ticket validation at the entry gate involves multiple checks in order:
 * 1. Is the ticket status "Active"?
 * 2. Is today within the valid date?
 * 3. Has the gate reached its capacity limit?
 * Each check is independent and should be easy to add/remove/reorder.
 *
 * Solution: Each check is a Handler in a chain. Each handler either handles the
 * request (rejects the ticket) or passes it along to the next handler.
 * If the request passes all handlers, entry is granted.
 *
 * MVC Role: Used by TicketController.validateEntry() before calling api.validateTicketAtGate().
 */
public class TicketValidationChain {

    // ── Result object ────────────────────────────────────────────────────────

    public static class ValidationResult {
        public final boolean approved;
        public final String message;

        public ValidationResult(boolean approved, String message) {
            this.approved = approved;
            this.message  = message;
        }
    }

    // ── Validation Request (all data needed by handlers) ────────────────────

    public static class ValidationRequest {
        public final String ticketID;
        public final String ticketStatus;   // "Active", "Used", "Cancelled"
        public final String validDate;      // ISO date string: "2026-04-09"
        public final int    currentGateCount;
        public final int    maxGateCapacity;

        public ValidationRequest(String ticketID, String ticketStatus, String validDate,
                                 int currentGateCount, int maxGateCapacity) {
            this.ticketID          = ticketID;
            this.ticketStatus      = ticketStatus;
            this.validDate         = validDate;
            this.currentGateCount  = currentGateCount;
            this.maxGateCapacity   = maxGateCapacity;
        }
    }

    // ── Abstract Handler ─────────────────────────────────────────────────────

    public static abstract class ValidationHandler {
        protected ValidationHandler next;

        public ValidationHandler setNext(ValidationHandler next) {
            this.next = next;
            return next; // Enables chaining: h1.setNext(h2).setNext(h3)
        }

        /** Override in each concrete handler. Call passToNext() if check passes. */
        public abstract ValidationResult handle(ValidationRequest request);

        protected ValidationResult passToNext(ValidationRequest request) {
            if (next != null) {
                return next.handle(request);
            }
            // End of chain — all checks passed
            return new ValidationResult(true, "✅ Ticket " + request.ticketID + " VALIDATED. Entry granted.");
        }
    }

    // ── Concrete Handlers ────────────────────────────────────────────────────

    /** Handler 1: Check ticket is in "Active" status. */
    public static class StatusCheckHandler extends ValidationHandler {
        @Override
        public ValidationResult handle(ValidationRequest request) {
            System.out.println("[Chain] Checking ticket status: " + request.ticketStatus);
            if (!"Active".equalsIgnoreCase(request.ticketStatus)) {
                return new ValidationResult(false,
                    "❌ Rejected: Ticket " + request.ticketID
                    + " is not active (status=" + request.ticketStatus + ")");
            }
            System.out.println("[Chain] Status OK → passing to next handler");
            return passToNext(request);
        }
    }

    /** Handler 2: Check that today's date is on or before the ticket's valid date. */
    public static class DateValidityHandler extends ValidationHandler {
        @Override
        public ValidationResult handle(ValidationRequest request) {
            System.out.println("[Chain] Checking date validity: validDate=" + request.validDate);
            try {
                java.time.LocalDate validDate = java.time.LocalDate.parse(request.validDate);
                java.time.LocalDate today     = java.time.LocalDate.now();
                if (today.isAfter(validDate)) {
                    return new ValidationResult(false,
                        "❌ Rejected: Ticket " + request.ticketID
                        + " expired on " + request.validDate);
                }
            } catch (Exception e) {
                return new ValidationResult(false, "❌ Rejected: Invalid date format on ticket.");
            }
            System.out.println("[Chain] Date OK → passing to next handler");
            return passToNext(request);
        }
    }

    /** Handler 3: Check the gate hasn't exceeded maximum visitor capacity. */
    public static class CapacityCheckHandler extends ValidationHandler {
        @Override
        public ValidationResult handle(ValidationRequest request) {
            System.out.println("[Chain] Checking capacity: " + request.currentGateCount
                + "/" + request.maxGateCapacity);
            if (request.currentGateCount >= request.maxGateCapacity) {
                return new ValidationResult(false,
                    "❌ Rejected: Museum at full capacity ("
                    + request.maxGateCapacity + " visitors). Please wait.");
            }
            System.out.println("[Chain] Capacity OK → passing to next handler");
            return passToNext(request);
        }
    }

    // ── Chain Builder ────────────────────────────────────────────────────────

    /**
     * Builds and returns the full validation chain:
     * Status → DateValidity → Capacity
     */
    public static ValidationHandler buildChain() {
        ValidationHandler statusCheck   = new StatusCheckHandler();
        ValidationHandler dateCheck     = new DateValidityHandler();
        ValidationHandler capacityCheck = new CapacityCheckHandler();

        statusCheck.setNext(dateCheck).setNext(capacityCheck);
        return statusCheck; // Return head of chain
    }
}
