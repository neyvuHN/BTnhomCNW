package controller.auth;

import dao.CustomerDAO;
import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Customer;
import model.User;
import utils.AppConstants;
import utils.AuthUtils;
import utils.ValidationUtils;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = AuthUtils.requireLogin(req, resp);
        if (loginUser == null) return;

        try {
            loadProfileData(req, loginUser.getUserId());
            req.setAttribute("activeMenu", "profile");
            req.getRequestDispatcher("/WEB-INF/views/auth/profile.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi tai ho so ca nhan: " + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User loginUser = AuthUtils.requireLogin(req, resp);
        if (loginUser == null) return;

        String action = ValidationUtils.trimToEmpty(req.getParameter("action"));

        try {
            if ("changePassword".equals(action)) {
                handleChangePassword(req, loginUser);
            } else {
                handleUpdateProfile(req, loginUser);
            }
            loadProfileData(req, loginUser.getUserId());
            req.setAttribute("activeMenu", "profile");
            req.getRequestDispatcher("/WEB-INF/views/auth/profile.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi cap nhat ho so: " + e.getMessage(), e);
        }
    }

    private void handleUpdateProfile(HttpServletRequest req, User loginUser) throws Exception {
        String fullName = ValidationUtils.trimToEmpty(req.getParameter("fullName"));
        String email = ValidationUtils.trimToEmpty(req.getParameter("email"));
        String phone = ValidationUtils.trimToEmpty(req.getParameter("phone"));

        boolean isCustomer = AuthUtils.isCustomer(loginUser);
        if (fullName.length() < 2) {
            req.setAttribute("ERROR", "Họ và tên phải có ít nhất 2 ký tự.");
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            req.setAttribute("ERROR", "Địa chỉ email không hợp lệ.");
            return;
        }
        if (isCustomer && !ValidationUtils.isValidPhone(phone)) {
            req.setAttribute("ERROR", "Số điện thoại khách hàng không hợp lệ (ví dụ: 0912345678).");
            return;
        }
        if (!isCustomer && !phone.isEmpty() && !ValidationUtils.isValidPhone(phone)) {
            req.setAttribute("ERROR", "Số điện thoại không hợp lệ.");
            return;
        }
        if (userDAO.existsByEmail(email, loginUser.getUserId())) {
            req.setAttribute("ERROR", "Email này đã được sử dụng bởi tài khoản khác.");
            return;
        }

        Date dob = null;
        String gender = null;
        String address = null;
        String idNumber = null;

        if (isCustomer) {
            String dobRaw = ValidationUtils.trimToEmpty(req.getParameter("dob"));
            if (!dobRaw.isEmpty()) {
                dob = ValidationUtils.parseDateOrNull(dobRaw);
                if (dob == null || dob.toLocalDate().isAfter(LocalDate.now())) {
                    req.setAttribute("ERROR", "Ngày sinh không hợp lệ.");
                    return;
                }
            }
            gender = ValidationUtils.trimToNull(req.getParameter("gender"));
            address = ValidationUtils.trimToNull(req.getParameter("address"));
            idNumber = ValidationUtils.trimToNull(req.getParameter("idNumber"));

            if (idNumber != null) {
                if (!ValidationUtils.isValidIdNumber(idNumber)) {
                    req.setAttribute("ERROR", "Số giấy tờ tùy thân (CCCD/CMND/Hộ chiếu) phải gồm 8–20 ký tự chữ hoặc số.");
                    return;
                }
                Customer existing = customerDAO.findByUserId(loginUser.getUserId());
                Integer excludeCustId = existing != null ? existing.getCustomerId() : null;
                if (customerDAO.existsByIdNumber(idNumber, excludeCustId)) {
                    req.setAttribute("ERROR", "Số giấy tờ tùy thân này đã tồn tại trên hồ sơ khác.");
                    return;
                }
            }
        }

        userDAO.updateProfile(loginUser.getUserId(), fullName, email, phone.isEmpty() ? null : phone);
        if (isCustomer) {
            customerDAO.updatePersonalDetailsByUser(loginUser.getUserId(), dob, gender, address, idNumber);
        }

        User refreshed = userDAO.findById(loginUser.getUserId());
        if (refreshed != null) {
            req.getSession().setAttribute(AppConstants.SESSION_USER, refreshed);
        }
        req.setAttribute("SUCCESS", "Đã cập nhật thông tin hồ sơ cá nhân thành công.");
    }

    private void handleChangePassword(HttpServletRequest req, User loginUser) throws Exception {
        String currentPass = req.getParameter("currentPassword") != null ? req.getParameter("currentPassword") : "";
        String newPass = req.getParameter("newPassword") != null ? req.getParameter("newPassword") : "";
        String confirmPass = req.getParameter("confirmPassword") != null ? req.getParameter("confirmPassword") : "";

        if (currentPass.isEmpty()) {
            req.setAttribute("PW_ERROR", "Vui lòng nhập mật khẩu hiện tại.");
            return;
        }
        if (newPass.length() < 6) {
            req.setAttribute("PW_ERROR", "Mật khẩu mới phải có ít nhất 6 ký tự.");
            return;
        }
        if (!newPass.equals(confirmPass)) {
            req.setAttribute("PW_ERROR", "Xác nhận mật khẩu mới không khớp.");
            return;
        }

        boolean changed = userDAO.changePassword(loginUser.getUserId(), currentPass, newPass);
        if (!changed) {
            req.setAttribute("PW_ERROR", "Mật khẩu hiện tại không chính xác.");
            return;
        }
        User refreshed = userDAO.findById(loginUser.getUserId());
        if (refreshed != null) {
            req.getSession().setAttribute(AppConstants.SESSION_USER, refreshed);
        }
        req.setAttribute("PW_SUCCESS", "Đổi mật khẩu thành công.");
    }

    private void loadProfileData(HttpServletRequest req, int userId) throws Exception {
        User user = userDAO.findById(userId);
        req.setAttribute("profileUser", user);
        if (user != null && AuthUtils.isCustomer(user)) {
            Customer customer = customerDAO.findByUserId(userId);
            req.setAttribute("profileCustomer", customer);
        }
    }
}
