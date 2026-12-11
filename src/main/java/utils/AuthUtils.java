package utils;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;

import java.io.IOException;

/**
 * Tien ich kiem tra dang nhap va phan quyen Session.
 */
public class AuthUtils {

    public static User getLoginUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (User) session.getAttribute(AppConstants.SESSION_USER) : null;
    }

    public static Integer getSessionCustomerId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (Integer) session.getAttribute(AppConstants.SESSION_CUSTOMER_ID) : null;
    }

    public static User requireLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = getLoginUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }
        return user;
    }

    public static User requireCustomer(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        User user = requireLogin(request, response);
        if (user == null) return null;
        if (!isCustomer(user)) {
            denyForbidden(request, response, "Chỉ tài khoản Khách hàng (Customer) mới được phép truy cập chức năng này.");
            return null;
        }
        return user;
    }

    public static User requireStaffOrAdmin(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        User user = requireLogin(request, response);
        if (user == null) return null;
        if (!isStaffOrAdmin(user)) {
            denyForbidden(request, response, "Chỉ nhân viên Lễ tân hoặc Quản trị viên mới được phép truy cập chức năng này.");
            return null;
        }
        return user;
    }

    public static User requireAdmin(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        User user = requireLogin(request, response);
        if (user == null) return null;
        if (!isAdmin(user)) {
            denyForbidden(request, response, "Chỉ Quản trị viên (Admin) mới được phép truy cập chức năng này.");
            return null;
        }
        return user;
    }

    private static void denyForbidden(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.setAttribute("errorCode", 403);
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher("/WEB-INF/views/common/error.jsp").forward(request, response);
    }

    public static boolean isCustomer(User user) {
        return user != null && AppConstants.ROLE_CUSTOMER.equalsIgnoreCase(user.getRole());
    }

    public static boolean isStaff(User user) {
        return user != null && AppConstants.ROLE_STAFF.equalsIgnoreCase(user.getRole());
    }

    public static boolean isAdmin(User user) {
        return user != null && AppConstants.ROLE_ADMIN.equalsIgnoreCase(user.getRole());
    }

    /**
     * Admin co toan bo quyen cua Staff theo dac ta Muc 2.4.
     */
    public static boolean isStaffOrAdmin(User user) {
        return isStaff(user) || isAdmin(user);
    }

    public static String getDashboardPathByRole(User user) {
        if (user == null) {
            return "/home";
        }
        if (isAdmin(user)) {
            return "/admin/dashboard";
        }
        if (isStaff(user)) {
            return "/staff/dashboard";
        }
        if (isCustomer(user)) {
            return "/customer/dashboard";
        }
        return "/home";
    }
}
