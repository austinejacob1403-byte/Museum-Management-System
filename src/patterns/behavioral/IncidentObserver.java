package patterns.behavioral;

import java.util.ArrayList;
import java.util.List;

/**
 * BEHAVIORAL PATTERN 2: OBSERVER
 *
 * Problem: When a security incident is recorded (via createIncident), multiple
 * parts of the system need to react — the CCTV HQ needs an alert, a security
 * supervisor must be notified, and a system log should be written. Adding all
 * this logic into one method creates tight coupling.
 *
 * Solution: IncidentNotifier (subject) maintains a list of IncidentObservers.
 * When an incident is detected, it notifies all registered observers automatically.
 * New notification channels (SMS, Email) can be added without touching existing code.
 *
 * MVC Role: Used by SecurityController after calling api.createIncident().
 */
public class IncidentObserver {

    // ── Observer Interface ───────────────────────────────────────────────────

    public interface IIncidentObserver {
        void onIncidentDetected(String incidentID, String incidentType,
                                String severity, String description);
    }

    // ── Concrete Observers ───────────────────────────────────────────────────

    /** CCTV HQ receives an alert on screen. */
    public static class CCTVHQAlert implements IIncidentObserver {
        private String hqName;
        public CCTVHQAlert(String hqName) { this.hqName = hqName; }

        @Override
        public void onIncidentDetected(String incidentID, String incidentType,
                                       String severity, String description) {
            System.out.println("[Observer - CCTV HQ (" + hqName + ")] 🚨 ALERT: Incident " +
                incidentID + " | Type: " + incidentType + " | Severity: " + severity);
        }
    }

    /** Security supervisor gets a console notification (simulates a push notification). */
    public static class SecuritySupervisorNotifier implements IIncidentObserver {
        private String supervisorName;
        public SecuritySupervisorNotifier(String name) { this.supervisorName = name; }

        @Override
        public void onIncidentDetected(String incidentID, String incidentType,
                                       String severity, String description) {
            System.out.println("[Observer - Supervisor (" + supervisorName + ")] 📢 Notified: "
                + incidentType + " (Severity: " + severity + ") — " + description);
        }
    }

    /** Writes to system audit log (simulated as console output). */
    public static class SystemAuditLogger implements IIncidentObserver {
        @Override
        public void onIncidentDetected(String incidentID, String incidentType,
                                       String severity, String description) {
            System.out.println("[Observer - AuditLog] 📝 Logged incident " + incidentID +
                " at " + java.time.LocalDateTime.now() + " | " + description);
        }
    }

    /** Email alert (simulated — in production this would use JavaMail). */
    public static class EmailAlertService implements IIncidentObserver {
        private String adminEmail;
        public EmailAlertService(String email) { this.adminEmail = email; }

        @Override
        public void onIncidentDetected(String incidentID, String incidentType,
                                       String severity, String description) {
            if ("High".equalsIgnoreCase(severity) || "Critical".equalsIgnoreCase(severity)) {
                System.out.println("[Observer - Email] 📧 Sending HIGH SEVERITY email to "
                    + adminEmail + " for incident " + incidentID);
            }
        }
    }

    // ── Subject (Notifier) ───────────────────────────────────────────────────

    /**
     * IncidentNotifier is the subject that holds all observers.
     * SecurityController calls notifyAll() after persisting an incident.
     */
    public static class IncidentNotifier {
        private final List<IIncidentObserver> observers = new ArrayList<>();

        public void subscribe(IIncidentObserver observer) {
            observers.add(observer);
            System.out.println("[Observer] Registered: " + observer.getClass().getSimpleName());
        }

        public void unsubscribe(IIncidentObserver observer) {
            observers.remove(observer);
        }

        /**
         * Called after a new incident is saved to DB.
         * Broadcasts to all registered observers.
         */
        public void notifyAll(String incidentID, String incidentType,
                              String severity, String description) {
            System.out.println("[Observer] Broadcasting incident to " + observers.size() + " listeners...");
            for (IIncidentObserver obs : observers) {
                obs.onIncidentDetected(incidentID, incidentType, severity, description);
            }
        }
    }
}
