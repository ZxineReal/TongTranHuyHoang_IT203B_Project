package service;

import dao.RoomEquipmentDao;
import dao.iplm.RoomEquipmentDaoiplm;
import model.Equipment;

import java.util.List;

public class RoomEquipmentService {

    private final RoomEquipmentDao dao = new RoomEquipmentDaoiplm();

    public boolean addEquipmentToRoom(int roomId, int equipmentId, int quantity) {

        if (roomId <= 0 || equipmentId <= 0 || quantity <= 0) {
            return false;
        }

        return dao.addEquipmentToRoom(roomId, equipmentId, quantity);
    }

    public boolean removeEquipmentFromRoom(int roomId, int equipmentId, int quantity) {
        if (roomId <= 0 || equipmentId <= 0 || quantity <= 0) return false;
        return dao.removeEquipmentFromRoom(roomId, equipmentId, quantity);
    }

    public List<Equipment> getEquipmentByRoom(int roomId) {
        if (roomId <= 0) return null;
        return dao.getEquipmentByRoomId(roomId);
    }
}