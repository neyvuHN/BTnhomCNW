package controller.customer;

import dao.CustomerDAO;
import dao.ReviewDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Customer;
import model.Review;
import model.Stay;
import model.User;
import utils.AppConstants;
import utils.AuthUtils;
import utils.ValidationUtils;

import java.io.IOException;
import java.util.List;

/**
 * Controller danh gia & xem phan hoi sau luu tru danh cho Customer (Muc 3.13 - B9).
 */
@WebServlet("/customer/reviews")
public class CustomerReviewsServlet extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = AuthUtils.requireLogin(req, resp);
        if (loginUser == null) {
            return;
        }
        if (!AuthUtils.isCustomer(loginUser)) {
            denyAccess(req, resp, "Chỉ tài khoản Customer mới được truy cập trang đánh giá lưu trú.");
            return;
        }

        try {
            Integer customerId = resolveCustomerId(req, loginUser);
            if (customerId == null) {
                req.setAttribute("ERROR", "Không tìm thấy hồ sơ khách hàng liên kết với tài khoản này.");
                req.setAttribute("activeMenu", "reviews");
                req.getRequestDispatcher("/WEB-INF/views/customer/reviews.jsp").forward(req, resp);
                return;
            }

            if ("1".equals(req.getParameter("created"))) {
                req.setAttribute("SUCCESS", "Cảm ơn bạn! Đánh giá của bạn đã được ghi nhận và hiển thị.");
            }

            loadPageData(req, customerId);
            req.getRequestDispatcher("/WEB-INF/views/customer/reviews.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi tai trang danh gia: " + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User loginUser = AuthUtils.requireLogin(req, resp);
        if (loginUser == null) {
            return;
        }
        if (!AuthUtils.isCustomer(loginUser)) {
            denyAccess(req, resp, "Chỉ tài khoản Customer mới được gửi đánh giá lưu trú.");
            return;
        }

        try {
            Integer customerId = resolveCustomerId(req, loginUser);
            if (customerId == null) {
                denyAccess(req, resp, "Không tìm thấy hồ sơ khách hàng hợp lệ.");
                return;
            }

            String action = ValidationUtils.trimToEmpty(req.getParameter("action"));
            if (!"create".equals(action)) {
                resp.sendRedirect(req.getContextPath() + "/customer/reviews");
                return;
            }

            Integer stayId = ValidationUtils.parseIntOrNull(req.getParameter("stayId"));
            Integer rating = ValidationUtils.parseIntOrNull(req.getParameter("rating"));
            String comment = ValidationUtils.trimToEmpty(req.getParameter("comment"));

            if (stayId == null) {
                req.setAttribute("ERROR", "Vui lòng chọn lượt lưu trú đã hoàn tất để đánh giá.");
                loadPageData(req, customerId);
                req.getRequestDispatcher("/WEB-INF/views/customer/reviews.jsp").forward(req, resp);
                return;
            }
            if (rating == null || rating < 1 || rating > 5) {
                req.setAttribute("ERROR", "Vui lòng chọn số sao đánh giá từ 1 đến 5.");
                req.setAttribute("preselectedStayId", stayId);
                loadPageData(req, customerId);
                req.getRequestDispatcher("/WEB-INF/views/customer/reviews.jsp").forward(req, resp);
                return;
            }

            reviewDAO.createReview(stayId, customerId, rating, comment);
            resp.sendRedirect(req.getContextPath() + "/customer/reviews?created=1");
        } catch (SecurityException se) {
            denyAccess(req, resp, se.getMessage());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            try {
                Integer customerId = resolveCustomerId(req, loginUser);
                req.setAttribute("ERROR", ex.getMessage());
                req.setAttribute("preselectedStayId", ValidationUtils.parseIntOrNull(req.getParameter("stayId")));
                if (customerId != null) {
                    loadPageData(req, customerId);
                }
                req.getRequestDispatcher("/WEB-INF/views/customer/reviews.jsp").forward(req, resp);
            } catch (Exception e2) {
                throw new ServletException(e2);
            }
        } catch (Exception e) {
            throw new ServletException("Loi gui danh gia: " + e.getMessage(), e);
        }
    }

    private void loadPageData(HttpServletRequest req, int customerId) throws Exception {
        List<Stay> eligibleStays = reviewDAO.findEligibleStaysForCustomer(customerId);
        List<Review> myReviews = reviewDAO.findByCustomerId(customerId);

        Integer preStayId = (Integer) req.getAttribute("preselectedStayId");
        if (preStayId == null) {
            preStayId = ValidationUtils.parseIntOrNull(req.getParameter("stayId"));
        }

        req.setAttribute("eligibleStays", eligibleStays);
        req.setAttribute("myReviews", myReviews);
        req.setAttribute("preselectedStayId", preStayId);
        req.setAttribute("activeMenu", "reviews");
    }

    private Integer resolveCustomerId(HttpServletRequest req, User loginUser) throws Exception {
        Integer customerId = AuthUtils.getSessionCustomerId(req);
        if (customerId == null) {
            Customer c = customerDAO.findByUserId(loginUser.getUserId());
            if (c != null) {
                customerId = c.getCustomerId();
                req.getSession().setAttribute(AppConstants.SESSION_CUSTOMER_ID, customerId);
            }
        }
        return customerId;
    }

    private void denyAccess(HttpServletRequest req, HttpServletResponse resp, String msg)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
        req.setAttribute("errorCode", 403);
        req.setAttribute("errorMessage", msg);
        req.getRequestDispatcher("/WEB-INF/views/common/error.jsp").forward(req, resp);
    }
}
