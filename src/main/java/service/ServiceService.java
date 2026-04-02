package service;

import dao.ServiceDAO;
import dao.iplm.ServiceDaoiplm;
import model.Service;

import java.math.BigDecimal;
import java.util.List;

public class ServiceService {

    private ServiceDAO serviceDAO;

    public ServiceService() {
        this.serviceDAO = new ServiceDaoiplm();
    }

    public boolean addService(Service service) {
        if (service == null || service.getServiceName() == null || service.getServiceName().trim().isEmpty()) {
            System.out.println("Tên dịch vụ không được để trống!");
            return false;
        }
        if (service.getUnitPrice() == null || service.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Đơn giá phải lớn hơn 0!");
            return false;
        }
        return serviceDAO.addService(service);
    }

    public boolean updateService(Service service) {
        if (service == null || service.getId() <= 0) {
            System.out.println("Thông tin dịch vụ không hợp lệ!");
            return false;
        }
        return serviceDAO.updateService(service);
    }

    public boolean deleteService(int serviceId) {
        if (serviceId <= 0) {
            System.out.println("ID dịch vụ không hợp lệ!");
            return false;
        }
        return serviceDAO.softDeleteService(serviceId);
    }

    public List<Service> getAllServices() {
        return serviceDAO.getAllServices();
    }

    public Service getServiceById(int id) {
        return serviceDAO.getServiceById(id);
    }

    public void printAllServices() {
        List<Service> list = getAllServices();
        if (list.isEmpty()) {
            System.out.println("Chưa có dịch vụ nào trong hệ thống.");
            return;
        }

        System.out.println("\n" + "=".repeat(90));
        System.out.printf("%-5s %-25s %-15s %-40s\n",
                "ID", "TÊN DỊCH VỤ", "ĐƠN GIÁ", "MÔ TẢ");
        System.out.println("-".repeat(90));

        for (Service s : list) {
            System.out.printf("%-5d %-25s %-15s %-40s\n",
                    s.getId(),
                    s.getServiceName(),
                    s.getUnitPrice(),
                    (s.getDescription() != null ? s.getDescription() : "Không có"));
        }
        System.out.println("=".repeat(90));
    }
}