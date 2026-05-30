package entity;

import java.util.Objects;

public class ChiTietPhieuHuyThuoc {
    private PhieuHuyThuoc phieuHuyThuoc;
    private Thuoc thuoc;
    private int soLuong;
    private double donGia;

    public ChiTietPhieuHuyThuoc() {}
    
    public ChiTietPhieuHuyThuoc(PhieuHuyThuoc phieuHuyThuoc, Thuoc thuoc, int soLuong, double donGia) {
		super();
		this.phieuHuyThuoc = phieuHuyThuoc;
		this.thuoc = thuoc;
		this.soLuong = soLuong;
		this.donGia = donGia;
	}

	public PhieuHuyThuoc getPhieuHuyThuoc() { return phieuHuyThuoc; }
    public void setPhieuHuyThuoc(PhieuHuyThuoc phieuHuyThuoc) { this.phieuHuyThuoc = phieuHuyThuoc; }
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
	    ChiTietPhieuHuyThuoc that = (ChiTietPhieuHuyThuoc) o;
	    return Objects.equals(phieuHuyThuoc, that.phieuHuyThuoc) && Objects.equals(thuoc, that.thuoc);
	}

	@Override
	public int hashCode() { return Objects.hash(phieuHuyThuoc, thuoc); }
	
	@Override
	public String toString() {
	    return "ChiTietPhieuHuyThuoc[" + "phieuHuyThuoc=" + phieuHuyThuoc + ", " + "thuoc=" + thuoc + ", " + "soLuong=" + soLuong + "]";
	}
}