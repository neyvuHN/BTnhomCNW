package utils;

/**
 * Tap trung toan bo hang so nghiep vu cua he thong quan ly khach san.
 * Hai thanh vien su dung chung hang so nay de tranh lech ten trang thai/role.
 */
public final class AppConstants {

    private AppConstants() {}

    // Session keys
    public static final String SESSION_USER = "LOGIN_USER";
    public static final String SESSION_CUSTOMER_ID = "LOGIN_CUSTOMER_ID";

    // Roles (Section 2 & 6)
    public static final String ROLE_GUEST = "Guest";
    public static final String ROLE_CUSTOMER = "Customer";
    public static final String ROLE_STAFF = "Staff";
    public static final String ROLE_ADMIN = "Admin";

    // User status
    public static final String USER_ACTIVE = "Active";
    public static final String USER_LOCKED = "Locked";

    // Room status (Section 3.4)
    public static final String ROOM_AVAILABLE = "Available";
    public static final String ROOM_OCCUPIED = "Occupied";
    public static final String ROOM_CLEANING = "Cleaning";
    public static final String ROOM_MAINTENANCE = "Maintenance";

    // Booking status (Section 3.6)
    public static final String BOOKING_PENDING = "Pending";
    public static final String BOOKING_CONFIRMED = "Confirmed";
    public static final String BOOKING_REJECTED = "Rejected";
    public static final String BOOKING_CANCELLED = "Cancelled";
    public static final String BOOKING_CHECKED_IN = "CheckedIn";
    public static final String BOOKING_COMPLETED = "Completed";
    public static final String BOOKING_NO_SHOW = "NoShow";
    public static final String BOOKING_EXPIRED = "Expired";

    // Booking source
    public static final String SOURCE_ONLINE = "Online";
    public static final String SOURCE_WALK_IN = "WalkIn";

    // Stay status (Section 3.7 & 3.8)
    public static final String STAY_CHECKED_IN = "CheckedIn";
    public static final String STAY_CHECKED_OUT = "CheckedOut";

    // Invoice payment status (Section 3.8)
    public static final String PAYMENT_STATUS_UNPAID = "Unpaid";
    public static final String PAYMENT_STATUS_PARTIALLY_PAID = "PartiallyPaid";
    public static final String PAYMENT_STATUS_PAID = "Paid";
    public static final String PAYMENT_STATUS_REFUNDED = "Refunded";

    // Payment transaction types & statuses
    public static final String TX_DEPOSIT = "Deposit";
    public static final String TX_PAYMENT = "Payment";
    public static final String TX_REFUND = "Refund";

    public static final String TX_STATUS_PENDING = "Pending";
    public static final String TX_STATUS_COMPLETED = "Completed";
    public static final String TX_STATUS_FAILED = "Failed";
    public static final String TX_STATUS_CANCELLED = "Cancelled";

    // Maintenance / Cleaning tasks (Section 3.8 - A2)
    public static final String TASK_CLEANING = "Cleaning";
    public static final String TASK_MAINTENANCE = "Maintenance";
    public static final String TASK_STATUS_PENDING = "Pending";
    public static final String TASK_STATUS_IN_PROGRESS = "InProgress";
    public static final String TASK_STATUS_COMPLETED = "Completed";

    // Loyalty tiers (Section 3.9)
    public static final String TIER_MEMBER = "Member";
    public static final String TIER_SILVER = "Silver";
    public static final String TIER_GOLD = "Gold";
    public static final String TIER_PLATINUM = "Platinum";

    public static final String LOYALTY_EARN = "Earn";
    public static final String LOYALTY_REDEEM = "Redeem";
    public static final String LOYALTY_ADJUST = "Adjust";

    // Notifications (Section 3.10 - A4)
    public static final String NOTIF_BOOKING = "Booking";
    public static final String NOTIF_DEPOSIT = "Deposit";
    public static final String NOTIF_CHECKIN = "CheckIn";
    public static final String NOTIF_CANCELLATION = "Cancellation";
    public static final String NOTIF_LOYALTY = "Loyalty";
    public static final String NOTIF_SYSTEM = "System";

    // Reviews (Section 3.13 - B9)
    public static final String REVIEW_VISIBLE = "Visible";
    public static final String REVIEW_HIDDEN = "Hidden";

    // Default business policy values (fallback khi chua doc tu system_policies)
    public static final int DEFAULT_HOLD_MINUTES = 15;
    public static final double DEFAULT_DEPOSIT_RATE = 0.20;
    public static final int DEFAULT_EARN_VND_PER_POINT = 10000;
    public static final int DEFAULT_REDEEM_POINTS = 100;
    public static final double DEFAULT_REDEEM_VND = 10000.0;
    public static final double DEFAULT_MAX_POINT_DISCOUNT_RATE = 0.10;
}
