<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.RoomType, model.User, utils.AuthUtils" %>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />

<%
    String ctx = request.getContextPath();
    User loginUser = AuthUtils.getLoginUser(request);
    boolean isCustomer = AuthUtils.isCustomer(loginUser);

    String checkIn = (String) request.getAttribute("checkIn");
    String checkOut = (String) request.getAttribute("checkOut");
    int guests = (Integer) request.getAttribute("guests");
    int roomQty = (Integer) request.getAttribute("roomQty");
    Integer selectedRoomTypeId = (Integer) request.getAttribute("selectedRoomTypeId");
    Double maxPrice = (Double) request.getAttribute("maxPrice");
    String sortBy = (String) request.getAttribute("sortBy");

    List<RoomType> allRoomTypes = (List<RoomType>) request.getAttribute("allRoomTypes");
    List<RoomType> matchedRoomTypes = (List<RoomType>) request.getAttribute("matchedRoomTypes");
    String dateError = (String) request.getAttribute("dateError");
    String dbError = (String) request.getAttribute("dbError");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">TRA CỨU &amp; ĐỀ XUẤT HẠNG PHÒNG</div>
        <h2>Tìm phòng khả dụng theo thời gian lưu trú</h2>
        <p class="page-subtitle">Kết quả hiển thị các hạng phòng còn đủ số lượng phòng trống trong toàn bộ khoảng thời gian bạn chọn.</p>
    </div>
</div>

<% if (dateError != null) { %>
    <div class="error"><%= dateError %></div>
<% } %>
<% if (dbError != null) { %>
    <div class="error"><%= dbError %></div>
<% } %>

<div class="panel">
    <form class="booking-search-bar" style="box-shadow: none; border: none; padding: 0;"
          action="<%= ctx %>/rooms" method="get"
          onsubmit="return validateDateRange('roomsCheckIn', 'roomsCheckOut', 'roomsSearchErr');">
        <div class="search-field bt-date-field">
            <label>NGÀY NHẬN</label>
            <input id="roomsCheckIn" type="hidden" name="checkIn" value="<%= checkIn %>">
            <button type="button" class="bt-date-trigger"
                    data-bt-date-input="roomsCheckIn"
                    data-bt-pair-input="roomsCheckOut"
                    data-bt-date-role="start">
                <span class="bt-date-label"></span>
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <rect x="3" y="4" width="18" height="18" rx="2"></rect>
                    <line x1="16" y1="2" x2="16" y2="6"></line>
                    <line x1="8" y1="2" x2="8" y2="6"></line>
                    <line x1="3" y1="10" x2="21" y2="10"></line>
                </svg>
            </button>
        </div>
        <div class="search-field bt-date-field">
            <label>NGÀY TRẢ</label>
            <input id="roomsCheckOut" type="hidden" name="checkOut" value="<%= checkOut %>">
            <button type="button" class="bt-date-trigger"
                    data-bt-date-input="roomsCheckOut"
                    data-bt-pair-input="roomsCheckIn"
                    data-bt-date-role="end">
                <span class="bt-date-label"></span>
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <rect x="3" y="4" width="18" height="18" rx="2"></rect>
                    <line x1="16" y1="2" x2="16" y2="6"></line>
                    <line x1="8" y1="2" x2="8" y2="6"></line>
                    <line x1="3" y1="10" x2="21" y2="10"></line>
                </svg>
            </button>
        </div>
        <div class="search-field">
            <label>SỐ KHÁCH &amp; SỐ PHÒNG</label>
            <div class="search-field-inline">
                <select name="guests" class="boutique-select" style="min-width: 90px;">
                    <% for (int g : new int[]{1, 2, 3, 4, 6, 8}) { %>
                        <option value="<%= g %>" <%= guests == g ? "selected" : "" %>><%= g %> khách</option>
                    <% } %>
                </select>
                <span style="color: var(--text-muted);">·</span>
                <select name="roomQty" class="boutique-select" style="min-width: 88px;">
                    <% for (int q = 1; q <= 4; q++) { %>
                        <option value="<%= q %>" <%= roomQty == q ? "selected" : "" %>><%= q %> phòng</option>
                    <% } %>
                </select>
            </div>
        </div>
        <div class="search-field">
            <label>HẠNG PHÒNG &amp; SẮP XẾP</label>
            <div class="search-field-inline">
                <select name="roomTypeId" class="boutique-select" style="min-width: 135px;">
                    <option value="">Tất cả hạng</option>
                    <% if (allRoomTypes != null) {
                        for (RoomType rt : allRoomTypes) {
                            boolean sel = selectedRoomTypeId != null && selectedRoomTypeId.intValue() == rt.getRoomTypeId(); %>
                            <option value="<%= rt.getRoomTypeId() %>" <%= sel ? "selected" : "" %>><%= rt.getTypeName() %></option>
                    <%  }
                       } %>
                </select>
                <span style="color: var(--text-muted);">·</span>
                <select name="sort" class="boutique-select" style="min-width: 128px;">
                    <option value="price_asc" <%= "price_asc".equals(sortBy) ? "selected" : "" %>>Giá tăng dần</option>
                    <option value="capacity_fit" <%= "capacity_fit".equals(sortBy) ? "selected" : "" %>>Khớp sức chứa</option>
                    <option value="budget_fit" <%= "budget_fit".equals(sortBy) ? "selected" : "" %>>Gần ngân sách</option>
                </select>
            </div>
        </div>
        <button type="submit" class="btn search-submit-btn">Lọc phòng trống</button>
    </form>
    <div id="roomsSearchErr" class="error" style="display: none; margin-top: 12px; margin-bottom: 0;"></div>
</div>

<% if (matchedRoomTypes != null && !matchedRoomTypes.isEmpty()) { %>
    <div class="grid-cards">
        <% for (RoomType rt : matchedRoomTypes) { %>
            <div class="card">
                <div>
                    <div style="display: flex; justify-content: space-between; align-items: center; gap: 8px; margin-bottom: 6px;">
                        <span class="card-meta" style="margin-bottom: 0;"><%= rt.getTypeCode() %> · <%= rt.getStandardCapacity() %> khách/phòng</span>
                        <span class="badge badge-success">Còn <%= rt.getAvailableCount() %> phòng</span>
                    </div>
                    <h3><%= rt.getTypeName() %></h3>
                    <p><%= rt.getDescription() != null ? rt.getDescription() : "" %></p>
                    <% if (rt.getAmenities() != null && !rt.getAmenities().isEmpty()) { %>
                        <p style="font-size: 12px; color: var(--text-muted);">Tiện nghi: <%= rt.getAmenities() %></p>
                    <% } %>
                </div>
                <div style="display: flex; justify-content: space-between; align-items: center; margin-top: 12px; padding-top: 12px; border-top: 1px solid var(--border-subtle);">
                    <div class="price-tag">
                        <%= String.format("%,.0f", rt.getBasePrice()) %>₫
                        <span class="price-unit">/ đêm</span>
                    </div>
                    <% if (isCustomer) { %>
                        <a class="btn btn-sm"
                           href="<%= ctx %>/customer/bookings?action=new&roomTypeId=<%= rt.getRoomTypeId() %>&checkIn=<%= checkIn %>&checkOut=<%= checkOut %>&roomQty=<%= roomQty %>&guests=<%= guests %>">
                            Đặt phòng
                        </a>
                    <% } else { %>
                        <a class="btn btn-outline btn-sm" href="<%= ctx %>/login">Đăng nhập để đặt</a>
                    <% } %>
                </div>
            </div>
        <% } %>
    </div>
<% } else if (dbError == null) { %>
    <div class="panel">
        <p style="margin: 0; color: var(--text-secondary);">
            Không có hạng phòng nào đáp ứng đủ <strong><%= roomQty %> phòng</strong> cho <strong><%= guests %> khách</strong> trong khoảng thời gian đã chọn. Vui lòng thử điều chỉnh ngày hoặc số lượng phòng.
        </p>
    </div>
<% } %>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
