package utils;

import java.sql.Date;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Tien ich kiem tra du lieu dau vao phia Server va escape HTML an toan trong JSP.
 */
public final class ValidationUtils {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_.-]{4,50}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(0|\\+84)[0-9]{8,11}$");
    private static final Pattern ID_NUMBER_PATTERN = Pattern.compile("^[A-Za-z0-9]{8,20}$");

    private ValidationUtils() {}

    public static String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    public static String trimToEmpty(String s) {
        return s == null ? "" : s.trim();
    }

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidIdNumber(String idNumber) {
        return idNumber != null && ID_NUMBER_PATTERN.matcher(idNumber.trim()).matches();
    }

    public static Integer parseIntOrNull(String raw) {
        try {
            if (raw != null && !raw.trim().isEmpty()) {
                return Integer.parseInt(raw.trim());
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public static Double parseDoubleOrNull(String raw) {
        try {
            if (raw != null && !raw.trim().isEmpty()) {
                return Double.parseDouble(raw.trim());
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public static Date parseDateOrNull(String raw) {
        try {
            if (raw != null && !raw.trim().isEmpty()) {
                return Date.valueOf(LocalDate.parse(raw.trim()));
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public static String esc(String value) {
        if (value == null) return "";
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
