package presentation;

import model.User;
import service.UserService;

import java.util.Scanner;

public class AuthMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final UserService userService = new UserService();

    public static void main() {
        int choice = 0;

        do {
            try {
                System.out.println("""
                        +--------------------------------------------------------+
                        |                   HỆ THỐNG ĐĂNG NHẬP                   |
                        +--------------------------------------------------------+
                        | 1. Đăng nhập                                           |
                        | 2. Đăng ký tài khoản (Employee)                        |
                        | 0. Thoát chương trình                                  |
                        +--------------------------------------------------------+
                        Lựa chọn của bạn:
                        """);

                choice = Integer.parseInt(sc.nextLine().trim());

                switch (choice) {
                    case 1:
                        login();
                        break;
                    case 2:
                        register();
                        break;
                    case 0:
                        System.out.println("Cảm ơn bạn đã sử dụng chương trình. Tạm biệt!");
                        System.exit(0);
                        break;
                    default:
                        System.out.println("Lựa chọn không hợp lệ!");
                }

            } catch (Exception e) {
                System.out.println("Lỗi: " + e.getMessage());
            }

    } while (choice != 0);
    }

    private static boolean login() {
        try {
            System.out.print("Username: ");
            String username = sc.nextLine();

            System.out.print("Password: ");
            String password = sc.nextLine();

            User user = userService.login(username, password);

            if (user == null) {
                System.out.println("Sai tài khoản hoặc mật khẩu!");
                return false;
            }

            System.out.println("Đăng nhập thành công!");

            redirectByRole(user);
            return true;

        } catch (Exception e) {
            System.out.println("Lỗi login: " + e.getMessage());
        }
        return false;
    }

    private static void register() {
        try {
            User user = new User();

            System.out.print("Username: ");
            user.setUsername(sc.nextLine());

            System.out.print("Password: ");
            user.setPasswordHash(sc.nextLine());

            System.out.print("Full name: ");
            user.setFullName(sc.nextLine());

            System.out.print("Email: ");
            user.setEmail(sc.nextLine());

            System.out.print("Phone: ");
            user.setPhone(sc.nextLine());

            System.out.print("Department: ");
            user.setDepartment(sc.nextLine());

            user.setRole("employee");

            boolean result = userService.addUser(user);

            System.out.println(result ? "Đăng ký thành công!" : "Thất bại!");

        } catch (Exception e) {
            System.out.println("Lỗi register: " + e.getMessage());
        }
    }


    private static void redirectByRole(User user) {
        String role = user.getRole();

        switch (role.toLowerCase()) {
            case "admin":
                AdminMenu.showMenu(user);
                break;
            case "employee":
                EmployeeMenu.showMenu(user);
                break;
            case "support":
            case "support_staff":
                StaffMenu.showMenu(user);
                break;
            default:
                System.out.println("Role không hợp lệ!");
        }
    }
}