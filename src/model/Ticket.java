package model;

public class Ticket {
    private String ticketID;
    private String patronID;
    private String policyID;
    private String ticketType;
    private double price;
    private String validDate;
    private String status;

    public Ticket(String ticketID, String patronID, String policyID,
                  String ticketType, double price, String validDate, String status) {
        this.ticketID   = ticketID;
        this.patronID   = patronID;
        this.policyID   = policyID;
        this.ticketType = ticketType;
        this.price      = price;
        this.validDate  = validDate;
        this.status     = status;
    }

    public String getTicketID()   { return ticketID; }
    public String getPatronID()   { return patronID; }
    public String getPolicyID()   { return policyID; }
    public String getTicketType() { return ticketType; }
    public double getPrice()      { return price; }
    public String getValidDate()  { return validDate; }
    public String getStatus()     { return status; }

    @Override
    public String toString() {
        return "[Ticket] ID=" + ticketID + ", Type=" + ticketType
                + ", Price=" + price + ", Valid=" + validDate + ", Status=" + status;
    }
}
