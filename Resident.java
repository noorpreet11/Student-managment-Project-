public class Resident extends Person {
    private int residentId;
    private String rollNumber;
    private Room room;

    public Resident(int residentId, String studentName, String rollNumber,
                    Room room, String contactNumber) {
        super(studentName, contactNumber);
        this.residentId = residentId;
        this.rollNumber = rollNumber;
        this.room = room;
    }

    public int getResidentId() { return residentId; }
    public void setResidentId(int residentId) { this.residentId = residentId; }
    public String getStudentName() { return name; }
    public String getRollNumber() { return rollNumber; }
    public Room getRoom() { return room; }

    @Override
    public String toString() {
        return String.format("%-4d %-25s Roll %-12s Room %s",
                residentId, name, rollNumber, room.getRoomNumber());
    }
}
