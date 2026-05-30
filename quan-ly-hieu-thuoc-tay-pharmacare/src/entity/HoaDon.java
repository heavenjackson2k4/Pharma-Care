package entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class HoaDon {
    private String ma;
    private LocalDateTime thoiGianLap;
    private NhanVien nhanVien;              // FK -> NhanVien
    private KhachHang khachHang;            // FK -> KhachHang
    private DonThuoc donThuoc;              // FK -> DonThuoc (có thể null nếu không lập từ đơn thuốc)
    private double thueVAT;                 // tiền VAT (số tiền, không phải %)
    private double giamGia;                 // tiền giảm giá (số tiền)
    private String phuongThucThanhToan;
    private double tienKhachTra;            // tiền mặt / đã thu
    private String trangThai;
    private String ghiChu;
    
	public HoaDon() {
		super();
	}

	public HoaDon(String ma) {
		super();
		this.ma = ma;
	}
	
	public HoaDon(String ma, LocalDateTime thoiGianLap, NhanVien nhanVien, KhachHang khachHang, DonThuoc donThuoc,
			double thueVAT, double giamGia, String phuongThucThanhToan, double tienKhachTra, String trangThai,
			String ghiChu) {
		super();
		this.ma = ma;
		this.thoiGianLap = thoiGianLap;
		this.nhanVien = nhanVien;
		this.khachHang = khachHang;
		this.donThuoc = donThuoc;
		this.thueVAT = thueVAT;
		this.giamGia = giamGia;
		this.phuongThucThanhToan = phuongThucThanhToan;
		this.tienKhachTra = tienKhachTra;
		this.trangThai = trangThai;
		this.ghiChu = ghiChu;
	}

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
    
    /**
     * Tính tổng tiền hóa đơn
     * Công thức: Tổng tiền thuốc + Thuế VAT - Giảm giá
     */
    public double getTongTien() {
        return tinhTongTienThuoc() + thueVAT - giamGia;
    }

    /**
     * Tính tổng tiền thuốc (chưa bao gồm VAT và giảm giá)
     * Cần lấy từ chi tiết hóa đơn
     */
    public double tinhTongTienThuoc() {
        // Sẽ được tính từ ChiTietHoaDon
        // Đây là placeholder, sẽ được override trong controller
        return 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HoaDon)) return false;
        HoaDon that = (HoaDon) o;
        return Objects.equals(ma, that.ma);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ma);
    }

    @Override
    public String toString() {
        return "HoaDon[" +
                "ma=" + ma +
                ", thoiGianLap=" + thoiGianLap +
                ", nhanVien=" + nhanVien +
                ", khachHang=" + khachHang +
                ", donThuoc=" + donThuoc +
                ", thueVAT=" + thueVAT +
                ", giamGia=" + giamGia +
                ", phuongThucThanhToan=" + phuongThucThanhToan +
                ", tienKhachTra=" + tienKhachTra +
                ", trangThai=" + trangThai +
                ", ghiChu=" + ghiChu +
                ']';
    }
}