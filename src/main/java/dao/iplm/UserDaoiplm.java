package dao.iplm;

import dao.UserDao;
import model.User;
import util.DBUtility;
import util.PasswordUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserDaoiplm implements UserDao {

    private final DBUtility dbUtility = DBUtility.getInstance();

    @Override
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE deleted_at IS NULL";

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                User user = mapResultSetToUser(rs);
                users.add(user);
            }

        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách người dùng: " + e.getMessage());
            e.printStackTrace();
        }

        return users;
    }

    @Override
    public boolean addUser(User user) {
        String sql = "INSERT INTO users (username, password_hash, fullname, email, phone, department, role, is_active, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setString(3, user.getFullName());
            pstmt.setString(4, user.getEmail());
            pstmt.setString(5, user.getPhone());
            pstmt.setString(6, user.getDepartment());
            pstmt.setString(7, user.getRole());
            pstmt.setBoolean(8, user.getActive() != null ? user.getActive() : true);
            pstmt.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi thêm người dùng: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET fullname = ?, email = ?, phone = ?, department = ?, role = ?, " +
                "is_active = ?, updated_at = ? WHERE id = ? AND deleted_at IS NULL";

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getFullName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPhone());
            pstmt.setString(4, user.getDepartment());
            pstmt.setString(5, user.getRole());
            pstmt.setBoolean(6, user.getActive() != null ? user.getActive() : true);
            pstmt.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setInt(8, user.getId());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật người dùng: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteUser(int id) {
        String sql = "UPDATE users SET deleted_at = ? WHERE id = ? AND deleted_at IS NULL";

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setInt(2, id);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi xóa người dùng: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean findUserByName(String keyword) {
        String sql = "SELECT COUNT(*) FROM users WHERE (username LIKE ? OR fullname LIKE ?) AND deleted_at IS NULL";

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi tìm kiếm người dùng: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ? AND deleted_at IS NULL";

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi lấy user theo ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("fullname"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setDepartment(rs.getString("department"));
        user.setRole(rs.getString("role"));
        user.setActive(rs.getBoolean("is_active"));

        Timestamp createdTs = rs.getTimestamp("created_at");
        if (createdTs != null) user.setCreatedAt(createdTs.toLocalDateTime());

        Timestamp deletedTs = rs.getTimestamp("deleted_at");
        if (deletedTs != null) user.setDeletedAt(deletedTs.toLocalDateTime());

        Timestamp updatedTs = rs.getTimestamp("updated_at");
        if (updatedTs != null) user.setUpdated_at(updatedTs.toLocalDateTime());

        return user;
    }

    @Override
    public User login(String username, String password) {

        String sql = "SELECT * FROM users WHERE username = ? AND deleted_at IS NULL";

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String hash = rs.getString("password_hash");

                if (PasswordUtil.checkPassword(password, hash)) {
                    return mapResultSetToUser(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi login: " + e.getMessage());
        }

        return null;
    }

    @Override
    public List<User> getSupportStaff() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'support' AND deleted_at IS NULL";

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToUser(rs));
            }

        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách Support Staff: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }
}