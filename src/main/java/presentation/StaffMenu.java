package presentation;

import model.Booking;
import model.User;
import service.BookingService;
import service.RoomService;
import service.UserService;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class StaffMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final BookingService bookingService = new BookingService();
    private static final RoomService roomService = new RoomService();
    private static final UserService userService = new UserService();

    public static void showMenu(User currentUser) {
        int choice = 0;

        do {
            try {
                System.out.println("""
                        +--------------------------------------------------------+
                        |                      Staff Menu                        |
                        +--------------------------------------------------------+
                        | 1. Xem danh sách booking được phân công                |
                        | 2. Cập nhật trạng thái chuẩn bị phòng                  |
                        | 3. Quản lý hồ sơ cá nhân                               |
                        | 0. Đăng xuất                                           |
                        +--------------------------------------------------------+
                        Lựa chọn của bạn:
                        """);

                choice = Integer.parseInt(sc.nextLine().trim());

                switch (choice) {
                    case 1:
                        viewAssignedBookings(currentUser);
                        break;
                    case 2:
                        updatePreparationStatus(currentUser);
                        break;
                    case 3:
                        managePersonalProfile(currentUser);
                        break;
                    case 0:
                        System.out.println("Cảm ơn bạn đã sử dụng chương trình. Tạm biệt!");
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
        } while (choice != 0);
    }

    private static void viewAssignedBookings(User currentUser) {
        System.out.println("\n=== DANH SÁCH BOOKING ĐƯỢC PHÂN CÔNG ===");
        List<Booking> assignedBookings = bookingService.getBookingsBySupportStaff(currentUser.getId());

        if (assignedBookings.isEmpty()) {
            System.out.println("Bạn chưa được phân công booking nào.");
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        System.out.println("-".repeat(100));
        System.out.printf("%-5s %-8s %-20s %-20s %-12s %-30s\n",
                "ID", "Phòng", "Thời gian bắt đầu", "Thời gian kết thúc", "Trạng thái", "Ghi chú");
        System.out.println("-".repeat(100));

        for (Booking b : assignedBookings) {
            String startStr = b.getStartTime() != null ? b.getStartTime().format(formatter) : "N/A";
            String endStr = b.getEndTime() != null ? b.getEndTime().format(formatter) : "N/A";
            String notes = b.getNotes() != null ? (b.getNotes().length() > 27 ? b.getNotes().substring(0, 27) + "..." : b.getNotes()) : "Không có";

            System.out.printf("%-5d %-8d %-20s %-20s %-12s %-30s\n",
                    b.getId(),
                    b.getRoomId(),
                    startStr,
                    endStr,
                    b.getStatus(),
                    notes);
        }
        System.out.println("-".repeat(100));
    }

    private static void updatePreparationStatus(User currentUser) {
        viewAssignedBookings(currentUser);

        System.out.print("\nNhập ID booking cần cập nhật trạng thái: ");
        int bookingId = Integer.parseInt(sc.nextLine().trim());

        System.out.println("Trạng thái chuẩn bị:");
        System.out.println("1. Đang chuẩn bị (Preparing)");
        System.out.println("2. Đã sẵn sàng (Ready)");
        System.out.println("3. Thiếu thiết bị / vấn đề");
        System.out.print("Chọn: ");
        int statusChoice = Integer.parseInt(sc.nextLine().trim());

        String newStatus = switch (statusChoice) {
            case 1 -> "preparing";
            case 2 -> "ready";
            case 3 -> "issue";
            default -> {
                System.out.println("Lựa chọn không hợp lệ!");
                yield null;
            }
        };

        if (newStatus == null) return;

        System.out.print("Ghi chú thêm (nếu có): ");
        String notes = sc.nextLine().trim();

        boolean success = bookingService.updatePreparationStatus(bookingId, newStatus, notes, currentUser.getId());

        if (success) {
            System.out.println("Cập nhật trạng thái chuẩn bị thành công!");
        } else {
            System.out.println("Cập nhật thất bại! (Bạn có thể không được phân công booking này)");
        }
    }

    private static void managePersonalProfile(User currentUser) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("               HỒ SƠ CÁ NHÂN");
        System.out.println("=".repeat(60));
        System.out.println("ID          : " + currentUser.getId());
        System.out.println("Username    : " + currentUser.getUsername());
        System.out.println("Họ tên      : " + currentUser.getFullName());
        System.out.println("Email       : " + (currentUser.getEmail() != null ? currentUser.getEmail() : "Chưa có"));
        System.out.println("SĐT         : " + (currentUser.getPhone() != null ? currentUser.getPhone() : "Chưa có"));
        System.out.println("Phòng ban   : " + (currentUser.getDepartment() != null ? currentUser.getDepartment() : "Chưa có"));
        System.out.println("Vai trò     : " + currentUser.getRole());
        System.out.println("=".repeat(60));

        System.out.print("\nBạn có muốn chỉnh sửa hồ sơ không? (y/n): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("y")) {
            return;
        }

        User updated = new User();
        updated.setId(currentUser.getId());
        updated.setUsername(currentUser.getUsername());

        System.out.print("Họ tên mới: ");
        String name = sc.nextLine().trim();
        if (!name.isEmpty()) updated.setFullName(name);

        System.out.print("Email mới: ");
        String email = sc.nextLine().trim();
        if (!email.isEmpty()) updated.setEmail(email);

        System.out.print("SĐT mới: ");
        String phone = sc.nextLine().trim();
        if (!phone.isEmpty()) updated.setPhone(phone);

        System.out.print("Phòng ban mới: ");
        String dept = sc.nextLine().trim();
        if (!dept.isEmpty()) updated.setDepartment(dept);

        boolean success = userService.updateUser(updated);

        if (success) {
            System.out.println("Cập nhật hồ sơ thành công!");
            currentUser.setFullName(updated.getFullName() != null ? updated.getFullName() : currentUser.getFullName());
            currentUser.setEmail(updated.getEmail() != null ? updated.getEmail() : currentUser.getEmail());
            currentUser.setPhone(updated.getPhone() != null ? updated.getPhone() : currentUser.getPhone());
            currentUser.setDepartment(updated.getDepartment() != null ? updated.getDepartment() : currentUser.getDepartment());
        } else {
            System.out.println("Cập nhật thất bại!");
        }
    }
}