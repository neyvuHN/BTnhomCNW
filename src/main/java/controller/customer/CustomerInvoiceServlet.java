package controller.customer;

import java.io.IOException;
import java.sql.Date;
import java.util.List;

import dao.CustomerDAO;
import dao.InvoiceDAO;
import dao.PaymentDAO;
import dao.StayServiceDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Customer;
import model.Invoice;
import model.Payment;
import model.StayService;
import model.User;
import utils.AppConstants;
import utils.AuthUtils;
import utils.ValidationUtils;

/**
 * Controller xem danh sach hoa don, uu dai, dich vu va lich su giao dich cua khach hang (/customer/invoices).
 */
@WebServlet("/customer/invoices")
public class CustomerInvoiceServlet extends HttpServlet {

    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final StayServiceDAO stayServiceDAO = new StayServiceDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User loginUser = AuthUtils.requireCustomer(req, resp);
        if (loginUser == null) {
            return;
        }
        Integer customerId = AuthUtils.getSessionCustomerId(req);
        if (customerId == null) {
            try {
                Customer c = customerDAO.findByUserId(loginUser.getUserId());
                if (c != null) {
                    customerId = c.getCustomerId();
                    req.getSession().setAttribute(AppConstants.SESSION_CUSTOMER_ID, customerId);
                }
            } catch (Exception ignored) {
            }
        }
        if (customerId == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String keyword = ValidationUtils.trimToEmpty(req.getParameter("keyword"));
        String paymentStatus = ValidationUtils.trimToEmpty(req.getParameter("paymentStatus"));
        Date dateFrom = ValidationUtils.parseDateOrNull(req.getParameter("dateFrom"));
        Date dateTo = ValidationUtils.parseDateOrNull(req.getParameter("dateTo"));

        try {
            List<Invoice> invoices = invoiceDAO.findByCustomerId(customerId, keyword, paymentStatus, dateFrom, dateTo);
            List<StayService> stayServices = stayServiceDAO.findByCustomerId(customerId);
            List<Payment> payments = paymentDAO.findByCustomerId(customerId, keyword, null, dateFrom, dateTo);
            req.setAttribute("invoices", invoices);
            req.setAttribute("stayServices", stayServices);
            req.setAttribute("payments", payments);
            req.setAttribute("keyword", keyword);
            req.setAttribute("selectedPaymentStatus", paymentStatus);
            req.setAttribute("dateFrom", dateFrom != null ? dateFrom.toString() : "");
            req.setAttribute("dateTo", dateTo != null ? dateTo.toString() : "");
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải danh sách hóa đơn: " + e.getMessage());
        }

        req.setAttribute("activeMenu", "invoices");
        req.getRequestDispatcher("/WEB-INF/views/customer/invoices.jsp").forward(req, resp);
    }
}
