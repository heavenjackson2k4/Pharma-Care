package entity;

import java.util.Objects;

public class ChiTietPhieuHoanTraThuoc {
    private PhieuHoanTraThuoc phieuHoanTraThuoc;
    private Thuoc thuoc;
    private int soLuong;
    private double donGia;

    public ChiTietPhieuHoanTraThuoc() {}
    public ChiTietPhieuHoanTraThuoc(PhieuHoanTraThuoc phieuHoanTraThuoc, Thuoc thuoc, int soLuong, double donGia) {
        this.phieuHoanTraThuoc = phieuHoanTraThuoc;
        this.thuoc = thuoc;
        this.soLuong = soLuong;
        this.donGia = donGia;
    }
    public PhieuHoanTraThuoc getPhieuHoanTraThuoc() { return phieuHoanTraThuoc; }
    public void setPhieuHoanTraThuoc(PhieuHoanTraThuoc phieuHoanTraThuoc) { this.phieuHoanTraThuoc = phieuHoanTraThuoc; }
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
	    ChiTietPhieuHoanTraThuoc that = (ChiTietPhieuHoanTraThuoc) o;
	    return Objects.equals(phieuHoanTraThuoc, that.phieuHoanTraThuoc) && Objects.equals(thuoc, that.thuoc);
	}
	@Override
	public int hashCode() { return Objects.hash(phieuHoanTraThuoc, thuoc); }
	
	@Override
	public String toString() {
	    return "ChiTietPhieuHoanTraThuoc[" + "phieuHoanTraThuoc=" + phieuHoanTraThuoc + ", " + "thuoc=" + thuoc + ", " + "soLuong=" + soLuong + ", " + "donGia=" + donGia + "]";
	}
}