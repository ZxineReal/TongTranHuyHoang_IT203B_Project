package presentation;

import model.Booking;
import model.BookingService;
import model.Equipment;
import model.Feedback;
import model.Room;
import model.User;
import service.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class EmployeeMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final RoomService roomService = new RoomService();
    private static final service.BookingService bookingService = new service.BookingService();
    private static final UserService userService = new UserService();
    private static final FeedbackService feedbackService = new FeedbackService();
    private static final EquipmentService equipmentService = new EquipmentService();
    private static final RoomEquipmentService roomEquipmentService = new RoomEquipmentService();
    private static final BookingServiceService bookingServiceService = new BookingServiceService();

    public static void showMenu(User currentUser) {
        int choice = 0;

        do {
            try {
                updateCompletedBookings();

                System.out.println("""
                        +--------------------------------------------------------+
                        |                     Employee Menu                      |
                        +--------------------------------------------------------+
                        | 1. Hiển thị danh sách phòng trống                      |
                        | 2. Đặt phòng họp                                       |
                        | 3. Xem lịch họp của bản thân                           |
                        | 4. Hủy lịch họp                                        |
                        | 5. Xem thiết bị trong phòng                            |
                        | 6. Quản lý dịch vụ booking                             |
                        | 7. Quản lý thông tin cá nhân                           |
                        | 8. Đánh giá cuộc họp                                   |
                        | 0. Đăng xuất                                           |
                        +--------------------------------------------------------+
                        Lựa chọn của bạn:
                        """);

                choice = Integer.parseInt(sc.nextLine().trim());

                switch (choice) {
                    case 1:
                        displayAvailableRooms();
                        break;
                    case 2:
                        createBooking(currentUser);
                        break;
                    case 3:
                        viewMyBookings(currentUser);
                        break;
                    case 4:
                        cancelBooking();
                        break;
                    case 5:
                        viewRoomEquipment();
                        break;
                    case 6:
                        manageBookingServices(currentUser);
                        break;
                    case 7:
                        managePersonalProfile(currentUser);
                        break;
                    case 8:
                        giveFeedback(currentUser);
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
                sc.nextLine();
            } catch (Exception e) {
                System.out.println("Có lỗi xảy ra: " + e.getMessage());
                e.printStackTrace();
            }
        } while (choice != 0);
    }

    private static void updateCompletedBookings() {
        List<Booking> allBookings = bookingService.getAllBookings();
        LocalDateTime now = LocalDateTime.now();

        for (Booking b : allBookings) {
            if (("approved".equals(b.getStatus()) || "ready".equals(b.getStatus()))
                    && b.getEndTime().isBefore(now)) {
                bookingService.updateBookingStatus(b.getId(), "completed");
                System.out.println("Booking ID " + b.getId() + " đã kết thúc, chuyển sang trạng thái hoàn thành.");
            }
        }
    }

    private static void displayAvailableRooms() {
        System.out.println("\n=== DANH SÁCH PHÒNG TRỐNG ===");

        System.out.print("Nhập thời gian bắt đầu (yyyy-MM-dd HH:mm) hoặc Enter để xem tất cả: ");
        String startInput = sc.nextLine().trim();

        LocalDateTime start = null;
        LocalDateTime end = null;

        if (!startInput.isEmpty()) {
            try {
                start = LocalDateTime.parse(startInput, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                System.out.print("Nhập thời gian kết thúc (yyyy-MM-dd HH:mm): ");
                String endInput = sc.nextLine().trim();
                end = LocalDateTime.parse(endInput, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            } catch (Exception e) {
                System.out.println("Định dạng thời gian không hợp lệ!");
                return;
            }
        }

        List<Room> rooms = roomService.getAvailableRooms(start, end);

        if (rooms.isEmpty()) {
            System.out.println("Hiện không có phòng nào khả dụng vào thời gian này.");
            return;
        }

        System.out.println("\nDanh sách phòng khả dụng:");
        System.out.println("-".repeat(85));
        for (Room r : rooms) {
            r.displayInfo();
        }
        System.out.println("-".repeat(85));
    }

    private static void createBooking(User currentUser) {
        try {
            System.out.println("\n=== ĐẶT PHÒNG HỌP ===");

            System.out.print("Thời gian bắt đầu (yyyy-MM-dd HH:mm): ");
            LocalDateTime start = LocalDateTime.parse(sc.nextLine().trim(),
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

            if (start.isBefore(LocalDateTime.now())) {
                System.out.println("Không thể đặt phòng trong quá khứ!");
                return;
            }

            System.out.print("Thời gian kết thúc (yyyy-MM-dd HH:mm): ");
            LocalDateTime end = LocalDateTime.parse(sc.nextLine().trim(),
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

            if (end.isBefore(start)) {
                System.out.println("Thời gian kết thúc phải sau thời gian bắt đầu!");
                return;
            }

            List<Room> availableRooms = roomService.getAvailableRooms(start, end);

            if (availableRooms.isEmpty()) {
                System.out.println("Không có phòng nào trống vào thời gian này!");
                return;
            }

            System.out.println("\nDanh sách phòng trống vào thời gian này:");
            for (Room r : availableRooms) {
                r.displayInfo();
            }

            System.out.print("\nNhập ID phòng: ");
            int roomId = Integer.parseInt(sc.nextLine().trim());

            Room room = roomService.getRoomById(roomId);
            if (room == null) {
                System.out.println("Phòng không tồn tại!");
                return;
            }

            if (bookingService.isTimeConflict(roomId, start, end)) {
                System.out.println("Phòng đã bị đặt vào thời gian này!");
                return;
            }

            System.out.print("Số người tham gia: ");
            int attendees = Integer.parseInt(sc.nextLine().trim());

            if (attendees > room.getCapacity()) {
                System.out.println("Số người tham gia vượt quá sức chứa phòng (" + room.getCapacity() + ")!");
                return;
            }

            Booking booking = new Booking();
            booking.setRoomId(roomId);
            booking.setStartTime(start);
            booking.setEndTime(end);
            booking.setAttendees(attendees);
            booking.setEmployeeId(currentUser.getId());
            booking.setNotes("Đặt bởi nhân viên");

            boolean success = bookingService.createBooking(booking);
            if (success) {
                System.out.println("Đặt phòng thành công! Trạng thái: PENDING (Chờ Admin duyệt)");
            }

        } catch (Exception e) {
            System.out.println("Lỗi khi đặt phòng: " + e.getMessage());
        }
    }

    private static void viewMyBookings(User currentUser) {
        System.out.println("\n=== LỊCH HỌP CỦA BẠN ===");
        List<Booking> bookings = bookingService.getMyBookings(currentUser.getId());

        if (bookings.isEmpty()) {
            System.out.println("Bạn chưa có lịch họp nào.");
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        System.out.println("-".repeat(110));
        System.out.printf("%-5s %-8s %-20s %-20s %-15s %-10s %-20s\n",
                "ID", "Phòng", "Bắt đầu", "Kết thúc", "Trạng thái", "Số người", "Ghi chú");
        System.out.println("-".repeat(110));

        LocalDateTime now = LocalDateTime.now();
        for (Booking b : bookings) {
            String status = b.getStatus();
            if (b.getEndTime().isBefore(now) && ("approved".equals(status) || "ready".equals(status))) {
                status = "ended (có thể đánh giá)";
            }

            System.out.printf("%-5d %-8d %-20s %-20s %-15s %-10d %-20s\n",
                    b.getId(),
                    b.getRoomId(),
                    b.getStartTime().format(formatter),
                    b.getEndTime().format(formatter),
                    status,
                    b.getAttendees(),
                    b.getNotes() != null ? (b.getNotes().length() > 17 ? b.getNotes().substring(0, 17) + "..." : b.getNotes()) : "Không");
        }
        System.out.println("-".repeat(110));

        System.out.println("\nLưu ý: Booking có trạng thái 'ended (có thể đánh giá)' là những cuộc họp đã kết thúc.");
        System.out.println("   Bạn có thể vào mục '8. Đánh giá cuộc họp' để gửi đánh giá.");
    }

    private static void cancelBooking() {
        System.out.print("Nhập ID booking muốn hủy: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        Booking booking = bookingService.getBookingById(id);
        if (booking == null) {
            System.out.println("Booking không tồn tại!");
            return;
        }

        if ("approved".equals(booking.getStatus())) {
            System.out.println("Booking đã được duyệt, vui lòng liên hệ Admin để hủy!");
            return;
        }

        if ("completed".equals(booking.getStatus())) {
            System.out.println("Booking đã kết thúc, không thể hủy!");
            return;
        }

        boolean success = bookingService.cancel(id);
        System.out.println(success ? "Đã hủy lịch họp" : "Hủy thất bại");
    }

    private static void viewRoomEquipment() {
        System.out.println("\n=== XEM THIẾT BỊ TRONG PHÒNG ===");

        List<Room> rooms = roomService.getAllActiveRooms();
        if (rooms.isEmpty()) {
            System.out.println("Không có phòng nào!");
            return;
        }

        System.out.println("\nDanh sách phòng:");
        for (Room r : rooms) {
            System.out.printf("ID: %-5d | Tên: %-25s | Sức chứa: %d\n",
                    r.getId(), r.getRoomName(), r.getCapacity());
        }

        System.out.print("\nNhập ID phòng để xem thiết bị: ");
        int roomId = Integer.parseInt(sc.nextLine().trim());

        List<Equipment> equipments = roomEquipmentService.getEquipmentByRoom(roomId);

        if (equipments == null || equipments.isEmpty()) {
            System.out.println("Phòng này không có thiết bị nào!");
            return;
        }

        System.out.println("\n--- THIẾT BỊ TRONG PHÒNG ---");
        System.out.println("-".repeat(75));
        System.out.printf("%-5s %-30s %-10s %-25s\n", "ID", "Tên thiết bị", "Số lượng", "Trạng thái");
        System.out.println("-".repeat(75));

        for (Equipment e : equipments) {
            System.out.printf("%-5d %-30s %-10d %-25s\n",
                    e.getId(),
                    e.getEquipmentName(),
                    e.getAvailableQuantity(),
                    e.getStatus());
        }
        System.out.println("-".repeat(75));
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

    private static void giveFeedback(User currentUser) {
        System.out.println("\n=== ĐÁNH GIÁ SAU CUỘC HỌP ===");
        List<Booking> myBookings = bookingService.getMyBookings(currentUser.getId());

        LocalDateTime now = LocalDateTime.now();
        List<Booking> completedBookings = myBookings.stream()
                .filter(b -> ("approved".equals(b.getStatus()) || "completed".equals(b.getStatus()))
                        && b.getEndTime().isBefore(now))
                .toList();

        if (completedBookings.isEmpty()) {
            System.out.println("Không có booking nào đã kết thúc để đánh giá.");
            System.out.println("💡 Lưu ý: Chỉ có thể đánh giá sau khi cuộc họp kết thúc.");
            return;
        }

        System.out.println("\nDanh sách booking đã kết thúc:");
        System.out.println("-".repeat(85));
        for (Booking b : completedBookings) {
            System.out.printf("ID: %-5d | Phòng: %d | Thời gian: %s - %s | Trạng thái: %s\n",
                    b.getId(), b.getRoomId(),
                    b.getStartTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                    b.getEndTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                    b.getStatus());
        }
        System.out.println("-".repeat(85));

        System.out.print("\nNhập ID booking muốn đánh giá: ");
        int bookingId = Integer.parseInt(sc.nextLine().trim());

        boolean isValid = completedBookings.stream().anyMatch(b -> b.getId() == bookingId);
        if (!isValid) {
            System.out.println("Booking không hợp lệ hoặc chưa kết thúc!");
            return;
        }

        if (feedbackService.hasFeedback(bookingId, currentUser.getId())) {
            System.out.println("Bạn đã đánh giá booking này rồi!");
            return;
        }

        System.out.print("Đánh giá phòng (1-5): ");
        int roomRating;
        try {
            roomRating = Integer.parseInt(sc.nextLine().trim());
            if (roomRating < 1 || roomRating > 5) {
                System.out.println("Điểm phải từ 1-5!");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Vui lòng nhập số từ 1-5!");
            return;
        }

        System.out.print("Đánh giá thiết bị (1-5): ");
        int equipmentRating;
        try {
            equipmentRating = Integer.parseInt(sc.nextLine().trim());
            if (equipmentRating < 1 || equipmentRating > 5) {
                System.out.println("Điểm phải từ 1-5!");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Vui lòng nhập số từ 1-5!");
            return;
        }

        System.out.print("Đánh giá dịch vụ (1-5): ");
        int serviceRating;
        try {
            serviceRating = Integer.parseInt(sc.nextLine().trim());
            if (serviceRating < 1 || serviceRating > 5) {
                System.out.println("Điểm phải từ 1-5!");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Vui lòng nhập số từ 1-5!");
            return;
        }

        System.out.print("Nhận xét (có thể để trống): ");
        String comment = sc.nextLine().trim();

        Feedback feedback = new Feedback();
        feedback.setBookingId(bookingId);
        feedback.setEmployeeId(currentUser.getId());
        feedback.setRoomRating(roomRating);
        feedback.setEquipmentRating(equipmentRating);
        feedback.setServiceRating(serviceRating);
        feedback.setComment(comment.isEmpty() ? null : comment);

        feedbackService.addFeedback(feedback);
    }

    // ==================== QUẢN LÝ DỊCH VỤ BOOKING ====================

    private static void manageBookingServices(User currentUser) {
        int subChoice;

        do {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("               QUẢN LÝ DỊCH VỤ CỦA BOOKING");
            System.out.println("=".repeat(60));
            System.out.println("1. Xem danh sách booking của tôi");
            System.out.println("2. Thêm dịch vụ vào booking");
            System.out.println("3. Xem dịch vụ của booking");
            System.out.println("4. Xóa dịch vụ khỏi booking");
            System.out.println("0. Quay lại");
            System.out.print("Lựa chọn: ");

            subChoice = Integer.parseInt(sc.nextLine().trim());

            switch (subChoice) {
                case 1:
                    viewMyBookingsForServices(currentUser);
                    break;
                case 2:
                    addServiceToBooking(currentUser);
                    break;
                case 3:
                    viewBookingServices(currentUser);
                    break;
                case 4:
                    removeServiceFromBooking(currentUser);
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

    private static void viewMyBookingsForServices(User currentUser) {
        System.out.println("\n=== DANH SÁCH BOOKING CỦA BẠN ===");
        List<Booking> bookings = bookingService.getMyBookings(currentUser.getId());

        if (bookings.isEmpty()) {
            System.out.println("Bạn chưa có booking nào.");
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        System.out.println("-".repeat(100));
        System.out.printf("%-5s %-8s %-20s %-20s %-12s %-15s\n",
                "ID", "Phòng", "Bắt đầu", "Kết thúc", "Trạng thái", "Số người");
        System.out.println("-".repeat(100));

        for (Booking b : bookings) {
            System.out.printf("%-5d %-8d %-20s %-20s %-12s %-15d\n",
                    b.getId(),
                    b.getRoomId(),
                    b.getStartTime().format(formatter),
                    b.getEndTime().format(formatter),
                    b.getStatus(),
                    b.getAttendees());
        }
        System.out.println("-".repeat(100));
    }

    private static void addServiceToBooking(User currentUser) {
        System.out.println("\n=== THÊM DỊCH VỤ VÀO BOOKING ===");

        viewMyBookingsForServices(currentUser);

        System.out.print("\nNhập ID booking: ");
        int bookingId = Integer.parseInt(sc.nextLine().trim());

        Booking booking = bookingService.getBookingById(bookingId);
        if (booking == null || booking.getEmployeeId() != currentUser.getId()) {
            System.out.println("Booking không tồn tại hoặc không phải của bạn!");
            return;
        }

        if (!"pending".equals(booking.getStatus()) && !"approved".equals(booking.getStatus())) {
            System.out.println("Chỉ có thể thêm dịch vụ cho booking đang chờ duyệt hoặc đã duyệt!");
            return;
        }

        ServiceService serviceService = new ServiceService();
        serviceService.printAllServices();

        System.out.print("\nNhập ID dịch vụ: ");
        int serviceId = Integer.parseInt(sc.nextLine().trim());

        System.out.print("Nhập số lượng: ");
        int quantity = Integer.parseInt(sc.nextLine().trim());

        boolean success = bookingServiceService.addServiceToBooking(bookingId, serviceId, quantity);

        if (success) {
            System.out.println("Thêm dịch vụ thành công!");
        } else {
            System.out.println("Thêm dịch vụ thất bại!");
        }
    }

    private static void viewBookingServices(User currentUser) {
        System.out.println("\n=== XEM DỊCH VỤ CỦA BOOKING ===");

        viewMyBookingsForServices(currentUser);

        System.out.print("\nNhập ID booking: ");
        int bookingId = Integer.parseInt(sc.nextLine().trim());

        Booking booking = bookingService.getBookingById(bookingId);
        if (booking == null || booking.getEmployeeId() != currentUser.getId()) {
            System.out.println("Booking không tồn tại hoặc không phải của bạn!");
            return;
        }

        bookingServiceService.printBookingServices(bookingId);
    }

    private static void removeServiceFromBooking(User currentUser) {
        System.out.println("\n=== XÓA DỊCH VỤ KHỎI BOOKING ===");

        viewMyBookingsForServices(currentUser);

        System.out.print("\nNhập ID booking: ");
        int bookingId = Integer.parseInt(sc.nextLine().trim());

        Booking booking = bookingService.getBookingById(bookingId);
        if (booking == null || booking.getEmployeeId() != currentUser.getId()) {
            System.out.println("Booking không tồn tại hoặc không phải của bạn!");
            return;
        }

        List<BookingService> services = bookingServiceService.getServicesByBooking(bookingId);
        if (services.isEmpty()) {
            System.out.println("Booking này chưa có dịch vụ nào!");
            return;
        }

        System.out.println("\n--- DỊCH VỤ CỦA BOOKING ---");
        System.out.println("-".repeat(70));
        System.out.printf("%-5s %-35s %-10s\n", "ID", "Tên dịch vụ", "Số lượng");
        System.out.println("-".repeat(70));

        for (BookingService bs : services) {
            String serviceName = bs.getServiceName();
            if (serviceName == null || serviceName.isEmpty()) {
                serviceName = "Không xác định";
            }

            System.out.printf("%-5d %-35s %-10d\n",
                    bs.getBookingServiceId(),
                    serviceName,
                    bs.getQuantity());
        }
        System.out.println("-".repeat(70));

        System.out.print("\nNhập ID dịch vụ (trong booking) cần xóa: ");
        int bookingServiceId = Integer.parseInt(sc.nextLine().trim());

        boolean success = bookingServiceService.removeServiceFromBooking(bookingServiceId);

        if (success) {
            System.out.println("Xóa dịch vụ thành công!");
        } else {
            System.out.println("Xóa dịch vụ thất bại!");
        }
    }
}