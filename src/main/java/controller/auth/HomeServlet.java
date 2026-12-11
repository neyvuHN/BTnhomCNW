package controller.auth;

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
import java.util.Collections;
import java.util.List;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<RoomType> roomTypes = Collections.emptyList();
        List<Review> recentReviews = Collections.emptyList();
        ReviewDAO.ReviewStats reviewStats = null;
        int totalRooms = 0;
        try {
            roomTypes = roomTypeDAO.findAllActive();
            totalRooms = roomTypeDAO.countActiveRooms();
            recentReviews = reviewDAO.findRecentVisible(3);
            reviewStats = reviewDAO.getOverallStats();
        } catch (Exception ignored) {
            // Cho phep trang chu van hien thi ngay ca khi chua import hotel_db.sql
        }

        req.setAttribute("roomTypes", roomTypes);
        req.setAttribute("totalRooms", totalRooms);
        req.setAttribute("recentReviews", recentReviews);
        req.setAttribute("reviewStats", reviewStats);
        req.setAttribute("isFullBleedPage", Boolean.TRUE);
        req.setAttribute("pageCss", "home.css");
        req.setAttribute("activeMenu", "home");
        req.getRequestDispatcher("/WEB-INF/views/public/home.jsp").forward(req, resp);
    }
}
