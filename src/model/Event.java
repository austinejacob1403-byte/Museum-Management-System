package model;

public class Event {
    private String eventID;
    private String venueID;
    private String eventName;
    private String eventDate;
    private int capacity;
    private String description;

    public Event(String eventID, String venueID, String eventName,
                 String eventDate, int capacity, String description) {
        this.eventID     = eventID;
        this.venueID     = venueID;
        this.eventName   = eventName;
        this.eventDate   = eventDate;
        this.capacity    = capacity;
        this.description = description;
    }

    public String getEventID()     { return eventID; }
    public String getVenueID()     { return venueID; }
    public String getEventName()   { return eventName; }
    public String getEventDate()   { return eventDate; }
    public int    getCapacity()    { return capacity; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return "[Event] ID=" + eventID + ", Name=" + eventName
                + ", Date=" + eventDate + ", Capacity=" + capacity;
    }
}
