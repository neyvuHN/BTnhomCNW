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
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@WebServlet("/staff/bookings")
public class StaffBookingsServlet extends HttpServlet {
    private final BookingDAO bookingDAO = new BookingDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (AuthUtils.requireStaffOrAdmin(req, resp) == null) return;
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
        User staffUser = AuthUtils.requireStaffOrAdmin(req, resp);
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
                    if (handleCreateWalkIn(req, resp, staffUser)) {
                        return;
                    }
                    break;
                case "recordDeposit":
                    handleRecordDeposit(req, staffUser);
                    break;
                case "confirmDeposit":
                    handleConfirmDeposit(req, staffUser);
                    break;
                case "rejectDeposit":
                    handleRejectDeposit(req, staffUser);
                    break;
                case "confirmRefund":
                    handleConfirmRefund(req, staffUser);
                    break;
                case "noshow":
                    handleNoShow(req, staffUser);
                    break;
                case "noshowExceptionRefund":
                    handleNoShowExceptionRefund(req, staffUser);
                    break;
                default:
                    req.setAttribute("ERROR", "Thao tác không hợp lệ.");
            }
            loadAndForward(req, resp);
        } catch (SecurityException se) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("errorCode", 403);
            req.setAttribute("errorMessage", se.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/common/error.jsp").forward(req, resp);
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
            req.setAttribute("SUCCESS", "Đã xác nhận đơn đặt phòng #" + bookingId + " (Confirmed) và gửi thông báo đặt cọc.");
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
        boolean immediateRefund = "1".equals(req.getParameter("immediateRefund"));
        String refundMethod = ValidationUtils.trimToEmpty(req.getParameter("refundMethod"));
        String referenceCode = ValidationUtils.trimToNull(req.getParameter("referenceCode"));

        if (reason == null) {
            reason = "Hủy bởi lễ tân tại quầy";
        }
        if (bookingId == null) {
            req.setAttribute("ERROR", "Thiếu mã đơn đặt phòng.");
            return;
        }
        try {
            BookingDAO.CancellationQuote quote = bookingDAO.cancelBookingWithPolicy(
                    bookingId, null, reason, staffUser.getUserId(), immediateRefund, refundMethod, referenceCode);
            if (quote.getPaidDeposit() > 0) {
                NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
                req.setAttribute("SUCCESS", "Đã hủy đơn #" + bookingId + ". Chính sách hoàn " + quote.getRefundPercent()
                        + "%: hoàn " + nf.format(Math.round(quote.getRefundAmount())) + "₫, khấu trừ "
                        + nf.format(Math.round(quote.getForfeitedAmount())) + "₫.");
            } else {
                req.setAttribute("SUCCESS", "Đã hủy đơn đặt phòng #" + bookingId + " và giải phóng phòng.");
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            req.setAttribute("ERROR", ex.getMessage());
        }
    }

    private void handleRecordDeposit(HttpServletRequest req, User staffUser) throws Exception {
        Integer bookingId = ValidationUtils.parseIntOrNull(req.getParameter("bookingId"));
        Double amount = ValidationUtils.parseDoubleOrNull(req.getParameter("amount"));
        String paymentMethod = ValidationUtils.trimToEmpty(req.getParameter("paymentMethod"));
        String referenceCode = ValidationUtils.trimToNull(req.getParameter("referenceCode"));
        String notes = ValidationUtils.trimToNull(req.getParameter("notes"));

        if (bookingId == null || amount == null || amount <= 0) {
            req.setAttribute("ERROR", "Thông tin đơn hoặc số tiền cọc không hợp lệ.");
            return;
        }
        try {
            String payCode = bookingDAO.recordDirectDeposit(
                    bookingId, amount, paymentMethod, referenceCode, notes, staffUser.getUserId());
            req.setAttribute("SUCCESS", "Đã ghi nhận tiền cọc (" + payCode + ") thành công.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            req.setAttribute("ERROR", ex.getMessage());
        }
    }

    private void handleConfirmDeposit(HttpServletRequest req, User staffUser) throws Exception {
        Integer paymentId = ValidationUtils.parseIntOrNull(req.getParameter("paymentId"));
        if (paymentId == null) {
            req.setAttribute("ERROR", "Thiếu mã giao dịch đặt cọc.");
            return;
        }
        try {
            bookingDAO.confirmDepositPayment(paymentId, staffUser.getUserId());
            req.setAttribute("SUCCESS", "Đã xác nhận giao dịch đặt cọc #" + paymentId + " thành công.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            req.setAttribute("ERROR", ex.getMessage());
        }
    }

    private void handleRejectDeposit(HttpServletRequest req, User staffUser) throws Exception {
        Integer paymentId = ValidationUtils.parseIntOrNull(req.getParameter("paymentId"));
        String reason = ValidationUtils.trimToNull(req.getParameter("reason"));
        if (paymentId == null) {
            req.setAttribute("ERROR", "Thiếu mã giao dịch đặt cọc.");
            return;
        }
        try {
            bookingDAO.rejectDepositPayment(paymentId, reason, staffUser.getUserId());
            req.setAttribute("SUCCESS", "Đã từ chối giao dịch đặt cọc #" + paymentId + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            req.setAttribute("ERROR", ex.getMessage());
        }
    }

    private void handleConfirmRefund(HttpServletRequest req, User staffUser) throws Exception {
        Integer paymentId = ValidationUtils.parseIntOrNull(req.getParameter("paymentId"));
        String paymentMethod = ValidationUtils.trimToEmpty(req.getParameter("paymentMethod"));
        String referenceCode = ValidationUtils.trimToNull(req.getParameter("referenceCode"));
        String notes = ValidationUtils.trimToNull(req.getParameter("notes"));
        if (paymentId == null) {
            req.setAttribute("ERROR", "Thiếu mã giao dịch hoàn tiền.");
            return;
        }
        try {
            bookingDAO.confirmRefundPayment(paymentId, paymentMethod, referenceCode, notes, staffUser.getUserId());
            req.setAttribute("SUCCESS", "Đã xác nhận hoàn tiền giao dịch #" + paymentId + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            req.setAttribute("ERROR", ex.getMessage());
        }
    }

    private void handleNoShow(HttpServletRequest req, User staffUser) throws Exception {
        Integer bookingId = ValidationUtils.parseIntOrNull(req.getParameter("bookingId"));
        String reason = ValidationUtils.trimToNull(req.getParameter("reason"));
        boolean isAdmin = AuthUtils.isAdmin(staffUser);
        boolean adminExceptionRefund = "1".equals(req.getParameter("adminExceptionRefund"));
        Double exceptionRefundAmount = ValidationUtils.parseDoubleOrNull(req.getParameter("exceptionRefundAmount"));
        String refundMethod = ValidationUtils.trimToEmpty(req.getParameter("refundMethod"));
        String referenceCode = ValidationUtils.trimToNull(req.getParameter("referenceCode"));

        if (bookingId == null) {
            req.setAttribute("ERROR", "Thiếu mã đơn đặt phòng.");
            return;
        }
        if (adminExceptionRefund && !isAdmin) {
            throw new SecurityException("Chỉ Admin mới có quyền phê duyệt hoàn tiền ngoại lệ cho NoShow.");
        }
        double safeRefundAmt = (exceptionRefundAmount != null) ? exceptionRefundAmount : 0.0;

        try {
            bookingDAO.markNoShow(bookingId, reason, adminExceptionRefund, safeRefundAmt,
                    refundMethod, referenceCode, isAdmin, staffUser.getUserId());
            req.setAttribute("SUCCESS", "Đã xử lý trạng thái NoShow cho đơn #" + bookingId + " và giải phóng phòng.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            req.setAttribute("ERROR", ex.getMessage());
        }
    }

    private void handleNoShowExceptionRefund(HttpServletRequest req, User staffUser) throws Exception {
        if (!AuthUtils.isAdmin(staffUser)) {
            throw new SecurityException("Chỉ Admin mới có quyền phê duyệt hoàn tiền ngoại lệ cho NoShow.");
        }
        Integer bookingId = ValidationUtils.parseIntOrNull(req.getParameter("bookingId"));
        Double refundAmount = ValidationUtils.parseDoubleOrNull(req.getParameter("refundAmount"));
        String refundMethod = ValidationUtils.trimToEmpty(req.getParameter("refundMethod"));
        String referenceCode = ValidationUtils.trimToNull(req.getParameter("referenceCode"));
        String reason = ValidationUtils.trimToNull(req.getParameter("reason"));

        if (bookingId == null || refundAmount == null || refundAmount <= 0) {
            req.setAttribute("ERROR", "Số tiền hoàn ngoại lệ không hợp lệ.");
            return;
        }
        try {
            bookingDAO.approveNoShowExceptionRefund(
                    bookingId, refundAmount, refundMethod, referenceCode, reason, staffUser.getUserId());
            req.setAttribute("SUCCESS", "Admin đã phê duyệt hoàn tiền ngoại lệ cho đơn NoShow #" + bookingId + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            req.setAttribute("ERROR", ex.getMessage());
        }
    }

    private boolean handleCreateWalkIn(HttpServletRequest req, HttpServletResponse resp, User staffUser) throws Exception {
        String customerMode = ValidationUtils.trimToEmpty(req.getParameter("customerMode"));
        Integer customerId = ValidationUtils.parseIntOrNull(req.getParameter("customerId"));
        Integer roomTypeId = ValidationUtils.parseIntOrNull(req.getParameter("roomTypeId"));
        Integer roomQty = ValidationUtils.parseIntOrNull(req.getParameter("roomQty"));
        Integer guests = ValidationUtils.parseIntOrNull(req.getParameter("guests"));
        Date checkIn = ValidationUtils.parseDateOrNull(req.getParameter("checkIn"));
        Date checkOut = ValidationUtils.parseDateOrNull(req.getParameter("checkOut"));
        String specialRequests = ValidationUtils.trimToNull(req.getParameter("specialRequests"));
        boolean collectDepositNow = "1".equals(req.getParameter("collectDepositNow"));
        boolean checkInNow = "1".equals(req.getParameter("checkInNow"));
        String depositMethod = ValidationUtils.trimToEmpty(req.getParameter("depositMethod"));
        String depositRefCode = ValidationUtils.trimToNull(req.getParameter("depositRefCode"));

        if (checkIn == null || checkOut == null || !checkOut.toLocalDate().isAfter(checkIn.toLocalDate())) {
            req.setAttribute("ERROR", "Ngày trả phòng phải sau ngày nhận phòng.");
            return false;
        }
        if (checkIn.toLocalDate().isBefore(LocalDate.now())) {
            req.setAttribute("ERROR", "Ngày nhận phòng không được trước ngày hôm nay.");
            return false;
        }
        if (roomTypeId == null || roomQty == null || roomQty < 1 || guests == null || guests < 1) {
            req.setAttribute("ERROR", "Thông tin loại phòng, số phòng và số khách không hợp lệ.");
            return false;
        }

        if ("new".equals(customerMode)) {
            String fullName = ValidationUtils.trimToEmpty(req.getParameter("newFullName"));
            String phone = ValidationUtils.trimToEmpty(req.getParameter("newPhone"));
            String idNumber = ValidationUtils.trimToNull(req.getParameter("newIdNumber"));
            String email = ValidationUtils.trimToNull(req.getParameter("newEmail"));

            if (fullName.length() < 2) {
                req.setAttribute("ERROR", "Vui lòng nhập họ tên khách hàng mới.");
                return false;
            }
            if (!ValidationUtils.isValidPhone(phone)) {
                req.setAttribute("ERROR", "Số điện thoại khách hàng mới không hợp lệ.");
                return false;
            }
            if (email != null && !ValidationUtils.isValidEmail(email)) {
                req.setAttribute("ERROR", "Email khách hàng mới không hợp lệ.");
                return false;
            }
            if (idNumber != null) {
                if (!ValidationUtils.isValidIdNumber(idNumber)) {
                    req.setAttribute("ERROR", "Số CCCD/CMND không hợp lệ (8–20 ký tự chữ/số).");
                    return false;
                }
                if (customerDAO.existsByIdNumber(idNumber, null)) {
                    req.setAttribute("ERROR", "Số CCCD/CMND đã tồn tại. Vui lòng chọn khách hàng có sẵn trong danh sách.");
                    return false;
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
                return false;
            }
        }

        try {
            Booking created = bookingDAO.createWalkInBooking(
                    customerId, roomTypeId, roomQty, guests, checkIn, checkOut,
                    specialRequests, staffUser.getUserId(), collectDepositNow, depositMethod, depositRefCode);
            if (checkInNow) {
                resp.sendRedirect(req.getContextPath() + "/staff/stays?bookingId=" + created.getBookingId());
                return true;
            }
            req.setAttribute("SUCCESS", "Đã tạo đơn đặt phòng tại quầy " + created.getBookingCode() + " (Confirmed)"
                    + (collectDepositNow ? " và đã ghi nhận tiền cọc." : "."));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            req.setAttribute("ERROR", ex.getMessage());
        }
        return false;
    }

    private void loadAndForward(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        User staffUser = AuthUtils.getLoginUser(req);
        boolean isAdmin = AuthUtils.isAdmin(staffUser);

        String keyword = ValidationUtils.trimToEmpty(req.getParameter("keyword"));
        String status = ValidationUtils.trimToEmpty(req.getParameter("status"));
        String source = ValidationUtils.trimToEmpty(req.getParameter("source"));
        Date checkInFrom = ValidationUtils.parseDateOrNull(req.getParameter("checkInFrom"));
        Date checkInTo = ValidationUtils.parseDateOrNull(req.getParameter("checkInTo"));

        List<Booking> bookings = bookingDAO.search(keyword, status, source, checkInFrom, checkInTo);
        List<Booking> allBookings = bookingDAO.search(null, null, null, null, null);
        List<Customer> customers = customerDAO.findAll();
        List<RoomType> roomTypes = roomTypeDAO.findAllActive();
        List<Payment> pendingPayments = bookingDAO.findBookingPayments(null, AppConstants.TX_STATUS_PENDING);
        List<Payment> allBookingPayments = bookingDAO.findBookingPayments(null, null);
        Map<String, String> policyMap = bookingDAO.loadBookingPolicySummary();

        Map<Integer, String> bookingCodeMap = new HashMap<>();
        for (Booking ab : allBookings) {
            bookingCodeMap.put(ab.getBookingId(), ab.getBookingCode());
        }

        Map<Integer, Double> refundedByBookingMap = new HashMap<>();
        for (Payment p : allBookingPayments) {
            if (p.getBookingId() != null
                    && AppConstants.TX_REFUND.equals(p.getTransactionType())
                    && (AppConstants.TX_STATUS_PENDING.equals(p.getStatus())
                        || AppConstants.TX_STATUS_COMPLETED.equals(p.getStatus()))) {
                refundedByBookingMap.merge(p.getBookingId(), p.getAmount(), Double::sum);
            }
        }

        Map<Integer, BookingDAO.CancellationQuote> cancelQuoteMap = new HashMap<>();
        Map<Integer, Double> refundableNoShowMap = new HashMap<>();
        int overdueDepositCount = 0;
        long nowMs = System.currentTimeMillis();
        for (Booking b : bookings) {
            if (AppConstants.BOOKING_PENDING.equals(b.getStatus())
                    || AppConstants.BOOKING_CONFIRMED.equals(b.getStatus())) {
                cancelQuoteMap.put(b.getBookingId(), bookingDAO.calculateCancellationQuote(b));
            }
            if (AppConstants.BOOKING_NO_SHOW.equals(b.getStatus()) && b.getPaidDeposit() > 0) {
                double alreadyRefunded = refundedByBookingMap.getOrDefault(b.getBookingId(), 0.0);
                double rem = Math.max(0.0, b.getPaidDeposit() - alreadyRefunded);
                if (rem > 0.01) {
                    refundableNoShowMap.put(b.getBookingId(), rem);
                }
            }
            if (AppConstants.BOOKING_CONFIRMED.equals(b.getStatus())
                    && b.getPaidDeposit() < b.getRequiredDeposit()
                    && b.getDepositDueAt() != null
                    && b.getDepositDueAt().getTime() < nowMs) {
                overdueDepositCount++;
            }
        }

        req.setAttribute("bookings", bookings);
        req.setAttribute("customers", customers);
        req.setAttribute("roomTypes", roomTypes);
        req.setAttribute("pendingPayments", pendingPayments);
        req.setAttribute("allBookingPayments", allBookingPayments);
        req.setAttribute("bookingCodeMap", bookingCodeMap);
        req.setAttribute("cancelQuoteMap", cancelQuoteMap);
        req.setAttribute("refundableNoShowMap", refundableNoShowMap);
        req.setAttribute("policyMap", policyMap);
        req.setAttribute("overdueDepositCount", overdueDepositCount);
        req.setAttribute("isAdmin", isAdmin);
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
