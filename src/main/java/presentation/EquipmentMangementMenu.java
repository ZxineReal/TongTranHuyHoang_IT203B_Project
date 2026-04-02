package presentation;

import model.Equipment;
import service.EquipmentService;

import java.util.List;
import java.util.Scanner;

public class EquipmentMangementMenu {
    private static final Scanner sc = new Scanner(System.in);
    private static final EquipmentService service = new EquipmentService();

    public static void showMenu() {
        int choice = 0;

        do {
            try {
                System.out.println("""
                        +--------------------------------------------------------+
                        |                    Equipment Menu                      |
                        +--------------------------------------------------------+
                        | 1. Hiển thị danh sách thiết bị                         |
                        | 2. Thêm thiết bị                                       |
                        | 3. Cập nhật thiết bị                                   |
                        | 4. Xóa thiết bị                                        |
                        | 5. Tìm kiếm thiết bị                                   |
                        | 0. Thoát                                               |
                        +--------------------------------------------------------+
                        """);

                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1:
                        showAll();
                        break;
                    case 2:
                        add();
                        break;
                    case 3:
                        update();
                        break;
                    case 4:
                        delete();
                        break;
                    case 5:
                        find();
                        break;
                    case 0:
                        System.out.println("Thoát");
                        return;
                }

                if (choice != 0) {
                    System.out.println("Enter để tiếp tục...");
                    sc.nextLine();
                }

            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số!");
                sc.nextLine();
            } catch (Exception e) {
                System.out.println("Lỗi: " + e.getMessage());
            }

        } while (choice != 0);
    }

    private static void showAll() {
        List<Equipment> list = service.getAll();
        list.forEach(Equipment::displayInfo);
    }

    private static void add() {
        System.out.print("Tên: ");
        String name = sc.nextLine();

        System.out.print("Số lượng: ");
        int qty = Integer.parseInt(sc.nextLine());

        System.out.print("Trạng thái (good/repair/broken): ");
        String status = sc.nextLine();

        System.out.print("Mô tả: ");
        String desc = sc.nextLine();

        Equipment e = new Equipment();
        e.setEquipmentName(name);
        e.setAvailableQuantity(qty);
        e.setStatus(status);
        e.setDescription(desc);
        e.setIs_active(true);

        System.out.println(service.add(e) ? "Thêm thành công" : "Thêm thất bại");
    }

    private static void update() {
        System.out.print("ID: ");
        int id = Integer.parseInt(sc.nextLine());

        Equipment e = service.findById(id);
        if (e == null) {
            System.out.println("Không tìm thấy!");
            return;
        }

        System.out.print("Tên (" + e.getEquipmentName() + "): ");
        String name = sc.nextLine();
        if (!name.isEmpty()) e.setEquipmentName(name);

        System.out.print("Số lượng (" + e.getAvailableQuantity() + "): ");
        String qty = sc.nextLine();
        if (!qty.isEmpty()) e.setAvailableQuantity(Integer.parseInt(qty));

        System.out.print("Trạng thái (" + e.getStatus() + "): ");
        String status = sc.nextLine();
        if (!status.isEmpty()) e.setStatus(status);

        System.out.print("Mô tả: ");
        String desc = sc.nextLine();
        if (!desc.isEmpty()) e.setDescription(desc);

        System.out.println(service.update(e) ? "Cập nhật thành công" : "Thất bại");
    }

    private static void delete() {
        System.out.print("ID: ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.println(service.delete(id) ? "Xóa thành công" : "Thất bại");
    }

    private static void find() {
        System.out.print("ID: ");
        int id = Integer.parseInt(sc.nextLine());

        Equipment e = service.findById(id);
        if (e != null) e.displayInfo();
        else System.out.println("Không tìm thấy!");
    }
}