package controller;

import dao.CategoryDAO;
import dao.ItemDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Item;
import utils.AuthUtils;

import java.io.IOException;

@WebServlet("/add")
public class ItemAddServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (AuthUtils.requireLogin(request, response) == null) return;

        try {
            request.setAttribute("categories", new CategoryDAO().getAll());
            request.getRequestDispatcher("/add.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (AuthUtils.requireLogin(request, response) == null) return;

        request.setCharacterEncoding("UTF-8");
        String id = request.getParameter("id");
        String name = request.getParameter("name");
        String gender = request.getParameter("gender");
        String createdDate = request.getParameter("createdDate");
        String amountStr = request.getParameter("amount");
        String categoryId = request.getParameter("categoryId");

        double amount = (amountStr != null && !amountStr.isEmpty()) ? Double.parseDouble(amountStr) : 0;
        Item item = new Item(id, name, gender, createdDate, amount, categoryId);

        try {
            new ItemDAO().insert(item);
            response.sendRedirect(request.getContextPath() + "/list");
        } catch (Exception e) {
            try {
                request.setAttribute("ERROR", "Không thể thêm mới (có thể trùng mã): " + e.getMessage());
                request.setAttribute("item", item);
                request.setAttribute("categories", new CategoryDAO().getAll());
                request.getRequestDispatcher("/add.jsp").forward(request, response);
            } catch (Exception ex) {
                throw new ServletException(ex);
            }
        }
    }
}
