package dao.iplm;

import dao.RoomEquipmentDao;
import model.Equipment;
import util.DBUtility;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class RoomEquipmentDaoiplm implements RoomEquipmentDao {

    private final DBUtility db = DBUtility.getInstance();

    @Override
    public boolean addEquipmentToRoom(int roomId, int equipmentId, int quantity) {

        String sql = """
                INSERT INTO room_equipment (room_id, equipment_id, quantity, status)
                VALUES (?, ?, ?, true)
                """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ps.setInt(2, equipmentId);
            ps.setInt(3, quantity);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            System.out.println("Lỗi thêm thiết bị vào phòng: " + e.getMessage());
        }

        return false;
    }

    @Override
    public boolean removeEquipmentFromRoom(int roomId, int equipmentId, int quantity) {

        String getSql = "SELECT quantity FROM room_equipment WHERE room_id = ? AND equipment_id = ?";
        String updateSql = "UPDATE room_equipment SET quantity = quantity - ? WHERE room_id = ? AND equipment_id = ?";
        String deleteSql = "DELETE FROM room_equipment WHERE room_id = ? AND equipment_id = ?";

        try (Connection conn = db.getConnection()) {

            try (PreparedStatement ps = conn.prepareStatement(getSql)) {
                ps.setInt(1, roomId);
                ps.setInt(2, equipmentId);

                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    System.out.println("Không tồn tại thiết bị trong phòng!");
                    return false;
                }

                int currentQty = rs.getInt("quantity");

                if (quantity > currentQty) {
                    System.out.println("Số lượng xóa vượt quá!");
                    return false;
                }

                if (quantity == currentQty) {
                    try (PreparedStatement psDel = conn.prepareStatement(deleteSql)) {
                        psDel.setInt(1, roomId);
                        psDel.setInt(2, equipmentId);
                        return psDel.executeUpdate() > 0;
                    }
                }

                try (PreparedStatement psUp = conn.prepareStatement(updateSql)) {
                    psUp.setInt(1, quantity);
                    psUp.setInt(2, roomId);
                    psUp.setInt(3, equipmentId);
                    return psUp.executeUpdate() > 0;
                }
            }

        } catch (Exception e) {
            System.out.println("Lỗi xóa thiết bị khỏi phòng: " + e.getMessage());
        }

        return false;
    }

    @Override
    public List<Equipment> getEquipmentByRoomId(int roomId) {
        List<Equipment> list = new ArrayList<>();

        String sql = """
            SELECT e.id, e.equipment_name, e.status, e.description, re.quantity
            FROM room_equipment re
            JOIN equipment e ON re.equipment_id = e.id
            WHERE re.room_id = ?
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Equipment e = new Equipment();
                e.setId(rs.getInt("id"));
                e.setEquipmentName(rs.getString("equipment_name"));
                e.setStatus(rs.getString("status"));
                e.setDescription(rs.getString("description"));

                e.setAvailableQuantity(rs.getInt("quantity"));

                list.add(e);
            }

        } catch (Exception e) {
            System.out.println("Lỗi lấy thiết bị theo phòng: " + e.getMessage());
        }

        return list;
    }
}