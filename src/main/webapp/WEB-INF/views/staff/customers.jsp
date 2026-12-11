<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.Customer, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />

<%
    String ctx = request.getContextPath();
    List<Customer> customers = (List<Customer>) request.getAttribute("customers");
    String keyword = ValidationUtils.esc((String) request.getAttribute("keyword"));
    String selectedTier = (String) request.getAttribute("selectedTier");
    String error = (String) request.getAttribute("ERROR");
    String success = (String) request.getAttribute("SUCCESS");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">HỒ SƠ LƯU TRÚ</div>
        <h2>Quản lý Khách hàng</h2>
        <p class="page-subtitle">Tìm kiếm hồ sơ khách hàng, tạo hồ sơ cho khách đến trực tiếp tại quầy và cập nhật thông tin.</p>
    </div>
    <button type="button" class="btn" onclick="openModal('createCustomerModal')">+ Tạo hồ sơ khách tại quầy</button>
</div>

<% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<div class="panel">
    <div class="toolbar">
        <form class="filter-form" action="<%= ctx %>/staff/customers" method="get">
            <input type="text" name="keyword" value="<%= keyword %>" placeholder="Tìm mã KH, họ tên, SĐT, CCCD..." style="min-width: 260px;">
            <select name="tier">
                <option value="">Tất cả hạng thành viên</option>
                <option value="Member" <%= "Member".equals(selectedTier) ? "selected" : "" %>>Member</option>
                <option value="Silver" <%= "Silver".equals(selectedTier) ? "selected" : "" %>>Silver</option>
                <option value="Gold" <%= "Gold".equals(selectedTier) ? "selected" : "" %>>Gold</option>
                <option value="Platinum" <%= "Platinum".equals(selectedTier) ? "selected" : "" %>>Platinum</option>
            </select>
            <button type="submit" class="btn btn-sm">Tìm kiếm</button>
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/staff/customers">Đặt lại</a>
        </form>
        <div style="font-size: 13px; color: var(--text-muted);">Tổng: <strong><%= customers != null ? customers.size() : 0 %></strong> khách hàng</div>
    </div>

    <div class="table-wrap">
        <table class="bt-table">
            <thead>
                <tr>
                    <th>Mã KH</th>
                    <th>Họ và tên</th>
                    <th>Liên hệ</th>
                    <th>Giấy tờ tùy thân</th>
                    <th>Hạng &amp; Điểm</th>
                    <th>Loại hồ sơ</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
            <% if (customers != null && !customers.isEmpty()) {
                for (Customer c : customers) {
                    String dobStr = c.getDob() != null ? c.getDob().toString() : "";
            %>
                <tr>
                    <td><strong>#<%= c.getCustomerId() %></strong></td>
                    <td>
                        <div style="font-weight: 600;"><%= ValidationUtils.esc(c.getFullName()) %></div>
                        <div style="font-size: 12px; color: var(--text-muted);">
                            <%= c.getGender() != null ? ValidationUtils.esc(c.getGender()) : "" %>
                            <%= !dobStr.isEmpty() ? (" · " + dobStr) : "" %>
                        </div>
                    </td>
                    <td>
                        <div><strong><%= ValidationUtils.esc(c.getPhone()) %></strong></div>
                        <div style="font-size: 12px; color: var(--text-muted);"><%= c.getEmail() != null ? ValidationUtils.esc(c.getEmail()) : "—" %></div>
                    </td>
                    <td>
                        <div><%= c.getIdNumber() != null ? ValidationUtils.esc(c.getIdNumber()) : "—" %></div>
                        <div style="font-size: 12px; color: var(--text-muted);"><%= c.getAddress() != null ? ValidationUtils.esc(c.getAddress()) : "" %></div>
                    </td>
                    <td>
                        <span class="badge badge-info"><%= ValidationUtils.esc(c.getLoyaltyTier()) %></span>
                        <div style="font-size: 12px; color: var(--text-muted); margin-top: 2px;"><%= c.getLoyaltyPoints() %> điểm · <%= String.format("%,.0f", c.getAnnualSpending()) %>₫</div>
                    </td>
                    <td>
                        <span class='badge <%= c.getUserId() != null ? "badge-success" : "badge-warning" %>'>
                            <%= c.getUserId() != null ? "Có tài khoản" : "Tại quầy (Walk-in)" %>
                        </span>
                    </td>
                    <td>
                        <div style="display: flex; gap: 6px; flex-wrap: wrap;">
                            <button type="button" class="btn btn-outline btn-sm"
                                    onclick='openEditCustomerModal(<%= c.getCustomerId() %>, "<%= ValidationUtils.esc(c.getFullName()) %>", "<%= ValidationUtils.esc(c.getPhone()) %>", "<%= ValidationUtils.esc(c.getEmail()) %>", "<%= dobStr %>", "<%= ValidationUtils.esc(c.getGender()) %>", "<%= ValidationUtils.esc(c.getIdNumber()) %>", "<%= ValidationUtils.esc(c.getAddress()) %>")'>
                                Sửa
                            </button>
                            <a class="btn btn-secondary btn-sm" href="<%= ctx %>/staff/bookings?action=walkin&customerId=<%= c.getCustomerId() %>">
                                Đặt phòng
                            </a>
                        </div>
                    </td>
                </tr>
            <%  }
               } else { %>
                <tr><td colspan="7" style="text-align: center; color: var(--text-muted); padding: 24px;">Không tìm thấy khách hàng phù hợp.</td></tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>

<!-- Modal Tao ho so khach tai quay -->
<div id="createCustomerModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3>Tạo hồ sơ khách hàng tại quầy</h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('createCustomerModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/staff/customers" method="post">
            <input type="hidden" name="action" value="create">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div class="form-row">
                    <label>Họ và tên *</label>
                    <input type="text" name="fullName" required>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Số điện thoại *</label>
                        <input type="text" name="phone" placeholder="0912345678" required>
                    </div>
                    <div class="form-row">
                        <label>Email</label>
                        <input type="email" name="email" placeholder="khach@example.com">
                    </div>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Ngày sinh</label>
                        <input type="date" name="dob">
                    </div>
                    <div class="form-row">
                        <label>Giới tính</label>
                        <select name="gender">
                            <option value="">-- Chọn --</option>
                            <option value="Nam">Nam</option>
                            <option value="Nữ">Nữ</option>
                            <option value="Khác">Khác</option>
                        </select>
                    </div>
                </div>
                <div class="form-row">
                    <label>Số CCCD / CMND / Hộ chiếu</label>
                    <input type="text" name="idNumber" placeholder="079098001234">
                </div>
                <div class="form-row">
                    <label>Địa chỉ</label>
                    <input type="text" name="address">
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('createCustomerModal')">Hủy</button>
                <button type="submit" class="btn btn-sm">Tạo hồ sơ</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Sua ho so khach -->
<div id="editCustomerModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3>Cập nhật hồ sơ khách hàng #<span id="editCustIdLabel"></span></h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('editCustomerModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/staff/customers" method="post">
            <input type="hidden" name="action" value="update">
            <input type="hidden" name="customerId" id="editCustId">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div class="form-row">
                    <label>Họ và tên *</label>
                    <input type="text" name="fullName" id="editCustName" required>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Số điện thoại *</label>
                        <input type="text" name="phone" id="editCustPhone" required>
                    </div>
                    <div class="form-row">
                        <label>Email</label>
                        <input type="email" name="email" id="editCustEmail">
                    </div>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Ngày sinh</label>
                        <input type="date" name="dob" id="editCustDob">
                    </div>
                    <div class="form-row">
                        <label>Giới tính</label>
                        <select name="gender" id="editCustGender">
                            <option value="">-- Chọn --</option>
                            <option value="Nam">Nam</option>
                            <option value="Nữ">Nữ</option>
                            <option value="Khác">Khác</option>
                        </select>
                    </div>
                </div>
                <div class="form-row">
                    <label>Số CCCD / CMND / Hộ chiếu</label>
                    <input type="text" name="idNumber" id="editCustIdNum">
                </div>
                <div class="form-row">
                    <label>Địa chỉ</label>
                    <input type="text" name="address" id="editCustAddr">
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('editCustomerModal')">Đóng</button>
                <button type="submit" class="btn btn-sm">Lưu thay đổi</button>
            </div>
        </form>
    </div>
</div>

<script>
function openEditCustomerModal(id, name, phone, email, dob, gender, idNum, addr) {
    document.getElementById('editCustId').value = id;
    document.getElementById('editCustIdLabel').textContent = id;
    document.getElementById('editCustName').value = name;
    document.getElementById('editCustPhone').value = phone;
    document.getElementById('editCustEmail').value = email || '';
    document.getElementById('editCustDob').value = dob || '';
    document.getElementById('editCustGender').value = gender || '';
    document.getElementById('editCustIdNum').value = idNum || '';
    document.getElementById('editCustAddr').value = addr || '';
    openModal('editCustomerModal');
}
</script>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
