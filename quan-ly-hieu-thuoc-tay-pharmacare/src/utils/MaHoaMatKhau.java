package utils;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility class để mã hóa và xác thực mật khẩu
 * Sử dụng BCrypt để bảo mật
 */
public class MaHoaMatKhau {

    private static final int DO_PHUC_TAP = 12;

    // Mã hóa mật khẩu (dùng khi thêm/cập nhật)
    public static String maHoaMatKhau(String matKhauGoc) {
        if (matKhauGoc == null || matKhauGoc.isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống");
        }
        return BCrypt.hashpw(matKhauGoc, BCrypt.gensalt(DO_PHUC_TAP));
    }

    // Kiểm tra mật khẩu (dùng khi đăng nhập)
    public static boolean kiemTraMatKhau(String matKhauNhap, String matKhauDaMaHoa) {
        if (matKhauNhap == null || matKhauDaMaHoa == null) {
            return false;
        }

        try {
            return BCrypt.checkpw(matKhauNhap, matKhauDaMaHoa);
        } catch (Exception e) {
            System.err.println("Lỗi kiểm tra mật khẩu: " + e.getMessage());
            return false;
        }
    }

    // Kiểm tra xem mật khẩu đã được mã hóa bằng BCrypt chưa
    public static boolean daMaHoa(String matKhau) {
        if (matKhau == null) {
            return false;
        }
        return matKhau.matches("^\\$2[abxy]?\\$.{56}$");
    }
}