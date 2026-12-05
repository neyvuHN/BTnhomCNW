<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.Item, model.Category, model.User" %>
<%
    User loginUser = (User) session.getAttribute("LOGIN_USER");
    if (loginUser == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    List<Item> items = (List<Item>) request.getAttribute("items");
    String keyword = (String) request.getAttribute("keyword");
    String selectedCategoryId = (String) request.getAttribute("selectedCategoryId");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Danh sách dữ liệu</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container">
    <div class="topbar">
        <div>Welcome, <strong><%= loginUser.getFullname() %></strong> (<%= loginUser.getUsername() %>)</div>
        <div>
            <a href="list">Danh sách</a>
            <a href="stats">Thống kê</a>
            <a href="logout">Đăng xuất</a>
        </div>
    </div>

    <h2>Danh sách</h2>

    <div class="toolbar">
        <form action="list" method="get" class="filter-form">
            <select name="categoryId">
                <option value="">-- Chọn tất cả --</option>
                <% if (categories != null) {
                    for (Category c : categories) {
                        String selected = c.getId().equals(selectedCategoryId) ? "selected" : "";
                %>
                    <option value="<%= c.getId() %>" <%= selected %>><%= c.getName() %></option>
                <%  }
                   } %>
            </select>
            <input type="text" name="keyword" placeholder="Nhập mã hoặc tên..." value="<%= keyword != null ? keyword : "" %>">
            <button type="submit" class="btn">Xem / Tìm</button>
        </form>

        <a href="add" class="btn">Thêm mới</a>
    </div>

    <% if (items == null || items.isEmpty()) { %>
        <div class="empty-msg">No Result is matched!</div>
    <% } else { %>
        <table>
            <thead>
                <tr>
                    <th>Mã</th>
                    <th>Họ và tên</th>
                    <th>Giới tính</th>
                    <th>Ngày</th>
                    <th>Số tiền</th>
                    <th>Danh mục</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <% for (Item item : items) { %>
                <tr>
                    <td><%= item.getId() %></td>
                    <td><%= item.getName() %></td>
                    <td><%= item.getGender() %></td>
                    <td><%= item.getCreatedDate() %></td>
                    <td><%= String.format("%,.0f", item.getAmount()) %></td>
                    <td><%= item.getCategoryName() %></td>
                    <td>
                        <a href="edit?id=<%= item.getId() %>">Sửa</a> |
                        <a href="delete?id=<%= item.getId() %>">Xóa</a>
                    </td>
                </tr>
                <% } %>
            </tbody>
        </table>
    <% } %>
</div>
</body>
</html>
