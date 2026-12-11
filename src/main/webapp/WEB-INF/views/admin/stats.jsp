<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, java.text.NumberFormat, java.util.Locale" %>
<%
    request.setAttribute("pageTitle", "Báo cáo Thống kê");
    Integer totalRooms = (Integer) request.getAttribute("totalRooms");
    Integer totalCustomers = (Integer) request.getAttribute("totalCustomers");
    Integer totalBookings = (Integer) request.getAttribute("totalBookings");
    Integer totalStays = (Integer) request.getAttribute("totalStays");
    Double totalRevenue = (Double) request.getAttribute("totalRevenue");
    Map<String, Integer> roomByStatus = (Map<String, Integer>) request.getAttribute("roomByStatus");
    Map<String, Integer> customerByTier = (Map<String, Integer>) request.getAttribute("customerByTier");
    Map<String, Integer> topServices = (Map<String, Integer>) request.getAttribute("topServices");
    Map<String, List<String>> roomDetails = (Map<String, List<String>>) request.getAttribute("roomDetails");
    Map<String, List<String>> customerDetails = (Map<String, List<String>>) request.getAttribute("customerDetails");
    Map<String, List<String>> serviceDetails = (Map<String, List<String>>) request.getAttribute("serviceDetails");
    String error = (String) request.getAttribute("error");
    NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
%>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp"/>

<style>
.stat-bar-row { cursor: pointer; padding: 8px; border-radius: 6px; transition: background 0.15s; }
.stat-bar-row:hover { background: #f4f7f5; }
.stat-bar-track { height: 10px; background: #eee; border-radius: 999px; overflow: hidden; margin-top: 4px; }
.stat-bar-fill { height: 100%; background: #1b4332; border-radius: 999px; }
.stat-detail-list { display: none; margin: 6px 0 8px 8px; padding: 8px 12px; background: #f9faf9; border-left: 3px solid #1b4332; font-size: 13px; border-radius: 4px; }
</style>

<div class="admin-page-header" style="margin-bottom:20px;">
    <h2 style="margin:0;">Báo cáo & Thống kê tổng hợp</h2>
    <p style="margin:4px 0 0; color:#666;">Bấm vào từng mục trên biểu đồ để xem danh sách chi tiết.</p>
</div>

<% if (error != null && !error.isEmpty()) { %>
    <div style="padding:12px 16px; background:#ffebee; color:#c62828; border-radius:6px; margin-bottom:16px;">
        <%= error %>
    </div>
<% } %>

<div style="display:grid; grid-template-columns: repeat(5, 1fr); gap:16px; margin-bottom:24px;">
    <div class="card" style="padding:16px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <div style="font-size:13px; color:#666;">Tổng số phòng</div>
        <div style="font-size:24px; font-weight:700;"><%= totalRooms != null ? totalRooms : 0 %></div>
    </div>
    <div class="card" style="padding:16px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <div style="font-size:13px; color:#666;">Khách hàng</div>
        <div style="font-size:24px; font-weight:700;"><%= totalCustomers != null ? totalCustomers : 0 %></div>
    </div>
    <div class="card" style="padding:16px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <div style="font-size:13px; color:#666;">Lượt đặt phòng</div>
        <div style="font-size:24px; font-weight:700;"><%= totalBookings != null ? totalBookings : 0 %></div>
    </div>
    <div class="card" style="padding:16px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <div style="font-size:13px; color:#666;">Phiếu lưu trú</div>
        <div style="font-size:24px; font-weight:700;"><%= totalStays != null ? totalStays : 0 %></div>
    </div>
    <div class="card" style="padding:16px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <div style="font-size:13px; color:#666;">Doanh thu thực thu</div>
        <div style="font-size:20px; font-weight:700; color:#1b4332;"><%= totalRevenue != null ? nf.format(totalRevenue) : "0" %> ₫</div>
    </div>
</div>

<div style="display:grid; grid-template-columns: repeat(3, 1fr); gap:20px; align-items:start;">
    <!-- 1. Tình trạng phòng -->
    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <h3 style="margin-top:0;">Tình trạng phòng</h3>
        <% if (roomByStatus != null && !roomByStatus.isEmpty()) {
               int maxRoom = 1;
               for (int v : roomByStatus.values()) if (v > maxRoom) maxRoom = v;
               int idx = 0;
               for (Map.Entry<String, Integer> e : roomByStatus.entrySet()) {
                   int pct = (int) Math.round(e.getValue() * 100.0 / maxRoom);
                   String detId = "room_det_" + (idx++);
                   List<String> items = roomDetails != null ? roomDetails.get(e.getKey()) : null; %>
            <div class="stat-bar-row" onclick="toggleDetail('<%= detId %>')">
                <div style="display:flex; justify-content:space-between; font-size:14px;">
                    <strong><%= e.getKey() %></strong><span><%= e.getValue() %> phòng ▾</span>
                </div>
                <div class="stat-bar-track"><div class="stat-bar-fill" style="width:<%= pct %>%;"></div></div>
            </div>
            <div id="<%= detId %>" class="stat-detail-list">
                <% if (items != null) for (String it : items) { %><div>• <%= it %></div><% } %>
            </div>
        <%     }
           } %>
    </div>

    <!-- 2. Khách theo hạng thành viên -->
    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <h3 style="margin-top:0;">Khách theo hạng thành viên</h3>
        <% if (customerByTier != null && !customerByTier.isEmpty()) {
               int maxCust = 1;
               for (int v : customerByTier.values()) if (v > maxCust) maxCust = v;
               int idx = 0;
               for (Map.Entry<String, Integer> e : customerByTier.entrySet()) {
                   int pct = (int) Math.round(e.getValue() * 100.0 / maxCust);
                   String detId = "cust_det_" + (idx++);
                   List<String> items = customerDetails != null ? customerDetails.get(e.getKey()) : null; %>
            <div class="stat-bar-row" onclick="toggleDetail('<%= detId %>')">
                <div style="display:flex; justify-content:space-between; font-size:14px;">
                    <strong><%= e.getKey() %></strong><span><%= e.getValue() %> khách ▾</span>
                </div>
                <div class="stat-bar-track"><div class="stat-bar-fill" style="width:<%= pct %>%; background:#2d6a4f;"></div></div>
            </div>
            <div id="<%= detId %>" class="stat-detail-list">
                <% if (items != null) for (String it : items) { %><div>• <%= it %></div><% } %>
            </div>
        <%     }
           } %>
    </div>

    <!-- 3. Top dịch vụ sử dụng nhiều -->
    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <h3 style="margin-top:0;">Top dịch vụ sử dụng nhiều</h3>
        <% if (topServices != null && !topServices.isEmpty()) {
               int maxSvc = 1;
               for (int v : topServices.values()) if (v > maxSvc) maxSvc = v;
               int idx = 0;
               for (Map.Entry<String, Integer> e : topServices.entrySet()) {
                   int pct = (int) Math.round(e.getValue() * 100.0 / maxSvc);
                   String detId = "svc_det_" + (idx++);
                   List<String> items = serviceDetails != null ? serviceDetails.get(e.getKey()) : null; %>
            <div class="stat-bar-row" onclick="toggleDetail('<%= detId %>')">
                <div style="display:flex; justify-content:space-between; font-size:14px;">
                    <strong><%= e.getKey() %></strong><span><%= e.getValue() %> lượt ▾</span>
                </div>
                <div class="stat-bar-track"><div class="stat-bar-fill" style="width:<%= pct %>%; background:#b45309;"></div></div>
            </div>
            <div id="<%= detId %>" class="stat-detail-list">
                <% if (items != null) for (String it : items) { %><div>• <%= it %></div><% } %>
            </div>
        <%     }
           } else { %>
            <p style="color:#888;">Chưa có dữ liệu dịch vụ.</p>
        <% } %>
    </div>
</div>

<script>
function toggleDetail(id) {
    const el = document.getElementById(id);
    if (el) {
        el.style.display = (el.style.display === 'block') ? 'none' : 'block';
    }
}
</script>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp"/>
