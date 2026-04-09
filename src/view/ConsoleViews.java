package view;

/**
 * VIEW LAYER
 *
 * In MVC, the View is responsible for displaying output to the user.
 * These classes receive data from Controllers and format it for display.
 * They never access the database directly.
 *
 * For a console application, views simply print formatted output.
 * If migrating to Swing/JavaFX/Spring MVC, only these classes need changing.
 */
public class ConsoleViews {

    // ═══════════════════════════════════════════════════════════════════════
    // TICKET VIEW
    // ═══════════════════════════════════════════════════════════════════════

    public static class TicketView {

        public void showTicketIssued(String ticketID, String patronName,
                                     String ticketType, double price, String validDate) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║         TICKET ISSUED SUCCESSFULLY   ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.printf( "║  Ticket ID  : %-22s║%n", ticketID);
            System.out.printf( "║  Patron     : %-22s║%n", patronName);
            System.out.printf( "║  Type       : %-22s║%n", ticketType);
            System.out.printf( "║  Price      : ₹%-21.2f║%n", price);
            System.out.printf( "║  Valid Date : %-22s║%n", validDate);
            System.out.println("╚══════════════════════════════════════╝");
        }

        public void showValidationResult(boolean approved, String message) {
            System.out.println("\n--- Ticket Validation ---");
            System.out.println(message);
            System.out.println(approved ? "→ Gate: OPEN" : "→ Gate: CLOSED");
        }

        public void showAddOns(String description, double finalPrice) {
            System.out.println("\n--- Ticket Add-Ons ---");
            System.out.println("Package: " + description);
            System.out.printf( "Total:   ₹%.2f%n", finalPrice);
        }

        public void showError(String message) {
            System.out.println("[TicketView ERROR] " + message);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ARTEFACT VIEW
    // ═══════════════════════════════════════════════════════════════════════

    public static class ArtefactView {

        public void showArtefactAdded(String artefactID, String name, String location) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║       ARTEFACT ADDED TO SYSTEM       ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.printf( "║  Artefact ID : %-21s║%n", artefactID);
            System.out.printf( "║  Name        : %-21s║%n", name);
            System.out.printf( "║  Location    : %-21s║%n", location);
            System.out.println("╚══════════════════════════════════════╝");
        }

        public void showLocationUpdated(String artefactID, String from, String to) {
            System.out.println("\n[Artefact] " + artefactID + " moved: " + from + " → " + to);
        }

        public void showConditionUpdated(String artefactID, String condition) {
            System.out.println("[Artefact] Condition for " + artefactID + " updated to: " + condition);
        }

        public void showUndoSuccess() {
            System.out.println("[Artefact] Last operation undone successfully.");
        }

        public void showCommandHistory() {
            System.out.println("[Artefact] Command history displayed above.");
        }

        public void showError(String message) {
            System.out.println("[ArtefactView ERROR] " + message);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // SECURITY / INCIDENT VIEW
    // ═══════════════════════════════════════════════════════════════════════

    public static class SecurityView {

        public void showIncidentRecorded(String incidentID, String type, String severity) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║         INCIDENT RECORDED            ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.printf( "║  Incident ID : %-21s║%n", incidentID);
            System.out.printf( "║  Type        : %-21s║%n", type);
            System.out.printf( "║  Severity    : %-21s║%n", severity);
            System.out.println("╚══════════════════════════════════════╝");
        }

        public void showObserversNotified(int count) {
            System.out.println("[Security] " + count + " parties notified of incident.");
        }

        public void showError(String message) {
            System.out.println("[SecurityView ERROR] " + message);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // EVENT VIEW
    // ═══════════════════════════════════════════════════════════════════════

    public static class EventView {

        public void showEventCreated(String eventID, String eventName,
                                     String date, int tickets) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║         EVENT CREATED                ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.printf( "║  Event ID    : %-21s║%n", eventID);
            System.out.printf( "║  Name        : %-21s║%n", eventName);
            System.out.printf( "║  Date        : %-21s║%n", date);
            System.out.printf( "║  Tickets     : %-21d║%n", tickets);
            System.out.println("╚══════════════════════════════════════╝");
        }

        public void showFeedbackSubmitted(String feedbackID) {
            System.out.println("[Event] Feedback submitted: " + feedbackID);
        }

        public void showError(String message) {
            System.out.println("[EventView ERROR] " + message);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // EMPLOYEE VIEW
    // ═══════════════════════════════════════════════════════════════════════

    public static class EmployeeView {

        public void showEmployeeRegistered(String employeeID, String name, String dept) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║       EMPLOYEE REGISTERED            ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.printf( "║  Employee ID : %-21s║%n", employeeID);
            System.out.printf( "║  Name        : %-21s║%n", name);
            System.out.printf( "║  Department  : %-21s║%n", dept);
            System.out.println("╚══════════════════════════════════════╝");
        }

        public void showAttendanceLogged(String attendanceID, String type) {
            System.out.println("[Employee] Attendance " + type + " logged: " + attendanceID);
        }

        public void showError(String message) {
            System.out.println("[EmployeeView ERROR] " + message);
        }
    }
}
