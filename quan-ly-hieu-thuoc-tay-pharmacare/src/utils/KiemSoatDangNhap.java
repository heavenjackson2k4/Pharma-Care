package utils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Kiểm soát đăng nhập - Chống brute force attack
 */
public class KiemSoatDangNhap {
    private static KiemSoatDangNhap instance;
    private Map<String, Integer> cacheSoLanThu = new ConcurrentHashMap<>();
    private Map<String, Long> cacheThoiGianKhoa = new ConcurrentHashMap<>();
    
    private static final int SO_LAN_THU_TOI_DA = 5;
    private static final long THOI_GIAN_KHOA = 15 * 60 * 1000; // 15 phút
    
    private KiemSoatDangNhap() {}
    
    public static KiemSoatDangNhap getInstance() {
        if (instance == null) {
            synchronized (KiemSoatDangNhap.class) {
                if (instance == null) {
                    instance = new KiemSoatDangNhap();
                }
            }
        }
        return instance;
    }
    
    public void dangNhapThatBai(String tenNguoiDung) {
        int soLanThu = cacheSoLanThu.getOrDefault(tenNguoiDung, 0);
        soLanThu++;
        cacheSoLanThu.put(tenNguoiDung, soLanThu);
        
        if (soLanThu >= SO_LAN_THU_TOI_DA) {
            cacheThoiGianKhoa.put(tenNguoiDung, System.currentTimeMillis());
        }
    }
    
    public void dangNhapThanhCong(String tenNguoiDung) {
        cacheSoLanThu.remove(tenNguoiDung);
        cacheThoiGianKhoa.remove(tenNguoiDung);
    }
    
    public boolean kiemTraBiKhoa(String tenNguoiDung) {
        if (!cacheThoiGianKhoa.containsKey(tenNguoiDung)) {
            return false;
        }
        
        long thoiGianKhoa = cacheThoiGianKhoa.get(tenNguoiDung);
        long thoiGianHienTai = System.currentTimeMillis();
        
        if (thoiGianHienTai - thoiGianKhoa > THOI_GIAN_KHOA) {
            cacheThoiGianKhoa.remove(tenNguoiDung);
            cacheSoLanThu.remove(tenNguoiDung);
            return false;
        }
        
        return true;
    }
    
    public int laySoLanConLai(String tenNguoiDung) {
        int soLanThu = cacheSoLanThu.getOrDefault(tenNguoiDung, 0);
        return SO_LAN_THU_TOI_DA - soLanThu;
    }
    
    public long layThoiGianKhoaConLai(String tenNguoiDung) {
        if (!cacheThoiGianKhoa.containsKey(tenNguoiDung)) {
            return 0;
        }
        
        long thoiGianKhoa = cacheThoiGianKhoa.get(tenNguoiDung);
        long thoiGianHienTai = System.currentTimeMillis();
        long conLai = THOI_GIAN_KHOA - (thoiGianHienTai - thoiGianKhoa);
        
        return conLai > 0 ? conLai / 1000 / 60 : 0; // Trả về số phút
    }
}