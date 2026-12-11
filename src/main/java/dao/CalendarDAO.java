package dao;

import model.Room;
import utils.AppConstants;
import utils.DBUtils;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * DAO phuc vu Lich dat phong dang Calendar cho Staff/Admin (Muc 3.11 - B5).
 * Su dung chung nguon du lieu voi BookingDAO & StayDAO, dong bo trang thai va phat hien nguy co dat trung.
 */
public class CalendarDAO {

    private final BookingDAO bookingDAO = new BookingDAO();

    public static class CalendarEvent {
        private String eventId;
        private String eventType; // "STAY" | "BOOKING"
        private String status;    // Pending, Confirmed, CheckedIn, CheckedOut
        private Integer bookingId;
        private String bookingCode;
        private String bookingSource;
        private Integer stayId;
        private String stayCode;
        private int customerId;
        private String customerName;
        private String customerPhone;
        private int roomTypeId;
        private String roomTypeName;
        private Integer roomId;
        private String roomNumber;
        private LocalDate startDate;
        private LocalDate endDate; // exclusive check-out date
        private int guestCount;
        private int roomQuantity;
        private int slotIndex;
        private double estimatedTotal;
        private double requiredDeposit;
        private double paidDeposit;
        private String invoiceCode;
        private String paymentStatus;
        private double invoiceTotalAmount;
        private double depositDeducted;
        private double finalPayable;
        private double paidAmount;
        private Timestamp holdExpiresAt;
        private Timestamp depositDueAt;
        private String notes;
        private boolean unassignedProjection;
        private boolean overdueCheckout;
        private boolean conflict;
        private String conflictReason;

        public String getEventId() { return eventId; }
        public void setEventId(String eventId) { this.eventId = eventId; }

        public String getEventType() { return eventType; }
        public void setEventType(String eventType) { this.eventType = eventType; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public Integer getBookingId() { return bookingId; }
        public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }

        public String getBookingCode() { return bookingCode; }
        public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }

        public String getBookingSource() { return bookingSource; }
        public void setBookingSource(String bookingSource) { this.bookingSource = bookingSource; }

        public Integer getStayId() { return stayId; }
        public void setStayId(Integer stayId) { this.stayId = stayId; }

        public String getStayCode() { return stayCode; }
        public void setStayCode(String stayCode) { this.stayCode = stayCode; }

        public int getCustomerId() { return customerId; }
        public void setCustomerId(int customerId) { this.customerId = customerId; }

        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }

        public String getCustomerPhone() { return customerPhone; }
        public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

        public int getRoomTypeId() { return roomTypeId; }
        public void setRoomTypeId(int roomTypeId) { this.roomTypeId = roomTypeId; }

        public String getRoomTypeName() { return roomTypeName; }
        public void setRoomTypeName(String roomTypeName) { this.roomTypeName = roomTypeName; }

        public Integer getRoomId() { return roomId; }
        public void setRoomId(Integer roomId) { this.roomId = roomId; }

        public String getRoomNumber() { return roomNumber; }
        public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

        public int getGuestCount() { return guestCount; }
        public void setGuestCount(int guestCount) { this.guestCount = guestCount; }

        public int getRoomQuantity() { return roomQuantity; }
        public void setRoomQuantity(int roomQuantity) { this.roomQuantity = roomQuantity; }

        public int getSlotIndex() { return slotIndex; }
        public void setSlotIndex(int slotIndex) { this.slotIndex = slotIndex; }

        public double getEstimatedTotal() { return estimatedTotal; }
        public void setEstimatedTotal(double estimatedTotal) { this.estimatedTotal = estimatedTotal; }

        public double getRequiredDeposit() { return requiredDeposit; }
        public void setRequiredDeposit(double requiredDeposit) { this.requiredDeposit = requiredDeposit; }

        public double getPaidDeposit() { return paidDeposit; }
        public void setPaidDeposit(double paidDeposit) { this.paidDeposit = paidDeposit; }

        public String getInvoiceCode() { return invoiceCode; }
        public void setInvoiceCode(String invoiceCode) { this.invoiceCode = invoiceCode; }

        public String getPaymentStatus() { return paymentStatus; }
        public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

        public double getInvoiceTotalAmount() { return invoiceTotalAmount; }
        public void setInvoiceTotalAmount(double invoiceTotalAmount) { this.invoiceTotalAmount = invoiceTotalAmount; }

        public double getDepositDeducted() { return depositDeducted; }
        public void setDepositDeducted(double depositDeducted) { this.depositDeducted = depositDeducted; }

        public double getFinalPayable() { return finalPayable; }
        public void setFinalPayable(double finalPayable) { this.finalPayable = finalPayable; }

        public double getPaidAmount() { return paidAmount; }
        public void setPaidAmount(double paidAmount) { this.paidAmount = paidAmount; }

        public Timestamp getHoldExpiresAt() { return holdExpiresAt; }
        public void setHoldExpiresAt(Timestamp holdExpiresAt) { this.holdExpiresAt = holdExpiresAt; }

        public Timestamp getDepositDueAt() { return depositDueAt; }
        public void setDepositDueAt(Timestamp depositDueAt) { this.depositDueAt = depositDueAt; }

        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }

        public boolean isUnassignedProjection() { return unassignedProjection; }
        public void setUnassignedProjection(boolean unassignedProjection) { this.unassignedProjection = unassignedProjection; }

        public boolean isOverdueCheckout() { return overdueCheckout; }
        public void setOverdueCheckout(boolean overdueCheckout) { this.overdueCheckout = overdueCheckout; }

        public boolean isConflict() { return conflict; }
        public void setConflict(boolean conflict) { this.conflict = conflict; }

        public String getConflictReason() { return conflictReason; }
        public void setConflictReason(String conflictReason) { this.conflictReason = conflictReason; }

        public String getDisplayCode() {
            if (bookingCode != null && !bookingCode.isEmpty()) {
                return bookingCode;
            }
            return stayCode != null ? stayCode : ("#" + eventId);
        }

        public long getNights() {
            if (startDate == null || endDate == null) return 1;
            return Math.max(1, ChronoUnit.DAYS.between(startDate, endDate));
        }

        public boolean coversDate(LocalDate date) {
            if (startDate == null || endDate == null || date == null) return false;
            if (!endDate.isAfter(startDate)) {
                return date.equals(startDate);
            }
            return !date.isBefore(startDate) && date.isBefore(endDate);
        }
    }

    public static class ConflictAlert {
        private int roomTypeId;
        private String roomTypeName;
        private Integer roomId;
        private String roomNumber;
        private LocalDate date;
        private int demandCount;
        private int usableCapacity;
        private String codes;
        private String message;

        public int getRoomTypeId() { return roomTypeId; }
        public void setRoomTypeId(int roomTypeId) { this.roomTypeId = roomTypeId; }

        public String getRoomTypeName() { return roomTypeName; }
        public void setRoomTypeName(String roomTypeName) { this.roomTypeName = roomTypeName; }

        public Integer getRoomId() { return roomId; }
        public void setRoomId(Integer roomId) { this.roomId = roomId; }

        public String getRoomNumber() { return roomNumber; }
        public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }

        public int getDemandCount() { return demandCount; }
        public void setDemandCount(int demandCount) { this.demandCount = demandCount; }

        public int getUsableCapacity() { return usableCapacity; }
        public void setUsableCapacity(int usableCapacity) { this.usableCapacity = usableCapacity; }

        public String getCodes() { return codes; }
        public void setCodes(String codes) { this.codes = codes; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    public static class CalendarData {
        private List<Room> rooms = new ArrayList<>();
        private Map<Integer, List<CalendarEvent>> eventsByRoom = new LinkedHashMap<>();
        private List<CalendarEvent> allVisibleEvents = new ArrayList<>();
        private List<CalendarEvent> upcomingArrivals = new ArrayList<>();
        private List<CalendarEvent> recentHistory = new ArrayList<>();
        private List<ConflictAlert> conflicts = new ArrayList<>();
        private int activeRoomCount;
        private int maintenanceRoomCount;
        private int checkedInCount;
        private int confirmedCount;
        private int pendingCount;

        public List<Room> getRooms() { return rooms; }
        public Map<Integer, List<CalendarEvent>> getEventsByRoom() { return eventsByRoom; }
        public List<CalendarEvent> getAllVisibleEvents() { return allVisibleEvents; }
        public List<CalendarEvent> getUpcomingArrivals() { return upcomingArrivals; }
        public List<CalendarEvent> getRecentHistory() { return recentHistory; }
        public List<ConflictAlert> getConflicts() { return conflicts; }

        public int getActiveRoomCount() { return activeRoomCount; }
        public void setActiveRoomCount(int activeRoomCount) { this.activeRoomCount = activeRoomCount; }

        public int getMaintenanceRoomCount() { return maintenanceRoomCount; }
        public void setMaintenanceRoomCount(int maintenanceRoomCount) { this.maintenanceRoomCount = maintenanceRoomCount; }

        public int getCheckedInCount() { return checkedInCount; }
        public void setCheckedInCount(int checkedInCount) { this.checkedInCount = checkedInCount; }

        public int getConfirmedCount() { return confirmedCount; }
        public void setConfirmedCount(int confirmedCount) { this.confirmedCount = confirmedCount; }

        public int getPendingCount() { return pendingCount; }
        public void setPendingCount(int pendingCount) { this.pendingCount = pendingCount; }
    }

    /**
     * Nap du lieu lich dat phong trong khoang ngay [rangeStart, rangeEndExclusive).
     */
    public CalendarData loadCalendar(LocalDate rangeStart, LocalDate rangeEndExclusive,
                                     Integer roomTypeIdFilter, String statusFilter, String keyword) throws Exception {
        CalendarData data = new CalendarData();
        LocalDate today = LocalDate.now();
        String kwLower = (keyword != null && !keyword.trim().isEmpty())
                ? keyword.trim().toLowerCase(Locale.ROOT) : null;

        try (Connection conn = DBUtils.getConnection()) {
            bookingDAO.expirePendingHolds(conn);

            // 1. Tai danh sach tat ca phong dang kinh doanh (de phan bo chuan theo roomType truoc khi loc)
            List<Room> allActiveRooms = loadActiveRooms(conn);
            Map<Integer, List<Room>> roomsByType = new LinkedHashMap<>();
            Map<Integer, Room> roomById = new HashMap<>();
            for (Room r : allActiveRooms) {
                roomById.put(r.getRoomId(), r);
                roomsByType.computeIfAbsent(r.getRoomTypeId(), k -> new ArrayList<>()).add(r);
                data.getEventsByRoom().put(r.getRoomId(), new ArrayList<>());
            }

            // 2. Tai luot luu tru (stays: CheckedIn + CheckedOut trong khoang lich)
            Map<Integer, Integer> stayCountByBooking = new HashMap<>();
            List<CalendarEvent> stayEvents = loadStayEvents(conn, rangeStart, rangeEndExclusive, today, stayCountByBooking);

            // Gan cac stay vao dung phong thuc te va kiem tra trung stay tren cung phong
            for (CalendarEvent ev : stayEvents) {
                if (ev.getRoomId() != null && data.getEventsByRoom().containsKey(ev.getRoomId())) {
                    List<CalendarEvent> roomList = data.getEventsByRoom().get(ev.getRoomId());
                    if (AppConstants.STAY_CHECKED_IN.equals(ev.getStatus())) {
                        for (CalendarEvent existing : roomList) {
                            if (AppConstants.STAY_CHECKED_IN.equals(existing.getStatus()) && eventsOverlap(existing, ev)) {
                                ev.setConflict(true);
                                existing.setConflict(true);
                                String reason = "Trùng 2 phiếu thuê CheckedIn trên cùng phòng " + ev.getRoomNumber();
                                ev.setConflictReason(reason);
                                existing.setConflictReason(reason);
                            }
                        }
                    }
                    roomList.add(ev);
                }
            }

            // 3. Tai cac don Pending (con han giu cho) & Confirmed chua phan phong du
            List<CalendarEvent> projectedBookings = loadPendingAndConfirmedSlots(
                    conn, rangeStart, rangeEndExclusive, stayCountByBooking);

            // Phan bo tung slot don dat phong vao phong vat ly cung hang de hien thi tren ma tran phong x ngay
            for (CalendarEvent slot : projectedBookings) {
                List<Room> candidates = roomsByType.getOrDefault(slot.getRoomTypeId(), Collections.emptyList());
                if (candidates.isEmpty()) {
                    continue;
                }

                Room chosenRoom = null;
                boolean foundCleanSlot = false;

                // Uu tien phong dang khai thac binh thuong (khong Maintenance/Cleaning) va khong trung lich
                for (Room cand : candidates) {
                    if (AppConstants.ROOM_MAINTENANCE.equals(cand.getStatus())
                            || AppConstants.ROOM_CLEANING.equals(cand.getStatus())) {
                        continue;
                    }
                    List<CalendarEvent> existing = data.getEventsByRoom().get(cand.getRoomId());
                    if (!hasActiveOverlap(existing, slot)) {
                        chosenRoom = cand;
                        foundCleanSlot = true;
                        break;
                    }
                }

                // Neu tat ca phong deu trung hoac bao tri/don dep -> gan vao phong it xung dot nhat va danh dau Conflict!
                if (chosenRoom == null) {
                    int minOverlaps = Integer.MAX_VALUE;
                    for (Room cand : candidates) {
                        List<CalendarEvent> existing = data.getEventsByRoom().get(cand.getRoomId());
                        int cnt = countActiveOverlaps(existing, slot);
                        int penalty = AppConstants.ROOM_MAINTENANCE.equals(cand.getStatus())
                                ? 100
                                : (AppConstants.ROOM_CLEANING.equals(cand.getStatus()) ? 50 : 0);
                        if (cnt + penalty < minOverlaps) {
                            minOverlaps = cnt + penalty;
                            chosenRoom = cand;
                        }
                    }
                }

                if (chosenRoom != null) {
                    slot.setRoomId(chosenRoom.getRoomId());
                    slot.setRoomNumber(chosenRoom.getRoomNumber());
                    if (!foundCleanSlot
                            || AppConstants.ROOM_MAINTENANCE.equals(chosenRoom.getStatus())
                            || AppConstants.ROOM_CLEANING.equals(chosenRoom.getStatus())) {
                        slot.setConflict(true);
                        slot.setConflictReason(AppConstants.ROOM_MAINTENANCE.equals(chosenRoom.getStatus())
                                ? "Phòng " + chosenRoom.getRoomNumber() + " đang bảo trì, thiếu phòng trống cho hạng " + slot.getRoomTypeName()
                                : (AppConstants.ROOM_CLEANING.equals(chosenRoom.getStatus())
                                    ? "Phòng " + chosenRoom.getRoomNumber() + " đang dọn dẹp, chưa sẵn sàng phục vụ cho hạng " + slot.getRoomTypeName()
                                    : "Phòng " + chosenRoom.getRoomNumber() + " bị chồng lịch với đơn/lưu trú khác (" + slot.getBookingCode() + ")"));
                    }
                    data.getEventsByRoom().get(chosenRoom.getRoomId()).add(slot);
                }
            }

            // 4. Phat hien nguy co dat trung theo tung ngay x hang phong
            detectDailyConflicts(allActiveRooms, roomsByType, data.getEventsByRoom(), rangeStart, rangeEndExclusive, data.getConflicts());

            // 5. Tai danh sach khach sap nhan phong (hom nay -> +7 ngay) & lich su su dung gan day
            data.getUpcomingArrivals().addAll(loadUpcomingArrivals(conn, today, today.plusDays(7), roomTypeIdFilter, kwLower));
            data.getRecentHistory().addAll(loadRecentHistory(conn, roomTypeIdFilter, kwLower));

            // 6. Loc hien thi theo roomTypeId, status, keyword
            Set<Integer> matchedRoomIdsByEvent = new LinkedHashSet<>();
            for (Room r : allActiveRooms) {
                if (roomTypeIdFilter != null && r.getRoomTypeId() != roomTypeIdFilter) {
                    continue;
                }
                List<CalendarEvent> rawEvents = data.getEventsByRoom().getOrDefault(r.getRoomId(), Collections.emptyList());
                List<CalendarEvent> filteredEvents = new ArrayList<>();
                boolean roomMatchesKw = kwLower == null
                        || (r.getRoomNumber() != null && r.getRoomNumber().toLowerCase(Locale.ROOT).contains(kwLower))
                        || (r.getRoomTypeName() != null && r.getRoomTypeName().toLowerCase(Locale.ROOT).contains(kwLower));

                for (CalendarEvent ev : rawEvents) {
                    if (statusFilter != null && !statusFilter.trim().isEmpty()
                            && !statusFilter.trim().equalsIgnoreCase(ev.getStatus())) {
                        continue;
                    }
                    if (kwLower != null && !roomMatchesKw && !eventMatchesKeyword(ev, kwLower)) {
                        continue;
                    }
                    filteredEvents.add(ev);
                    matchedRoomIdsByEvent.add(r.getRoomId());
                }

                if (kwLower == null || roomMatchesKw || matchedRoomIdsByEvent.contains(r.getRoomId())) {
                    data.getRooms().add(r);
                    data.getEventsByRoom().put(r.getRoomId(), filteredEvents);
                    data.getAllVisibleEvents().addAll(filteredEvents);

                    data.setActiveRoomCount(data.getActiveRoomCount() + 1);
                    if (AppConstants.ROOM_MAINTENANCE.equals(r.getStatus())) {
                        data.setMaintenanceRoomCount(data.getMaintenanceRoomCount() + 1);
                    }
                    for (CalendarEvent ev : filteredEvents) {
                        if (AppConstants.BOOKING_CHECKED_IN.equals(ev.getStatus())) {
                            data.setCheckedInCount(data.getCheckedInCount() + 1);
                        } else if (AppConstants.BOOKING_CONFIRMED.equals(ev.getStatus())) {
                            data.setConfirmedCount(data.getConfirmedCount() + 1);
                        } else if (AppConstants.BOOKING_PENDING.equals(ev.getStatus())) {
                            data.setPendingCount(data.getPendingCount() + 1);
                        }
                    }
                }
            }
        }

        return data;
    }

    private List<Room> loadActiveRooms(Connection conn) throws Exception {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT r.room_id, r.room_number, r.room_type_id, r.floor, r.capacity, "
                + "       r.price_per_night, r.status, r.description, r.is_active, "
                + "       rt.type_name, rt.type_code "
                + "FROM rooms r "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "WHERE r.is_active = 1 "
                + "ORDER BY r.floor ASC, r.room_number ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Room r = new Room();
                r.setRoomId(rs.getInt("room_id"));
                r.setRoomNumber(rs.getString("room_number"));
                r.setRoomTypeId(rs.getInt("room_type_id"));
                r.setFloor(rs.getInt("floor"));
                r.setCapacity(rs.getInt("capacity"));
                r.setPricePerNight(rs.getDouble("price_per_night"));
                r.setStatus(rs.getString("status"));
                r.setDescription(rs.getString("description"));
                r.setActive(rs.getBoolean("is_active"));
                r.setRoomTypeName(rs.getString("type_name"));
                r.setRoomTypeCode(rs.getString("type_code"));
                list.add(r);
            }
        }
        return list;
    }

    private List<CalendarEvent> loadStayEvents(Connection conn, LocalDate rangeStart, LocalDate rangeEndExclusive,
                                               LocalDate today, Map<Integer, Integer> stayCountByBooking) throws Exception {
        List<CalendarEvent> list = new ArrayList<>();
        String sql = "SELECT s.stay_id, s.stay_code, s.booking_id, s.customer_id, s.room_id, "
                + "       s.actual_check_in, s.expected_check_out, s.actual_check_out, s.status AS stay_status, s.notes, "
                + "       c.full_name AS customer_name, c.phone AS customer_phone, "
                + "       r.room_number, r.room_type_id, rt.type_name AS room_type_name, "
                + "       b.booking_code, b.booking_source, b.guest_count, b.room_quantity, "
                + "       b.estimated_total, b.required_deposit, b.paid_deposit, "
                + "       inv.invoice_code, inv.payment_status, inv.total_amount AS inv_total_amount, "
                + "       inv.deposit_deducted AS inv_deposit_deducted, inv.final_payable, inv.paid_amount "
                + "FROM stays s "
                + "JOIN customers c ON s.customer_id = c.customer_id "
                + "JOIN rooms r ON s.room_id = r.room_id "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "LEFT JOIN bookings b ON s.booking_id = b.booking_id "
                + "LEFT JOIN invoices inv ON inv.stay_id = s.stay_id "
                + "WHERE DATE(s.actual_check_in) < ? "
                + "  AND ( "
                + "       (s.status = 'CheckedIn' AND (s.expected_check_out > ? OR (? <= ? AND s.expected_check_out <= ?))) "
                + "    OR (s.status = 'CheckedOut' AND COALESCE(DATE(s.actual_check_out), s.expected_check_out) >= ?) "
                + "  ) "
                + "ORDER BY s.actual_check_in ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(rangeEndExclusive));
            ps.setDate(2, Date.valueOf(rangeStart));
            ps.setDate(3, Date.valueOf(rangeStart));
            ps.setDate(4, Date.valueOf(today));
            ps.setDate(5, Date.valueOf(today));
            ps.setDate(6, Date.valueOf(rangeStart));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CalendarEvent ev = new CalendarEvent();
                    int stayId = rs.getInt("stay_id");
                    ev.setEventId("STAY-" + stayId);
                    ev.setEventType("STAY");
                    String st = rs.getString("stay_status");
                    ev.setStatus(st);
                    ev.setStayId(stayId);
                    ev.setStayCode(rs.getString("stay_code"));
                    int bId = rs.getInt("booking_id");
                    if (!rs.wasNull()) {
                        ev.setBookingId(bId);
                        stayCountByBooking.merge(bId, 1, Integer::sum);
                    }
                    ev.setBookingCode(rs.getString("booking_code"));
                    ev.setBookingSource(rs.getString("booking_source"));
                    ev.setCustomerId(rs.getInt("customer_id"));
                    ev.setCustomerName(rs.getString("customer_name"));
                    ev.setCustomerPhone(rs.getString("customer_phone"));
                    ev.setRoomId(rs.getInt("room_id"));
                    ev.setRoomNumber(rs.getString("room_number"));
                    ev.setRoomTypeId(rs.getInt("room_type_id"));
                    ev.setRoomTypeName(rs.getString("room_type_name"));
                    ev.setGuestCount(rs.getInt("guest_count"));
                    ev.setRoomQuantity(Math.max(1, rs.getInt("room_quantity")));
                    ev.setEstimatedTotal(rs.getDouble("estimated_total"));
                    ev.setRequiredDeposit(rs.getDouble("required_deposit"));
                    ev.setPaidDeposit(rs.getDouble("paid_deposit"));
                    ev.setInvoiceCode(rs.getString("invoice_code"));
                    ev.setPaymentStatus(rs.getString("payment_status"));
                    ev.setInvoiceTotalAmount(rs.getDouble("inv_total_amount"));
                    ev.setDepositDeducted(rs.getDouble("inv_deposit_deducted"));
                    ev.setFinalPayable(rs.getDouble("final_payable"));
                    ev.setPaidAmount(rs.getDouble("paid_amount"));
                    ev.setNotes(rs.getString("notes"));

                    LocalDate start = rs.getTimestamp("actual_check_in").toLocalDateTime().toLocalDate();
                    LocalDate end;
                    if (AppConstants.STAY_CHECKED_IN.equals(st)) {
                        LocalDate expOut = rs.getDate("expected_check_out").toLocalDate();
                        if (!expOut.isAfter(today)) {
                            ev.setOverdueCheckout(true);
                            end = today.plusDays(1);
                        } else {
                            end = expOut;
                        }
                    } else {
                        Timestamp actOut = rs.getTimestamp("actual_check_out");
                        end = actOut != null ? actOut.toLocalDateTime().toLocalDate() : rs.getDate("expected_check_out").toLocalDate();
                        if (!end.isAfter(start)) {
                            end = start.plusDays(1);
                        }
                    }
                    ev.setStartDate(start);
                    ev.setEndDate(end);
                    list.add(ev);
                }
            }
        }
        return list;
    }

    private List<CalendarEvent> loadPendingAndConfirmedSlots(Connection conn, LocalDate rangeStart, LocalDate rangeEndExclusive,
                                                             Map<Integer, Integer> stayCountByBooking) throws Exception {
        List<CalendarEvent> slots = new ArrayList<>();
        String sql = "SELECT b.booking_id, b.booking_code, b.customer_id, b.room_type_id, b.room_quantity, b.guest_count, "
                + "       b.booking_source, b.check_in_date, b.check_out_date, b.special_requests, "
                + "       b.estimated_total, b.required_deposit, b.paid_deposit, b.hold_expires_at, b.deposit_due_at, b.status, "
                + "       c.full_name AS customer_name, c.phone AS customer_phone, rt.type_name AS room_type_name, "
                + "       (SELECT COUNT(*) FROM stays s0 WHERE s0.booking_id = b.booking_id) AS total_stays_cnt "
                + "FROM bookings b "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + "JOIN room_types rt ON b.room_type_id = rt.room_type_id "
                + "WHERE ( "
                + "       (b.status = 'Confirmed' AND (b.paid_deposit >= b.required_deposit OR b.deposit_due_at IS NULL OR b.deposit_due_at > NOW())) "
                + "    OR (b.status = 'Pending' AND (b.hold_expires_at IS NULL OR b.hold_expires_at > NOW())) "
                + "    OR b.status = 'CheckedIn' "
                + "  ) "
                + "  AND b.check_in_date < ? AND b.check_out_date > ? "
                + "ORDER BY CASE WHEN b.status = 'Confirmed' THEN 0 ELSE 1 END, b.check_in_date ASC, b.booking_id ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(rangeEndExclusive));
            ps.setDate(2, Date.valueOf(rangeStart));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int bookingId = rs.getInt("booking_id");
                    int qty = Math.max(1, rs.getInt("room_quantity"));
                    int checkedInAlready = Math.max(stayCountByBooking.getOrDefault(bookingId, 0), rs.getInt("total_stays_cnt"));
                    int remainingSlots = Math.max(0, qty - checkedInAlready);

                    for (int slotIdx = 1; slotIdx <= remainingSlots; slotIdx++) {
                        CalendarEvent ev = new CalendarEvent();
                        ev.setEventId("BK-" + bookingId + "-" + slotIdx);
                        ev.setEventType("BOOKING");
                        ev.setStatus(rs.getString("status"));
                        ev.setBookingId(bookingId);
                        ev.setBookingCode(rs.getString("booking_code"));
                        ev.setBookingSource(rs.getString("booking_source"));
                        ev.setCustomerId(rs.getInt("customer_id"));
                        ev.setCustomerName(rs.getString("customer_name"));
                        ev.setCustomerPhone(rs.getString("customer_phone"));
                        ev.setRoomTypeId(rs.getInt("room_type_id"));
                        ev.setRoomTypeName(rs.getString("room_type_name"));
                        ev.setStartDate(rs.getDate("check_in_date").toLocalDate());
                        ev.setEndDate(rs.getDate("check_out_date").toLocalDate());
                        ev.setGuestCount(rs.getInt("guest_count"));
                        ev.setRoomQuantity(qty);
                        ev.setSlotIndex(slotIdx);
                        ev.setEstimatedTotal(rs.getDouble("estimated_total"));
                        ev.setRequiredDeposit(rs.getDouble("required_deposit"));
                        ev.setPaidDeposit(rs.getDouble("paid_deposit"));
                        ev.setHoldExpiresAt(rs.getTimestamp("hold_expires_at"));
                        ev.setDepositDueAt(rs.getTimestamp("deposit_due_at"));
                        ev.setNotes(rs.getString("special_requests"));
                        ev.setUnassignedProjection(true);
                        slots.add(ev);
                    }
                }
            }
        }
        return slots;
    }

    private void detectDailyConflicts(List<Room> allActiveRooms, Map<Integer, List<Room>> roomsByType,
                                      Map<Integer, List<CalendarEvent>> eventsByRoom,
                                      LocalDate rangeStart, LocalDate rangeEndExclusive,
                                      List<ConflictAlert> outConflicts) {
        // Kiem tra theo tung hang phong va tung ngay trong khoang
        for (Map.Entry<Integer, List<Room>> entry : roomsByType.entrySet()) {
            int rtId = entry.getKey();
            List<Room> typeRooms = entry.getValue();
            if (typeRooms.isEmpty()) continue;

            String rtName = typeRooms.get(0).getRoomTypeName();
            int usableCap = 0;
            for (Room r : typeRooms) {
                if (!AppConstants.ROOM_MAINTENANCE.equals(r.getStatus())
                        && !AppConstants.ROOM_CLEANING.equals(r.getStatus())) {
                    usableCap++;
                }
            }

            for (LocalDate d = rangeStart; d.isBefore(rangeEndExclusive); d = d.plusDays(1)) {
                int demand = 0;
                Set<String> codes = new LinkedHashSet<>();

                for (Room r : typeRooms) {
                    List<CalendarEvent> evs = eventsByRoom.getOrDefault(r.getRoomId(), Collections.emptyList());
                    int roomDayActive = 0;
                    Set<String> roomCodes = new LinkedHashSet<>();

                    for (CalendarEvent ev : evs) {
                        if (AppConstants.STAY_CHECKED_OUT.equals(ev.getStatus())) {
                            continue;
                        }
                        if (ev.coversDate(d)) {
                            demand++;
                            codes.add(ev.getDisplayCode());
                            roomDayActive++;
                            roomCodes.add(ev.getDisplayCode());
                        }
                    }

                    if (roomDayActive > 1) {
                        ConflictAlert cellAlert = new ConflictAlert();
                        cellAlert.setRoomTypeId(rtId);
                        cellAlert.setRoomTypeName(rtName);
                        cellAlert.setRoomId(r.getRoomId());
                        cellAlert.setRoomNumber(r.getRoomNumber());
                        cellAlert.setDate(d);
                        cellAlert.setDemandCount(roomDayActive);
                        cellAlert.setUsableCapacity(1);
                        cellAlert.setCodes(String.join(", ", roomCodes));
                        cellAlert.setMessage("Phòng " + r.getRoomNumber() + " ngày " + d + " có " + roomDayActive
                                + " lịch chồng chéo (" + cellAlert.getCodes() + ").");
                        outConflicts.add(cellAlert);
                    }
                }

                final LocalDate checkDate = d;
                if (demand > usableCap && outConflicts.stream().noneMatch(a -> a.getRoomTypeId() == rtId && checkDate.equals(a.getDate()) && a.getRoomId() == null)) {
                    ConflictAlert typeAlert = new ConflictAlert();
                    typeAlert.setRoomTypeId(rtId);
                    typeAlert.setRoomTypeName(rtName);
                    typeAlert.setDate(d);
                    typeAlert.setDemandCount(demand);
                    typeAlert.setUsableCapacity(usableCap);
                    typeAlert.setCodes(String.join(", ", codes));
                    typeAlert.setMessage("Hạng " + rtName + " ngày " + d + ": nhu cầu " + demand
                            + " phòng vượt quá số phòng khả dụng (" + usableCap + ") — Đơn: " + typeAlert.getCodes());
                    outConflicts.add(typeAlert);
                }
            }
        }
    }

    private List<CalendarEvent> loadUpcomingArrivals(Connection conn, LocalDate fromDate, LocalDate toDate,
                                                     Integer roomTypeIdFilter, String kwLower) throws Exception {
        List<CalendarEvent> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(
                "SELECT b.booking_id, b.booking_code, b.customer_id, b.room_type_id, b.room_quantity, b.guest_count, "
                + "     b.booking_source, b.check_in_date, b.check_out_date, b.special_requests, "
                + "     b.estimated_total, b.required_deposit, b.paid_deposit, b.status, "
                + "     c.full_name AS customer_name, c.phone AS customer_phone, rt.type_name AS room_type_name "
                + "FROM bookings b "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + "JOIN room_types rt ON b.room_type_id = rt.room_type_id "
                + "WHERE b.status IN ('Confirmed', 'Pending') "
                + "  AND (b.status = 'Confirmed' OR b.hold_expires_at IS NULL OR b.hold_expires_at > NOW()) "
                + "  AND b.check_in_date BETWEEN ? AND ? "
        );
        if (roomTypeIdFilter != null) {
            sb.append(" AND b.room_type_id = ? ");
        }
        sb.append(" ORDER BY b.check_in_date ASC, CASE WHEN b.status = 'Confirmed' THEN 0 ELSE 1 END");

        try (PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            ps.setDate(1, Date.valueOf(fromDate));
            ps.setDate(2, Date.valueOf(toDate));
            if (roomTypeIdFilter != null) {
                ps.setInt(3, roomTypeIdFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CalendarEvent ev = new CalendarEvent();
                    ev.setEventId("ARR-" + rs.getInt("booking_id"));
                    ev.setEventType("BOOKING");
                    ev.setStatus(rs.getString("status"));
                    ev.setBookingId(rs.getInt("booking_id"));
                    ev.setBookingCode(rs.getString("booking_code"));
                    ev.setBookingSource(rs.getString("booking_source"));
                    ev.setCustomerId(rs.getInt("customer_id"));
                    ev.setCustomerName(rs.getString("customer_name"));
                    ev.setCustomerPhone(rs.getString("customer_phone"));
                    ev.setRoomTypeId(rs.getInt("room_type_id"));
                    ev.setRoomTypeName(rs.getString("room_type_name"));
                    ev.setStartDate(rs.getDate("check_in_date").toLocalDate());
                    ev.setEndDate(rs.getDate("check_out_date").toLocalDate());
                    ev.setRoomQuantity(rs.getInt("room_quantity"));
                    ev.setGuestCount(rs.getInt("guest_count"));
                    ev.setEstimatedTotal(rs.getDouble("estimated_total"));
                    ev.setRequiredDeposit(rs.getDouble("required_deposit"));
                    ev.setPaidDeposit(rs.getDouble("paid_deposit"));
                    ev.setNotes(rs.getString("special_requests"));
                    if (kwLower == null || eventMatchesKeyword(ev, kwLower)) {
                        list.add(ev);
                    }
                }
            }
        }
        return list;
    }

    private List<CalendarEvent> loadRecentHistory(Connection conn, Integer roomTypeIdFilter, String kwLower) throws Exception {
        List<CalendarEvent> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(
                "SELECT s.stay_id, s.stay_code, s.booking_id, s.customer_id, s.room_id, "
                + "     s.actual_check_in, s.expected_check_out, s.actual_check_out, s.status, s.notes, "
                + "     c.full_name AS customer_name, c.phone AS customer_phone, "
                + "     r.room_number, r.room_type_id, rt.type_name AS room_type_name, b.booking_code "
                + "FROM stays s "
                + "JOIN customers c ON s.customer_id = c.customer_id "
                + "JOIN rooms r ON s.room_id = r.room_id "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "LEFT JOIN bookings b ON s.booking_id = b.booking_id "
                + "WHERE s.status = 'CheckedOut' "
        );
        if (roomTypeIdFilter != null) {
            sb.append(" AND r.room_type_id = ? ");
        }
        sb.append(" ORDER BY COALESCE(s.actual_check_out, s.actual_check_in) DESC LIMIT 12");

        try (PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            if (roomTypeIdFilter != null) {
                ps.setInt(1, roomTypeIdFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CalendarEvent ev = new CalendarEvent();
                    ev.setEventId("HIST-" + rs.getInt("stay_id"));
                    ev.setEventType("STAY");
                    ev.setStatus(rs.getString("status"));
                    ev.setStayId(rs.getInt("stay_id"));
                    ev.setStayCode(rs.getString("stay_code"));
                    int bId = rs.getInt("booking_id");
                    ev.setBookingId(rs.wasNull() ? null : bId);
                    ev.setBookingCode(rs.getString("booking_code"));
                    ev.setCustomerId(rs.getInt("customer_id"));
                    ev.setCustomerName(rs.getString("customer_name"));
                    ev.setCustomerPhone(rs.getString("customer_phone"));
                    ev.setRoomId(rs.getInt("room_id"));
                    ev.setRoomNumber(rs.getString("room_number"));
                    ev.setRoomTypeId(rs.getInt("room_type_id"));
                    ev.setRoomTypeName(rs.getString("room_type_name"));
                    ev.setStartDate(rs.getTimestamp("actual_check_in").toLocalDateTime().toLocalDate());
                    Timestamp actOut = rs.getTimestamp("actual_check_out");
                    LocalDate end = actOut != null ? actOut.toLocalDateTime().toLocalDate()
                            : rs.getDate("expected_check_out").toLocalDate();
                    ev.setEndDate(end.isAfter(ev.getStartDate()) ? end : ev.getStartDate().plusDays(1));
                    ev.setNotes(rs.getString("notes"));
                    if (kwLower == null || eventMatchesKeyword(ev, kwLower)) {
                        list.add(ev);
                    }
                }
            }
        }
        return list;
    }

    private boolean hasActiveOverlap(List<CalendarEvent> existing, CalendarEvent candidate) {
        if (existing == null || existing.isEmpty()) return false;
        for (CalendarEvent ev : existing) {
            if (AppConstants.STAY_CHECKED_OUT.equals(ev.getStatus())) {
                continue;
            }
            if (eventsOverlap(ev, candidate)) {
                return true;
            }
        }
        return false;
    }

    private int countActiveOverlaps(List<CalendarEvent> existing, CalendarEvent candidate) {
        if (existing == null || existing.isEmpty()) return 0;
        int cnt = 0;
        for (CalendarEvent ev : existing) {
            if (AppConstants.STAY_CHECKED_OUT.equals(ev.getStatus())) {
                continue;
            }
            if (eventsOverlap(ev, candidate)) {
                cnt++;
            }
        }
        return cnt;
    }

    private boolean eventsOverlap(CalendarEvent a, CalendarEvent b) {
        if (a.getStartDate() == null || a.getEndDate() == null || b.getStartDate() == null || b.getEndDate() == null) {
            return false;
        }
        return a.getStartDate().isBefore(b.getEndDate()) && a.getEndDate().isAfter(b.getStartDate());
    }

    private boolean eventMatchesKeyword(CalendarEvent ev, String kwLower) {
        if (kwLower == null) return true;
        return (ev.getBookingCode() != null && ev.getBookingCode().toLowerCase(Locale.ROOT).contains(kwLower))
                || (ev.getStayCode() != null && ev.getStayCode().toLowerCase(Locale.ROOT).contains(kwLower))
                || (ev.getCustomerName() != null && ev.getCustomerName().toLowerCase(Locale.ROOT).contains(kwLower))
                || (ev.getCustomerPhone() != null && ev.getCustomerPhone().toLowerCase(Locale.ROOT).contains(kwLower))
                || (ev.getRoomNumber() != null && ev.getRoomNumber().toLowerCase(Locale.ROOT).contains(kwLower))
                || (ev.getRoomTypeName() != null && ev.getRoomTypeName().toLowerCase(Locale.ROOT).contains(kwLower));
    }
}
