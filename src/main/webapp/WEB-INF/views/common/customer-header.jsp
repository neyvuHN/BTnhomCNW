<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.User, utils.AuthUtils, utils.ValidationUtils" %>
<%
    String ctx = request.getContextPath();
    User loginUser = AuthUtils.getLoginUser(request);
    String am = (String) request.getAttribute("activeMenu");
    if (am == null || am.trim().isEmpty()) {
        String fwdPath = (String) request.getAttribute("jakarta.servlet.forward.servlet_path");
        String sp = fwdPath != null ? fwdPath : request.getServletPath();
        if ("/home".equals(sp)) am = "home";
        else if ("/rooms".equals(sp)) am = "rooms";
        else if ("/customer/dashboard".equals(sp)) am = "dashboard";
        else if ("/customer/bookings".equals(sp)) am = "bookings";
        else if ("/customer/invoices".equals(sp)) am = "invoices";
        else if ("/customer/loyalty".equals(sp)) am = "loyalty";
        else if ("/customer/notifications".equals(sp)) am = "notifications";
        else if ("/customer/reviews".equals(sp)) am = "reviews";
        else am = "";
    }
    String pageCss = (String) request.getAttribute("pageCss");
    boolean isFullBleed = Boolean.TRUE.equals(request.getAttribute("isFullBleedPage"));
    String ver = "20261211d";
%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Aurore Boutique Hotel — Đặt Phòng &amp; Lưu Trú</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600&family=Playfair+Display:wght@600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/main.css?v=<%= ver %>">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/layouts/customer-layout.css?v=<%= ver %>">
    <% if (pageCss != null && !pageCss.trim().isEmpty()) { %>
        <link rel="stylesheet" href="<%= ctx %>/assets/css/pages/<%= pageCss %>?v=<%= ver %>">
    <% } %>
    <script src="<%= ctx %>/assets/js/validation.js?v=<%= ver %>" defer></script>
</head>
<body>
<header class="site-header">
    <div class="header-inner">
        <a class="brand-logo" href="<%= ctx %>/home">
            <span class="brand-main">AURORE</span>
            <span class="brand-sub">BOUTIQUE HOTEL</span>
        </a>

        <nav class="nav-center">
            <% if (loginUser == null) { %>
                <a href="<%= ctx %>/home" data-nav-key="home" class='<%= "home".equals(am) ? "active" : "" %>'>TRANG CHỦ</a>
                <a href="<%= ctx %>/rooms" data-nav-key="rooms" class='<%= "rooms".equals(am) ? "active" : "" %>'>HẠNG PHÒNG</a>
                <a href="<%= ctx %>/home#about" data-nav-key="about">GIỚI THIỆU</a>
            <% } else if (AuthUtils.isCustomer(loginUser)) { %>
                <a href="<%= ctx %>/home" class='<%= "home".equals(am) ? "active" : "" %>'>TRANG CHỦ</a>
                <a href="<%= ctx %>/rooms" class='<%= "rooms".equals(am) ? "active" : "" %>'>HẠNG PHÒNG</a>
                <a href="<%= ctx %>/customer/dashboard" class='<%= "dashboard".equals(am) ? "active" : "" %>'>TỔNG QUAN</a>
                <a href="<%= ctx %>/customer/bookings" class='<%= "bookings".equals(am) ? "active" : "" %>'>ĐẶT PHÒNG CỦA TÔI</a>
                <a href="<%= ctx %>/customer/invoices" class='<%= "invoices".equals(am) ? "active" : "" %>'>HÓA ĐƠN</a>
                <a href="<%= ctx %>/customer/loyalty" class='<%= "loyalty".equals(am) ? "active" : "" %>'>THÀNH VIÊN</a>
                <a href="<%= ctx %>/customer/notifications" class='<%= "notifications".equals(am) ? "active" : "" %>'>THÔNG BÁO</a>
                <a href="<%= ctx %>/customer/reviews" class='<%= "reviews".equals(am) ? "active" : "" %>'>ĐÁNH GIÁ</a>
            <% } else { %>
                <a href="<%= ctx %>/home" class='<%= "home".equals(am) ? "active" : "" %>'>TRANG CHỦ</a>
                <a href="<%= ctx %>/rooms" class='<%= "rooms".equals(am) ? "active" : "" %>'>HẠNG PHÒNG</a>
                <a href='<%= ctx %><%= AuthUtils.getDashboardPathByRole(loginUser) %>'>CỔNG NỘI BỘ</a>
            <% } %>
        </nav>

        <div class="nav-actions">
            <% if (loginUser == null) { %>
                <a class="btn btn-outline btn-sm" href="<%= ctx %>/login">Đăng nhập</a>
                <a class="btn btn-sm" href="<%= ctx %>/register">Đăng ký</a>
            <% } else {
                String fullNameStr = loginUser.getFullName() != null ? loginUser.getFullName().trim() : loginUser.getUsername();
                String[] nameParts = fullNameStr.split("\\s+");
                String shortName = nameParts.length >= 2
                        ? nameParts[nameParts.length - 2] + " " + nameParts[nameParts.length - 1]
                        : fullNameStr;
            %>
                <div class="user-menu-wrap" id="customerUserMenu">
                    <button type="button" class="user-menu-trigger"
                            onclick="toggleUserMenu('customerUserMenu', event)"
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
                        <a class="user-menu-item danger" href="<%= ctx %>/logout">Đăng xuất</a>
                    </div>
                </div>
            <% } %>
        </div>
    </div>
</header>
<% if (!isFullBleed) { %>
<main class="page-shell">
<% } %>
