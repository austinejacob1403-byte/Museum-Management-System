package patterns.behavioral;

import api.MuseumDataAPI;

/**
 * BEHAVIORAL PATTERN 1: STRATEGY
 *
 * Problem: Ticket pricing changes by season (Summer, Winter, Holiday) and the
 * calculation logic differs. Hard-coding if/else chains makes adding new seasons messy.
 *
 * Solution: Define a PricingStrategy interface. Each season is a concrete strategy.
 * The TicketController holds a reference to the current strategy and delegates
 * pricing to it — strategies can be swapped at runtime.
 *
 * MVC Role: Used inside TicketController to compute final price before persisting.
 */
public class PricingStrategy {

    // ── Strategy Interface ───────────────────────────────────────────────────

    public interface IPricingStrategy {
        double applyPricing(double basePrice);
        String getPolicyDescription();
    }

    // ── Concrete Strategies ──────────────────────────────────────────────────

    /** Regular pricing — no adjustments. */
    public static class RegularPricing implements IPricingStrategy {
        @Override
        public double applyPricing(double basePrice) {
            System.out.println("[Strategy] Regular pricing applied.");
            return basePrice;
        }
        @Override public String getPolicyDescription() { return "Regular - no seasonal adjustment"; }
    }

    /** Summer season: 10% surcharge (high demand period). */
    public static class SummerPricing implements IPricingStrategy {
        @Override
        public double applyPricing(double basePrice) {
            double finalPrice = basePrice * 1.10;
            System.out.println("[Strategy] Summer pricing: +10% surcharge → ₹" + finalPrice);
            return finalPrice;
        }
        @Override public String getPolicyDescription() { return "Summer - 10% peak season surcharge"; }
    }

    /** Winter season: 15% discount to boost off-peak attendance. */
    public static class WinterPricing implements IPricingStrategy {
        @Override
        public double applyPricing(double basePrice) {
            double finalPrice = basePrice * 0.85;
            System.out.println("[Strategy] Winter pricing: -15% off-peak discount → ₹" + finalPrice);
            return finalPrice;
        }
        @Override public String getPolicyDescription() { return "Winter - 15% off-peak discount"; }
    }

    /** Holiday special: flat ₹50 discount on any ticket. */
    public static class HolidayPricing implements IPricingStrategy {
        private static final double FLAT_DISCOUNT = 50.0;
        @Override
        public double applyPricing(double basePrice) {
            double finalPrice = Math.max(0, basePrice - FLAT_DISCOUNT);
            System.out.println("[Strategy] Holiday pricing: ₹50 flat discount → ₹" + finalPrice);
            return finalPrice;
        }
        @Override public String getPolicyDescription() { return "Holiday - ₹50 flat discount"; }
    }

    // ── Context (used by TicketController) ──────────────────────────────────

    /**
     * PricingContext holds the active strategy and exposes a clean method
     * for the controller to call without knowing the strategy details.
     */
    public static class PricingContext {
        private IPricingStrategy strategy;

        public PricingContext(IPricingStrategy strategy) {
            this.strategy = strategy;
        }

        /** Swap the strategy at runtime (e.g., when season changes). */
        public void setStrategy(IPricingStrategy strategy) {
            System.out.println("[Strategy] Switching to: " + strategy.getPolicyDescription());
            this.strategy = strategy;
        }

        public double getFinalPrice(double basePrice) {
            return strategy.applyPricing(basePrice);
        }

        public String getDescription() {
            return strategy.getPolicyDescription();
        }
    }

    // ── Factory helper ───────────────────────────────────────────────────────

    /** Returns the right strategy for a season name string. */
    public static IPricingStrategy forSeason(String season) {
        if (season == null) return new RegularPricing();
        switch (season.trim().toLowerCase()) {
            case "summer":  return new SummerPricing();
            case "winter":  return new WinterPricing();
            case "holiday": return new HolidayPricing();
            default:        return new RegularPricing();
        }
    }
}
