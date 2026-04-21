package patterns.behavioral;

import api.MuseumDataAPI;
import java.util.Stack;

/**
 * BEHAVIORAL PATTERN 3: COMMAND
 *
 * Problem: Museum curators perform artefact operations (move, update condition,
 * add audit log) and need the ability to UNDO the last action. Also, we want
 * to queue and log all actions taken on artefacts for accountability.
 *
 * Solution: Each operation is wrapped in a Command object with execute() and
 * undo() methods. A CommandHistory stack tracks executed commands so that
 * the last one can be undone.
 *
 * MVC Role: Used by ArtefactController to execute and undo artefact operations.
 */
public class AuditCommand {

    // ── Command Interface ────────────────────────────────────────────────────

    public interface ICommand {
        void execute();
        void undo();
        String getDescription();
    }

    // ── Concrete Commands ────────────────────────────────────────────────────

    /**
     * Command: Move an artefact to a new location.
     * Undo: Move it back to the previous location.
     */
    public static class MoveArtefactCommand implements ICommand {
        private final MuseumDataAPI api;
        private final String artefactID;
        private final String newLocation;
        private final String previousLocation;

        public MoveArtefactCommand(MuseumDataAPI api, String artefactID,
                                   String newLocation, String previousLocation) {
            this.api              = api;
            this.artefactID       = artefactID;
            this.newLocation      = newLocation;
            this.previousLocation = previousLocation;
        }

        @Override
        public void execute() {
            System.out.println("[Command] Moving artefact " + artefactID + " → " + newLocation);
            api.updateArtefactLocation(artefactID, newLocation);
            api.createAuditLog(artefactID, "MOVED to " + newLocation, "System");
        }

        @Override
        public void undo() {
            System.out.println("[Command - UNDO] Reverting artefact " + artefactID + " → " + previousLocation);
            api.updateArtefactLocation(artefactID, previousLocation);
            api.createAuditLog(artefactID, "UNDO MOVE — reverted to " + previousLocation, "System");
        }

        @Override
        public String getDescription() {
            return "Move " + artefactID + " from " + previousLocation + " to " + newLocation;
        }
    }

    /**
     * Command: Record a condition update for an artefact.
     * Undo: Re-log the previous condition (audit trail is maintained).
     */
    public static class UpdateConditionCommand implements ICommand {
        private final MuseumDataAPI api;
        private final String artefactID;
        private final String newCondition;
        private final String previousCondition;
        private final String notes;

        public UpdateConditionCommand(MuseumDataAPI api, String artefactID,
                                      String newCondition, String previousCondition, String notes) {
            this.api               = api;
            this.artefactID        = artefactID;
            this.newCondition      = newCondition;
            this.previousCondition = previousCondition;
            this.notes             = notes;
        }

        @Override
        public void execute() {
            System.out.println("[Command] Updating condition of " + artefactID + " → " + newCondition);
            api.recordConditionUpdate(artefactID, newCondition, notes);
            api.createAuditLog(artefactID, "CONDITION UPDATED to " + newCondition, "Curator");
        }

        @Override
        public void undo() {
            System.out.println("[Command - UNDO] Reverting condition of " + artefactID + " → " + previousCondition);
            api.recordConditionUpdate(artefactID, previousCondition, "Undo of previous update");
            api.createAuditLog(artefactID, "UNDO — condition reverted to " + previousCondition, "System");
        }

        @Override
        public String getDescription() {
            return "Update condition of " + artefactID + " to " + newCondition;
        }
    }

    /**
     * Command: Create an audit log entry.
     * Undo: Not truly reversible (it's a record), so logs a cancellation note instead.
     */
    public static class CreateAuditLogCommand implements ICommand {
        private final MuseumDataAPI api;
        private final String artefactID;
        private final String action;
        private final String verifiedBy;

        public CreateAuditLogCommand(MuseumDataAPI api, String artefactID,
                                     String action, String verifiedBy) {
            this.api        = api;
            this.artefactID = artefactID;
            this.action     = action;
            this.verifiedBy = verifiedBy;
        }

        @Override
        public void execute() {
            System.out.println("[Command] Creating audit log for artefact " + artefactID);
            api.createAuditLog(artefactID, action, verifiedBy);
        }

        @Override
        public void undo() {
            // Audit logs can't be deleted for legal reasons; log a cancellation instead
            System.out.println("[Command - UNDO] Audit log cannot be deleted. Logging cancellation note.");
            api.createAuditLog(artefactID, "CANCELLED: " + action, "System");
        }

        @Override
        public String getDescription() {
            return "Audit log: " + action + " on " + artefactID;
        }
    }

    // ── Command Invoker (History Manager) ────────────────────────────────────

    /**
     * CommandHistory acts as the invoker. It executes commands and maintains
     * a stack so the last command can always be undone.
     */
    public static class CommandHistory {
        private final Stack<ICommand> history = new Stack<>();

        /** Execute a command and push it to history. */
        public void executeCommand(ICommand command) {
            command.execute();
            history.push(command);
            System.out.println("[CommandHistory] Executed: " + command.getDescription());
        }

        /** Undo the most recently executed command. */
        public void undoLast() {
            if (history.isEmpty()) {
                System.out.println("[CommandHistory] Nothing to undo.");
                return;
            }
            ICommand last = history.pop();
            System.out.println("[CommandHistory] Undoing: " + last.getDescription());
            last.undo();
        }

        /** Show all commands in history. */
        public void printHistory() {
            if (history.isEmpty()) {
                System.out.println("[CommandHistory] No history.");
                return;
            }
            System.out.println("[CommandHistory] === Command History ===");
            for (int i = history.size() - 1; i >= 0; i--) {
                System.out.println("  " + (i + 1) + ". " + history.get(i).getDescription());
            }
        }
    }
}
