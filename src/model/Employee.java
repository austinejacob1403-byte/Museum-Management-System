package model;

public class Employee {
    private String employeeID;
    private String roleID;
    private String name;
    private String department;
    private String shiftTiming;

    public Employee(String employeeID, String roleID, String name,
                    String department, String shiftTiming) {
        this.employeeID  = employeeID;
        this.roleID      = roleID;
        this.name        = name;
        this.department  = department;
        this.shiftTiming = shiftTiming;
    }

    public String getEmployeeID()  { return employeeID; }
    public String getRoleID()      { return roleID; }
    public String getName()        { return name; }
    public String getDepartment()  { return department; }
    public String getShiftTiming() { return shiftTiming; }

    @Override
    public String toString() {
        return "[Employee] ID=" + employeeID + ", Name=" + name
                + ", Dept=" + department + ", Shift=" + shiftTiming;
    }
}
