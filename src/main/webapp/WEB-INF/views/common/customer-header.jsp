<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.User, utils.AuthUtils" %>
<%
    String ctx = request.getContextPath();
    User loginUser = AuthUtils.getLoginUser(request);
    String am = (String) request.getAttribute("activeMenu");
    if (am == null) am = "";
    String pageCss = (String) request.getAttribute("pageCss");
    boolean isFullBleed = Boolean.TRUE.equals(request.getAttribute("isFullBleedPage"));
    String ver = "20261206f";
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
            <% } else { %>
                <span class="user-pill">
                    <strong><%= loginUser.getFullName() %></strong>
                    <span class="badge badge-info"><%= loginUser.getRole() %></span>
                </span>
                <a class="btn btn-outline btn-sm" href="<%= ctx %>/logout">Đăng xuất</a>
            <% } %>
        </div>
    </div>
</header>
<% if (!isFullBleed) { %>
<main class="page-shell">
<% } %>
