package entity;

import java.util.Objects;

public class ChiTietDonThuoc {
    private DonThuoc donThuoc;
    private Thuoc thuoc;
    private String lieuDung;
    private int soLuong;
    private double donGia;

    public ChiTietDonThuoc() {}
    public ChiTietDonThuoc(DonThuoc donThuoc, Thuoc thuoc, String lieuDung, int soLuong, double donGia) {
        this.donThuoc = donThuoc;
        this.thuoc = thuoc;
        this.lieuDung = lieuDung;
        this.soLuong = soLuong;
        this.donGia = donGia;
    }
    public DonThuoc getDonThuoc() { return donThuoc; }
    public void setDonThuoc(DonThuoc donThuoc) { this.donThuoc = donThuoc; }
    public Thuoc getThuoc() { return thuoc; }
    public void setThuoc(Thuoc thuoc) { this.thuoc = thuoc; }
    public String getCachDung() { return lieuDung; }
    public void setCachDung(String lieuDung) { this.lieuDung = lieuDung; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }

	@Override
	public boolean equals(Object o) {
	    if (this == o) return true;
	    if (o == null || getClass() != o.getClass()) return false;
	    ChiTietDonThuoc that = (ChiTietDonThuoc) o;
	    return Objects.equals(donThuoc, that.donThuoc) && Objects.equals(thuoc, that.thuoc);
	}
	@Override
	public int hashCode() { return Objects.hash(donThuoc, thuoc); }
	
	@Override
	public String toString() {
	    return "ChiTietDonThuoc[" + "donThuoc=" + donThuoc + ", " + "thuoc=" + thuoc + ", " + "lieuDung=" + lieuDung + ", " + "soLuong=" + soLuong + ", " + "donGia=" + donGia + "]";
	}
}