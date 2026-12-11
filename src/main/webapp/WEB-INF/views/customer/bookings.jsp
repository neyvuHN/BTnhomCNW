<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.time.temporal.ChronoUnit, java.time.LocalDate, model.Booking, model.Customer, model.RoomType, utils.AppConstants, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />

<%
    String ctx = request.getContextPath();
    String mode = (String) request.getAttribute("mode");
    String error = (String) request.getAttribute("ERROR");
    String success = (String) request.getAttribute("SUCCESS");
%>

<% if ("new".equals(mode)) {
    String checkIn = (String) request.getAttribute("checkIn");
    String checkOut = (String) request.getAttribute("checkOut");
    int guests = (Integer) request.getAttribute("guests");
    int roomQty = (Integer) request.getAttribute("roomQty");
    Integer selectedRtId = (Integer) request.getAttribute("selectedRoomTypeId");
    List<RoomType> availableRoomTypes = (List<RoomType>) request.getAttribute("availableRoomTypes");
    List<RoomType> allRoomTypes = (List<RoomType>) request.getAttribute("allRoomTypes");
    Customer currentCustomer = (Customer) request.getAttribute("currentCustomer");
    java.util.Map<String, String> policyMap = (java.util.Map<String, String>) request.getAttribute("policyMap");
    double depositRateVal = AppConstants.DEFAULT_DEPOSIT_RATE;
    int holdMinutesVal = AppConstants.DEFAULT_HOLD_MINUTES;
    if (policyMap != null) {
        try { depositRateVal = Double.parseDouble(policyMap.getOrDefault("deposit_rate", "0.20")); } catch (Exception ignored) {}
        try { holdMinutesVal = Integer.parseInt(policyMap.getOrDefault("pending_hold_minutes", "15")); } catch (Exception ignored) {}
    }
    int depositPctVal = (int) Math.round(depositRateVal * 100);
    String defContactName = request.getParameter("contactName") != null ? request.getParameter("contactName") : (currentCustomer != null ? currentCustomer.getFullName() : "");
    String defContactPhone = request.getParameter("contactPhone") != null ? request.getParameter("contactPhone") : (currentCustomer != null ? currentCustomer.getPhone() : "");
    String defContactEmail = request.getParameter("contactEmail") != null ? request.getParameter("contactEmail") : (currentCustomer != null && currentCustomer.getEmail() != null ? currentCustomer.getEmail() : "");
    String defContactIdNo = request.getParameter("contactIdNumber") != null ? request.getParameter("contactIdNumber") : (currentCustomer != null && currentCustomer.getIdNumber() != null ? currentCustomer.getIdNumber() : "");
    long nights = 1;
    try {
        nights = Math.max(1, ChronoUnit.DAYS.between(LocalDate.parse(checkIn), LocalDate.parse(checkOut)));
    } catch (Exception ignored) {}
%>
<div class="page-header">
    <div>
        <div class="eyebrow">ĐẶT PHÒNG TRỰC TUYẾN</div>
        <h2>Xác nhận thông tin đặt phòng</h2>
        <p class="page-subtitle">Đơn đặt phòng sẽ được tạm giữ chỗ trong <strong><%= holdMinutesVal %> phút</strong> với trạng thái Pending để lễ tân kiểm tra &amp; xác nhận.</p>
    </div>
    <a class="btn btn-outline" href="<%= ctx %>/rooms?checkIn=<%= checkIn %>&checkOut=<%= checkOut %>&guests=<%= guests %>&roomQty=<%= roomQty %>">Chọn lại hạng phòng</a>
</div>

<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<div class="split-detail-grid">
    <div class="panel">
        <div class="eyebrow">CHI TIẾT YÊU CẦU ĐẶT PHÒNG</div>
        <h3 style="margin-bottom: 16px;">Thông tin lưu trú</h3>

        <form action="<%= ctx %>/customer/bookings" method="post" onsubmit="return validateDateRange('bkCheckIn', 'bkCheckOut', 'bkDateErr');">
            <input type="hidden" name="action" value="create">

            <div class="form-row">
                <label for="bkRoomType">Loại phòng *</label>
                <select id="bkRoomType" name="roomTypeId" required onchange="recalcBookingSummary()">
                    <% if (allRoomTypes != null) {
                        for (RoomType rt : allRoomTypes) {
                            int availCount = 0;
                            if (availableRoomTypes != null) {
                                for (RoomType art : availableRoomTypes) {
                                    if (art.getRoomTypeId() == rt.getRoomTypeId()) {
                                        availCount = art.getAvailableCount();
                                        break;
                                    }
                                }
                            }
                            boolean sel = selectedRtId != null && selectedRtId.intValue() == rt.getRoomTypeId();
                    %>
                        <option value="<%= rt.getRoomTypeId() %>"
                                data-price="<%= (long) rt.getBasePrice() %>"
                                data-cap="<%= rt.getStandardCapacity() %>"
                                data-avail="<%= availCount %>"
                                <%= sel ? "selected" : "" %>>
                            <%= ValidationUtils.esc(rt.getTypeName()) %> — <%= String.format("%,.0f", rt.getBasePrice()) %>₫/đêm (Tối đa <%= rt.getStandardCapacity() %> khách/phòng<%= availCount > 0 ? ", còn " + availCount + " phòng" : "" %>)
                        </option>
                    <%  }
                       } %>
                </select>
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                <div class="form-row">
                    <label for="bkCheckIn">Ngày nhận phòng *</label>
                    <input id="bkCheckIn" type="date" name="checkIn" value="<%= checkIn %>" required onchange="recalcBookingSummary()">
                </div>
                <div class="form-row">
                    <label for="bkCheckOut">Ngày trả phòng *</label>
                    <input id="bkCheckOut" type="date" name="checkOut" value="<%= checkOut %>" required onchange="recalcBookingSummary()">
                </div>
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                <div class="form-row">
                    <label for="bkRoomQty">Số lượng phòng *</label>
                    <input id="bkRoomQty" type="number" name="roomQty" min="1" max="20" value="<%= roomQty %>" required onchange="recalcBookingSummary()" oninput="recalcBookingSummary()">
                </div>
                <div class="form-row">
                    <label for="bkGuests">Số lượng khách *</label>
                    <input id="bkGuests" type="number" name="guests" min="1" max="50" value="<%= guests %>" required>
                </div>
            </div>

            <div style="padding: 12px; background: var(--bg-warm-tint); border-radius: var(--radius-sm); margin-bottom: 14px;">
                <div class="eyebrow" style="margin-bottom: 8px;">THÔNG TIN CÁ NHÂN &amp; NGƯỜI LƯU TRÚ</div>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 10px;">
                    <div class="form-row" style="margin-bottom: 8px;">
                        <label for="bkContactName">Họ tên người đặt *</label>
                        <input id="bkContactName" type="text" name="contactName" value="<%= ValidationUtils.esc(defContactName) %>" required>
                    </div>
                    <div class="form-row" style="margin-bottom: 8px;">
                        <label for="bkContactPhone">Số điện thoại liên hệ *</label>
                        <input id="bkContactPhone" type="text" name="contactPhone" value="<%= ValidationUtils.esc(defContactPhone) %>" required>
                    </div>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 10px;">
                    <div class="form-row" style="margin-bottom: 8px;">
                        <label for="bkContactEmail">Email liên hệ</label>
                        <input id="bkContactEmail" type="email" name="contactEmail" value="<%= ValidationUtils.esc(defContactEmail) %>">
                    </div>
                    <div class="form-row" style="margin-bottom: 8px;">
                        <label for="bkContactId">Số CCCD / CMND / Hộ chiếu</label>
                        <input id="bkContactId" type="text" name="contactIdNumber" value="<%= ValidationUtils.esc(defContactIdNo) %>" placeholder="079098001234">
                    </div>
                </div>
                <div class="form-row" style="margin-bottom: 0;">
                    <label for="bkOccupants">Danh sách người lưu trú (họ tên các khách nhận phòng)</label>
                    <input id="bkOccupants" type="text" name="occupantNames" value="<%= ValidationUtils.esc(request.getParameter("occupantNames")) %>" placeholder="VD: Nguyễn Văn An, Trần Thị B...">
                </div>
            </div>

            <div class="form-row">
                <label for="bkRequests">Yêu cầu bổ sung (tùy chọn)</label>
                <textarea id="bkRequests" name="specialRequests" rows="2" placeholder="VD: Phòng tầng cao, nhận phòng muộn, giường đôi..."><%= ValidationUtils.esc(request.getParameter("specialRequests")) %></textarea>
            </div>

            <div id="bkDateErr" class="error" style="display:none;"></div>

            <div style="display: flex; gap: 10px;">
                <button type="submit" class="btn">Gửi yêu cầu đặt phòng (Giữ chỗ <%= holdMinutesVal %> phút)</button>
                <a class="btn btn-outline" href="<%= ctx %>/customer/bookings">Hủy bỏ</a>
            </div>
        </form>
    </div>

    <div class="panel">
        <div class="eyebrow">TẠM TÍNH CHI PHÍ</div>
        <h3 style="margin-bottom: 14px;">Tóm tắt đơn đặt phòng</h3>
        <div style="display: flex; flex-direction: column; gap: 10px; font-size: 14px;">
            <div style="display:flex; justify-content:space-between;">
                <span style="color: var(--text-secondary);">Số đêm lưu trú</span>
                <strong id="sumNights"><%= nights %> đêm</strong>
            </div>
            <div style="display:flex; justify-content:space-between;">
                <span style="color: var(--text-secondary);">Đơn giá / đêm</span>
                <strong id="sumUnitPrice">0 VNĐ</strong>
            </div>
            <div style="display:flex; justify-content:space-between;">
                <span style="color: var(--text-secondary);">Số lượng phòng</span>
                <strong id="sumQty"><%= roomQty %> phòng</strong>
            </div>
            <hr style="border:none; border-top:1px solid var(--border-subtle); margin: 4px 0;">
            <div style="display:flex; justify-content:space-between; font-size: 16px;">
                <span>Tổng tiền phòng dự kiến</span>
                <strong id="sumTotal" style="color: var(--accent-primary);">0 VNĐ</strong>
            </div>
            <div style="display:flex; justify-content:space-between;">
                <span style="color: var(--text-secondary);">Tiền cọc yêu cầu (<%= depositPctVal %>%)</span>
                <strong id="sumDeposit">0 VNĐ</strong>
            </div>
        </div>
        <div style="margin-top: 16px; padding: 12px; background: var(--bg-warm-tint); border-radius: var(--radius-sm); font-size: 12.5px; color: var(--text-secondary); line-height: 1.55;">
            <strong>Quy định giữ chỗ:</strong>
            Sau khi gửi yêu cầu, số phòng được tạm giữ trong <strong><%= holdMinutesVal %> phút</strong> ở trạng thái <strong>Pending</strong>.
            Khách sạn sẽ kiểm tra và xác nhận đơn; số phòng thực tế được phân công khi nhận phòng.
        </div>
    </div>
</div>

<script>
function recalcBookingSummary() {
    var sel = document.getElementById('bkRoomType');
    var opt = sel && sel.selectedIndex >= 0 ? sel.options[sel.selectedIndex] : null;
    var price = opt ? Number(opt.dataset.price || 0) : 0;
    var qty = Math.max(1, Number(document.getElementById('bkRoomQty').value || 1));

    var ci = document.getElementById('bkCheckIn').value;
    var co = document.getElementById('bkCheckOut').value;
    var nights = 1;
    if (ci && co) {
        var diff = Math.round((new Date(co) - new Date(ci)) / (1000 * 60 * 60 * 24));
        if (diff > 0) nights = diff;
    }

    var total = price * qty * nights;
    var deposit = Math.round(total * <%= depositRateVal %>);

    document.getElementById('sumNights').textContent = nights + ' đêm';
    document.getElementById('sumUnitPrice').textContent = formatVND(price);
    document.getElementById('sumQty').textContent = qty + ' phòng';
    document.getElementById('sumTotal').textContent = formatVND(total);
    document.getElementById('sumDeposit').textContent = formatVND(deposit);
}
document.addEventListener('DOMContentLoaded', recalcBookingSummary);
</script>

<% } else {
    List<Booking> bookings = (List<Booking>) request.getAttribute("bookings");
    String keyword = ValidationUtils.esc((String) request.getAttribute("keyword"));
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    String checkInFrom = ValidationUtils.esc((String) request.getAttribute("checkInFrom"));
    String checkInTo = ValidationUtils.esc((String) request.getAttribute("checkInTo"));
%>
<div class="page-header">
    <div>
        <div class="eyebrow">CỔNG KHÁCH HÀNG</div>
        <h2>Đơn đặt phòng của tôi</h2>
        <p class="page-subtitle">Theo dõi trạng thái xác nhận, thời hạn giữ chỗ, tiền cọc theo chính sách và lịch sử đặt phòng.</p>
    </div>
    <a class="btn" href="<%= ctx %>/rooms">+ Đặt phòng mới</a>
</div>

<% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<div class="panel">
    <div class="toolbar">
        <form class="filter-form" action="<%= ctx %>/customer/bookings" method="get">
            <input type="text" name="keyword" value="<%= keyword %>" placeholder="Tìm mã đơn, loại phòng..." style="min-width: 220px;">
            <select name="status">
                <option value="">Tất cả trạng thái</option>
                <option value="Pending" <%= "Pending".equals(selectedStatus) ? "selected" : "" %>>Pending (Chờ xác nhận)</option>
                <option value="Confirmed" <%= "Confirmed".equals(selectedStatus) ? "selected" : "" %>>Confirmed (Đã xác nhận)</option>
                <option value="CheckedIn" <%= "CheckedIn".equals(selectedStatus) ? "selected" : "" %>>CheckedIn (Đang lưu trú)</option>
                <option value="Completed" <%= "Completed".equals(selectedStatus) ? "selected" : "" %>>Completed (Hoàn tất)</option>
                <option value="Cancelled" <%= "Cancelled".equals(selectedStatus) ? "selected" : "" %>>Cancelled (Đã hủy)</option>
                <option value="Rejected" <%= "Rejected".equals(selectedStatus) ? "selected" : "" %>>Rejected (Bị từ chối)</option>
                <option value="Expired" <%= "Expired".equals(selectedStatus) ? "selected" : "" %>>Expired (Hết hạn giữ chỗ)</option>
                <option value="NoShow" <%= "NoShow".equals(selectedStatus) ? "selected" : "" %>>NoShow (Không đến)</option>
            </select>
            <input type="date" name="checkInFrom" value="<%= checkInFrom %>" title="Lưu trú từ ngày">
            <input type="date" name="checkInTo" value="<%= checkInTo %>" title="Lưu trú đến ngày">
            <button type="submit" class="btn btn-sm">Lọc</button>
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/customer/bookings">Đặt lại</a>
        </form>
        <div style="font-size: 13px; color: var(--text-muted);">Tổng: <strong><%= bookings != null ? bookings.size() : 0 %></strong> đơn</div>
    </div>

    <div class="table-wrap">
        <table class="bt-table">
            <thead>
                <tr>
                    <th>Mã đơn</th>
                    <th>Loại phòng &amp; SL</th>
                    <th>Nhận – Trả phòng</th>
                    <%
                        java.util.Map<String, String> listPolicyMap = (java.util.Map<String, String>) request.getAttribute("policyMap");
                        double listDepRate = AppConstants.DEFAULT_DEPOSIT_RATE;
                        if (listPolicyMap != null) {
                            try { listDepRate = Double.parseDouble(listPolicyMap.getOrDefault("deposit_rate", "0.20")); } catch (Exception ignored) {}
                        }
                        int listDepPct = (int) Math.round(listDepRate * 100);
                    %>
                    <th>Tổng dự kiến / Cọc <%= listDepPct %>%</th>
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
                    boolean canCancel = AppConstants.BOOKING_PENDING.equals(st) || AppConstants.BOOKING_CONFIRMED.equals(st);
            %>
                <tr>
                    <td>
                        <strong><%= ValidationUtils.esc(b.getBookingCode()) %></strong>
                        <div style="font-size: 12px; color: var(--text-muted);"><%= ValidationUtils.esc(b.getBookingSource()) %></div>
                    </td>
                    <td>
                        <div><%= ValidationUtils.esc(b.getRoomTypeName()) %></div>
                        <div style="font-size: 12px; color: var(--text-muted);"><%= b.getRoomQuantity() %> phòng · <%= b.getGuestCount() %> khách</div>
                        <% if (b.getAssignedRooms() != null && !b.getAssignedRooms().isEmpty()) { %>
                            <div style="margin-top: 4px;"><span class="badge badge-info">Phòng: <%= ValidationUtils.esc(b.getAssignedRooms()) %></span></div>
                        <% } %>
                    </td>
                    <td>
                        <div><%= b.getCheckInDate() %> &rarr; <%= b.getCheckOutDate() %></div>
                        <% if (AppConstants.BOOKING_PENDING.equals(st) && b.getHoldExpiresAt() != null) { %>
                            <div style="font-size: 11.5px; color: var(--warning-text);">Giữ chỗ đến: <%= b.getHoldExpiresAt().toString().substring(0, 16) %></div>
                        <% } %>
                    </td>
                    <td>
                        <div><strong><%= String.format("%,.0f", b.getEstimatedTotal()) %>₫</strong></div>
                        <div style="font-size: 12px; color: var(--text-muted);">Cọc: <%= String.format("%,.0f", b.getRequiredDeposit()) %>₫ (Đã đóng: <%= String.format("%,.0f", b.getPaidDeposit()) %>₫)</div>
                    </td>
                    <td><span class="badge <%= badgeCls %>"><%= ValidationUtils.esc(st) %></span></td>
                    <td>
                        <div style="display: flex; gap: 6px; flex-wrap: wrap;">
                            <a class="btn btn-outline btn-sm" href="<%= ctx %>/customer/bookings?action=detail&id=<%= b.getBookingId() %>">Chi tiết</a>
                            <% if (canCancel) { %>
                                <a class="btn btn-danger btn-sm" href="<%= ctx %>/customer/bookings?action=detail&id=<%= b.getBookingId() %>#cancelSection">Hủy đơn</a>
                            <% } %>
                        </div>
                    </td>
                </tr>
            <%  }
               } else { %>
                <tr>
                    <td colspan="6" style="text-align: center; color: var(--text-muted); padding: 24px;">
                        Bạn chưa có đơn đặt phòng nào. <a href="<%= ctx %>/rooms" style="color: var(--accent-primary); text-decoration: underline;">Tìm &amp; đặt phòng ngay</a>.
                    </td>
                </tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>
<% } %>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
