package controller.admin;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dao.SystemPolicyDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.SystemPolicy;
import model.User;
import utils.AuthUtils;

/**
 * Controller cau hinh chinh sach dong (/admin/policies).
 */
@WebServlet("/admin/policies")
public class AdminPolicyServlet extends HttpServlet {

    private final SystemPolicyDAO policyDAO = new SystemPolicyDAO();

    private static final Set<String> RATE_KEYS = new HashSet<>(Arrays.asList(
            "deposit_rate",
            "loyalty_max_room_discount_rate",
            "tier_silver_discount_rate",
            "tier_gold_discount_rate",
            "tier_platinum_discount_rate"
    ));

    private static final Set<String> POSITIVE_INT_KEYS = new HashSet<>(Arrays.asList(
            "pending_hold_minutes",
            "deposit_payment_hours",
            "noshow_wait_hours",
            "loyalty_earn_vnd_per_point",
            "loyalty_redeem_points"
    ));

    private static final Set<String> NON_NEG_INT_KEYS = new HashSet<>(Arrays.asList(
            "cancel_full_refund_days",
            "cancel_half_refund_days"
    ));

    private static final Set<String> NON_NEG_DOUBLE_KEYS = new HashSet<>(Arrays.asList(
            "loyalty_redeem_vnd",
            "tier_silver_min_spending",
            "tier_gold_min_spending",
            "tier_platinum_min_spending"
    ));

    private static final Set<String> BOOLEAN_FLAG_KEYS = new HashSet<>(Arrays.asList(
            "notif_enable_booking",
            "notif_enable_deposit",
            "notif_enable_checkin",
            "notif_enable_cancellation",
            "notif_enable_loyalty"
    ));

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (AuthUtils.requireAdmin(req, resp) == null) return;
        try {
            List<SystemPolicy> policies = policyDAO.findAll();
            req.setAttribute("policies", policies);
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải danh sách chính sách: " + e.getMessage());
        }
        req.setAttribute("activeMenu", "policies");
        req.getRequestDispatcher("/WEB-INF/views/admin/policies.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User admin = AuthUtils.requireAdmin(req, resp);
        if (admin == null) return;
        Integer adminId = admin.getUserId();

        try {
            String key = req.getParameter("policyKey");
            String value = req.getParameter("policyValue");
            if (key == null || key.trim().isEmpty() || value == null || value.trim().isEmpty()) {
                throw new IllegalArgumentException("Khóa và giá trị chính sách không được để trống.");
            }
            String cleanKey = key.trim();
            String cleanValue = value.trim();

            validatePolicyValue(cleanKey, cleanValue);

            boolean updated = policyDAO.updatePolicy(cleanKey, cleanValue, adminId);
            if (!updated) {
                throw new IllegalArgumentException("Không tìm thấy khóa chính sách '" + cleanKey + "' trong hệ thống.");
            }
            resp.sendRedirect(req.getContextPath() + "/admin/policies?msg=updated");
        } catch (Exception e) {
            req.setAttribute("error", "Lỗi cập nhật chính sách: " + e.getMessage());
            doGet(req, resp);
        }
    }

    private void validatePolicyValue(String key, String value) {
        if (RATE_KEYS.contains(key)) {
            double rate;
            try {
                rate = Double.parseDouble(value);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Tỷ lệ '" + key + "' phải là số thập phân (ví dụ: 0.20 cho 20%).");
            }
            if (rate < 0.0 || rate > 1.0) {
                throw new IllegalArgumentException("Tỷ lệ '" + key + "' phải nằm trong khoảng từ 0 đến 1.");
            }
            return;
        }

        if (POSITIVE_INT_KEYS.contains(key)) {
            int num;
            try {
                num = Integer.parseInt(value);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Giá trị '" + key + "' phải là số nguyên.");
            }
            if (num <= 0) {
                throw new IllegalArgumentException("Giá trị '" + key + "' phải lớn hơn 0.");
            }
            return;
        }

        if (NON_NEG_INT_KEYS.contains(key)) {
            int num;
            try {
                num = Integer.parseInt(value);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Giá trị '" + key + "' phải là số nguyên.");
            }
            if (num < 0) {
                throw new IllegalArgumentException("Giá trị '" + key + "' không được âm.");
            }
            return;
        }

        if (NON_NEG_DOUBLE_KEYS.contains(key)) {
            double num;
            try {
                num = Double.parseDouble(value);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Giá trị '" + key + "' phải là số hợp lệ.");
            }
            if (num < 0.0) {
                throw new IllegalArgumentException("Giá trị '" + key + "' không được âm.");
            }
            return;
        }

        if (BOOLEAN_FLAG_KEYS.contains(key)) {
            if (!"0".equals(value) && !"1".equals(value)) {
                throw new IllegalArgumentException("Cờ cấu hình '" + key + "' chỉ nhận giá trị '1' (Bật) hoặc '0' (Tắt).");
            }
            return;
        }

        if (value.length() > 100) {
            throw new IllegalArgumentException("Giá trị chính sách không vượt quá 100 ký tự.");
        }
    }
}
