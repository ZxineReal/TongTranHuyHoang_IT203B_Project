package dao;

import model.Room;

import java.time.LocalDateTime;
import java.util.List;

public interface RoomDao {
    List<Room> getAllActiveRooms();
    List<Room> getAvailableRooms(LocalDateTime startTime, LocalDateTime endTime);
    Room getRoomById(int id);
    boolean addRoom(Room room);
    boolean updateRoom(Room room);
    boolean softDeleteRoom(int id);
}