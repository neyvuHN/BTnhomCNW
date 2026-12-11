<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, dao.BookingDAO, model.Booking, model.Payment, utils.AppConstants, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />

<%
    String ctx = request.getContextPath();
    Booking b = (Booking) request.getAttribute("booking");
    List<Payment> bookingPayments = (List<Payment>) request.getAttribute("bookingPayments");
    boolean hasPendingDeposit = Boolean.TRUE.equals(request.getAttribute("hasPendingDeposit"));
    BookingDAO.CancellationQuote cancelQuote = (BookingDAO.CancellationQuote) request.getAttribute("cancelQuote");
    Map<String, String> policyMap = (Map<String, String>) request.getAttribute("policyMap");

    String success = (String) request.getAttribute("SUCCESS");
    String error = (String) request.getAttribute("ERROR");
    String st = b.getStatus();
    String badgeCls = "Confirmed".equals(st) || "Completed".equals(st) ? "badge-success"
            : ("Pending".equals(st) ? "badge-warning"
            : ("CheckedIn".equals(st) ? "badge-info" : "badge-danger"));
    boolean canCancel = AppConstants.BOOKING_PENDING.equals(st) || AppConstants.BOOKING_CONFIRMED.equals(st);
    double remainingDeposit = Math.max(0.0, b.getRequiredDeposit() - b.getPaidDeposit());
    boolean canSubmitDeposit = AppConstants.BOOKING_CONFIRMED.equals(st) && remainingDeposit > 0.01 && !hasPendingDeposit;

    int holdMinutes = AppConstants.DEFAULT_HOLD_MINUTES;
    int depositPct = 20;
    if (policyMap != null) {
        try { holdMinutes = Integer.parseInt(policyMap.getOrDefault("pending_hold_minutes", "15")); } catch (Exception ignored) {}
        try { depositPct = (int) Math.round(Double.parseDouble(policyMap.getOrDefault("deposit_rate", "0.20")) * 100); } catch (Exception ignored) {}
    }
%>

<div class="page-header">
    <div>
        <div class="eyebrow">CHI TIẾT ĐƠN ĐẶT PHÒNG</div>
        <h2>Đơn <%= ValidationUtils.esc(b.getBookingCode()) %></h2>
        <p class="page-subtitle">Theo dõi trạng thái giữ chỗ, thanh toán tiền cọc <%= depositPct %>%, chính sách hoàn hủy và lịch sử giao dịch.</p>
    </div>
    <a class="btn btn-outline" href="<%= ctx %>/customer/bookings">&larr; Danh sách đơn</a>
</div>

<% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<div class="split-detail-grid">
    <div style="display: flex; flex-direction: column; gap: 20px; min-width: 0;">
        <div class="panel" style="margin-bottom: 0;">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
                <h3 style="margin: 0;">Thông tin đặt phòng</h3>
                <span class='badge <%= badgeCls %>'><%= ValidationUtils.esc(st) %></span>
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 14px; font-size: 14px;">
                <div>
                    <div style="color: var(--text-muted); font-size: 12px;">LOẠI PHÒNG</div>
                    <strong><%= ValidationUtils.esc(b.getRoomTypeName()) %></strong>
                </div>
                <div>
                    <div style="color: var(--text-muted); font-size: 12px;">SỐ LƯỢNG &amp; KHÁCH</div>
                    <strong><%= b.getRoomQuantity() %> phòng · <%= b.getGuestCount() %> khách</strong>
                </div>
                <div>
                    <div style="color: var(--text-muted); font-size: 12px;">PHÒNG THỰC TẾ</div>
                    <strong><%= (b.getAssignedRooms() != null && !b.getAssignedRooms().isEmpty()) ? ("Phòng " + ValidationUtils.esc(b.getAssignedRooms())) : "Phân phòng khi nhận phòng" %></strong>
                </div>
                <div>
                    <div style="color: var(--text-muted); font-size: 12px;">NGÀY NHẬN PHÒNG</div>
                    <strong><%= b.getCheckInDate() %></strong>
                </div>
                <div>
                    <div style="color: var(--text-muted); font-size: 12px;">NGÀY TRẢ PHÒNG</div>
                    <strong><%= b.getCheckOutDate() %></strong>
                </div>
                <div>
                    <div style="color: var(--text-muted); font-size: 12px;">NGUỒN ĐẶT</div>
                    <strong><%= ValidationUtils.esc(b.getBookingSource()) %></strong>
                </div>
                <div>
                    <div style="color: var(--text-muted); font-size: 12px;">NGÀY TẠO ĐƠN</div>
                    <strong><%= b.getCreatedAt() != null ? b.getCreatedAt().toString().substring(0, 16) : "—" %></strong>
                </div>
                <% if (b.getCancelledAt() != null) { %>
                    <div>
                        <div style="color: var(--text-muted); font-size: 12px;">THỜI ĐIỂM HỦY / NOSHOW</div>
                        <strong><%= b.getCancelledAt().toString().substring(0, 16) %></strong>
                    </div>
                <% } %>
            </div>

            <% if (b.getSpecialRequests() != null && !b.getSpecialRequests().isEmpty()) { %>
                <div style="margin-top: 16px; padding-top: 12px; border-top: 1px solid var(--border-subtle);">
                    <div style="color: var(--text-muted); font-size: 12px;">YÊU CẦU BỔ SUNG</div>
                    <p style="margin: 4px 0 0 0;"><%= ValidationUtils.esc(b.getSpecialRequests()) %></p>
                </div>
            <% } %>

            <% if (b.getCancelReason() != null && !b.getCancelReason().isEmpty()) { %>
                <div style="margin-top: 16px; padding: 12px; background: var(--danger-bg); color: var(--danger-text); border-radius: var(--radius-sm); font-size: 13.5px;">
                    <strong>Ghi chú từ chối / hủy / NoShow:</strong> <%= ValidationUtils.esc(b.getCancelReason()) %>
                </div>
            <% } %>
        </div>

        <div class="panel" style="margin-bottom: 0;">
            <div class="eyebrow">LỊCH SỬ GIAO DỊCH CỦA ĐƠN</div>
            <h3 style="margin-bottom: 12px;">Đặt cọc &amp; Hoàn tiền</h3>
            <div class="table-wrap">
                <table class="bt-table">
                    <thead>
                        <tr>
                            <th>Mã GD</th>
                            <th>Loại</th>
                            <th>Số tiền</th>
                            <th>Phương thức</th>
                            <th>Tham chiếu</th>
                            <th>Trạng thái</th>
                        </tr>
                    </thead>
                    <tbody>
                    <% if (bookingPayments != null && !bookingPayments.isEmpty()) {
                        for (Payment p : bookingPayments) {
                            String pStatus = p.getStatus();
                            String pBadge = AppConstants.TX_STATUS_COMPLETED.equals(pStatus) ? "badge-success"
                                    : (AppConstants.TX_STATUS_PENDING.equals(pStatus) ? "badge-warning" : "badge-danger");
                            String txLabel = AppConstants.TX_DEPOSIT.equals(p.getTransactionType()) ? "Đặt cọc"
                                    : (AppConstants.TX_REFUND.equals(p.getTransactionType()) ? "Hoàn tiền" : p.getTransactionType());
                    %>
                        <tr>
                            <td>
                                <strong><%= ValidationUtils.esc(p.getPaymentCode()) %></strong>
                                <div style="font-size: 11.5px; color: var(--text-muted);">
                                    <%= p.getPaymentTime() != null ? p.getPaymentTime().toString().substring(0, 16) : "" %>
                                </div>
                            </td>
                            <td><span class='badge <%= AppConstants.TX_REFUND.equals(p.getTransactionType()) ? "badge-info" : "" %>'><%= txLabel %></span></td>
                            <td><strong><%= String.format("%,.0f", p.getAmount()) %>₫</strong></td>
                            <td><%= ValidationUtils.esc(p.getPaymentMethod()) %></td>
                            <td>
                                <%= p.getReferenceCode() != null ? ValidationUtils.esc(p.getReferenceCode()) : "—" %>
                                <% if (p.getNotes() != null && !p.getNotes().isEmpty()) { %>
                                    <div style="font-size: 11.5px; color: var(--text-muted);"><%= ValidationUtils.esc(p.getNotes()) %></div>
                                <% } %>
                            </td>
                            <td><span class='badge <%= pBadge %>'><%= ValidationUtils.esc(pStatus) %></span></td>
                        </tr>
                    <%  }
                       } else { %>
                        <tr>
                            <td colspan="6" style="text-align: center; color: var(--text-muted); padding: 18px;">
                                Chưa có giao dịch đặt cọc hoặc hoàn tiền nào cho đơn này.
                            </td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div class="panel" style="margin-bottom: 0;">
        <div class="eyebrow">CHI PHÍ &amp; ĐẶT CỌC</div>
        <h3 style="margin-bottom: 14px;">Thanh toán &amp; Chính sách hủy</h3>
        <div style="display: flex; flex-direction: column; gap: 10px; font-size: 14px;">
            <div style="display:flex; justify-content:space-between;">
                <span style="color: var(--text-secondary);">Tổng tiền phòng dự kiến</span>
                <strong><%= String.format("%,.0f", b.getEstimatedTotal()) %>₫</strong>
            </div>
            <div style="display:flex; justify-content:space-between;">
                <span style="color: var(--text-secondary);">Tiền cọc yêu cầu (<%= depositPct %>%)</span>
                <strong><%= String.format("%,.0f", b.getRequiredDeposit()) %>₫</strong>
            </div>
            <div style="display:flex; justify-content:space-between;">
                <span style="color: var(--text-secondary);">Tiền cọc đã xác nhận</span>
                <strong style="color: var(--success-text);"><%= String.format("%,.0f", b.getPaidDeposit()) %>₫</strong>
            </div>
            <% if (remainingDeposit > 0.01 && (AppConstants.BOOKING_PENDING.equals(st) || AppConstants.BOOKING_CONFIRMED.equals(st))) { %>
                <div style="display:flex; justify-content:space-between;">
                    <span style="color: var(--text-secondary);">Còn thiếu cần cọc</span>
                    <strong style="color: var(--accent-primary);"><%= String.format("%,.0f", remainingDeposit) %>₫</strong>
                </div>
            <% } %>

            <% if (AppConstants.BOOKING_PENDING.equals(st) && b.getHoldExpiresAt() != null) { %>
                <div style="padding: 10px; background: var(--warning-bg); color: var(--warning-text); border-radius: var(--radius-sm); font-size: 13px;">
                    Đơn đang tạm giữ chỗ <strong><%= holdMinutes %> phút</strong> đến <strong><%= b.getHoldExpiresAt().toString().substring(0, 19) %></strong>.
                    Sau khi lễ tân xác nhận, bạn có thể gửi thanh toán tiền cọc tại đây.
                </div>
            <% } %>

            <% if (AppConstants.BOOKING_CONFIRMED.equals(st)) { %>
                <% if (remainingDeposit <= 0.01) { %>
                    <div style="padding: 10px; background: var(--success-bg); color: var(--success-text); border-radius: var(--radius-sm); font-size: 13px;">
                        Đã hoàn tất đặt cọc yêu cầu. Tiền cọc sẽ được trừ vào hóa đơn khi trả phòng.
                    </div>
                <% } else if (hasPendingDeposit) { %>
                    <div style="padding: 10px; background: var(--warning-bg); color: var(--warning-text); border-radius: var(--radius-sm); font-size: 13px;">
                        Bạn đã gửi yêu cầu thanh toán tiền cọc và đang chờ nhân viên lễ tân kiểm tra, xác nhận.
                    </div>
                <% } else if (b.getDepositDueAt() != null) { %>
                    <div style="padding: 10px; background: var(--info-bg); color: var(--info-text); border-radius: var(--radius-sm); font-size: 13px;">
                        Đơn đã được xác nhận. Hạn thanh toán cọc: <strong><%= b.getDepositDueAt().toString().substring(0, 19) %></strong>.
                    </div>
                <% } %>
            <% } %>
        </div>

        <% if (canSubmitDeposit) { %>
            <hr style="border:none; border-top:1px solid var(--border-subtle); margin: 16px 0;">
            <div class="eyebrow">THANH TOÁN ĐẶT CỌC TRỰC TUYẾN</div>
            <form action="<%= ctx %>/customer/bookings" method="post" style="margin-top: 8px;">
                <input type="hidden" name="action" value="deposit">
                <input type="hidden" name="bookingId" value="<%= b.getBookingId() %>">
                <div class="form-row">
                    <label for="depAmount">Số tiền đặt cọc (VNĐ) *</label>
                    <input id="depAmount" type="number" name="amount" min="1000" step="1000"
                           max="<%= (long) Math.max(remainingDeposit, b.getEstimatedTotal() - b.getPaidDeposit()) %>"
                           value="<%= (long) Math.ceil(remainingDeposit) %>" required>
                </div>
                <div class="form-row">
                    <label for="depMethod">Phương thức thanh toán *</label>
                    <select id="depMethod" name="paymentMethod" required>
                        <option value="BankTransfer">Chuyển khoản ngân hàng (BankTransfer)</option>
                        <option value="EWallet">Ví điện tử (EWallet)</option>
                        <option value="Card">Thẻ thanh toán (Card)</option>
                    </select>
                </div>
                <div class="form-row">
                    <label for="depRef">Mã tham chiếu / Nội dung CK *</label>
                    <input id="depRef" type="text" name="referenceCode" required
                           placeholder="VD: VCB <%= ValidationUtils.esc(b.getBookingCode()) %>">
                </div>
                <div class="form-row">
                    <label for="depNotes">Ghi chú thêm</label>
                    <input id="depNotes" type="text" name="notes" placeholder="Tên chủ tài khoản chuyển...">
                </div>
                <button type="submit" class="btn btn-sm" style="width: 100%;">Gửi xác nhận đặt cọc</button>
            </form>
        <% } %>

        <% if (canCancel) { %>
            <hr id="cancelSection" style="border:none; border-top:1px solid var(--border-subtle); margin: 16px 0;">
            <% if (cancelQuote != null) { %>
                <div style="padding: 10px 12px; background: var(--bg-warm-tint); border-radius: var(--radius-sm); font-size: 12.5px; color: var(--text-secondary); margin-bottom: 12px; line-height: 1.55;">
                    <strong>Chính sách hủy phòng hiện hành:</strong><br>
                    • Trước &ge;<%= cancelQuote.getFullRefundDays() %> ngày: hoàn 100% cọc<br>
                    • Trước <%= cancelQuote.getHalfRefundDays() %>–<%= Math.max(cancelQuote.getHalfRefundDays(), cancelQuote.getFullRefundDays() - 1) %> ngày: hoàn 50% cọc<br>
                    • Trong ngày nhận phòng / NoShow: không hoàn cọc
                    <% if (cancelQuote.getPaidDeposit() > 0) { %>
                        <div style="margin-top: 6px; padding-top: 6px; border-top: 1px dashed var(--border-subtle); color: var(--text-primary);">
                            Nếu hủy hôm nay (trước <strong><%= cancelQuote.getDaysBeforeCheckIn() %> ngày</strong>):
                            Hoàn <strong><%= cancelQuote.getRefundPercent() %>%</strong> =
                            <strong style="color: var(--success-text);"><%= String.format("%,.0f", cancelQuote.getRefundAmount()) %>₫</strong>,
                            khấu trừ <strong><%= String.format("%,.0f", cancelQuote.getForfeitedAmount()) %>₫</strong>.
                        </div>
                    <% } %>
                </div>
            <% } %>
            <form action="<%= ctx %>/customer/bookings" method="post"
                  onsubmit="return confirm('Xác nhận hủy đơn <%= ValidationUtils.esc(b.getBookingCode()) %>?');">
                <input type="hidden" name="action" value="cancel">
                <input type="hidden" name="bookingId" value="<%= b.getBookingId() %>">
                <div class="form-row">
                    <label for="cancelReason">Lý do hủy đơn</label>
                    <input id="cancelReason" type="text" name="cancelReason" placeholder="Thay đổi lịch trình...">
                </div>
                <button type="submit" class="btn btn-danger btn-sm">Yêu cầu hủy đơn</button>
            </form>
        <% } %>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
