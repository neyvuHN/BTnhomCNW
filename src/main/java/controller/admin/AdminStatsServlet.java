package controller.admin;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import dao.StatsDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.AuthUtils;

/**
 * Controller bao cao thong ke (/admin/stats).
 */
@WebServlet("/admin/stats")
public class AdminStatsServlet extends HttpServlet {

    private final StatsDAO statsDAO = new StatsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (AuthUtils.requireAdmin(req, resp) == null) return;
        try {
            int totalRooms = statsDAO.countScalar("SELECT COUNT(*) FROM rooms");
            int totalCustomers = statsDAO.countScalar("SELECT COUNT(*) FROM customers");
            int totalBookings = statsDAO.countScalar("SELECT COUNT(*) FROM bookings");
            int totalStays = statsDAO.countScalar("SELECT COUNT(*) FROM stays");
            double totalRevenue = statsDAO.sumRevenue();

            Map<String, Integer> roomByStatus = statsDAO.groupCount(
                    "SELECT status, COUNT(*) FROM rooms GROUP BY status");
            Map<String, Integer> customerByTier = statsDAO.groupCount(
                    "SELECT loyalty_tier, COUNT(*) FROM customers GROUP BY loyalty_tier");
            Map<String, Integer> topServices = statsDAO.groupCount(
                    "SELECT sv.service_name, COALESCE(SUM(ss.quantity), 0) AS qty "
                    + "FROM stay_services ss JOIN services sv ON ss.service_id = sv.service_id "
                    + "GROUP BY sv.service_id, sv.service_name ORDER BY qty DESC LIMIT 5");

            Map<String, List<String>> roomDetails = statsDAO.groupDetails(
                    "SELECT r.status, CONCAT('Phòng ', r.room_number, ' (', rt.type_name, ', Tầng ', r.floor, ')') "
                    + "FROM rooms r JOIN room_types rt ON r.room_type_id = rt.room_type_id ORDER BY r.room_number");
            Map<String, List<String>> customerDetails = statsDAO.groupDetails(
                    "SELECT loyalty_tier, CONCAT(full_name, ' - ', COALESCE(phone, ''), ' (', loyalty_points, ' đ)') "
                    + "FROM customers ORDER BY annual_spending DESC");
            Map<String, List<String>> serviceDetails = statsDAO.groupDetails(
                    "SELECT sv.service_name, CONCAT(s.stay_code, ' - SL: ', ss.quantity, ' (', FORMAT(ss.total_price, 0), ' ₫)') "
                    + "FROM stay_services ss JOIN services sv ON ss.service_id = sv.service_id "
                    + "JOIN stays s ON ss.stay_id = s.stay_id ORDER BY ss.used_at DESC");

            req.setAttribute("totalRooms", totalRooms);
            req.setAttribute("totalCustomers", totalCustomers);
            req.setAttribute("totalBookings", totalBookings);
            req.setAttribute("totalStays", totalStays);
            req.setAttribute("totalRevenue", totalRevenue);
            req.setAttribute("roomByStatus", roomByStatus);
            req.setAttribute("customerByTier", customerByTier);
            req.setAttribute("topServices", topServices);
            req.setAttribute("roomDetails", roomDetails);
            req.setAttribute("customerDetails", customerDetails);
            req.setAttribute("serviceDetails", serviceDetails);
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải dữ liệu thống kê: " + e.getMessage());
        }

        req.getRequestDispatcher("/WEB-INF/views/admin/stats.jsp").forward(req, resp);
    }
}
