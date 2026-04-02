package dao.iplm;

import dao.EquipmentDao;
import model.Equipment;
import util.DBUtility;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDaoiplm implements EquipmentDao {

    private final DBUtility db = DBUtility.getInstance();

    @Override
    public List<Equipment> getAllActiveEquipment() {
        List<Equipment> list = new ArrayList<>();
        String sql = "SELECT * FROM equipment WHERE is_active = true AND deleted_at IS NULL";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }

        } catch (Exception e) {
            System.out.println("Lỗi lấy danh sách thiết bị: " + e.getMessage());
        }

        return list;
    }

    @Override
    public Equipment getEquipmentById(int id) {
        String sql = "SELECT * FROM equipment WHERE id = ? AND deleted_at IS NULL";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) return map(rs);

        } catch (Exception e) {
            System.out.println("Lỗi tìm thiết bị: " + e.getMessage());
        }

        return null;
    }

    @Override
    public boolean addEquipment(Equipment e) {
        String sql = """
                INSERT INTO equipment (equipment_name, available_quantity, status, description, is_active, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, e.getEquipmentName());
            ps.setInt(2, e.getAvailableQuantity());
            ps.setString(3, e.getStatus());
            ps.setString(4, e.getDescription());
            ps.setBoolean(5, e.isIs_active());
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));

            return ps.executeUpdate() > 0;

        } catch (Exception ex) {
            System.out.println("Lỗi thêm thiết bị: " + ex.getMessage());
        }

        return false;
    }

    @Override
    public boolean updateEquipment(Equipment e) {
        String sql = """
                UPDATE equipment 
                SET equipment_name = ?, available_quantity = ?, status = ?, description = ?, is_active = ?, updated_at = ?
                WHERE id = ? AND deleted_at IS NULL
                """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, e.getEquipmentName());
            ps.setInt(2, e.getAvailableQuantity());
            ps.setString(3, e.getStatus());
            ps.setString(4, e.getDescription());
            ps.setBoolean(5, e.isIs_active());
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(7, e.getId());

            return ps.executeUpdate() > 0;

        } catch (Exception ex) {
            System.out.println("Lỗi update thiết bị: " + ex.getMessage());
        }

        return false;
    }

    @Override
    public boolean softDeleteEquipment(int id) {
        String sql = "UPDATE equipment SET deleted_at = ? WHERE id = ? AND deleted_at IS NULL";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            System.out.println("Lỗi xóa thiết bị: " + e.getMessage());
        }

        return false;
    }

    private Equipment map(ResultSet rs) throws SQLException {
        Equipment e = new Equipment();
        e.setId(rs.getInt("id"));
        e.setEquipmentName(rs.getString("equipment_name"));
        e.setAvailableQuantity(rs.getInt("available_quantity"));
        e.setStatus(rs.getString("status"));
        e.setDescription(rs.getString("description"));
        e.setIs_active(rs.getBoolean("is_active"));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) e.setCreatedAt(created.toLocalDateTime());

        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) e.setUpdatedAt(updated.toLocalDateTime());

        Timestamp deleted = rs.getTimestamp("deleted_at");
        if (deleted != null) e.setDeletedAt(deleted.toLocalDateTime());

        return e;
    }
}