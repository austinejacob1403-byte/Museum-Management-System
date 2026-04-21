package model;

public class Patron {
    private String patronID;
    private String name;
    private String ageGroup;
    private String accessibilityNeeds;

    public Patron(String patronID, String name, String ageGroup, String accessibilityNeeds) {
        this.patronID = patronID;
        this.name = name;
        this.ageGroup = ageGroup;
        this.accessibilityNeeds = accessibilityNeeds;
    }

    public String getPatronID()           { return patronID; }
    public String getName()               { return name; }
    public String getAgeGroup()           { return ageGroup; }
    public String getAccessibilityNeeds() { return accessibilityNeeds; }

    @Override
    public String toString() {
        return "[Patron] ID=" + patronID + ", Name=" + name + ", Age Group=" + ageGroup
                + ", Accessibility=" + accessibilityNeeds;
    }
}
