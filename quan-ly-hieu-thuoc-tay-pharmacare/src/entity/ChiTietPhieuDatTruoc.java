package entity;

import java.util.Objects;

public class ChiTietPhieuDatTruoc {
    private PhieuDatTruoc phieuDatTruoc;
    private Thuoc thuoc;
    private String lieuDung;
    private int soLuong;
    private double donGia;
    
    public ChiTietPhieuDatTruoc() {
		super();
	}
	public ChiTietPhieuDatTruoc(PhieuDatTruoc phieuDatTruoc, Thuoc thuoc, String lieuDung, int soLuong, double donGia) {
		super();
		this.phieuDatTruoc = phieuDatTruoc;
		this.thuoc = thuoc;
		this.lieuDung = lieuDung;
		this.soLuong = soLuong;
		this.donGia = donGia;
	}
	
	

	public PhieuDatTruoc getPhieuDatTruoc() {
		return phieuDatTruoc;
	}
	public void setPhieuDatTruoc(PhieuDatTruoc phieuDatTruoc) {
		this.phieuDatTruoc = phieuDatTruoc;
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
	    ChiTietPhieuDatTruoc that = (ChiTietPhieuDatTruoc) o;
	    return Objects.equals(phieuDatTruoc, that.phieuDatTruoc) && Objects.equals(thuoc, that.thuoc);
	}
	@Override
	public int hashCode() { return Objects.hash(phieuDatTruoc, thuoc); }
	@Override
	public String toString() {
		return "ChiTietPhieuDatTruoc [phieuDatTruoc=" + phieuDatTruoc + ", thuoc=" + thuoc
				+ ", lieuDung=" + lieuDung + ", soLuong=" + soLuong + ", donGia=" + donGia
				+ "]";
	}
}