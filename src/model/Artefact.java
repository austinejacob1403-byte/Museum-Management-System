package model;

public class Artefact {
    private String artefactID;
    private String exhibitID;
    private String name;
    private String description;
    private String origin;
    private double estimatedValue;
    private String ownershipStatus;
    private String securityLevel;

    private Artefact() {}

    public String getArtefactID()      { return artefactID; }
    public String getExhibitID()       { return exhibitID; }
    public String getName()            { return name; }
    public String getDescription()     { return description; }
    public String getOrigin()          { return origin; }
    public double getEstimatedValue()  { return estimatedValue; }
    public String getOwnershipStatus() { return ownershipStatus; }
    public String getSecurityLevel()   { return securityLevel; }

    @Override
    public String toString() {
        return "[Artefact] ID=" + artefactID + ", Name=" + name + ", Origin=" + origin
                + ", Value=" + estimatedValue + ", Security=" + securityLevel;
    }

    /** CREATIONAL PATTERN 3: BUILDER */
    public static class Builder {
        private Artefact artefact = new Artefact();

        public Builder artefactID(String id)          { artefact.artefactID = id;          return this; }
        public Builder exhibitID(String id)           { artefact.exhibitID = id;           return this; }
        public Builder name(String name)              { artefact.name = name;              return this; }
        public Builder description(String desc)       { artefact.description = desc;       return this; }
        public Builder origin(String origin)          { artefact.origin = origin;          return this; }
        public Builder estimatedValue(double value)   { artefact.estimatedValue = value;   return this; }
        public Builder ownershipStatus(String status) { artefact.ownershipStatus = status; return this; }
        public Builder securityLevel(String level)    { artefact.securityLevel = level;    return this; }

        public Artefact build() {
            if (artefact.name == null || artefact.exhibitID == null) {
                throw new IllegalStateException("Artefact must have a name and exhibitID.");
            }
            if (artefact.ownershipStatus == null) artefact.ownershipStatus = "Owned";
            if (artefact.securityLevel == null)   artefact.securityLevel   = "Medium";
            System.out.println("[Builder] Artefact built: " + artefact.name);
            return artefact;
        }
    }
}
