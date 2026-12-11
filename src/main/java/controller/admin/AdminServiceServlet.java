package controller.admin;

import java.io.IOException;
import java.util.List;

import dao.ServiceDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Service;
import utils.AuthUtils;

/**
 * Controller CRUD & tim kiem danh muc dich vu phat sinh (/admin/services).
 */
@WebServlet("/admin/services")
public class AdminServiceServlet extends HttpServlet {

    private final ServiceDAO serviceDAO = new ServiceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (AuthUtils.requireAdmin(req, resp) == null) return;
        String keyword = req.getParameter("keyword");
        String statusParam = req.getParameter("status");
        Boolean activeOnly = null;
        if ("active".equalsIgnoreCase(statusParam)) {
            activeOnly = Boolean.TRUE;
        } else if ("inactive".equalsIgnoreCase(statusParam)) {
            activeOnly = Boolean.FALSE;
        }

        try {
            List<Service> services = serviceDAO.search(keyword, activeOnly);
            req.setAttribute("services", services);
            req.setAttribute("keyword", keyword != null ? keyword : "");
            req.setAttribute("status", statusParam != null ? statusParam : "all");

            String editIdParam = req.getParameter("editId");
            if (editIdParam != null && !editIdParam.isEmpty()) {
                int editId = Integer.parseInt(editIdParam);
                req.setAttribute("editService", serviceDAO.findById(editId));
            }
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải danh sách dịch vụ: " + e.getMessage());
        }

        req.setAttribute("activeMenu", "services");
        req.getRequestDispatcher("/WEB-INF/views/admin/services.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (AuthUtils.requireAdmin(req, resp) == null) return;
        String action = req.getParameter("action");

        try {
            if ("toggle".equals(action)) {
                int serviceId = Integer.parseInt(req.getParameter("serviceId"));
                boolean active = Boolean.parseBoolean(req.getParameter("active"));
                serviceDAO.toggleActive(serviceId, active);
                resp.sendRedirect(req.getContextPath() + "/admin/services?msg=updated");
                return;
            }
            if ("delete".equals(action)) {
                int serviceId = Integer.parseInt(req.getParameter("serviceId"));
                boolean deleted = serviceDAO.deleteIfUnused(serviceId);
                if (!deleted) {
                    req.setAttribute("error", "Dịch vụ này đã phát sinh sử dụng trong lưu trú. Vui lòng chọn 'Khóa' thay vì xóa.");
                    doGet(req, resp);
                    return;
                }
                resp.sendRedirect(req.getContextPath() + "/admin/services?msg=deleted");
                return;
            }

            String code = trim(req.getParameter("serviceCode")).toUpperCase();
            String name = trim(req.getParameter("serviceName"));
            String description = trim(req.getParameter("description"));
            String priceStr = trim(req.getParameter("unitPrice"));
            boolean active = "on".equals(req.getParameter("isActive"))
                    || "true".equalsIgnoreCase(req.getParameter("isActive"));

            if (code.isEmpty() || name.isEmpty() || priceStr.isEmpty()) {
                req.setAttribute("error", "Vui lòng nhập đầy đủ mã dịch vụ, tên dịch vụ và đơn giá.");
                doGet(req, resp);
                return;
            }

            double unitPrice = Double.parseDouble(priceStr);
            if (unitPrice < 0) {
                req.setAttribute("error", "Đơn giá dịch vụ không được âm.");
                doGet(req, resp);
                return;
            }

            Service s = new Service();
            s.setServiceCode(code);
            s.setServiceName(name);
            s.setDescription(description);
            s.setUnitPrice(unitPrice);
            s.setActive(active);

            if ("update".equals(action)) {
                int serviceId = Integer.parseInt(req.getParameter("serviceId"));
                s.setServiceId(serviceId);
                if (serviceDAO.existsByCode(code, serviceId)) {
                    req.setAttribute("error", "Mã dịch vụ đã tồn tại.");
                    doGet(req, resp);
                    return;
                }
                serviceDAO.update(s);
                resp.sendRedirect(req.getContextPath() + "/admin/services?msg=updated");
            } else {
                if (serviceDAO.existsByCode(code, null)) {
                    req.setAttribute("error", "Mã dịch vụ đã tồn tại.");
                    doGet(req, resp);
                    return;
                }
                serviceDAO.create(s);
                resp.sendRedirect(req.getContextPath() + "/admin/services?msg=created");
            }
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Đơn giá hoặc mã định danh không hợp lệ.");
            doGet(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Lỗi xử lý dịch vụ: " + e.getMessage());
            doGet(req, resp);
        }
    }

    private String trim(String val) {
        return val == null ? "" : val.trim();
    }
}
