package presentation;

import model.User;
import service.UserService;

import java.util.List;
import java.util.Scanner;

public class UserManagementMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final UserService userService = new UserService();

    public static void showMenu() {
        int choice;

        do {
            try {
                System.out.println("""
                        +--------------------------------------------------------+
                        |                    QUẢN LÝ NGƯỜI DÙNG                  |
                        +--------------------------------------------------------+
                        | 1. Hiển thị danh sách tất cả người dùng                |
                        | 2. Thêm Support Staff / Admin                          |
                        | 3. Cập nhật thông tin người dùng                       |
                        | 4. Xóa người dùng                                      |
                        | 0. Quay lại menu chính                                 |
                        +--------------------------------------------------------+
                        Lựa chọn của bạn:
                        """);

                choice = Integer.parseInt(sc.nextLine().trim());

                switch (choice) {
                    case 1:
                        displayAllUsers();
                        break;
                    case 2:
                        addSupportOrAdmin();
                        break;
                    case 3:
                        updateUser();
                        break;
                    case 4:
                        deleteUser();
                        break;
                    case 0:
                        System.out.println("Quay lại menu chính.");
                        return;
                    default:
                        System.out.println("Lựa chọn không hợp lệ!");
                }

                if (choice != 0) {
                    System.out.println("\nNhấn Enter để tiếp tục...");
                    sc.nextLine();
                }

            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số!");
            } catch (Exception e) {
                System.out.println("Có lỗi xảy ra: " + e.getMessage());
            }
        } while (true);
    }

    private static void displayAllUsers() {
        List<User> users = userService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("Không có người dùng nào trong hệ thống.");
            return;
        }
        System.out.println("Danh sách người dùng:");

        for (User user : users) {
            user.displayInfo();
        }
    }

    private static void addSupportOrAdmin() {
        System.out.print("Nhập username: ");
        String username = sc.nextLine().trim();

        System.out.print("Nhập password hash: ");
        String passwordHash = sc.nextLine().trim();

        System.out.print("Nhập fullname: ");
        String fullName = sc.nextLine().trim();

        System.out.print("Nhập email: ");
        String email = sc.nextLine().trim();

        System.out.print("Nhập phone: ");
        String phone = sc.nextLine().trim();

        System.out.print("Nhập department: ");
        String department = sc.nextLine().trim();

        System.out.print("Nhập role (support hoặc admin): ");
        String role = sc.nextLine().trim().toLowerCase();

        if (!role.equals("support") && !role.equals("admin")) {
            System.out.println("Role chỉ được là 'support' hoặc 'admin'!");
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordHash);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setDepartment(department);
        user.setRole(role);
        user.setActive(true);

        if (userService.addUser(user)) {
            System.out.println("Thêm Support Staff / Admin thành công!");
        } else {
            System.out.println("Thêm thất bại! (username hoặc email có thể đã tồn tại)");
        }
    }

    private static void updateUser() {
        System.out.print("Nhập ID người dùng cần cập nhật: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        User existing = userService.getUserById(id);
        if (existing == null) {
            System.out.println("Không tìm thấy người dùng với ID này.");
            return;
        }

        System.out.print("Nhập fullname mới (hiện tại: " + existing.getFullName() + "): ");
        String fullName = sc.nextLine().trim();
        if (!fullName.isEmpty()) existing.setFullName(fullName);

        System.out.print("Nhập email mới (hiện tại: " + existing.getEmail() + "): ");
        String email = sc.nextLine().trim();
        if (!email.isEmpty()) existing.setEmail(email);

        System.out.print("Nhập phone mới (hiện tại: " + existing.getPhone() + "): ");
        String phone = sc.nextLine().trim();
        if (!phone.isEmpty()) existing.setPhone(phone);

        System.out.print("Nhập department mới (hiện tại: " + existing.getDepartment() + "): ");
        String department = sc.nextLine().trim();
        if (!department.isEmpty()) existing.setDepartment(department);

        System.out.print("Nhập role mới (hiện tại: " + existing.getRole() + "): ");
        String role = sc.nextLine().trim();
        if (!role.isEmpty()) existing.setRole(role);

        if (userService.updateUser(existing)) {
            System.out.println("Cập nhật thông tin người dùng thành công!");
        } else {
            System.out.println("Cập nhật thất bại!");
        }
    }

    private static void deleteUser() {
        System.out.print("Nhập ID người dùng cần xóa: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        if (userService.deleteUser(id)) {
            System.out.println("Xóa người dùng thành công!");
        } else {
            System.out.println("Xóa thất bại!");
        }
    }
}