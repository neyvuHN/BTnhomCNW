package controller.customer;

import java.io.IOException;
import java.util.List;

import dao.LoyaltyDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Customer;
import model.LoyaltyTransaction;
import utils.AuthUtils;

/**
 * Controller xem hang thanh vien, diem tich luy va lich su diem (/customer/loyalty).
 */
@WebServlet("/customer/loyalty")
public class CustomerLoyaltyServlet extends HttpServlet {

    private final LoyaltyDAO loyaltyDAO = new LoyaltyDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer customerId = AuthUtils.getSessionCustomerId(req);
        if (customerId == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            Customer customer = loyaltyDAO.findCustomerLoyalty(customerId);
            List<LoyaltyTransaction> transactions = loyaltyDAO.findTransactionsByCustomerId(customerId);
            req.setAttribute("customer", customer);
            req.setAttribute("transactions", transactions);
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải thông tin thành viên: " + e.getMessage());
        }

        req.getRequestDispatcher("/WEB-INF/views/customer/loyalty.jsp").forward(req, resp);
    }
}
