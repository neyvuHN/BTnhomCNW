<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Locale, java.util.Map, java.util.Set, java.util.HashSet, model.Review, model.RoomType, model.User, utils.AuthUtils, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />

<%
    String ctx = request.getContextPath();
    User loginUser = AuthUtils.getLoginUser(request);
    boolean isCustomer = AuthUtils.isCustomer(loginUser);

    String checkIn = (String) request.getAttribute("checkIn");
    String checkOut = (String) request.getAttribute("checkOut");
    long nights = request.getAttribute("nights") != null ? (Long) request.getAttribute("nights") : 1L;
    int guests = (Integer) request.getAttribute("guests");
    int roomQty = (Integer) request.getAttribute("roomQty");
    Integer selectedRoomTypeId = (Integer) request.getAttribute("selectedRoomTypeId");
    Double maxPrice = (Double) request.getAttribute("maxPrice");
    String sortBy = (String) request.getAttribute("sortBy");
    Integer topRecommendedId = (Integer) request.getAttribute("topRecommendedId");

    List<RoomType> allRoomTypes = (List<RoomType>) request.getAttribute("allRoomTypes");
    List<RoomType> matchedRoomTypes = (List<RoomType>) request.getAttribute("matchedRoomTypes");
    List<String> allAmenities = (List<String>) request.getAttribute("allAmenities");
    List<String> selectedAmenities = (List<String>) request.getAttribute("selectedAmenities");
    Map<Integer, List<Review>> visibleReviewsByRoomType = (Map<Integer, List<Review>>) request.getAttribute("visibleReviewsByRoomType");
    boolean requireAllAmenities = Boolean.TRUE.equals(request.getAttribute("requireAllAmenities"));

    Set<String> selectedAmenityLower = new HashSet<>();
    if (selectedAmenities != null) {
        for (String a : selectedAmenities) {
            selectedAmenityLower.add(a.toLowerCase(Locale.ROOT));
        }
    }

    String dateError = (String) request.getAttribute("dateError");
    String dbError = (String) request.getAttribute("dbError");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">TRA CỨU &amp; ĐỀ XUẤT HẠNG PHÒNG (B6)</div>
        <h2>Tìm &amp; Đề xuất phòng phù hợp nhu cầu</h2>
        <p class="page-subtitle">Lọc phòng thực tế còn trống cho <strong><%= nights %> đêm</strong> (<%= checkIn %> &rarr; <%= checkOut %>) và xếp hạng theo ngân sách, sức chứa, tiện nghi.</p>
    </div>
</div>

<% if (dateError != null) { %>
    <div class="error"><%= ValidationUtils.esc(dateError) %></div>
<% } %>
<% if (dbError != null) { %>
    <div class="error"><%= ValidationUtils.esc(dbError) %></div>
<% } %>

<div class="panel">
    <form action="<%= ctx %>/rooms" method="get"
          onsubmit="return validateDateRange('roomsCheckIn', 'roomsCheckOut', 'roomsSearchErr');">
        <div class="booking-search-bar" style="box-shadow: none; border: none; padding: 0;">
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
                    <select name="guests" class="boutique-select" style="flex: 1; min-width: 0;">
                        <% for (int g : new int[]{1, 2, 3, 4, 6, 8}) { %>
                            <option value="<%= g %>" <%= guests == g ? "selected" : "" %>><%= g %> khách</option>
                        <% } %>
                    </select>
                    <span style="color: var(--text-muted);">·</span>
                    <select name="roomQty" class="boutique-select" style="flex: 1; min-width: 0;">
                        <% for (int q = 1; q <= 4; q++) { %>
                            <option value="<%= q %>" <%= roomQty == q ? "selected" : "" %>><%= q %> phòng</option>
                        <% } %>
                    </select>
                </div>
            </div>
            <div class="search-field">
                <label>HẠNG PHÒNG &amp; NGÂN SÁCH / ĐÊM</label>
                <div class="search-field-inline">
                    <select name="roomTypeId" class="boutique-select" style="flex: 1.1; min-width: 0;">
                        <option value="">Tất cả hạng</option>
                        <% if (allRoomTypes != null) {
                            for (RoomType rt : allRoomTypes) {
                                boolean sel = selectedRoomTypeId != null && selectedRoomTypeId.intValue() == rt.getRoomTypeId(); %>
                                <option value="<%= rt.getRoomTypeId() %>" <%= sel ? "selected" : "" %>><%= ValidationUtils.esc(rt.getTypeName()) %></option>
                        <%  }
                           } %>
                    </select>
                    <span style="color: var(--text-muted);">·</span>
                    <input type="number" name="maxPrice" min="0" step="50000"
                           value='<%= maxPrice != null ? String.valueOf((long) maxPrice.doubleValue()) : "" %>'
                           placeholder="Ngân sách (VNĐ)"
                           style="flex: 0.9; min-width: 0; width: 100%; padding: 6px 10px; border: 1px solid var(--border-subtle); border-radius: var(--radius-sm); font-size: 13px;">
                </div>
            </div>
            <button type="submit" class="btn search-submit-btn">Tìm &amp; Đề xuất</button>
        </div>

        <div style="margin-top: 14px; padding-top: 12px; border-top: 1px solid var(--border-subtle); display: flex; flex-wrap: wrap; align-items: center; gap: 10px 14px;">
            <div style="display: inline-flex; align-items: center; gap: 8px; flex-shrink: 0;">
                <span style="font-size: 11.5px; font-weight: 600; letter-spacing: 0.04em; color: var(--text-muted);">XẾP HẠNG:</span>
                <select name="sort" class="boutique-select" style="min-width: 175px;">
                    <option value="recommended" <%= "recommended".equals(sortBy) ? "selected" : "" %>>Đề xuất phù hợp nhất</option>
                    <option value="price_asc" <%= "price_asc".equals(sortBy) ? "selected" : "" %>>Giá thấp đến cao</option>
                    <option value="capacity_fit" <%= "capacity_fit".equals(sortBy) ? "selected" : "" %>>Khớp sức chứa</option>
                    <option value="amenities_fit" <%= "amenities_fit".equals(sortBy) ? "selected" : "" %>>Khớp tiện nghi</option>
                    <option value="budget_fit" <%= "budget_fit".equals(sortBy) ? "selected" : "" %>>Phù hợp ngân sách</option>
                </select>
            </div>
            <% if (allAmenities != null && !allAmenities.isEmpty()) { %>
                <span style="font-size: 11.5px; font-weight: 600; letter-spacing: 0.04em; color: var(--text-muted);">TIỆN NGHI:</span>
                <% for (String am : allAmenities) {
                    boolean checked = selectedAmenityLower.contains(am.toLowerCase(Locale.ROOT));
                %>
                    <label style='display: inline-flex; align-items: center; gap: 5px; padding: 4px 10px; border-radius: 999px; font-size: 12.5px; cursor: pointer; border: 1px solid <%= checked ? "var(--accent-primary)" : "var(--border-subtle)" %>; background: <%= checked ? "var(--bg-warm-tint)" : "var(--bg-surface)" %>;'>
                        <input type="checkbox" name="amenity" value="<%= ValidationUtils.esc(am) %>" <%= checked ? "checked" : "" %> style="margin: 0;">
                        <span><%= ValidationUtils.esc(am) %></span>
                    </label>
                <% } %>
                <label style="margin-left: auto; display: inline-flex; align-items: center; gap: 6px; font-size: 12.5px; color: var(--text-secondary); cursor: pointer;">
                    <input type="checkbox" name="requireAllAmenities" value="1" <%= requireAllAmenities ? "checked" : "" %>>
                    Chỉ hiện phòng có đủ tiện nghi đã chọn
                </label>
            <% } %>
        </div>
    </form>
    <div id="roomsSearchErr" class="error" style="display: none; margin-top: 12px; margin-bottom: 0;"></div>
</div>

<% if (matchedRoomTypes != null && !matchedRoomTypes.isEmpty()) { %>
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px; font-size: 13.5px; color: var(--text-secondary);">
        <span>Tìm thấy <strong><%= matchedRoomTypes.size() %></strong> hạng phòng đáp ứng <%= roomQty %> phòng · <%= guests %> khách<%= maxPrice != null ? (" · Ngân sách &le; " + String.format("%,.0f", maxPrice) + "₫/đêm") : "" %></span>
    </div>
    <div class="grid-cards">
        <% for (RoomType rt : matchedRoomTypes) {
            boolean isTopPick = topRecommendedId != null && topRecommendedId.intValue() == rt.getRoomTypeId() && matchedRoomTypes.size() > 1;
            double stayTotal = rt.getBasePrice() * nights * roomQty;
        %>
            <div class="card" style='<%= isTopPick ? "border: 1.5px solid var(--accent-primary); box-shadow: 0 8px 24px rgba(139, 94, 60, 0.12);" : "" %>'>
                <div>
                    <div style="display: flex; justify-content: space-between; align-items: center; gap: 8px; flex-wrap: wrap; margin-bottom: 8px;">
                        <span class="card-meta" style="margin-bottom: 0;"><%= ValidationUtils.esc(rt.getTypeCode()) %> · <%= rt.getStandardCapacity() %> khách/phòng</span>
                        <div style="display: flex; gap: 6px; align-items: center;">
                            <% if (isTopPick) { %>
                                <span class="badge badge-warning">Đề xuất hàng đầu · <%= rt.getMatchScore() %>%</span>
                            <% } else { %>
                                <span class="badge badge-info">Phù hợp <%= rt.getMatchScore() %>%</span>
                            <% } %>
                            <span class="badge badge-success">Còn <%= rt.getAvailableCount() %> phòng</span>
                        </div>
                    </div>
                    <h3><%= ValidationUtils.esc(rt.getTypeName()) %></h3>
                    <div style="display: flex; align-items: center; gap: 8px; margin-bottom: 8px; font-size: 12.5px;">
                        <% if (rt.getReviewCount() > 0) { %>
                            <span style="color: #C98A1A; font-weight: 700;">&#9733; <%= String.format(Locale.US, "%.1f", rt.getAverageRating()) %></span>
                            <span style="color: var(--text-muted);">(<%= rt.getReviewCount() %> đánh giá)</span>
                        <% } else { %>
                            <span style="color: var(--text-muted);">Chưa có đánh giá</span>
                        <% } %>
                        <button type="button"
                                onclick="openModal('rtReviewsModal_<%= rt.getRoomTypeId() %>')"
                                style="background: none; border: none; padding: 0; color: var(--accent-primary); font-size: 12px; font-weight: 600; cursor: pointer; text-decoration: underline;">
                            Xem đánh giá
                        </button>
                    </div>
                    <p><%= rt.getDescription() != null ? ValidationUtils.esc(rt.getDescription()) : "" %></p>

                    <% if (rt.getMatchSummary() != null && !rt.getMatchSummary().isEmpty()) { %>
                        <div style="font-size: 12px; color: var(--accent-primary); font-weight: 600; margin-bottom: 8px;">
                            &#10003; <%= ValidationUtils.esc(rt.getMatchSummary()) %>
                        </div>
                    <% } %>

                    <% if (rt.getAmenities() != null && !rt.getAmenities().isEmpty()) { %>
                        <div style="display: flex; flex-wrap: wrap; gap: 5px; margin-top: 6px;">
                            <% for (String tag : rt.getAmenities().split(",")) {
                                String t = tag.trim();
                                if (t.isEmpty()) continue;
                                boolean isMatchedTag = selectedAmenityLower.contains(t.toLowerCase(Locale.ROOT));
                            %>
                                <span class='badge <%= isMatchedTag ? "badge-success" : "" %>' style="font-weight: 500;">
                                    <%= isMatchedTag ? "✓ " : "" %><%= ValidationUtils.esc(t) %>
                                </span>
                            <% } %>
                        </div>
                    <% } %>
                </div>
                <div style="display: flex; justify-content: space-between; align-items: center; margin-top: 14px; padding-top: 12px; border-top: 1px solid var(--border-subtle);">
                    <div>
                        <div class="price-tag">
                            <%= String.format("%,.0f", rt.getBasePrice()) %>₫
                            <span class="price-unit">/ đêm</span>
                        </div>
                        <div style="font-size: 11.5px; color: var(--text-muted);">
                            Tạm tính <%= nights %> đêm &times; <%= roomQty %> phòng: <strong><%= String.format("%,.0f", stayTotal) %>₫</strong>
                        </div>
                    </div>
                    <% if (isCustomer) { %>
                        <div style="display:flex; gap:6px;">
                            <a class="btn btn-outline btn-sm"
                               href="<%= ctx %>/room-detail?id=<%= rt.getRoomTypeId() %>&checkIn=<%= checkIn %>&checkOut=<%= checkOut %>&roomQty=<%= roomQty %>&guests=<%= guests %>">
                                Chi tiết
                            </a>
                            <a class="btn btn-sm"
                               href="<%= ctx %>/customer/bookings?action=new&roomTypeId=<%= rt.getRoomTypeId() %>&checkIn=<%= checkIn %>&checkOut=<%= checkOut %>&roomQty=<%= roomQty %>&guests=<%= guests %>">
                                Đặt phòng
                            </a>
                        </div>
                    <% } else if (AuthUtils.isStaffOrAdmin(loginUser)) { %>
                        <div style="display:flex; gap:6px;">
                            <a class="btn btn-outline btn-sm"
                               href="<%= ctx %>/room-detail?id=<%= rt.getRoomTypeId() %>&checkIn=<%= checkIn %>&checkOut=<%= checkOut %>&roomQty=<%= roomQty %>&guests=<%= guests %>">
                                Chi tiết
                            </a>
                            <a class="btn btn-secondary btn-sm" href="<%= ctx %>/staff/bookings?action=walkin">Tạo đơn tại quầy</a>
                        </div>
                    <% } else { %>
                        <div style="display:flex; gap:6px;">
                            <a class="btn btn-outline btn-sm"
                               href="<%= ctx %>/room-detail?id=<%= rt.getRoomTypeId() %>&checkIn=<%= checkIn %>&checkOut=<%= checkOut %>&roomQty=<%= roomQty %>&guests=<%= guests %>">
                                Chi tiết
                            </a>
                            <a class="btn btn-outline btn-sm" href="<%= ctx %>/login">Đăng nhập để đặt</a>
                        </div>
                    <% } %>
                </div>
            </div>
        <% } %>
    </div>

    <% for (RoomType rt : matchedRoomTypes) {
        List<Review> rtReviews = visibleReviewsByRoomType != null ? visibleReviewsByRoomType.get(rt.getRoomTypeId()) : null;
    %>
    <div id="rtReviewsModal_<%= rt.getRoomTypeId() %>" class="bt-modal-backdrop"
         onclick="if (event.target === this) closeModal('rtReviewsModal_<%= rt.getRoomTypeId() %>')">
        <div class="bt-modal" style="max-width: 580px;">
            <div class="bt-modal-header">
                <h3>Đánh giá · <%= ValidationUtils.esc(rt.getTypeName()) %></h3>
                <button type="button" class="bt-modal-close" onclick="closeModal('rtReviewsModal_<%= rt.getRoomTypeId() %>')">&times;</button>
            </div>
            <div class="bt-modal-body" style="max-height: 65vh; overflow-y: auto;">
                <% if (rtReviews != null && !rtReviews.isEmpty()) { %>
                    <div style="margin-bottom: 12px; font-size: 13.5px; color: var(--text-secondary);">
                        Điểm trung bình: <strong style="color: #C98A1A;">&#9733; <%= String.format(Locale.US, "%.1f", rt.getAverageRating()) %>/5</strong>
                        từ <strong><%= rt.getReviewCount() %></strong> lượt lưu trú thực tế.
                    </div>
                    <div style="display: flex; flex-direction: column; gap: 12px;">
                        <% for (Review rv : rtReviews) { %>
                            <div style="border: 1px solid var(--border-subtle); border-radius: var(--radius-sm); padding: 12px;">
                                <div style="display: flex; justify-content: space-between; align-items: center; gap: 8px;">
                                    <strong><%= ValidationUtils.esc(rv.getCustomerName()) %></strong>
                                    <span style="color: #C98A1A; font-weight: 700; font-size: 13px;">
                                        <% for (int s = 1; s <= 5; s++) { %><%= s <= rv.getRating() ? "&#9733;" : "&#9734;" %><% } %>
                                    </span>
                                </div>
                                <div style="font-size: 11.5px; color: var(--text-muted); margin-top: 2px;">
                                    Phòng <%= ValidationUtils.esc(rv.getRoomNumber()) %> · <%= rv.getCreatedAt() != null ? rv.getCreatedAt().toString().substring(0, 10) : "" %>
                                </div>
                                <p style="margin: 8px 0 0; font-size: 13.5px; color: var(--text-primary);"><%= ValidationUtils.esc(rv.getComment()) %></p>
                                <% if (rv.getStaffReply() != null && !rv.getStaffReply().trim().isEmpty()) { %>
                                    <div style="margin-top: 8px; padding: 8px 10px; background: var(--bg-warm-tint); border-left: 3px solid var(--accent-primary); font-size: 12.5px; color: var(--text-secondary);">
                                        <strong>Phản hồi từ Aurore:</strong> <%= ValidationUtils.esc(rv.getStaffReply()) %>
                                    </div>
                                <% } %>
                            </div>
                        <% } %>
                    </div>
                <% } else { %>
                    <div style="padding: 18px; background: var(--bg-warm-tint); border-radius: var(--radius-sm); font-size: 13.5px; color: var(--text-secondary); line-height: 1.6;">
                        Hạng phòng này hiện chưa có đánh giá công khai nào.
                        Khách hàng có thể gửi đánh giá sau khi hoàn tất lưu trú (<strong>CheckedOut</strong>) tại mục <strong>Đánh giá</strong>.
                    </div>
                <% } %>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('rtReviewsModal_<%= rt.getRoomTypeId() %>')">Đóng</button>
            </div>
        </div>
    </div>
    <% } %>
<% } else if (dbError == null) { %>
    <div class="panel">
        <p style="margin: 0; color: var(--text-secondary);">
            Không có hạng phòng nào đáp ứng đủ <strong><%= roomQty %> phòng</strong> cho <strong><%= guests %> khách</strong>
            <%= maxPrice != null ? (" với ngân sách &le; " + String.format("%,.0f", maxPrice) + "₫/đêm") : "" %>
            trong khoảng thời gian đã chọn. Vui lòng thử nới ngân sách, bỏ bớt tiện nghi bắt buộc hoặc đổi ngày.
        </p>
    </div>
<% } %>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
