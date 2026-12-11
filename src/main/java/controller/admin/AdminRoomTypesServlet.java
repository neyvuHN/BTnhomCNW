package controller.admin;

import dao.RoomTypeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.RoomType;
import utils.AuthUtils;
import utils.ValidationUtils;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/room-types")
public class AdminRoomTypesServlet extends HttpServlet {
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (AuthUtils.requireAdmin(req, resp) == null) return;
        try {
            loadListAndForward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi tai danh sach loai phong: " + e.getMessage(), e);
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
            throw new ServletException("Loi xu ly loai phong: " + e.getMessage(), e);
        }
    }

    private void handleCreate(HttpServletRequest req) throws Exception {
        RoomType rt = parseAndValidate(req, null);
        if (rt == null) return;

        roomTypeDAO.insert(rt);
        req.setAttribute("SUCCESS", "Đã thêm loại phòng '" + rt.getTypeName() + "' (" + rt.getTypeCode() + ").");
    }

    private void handleUpdate(HttpServletRequest req) throws Exception {
        Integer id = ValidationUtils.parseIntOrNull(req.getParameter("roomTypeId"));
        if (id == null) {
            req.setAttribute("ERROR", "Thiếu mã loại phòng.");
            return;
        }
        RoomType existing = roomTypeDAO.findById(id);
        if (existing == null) {
            req.setAttribute("ERROR", "Không tìm thấy loại phòng.");
            return;
        }

        RoomType rt = parseAndValidate(req, id);
        if (rt == null) return;
        rt.setRoomTypeId(id);

        roomTypeDAO.update(rt);
        req.setAttribute("SUCCESS", "Đã cập nhật loại phòng '" + rt.getTypeName() + "'.");
    }

    private RoomType parseAndValidate(HttpServletRequest req, Integer excludeId) throws Exception {
        String typeCode = ValidationUtils.trimToEmpty(req.getParameter("typeCode")).toUpperCase();
        String typeName = ValidationUtils.trimToEmpty(req.getParameter("typeName"));
        String description = ValidationUtils.trimToNull(req.getParameter("description"));
        Integer capacity = ValidationUtils.parseIntOrNull(req.getParameter("standardCapacity"));
        String amenities = ValidationUtils.trimToNull(req.getParameter("amenities"));
        Double basePrice = ValidationUtils.parseDoubleOrNull(req.getParameter("basePrice"));
        String imageUrl = ValidationUtils.trimToNull(req.getParameter("imageUrl"));
        boolean active = "1".equals(req.getParameter("isActive")) || "true".equalsIgnoreCase(req.getParameter("isActive"));

        if (typeCode.isEmpty() || typeCode.length() > 20) {
            req.setAttribute("ERROR", "Mã loại phòng phải từ 1–20 ký tự.");
            return null;
        }
        if (typeName.length() < 2) {
            req.setAttribute("ERROR", "Tên loại phòng không hợp lệ.");
            return null;
        }
        if (capacity == null || capacity < 1) {
            req.setAttribute("ERROR", "Sức chứa tiêu chuẩn phải lớn hơn 0.");
            return null;
        }
        if (basePrice == null || basePrice <= 0) {
            req.setAttribute("ERROR", "Giá phòng cơ bản phải lớn hơn 0.");
            return null;
        }
        if (roomTypeDAO.existsByTypeCode(typeCode, excludeId)) {
            req.setAttribute("ERROR", "Mã loại phòng '" + typeCode + "' đã tồn tại.");
            return null;
        }

        RoomType rt = new RoomType();
        rt.setTypeCode(typeCode);
        rt.setTypeName(typeName);
        rt.setDescription(description);
        rt.setStandardCapacity(capacity);
        rt.setAmenities(amenities);
        rt.setBasePrice(basePrice);
        rt.setImageUrl(imageUrl);
        rt.setActive(active);
        return rt;
    }

    private void handleToggleActive(HttpServletRequest req) throws Exception {
        Integer id = ValidationUtils.parseIntOrNull(req.getParameter("roomTypeId"));
        if (id == null) {
            req.setAttribute("ERROR", "Thiếu mã loại phòng.");
            return;
        }
        RoomType existing = roomTypeDAO.findById(id);
        if (existing == null) {
            req.setAttribute("ERROR", "Không tìm thấy loại phòng.");
            return;
        }
        boolean next = !existing.isActive();
        roomTypeDAO.toggleActive(id, next);
        req.setAttribute("SUCCESS", "Đã chuyển trạng thái loại phòng '" + existing.getTypeName() + "' sang " + (next ? "Đang kinh doanh" : "Ngừng kinh doanh") + ".");
    }

    private void handleDelete(HttpServletRequest req) throws Exception {
        Integer id = ValidationUtils.parseIntOrNull(req.getParameter("roomTypeId"));
        if (id == null) {
            req.setAttribute("ERROR", "Thiếu mã loại phòng.");
            return;
        }
        RoomType existing = roomTypeDAO.findById(id);
        if (existing == null) {
            req.setAttribute("ERROR", "Không tìm thấy loại phòng.");
            return;
        }
        boolean deleted = roomTypeDAO.deleteIfUnused(id);
        if (!deleted) {
            req.setAttribute("ERROR", "Loại phòng '" + existing.getTypeName() + "' đang có phòng hoặc đơn đặt phòng liên kết. Vui lòng chọn 'Ngừng kinh doanh' thay vì xóa.");
            return;
        }
        req.setAttribute("SUCCESS", "Đã xóa loại phòng '" + existing.getTypeName() + "'.");
    }

    private void loadListAndForward(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String keyword = ValidationUtils.trimToEmpty(req.getParameter("keyword"));
        String activeParam = ValidationUtils.trimToEmpty(req.getParameter("active"));
        Boolean activeOnly = null;
        if ("1".equals(activeParam)) activeOnly = Boolean.TRUE;
        else if ("0".equals(activeParam)) activeOnly = Boolean.FALSE;

        List<RoomType> roomTypes = roomTypeDAO.search(keyword, activeOnly);

        req.setAttribute("roomTypes", roomTypes);
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedActive", activeParam);
        req.setAttribute("activeMenu", "room-types");
        req.getRequestDispatcher("/WEB-INF/views/admin/room-types.jsp").forward(req, resp);
    }
}
