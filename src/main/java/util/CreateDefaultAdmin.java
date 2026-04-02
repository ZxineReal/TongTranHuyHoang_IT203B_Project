package util;

import util.DBUtility;
import util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CreateDefaultAdmin {

    public static void main(String[] args) {
        createAdminAccount();
    }

    public static void createAdminAccount() {
        String username = "admin";
        String plainPassword = "admin123";
        String fullname = "Administrator";
        String email = "admin@company.com";
        String phone = "0123456789";
        String department = "IT";
        String role = "admin";

        String hashedPassword = PasswordUtil.hashPassword(plainPassword);

        String sql = "INSERT INTO users (username, password_hash, fullname, role, email, phone, department, is_active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            pstmt.setString(3, fullname);
            pstmt.setString(4, role);
            pstmt.setString(5, email);
            pstmt.setString(6, phone);
            pstmt.setString(7, department);
            pstmt.setBoolean(8, true);

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                System.out.println("Tạo tài khoản Admin thành công!");
                System.out.println("Username : " + username);
                System.out.println("Password : " + plainPassword);
                System.out.println("Role     : " + role);
            } else {
                System.out.println("Không tạo được tài khoản Admin.");
            }

        } catch (SQLException e) {
            // Nếu user đã tồn tại, thông báo
            if (e.getErrorCode() == 1062) {
                System.out.println("Tài khoản Admin đã tồn tại trong hệ thống!");
                System.out.println("Username: " + username);
                System.out.println("Password: " + plainPassword);
            } else {
                System.err.println("Lỗi khi tạo Admin: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}