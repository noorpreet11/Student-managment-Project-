public class Room {
    private int roomId;
    private String roomNumber;
    private String blockName;
    private int floorNumber;
    private int capacity;

    public Room(int roomId, String roomNumber, String blockName, int floorNumber, int capacity) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.blockName = blockName;
        this.floorNumber = floorNumber;
        this.capacity = capacity;
    }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    public String getRoomNumber() { return roomNumber; }
    public String getBlockName() { return blockName; }
    public int getFloorNumber() { return floorNumber; }
    public int getCapacity() { return capacity; }

    @Override
    public String toString() {
        return String.format("%-4d %-8s Block %-4s Floor %-3d Capacity %d",
                roomId, roomNumber, blockName, floorNumber, capacity);
    }
}
