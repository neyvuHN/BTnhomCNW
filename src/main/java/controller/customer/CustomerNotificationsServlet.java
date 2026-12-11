package controller.customer;

import dao.BookingDAO;
import dao.CustomerDAO;
import dao.NotificationDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Customer;
import model.Notification;
import model.User;
import utils.AppConstants;
import utils.AuthUtils;
import utils.ValidationUtils;

import java.io.IOException;
import java.util.List;

/**
 * Controller thong bao noi bo danh cho Customer (/customer/notifications) - Muc 3.10 & A4.
 */
@WebServlet("/customer/notifications")
public class CustomerNotificationsServlet extends HttpServlet {
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = AuthUtils.requireCustomer(req, resp);
        if (loginUser == null) return;

        try {
            bookingDAO.expirePendingHolds();

            Integer customerId = resolveCustomerId(req, loginUser);
            if (customerId != null) {
                notificationDAO.ensureCheckInReminders(customerId, loginUser.getUserId());
            }

            String type = ValidationUtils.trimToEmpty(req.getParameter("type"));
            String readFilter = ValidationUtils.trimToEmpty(req.getParameter("status"));

            List<Notification> notifications = notificationDAO.findByUserId(loginUser.getUserId(), type, readFilter);
            int unreadCount = notificationDAO.countUnreadByUserId(loginUser.getUserId());
            int totalCount = notificationDAO.countTotalByUserId(loginUser.getUserId());

            if ("1".equals(req.getParameter("marked"))) {
                req.setAttribute("SUCCESS", "Đã đánh dấu thông báo là đã đọc.");
            } else if ("1".equals(req.getParameter("markedAll"))) {
                req.setAttribute("SUCCESS", "Đã đánh dấu tất cả thông báo là đã đọc.");
            }

            req.setAttribute("notifications", notifications);
            req.setAttribute("unreadCount", unreadCount);
            req.setAttribute("totalCount", totalCount);
            req.setAttribute("selectedType", type);
            req.setAttribute("selectedStatus", readFilter);
            req.setAttribute("activeMenu", "notifications");
            req.getRequestDispatcher("/WEB-INF/views/customer/notifications.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi tai thong bao khach hang: " + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User loginUser = AuthUtils.requireCustomer(req, resp);
        if (loginUser == null) return;

        String action = ValidationUtils.trimToEmpty(req.getParameter("action"));
        try {
            if ("markRead".equals(action)) {
                Integer notificationId = ValidationUtils.parseIntOrNull(req.getParameter("notificationId"));
                if (notificationId == null) {
                    resp.sendRedirect(req.getContextPath() + "/customer/notifications");
                    return;
                }
                boolean updated = notificationDAO.markAsRead(notificationId, loginUser.getUserId());
                if (!updated) {
                    resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    req.setAttribute("errorCode", 403);
                    req.setAttribute("errorMessage", "Bạn không có quyền thao tác thông báo này hoặc thông báo không tồn tại.");
                    req.getRequestDispatcher("/WEB-INF/views/common/error.jsp").forward(req, resp);
                    return;
                }
                resp.sendRedirect(req.getContextPath() + "/customer/notifications?marked=1");
                return;
            }
            if ("markAllRead".equals(action)) {
                notificationDAO.markAllAsRead(loginUser.getUserId());
                resp.sendRedirect(req.getContextPath() + "/customer/notifications?markedAll=1");
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/customer/notifications");
        } catch (Exception e) {
            throw new ServletException("Loi cap nhat thong bao: " + e.getMessage(), e);
        }
    }

    private Integer resolveCustomerId(HttpServletRequest req, User loginUser) throws Exception {
        Integer customerId = AuthUtils.getSessionCustomerId(req);
        if (customerId != null) return customerId;
        Customer c = customerDAO.findByUserId(loginUser.getUserId());
        if (c != null) {
            req.getSession().setAttribute(AppConstants.SESSION_CUSTOMER_ID, c.getCustomerId());
            return c.getCustomerId();
        }
        return null;
    }
}
