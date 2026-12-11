package controller.customer;

import java.io.IOException;
import java.util.List;

import dao.InvoiceDAO;
import dao.StayServiceDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Invoice;
import model.StayService;
import utils.AuthUtils;

/**
 * Controller xem danh sach hoa don cua khach hang (/customer/invoices).
 */
@WebServlet("/customer/invoices")
public class CustomerInvoiceServlet extends HttpServlet {

    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final StayServiceDAO stayServiceDAO = new StayServiceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer customerId = AuthUtils.getSessionCustomerId(req);
        if (customerId == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            List<Invoice> invoices = invoiceDAO.findByCustomerId(customerId);
            List<StayService> stayServices = stayServiceDAO.findByCustomerId(customerId);
            req.setAttribute("invoices", invoices);
            req.setAttribute("stayServices", stayServices);
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải danh sách hóa đơn: " + e.getMessage());
        }

        req.setAttribute("activeMenu", "invoices");
        req.getRequestDispatcher("/WEB-INF/views/customer/invoices.jsp").forward(req, resp);
    }
}
