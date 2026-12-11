package controller.auth;

import dao.BookingDAO;
import dao.ReviewDAO;
import dao.RoomTypeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Review;
import model.RoomType;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@WebServlet("/rooms")
public class RoomSearchServlet extends HttpServlet {
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate today = LocalDate.now();
        LocalDate checkInDate = parseDateOrDefault(req.getParameter("checkIn"), today.plusDays(1));
        LocalDate checkOutDate = parseDateOrDefault(req.getParameter("checkOut"), checkInDate.plusDays(2));

        String dateError = null;
        if (checkInDate.isBefore(today)) {
            dateError = "Ngày nhận phòng không được ở trong quá khứ.";
            checkInDate = today;
        }
        if (!checkOutDate.isAfter(checkInDate)) {
            if (dateError == null) {
                dateError = "Ngày trả phòng phải sau ngày nhận phòng.";
            }
            checkOutDate = checkInDate.plusDays(1);
        }

        long nights = Math.max(1, ChronoUnit.DAYS.between(checkInDate, checkOutDate));
        int guests = parsePositiveInt(req.getParameter("guests"), 2);
        int roomQty = parsePositiveInt(req.getParameter("roomQty"), 1);
        Integer roomTypeId = parseOptionalInt(req.getParameter("roomTypeId"));
        Double maxPrice = parseOptionalDouble(req.getParameter("maxPrice"));
        if (maxPrice != null && maxPrice <= 0) {
            maxPrice = null;
        }
        String sortBy = req.getParameter("sort");
        if (sortBy == null || sortBy.trim().isEmpty()) {
            sortBy = "recommended";
        }

        List<String> selectedAmenities = new ArrayList<>();
        String[] amenityParams = req.getParameterValues("amenity");
        if (amenityParams != null) {
            for (String a : amenityParams) {
                if (a != null && !a.trim().isEmpty()) {
                    selectedAmenities.add(a.trim());
                }
            }
        }
        boolean requireAllAmenities = "1".equals(req.getParameter("requireAllAmenities"));

        List<RoomType> allRoomTypes = Collections.emptyList();
        List<RoomType> matchedRoomTypes = Collections.emptyList();
        List<String> allAmenities = Collections.emptyList();
        Map<Integer, List<Review>> visibleReviewsByRoomType = Collections.emptyMap();
        Integer topRecommendedId = null;
        String dbError = null;

        try {
            bookingDAO.expirePendingHolds();
            allRoomTypes = roomTypeDAO.findAllActive();
            allAmenities = roomTypeDAO.findAllDistinctAmenities();
            visibleReviewsByRoomType = reviewDAO.findVisibleGroupedByRoomType(5);
            matchedRoomTypes = roomTypeDAO.searchAvailable(
                    Date.valueOf(checkInDate),
                    Date.valueOf(checkOutDate),
                    guests,
                    roomQty,
                    roomTypeId,
                    maxPrice,
                    selectedAmenities,
                    requireAllAmenities,
                    sortBy
            );
            if (!matchedRoomTypes.isEmpty()) {
                RoomType best = matchedRoomTypes.get(0);
                for (RoomType rt : matchedRoomTypes) {
                    if (rt.getMatchScore() > best.getMatchScore()) {
                        best = rt;
                    }
                }
                topRecommendedId = best.getRoomTypeId();
            }
        } catch (Exception e) {
            dbError = "Không thể truy vấn dữ liệu phòng từ MySQL: " + e.getMessage();
        }

        req.setAttribute("activeMenu", "rooms");
        req.setAttribute("checkIn", checkInDate.toString());
        req.setAttribute("checkOut", checkOutDate.toString());
        req.setAttribute("nights", nights);
        req.setAttribute("guests", guests);
        req.setAttribute("roomQty", roomQty);
        req.setAttribute("selectedRoomTypeId", roomTypeId);
        req.setAttribute("maxPrice", maxPrice);
        req.setAttribute("sortBy", sortBy);
        req.setAttribute("allAmenities", allAmenities);
        req.setAttribute("selectedAmenities", selectedAmenities);
        req.setAttribute("requireAllAmenities", requireAllAmenities);
        req.setAttribute("topRecommendedId", topRecommendedId);
        req.setAttribute("allRoomTypes", allRoomTypes);
        req.setAttribute("matchedRoomTypes", matchedRoomTypes);
        req.setAttribute("visibleReviewsByRoomType", visibleReviewsByRoomType);
        req.setAttribute("dateError", dateError);
        req.setAttribute("dbError", dbError);

        req.getRequestDispatcher("/WEB-INF/views/public/rooms.jsp").forward(req, resp);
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

    private int parsePositiveInt(String raw, int fallback) {
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : fallback;
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private Integer parseOptionalInt(String raw) {
        try {
            if (raw != null && !raw.trim().isEmpty()) {
                return Integer.parseInt(raw.trim());
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private Double parseOptionalDouble(String raw) {
        try {
            if (raw != null && !raw.trim().isEmpty()) {
                return Double.parseDouble(raw.trim());
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
