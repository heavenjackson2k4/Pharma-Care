package entity;

import java.time.LocalDate;

public class NhanVien {
    private String ma;            // ma
    private String hoTen;         // hoTen
    private String sdt;           // sdt
    private String gioiTinh;      // gioiTinh (Nam/Nu)
    private LocalDate ngaySinh;   // ngaySinh
    private LocalDate ngayVaoLam; // ngayVaoLam
    private String email;         // email
    private String diaChi;        // diaChi
    private String soCMND;        // soCMND
    private boolean trangThai;
    // Constructor mặc định
    public NhanVien() {
    }
    
    public NhanVien(String ma) {
        this.ma = ma;
    }

    // Constructor đầy đủ
    public NhanVien(String ma, String hoTen, String sdt, String gioiTinh,
    		LocalDate ngaySinh, LocalDate ngayVaoLam,
                    String email, String diaChi, String soCMND) {
        this.ma = ma;
        this.hoTen = hoTen;
        this.sdt = sdt;
        this.gioiTinh = gioiTinh;
        this.ngaySinh = ngaySinh;
        this.ngayVaoLam = ngayVaoLam;
        this.email = email;
        this.diaChi = diaChi;
        this.soCMND = soCMND;
    }

    // Getters và Setters
    public String getMa() {
        return ma;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }

    public String getGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(String gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public LocalDate getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(LocalDate ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public LocalDate getNgayVaoLam() {
        return ngayVaoLam;
    }

    public void setNgayVaoLam(LocalDate ngayVaoLam) {
        this.ngayVaoLam = ngayVaoLam;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public String getSoCMND() {
        return soCMND;
    }

    public void setSoCMND(String soCMND) {
        this.soCMND = soCMND;
    }
    public boolean isDaXoa() {
        return trangThai;
    }
    
    public void setDaXoa(boolean daXoa) {
        this.trangThai = daXoa;
    }

    @Override
    public String toString() {
        return "NhanVien{" +
                "ma='" + ma + '\'' +
                ", hoTen='" + hoTen + '\'' +
                ", sdt='" + sdt + '\'' +
                ", gioiTinh='" + gioiTinh + '\'' +
                ", ngaySinh=" + ngaySinh +
                ", ngayVaoLam=" + ngayVaoLam +
                ", email='" + email + '\'' +
                ", diaChi='" + diaChi + '\'' +
                ", soCMND='" + soCMND + '\'' +
                '}';
    }
}
