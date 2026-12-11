package controller.staff;

import dao.RoomDAO;
import dao.RoomMaintenanceLogDAO;
import dao.RoomTypeDAO;
import dao.StayDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Room;
import model.RoomMaintenanceLog;
import model.RoomType;
import model.Stay;
import utils.AppConstants;
import utils.AuthUtils;
import utils.ValidationUtils;

import java.io.IOException;
import java.sql.Date;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@WebServlet("/staff/rooms")
public class StaffRoomsServlet extends HttpServlet {
    private final RoomDAO roomDAO = new RoomDAO();
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();
    private final StayDAO stayDAO = new StayDAO();
    private final RoomMaintenanceLogDAO maintLogDAO = new RoomMaintenanceLogDAO();

    private static final Set<String> STAFF_UPDATABLE_STATUSES = new HashSet<>(Arrays.asList(
            AppConstants.ROOM_AVAILABLE, AppConstants.ROOM_CLEANING, AppConstants.ROOM_MAINTENANCE
    ));

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (AuthUtils.requireStaffOrAdmin(req, resp) == null) return;
        try {
            loadAndForward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi tai tra cuu phong cho Staff: " + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (AuthUtils.requireStaffOrAdmin(req, resp) == null) return;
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
                    } else if (!existing.isActive()) {
                        req.setAttribute("ERROR", "Phòng " + existing.getRoomNumber() + " đã ngừng khai thác, không thể cập nhật trạng thái vận hành.");
                    } else if (AppConstants.ROOM_OCCUPIED.equals(existing.getStatus())) {
                        req.setAttribute("ERROR", "Phòng " + existing.getRoomNumber() + " đang có khách thuê (Occupied). Vui lòng thực hiện trả phòng để hệ thống chuyển trạng thái.");
                    } else if (!STAFF_UPDATABLE_STATUSES.contains(newStatus)) {
                        req.setAttribute("ERROR", "Nhân viên chỉ được cập nhật trạng thái Available, Cleaning hoặc Maintenance (Occupied được cập nhật khi nhận phòng).");
                    } else {
                        roomDAO.updateStatus(roomId, newStatus);
                        req.setAttribute("SUCCESS", "Đã cập nhật tình trạng phòng " + existing.getRoomNumber() + " thành " + newStatus + ".");
                    }
                }
            } else {
                req.setAttribute("ERROR", "Thao tác không hợp lệ.");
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
        Integer minCapacity = ValidationUtils.parseIntOrNull(req.getParameter("minCapacity"));
        Date checkIn = ValidationUtils.parseDateOrNull(req.getParameter("checkIn"));
        Date checkOut = ValidationUtils.parseDateOrNull(req.getParameter("checkOut"));
        if ((checkIn != null) != (checkOut != null)) {
            req.setAttribute("ERROR", "Vui lòng chọn cả ngày nhận và ngày trả để lọc theo thời gian khả dụng.");
            checkIn = null;
            checkOut = null;
        } else if (checkIn != null && !checkOut.toLocalDate().isAfter(checkIn.toLocalDate())) {
            req.setAttribute("ERROR", "Ngày trả phòng phải sau ngày nhận phòng.");
            checkIn = null;
            checkOut = null;
        }
        String typeKeyword = ValidationUtils.trimToEmpty(req.getParameter("typeKeyword"));
        Integer detailId = ValidationUtils.parseIntOrNull(req.getParameter("detailId"));

        List<Room> rooms = roomDAO.search(keyword, roomTypeId, status, Boolean.TRUE, minCapacity, checkIn, checkOut);
        List<RoomType> allRoomTypes = roomTypeDAO.search(null, Boolean.TRUE);
        List<RoomType> roomTypes = roomTypeDAO.search(typeKeyword, Boolean.TRUE);

        if (detailId != null) {
            Room detailRoom = roomDAO.findById(detailId);
            if (detailRoom != null) {
                List<Stay> detailStays = stayDAO.findByRoomId(detailId);
                List<RoomMaintenanceLog> detailLogs = maintLogDAO.findByRoomId(detailId);
                req.setAttribute("detailRoom", detailRoom);
                req.setAttribute("detailStays", detailStays);
                req.setAttribute("detailLogs", detailLogs);
            }
        }

        req.setAttribute("rooms", rooms);
        req.setAttribute("allRoomTypes", allRoomTypes);
        req.setAttribute("roomTypes", roomTypes);
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedRoomTypeId", roomTypeId);
        req.setAttribute("selectedStatus", status);
        req.setAttribute("minCapacity", minCapacity);
        req.setAttribute("checkIn", checkIn != null ? checkIn.toString() : "");
        req.setAttribute("checkOut", checkOut != null ? checkOut.toString() : "");
        req.setAttribute("typeKeyword", typeKeyword);
        req.setAttribute("countAvailable", roomDAO.countByStatus(AppConstants.ROOM_AVAILABLE));
        req.setAttribute("countOccupied", roomDAO.countByStatus(AppConstants.ROOM_OCCUPIED));
        req.setAttribute("countCleaning", roomDAO.countByStatus(AppConstants.ROOM_CLEANING));
        req.setAttribute("countMaintenance", roomDAO.countByStatus(AppConstants.ROOM_MAINTENANCE));
        req.setAttribute("activeMenu", "staff-rooms");
        req.getRequestDispatcher("/WEB-INF/views/staff/rooms.jsp").forward(req, resp);
    }
}
