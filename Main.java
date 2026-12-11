import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    private static final RoomDAO roomDAO = new RoomDAO();
    private static final ResidentDAO residentDAO = new ResidentDAO();
    private static final CategoryDAO categoryDAO = new CategoryDAO();
    private static final StaffDAO staffDAO = new StaffDAO();
    private static final ComplaintDAO complaintDAO = new ComplaintDAO();

    private static final ComplaintService complaintService =
            new ComplaintService(complaintDAO, residentDAO, categoryDAO, staffDAO);
    private static final AssignmentService assignmentService =
            new AssignmentService(staffDAO, complaintDAO);
    private static final ReportService reportService = new ReportService();

    public static void main(String[] args) {
        // Check the database connection once at startup
        try (var con = DBConnection.getConnection()) {
            System.out.println("Connected to database.");
        } catch (SQLException e) {
            System.out.println("Could not connect to database: " + e.getMessage());
            System.out.println("Check URL/USER/PASSWORD in DBConnection.java and that MySQL is running.");
            return;
        }

        while (true) {
            System.out.println("\n===== Hostel Maintenance Request Hub =====");
            System.out.println("1. Register room");
            System.out.println("2. Register resident");
            System.out.println("3. Register maintenance category");
            System.out.println("4. Register staff member");
            System.out.println("5. Submit complaint");
            System.out.println("6. Assign complaint to staff");
            System.out.println("7. Update complaint status");
            System.out.println("8. View reports");
            System.out.println("9. View rooms / residents / categories / staff");
            System.out.println("0. Exit");

            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1: registerRoom(); break;
                    case 2: registerResident(); break;
                    case 3: registerCategory(); break;
                    case 4: registerStaff(); break;
                    case 5: submitComplaint(); break;
                    case 6: assignComplaint(); break;
                    case 7: updateStatus(); break;
                    case 8: reportsMenu(); break;
                    case 9: viewMasterData(); break;
                    case 0: System.out.println("Goodbye!"); return;
                    default: System.out.println("Invalid choice, try again.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    // ---------- Menu actions ----------

    private static void registerRoom() throws SQLException {
        String number = readText("Room number (e.g. A-101): ");
        String block = readText("Block name: ");
        int floor = readInt("Floor number: ");
        int capacity = readInt("Capacity: ");
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        Room room = new Room(0, number, block, floor, capacity);
        roomDAO.insert(room);
        System.out.println("Room registered with ID " + room.getRoomId());
    }

    private static void registerResident() throws SQLException {
        String name = readText("Student name: ");
        String roll = readText("Roll number: ");
        printList("Rooms", roomDAO.findAll());
        Room room = roomDAO.findById(readInt("Room ID: "));
        if (room == null) throw new IllegalArgumentException("Room not found");
        String contact = readText("Contact number: ");
        Resident r = new Resident(0, name, roll, room, contact);
        residentDAO.insert(r);
        System.out.println("Resident registered with ID " + r.getResidentId());
    }

    private static void registerCategory() throws SQLException {
        String name = readText("Category name (e.g. Electrical): ");
        String desc = readOptional("Description: ");
        MaintenanceCategory c = new MaintenanceCategory(0, name, desc);
        categoryDAO.insert(c);
        System.out.println("Category registered with ID " + c.getCategoryId());
    }

    private static void registerStaff() throws SQLException {
        String name = readText("Staff name: ");
        printList("Categories", categoryDAO.findAll());
        MaintenanceCategory cat = categoryDAO.findById(readInt("Work category ID: "));
        if (cat == null) throw new IllegalArgumentException("Category not found");
        String contact = readText("Contact number: ");
        StaffMember s = new StaffMember(0, name, cat, contact, true);
        staffDAO.insert(s);
        System.out.println("Staff registered with ID " + s.getStaffId());
    }

    private static void submitComplaint() throws SQLException {
        String roll = readText("Your roll number: ");
        printList("Categories", categoryDAO.findAll());
        int categoryId = readInt("Category ID: ");
        String priority = readText("Priority (Low/Medium/High): ");
        while (!complaintService.isValidPriority(priority)) {
            System.out.println("Priority must be Low, Medium or High.");
            priority = readText("Priority (Low/Medium/High): ");
        }
        String desc = readText("Describe the issue: ");
        Complaint c = complaintService.submitComplaint(roll, categoryId, priority, desc);
        System.out.println("Complaint #" + c.getComplaintId() + " submitted for room "
                + c.getRoom().getRoomNumber() + ". Status: " + c.getStatus());

        // Try to assign straight away
        StaffMember staff = assignmentService.assignComplaint(c.getComplaintId());
        if (staff != null) {
            System.out.println("Assigned to " + staff.getStaffName() + ". Status: Assigned");
        } else {
            System.out.println("No available staff for this category right now. Complaint stays Pending.");
        }
    }

    private static void assignComplaint() throws SQLException {
        int id = readInt("Complaint ID: ");
        StaffMember staff = assignmentService.assignComplaint(id);
        if (staff != null) {
            System.out.println("Complaint #" + id + " assigned to " + staff.getStaffName());
        } else {
            System.out.println("No available staff with a matching category. Complaint stays Pending.");
        }
    }

    private static void updateStatus() throws SQLException {
        int id = readInt("Complaint ID: ");
        System.out.println("1. In Progress   2. Resolved");
        int s = readInt("New status: ");
        String status = (s == 1) ? Complaint.IN_PROGRESS : (s == 2) ? Complaint.RESOLVED : "";
        Complaint c = complaintService.updateStatus(id, status);
        System.out.println("Complaint #" + id + " is now " + c.getStatus());
    }

    private static void reportsMenu() throws SQLException {
        System.out.println("1. All complaints");
        System.out.println("2. Room-wise report");
        System.out.println("3. Priority-wise report");
        System.out.println("4. Unresolved complaints");
        int choice = readInt("Choose report: ");

        List<Complaint> all = complaintDAO.findAll();
        Report report;
        switch (choice) {
            case 1:
                System.out.println("\n--- All complaints ---");
                Report.printList(all);
                return;
            case 2:
                printList("Rooms", roomDAO.findAll());
                Room room = roomDAO.findById(readInt("Room ID: "));
                if (room == null) throw new IllegalArgumentException("Room not found");
                report = new RoomWiseReport(reportService, room);
                break;
            case 3: report = new PriorityWiseReport(reportService); break;
            case 4: report = new UnresolvedReport(reportService); break;
            default: System.out.println("Invalid report choice."); return;
        }
        report.generate(all); // runtime polymorphism
    }

    private static void viewMasterData() throws SQLException {
        printList("Rooms", roomDAO.findAll());
        printList("Residents", residentDAO.findAll());
        printList("Categories", categoryDAO.findAll());
        printList("Staff", staffDAO.findAll());
    }

    // ---------- Input helpers ----------

    private static void printList(String title, List<?> items) {
        System.out.println("\n--- " + title + " ---");
        if (items.isEmpty()) System.out.println("  (none)");
        items.forEach(System.out::println);
    }

    private static String readOptional(String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) System.exit(0);
        return sc.nextLine().trim();
    }

    private static String readText(String prompt) {
        while (true) {
            String value = readOptional(prompt);
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            String value = readOptional(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
