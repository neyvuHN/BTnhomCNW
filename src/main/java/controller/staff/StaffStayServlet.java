package controller.staff;

import java.io.IOException;
import java.sql.Date;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dao.InvoiceDAO;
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
import model.Invoice;
import model.Room;
import model.Service;
import model.Stay;
import model.User;
import utils.AppConstants;
import utils.AuthUtils;

/**
 * Controller nhan phong (Check-in), tra phong (Check-out), lap hoa don va thanh toan (/staff/stays).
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

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String keyword = req.getParameter("keyword");
        String status = req.getParameter("status");

        try {
            List<Stay> stays = stayDAO.search(keyword, status);
            List<Booking> confirmedBookings = stayDAO.findConfirmedBookings();
            List<Room> availableRooms = stayDAO.findAvailableRooms();
            Map<Integer, Double> roomPriceMap = stayDAO.findAvailableRoomPrices();
            List<Service> activeServices = serviceDAO.search(null, Boolean.TRUE);

            Map<Integer, Invoice> invoiceMap = new HashMap<>();
            for (Stay s : stays) {
                Invoice inv = invoiceDAO.findByStayId(s.getStayId());
                if (inv != null) {
                    invoiceMap.put(s.getStayId(), inv);
                }
            }

            req.setAttribute("stays", stays);
            req.setAttribute("confirmedBookings", confirmedBookings);
            req.setAttribute("availableRooms", availableRooms);
            req.setAttribute("roomPriceMap", roomPriceMap);
            req.setAttribute("activeServices", activeServices);
            req.setAttribute("invoiceMap", invoiceMap);
            req.setAttribute("keyword", keyword != null ? keyword : "");
            req.setAttribute("status", status != null ? status : "all");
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
        String action = req.getParameter("action");
        User staff = AuthUtils.getLoginUser(req);
        Integer staffId = staff != null ? staff.getUserId() : null;

        try {
            if ("checkin".equals(action)) {
                String bookingIdStr = req.getParameter("bookingId");
                Integer bookingId = (bookingIdStr != null && !bookingIdStr.isEmpty())
                        ? Integer.parseInt(bookingIdStr) : null;
                int customerId = Integer.parseInt(req.getParameter("customerId"));
                int roomId = Integer.parseInt(req.getParameter("roomId"));
                Date expectedCheckOut = Date.valueOf(req.getParameter("expectedCheckOut"));
                double nightlyRate = Double.parseDouble(req.getParameter("nightlyRate"));
                String notes = req.getParameter("notes");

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
                int stayId = Integer.parseInt(req.getParameter("stayId"));
                double surcharge = 0.0;
                String surchargeStr = req.getParameter("surcharge");
                if (surchargeStr != null && !surchargeStr.trim().isEmpty()) {
                    surcharge = Double.parseDouble(surchargeStr.trim());
                }
                String notes = req.getParameter("notes");

                Stay stay = stayDAO.findById(stayId);
                if (stay == null) {
                    throw new Exception("Không tìm thấy phiếu thuê.");
                }
                stayDAO.checkOut(stayId, staffId);
                int invoiceId = invoiceDAO.createForStay(stay, surcharge, staffId, notes);
                Invoice createdInv = invoiceDAO.findById(invoiceId);
                if (createdInv != null) {
                    NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
                    String depositNote = createdInv.getDepositDeducted() > 0
                            ? (", đã trừ tiền cọc " + nf.format(Math.round(createdInv.getDepositDeducted())) + "₫")
                            : "";
                    notificationDAO.createForCustomer(
                            stay.getCustomerId(),
                            AppConstants.NOTIF_SYSTEM,
                            "Trả phòng & Hóa đơn " + createdInv.getInvoiceCode(),
                            "Phiếu lưu trú " + stay.getStayCode() + " (Phòng " + stay.getRoomNumber()
                                    + ") đã hoàn tất trả phòng. Tổng chi phí: " + nf.format(Math.round(createdInv.getTotalAmount()))
                                    + "₫" + depositNote + ". Số tiền cần thanh toán: "
                                    + nf.format(Math.round(createdInv.getFinalPayable())) + "₫.",
                            stay.getBookingId()
                    );
                }
                resp.sendRedirect(req.getContextPath() + "/staff/stays?msg=checkedout");
                return;
            }

            if ("pay".equals(action)) {
                int invoiceId = Integer.parseInt(req.getParameter("invoiceId"));
                double amount = Double.parseDouble(req.getParameter("amount"));
                String method = req.getParameter("paymentMethod");
                String refCode = req.getParameter("referenceCode");
                String notes = req.getParameter("notes");

                paymentDAO.recordPayment(invoiceId, amount, method, refCode, notes, staffId);
                Invoice updatedInv = invoiceDAO.findById(invoiceId);
                if (updatedInv != null && AppConstants.PAYMENT_STATUS_PAID.equals(updatedInv.getPaymentStatus())) {
                    NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
                    notificationDAO.createForCustomer(
                            updatedInv.getCustomerId(),
                            AppConstants.NOTIF_SYSTEM,
                            "Thanh toán hóa đơn hoàn tất: " + updatedInv.getInvoiceCode(),
                            "Hóa đơn " + updatedInv.getInvoiceCode() + " với số tiền "
                                    + nf.format(Math.round(updatedInv.getFinalPayable()))
                                    + "₫ đã được thanh toán đầy đủ. Cảm ơn quý khách đã lưu trú tại Aurore!",
                            updatedInv.getBookingId()
                    );
                }
                resp.sendRedirect(req.getContextPath() + "/staff/stays?msg=paid");
                return;
            }

            if ("addService".equals(action)) {
                int stayId = Integer.parseInt(req.getParameter("stayId"));
                int serviceId = Integer.parseInt(req.getParameter("serviceId"));
                int quantity = Integer.parseInt(req.getParameter("quantity"));
                String notes = req.getParameter("notes");

                stayServiceDAO.addServiceToStay(stayId, serviceId, quantity, staffId, notes);
                resp.sendRedirect(req.getContextPath() + "/staff/stays?msg=service_added");
                return;
            }

            if ("upgrade".equals(action)) {
                int stayId = Integer.parseInt(req.getParameter("stayId"));
                int newRoomId = Integer.parseInt(req.getParameter("newRoomId"));
                double newRate = Double.parseDouble(req.getParameter("newNightlyRate"));
                String reason = req.getParameter("reason");

                roomUpgradeDAO.upgradeRoom(stayId, newRoomId, newRate, reason, staffId);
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
