package patterns.structural;

import api.MuseumDataAPI;

/**
 * STRUCTURAL PATTERN 3: ADAPTER
 *
 * Problem: The museum system uses its own internal payment interface (recordPayment),
 * but must also integrate with third-party payment gateways (Razorpay, PayPal) that
 * have completely different method signatures and return types.
 *
 * Solution: An Adapter wraps each third-party gateway to match the museum's
 * IPaymentGateway interface. The TicketController only ever talks to IPaymentGateway —
 * it doesn't know which underlying gateway is being used.
 *
 * MVC Role: Used by TicketController when processing payments. The actual gateway
 * can be swapped without changing controller code.
 */
public class PaymentGatewayAdapter {

    // ── Target Interface (what the museum system expects) ────────────────────

    public interface IPaymentGateway {
        boolean processPayment(String ticketID, double amount, String currency);
        String  getGatewayName();
    }

    // ── Adaptee 1: Simulated Razorpay SDK ────────────────────────────────────

    /**
     * This simulates a third-party Razorpay class we don't control.
     * It has its own method names and return types.
     */
    public static class RazorpaySDK {
        public int chargeInPaise(String orderId, long paiseAmount) {
            System.out.println("[RazorpaySDK] Charging " + paiseAmount + " paise for order " + orderId);
            return 200; // HTTP 200 = success in their SDK
        }
        public String getTransactionRef() {
            return "RZP-" + System.currentTimeMillis();
        }
    }

    /** Adapter: wraps RazorpaySDK to implement IPaymentGateway. */
    public static class RazorpayAdapter implements IPaymentGateway {
        private final RazorpaySDK razorpay;

        public RazorpayAdapter() {
            this.razorpay = new RazorpaySDK();
        }

        @Override
        public boolean processPayment(String ticketID, double amount, String currency) {
            // Adapter converts rupees → paise (Razorpay works in paise)
            long paiseAmount = (long)(amount * 100);
            int statusCode   = razorpay.chargeInPaise(ticketID, paiseAmount);
            System.out.println("[RazorpayAdapter] Transaction Ref: " + razorpay.getTransactionRef());
            return statusCode == 200;
        }

        @Override public String getGatewayName() { return "Razorpay"; }
    }

    // ── Adaptee 2: Simulated PayPal SDK ──────────────────────────────────────

    /**
     * Simulated PayPal third-party class with different method signatures.
     */
    public static class PayPalSDK {
        public String executePayment(String invoiceRef, double usdAmount) {
            System.out.println("[PayPalSDK] Processing USD $" + usdAmount
                + " for invoice " + invoiceRef);
            return "APPROVED"; // PayPal returns string status
        }
    }

    /** Adapter: wraps PayPalSDK to implement IPaymentGateway. */
    public static class PayPalAdapter implements IPaymentGateway {
        private final PayPalSDK paypal;
        private static final double USD_CONVERSION = 0.012; // 1 INR ≈ 0.012 USD

        public PayPalAdapter() {
            this.paypal = new PayPalSDK();
        }

        @Override
        public boolean processPayment(String ticketID, double amount, String currency) {
            // Adapter converts INR → USD for PayPal
            double usdAmount = amount * USD_CONVERSION;
            String result    = paypal.executePayment("INV-" + ticketID, usdAmount);
            System.out.println("[PayPalAdapter] PayPal result: " + result);
            return "APPROVED".equals(result);
        }

        @Override public String getGatewayName() { return "PayPal"; }
    }

    // ── Internal Adapter (wraps MuseumDataAPI.recordPayment) ─────────────────

    /**
     * Wraps the existing MuseumDataAPI.recordPayment() into the same IPaymentGateway
     * interface so internal and external gateways are interchangeable.
     */
    public static class InternalPaymentAdapter implements IPaymentGateway {
        private final MuseumDataAPI api;

        public InternalPaymentAdapter(MuseumDataAPI api) {
            this.api = api;
        }

        @Override
        public boolean processPayment(String ticketID, double amount, String currency) {
            System.out.println("[InternalPaymentAdapter] Using internal payment system.");
            String paymentID = api.recordPayment(ticketID, amount, currency);
            return paymentID != null;
        }

        @Override public String getGatewayName() { return "Internal (Cash/Card)"; }
    }

    // ── Payment Processor (used by TicketController) ─────────────────────────

    /**
     * PaymentProcessor holds an IPaymentGateway reference. The gateway can be
     * switched at runtime (e.g., if Razorpay goes down, fallback to PayPal).
     */
    public static class PaymentProcessor {
        private IPaymentGateway gateway;

        public PaymentProcessor(IPaymentGateway gateway) {
            this.gateway = gateway;
            System.out.println("[Adapter] PaymentProcessor using: " + gateway.getGatewayName());
        }

        public void setGateway(IPaymentGateway gateway) {
            System.out.println("[Adapter] Switching gateway to: " + gateway.getGatewayName());
            this.gateway = gateway;
        }

        public boolean charge(String ticketID, double amount, String currency) {
            System.out.println("[Adapter] Charging ₹" + amount + " via " + gateway.getGatewayName());
            boolean success = gateway.processPayment(ticketID, amount, currency);
            if (success) {
                System.out.println("[Adapter] ✅ Payment successful via " + gateway.getGatewayName());
            } else {
                System.out.println("[Adapter] ❌ Payment failed via " + gateway.getGatewayName());
            }
            return success;
        }
    }
}
