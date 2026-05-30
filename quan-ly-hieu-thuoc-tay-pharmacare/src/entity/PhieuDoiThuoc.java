package entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class PhieuDoiThuoc {
	private String ma;
	private LocalDateTime thoiGianLap;
	private HoaDon hoaDon;
	private NhanVien nhanVien;
	private KhachHang khachHang;
	private Double tienKhachTraThem;
	private String ghiChu;

	public PhieuDoiThuoc() {
	}

	public PhieuDoiThuoc(String ma, LocalDateTime thoiGianLap, HoaDon hoaDon, NhanVien nhanVien, KhachHang khachHang,
			Double tienKhachTraThem, String ghiChu) {
		super();
		this.ma = ma;
		this.thoiGianLap = thoiGianLap;
		this.hoaDon = hoaDon;
		this.nhanVien = nhanVien;
		this.khachHang = khachHang;
		this.tienKhachTraThem = tienKhachTraThem;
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

	public Double getTienKhachTraThem() {
		return tienKhachTraThem;
	}

	public void setTienKhachTraThem(Double tienKhachTraThem) {
		this.tienKhachTraThem = tienKhachTraThem;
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
		PhieuDoiThuoc that = (PhieuDoiThuoc) o;
		return Objects.equals(ma, that.ma);
	}

	@Override
	public int hashCode() {
		return Objects.hash(ma);
	}

	@Override
	public String toString() {
		return "PhieuDoiThuoc[" + "ma=" + ma + ", " + "thoiGianLap=" + thoiGianLap + ", " + "hoaDon=" + hoaDon + ", "
				+ "nhanVien=" + nhanVien + ", " + "khachHang=" + khachHang + ", " + "ghiChu=" + ghiChu + "]";
	}

}