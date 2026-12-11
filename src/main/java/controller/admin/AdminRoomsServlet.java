package controller.admin;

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

@WebServlet("/admin/rooms")
public class AdminRoomsServlet extends HttpServlet {
    private final RoomDAO roomDAO = new RoomDAO();
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();
    private final StayDAO stayDAO = new StayDAO();
    private final RoomMaintenanceLogDAO maintLogDAO = new RoomMaintenanceLogDAO();

    private static final Set<String> MANUAL_ALLOWED_STATUSES = new HashSet<>(Arrays.asList(
            AppConstants.ROOM_AVAILABLE, AppConstants.ROOM_CLEANING, AppConstants.ROOM_MAINTENANCE
    ));

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (AuthUtils.requireAdmin(req, resp) == null) return;
        try {
            loadListAndForward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi tai danh sach phong: " + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (AuthUtils.requireAdmin(req, resp) == null) return;
        String action = ValidationUtils.trimToEmpty(req.getParameter("action"));

        try {
            switch (action) {
                case "create":
                    handleCreate(req);
                    break;
                case "update":
                    handleUpdate(req);
                    break;
                case "toggleActive":
                    handleToggleActive(req);
                    break;
                case "delete":
                    handleDelete(req);
                    break;
                default:
                    req.setAttribute("ERROR", "Thao tác không hợp lệ.");
            }
            loadListAndForward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi xu ly phong: " + e.getMessage(), e);
        }
    }

    private void handleCreate(HttpServletRequest req) throws Exception {
        Room room = parseAndValidate(req, null, null);
        if (room == null) return;

        roomDAO.insert(room);
        req.setAttribute("SUCCESS", "Đã thêm phòng " + room.getRoomNumber() + " thành công.");
    }

    private void handleUpdate(HttpServletRequest req) throws Exception {
        Integer roomId = ValidationUtils.parseIntOrNull(req.getParameter("roomId"));
        if (roomId == null) {
            req.setAttribute("ERROR", "Thiếu mã phòng.");
            return;
        }
        Room existing = roomDAO.findById(roomId);
        if (existing == null) {
            req.setAttribute("ERROR", "Không tìm thấy phòng.");
            return;
        }

        Room room = parseAndValidate(req, roomId, existing.getStatus());
        if (room == null) return;
        room.setRoomId(roomId);

        roomDAO.update(room);
        req.setAttribute("SUCCESS", "Đã cập nhật phòng " + room.getRoomNumber() + ".");
    }

    private Room parseAndValidate(HttpServletRequest req, Integer excludeId, String currentStatus) throws Exception {
        String roomNumber = ValidationUtils.trimToEmpty(req.getParameter("roomNumber"));
        Integer roomTypeId = ValidationUtils.parseIntOrNull(req.getParameter("roomTypeId"));
        Integer floor = ValidationUtils.parseIntOrNull(req.getParameter("floor"));
        Integer capacity = ValidationUtils.parseIntOrNull(req.getParameter("capacity"));
        Double pricePerNight = ValidationUtils.parseDoubleOrNull(req.getParameter("pricePerNight"));
        String status = ValidationUtils.trimToEmpty(req.getParameter("status"));
        String description = ValidationUtils.trimToNull(req.getParameter("description"));
        boolean active = "1".equals(req.getParameter("isActive")) || "true".equalsIgnoreCase(req.getParameter("isActive"));

        if (roomNumber.isEmpty() || roomNumber.length() > 20) {
            req.setAttribute("ERROR", "Số phòng phải từ 1–20 ký tự.");
            return null;
        }
        if (roomTypeId == null || roomTypeDAO.findById(roomTypeId) == null) {
            req.setAttribute("ERROR", "Vui lòng chọn loại phòng hợp lệ.");
            return null;
        }
        if (floor == null || floor < 1) {
            req.setAttribute("ERROR", "Tầng phải là số nguyên >= 1.");
            return null;
        }
        if (capacity == null || capacity < 1) {
            req.setAttribute("ERROR", "Sức chứa phải >= 1.");
            return null;
        }
        if (pricePerNight == null || pricePerNight <= 0) {
            req.setAttribute("ERROR", "Giá thuê/đêm phải lớn hơn 0.");
            return null;
        }
        if (roomDAO.existsByRoomNumber(roomNumber, excludeId)) {
            req.setAttribute("ERROR", "Số phòng '" + roomNumber + "' đã tồn tại.");
            return null;
        }

        if (AppConstants.ROOM_OCCUPIED.equals(currentStatus)) {
            if (!AppConstants.ROOM_OCCUPIED.equals(status)) {
                req.setAttribute("ERROR", "Phòng đang có khách lưu trú (Occupied). Không thể đổi trạng thái thủ công khi chưa trả phòng.");
                return null;
            }
        } else {
            if (!MANUAL_ALLOWED_STATUSES.contains(status)) {
                req.setAttribute("ERROR", "Trạng thái phòng chỉ được đặt là Available, Cleaning hoặc Maintenance (Occupied chỉ cập nhật khi nhận phòng).");
                return null;
            }
        }

        Room r = new Room();
        r.setRoomNumber(roomNumber);
        r.setRoomTypeId(roomTypeId);
        r.setFloor(floor);
        r.setCapacity(capacity);
        r.setPricePerNight(pricePerNight);
        r.setStatus(status);
        r.setDescription(description);
        r.setActive(active);
        return r;
    }

    private void handleToggleActive(HttpServletRequest req) throws Exception {
        Integer roomId = ValidationUtils.parseIntOrNull(req.getParameter("roomId"));
        if (roomId == null) {
            req.setAttribute("ERROR", "Thiếu mã phòng.");
            return;
        }
        Room existing = roomDAO.findById(roomId);
        if (existing == null) {
            req.setAttribute("ERROR", "Không tìm thấy phòng.");
            return;
        }
        if (existing.isActive() && AppConstants.ROOM_OCCUPIED.equals(existing.getStatus())) {
            req.setAttribute("ERROR", "Không thể ngừng kinh doanh phòng đang có khách lưu trú (Occupied).");
            return;
        }
        boolean next = !existing.isActive();
        roomDAO.toggleActive(roomId, next);
        req.setAttribute("SUCCESS", "Đã chuyển phòng " + existing.getRoomNumber() + " sang " + (next ? "Đang khai thác" : "Ngừng khai thác") + ".");
    }

    private void handleDelete(HttpServletRequest req) throws Exception {
        Integer roomId = ValidationUtils.parseIntOrNull(req.getParameter("roomId"));
        if (roomId == null) {
            req.setAttribute("ERROR", "Thiếu mã phòng.");
            return;
        }
        Room existing = roomDAO.findById(roomId);
        if (existing == null) {
            req.setAttribute("ERROR", "Không tìm thấy phòng.");
            return;
        }
        if (AppConstants.ROOM_OCCUPIED.equals(existing.getStatus())) {
            req.setAttribute("ERROR", "Không thể xóa phòng đang có khách lưu trú.");
            return;
        }
        boolean deleted = roomDAO.deleteIfUnused(roomId);
        if (!deleted) {
            req.setAttribute("ERROR", "Phòng " + existing.getRoomNumber() + " đã có lịch sử lưu trú hoặc bảo trì. Vui lòng chọn 'Ngừng khai thác' thay vì xóa.");
            return;
        }
        req.setAttribute("SUCCESS", "Đã xóa phòng " + existing.getRoomNumber() + ".");
    }

    private void loadListAndForward(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String keyword = ValidationUtils.trimToEmpty(req.getParameter("keyword"));
        Integer roomTypeId = ValidationUtils.parseIntOrNull(req.getParameter("roomTypeId"));
        String status = ValidationUtils.trimToEmpty(req.getParameter("status"));
        String activeParam = ValidationUtils.trimToEmpty(req.getParameter("active"));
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
        Integer detailId = ValidationUtils.parseIntOrNull(req.getParameter("detailId"));
        Boolean activeOnly = null;
        if ("1".equals(activeParam)) activeOnly = Boolean.TRUE;
        else if ("0".equals(activeParam)) activeOnly = Boolean.FALSE;

        List<Room> rooms = roomDAO.search(keyword, roomTypeId, status, activeOnly, minCapacity, checkIn, checkOut);
        List<RoomType> roomTypes = roomTypeDAO.search(null, null);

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
        req.setAttribute("roomTypes", roomTypes);
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedRoomTypeId", roomTypeId);
        req.setAttribute("selectedStatus", status);
        req.setAttribute("selectedActive", activeParam);
        req.setAttribute("minCapacity", minCapacity);
        req.setAttribute("checkIn", checkIn != null ? checkIn.toString() : "");
        req.setAttribute("checkOut", checkOut != null ? checkOut.toString() : "");
        req.setAttribute("activeMenu", "admin-rooms");
        req.getRequestDispatcher("/WEB-INF/views/admin/rooms.jsp").forward(req, resp);
    }
}
