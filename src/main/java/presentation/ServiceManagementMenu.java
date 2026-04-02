package presentation;

import model.Service;
import service.ServiceService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class ServiceManagementMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final ServiceService serviceService = new ServiceService();

    public static void showMenu() {
        int choice = 0;

        do {
            try {
                System.out.println("""
                        +--------------------------------------------------------+
                        |                     Service Menu                       |
                        +--------------------------------------------------------+
                        | 1. Hiển thị danh sách dịch vụ                          |
                        | 2. Thêm dịch vụ mới                                    |
                        | 3. Cập nhật dịch vụ                                    |
                        | 4. Xóa dịch vụ                                         |
                        | 5. Tìm kiếm dịch vụ                                    |
                        | 0. Thoát                                               |
                        +--------------------------------------------------------+
                        Lựa chọn của bạn:
                        """);

                choice = Integer.parseInt(sc.nextLine().trim());

                switch (choice) {
                    case 1:
                        serviceService.printAllServices();
                        break;

                    case 2:
                        addNewService();
                        break;

                    case 3:
                        updateService();
                        break;

                    case 4:
                        deleteService();
                        break;

                    case 5:
                        searchService();
                        break;

                    case 0:
                        System.out.println("Thoát quản lý dịch vụ.");
                        break;

                    default:
                        System.out.println("Lựa chọn không hợp lệ! Vui lòng chọn từ 0 đến 5.");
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

    private static void addNewService() {
        System.out.println("\n--- Thêm dịch vụ mới ---");

        System.out.print("Nhập tên dịch vụ: ");
        String serviceName = sc.nextLine().trim();

        System.out.print("Nhập đơn giá (VND): ");
        BigDecimal unitPrice = new BigDecimal(sc.nextLine().trim());

        System.out.print("Nhập mô tả (hoặc Enter nếu không có): ");
        String description = sc.nextLine().trim();

        Service service = new Service();
        service.setServiceName(serviceName);
        service.setUnitPrice(unitPrice);
        service.setDescription(description.isEmpty() ? null : description);

        boolean success = serviceService.addService(service);
        if (success) {
            System.out.println("Thêm dịch vụ thành công!");
        } else {
            System.out.println("Thêm dịch vụ thất bại!");
        }
    }

    private static void updateService() {
        serviceService.printAllServices();
        System.out.print("\nNhập ID dịch vụ cần cập nhật: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        Service service = serviceService.getServiceById(id);
        if (service == null) {
            System.out.println("Không tìm thấy dịch vụ có ID = " + id);
            return;
        }

        System.out.println("Đang cập nhật dịch vụ: " + service.getServiceName());

        System.out.print("Tên dịch vụ mới (Enter giữ nguyên): ");
        String name = sc.nextLine().trim();
        if (!name.isEmpty()) service.setServiceName(name);

        System.out.print("Đơn giá mới (Enter giữ nguyên): ");
        String priceStr = sc.nextLine().trim();
        if (!priceStr.isEmpty()) {
            service.setUnitPrice(new BigDecimal(priceStr));
        }

        System.out.print("Mô tả mới (Enter giữ nguyên): ");
        String desc = sc.nextLine().trim();
        if (!desc.isEmpty()) service.setDescription(desc);

        boolean success = serviceService.updateService(service);
        if (success) {
            System.out.println("Cập nhật dịch vụ thành công!");
        } else {
            System.out.println("Cập nhật thất bại!");
        }
    }

    private static void deleteService() {
        serviceService.printAllServices();
        System.out.print("\nNhập ID dịch vụ cần xóa: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        System.out.print("Bạn có chắc muốn xóa dịch vụ ID " + id + "? (y/n): ");
        String confirm = sc.nextLine().trim().toLowerCase();

        if (confirm.equals("y")) {
            boolean success = serviceService.deleteService(id);
            if (success) {
                System.out.println("Xóa dịch vụ thành công (xóa mềm)!");
            } else {
                System.out.println("Xóa thất bại! Dịch vụ không tồn tại hoặc đã bị xóa.");
            }
        } else {
            System.out.println("Đã hủy thao tác xóa.");
        }
    }

    private static void searchService() {
        System.out.print("\nNhập từ khóa tìm kiếm (tên dịch vụ): ");
        String keyword = sc.nextLine().trim().toLowerCase();

        List<Service> list = serviceService.getAllServices();
        boolean found = false;

        System.out.println("\nKết quả tìm kiếm cho: \"" + keyword + "\"");
        System.out.println("-".repeat(80));

        for (Service s : list) {
            if (s.getServiceName().toLowerCase().contains(keyword)) {
                System.out.printf("ID: %-5d | Tên: %-25s | Đơn giá: %-15s | Mô tả: %s\n",
                        s.getId(),
                        s.getServiceName(),
                        s.getUnitPrice(),
                        (s.getDescription() != null ? s.getDescription() : "Không có"));
                found = true;
            }
        }

        if (!found) {
            System.out.println("Không tìm thấy dịch vụ nào phù hợp.");
        }
    }
}