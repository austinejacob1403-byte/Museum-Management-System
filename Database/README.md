# Database API Usage Guide

This folder contains a lightweight Java data access API for the museum database.

- [MuseumDatabaseInit.java](MuseumDatabaseInit.java) creates all required tables in SQLite.
- [MuseumDataAPI.java](MuseumDataAPI.java) provides Java methods that map to endpoint-style operations.

## 1. What This API Is

The methods in [MuseumDataAPI.java](MuseumDataAPI.java) are plain Java methods, not an HTTP server.
They are written so your other Java code can call them directly using endpoint-like naming and behavior.

Example:

- Endpoint idea: POST /api/patrons
- Java call: createPatron(name, ageGroup, accessibilityNeeds)

## 2. Prerequisites

1. Java 8+.
2. SQLite JDBC driver available on your classpath.
3. Working directory points to the project root so the database file path jdbc:sqlite:museum.db resolves correctly.

## 3. Initialize the Database Once

Before using API methods, create tables first:

```java
public class App {
    public static void main(String[] args) {
        MuseumDatabaseInit.initializeDatabase();
    }
}
```

## 4. Use the API in Other Java Code

Create an instance and call methods:

```java
public class App {
    public static void main(String[] args) {
        // 1) Ensure schema exists
        MuseumDatabaseInit.initializeDatabase();

        // 2) Use data API
        MuseumDataAPI api = new MuseumDataAPI();

        String patronId = api.createPatron("Aanya", "Adult", "Wheelchair Access");
        String policyId = api.createPricingPolicy("Summer", 500.0, 0.10, "SUMMER10");
        String ticketId = api.issueTicket(patronId, policyId, "General", 450.0, "2026-04-15");

        api.recordPayment(ticketId, 450.0, "Card");
        api.getTicketDetails(ticketId);
    }
}
```

## 5. Return Types and Error Handling

Most create methods return a generated ID string:

- PAT-... for patrons
- TKT-... for tickets
- EMP-... for employees

If an operation fails, methods typically:

1. Print an error to console.
2. Return null for String-returning methods, or false for boolean methods.

Recommended usage pattern:

```java
String eventId = api.createEvent(venueId, "Ancient Art Talk", "2026-05-20", 120, "Guest lecture");
if (eventId == null) {
    // handle error path in your app
}
```

## 6. Endpoint Mapping Reference

The table below maps endpoint intent to Java method calls in [MuseumDataAPI.java](MuseumDataAPI.java).

### Patron and Ticketing

| Endpoint Style | Java Method |
|---|---|
| POST /api/patrons | createPatron(String name, String ageGroup, String accessibilityNeeds) |
| POST /api/pricing-policies | createPricingPolicy(String season, double basePrice, double discountRate, String promoCode) |
| POST /api/tickets/purchase | issueTicket(String patronID, String policyID, String ticketType, double price, String validDate) |
| POST /api/payments | recordPayment(String ticketID, double amount, String paymentMethod) |
| GET /api/tickets/{ticketID} | getTicketDetails(String ticketID) |
| POST /api/tickets/{ticketID}/validate | validateTicketAtGate(String ticketID, String gateID) |
| POST /api/visit-sessions/start | startVisitSession(String patronID, String currentSection) |
| PATCH /api/visit-sessions/{sessionID}/end | endVisitSession(String sessionID) |

### Parking

| Endpoint Style | Java Method |
|---|---|
| POST /api/vehicles | registerVehicle(String patronID, String vehicleType, String licenseNumber) |
| PATCH /api/parking-slots/{slotID}/assign | assignParkingSlot(String slotID, String vehicleID) |
| POST /api/parking-tickets/start | createParkingTicket() |
| PATCH /api/parking-tickets/{parkingTicketID}/close | closeParkingTicket(String parkingTicketID, int freeMinutes, double penaltyPerExtraHour) |

### Exhibits and Artefacts

| Endpoint Style | Java Method |
|---|---|
| POST /api/exhibits | createExhibit(String name, String theme, String timePeriod, String culturalSignificance, String riskLevel) |
| POST /api/artefacts | addArtefact(String exhibitID, String name, String description, String origin, double estimatedValue) |
| PATCH /api/artefacts/{artefactID}/location | updateArtefactLocation(String artefactID, String newLocation) |
| POST /api/artefacts/{artefactID}/documents | addArtefactDocument(String artefactID, String imageURL, String scan3DLink, String legalDoc, String insuranceDoc) |
| POST /api/artefacts/{artefactID}/tracking | createArtefactTracking(String artefactID, String currentLocation, String condition) |
| POST /api/artefacts/{artefactID}/condition | recordConditionUpdate(String artefactID, String conditionStatus, String restorationNotes) |
| POST /api/artefacts/{artefactID}/environment | recordEnvironmentData(String artefactID, double temperature, double humidity) |
| POST /api/artefacts/{artefactID}/audit | createAuditLog(String artefactID, String action, String verifiedBy) |

### Events

| Endpoint Style | Java Method |
|---|---|
| POST /api/venues | createVenue(String hallName, int maxCapacity) |
| POST /api/events | createEvent(String venueID, String eventName, String eventDate, int capacity, String description) |
| POST /api/events/{eventID}/tickets | createEventTicket(String eventID, double price) |
| POST /api/events/{eventID}/feedback | submitEventFeedback(String eventID, int rating, String comments) |

### Staff and Security

| Endpoint Style | Java Method |
|---|---|
| POST /api/roles | createRole(String roleName, String permissions) |
| POST /api/employees | createEmployee(String roleID, String name, String department, String shiftTiming) |
| POST /api/security/credentials | createLoginCredentials(String username, String employeeID, String passwordHash, String biometricID, String rfidTag) |
| POST /api/attendance/login | markAttendanceLogin(String employeeID) |
| PATCH /api/attendance/{attendanceID}/logout | markAttendanceLogout(String attendanceID) |
| POST /api/cameras | createCamera(String location, String status) |
| POST /api/incidents | createIncident(String cameraID, String employeeID, String incidentType, String severity, String description) |

## 7. Suggested Call Order for Common Flows

### Ticket purchase flow

1. createPatron(...)
2. createPricingPolicy(...)
3. issueTicket(...)
4. recordPayment(...)
5. validateTicketAtGate(...)

### Artefact tracking flow

1. createExhibit(...)
2. addArtefact(...)
3. createArtefactTracking(...)
4. updateArtefactLocation(...)
5. recordConditionUpdate(...)
6. recordEnvironmentData(...)
7. createAuditLog(...)

## 8. Notes

- IDs are generated inside API methods using UUID fragments.
- All data access uses direct JDBC calls.
- A few methods use transactions to keep related writes consistent.
