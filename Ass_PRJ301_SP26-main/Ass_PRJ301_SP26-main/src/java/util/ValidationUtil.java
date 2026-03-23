package util;

import java.util.regex.Pattern;

/**
 * Validate dữ liệu đăng ký, đăng nhập.
 */
public class ValidationUtil {

    private static final Pattern EMAIL_GMAIL = Pattern.compile("^[a-zA-Z0-9._%+-]+@gmail\\.com$");
    private static final Pattern FULLNAME_NO_DIGIT = Pattern.compile("^[^0-9]+$");
    private static final int PASSWORD_MIN = 6;

    public static String validateLogin(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            return "Vui lòng nhập email.";
        }
        if (password == null || password.trim().isEmpty()) {
            return "Vui lòng nhập mật khẩu.";
        }
        if (!EMAIL_GMAIL.matcher(email.trim()).matches()) {
            return "Email phải có đuôi @gmail.com.";
        }
        return null;
    }

    public static String validateSignup(String email, String password, String confirm, String fullName, String phone) {
        if (email == null || email.trim().isEmpty()) {
            return "Vui lòng nhập email.";
        }
        if (password == null || password.trim().isEmpty()) {
            return "Vui lòng nhập mật khẩu.";
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            return "Vui lòng nhập họ và tên.";
        }
        if (!EMAIL_GMAIL.matcher(email.trim()).matches()) {
            return "Email phải có đuôi @gmail.com (ví dụ: user@gmail.com).";
        }
        if (password.length() < PASSWORD_MIN) {
            return "Mật khẩu phải có ít nhất 6 ký tự.";
        }
        if (!password.equals(confirm)) {
            return "Mật khẩu xác nhận không khớp.";
        }
        if (!FULLNAME_NO_DIGIT.matcher(fullName.trim()).matches()) {
            return "Họ và tên không được chứa số.";
        }
        if (phone != null && !phone.trim().isEmpty() && !phone.matches("^[0-9]{10,11}$")) {
            return "Số điện thoại phải là 10 hoặc 11 chữ số.";
        }
        return null;
    }

    public static String validateForgotPass(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Vui lòng nhập email.";
        }
        if (!EMAIL_GMAIL.matcher(email.trim()).matches()) {
            return "Email phải có đuôi @gmail.com.";
        }
        return null;
    }

    /**
     * Tạo mật khẩu random 8 ký tự (chữ và số) cho chức năng quên mật khẩu.
     */
    public static String generateRandomPassword() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
        StringBuilder sb = new StringBuilder(8);
        java.util.Random r = new java.util.Random();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(r.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
