package entity;


import java.util.Objects;

public class NhaSanXuat {
    private String ma;
    private String tenNhaSX;
    private String sdt;
    private String quocGia;
    private String diaChi;
    private boolean trangThai;

    public NhaSanXuat() {}
    public NhaSanXuat(String ma, String tenNhaSX, String sdt, String quocGia, String diaChi) {
        this.ma = ma;
        this.tenNhaSX = tenNhaSX;
        this.sdt = sdt;
        this.quocGia = quocGia;
        this.diaChi = diaChi;
    }
    public String getMa() { return ma; }
    public void setMa(String ma) { this.ma = ma; }
    public String getTenNhaSX() { return tenNhaSX; }
    public void setTenNhaSX(String tenNhaSX) { this.tenNhaSX = tenNhaSX; }
    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }
    public String getQuocGia() { return quocGia; }
    public void setQuocGia(String quocGia) { this.quocGia = quocGia; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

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
    NhaSanXuat that = (NhaSanXuat) o;
    return Objects.equals(ma, that.ma);
}
@Override
public int hashCode() { return Objects.hash(ma); }

@Override
public String toString() {
    return "NhaSanXuat[" + "ma=" + ma + ", " + "tenNhaSX=" + tenNhaSX + ", " + "sdt=" + sdt + ", " + "quocGia=" + quocGia + ", " + "diaChi=" + diaChi + "]";
}

}
