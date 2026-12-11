<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.User, utils.AuthUtils, utils.ValidationUtils" %>
<%
    String ctx = request.getContextPath();
    User loginUser = AuthUtils.getLoginUser(request);
    String am = (String) request.getAttribute("activeMenu");
    if (am == null || am.trim().isEmpty()) {
        String fwdPath = (String) request.getAttribute("jakarta.servlet.forward.servlet_path");
        String sp = fwdPath != null ? fwdPath : request.getServletPath();
        if ("/admin/dashboard".equals(sp)) am = "admin-dashboard";
        else if ("/admin/room-types".equals(sp)) am = "room-types";
        else if ("/admin/rooms".equals(sp)) am = "admin-rooms";
        else if ("/admin/services".equals(sp)) am = "services";
        else if ("/admin/users".equals(sp)) am = "users";
        else if ("/admin/policies".equals(sp)) am = "policies";
        else if ("/admin/stats".equals(sp)) am = "stats";
        else if ("/staff/dashboard".equals(sp)) am = "staff-dashboard";
        else if ("/staff/rooms".equals(sp)) am = "staff-rooms";
        else if ("/staff/bookings".equals(sp)) am = "bookings";
        else if ("/staff/calendar".equals(sp)) am = "calendar";
        else if ("/staff/stays".equals(sp)) am = "stays";
        else if ("/staff/housekeeping".equals(sp)) am = "housekeeping";
        else if ("/staff/customers".equals(sp)) am = "customers";
        else if ("/staff/reviews".equals(sp)) am = "reviews";
        else am = "";
    }
    String pageCss = (String) request.getAttribute("pageCss");
    boolean isAdmin = AuthUtils.isAdmin(loginUser);
    String ver = "20261211d";
%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Aurore Boutique Hotel — Cổng Điều Hành &amp; Quản Trị</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600&family=Playfair+Display:wght@600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/main.css?v=<%= ver %>">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/layouts/admin-layout.css?v=<%= ver %>">
    <% if (pageCss != null && !pageCss.trim().isEmpty()) { %>
        <link rel="stylesheet" href="<%= ctx %>/assets/css/pages/<%= pageCss %>?v=<%= ver %>">
    <% } %>
    <script src="<%= ctx %>/assets/js/validation.js?v=<%= ver %>" defer></script>
</head>
<body>
<div class="admin-shell" id="adminShell">
<script>
    (function () {
        try {
            if (window.innerWidth > 960 && localStorage.getItem('aurore_sidebar_collapsed') === '1') {
                document.getElementById('adminShell').classList.add('sidebar-collapsed');
            }
        } catch (e) {}
    })();
</script>
    <aside class="admin-sidebar">
        <a class="sidebar-brand" href="<%= ctx %>/home">
            <span class="brand-main">AURORE</span>
            <span class="brand-sub">BOUTIQUE OPERATIONS</span>
        </a>

        <% if (isAdmin) { %>
        <div class="sidebar-group">
            <div class="sidebar-group-title">Quản trị hệ thống</div>
            <a href="<%= ctx %>/admin/dashboard" class='sidebar-link <%= "admin-dashboard".equals(am) ? "active" : "" %>'>Tổng quan Quản trị</a>
            <a href="<%= ctx %>/admin/room-types" class='sidebar-link <%= "room-types".equals(am) ? "active" : "" %>'>Loại phòng</a>
            <a href="<%= ctx %>/admin/rooms" class='sidebar-link <%= "admin-rooms".equals(am) ? "active" : "" %>'>Phòng khách sạn</a>
            <a href="<%= ctx %>/admin/services" class='sidebar-link <%= "services".equals(am) ? "active" : "" %>'>Dịch vụ phát sinh</a>
            <a href="<%= ctx %>/admin/users" class='sidebar-link <%= "users".equals(am) ? "active" : "" %>'>Tài khoản &amp; Phân quyền</a>
            <a href="<%= ctx %>/admin/policies" class='sidebar-link <%= "policies".equals(am) ? "active" : "" %>'>Chính sách &amp; Loyalty</a>
            <a href="<%= ctx %>/admin/stats" class='sidebar-link <%= "stats".equals(am) ? "active" : "" %>'>Báo cáo Thống kê</a>
        </div>
        <% } %>

        <div class="sidebar-group">
            <div class="sidebar-group-title">Vận hành Lễ tân</div>
            <a href="<%= ctx %>/staff/dashboard" class='sidebar-link <%= "staff-dashboard".equals(am) ? "active" : "" %>'>Tổng quan Lễ tân</a>
            <a href="<%= ctx %>/staff/rooms" class='sidebar-link <%= "staff-rooms".equals(am) ? "active" : "" %>'>Tra cứu Phòng</a>
            <a href="<%= ctx %>/staff/bookings" class='sidebar-link <%= "bookings".equals(am) ? "active" : "" %>'>Đơn đặt phòng</a>
            <a href="<%= ctx %>/staff/calendar" class='sidebar-link <%= "calendar".equals(am) ? "active" : "" %>'>Lịch phòng Calendar</a>
            <a href="<%= ctx %>/staff/stays" class='sidebar-link <%= "stays".equals(am) ? "active" : "" %>'>Thuê – Trả &amp; Hóa đơn</a>
            <a href="<%= ctx %>/staff/housekeeping" class='sidebar-link <%= "housekeeping".equals(am) ? "active" : "" %>'>Vệ sinh &amp; Bảo trì</a>
            <a href="<%= ctx %>/staff/customers" class='sidebar-link <%= "customers".equals(am) ? "active" : "" %>'>Hồ sơ Khách hàng</a>
            <a href="<%= ctx %>/staff/reviews" class='sidebar-link <%= "reviews".equals(am) ? "active" : "" %>'>Đánh giá &amp; Phản hồi</a>
        </div>

        <div class="sidebar-group" style="margin-top: auto;">
            <a href="<%= ctx %>/home" class="sidebar-link">Xem trang công khai</a>
        </div>
    </aside>

    <div class="admin-main">
        <header class="admin-topbar">
            <div class="admin-topbar-left">
                <button type="button" id="sidebarToggleBtn" class="sidebar-toggle-btn"
                        onclick="toggleAdminSidebar()"
                        title="Ẩn / Hiện thanh điều hướng" aria-label="Ẩn / Hiện thanh điều hướng">
                    <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                        <line x1="3" y1="6" x2="21" y2="6"></line>
                        <line x1="3" y1="12" x2="21" y2="12"></line>
                        <line x1="3" y1="18" x2="21" y2="18"></line>
                    </svg>
                </button>
                <div class="admin-topbar-title">
                    <%= isAdmin ? "Cổng Quản trị viên (Admin)" : "Cổng Nhân viên Vận hành (Staff)" %>
                </div>
            </div>
            <div class="admin-topbar-actions">
                <% if (loginUser != null) {
                    String fullNameStr = loginUser.getFullName() != null ? loginUser.getFullName().trim() : loginUser.getUsername();
                    String[] nameParts = fullNameStr.split("\\s+");
                    String shortName = nameParts.length >= 2
                            ? nameParts[nameParts.length - 2] + " " + nameParts[nameParts.length - 1]
                            : fullNameStr;
                %>
                    <div class="user-menu-wrap" id="adminUserMenu">
                        <button type="button" class="user-menu-trigger"
                                onclick="toggleUserMenu('adminUserMenu', event)"
                                title="<%= ValidationUtils.esc(fullNameStr) %> (<%= ValidationUtils.esc(loginUser.getRole()) %>)">
                            <span class="user-avatar-circle" aria-hidden="true">
                                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                                    <circle cx="12" cy="7" r="4"></circle>
                                </svg>
                            </span>
                            <span class="user-short-name"><%= ValidationUtils.esc(shortName) %></span>
                            <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
                                <polyline points="6 9 12 15 18 9"></polyline>
                            </svg>
                        </button>
                        <div class="user-menu-dropdown">
                            <div class="user-menu-header">
                                <div class="user-menu-fullname"><%= ValidationUtils.esc(fullNameStr) %></div>
                                <span class="badge badge-info"><%= ValidationUtils.esc(loginUser.getRole()) %></span>
                            </div>
                            <a class="user-menu-item" href="<%= ctx %>/profile">Hồ sơ &amp; Đổi mật khẩu</a>
                            <a class="user-menu-item" href="<%= ctx %>/home">Trang công khai</a>
                            <a class="user-menu-item danger" href="<%= ctx %>/logout">Đăng xuất</a>
                        </div>
                    </div>
                <% } %>
            </div>
        </header>
        <main class="admin-content">
