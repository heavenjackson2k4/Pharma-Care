package entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class PhieuDatTruoc {
    
    private String ma;
    private LocalDateTime thoiGianLap;
    private NhanVien nhanVien;
    private KhachHang khachHang;
    private DonThuoc donThuoc;
    private LocalDate ngayNhanDuKien; // Ngày dự kiến nhận thuốc
    private double thueVAT;
    private double giamGia;
    private String phuongThucThanhToan;
    private double tienKhachTra; // Tiền đặt cọc
    private String trangThai; // "Đã đặt", "Đã xác nhận", "Đã hủy", "Hoàn thành"
    private String ghiChu;
    
    public PhieuDatTruoc() {
        super();
    }
    
    public PhieuDatTruoc(String ma) {
        super();
        this.ma = ma;
    }
    
    public PhieuDatTruoc(String ma, LocalDateTime thoiGianLap, NhanVien nhanVien, KhachHang khachHang,
			DonThuoc donThuoc, LocalDate ngayNhanDuKien, double thueVAT, double giamGia, String phuongThucThanhToan,
			double tienKhachTra, String trangThai, String ghiChu) {
		super();
		this.ma = ma;
		this.thoiGianLap = thoiGianLap;
		this.nhanVien = nhanVien;
		this.khachHang = khachHang;
		this.donThuoc = donThuoc;
		this.ngayNhanDuKien = ngayNhanDuKien;
		this.thueVAT = thueVAT;
		this.giamGia = giamGia;
		this.phuongThucThanhToan = phuongThucThanhToan;
		this.tienKhachTra = tienKhachTra;
		this.trangThai = trangThai;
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
    
    public KhachHang getKhachHang() {
        return khachHang;
    }
    
    public void setKhachHang(KhachHang khachHang) {
        this.khachHang = khachHang;
    }
    
    public DonThuoc getDonThuoc() {
        return donThuoc;
    }

    public void setDonThuoc(DonThuoc donThuoc) {
        this.donThuoc = donThuoc;
    }
    
    public LocalDate getNgayNhanDuKien() {
        return ngayNhanDuKien;
    }
    
    public void setNgayNhanDuKien(LocalDate ngayNhanDuKien) {
        this.ngayNhanDuKien = ngayNhanDuKien;
    }
    
    public double getThueVAT() {
        return thueVAT;
    }
    
    public void setThueVAT(double thueVAT) {
        this.thueVAT = thueVAT;
    }
    
    public double getGiamGia() {
        return giamGia;
    }
    
    public void setGiamGia(double giamGia) {
        this.giamGia = giamGia;
    }
    
    public String getPhuongThucThanhToan() {
        return phuongThucThanhToan;
    }
    
    public void setPhuongThucThanhToan(String phuongThucThanhToan) {
        this.phuongThucThanhToan = phuongThucThanhToan;
    }
    
    public double getTienKhachTra() {
        return tienKhachTra;
    }
    
    public void setTienKhachTra(double tienKhachTra) {
        this.tienKhachTra = tienKhachTra;
    }
    
    public String getTrangThai() {
        return trangThai;
    }
    
    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
    
    public String getGhiChu() {
        return ghiChu;
    }
    
    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
    
    public double getTongTien() {
        return tinhTongTienThuoc() + thueVAT - giamGia;
    }
    
    public double tinhTongTienThuoc() {
        // Sẽ được tính từ ChiTietPhieuDatTruoc
        // Đây là placeholder, sẽ được override trong controller
        return 0;
    }
    
    public double getTienConLai() {
        return getTongTien() - tienKhachTra;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PhieuDatTruoc)) return false;
        PhieuDatTruoc that = (PhieuDatTruoc) o;
        return Objects.equals(ma, that.ma);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(ma);
    }

	@Override
	public String toString() {
		return "PhieuDatTruoc [ma=" + ma + ", thoiGianLap=" + thoiGianLap + ", nhanVien=" + nhanVien + ", khachHang="
				+ khachHang + ", donThuoc=" + donThuoc + ", ngayNhanDuKien=" + ngayNhanDuKien + ", thueVAT=" + thueVAT
				+ ", giamGia=" + giamGia + ", phuongThucThanhToan=" + phuongThucThanhToan + ", tienKhachTra="
				+ tienKhachTra + ", trangThai=" + trangThai + ", ghiChu=" + ghiChu + "]";
	}
}