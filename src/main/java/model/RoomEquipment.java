package model;

public class RoomEquipment {
    private int roomId;
    private int equipmentId;
    private int quantity;
    private boolean status;

    public RoomEquipment() {
    }

    public RoomEquipment(int roomId, int equipmentId, int quantity, boolean status) {
        this.roomId = roomId;
        this.equipmentId = equipmentId;
        this.quantity = quantity;
        this.status = status;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public void displayInfo() {
        System.out.println("| RoomId: " + roomId + " | Equipment: " + equipmentId + " | Quantity: " + quantity + " | Status: " + status);
    }
}
