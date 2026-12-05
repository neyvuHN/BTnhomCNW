package controller;

import dao.ItemDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Item;
import utils.AuthUtils;

import java.io.IOException;

@WebServlet("/delete")
public class ItemDeleteServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (AuthUtils.requireLogin(request, response) == null) return;

        String id = request.getParameter("id");
        String direct = request.getParameter("direct");
        try {
            ItemDAO dao = new ItemDAO();
            if ("1".equals(direct)) {
                dao.delete(id);
                response.sendRedirect(request.getContextPath() + "/list");
                return;
            }
            Item item = dao.getById(id);
            if (item == null) {
                response.sendRedirect(request.getContextPath() + "/list");
                return;
            }
            request.setAttribute("item", item);
            request.getRequestDispatcher("/delete.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (AuthUtils.requireLogin(request, response) == null) return;

        String id = request.getParameter("id");
        try {
            new ItemDAO().delete(id);
            response.sendRedirect(request.getContextPath() + "/list");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
