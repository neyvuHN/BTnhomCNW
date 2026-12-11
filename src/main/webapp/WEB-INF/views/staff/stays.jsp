<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, java.text.NumberFormat, java.util.Locale, model.Stay, model.Booking, model.Room, model.Invoice" %>
<%
    request.setAttribute("pageTitle", "Nhận phòng & Trả phòng");
    List<Stay> stays = (List<Stay>) request.getAttribute("stays");
    List<Booking> confirmedBookings = (List<Booking>) request.getAttribute("confirmedBookings");
    List<Room> availableRooms = (List<Room>) request.getAttribute("availableRooms");
    Map<Integer, Invoice> invoiceMap = (Map<Integer, Invoice>) request.getAttribute("invoiceMap");
    String keyword = request.getAttribute("keyword") != null ? (String) request.getAttribute("keyword") : "";
    String status = request.getAttribute("status") != null ? (String) request.getAttribute("status") : "all";
    String msg = request.getParameter("msg");
    String error = (String) request.getAttribute("error");
    NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
    String ctx = request.getContextPath();
%>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp"/>

<div class="admin-page-header" style="margin-bottom:20px;">
    <h2 style="margin:0;">Quản lý Lưu trú (Check-in / Check-out & Hóa đơn)</h2>
    <p style="margin:4px 0 0; color:#666;">Phân phòng thực tế, lập phiếu thuê, xác nhận trả phòng và ghi nhận thanh toán.</p>
</div>

<% if (msg != null && !msg.isEmpty()) { %>
    <div style="padding:12px 16px; background:#e8f5e9; color:#2e7d32; border-radius:6px; margin-bottom:16px;">
        <%= "checkedin".equals(msg) ? "Đã nhận phòng (Check-in) và lập phiếu thuê thành công."
            : ("checkedout".equals(msg) ? "Đã trả phòng (Check-out), chuyển phòng sang Cleaning và lập hóa đơn."
            : ("paid".equals(msg) ? "Đã ghi nhận thanh toán cho hóa đơn." : "")) %>
    </div>
<% } %>
<% if (error != null && !error.isEmpty()) { %>
    <div style="padding:12px 16px; background:#ffebee; color:#c62828; border-radius:6px; margin-bottom:16px;">
        <%= error %>
    </div>
<% } %>

<div style="display:grid; grid-template-columns: 360px 1fr; gap:24px; align-items:start;">
    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <h3 style="margin-top:0;">Nhận phòng (Check-in)</h3>
        <form method="post" action="<%= ctx %>/staff/stays">
            <input type="hidden" name="action" value="checkin"/>

            <div class="form-group" style="margin-bottom:12px;">
                <label>Từ đơn đặt phòng (Confirmed)</label>
                <select id="bookingSelect" name="bookingId" class="form-control" onchange="fillFromBooking(this)">
                    <option value="">-- Khách vãng lai (Walk-in) --</option>
                    <% if (confirmedBookings != null) {
                           for (Booking b : confirmedBookings) { %>
                        <option value="<%= b.getBookingId() %>"
                                data-customer="<%= b.getCustomerId() %>"
                                data-checkout="<%= b.getCheckOutDate() %>">
                            <%= b.getBookingCode() %> - <%= b.getCustomerName() %> (<%= b.getRoomTypeName() %>)
                        </option>
                    <%     }
                       } %>
                </select>
            </div>

            <div class="form-group" style="margin-bottom:12px;">
                <label>Mã khách hàng (Customer ID) *</label>
                <input type="number" id="customerIdInput" name="customerId" class="form-control" required min="1"
                       placeholder="Nhập ID khách hàng"/>
            </div>

            <div class="form-group" style="margin-bottom:12px;">
                <label>Chọn phòng trống (Available) *</label>
                <select id="roomSelect" name="roomId" class="form-control" required>
                    <option value="">-- Chọn phòng --</option>
                    <% if (availableRooms != null) {
                           for (Room r : availableRooms) { %>
                        <option value="<%= r.getRoomId() %>">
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

    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <form method="get" action="<%= ctx %>/staff/stays" style="display:flex; gap:10px; margin-bottom:16px;">
            <input type="text" name="keyword" class="form-control" placeholder="Tìm theo mã phiếu, tên khách, số phòng..."
                   value="<%= keyword %>" style="flex:1;"/>
            <select name="status" class="form-control" style="width:180px;">
                <option value="all" <%= "all".equals(status) ? "selected" : "" %>>Tất cả trạng thái</option>
                <option value="CheckedIn" <%= "CheckedIn".equals(status) ? "selected" : "" %>>Đang ở (CheckedIn)</option>
                <option value="CheckedOut" <%= "CheckedOut".equals(status) ? "selected" : "" %>>Đã trả (CheckedOut)</option>
            </select>
            <button type="submit" class="btn btn-primary">Tìm kiếm</button>
        </form>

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
                        <td style="padding:10px;">
                            <% if (inv != null) { %>
                                <div><strong><%= inv.getInvoiceCode() %></strong> - <span class="badge"><%= inv.getPaymentStatus() %></span></div>
                                <small>
                                    Phải trả: <%= nf.format(inv.getFinalPayable()) %> ₫ |
                                    Đã trả: <%= nf.format(inv.getPaidAmount()) %> ₫
                                </small>
                            <% } else { %>
                                <small style="color:#888;">Chưa xuất hóa đơn</small>
                            <% } %>
                        </td>
                        <td style="padding:10px; text-align:right;">
                            <% if ("CheckedIn".equals(s.getStatus())) { %>
                                <form method="post" action="<%= ctx %>/staff/stays"
                                      style="display:inline-flex; gap:6px; align-items:center;">
                                    <input type="hidden" name="action" value="checkout"/>
                                    <input type="hidden" name="stayId" value="<%= s.getStayId() %>"/>
                                    <input type="number" name="surcharge" class="form-control" placeholder="Phụ thu"
                                           min="0" step="1000" style="width:95px;"/>
                                    <button type="submit" class="btn btn-sm btn-warning">Trả phòng</button>
                                </form>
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

<script>
function fillFromBooking(sel) {
    const opt = sel.options[sel.selectedIndex];
    if (opt && opt.value) {
        document.getElementById('customerIdInput').value = opt.getAttribute('data-customer') || '';
        document.getElementById('expectedCheckOutInput').value = opt.getAttribute('data-checkout') || '';
    }
}
</script>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp"/>
