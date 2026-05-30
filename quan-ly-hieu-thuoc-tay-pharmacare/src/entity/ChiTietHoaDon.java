package entity;

import java.util.Objects;

public class ChiTietHoaDon {
    private HoaDon hoaDon;
    private Thuoc thuoc;
    private String lieuDung;
    private int soLuong;
    private double donGia;

    public ChiTietHoaDon() {}
    public ChiTietHoaDon(HoaDon hoaDon, Thuoc thuoc, String lieuDung, int soLuong, double donGia) {
        this.hoaDon = hoaDon;
        this.thuoc = thuoc;
        this.lieuDung = lieuDung;
        this.soLuong = soLuong;
        this.donGia = donGia;
    }
    

    public HoaDon getHoaDon() {
		return hoaDon;
	}
	public void setHoaDon(HoaDon hoaDon) {
		this.hoaDon = hoaDon;
	}
	public Thuoc getThuoc() {
		return thuoc;
	}
	public void setThuoc(Thuoc thuoc) {
		this.thuoc = thuoc;
	}
	public String getLieuDung() {
		return lieuDung;
	}
	public void setLieuDung(String lieuDung) {
		this.lieuDung = lieuDung;
	}
	public int getSoLuong() {
		return soLuong;
	}
	public void setSoLuong(int soLuong) {
		this.soLuong = soLuong;
	}
	public double getDonGia() {
		return donGia;
	}
	public void setDonGia(double donGia) {
		this.donGia = donGia;
	}
	@Override
	public boolean equals(Object o) {
	    if (this == o) return true;
	    if (o == null || getClass() != o.getClass()) return false;
	    ChiTietHoaDon that = (ChiTietHoaDon) o;
	    return Objects.equals(hoaDon, that.hoaDon) && Objects.equals(thuoc, that.thuoc);
	}
	@Override
	public int hashCode() { return Objects.hash(hoaDon, thuoc); }
	
	@Override
	public String toString() {
	    return "ChiTietHoaDon[" + "hoaDon=" + hoaDon + ", " + "thuoc=" + thuoc + ", " + "lieuDung=" + lieuDung + ", " + "soLuong=" + soLuong + ", " + "donGia=" + donGia + "]";
	}

}
