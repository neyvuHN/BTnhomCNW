<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, java.time.LocalDate, dao.BookingDAO, model.Booking, model.Customer, model.Payment, model.RoomType, utils.AppConstants, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />

<%
    String ctx = request.getContextPath();
    List<Booking> bookings = (List<Booking>) request.getAttribute("bookings");
    List<Customer> customers = (List<Customer>) request.getAttribute("customers");
    List<RoomType> roomTypes = (List<RoomType>) request.getAttribute("roomTypes");
    List<Payment> pendingPayments = (List<Payment>) request.getAttribute("pendingPayments");
    List<Payment> allBookingPayments = (List<Payment>) request.getAttribute("allBookingPayments");
    Map<Integer, String> bookingCodeMap = (Map<Integer, String>) request.getAttribute("bookingCodeMap");
    Map<Integer, BookingDAO.CancellationQuote> cancelQuoteMap = (Map<Integer, BookingDAO.CancellationQuote>) request.getAttribute("cancelQuoteMap");
    Map<Integer, Double> refundableNoShowMap = (Map<Integer, Double>) request.getAttribute("refundableNoShowMap");
    Map<String, String> policyMap = (Map<String, String>) request.getAttribute("policyMap");
    int overdueDepositCount = request.getAttribute("overdueDepositCount") != null ? (Integer) request.getAttribute("overdueDepositCount") : 0;
    boolean isAdmin = Boolean.TRUE.equals(request.getAttribute("isAdmin"));

    String keyword = ValidationUtils.esc((String) request.getAttribute("keyword"));
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    String selectedSource = (String) request.getAttribute("selectedSource");
    String checkInFrom = (String) request.getAttribute("checkInFrom");
    String checkInTo = (String) request.getAttribute("checkInTo");
    String todayDate = (String) request.getAttribute("todayDate");
    String tomorrowDate = (String) request.getAttribute("tomorrowDate");
    Integer preselectedCustomerId = (Integer) request.getAttribute("preselectedCustomerId");
    boolean openWalkIn = Boolean.TRUE.equals(request.getAttribute("openWalkInModal"));
    LocalDate todayLocal = LocalDate.now();
    long nowMs = System.currentTimeMillis();

    int noshowWaitHours = 6;
    int holdMinutes = AppConstants.DEFAULT_HOLD_MINUTES;
    int depositPct = (int) Math.round(AppConstants.DEFAULT_DEPOSIT_RATE * 100);
    if (policyMap != null) {
        try { noshowWaitHours = Integer.parseInt(policyMap.getOrDefault("noshow_wait_hours", "6")); } catch (Exception ignored) {}
        try { holdMinutes = Integer.parseInt(policyMap.getOrDefault("pending_hold_minutes", "15")); } catch (Exception ignored) {}
        try { depositPct = (int) Math.round(Double.parseDouble(policyMap.getOrDefault("deposit_rate", "0.20")) * 100); } catch (Exception ignored) {}
    }

    String error = (String) request.getAttribute("ERROR");
    String success = (String) request.getAttribute("SUCCESS");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">VẬN HÀNH LỄ TÂN</div>
        <h2>Quản lý Đơn đặt phòng, Đặt cọc &amp; Hủy / NoShow</h2>
        <p class="page-subtitle">Duyệt đơn trực tuyến (giữ chỗ <%= holdMinutes %>p), xác nhận cọc <%= depositPct %>%, hoàn tiền hủy theo mốc, xử lý NoShow và tạo đơn tại quầy.</p>
    </div>
    <div style="display: flex; gap: 10px; flex-wrap: wrap;">
        <button type="button" class="btn btn-outline" onclick="openModal('paymentHistoryModal')">
            Lịch sử Cọc &amp; Hoàn tiền (<%= allBookingPayments != null ? allBookingPayments.size() : 0 %>)
        </button>
        <button type="button" class="btn" onclick="openModal('walkInModal')">+ Tạo đơn tại quầy (Walk-in)</button>
    </div>
</div>

<% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<% if (overdueDepositCount > 0) { %>
    <div class="error" style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 10px;">
        <span>Có <strong><%= overdueDepositCount %></strong> đơn đã xác nhận nhưng <strong>quá hạn thanh toán tiền cọc</strong>.</span>
        <a class="btn btn-danger btn-sm" href="<%= ctx %>/staff/bookings?status=OVERDUE_DEPOSIT">Lọc đơn quá hạn cọc</a>
    </div>
<% } %>

<% if (pendingPayments != null && !pendingPayments.isEmpty()) { %>
<div class="panel" style="border-left: 4px solid var(--accent-primary);">
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px;">
        <div>
            <div class="eyebrow">HÀNG ĐỢI CẦN XÁC NHẬN</div>
            <h3 style="margin: 0;">Giao dịch Đặt cọc &amp; Hoàn tiền đang chờ xử lý (<%= pendingPayments.size() %>)</h3>
        </div>
    </div>
    <div class="table-wrap">
        <table class="bt-table">
            <thead>
                <tr>
                    <th>Mã GD / Thời gian</th>
                    <th>Đơn đặt phòng</th>
                    <th>Khách hàng</th>
                    <th>Loại / Số tiền</th>
                    <th>Phương thức &amp; Tham chiếu</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
            <% for (Payment p : pendingPayments) {
                String bCode = (p.getBookingId() != null && bookingCodeMap != null)
                        ? bookingCodeMap.getOrDefault(p.getBookingId(), "#" + p.getBookingId()) : "—";
                boolean isDeposit = AppConstants.TX_DEPOSIT.equals(p.getTransactionType());
            %>
                <tr>
                    <td>
                        <strong><%= ValidationUtils.esc(p.getPaymentCode()) %></strong>
                        <div style="font-size: 11.5px; color: var(--text-muted);"><%= p.getPaymentTime() != null ? p.getPaymentTime().toString().substring(0, 16) : "" %></div>
                    </td>
                    <td><strong><%= ValidationUtils.esc(bCode) %></strong></td>
                    <td><%= ValidationUtils.esc(p.getCustomerName()) %></td>
                    <td>
                        <span class='badge <%= isDeposit ? "badge-warning" : "badge-info" %>'><%= isDeposit ? "Đặt cọc" : "Hoàn tiền" %></span>
                        <div style="margin-top: 4px;"><strong><%= String.format("%,.0f", p.getAmount()) %>₫</strong></div>
                    </td>
                    <td>
                        <div><%= ValidationUtils.esc(p.getPaymentMethod()) %> · <%= p.getReferenceCode() != null ? ValidationUtils.esc(p.getReferenceCode()) : "—" %></div>
                        <% if (p.getNotes() != null && !p.getNotes().isEmpty()) { %>
                            <div style="font-size: 11.5px; color: var(--text-muted);"><%= ValidationUtils.esc(p.getNotes()) %></div>
                        <% } %>
                    </td>
                    <td>
                        <div style="display: flex; gap: 6px; flex-wrap: wrap;">
                            <% if (isDeposit) { %>
                                <form action="<%= ctx %>/staff/bookings" method="post" style="display:inline;">
                                    <input type="hidden" name="action" value="confirmDeposit">
                                    <input type="hidden" name="paymentId" value="<%= p.getPaymentId() %>">
                                    <button type="submit" class="btn btn-sm">Xác nhận nhận cọc</button>
                                </form>
                                <button type="button" class="btn btn-danger btn-sm"
                                        onclick='openRejectDepositModal(<%= p.getPaymentId() %>, "<%= ValidationUtils.esc(p.getPaymentCode()) %>")'>
                                    Từ chối GD
                                </button>
                            <% } else { %>
                                <button type="button" class="btn btn-sm"
                                        onclick='openConfirmRefundModal(<%= p.getPaymentId() %>, "<%= ValidationUtils.esc(p.getPaymentCode()) %>", "<%= String.format("%,.0f", p.getAmount()) %>₫")'>
                                    Xác nhận đã hoàn tiền
                                </button>
                            <% } %>
                        </div>
                    </td>
                </tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>
<% } %>

<div class="panel">
    <div class="toolbar">
        <form class="filter-form" action="<%= ctx %>/staff/bookings" method="get">
            <input type="text" name="keyword" value="<%= keyword %>" placeholder="Mã đơn, tên khách, SĐT..." style="min-width: 200px;">
            <select name="status">
                <option value="">Tất cả trạng thái</option>
                <option value="Pending" <%= "Pending".equals(selectedStatus) ? "selected" : "" %>>Pending (Chờ duyệt <%= holdMinutes %>p)</option>
                <option value="Confirmed" <%= "Confirmed".equals(selectedStatus) ? "selected" : "" %>>Confirmed (Đã xác nhận)</option>
                <option value="OVERDUE_DEPOSIT" <%= "OVERDUE_DEPOSIT".equals(selectedStatus) ? "selected" : "" %>>Quá hạn thanh toán cọc</option>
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
                    <th>Tổng / Cọc / Thanh toán</th>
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
                    boolean isConfirmed = AppConstants.BOOKING_CONFIRMED.equals(st);
                    boolean canCancel = isPending || isConfirmed;
                    boolean canNoShow = isConfirmed && b.getCheckInDate() != null && !b.getCheckInDate().toLocalDate().isAfter(todayLocal);
                    double remainingDep = Math.max(0.0, b.getRequiredDeposit() - b.getPaidDeposit());
                    boolean isOverdueDeposit = isConfirmed && remainingDep > 0.01 && b.getDepositDueAt() != null && b.getDepositDueAt().getTime() < nowMs;
                    BookingDAO.CancellationQuote cq = (cancelQuoteMap != null) ? cancelQuoteMap.get(b.getBookingId()) : null;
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
                        <% } else if (isPending || isConfirmed) { %>
                            <div style="font-size: 11.5px; color: var(--text-muted); margin-top: 2px;">Chưa phân phòng cụ thể</div>
                        <% } %>
                    </td>
                    <td>
                        <div><%= b.getCheckInDate() %> &rarr; <%= b.getCheckOutDate() %></div>
                        <% if (isPending && b.getHoldExpiresAt() != null) { %>
                            <div style="font-size: 11.5px; color: var(--warning-text);">Giữ đến: <%= b.getHoldExpiresAt().toString().substring(0, 16) %></div>
                        <% } else if (isOverdueDeposit) { %>
                            <div style="font-size: 11.5px; color: var(--danger-text); font-weight: 600;">Quá hạn cọc!</div>
                        <% } else if (isConfirmed && remainingDep > 0.01 && b.getDepositDueAt() != null) { %>
                            <div style="font-size: 11.5px; color: var(--info-text);">Hạn cọc: <%= b.getDepositDueAt().toString().substring(0, 16) %></div>
                        <% } %>
                    </td>
                    <td>
                        <%
                            boolean hasInv = b.getInvoiceCode() != null && !b.getInvoiceCode().isEmpty();
                            double displayTotal = hasInv && b.getInvoiceTotalAmount() > 0 ? b.getInvoiceTotalAmount() : b.getEstimatedTotal();
                            double invRemaining = hasInv ? Math.max(0.0, b.getInvoiceFinalPayable() - b.getInvoicePaidAmount()) : Math.max(0.0, b.getEstimatedTotal() - b.getPaidDeposit());
                            String invPaySt = b.getInvoicePaymentStatus();
                        %>
                        <div><strong>Tổng: <%= String.format("%,.0f", displayTotal) %>₫</strong></div>
                        <div style="font-size: 11.5px; color: var(--text-muted);">
                            Cọc: <strong style='color: <%= remainingDep <= 0.01 ? "var(--success-text)" : "var(--warning-text)" %>;'><%= String.format("%,.0f", b.getPaidDeposit()) %>₫</strong> / <%= String.format("%,.0f", b.getRequiredDeposit()) %>₫
                        </div>
                        <% if (hasInv) { %>
                            <div style="font-size: 11.5px; color: var(--text-muted);">
                                Đã TT HĐ: <strong><%= String.format("%,.0f", b.getInvoicePaidAmount()) %>₫</strong> ·
                                Còn lại: <strong style='color: <%= invRemaining <= 0.01 ? "var(--success-text)" : "var(--danger-text)" %>;'><%= String.format("%,.0f", invRemaining) %>₫</strong>
                            </div>
                            <div style="margin-top: 3px;">
                                <span class='badge <%= "Paid".equals(invPaySt) ? "badge-success" : ("PartiallyPaid".equals(invPaySt) ? "badge-warning" : "badge-danger") %>'>
                                    <%= "Paid".equals(invPaySt) ? "Đã đóng đủ" : ("PartiallyPaid".equals(invPaySt) ? "Đóng 1 phần" : "Chưa đóng HĐ") %>
                                </span>
                            </div>
                        <% } else { %>
                            <div style="font-size: 11.5px; color: var(--text-muted);">
                                Còn lại (ước tính): <strong><%= String.format("%,.0f", invRemaining) %>₫</strong>
                            </div>
                            <div style="margin-top: 3px;">
                                <span class='badge <%= remainingDep <= 0.01 ? "badge-success" : "badge-warning" %>'>
                                    <%= remainingDep <= 0.01 ? "Đã đóng đủ cọc" : "Chưa đóng đủ cọc" %>
                                </span>
                            </div>
                        <% } %>
                    </td>
                    <td><span class='badge <%= badgeCls %>'><%= ValidationUtils.esc(st) %></span></td>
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
                                    data-money="<%= String.format("%,.0f", displayTotal) %>₫"
                                    data-reqdep="<%= String.format("%,.0f", b.getRequiredDeposit()) %>₫"
                                    data-paiddep="<%= String.format("%,.0f", b.getPaidDeposit()) %>₫"
                                    data-invcode="<%= ValidationUtils.esc(b.getInvoiceCode()) %>"
                                    data-invpaid="<%= String.format("%,.0f", b.getInvoicePaidAmount()) %>₫"
                                    data-remaining="<%= String.format("%,.0f", invRemaining) %>₫"
                                    data-remainingnum="<%= (long) Math.round(invRemaining) %>"
                                    data-paystatus='<%= hasInv ? ("Paid".equals(invPaySt) ? "Đã đóng đủ (Paid)" : ("PartiallyPaid".equals(invPaySt) ? "Đóng một phần (PartiallyPaid)" : "Chưa thanh toán (Unpaid)")) : (remainingDep <= 0.01 ? "Đã đóng đủ cọc (Chờ xuất HĐ)" : "Chưa đóng đủ cọc") %>'
                                    data-paybadge='<%= hasInv ? ("Paid".equals(invPaySt) ? "badge-success" : ("PartiallyPaid".equals(invPaySt) ? "badge-warning" : "badge-danger")) : (remainingDep <= 0.01 ? "badge-success" : "badge-warning") %>'
                                    data-staylink='<%= (AppConstants.BOOKING_CHECKED_IN.equals(st) || AppConstants.BOOKING_COMPLETED.equals(st)) ? (ctx + "/staff/stays?keyword=" + java.net.URLEncoder.encode(b.getCustomerName(), "UTF-8")) : "" %>'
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
                            <% if (isConfirmed && remainingDep > 0.01) { %>
                                <button type="button" class="btn btn-sm"
                                        onclick='openRecordDepositModal(<%= b.getBookingId() %>, "<%= ValidationUtils.esc(b.getBookingCode()) %>", <%= (long) Math.ceil(remainingDep) %>, <%= (long) Math.max(0, b.getEstimatedTotal() - b.getPaidDeposit()) %>)'>
                                    Thu cọc
                                </button>
                            <% } %>
                            <% if (canNoShow) { %>
                                <button type="button" class="btn btn-danger btn-sm"
                                        onclick='openNoShowModal(<%= b.getBookingId() %>, "<%= ValidationUtils.esc(b.getBookingCode()) %>", <%= (long) b.getPaidDeposit() %>)'>
                                    NoShow
                                </button>
                            <% } %>
                            <% if (canCancel) { %>
                                <button type="button" class="btn btn-outline btn-sm"
                                        data-bookingid="<%= b.getBookingId() %>"
                                        data-code="<%= ValidationUtils.esc(b.getBookingCode()) %>"
                                        data-paid="<%= (long) (cq != null ? cq.getPaidDeposit() : 0) %>"
                                        data-days="<%= cq != null ? cq.getDaysBeforeCheckIn() : 0 %>"
                                        data-pct="<%= cq != null ? cq.getRefundPercent() : 0 %>"
                                        data-refund="<%= (long) (cq != null ? cq.getRefundAmount() : 0) %>"
                                        data-forfeit="<%= (long) (cq != null ? cq.getForfeitedAmount() : 0) %>"
                                        onclick="openCancelPolicyModal(this)">
                                    Hủy
                                </button>
                            <% } %>
                            <% Double noShowRem = (refundableNoShowMap != null) ? refundableNoShowMap.get(b.getBookingId()) : null;
                               if (AppConstants.BOOKING_NO_SHOW.equals(st) && isAdmin && noShowRem != null && noShowRem > 0.01) { %>
                                <button type="button" class="btn btn-outline btn-sm"
                                        onclick='openNoShowExceptionModal(<%= b.getBookingId() %>, "<%= ValidationUtils.esc(b.getBookingCode()) %>", <%= (long) Math.floor(noShowRem) %>)'>
                                    Hoàn ngoại lệ
                                </button>
                            <% } %>
                            <% if (isConfirmed) { %>
                                <a class="btn btn-secondary btn-sm" href="<%= ctx %>/staff/stays?bookingId=<%= b.getBookingId() %>">Nhận phòng</a>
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
    <div class="bt-modal" style="max-width: 640px;">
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

                <div style="padding: 12px; background: var(--bg-warm-tint); border-radius: var(--radius-sm); margin-bottom: 12px;">
                    <label style="display: flex; align-items: center; gap: 8px; cursor: pointer; font-weight: 600;">
                        <input type="checkbox" name="collectDepositNow" value="1" id="wiCollectDeposit" onchange="toggleWalkInDeposit()">
                        Ghi nhận thu tiền cọc (<%= depositPct %>%) ngay tại thời điểm tạo đơn
                    </label>
                    <div id="wiDepositFields" style="display: none; grid-template-columns: 1fr 1fr; gap: 10px; margin-top: 10px;">
                        <div class="form-row" style="margin-bottom: 0;">
                            <label>Phương thức thu cọc</label>
                            <select name="depositMethod">
                                <option value="Cash">Tiền mặt (Cash)</option>
                                <option value="BankTransfer">Chuyển khoản (BankTransfer)</option>
                                <option value="Card">Thẻ (Card)</option>
                                <option value="EWallet">Ví điện tử (EWallet)</option>
                            </select>
                        </div>
                        <div class="form-row" style="margin-bottom: 0;">
                            <label>Mã tham chiếu</label>
                            <input type="text" name="depositRefCode" placeholder="Số biên lai / mã CK...">
                        </div>
                    </div>
                </div>

                <div class="form-row" style="margin-bottom: 10px;">
                    <label style="display: flex; align-items: center; gap: 8px; cursor: pointer; font-weight: 600;">
                        <input type="checkbox" name="checkInNow" value="1">
                        Nhận phòng ngay sau khi tạo đơn (chuyển sang phân phòng Check-in)
                    </label>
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

<!-- Modal Tu choi don Pending -->
<div id="reasonModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3 id="reasonModalTitle">Từ chối đơn</h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('reasonModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/staff/bookings" method="post">
            <input type="hidden" name="action" id="reasonAction">
            <input type="hidden" name="bookingId" id="reasonBookingId">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div class="form-row">
                    <label>Nhập lý do từ chối đơn <span id="reasonBookingCode"></span></label>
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

<!-- Modal Huy don kem tinh toan chinh sach hoan coc -->
<div id="cancelPolicyModal" class="bt-modal-backdrop">
    <div class="bt-modal" style="max-width: 520px;">
        <div class="bt-modal-header">
            <h3>Hủy đơn <span id="cpCode"></span> &amp; Xử lý tiền cọc</h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('cancelPolicyModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/staff/bookings" method="post">
            <input type="hidden" name="action" value="cancel">
            <input type="hidden" name="bookingId" id="cpBookingId">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div id="cpPolicyBox" style="padding: 12px; background: var(--bg-warm-tint); border-radius: var(--radius-sm); font-size: 13px; margin-bottom: 14px; line-height: 1.55;"></div>
                <div class="form-row">
                    <label>Lý do hủy đơn *</label>
                    <input type="text" name="reason" id="cpReason" required value="Hủy theo yêu cầu của khách">
                </div>
                <div id="cpRefundOptions" style="display:none;">
                    <div class="form-row">
                        <label style="display:flex; align-items:center; gap:8px; cursor:pointer;">
                            <input type="checkbox" name="immediateRefund" value="1" checked>
                            Xác nhận đã chuyển hoàn tiền cọc ngay (Completed)
                        </label>
                    </div>
                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 10px;">
                        <div class="form-row">
                            <label>Phương thức hoàn</label>
                            <select name="refundMethod">
                                <option value="BankTransfer">Chuyển khoản (BankTransfer)</option>
                                <option value="Cash">Tiền mặt (Cash)</option>
                                <option value="EWallet">Ví điện tử (EWallet)</option>
                                <option value="Card">Thẻ (Card)</option>
                            </select>
                        </div>
                        <div class="form-row">
                            <label>Mã tham chiếu hoàn tiền</label>
                            <input type="text" name="referenceCode" placeholder="Mã UNC / biên lai...">
                        </div>
                    </div>
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('cancelPolicyModal')">Đóng</button>
                <button type="submit" class="btn btn-danger btn-sm">Xác nhận hủy đơn</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Thu coc truc tiep tai quay -->
<div id="recordDepositModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3>Ghi nhận đặt cọc đơn <span id="rdCode"></span></h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('recordDepositModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/staff/bookings" method="post">
            <input type="hidden" name="action" value="recordDeposit">
            <input type="hidden" name="bookingId" id="rdBookingId">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div class="form-row">
                    <label>Số tiền cọc thu (VNĐ) *</label>
                    <input type="number" name="amount" id="rdAmount" min="1000" step="1000" required>
                </div>
                <div class="form-row">
                    <label>Phương thức thanh toán *</label>
                    <select name="paymentMethod" required>
                        <option value="Cash">Tiền mặt (Cash)</option>
                        <option value="BankTransfer">Chuyển khoản (BankTransfer)</option>
                        <option value="Card">Thẻ (Card)</option>
                        <option value="EWallet">Ví điện tử (EWallet)</option>
                    </select>
                </div>
                <div class="form-row">
                    <label>Mã tham chiếu / Biên lai</label>
                    <input type="text" name="referenceCode" placeholder="Số biên lai hoặc mã chuyển khoản...">
                </div>
                <div class="form-row" style="margin-bottom:0;">
                    <label>Ghi chú</label>
                    <input type="text" name="notes" placeholder="Thu tiền cọc tại quầy">
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('recordDepositModal')">Đóng</button>
                <button type="submit" class="btn btn-sm">Xác nhận thu cọc</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Tu choi giao dich coc -->
<div id="rejectDepositModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3>Từ chối giao dịch cọc <span id="rejDepCode"></span></h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('rejectDepositModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/staff/bookings" method="post">
            <input type="hidden" name="action" value="rejectDeposit">
            <input type="hidden" name="paymentId" id="rejDepPaymentId">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div class="form-row" style="margin-bottom:0;">
                    <label>Lý do từ chối giao dịch *</label>
                    <input type="text" name="reason" required value="Chưa nhận được tiền chuyển khoản / sai mã tham chiếu">
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('rejectDepositModal')">Đóng</button>
                <button type="submit" class="btn btn-danger btn-sm">Từ chối giao dịch</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Xac nhan hoan tien -->
<div id="confirmRefundModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3>Xác nhận hoàn tiền <span id="crCode"></span></h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('confirmRefundModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/staff/bookings" method="post">
            <input type="hidden" name="action" value="confirmRefund">
            <input type="hidden" name="paymentId" id="crPaymentId">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <p style="margin-top:0; font-size:13.5px;">Số tiền hoàn: <strong id="crAmount"></strong></p>
                <div class="form-row">
                    <label>Phương thức hoàn tiền *</label>
                    <select name="paymentMethod" required>
                        <option value="BankTransfer">Chuyển khoản (BankTransfer)</option>
                        <option value="Cash">Tiền mặt (Cash)</option>
                        <option value="EWallet">Ví điện tử (EWallet)</option>
                        <option value="Card">Thẻ (Card)</option>
                    </select>
                </div>
                <div class="form-row">
                    <label>Mã tham chiếu giao dịch *</label>
                    <input type="text" name="referenceCode" required placeholder="Mã UNC / phiếu chi...">
                </div>
                <div class="form-row" style="margin-bottom:0;">
                    <label>Ghi chú</label>
                    <input type="text" name="notes" placeholder="Đã chuyển hoàn tiền cọc cho khách">
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('confirmRefundModal')">Đóng</button>
                <button type="submit" class="btn btn-sm">Xác nhận đã hoàn tiền</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Xu ly NoShow -->
<div id="noShowModal" class="bt-modal-backdrop">
    <div class="bt-modal" style="max-width: 520px;">
        <div class="bt-modal-header">
            <h3>Xác nhận NoShow đơn <span id="nsCode"></span></h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('noShowModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/staff/bookings" method="post">
            <input type="hidden" name="action" value="noshow">
            <input type="hidden" name="bookingId" id="nsBookingId">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div style="padding: 10px 12px; background: var(--danger-bg); color: var(--danger-text); border-radius: var(--radius-sm); font-size: 13px; margin-bottom: 12px;">
                    Quy định chờ nhận phòng: <strong><%= noshowWaitHours %> giờ</strong>.
                    Mặc định khi NoShow: <strong>Không hoàn tiền cọc</strong> (<span id="nsPaidText"></span>) và giải phóng phòng.
                </div>
                <div class="form-row">
                    <label>Ghi chú / Lý do NoShow *</label>
                    <input type="text" name="reason" required value="Khách không đến nhận phòng sau thời hạn chờ quy định">
                </div>
                <% if (isAdmin) { %>
                <div id="nsAdminExceptionWrap" style="display:none; padding: 12px; background: var(--bg-warm-tint); border-radius: var(--radius-sm); margin-top: 8px;">
                    <label style="display:flex; align-items:center; gap:8px; cursor:pointer; font-weight: 600;">
                        <input type="checkbox" name="adminExceptionRefund" value="1" id="nsAdminExcCheck" onchange="toggleNoShowExceptionFields()">
                        [Admin] Chấp thuận ngoại lệ hoàn tiền cọc
                    </label>
                    <div id="nsAdminExcFields" style="display:none; margin-top: 10px;">
                        <div class="form-row">
                            <label>Số tiền hoàn ngoại lệ (VNĐ)</label>
                            <input type="number" name="exceptionRefundAmount" id="nsExcAmount" min="1000" step="1000">
                        </div>
                        <div style="display:grid; grid-template-columns: 1fr 1fr; gap: 10px;">
                            <div class="form-row" style="margin-bottom:0;">
                                <label>Phương thức</label>
                                <select name="refundMethod">
                                    <option value="BankTransfer">BankTransfer</option>
                                    <option value="Cash">Cash</option>
                                    <option value="EWallet">EWallet</option>
                                </select>
                            </div>
                            <div class="form-row" style="margin-bottom:0;">
                                <label>Mã tham chiếu</label>
                                <input type="text" name="referenceCode" placeholder="Mã UNC...">
                            </div>
                        </div>
                    </div>
                </div>
                <% } %>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('noShowModal')">Đóng</button>
                <button type="submit" class="btn btn-danger btn-sm">Xác nhận NoShow</button>
            </div>
        </form>
    </div>
</div>

<% if (isAdmin) { %>
<!-- Modal Admin hoan ngoai le cho don da NoShow -->
<div id="noShowExceptionModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3>[Admin] Hoàn cọc ngoại lệ NoShow <span id="nseCode"></span></h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('noShowExceptionModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/staff/bookings" method="post">
            <input type="hidden" name="action" value="noshowExceptionRefund">
            <input type="hidden" name="bookingId" id="nseBookingId">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div class="form-row">
                    <label>Số tiền hoàn ngoại lệ (VNĐ) *</label>
                    <input type="number" name="refundAmount" id="nseAmount" min="1000" step="1000" required>
                </div>
                <div class="form-row">
                    <label>Phương thức hoàn *</label>
                    <select name="refundMethod" required>
                        <option value="BankTransfer">Chuyển khoản (BankTransfer)</option>
                        <option value="Cash">Tiền mặt (Cash)</option>
                        <option value="EWallet">Ví điện tử (EWallet)</option>
                    </select>
                </div>
                <div class="form-row">
                    <label>Mã tham chiếu</label>
                    <input type="text" name="referenceCode" placeholder="Mã UNC / phiếu chi...">
                </div>
                <div class="form-row" style="margin-bottom:0;">
                    <label>Lý do chấp thuận ngoại lệ *</label>
                    <input type="text" name="reason" required placeholder="VD: Khách gặp sự cố bất khả kháng, có xác nhận...">
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('noShowExceptionModal')">Đóng</button>
                <button type="submit" class="btn btn-sm">Phê duyệt hoàn tiền</button>
            </div>
        </form>
    </div>
</div>
<% } %>

<!-- Modal Lich su giao dich Coc & Hoan tien -->
<div id="paymentHistoryModal" class="bt-modal-backdrop">
    <div class="bt-modal" style="max-width: 780px;">
        <div class="bt-modal-header">
            <h3>Lịch sử Giao dịch Đặt cọc &amp; Hoàn tiền</h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('paymentHistoryModal')">&times;</button>
        </div>
        <div class="bt-modal-body" style="max-height: 70vh; overflow-y: auto;">
            <div class="table-wrap">
                <table class="bt-table">
                    <thead>
                        <tr>
                            <th>Mã GD</th>
                            <th>Đơn</th>
                            <th>Khách hàng</th>
                            <th>Loại</th>
                            <th>Số tiền</th>
                            <th>Phương thức / Ref</th>
                            <th>Trạng thái</th>
                        </tr>
                    </thead>
                    <tbody>
                    <% if (allBookingPayments != null && !allBookingPayments.isEmpty()) {
                        for (Payment p : allBookingPayments) {
                            String bCode = (p.getBookingId() != null && bookingCodeMap != null)
                                    ? bookingCodeMap.getOrDefault(p.getBookingId(), "#" + p.getBookingId()) : "—";
                            String pst = p.getStatus();
                            String pbd = AppConstants.TX_STATUS_COMPLETED.equals(pst) ? "badge-success"
                                    : (AppConstants.TX_STATUS_PENDING.equals(pst) ? "badge-warning" : "badge-danger");
                    %>
                        <tr>
                            <td>
                                <strong><%= ValidationUtils.esc(p.getPaymentCode()) %></strong>
                                <div style="font-size: 11px; color: var(--text-muted);"><%= p.getPaymentTime() != null ? p.getPaymentTime().toString().substring(0, 16) : "" %></div>
                            </td>
                            <td><%= ValidationUtils.esc(bCode) %></td>
                            <td><%= ValidationUtils.esc(p.getCustomerName()) %></td>
                            <td><%= AppConstants.TX_DEPOSIT.equals(p.getTransactionType()) ? "Đặt cọc" : "Hoàn tiền" %></td>
                            <td><strong><%= String.format("%,.0f", p.getAmount()) %>₫</strong></td>
                            <td><%= ValidationUtils.esc(p.getPaymentMethod()) %><%= p.getReferenceCode() != null ? (" · " + ValidationUtils.esc(p.getReferenceCode())) : "" %></td>
                            <td><span class='badge <%= pbd %>'><%= ValidationUtils.esc(pst) %></span></td>
                        </tr>
                    <%  }
                       } else { %>
                        <tr><td colspan="7" style="text-align: center; color: var(--text-muted); padding: 20px;">Chưa có giao dịch đặt cọc hoặc hoàn tiền nào.</td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
        <div class="bt-modal-footer">
            <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('paymentHistoryModal')">Đóng</button>
        </div>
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
                <div style="color: var(--text-muted); font-size: 11px;">TỔNG TIỀN</div>
                <strong id="dtMoney"></strong>
            </div>
            <div style="grid-column: 1 / -1; padding: 12px; background: var(--bg-warm-tint); border: 1px solid var(--border-subtle); border-radius: var(--radius-sm);">
                <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:8px;">
                    <span style="font-size: 11px; font-weight: 700; color: var(--text-muted); text-transform: uppercase;">Tình trạng Thanh toán</span>
                    <span id="dtPayBadge" class="badge"></span>
                </div>
                <div style="display:grid; grid-template-columns: 1fr 1fr; gap: 8px 14px; font-size: 13px;">
                    <div><span style="color:var(--text-secondary);">Cọc đã đóng / Yêu cầu:</span><br><strong id="dtDepositInfo"></strong></div>
                    <div><span style="color:var(--text-secondary);">Đã thanh toán hóa đơn:</span><br><strong id="dtInvPaidInfo"></strong></div>
                    <div><span style="color:var(--text-secondary);">Còn lại cần đóng:</span><br><strong id="dtRemainingInfo"></strong></div>
                    <div><span style="color:var(--text-secondary);">Mã hóa đơn:</span><br><strong id="dtInvCodeInfo"></strong></div>
                </div>
            </div>
            <div style="grid-column: 1 / -1;">
                <div style="color: var(--text-muted); font-size: 11px;">YÊU CẦU BỔ SUNG</div>
                <div id="dtRequests" style="margin-top: 2px;"></div>
            </div>
            <div id="dtCancelBox" style="grid-column: 1 / -1; display:none; padding: 10px; background: var(--danger-bg); color: var(--danger-text); border-radius: var(--radius-sm);">
                <strong>Lý do từ chối / hủy / NoShow:</strong> <span id="dtCancelReason"></span>
            </div>
        </div>
        <div class="bt-modal-footer">
            <a id="dtStayLink" class="btn btn-sm" href="<%= ctx %>/staff/stays" style="display:none;">Mở Lưu trú &amp; Thu tiền</a>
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
    document.getElementById('dtDepositInfo').textContent = (d.paiddep || '0₫') + ' / ' + (d.reqdep || '0₫');
    document.getElementById('dtInvPaidInfo').textContent = d.invcode ? (d.invpaid || '0₫') : '0₫ (Chưa xuất HĐ)';
    var remEl = document.getElementById('dtRemainingInfo');
    remEl.textContent = d.remaining || '0₫';
    remEl.style.color = Number(d.remainingnum || 0) > 0 ? 'var(--danger-text)' : 'var(--success-text)';
    document.getElementById('dtInvCodeInfo').textContent = d.invcode || 'Chưa xuất';
    var payBadge = document.getElementById('dtPayBadge');
    payBadge.textContent = d.paystatus || '';
    payBadge.className = 'badge ' + (d.paybadge || '');
    var stayLink = document.getElementById('dtStayLink');
    if (d.staylink) {
        stayLink.href = d.staylink;
        stayLink.style.display = 'inline-flex';
    } else {
        stayLink.style.display = 'none';
    }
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
function toggleWalkInDeposit() {
    var cb = document.getElementById('wiCollectDeposit');
    var box = document.getElementById('wiDepositFields');
    box.style.display = cb && cb.checked ? 'grid' : 'none';
}
function openReasonModal(action, bookingId, code) {
    document.getElementById('reasonAction').value = action;
    document.getElementById('reasonBookingId').value = bookingId;
    document.getElementById('reasonBookingCode').textContent = code;
    document.getElementById('reasonModalTitle').textContent = 'Từ chối đơn ' + code;
    document.getElementById('reasonInput').value = 'Hết phòng hoặc không đạt điều kiện xác nhận';
    openModal('reasonModal');
}
function openCancelPolicyModal(btn) {
    var d = btn.dataset;
    var paid = Number(d.paid || 0);
    var refund = Number(d.refund || 0);
    var forfeit = Number(d.forfeit || 0);
    var pct = Number(d.pct || 0);
    var days = Number(d.days || 0);
    document.getElementById('cpBookingId').value = d.bookingid;
    document.getElementById('cpCode').textContent = d.code || '';
    var box = document.getElementById('cpPolicyBox');
    if (paid > 0) {
        box.innerHTML = 'Còn <strong>' + days + ' ngày</strong> tới ngày nhận phòng.<br>'
            + 'Tiền cọc đã đóng: <strong>' + formatVND(paid) + '</strong><br>'
            + 'Áp dụng chính sách hoàn <strong>' + pct + '%</strong>: Hoàn <strong style="color:var(--success-text);">'
            + formatVND(refund) + '</strong> · Khấu trừ <strong>' + formatVND(forfeit) + '</strong>.';
    } else {
        box.innerHTML = 'Đơn này chưa ghi nhận tiền cọc. Hủy đơn sẽ giải phóng phòng ngay lập tức.';
    }
    document.getElementById('cpRefundOptions').style.display = refund > 0 ? 'block' : 'none';
    openModal('cancelPolicyModal');
}
function openRecordDepositModal(bookingId, code, remainingDep, maxAllowable) {
    document.getElementById('rdBookingId').value = bookingId;
    document.getElementById('rdCode').textContent = code;
    var inp = document.getElementById('rdAmount');
    inp.value = remainingDep > 0 ? remainingDep : 100000;
    inp.max = maxAllowable;
    openModal('recordDepositModal');
}
function openRejectDepositModal(paymentId, code) {
    document.getElementById('rejDepPaymentId').value = paymentId;
    document.getElementById('rejDepCode').textContent = code;
    openModal('rejectDepositModal');
}
function openConfirmRefundModal(paymentId, code, amountText) {
    document.getElementById('crPaymentId').value = paymentId;
    document.getElementById('crCode').textContent = code;
    document.getElementById('crAmount').textContent = amountText;
    openModal('confirmRefundModal');
}
function openNoShowModal(bookingId, code, paidDeposit) {
    document.getElementById('nsBookingId').value = bookingId;
    document.getElementById('nsCode').textContent = code;
    document.getElementById('nsPaidText').textContent = paidDeposit > 0 ? ('đã cọc ' + formatVND(paidDeposit)) : 'chưa có tiền cọc';
    var excWrap = document.getElementById('nsAdminExceptionWrap');
    if (excWrap) {
        excWrap.style.display = paidDeposit > 0 ? 'block' : 'none';
        var cb = document.getElementById('nsAdminExcCheck');
        if (cb) cb.checked = false;
        var excAmt = document.getElementById('nsExcAmount');
        if (excAmt) {
            excAmt.value = paidDeposit;
            excAmt.max = paidDeposit;
        }
        toggleNoShowExceptionFields();
    }
    openModal('noShowModal');
}
function toggleNoShowExceptionFields() {
    var cb = document.getElementById('nsAdminExcCheck');
    var fields = document.getElementById('nsAdminExcFields');
    var excAmt = document.getElementById('nsExcAmount');
    if (fields && cb) {
        fields.style.display = cb.checked ? 'block' : 'none';
        if (excAmt) excAmt.required = cb.checked;
    }
}
function openNoShowExceptionModal(bookingId, code, paidDeposit) {
    document.getElementById('nseBookingId').value = bookingId;
    document.getElementById('nseCode').textContent = code;
    var inp = document.getElementById('nseAmount');
    inp.value = paidDeposit;
    inp.max = paidDeposit;
    openModal('noShowExceptionModal');
}
</script>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
