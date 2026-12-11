package controller.auth;

import dao.BookingDAO;
import dao.ReviewDAO;
import dao.RoomDAO;
import dao.RoomTypeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Review;
import model.Room;
import model.RoomType;
import utils.ValidationUtils;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@WebServlet("/room-detail")
public class RoomDetailServlet extends HttpServlet {
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();
    private final RoomDAO roomDAO = new RoomDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer roomTypeId = ValidationUtils.parseIntOrNull(req.getParameter("id"));
        if (roomTypeId == null) {
            roomTypeId = ValidationUtils.parseIntOrNull(req.getParameter("roomTypeId"));
        }
        if (roomTypeId == null) {
            resp.sendRedirect(req.getContextPath() + "/rooms");
            return;
        }

        LocalDate today = LocalDate.now();
        String dateError = null;
        LocalDate checkIn = parseDateOrDefault(req.getParameter("checkIn"), today.plusDays(1));
        if (checkIn.isBefore(today)) {
            dateError = "Ngày nhận phòng không được ở trong quá khứ.";
            checkIn = today;
        }
        LocalDate checkOut = parseDateOrDefault(req.getParameter("checkOut"), checkIn.plusDays(2));
        if (!checkOut.isAfter(checkIn)) {
            dateError = "Ngày trả phòng phải sau ngày nhận phòng.";
            checkOut = checkIn.plusDays(1);
        }
        req.setAttribute("dateError", dateError);
        long nights = Math.max(1, ChronoUnit.DAYS.between(checkIn, checkOut));
        Integer guests = ValidationUtils.parseIntOrNull(req.getParameter("guests"));
        Integer roomQty = ValidationUtils.parseIntOrNull(req.getParameter("roomQty"));
        if (guests == null || guests < 1) guests = 2;
        if (roomQty == null || roomQty < 1) roomQty = 1;

        try {
            bookingDAO.expirePendingHolds();
            RoomType roomType = roomTypeDAO.findById(roomTypeId);
            if (roomType == null || !roomType.isActive()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            Map<Integer, double[]> ratingMap = reviewDAO.getRatingSummaryByRoomType();
            double[] ratingInfo = ratingMap.get(roomTypeId);
            if (ratingInfo != null) {
                roomType.setAverageRating(ratingInfo[0]);
                roomType.setReviewCount((int) Math.round(ratingInfo[1]));
            }

            List<RoomType> availList = roomTypeDAO.searchAvailable(
                    Date.valueOf(checkIn), Date.valueOf(checkOut), 1, 1, roomTypeId, null, null, false, "price_asc");
            int availableCount = availList.isEmpty() ? 0 : availList.get(0).getAvailableCount();
            roomType.setAvailableCount(availableCount);

            List<Room> rooms = roomDAO.search(null, roomTypeId, null, Boolean.TRUE);
            Map<Integer, List<Review>> reviewMap = reviewDAO.findVisibleGroupedByRoomType(20);
            List<Review> reviews = reviewMap.getOrDefault(roomTypeId, Collections.emptyList());

            req.setAttribute("roomType", roomType);
            req.setAttribute("rooms", rooms);
            req.setAttribute("reviews", reviews);
            req.setAttribute("checkIn", checkIn.toString());
            req.setAttribute("checkOut", checkOut.toString());
            req.setAttribute("nights", nights);
            req.setAttribute("guests", guests);
            req.setAttribute("roomQty", roomQty);
            req.setAttribute("activeMenu", "rooms");
            req.getRequestDispatcher("/WEB-INF/views/public/room-detail.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi tai chi tiet hang phong: " + e.getMessage(), e);
        }
    }

    private LocalDate parseDateOrDefault(String raw, LocalDate fallback) {
        try {
            if (raw != null && !raw.trim().isEmpty()) {
                return LocalDate.parse(raw.trim());
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }
}
