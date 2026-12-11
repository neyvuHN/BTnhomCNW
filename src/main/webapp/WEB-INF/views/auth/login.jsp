<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />

<%
    String error = (String) request.getAttribute("ERROR");
    String success = (String) request.getAttribute("SUCCESS");
    String prevUser = (String) request.getAttribute("username");
%>

<div class="panel auth-panel">
    <div class="eyebrow">CỔNG XÁC THỰC HỆ THỐNG</div>
    <h2 style="font-size: 30px; margin-bottom: 6px;">Đăng nhập</h2>
    <p class="page-subtitle" style="margin-bottom: 20px;">
        Dùng tài khoản Khách hàng, Lễ tân hoặc Quản trị viên để tiếp tục.
    </p>

    <% if (success != null) { %>
        <div class="success"><%= ValidationUtils.esc(success) %></div>
    <% } %>
    <% if (error != null) { %>
        <div class="error"><%= ValidationUtils.esc(error) %></div>
    <% } %>

    <form action="<%= request.getContextPath() %>/login" method="post">
        <div class="form-row">
            <label for="username">Tên đăng nhập</label>
            <input id="username" type="text" name="username" value="<%= prevUser != null ? ValidationUtils.esc(prevUser) : "" %>" required>
        </div>
        <div class="form-row">
            <label for="password">Mật khẩu</label>
            <input id="password" type="password" name="password" required>
        </div>
        <div style="display: flex; gap: 10px; align-items: center; margin-top: 18px;">
            <button type="submit" class="btn">Đăng nhập</button>
            <a class="btn btn-outline" href="<%= request.getContextPath() %>/register">Đăng ký khách hàng</a>
        </div>
    </form>

    <div class="auth-demo-box">
        <div class="eyebrow" style="margin-bottom: 8px;">TÀI KHOẢN MẪU (HOTEL_DB.SQL)</div>
        <div><strong>Admin:</strong> admin / 123456</div>
        <div><strong>Staff:</strong> staff1 / 123456</div>
        <div><strong>Customer:</strong> khach1 / 123456</div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
