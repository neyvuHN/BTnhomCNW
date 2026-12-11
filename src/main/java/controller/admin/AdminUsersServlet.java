package controller.admin;

import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import utils.AppConstants;
import utils.AuthUtils;
import utils.ValidationUtils;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    private static final Set<String> VALID_ROLES = new HashSet<>(Arrays.asList(
            AppConstants.ROLE_CUSTOMER, AppConstants.ROLE_STAFF, AppConstants.ROLE_ADMIN
    ));
    private static final Set<String> VALID_STATUSES = new HashSet<>(Arrays.asList(
            AppConstants.USER_ACTIVE, AppConstants.USER_LOCKED
    ));

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (AuthUtils.requireAdmin(req, resp) == null) return;
        try {
            loadListAndForward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi tai danh sach tai khoan: " + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User currentAdmin = AuthUtils.requireAdmin(req, resp);
        if (currentAdmin == null) return;
        String action = ValidationUtils.trimToEmpty(req.getParameter("action"));

        try {
            switch (action) {
                case "create":
                    handleCreate(req);
                    break;
                case "update":
                    handleUpdate(req, currentAdmin);
                    break;
                case "toggleStatus":
                    handleToggleStatus(req, currentAdmin);
                    break;
                case "resetPassword":
                    handleResetPassword(req);
                    break;
                case "delete":
                    handleDelete(req, currentAdmin);
                    break;
                default:
                    req.setAttribute("ERROR", "Thao tác không hợp lệ.");
            }
            loadListAndForward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi xu ly tai khoan: " + e.getMessage(), e);
        }
    }

    private void handleCreate(HttpServletRequest req) throws Exception {
        String username = ValidationUtils.trimToEmpty(req.getParameter("username"));
        String password = req.getParameter("password") != null ? req.getParameter("password") : "";
        String fullName = ValidationUtils.trimToEmpty(req.getParameter("fullName"));
        String email = ValidationUtils.trimToEmpty(req.getParameter("email"));
        String phone = ValidationUtils.trimToEmpty(req.getParameter("phone"));
        String role = ValidationUtils.trimToEmpty(req.getParameter("role"));
        String status = ValidationUtils.trimToEmpty(req.getParameter("status"));

        if (!ValidationUtils.isValidUsername(username)) {
            req.setAttribute("ERROR", "Tên đăng nhập phải từ 4–50 ký tự hợp lệ.");
            return;
        }
        if (password.length() < 6) {
            req.setAttribute("ERROR", "Mật khẩu phải có ít nhất 6 ký tự.");
            return;
        }
        if (fullName.length() < 2) {
            req.setAttribute("ERROR", "Vui lòng nhập họ và tên.");
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            req.setAttribute("ERROR", "Email không hợp lệ.");
            return;
        }
        if (!phone.isEmpty() && !ValidationUtils.isValidPhone(phone)) {
            req.setAttribute("ERROR", "Số điện thoại không hợp lệ.");
            return;
        }
        if (AppConstants.ROLE_CUSTOMER.equals(role) && phone.isEmpty()) {
            req.setAttribute("ERROR", "Tài khoản Customer cần có số điện thoại để tạo hồ sơ khách hàng.");
            return;
        }
        if (!VALID_ROLES.contains(role)) {
            req.setAttribute("ERROR", "Vai trò không hợp lệ.");
            return;
        }
        if (!VALID_STATUSES.contains(status)) {
            status = AppConstants.USER_ACTIVE;
        }
        if (userDAO.existsByUsername(username, null)) {
            req.setAttribute("ERROR", "Tên đăng nhập '" + username + "' đã tồn tại.");
            return;
        }
        if (userDAO.existsByEmail(email, null)) {
            req.setAttribute("ERROR", "Email '" + email + "' đã tồn tại.");
            return;
        }

        User u = new User();
        u.setUsername(username);
        u.setPassword(password);
        u.setFullName(fullName);
        u.setEmail(email);
        u.setPhone(phone.isEmpty() ? null : phone);
        u.setRole(role);
        u.setStatus(status);

        userDAO.insertUserByAdmin(u);
        req.setAttribute("SUCCESS", "Đã tạo tài khoản '" + username + "' với vai trò " + role + ".");
    }

    private void handleUpdate(HttpServletRequest req, User currentAdmin) throws Exception {
        Integer userId = ValidationUtils.parseIntOrNull(req.getParameter("userId"));
        if (userId == null) {
            req.setAttribute("ERROR", "Thiếu mã tài khoản cần cập nhật.");
            return;
        }
        User target = userDAO.findById(userId);
        if (target == null) {
            req.setAttribute("ERROR", "Không tìm thấy tài khoản.");
            return;
        }

        String fullName = ValidationUtils.trimToEmpty(req.getParameter("fullName"));
        String email = ValidationUtils.trimToEmpty(req.getParameter("email"));
        String phone = ValidationUtils.trimToEmpty(req.getParameter("phone"));
        String role = ValidationUtils.trimToEmpty(req.getParameter("role"));
        String status = ValidationUtils.trimToEmpty(req.getParameter("status"));

        if (fullName.length() < 2 || !ValidationUtils.isValidEmail(email)) {
            req.setAttribute("ERROR", "Họ tên hoặc email không hợp lệ.");
            return;
        }
        if (!phone.isEmpty() && !ValidationUtils.isValidPhone(phone)) {
            req.setAttribute("ERROR", "Số điện thoại không hợp lệ.");
            return;
        }
        if (AppConstants.ROLE_CUSTOMER.equals(role) && phone.isEmpty()) {
            req.setAttribute("ERROR", "Tài khoản Customer cần có số điện thoại để đồng bộ hồ sơ khách hàng.");
            return;
        }
        if (!VALID_ROLES.contains(role) || !VALID_STATUSES.contains(status)) {
            req.setAttribute("ERROR", "Vai trò hoặc trạng thái không hợp lệ.");
            return;
        }
        if (currentAdmin != null && currentAdmin.getUserId() == userId) {
            if (!AppConstants.ROLE_ADMIN.equals(role) || !AppConstants.USER_ACTIVE.equals(status)) {
                req.setAttribute("ERROR", "Không thể tự hạ quyền hoặc tự khóa tài khoản Admin đang đăng nhập.");
                return;
            }
        }
        if (!role.equalsIgnoreCase(target.getRole()) && userDAO.isReferenced(userId)) {
            req.setAttribute("ERROR", "Tài khoản '" + target.getUsername() + "' đã phát sinh dữ liệu giao dịch. Không thể thay đổi vai trò để đảm bảo tính nhất quán dữ liệu.");
            return;
        }
        if (userDAO.existsByEmail(email, userId)) {
            req.setAttribute("ERROR", "Email '" + email + "' đã được sử dụng bởi tài khoản khác.");
            return;
        }

        target.setFullName(fullName);
        target.setEmail(email);
        target.setPhone(phone.isEmpty() ? null : phone);
        target.setRole(role);
        target.setStatus(status);
        userDAO.updateUserByAdmin(target);
        req.setAttribute("SUCCESS", "Đã cập nhật tài khoản '" + target.getUsername() + "'.");
    }

    private void handleToggleStatus(HttpServletRequest req, User currentAdmin) throws Exception {
        Integer userId = ValidationUtils.parseIntOrNull(req.getParameter("userId"));
        if (userId == null) {
            req.setAttribute("ERROR", "Thiếu mã tài khoản.");
            return;
        }
        if (currentAdmin != null && currentAdmin.getUserId() == userId) {
            req.setAttribute("ERROR", "Không thể tự khóa tài khoản đang đăng nhập.");
            return;
        }
        User target = userDAO.findById(userId);
        if (target == null) {
            req.setAttribute("ERROR", "Không tìm thấy tài khoản.");
            return;
        }
        String newStatus = AppConstants.USER_ACTIVE.equalsIgnoreCase(target.getStatus())
                ? AppConstants.USER_LOCKED
                : AppConstants.USER_ACTIVE;
        userDAO.updateStatus(userId, newStatus);
        req.setAttribute("SUCCESS", "Đã chuyển trạng thái tài khoản '" + target.getUsername() + "' sang " + newStatus + ".");
    }

    private void handleResetPassword(HttpServletRequest req) throws Exception {
        Integer userId = ValidationUtils.parseIntOrNull(req.getParameter("userId"));
        String newPassword = req.getParameter("newPassword") != null ? req.getParameter("newPassword") : "";
        if (userId == null) {
            req.setAttribute("ERROR", "Thiếu mã tài khoản.");
            return;
        }
        if (newPassword.length() < 6) {
            req.setAttribute("ERROR", "Mật khẩu mới phải có ít nhất 6 ký tự.");
            return;
        }
        User target = userDAO.findById(userId);
        if (target == null) {
            req.setAttribute("ERROR", "Không tìm thấy tài khoản.");
            return;
        }
        userDAO.resetPassword(userId, newPassword);
        req.setAttribute("SUCCESS", "Đã đặt lại mật khẩu cho tài khoản '" + target.getUsername() + "'.");
    }

    private void handleDelete(HttpServletRequest req, User currentAdmin) throws Exception {
        Integer userId = ValidationUtils.parseIntOrNull(req.getParameter("userId"));
        if (userId == null) {
            req.setAttribute("ERROR", "Thiếu mã tài khoản.");
            return;
        }
        if (currentAdmin != null && currentAdmin.getUserId() == userId) {
            req.setAttribute("ERROR", "Không thể xóa tài khoản đang đăng nhập.");
            return;
        }
        User target = userDAO.findById(userId);
        if (target == null) {
            req.setAttribute("ERROR", "Không tìm thấy tài khoản.");
            return;
        }
        boolean deleted = userDAO.deleteIfUnused(userId);
        if (!deleted) {
            req.setAttribute("ERROR", "Tài khoản '" + target.getUsername() + "' đã phát sinh dữ liệu giao dịch. Vui lòng dùng chức năng Khóa (Locked) thay vì xóa.");
            return;
        }
        req.setAttribute("SUCCESS", "Đã xóa tài khoản '" + target.getUsername() + "'.");
    }

    private void loadListAndForward(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String keyword = ValidationUtils.trimToEmpty(req.getParameter("keyword"));
        String role = ValidationUtils.trimToEmpty(req.getParameter("role"));
        String status = ValidationUtils.trimToEmpty(req.getParameter("status"));

        List<User> users = userDAO.search(keyword, role, status);

        req.setAttribute("users", users);
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedRole", role);
        req.setAttribute("selectedStatus", status);
        req.setAttribute("activeMenu", "users");
        req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
    }
}
