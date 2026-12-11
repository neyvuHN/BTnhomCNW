package controller.staff;

import dao.ReviewDAO;
import dao.RoomTypeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Review;
import model.RoomType;
import model.User;
import utils.AppConstants;
import utils.AuthUtils;
import utils.ValidationUtils;

import java.io.IOException;
import java.sql.Date;
import java.util.List;

/**
 * Controller quan ly danh gia & phan hoi danh cho Staff/Admin (Muc 3.13, 3.14 - B9).
 * - Staff & Admin: xem, tim kiem, phan hoi danh gia.
 * - Chi Admin: kiem duyet an/hien danh gia (Visible / Hidden).
 */
@WebServlet("/staff/reviews")
public class StaffReviewsServlet extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = AuthUtils.requireLogin(req, resp);
        if (loginUser == null) {
            return;
        }
        if (!AuthUtils.isStaffOrAdmin(loginUser)) {
            denyAccess(req, resp, "Chỉ Staff hoặc Admin mới được truy cập trang quản lý đánh giá.");
            return;
        }

        String keyword = ValidationUtils.trimToEmpty(req.getParameter("keyword"));
        Integer rating = ValidationUtils.parseIntOrNull(req.getParameter("rating"));
        String status = ValidationUtils.trimToNull(req.getParameter("status"));
        String replyFilter = ValidationUtils.trimToNull(req.getParameter("replyFilter"));
        Integer roomTypeId = ValidationUtils.parseIntOrNull(req.getParameter("roomTypeId"));
        Date dateFrom = ValidationUtils.parseDateOrNull(req.getParameter("dateFrom"));
        Date dateTo = ValidationUtils.parseDateOrNull(req.getParameter("dateTo"));

        String msg = ValidationUtils.trimToEmpty(req.getParameter("msg"));
        if ("replied".equals(msg)) {
            req.setAttribute("SUCCESS", "Đã gửi phản hồi đánh giá và thông báo tới khách hàng.");
        } else if ("hidden".equals(msg)) {
            req.setAttribute("SUCCESS", "Đã ẩn đánh giá khỏi trang công khai.");
        } else if ("visible".equals(msg)) {
            req.setAttribute("SUCCESS", "Đã hiển thị lại đánh giá trên trang công khai.");
        }

        try {
            List<Review> reviews = reviewDAO.searchReviews(keyword, rating, status, replyFilter, roomTypeId, dateFrom, dateTo);
            List<RoomType> roomTypes = roomTypeDAO.search(null, null);
            ReviewDAO.ReviewStats stats = reviewDAO.getOverallStats();

            req.setAttribute("reviews", reviews);
            req.setAttribute("roomTypes", roomTypes);
            req.setAttribute("stats", stats);
        } catch (Exception e) {
            req.setAttribute("ERROR", "Không thể tải danh sách đánh giá: " + e.getMessage());
        }

        req.setAttribute("isAdmin", AuthUtils.isAdmin(loginUser));
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedRating", rating);
        req.setAttribute("selectedStatus", status != null ? status : "");
        req.setAttribute("selectedReplyFilter", replyFilter != null ? replyFilter : "");
        req.setAttribute("selectedRoomTypeId", roomTypeId);
        req.setAttribute("dateFrom", dateFrom != null ? dateFrom.toString() : "");
        req.setAttribute("dateTo", dateTo != null ? dateTo.toString() : "");
        req.setAttribute("activeMenu", "reviews");

        req.getRequestDispatcher("/WEB-INF/views/staff/reviews.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User loginUser = AuthUtils.requireLogin(req, resp);
        if (loginUser == null) {
            return;
        }
        if (!AuthUtils.isStaffOrAdmin(loginUser)) {
            denyAccess(req, resp, "Chỉ Staff hoặc Admin mới được thao tác trên đánh giá.");
            return;
        }

        String action = ValidationUtils.trimToEmpty(req.getParameter("action"));
        Integer reviewId = ValidationUtils.parseIntOrNull(req.getParameter("reviewId"));

        try {
            if ("reply".equals(action)) {
                if (reviewId == null) {
                    resp.sendRedirect(req.getContextPath() + "/staff/reviews");
                    return;
                }
                String replyText = ValidationUtils.trimToEmpty(req.getParameter("staffReply"));
                reviewDAO.replyToReview(reviewId, loginUser.getUserId(), replyText);
                resp.sendRedirect(req.getContextPath() + "/staff/reviews?msg=replied");
                return;
            }

            if ("moderate".equals(action)) {
                // Chi Admin co quyen kiem duyet an/hien danh gia (Muc 2.3, 2.4, 3.13)
                if (!AuthUtils.isAdmin(loginUser)) {
                    denyAccess(req, resp, "Chỉ Admin mới có quyền kiểm duyệt ẩn/hiện đánh giá.");
                    return;
                }
                if (reviewId == null) {
                    resp.sendRedirect(req.getContextPath() + "/staff/reviews");
                    return;
                }
                String newStatus = ValidationUtils.trimToEmpty(req.getParameter("newStatus"));
                reviewDAO.updateStatus(reviewId, newStatus);
                String msgCode = AppConstants.REVIEW_HIDDEN.equals(newStatus) ? "hidden" : "visible";
                resp.sendRedirect(req.getContextPath() + "/staff/reviews?msg=" + msgCode);
                return;
            }

            resp.sendRedirect(req.getContextPath() + "/staff/reviews");
        } catch (IllegalArgumentException ex) {
            req.setAttribute("ERROR", ex.getMessage());
            doGet(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi xu ly danh gia: " + e.getMessage(), e);
        }
    }

    private void denyAccess(HttpServletRequest req, HttpServletResponse resp, String msg)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
        req.setAttribute("errorCode", 403);
        req.setAttribute("errorMessage", msg);
        req.getRequestDispatcher("/WEB-INF/views/common/error.jsp").forward(req, resp);
    }
}
