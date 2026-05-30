package utils;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Quản lý mã PIN cho chức năng quên mật khẩu
 */
public class QuanLyMaPIN {
    private static QuanLyMaPIN instance;
    private Map<String, ThongTinMaPIN> cacheMaPIN = new ConcurrentHashMap<>();
    private static final long THOI_GIAN_HET_HAN = 10 * 60 * 1000; // 10 phút
    private static final int SO_LAN_THU_TOI_DA = 5;

    private QuanLyMaPIN() {}

    public static QuanLyMaPIN getInstance() {
        if (instance == null) {
            synchronized (QuanLyMaPIN.class) {
                if (instance == null) {
                    instance = new QuanLyMaPIN();
                }
            }
        }
        return instance;
    }

    // Tạo mã PIN 6 chữ số ngẫu nhiên
    public String taoMaPIN() {
        SecureRandom random = new SecureRandom();
        int maPIN = 100000 + random.nextInt(900000);
        return String.valueOf(maPIN);
    }

    // Lưu mã PIN cho email
    public void luuMaPIN(String email, String maPIN) {
        ThongTinMaPIN thongTin = new ThongTinMaPIN(maPIN, System.currentTimeMillis());
        cacheMaPIN.put(email, thongTin);
    }

    // Xác thực mã PIN
    public boolean xacThucMaPIN(String email, String maPINNhap) {
        ThongTinMaPIN thongTin = cacheMaPIN.get(email);

        if (thongTin == null) {
            return false;
        }

        // Kiểm tra hết hạn
        if (System.currentTimeMillis() - thongTin.thoiGianTao > THOI_GIAN_HET_HAN) {
            cacheMaPIN.remove(email);
            return false;
        }

        // Kiểm tra số lần thử
        thongTin.soLanThu++;
        if (thongTin.soLanThu > SO_LAN_THU_TOI_DA) {
            cacheMaPIN.remove(email);
            return false;
        }

        // Kiểm tra mã PIN
        if (thongTin.maPIN.equals(maPINNhap)) {
            return true;
        }

        return false;
    }

    // Xóa mã PIN sau khi sử dụng
    public void xoaMaPIN(String email) {
        cacheMaPIN.remove(email);
    }

    // Kiểm tra còn thời gian hết hạn
    public long layThoiGianConLai(String email) {
        ThongTinMaPIN thongTin = cacheMaPIN.get(email);
        if (thongTin == null) {
            return 0;
        }

        long thoiGianDaTroi = System.currentTimeMillis() - thongTin.thoiGianTao;
        long conLai = THOI_GIAN_HET_HAN - thoiGianDaTroi;

        return conLai > 0 ? conLai / 1000 : 0; // Trả về giây
    }

    // Class nội bộ lưu thông tin mã PIN
    private static class ThongTinMaPIN {
        String maPIN;
        long thoiGianTao;
        int soLanThu;

        ThongTinMaPIN(String maPIN, long thoiGianTao) {
            this.maPIN = maPIN;
            this.thoiGianTao = thoiGianTao;
            this.soLanThu = 0;
        }
    }
}