<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.Category, model.Item, model.User" %>
<%
    User loginUser = (User) session.getAttribute("LOGIN_USER");
    if (loginUser == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    Item item = (Item) request.getAttribute("item");
    String error = (String) request.getAttribute("ERROR");
    String gender = (item != null && item.getGender() != null) ? item.getGender() : "Nam";
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Thêm mới</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container" style="max-width: 600px;">
    <h2>Thêm mới</h2>
    <% if (error != null) { %>
        <div class="error"><%= error %></div>
    <% } %>

    <form action="add" method="post">
        <div class="form-row">
            <label>Mã</label>
            <input type="text" name="id" value="<%= item != null && item.getId() != null ? item.getId() : "" %>" required>
        </div>
        <div class="form-row">
            <label>Họ và tên</label>
            <input type="text" name="name" value="<%= item != null && item.getName() != null ? item.getName() : "" %>" required>
        </div>
        <div class="form-row">
            <label>Giới tính</label>
            <input type="radio" name="gender" value="Nam" <%= "Nam".equals(gender) ? "checked" : "" %>> Nam
            <input type="radio" name="gender" value="Nữ" <%= "Nữ".equals(gender) ? "checked" : "" %> style="margin-left: 14px;"> Nữ
        </div>
        <div class="form-row">
            <label>Ngày</label>
            <input type="date" name="createdDate" value="<%= item != null && item.getCreatedDate() != null ? item.getCreatedDate() : "" %>" required>
        </div>
        <div class="form-row">
            <label>Số tiền</label>
            <input type="number" name="amount" step="1000" value="<%= item != null ? item.getAmount() : 0 %>" required>
        </div>
        <div class="form-row">
            <label>Danh mục</label>
            <select name="categoryId" required>
                <% if (categories != null) {
                    for (Category c : categories) {
                        String selected = (item != null && c.getId().equals(item.getCategoryId())) ? "selected" : "";
                %>
                    <option value="<%= c.getId() %>" <%= selected %>><%= c.getName() %></option>
                <%  }
                   } %>
            </select>
        </div>
        <div class="form-row">
            <label></label>
            <button type="submit" class="btn">Thêm mới</button>
            <a href="list" class="btn btn-secondary" style="margin-left: 8px;">Quay lại</a>
        </div>
    </form>
</div>
</body>
</html>
