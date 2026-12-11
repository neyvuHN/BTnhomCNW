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
import model.User;
import utils.AppConstants;
import utils.AuthUtils;

import java.io.IOException;

@WebServlet("/customer/dashboard")
public class CustomerDashboardServlet extends HttpServlet {
    private final BookingDAO bookingDAO = new BookingDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = AuthUtils.getLoginUser(req);
        if (loginUser != null) {
            try {
                bookingDAO.expirePendingHolds();
                Integer customerId = AuthUtils.getSessionCustomerId(req);
                if (customerId == null) {
                    Customer c = customerDAO.findByUserId(loginUser.getUserId());
                    if (c != null) {
                        customerId = c.getCustomerId();
                        req.getSession().setAttribute(AppConstants.SESSION_CUSTOMER_ID, customerId);
                    }
                }
                if (customerId != null) {
                    notificationDAO.ensureCheckInReminders(customerId, loginUser.getUserId());
                }
                int unreadNotifications = notificationDAO.countUnreadByUserId(loginUser.getUserId());
                req.setAttribute("unreadNotifications", unreadNotifications);
            } catch (Exception ignored) {
            }
        }
        req.setAttribute("activeMenu", "dashboard");
        req.getRequestDispatcher("/WEB-INF/views/customer/dashboard.jsp").forward(req, resp);
    }
}
