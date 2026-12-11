package controller.auth;

import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import utils.AuthUtils;
import utils.ValidationUtils;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User current = AuthUtils.getLoginUser(req);
        if (current != null) {
            resp.sendRedirect(req.getContextPath() + AuthUtils.getDashboardPathByRole(current));
            return;
        }
        req.setAttribute("pageCss", "auth.css");
        req.setAttribute("activeMenu", "register");
        req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String username = ValidationUtils.trimToEmpty(req.getParameter("username"));
        String password = req.getParameter("password") != null ? req.getParameter("password") : "";
        String confirmPassword = req.getParameter("confirmPassword") != null ? req.getParameter("confirmPassword") : "";
        String fullName = ValidationUtils.trimToEmpty(req.getParameter("fullName"));
        String email = ValidationUtils.trimToEmpty(req.getParameter("email"));
        String phone = ValidationUtils.trimToEmpty(req.getParameter("phone"));

        String error = null;
        if (!ValidationUtils.isValidUsername(username)) {
            error = "Tên đăng nhập phải từ 4 đến 50 ký tự (chỉ gồm chữ, số, dấu chấm, gạch dưới hoặc gạch nối).";
        } else if (fullName.length() < 2) {
            error = "Vui lòng nhập họ và tên hợp lệ.";
        } else if (!ValidationUtils.isValidEmail(email)) {
            error = "Địa chỉ email không hợp lệ.";
        } else if (!ValidationUtils.isValidPhone(phone)) {
            error = "Số điện thoại không hợp lệ (ví dụ: 0912345678).";
        } else if (password.length() < 6) {
            error = "Mật khẩu phải có ít nhất 6 ký tự.";
        } else if (!password.equals(confirmPassword)) {
            error = "Xác nhận mật khẩu không khớp.";
        }

        try {
            if (error == null && userDAO.existsByUsername(username, null)) {
                error = "Tên đăng nhập đã tồn tại. Vui lòng chọn tên khác.";
            }
            if (error == null && userDAO.existsByEmail(email, null)) {
                error = "Email này đã được sử dụng cho một tài khoản khác.";
            }

            if (error != null) {
                req.setAttribute("ERROR", error);
                req.setAttribute("username", username);
                req.setAttribute("fullName", fullName);
                req.setAttribute("email", email);
                req.setAttribute("phone", phone);
                req.setAttribute("pageCss", "auth.css");
                req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
                return;
            }

            User newUser = new User();
            newUser.setUsername(username);
            newUser.setPassword(password);
            newUser.setFullName(fullName);
            newUser.setEmail(email);
            newUser.setPhone(phone);

            userDAO.registerCustomer(newUser);
            resp.sendRedirect(req.getContextPath() + "/login?registered=1");
        } catch (Exception e) {
            throw new ServletException("Loi dang ky tai khoan: " + e.getMessage(), e);
        }
    }
}
