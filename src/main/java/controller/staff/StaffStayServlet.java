package controller.staff;

import java.io.IOException;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dao.InvoiceDAO;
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

                stayDAO.checkIn(bookingId, customerId, roomId, expectedCheckOut, nightlyRate, staffId, notes);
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
                invoiceDAO.createForStay(stay, surcharge, staffId, notes);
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
