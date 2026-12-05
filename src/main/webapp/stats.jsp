<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.StatRow, model.User" %>
<%
    User loginUser = (User) session.getAttribute("LOGIN_USER");
    if (loginUser == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    List<StatRow> stats = (List<StatRow>) request.getAttribute("stats");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Thống kê</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container">
    <div class="topbar">
        <div>Welcome, <strong><%= loginUser.getFullname() %></strong></div>
        <div>
            <a href="list">Danh sách</a>
            <a href="stats">Thống kê</a>
            <a href="logout">Đăng xuất</a>
        </div>
    </div>

    <h2>Thống kê theo danh mục (sắp xếp giảm dần)</h2>

    <table>
        <thead>
            <tr>
                <th>Mã danh mục</th>
                <th>Tên danh mục</th>
                <th>Số lượng</th>
                <th>Tổng số tiền</th>
            </tr>
        </thead>
        <tbody>
            <% if (stats != null) {
                for (StatRow row : stats) { %>
            <tr>
                <td><%= row.getCategoryId() %></td>
                <td><%= row.getCategoryName() %></td>
                <td><%= row.getTotalItems() %></td>
                <td><%= String.format("%,.0f", row.getTotalAmount()) %></td>
            </tr>
            <%  }
               } %>
        </tbody>
    </table>

    <p style="margin-top: 16px;">
        <a href="list" class="btn btn-secondary">Quay lại danh sách</a>
    </p>
</div>
</body>
</html>
