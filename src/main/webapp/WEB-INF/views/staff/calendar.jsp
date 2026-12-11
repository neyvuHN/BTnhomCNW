<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, java.time.LocalDate, java.time.DayOfWeek, java.time.format.DateTimeFormatter, dao.CalendarDAO, dao.CalendarDAO.CalendarData, dao.CalendarDAO.CalendarEvent, dao.CalendarDAO.ConflictAlert, model.Room, model.RoomType, utils.AppConstants, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />

<%!
    private String buildCalEventAttrs(CalendarEvent ev, String roomNumber) {
        StringBuilder sb = new StringBuilder();
        sb.append("data-code=\"").append(ValidationUtils.esc(ev.getDisplayCode())).append("\" ");
        sb.append("data-type=\"").append(ValidationUtils.esc(ev.getEventType())).append("\" ");
        sb.append("data-status=\"").append(ValidationUtils.esc(ev.getStatus())).append("\" ");
        sb.append("data-source=\"").append(ValidationUtils.esc(ev.getBookingSource() != null ? ev.getBookingSource() : "WalkIn")).append("\" ");
        sb.append("data-customer=\"").append(ValidationUtils.esc(ev.getCustomerName())).append("\" ");
        sb.append("data-phone=\"").append(ValidationUtils.esc(ev.getCustomerPhone())).append("\" ");
        sb.append("data-room=\"").append(ValidationUtils.esc(roomNumber)).append("\" ");
        sb.append("data-roomtype=\"").append(ValidationUtils.esc(ev.getRoomTypeName())).append("\" ");
        sb.append("data-start=\"").append(ev.getStartDate()).append("\" ");
        sb.append("data-end=\"").append(ev.getEndDate()).append("\" ");
        sb.append("data-nights=\"").append(ev.getNights()).append("\" ");
        sb.append("data-guests=\"").append(ev.getGuestCount()).append("\" ");
        sb.append("data-qty=\"").append(ev.getRoomQuantity()).append("\" ");
        sb.append("data-estnum=\"").append(Math.round(ev.getEstimatedTotal())).append("\" ");
        sb.append("data-reqdepnum=\"").append(Math.round(ev.getRequiredDeposit())).append("\" ");
        sb.append("data-paiddepnum=\"").append(Math.round(ev.getPaidDeposit())).append("\" ");
        sb.append("data-invcode=\"").append(ValidationUtils.esc(ev.getInvoiceCode())).append("\" ");
        sb.append("data-paystatus=\"").append(ValidationUtils.esc(ev.getPaymentStatus())).append("\" ");
        sb.append("data-invtotalnum=\"").append(Math.round(ev.getInvoiceTotalAmount())).append("\" ");
        sb.append("data-depdeductnum=\"").append(Math.round(ev.getDepositDeducted())).append("\" ");
        sb.append("data-finalpaynum=\"").append(Math.round(ev.getFinalPayable())).append("\" ");
        sb.append("data-paidamtnum=\"").append(Math.round(ev.getPaidAmount())).append("\" ");
        sb.append("data-notes=\"").append(ValidationUtils.esc(ev.getNotes())).append("\" ");
        sb.append("data-projected=\"").append(ev.isUnassignedProjection() ? "1" : "0").append("\" ");
        sb.append("data-conflict=\"").append(ev.isConflict() ? "1" : "0").append("\" ");
        sb.append("data-conflictreason=\"").append(ValidationUtils.esc(ev.getConflictReason())).append("\" ");
        sb.append("data-bookingid=\"").append(ev.getBookingId() != null ? ev.getBookingId() : "").append("\" ");
        sb.append("data-stayid=\"").append(ev.getStayId() != null ? ev.getStayId() : "").append("\"");
        return sb.toString();
    }
%>
<%
    String ctx = request.getContextPath();
    String view = (String) request.getAttribute("view");
    String monthStr = (String) request.getAttribute("monthStr");
    String dateStr = (String) request.getAttribute("dateStr");
    LocalDate today = (LocalDate) request.getAttribute("today");
    String todayStr = (String) request.getAttribute("todayStr");
    String prevQuery = (String) request.getAttribute("prevQuery");
    String nextQuery = (String) request.getAttribute("nextQuery");
    String periodLabel = (String) request.getAttribute("periodLabel");
    List<LocalDate> daysList = (List<LocalDate>) request.getAttribute("daysList");
    CalendarData calData = (CalendarData) request.getAttribute("calendarData");
    List<RoomType> roomTypes = (List<RoomType>) request.getAttribute("roomTypes");
    Integer selectedRoomTypeId = (Integer) request.getAttribute("selectedRoomTypeId");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    String keyword = ValidationUtils.esc((String) request.getAttribute("keyword"));
    String error = (String) request.getAttribute("ERROR");

    String extraFilterParams = "";
    if (selectedRoomTypeId != null) extraFilterParams += "&roomTypeId=" + selectedRoomTypeId;
    if (selectedStatus != null && !selectedStatus.isEmpty()) extraFilterParams += "&status=" + selectedStatus;
    if (keyword != null && !keyword.isEmpty()) extraFilterParams += "&keyword=" + java.net.URLEncoder.encode(keyword, "UTF-8");

    DateTimeFormatter dmyFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">VẬN HÀNH LỄ TÂN · B5</div>
        <h2>Lịch đặt phòng Calendar</h2>
        <p class="page-subtitle">Theo dõi phòng &times; ngày/tháng, phân màu Pending / Confirmed / CheckedIn, lịch sử sử dụng và cảnh báo nguy cơ đặt trùng.</p>
    </div>
    <div style="display: flex; gap: 10px; flex-wrap: wrap;">
        <a class="btn btn-outline" href="<%= ctx %>/staff/bookings">Quản lý đơn đặt phòng</a>
        <a class="btn" href="<%= ctx %>/staff/stays">Check-in / Lưu trú</a>
    </div>
</div>

<% if (error != null) { %>
    <div class="error"><%= ValidationUtils.esc(error) %></div>
<% } %>

<% if (calData != null) { %>
<div class="cal-kpi-grid">
    <div class="cal-kpi-card">
        <div class="cal-kpi-label">Phòng hiển thị</div>
        <div class="cal-kpi-value"><%= calData.getActiveRoomCount() %></div>
        <div class="cal-kpi-sub">Đang bảo trì: <strong><%= calData.getMaintenanceRoomCount() %></strong></div>
    </div>
    <div class="cal-kpi-card">
        <div class="cal-kpi-label">Đang lưu trú (CheckedIn)</div>
        <div class="cal-kpi-value" style="color: var(--info-text);"><%= calData.getCheckedInCount() %></div>
        <div class="cal-kpi-sub">Phiếu thuê thực tế</div>
    </div>
    <div class="cal-kpi-card">
        <div class="cal-kpi-label">Đã xác nhận (Confirmed)</div>
        <div class="cal-kpi-value" style="color: var(--success-text);"><%= calData.getConfirmedCount() %></div>
        <div class="cal-kpi-sub">Sắp nhận phòng: <strong><%= calData.getUpcomingArrivals().size() %></strong></div>
    </div>
    <div class="cal-kpi-card">
        <div class="cal-kpi-label">Chờ xác nhận (Pending)</div>
        <div class="cal-kpi-value" style="color: var(--warning-text);"><%= calData.getPendingCount() %></div>
        <div class="cal-kpi-sub">Đang giữ chỗ 15 phút</div>
    </div>
    <div class="cal-kpi-card">
        <div class="cal-kpi-label">Nguy cơ đặt trùng</div>
        <div class="cal-kpi-value" style='color: <%= calData.getConflicts().isEmpty() ? "var(--success-text)" : "var(--danger-text)" %>;'>
            <%= calData.getConflicts().size() %>
        </div>
        <div class="cal-kpi-sub"><%= calData.getConflicts().isEmpty() ? "An toàn trong kỳ" : "Cần kiểm tra ngay" %></div>
    </div>
</div>

<% if (!calData.getConflicts().isEmpty()) { %>
<div class="cal-conflict-banner">
    <h4>Cảnh báo phát hiện nguy cơ đặt trùng / thiếu phòng khả dụng (<%= calData.getConflicts().size() %> điểm)</h4>
    <ul class="cal-conflict-list">
        <% for (int i = 0; i < Math.min(8, calData.getConflicts().size()); i++) {
            ConflictAlert al = calData.getConflicts().get(i); %>
            <li><%= ValidationUtils.esc(al.getMessage()) %></li>
        <% } %>
        <% if (calData.getConflicts().size() > 8) { %>
            <li>... và còn <strong><%= calData.getConflicts().size() - 8 %></strong> cảnh báo khác trong khoảng ngày đang xem.</li>
        <% } %>
    </ul>
</div>
<% } else { %>
<div class="cal-safe-banner">
    &#10003; Không phát hiện xung đột đặt trùng hay thiếu phòng khả dụng trong khoảng thời gian đang xem.
</div>
<% } %>
<% } %>

<div class="panel">
    <div class="cal-controls-bar">
        <div class="cal-nav-group">
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/staff/calendar?<%= prevQuery %><%= extraFilterParams %>">&larr; Trước</a>
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/staff/calendar?view=<%= view %>&date=<%= todayStr %><%= extraFilterParams %>">Hôm nay</a>
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/staff/calendar?<%= nextQuery %><%= extraFilterParams %>">Sau &rarr;</a>
            <span class="cal-period-title"><%= ValidationUtils.esc(periodLabel) %></span>
        </div>

        <div class="cal-view-tabs">
            <a href="<%= ctx %>/staff/calendar?view=month&month=<%= monthStr %><%= extraFilterParams %>"
               class='cal-view-tab <%= "month".equals(view) ? "active" : "" %>'>Theo Tháng</a>
            <a href="<%= ctx %>/staff/calendar?view=week&date=<%= dateStr %><%= extraFilterParams %>"
               class='cal-view-tab <%= "week".equals(view) ? "active" : "" %>'>Theo Tuần (7 ngày)</a>
            <a href="<%= ctx %>/staff/calendar?view=day&date=<%= dateStr %><%= extraFilterParams %>"
               class='cal-view-tab <%= "day".equals(view) ? "active" : "" %>'>Chi tiết Ngày</a>
        </div>
    </div>

    <div class="toolbar" style="margin-bottom: 14px;">
        <form class="filter-form" action="<%= ctx %>/staff/calendar" method="get">
            <input type="hidden" name="view" value="<%= view %>">
            <% if ("month".equals(view)) { %>
                <input type="month" name="month" value="<%= monthStr %>" title="Chọn tháng">
            <% } else { %>
                <input type="date" name="date" value="<%= dateStr %>" title="Chọn ngày">
            <% } %>
            <select name="roomTypeId">
                <option value="">Tất cả hạng phòng</option>
                <% if (roomTypes != null) {
                    for (RoomType rt : roomTypes) {
                        boolean sel = selectedRoomTypeId != null && selectedRoomTypeId.intValue() == rt.getRoomTypeId(); %>
                        <option value="<%= rt.getRoomTypeId() %>" <%= sel ? "selected" : "" %>><%= ValidationUtils.esc(rt.getTypeName()) %></option>
                <%  }
                   } %>
            </select>
            <select name="status">
                <option value="">Tất cả trạng thái</option>
                <option value="Pending" <%= "Pending".equals(selectedStatus) ? "selected" : "" %>>Pending (Chờ duyệt)</option>
                <option value="Confirmed" <%= "Confirmed".equals(selectedStatus) ? "selected" : "" %>>Confirmed (Đã xác nhận)</option>
                <option value="CheckedIn" <%= "CheckedIn".equals(selectedStatus) ? "selected" : "" %>>CheckedIn (Đang lưu trú)</option>
                <option value="CheckedOut" <%= "CheckedOut".equals(selectedStatus) ? "selected" : "" %>>CheckedOut (Lịch sử đã trả)</option>
            </select>
            <input type="text" name="keyword" value="<%= keyword %>" placeholder="Số phòng, mã đơn, tên khách..." style="min-width: 200px;">
            <button type="submit" class="btn btn-sm">Áp dụng</button>
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/staff/calendar?view=<%= view %>">Đặt lại</a>
        </form>
    </div>

    <div class="cal-legend">
        <span style="font-weight: 600; color: var(--text-primary);">Chú thích:</span>
        <span class="cal-legend-item"><span class="cal-swatch cal-swatch-pending"></span> Pending (Giữ chỗ 15p)</span>
        <span class="cal-legend-item"><span class="cal-swatch cal-swatch-confirmed"></span> Confirmed (Đã xác nhận)</span>
        <span class="cal-legend-item"><span class="cal-swatch cal-swatch-checkedin"></span> CheckedIn (Đang lưu trú)</span>
        <span class="cal-legend-item"><span class="cal-swatch cal-swatch-checkedout"></span> CheckedOut (Lịch sử)</span>
        <span class="cal-legend-item"><span class="cal-swatch cal-swatch-conflict"></span> Viền đỏ: Nguy cơ đặt trùng / Bảo trì</span>
        <span style="margin-left: auto; font-size: 12px;">Bấm vào thẻ lịch để xem chi tiết</span>
    </div>

    <% if (calData != null && calData.getRooms() != null && !calData.getRooms().isEmpty()) { %>
        <% if ("day".equals(view)) { %>
            <div class="cal-day-grid">
                <% for (Room r : calData.getRooms()) {
                    List<CalendarEvent> evs = calData.getEventsByRoom().get(r.getRoomId());
                    int activeToday = 0;
                    if (evs != null) {
                        for (CalendarEvent e : evs) {
                            if (!AppConstants.STAY_CHECKED_OUT.equals(e.getStatus()) && e.coversDate(daysList.get(0))) activeToday++;
                        }
                    }
                    boolean hasConflict = activeToday > 1 || (activeToday > 0 && AppConstants.ROOM_MAINTENANCE.equals(r.getStatus()));
                    String rsDot = "Available".equals(r.getStatus()) ? "cal-rs-available"
                            : ("Occupied".equals(r.getStatus()) ? "cal-rs-occupied"
                            : ("Cleaning".equals(r.getStatus()) ? "cal-rs-cleaning" : "cal-rs-maintenance"));
                %>
                <div class='cal-day-room-card <%= hasConflict ? "is-conflict-card" : "" %>'>
                    <div class="cal-day-card-head">
                        <div>
                            <div class="cal-room-title">
                                <span><span class="cal-room-status-dot <%= rsDot %>"></span> Phòng <%= ValidationUtils.esc(r.getRoomNumber()) %></span>
                            </div>
                            <div class="cal-room-sub"><%= ValidationUtils.esc(r.getRoomTypeName()) %> · Tầng <%= r.getFloor() %></div>
                        </div>
                        <span class='badge <%= "Available".equals(r.getStatus()) ? "badge-success" : ("Occupied".equals(r.getStatus()) ? "badge-info" : ("Cleaning".equals(r.getStatus()) ? "badge-warning" : "badge-danger")) %>'>
                            <%= ValidationUtils.esc(r.getStatus()) %>
                        </span>
                    </div>
                    <% if (evs != null && !evs.isEmpty()) { %>
                        <div class="cal-cell-stack">
                        <% for (CalendarEvent ev : evs) {
                            if (!ev.coversDate(daysList.get(0))) continue;
                            String stCls = "Pending".equals(ev.getStatus()) ? "cal-st-pending"
                                    : ("Confirmed".equals(ev.getStatus()) ? "cal-st-confirmed"
                                    : ("CheckedIn".equals(ev.getStatus()) ? "cal-st-checkedin" : "cal-st-checkedout"));
                        %>
                            <button type="button"
                                    class='cal-event-pill <%= stCls %> <%= ev.isConflict() ? "cal-is-conflict" : "" %>'
                                    onclick="openCalModal(this)"
                                    <%= buildCalEventAttrs(ev, r.getRoomNumber()) %>>
                                <span class="cal-event-code"><%= ValidationUtils.esc(ev.getDisplayCode()) %> · <%= ValidationUtils.esc(ev.getStatus()) %></span>
                                <span class="cal-event-guest"><%= ValidationUtils.esc(ev.getCustomerName()) %> (<%= ev.getStartDate() %> &rarr; <%= ev.getEndDate() %>)</span>
                            </button>
                        <% } %>
                        </div>
                    <% } else { %>
                        <div style="font-size: 12px; color: var(--text-muted); padding: 8px 0;">Không có lịch đặt trong ngày này.</div>
                    <% } %>
                </div>
                <% } %>
            </div>
        <% } else { %>
            <div class="cal-matrix-wrap">
                <table class='cal-matrix <%= "week".equals(view) ? "is-week" : "" %>'>
                    <thead>
                        <tr>
                            <th class="cal-room-head">Phòng / Hạng phòng</th>
                            <% for (LocalDate d : daysList) {
                                boolean isToday = d.equals(today);
                                boolean isWknd = d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY;
                                String dowLabel = d.getDayOfWeek() == DayOfWeek.MONDAY ? "T2"
                                        : (d.getDayOfWeek() == DayOfWeek.TUESDAY ? "T3"
                                        : (d.getDayOfWeek() == DayOfWeek.WEDNESDAY ? "T4"
                                        : (d.getDayOfWeek() == DayOfWeek.THURSDAY ? "T5"
                                        : (d.getDayOfWeek() == DayOfWeek.FRIDAY ? "T6"
                                        : (d.getDayOfWeek() == DayOfWeek.SATURDAY ? "T7" : "CN")))));
                            %>
                                <th class='cal-day-head <%= isToday ? "is-today" : (isWknd ? "is-weekend" : "") %>' title="<%= d %>">
                                    <span class="cal-day-dow"><%= dowLabel %></span>
                                    <span class="cal-day-num"><%= "week".equals(view) ? d.format(DateTimeFormatter.ofPattern("dd/MM")) : d.getDayOfMonth() %></span>
                                </th>
                            <% } %>
                        </tr>
                    </thead>
                    <tbody>
                    <% for (Room r : calData.getRooms()) {
                        List<CalendarEvent> roomEvents = calData.getEventsByRoom().get(r.getRoomId());
                        String rsDot = "Available".equals(r.getStatus()) ? "cal-rs-available"
                                : ("Occupied".equals(r.getStatus()) ? "cal-rs-occupied"
                                : ("Cleaning".equals(r.getStatus()) ? "cal-rs-cleaning" : "cal-rs-maintenance"));
                    %>
                        <tr>
                            <td class="cal-room-cell">
                                <div class="cal-room-title">
                                    <span><span class="cal-room-status-dot <%= rsDot %>"></span> P.<%= ValidationUtils.esc(r.getRoomNumber()) %></span>
                                    <span style="font-size: 10.5px; font-weight: 500; color: var(--text-muted);"><%= ValidationUtils.esc(r.getStatus()) %></span>
                                </div>
                                <div class="cal-room-sub" title="<%= ValidationUtils.esc(r.getRoomTypeName()) %>">
                                    <%= ValidationUtils.esc(r.getRoomTypeCode()) %> · Tầng <%= r.getFloor() %> · <%= r.getCapacity() %> khách
                                </div>
                            </td>
                            <% for (LocalDate d : daysList) {
                                boolean isToday = d.equals(today);
                                boolean isWknd = d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY;
                                int activeOnCell = 0;
                                if (roomEvents != null) {
                                    for (CalendarEvent ev : roomEvents) {
                                        if (!AppConstants.STAY_CHECKED_OUT.equals(ev.getStatus()) && ev.coversDate(d)) {
                                            activeOnCell++;
                                        }
                                    }
                                }
                                boolean cellConflict = activeOnCell > 1 || (activeOnCell > 0 && AppConstants.ROOM_MAINTENANCE.equals(r.getStatus()));
                            %>
                                <td class='cal-cell <%= cellConflict ? "is-conflict-cell" : (isToday ? "is-today" : (isWknd ? "is-weekend" : "")) %>'>
                                    <div class="cal-cell-stack">
                                        <% if (roomEvents != null) {
                                            for (CalendarEvent ev : roomEvents) {
                                                if (!ev.coversDate(d)) continue;
                                                String stCls = "Pending".equals(ev.getStatus()) ? "cal-st-pending"
                                                        : ("Confirmed".equals(ev.getStatus()) ? "cal-st-confirmed"
                                                        : ("CheckedIn".equals(ev.getStatus()) ? "cal-st-checkedin" : "cal-st-checkedout"));
                                                boolean isStartDay = d.equals(ev.getStartDate());
                                        %>
                                            <button type="button"
                                                    class='cal-event-pill <%= stCls %> <%= ev.isConflict() ? "cal-is-conflict" : "" %>'
                                                    title="<%= ValidationUtils.esc(ev.getDisplayCode() + " - " + ev.getCustomerName() + " (" + ev.getStatus() + ")") %>"
                                                    onclick="openCalModal(this)"
                                                    <%= buildCalEventAttrs(ev, r.getRoomNumber()) %>>
                                                <span class="cal-event-code"><%= isStartDay ? "▸ " : "" %><%= ValidationUtils.esc(ev.getDisplayCode()) %></span>
                                                <span class="cal-event-guest"><%= ValidationUtils.esc(ev.getCustomerName()) %></span>
                                            </button>
                                        <%  }
                                           } %>
                                    </div>
                                </td>
                            <% } %>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        <% } %>
    <% } else { %>
        <div style="padding: 24px; text-align: center; color: var(--text-muted);">
            Không tìm thấy phòng hoặc lịch đặt nào khớp với bộ lọc hiện tại.
        </div>
    <% } %>
</div>

<% if (calData != null) { %>
<div class="cal-ops-grid">
    <div class="panel" style="margin-bottom: 0;">
        <div class="eyebrow">CHUẨN BỊ ĐÓN KHÁCH</div>
        <h3 style="margin-bottom: 12px;">Khách sắp nhận phòng (7 ngày tới)</h3>
        <div class="table-wrap">
            <table class="bt-table">
                <thead>
                    <tr>
                        <th>Mã đơn</th>
                        <th>Khách hàng</th>
                        <th>Hạng &amp; SL</th>
                        <th>Ngày nhận</th>
                        <th>Trạng thái</th>
                    </tr>
                </thead>
                <tbody>
                <% if (!calData.getUpcomingArrivals().isEmpty()) {
                    for (CalendarEvent arr : calData.getUpcomingArrivals()) {
                        String bCls = "Confirmed".equals(arr.getStatus()) ? "badge-success" : "badge-warning";
                %>
                    <tr>
                        <td><strong><%= ValidationUtils.esc(arr.getBookingCode()) %></strong></td>
                        <td>
                            <div><%= ValidationUtils.esc(arr.getCustomerName()) %></div>
                            <div style="font-size: 11.5px; color: var(--text-muted);"><%= ValidationUtils.esc(arr.getCustomerPhone()) %></div>
                        </td>
                        <td><%= ValidationUtils.esc(arr.getRoomTypeName()) %> (<%= arr.getRoomQuantity() %> phòng)</td>
                        <td><%= arr.getStartDate().format(dmyFmt) %></td>
                        <td><span class="badge <%= bCls %>"><%= ValidationUtils.esc(arr.getStatus()) %></span></td>
                    </tr>
                <%  }
                   } else { %>
                    <tr><td colspan="5" style="text-align:center; color:var(--text-muted);">Chưa có khách sắp nhận phòng trong 7 ngày tới.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </div>

    <div class="panel" style="margin-bottom: 0;">
        <div class="eyebrow">NHẬT KÝ LƯU TRÚ</div>
        <h3 style="margin-bottom: 12px;">Lịch sử sử dụng phòng gần đây</h3>
        <div class="table-wrap">
            <table class="bt-table">
                <thead>
                    <tr>
                        <th>Phiếu thuê</th>
                        <th>Phòng</th>
                        <th>Khách hàng</th>
                        <th>Thời gian lưu trú</th>
                    </tr>
                </thead>
                <tbody>
                <% if (!calData.getRecentHistory().isEmpty()) {
                    for (CalendarEvent h : calData.getRecentHistory()) { %>
                    <tr>
                        <td><strong><%= ValidationUtils.esc(h.getStayCode()) %></strong></td>
                        <td>P.<%= ValidationUtils.esc(h.getRoomNumber()) %></td>
                        <td><%= ValidationUtils.esc(h.getCustomerName()) %></td>
                        <td><%= h.getStartDate().format(dmyFmt) %> &rarr; <%= h.getEndDate().format(dmyFmt) %></td>
                    </tr>
                <%  }
                   } else { %>
                    <tr><td colspan="4" style="text-align:center; color:var(--text-muted);">Chưa có lịch sử lưu trú đã trả phòng.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>
<% } %>

<div id="calendarDetailModal" class="bt-modal-backdrop" onclick="if (event.target === this) closeModal('calendarDetailModal')">
    <div class="bt-modal" style="max-width: 560px;">
        <div class="bt-modal-header">
            <h3 id="cmTitle">Chi tiết lịch phòng</h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('calendarDetailModal')">&times;</button>
        </div>
        <div class="bt-modal-body">
            <div id="cmConflictBox" class="error" style="display: none; margin-bottom: 12px;"></div>
            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 10px 16px; font-size: 13.5px;">
                <div><span style="color:var(--text-muted);">Mã đơn / Phiếu:</span><br><strong id="cmCode"></strong></div>
                <div><span style="color:var(--text-muted);">Trạng thái:</span><br><span id="cmStatusBadge" class="badge"></span></div>
                <div><span style="color:var(--text-muted);">Khách hàng:</span><br><strong id="cmCustomer"></strong> <span id="cmPhone" style="color:var(--text-muted);"></span></div>
                <div><span style="color:var(--text-muted);">Phòng / Hạng phòng:</span><br><strong id="cmRoom"></strong></div>
                <div><span style="color:var(--text-muted);">Thời gian:</span><br><strong id="cmDates"></strong></div>
                <div><span style="color:var(--text-muted);">Quy mô:</span><br><strong id="cmScale"></strong></div>
                <div style="grid-column: 1 / -1; padding: 12px; background: var(--bg-warm-tint); border: 1px solid var(--border-subtle); border-radius: var(--radius-sm);">
                    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:8px;">
                        <span style="font-size: 11.5px; font-weight: 700; letter-spacing: 0.04em; color: var(--text-muted); text-transform: uppercase;">Tài chính &amp; Thanh toán</span>
                        <span id="cmPayBadge" class="badge"></span>
                    </div>
                    <div style="display:grid; grid-template-columns: 1fr 1fr; gap: 8px 14px; font-size: 13px;">
                        <div><span style="color:var(--text-secondary);">Tổng tiền:</span> <strong id="cmTotal"></strong></div>
                        <div><span style="color:var(--text-secondary);">Cọc đã đóng:</span> <strong id="cmDeposit"></strong></div>
                        <div><span style="color:var(--text-secondary);">Đã thanh toán thêm:</span> <strong id="cmPaidExtra"></strong></div>
                        <div><span style="color:var(--text-secondary);">Còn lại cần đóng:</span> <strong id="cmRemaining"></strong></div>
                    </div>
                    <div id="cmInvoiceMeta" style="display:none; margin-top:6px; font-size:12px; color:var(--text-muted);"></div>
                </div>
            </div>
            <div id="cmProjectionNote" style="display:none; margin-top: 12px; padding: 9px 12px; background: var(--bg-warm-tint); border-radius: var(--radius-sm); font-size: 12.5px; color: var(--text-secondary);">
                Lưu ý: Đơn đặt phòng này đang hiển thị dự kiến theo hạng phòng. Số phòng thực tế sẽ được phân công chính thức khi lễ tân làm thủ tục Check-in.
            </div>
            <div id="cmNotesBox" style="margin-top: 12px; font-size: 13px; color: var(--text-secondary);"></div>
        </div>
        <div class="bt-modal-footer">
            <a id="cmBookingLink" class="btn btn-outline btn-sm" href="<%= ctx %>/staff/bookings" style="display:none;">Mở tại Quản lý đơn</a>
            <a id="cmCheckinLink" class="btn btn-sm" href="<%= ctx %>/staff/stays" style="display:none;">Làm thủ tục Nhận phòng</a>
            <a id="cmStayLink" class="btn btn-sm" href="<%= ctx %>/staff/stays" style="display:none;">Xem tại Lưu trú</a>
            <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('calendarDetailModal')">Đóng</button>
        </div>
    </div>
</div>

<script>
function openCalModal(btn) {
    var d = btn.dataset;
    var ctx = '<%= ctx %>';
    document.getElementById('cmTitle').textContent = (d.type === 'STAY' ? 'Phiếu lưu trú ' : 'Đơn đặt phòng ') + d.code;
    document.getElementById('cmCode').textContent = d.code + ' (' + (d.source || 'Online') + ')';

    var stBadge = document.getElementById('cmStatusBadge');
    stBadge.textContent = d.status;
    stBadge.className = 'badge ' + (d.status === 'Confirmed' ? 'badge-success'
        : (d.status === 'Pending' ? 'badge-warning'
        : (d.status === 'CheckedIn' ? 'badge-info' : '')));

    document.getElementById('cmCustomer').textContent = d.customer || '—';
    document.getElementById('cmPhone').textContent = d.phone ? ('· ' + d.phone) : '';
    document.getElementById('cmRoom').textContent = 'Phòng ' + d.room + ' · ' + d.roomtype;
    document.getElementById('cmDates').textContent = d.start + ' → ' + d.end + ' (' + d.nights + ' đêm)';
    document.getElementById('cmScale').textContent = (d.qty || 1) + ' phòng · ' + (d.guests || 1) + ' khách';
    var estNum = Number(d.estnum || 0);
    var reqDepNum = Number(d.reqdepnum || 0);
    var paidDepNum = Number(d.paiddepnum || 0);
    var hasInv = Boolean(d.invcode);
    var invTotalNum = Number(d.invtotalnum || 0);
    var depDeductNum = Number(d.depdeductnum || 0);
    var finalPayNum = Number(d.finalpaynum || 0);
    var paidAmtNum = Number(d.paidamtnum || 0);

    var fmtVnd = function(v) { return Math.max(0, Math.round(v)).toLocaleString('en-US') + '₫'; };
    var payBadge = document.getElementById('cmPayBadge');
    var invMeta = document.getElementById('cmInvoiceMeta');
    var remEl = document.getElementById('cmRemaining');

    if (hasInv) {
        var rem = Math.max(0, finalPayNum - paidAmtNum);
        var shownTotal = invTotalNum > 0 ? invTotalNum : finalPayNum;
        var shownDep = Math.max(paidDepNum, depDeductNum);
        document.getElementById('cmTotal').textContent = fmtVnd(shownTotal);
        document.getElementById('cmDeposit').textContent = fmtVnd(shownDep) + ' / ' + fmtVnd(reqDepNum);
        document.getElementById('cmPaidExtra').textContent = fmtVnd(paidAmtNum);
        remEl.textContent = fmtVnd(rem);
        remEl.style.color = rem > 0 ? 'var(--danger-text)' : 'var(--success-text)';

        if (d.paystatus === 'Paid' || rem === 0) {
            payBadge.textContent = 'Đã đóng đủ (Paid)';
            payBadge.className = 'badge badge-success';
        } else if (d.paystatus === 'PartiallyPaid' || paidAmtNum > 0) {
            payBadge.textContent = 'Đóng một phần';
            payBadge.className = 'badge badge-warning';
        } else {
            payBadge.textContent = 'Chưa thanh toán (Unpaid)';
            payBadge.className = 'badge badge-danger';
        }
        invMeta.textContent = 'Hóa đơn: ' + d.invcode + ' (Phải thu sau trừ cọc: ' + fmtVnd(finalPayNum) + ')';
        invMeta.style.display = 'block';
    } else {
        var remEst = Math.max(0, estNum - paidDepNum);
        document.getElementById('cmTotal').textContent = fmtVnd(estNum) + ' (dự kiến)';
        document.getElementById('cmDeposit').textContent = fmtVnd(paidDepNum) + ' / ' + fmtVnd(reqDepNum);
        document.getElementById('cmPaidExtra').textContent = '0₫ (Chưa xuất HĐ)';
        remEl.textContent = fmtVnd(remEst);
        remEl.style.color = remEst > 0 ? 'var(--warning-text)' : 'var(--success-text)';

        if (paidDepNum >= reqDepNum && reqDepNum > 0) {
            payBadge.textContent = 'Đã đóng đủ cọc';
            payBadge.className = 'badge badge-success';
        } else if (paidDepNum > 0) {
            payBadge.textContent = 'Đã đóng 1 phần cọc';
            payBadge.className = 'badge badge-warning';
        } else {
            payBadge.textContent = 'Chưa đóng cọc';
            payBadge.className = 'badge badge-warning';
        }
        invMeta.style.display = 'none';
    }

    var confBox = document.getElementById('cmConflictBox');
    if (d.conflict === '1') {
        confBox.textContent = 'Cảnh báo đặt trùng: ' + (d.conflictreason || 'Phòng có lịch chồng chéo.');
        confBox.style.display = 'block';
    } else {
        confBox.style.display = 'none';
    }

    document.getElementById('cmProjectionNote').style.display = d.projected === '1' ? 'block' : 'none';
    document.getElementById('cmNotesBox').textContent = d.notes ? ('Ghi chú: ' + d.notes) : '';

    var bkLink = document.getElementById('cmBookingLink');
    var ciLink = document.getElementById('cmCheckinLink');
    var stLink = document.getElementById('cmStayLink');

    bkLink.style.display = 'none';
    ciLink.style.display = 'none';
    stLink.style.display = 'none';

    if (d.bookingid) {
        bkLink.href = ctx + '/staff/bookings?keyword=' + encodeURIComponent(d.code);
        bkLink.style.display = 'inline-flex';
        if (d.status === 'Confirmed') {
            ciLink.href = ctx + '/staff/stays?bookingId=' + encodeURIComponent(d.bookingid);
            ciLink.style.display = 'inline-flex';
        }
    }
    if (d.stayid) {
        stLink.href = ctx + '/staff/stays?keyword=' + encodeURIComponent(d.code);
        stLink.style.display = 'inline-flex';
    }

    openModal('calendarDetailModal');
}
</script>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
