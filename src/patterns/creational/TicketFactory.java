package patterns.creational;

import api.MuseumDataAPI;

/**
 * CREATIONAL PATTERN 2: FACTORY METHOD
 *
 * Problem: The museum issues several types of tickets (General, Student, Senior,
 * VIP) each with different pricing logic. Directly calling issueTicket() every
 * time forces callers to know the exact price formula.
 *
 * Solution: A TicketFactory hides construction logic. Callers just ask for a
 * ticket type and get the correctly priced ticket back.
 *
 * MVC Role: Used by TicketController (Controller layer) to create ticket objects.
 */
public class TicketFactory {

    // ── Abstract Product ─────────────────────────────────────────────────────

    public interface TicketProduct {
        String getTicketType();
        double calculatePrice(double basePrice);
        String issue(MuseumDataAPI api, String patronID, String policyID,
                     double basePrice, String validDate);
    }

    // ── Concrete Products ────────────────────────────────────────────────────

    /** Full-price ticket for general adult visitors. */
    public static class GeneralTicket implements TicketProduct {
        @Override public String getTicketType() { return "General"; }

        @Override public double calculatePrice(double basePrice) {
            return basePrice; // No discount
        }

        @Override
        public String issue(MuseumDataAPI api, String patronID, String policyID,
                            double basePrice, String validDate) {
            double price = calculatePrice(basePrice);
            System.out.println("[Factory] Issuing General ticket @ ₹" + price);
            return api.issueTicket(patronID, policyID, getTicketType(), price, validDate);
        }
    }

    /** 30% discount for students (requires valid student ID at gate). */
    public static class StudentTicket implements TicketProduct {
        @Override public String getTicketType() { return "Student"; }

        @Override public double calculatePrice(double basePrice) {
            return basePrice * 0.70; // 30% off
        }

        @Override
        public String issue(MuseumDataAPI api, String patronID, String policyID,
                            double basePrice, String validDate) {
            double price = calculatePrice(basePrice);
            System.out.println("[Factory] Issuing Student ticket @ ₹" + price + " (30% discount)");
            return api.issueTicket(patronID, policyID, getTicketType(), price, validDate);
        }
    }

    /** 40% discount for senior citizens (age 60+). */
    public static class SeniorTicket implements TicketProduct {
        @Override public String getTicketType() { return "Senior"; }

        @Override public double calculatePrice(double basePrice) {
            return basePrice * 0.60; // 40% off
        }

        @Override
        public String issue(MuseumDataAPI api, String patronID, String policyID,
                            double basePrice, String validDate) {
            double price = calculatePrice(basePrice);
            System.out.println("[Factory] Issuing Senior ticket @ ₹" + price + " (40% discount)");
            return api.issueTicket(patronID, policyID, getTicketType(), price, validDate);
        }
    }

    /** VIP ticket with premium perks at 150% of base price. */
    public static class VIPTicket implements TicketProduct {
        @Override public String getTicketType() { return "VIP"; }

        @Override public double calculatePrice(double basePrice) {
            return basePrice * 1.50; // 50% premium
        }

        @Override
        public String issue(MuseumDataAPI api, String patronID, String policyID,
                            double basePrice, String validDate) {
            double price = calculatePrice(basePrice);
            System.out.println("[Factory] Issuing VIP ticket @ ₹" + price + " (premium rate)");
            return api.issueTicket(patronID, policyID, getTicketType(), price, validDate);
        }
    }

    // ── Factory Method ───────────────────────────────────────────────────────

    /**
     * Factory Method: returns the correct TicketProduct subclass based on type string.
     * The Controller calls this — it never instantiates ticket classes directly.
     *
     * @param ticketType "General" | "Student" | "Senior" | "VIP"
     * @return appropriate TicketProduct implementation
     */
    public static TicketProduct createTicket(String ticketType) {
        switch (ticketType.trim().toLowerCase()) {
            case "student": return new StudentTicket();
            case "senior":  return new SeniorTicket();
            case "vip":     return new VIPTicket();
            default:        return new GeneralTicket();
        }
    }
}
