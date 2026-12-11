<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.User, model.Customer, utils.AuthUtils, utils.ValidationUtils" %>
<%
    User loginUser = AuthUtils.getLoginUser(request);
    boolean isInternal = AuthUtils.isStaffOrAdmin(loginUser);
    if (isInternal) {
%>
    <jsp:include page="/WEB-INF/views/common/admin-header.jsp" />
<% } else { %>
    <jsp:include page="/WEB-INF/views/common/customer-header.jsp" />
<% } %>

<%
    User u = (User) request.getAttribute("profileUser");
    Customer c = (Customer) request.getAttribute("profileCustomer");
    boolean isCustomer = AuthUtils.isCustomer(u);
    String ctx = request.getContextPath();

    String error = (String) request.getAttribute("ERROR");
    String success = (String) request.getAttribute("SUCCESS");
    String pwError = (String) request.getAttribute("PW_ERROR");
    String pwSuccess = (String) request.getAttribute("PW_SUCCESS");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">TÀI KHOẢN CÁ NHÂN</div>
        <h2>Hồ sơ &amp; Bảo mật</h2>
        <p class="page-subtitle">Cập nhật thông tin liên hệ, giấy tờ tùy thân và mật khẩu đăng nhập của bạn.</p>
    </div>
    <a class="btn btn-outline" href="<%= ctx %><%= AuthUtils.getDashboardPathByRole(u) %>">Về trang tổng quan</a>
</div>

<div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(340px, 1fr)); gap: 24px; align-items: start;">
    <div class="panel">
        <div class="eyebrow">THÔNG TIN CÁ NHÂN</div>
        <h3 style="margin-bottom: 14px;">Cập nhật hồ sơ</h3>

        <% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
        <% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

        <form action="<%= ctx %>/profile" method="post">
            <input type="hidden" name="action" value="updateProfile">

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                <div class="form-row">
                    <label>Tên đăng nhập</label>
                    <input type="text" value="<%= ValidationUtils.esc(u.getUsername()) %>" readonly>
                </div>
                <div class="form-row">
                    <label>Vai trò</label>
                    <input type="text" value="<%= ValidationUtils.esc(u.getRole()) %>" readonly>
                </div>
            </div>

            <div class="form-row">
                <label for="pfFullName">Họ và tên *</label>
                <input id="pfFullName" type="text" name="fullName" value="<%= ValidationUtils.esc(u.getFullName()) %>" required>
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                <div class="form-row">
                    <label for="pfEmail">Email *</label>
                    <input id="pfEmail" type="email" name="email" value="<%= ValidationUtils.esc(u.getEmail()) %>" required>
                </div>
                <div class="form-row">
                    <label for="pfPhone">Số điện thoại <%= isCustomer ? "*" : "" %></label>
                    <input id="pfPhone" type="text" name="phone" value="<%= ValidationUtils.esc(u.getPhone()) %>" <%= isCustomer ? "required" : "" %>>
                </div>
            </div>

            <% if (isCustomer && c != null) { %>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label for="pfDob">Ngày sinh</label>
                        <input id="pfDob" type="date" name="dob" value="<%= c.getDob() != null ? c.getDob().toString() : "" %>">
                    </div>
                    <div class="form-row">
                        <label for="pfGender">Giới tính</label>
                        <select id="pfGender" name="gender">
                            <option value="">-- Chọn --</option>
                            <option value="Nam" <%= "Nam".equals(c.getGender()) ? "selected" : "" %>>Nam</option>
                            <option value="Nữ" <%= "Nữ".equals(c.getGender()) ? "selected" : "" %>>Nữ</option>
                            <option value="Khác" <%= "Khác".equals(c.getGender()) ? "selected" : "" %>>Khác</option>
                        </select>
                    </div>
                </div>
                <div class="form-row">
                    <label for="pfIdNum">Số CCCD / CMND / Hộ chiếu</label>
                    <input id="pfIdNum" type="text" name="idNumber" value="<%= ValidationUtils.esc(c.getIdNumber()) %>" placeholder="079098001234">
                </div>
                <div class="form-row">
                    <label for="pfAddress">Địa chỉ</label>
                    <input id="pfAddress" type="text" name="address" value="<%= ValidationUtils.esc(c.getAddress()) %>" placeholder="Số nhà, đường, quận/huyện, tỉnh/thành">
                </div>
            <% } %>

            <button type="submit" class="btn">Lưu thay đổi</button>
        </form>
    </div>

    <div style="display: flex; flex-direction: column; gap: 20px;">
        <% if (isCustomer && c != null) { %>
            <div class="panel">
                <div class="eyebrow">CHƯƠNG TRÌNH THÀNH VIÊN</div>
                <h3 style="margin-bottom: 10px;">Hạng &amp; Điểm tích lũy</h3>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px; font-size: 14px;">
                    <div>
                        <div style="color: var(--text-muted); font-size: 12px;">HẠNG HIỆN TẠI</div>
                        <div style="margin-top: 4px;"><span class="badge badge-info"><%= ValidationUtils.esc(c.getLoyaltyTier()) %></span></div>
                    </div>
                    <div>
                        <div style="color: var(--text-muted); font-size: 12px;">ĐIỂM HIỆN CÓ</div>
                        <div style="font-size: 18px; font-weight: 700; margin-top: 2px;"><%= c.getLoyaltyPoints() %> điểm</div>
                    </div>
                    <div>
                        <div style="color: var(--text-muted); font-size: 12px;">CHI TIÊU NĂM <%= c.getSpendingYear() %></div>
                        <div style="font-weight: 600; margin-top: 2px;"><%= String.format("%,.0f", c.getAnnualSpending()) %> VNĐ</div>
                    </div>
                    <div>
                        <div style="color: var(--text-muted); font-size: 12px;">HẠNG DỰ KIẾN NĂM SAU</div>
                        <div style="margin-top: 4px;"><span class="badge badge-success"><%= ValidationUtils.esc(c.getNextYearTier()) %></span></div>
                    </div>
                </div>
            </div>
        <% } %>

        <div class="panel">
            <div class="eyebrow">BẢO MẬT TÀI KHOẢN</div>
            <h3 style="margin-bottom: 14px;">Đổi mật khẩu</h3>

            <% if (pwSuccess != null) { %><div class="success"><%= ValidationUtils.esc(pwSuccess) %></div><% } %>
            <% if (pwError != null) { %><div class="error"><%= ValidationUtils.esc(pwError) %></div><% } %>

            <form action="<%= ctx %>/profile" method="post">
                <input type="hidden" name="action" value="changePassword">
                <div class="form-row">
                    <label for="curPw">Mật khẩu hiện tại *</label>
                    <input id="curPw" type="password" name="currentPassword" required>
                </div>
                <div class="form-row">
                    <label for="newPw">Mật khẩu mới *</label>
                    <input id="newPw" type="password" name="newPassword" placeholder="Ít nhất 6 ký tự" required>
                </div>
                <div class="form-row">
                    <label for="confPw">Xác nhận mật khẩu mới *</label>
                    <input id="confPw" type="password" name="confirmPassword" required>
                </div>
                <button type="submit" class="btn btn-secondary">Cập nhật mật khẩu</button>
            </form>
        </div>
    </div>
</div>

<% if (isInternal) { %>
    <jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
<% } else { %>
    <jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
<% } %>
