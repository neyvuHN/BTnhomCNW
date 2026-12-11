package controller.admin;

import java.io.IOException;
import java.util.List;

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

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<SystemPolicy> policies = policyDAO.findAll();
            req.setAttribute("policies", policies);
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải danh sách chính sách: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/policies.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User admin = AuthUtils.getLoginUser(req);
        Integer adminId = admin != null ? admin.getUserId() : null;

        try {
            String key = req.getParameter("policyKey");
            String value = req.getParameter("policyValue");
            if (key == null || key.trim().isEmpty() || value == null || value.trim().isEmpty()) {
                throw new Exception("Giá trị chính sách không được để trống.");
            }
            policyDAO.updatePolicy(key.trim(), value.trim(), adminId);
            resp.sendRedirect(req.getContextPath() + "/admin/policies?msg=updated");
        } catch (Exception e) {
            req.setAttribute("error", "Lỗi cập nhật chính sách: " + e.getMessage());
            doGet(req, resp);
        }
    }
}
