package controller.staff;

import dao.CalendarDAO;
import dao.RoomTypeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.RoomType;
import model.User;
import utils.AuthUtils;
import utils.ValidationUtils;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Controller Lich dat phong dang Calendar cho Staff/Admin (Muc 3.11 - B5).
 */
@WebServlet("/staff/calendar")
public class StaffCalendarServlet extends HttpServlet {

    private final CalendarDAO calendarDAO = new CalendarDAO();
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = AuthUtils.requireLogin(req, resp);
        if (loginUser == null) {
            return;
        }
        if (!AuthUtils.isStaffOrAdmin(loginUser)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("errorCode", 403);
            req.setAttribute("errorMessage", "Chỉ Staff hoặc Admin mới được truy cập lịch đặt phòng Calendar.");
            req.getRequestDispatcher("/WEB-INF/views/common/error.jsp").forward(req, resp);
            return;
        }

        String view = ValidationUtils.trimToEmpty(req.getParameter("view"));
        if (!"day".equals(view) && !"week".equals(view)) {
            view = "month";
        }

        LocalDate today = LocalDate.now();
        LocalDate focusDate = parseLocalDateOrDefault(req.getParameter("date"), today);
        YearMonth ym = parseYearMonthOrDefault(req.getParameter("month"), YearMonth.from(focusDate));

        LocalDate rangeStart;
        LocalDate rangeEndExclusive;
        String prevQuery;
        String nextQuery;
        String periodLabel;

        if ("day".equals(view)) {
            rangeStart = focusDate;
            rangeEndExclusive = focusDate.plusDays(1);
            prevQuery = "view=day&date=" + focusDate.minusDays(1);
            nextQuery = "view=day&date=" + focusDate.plusDays(1);
            periodLabel = "Ngày " + focusDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            ym = YearMonth.from(focusDate);
        } else if ("week".equals(view)) {
            rangeStart = focusDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            rangeEndExclusive = rangeStart.plusDays(7);
            prevQuery = "view=week&date=" + focusDate.minusWeeks(1);
            nextQuery = "view=week&date=" + focusDate.plusWeeks(1);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM");
            periodLabel = "Tuần " + rangeStart.format(fmt) + " – " + rangeEndExclusive.minusDays(1).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            ym = YearMonth.from(focusDate);
        } else {
            rangeStart = ym.atDay(1);
            rangeEndExclusive = ym.plusMonths(1).atDay(1);
            prevQuery = "view=month&month=" + ym.minusMonths(1);
            nextQuery = "view=month&month=" + ym.plusMonths(1);
            periodLabel = "Tháng " + ym.getMonthValue() + "/" + ym.getYear();
        }

        List<LocalDate> daysList = new ArrayList<>();
        for (LocalDate d = rangeStart; d.isBefore(rangeEndExclusive); d = d.plusDays(1)) {
            daysList.add(d);
        }

        Integer roomTypeId = ValidationUtils.parseIntOrNull(req.getParameter("roomTypeId"));
        String statusFilter = ValidationUtils.trimToNull(req.getParameter("status"));
        String keyword = ValidationUtils.trimToEmpty(req.getParameter("keyword"));

        try {
            CalendarDAO.CalendarData calendarData = calendarDAO.loadCalendar(
                    rangeStart, rangeEndExclusive, roomTypeId, statusFilter, keyword);
            List<RoomType> roomTypes = roomTypeDAO.findAllActive();

            req.setAttribute("calendarData", calendarData);
            req.setAttribute("roomTypes", roomTypes);
        } catch (Exception e) {
            req.setAttribute("ERROR", "Không thể tải dữ liệu lịch đặt phòng: " + e.getMessage());
        }

        req.setAttribute("view", view);
        req.setAttribute("monthStr", ym.toString());
        req.setAttribute("dateStr", focusDate.toString());
        req.setAttribute("today", today);
        req.setAttribute("todayStr", today.toString());
        req.setAttribute("rangeStart", rangeStart);
        req.setAttribute("rangeEndInclusive", rangeEndExclusive.minusDays(1));
        req.setAttribute("prevQuery", prevQuery);
        req.setAttribute("nextQuery", nextQuery);
        req.setAttribute("periodLabel", periodLabel);
        req.setAttribute("daysList", daysList);
        req.setAttribute("selectedRoomTypeId", roomTypeId);
        req.setAttribute("selectedStatus", statusFilter != null ? statusFilter : "");
        req.setAttribute("keyword", keyword);
        req.setAttribute("activeMenu", "calendar");
        req.setAttribute("pageCss", "calendar.css");

        req.getRequestDispatcher("/WEB-INF/views/staff/calendar.jsp").forward(req, resp);
    }

    private LocalDate parseLocalDateOrDefault(String raw, LocalDate fallback) {
        try {
            if (raw != null && !raw.trim().isEmpty()) {
                return LocalDate.parse(raw.trim());
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }

    private YearMonth parseYearMonthOrDefault(String raw, YearMonth fallback) {
        try {
            if (raw != null && !raw.trim().isEmpty()) {
                return YearMonth.parse(raw.trim(), DateTimeFormatter.ofPattern("yyyy-MM", Locale.ROOT));
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }
}
