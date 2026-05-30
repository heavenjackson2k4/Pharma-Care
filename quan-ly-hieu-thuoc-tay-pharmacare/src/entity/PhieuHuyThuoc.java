package entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class PhieuHuyThuoc {
	private String ma;
	private NhanVien nhanVien;
	private LocalDateTime thoiGianLap;
	private String lyDoHuy;
	private String phuongThuc;
	private String diaDiem;
	private LocalDate ngayDuyet;
	private String ghiChu;

	public PhieuHuyThuoc() {
	}

	public PhieuHuyThuoc(String ma, NhanVien nhanVien, LocalDateTime thoiGianLap, String lyDoHuy, String phuongThuc,
			String diaDiem, LocalDate ngayDuyet, String ghiChu) {
		this.ma = ma;
		this.nhanVien = nhanVien;
		this.thoiGianLap = thoiGianLap;
		this.lyDoHuy = lyDoHuy;
		this.phuongThuc = phuongThuc;
		this.diaDiem = diaDiem;
		this.ngayDuyet = ngayDuyet;
		this.ghiChu = ghiChu;
	}

	public String getMa() {
		return ma;
	}

	public void setMa(String ma) {
		this.ma = ma;
	}

	public NhanVien getNhanVien() {
		return nhanVien;
	}

	public void setNhanVien(NhanVien nhanVien) {
		this.nhanVien = nhanVien;
	}

	public LocalDateTime getThoiGianLap() {
		return thoiGianLap;
	}

	public void setThoiGianLap(LocalDateTime thoiGianLap) {
		this.thoiGianLap = thoiGianLap;
	}
	
	public String getLyDoHuy() {
		return lyDoHuy;
	}

	public void setLyDoHuy(String lyDoHuy) {
		this.lyDoHuy = lyDoHuy;
	}

	public String getPhuongThuc() {
		return phuongThuc;
	}

	public void setPhuongThuc(String phuongThuc) {
		this.phuongThuc = phuongThuc;
	}

	public String getDiaDiem() {
		return diaDiem;
	}

	public void setDiaDiem(String diaDiem) {
		this.diaDiem = diaDiem;
	}

	public LocalDate getNgayDuyet() {
		return ngayDuyet;
	}

	public void setNgayDuyet(LocalDate ngayDuyet) {
		this.ngayDuyet = ngayDuyet;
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
		PhieuHuyThuoc that = (PhieuHuyThuoc) o;
		return Objects.equals(ma, that.ma);
	}

	@Override
	public int hashCode() {
		return Objects.hash(ma);
	}

	@Override
	public String toString() {
		return "PhieuHuyThuoc[" + "ma=" + ma + ", " + "nhanVien=" + nhanVien + ", " + "thoiGianLap=" + thoiGianLap
				+ ", " + "lyDoHuy=" + lyDoHuy + ", " + "phuongThuc=" + phuongThuc + ", " + "diaDiem=" + diaDiem + ", "
				+ "ngayDuyet=" + ngayDuyet + ", " + "ghiChu=" + ghiChu + "]";
	}

}