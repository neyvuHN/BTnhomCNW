package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import utils.AppConstants;
import utils.DBUtils;

/**
 * DAO xu ly nang cap / doi phong trong thoi gian luu tru (bang room_upgrades).
 */
public class RoomUpgradeDAO {

    /**
     * Doi / nang cap phong cho phieu thue dang CheckedIn.
     * - Phong cu -> Cleaning, phong moi -> Occupied
     * - Cap nhat stays.room_id, stays.nightly_rate
     * - Tinh chenh lech gia cho so dem con lai va luu room_upgrades
     */
    public boolean upgradeRoom(int stayId, int newRoomId, double newNightlyRate,
                               String reason, Integer staffUserId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            int oldRoomId;
            double oldRate;
            Date expectedCheckOut;

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT room_id, nightly_rate, expected_check_out, status FROM stays WHERE stay_id = ? FOR UPDATE")) {
                ps.setInt(1, stayId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new Exception("Không tìm thấy phiếu thuê.");
                    }
                    if (!AppConstants.STAY_CHECKED_IN.equals(rs.getString("status"))) {
                        throw new Exception("Chỉ có thể đổi/nâng cấp phòng khi phiếu thuê đang ở (CheckedIn).");
                    }
                    oldRoomId = rs.getInt("room_id");
                    oldRate = rs.getDouble("nightly_rate");
                    expectedCheckOut = rs.getDate("expected_check_out");
                }
            }

            if (oldRoomId == newRoomId) {
                throw new Exception("Phòng mới phải khác phòng hiện tại.");
            }

            // Chuyen phong moi -> Occupied (phai dang Available)
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE rooms SET status = ? WHERE room_id = ? AND status = ?")) {
                ps.setString(1, AppConstants.ROOM_OCCUPIED);
                ps.setInt(2, newRoomId);
                ps.setString(3, AppConstants.ROOM_AVAILABLE);
                if (ps.executeUpdate() == 0) {
                    throw new Exception("Phòng mới hiện không ở trạng thái Available.");
                }
            }

            // Chuyen phong cu -> Cleaning
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE rooms SET status = ? WHERE room_id = ?")) {
                ps.setString(1, AppConstants.ROOM_CLEANING);
                ps.setInt(2, oldRoomId);
                ps.executeUpdate();
            }

            long remainingNights = 1;
            if (expectedCheckOut != null) {
                long diff = ChronoUnit.DAYS.between(LocalDate.now(), expectedCheckOut.toLocalDate());
                if (diff > 1) {
                    remainingNights = diff;
                }
            }
            double priceDiff = Math.max(0.0, (newNightlyRate - oldRate) * remainingNights);

            // Cap nhat phong moi cho stay (giu nguyen nightly_rate goc de khong tinh trung chenh lech trong hoa don)
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE stays SET room_id = ? WHERE stay_id = ?")) {
                ps.setInt(1, newRoomId);
                ps.setInt(2, stayId);
                ps.executeUpdate();
            }

            // Luu lich su room_upgrades
            String insertSql = "INSERT INTO room_upgrades (stay_id, old_room_id, new_room_id, reason, price_difference, handled_by) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, stayId);
                ps.setInt(2, oldRoomId);
                ps.setInt(3, newRoomId);
                ps.setString(4, reason);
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
                } catch (Exception ignored) {}
            }
        }
    }
}
