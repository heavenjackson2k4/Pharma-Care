package entity;

import java.util.Objects;

public class ChiTietPhieuNhap {
    
    private PhieuNhap phieuNhap;
    private Thuoc thuoc;
    private int soLuong;
    private double donGia;

    // Constructors
    public ChiTietPhieuNhap() {
    }

    public ChiTietPhieuNhap(PhieuNhap phieuNhap, Thuoc thuoc,
                            int soLuong, double donGia) {
        this.phieuNhap = phieuNhap;
        this.thuoc = thuoc;
        this.soLuong = soLuong;
        this.donGia = donGia;
    }

    // Getters and Setters
    public PhieuNhap getPhieuNhap() {
        return phieuNhap;
    }

    public void setPhieuNhap(PhieuNhap phieuNhap) {
        this.phieuNhap = phieuNhap;
    }

    public Thuoc getThuoc() {
        return thuoc;
    }

    public void setThuoc(Thuoc thuoc) {
        this.thuoc = thuoc;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        if (soLuong < 0) {
            throw new IllegalArgumentException("Số lượng phải >= 0");
        }
        this.soLuong = soLuong;
    }

    public double getDonGia() {
        return donGia;
    }

    public void setDonGia(double donGia) {
        if (donGia < 0) {
            throw new IllegalArgumentException("Đơn giá phải >= 0");
        }
        this.donGia = donGia;
    }

    public double tinhThanhTien() {
        return soLuong * donGia;
    }
    
    public String getMaPhieuNhap() {
        return phieuNhap != null ? phieuNhap.getMa() : null;
    }
    
    public String getMaThuoc() {
        return thuoc != null ? thuoc.getMa() : null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChiTietPhieuNhap that = (ChiTietPhieuNhap) o;
        return Objects.equals(phieuNhap, that.phieuNhap) &&
               Objects.equals(thuoc, that.thuoc);
    }

    @Override
    public int hashCode() {
        return Objects.hash(phieuNhap, thuoc);
    }

    @Override
    public String toString() {
        return "ChiTietPhieuNhap{" +
                "maPhieuNhap='" + getMaPhieuNhap() + '\'' +
                ", maThuoc='" + getMaThuoc() + '\'' +
                ", tenThuoc='" + (thuoc != null ? thuoc.getTenThuoc() : "N/A") + '\'' +
                ", soLuong=" + soLuong +
                ", donGia=" + donGia +
                ", thanhTien=" + tinhThanhTien() +
                '}';
    }   
}