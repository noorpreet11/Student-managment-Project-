public class StaffMember extends Person {
    private int staffId;
    private MaintenanceCategory workCategory;
    private boolean available;

    public StaffMember(int staffId, String staffName, MaintenanceCategory workCategory,
                       String contactNumber, boolean available) {
        super(staffName, contactNumber);
        this.staffId = staffId;
        this.workCategory = workCategory;
        this.available = available;
    }

    public int getStaffId() { return staffId; }
    public void setStaffId(int staffId) { this.staffId = staffId; }
    public String getStaffName() { return name; }
    public MaintenanceCategory getWorkCategory() { return workCategory; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return String.format("%-4d %-18s %-12s %s", staffId, name,
                workCategory.getCategoryName(), available ? "Available" : "Busy");
    }
}
