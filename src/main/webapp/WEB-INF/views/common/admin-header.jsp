<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.User, utils.AuthUtils" %>
<%
    String ctx = request.getContextPath();
    User loginUser = AuthUtils.getLoginUser(request);
    String am = (String) request.getAttribute("activeMenu");
    if (am == null) am = "";
    String pageCss = (String) request.getAttribute("pageCss");
    boolean isAdmin = AuthUtils.isAdmin(loginUser);
    String ver = "20261206f";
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
<div class="admin-shell">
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
            <div class="admin-topbar-title">
                <%= isAdmin ? "Cổng Quản trị viên (Admin)" : "Cổng Nhân viên Vận hành (Staff)" %>
            </div>
            <div class="admin-topbar-actions">
                <% if (loginUser != null) { %>
                    <span class="user-pill">
                        <strong><%= loginUser.getFullName() %></strong>
                        <span class="badge badge-info"><%= loginUser.getRole() %></span>
                    </span>
                <% } %>
                <a class="btn btn-outline btn-sm" href="<%= ctx %>/logout">Đăng xuất</a>
            </div>
        </header>
        <main class="admin-content">
