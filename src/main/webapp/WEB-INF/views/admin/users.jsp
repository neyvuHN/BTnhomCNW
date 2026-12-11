<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.User, utils.AppConstants, utils.AuthUtils, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />

<%
    String ctx = request.getContextPath();
    User currentAdmin = AuthUtils.getLoginUser(request);
    List<User> users = (List<User>) request.getAttribute("users");
    String keyword = ValidationUtils.esc((String) request.getAttribute("keyword"));
    String selectedRole = (String) request.getAttribute("selectedRole");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    String error = (String) request.getAttribute("ERROR");
    String success = (String) request.getAttribute("SUCCESS");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">QUẢN TRỊ HỆ THỐNG</div>
        <h2>Quản lý Tài khoản &amp; Phân quyền</h2>
        <p class="page-subtitle">Tìm kiếm, tạo mới, phân quyền Customer / Staff / Admin, khóa tài khoản hoặc đặt lại mật khẩu.</p>
    </div>
    <button type="button" class="btn" onclick="openModal('createUserModal')">+ Tạo tài khoản mới</button>
</div>

<% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<div class="panel">
    <div class="toolbar">
        <form class="filter-form" action="<%= ctx %>/admin/users" method="get">
            <input type="text" name="keyword" value="<%= keyword %>" placeholder="Tìm username, họ tên, email, SĐT..." style="min-width: 240px;">
            <select name="role">
                <option value="">Tất cả vai trò</option>
                <option value="Admin" <%= "Admin".equals(selectedRole) ? "selected" : "" %>>Admin</option>
                <option value="Staff" <%= "Staff".equals(selectedRole) ? "selected" : "" %>>Staff</option>
                <option value="Customer" <%= "Customer".equals(selectedRole) ? "selected" : "" %>>Customer</option>
            </select>
            <select name="status">
                <option value="">Tất cả trạng thái</option>
                <option value="Active" <%= "Active".equals(selectedStatus) ? "selected" : "" %>>Active</option>
                <option value="Locked" <%= "Locked".equals(selectedStatus) ? "selected" : "" %>>Locked</option>
            </select>
            <button type="submit" class="btn btn-sm">Tìm kiếm</button>
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/admin/users">Đặt lại</a>
        </form>
        <div style="font-size: 13px; color: var(--text-muted);">Tổng: <strong><%= users != null ? users.size() : 0 %></strong> tài khoản</div>
    </div>

    <div class="table-wrap">
        <table class="bt-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Tên đăng nhập</th>
                    <th>Họ và tên</th>
                    <th>Email / SĐT</th>
                    <th>Vai trò</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
            <% if (users != null && !users.isEmpty()) {
                for (User u : users) {
                    boolean isSelf = currentAdmin != null && currentAdmin.getUserId() == u.getUserId();
                    boolean active = AppConstants.USER_ACTIVE.equalsIgnoreCase(u.getStatus());
            %>
                <tr>
                    <td>#<%= u.getUserId() %></td>
                    <td><strong><%= ValidationUtils.esc(u.getUsername()) %></strong></td>
                    <td><%= ValidationUtils.esc(u.getFullName()) %></td>
                    <td>
                        <div><%= ValidationUtils.esc(u.getEmail()) %></div>
                        <div style="font-size: 12px; color: var(--text-muted);"><%= u.getPhone() != null ? ValidationUtils.esc(u.getPhone()) : "—" %></div>
                    </td>
                    <td>
                        <span class='badge <%= "Admin".equals(u.getRole()) ? "badge-danger" : ("Staff".equals(u.getRole()) ? "badge-info" : "badge-success") %>'>
                            <%= ValidationUtils.esc(u.getRole()) %>
                        </span>
                    </td>
                    <td>
                        <span class='badge <%= active ? "badge-success" : "badge-warning" %>'>
                            <%= active ? "Active" : "Locked" %>
                        </span>
                    </td>
                    <td>
                        <div style="display: flex; gap: 6px; flex-wrap: wrap;">
                            <button type="button" class="btn btn-outline btn-sm"
                                    data-id="<%= u.getUserId() %>"
                                    data-username="<%= ValidationUtils.esc(u.getUsername()) %>"
                                    data-fullname="<%= ValidationUtils.esc(u.getFullName()) %>"
                                    data-email="<%= ValidationUtils.esc(u.getEmail()) %>"
                                    data-phone="<%= ValidationUtils.esc(u.getPhone()) %>"
                                    data-role="<%= ValidationUtils.esc(u.getRole()) %>"
                                    data-status="<%= ValidationUtils.esc(u.getStatus()) %>"
                                    onclick="openEditUserModal(this)">
                                Sửa
                            </button>
                            <button type="button" class="btn btn-secondary btn-sm"
                                    data-id="<%= u.getUserId() %>"
                                    data-username="<%= ValidationUtils.esc(u.getUsername()) %>"
                                    onclick="openResetPwModal(this)">
                                Đặt lại MK
                            </button>
                            <% if (!isSelf) { %>
                                <form action="<%= ctx %>/admin/users" method="post" style="display:inline;">
                                    <input type="hidden" name="action" value="toggleStatus">
                                    <input type="hidden" name="userId" value="<%= u.getUserId() %>">
                                    <button type="submit" class="btn btn-outline btn-sm">
                                        <%= active ? "Khóa" : "Mở khóa" %>
                                    </button>
                                </form>
                                <form action="<%= ctx %>/admin/users" method="post" style="display:inline;"
                                      data-confirm="Xóa tài khoản <%= ValidationUtils.esc(u.getUsername()) %>? Nếu đã có giao dịch, hệ thống sẽ từ chối xóa."
                                      onsubmit="return confirm(this.dataset.confirm);">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="userId" value="<%= u.getUserId() %>">
                                    <button type="submit" class="btn btn-danger btn-sm">Xóa</button>
                                </form>
                            <% } %>
                        </div>
                    </td>
                </tr>
            <%  }
               } else { %>
                <tr>
                    <td colspan="7" style="text-align: center; color: var(--text-muted); padding: 24px;">Không có tài khoản nào phù hợp.</td>
                </tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>

<!-- Modal Tao tai khoan -->
<div id="createUserModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3>Tạo tài khoản mới</h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('createUserModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/admin/users" method="post">
            <input type="hidden" name="action" value="create">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Tên đăng nhập *</label>
                        <input type="text" name="username" required>
                    </div>
                    <div class="form-row">
                        <label>Mật khẩu *</label>
                        <input type="password" name="password" placeholder="Tối thiểu 6 ký tự" required>
                    </div>
                </div>
                <div class="form-row">
                    <label>Họ và tên *</label>
                    <input type="text" name="fullName" required>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Email *</label>
                        <input type="email" name="email" required>
                    </div>
                    <div class="form-row">
                        <label>Số điện thoại</label>
                        <input type="text" name="phone" placeholder="Bắt buộc nếu là Customer">
                    </div>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Vai trò *</label>
                        <select name="role">
                            <option value="Staff">Staff (Lễ tân)</option>
                            <option value="Customer">Customer (Khách hàng)</option>
                            <option value="Admin">Admin (Quản trị)</option>
                        </select>
                    </div>
                    <div class="form-row">
                        <label>Trạng thái</label>
                        <select name="status">
                            <option value="Active">Active</option>
                            <option value="Locked">Locked</option>
                        </select>
                    </div>
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('createUserModal')">Hủy</button>
                <button type="submit" class="btn btn-sm">Tạo tài khoản</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Sua tai khoan -->
<div id="editUserModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3>Cập nhật tài khoản: <span id="editUsernameLabel"></span></h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('editUserModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/admin/users" method="post">
            <input type="hidden" name="action" value="update">
            <input type="hidden" name="userId" id="editUserId">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div class="form-row">
                    <label>Họ và tên *</label>
                    <input type="text" name="fullName" id="editFullName" required>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Email *</label>
                        <input type="email" name="email" id="editEmail" required>
                    </div>
                    <div class="form-row">
                        <label>Số điện thoại</label>
                        <input type="text" name="phone" id="editPhone">
                    </div>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Vai trò *</label>
                        <select name="role" id="editRole">
                            <option value="Customer">Customer</option>
                            <option value="Staff">Staff</option>
                            <option value="Admin">Admin</option>
                        </select>
                    </div>
                    <div class="form-row">
                        <label>Trạng thái *</label>
                        <select name="status" id="editStatus">
                            <option value="Active">Active</option>
                            <option value="Locked">Locked</option>
                        </select>
                    </div>
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('editUserModal')">Đóng</button>
                <button type="submit" class="btn btn-sm">Lưu cập nhật</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Dat lai mat khau -->
<div id="resetPwModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3>Đặt lại mật khẩu: <span id="resetPwUsername"></span></h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('resetPwModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/admin/users" method="post">
            <input type="hidden" name="action" value="resetPassword">
            <input type="hidden" name="userId" id="resetPwUserId">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div class="form-row">
                    <label>Mật khẩu mới *</label>
                    <input type="password" name="newPassword" placeholder="Ít nhất 6 ký tự" required>
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('resetPwModal')">Đóng</button>
                <button type="submit" class="btn btn-sm">Xác nhận đặt lại</button>
            </div>
        </form>
    </div>
</div>

<script>
function openEditUserModal(btn) {
    var d = btn.dataset;
    document.getElementById('editUserId').value = d.id || '';
    document.getElementById('editUsernameLabel').textContent = d.username || '';
    document.getElementById('editFullName').value = d.fullname || '';
    document.getElementById('editEmail').value = d.email || '';
    document.getElementById('editPhone').value = d.phone || '';
    document.getElementById('editRole').value = d.role || 'Customer';
    document.getElementById('editStatus').value = d.status || 'Active';
    openModal('editUserModal');
}
function openResetPwModal(btn) {
    var d = btn.dataset;
    document.getElementById('resetPwUserId').value = d.id || '';
    document.getElementById('resetPwUsername').textContent = d.username || '';
    openModal('resetPwModal');
}
</script>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
