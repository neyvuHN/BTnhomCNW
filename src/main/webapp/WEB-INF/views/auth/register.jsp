<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />

<%
    String error = (String) request.getAttribute("ERROR");
    String username = ValidationUtils.esc((String) request.getAttribute("username"));
    String fullName = ValidationUtils.esc((String) request.getAttribute("fullName"));
    String email = ValidationUtils.esc((String) request.getAttribute("email"));
    String phone = ValidationUtils.esc((String) request.getAttribute("phone"));
%>

<div class="panel auth-panel" style="max-width: 520px;">
    <div class="eyebrow">KHÁCH HÀNG MỚI</div>
    <h2 style="font-size: 30px; margin-bottom: 6px;">Đăng ký tài khoản</h2>
    <p class="page-subtitle" style="margin-bottom: 20px;">
        Tạo tài khoản Khách hàng (Customer) để đặt phòng trực tuyến, theo dõi tiền cọc và tích điểm thành viên.
    </p>

    <% if (error != null) { %>
        <div class="error"><%= ValidationUtils.esc(error) %></div>
    <% } %>

    <form action="<%= request.getContextPath() %>/register" method="post">
        <div class="form-row">
            <label for="regUsername">Tên đăng nhập *</label>
            <input id="regUsername" type="text" name="username" value="<%= username %>"
                   placeholder="Từ 4–50 ký tự, không dấu" required>
        </div>
        <div class="form-row">
            <label for="regFullName">Họ và tên *</label>
            <input id="regFullName" type="text" name="fullName" value="<%= fullName %>"
                   placeholder="Nguyễn Văn An" required>
        </div>
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
            <div class="form-row">
                <label for="regEmail">Email *</label>
                <input id="regEmail" type="email" name="email" value="<%= email %>"
                       placeholder="name@example.com" required>
            </div>
            <div class="form-row">
                <label for="regPhone">Số điện thoại *</label>
                <input id="regPhone" type="text" name="phone" value="<%= phone %>"
                       placeholder="0912345678" required>
            </div>
        </div>
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
            <div class="form-row">
                <label for="regPassword">Mật khẩu *</label>
                <input id="regPassword" type="password" name="password"
                       placeholder="Ít nhất 6 ký tự" required>
            </div>
            <div class="form-row">
                <label for="regConfirm">Xác nhận mật khẩu *</label>
                <input id="regConfirm" type="password" name="confirmPassword"
                       placeholder="Nhập lại mật khẩu" required>
            </div>
        </div>

        <div style="display: flex; gap: 10px; align-items: center; margin-top: 18px;">
            <button type="submit" class="btn">Tạo tài khoản Customer</button>
            <a class="btn btn-outline" href="<%= request.getContextPath() %>/login">Đã có tài khoản? Đăng nhập</a>
        </div>
    </form>
</div>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
