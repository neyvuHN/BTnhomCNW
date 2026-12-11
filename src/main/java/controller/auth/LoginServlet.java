package controller.auth;

import dao.CustomerDAO;
import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Customer;
import model.User;
import utils.AppConstants;
import utils.AuthUtils;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User current = AuthUtils.getLoginUser(req);
        if (current != null) {
            resp.sendRedirect(req.getContextPath() + AuthUtils.getDashboardPathByRole(current));
            return;
        }
        if ("1".equals(req.getParameter("locked"))) {
            req.setAttribute("ERROR", "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.");
        }
        if ("1".equals(req.getParameter("registered"))) {
            req.setAttribute("SUCCESS", "Đăng ký tài khoản thành công! Vui lòng đăng nhập để tiếp tục.");
        }
        req.setAttribute("pageCss", "auth.css");
        req.setAttribute("activeMenu", "login");
        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            User user = userDAO.checkLogin(username != null ? username.trim() : "", password != null ? password : "");
            if (user == null) {
                req.setAttribute("ERROR", "Sai tên đăng nhập hoặc mật khẩu!");
                req.setAttribute("username", username);
                req.setAttribute("pageCss", "auth.css");
                req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
                return;
            }
            if (!userDAO.isActive(user)) {
                req.setAttribute("ERROR", "Tài khoản đang bị khóa!");
                req.setAttribute("username", username);
                req.setAttribute("pageCss", "auth.css");
                req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
                return;
            }

            HttpSession session = req.getSession(true);
            session.setAttribute(AppConstants.SESSION_USER, user);

            if (AuthUtils.isCustomer(user)) {
                Customer customer = customerDAO.findByUserId(user.getUserId());
                if (customer != null) {
                    session.setAttribute(AppConstants.SESSION_CUSTOMER_ID, customer.getCustomerId());
                }
            }

            resp.sendRedirect(req.getContextPath() + AuthUtils.getDashboardPathByRole(user));
        } catch (Exception e) {
            throw new ServletException("Loi dang nhap: " + e.getMessage(), e);
        }
    }
}
