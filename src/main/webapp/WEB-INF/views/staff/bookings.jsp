<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.Booking, model.Customer, model.RoomType, utils.AppConstants, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />

<%
    String ctx = request.getContextPath();
    List<Booking> bookings = (List<Booking>) request.getAttribute("bookings");
    List<Customer> customers = (List<Customer>) request.getAttribute("customers");
    List<RoomType> roomTypes = (List<RoomType>) request.getAttribute("roomTypes");

    String keyword = ValidationUtils.esc((String) request.getAttribute("keyword"));
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    String selectedSource = (String) request.getAttribute("selectedSource");
    String checkInFrom = (String) request.getAttribute("checkInFrom");
    String checkInTo = (String) request.getAttribute("checkInTo");
    String todayDate = (String) request.getAttribute("todayDate");
    String tomorrowDate = (String) request.getAttribute("tomorrowDate");
    Integer preselectedCustomerId = (Integer) request.getAttribute("preselectedCustomerId");
    boolean openWalkIn = Boolean.TRUE.equals(request.getAttribute("openWalkInModal"));

    String error = (String) request.getAttribute("ERROR");
    String success = (String) request.getAttribute("SUCCESS");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">VẬN HÀNH LỄ TÂN</div>
        <h2>Quản lý Đơn đặt phòng</h2>
        <p class="page-subtitle">Duyệt / từ chối đơn trực tuyến (Pending 15 phút), tạo đơn cho khách đến trực tiếp tại quầy (Walk-in).</p>
    </div>
    <button type="button" class="btn" onclick="openModal('walkInModal')">+ Tạo đơn tại quầy (Walk-in)</button>
</div>

<% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<div class="panel">
    <div class="toolbar">
        <form class="filter-form" action="<%= ctx %>/staff/bookings" method="get">
            <input type="text" name="keyword" value="<%= keyword %>" placeholder="Mã đơn, tên khách, SĐT..." style="min-width: 200px;">
            <select name="status">
                <option value="">Tất cả trạng thái</option>
                <option value="Pending" <%= "Pending".equals(selectedStatus) ? "selected" : "" %>>Pending</option>
                <option value="Confirmed" <%= "Confirmed".equals(selectedStatus) ? "selected" : "" %>>Confirmed</option>
                <option value="CheckedIn" <%= "CheckedIn".equals(selectedStatus) ? "selected" : "" %>>CheckedIn</option>
                <option value="Completed" <%= "Completed".equals(selectedStatus) ? "selected" : "" %>>Completed</option>
                <option value="Cancelled" <%= "Cancelled".equals(selectedStatus) ? "selected" : "" %>>Cancelled</option>
                <option value="Rejected" <%= "Rejected".equals(selectedStatus) ? "selected" : "" %>>Rejected</option>
                <option value="Expired" <%= "Expired".equals(selectedStatus) ? "selected" : "" %>>Expired</option>
                <option value="NoShow" <%= "NoShow".equals(selectedStatus) ? "selected" : "" %>>NoShow</option>
            </select>
            <select name="source">
                <option value="">Tất cả nguồn</option>
                <option value="Online" <%= "Online".equals(selectedSource) ? "selected" : "" %>>Online</option>
                <option value="WalkIn" <%= "WalkIn".equals(selectedSource) ? "selected" : "" %>>WalkIn</option>
            </select>
            <input type="date" name="checkInFrom" value="<%= checkInFrom %>" title="Nhận phòng từ ngày">
            <input type="date" name="checkInTo" value="<%= checkInTo %>" title="Nhận phòng đến ngày">
            <button type="submit" class="btn btn-sm">Lọc đơn</button>
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/staff/bookings">Đặt lại</a>
        </form>
        <div style="font-size: 13px; color: var(--text-muted);">Tổng: <strong><%= bookings != null ? bookings.size() : 0 %></strong> đơn</div>
    </div>

    <div class="table-wrap">
        <table class="bt-table">
            <thead>
                <tr>
                    <th>Mã đơn / Nguồn</th>
                    <th>Khách hàng</th>
                    <th>Loại phòng &amp; SL</th>
                    <th>Nhận – Trả phòng</th>
                    <th>Tổng / Cọc 20%</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
            <% if (bookings != null && !bookings.isEmpty()) {
                for (Booking b : bookings) {
                    String st = b.getStatus();
                    String badgeCls = "Confirmed".equals(st) || "Completed".equals(st) ? "badge-success"
                            : ("Pending".equals(st) ? "badge-warning"
                            : ("CheckedIn".equals(st) ? "badge-info" : "badge-danger"));
                    boolean isPending = AppConstants.BOOKING_PENDING.equals(st);
                    boolean canCancel = isPending || AppConstants.BOOKING_CONFIRMED.equals(st);
            %>
                <tr>
                    <td>
                        <strong><%= ValidationUtils.esc(b.getBookingCode()) %></strong>
                        <div style="font-size: 12px; color: var(--text-muted);"><%= ValidationUtils.esc(b.getBookingSource()) %></div>
                    </td>
                    <td>
                        <div style="font-weight: 600;"><%= ValidationUtils.esc(b.getCustomerName()) %></div>
                        <div style="font-size: 12px; color: var(--text-muted);"><%= ValidationUtils.esc(b.getCustomerPhone()) %></div>
                    </td>
                    <td>
                        <div><%= ValidationUtils.esc(b.getRoomTypeName()) %></div>
                        <div style="font-size: 12px; color: var(--text-muted);"><%= b.getRoomQuantity() %> phòng · <%= b.getGuestCount() %> khách</div>
                        <% if (b.getAssignedRooms() != null && !b.getAssignedRooms().isEmpty()) { %>
                            <div style="margin-top: 4px;"><span class="badge badge-info">Phòng: <%= ValidationUtils.esc(b.getAssignedRooms()) %></span></div>
                        <% } else if (isPending || AppConstants.BOOKING_CONFIRMED.equals(st)) { %>
                            <div style="font-size: 11.5px; color: var(--text-muted); margin-top: 2px;">Chưa phân phòng cụ thể</div>
                        <% } %>
                    </td>
                    <td>
                        <div><%= b.getCheckInDate() %> &rarr; <%= b.getCheckOutDate() %></div>
                        <% if (isPending && b.getHoldExpiresAt() != null) { %>
                            <div style="font-size: 11.5px; color: var(--warning-text);">Giữ đến: <%= b.getHoldExpiresAt().toString().substring(0, 16) %></div>
                        <% } %>
                    </td>
                    <td>
                        <div><strong><%= String.format("%,.0f", b.getEstimatedTotal()) %>₫</strong></div>
                        <div style="font-size: 12px; color: var(--text-muted);">Cọc: <%= String.format("%,.0f", b.getRequiredDeposit()) %>₫ (Đã: <%= String.format("%,.0f", b.getPaidDeposit()) %>₫)</div>
                    </td>
                    <td><span class="badge <%= badgeCls %>"><%= ValidationUtils.esc(st) %></span></td>
                    <td>
                        <div style="display: flex; gap: 6px; flex-wrap: wrap;">
                            <button type="button" class="btn btn-outline btn-sm"
                                    data-code="<%= ValidationUtils.esc(b.getBookingCode()) %>"
                                    data-status="<%= ValidationUtils.esc(st) %>"
                                    data-source="<%= ValidationUtils.esc(b.getBookingSource()) %>"
                                    data-customer="<%= ValidationUtils.esc(b.getCustomerName()) %> · <%= ValidationUtils.esc(b.getCustomerPhone()) %>"
                                    data-roomtype="<%= ValidationUtils.esc(b.getRoomTypeName()) %> (<%= b.getRoomQuantity() %> phòng · <%= b.getGuestCount() %> khách)"
                                    data-assigned="<%= ValidationUtils.esc(b.getAssignedRooms()) %>"
                                    data-dates="<%= b.getCheckInDate() %> → <%= b.getCheckOutDate() %>"
                                    data-money="<%= String.format("%,.0f", b.getEstimatedTotal()) %>₫ (Cọc: <%= String.format("%,.0f", b.getRequiredDeposit()) %>₫ · Đã: <%= String.format("%,.0f", b.getPaidDeposit()) %>₫)"
                                    data-requests="<%= ValidationUtils.esc(b.getSpecialRequests()) %>"
                                    data-cancel="<%= ValidationUtils.esc(b.getCancelReason()) %>"
                                    onclick="openBookingDetailModal(this)">
                                Chi tiết
                            </button>
                            <% if (isPending) { %>
                                <form action="<%= ctx %>/staff/bookings" method="post" style="display:inline;">
                                    <input type="hidden" name="action" value="confirm">
                                    <input type="hidden" name="bookingId" value="<%= b.getBookingId() %>">
                                    <button type="submit" class="btn btn-sm">Xác nhận</button>
                                </form>
                                <button type="button" class="btn btn-danger btn-sm"
                                        onclick='openReasonModal("reject", <%= b.getBookingId() %>, "<%= ValidationUtils.esc(b.getBookingCode()) %>")'>
                                    Từ chối
                                </button>
                            <% } %>
                            <% if (canCancel) { %>
                                <button type="button" class="btn btn-outline btn-sm"
                                        onclick='openReasonModal("cancel", <%= b.getBookingId() %>, "<%= ValidationUtils.esc(b.getBookingCode()) %>")'>
                                    Hủy
                                </button>
                            <% } %>
                            <% if (AppConstants.BOOKING_CONFIRMED.equals(st)) { %>
                                <a class="btn btn-secondary btn-sm" href="<%= ctx %>/staff/stays">Nhận phòng</a>
                            <% } %>
                        </div>
                    </td>
                </tr>
            <%  }
               } else { %>
                <tr><td colspan="7" style="text-align: center; color: var(--text-muted); padding: 24px;">Không có đơn đặt phòng phù hợp.</td></tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>

<!-- Modal Tao don dat phong tai quay -->
<div id="walkInModal" class='bt-modal-backdrop <%= openWalkIn ? "open" : "" %>'>
    <div class="bt-modal" style="max-width: 620px;">
        <div class="bt-modal-header">
            <h3>Tạo đơn đặt phòng tại quầy (Walk-in)</h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('walkInModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/staff/bookings" method="post" onsubmit="return validateDateRange('wiCheckIn', 'wiCheckOut', 'wiDateErr');">
            <input type="hidden" name="action" value="createWalkIn">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px; max-height: 75vh; overflow-y: auto;">
                <div class="form-row">
                    <label>Hình thức khách hàng</label>
                    <select name="customerMode" id="wiCustMode" onchange="toggleWalkInCustMode()">
                        <option value="existing">Chọn khách hàng đã có hồ sơ</option>
                        <option value="new">Tạo nhanh khách hàng mới tại quầy</option>
                    </select>
                </div>

                <div id="wiExistingBox" class="form-row">
                    <label>Khách hàng *</label>
                    <select name="customerId">
                        <% if (customers != null) {
                            for (Customer c : customers) {
                                boolean sel = preselectedCustomerId != null && preselectedCustomerId.intValue() == c.getCustomerId(); %>
                                <option value="<%= c.getCustomerId() %>" <%= sel ? "selected" : "" %>>
                                    #<%= c.getCustomerId() %> — <%= ValidationUtils.esc(c.getFullName()) %> (<%= ValidationUtils.esc(c.getPhone()) %>) [<%= ValidationUtils.esc(c.getLoyaltyTier()) %>]
                                </option>
                        <%  }
                           } %>
                    </select>
                </div>

                <div id="wiNewBox" style="display:none; padding: 12px; background: var(--bg-warm-tint); border-radius: var(--radius-sm); margin-bottom: 14px;">
                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 10px;">
                        <div class="form-row" style="margin-bottom: 8px;">
                            <label>Họ tên khách mới *</label>
                            <input type="text" name="newFullName" id="wiNewName">
                        </div>
                        <div class="form-row" style="margin-bottom: 8px;">
                            <label>Số điện thoại *</label>
                            <input type="text" name="newPhone" id="wiNewPhone" placeholder="0912345678">
                        </div>
                    </div>
                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 10px;">
                        <div class="form-row" style="margin-bottom: 0;">
                            <label>CCCD / CMND</label>
                            <input type="text" name="newIdNumber">
                        </div>
                        <div class="form-row" style="margin-bottom: 0;">
                            <label>Email</label>
                            <input type="email" name="newEmail">
                        </div>
                    </div>
                </div>

                <div class="form-row">
                    <label>Loại phòng *</label>
                    <select name="roomTypeId" required>
                        <% if (roomTypes != null) {
                            for (RoomType rt : roomTypes) { %>
                                <option value="<%= rt.getRoomTypeId() %>">
                                    <%= ValidationUtils.esc(rt.getTypeCode()) %> — <%= ValidationUtils.esc(rt.getTypeName()) %> (<%= String.format("%,.0f", rt.getBasePrice()) %>₫/đêm · <%= rt.getStandardCapacity() %> khách)
                                </option>
                        <%  }
                           } %>
                    </select>
                </div>

                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Ngày nhận phòng *</label>
                        <input id="wiCheckIn" type="date" name="checkIn" value="<%= todayDate %>" required>
                    </div>
                    <div class="form-row">
                        <label>Ngày trả phòng *</label>
                        <input id="wiCheckOut" type="date" name="checkOut" value="<%= tomorrowDate %>" required>
                    </div>
                </div>

                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Số lượng phòng *</label>
                        <input type="number" name="roomQty" min="1" value="1" required>
                    </div>
                    <div class="form-row">
                        <label>Số lượng khách *</label>
                        <input type="number" name="guests" min="1" value="2" required>
                    </div>
                </div>

                <div class="form-row" style="margin-bottom: 0;">
                    <label>Ghi chú / Yêu cầu</label>
                    <input type="text" name="specialRequests" placeholder="Khách đặt trực tiếp tại quầy...">
                </div>
                <div id="wiDateErr" class="error" style="display:none; margin-top: 10px;"></div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('walkInModal')">Đóng</button>
                <button type="submit" class="btn btn-sm">Tạo đơn (Confirmed)</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Ly do tu choi / huy don -->
<div id="reasonModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3 id="reasonModalTitle">Lý do</h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('reasonModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/staff/bookings" method="post">
            <input type="hidden" name="action" id="reasonAction">
            <input type="hidden" name="bookingId" id="reasonBookingId">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div class="form-row">
                    <label>Nhập lý do xử lý đơn <span id="reasonBookingCode"></span></label>
                    <input type="text" name="reason" id="reasonInput" required>
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('reasonModal')">Đóng</button>
                <button type="submit" class="btn btn-danger btn-sm">Xác nhận</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Chi tiet don dat phong -->
<div id="bookingDetailModal" class="bt-modal-backdrop">
    <div class="bt-modal" style="max-width: 560px;">
        <div class="bt-modal-header">
            <h3>Chi tiết đơn <span id="dtCode"></span></h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('bookingDetailModal')">&times;</button>
        </div>
        <div class="bt-modal-body" style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px 16px; font-size: 13.5px;">
            <div>
                <div style="color: var(--text-muted); font-size: 11px;">TRẠNG THÁI / NGUỒN</div>
                <strong id="dtStatusSource"></strong>
            </div>
            <div>
                <div style="color: var(--text-muted); font-size: 11px;">KHÁCH HÀNG</div>
                <strong id="dtCustomer"></strong>
            </div>
            <div>
                <div style="color: var(--text-muted); font-size: 11px;">LOẠI PHÒNG &amp; SỐ LƯỢNG</div>
                <strong id="dtRoomType"></strong>
            </div>
            <div>
                <div style="color: var(--text-muted); font-size: 11px;">PHÒNG THỰC TẾ ĐƯỢC PHÂN</div>
                <strong id="dtAssignedRooms"></strong>
            </div>
            <div>
                <div style="color: var(--text-muted); font-size: 11px;">NHẬN – TRẢ PHÒNG</div>
                <strong id="dtDates"></strong>
            </div>
            <div>
                <div style="color: var(--text-muted); font-size: 11px;">TỔNG DỰ KIẾN / CỌC</div>
                <strong id="dtMoney"></strong>
            </div>
            <div style="grid-column: 1 / -1;">
                <div style="color: var(--text-muted); font-size: 11px;">YÊU CẦU BỔ SUNG</div>
                <div id="dtRequests" style="margin-top: 2px;"></div>
            </div>
            <div id="dtCancelBox" style="grid-column: 1 / -1; display:none; padding: 10px; background: var(--danger-bg); color: var(--danger-text); border-radius: var(--radius-sm);">
                <strong>Lý do từ chối / hủy:</strong> <span id="dtCancelReason"></span>
            </div>
        </div>
        <div class="bt-modal-footer">
            <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('bookingDetailModal')">Đóng</button>
        </div>
    </div>
</div>

<script>
function openBookingDetailModal(btn) {
    var d = btn.dataset;
    document.getElementById('dtCode').textContent = d.code || '';
    document.getElementById('dtStatusSource').textContent = (d.status || '') + ' (' + (d.source || '') + ')';
    document.getElementById('dtCustomer').textContent = d.customer || '';
    document.getElementById('dtRoomType').textContent = d.roomtype || '';
    document.getElementById('dtAssignedRooms').textContent = d.assigned ? ('Phòng ' + d.assigned) : 'Chưa phân phòng (đặt theo hạng phòng, phân phòng khi nhận phòng)';
    document.getElementById('dtDates').textContent = d.dates || '';
    document.getElementById('dtMoney').textContent = d.money || '';
    document.getElementById('dtRequests').textContent = d.requests || 'Không có';
    var cancelBox = document.getElementById('dtCancelBox');
    if (d.cancel) {
        document.getElementById('dtCancelReason').textContent = d.cancel;
        cancelBox.style.display = 'block';
    } else {
        cancelBox.style.display = 'none';
    }
    openModal('bookingDetailModal');
}
function toggleWalkInCustMode() {
    var mode = document.getElementById('wiCustMode').value;
    var existingBox = document.getElementById('wiExistingBox');
    var newBox = document.getElementById('wiNewBox');
    var isNew = (mode === 'new');
    existingBox.style.display = isNew ? 'none' : 'flex';
    newBox.style.display = isNew ? 'block' : 'none';
    document.getElementById('wiNewName').required = isNew;
    document.getElementById('wiNewPhone').required = isNew;
}
function openReasonModal(action, bookingId, code) {
    document.getElementById('reasonAction').value = action;
    document.getElementById('reasonBookingId').value = bookingId;
    document.getElementById('reasonBookingCode').textContent = code;
    document.getElementById('reasonModalTitle').textContent = action === 'reject' ? ('Từ chối đơn ' + code) : ('Hủy đơn ' + code);
    document.getElementById('reasonInput').value = action === 'reject' ? 'Hết phòng hoặc không đạt điều kiện xác nhận' : 'Hủy theo yêu cầu';
    openModal('reasonModal');
}
</script>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
