package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.StayService;
import utils.AppConstants;
import utils.DBUtils;

/**
 * DAO quan ly dich vu phat sinh trong thoi gian luu tru (bang stay_services).
 */
public class StayServiceDAO {

    public Map<Integer, List<StayService>> findGroupedByStayId() throws Exception {
        Map<Integer, List<StayService>> map = new HashMap<>();
        String sql = "SELECT ss.*, sv.service_code, sv.service_name "
                + "FROM stay_services ss "
                + "JOIN services sv ON ss.service_id = sv.service_id "
                + "ORDER BY ss.stay_id ASC, ss.used_at DESC, ss.stay_service_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                StayService item = new StayService();
                item.setStayServiceId(rs.getInt("stay_service_id"));
                item.setStayId(rs.getInt("stay_id"));
                item.setServiceId(rs.getInt("service_id"));
                item.setQuantity(rs.getInt("quantity"));
                item.setUnitPrice(rs.getDouble("unit_price"));
                item.setTotalPrice(rs.getDouble("total_price"));
                item.setUsedAt(rs.getTimestamp("used_at"));
                int recBy = rs.getInt("recorded_by");
                item.setRecordedBy(rs.wasNull() ? null : recBy);
                item.setNotes(rs.getString("notes"));
                item.setServiceCode(rs.getString("service_code"));
                item.setServiceName(rs.getString("service_name"));
                map.computeIfAbsent(item.getStayId(), k -> new ArrayList<>()).add(item);
            }
        }
        return map;
    }

    public List<StayService> findByStayId(int stayId) throws Exception {
        List<StayService> list = new ArrayList<>();
        String sql = "SELECT ss.*, sv.service_code, sv.service_name "
                + "FROM stay_services ss "
                + "JOIN services sv ON ss.service_id = sv.service_id "
                + "WHERE ss.stay_id = ? "
                + "ORDER BY ss.used_at DESC, ss.stay_service_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stayId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StayService item = new StayService();
                    item.setStayServiceId(rs.getInt("stay_service_id"));
                    item.setStayId(rs.getInt("stay_id"));
                    item.setServiceId(rs.getInt("service_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getDouble("unit_price"));
                    item.setTotalPrice(rs.getDouble("total_price"));
                    item.setUsedAt(rs.getTimestamp("used_at"));
                    int recBy = rs.getInt("recorded_by");
                    item.setRecordedBy(rs.wasNull() ? null : recBy);
                    item.setNotes(rs.getString("notes"));
                    item.setServiceCode(rs.getString("service_code"));
                    item.setServiceName(rs.getString("service_name"));
                    list.add(item);
                }
            }
        }
        return list;
    }

    public List<StayService> findByCustomerId(int customerId) throws Exception {
        List<StayService> list = new ArrayList<>();
        String sql = "SELECT ss.*, sv.service_code, sv.service_name "
                + "FROM stay_services ss "
                + "JOIN stays s ON ss.stay_id = s.stay_id "
                + "JOIN services sv ON ss.service_id = sv.service_id "
                + "WHERE s.customer_id = ? "
                + "ORDER BY ss.used_at DESC, ss.stay_service_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StayService item = new StayService();
                    item.setStayServiceId(rs.getInt("stay_service_id"));
                    item.setStayId(rs.getInt("stay_id"));
                    item.setServiceId(rs.getInt("service_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getDouble("unit_price"));
                    item.setTotalPrice(rs.getDouble("total_price"));
                    item.setUsedAt(rs.getTimestamp("used_at"));
                    int recBy = rs.getInt("recorded_by");
                    item.setRecordedBy(rs.wasNull() ? null : recBy);
                    item.setNotes(rs.getString("notes"));
                    item.setServiceCode(rs.getString("service_code"));
                    item.setServiceName(rs.getString("service_name"));
                    list.add(item);
                }
            }
        }
        return list;
    }

    /**
     * Ghi nhan dich vu phat sinh vao phieu thue dang CheckedIn.
     */
    public boolean addServiceToStay(int stayId, int serviceId, int quantity, Integer staffUserId, String notes) throws Exception {
        if (quantity <= 0) {
            throw new Exception("Số lượng dịch vụ phải lớn hơn 0.");
        }

        try (Connection conn = DBUtils.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT status FROM stays WHERE stay_id = ?")) {
                ps.setInt(1, stayId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new Exception("Không tìm thấy phiếu thuê.");
                    }
                    if (!AppConstants.STAY_CHECKED_IN.equals(rs.getString("status"))) {
                        throw new Exception("Chỉ có thể thêm dịch vụ cho phiếu thuê đang ở (CheckedIn).");
                    }
                }
            }

            double unitPrice;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT unit_price, is_active FROM services WHERE service_id = ?")) {
                ps.setInt(1, serviceId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new Exception("Không tìm thấy dịch vụ.");
                    }
                    if (!rs.getBoolean("is_active")) {
                        throw new Exception("Dịch vụ này hiện đã ngừng cung cấp.");
                    }
                    unitPrice = rs.getDouble("unit_price");
                }
            }

            double totalPrice = unitPrice * quantity;
            String sql = "INSERT INTO stay_services (stay_id, service_id, quantity, unit_price, total_price, recorded_by, notes) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, stayId);
                ps.setInt(2, serviceId);
                ps.setInt(3, quantity);
                ps.setDouble(4, unitPrice);
                ps.setDouble(5, totalPrice);
                if (staffUserId != null) {
                    ps.setInt(6, staffUserId);
                } else {
                    ps.setNull(6, Types.INTEGER);
                }
                ps.setString(7, notes);
                return ps.executeUpdate() > 0;
            }
        }
    }
}
