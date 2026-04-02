package presentation;

import model.Equipment;
import model.Room;
import service.EquipmentService;
import service.RoomEquipmentService;
import service.RoomService;

import java.util.List;
import java.util.Scanner;

public class RoomManagementMenu {
    private static final Scanner sc = new Scanner(System.in);
    private static final RoomService roomService = new RoomService();
    private static final RoomEquipmentService roomEquipmentService = new RoomEquipmentService();

    public static void showMenu() {
        int choice = 0;

        do {
            try {
                System.out.println("""
                        +--------------------------------------------------------+
                        |                       Room Menu                        |
                        +--------------------------------------------------------+
                        | 1. Hiển thị danh sách phòng họp                        |
                        | 2. Thêm phòng họp                                      |
                        | 3. Cập nhật phòng họp                                  |
                        | 4. Xóa phòng họp                                       |
                        | 5. Tìm kiếm phòng họp                                  |
                        | 6. Thêm thiết bị vào phòng họp                         |
                        | 7. Xóa thiết bị khỏi phòng                             |
                        | 0. Thoát                                               |
                        +--------------------------------------------------------+
                        Lựa chọn của bạn:
                        """);

                choice = Integer.parseInt(sc.nextLine().trim());

                switch (choice) {
                    case 1:
                        showAllRooms();
                        break;
                    case 2:
                        addRoom();
                        break;
                    case 3:
                        updateRoom();
                        break;
                    case 4:
                        deleteRoom();
                        break;
                    case 5:
                        findRoom();
                        break;
                    case 6:
                        addEquipmentToRoom();
                        break;
                    case 7:
                        removeEquipmentFromRoom();
                        break;
                    case 0:
                        System.out.println("Thoát");
                        break;
                    default:
                        System.out.println("Lựa chọn không hợp lệ!");
                }

                if (choice != 0) {
                    System.out.println("Nhấn Enter để tiếp tục...");
                    sc.nextLine();
                }

            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số!");
            } catch (Exception e) {
                System.out.println("Có lỗi xảy ra: " + e.getMessage());
            }
        } while (choice != 0);
    }

    private static void showAllRooms() {
        List<Room> rooms = roomService.getAllActiveRooms();

        if (rooms.isEmpty()) {
            System.out.println("Không có phòng nào!");
            return;
        }

        System.out.println("===== DANH SÁCH PHÒNG =====");
        for (Room room : rooms) {
            room.displayInfo();
        }
    }

    private static void addRoom() {
        System.out.println("===== THÊM PHÒNG =====");

        System.out.print("Tên phòng: ");
        String name = sc.nextLine();

        System.out.print("Sức chứa: ");
        int capacity = Integer.parseInt(sc.nextLine());

        System.out.print("Vị trí: ");
        String location = sc.nextLine();

        System.out.print("Mô tả: ");
        String description = sc.nextLine();

        Room room = new Room();
        room.setRoomName(name);
        room.setCapacity(capacity);
        room.setLocation(location);
        room.setDescription(description);
        room.setActive(true);

        boolean result = roomService.addRoom(room);

        if (result) {
            System.out.println("Thêm phòng thành công!");
        } else {
            System.out.println("Thêm phòng thất bại!");
        }
    }

    private static void updateRoom() {
        System.out.print("Nhập ID phòng cần cập nhật: ");
        int id = Integer.parseInt(sc.nextLine());

        Room existing = roomService.getRoomById(id);

        if (existing == null) {
            System.out.println("Không tìm thấy phòng!");
            return;
        }

        System.out.println("Nhập thông tin mới (Enter để giữ nguyên)");

        System.out.print("Tên phòng (" + existing.getRoomName() + "): ");
        String name = sc.nextLine();
        if (!name.isEmpty()) existing.setRoomName(name);

        System.out.print("Sức chứa (" + existing.getCapacity() + "): ");
        String capStr = sc.nextLine();
        if (!capStr.isEmpty()) existing.setCapacity(Integer.parseInt(capStr));

        System.out.print("Vị trí (" + existing.getLocation() + "): ");
        String location = sc.nextLine();
        if (!location.isEmpty()) existing.setLocation(location);

        System.out.print("Mô tả (" + existing.getDescription() + "): ");
        String desc = sc.nextLine();
        if (!desc.isEmpty()) existing.setDescription(desc);

        boolean result = roomService.updateRoom(existing);

        if (result) {
            System.out.println("Cập nhật thành công!");
        } else {
            System.out.println("Cập nhật thất bại!");
        }
    }

    private static void deleteRoom() {
        System.out.print("Nhập ID phòng cần xóa: ");
        int id = Integer.parseInt(sc.nextLine());

        boolean result = roomService.softDeleteRoom(id);

        if (result) {
            System.out.println("Xóa thành công!");
        } else {
            System.out.println("Xóa thất bại!");
        }
    }

    private static void findRoom() {
        System.out.print("Nhập ID phòng cần tìm: ");
        int id = Integer.parseInt(sc.nextLine());

        Room room = roomService.getRoomById(id);

        if (room == null) {
            System.out.println("Không tìm thấy phòng!");
        } else {
            System.out.println("===== THÔNG TIN PHÒNG =====");
            room.displayInfo();
        }
    }

    private static void addEquipmentToRoom() {
        try {
            System.out.println("===== THÊM THIẾT BỊ VÀO PHÒNG =====");
            System.out.println("\n--- DANH SÁCH PHÒNG ---");
            List<Room> rooms = roomService.getAllActiveRooms();

            if (rooms.isEmpty()) {
                System.out.println("Không có phòng nào!");
                return;
            }

            for (Room r : rooms) {
                r.displayInfo();
            }

            System.out.print("\nNhập ID phòng: ");
            int roomId = Integer.parseInt(sc.nextLine());

            Room room = roomService.getRoomById(roomId);
            if (room == null) {
                System.out.println("Phòng không tồn tại!");
                return;
            }

            EquipmentService equipmentService = new EquipmentService();
            List<Equipment> equipments = equipmentService.getAll();

            System.out.println("\n--- DANH SÁCH THIẾT BỊ ---");

            if (equipments.isEmpty()) {
                System.out.println("Không có thiết bị!");
                return;
            }

            for (Equipment e : equipments) {
                e.displayInfo();
            }

            System.out.print("\nNhập ID thiết bị: ");
            int equipmentId = Integer.parseInt(sc.nextLine());

            Equipment equipment = equipmentService.findById(equipmentId);
            if (equipment == null) {
                System.out.println("Thiết bị không tồn tại!");
                return;
            }

            System.out.print("Số lượng: ");
            int quantity = Integer.parseInt(sc.nextLine());

            if (quantity > equipment.getAvailableQuantity()) {
                System.out.println("Không đủ thiết bị trong kho!");
                return;
            }

            boolean result = roomEquipmentService.addEquipmentToRoom(roomId, equipmentId, quantity);

            if (result) {
                System.out.println("Thêm thiết bị vào phòng thành công!");
            } else {
                System.out.println("Thất bại!");
            }

        } catch (NumberFormatException e) {
            System.out.println("Vui lòng nhập số hợp lệ!");
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private static void removeEquipmentFromRoom() {
        try {
            System.out.println("===== XÓA THIẾT BỊ KHỎI PHÒNG =====");

            List<Room> rooms = roomService.getAllActiveRooms();
            if (rooms.isEmpty()) {
                System.out.println("Không có phòng!");
                return;
            }

            System.out.println("\n--- DANH SÁCH PHÒNG ---");
            for (Room r : rooms) {
                r.displayInfo();
            }

            System.out.print("\nNhập ID phòng: ");
            int roomId = Integer.parseInt(sc.nextLine());

            Room room = roomService.getRoomById(roomId);
            if (room == null) {
                System.out.println("Phòng không tồn tại!");
                return;
            }

            List<Equipment> equipments = roomEquipmentService.getEquipmentByRoom(roomId);

            if (equipments == null || equipments.isEmpty()) {
                System.out.println("Phòng này chưa có thiết bị!");
                return;
            }

            System.out.println("\n--- THIẾT BỊ TRONG PHÒNG ---");
            for (Equipment e : equipments) {
                e.displayInfo();
            }

            System.out.print("\nNhập ID thiết bị cần xóa: ");
            int equipmentId = Integer.parseInt(sc.nextLine());

            boolean exists = equipments.stream()
                    .anyMatch(e -> e.getId() == equipmentId);

            if (!exists) {
                System.out.println("Thiết bị không tồn tại trong phòng!");
                return;
            }

            System.out.print("Số lượng cần xóa: ");
            int quantity = Integer.parseInt(sc.nextLine());

            boolean result = roomEquipmentService.removeEquipmentFromRoom(roomId, equipmentId, quantity);

            if (result) {
                System.out.println("Xóa thiết bị khỏi phòng thành công!");
            } else {
                System.out.println("Thất bại!");
            }

        } catch (NumberFormatException e) {
            System.out.println("Vui lòng nhập số hợp lệ!");
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }
}