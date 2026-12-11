<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, java.text.NumberFormat, java.util.Locale, model.Stay, model.Booking, model.Room, model.Invoice, utils.ValidationUtils" %>
<%
    request.setAttribute("pageTitle", "Nhận phòng & Trả phòng");
    List<Stay> stays = (List<Stay>) request.getAttribute("stays");
    List<Booking> confirmedBookings = (List<Booking>) request.getAttribute("confirmedBookings");
    List<Room> availableRooms = (List<Room>) request.getAttribute("availableRooms");
    Map<Integer, Double> roomTypePriceMap = (Map<Integer, Double>) request.getAttribute("roomTypePriceMap");
    Integer preselectedBookingId = (Integer) request.getAttribute("preselectedBookingId");
    Map<Integer, Invoice> invoiceMap = (Map<Integer, Invoice>) request.getAttribute("invoiceMap");
    String keyword = request.getAttribute("keyword") != null ? (String) request.getAttribute("keyword") : "";
    String status = request.getAttribute("status") != null ? (String) request.getAttribute("status") : "all";
    String msg = request.getParameter("msg");
    String error = (String) request.getAttribute("error");
    NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
    String ctx = request.getContextPath();
%>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />

<div class="admin-page-header" style="margin-bottom:20px;">
    <h2 style="margin:0;">Quản lý Lưu trú (Check-in / Check-out &amp; Hóa đơn)</h2>
    <p style="margin:4px 0 0; color:#666;">Phân phòng thực tế, lập phiếu thuê, xác nhận trả phòng và ghi nhận thanh toán.</p>
</div>

<% if (msg != null && !msg.isEmpty()) { %>
    <div class="success">
        <%= "checkedin".equals(msg) ? "Đã nhận phòng (Check-in) và lập phiếu thuê thành công."
            : ("checkedout".equals(msg) ? "Đã trả phòng (Check-out), chuyển phòng sang Cleaning và lập hóa đơn."
            : ("paid".equals(msg) ? "Đã ghi nhận thanh toán cho hóa đơn." : "")) %>
    </div>
<% } %>
<% if (error != null && !error.isEmpty()) { %>
    <div class="error"><%= ValidationUtils.esc(error) %></div>
<% } %>

<div class="split-sidebar-grid">
    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06); min-width:0;">
        <h3 style="margin-top:0;">Nhận phòng (Check-in)</h3>
        <div id="bookingHintBox" style="display:none; padding:10px 12px; background:var(--info-bg); color:var(--info-text); border-radius:var(--radius-sm); font-size:12.5px; margin-bottom:14px; line-height:1.5;"></div>
        <form method="post" action="<%= ctx %>/staff/stays">
            <input type="hidden" name="action" value="checkin" />

            <div class="form-group">
                <label>Từ đơn đặt phòng (Confirmed)</label>
                <select id="bookingSelect" name="bookingId" class="form-control" onchange="fillFromBooking(this)">
                    <option value="">-- Khách vãng lai (Walk-in) --</option>
                    <% if (confirmedBookings != null) {
                           for (Booking b : confirmedBookings) {
                               boolean sel = preselectedBookingId != null && preselectedBookingId.intValue() == b.getBookingId();
                               double rtPrice = (roomTypePriceMap != null && roomTypePriceMap.containsKey(b.getRoomTypeId()))
                                       ? roomTypePriceMap.get(b.getRoomTypeId()) : 0.0;
                    %>
                        <option value="<%= b.getBookingId() %>"
                                data-customer="<%= b.getCustomerId() %>"
                                data-customername="<%= ValidationUtils.esc(b.getCustomerName()) %>"
                                data-roomtypeid="<%= b.getRoomTypeId() %>"
                                data-roomtypename="<%= ValidationUtils.esc(b.getRoomTypeName()) %>"
                                data-roomqty="<%= b.getRoomQuantity() %>"
                                data-price="<%= (long) rtPrice %>"
                                data-checkout="<%= b.getCheckOutDate() %>"
                                <%= sel ? "selected" : "" %>>
                            <%= ValidationUtils.esc(b.getBookingCode()) %> - <%= ValidationUtils.esc(b.getCustomerName()) %> (<%= ValidationUtils.esc(b.getRoomTypeName()) %>)
                        </option>
                    <%     }
                       } %>
                </select>
            </div>

            <div class="form-group">
                <label>Mã khách hàng (Customer ID) *</label>
                <input type="number" id="customerIdInput" name="customerId" class="form-control" required min="1"
                       placeholder="Nhập ID khách hàng" />
            </div>

            <div class="form-group">
                <label>Chọn phòng trống (Available) *</label>
                <div id="suggestedRoomsBox" style="display:none; padding:10px 12px; background:var(--bg-warm-tint); border:1px solid var(--border-subtle); border-radius:var(--radius-sm); margin-bottom:8px;">
                    <div id="suggestedRoomsTitle" style="font-size:11.5px; font-weight:600; color:var(--text-secondary); margin-bottom:8px;"></div>
                    <div id="suggestedRoomsList" style="display:flex; flex-wrap:wrap; gap:6px;"></div>
                </div>
                <select id="roomSelect" name="roomId" class="form-control" required onchange="fillFromRoom(this)">
                    <option value="">-- Chọn phòng --</option>
                    <% if (availableRooms != null) {
                           for (Room r : availableRooms) {
                               double rPrice = (roomTypePriceMap != null && roomTypePriceMap.containsKey(r.getRoomTypeId()))
                                       ? roomTypePriceMap.get(r.getRoomTypeId()) : 0.0;
                    %>
                        <option value="<%= r.getRoomId() %>"
                                data-roomtypeid="<%= r.getRoomTypeId() %>"
                                data-roomnumber="<%= ValidationUtils.esc(r.getRoomNumber()) %>"
                                data-roomtypename="<%= ValidationUtils.esc(r.getRoomTypeName()) %>"
                                data-floor="<%= r.getFloor() %>"
                                data-price="<%= (long) rPrice %>">
                            Phòng <%= ValidationUtils.esc(r.getRoomNumber()) %> - <%= ValidationUtils.esc(r.getRoomTypeName()) %> (Tầng <%= r.getFloor() %>)
                        </option>
                    <%     }
                       } %>
                </select>
            </div>

            <div class="form-group">
                <label>Ngày dự kiến trả phòng *</label>
                <input type="date" id="expectedCheckOutInput" name="expectedCheckOut" class="form-control" required />
            </div>

            <div class="form-group">
                <label>Giá phòng / đêm (VNĐ) *</label>
                <input type="number" id="nightlyRateInput" name="nightlyRate" class="form-control" required min="0" step="1000" />
            </div>

            <div class="form-group">
                <label>Ghi chú</label>
                <textarea name="notes" class="form-control" rows="2" placeholder="Ghi chú nhận phòng..."></textarea>
            </div>

            <button type="submit" class="btn btn-primary" style="width:100%;">Xác nhận Nhận phòng</button>
        </form>
    </div>

    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06); min-width:0;">
        <form method="get" action="<%= ctx %>/staff/stays" style="display:flex; gap:10px; margin-bottom:16px; flex-wrap:wrap;">
            <input type="text" name="keyword" class="form-control" placeholder="Tìm theo mã phiếu, tên khách, số phòng..."
                   value="<%= ValidationUtils.esc(keyword) %>" style="flex:1; min-width:180px;" />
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
                            <td style="padding:10px; font-weight:600;"><%= ValidationUtils.esc(s.getStayCode()) %></td>
                            <td style="padding:10px;"><%= ValidationUtils.esc(s.getCustomerName()) %></td>
                            <td style="padding:10px;">
                                <div>Phòng <%= ValidationUtils.esc(s.getRoomNumber()) %></div>
                                <small style="color:#777;"><%= ValidationUtils.esc(s.getRoomTypeName()) %></small>
                            </td>
                            <td style="padding:10px;">
                                <span class='badge <%= "CheckedIn".equals(s.getStatus()) ? "badge-info" : "badge-success" %>'>
                                    <%= ValidationUtils.esc(s.getStatus()) %>
                                </span>
                            </td>
                            <td style="padding:10px;">
                                <% if (inv != null) { %>
                                    <div><strong><%= ValidationUtils.esc(inv.getInvoiceCode()) %></strong> - <span class="badge"><%= ValidationUtils.esc(inv.getPaymentStatus()) %></span></div>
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
                                          style="display:inline-flex; gap:6px; align-items:center; flex-wrap:wrap; justify-content:flex-end;">
                                        <input type="hidden" name="action" value="checkout" />
                                        <input type="hidden" name="stayId" value="<%= s.getStayId() %>" />
                                        <input type="number" name="surcharge" class="form-control" placeholder="Phụ thu"
                                               min="0" step="1000" style="width:95px;" />
                                        <button type="submit" class="btn btn-sm btn-warning">Trả phòng</button>
                                    </form>
                                <% } %>
                                <% if (inv != null && !"Paid".equals(inv.getPaymentStatus())) { %>
                                    <form method="post" action="<%= ctx %>/staff/stays"
                                          style="display:inline-flex; gap:6px; align-items:center; flex-wrap:wrap; justify-content:flex-end; margin-top:4px;">
                                        <input type="hidden" name="action" value="pay" />
                                        <input type="hidden" name="invoiceId" value="<%= inv.getInvoiceId() %>" />
                                        <input type="number" name="amount" class="form-control" required min="1000" step="1000"
                                               value="<%= (long) (inv.getFinalPayable() - inv.getPaidAmount()) %>" style="width:110px;" />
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
function renderSuggestedRooms(targetTypeId, targetTypeName) {
    var box = document.getElementById('suggestedRoomsBox');
    var titleEl = document.getElementById('suggestedRoomsTitle');
    var listEl = document.getElementById('suggestedRoomsList');
    var roomSel = document.getElementById('roomSelect');
    if (!box || !titleEl || !listEl || !roomSel) return;

    listEl.innerHTML = '';
    var allRoomOpts = [];
    for (var i = 0; i < roomSel.options.length; i++) {
        var o = roomSel.options[i];
        if (!o.value) continue;
        allRoomOpts.push({
            value: o.value,
            typeId: o.getAttribute('data-roomtypeid') || '',
            roomNumber: o.getAttribute('data-roomnumber') || o.text,
            typeName: o.getAttribute('data-roomtypename') || '',
            floor: o.getAttribute('data-floor') || '',
            price: o.getAttribute('data-price') || '0',
            optEl: o
        });
    }

    var matching = [];
    var others = [];
    allRoomOpts.forEach(function (r) {
        if (targetTypeId && r.typeId === targetTypeId) {
            matching.push(r);
            r.optEl.textContent = '★ [Đúng hạng] Phòng ' + r.roomNumber + ' - ' + r.typeName + ' (Tầng ' + r.floor + ')';
        } else {
            others.push(r);
            r.optEl.textContent = 'Phòng ' + r.roomNumber + ' - ' + r.typeName + ' (Tầng ' + r.floor + ')';
        }
    });

    // Sap xep option dung hang len dau dropdown
    if (targetTypeId) {
        matching.forEach(function (r) { roomSel.appendChild(r.optEl); });
        others.forEach(function (r) { roomSel.appendChild(r.optEl); });
    }

    var displayList = targetTypeId ? matching : allRoomOpts;
    if (targetTypeId) {
        if (matching.length > 0) {
            titleEl.textContent = 'Phòng trống hợp lệ đúng hạng ' + (targetTypeName || '') + ' (' + matching.length + ' phòng):';
        } else {
            titleEl.innerHTML = '<span style="color:var(--danger-text);">Hiện không còn phòng Available đúng hạng '
                + (targetTypeName || '') + '.</span> Các phòng trống hạng khác (' + others.length + '):';
            displayList = others;
        }
    } else {
        titleEl.textContent = 'Tất cả phòng đang trống (Available: ' + allRoomOpts.length + ' phòng):';
    }

    if (displayList.length === 0) {
        var emptySpan = document.createElement('span');
        emptySpan.style.fontSize = '12px';
        emptySpan.style.color = 'var(--text-muted)';
        emptySpan.textContent = 'Không có phòng nào ở trạng thái Available.';
        listEl.appendChild(emptySpan);
    } else {
        displayList.forEach(function (r) {
            var btn = document.createElement('button');
            btn.type = 'button';
            btn.dataset.roomid = r.value;
            var isSelected = (roomSel.value === r.value);
            btn.className = isSelected ? 'btn btn-sm' : 'btn btn-outline btn-sm';
            btn.style.fontSize = '12px';
            btn.style.padding = '5px 10px';
            btn.textContent = targetTypeId && matching.length > 0
                ? ('Phòng ' + r.roomNumber + ' · Tầng ' + r.floor)
                : ('P.' + r.roomNumber + ' · ' + r.typeName);
            btn.onclick = function () {
                roomSel.value = r.value;
                fillFromRoom(roomSel);
            };
            listEl.appendChild(btn);
        });
    }
    box.style.display = 'block';
}

function syncRoomChipHighlight() {
    var roomSel = document.getElementById('roomSelect');
    var listEl = document.getElementById('suggestedRoomsList');
    if (!roomSel || !listEl) return;
    var val = roomSel.value;
    listEl.querySelectorAll('button[data-roomid]').forEach(function (btn) {
        if (btn.dataset.roomid === val) {
            btn.className = 'btn btn-sm';
        } else {
            btn.className = 'btn btn-outline btn-sm';
        }
    });
}

function fillFromBooking(sel) {
    var opt = sel && sel.options[sel.selectedIndex];
    var hintBox = document.getElementById('bookingHintBox');
    var roomSel = document.getElementById('roomSelect');
    if (opt && opt.value) {
        document.getElementById('customerIdInput').value = opt.getAttribute('data-customer') || '';
        document.getElementById('expectedCheckOutInput').value = opt.getAttribute('data-checkout') || '';
        var price = opt.getAttribute('data-price');
        if (price && Number(price) > 0) {
            document.getElementById('nightlyRateInput').value = price;
        }
        var targetTypeId = opt.getAttribute('data-roomtypeid');
        var targetTypeName = opt.getAttribute('data-roomtypename') || '';
        var roomQty = opt.getAttribute('data-roomqty') || '1';
        if (roomSel) {
            roomSel.value = '';
            // Chi chon san neu chi co duy nhat 1 phong dung hang; neu >= 2 phong thi de le tan bam chon tu goi y
            var matchCount = 0;
            var onlyMatchVal = '';
            for (var i = 0; i < roomSel.options.length; i++) {
                if (roomSel.options[i].getAttribute('data-roomtypeid') === targetTypeId) {
                    matchCount++;
                    onlyMatchVal = roomSel.options[i].value;
                }
            }
            if (matchCount === 1) {
                roomSel.value = onlyMatchVal;
            }
        }
        renderSuggestedRooms(targetTypeId, targetTypeName);
        syncRoomChipHighlight();
        if (hintBox) {
            hintBox.innerHTML = 'Đang nhận phòng cho khách <strong>'
                + (opt.getAttribute('data-customername') || '') + '</strong> · Cần <strong>' + roomQty
                + ' phòng ' + targetTypeName
                + '</strong>.<br>Chọn một phòng trong danh sách gợi ý bên dưới rồi bấm <strong>Xác nhận Nhận phòng</strong>.';
            hintBox.style.display = 'block';
        }
    } else {
        if (hintBox) hintBox.style.display = 'none';
        if (roomSel) roomSel.value = '';
        renderSuggestedRooms('', '');
        syncRoomChipHighlight();
    }
}

function fillFromRoom(sel) {
    var opt = sel && sel.options[sel.selectedIndex];
    if (opt && opt.value) {
        var price = opt.getAttribute('data-price');
        if (price && Number(price) > 0) {
            document.getElementById('nightlyRateInput').value = price;
        }
    }
    syncRoomChipHighlight();
}

document.addEventListener('DOMContentLoaded', function () {
    var bs = document.getElementById('bookingSelect');
    if (bs && bs.value) {
        fillFromBooking(bs);
    } else {
        renderSuggestedRooms('', '');
    }
});
</script>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
