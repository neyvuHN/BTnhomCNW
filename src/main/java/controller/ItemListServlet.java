package controller;

import dao.CategoryDAO;
import dao.ItemDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.AuthUtils;

import java.io.IOException;

@WebServlet("/list")
public class ItemListServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (AuthUtils.requireLogin(request, response) == null) return;

        request.setCharacterEncoding("UTF-8");
        String keyword = request.getParameter("keyword");
        String categoryId = request.getParameter("categoryId");

        try {
            CategoryDAO catDao = new CategoryDAO();
            ItemDAO itemDao = new ItemDAO();

            request.setAttribute("categories", catDao.getAll());
            request.setAttribute("items", itemDao.search(keyword, categoryId));
            request.setAttribute("keyword", keyword != null ? keyword : "");
            request.setAttribute("selectedCategoryId", categoryId != null ? categoryId : "");

            request.getRequestDispatcher("/list.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
