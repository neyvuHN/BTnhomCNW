package controller.customer;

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
import model.Payment;
import model.RoomType;
import model.User;
import utils.AppConstants;
import utils.AuthUtils;
import utils.ValidationUtils;

import java.io.IOException;
import java.sql.Date;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@WebServlet("/customer/bookings")
public class CustomerBookingsServlet extends HttpServlet {
    private final BookingDAO bookingDAO = new BookingDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = AuthUtils.requireLogin(req, resp);
        if (loginUser == null) return;

        try {
            Integer customerId = resolveCustomerId(req, loginUser);
            if (customerId == null) {
                req.setAttribute("ERROR", "Không tìm thấy hồ sơ khách hàng liên kết với tài khoản này.");
                req.setAttribute("activeMenu", "bookings");
                req.getRequestDispatcher("/WEB-INF/views/customer/bookings.jsp").forward(req, resp);
                return;
            }

            bookingDAO.expirePendingHolds();

            String action = ValidationUtils.trimToEmpty(req.getParameter("action"));
            if ("new".equals(action)) {
                prepareNewBookingForm(req, resp);
                return;
            }
            if ("detail".equals(action)) {
                handleDetail(req, resp, customerId);
                return;
            }

            if ("1".equals(req.getParameter("cancelled"))) {
                String refundMsg = ValidationUtils.trimToEmpty(req.getParameter("refundInfo"));
                req.setAttribute("SUCCESS", refundMsg.isEmpty()
                        ? "Đã hủy đơn đặt phòng thành công."
                        : ("Đã hủy đơn đặt phòng thành công. " + refundMsg));
            }
            loadBookingList(req, resp, customerId);
        } catch (Exception e) {
            throw new ServletException("Loi tai danh sach dat phong: " + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User loginUser = AuthUtils.requireLogin(req, resp);
        if (loginUser == null) return;

        String action = ValidationUtils.trimToEmpty(req.getParameter("action"));

        try {
            Integer customerId = resolveCustomerId(req, loginUser);
            if (customerId == null) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            bookingDAO.expirePendingHolds();

            if ("create".equals(action)) {
                handleCreateOnlineBooking(req, resp, customerId);
            } else if ("cancel".equals(action)) {
                handleCancelBooking(req, resp, customerId);
            } else if ("deposit".equals(action)) {
                handleSubmitDeposit(req, resp, customerId);
            } else {
                resp.sendRedirect(req.getContextPath() + "/customer/bookings");
            }
        } catch (SecurityException se) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("errorCode", 403);
            req.setAttribute("errorMessage", se.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/common/error.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi xu ly dat phong: " + e.getMessage(), e);
        }
    }

    private void prepareNewBookingForm(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        LocalDate today = LocalDate.now();
        Date checkIn = ValidationUtils.parseDateOrNull(req.getParameter("checkIn"));
        Date checkOut = ValidationUtils.parseDateOrNull(req.getParameter("checkOut"));
        if (checkIn == null || checkIn.toLocalDate().isBefore(today)) {
            checkIn = Date.valueOf(today.plusDays(1));
        }
        if (checkOut == null || !checkOut.toLocalDate().isAfter(checkIn.toLocalDate())) {
            checkOut = Date.valueOf(checkIn.toLocalDate().plusDays(2));
        }

        Integer guests = ValidationUtils.parseIntOrNull(req.getParameter("guests"));
        Integer roomQty = ValidationUtils.parseIntOrNull(req.getParameter("roomQty"));
        Integer roomTypeId = ValidationUtils.parseIntOrNull(req.getParameter("roomTypeId"));
        if (guests == null || guests < 1) guests = 2;
        if (roomQty == null || roomQty < 1) roomQty = 1;

        List<RoomType> availableRoomTypes = roomTypeDAO.searchAvailable(
                checkIn, checkOut, guests, roomQty, null, null, "price_asc");
        List<RoomType> allRoomTypes = roomTypeDAO.findAllActive();
        Map<String, String> policyMap = bookingDAO.loadBookingPolicySummary();

        RoomType selectedRt = null;
        if (roomTypeId != null) {
            for (RoomType rt : availableRoomTypes) {
                if (rt.getRoomTypeId() == roomTypeId) {
                    selectedRt = rt;
                    break;
                }
            }
            if (selectedRt == null) {
                selectedRt = roomTypeDAO.findById(roomTypeId);
            }
        } else if (!availableRoomTypes.isEmpty()) {
            selectedRt = availableRoomTypes.get(0);
            roomTypeId = selectedRt.getRoomTypeId();
        }

        req.setAttribute("mode", "new");
        req.setAttribute("checkIn", checkIn.toString());
        req.setAttribute("checkOut", checkOut.toString());
        req.setAttribute("guests", guests);
        req.setAttribute("roomQty", roomQty);
        req.setAttribute("selectedRoomTypeId", roomTypeId);
        req.setAttribute("selectedRoomType", selectedRt);
        req.setAttribute("availableRoomTypes", availableRoomTypes);
        req.setAttribute("allRoomTypes", allRoomTypes);
        req.setAttribute("policyMap", policyMap);
        req.setAttribute("activeMenu", "bookings");
        req.getRequestDispatcher("/WEB-INF/views/customer/bookings.jsp").forward(req, resp);
    }

    private void handleCreateOnlineBooking(HttpServletRequest req, HttpServletResponse resp, int customerId) throws Exception {
        Integer roomTypeId = ValidationUtils.parseIntOrNull(req.getParameter("roomTypeId"));
        Integer roomQty = ValidationUtils.parseIntOrNull(req.getParameter("roomQty"));
        Integer guests = ValidationUtils.parseIntOrNull(req.getParameter("guests"));
        Date checkIn = ValidationUtils.parseDateOrNull(req.getParameter("checkIn"));
        Date checkOut = ValidationUtils.parseDateOrNull(req.getParameter("checkOut"));
        String specialRequests = ValidationUtils.trimToNull(req.getParameter("specialRequests"));

        String error = null;
        if (roomTypeId == null) {
            error = "Vui lòng chọn loại phòng.";
        } else if (checkIn == null || checkOut == null) {
            error = "Vui lòng chọn ngày nhận phòng và ngày trả phòng.";
        } else if (checkIn.toLocalDate().isBefore(LocalDate.now())) {
            error = "Ngày nhận phòng không được ở trong quá khứ.";
        } else if (!checkOut.toLocalDate().isAfter(checkIn.toLocalDate())) {
            error = "Ngày trả phòng phải sau ngày nhận phòng.";
        } else if (roomQty == null || roomQty < 1) {
            error = "Số lượng phòng phải >= 1.";
        } else if (guests == null || guests < 1) {
            error = "Số lượng khách phải >= 1.";
        }

        if (error == null) {
            try {
                Booking created = bookingDAO.createOnlineBooking(
                        customerId, roomTypeId, roomQty, guests, checkIn, checkOut, specialRequests);
                resp.sendRedirect(req.getContextPath() + "/customer/bookings?action=detail&id=" + created.getBookingId() + "&created=1");
                return;
            } catch (IllegalArgumentException | IllegalStateException ex) {
                error = ex.getMessage();
            }
        }

        req.setAttribute("ERROR", error);
        prepareNewBookingForm(req, resp);
    }

    private void handleDetail(HttpServletRequest req, HttpServletResponse resp, int customerId) throws Exception {
        Integer bookingId = ValidationUtils.parseIntOrNull(req.getParameter("id"));
        if (bookingId == null) {
            resp.sendRedirect(req.getContextPath() + "/customer/bookings");
            return;
        }
        Booking booking = bookingDAO.findByIdAndCustomerId(bookingId, customerId);
        if (booking == null) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("errorCode", 403);
            req.setAttribute("errorMessage", "Bạn không có quyền xem đơn đặt phòng này hoặc đơn không tồn tại.");
            req.getRequestDispatcher("/WEB-INF/views/common/error.jsp").forward(req, resp);
            return;
        }

        if ("1".equals(req.getParameter("created"))) {
            req.setAttribute("SUCCESS", "Đã gửi yêu cầu đặt phòng thành công! Đơn được tạm giữ chỗ 15 phút để chờ lễ tân xác nhận.");
        } else if ("1".equals(req.getParameter("depositSubmitted"))) {
            req.setAttribute("SUCCESS", "Đã gửi giao dịch thanh toán đặt cọc! Vui lòng chờ lễ tân kiểm tra và xác nhận.");
        }

        forwardDetailPage(req, resp, booking);
    }

    private void forwardDetailPage(HttpServletRequest req, HttpServletResponse resp, Booking booking) throws Exception {
        List<Payment> bookingPayments = bookingDAO.findPaymentsByBookingId(booking.getBookingId());
        BookingDAO.CancellationQuote cancelQuote = bookingDAO.calculateCancellationQuote(booking);
        Map<String, String> policyMap = bookingDAO.loadBookingPolicySummary();

        boolean hasPendingDeposit = false;
        for (Payment p : bookingPayments) {
            if (AppConstants.TX_DEPOSIT.equals(p.getTransactionType())
                    && AppConstants.TX_STATUS_PENDING.equals(p.getStatus())) {
                hasPendingDeposit = true;
                break;
            }
        }

        req.setAttribute("booking", booking);
        req.setAttribute("bookingPayments", bookingPayments);
        req.setAttribute("hasPendingDeposit", hasPendingDeposit);
        req.setAttribute("cancelQuote", cancelQuote);
        req.setAttribute("policyMap", policyMap);
        req.setAttribute("activeMenu", "bookings");
        req.getRequestDispatcher("/WEB-INF/views/customer/booking-detail.jsp").forward(req, resp);
    }

    private void handleSubmitDeposit(HttpServletRequest req, HttpServletResponse resp, int customerId) throws Exception {
        Integer bookingId = ValidationUtils.parseIntOrNull(req.getParameter("bookingId"));
        if (bookingId == null) {
            resp.sendRedirect(req.getContextPath() + "/customer/bookings");
            return;
        }
        Double amount = ValidationUtils.parseDoubleOrNull(req.getParameter("amount"));
        String paymentMethod = ValidationUtils.trimToEmpty(req.getParameter("paymentMethod"));
        String referenceCode = ValidationUtils.trimToNull(req.getParameter("referenceCode"));
        String notes = ValidationUtils.trimToNull(req.getParameter("notes"));

        if (amount == null || amount <= 0) {
            Booking booking = bookingDAO.findByIdAndCustomerId(bookingId, customerId);
            if (booking == null) {
                throw new SecurityException("Bạn không có quyền truy cập đơn đặt phòng này.");
            }
            req.setAttribute("ERROR", "Số tiền đặt cọc không hợp lệ.");
            forwardDetailPage(req, resp, booking);
            return;
        }

        try {
            bookingDAO.submitOnlineDeposit(bookingId, customerId, amount, paymentMethod, referenceCode, notes);
            resp.sendRedirect(req.getContextPath() + "/customer/bookings?action=detail&id=" + bookingId + "&depositSubmitted=1");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Booking booking = bookingDAO.findByIdAndCustomerId(bookingId, customerId);
            if (booking == null) {
                throw new SecurityException("Bạn không có quyền truy cập đơn đặt phòng này.");
            }
            req.setAttribute("ERROR", ex.getMessage());
            forwardDetailPage(req, resp, booking);
        }
    }

    private void handleCancelBooking(HttpServletRequest req, HttpServletResponse resp, int customerId) throws Exception {
        Integer bookingId = ValidationUtils.parseIntOrNull(req.getParameter("bookingId"));
        String reason = ValidationUtils.trimToNull(req.getParameter("cancelReason"));
        if (reason == null) {
            reason = "Khách hàng yêu cầu hủy đơn trực tuyến";
        }
        if (bookingId == null) {
            resp.sendRedirect(req.getContextPath() + "/customer/bookings");
            return;
        }
        try {
            BookingDAO.CancellationQuote quote = bookingDAO.cancelBookingWithPolicy(
                    bookingId, customerId, reason, null, false, "BankTransfer", null);
            String refundInfo = "";
            if (quote.getPaidDeposit() > 0) {
                NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
                if (quote.getRefundAmount() > 0) {
                    refundInfo = "Hoàn " + quote.getRefundPercent() + "% cọc (" + nf.format(Math.round(quote.getRefundAmount())) + "₫, chờ lễ tân xác nhận chuyển hoàn).";
                } else {
                    refundInfo = "Không hoàn tiền cọc (khấu trừ " + nf.format(Math.round(quote.getForfeitedAmount())) + "₫ theo chính sách hủy trong ngày).";
                }
            }
            String encodedInfo = java.net.URLEncoder.encode(refundInfo, java.nio.charset.StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/customer/bookings?cancelled=1&refundInfo=" + encodedInfo);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            req.setAttribute("ERROR", ex.getMessage());
            loadBookingList(req, resp, customerId);
        }
    }

    private void loadBookingList(HttpServletRequest req, HttpServletResponse resp, int customerId) throws Exception {
        String keyword = ValidationUtils.trimToEmpty(req.getParameter("keyword"));
        String status = ValidationUtils.trimToEmpty(req.getParameter("status"));

        List<Booking> bookings = bookingDAO.findByCustomerId(customerId, keyword, status);

        req.setAttribute("mode", "list");
        req.setAttribute("bookings", bookings);
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedStatus", status);
        req.setAttribute("activeMenu", "bookings");
        req.getRequestDispatcher("/WEB-INF/views/customer/bookings.jsp").forward(req, resp);
    }

    private Integer resolveCustomerId(HttpServletRequest req, User loginUser) throws Exception {
        Integer customerId = AuthUtils.getSessionCustomerId(req);
        if (customerId != null) return customerId;
        Customer c = customerDAO.findByUserId(loginUser.getUserId());
        if (c != null) {
            req.getSession().setAttribute(AppConstants.SESSION_CUSTOMER_ID, c.getCustomerId());
            return c.getCustomerId();
        }
        return null;
    }
}
