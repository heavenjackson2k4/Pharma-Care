package entity;

import java.util.Objects;

public class ChiTietPhieuDoiThuoc {
    private PhieuDoiThuoc phieuDoiThuoc;
    private Thuoc thuoc;
    private int soLuong;
    private double donGia;

    public ChiTietPhieuDoiThuoc() {}
    public ChiTietPhieuDoiThuoc(PhieuDoiThuoc phieuDoiThuoc, Thuoc thuoc, int soLuong, double donGia) {
        this.phieuDoiThuoc = phieuDoiThuoc;
        this.thuoc = thuoc;
        this.soLuong = soLuong;
        this.donGia = donGia;
    }
    public PhieuDoiThuoc getPhieuDoiThuoc() { return phieuDoiThuoc; }
    public void setPhieuDoiThuoc(PhieuDoiThuoc phieuDoiThuoc) { this.phieuDoiThuoc = phieuDoiThuoc; }
    public Thuoc getThuoc() { return thuoc; }
    public void setThuoc(Thuoc thuoc) { this.thuoc = thuoc; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }

	@Override
	public boolean equals(Object o) {
	    if (this == o) return true;
	    if (o == null || getClass() != o.getClass()) return false;
	    ChiTietPhieuDoiThuoc that = (ChiTietPhieuDoiThuoc) o;
	    return Objects.equals(phieuDoiThuoc, that.phieuDoiThuoc) && Objects.equals(thuoc, that.thuoc);
	}
	@Override
	public int hashCode() { return Objects.hash(phieuDoiThuoc, thuoc); }
	
	@Override
	public String toString() {
	    return "ChiTietPhieuDoiThuoc[" + "phieuDoiThuoc=" + phieuDoiThuoc + ", " + "thuoc=" + thuoc + ", " + "soLuong=" + soLuong + ", " + "donGia=" + donGia + "]";
	}
}