<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.Booking, model.Customer, model.LoyaltyTransaction, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />

<%
    String ctx = request.getContextPath();
    List<Customer> customers = (List<Customer>) request.getAttribute("customers");
    String keyword = ValidationUtils.esc((String) request.getAttribute("keyword"));
    String selectedTier = (String) request.getAttribute("selectedTier");
    Integer minPoints = (Integer) request.getAttribute("minPoints");
    Customer detailCustomer = (Customer) request.getAttribute("detailCustomer");
    List<LoyaltyTransaction> detailLoyaltyTxs = (List<LoyaltyTransaction>) request.getAttribute("detailLoyaltyTxs");
    List<Booking> detailBookings = (List<Booking>) request.getAttribute("detailBookings");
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
            <input type="number" name="minPoints" value='<%= minPoints != null ? minPoints : "" %>' min="0" placeholder="Điểm tích lũy &ge;" style="width: 145px;">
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
                            <a class="btn btn-outline btn-sm" href="<%= ctx %>/staff/customers?detailId=<%= c.getCustomerId() %>">Chi tiết</a>
                            <button type="button" class="btn btn-outline btn-sm"
                                    data-id="<%= c.getCustomerId() %>"
                                    data-name="<%= ValidationUtils.esc(c.getFullName()) %>"
                                    data-phone="<%= ValidationUtils.esc(c.getPhone()) %>"
                                    data-email="<%= ValidationUtils.esc(c.getEmail()) %>"
                                    data-dob="<%= dobStr %>"
                                    data-gender="<%= ValidationUtils.esc(c.getGender()) %>"
                                    data-idnum="<%= ValidationUtils.esc(c.getIdNumber()) %>"
                                    data-addr="<%= ValidationUtils.esc(c.getAddress()) %>"
                                    onclick="openEditCustomerModal(this)">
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
function openEditCustomerModal(btn) {
    var d = btn.dataset;
    document.getElementById('editCustId').value = d.id || '';
    document.getElementById('editCustIdLabel').textContent = d.id || '';
    document.getElementById('editCustName').value = d.name || '';
    document.getElementById('editCustPhone').value = d.phone || '';
    document.getElementById('editCustEmail').value = d.email || '';
    document.getElementById('editCustDob').value = d.dob || '';
    document.getElementById('editCustGender').value = d.gender || '';
    document.getElementById('editCustIdNum').value = d.idnum || '';
    document.getElementById('editCustAddr').value = d.addr || '';
    openModal('editCustomerModal');
}
</script>

<% if (detailCustomer != null) { %>
<div id="customerDetailModal" class="bt-modal-backdrop open">
    <div class="bt-modal" style="max-width: 760px;">
        <div class="bt-modal-header">
            <h3>Chi tiết Khách hàng #<%= detailCustomer.getCustomerId() %> · <%= ValidationUtils.esc(detailCustomer.getFullName()) %></h3>
            <a class="bt-modal-close" href="<%= ctx %>/staff/customers" style="text-decoration:none;">&times;</a>
        </div>
        <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px; max-height:75vh; overflow-y:auto;">
            <div style="display:grid; grid-template-columns:1fr 1fr; gap:10px; font-size:13.5px; margin-bottom:14px;">
                <div><strong>SĐT:</strong> <%= ValidationUtils.esc(detailCustomer.getPhone()) %></div>
                <div><strong>Email:</strong> <%= detailCustomer.getEmail() != null ? ValidationUtils.esc(detailCustomer.getEmail()) : "—" %></div>
                <div><strong>CCCD/CMND:</strong> <%= detailCustomer.getIdNumber() != null ? ValidationUtils.esc(detailCustomer.getIdNumber()) : "—" %></div>
                <div><strong>Ngày sinh / Giới tính:</strong> <%= detailCustomer.getDob() != null ? detailCustomer.getDob() : "—" %> · <%= detailCustomer.getGender() != null ? ValidationUtils.esc(detailCustomer.getGender()) : "—" %></div>
                <div><strong>Địa chỉ:</strong> <%= detailCustomer.getAddress() != null ? ValidationUtils.esc(detailCustomer.getAddress()) : "—" %></div>
                <div><strong>Hồ sơ:</strong> <%= detailCustomer.getUserId() != null ? ("Tài khoản #" + detailCustomer.getUserId()) : "Khách tại quầy (Walk-in)" %></div>
                <div><strong>Hạng hiện tại:</strong> <span class="badge badge-info"><%= ValidationUtils.esc(detailCustomer.getLoyaltyTier()) %></span> · <strong>Hạng năm tới:</strong> <span class="badge badge-success"><%= ValidationUtils.esc(detailCustomer.getNextYearTier()) %></span></div>
                <div><strong>Điểm hiện có:</strong> <strong><%= detailCustomer.getLoyaltyPoints() %> điểm</strong> · <strong>Chi tiêu năm <%= detailCustomer.getSpendingYear() %>:</strong> <%= String.format("%,.0f", detailCustomer.getAnnualSpending()) %>₫</div>
            </div>
            <h4 style="margin:12px 0 8px;">Lịch sử tích điểm &amp; đổi điểm</h4>
            <table class="bt-table">
                <thead><tr><th>Loại</th><th>Điểm</th><th>Mô tả</th><th>Thời gian</th></tr></thead>
                <tbody>
                <% if (detailLoyaltyTxs != null && !detailLoyaltyTxs.isEmpty()) {
                    for (LoyaltyTransaction lt : detailLoyaltyTxs) { %>
                    <tr>
                        <td><strong><%= ValidationUtils.esc(lt.getTransactionType()) %></strong></td>
                        <td><%= lt.getPointsChange() >= 0 ? ("+" + lt.getPointsChange()) : lt.getPointsChange() %></td>
                        <td><%= lt.getDescription() != null ? ValidationUtils.esc(lt.getDescription()) : "—" %></td>
                        <td><%= lt.getCreatedAt() %></td>
                    </tr>
                <%  }
                   } else { %>
                    <tr><td colspan="4" style="text-align:center; color:var(--text-muted);">Chưa có giao dịch điểm thưởng.</td></tr>
                <% } %>
                </tbody>
            </table>
            <h4 style="margin:16px 0 8px;">Đơn đặt phòng gần đây</h4>
            <table class="bt-table">
                <thead><tr><th>Mã đơn</th><th>Loại phòng</th><th>Nhận – Trả</th><th>Tổng tiền</th><th>Trạng thái</th></tr></thead>
                <tbody>
                <% if (detailBookings != null && !detailBookings.isEmpty()) {
                    for (Booking bk : detailBookings) { %>
                    <tr>
                        <td><strong><%= ValidationUtils.esc(bk.getBookingCode()) %></strong></td>
                        <td><%= ValidationUtils.esc(bk.getRoomTypeName()) %> (&times;<%= bk.getRoomQuantity() %>)</td>
                        <td><%= bk.getCheckInDate() %> &rarr; <%= bk.getCheckOutDate() %></td>
                        <td><%= String.format("%,.0f", bk.getEstimatedTotal()) %>₫</td>
                        <td><span class="badge badge-info"><%= ValidationUtils.esc(bk.getStatus()) %></span></td>
                    </tr>
                <%  }
                   } else { %>
                    <tr><td colspan="5" style="text-align:center; color:var(--text-muted);">Chưa có đơn đặt phòng nào.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
        <div class="bt-modal-footer">
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/staff/customers">Đóng</a>
        </div>
    </div>
</div>
<% } %>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
