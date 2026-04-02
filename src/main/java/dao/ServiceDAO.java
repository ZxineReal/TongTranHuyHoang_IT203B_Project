package dao;

import model.Service;
import java.util.List;

public interface ServiceDAO {
    boolean addService(Service service);
    boolean updateService(Service service);
    boolean softDeleteService(int serviceId);
    List<Service> getAllServices();
    Service getServiceById(int id);
}