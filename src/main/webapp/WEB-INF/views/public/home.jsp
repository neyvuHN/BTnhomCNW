<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Locale, java.time.LocalDate, dao.ReviewDAO, model.Review, model.RoomType, model.User, utils.AuthUtils, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />

<%
    String ctx = request.getContextPath();
    User loginUser = AuthUtils.getLoginUser(request);
    boolean isCustomer = AuthUtils.isCustomer(loginUser);

    List<RoomType> roomTypes = (List<RoomType>) request.getAttribute("roomTypes");
    List<Review> recentReviews = (List<Review>) request.getAttribute("recentReviews");
    ReviewDAO.ReviewStats reviewStats = (ReviewDAO.ReviewStats) request.getAttribute("reviewStats");
    Integer totalRoomsObj = (Integer) request.getAttribute("totalRooms");
    int totalRooms = (totalRoomsObj != null && totalRoomsObj > 0) ? totalRoomsObj : 9;
    int totalTypes = (roomTypes != null && !roomTypes.isEmpty()) ? roomTypes.size() : 4;

    LocalDate today = LocalDate.now();
    String defaultCheckIn = today.plusDays(1).toString();
    String defaultCheckOut = today.plusDays(3).toString();
%>

<section class="hero-wrapper">
    <div class="hero-split">
        <div class="hero-left">
            <div class="eyebrow"><%= totalRooms %> PHÒNG NGHỈ · <%= totalTypes %> HẠNG PHÒNG · ĐẶT PHÒNG TRỰC TUYẾN</div>
            <h1 class="hero-title">Không gian nghỉ dưỡng tĩnh tại giữa lòng thành phố</h1>
            <p class="hero-desc">
                Tra cứu phòng khả dụng theo thời gian lưu trú, nhận đề xuất hạng phòng phù hợp với số lượng khách và ngân sách, đặt phòng và theo dõi lưu trú minh bạch.
            </p>
        </div>
        <div class="hero-right">
            <img src="<%= ctx %>/assets/images/hero-room.jpg" alt="Aurore Boutique Hotel">
        </div>
    </div>

    <div class="booking-search-dock">
        <form class="booking-search-bar" action="<%= ctx %>/rooms" method="get"
              onsubmit="return validateDateRange('homeCheckIn', 'homeCheckOut', 'homeSearchErr');">
            <div class="search-field bt-date-field">
                <label>NGÀY NHẬN</label>
                <input id="homeCheckIn" type="hidden" name="checkIn" value="<%= defaultCheckIn %>">
                <button type="button" class="bt-date-trigger"
                        data-bt-date-input="homeCheckIn"
                        data-bt-pair-input="homeCheckOut"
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
                <input id="homeCheckOut" type="hidden" name="checkOut" value="<%= defaultCheckOut %>">
                <button type="button" class="bt-date-trigger"
                        data-bt-date-input="homeCheckOut"
                        data-bt-pair-input="homeCheckIn"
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
                    <select id="homeGuests" name="guests" class="boutique-select" style="min-width: 90px;">
                        <option value="1">1 khách</option>
                        <option value="2" selected>2 khách</option>
                        <option value="3">3 khách</option>
                        <option value="4">4 khách</option>
                        <option value="6">6 khách</option>
                    </select>
                    <span style="color: var(--text-muted);">·</span>
                    <select id="homeRoomQty" name="roomQty" class="boutique-select" style="min-width: 88px;">
                        <option value="1" selected>1 phòng</option>
                        <option value="2">2 phòng</option>
                        <option value="3">3 phòng</option>
                        <option value="4">4 phòng</option>
                    </select>
                </div>
            </div>
            <div class="search-field">
                <label>HẠNG PHÒNG &amp; NGÂN SÁCH / ĐÊM</label>
                <div class="search-field-inline">
                    <select id="homeRoomType" name="roomTypeId" class="boutique-select" style="min-width: 135px;">
                        <option value="">Tất cả hạng</option>
                        <% if (roomTypes != null) {
                            for (RoomType rt : roomTypes) { %>
                                <option value="<%= rt.getRoomTypeId() %>"><%= ValidationUtils.esc(rt.getTypeName()) %></option>
                        <%  }
                           } %>
                    </select>
                    <span style="color: var(--text-muted);">·</span>
                    <select id="homeBudget" name="maxPrice" class="boutique-select" style="min-width: 120px;">
                        <option value="">Mọi ngân sách</option>
                        <option value="600000">&le; 600.000₫</option>
                        <option value="1000000">&le; 1.000.000₫</option>
                        <option value="1500000">&le; 1.500.000₫</option>
                        <option value="2500000">&le; 2.500.000₫</option>
                    </select>
                </div>
            </div>
            <button type="submit" class="btn search-submit-btn">Tìm &amp; Đề xuất phòng &rarr;</button>
        </form>
        <div id="homeSearchErr" class="error" style="display: none; margin-top: 10px;"></div>
    </div>
</section>

<section id="rooms-preview" class="section-block">
    <div class="section-header">
        <div>
            <div class="eyebrow">HẠNG PHÒNG TẠI AURORE</div>
            <h2>Danh mục hạng phòng &amp; Tiện nghi</h2>
        </div>
        <a class="btn btn-outline btn-sm" href="<%= ctx %>/rooms">Tra cứu &amp; Đề xuất phòng &rarr;</a>
    </div>

    <% if (roomTypes != null && !roomTypes.isEmpty()) { %>
        <div class="grid-cards">
            <% for (RoomType rt : roomTypes) { %>
                <div class="card">
                    <div>
                        <div class="card-meta"><%= ValidationUtils.esc(rt.getTypeCode()) %> · Sức chứa tiêu chuẩn <%= rt.getStandardCapacity() %> khách</div>
                        <h3><%= ValidationUtils.esc(rt.getTypeName()) %></h3>
                        <div style="font-size: 12.5px; margin-bottom: 6px;">
                            <% if (rt.getReviewCount() > 0) { %>
                                <span style="color: #C98A1A; font-weight: 700;">&#9733; <%= String.format(Locale.US, "%.1f", rt.getAverageRating()) %></span>
                                <span style="color: var(--text-muted);">(<%= rt.getReviewCount() %> đánh giá)</span>
                            <% } else { %>
                                <span style="color: var(--text-muted);">Chưa có đánh giá</span>
                            <% } %>
                        </div>
                        <p><%= rt.getDescription() != null ? ValidationUtils.esc(rt.getDescription()) : "" %></p>
                        <% if (rt.getAmenities() != null && !rt.getAmenities().isEmpty()) { %>
                            <p style="font-size: 12px; color: var(--text-muted);">Tiện nghi: <%= ValidationUtils.esc(rt.getAmenities()) %></p>
                        <% } %>
                    </div>
                    <div style="display: flex; justify-content: space-between; align-items: center; margin-top: 12px; padding-top: 12px; border-top: 1px solid var(--border-subtle);">
                        <div class="price-tag">
                            <%= String.format("%,.0f", rt.getBasePrice()) %>₫
                            <span class="price-unit">/ đêm</span>
                        </div>
                        <% if (isCustomer) { %>
                            <div style="display:flex; gap:6px;">
                                <a class="btn btn-outline btn-sm" href="<%= ctx %>/room-detail?id=<%= rt.getRoomTypeId() %>">Chi tiết</a>
                                <a class="btn btn-sm" href="<%= ctx %>/rooms?roomTypeId=<%= rt.getRoomTypeId() %>">Đặt phòng</a>
                            </div>
                        <% } else { %>
                            <a class="btn btn-outline btn-sm" href="<%= ctx %>/room-detail?id=<%= rt.getRoomTypeId() %>">Xem chi tiết</a>
                        <% } %>
                    </div>
                </div>
            <% } %>
        </div>
    <% } else { %>
        <div class="panel">
            <p style="margin: 0; color: var(--text-secondary);">
                Chưa có dữ liệu hạng phòng từ cơ sở dữ liệu. Hãy import file <code>database/hotel_db.sql</code> vào phpMyAdmin (XAMPP) để hiển thị danh sách hạng phòng mẫu.
            </p>
        </div>
    <% } %>
</section>

<section id="about" class="section-block" style="padding-top: 12px;">
    <div class="section-header">
        <div>
            <div class="eyebrow">GIỚI THIỆU &amp; CHÍNH SÁCH</div>
            <h2>Về Aurore Boutique Hotel</h2>
        </div>
    </div>
    <div class="grid-cards">
        <div class="card">
            <div>
                <div class="card-meta">ĐẶT PHÒNG &amp; ĐẶT CỌC (3.6)</div>
                <h3>Giữ chỗ 15 phút &amp; Cọc 20%</h3>
                <p>Đặt phòng theo hạng và số lượng phòng. Đơn trực tuyến giữ chỗ 15 phút; hoàn 100% cọc khi hủy trước 3 ngày, 50% trước 1–2 ngày.</p>
            </div>
        </div>
        <div class="card">
            <div>
                <div class="card-meta">LƯU TRÚ &amp; DỊCH VỤ (3.7 – 3.8)</div>
                <h3>Dịch vụ phát sinh &amp; Nâng cấp</h3>
                <p>Hỗ trợ giặt ủi, ăn sáng, minibar, đưa đón sân bay trong thời gian lưu trú và nâng cấp hạng phòng khi còn phòng trống.</p>
            </div>
        </div>
        <div class="card">
            <div>
                <div class="card-meta">THÀNH VIÊN &amp; ĐÁNH GIÁ (3.9, 3.13)</div>
                <h3>Tích điểm &amp; Phản hồi</h3>
                <p>Tích 1 điểm mỗi 10.000₫ chi tiêu thực tế để đổi giảm giá (tối đa 10% tiền phòng); thăng hạng Silver, Gold, Platinum và gửi đánh giá sau lưu trú.</p>
            </div>
        </div>
    </div>
</section>

<% if (recentReviews != null && !recentReviews.isEmpty()) { %>
<section class="section-block" style="padding-top: 12px;">
    <div class="section-header">
        <div>
            <div class="eyebrow">TRẢI NGHIỆM KHÁCH LƯU TRÚ</div>
            <h2>
                Đánh giá từ khách hàng
                <% if (reviewStats != null && reviewStats.getTotalVisible() > 0) { %>
                    <span style="font-size: 16px; color: #C98A1A; margin-left: 8px;">&#9733; <%= String.format(Locale.US, "%.1f", reviewStats.getAverageRating()) %>/5 (<%= reviewStats.getTotalVisible() %> đánh giá)</span>
                <% } %>
            </h2>
        </div>
        <a class="btn btn-outline btn-sm" href="<%= ctx %>/rooms">Xem phòng &amp; đánh giá &rarr;</a>
    </div>
    <div class="grid-cards">
        <% for (Review rv : recentReviews) { %>
            <div class="card">
                <div>
                    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
                        <span class="card-meta" style="margin-bottom: 0;"><%= ValidationUtils.esc(rv.getRoomTypeName()) %></span>
                        <span style="color: #C98A1A; font-weight: 700; font-size: 13px;">
                            <% for (int s = 1; s <= 5; s++) { %><%= s <= rv.getRating() ? "&#9733;" : "&#9734;" %><% } %>
                        </span>
                    </div>
                    <h3 style="font-size: 17px;"><%= ValidationUtils.esc(rv.getCustomerName()) %></h3>
                    <p style="font-style: italic;">"<%= ValidationUtils.esc(rv.getComment()) %>"</p>
                    <% if (rv.getStaffReply() != null && !rv.getStaffReply().trim().isEmpty()) { %>
                        <div style="margin-top: 8px; padding: 8px 10px; background: var(--bg-warm-tint); border-left: 3px solid var(--accent-primary); font-size: 12px; color: var(--text-secondary);">
                            <strong>Aurore phản hồi:</strong> <%= ValidationUtils.esc(rv.getStaffReply()) %>
                        </div>
                    <% } %>
                </div>
            </div>
        <% } %>
    </div>
</section>
<% } %>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
