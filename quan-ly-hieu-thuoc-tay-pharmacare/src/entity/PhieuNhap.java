package entity;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity class đại diện cho phiếu nhập thuốc
 */
public class PhieuNhap {
    
    private String ma;
    private LocalDateTime thoiGianLap;
    private NhanVien nhanVien;
    private NhaCungCap nhaCungCap;
    private double thueVAT;
    private double chietKhau;
    private String phuongThucThanhToan;
    private double tienDaTra;
    private String ghiChu;

    // Constructors
    public PhieuNhap() {}

    public PhieuNhap(String ma, LocalDateTime thoiGianLap, NhanVien nhanVien,
                     NhaCungCap nhaCungCap, double thueVAT,
                     double chietKhau, String phuongThucThanhToan,
                     double tienDaTra, String ghiChu) {
        this.ma = ma;
        this.thoiGianLap = thoiGianLap;
        this.nhanVien = nhanVien;
        this.nhaCungCap = nhaCungCap;
        this.thueVAT = thueVAT;
        this.chietKhau = chietKhau;
        this.phuongThucThanhToan = phuongThucThanhToan;
        this.tienDaTra = tienDaTra;
        this.ghiChu = ghiChu;
    }

    // Getters and Setters
    public String getMa() {
        return ma;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public LocalDateTime getThoiGianLap() {
        return thoiGianLap;
    }

    public void setThoiGianLap(LocalDateTime thoiGianLap) {
        this.thoiGianLap = thoiGianLap;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien nhanVien) {
        this.nhanVien = nhanVien;
    }

    public NhaCungCap getNhaCungCap() {
        return nhaCungCap;
    }

    public void setNhaCungCap(NhaCungCap nhaCungCap) {
        this.nhaCungCap = nhaCungCap;
    }

    public double getThueVAT() {
        return thueVAT;
    }

    public void setThueVAT(double thueVAT) {
        if (thueVAT < 0) {
            throw new IllegalArgumentException("Thuế VAT phải >= 0");
        }
        this.thueVAT = thueVAT;
    }

    public double getChietKhau() {
        return chietKhau;
    }

    public void setChietKhau(double chietKhau) {
        if (chietKhau < 0) {
            throw new IllegalArgumentException("Chiết khấu phải >= 0");
        }
        this.chietKhau = chietKhau;
    }

    public String getPhuongThucThanhToan() {
        return phuongThucThanhToan;
    }

    public void setPhuongThucThanhToan(String phuongThucThanhToan) {
        this.phuongThucThanhToan = phuongThucThanhToan;
    }

    public double getTienDaTra() {
        return tienDaTra;
    }

    public void setTienDaTra(double tienDaTra) {
        if (tienDaTra < 0) {
            throw new IllegalArgumentException("Tiền đã trả phải >= 0");
        }
        this.tienDaTra = tienDaTra;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
    
    /**
     * Lấy mã nhân viên (tiện ích)
     */
    public String getMaNhanVien() {
        return nhanVien != null ? nhanVien.getMa() : null;
    }
    
    /**
     * Lấy mã nhà cung cấp (tiện ích)
     */
    public String getMaNhaCungCap() {
        return nhaCungCap != null ? nhaCungCap.getMa() : null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PhieuNhap phieuNhap = (PhieuNhap) o;
        return Objects.equals(ma, phieuNhap.ma);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ma);
    }

    @Override
    public String toString() {
        return "PhieuNhap{" +
                "ma='" + ma + '\'' +
                ", thoiGianLap=" + thoiGianLap +
                ", maNhanVien='" + getMaNhanVien() + '\'' +
                ", maNhaCungCap='" + getMaNhaCungCap() + '\'' +
                ", thueVAT=" + thueVAT +
                ", chietKhau=" + chietKhau +
                ", phuongThucThanhToan='" + phuongThucThanhToan + '\'' +
                ", tienDaTra=" + tienDaTra +
                ", ghiChu='" + ghiChu + '\'' +
                '}';
    }
}