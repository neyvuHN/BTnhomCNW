package controller.staff;

import dao.RoomDAO;
import dao.RoomTypeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Room;
import model.RoomType;
import utils.AppConstants;
import utils.ValidationUtils;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@WebServlet("/staff/rooms")
public class StaffRoomsServlet extends HttpServlet {
    private final RoomDAO roomDAO = new RoomDAO();
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();

    private static final Set<String> STAFF_UPDATABLE_STATUSES = new HashSet<>(Arrays.asList(
            AppConstants.ROOM_AVAILABLE, AppConstants.ROOM_CLEANING, AppConstants.ROOM_MAINTENANCE
    ));

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            loadAndForward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi tai tra cuu phong cho Staff: " + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = ValidationUtils.trimToEmpty(req.getParameter("action"));

        try {
            if ("updateStatus".equals(action)) {
                Integer roomId = ValidationUtils.parseIntOrNull(req.getParameter("roomId"));
                String newStatus = ValidationUtils.trimToEmpty(req.getParameter("status"));

                if (roomId == null) {
                    req.setAttribute("ERROR", "Thiếu mã phòng.");
                } else {
                    Room existing = roomDAO.findById(roomId);
                    if (existing == null) {
                        req.setAttribute("ERROR", "Không tìm thấy phòng.");
                    } else if (AppConstants.ROOM_OCCUPIED.equals(existing.getStatus())) {
                        req.setAttribute("ERROR", "Phòng " + existing.getRoomNumber() + " đang có khách thuê (Occupied). Vui lòng thực hiện trả phòng để hệ thống chuyển trạng thái.");
                    } else if (!STAFF_UPDATABLE_STATUSES.contains(newStatus)) {
                        req.setAttribute("ERROR", "Nhân viên chỉ được cập nhật trạng thái Available, Cleaning hoặc Maintenance (Occupied được cập nhật khi nhận phòng).");
                    } else {
                        roomDAO.updateStatus(roomId, newStatus);
                        req.setAttribute("SUCCESS", "Đã cập nhật tình trạng phòng " + existing.getRoomNumber() + " thành " + newStatus + ".");
                    }
                }
            }
            loadAndForward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi cap nhat tinh trang phong: " + e.getMessage(), e);
        }
    }

    private void loadAndForward(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String keyword = ValidationUtils.trimToEmpty(req.getParameter("keyword"));
        Integer roomTypeId = ValidationUtils.parseIntOrNull(req.getParameter("roomTypeId"));
        String status = ValidationUtils.trimToEmpty(req.getParameter("status"));

        List<Room> rooms = roomDAO.search(keyword, roomTypeId, status, Boolean.TRUE);
        List<RoomType> roomTypes = roomTypeDAO.search(null, Boolean.TRUE);

        req.setAttribute("rooms", rooms);
        req.setAttribute("roomTypes", roomTypes);
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedRoomTypeId", roomTypeId);
        req.setAttribute("selectedStatus", status);
        req.setAttribute("countAvailable", roomDAO.countByStatus(AppConstants.ROOM_AVAILABLE));
        req.setAttribute("countOccupied", roomDAO.countByStatus(AppConstants.ROOM_OCCUPIED));
        req.setAttribute("countCleaning", roomDAO.countByStatus(AppConstants.ROOM_CLEANING));
        req.setAttribute("countMaintenance", roomDAO.countByStatus(AppConstants.ROOM_MAINTENANCE));
        req.setAttribute("activeMenu", "staff-rooms");
        req.getRequestDispatcher("/WEB-INF/views/staff/rooms.jsp").forward(req, resp);
    }
}
