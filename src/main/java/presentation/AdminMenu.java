package presentation;

import model.Booking;
import model.Feedback;
import model.Service;
import model.User;
import service.BookingService;
import service.BookingServiceService;
import service.FeedbackService;
import service.ServiceService;
import service.UserService;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final BookingService bookingService = new BookingService();
    private static final UserService userService = new UserService();
    private static final ServiceService serviceService = new ServiceService();
    private static final BookingServiceService bookingServiceService = new BookingServiceService();
    private static final FeedbackService feedbackService = new FeedbackService();

    static void showMenu(User currentUser) {
        int choice = 0;

        do {
            try {
                System.out.println("""
                        +--------------------------------------------------------+
                        |                       Admin Menu                       |
                        +--------------------------------------------------------+
                        | 1. Quản lý phòng họp                                   |
                        | 2. Quản lý thiết bị di động                            |
                        | 3. Quản lý dịch vụ                                     |
                        | 4. Quản lý người dùng                                  |
                        | 5. Quản lý & Duyệt booking                             |
                        | 6. Xem báo cáo đánh giá                                |
                        | 7. Quản lý hồ sơ cá nhân                               |
                        | 0. Đăng xuất                                           |
                        +--------------------------------------------------------+
                        Lựa chọn của bạn:
                        """);

                choice = Integer.parseInt(sc.nextLine().trim());

                switch (choice) {
                    case 1:
                        RoomManagementMenu.showMenu();
                        break;
                    case 2:
                        EquipmentMangementMenu.showMenu();
                        break;
                    case 3:
                        ServiceManagementMenu.showMenu();
                        break;
                    case 4:
                        UserManagementMenu.showMenu();
                        break;
                    case 5:
                        manageBooking();
                        break;
                    case 6:
                        viewFeedbackReport();
                        break;
                    case 7:
                        managePersonalProfile(currentUser);
                        break;
                    case 0:
                        System.out.println("Đăng xuất thành công. Hẹn gặp lại!");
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


    private static void viewFeedbackReport() {
        int subChoice;

        do {
            System.out.println("\n" + "=".repeat(70));
            System.out.println("               BÁO CÁO ĐÁNH GIÁ");
            System.out.println("=".repeat(70));
            System.out.println("1. Xem tất cả đánh giá");
            System.out.println("2. Xem đánh giá theo booking");
            System.out.println("3. Xem thống kê đánh giá trung bình");
            System.out.println("0. Quay lại");
            System.out.print("Lựa chọn: ");

            subChoice = Integer.parseInt(sc.nextLine().trim());

            switch (subChoice) {
                case 1:
                    showAllFeedbacks();
                    break;
                case 2:
                    showFeedbackByBooking();
                    break;
                case 3:
                    showFeedbackStatistics();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }

            if (subChoice != 0) {
                System.out.println("\nNhấn Enter để tiếp tục...");
                sc.nextLine();
            }
        } while (subChoice != 0);
    }

    private static void showAllFeedbacks() {
        List<Feedback> feedbacks = feedbackService.getAllFeedback();

        if (feedbacks.isEmpty()) {
            System.out.println("Chưa có đánh giá nào trong hệ thống.");
            return;
        }

        System.out.println("\n" + "=".repeat(100));
        System.out.println("                     DANH SÁCH ĐÁNH GIÁ");
        System.out.println("=".repeat(100));
        System.out.printf("%-5s %-10s %-8s %-8s %-8s %-30s\n",
                "ID", "Booking ID", "Phòng", "TB", "Thiết bị", "Dịch vụ", "Nhận xét");
        System.out.println("-".repeat(100));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (Feedback f : feedbacks) {
            Booking booking = bookingService.getBookingById(f.getBookingId());
            String roomInfo = booking != null ? "Phòng " + booking.getRoomId() : "N/A";

            double avgRating = (f.getRoomRating() + f.getEquipmentRating() + f.getServiceRating()) / 3.0;

            String comment = f.getComment();
            if (comment != null && comment.length() > 27) {
                comment = comment.substring(0, 27) + "...";
            }

            System.out.printf("%-5d %-10d %-8s %-8.1f %-8d %-8d %-30s\n",
                    f.getFeedbackId(),
                    f.getBookingId(),
                    roomInfo,
                    avgRating,
                    f.getEquipmentRating(),
                    f.getServiceRating(),
                    comment != null ? comment : "Không có");
        }
        System.out.println("-".repeat(100));
    }

    private static void showFeedbackByBooking() {
        System.out.print("\nNhập ID booking cần xem đánh giá: ");
        int bookingId = Integer.parseInt(sc.nextLine().trim());

        List<Feedback> feedbacks = feedbackService.getFeedbackByBooking(bookingId);

        if (feedbacks.isEmpty()) {
            System.out.println("Không có đánh giá nào cho booking ID " + bookingId);
            return;
        }

        System.out.println("\n" + "=".repeat(80));
        System.out.println("         ĐÁNH GIÁ CHO BOOKING ID " + bookingId);
        System.out.println("=".repeat(80));

        for (Feedback f : feedbacks) {
            System.out.println("\n--- Đánh giá ID: " + f.getFeedbackId() + " ---");
            System.out.println("Người đánh giá: " + getUserNameById(f.getEmployeeId()));
            System.out.println("Đánh giá phòng: " + f.getRoomRating() + "/5");
            System.out.println("Đánh giá thiết bị: " + f.getEquipmentRating() + "/5");
            System.out.println("Đánh giá dịch vụ: " + f.getServiceRating() + "/5");
            System.out.println("Nhận xét: " + (f.getComment() != null ? f.getComment() : "Không có"));
            System.out.println("-".repeat(50));
        }
    }

    private static void showFeedbackStatistics() {
        List<Feedback> feedbacks = feedbackService.getAllFeedback();

        if (feedbacks.isEmpty()) {
            System.out.println("Chưa có đánh giá nào trong hệ thống.");
            return;
        }

        int total = feedbacks.size();
        int sumRoom = 0, sumEquipment = 0, sumService = 0;

        for (Feedback f : feedbacks) {
            sumRoom += f.getRoomRating();
            sumEquipment += f.getEquipmentRating();
            sumService += f.getServiceRating();
        }

        double avgRoom = (double) sumRoom / total;
        double avgEquipment = (double) sumEquipment / total;
        double avgService = (double) sumService / total;
        double avgOverall = (avgRoom + avgEquipment + avgService) / 3;

        System.out.println("\n" + "=".repeat(60));
        System.out.println("               THỐNG KÊ ĐÁNH GIÁ");
        System.out.println("=".repeat(60));
        System.out.println("Tổng số đánh giá: " + total);
        System.out.println("-".repeat(60));
        System.out.printf("Đánh giá phòng trung bình: %.2f / 5\n", avgRoom);
        System.out.printf("Đánh giá thiết bị trung bình: %.2f / 5\n", avgEquipment);
        System.out.printf("Đánh giá dịch vụ trung bình: %.2f / 5\n", avgService);
        System.out.println("-".repeat(60));
        System.out.printf("ĐÁNH GIÁ TỔNG THỂ: %.2f / 5\n", avgOverall);
        System.out.println("=".repeat(60));

        // Đánh giá xếp loại
        if (avgOverall >= 4.5) {
            System.out.println("Kết luận: RẤT TỐT - Khách hàng hài lòng cao!");
        } else if (avgOverall >= 3.5) {
            System.out.println("Kết luận: TỐT - Cần duy trì và cải thiện thêm!");
        } else if (avgOverall >= 2.5) {
            System.out.println("Kết luận: TRUNG BÌNH - Cần cải thiện chất lượng!");
        } else {
            System.out.println("Kết luận: KÉM - Cần xem xét và nâng cấp dịch vụ!");
        }
        System.out.println("=".repeat(60));
    }

    private static String getUserNameById(int userId) {
        User user = userService.getUserById(userId);
        return user != null ? user.getFullName() : "Không xác định";
    }


    private static void manageBooking() {
        int subChoice;

        do {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("               QUẢN LÝ BOOKING");
            System.out.println("=".repeat(60));
            System.out.println("1. Xem booking đang chờ duyệt (Pending)");
            System.out.println("2. Xem tất cả booking");
            System.out.println("3. Duyệt / Từ chối booking");
            System.out.println("4. Phân công Support Staff");
            System.out.println("0. Quay lại");
            System.out.print("Lựa chọn: ");

            subChoice = Integer.parseInt(sc.nextLine().trim());

            switch (subChoice) {
                case 1:
                    showPendingBookings();
                    break;
                case 2:
                    showAllBookings();
                    break;
                case 3:
                    approveOrRejectBooking();
                    break;
                case 4:
                    assignSupportStaffToBooking();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }

            if (subChoice != 0) {
                System.out.println("\nNhấn Enter để tiếp tục...");
                sc.nextLine();
            }
        } while (subChoice != 0);
    }

    private static void assignSupportStaffToBooking() {
        System.out.println("\n--- PHÂN CÔNG SUPPORT STAFF ---");

        List<Booking> approvedBookings = bookingService.getAllBookings().stream()
                .filter(b -> "approved".equals(b.getStatus()) && b.getSupportStaffId() == 0)
                .toList();

        if (approvedBookings.isEmpty()) {
            System.out.println("Không có booking nào đã duyệt nhưng chưa phân công support staff.");
            return;
        }

        System.out.println("\nDanh sách booking đã duyệt, chưa phân công:");
        System.out.println("-".repeat(80));
        for (Booking b : approvedBookings) {
            b.displayInfo();
        }

        System.out.print("\nNhập ID booking cần phân công: ");
        int bookingId = Integer.parseInt(sc.nextLine().trim());

        boolean isValid = approvedBookings.stream().anyMatch(b -> b.getId() == bookingId);
        if (!isValid) {
            System.out.println("Booking không tồn tại hoặc đã có support staff!");
            return;
        }

        List<User> supportStaffList = userService.getSupportStaff();

        if (supportStaffList.isEmpty()) {
            System.out.println("Hiện không có Support Staff nào trong hệ thống!");
            return;
        }

        System.out.println("\nDanh sách Support Staff khả dụng:");
        for (User s : supportStaffList) {
            System.out.printf("ID: %-5d | Tên: %-25s | Phòng ban: %s\n",
                    s.getId(), s.getFullName(), s.getDepartment() != null ? s.getDepartment() : "N/A");
        }

        System.out.print("\nNhập ID Support Staff muốn phân công: ");
        int staffId = Integer.parseInt(sc.nextLine().trim());

        boolean staffExists = supportStaffList.stream().anyMatch(s -> s.getId() == staffId);
        if (!staffExists) {
            System.out.println("Support Staff ID không hợp lệ!");
            return;
        }

        boolean success = bookingService.assignSupportStaff(bookingId, staffId);

        if (success) {
            System.out.println("Phân công Support Staff thành công!");
        } else {
            System.out.println("Phân công thất bại!");
        }
    }

    private static void showPendingBookings() {
        List<Booking> list = bookingService.getPendingBookings();

        if (list.isEmpty()) {
            System.out.println("Không có booking nào đang chờ duyệt.");
            return;
        }

        System.out.println("\n--- DANH SÁCH BOOKING ĐANG CHỜ DUYỆT ---");
        System.out.println("-".repeat(80));
        for (Booking b : list) {
            b.displayInfo();
        }
    }

    private static void showAllBookings() {
        List<Booking> list = bookingService.getAllBookings();

        if (list.isEmpty()) {
            System.out.println("Chưa có booking nào trong hệ thống.");
            return;
        }

        System.out.println("\n--- TẤT CẢ BOOKING ---");
        System.out.println("-".repeat(80));
        for (Booking b : list) {
            b.displayInfo();
        }
    }

    private static void approveOrRejectBooking() {
        showPendingBookings();

        List<Booking> pendingList = bookingService.getPendingBookings();
        if (pendingList.isEmpty()) return;

        System.out.print("\nNhập ID booking cần xử lý: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        boolean exists = pendingList.stream().anyMatch(b -> b.getId() == id);
        if (!exists) {
            System.out.println("Booking không tồn tại hoặc không ở trạng thái Pending!");
            return;
        }

        System.out.println("1. Duyệt (Approve)");
        System.out.println("2. Từ chối (Reject)");
        System.out.print("Chọn hành động: ");
        int action = Integer.parseInt(sc.nextLine().trim());

        boolean result = false;

        if (action == 1) {
            result = bookingService.approve(id);
            System.out.println(result ? "Booking đã được DUYỆT thành công!" : "Duyệt thất bại!");
        } else if (action == 2) {
            result = bookingService.reject(id);
            System.out.println(result ? "Booking đã bị TỪ CHỐI!" : "Từ chối thất bại!");
        } else {
            System.out.println("Lựa chọn không hợp lệ!");
        }
    }

    private static void managePersonalProfile(User currentUser) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("               HỒ SƠ CÁ NHÂN");
        System.out.println("=".repeat(60));
        System.out.println("ID          : " + currentUser.getId());
        System.out.println("Username    : " + currentUser.getUsername() + " (không thể sửa)");
        System.out.println("Họ tên      : " + currentUser.getFullName());
        System.out.println("Email       : " + (currentUser.getEmail() != null ? currentUser.getEmail() : "Chưa có"));
        System.out.println("SĐT         : " + (currentUser.getPhone() != null ? currentUser.getPhone() : "Chưa có"));
        System.out.println("Phòng ban   : " + (currentUser.getDepartment() != null ? currentUser.getDepartment() : "Chưa có"));
        System.out.println("Vai trò     : " + currentUser.getRole());
        System.out.println("=".repeat(60));

        System.out.print("\nBạn có muốn chỉnh sửa hồ sơ không? (y/n): ");
        String confirm = sc.nextLine().trim().toLowerCase();

        if (!confirm.equals("y")) {
            System.out.println("Đã hủy chỉnh sửa.");
            return;
        }

        User updatedUser = new User();
        updatedUser.setId(currentUser.getId());
        updatedUser.setUsername(currentUser.getUsername());

        System.out.print("Nhập họ tên mới (Enter giữ nguyên): ");
        String fullName = sc.nextLine().trim();
        if (!fullName.isEmpty()) updatedUser.setFullName(fullName);

        System.out.print("Nhập email mới (Enter giữ nguyên): ");
        String email = sc.nextLine().trim();
        if (!email.isEmpty()) updatedUser.setEmail(email);

        System.out.print("Nhập số điện thoại mới (Enter giữ nguyên): ");
        String phone = sc.nextLine().trim();
        if (!phone.isEmpty()) updatedUser.setPhone(phone);

        System.out.print("Nhập phòng ban mới (Enter giữ nguyên): ");
        String department = sc.nextLine().trim();
        if (!department.isEmpty()) updatedUser.setDepartment(department);

        boolean success = userService.updateUser(updatedUser);

        if (success) {
            System.out.println("Cập nhật hồ sơ cá nhân thành công!");
            currentUser.setFullName(updatedUser.getFullName() != null ? updatedUser.getFullName() : currentUser.getFullName());
            currentUser.setEmail(updatedUser.getEmail() != null ? updatedUser.getEmail() : currentUser.getEmail());
            currentUser.setPhone(updatedUser.getPhone() != null ? updatedUser.getPhone() : currentUser.getPhone());
            currentUser.setDepartment(updatedUser.getDepartment() != null ? updatedUser.getDepartment() : currentUser.getDepartment());
        } else {
            System.out.println("Cập nhật hồ sơ thất bại!");
        }
    }
}