package patterns.structural;

/**
 * STRUCTURAL PATTERN 2: DECORATOR
 *
 * Problem: A basic museum ticket can be optionally enhanced with add-ons:
 * audio guide, guided tour, cafeteria voucher. These combinations would require
 * too many subclasses (AudioGuideTicket, GuidedTourTicket, AudioGuidePlusVoucher...).
 *
 * Solution: A base TicketComponent interface is implemented by a ConcreteTicket
 * and a set of Decorator classes. Each decorator wraps any TicketComponent,
 * adds its own cost/description, and delegates the rest.
 *
 * MVC Role: Used in TicketController before persisting the final price to DB.
 */
public class TicketDecorator {

    // ── Component Interface ──────────────────────────────────────────────────

    public interface TicketComponent {
        double getPrice();
        String getDescription();
    }

    // ── Concrete Component (base ticket) ─────────────────────────────────────

    public static class BaseTicket implements TicketComponent {
        private final String type;
        private final double price;

        public BaseTicket(String type, double price) {
            this.type  = type;
            this.price = price;
        }

        @Override public double getPrice()       { return price; }
        @Override public String getDescription() { return type + " Ticket (₹" + price + ")"; }
    }

    // ── Abstract Decorator ───────────────────────────────────────────────────

    public static abstract class TicketAddOn implements TicketComponent {
        protected final TicketComponent wrapped;

        public TicketAddOn(TicketComponent ticket) {
            this.wrapped = ticket;
        }
    }

    // ── Concrete Decorators ──────────────────────────────────────────────────

    /** Add-on: Audio Guide (+₹50) */
    public static class AudioGuideDecorator extends TicketAddOn {
        private static final double AUDIO_GUIDE_PRICE = 50.0;

        public AudioGuideDecorator(TicketComponent ticket) { super(ticket); }

        @Override
        public double getPrice() { return wrapped.getPrice() + AUDIO_GUIDE_PRICE; }

        @Override
        public String getDescription() {
            return wrapped.getDescription() + " + Audio Guide (₹" + AUDIO_GUIDE_PRICE + ")";
        }
    }

    /** Add-on: Guided Tour (+₹150) */
    public static class GuidedTourDecorator extends TicketAddOn {
        private static final double GUIDED_TOUR_PRICE = 150.0;

        public GuidedTourDecorator(TicketComponent ticket) { super(ticket); }

        @Override
        public double getPrice() { return wrapped.getPrice() + GUIDED_TOUR_PRICE; }

        @Override
        public String getDescription() {
            return wrapped.getDescription() + " + Guided Tour (₹" + GUIDED_TOUR_PRICE + ")";
        }
    }

    /** Add-on: Cafeteria Voucher (+₹75) */
    public static class CafeteriaVoucherDecorator extends TicketAddOn {
        private static final double VOUCHER_PRICE = 75.0;

        public CafeteriaVoucherDecorator(TicketComponent ticket) { super(ticket); }

        @Override
        public double getPrice() { return wrapped.getPrice() + VOUCHER_PRICE; }

        @Override
        public String getDescription() {
            return wrapped.getDescription() + " + Cafeteria Voucher (₹" + VOUCHER_PRICE + ")";
        }
    }

    /** Add-on: VIP Lounge Access (+₹300) */
    public static class VIPLoungeDecorator extends TicketAddOn {
        private static final double VIP_PRICE = 300.0;

        public VIPLoungeDecorator(TicketComponent ticket) { super(ticket); }

        @Override
        public double getPrice() { return wrapped.getPrice() + VIP_PRICE; }

        @Override
        public String getDescription() {
            return wrapped.getDescription() + " + VIP Lounge Access (₹" + VIP_PRICE + ")";
        }
    }

    // ── Usage Helper ─────────────────────────────────────────────────────────

    /**
     * Builds a decorated ticket from a list of add-on names.
     * Called by TicketController before finalising ticket price.
     *
     * @param baseType    "General", "Student", etc.
     * @param basePrice   base ticket price
     * @param addOns      comma-separated add-on names: "AudioGuide,GuidedTour"
     * @return fully decorated TicketComponent
     */
    public static TicketComponent buildDecoratedTicket(String baseType, double basePrice,
                                                        String... addOns) {
        TicketComponent ticket = new BaseTicket(baseType, basePrice);

        for (String addOn : addOns) {
            switch (addOn.trim().toLowerCase()) {
                case "audioguide":      ticket = new AudioGuideDecorator(ticket);     break;
                case "guidedtour":      ticket = new GuidedTourDecorator(ticket);     break;
                case "cafeteriavoucher":ticket = new CafeteriaVoucherDecorator(ticket); break;
                case "viplounge":       ticket = new VIPLoungeDecorator(ticket);      break;
                default: System.out.println("[Decorator] Unknown add-on ignored: " + addOn);
            }
        }

        System.out.println("[Decorator] Built ticket: " + ticket.getDescription());
        System.out.println("[Decorator] Final Price:  ₹" + ticket.getPrice());
        return ticket;
    }
}
