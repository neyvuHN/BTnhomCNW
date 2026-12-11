package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import model.Service;
import utils.DBUtils;

/**
 * DAO quan ly danh muc dich vu phat sinh (bang services).
 */
public class ServiceDAO {

    private Service mapRow(ResultSet rs) throws Exception {
        Service s = new Service();
        s.setServiceId(rs.getInt("service_id"));
        s.setServiceCode(rs.getString("service_code"));
        s.setServiceName(rs.getString("service_name"));
        s.setDescription(rs.getString("description"));
        s.setUnitPrice(rs.getDouble("unit_price"));
        s.setActive(rs.getBoolean("is_active"));
        return s;
    }

    /**
     * Tim kiem va liet ke dich vu theo tu khoa (ma, ten, mo ta) va trang thai.
     */
    public List<Service> search(String keyword, Boolean activeOnly) throws Exception {
        List<Service> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT service_id, service_code, service_name, description, unit_price, is_active FROM services WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (service_code LIKE ? OR service_name LIKE ? OR description LIKE ?)");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (activeOnly != null) {
            sql.append(" AND is_active = ?");
            params.add(activeOnly ? 1 : 0);
        }
        sql.append(" ORDER BY service_id DESC");

        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Service findById(int serviceId) throws Exception {
        String sql = "SELECT service_id, service_code, service_name, description, unit_price, is_active FROM services WHERE service_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByCode(String serviceCode, Integer excludeId) throws Exception {
        String sql = "SELECT 1 FROM services WHERE service_code = ?"
                + (excludeId != null ? " AND service_id <> ?" : "");
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, serviceCode);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean create(Service s) throws Exception {
        String sql = "INSERT INTO services (service_code, service_name, description, unit_price, is_active) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getServiceCode());
            ps.setString(2, s.getServiceName());
            ps.setString(3, s.getDescription());
            ps.setDouble(4, s.getUnitPrice());
            ps.setBoolean(5, s.isActive());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Service s) throws Exception {
        String sql = "UPDATE services SET service_code = ?, service_name = ?, description = ?, unit_price = ?, is_active = ? WHERE service_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getServiceCode());
            ps.setString(2, s.getServiceName());
            ps.setString(3, s.getDescription());
            ps.setDouble(4, s.getUnitPrice());
            ps.setBoolean(5, s.isActive());
            ps.setInt(6, s.getServiceId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean toggleActive(int serviceId, boolean active) throws Exception {
        String sql = "UPDATE services SET is_active = ? WHERE service_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, serviceId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isUsed(int serviceId) throws Exception {
        String sql = "SELECT COUNT(*) FROM stay_services WHERE service_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean deleteIfUnused(int serviceId) throws Exception {
        if (isUsed(serviceId)) {
            return false;
        }
        String sql = "DELETE FROM services WHERE service_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            return ps.executeUpdate() > 0;
        }
    }
}
