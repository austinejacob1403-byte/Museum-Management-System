package model;

public class Incident {
    private String incidentID;
    private String cameraID;
    private String employeeID;
    private String incidentType;
    private String severity;
    private String description;
    private String timestamp;

    public Incident(String incidentID, String cameraID, String employeeID,
                    String incidentType, String severity, String description, String timestamp) {
        this.incidentID   = incidentID;
        this.cameraID     = cameraID;
        this.employeeID   = employeeID;
        this.incidentType = incidentType;
        this.severity     = severity;
        this.description  = description;
        this.timestamp    = timestamp;
    }

    public String getIncidentID()   { return incidentID; }
    public String getCameraID()     { return cameraID; }
    public String getEmployeeID()   { return employeeID; }
    public String getIncidentType() { return incidentType; }
    public String getSeverity()     { return severity; }
    public String getDescription()  { return description; }
    public String getTimestamp()    { return timestamp; }

    @Override
    public String toString() {
        return "[Incident] ID=" + incidentID + ", Type=" + incidentType
                + ", Severity=" + severity + ", Time=" + timestamp;
    }
}
