package service;

import dao.EquipmentDao;
import dao.iplm.EquipmentDaoiplm;
import model.Equipment;

import java.util.List;

public class EquipmentService {

    private final EquipmentDao dao = new EquipmentDaoiplm();

    public List<Equipment> getAll() {
        return dao.getAllActiveEquipment();
    }

    public Equipment findById(int id) {
        if (id <= 0) return null;
        return dao.getEquipmentById(id);
    }

    public boolean add(Equipment e) {
        if (e == null || e.getEquipmentName() == null || e.getAvailableQuantity() < 0)
            return false;
        return dao.addEquipment(e);
    }

    public boolean update(Equipment e) {
        if (e == null || e.getId() <= 0) return false;
        return dao.updateEquipment(e);
    }

    public boolean delete(int id) {
        if (id <= 0) return false;
        return dao.softDeleteEquipment(id);
    }
}