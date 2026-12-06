package controller.auth;

import dao.RoomTypeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.RoomType;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@WebServlet("/rooms")
public class RoomSearchServlet extends HttpServlet {
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate today = LocalDate.now();
        LocalDate checkInDate = parseDateOrDefault(req.getParameter("checkIn"), today.plusDays(1));
        LocalDate checkOutDate = parseDateOrDefault(req.getParameter("checkOut"), checkInDate.plusDays(2));

        String dateError = null;
        if (!checkOutDate.isAfter(checkInDate)) {
            dateError = "Ngày trả phòng phải sau ngày nhận phòng.";
            checkOutDate = checkInDate.plusDays(1);
        }

        int guests = parsePositiveInt(req.getParameter("guests"), 2);
        int roomQty = parsePositiveInt(req.getParameter("roomQty"), 1);
        Integer roomTypeId = parseOptionalInt(req.getParameter("roomTypeId"));
        Double maxPrice = parseOptionalDouble(req.getParameter("maxPrice"));
        String sortBy = req.getParameter("sort");
        if (sortBy == null || sortBy.trim().isEmpty()) {
            sortBy = "price_asc";
        }

        List<RoomType> allRoomTypes = Collections.emptyList();
        List<RoomType> matchedRoomTypes = Collections.emptyList();
        String dbError = null;

        try {
            allRoomTypes = roomTypeDAO.findAllActive();
            matchedRoomTypes = roomTypeDAO.searchAvailable(
                    Date.valueOf(checkInDate),
                    Date.valueOf(checkOutDate),
                    guests,
                    roomQty,
                    roomTypeId,
                    maxPrice,
                    sortBy
            );
        } catch (Exception e) {
            dbError = "Không thể truy vấn dữ liệu phòng từ MySQL: " + e.getMessage();
        }

        req.setAttribute("activeMenu", "rooms");
        req.setAttribute("checkIn", checkInDate.toString());
        req.setAttribute("checkOut", checkOutDate.toString());
        req.setAttribute("guests", guests);
        req.setAttribute("roomQty", roomQty);
        req.setAttribute("selectedRoomTypeId", roomTypeId);
        req.setAttribute("maxPrice", maxPrice);
        req.setAttribute("sortBy", sortBy);
        req.setAttribute("allRoomTypes", allRoomTypes);
        req.setAttribute("matchedRoomTypes", matchedRoomTypes);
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
