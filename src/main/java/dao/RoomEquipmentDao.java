package dao;

import model.Equipment;

import java.util.List;

public interface RoomEquipmentDao {
    boolean addEquipmentToRoom(int roomId, int equipmentId, int quantity);
    boolean removeEquipmentFromRoom(int roomId, int equipmentId, int quantity);
    List<Equipment> getEquipmentByRoomId(int roomId);
}