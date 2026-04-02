package dao.iplm;

import dao.ServiceDAO;
import model.Service;
import util.DBUtility;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceDaoiplm implements ServiceDAO {

    @Override
    public boolean addService(Service service) {
        String sql = "insert into services (service_name, unit_price, description) values (?, ?, ?)";
        try (PreparedStatement ps = DBUtility.getInstance().getConnection().prepareStatement(sql)) {
            ps.setString(1, service.getServiceName());
            ps.setBigDecimal(2, service.getUnitPrice());
            ps.setString(3, service.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateService(Service service) {
        String sql = "update services set service_name=?, unit_price=?, description=? where id=? and is_deleted=0";
        try (PreparedStatement ps = DBUtility.getInstance().getConnection().prepareStatement(sql)) {
            ps.setString(1, service.getServiceName());
            ps.setBigDecimal(2, service.getUnitPrice());
            ps.setString(3, service.getDescription());
            ps.setInt(4, service.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean softDeleteService(int serviceId) {
        String sql = "update services set is_deleted=1, deleted_at=now() where id=? and is_deleted=0";
        try (PreparedStatement ps = DBUtility.getInstance().getConnection().prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Service> getAllServices() {
        List<Service> list = new ArrayList<>();
        String sql = "select * from services where is_deleted = 0";
        try (Statement st = DBUtility.getInstance().getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Service s = new Service();
                s.setId(rs.getInt("id"));
                s.setServiceName(rs.getString("service_name"));
                s.setUnitPrice(rs.getBigDecimal("unit_price"));
                s.setDescription(rs.getString("description"));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public Service getServiceById(int id) {
        String sql = "select * from services where id = ? and is_deleted = 0";
        try (PreparedStatement ps = DBUtility.getInstance().getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Service s = new Service();
                s.setId(rs.getInt("id"));
                s.setServiceName(rs.getString("service_name"));
                s.setUnitPrice(rs.getBigDecimal("unit_price"));
                s.setDescription(rs.getString("description"));
                return s;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}