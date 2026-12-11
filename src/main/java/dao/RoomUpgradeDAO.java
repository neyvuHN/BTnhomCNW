package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.RoomUpgrade;
import utils.AppConstants;
import utils.DBUtils;

/**
 * DAO xu ly nang cap / doi phong trong thoi gian luu tru (bang room_upgrades).
 */
public class RoomUpgradeDAO {

    public List<RoomUpgrade> findByStayId(int stayId) throws Exception {
        List<RoomUpgrade> list = new ArrayList<>();
        String sql = "SELECT ru.*, ro.room_number AS old_room_number, rn.room_number AS new_room_number "
                + "FROM room_upgrades ru "
                + "JOIN rooms ro ON ru.old_room_id = ro.room_id "
                + "JOIN rooms rn ON ru.new_room_id = rn.room_id "
                + "WHERE ru.stay_id = ? "
                + "ORDER BY ru.upgrade_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stayId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Map<Integer, List<RoomUpgrade>> findGroupedByStayId() throws Exception {
        Map<Integer, List<RoomUpgrade>> map = new HashMap<>();
        String sql = "SELECT ru.*, ro.room_number AS old_room_number, rn.room_number AS new_room_number "
                + "FROM room_upgrades ru "
                + "JOIN rooms ro ON ru.old_room_id = ro.room_id "
                + "JOIN rooms rn ON ru.new_room_id = rn.room_id "
                + "ORDER BY ru.upgrade_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RoomUpgrade ru = mapRow(rs);
                map.computeIfAbsent(ru.getStayId(), k -> new ArrayList<>()).add(ru);
            }
        }
        return map;
    }

    public boolean upgradeRoom(int stayId, int newRoomId, double ignoredClientRate,
                               String reason, Integer staffUserId) throws Exception {
        return upgradeRoom(stayId, newRoomId, reason, staffUserId);
    }

    /**
     * Doi / nang cap phong cho phieu thue dang CheckedIn:
     * - Lay don gia phong moi truc tiep tu bang rooms (is_active = 1, Available)
     * - Kiem tra kha nang dap ung cua hang phong moi trong thoi gian luu tru con lai
     * - Phong cu -> Cleaning + tao task Cleaning trong room_maintenance_logs, phong moi -> Occupied
     * - Tinh dung chenh lech gia ke ca khi doi phong nhieu lan (khong tinh trung chenh lech)
     */
    public boolean upgradeRoom(int stayId, int newRoomId, String reason, Integer staffUserId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            int oldRoomId;
            Integer bookingId;
            double stayInitialRate;
            Date expectedCheckOut;

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT room_id, booking_id, nightly_rate, expected_check_out, status FROM stays WHERE stay_id = ? FOR UPDATE")) {
                ps.setInt(1, stayId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Không tìm thấy phiếu thuê.");
                    }
                    if (!AppConstants.STAY_CHECKED_IN.equals(rs.getString("status"))) {
                        throw new IllegalStateException("Chỉ có thể đổi/nâng cấp phòng khi phiếu thuê đang ở (CheckedIn).");
                    }
                    oldRoomId = rs.getInt("room_id");
                    int bId = rs.getInt("booking_id");
                    bookingId = rs.wasNull() ? null : bId;
                    stayInitialRate = rs.getDouble("nightly_rate");
                    expectedCheckOut = rs.getDate("expected_check_out");
                }
            }

            if (oldRoomId == newRoomId) {
                throw new IllegalArgumentException("Phòng mới phải khác phòng hiện tại.");
            }

            int oldRoomTypeId = 0;
            double oldRoomCatalogRate = stayInitialRate;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT room_type_id, price_per_night FROM rooms WHERE room_id = ? FOR UPDATE")) {
                ps.setInt(1, oldRoomId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        oldRoomTypeId = rs.getInt("room_type_id");
                        oldRoomCatalogRate = rs.getDouble("price_per_night");
                    }
                }
            }

            int newRoomTypeId;
            double newRoomRate;
            String newRoomStatus;
            boolean newRoomActive;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT room_type_id, price_per_night, status, is_active FROM rooms WHERE room_id = ? FOR UPDATE")) {
                ps.setInt(1, newRoomId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Không tìm thấy phòng mới.");
                    }
                    newRoomTypeId = rs.getInt("room_type_id");
                    newRoomRate = rs.getDouble("price_per_night");
                    newRoomStatus = rs.getString("status");
                    newRoomActive = rs.getBoolean("is_active");
                }
            }

            if (!newRoomActive) {
                throw new IllegalStateException("Phòng mới hiện đã ngừng khai thác.");
            }
            if (!AppConstants.ROOM_AVAILABLE.equals(newRoomStatus)) {
                throw new IllegalStateException("Phòng mới hiện không ở trạng thái Available (" + newRoomStatus + ").");
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT 1 FROM stays WHERE room_id = ? AND status = ? LIMIT 1")) {
                ps.setInt(1, newRoomId);
                ps.setString(2, AppConstants.STAY_CHECKED_IN);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalStateException("Phòng mới đang có lượt lưu trú khác chưa trả.");
                    }
                }
            }

            LocalDate today = LocalDate.now();
            LocalDate outDate = (expectedCheckOut != null && expectedCheckOut.toLocalDate().isAfter(today))
                    ? expectedCheckOut.toLocalDate()
                    : today.plusDays(1);

            // Kiem tra hang phong moi con du phong dap ung lich dat trong khoang [today, outDate)
            if (newRoomTypeId != oldRoomTypeId) {
                int remainingCap = countUnreservedRoomsForType(
                        conn, newRoomTypeId, Date.valueOf(today), Date.valueOf(outDate), null);
                if (remainingCap < 1) {
                    throw new IllegalStateException("Hạng phòng mới không còn dư phòng trống trong thời gian lưu trú còn lại (đã có đơn đặt trước).");
                }
            }

            int priorUpgradeCount = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM room_upgrades WHERE stay_id = ?")) {
                ps.setInt(1, stayId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        priorUpgradeCount = rs.getInt(1);
                    }
                }
            }

            // Lan doi dau tien tinh chenh lech so voi gia check-in; tu lan 2 tinh so voi gia phong hien tai de khong tinh trung
            double effectiveOldRate = (priorUpgradeCount == 0) ? stayInitialRate : oldRoomCatalogRate;

            long remainingNights = 1;
            if (expectedCheckOut != null) {
                long diff = ChronoUnit.DAYS.between(today, expectedCheckOut.toLocalDate());
                if (diff > 1) {
                    remainingNights = diff;
                }
            }
            double priceDiff = (newRoomRate - effectiveOldRate) * remainingNights;

            // Phong moi -> Occupied, phong cu -> Cleaning + tao task ve sinh
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE rooms SET status = ? WHERE room_id = ?")) {
                ps.setString(1, AppConstants.ROOM_OCCUPIED);
                ps.setInt(2, newRoomId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE rooms SET status = ? WHERE room_id = ?")) {
                ps.setString(1, AppConstants.ROOM_CLEANING);
                ps.setInt(2, oldRoomId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO room_maintenance_logs (room_id, stay_id, task_type, issue_description, status, reported_by, notes) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                ps.setInt(1, oldRoomId);
                ps.setInt(2, stayId);
                ps.setString(3, AppConstants.TASK_CLEANING);
                ps.setString(4, "Dọn dẹp phòng sau khi khách đổi/nâng cấp phòng");
                ps.setString(5, AppConstants.TASK_STATUS_PENDING);
                if (staffUserId != null) {
                    ps.setInt(6, staffUserId);
                } else {
                    ps.setNull(6, Types.INTEGER);
                }
                ps.setString(7, "Tự động tạo khi đổi phòng sang #" + newRoomId);
                ps.executeUpdate();
            }

            // Giu nguyen stays.nightly_rate goc de hoa don tinh room_charge + SUM(price_difference) chinh xac
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE stays SET room_id = ? WHERE stay_id = ?")) {
                ps.setInt(1, newRoomId);
                ps.setInt(2, stayId);
                ps.executeUpdate();
            }

            String safeReason = (reason != null && !reason.trim().isEmpty())
                    ? reason.trim()
                    : "Đổi / nâng cấp phòng theo yêu cầu";
            String insertSql = "INSERT INTO room_upgrades (stay_id, old_room_id, new_room_id, reason, price_difference, handled_by) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, stayId);
                ps.setInt(2, oldRoomId);
                ps.setInt(3, newRoomId);
                ps.setString(4, safeReason.length() > 255 ? safeReason.substring(0, 255) : safeReason);
                ps.setDouble(5, priceDiff);
                if (staffUserId != null) {
                    ps.setInt(6, staffUserId);
                } else {
                    ps.setNull(6, Types.INTEGER);
                }
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private int countUnreservedRoomsForType(Connection conn, int roomTypeId, Date checkIn, Date checkOut, Integer excludeBookingId) throws Exception {
        String sql = "SELECT "
                + "  (SELECT COUNT(*) FROM rooms r WHERE r.room_type_id = ? AND r.is_active = 1 AND r.status IN ('Available', 'Occupied')) AS usable_rooms, "
                + "  COALESCE((SELECT SUM(GREATEST(0, b.room_quantity - (SELECT COUNT(*) FROM stays s0 WHERE s0.booking_id = b.booking_id))) "
                + "            FROM bookings b "
                + "            WHERE b.room_type_id = ? "
                + "              AND ( "
                + "                   (b.status = 'Confirmed' AND (b.paid_deposit >= b.required_deposit OR b.deposit_due_at IS NULL OR b.deposit_due_at > NOW())) "
                + "                OR (b.status = 'Pending' AND (b.hold_expires_at IS NULL OR b.hold_expires_at > NOW())) "
                + "                OR b.status = 'CheckedIn' "
                + "              ) "
                + "              AND b.check_in_date < ? AND b.check_out_date > ? "
                + (excludeBookingId != null ? " AND b.booking_id <> ? " : "")
                + "  ), 0) AS booked_qty, "
                + "  (SELECT COUNT(*) FROM stays s JOIN rooms r2 ON s.room_id = r2.room_id "
                + "   WHERE r2.room_type_id = ? AND s.status = 'CheckedIn' "
                + "     AND DATE(s.actual_check_in) < ? "
                + "     AND GREATEST(s.expected_check_out, DATE_ADD(CURDATE(), INTERVAL 1 DAY)) > ?) AS stayed_qty";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setInt(idx++, roomTypeId);
            ps.setInt(idx++, roomTypeId);
            ps.setDate(idx++, checkOut);
            ps.setDate(idx++, checkIn);
            if (excludeBookingId != null) {
                ps.setInt(idx++, excludeBookingId);
            }
            ps.setInt(idx++, roomTypeId);
            ps.setDate(idx++, checkOut);
            ps.setDate(idx++, checkIn);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Math.max(0, rs.getInt("usable_rooms") - rs.getInt("booked_qty") - rs.getInt("stayed_qty"));
                }
            }
        }
        return 0;
    }

    private RoomUpgrade mapRow(ResultSet rs) throws Exception {
        RoomUpgrade ru = new RoomUpgrade();
        ru.setUpgradeId(rs.getInt("upgrade_id"));
        ru.setStayId(rs.getInt("stay_id"));
        ru.setOldRoomId(rs.getInt("old_room_id"));
        ru.setNewRoomId(rs.getInt("new_room_id"));
        ru.setChangedAt(rs.getTimestamp("changed_at"));
        ru.setReason(rs.getString("reason"));
        ru.setPriceDifference(rs.getDouble("price_difference"));
        int hb = rs.getInt("handled_by");
        ru.setHandledBy(rs.wasNull() ? null : hb);
        ru.setOldRoomNumber(rs.getString("old_room_number"));
        ru.setNewRoomNumber(rs.getString("new_room_number"));
        return ru;
    }
}
