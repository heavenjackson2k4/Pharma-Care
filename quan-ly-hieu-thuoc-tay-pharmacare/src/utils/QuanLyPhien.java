package utils;

import entity.NhanVien;
import entity.TaiKhoan;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Singleton class quản lý phiên đăng nhập
 * Lưu trữ thông tin tài khoản và nhân viên đang đăng nhập
 * 
 * @author PharmaCare Team
 * @version 2.0
 */
public class QuanLyPhien {
    private static QuanLyPhien theBien;
    private TaiKhoan taiKhoanDangNhap;
    private long thoiGianHoatDongCuoi;
    private static final long THOI_GIAN_CHO_PHIEN = 30 * 60 * 1000;  // 30 phút
    private List<BoLangNghePhien> danhSachLangNghe = new ArrayList<>();
    
    private QuanLyPhien() {}
    
    public static QuanLyPhien layTheBien() {
        if (theBien == null) {
            synchronized (QuanLyPhien.class) {
                if (theBien == null) {
                    theBien = new QuanLyPhien();
                }
            }
        }
        return theBien;
    }
    
    public boolean kiemTraQuyen(String chucNang) {
        String vaiTro = layVaiTro();
        return QuanLyPhanQuyen.kiemTraQuyenTruyCapSubmenu(vaiTro, chucNang);
    }

    public Set<String> layDanhSachMenuChoPhep() {
        String vaiTro = layVaiTro();
        return QuanLyPhanQuyen.layDanhSachMenuChoPhep(vaiTro);
    }
    
    public void datTaiKhoanDangNhap(TaiKhoan taiKhoan) {
        this.taiKhoanDangNhap = taiKhoan;
        this.thoiGianHoatDongCuoi = System.currentTimeMillis();
        thongBaoPhienThayDoi();
    }
    
    public TaiKhoan layTaiKhoanDangNhap() {
        return taiKhoanDangNhap;
    }
    
    public NhanVien layNhanVienDangNhap() {
        return (taiKhoanDangNhap != null) ? taiKhoanDangNhap.getNhanVien() : null;
    }
    
    public String layTenNhanVien() {
        NhanVien nv = layNhanVienDangNhap();
        return (nv != null) ? nv.getHoTen() : "Chưa đăng nhập";
    }
    
    public String layMaNhanVien() {
        NhanVien nv = layNhanVienDangNhap();
        return (nv != null) ? nv.getMa() : "";
    }
    
    public String layVaiTro() {
        return (taiKhoanDangNhap != null) ? taiKhoanDangNhap.getVaiTro() : "";
    }
    
    public boolean laQuanTri() {
        String vaiTro = layVaiTro();
        return "Admin".equalsIgnoreCase(vaiTro) || 
               "Quản lý".equalsIgnoreCase(vaiTro) ||
               "Nhân viên quản lý".equalsIgnoreCase(vaiTro);
    }
    
    public void dangXuat() {
        this.taiKhoanDangNhap = null;
        thongBaoPhienThayDoi();
    }
    
    public boolean daDangNhap() {
        return taiKhoanDangNhap != null;
    }
    
    public boolean phienHopLe() {
        return taiKhoanDangNhap != null && 
               taiKhoanDangNhap.getNhanVien() != null;
    }
    
    public interface BoLangNghePhien {
        void khiPhienThayDoi(TaiKhoan taiKhoan);
    }
    
    public void themBoLangNghePhien(BoLangNghePhien boLangNghe) {
        if (!danhSachLangNghe.contains(boLangNghe)) {
            danhSachLangNghe.add(boLangNghe);
        }
    }
    
    public void xoaBoLangNghePhien(BoLangNghePhien boLangNghe) {
        danhSachLangNghe.remove(boLangNghe);
    }
    
    private void thongBaoPhienThayDoi() {
        for (BoLangNghePhien boLangNghe : danhSachLangNghe) {
            boLangNghe.khiPhienThayDoi(taiKhoanDangNhap);
        }
    }
    
    public void capNhatHoatDong() {
        this.thoiGianHoatDongCuoi = System.currentTimeMillis();
    }
    
    public boolean kiemTraPhienHetHan() {
        if (thoiGianHoatDongCuoi == 0 || taiKhoanDangNhap == null) {
            return false;
        }
        
        long thoiGianKhongHoatDong = System.currentTimeMillis() - thoiGianHoatDongCuoi;
        return thoiGianKhongHoatDong > THOI_GIAN_CHO_PHIEN;
    }
    
    // ==================== TIỆN ÍCH ====================
    
    public void datLai() {
        dangXuat();
        danhSachLangNghe.clear();
    }
    
    @Override
    public String toString() {
        if (!daDangNhap()) {
            return "Phiên: Chưa đăng nhập";
        }
        return String.format("Phiên: %s (%s) - Vai trò: %s", 
            layTenNhanVien(), 
            layMaNhanVien(), 
            layVaiTro());
    }
}