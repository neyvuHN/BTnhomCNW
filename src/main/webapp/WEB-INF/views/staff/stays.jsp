<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, java.text.NumberFormat, java.util.Locale, dao.LoyaltyDAO, model.Stay, model.Booking, model.Customer, model.Room, model.RoomUpgrade, model.Invoice, model.Payment, model.Service, model.StayService, utils.ValidationUtils" %>
<%
    request.setAttribute("pageTitle", "Nhận phòng & Trả phòng");
    List<Stay> stays = (List<Stay>) request.getAttribute("stays");
    List<Booking> confirmedBookings = (List<Booking>) request.getAttribute("confirmedBookings");
    List<Room> availableRooms = (List<Room>) request.getAttribute("availableRooms");
    Map<Integer, Double> roomPriceMap = (Map<Integer, Double>) request.getAttribute("roomPriceMap");
    List<Service> activeServices = (List<Service>) request.getAttribute("activeServices");
    Map<Integer, Invoice> invoiceMap = (Map<Integer, Invoice>) request.getAttribute("invoiceMap");
    Map<Integer, List<RoomUpgrade>> upgradeMap = (Map<Integer, List<RoomUpgrade>>) request.getAttribute("upgradeMap");
    Map<Integer, List<StayService>> stayServicesMap = (Map<Integer, List<StayService>>) request.getAttribute("stayServicesMap");
    Map<Integer, List<Payment>> invoicePaymentsMap = (Map<Integer, List<Payment>>) request.getAttribute("invoicePaymentsMap");
    Map<Integer, Customer> customerLoyaltyMap = (Map<Integer, Customer>) request.getAttribute("customerLoyaltyMap");
    LoyaltyDAO.LoyaltyPolicy loyaltyPolicy = (LoyaltyDAO.LoyaltyPolicy) request.getAttribute("loyaltyPolicy");
    String keyword = request.getAttribute("keyword") != null ? (String) request.getAttribute("keyword") : "";
    String status = request.getAttribute("status") != null ? (String) request.getAttribute("status") : "all";
    String paymentStatus = request.getAttribute("paymentStatus") != null ? (String) request.getAttribute("paymentStatus") : "all";
    String dateFrom = request.getAttribute("dateFrom") != null ? (String) request.getAttribute("dateFrom") : "";
    String dateTo = request.getAttribute("dateTo") != null ? (String) request.getAttribute("dateTo") : "";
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
    <h2 style="margin:0;">Quản lý Lưu trú (Check-in / Check-out &amp; Hóa đơn)</h2>
    <p style="margin:4px 0 0; color:#666;">Phân phòng thực tế, lập phiếu thuê, nâng cấp phòng, áp dụng ưu đãi thành viên, trả phòng và thanh toán / hoàn tiền.</p>
</div>

<% if (msg != null && !msg.isEmpty()) { %>
    <div style="padding:12px 16px; background:#e8f5e9; color:#2e7d32; border-radius:6px; margin-bottom:16px;">
        <%= "checkedin".equals(msg) ? "Đã nhận phòng (Check-in) và lập phiếu thuê thành công."
            : ("checkedout".equals(msg) ? "Đã trả phòng (Check-out), tạo phiếu vệ sinh phòng và lập hóa đơn."
            : ("paid".equals(msg) ? "Đã ghi nhận thanh toán cho hóa đơn."
            : ("refunded".equals(msg) ? "Đã ghi nhận giao dịch hoàn tiền cho hóa đơn."
            : ("service_added".equals(msg) ? "Đã ghi nhận dịch vụ phát sinh vào phiếu thuê."
            : ("upgraded".equals(msg) ? "Đã nâng cấp / đổi phòng thành công." : ""))))) %>
    </div>
<% } %>
<% if (error != null && !error.isEmpty()) { %>
    <div style="padding:12px 16px; background:#ffebee; color:#c62828; border-radius:6px; margin-bottom:16px;">
        <%= ValidationUtils.esc(error) %>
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
                                data-name="<%= ValidationUtils.esc(b.getCustomerName()) %>"
                                data-roomtype="<%= ValidationUtils.esc(b.getRoomTypeName()) %>"
                                data-roomtypeid="<%= b.getRoomTypeId() %>"
                                data-checkout="<%= b.getCheckOutDate() %>"
                                <%= selected ? "selected" : "" %>>
                            <%= ValidationUtils.esc(b.getBookingCode()) %> - <%= ValidationUtils.esc(b.getCustomerName()) %> (<%= ValidationUtils.esc(b.getRoomTypeName()) %>)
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
                               Double bp = roomPriceMap != null ? roomPriceMap.get(r.getRoomId()) : r.getPricePerNight(); %>
                        <option value="<%= r.getRoomId() %>"
                                data-roomtypeid="<%= r.getRoomTypeId() %>"
                                data-price="<%= bp != null ? bp.longValue() : 0 %>">
                            Phòng <%= ValidationUtils.esc(r.getRoomNumber()) %> - <%= ValidationUtils.esc(r.getRoomTypeName()) %> (Tầng <%= r.getFloor() %>)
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
            <input type="text" name="keyword" class="form-control" placeholder="Tìm mã phiếu, mã HĐ, tên khách, số phòng..."
                   value="<%= ValidationUtils.esc(keyword) %>" style="flex:1; min-width:190px;"/>
            <select name="status" class="form-control" style="width:165px;">
                <option value="all" <%= "all".equals(status) ? "selected" : "" %>>Tất cả lưu trú</option>
                <option value="CheckedIn" <%= "CheckedIn".equals(status) ? "selected" : "" %>>Đang ở (CheckedIn)</option>
                <option value="CheckedOut" <%= "CheckedOut".equals(status) ? "selected" : "" %>>Đã trả (CheckedOut)</option>
            </select>
            <select name="paymentStatus" class="form-control" style="width:170px;">
                <option value="all" <%= "all".equals(paymentStatus) ? "selected" : "" %>>Tất cả thanh toán</option>
                <option value="Unpaid" <%= "Unpaid".equals(paymentStatus) ? "selected" : "" %>>Chưa đóng (Unpaid)</option>
                <option value="PartiallyPaid" <%= "PartiallyPaid".equals(paymentStatus) ? "selected" : "" %>>Đóng 1 phần</option>
                <option value="Paid" <%= "Paid".equals(paymentStatus) ? "selected" : "" %>>Đã đóng đủ (Paid)</option>
                <option value="Refunded" <%= "Refunded".equals(paymentStatus) ? "selected" : "" %>>Đã hoàn tiền</option>
            </select>
            <input type="date" name="dateFrom" class="form-control" value="<%= ValidationUtils.esc(dateFrom) %>" title="Nhận phòng từ ngày" style="width:145px;"/>
            <input type="date" name="dateTo" class="form-control" value="<%= ValidationUtils.esc(dateTo) %>" title="Nhận phòng đến ngày" style="width:145px;"/>
            <button type="submit" class="btn btn-primary">Tìm kiếm</button>
            <a class="btn btn-outline" href="<%= ctx %>/staff/stays">Đặt lại</a>
        </form>

        <div class="table-wrap">
        <table class="table" style="width:100%; border-collapse:collapse;">
            <thead>
                <tr style="border-bottom:2px solid #eee; text-align:left;">
                    <th style="padding:10px;">Mã phiếu</th>
                    <th style="padding:10px;">Khách hàng &amp; Hạng</th>
                    <th style="padding:10px;">Phòng &amp; Lịch sử đổi</th>
                    <th style="padding:10px;">Trạng thái</th>
                    <th style="padding:10px;">Hóa đơn / Thanh toán</th>
                    <th style="padding:10px; text-align:right;">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <% if (stays != null && !stays.isEmpty()) {
                       for (Stay s : stays) {
                           Invoice inv = invoiceMap != null ? invoiceMap.get(s.getStayId()) : null;
                           Customer cust = customerLoyaltyMap != null ? customerLoyaltyMap.get(s.getCustomerId()) : null;
                           List<RoomUpgrade> upgrades = upgradeMap != null ? upgradeMap.get(s.getStayId()) : null;
                           List<StayService> stayServices = stayServicesMap != null ? stayServicesMap.get(s.getStayId()) : null;
                           List<Payment> invPayments = (inv != null && invoicePaymentsMap != null) ? invoicePaymentsMap.get(inv.getInvoiceId()) : null;
                %>
                    <tr style="border-bottom:1px solid #f0f0f0; vertical-align:top;">
                        <td style="padding:10px; font-weight:600;">
                            <div><%= ValidationUtils.esc(s.getStayCode()) %></div>
                            <small style="color:#777; font-weight:400;">Dự kiến trả: <%= s.getExpectedCheckOut() %></small>
                            <% if (s.getNotes() != null && !s.getNotes().trim().isEmpty()) { %>
                                <div style="font-size:11.5px; color:#555; font-weight:400; margin-top:4px;">Ghi chú: <%= ValidationUtils.esc(s.getNotes()) %></div>
                            <% } %>
                        </td>
                        <td style="padding:10px;">
                            <div style="font-weight:600;"><%= ValidationUtils.esc(s.getCustomerName()) %></div>
                            <% if (cust != null) { %>
                                <div style="font-size:12px; color:#555; margin-top:2px;">
                                    <span class="badge badge-info"><%= ValidationUtils.esc(cust.getLoyaltyTier()) %></span>
                                    · <strong><%= nf.format(cust.getLoyaltyPoints()) %> điểm</strong>
                                </div>
                            <% } %>
                        </td>
                        <td style="padding:10px;">
                            <div>Phòng <strong><%= ValidationUtils.esc(s.getRoomNumber()) %></strong></div>
                            <small style="color:#777;"><%= ValidationUtils.esc(s.getRoomTypeName()) %></small>
                            <% if (upgrades != null && !upgrades.isEmpty()) { %>
                                <div style="margin-top:6px; font-size:11.5px; color:#444; background:#f8f6f2; padding:5px 7px; border-radius:4px;">
                                    <strong>Đổi phòng:</strong>
                                    <% for (RoomUpgrade ru : upgrades) { %>
                                        <div>
                                            P.<%= ValidationUtils.esc(ru.getOldRoomNumber()) %> &rarr; P.<%= ValidationUtils.esc(ru.getNewRoomNumber()) %>
                                            (<%= ru.getPriceDifference() >= 0 ? "+" : "" %><%= nf.format(Math.round(ru.getPriceDifference())) %>₫)
                                            <% if (ru.getReason() != null) { %>
                                                · <em><%= ValidationUtils.esc(ru.getReason()) %></em>
                                            <% } %>
                                        </div>
                                    <% } %>
                                </div>
                            <% } %>
                            <% if (stayServices != null && !stayServices.isEmpty()) { %>
                                <div style="margin-top:6px; font-size:11.5px; color:#334155; background:#f1f5f9; padding:5px 7px; border-radius:4px;">
                                    <strong>Dịch vụ đã dùng:</strong>
                                    <% for (StayService ss : stayServices) { %>
                                        <div>
                                            <%= ValidationUtils.esc(ss.getServiceName()) %> &times;<%= ss.getQuantity() %>
                                            (<strong><%= nf.format(Math.round(ss.getTotalPrice())) %>₫</strong>)
                                            <% if (ss.getNotes() != null && !ss.getNotes().trim().isEmpty()) { %>
                                                · <em><%= ValidationUtils.esc(ss.getNotes()) %></em>
                                            <% } %>
                                        </div>
                                    <% } %>
                                </div>
                            <% } %>
                        </td>
                        <td style="padding:10px;">
                            <span class='badge <%= "CheckedIn".equals(s.getStatus()) ? "badge-primary" : "badge-secondary" %>'>
                                <%= ValidationUtils.esc(s.getStatus()) %>
                            </span>
                        </td>
                        <td style="padding:10px; min-width: 240px;">
                            <% if (inv != null) {
                                double invRem = Math.max(0.0, inv.getFinalPayable() - inv.getPaidAmount());
                                double shownDep = inv.getDepositDeducted() > 0 ? inv.getDepositDeducted() : s.getPaidDeposit();
                                String paySt = inv.getPaymentStatus();
                                String payBadgeCls = "Paid".equals(paySt) ? "badge-success"
                                        : ("PartiallyPaid".equals(paySt) ? "badge-warning"
                                        : ("Refunded".equals(paySt) ? "badge-info" : "badge-danger"));
                                String payLabel = "Paid".equals(paySt) ? "Đã đóng đủ"
                                        : ("PartiallyPaid".equals(paySt) ? "Đóng 1 phần"
                                        : ("Refunded".equals(paySt) ? "Đã hoàn tiền" : "Chưa đóng"));
                            %>
                                <div>
                                    <strong><%= ValidationUtils.esc(inv.getInvoiceCode()) %></strong>
                                    <span class='badge <%= payBadgeCls %>'><%= payLabel %> (<%= ValidationUtils.esc(paySt) %>)</span>
                                </div>
                                <div style="font-size:12px; color:#555; margin-top:4px; line-height:1.5;">
                                    <div>Phòng: <strong><%= nf.format(inv.getRoomCharge()) %>₫</strong>
                                        <%= inv.getServiceCharge() > 0 ? (" · DV: " + nf.format(inv.getServiceCharge()) + "₫") : "" %>
                                        <%= inv.getUpgradeCharge() != 0 ? (" · Đổi phòng: " + nf.format(inv.getUpgradeCharge()) + "₫") : "" %>
                                        <%= inv.getSurcharge() > 0 ? (" · Phụ thu: " + nf.format(inv.getSurcharge()) + "₫") : "" %>
                                    </div>
                                    <% if (inv.getTierDiscountAmount() > 0 || inv.getPointsDiscountAmount() > 0) { %>
                                        <div style="color:#1b4332;">
                                            Ưu đãi:
                                            <%= inv.getTierDiscountAmount() > 0 ? ("Hạng -" + nf.format(inv.getTierDiscountAmount()) + "₫ ") : "" %>
                                            <%= inv.getPointsDiscountAmount() > 0 ? ("Đổi " + inv.getPointsUsed() + "đ -" + nf.format(inv.getPointsDiscountAmount()) + "₫") : "" %>
                                        </div>
                                    <% } %>
                                    <div>Sau ưu đãi: <strong><%= nf.format(inv.getTotalAmount()) %>₫</strong></div>
                                    <div>Cọc đã trừ: <strong><%= nf.format(shownDep) %>₫</strong></div>
                                    <div>Đã thanh toán thêm: <strong><%= nf.format(inv.getPaidAmount()) %>₫</strong></div>
                                    <div>
                                        Còn lại cần đóng:
                                        <strong style='color:<%= invRem <= 0.01 ? "#1f4e37" : "#9e2a2b" %>;'>
                                            <%= nf.format(invRem) %>₫
                                        </strong>
                                    </div>
                                    <% if (invPayments != null && !invPayments.isEmpty()) { %>
                                        <div style="margin-top:4px; padding-top:4px; border-top:1px dashed #ddd;">
                                            <strong>Giao dịch:</strong>
                                            <% for (Payment p : invPayments) { %>
                                                <div>
                                                    <%= ValidationUtils.esc(p.getPaymentCode()) %> · <%= ValidationUtils.esc(p.getTransactionType()) %>:
                                                    <strong><%= nf.format(p.getAmount()) %>₫</strong> (<%= ValidationUtils.esc(p.getPaymentMethod()) %>)
                                                </div>
                                            <% } %>
                                        </div>
                                    <% } %>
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
                                          style="display:inline-flex; gap:6px; align-items:center; flex-wrap:wrap; justify-content:flex-end;">
                                        <input type="hidden" name="action" value="addService"/>
                                        <input type="hidden" name="stayId" value="<%= s.getStayId() %>"/>
                                        <select name="serviceId" class="form-control" required style="width:140px;">
                                            <% if (activeServices != null) {
                                                   for (Service sv : activeServices) { %>
                                                <option value="<%= sv.getServiceId() %>"><%= ValidationUtils.esc(sv.getServiceName()) %> (<%= nf.format(sv.getUnitPrice()) %>₫)</option>
                                            <%     }
                                               } %>
                                        </select>
                                        <input type="number" name="quantity" class="form-control" value="1" min="1" style="width:55px;"/>
                                        <input type="text" name="notes" class="form-control" placeholder="Ghi chú DV" style="width:110px;"/>
                                        <button type="submit" class="btn btn-sm btn-primary">+ Dịch vụ</button>
                                    </form>
                                    <form method="post" action="<%= ctx %>/staff/stays"
                                          style="display:inline-flex; gap:6px; align-items:center; flex-wrap:wrap; justify-content:flex-end;">
                                        <input type="hidden" name="action" value="upgrade"/>
                                        <input type="hidden" name="stayId" value="<%= s.getStayId() %>"/>
                                        <select name="newRoomId" class="form-control" required style="width:135px;">
                                            <option value="">Đổi phòng...</option>
                                            <% if (availableRooms != null) {
                                                   for (Room ar : availableRooms) { %>
                                                <option value="<%= ar.getRoomId() %>">P.<%= ValidationUtils.esc(ar.getRoomNumber()) %> (<%= nf.format(ar.getPricePerNight()) %>₫)</option>
                                            <%     }
                                               } %>
                                        </select>
                                        <input type="text" name="reason" class="form-control" placeholder="Lý do đổi" style="width:105px;"/>
                                        <button type="submit" class="btn btn-sm btn-secondary">Đổi phòng</button>
                                    </form>
                                    <form method="post" action="<%= ctx %>/staff/stays"
                                          style="display:inline-flex; gap:6px; align-items:center; flex-wrap:wrap; justify-content:flex-end;">
                                        <input type="hidden" name="action" value="checkout"/>
                                        <input type="hidden" name="stayId" value="<%= s.getStayId() %>"/>
                                        <input type="number" name="surcharge" class="form-control" placeholder="Phụ thu"
                                               min="0" step="1000" style="width:85px;"/>
                                        <input type="number" name="pointsToRedeem" class="form-control"
                                               placeholder='<%= cust != null ? ("Đổi điểm (có " + cust.getLoyaltyPoints() + ")") : "Đổi điểm" %>'
                                               min="0" max='<%= cust != null ? cust.getLoyaltyPoints() : 0 %>' step="1" style="width:115px;"/>
                                        <button type="submit" class="btn btn-sm btn-warning">Trả phòng</button>
                                    </form>
                                </div>
                            <% } %>
                            <% if (inv != null && !"Paid".equals(inv.getPaymentStatus()) && !"Refunded".equals(inv.getPaymentStatus())) {
                                double invRem = Math.max(0.0, inv.getFinalPayable() - inv.getPaidAmount());
                                if (invRem > 0.01) {
                            %>
                                <form method="post" action="<%= ctx %>/staff/stays"
                                      style="display:inline-flex; gap:6px; align-items:center; margin-top:4px; flex-wrap:wrap; justify-content:flex-end;">
                                    <input type="hidden" name="action" value="pay"/>
                                    <input type="hidden" name="invoiceId" value="<%= inv.getInvoiceId() %>"/>
                                    <input type="number" name="amount" class="form-control" required min="1"
                                           max="<%= (long) Math.ceil(invRem) %>" step="1000"
                                           value="<%= (long) Math.round(invRem) %>" style="width:105px;"/>
                                    <select name="paymentMethod" class="form-control" style="width:105px;">
                                        <option value="Cash">Tiền mặt</option>
                                        <option value="BankTransfer">Chuyển khoản</option>
                                        <option value="Card">Thẻ</option>
                                        <option value="EWallet">Ví điện tử</option>
                                    </select>
                                    <button type="submit" class="btn btn-sm btn-success">Thu tiền</button>
                                </form>
                            <%  }
                               } %>
                            <% if (inv != null && inv.getPaidAmount() > 0.01) { %>
                                <form method="post" action="<%= ctx %>/staff/stays"
                                      onsubmit="return confirm('Xác nhận hoàn tiền cho hóa đơn <%= ValidationUtils.esc(inv.getInvoiceCode()) %>?');"
                                      style="display:inline-flex; gap:6px; align-items:center; margin-top:4px; flex-wrap:wrap; justify-content:flex-end;">
                                    <input type="hidden" name="action" value="refund"/>
                                    <input type="hidden" name="invoiceId" value="<%= inv.getInvoiceId() %>"/>
                                    <input type="number" name="amount" class="form-control" required min="1"
                                           max="<%= (long) Math.round(inv.getPaidAmount()) %>" step="1000"
                                           value="<%= (long) Math.round(inv.getPaidAmount()) %>" style="width:95px;"/>
                                    <select name="paymentMethod" class="form-control" style="width:100px;">
                                        <option value="BankTransfer">Chuyển khoản</option>
                                        <option value="Cash">Tiền mặt</option>
                                        <option value="Card">Thẻ</option>
                                        <option value="EWallet">Ví điện tử</option>
                                    </select>
                                    <button type="submit" class="btn btn-sm btn-danger">Hoàn tiền</button>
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
