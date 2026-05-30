package entity;

import java.util.Objects;

public class TaiKhoan {
    private String tenNguoiDung;
    private String matKhau;
    private NhanVien nhanVien;
    private String vaiTro;

    public TaiKhoan() {}
    public TaiKhoan(String tenNguoiDung, String matKhau, NhanVien nhanVien, String vaiTro) {
        this.tenNguoiDung = tenNguoiDung;
        this.matKhau = matKhau;
        this.nhanVien = nhanVien;
        this.vaiTro = vaiTro;
    }
    public String getTenNguoiDung() { return tenNguoiDung; }
    public void setTenNguoiDung(String tenNguoiDung) { this.tenNguoiDung = tenNguoiDung; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }
    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }

	@Override
	public boolean equals(Object o) {
	    if (this == o) return true;
	    if (o == null || getClass() != o.getClass()) return false;
	    TaiKhoan that = (TaiKhoan) o;
	    return Objects.equals(tenNguoiDung, that.tenNguoiDung);
	}
	@Override
	public int hashCode() { return Objects.hash(tenNguoiDung); }
	
	@Override
	public String toString() {
	    return "TaiKhoan[" + "tenNguoiDung=" + tenNguoiDung + ", " + "matKhau=" + matKhau + ", " + "nhanVien=" + nhanVien + ", " + "vaiTro=" + vaiTro + "]";
	}
}