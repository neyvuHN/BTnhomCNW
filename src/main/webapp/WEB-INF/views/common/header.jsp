<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.User, utils.AuthUtils" %>
<%
    String ctx = request.getContextPath();
    User loginUser = AuthUtils.getLoginUser(request);
    String am = (String) request.getAttribute("activeMenu");
    if (am == null) am = "";
    boolean isFullBleed = Boolean.TRUE.equals(request.getAttribute("isFullBleedPage"));
%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Aurore Boutique Hotel — Quản Lý Lưu Trú</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600&family=Playfair+Display:wght@600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/css/style.css?v=20261206e">
    <script src="<%= ctx %>/js/validation.js?v=20261206e" defer></script>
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
            <% } else if (AuthUtils.isStaff(loginUser)) { %>
                <a href="<%= ctx %>/staff/dashboard" class='<%= "dashboard".equals(am) ? "active" : "" %>'>LỄ TÂN</a>
                <a href="<%= ctx %>/staff/bookings" class='<%= "bookings".equals(am) ? "active" : "" %>'>ĐẶT PHÒNG</a>
                <a href="<%= ctx %>/staff/calendar" class='<%= "calendar".equals(am) ? "active" : "" %>'>LỊCH PHÒNG</a>
                <a href="<%= ctx %>/staff/stays" class='<%= "stays".equals(am) ? "active" : "" %>'>THUÊ – TRẢ</a>
                <a href="<%= ctx %>/staff/housekeeping" class='<%= "housekeeping".equals(am) ? "active" : "" %>'>VỆ SINH &amp; BẢO TRÌ</a>
                <a href="<%= ctx %>/staff/customers" class='<%= "customers".equals(am) ? "active" : "" %>'>KHÁCH HÀNG</a>
            <% } else if (AuthUtils.isAdmin(loginUser)) { %>
                <a href="<%= ctx %>/admin/dashboard" class='<%= "dashboard".equals(am) ? "active" : "" %>'>QUẢN TRỊ</a>
                <a href="<%= ctx %>/admin/room-types" class='<%= "room-types".equals(am) ? "active" : "" %>'>LOẠI PHÒNG</a>
                <a href="<%= ctx %>/admin/rooms" class='<%= "admin-rooms".equals(am) ? "active" : "" %>'>PHÒNG</a>
                <a href="<%= ctx %>/admin/services" class='<%= "services".equals(am) ? "active" : "" %>'>DỊCH VỤ</a>
                <a href="<%= ctx %>/admin/users" class='<%= "users".equals(am) ? "active" : "" %>'>TÀI KHOẢN</a>
                <a href="<%= ctx %>/admin/policies" class='<%= "policies".equals(am) ? "active" : "" %>'>CHÍNH SÁCH</a>
                <a href="<%= ctx %>/admin/stats" class='<%= "stats".equals(am) ? "active" : "" %>'>THỐNG KÊ</a>
                <a href="<%= ctx %>/staff/dashboard">LỄ TÂN</a>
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
