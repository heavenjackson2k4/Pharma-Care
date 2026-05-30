package entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class PhieuHoanTraThuoc {
	private String ma;
	private LocalDateTime thoiGianLap;
	private HoaDon hoaDon;
	private KhachHang khachHang;
	private NhanVien nhanVien;
	private String ghiChu;

	public PhieuHoanTraThuoc() {
	}

	public PhieuHoanTraThuoc(String ma, LocalDateTime thoiGianLap, HoaDon hoaDon, KhachHang khachHang,
			NhanVien nhanVien, String ghiChu) {
		this.ma = ma;
		this.thoiGianLap = thoiGianLap;
		this.hoaDon = hoaDon;
		this.khachHang = khachHang;
		this.nhanVien = nhanVien;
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

	public HoaDon getHoaDon() {
		return hoaDon;
	}

	public void setHoaDon(HoaDon hoaDon) {
		this.hoaDon = hoaDon;
	}

	public KhachHang getKhachHang() {
		return khachHang;
	}

	public void setKhachHang(KhachHang khachHang) {
		this.khachHang = khachHang;
	}

	public NhanVien getNhanVien() {
		return nhanVien;
	}

	public void setNhanVien(NhanVien nhanVien) {
		this.nhanVien = nhanVien;
	}

	public String getGhiChu() {
		return ghiChu;
	}

	public void setGhiChu(String ghiChu) {
		this.ghiChu = ghiChu;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		PhieuHoanTraThuoc that = (PhieuHoanTraThuoc) o;
		return Objects.equals(ma, that.ma);
	}

	@Override
	public int hashCode() {
		return Objects.hash(ma);
	}

	@Override
	public String toString() {
		return "PhieuHoanTraThuoc[" + "ma=" + ma + ", " + "thoiGianLap=" + thoiGianLap + ", " + "hoaDon=" + hoaDon
				+ ", " + "khachHang=" + khachHang + ", " + "nhanVien=" + nhanVien
				+ ", " + "ghiChu=" + ghiChu + "]";
	}

}