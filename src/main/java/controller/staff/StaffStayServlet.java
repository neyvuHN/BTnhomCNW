package controller.staff;

import java.io.IOException;
import java.sql.Date;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dao.InvoiceDAO;
import dao.LoyaltyDAO;
import dao.NotificationDAO;
import dao.PaymentDAO;
import dao.RoomUpgradeDAO;
import dao.ServiceDAO;
import dao.StayDAO;
import dao.StayServiceDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Booking;
import model.Customer;
import model.Invoice;
import model.Payment;
import model.Room;
import model.RoomUpgrade;
import model.Service;
import model.Stay;
import model.StayService;
import model.User;
import utils.AppConstants;
import utils.AuthUtils;
import utils.ValidationUtils;

/**
 * Controller nhan phong (Check-in), tra phong (Check-out), nang cap phong,
 * lap hoa don, thanh toan va hoan tien hoa don (/staff/stays).
 */
@WebServlet("/staff/stays")
public class StaffStayServlet extends HttpServlet {

    private final StayDAO stayDAO = new StayDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final ServiceDAO serviceDAO = new ServiceDAO();
    private final StayServiceDAO stayServiceDAO = new StayServiceDAO();
    private final RoomUpgradeDAO roomUpgradeDAO = new RoomUpgradeDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final LoyaltyDAO loyaltyDAO = new LoyaltyDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (AuthUtils.requireStaffOrAdmin(req, resp) == null) return;
        String keyword = req.getParameter("keyword");
        String status = req.getParameter("status");
        String paymentStatus = req.getParameter("paymentStatus");
        Date dateFrom = ValidationUtils.parseDateOrNull(req.getParameter("dateFrom"));
        Date dateTo = ValidationUtils.parseDateOrNull(req.getParameter("dateTo"));

        try {
            List<Stay> stays = stayDAO.search(keyword, status, paymentStatus, dateFrom, dateTo);
            List<Booking> confirmedBookings = stayDAO.findConfirmedBookings();
            List<Room> availableRooms = stayDAO.findAvailableRooms();
            Map<Integer, Double> roomPriceMap = stayDAO.findAvailableRoomPrices();
            List<Service> activeServices = serviceDAO.search(null, Boolean.TRUE);
            Map<Integer, List<RoomUpgrade>> upgradeMap = roomUpgradeDAO.findGroupedByStayId();
            Map<Integer, List<StayService>> stayServicesMap = stayServiceDAO.findGroupedByStayId();
            Map<Integer, List<Payment>> invoicePaymentsMap = paymentDAO.findInvoicePaymentsGroupedByInvoiceId();
            LoyaltyDAO.LoyaltyPolicy loyaltyPolicy = loyaltyDAO.loadPolicy();

            Map<Integer, Invoice> invoiceMap = new HashMap<>();
            Map<Integer, Customer> customerLoyaltyMap = new HashMap<>();
            for (Stay s : stays) {
                Invoice inv = invoiceDAO.findByStayId(s.getStayId());
                if (inv != null) {
                    invoiceMap.put(s.getStayId(), inv);
                }
                if (!customerLoyaltyMap.containsKey(s.getCustomerId())) {
                    Customer cust = loyaltyDAO.findCustomerLoyalty(s.getCustomerId());
                    if (cust != null) {
                        customerLoyaltyMap.put(s.getCustomerId(), cust);
                    }
                }
            }

            req.setAttribute("stays", stays);
            req.setAttribute("confirmedBookings", confirmedBookings);
            req.setAttribute("availableRooms", availableRooms);
            req.setAttribute("roomPriceMap", roomPriceMap);
            req.setAttribute("activeServices", activeServices);
            req.setAttribute("invoiceMap", invoiceMap);
            req.setAttribute("upgradeMap", upgradeMap);
            req.setAttribute("stayServicesMap", stayServicesMap);
            req.setAttribute("invoicePaymentsMap", invoicePaymentsMap);
            req.setAttribute("customerLoyaltyMap", customerLoyaltyMap);
            req.setAttribute("loyaltyPolicy", loyaltyPolicy);
            req.setAttribute("keyword", keyword != null ? keyword : "");
            req.setAttribute("status", status != null ? status : "all");
            req.setAttribute("paymentStatus", paymentStatus != null ? paymentStatus : "all");
            req.setAttribute("dateFrom", dateFrom != null ? dateFrom.toString() : "");
            req.setAttribute("dateTo", dateTo != null ? dateTo.toString() : "");
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải dữ liệu lưu trú: " + e.getMessage());
        }

        req.setAttribute("activeMenu", "stays");
        req.getRequestDispatcher("/WEB-INF/views/staff/stays.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User staff = AuthUtils.requireStaffOrAdmin(req, resp);
        if (staff == null) return;
        String action = ValidationUtils.trimToEmpty(req.getParameter("action"));
        Integer staffId = staff.getUserId();

        try {
            if ("checkin".equals(action)) {
                String bookingIdStr = req.getParameter("bookingId");
                Integer bookingId = (bookingIdStr != null && !bookingIdStr.trim().isEmpty())
                        ? Integer.parseInt(bookingIdStr.trim()) : null;
                int customerId = Integer.parseInt(req.getParameter("customerId").trim());
                int roomId = Integer.parseInt(req.getParameter("roomId").trim());
                Date expectedCheckOut = Date.valueOf(req.getParameter("expectedCheckOut").trim());
                double nightlyRate = Double.parseDouble(req.getParameter("nightlyRate").trim());
                String notes = ValidationUtils.trimToNull(req.getParameter("notes"));

                int stayId = stayDAO.checkIn(bookingId, customerId, roomId, expectedCheckOut, nightlyRate, staffId, notes);
                Stay checkedInStay = stayDAO.findById(stayId);
                String roomLabel = checkedInStay != null && checkedInStay.getRoomNumber() != null
                        ? checkedInStay.getRoomNumber() : ("#" + roomId);
                notificationDAO.createForCustomer(
                        customerId,
                        AppConstants.NOTIF_CHECKIN,
                        "Nhận phòng thành công: Phòng " + roomLabel,
                        "Quý khách đã hoàn tất thủ tục nhận phòng " + roomLabel
                                + " (ngày trả dự kiến: " + expectedCheckOut + "). Chúc quý khách có kỳ nghỉ thoải mái tại Aurore!",
                        bookingId
                );
                resp.sendRedirect(req.getContextPath() + "/staff/stays?msg=checkedin");
                return;
            }

            if ("checkout".equals(action)) {
                int stayId = Integer.parseInt(req.getParameter("stayId").trim());
                double surcharge = 0.0;
                String surchargeStr = ValidationUtils.trimToEmpty(req.getParameter("surcharge"));
                if (!surchargeStr.isEmpty()) {
                    surcharge = Double.parseDouble(surchargeStr);
                }
                if (surcharge < 0) {
                    throw new IllegalArgumentException("Phụ phí không được âm.");
                }

                int pointsToRedeem = 0;
                String pointsStr = ValidationUtils.trimToEmpty(req.getParameter("pointsToRedeem"));
                if (!pointsStr.isEmpty()) {
                    pointsToRedeem = Integer.parseInt(pointsStr);
                }
                if (pointsToRedeem < 0) {
                    throw new IllegalArgumentException("Số điểm sử dụng không được âm.");
                }
                String notes = ValidationUtils.trimToNull(req.getParameter("notes"));

                Stay stayBefore = stayDAO.findById(stayId);
                if (stayBefore == null) {
                    throw new IllegalArgumentException("Không tìm thấy phiếu thuê.");
                }

                int invoiceId = stayDAO.checkOutAndCreateInvoice(stayId, surcharge, pointsToRedeem, staffId, notes);
                Invoice createdInv = invoiceDAO.findById(invoiceId);
                if (createdInv != null) {
                    NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
                    String depositNote = createdInv.getDepositDeducted() > 0
                            ? (", đã trừ tiền cọc " + nf.format(Math.round(createdInv.getDepositDeducted())) + "₫")
                            : "";
                    String discountNote = (createdInv.getTierDiscountAmount() + createdInv.getPointsDiscountAmount()) > 0
                            ? (", ưu đãi thành viên/điểm -" + nf.format(Math.round(createdInv.getTierDiscountAmount() + createdInv.getPointsDiscountAmount())) + "₫")
                            : "";
                    notificationDAO.createForCustomer(
                            stayBefore.getCustomerId(),
                            AppConstants.NOTIF_SYSTEM,
                            "Trả phòng & Hóa đơn " + createdInv.getInvoiceCode(),
                            "Phiếu lưu trú " + stayBefore.getStayCode() + " (Phòng " + stayBefore.getRoomNumber()
                                    + ") đã hoàn tất trả phòng. Thành tiền sau ưu đãi: " + nf.format(Math.round(createdInv.getTotalAmount()))
                                    + "₫" + discountNote + depositNote + ". Số tiền cần thanh toán: "
                                    + nf.format(Math.round(createdInv.getFinalPayable())) + "₫.",
                            stayBefore.getBookingId()
                    );
                }
                resp.sendRedirect(req.getContextPath() + "/staff/stays?msg=checkedout");
                return;
            }

            if ("pay".equals(action)) {
                int invoiceId = Integer.parseInt(req.getParameter("invoiceId").trim());
                double amount = Double.parseDouble(req.getParameter("amount").trim());
                String method = ValidationUtils.trimToEmpty(req.getParameter("paymentMethod"));
                String refCode = ValidationUtils.trimToNull(req.getParameter("referenceCode"));
                String notes = ValidationUtils.trimToNull(req.getParameter("notes"));

                paymentDAO.recordPayment(invoiceId, amount, method, refCode, notes, staffId);
                Invoice updatedInv = invoiceDAO.findById(invoiceId);
                if (updatedInv != null && AppConstants.PAYMENT_STATUS_PAID.equals(updatedInv.getPaymentStatus())) {
                    NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
                    notificationDAO.createForCustomer(
                            updatedInv.getCustomerId(),
                            AppConstants.NOTIF_SYSTEM,
                            "Thanh toán hóa đơn hoàn tất: " + updatedInv.getInvoiceCode(),
                            "Hóa đơn " + updatedInv.getInvoiceCode() + " (tổng thanh toán "
                                    + nf.format(Math.round(updatedInv.getTotalAmount()))
                                    + "₫) đã được thanh toán đầy đủ. Cảm ơn quý khách đã lưu trú tại Aurore!",
                            updatedInv.getBookingId()
                    );
                }
                resp.sendRedirect(req.getContextPath() + "/staff/stays?msg=paid");
                return;
            }

            if ("refund".equals(action)) {
                int invoiceId = Integer.parseInt(req.getParameter("invoiceId").trim());
                double amount = Double.parseDouble(req.getParameter("amount").trim());
                String method = ValidationUtils.trimToEmpty(req.getParameter("paymentMethod"));
                String refCode = ValidationUtils.trimToNull(req.getParameter("referenceCode"));
                String notes = ValidationUtils.trimToNull(req.getParameter("notes"));

                paymentDAO.refundInvoicePayment(invoiceId, amount, method, refCode, notes, staffId);
                resp.sendRedirect(req.getContextPath() + "/staff/stays?msg=refunded");
                return;
            }

            if ("addService".equals(action)) {
                int stayId = Integer.parseInt(req.getParameter("stayId").trim());
                int serviceId = Integer.parseInt(req.getParameter("serviceId").trim());
                int quantity = Integer.parseInt(req.getParameter("quantity").trim());
                String notes = ValidationUtils.trimToNull(req.getParameter("notes"));

                stayServiceDAO.addServiceToStay(stayId, serviceId, quantity, staffId, notes);
                resp.sendRedirect(req.getContextPath() + "/staff/stays?msg=service_added");
                return;
            }

            if ("upgrade".equals(action)) {
                int stayId = Integer.parseInt(req.getParameter("stayId").trim());
                int newRoomId = Integer.parseInt(req.getParameter("newRoomId").trim());
                String reason = ValidationUtils.trimToNull(req.getParameter("reason"));

                roomUpgradeDAO.upgradeRoom(stayId, newRoomId, reason, staffId);
                resp.sendRedirect(req.getContextPath() + "/staff/stays?msg=upgraded");
                return;
            }

            resp.sendRedirect(req.getContextPath() + "/staff/stays");
        } catch (Exception e) {
            req.setAttribute("error", "Lỗi thao tác: " + e.getMessage());
            doGet(req, resp);
        }
    }
}
