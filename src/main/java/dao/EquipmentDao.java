package dao;

import model.Equipment;
import java.util.List;

public interface EquipmentDao {
    List<Equipment> getAllActiveEquipment();
    Equipment getEquipmentById(int id);
    boolean addEquipment(Equipment equipment);
    boolean updateEquipment(Equipment equipment);
    boolean softDeleteEquipment(int id);
}