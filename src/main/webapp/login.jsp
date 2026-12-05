<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Đăng nhập hệ thống</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container" style="max-width: 480px; margin-top: 60px;">
    <h2>Đăng nhập hệ thống</h2>
    <%
        String error = (String) request.getAttribute("ERROR");
        String prevUser = (String) request.getAttribute("username");
        if (error != null) {
    %>
        <div class="error"><%= error %></div>
    <% } %>

    <form action="login" method="post">
        <div class="form-row">
            <label>Tên đăng nhập</label>
            <input type="text" name="username" value="<%= prevUser != null ? prevUser : "" %>" required>
        </div>
        <div class="form-row">
            <label>Mật khẩu</label>
            <input type="password" name="password" required>
        </div>
        <div class="form-row">
            <label></label>
            <button type="submit" class="btn">Đăng nhập</button>
            <button type="reset" class="btn btn-secondary" style="margin-left: 8px;">Hủy</button>
        </div>
    </form>
</div>
</body>
</html>
