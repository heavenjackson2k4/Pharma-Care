package entity;

import java.util.Objects;

/**
 * Entity class đại diện cho nhà cung cấp
 */
public class NhaCungCap {
    
    private String ma;
    private String tenNCC;
    private String sdt;
    private String maSoThue;
    private String diaChi;
    private String email;
    private boolean trangThai;
    // Constructors
    public NhaCungCap() {
    }

    public NhaCungCap(String ma, String tenNCC, String sdt, String maSoThue,
                      String diaChi, String email) {
        this.ma = ma;
        this.tenNCC = tenNCC;
        this.sdt = sdt;
        this.maSoThue = maSoThue;
        this.diaChi = diaChi;
        this.email = email;
    }

    // Getters and Setters
    public String getMa() {
        return ma;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public String getTenNCC() {
        return tenNCC;
    }

    public void setTenNCC(String tenNCC) {
        this.tenNCC = tenNCC;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }

    public String getMaSoThue() {
        return maSoThue;
    }

    public void setMaSoThue(String maSoThue) {
        this.maSoThue = maSoThue;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NhaCungCap that = (NhaCungCap) o;
        return Objects.equals(ma, that.ma);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ma);
    }

    @Override
    public String toString() {
        return ma + " - " + tenNCC + " - " + sdt;
    }
}