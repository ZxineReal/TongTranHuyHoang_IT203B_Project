package service;

import dao.RoomDao;
import dao.iplm.RoomDaoiplm;
import model.Room;

import java.time.LocalDateTime;
import java.util.List;

public class RoomService {

    private final RoomDao roomDao;

    public RoomService() {
        this.roomDao = new RoomDaoiplm();
    }

    public List<Room> getAllActiveRooms() {
        return roomDao.getAllActiveRooms();
    }

    public List<Room> getAvailableRooms(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return roomDao.getAllActiveRooms();
        }
        return roomDao.getAvailableRooms(startTime, endTime);
    }

    public Room getRoomById(int id) {
        if (id <= 0) return null;
        return roomDao.getRoomById(id);
    }

    public boolean addRoom(Room room) {
        if (room == null || room.getRoomName() == null || room.getCapacity() <= 0) {
            return false;
        }
        return roomDao.addRoom(room);
    }

    public boolean updateRoom(Room room) {
        if (room == null || room.getId() <= 0) {
            return false;
        }
        return roomDao.updateRoom(room);
    }

    public boolean softDeleteRoom(int id) {
        if (id <= 0) return false;
        return roomDao.softDeleteRoom(id);
    }
}