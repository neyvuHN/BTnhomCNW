<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Nhận phòng & Trả phòng" scope="request"/>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp"/>

<div class="admin-page-header" style="margin-bottom:20px;">
    <h2 style="margin:0;">Quản lý Lưu trú (Check-in / Check-out & Hóa đơn)</h2>
    <p style="margin:4px 0 0; color:#666;">Phân phòng thực tế, lập phiếu thuê, xác nhận trả phòng và ghi nhận thanh toán.</p>
</div>

<c:if test="${not empty param.msg}">
    <div style="padding:12px 16px; background:#e8f5e9; color:#2e7d32; border-radius:6px; margin-bottom:16px;">
        <c:choose>
            <c:when test="${param.msg == 'checkedin'}">Đã nhận phòng (Check-in) và lập phiếu thuê thành công.</c:when>
            <c:when test="${param.msg == 'checkedout'}">Đã trả phòng (Check-out), chuyển phòng sang Cleaning và lập hóa đơn.</c:when>
            <c:when test="${param.msg == 'paid'}">Đã ghi nhận thanh toán cho hóa đơn.</c:when>
        </c:choose>
    </div>
</c:if>
<c:if test="${not empty error}">
    <div style="padding:12px 16px; background:#ffebee; color:#c62828; border-radius:6px; margin-bottom:16px;">
        ${error}
    </div>
</c:if>

<div style="display:grid; grid-template-columns: 360px 1fr; gap:24px; align-items:start;">
    <!-- Form Check-in -->
    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <h3 style="margin-top:0;">Nhận phòng (Check-in)</h3>
        <form method="post" action="${pageContext.request.contextPath}/staff/stays">
            <input type="hidden" name="action" value="checkin"/>

            <div class="form-group" style="margin-bottom:12px;">
                <label>Từ đơn đặt phòng (Confirmed)</label>
                <select id="bookingSelect" name="bookingId" class="form-control" onchange="fillFromBooking(this)">
                    <option value="">-- Khách vãng lai (Walk-in) --</option>
                    <c:forEach var="b" items="${confirmedBookings}">
                        <option value="${b.bookingId}"
                                data-customer="${b.customerId}"
                                data-checkout="${b.checkOutDate}">
                            ${b.bookingCode} - ${b.customerName} (${b.roomTypeName})
                        </option>
                    </c:forEach>
                </select>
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
                    <c:forEach var="r" items="${availableRooms}">
                        <option value="${r.roomId}" data-price="${r.basePrice}">
                            Phòng ${r.roomNumber} - ${r.roomTypeName} (Tầng ${r.floor})
                        </option>
                    </c:forEach>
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

    <!-- Danh sách Phiếu thuê -->
    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <form method="get" action="${pageContext.request.contextPath}/staff/stays"
              style="display:flex; gap:10px; margin-bottom:16px;">
            <input type="text" name="keyword" class="form-control" placeholder="Tìm theo mã phiếu, tên khách, số phòng..."
                   value="${keyword}" style="flex:1;"/>
            <select name="status" class="form-control" style="width:180px;">
                <option value="all" ${status == 'all' ? 'selected' : ''}>Tất cả trạng thái</option>
                <option value="CheckedIn" ${status == 'CheckedIn' ? 'selected' : ''}>Đang ở (CheckedIn)</option>
                <option value="CheckedOut" ${status == 'CheckedOut' ? 'selected' : ''}>Đã trả (CheckedOut)</option>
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
                <c:forEach var="s" items="${stays}">
                    <c:set var="inv" value="${invoiceMap[s.stayId]}"/>
                    <tr style="border-bottom:1px solid #f0f0f0;">
                        <td style="padding:10px; font-weight:600;">${s.stayCode}</td>
                        <td style="padding:10px;">${s.customerName}</td>
                        <td style="padding:10px;">
                            <div>Phòng ${s.roomNumber}</div>
                            <small style="color:#777;">${s.roomTypeName}</small>
                        </td>
                        <td style="padding:10px;">
                            <span class="badge ${s.status == 'CheckedIn' ? 'badge-primary' : 'badge-secondary'}">
                                ${s.status}
                            </span>
                        </td>
                        <td style="padding:10px;">
                            <c:choose>
                                <c:when test="${inv != null}">
                                    <div><strong>${inv.invoiceCode}</strong> - <span class="badge">${inv.paymentStatus}</span></div>
                                    <small>
                                        Phải trả: <fmt:formatNumber value="${inv.finalPayable}" type="number" groupingUsed="true"/> ₫ |
                                        Đã trả: <fmt:formatNumber value="${inv.paidAmount}" type="number" groupingUsed="true"/> ₫
                                    </small>
                                </c:when>
                                <c:otherwise>
                                    <small style="color:#888;">Chưa xuất hóa đơn</small>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td style="padding:10px; text-align:right;">
                            <c:if test="${s.status == 'CheckedIn'}">
                                <form method="post" action="${pageContext.request.contextPath}/staff/stays"
                                      style="display:inline-flex; gap:6px; align-items:center;">
                                    <input type="hidden" name="action" value="checkout"/>
                                    <input type="hidden" name="stayId" value="${s.stayId}"/>
                                    <input type="number" name="surcharge" class="form-control" placeholder="Phụ thu"
                                           min="0" step="1000" style="width:95px;"/>
                                    <button type="submit" class="btn btn-sm btn-warning">Trả phòng</button>
                                </form>
                            </c:if>
                            <c:if test="${inv != null && inv.paymentStatus != 'Paid'}">
                                <form method="post" action="${pageContext.request.contextPath}/staff/stays"
                                      style="display:inline-flex; gap:6px; align-items:center; margin-top:4px;">
                                    <input type="hidden" name="action" value="pay"/>
                                    <input type="hidden" name="invoiceId" value="${inv.invoiceId}"/>
                                    <input type="number" name="amount" class="form-control" required min="1000" step="1000"
                                           value="${inv.finalPayable - inv.paidAmount}" style="width:110px;"/>
                                    <select name="paymentMethod" class="form-control" style="width:110px;">
                                        <option value="Cash">Tiền mặt</option>
                                        <option value="BankTransfer">Chuyển khoản</option>
                                        <option value="Card">Thẻ</option>
                                        <option value="EWallet">Ví điện tử</option>
                                    </select>
                                    <button type="submit" class="btn btn-sm btn-success">Thu tiền</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty stays}">
                    <tr>
                        <td colspan="6" style="padding:24px; text-align:center; color:#888;">
                            Chưa có phiếu thuê nào.
                        </td>
                    </tr>
                </c:if>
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
function fillRoomPrice(sel) {
    const opt = sel.options[sel.selectedIndex];
    if (opt && opt.value) {
        document.getElementById('nightlyRateInput').value = opt.getAttribute('data-price') || '';
    }
}
</script>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp"/>
