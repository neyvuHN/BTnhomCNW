package controller.staff;

import dao.BookingDAO;
import dao.CustomerDAO;
import dao.LoyaltyDAO;
import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Booking;
import model.Customer;
import model.LoyaltyTransaction;
import utils.AuthUtils;
import utils.ValidationUtils;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/staff/customers")
public class StaffCustomersServlet extends HttpServlet {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final LoyaltyDAO loyaltyDAO = new LoyaltyDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (AuthUtils.requireStaffOrAdmin(req, resp) == null) return;
        try {
            loadListAndForward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi tai danh sach khach hang: " + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (AuthUtils.requireStaffOrAdmin(req, resp) == null) return;
        String action = ValidationUtils.trimToEmpty(req.getParameter("action"));

        try {
            switch (action) {
                case "create":
                    handleCreate(req);
                    break;
                case "update":
                    handleUpdate(req);
                    break;
                default:
                    req.setAttribute("ERROR", "Thao tác không hợp lệ.");
            }
            loadListAndForward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Loi xu ly ho so khach hang: " + e.getMessage(), e);
        }
    }

    private void handleCreate(HttpServletRequest req) throws Exception {
        Customer c = parseAndValidate(req, null, null);
        if (c == null) return;

        int newId = customerDAO.insertWalkIn(c);
        req.setAttribute("SUCCESS", "Đã tạo hồ sơ khách hàng #" + newId + " (" + c.getFullName() + ") tại quầy.");
    }

    private void handleUpdate(HttpServletRequest req) throws Exception {
        Integer customerId = ValidationUtils.parseIntOrNull(req.getParameter("customerId"));
        if (customerId == null) {
            req.setAttribute("ERROR", "Thiếu mã khách hàng.");
            return;
        }
        Customer existing = customerDAO.findById(customerId);
        if (existing == null) {
            req.setAttribute("ERROR", "Không tìm thấy hồ sơ khách hàng.");
            return;
        }

        Customer c = parseAndValidate(req, customerId, existing.getUserId());
        if (c == null) return;
        c.setCustomerId(customerId);

        customerDAO.update(c);
        req.setAttribute("SUCCESS", "Đã cập nhật hồ sơ khách hàng #" + customerId + " (" + c.getFullName() + ").");
    }

    private Customer parseAndValidate(HttpServletRequest req, Integer excludeId, Integer linkedUserId) throws Exception {
        String fullName = ValidationUtils.trimToEmpty(req.getParameter("fullName"));
        String phone = ValidationUtils.trimToEmpty(req.getParameter("phone"));
        String email = ValidationUtils.trimToNull(req.getParameter("email"));
        String dobRaw = ValidationUtils.trimToEmpty(req.getParameter("dob"));
        String gender = ValidationUtils.trimToNull(req.getParameter("gender"));
        String idNumber = ValidationUtils.trimToNull(req.getParameter("idNumber"));
        String address = ValidationUtils.trimToNull(req.getParameter("address"));

        if (fullName.length() < 2) {
            req.setAttribute("ERROR", "Họ và tên khách hàng phải có ít nhất 2 ký tự.");
            return null;
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            req.setAttribute("ERROR", "Số điện thoại không hợp lệ (ví dụ: 0912345678).");
            return null;
        }
        if (email != null && !ValidationUtils.isValidEmail(email)) {
            req.setAttribute("ERROR", "Địa chỉ email không hợp lệ.");
            return null;
        }
        if (linkedUserId != null && email != null && userDAO.existsByEmail(email, linkedUserId)) {
            req.setAttribute("ERROR", "Email '" + email + "' đã được sử dụng bởi tài khoản khác.");
            return null;
        }

        Date dob = null;
        if (!dobRaw.isEmpty()) {
            dob = ValidationUtils.parseDateOrNull(dobRaw);
            if (dob == null || dob.toLocalDate().isAfter(LocalDate.now())) {
                req.setAttribute("ERROR", "Ngày sinh không hợp lệ.");
                return null;
            }
        }

        if (idNumber != null) {
            if (!ValidationUtils.isValidIdNumber(idNumber)) {
                req.setAttribute("ERROR", "Số giấy tờ tùy thân (CCCD/CMND/Hộ chiếu) phải gồm 8–20 ký tự chữ hoặc số.");
                return null;
            }
            if (customerDAO.existsByIdNumber(idNumber, excludeId)) {
                req.setAttribute("ERROR", "Số giấy tờ tùy thân '" + idNumber + "' đã tồn tại trên hồ sơ khác.");
                return null;
            }
        }

        Customer c = new Customer();
        c.setFullName(fullName);
        c.setPhone(phone);
        c.setEmail(email);
        c.setDob(dob);
        c.setGender(gender);
        c.setIdNumber(idNumber);
        c.setAddress(address);
        return c;
    }

    private void loadListAndForward(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String keyword = ValidationUtils.trimToEmpty(req.getParameter("keyword"));
        String tier = ValidationUtils.trimToEmpty(req.getParameter("tier"));
        Integer minPoints = ValidationUtils.parseIntOrNull(req.getParameter("minPoints"));
        Integer detailId = ValidationUtils.parseIntOrNull(req.getParameter("detailId"));

        List<Customer> customers = customerDAO.search(keyword, tier, minPoints);

        if (detailId != null) {
            Customer detailCust = customerDAO.findById(detailId);
            if (detailCust != null) {
                List<LoyaltyTransaction> detailLoyaltyTxs = loyaltyDAO.findTransactionsByCustomerId(detailId);
                List<Booking> detailBookings = bookingDAO.findByCustomerId(detailId, null, null);
                req.setAttribute("detailCustomer", detailCust);
                req.setAttribute("detailLoyaltyTxs", detailLoyaltyTxs);
                req.setAttribute("detailBookings", detailBookings);
            }
        }

        req.setAttribute("customers", customers);
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedTier", tier);
        req.setAttribute("minPoints", minPoints);
        req.setAttribute("activeMenu", "customers");
        req.getRequestDispatcher("/WEB-INF/views/staff/customers.jsp").forward(req, resp);
    }
}
