package controller.staff;

import dao.BookingDAO;
import dao.CustomerDAO;
import dao.RoomTypeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Booking;
import model.Customer;
import model.RoomType;
import model.User;
import utils.AuthUtils;
import utils.ValidationUtils;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/staff/bookings")
public class StaffBookingsServlet extends HttpServlet {
    private final BookingDAO bookingDAO = new BookingDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            bookingDAO.expirePendingHolds();
            loadAndForward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi tai danh sach dat phong (Staff): " + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User staffUser = AuthUtils.requireLogin(req, resp);
        if (staffUser == null) return;

        String action = ValidationUtils.trimToEmpty(req.getParameter("action"));

        try {
            bookingDAO.expirePendingHolds();

            switch (action) {
                case "confirm":
                    handleConfirm(req, staffUser);
                    break;
                case "reject":
                    handleReject(req, staffUser);
                    break;
                case "cancel":
                    handleCancel(req, staffUser);
                    break;
                case "createWalkIn":
                    handleCreateWalkIn(req, staffUser);
                    break;
                default:
                    req.setAttribute("ERROR", "Thao tác không hợp lệ.");
            }
            loadAndForward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi xu ly don dat phong (Staff): " + e.getMessage(), e);
        }
    }

    private void handleConfirm(HttpServletRequest req, User staffUser) throws Exception {
        Integer bookingId = ValidationUtils.parseIntOrNull(req.getParameter("bookingId"));
        if (bookingId == null) {
            req.setAttribute("ERROR", "Thiếu mã đơn đặt phòng.");
            return;
        }
        try {
            bookingDAO.confirmBooking(bookingId, staffUser.getUserId());
            req.setAttribute("SUCCESS", "Đã xác nhận đơn đặt phòng #" + bookingId + " (Confirmed).");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            req.setAttribute("ERROR", ex.getMessage());
        }
    }

    private void handleReject(HttpServletRequest req, User staffUser) throws Exception {
        Integer bookingId = ValidationUtils.parseIntOrNull(req.getParameter("bookingId"));
        String reason = ValidationUtils.trimToNull(req.getParameter("reason"));
        if (reason == null) {
            reason = "Không đáp ứng điều kiện xác nhận";
        }
        if (bookingId == null) {
            req.setAttribute("ERROR", "Thiếu mã đơn đặt phòng.");
            return;
        }
        try {
            bookingDAO.rejectBooking(bookingId, reason, staffUser.getUserId());
            req.setAttribute("SUCCESS", "Đã từ chối đơn đặt phòng #" + bookingId + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            req.setAttribute("ERROR", ex.getMessage());
        }
    }

    private void handleCancel(HttpServletRequest req, User staffUser) throws Exception {
        Integer bookingId = ValidationUtils.parseIntOrNull(req.getParameter("bookingId"));
        String reason = ValidationUtils.trimToNull(req.getParameter("reason"));
        if (reason == null) {
            reason = "Hủy bởi lễ tân tại quầy";
        }
        if (bookingId == null) {
            req.setAttribute("ERROR", "Thiếu mã đơn đặt phòng.");
            return;
        }
        try {
            bookingDAO.cancelBooking(bookingId, null, reason, staffUser.getUserId());
            req.setAttribute("SUCCESS", "Đã hủy đơn đặt phòng #" + bookingId + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            req.setAttribute("ERROR", ex.getMessage());
        }
    }

    private void handleCreateWalkIn(HttpServletRequest req, User staffUser) throws Exception {
        String customerMode = ValidationUtils.trimToEmpty(req.getParameter("customerMode"));
        Integer customerId = ValidationUtils.parseIntOrNull(req.getParameter("customerId"));
        Integer roomTypeId = ValidationUtils.parseIntOrNull(req.getParameter("roomTypeId"));
        Integer roomQty = ValidationUtils.parseIntOrNull(req.getParameter("roomQty"));
        Integer guests = ValidationUtils.parseIntOrNull(req.getParameter("guests"));
        Date checkIn = ValidationUtils.parseDateOrNull(req.getParameter("checkIn"));
        Date checkOut = ValidationUtils.parseDateOrNull(req.getParameter("checkOut"));
        String specialRequests = ValidationUtils.trimToNull(req.getParameter("specialRequests"));

        if (checkIn == null || checkOut == null || !checkOut.toLocalDate().isAfter(checkIn.toLocalDate())) {
            req.setAttribute("ERROR", "Ngày trả phòng phải sau ngày nhận phòng.");
            return;
        }
        if (checkIn.toLocalDate().isBefore(LocalDate.now())) {
            req.setAttribute("ERROR", "Ngày nhận phòng không được trước ngày hôm nay.");
            return;
        }
        if (roomTypeId == null || roomQty == null || roomQty < 1 || guests == null || guests < 1) {
            req.setAttribute("ERROR", "Thông tin loại phòng, số phòng và số khách không hợp lệ.");
            return;
        }

        if ("new".equals(customerMode)) {
            String fullName = ValidationUtils.trimToEmpty(req.getParameter("newFullName"));
            String phone = ValidationUtils.trimToEmpty(req.getParameter("newPhone"));
            String idNumber = ValidationUtils.trimToNull(req.getParameter("newIdNumber"));
            String email = ValidationUtils.trimToNull(req.getParameter("newEmail"));

            if (fullName.length() < 2) {
                req.setAttribute("ERROR", "Vui lòng nhập họ tên khách hàng mới.");
                return;
            }
            if (!ValidationUtils.isValidPhone(phone)) {
                req.setAttribute("ERROR", "Số điện thoại khách hàng mới không hợp lệ.");
                return;
            }
            if (email != null && !ValidationUtils.isValidEmail(email)) {
                req.setAttribute("ERROR", "Email khách hàng mới không hợp lệ.");
                return;
            }
            if (idNumber != null) {
                if (!ValidationUtils.isValidIdNumber(idNumber)) {
                    req.setAttribute("ERROR", "Số CCCD/CMND không hợp lệ (8–20 ký tự chữ/số).");
                    return;
                }
                if (customerDAO.existsByIdNumber(idNumber, null)) {
                    req.setAttribute("ERROR", "Số CCCD/CMND đã tồn tại. Vui lòng chọn khách hàng có sẵn trong danh sách.");
                    return;
                }
            }

            Customer nc = new Customer();
            nc.setFullName(fullName);
            nc.setPhone(phone);
            nc.setEmail(email);
            nc.setIdNumber(idNumber);
            customerId = customerDAO.insertWalkIn(nc);
        } else {
            if (customerId == null || customerDAO.findById(customerId) == null) {
                req.setAttribute("ERROR", "Vui lòng chọn khách hàng hợp lệ.");
                return;
            }
        }

        try {
            Booking created = bookingDAO.createWalkInBooking(
                    customerId, roomTypeId, roomQty, guests, checkIn, checkOut, specialRequests, staffUser.getUserId());
            req.setAttribute("SUCCESS", "Đã tạo đơn đặt phòng tại quầy " + created.getBookingCode() + " (Confirmed).");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            req.setAttribute("ERROR", ex.getMessage());
        }
    }

    private void loadAndForward(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String keyword = ValidationUtils.trimToEmpty(req.getParameter("keyword"));
        String status = ValidationUtils.trimToEmpty(req.getParameter("status"));
        String source = ValidationUtils.trimToEmpty(req.getParameter("source"));
        Date checkInFrom = ValidationUtils.parseDateOrNull(req.getParameter("checkInFrom"));
        Date checkInTo = ValidationUtils.parseDateOrNull(req.getParameter("checkInTo"));

        List<Booking> bookings = bookingDAO.search(keyword, status, source, checkInFrom, checkInTo);
        List<Customer> customers = customerDAO.findAll();
        List<RoomType> roomTypes = roomTypeDAO.findAllActive();

        req.setAttribute("bookings", bookings);
        req.setAttribute("customers", customers);
        req.setAttribute("roomTypes", roomTypes);
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedStatus", status);
        req.setAttribute("selectedSource", source);
        req.setAttribute("checkInFrom", checkInFrom != null ? checkInFrom.toString() : "");
        req.setAttribute("checkInTo", checkInTo != null ? checkInTo.toString() : "");
        req.setAttribute("todayDate", LocalDate.now().toString());
        req.setAttribute("tomorrowDate", LocalDate.now().plusDays(1).toString());
        req.setAttribute("preselectedCustomerId", ValidationUtils.parseIntOrNull(req.getParameter("customerId")));
        req.setAttribute("openWalkInModal", "walkin".equals(req.getParameter("action")));
        req.setAttribute("activeMenu", "bookings");
        req.getRequestDispatcher("/WEB-INF/views/staff/bookings.jsp").forward(req, resp);
    }
}
