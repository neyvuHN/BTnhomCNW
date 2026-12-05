<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.Item, model.User" %>
<%
    User loginUser = (User) session.getAttribute("LOGIN_USER");
    if (loginUser == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    Item item = (Item) request.getAttribute("item");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Xóa thông tin</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container" style="max-width: 600px;">
    <h2>Xóa thông tin: <%= item.getName() %></h2>

    <form action="delete" method="post">
        <div class="form-row">
            <label>Mã</label>
            <input type="text" name="id" value="<%= item.getId() %>" readonly>
        </div>
        <div class="form-row">
            <label>Họ và tên</label>
            <input type="text" value="<%= item.getName() %>" readonly>
        </div>
        <div class="form-row">
            <label>Giới tính</label>
            <input type="text" value="<%= item.getGender() %>" readonly>
        </div>
        <div class="form-row">
            <label>Danh mục</label>
            <input type="text" value="<%= item.getCategoryName() %>" readonly>
        </div>
        <div class="form-row">
            <label></label>
            <button type="submit" class="btn btn-danger">Xác nhận</button>
            <a href="list" class="btn btn-secondary" style="margin-left: 8px;">Quay lại</a>
        </div>
    </form>
</div>
</body>
</html>
