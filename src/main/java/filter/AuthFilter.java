package filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import utils.AppConstants;
import utils.AuthUtils;

import java.io.IOException;

/**
 * Filter kiem soat dang nhap va phan quyen theo prefix URL (Muc 6 dac ta).
 * - Public: /, /home, /rooms, /room-detail, /login, /register, /logout, /css/*, /js/*, /images/*
 * - /customer/* : Chi Customer
 * - /staff/*    : Staff va Admin
 * - /admin/*    : Chi Admin
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String contextPath = req.getContextPath();
        String uri = req.getRequestURI();
        String path = uri.substring(contextPath.length());

        if (path.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        User user = AuthUtils.getLoginUser(req);
        if (user != null && AppConstants.USER_LOCKED.equalsIgnoreCase(user.getStatus())) {
            req.getSession().invalidate();
            resp.sendRedirect(contextPath + "/login?locked=1");
            return;
        }

        // Cho phep cac duong dan cong khai cho Guest
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Cac duong dan can dang nhap (/customer/*, /staff/*, /admin/*, /profile, ...)
        if (path.startsWith("/customer/") || path.equals("/customer")) {
            if (user == null) {
                resp.sendRedirect(contextPath + "/login");
                return;
            }
            if (!AuthUtils.isCustomer(user)) {
                denyAccess(req, resp);
                return;
            }
        } else if (path.startsWith("/staff/") || path.equals("/staff")) {
            if (user == null) {
                resp.sendRedirect(contextPath + "/login");
                return;
            }
            if (!AuthUtils.isStaffOrAdmin(user)) {
                denyAccess(req, resp);
                return;
            }
        } else if (path.startsWith("/admin/") || path.equals("/admin")) {
            if (user == null) {
                resp.sendRedirect(contextPath + "/login");
                return;
            }
            if (!AuthUtils.isAdmin(user)) {
                denyAccess(req, resp);
                return;
            }
        } else if (path.equals("/profile") || path.startsWith("/profile/")) {
            if (user == null) {
                resp.sendRedirect(contextPath + "/login");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        return path.equals("/")
                || path.equals("/index.jsp")
                || path.equals("/home")
                || path.equals("/rooms")
                || path.equals("/room-detail")
                || path.equals("/login")
                || path.equals("/register")
                || path.equals("/logout")
                || path.startsWith("/assets/");
    }

    private void denyAccess(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
        req.setAttribute("errorCode", 403);
        req.getRequestDispatcher("/WEB-INF/views/common/error.jsp").forward(req, resp);
    }
}
