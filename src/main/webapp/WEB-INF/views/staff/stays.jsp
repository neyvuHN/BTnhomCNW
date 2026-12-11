<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, java.text.NumberFormat, java.util.Locale, model.Stay, model.Booking, model.Room, model.Invoice, model.Service" %>
<%
    request.setAttribute("pageTitle", "Nhận phòng & Trả phòng");
    List<Stay> stays = (List<Stay>) request.getAttribute("stays");
    List<Booking> confirmedBookings = (List<Booking>) request.getAttribute("confirmedBookings");
    List<Room> availableRooms = (List<Room>) request.getAttribute("availableRooms");
    Map<Integer, Double> roomPriceMap = (Map<Integer, Double>) request.getAttribute("roomPriceMap");
    List<Service> activeServices = (List<Service>) request.getAttribute("activeServices");
    Map<Integer, Invoice> invoiceMap = (Map<Integer, Invoice>) request.getAttribute("invoiceMap");
    String keyword = request.getAttribute("keyword") != null ? (String) request.getAttribute("keyword") : "";
    String status = request.getAttribute("status") != null ? (String) request.getAttribute("status") : "all";
    String msg = request.getParameter("msg");
    String preBookingId = request.getParameter("bookingId");
    String error = (String) request.getAttribute("error");
    NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
    String ctx = request.getContextPath();
%>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp"/>

<style>
.checkin-card .form-group label { display: block; margin-bottom: 4px; font-weight: 500; }
.checkin-card .form-control { width: 100%; max-width: 100%; box-sizing: border-box; }
.stays-layout-grid { display: grid; grid-template-columns: 320px minmax(0, 1fr); gap: 20px; align-items: start; }
@media (max-width: 1240px) {
    .stays-layout-grid { grid-template-columns: 1fr; }
}
</style>

<div class="admin-page-header" style="margin-bottom:20px;">
    <h2 style="margin:0;">Quản lý Lưu trú (Check-in / Check-out & Hóa đơn)</h2>
    <p style="margin:4px 0 0; color:#666;">Phân phòng thực tế, lập phiếu thuê, xác nhận trả phòng và ghi nhận thanh toán.</p>
</div>

<% if (msg != null && !msg.isEmpty()) { %>
    <div style="padding:12px 16px; background:#e8f5e9; color:#2e7d32; border-radius:6px; margin-bottom:16px;">
        <%= "checkedin".equals(msg) ? "Đã nhận phòng (Check-in) và lập phiếu thuê thành công."
            : ("checkedout".equals(msg) ? "Đã trả phòng (Check-out), chuyển phòng sang Cleaning và lập hóa đơn."
            : ("paid".equals(msg) ? "Đã ghi nhận thanh toán cho hóa đơn."
            : ("service_added".equals(msg) ? "Đã ghi nhận dịch vụ phát sinh vào phiếu thuê."
            : ("upgraded".equals(msg) ? "Đã nâng cấp / đổi phòng thành công." : "")))) %>
    </div>
<% } %>
<% if (error != null && !error.isEmpty()) { %>
    <div style="padding:12px 16px; background:#ffebee; color:#c62828; border-radius:6px; margin-bottom:16px;">
        <%= error %>
    </div>
<% } %>

<div class="stays-layout-grid">
    <div class="card checkin-card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06); min-width:0;">
        <h3 style="margin-top:0;">Nhận phòng (Check-in)</h3>
        <form method="post" action="<%= ctx %>/staff/stays">
            <input type="hidden" name="action" value="checkin"/>

            <div class="form-group" style="margin-bottom:12px;">
                <label>Từ đơn đặt phòng (Confirmed)</label>
                <select id="bookingSelect" name="bookingId" class="form-control" onchange="fillFromBooking(this)">
                    <option value="">-- Khách vãng lai (Walk-in) --</option>
                    <% if (confirmedBookings != null) {
                           for (Booking b : confirmedBookings) {
                               boolean selected = preBookingId != null && preBookingId.equals(String.valueOf(b.getBookingId())); %>
                        <option value="<%= b.getBookingId() %>"
                                data-customer="<%= b.getCustomerId() %>"
                                data-name="<%= b.getCustomerName() %>"
                                data-roomtype="<%= b.getRoomTypeName() %>"
                                data-roomtypeid="<%= b.getRoomTypeId() %>"
                                data-checkout="<%= b.getCheckOutDate() %>"
                                <%= selected ? "selected" : "" %>>
                            <%= b.getBookingCode() %> - <%= b.getCustomerName() %> (<%= b.getRoomTypeName() %>)
                        </option>
                    <%     }
                       } %>
                </select>
                <div id="bookingInfoBox" style="display:none; margin-top:8px; padding:10px 12px; background:#f4f7f5; border-left:3px solid #1b4332; border-radius:4px; font-size:13px;">
                    <div><strong>Khách hàng:</strong> <span id="infoCustomerName"></span></div>
                    <div><strong>Loại phòng đặt:</strong> <span id="infoRoomType"></span></div>
                    <div><strong>Ngày trả dự kiến:</strong> <span id="infoCheckOut"></span></div>
                    <div id="roomAvailabilityWarning" style="display:none; margin-top:6px; color:#c62828; font-weight:600;">
                        Cảnh báo: Hạng phòng khách đặt hiện chưa có phòng Available!
                    </div>
                </div>
            </div>

            <div class="form-group" style="margin-bottom:12px;">
                <label>Mã khách hàng (Customer ID) *</label>
                <input type="number" id="customerIdInput" name="customerId" class="form-control" required min="1"
                       placeholder="Nhập ID khách hàng"/>
            </div>

            <div class="form-group" style="margin-bottom:12px;">
                <label>Chọn phòng trống (Available) *</label>
                <select id="roomSelect" name="roomId" class="form-control" required onchange="fillRoomPrice(this)">
                    <option value="">-- Chọn phòng --</option>
                    <% if (availableRooms != null) {
                           for (Room r : availableRooms) {
                               Double bp = roomPriceMap != null ? roomPriceMap.get(r.getRoomId()) : null; %>
                        <option value="<%= r.getRoomId() %>"
                                data-roomtypeid="<%= r.getRoomTypeId() %>"
                                data-price="<%= bp != null ? bp.longValue() : 0 %>">
                            Phòng <%= r.getRoomNumber() %> - <%= r.getRoomTypeName() %> (Tầng <%= r.getFloor() %>)
                        </option>
                    <%     }
                       } %>
                </select>
            </div>

            <div class="form-group" style="margin-bottom:12px;">
                <label>Ngày dự kiến trả phòng *</label>
                <input type="date" id="expectedCheckOutInput" name="expectedCheckOut" class="form-control" required/>
            </div>

            <div class="form-group" style="margin-bottom:12px;">
                <label>Giá phòng / đêm (VNĐ) *</label>
                <input type="number" id="nightlyRateInput" name="nightlyRate" class="form-control" required min="0" step="1000"/>
            </div>

            <div class="form-group" style="margin-bottom:16px;">
                <label>Ghi chú</label>
                <textarea name="notes" class="form-control" rows="2" placeholder="Ghi chú nhận phòng..."></textarea>
            </div>

            <button type="submit" class="btn btn-primary" style="width:100%;">Xác nhận Nhận phòng</button>
        </form>
    </div>

    <div class="card checkin-card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06); min-width:0;">
        <form method="get" action="<%= ctx %>/staff/stays" style="display:flex; gap:10px; flex-wrap:wrap; margin-bottom:16px;">
            <input type="text" name="keyword" class="form-control" placeholder="Tìm theo mã phiếu, tên khách, số phòng..."
                   value="<%= keyword %>" style="flex:1; min-width:180px;"/>
            <select name="status" class="form-control" style="width:180px;">
                <option value="all" <%= "all".equals(status) ? "selected" : "" %>>Tất cả trạng thái</option>
                <option value="CheckedIn" <%= "CheckedIn".equals(status) ? "selected" : "" %>>Đang ở (CheckedIn)</option>
                <option value="CheckedOut" <%= "CheckedOut".equals(status) ? "selected" : "" %>>Đã trả (CheckedOut)</option>
            </select>
            <button type="submit" class="btn btn-primary">Tìm kiếm</button>
        </form>

        <div class="table-wrap">
        <table class="table" style="width:100%; border-collapse:collapse;">
            <thead>
                <tr style="border-bottom:2px solid #eee; text-align:left;">
                    <th style="padding:10px;">Mã phiếu</th>
                    <th style="padding:10px;">Khách hàng</th>
                    <th style="padding:10px;">Phòng</th>
                    <th style="padding:10px;">Trạng thái</th>
                    <th style="padding:10px;">Hóa đơn / Thanh toán</th>
                    <th style="padding:10px; text-align:right;">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <% if (stays != null && !stays.isEmpty()) {
                       for (Stay s : stays) {
                           Invoice inv = invoiceMap != null ? invoiceMap.get(s.getStayId()) : null; %>
                    <tr style="border-bottom:1px solid #f0f0f0;">
                        <td style="padding:10px; font-weight:600;"><%= s.getStayCode() %></td>
                        <td style="padding:10px;"><%= s.getCustomerName() %></td>
                        <td style="padding:10px;">
                            <div>Phòng <%= s.getRoomNumber() %></div>
                            <small style="color:#777;"><%= s.getRoomTypeName() %></small>
                        </td>
                        <td style="padding:10px;">
                            <span class='badge <%= "CheckedIn".equals(s.getStatus()) ? "badge-primary" : "badge-secondary" %>'>
                                <%= s.getStatus() %>
                            </span>
                        </td>
                        <td style="padding:10px; min-width: 220px;">
                            <% if (inv != null) {
                                double invRem = Math.max(0.0, inv.getFinalPayable() - inv.getPaidAmount());
                                double shownDep = inv.getDepositDeducted() > 0 ? inv.getDepositDeducted() : s.getPaidDeposit();
                                String paySt = inv.getPaymentStatus();
                                String payBadgeCls = "Paid".equals(paySt) ? "badge-success" : ("PartiallyPaid".equals(paySt) ? "badge-warning" : "badge-danger");
                                String payLabel = "Paid".equals(paySt) ? "Đã đóng đủ" : ("PartiallyPaid".equals(paySt) ? "Đóng 1 phần" : "Chưa đóng");
                            %>
                                <div>
                                    <strong><%= inv.getInvoiceCode() %></strong>
                                    <span class='badge <%= payBadgeCls %>'><%= payLabel %> (<%= paySt %>)</span>
                                </div>
                                <div style="font-size:12px; color:#555; margin-top:4px; line-height:1.5;">
                                    <div>Tổng tiền: <strong><%= nf.format(inv.getTotalAmount()) %> ₫</strong></div>
                                    <div>
                                        Cọc đã đóng: <strong><%= nf.format(shownDep) %> ₫</strong>
                                        <%= inv.getDepositDeducted() > 0 ? " (đã trừ)" : (s.getPaidDeposit() > 0 ? " (chưa trừ vào HĐ)" : "") %>
                                    </div>
                                    <div>Đã thanh toán thêm: <strong><%= nf.format(inv.getPaidAmount()) %> ₫</strong></div>
                                    <div>
                                        Còn lại cần đóng:
                                        <strong style='color:<%= invRem <= 0.01 ? "#1f4e37" : "#9e2a2b" %>;'>
                                            <%= nf.format(invRem) %> ₫
                                        </strong>
                                    </div>
                                </div>
                            <% } else {
                                double estRemain = Math.max(0.0, s.getBookingEstimatedTotal() - s.getPaidDeposit());
                            %>
                                <div><span class="badge badge-warning">Chờ xuất hóa đơn</span></div>
                                <div style="font-size:12px; color:#555; margin-top:4px; line-height:1.5;">
                                    <% if (s.getBookingId() != null) { %>
                                        <div>Tổng dự kiến: <strong><%= nf.format(s.getBookingEstimatedTotal()) %> ₫</strong></div>
                                        <div>Cọc đã đóng: <strong><%= nf.format(s.getPaidDeposit()) %> ₫</strong> / <%= nf.format(s.getRequiredDeposit()) %> ₫</div>
                                        <div>Còn lại (ước tính): <strong><%= nf.format(estRemain) %> ₫</strong></div>
                                    <% } else { %>
                                        <div>Khách vãng lai (Walk-in) · Cọc: <strong>0 ₫</strong></div>
                                    <% } %>
                                </div>
                            <% } %>
                        </td>
                        <td style="padding:10px; text-align:right;">
                            <% if ("CheckedIn".equals(s.getStatus())) { %>
                                <div style="display:flex; flex-direction:column; gap:6px; align-items:flex-end;">
                                    <form method="post" action="<%= ctx %>/staff/stays"
                                          style="display:inline-flex; gap:6px; align-items:center;">
                                        <input type="hidden" name="action" value="addService"/>
                                        <input type="hidden" name="stayId" value="<%= s.getStayId() %>"/>
                                        <select name="serviceId" class="form-control" required style="width:130px;">
                                            <% if (activeServices != null) {
                                                   for (Service sv : activeServices) { %>
                                                <option value="<%= sv.getServiceId() %>"><%= sv.getServiceName() %></option>
                                            <%     }
                                               } %>
                                        </select>
                                        <input type="number" name="quantity" class="form-control" value="1" min="1" style="width:60px;"/>
                                        <button type="submit" class="btn btn-sm btn-primary">+ Dịch vụ</button>
                                    </form>
                                    <form method="post" action="<%= ctx %>/staff/stays"
                                          style="display:inline-flex; gap:6px; align-items:center;">
                                        <input type="hidden" name="action" value="upgrade"/>
                                        <input type="hidden" name="stayId" value="<%= s.getStayId() %>"/>
                                        <select name="newRoomId" class="form-control" required style="width:120px;">
                                            <option value="">Đổi phòng...</option>
                                            <% if (availableRooms != null) {
                                                   for (Room ar : availableRooms) { %>
                                                <option value="<%= ar.getRoomId() %>">P.<%= ar.getRoomNumber() %></option>
                                            <%     }
                                               } %>
                                        </select>
                                        <input type="number" name="newNightlyRate" class="form-control" placeholder="Giá mới" required min="0" step="1000" style="width:95px;"/>
                                        <button type="submit" class="btn btn-sm btn-secondary">Nâng cấp</button>
                                    </form>
                                    <form method="post" action="<%= ctx %>/staff/stays"
                                          style="display:inline-flex; gap:6px; align-items:center;">
                                        <input type="hidden" name="action" value="checkout"/>
                                        <input type="hidden" name="stayId" value="<%= s.getStayId() %>"/>
                                        <input type="number" name="surcharge" class="form-control" placeholder="Phụ thu"
                                               min="0" step="1000" style="width:95px;"/>
                                        <button type="submit" class="btn btn-sm btn-warning">Trả phòng</button>
                                    </form>
                                </div>
                            <% } %>
                            <% if (inv != null && !"Paid".equals(inv.getPaymentStatus())) { %>
                                <form method="post" action="<%= ctx %>/staff/stays"
                                      style="display:inline-flex; gap:6px; align-items:center; margin-top:4px;">
                                    <input type="hidden" name="action" value="pay"/>
                                    <input type="hidden" name="invoiceId" value="<%= inv.getInvoiceId() %>"/>
                                    <input type="number" name="amount" class="form-control" required min="1000" step="1000"
                                           value="<%= (long) (inv.getFinalPayable() - inv.getPaidAmount()) %>" style="width:110px;"/>
                                    <select name="paymentMethod" class="form-control" style="width:110px;">
                                        <option value="Cash">Tiền mặt</option>
                                        <option value="BankTransfer">Chuyển khoản</option>
                                        <option value="Card">Thẻ</option>
                                        <option value="EWallet">Ví điện tử</option>
                                    </select>
                                    <button type="submit" class="btn btn-sm btn-success">Thu tiền</button>
                                </form>
                            <% } %>
                        </td>
                    </tr>
                <%     }
                   } else { %>
                    <tr>
                        <td colspan="6" style="padding:24px; text-align:center; color:#888;">
                            Chưa có phiếu thuê nào.
                        </td>
                    </tr>
                <% } %>
            </tbody>
        </table>
        </div>
    </div>
</div>

<script>
function fillFromBooking(sel) {
    const opt = sel.options[sel.selectedIndex];
    const box = document.getElementById('bookingInfoBox');
    const warn = document.getElementById('roomAvailabilityWarning');
    if (opt && opt.value) {
        document.getElementById('customerIdInput').value = opt.getAttribute('data-customer') || '';
        document.getElementById('expectedCheckOutInput').value = opt.getAttribute('data-checkout') || '';
        document.getElementById('infoCustomerName').textContent = opt.getAttribute('data-name') || '';
        document.getElementById('infoRoomType').textContent = opt.getAttribute('data-roomtype') || '';
        document.getElementById('infoCheckOut').textContent = opt.getAttribute('data-checkout') || '';
        if (box) box.style.display = 'block';

        const reqTypeId = opt.getAttribute('data-roomtypeid');
        const roomSel = document.getElementById('roomSelect');
        let hasMatch = false;
        if (roomSel && reqTypeId) {
            for (let i = 0; i < roomSel.options.length; i++) {
                if (roomSel.options[i].getAttribute('data-roomtypeid') === reqTypeId) {
                    hasMatch = true;
                    break;
                }
            }
        }
        if (warn) warn.style.display = hasMatch ? 'none' : 'block';
    } else {
        if (box) box.style.display = 'none';
        if (warn) warn.style.display = 'none';
    }
}
function fillRoomPrice(sel) {
    const opt = sel.options[sel.selectedIndex];
    if (opt && opt.value) {
        document.getElementById('nightlyRateInput').value = opt.getAttribute('data-price') || '';
    }
}
window.addEventListener('DOMContentLoaded', function() {
    const sel = document.getElementById('bookingSelect');
    if (sel && sel.value) {
        fillFromBooking(sel);
    }
});
</script>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp"/>
