package controller.staff;

import java.io.IOException;
import java.util.List;

import dao.RoomMaintenanceLogDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Room;
import model.RoomMaintenanceLog;
import model.User;
import utils.AppConstants;
import utils.AuthUtils;

/**
 * Controller quan ly ve sinh (Cleaning -> Available) va bao tri phong (/staff/housekeeping).
 */
@WebServlet("/staff/housekeeping")
public class StaffHousekeepingServlet extends HttpServlet {

    private final RoomMaintenanceLogDAO logDAO = new RoomMaintenanceLogDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (AuthUtils.requireStaffOrAdmin(req, resp) == null) return;
        String taskType = req.getParameter("taskType");
        String status = req.getParameter("status");

        try {
            List<Room> cleaningRooms = logDAO.findRoomsByStatuses(AppConstants.ROOM_CLEANING);
            List<Room> reportableRooms = logDAO.findRoomsByStatuses(
                    AppConstants.ROOM_AVAILABLE, AppConstants.ROOM_CLEANING);
            List<RoomMaintenanceLog> logs = logDAO.findAllLogs(taskType, status);

            req.setAttribute("cleaningRooms", cleaningRooms);
            req.setAttribute("reportableRooms", reportableRooms);
            req.setAttribute("logs", logs);
            req.setAttribute("taskType", taskType != null ? taskType : "all");
            req.setAttribute("status", status != null ? status : "all");
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải dữ liệu buồng phòng: " + e.getMessage());
        }

        req.setAttribute("activeMenu", "housekeeping");
        req.getRequestDispatcher("/WEB-INF/views/staff/housekeeping.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User staff = AuthUtils.requireStaffOrAdmin(req, resp);
        if (staff == null) return;
        String action = req.getParameter("action");
        Integer staffId = staff.getUserId();

        try {
            if ("clean".equals(action)) {
                int roomId = Integer.parseInt(req.getParameter("roomId"));
                String notes = req.getParameter("notes");
                logDAO.completeCleaning(roomId, staffId, notes);
                resp.sendRedirect(req.getContextPath() + "/staff/housekeeping?msg=cleaned");
                return;
            }

            if ("report".equals(action)) {
                int roomId = Integer.parseInt(req.getParameter("roomId"));
                String issue = req.getParameter("issueDescription");
                String notes = req.getParameter("notes");
                if (issue == null || issue.trim().isEmpty()) {
                    throw new Exception("Vui lòng mô tả sự cố bảo trì.");
                }
                logDAO.reportMaintenance(roomId, issue.trim(), staffId, notes);
                resp.sendRedirect(req.getContextPath() + "/staff/housekeeping?msg=reported");
                return;
            }

            if ("start".equals(action)) {
                int logId = Integer.parseInt(req.getParameter("logId"));
                logDAO.startTask(logId, staffId);
                resp.sendRedirect(req.getContextPath() + "/staff/housekeeping?msg=started");
                return;
            }

            if ("complete".equals(action)) {
                int logId = Integer.parseInt(req.getParameter("logId"));
                String notes = req.getParameter("notes");
                logDAO.completeMaintenance(logId, staffId, notes);
                resp.sendRedirect(req.getContextPath() + "/staff/housekeeping?msg=completed");
                return;
            }

            resp.sendRedirect(req.getContextPath() + "/staff/housekeeping");
        } catch (Exception e) {
            req.setAttribute("error", "Lỗi thao tác: " + e.getMessage());
            doGet(req, resp);
        }
    }
}
