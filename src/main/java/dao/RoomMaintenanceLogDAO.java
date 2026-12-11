package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import model.Room;
import model.RoomMaintenanceLog;
import utils.AppConstants;
import utils.DBUtils;

/**
 * DAO quan ly ve sinh va bao tri phong (bang room_maintenance_logs).
 */
public class RoomMaintenanceLogDAO {

    public List<Room> findRoomsByStatuses(String... statuses) throws Exception {
        List<Room> list = new ArrayList<>();
        if (statuses == null || statuses.length == 0) {
            return list;
        }
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < statuses.length; i++) {
            if (i > 0) placeholders.append(",");
            placeholders.append("?");
        }
        String sql = "SELECT r.room_id, r.room_number, r.room_type_id, r.floor, r.status, rt.type_name AS room_type_name "
                + "FROM rooms r "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "WHERE r.is_active = 1 AND r.status IN (" + placeholders + ") "
                + "ORDER BY r.room_number ASC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < statuses.length; i++) {
                ps.setString(i + 1, statuses[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Room r = new Room();
                    r.setRoomId(rs.getInt("room_id"));
                    r.setRoomNumber(rs.getString("room_number"));
                    r.setRoomTypeId(rs.getInt("room_type_id"));
                    r.setFloor(rs.getInt("floor"));
                    r.setStatus(rs.getString("status"));
                    r.setRoomTypeName(rs.getString("room_type_name"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    public List<RoomMaintenanceLog> findByRoomId(int roomId) throws Exception {
        List<RoomMaintenanceLog> list = new ArrayList<>();
        String sql = "SELECT l.*, r.room_number, u.full_name AS reporter_name "
                + "FROM room_maintenance_logs l "
                + "JOIN rooms r ON l.room_id = r.room_id "
                + "LEFT JOIN users u ON l.reported_by = u.user_id "
                + "WHERE l.room_id = ? "
                + "ORDER BY l.log_id DESC LIMIT 20";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RoomMaintenanceLog log = new RoomMaintenanceLog();
                    log.setLogId(rs.getInt("log_id"));
                    log.setRoomId(rs.getInt("room_id"));
                    int stayId = rs.getInt("stay_id");
                    log.setStayId(rs.wasNull() ? null : stayId);
                    log.setTaskType(rs.getString("task_type"));
                    log.setIssueDescription(rs.getString("issue_description"));
                    log.setStatus(rs.getString("status"));
                    int repBy = rs.getInt("reported_by");
                    log.setReportedBy(rs.wasNull() ? null : repBy);
                    int assTo = rs.getInt("assigned_to");
                    log.setAssignedTo(rs.wasNull() ? null : assTo);
                    log.setCreatedAt(rs.getTimestamp("created_at"));
                    log.setStartedAt(rs.getTimestamp("started_at"));
                    log.setCompletedAt(rs.getTimestamp("completed_at"));
                    log.setNotes(rs.getString("notes"));
                    log.setRoomNumber(rs.getString("room_number"));
                    list.add(log);
                }
            }
        }
        return list;
    }

    public List<RoomMaintenanceLog> findAllLogs(String taskType, String status) throws Exception {
        List<RoomMaintenanceLog> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT l.*, r.room_number, u.full_name AS reporter_name "
                + "FROM room_maintenance_logs l "
                + "JOIN rooms r ON l.room_id = r.room_id "
                + "LEFT JOIN users u ON l.reported_by = u.user_id "
                + "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (taskType != null && !taskType.isEmpty() && !"all".equalsIgnoreCase(taskType)) {
            sql.append(" AND l.task_type = ?");
            params.add(taskType);
        }
        if (status != null && !status.isEmpty() && !"all".equalsIgnoreCase(status)) {
            sql.append(" AND l.status = ?");
            params.add(status);
        }
        sql.append(" ORDER BY l.log_id DESC");

        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RoomMaintenanceLog log = new RoomMaintenanceLog();
                    log.setLogId(rs.getInt("log_id"));
                    log.setRoomId(rs.getInt("room_id"));
                    int stayId = rs.getInt("stay_id");
                    log.setStayId(rs.wasNull() ? null : stayId);
                    log.setTaskType(rs.getString("task_type"));
                    log.setIssueDescription(rs.getString("issue_description"));
                    log.setStatus(rs.getString("status"));
                    int repBy = rs.getInt("reported_by");
                    log.setReportedBy(rs.wasNull() ? null : repBy);
                    int assTo = rs.getInt("assigned_to");
                    log.setAssignedTo(rs.wasNull() ? null : assTo);
                    log.setCreatedAt(rs.getTimestamp("created_at"));
                    log.setStartedAt(rs.getTimestamp("started_at"));
                    log.setCompletedAt(rs.getTimestamp("completed_at"));
                    log.setNotes(rs.getString("notes"));
                    log.setRoomNumber(rs.getString("room_number"));
                    list.add(log);
                }
            }
        }
        return list;
    }

    /**
     * Hoan tat ve sinh phong Cleaning -> Available va luu log.
     */
    public boolean completeCleaning(int roomId, Integer staffUserId, String notes) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE rooms SET status = ? WHERE room_id = ? AND status = ?")) {
                ps.setString(1, AppConstants.ROOM_AVAILABLE);
                ps.setInt(2, roomId);
                ps.setString(3, AppConstants.ROOM_CLEANING);
                if (ps.executeUpdate() == 0) {
                    throw new Exception("Phòng không ở trạng thái Cleaning.");
                }
            }

            int closedExisting = 0;
            String closeExistingSql = "UPDATE room_maintenance_logs "
                    + "SET status = ?, assigned_to = ?, started_at = COALESCE(started_at, NOW()), completed_at = NOW(), "
                    + "    notes = COALESCE(?, notes) "
                    + "WHERE room_id = ? AND task_type = ? AND status IN (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(closeExistingSql)) {
                ps.setString(1, AppConstants.TASK_STATUS_COMPLETED);
                if (staffUserId != null) {
                    ps.setInt(2, staffUserId);
                } else {
                    ps.setNull(2, Types.INTEGER);
                }
                ps.setString(3, (notes != null && !notes.trim().isEmpty()) ? notes.trim() : null);
                ps.setInt(4, roomId);
                ps.setString(5, AppConstants.TASK_CLEANING);
                ps.setString(6, AppConstants.TASK_STATUS_PENDING);
                ps.setString(7, AppConstants.TASK_STATUS_IN_PROGRESS);
                closedExisting = ps.executeUpdate();
            }

            if (closedExisting == 0) {
                String logSql = "INSERT INTO room_maintenance_logs (room_id, task_type, issue_description, status, "
                        + "reported_by, assigned_to, started_at, completed_at, notes) "
                        + "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW(), ?)";
                try (PreparedStatement ps = conn.prepareStatement(logSql)) {
                    ps.setInt(1, roomId);
                    ps.setString(2, AppConstants.TASK_CLEANING);
                    ps.setString(3, "Dọn phòng sau khi khách trả phòng");
                    ps.setString(4, AppConstants.TASK_STATUS_COMPLETED);
                    if (staffUserId != null) {
                        ps.setInt(5, staffUserId);
                        ps.setInt(6, staffUserId);
                    } else {
                        ps.setNull(5, Types.INTEGER);
                        ps.setNull(6, Types.INTEGER);
                    }
                    ps.setString(7, notes);
                    ps.executeUpdate();
                }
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

    /**
     * Ghi nhan su co bao tri: chuyen phong -> Maintenance va tao log Pending.
     */
    public boolean reportMaintenance(int roomId, String issueDescription, Integer staffUserId, String notes) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE rooms SET status = ? WHERE room_id = ? AND status <> ?")) {
                ps.setString(1, AppConstants.ROOM_MAINTENANCE);
                ps.setInt(2, roomId);
                ps.setString(3, AppConstants.ROOM_OCCUPIED);
                if (ps.executeUpdate() == 0) {
                    throw new Exception("Không thể chuyển phòng đang có khách (Occupied) sang bảo trì.");
                }
            }

            String logSql = "INSERT INTO room_maintenance_logs (room_id, task_type, issue_description, status, "
                    + "reported_by, notes) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(logSql)) {
                ps.setInt(1, roomId);
                ps.setString(2, AppConstants.TASK_MAINTENANCE);
                ps.setString(3, issueDescription);
                ps.setString(4, AppConstants.TASK_STATUS_PENDING);
                if (staffUserId != null) {
                    ps.setInt(5, staffUserId);
                } else {
                    ps.setNull(5, Types.INTEGER);
                }
                ps.setString(6, notes);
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

    /**
     * Nhan viec ve sinh / bao tri: Pending -> InProgress, ghi nhan assigned_to va started_at.
     */
    public boolean startTask(int logId, Integer staffUserId) throws Exception {
        String sql = "UPDATE room_maintenance_logs "
                + "SET status = ?, assigned_to = ?, started_at = COALESCE(started_at, NOW()) "
                + "WHERE log_id = ? AND status = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.TASK_STATUS_IN_PROGRESS);
            if (staffUserId != null) {
                ps.setInt(2, staffUserId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setInt(3, logId);
            ps.setString(4, AppConstants.TASK_STATUS_PENDING);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Công việc không còn ở trạng thái Pending để tiếp nhận.");
            }
            return true;
        }
    }

    /**
     * Hoan tat bao tri: cap nhat log -> Completed va phong -> Available.
     */
    public boolean completeMaintenance(int logId, Integer staffUserId, String notes) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            int roomId;
            String taskType;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT room_id, task_type, status FROM room_maintenance_logs WHERE log_id = ?")) {
                ps.setInt(1, logId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new Exception("Không tìm thấy phiếu vệ sinh/bảo trì.");
                    }
                    if (AppConstants.TASK_STATUS_COMPLETED.equals(rs.getString("status"))) {
                        throw new Exception("Phiếu công việc này đã hoàn tất.");
                    }
                    roomId = rs.getInt("room_id");
                    taskType = rs.getString("task_type");
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE room_maintenance_logs SET status = ?, assigned_to = ?, completed_at = NOW(), notes = COALESCE(?, notes) WHERE log_id = ?")) {
                ps.setString(1, AppConstants.TASK_STATUS_COMPLETED);
                if (staffUserId != null) {
                    ps.setInt(2, staffUserId);
                } else {
                    ps.setNull(2, Types.INTEGER);
                }
                ps.setString(3, (notes != null && !notes.trim().isEmpty()) ? notes.trim() : null);
                ps.setInt(4, logId);
                ps.executeUpdate();
            }

            if (AppConstants.TASK_CLEANING.equals(taskType)) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE room_maintenance_logs SET status = ?, assigned_to = COALESCE(assigned_to, ?), completed_at = NOW() "
                        + "WHERE room_id = ? AND task_type = ? AND status IN (?, ?) AND log_id <> ?")) {
                    ps.setString(1, AppConstants.TASK_STATUS_COMPLETED);
                    if (staffUserId != null) {
                        ps.setInt(2, staffUserId);
                    } else {
                        ps.setNull(2, Types.INTEGER);
                    }
                    ps.setInt(3, roomId);
                    ps.setString(4, AppConstants.TASK_CLEANING);
                    ps.setString(5, AppConstants.TASK_STATUS_PENDING);
                    ps.setString(6, AppConstants.TASK_STATUS_IN_PROGRESS);
                    ps.setInt(7, logId);
                    ps.executeUpdate();
                }
            }

            boolean hasOpenMaint = false;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT 1 FROM room_maintenance_logs WHERE room_id = ? AND task_type = ? AND status IN (?, ?) LIMIT 1")) {
                ps.setInt(1, roomId);
                ps.setString(2, AppConstants.TASK_MAINTENANCE);
                ps.setString(3, AppConstants.TASK_STATUS_PENDING);
                ps.setString(4, AppConstants.TASK_STATUS_IN_PROGRESS);
                try (ResultSet rs = ps.executeQuery()) {
                    hasOpenMaint = rs.next();
                }
            }

            if (!hasOpenMaint) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE rooms SET status = ? WHERE room_id = ?")) {
                    ps.setString(1, AppConstants.ROOM_AVAILABLE);
                    ps.setInt(2, roomId);
                    ps.executeUpdate();
                }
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
