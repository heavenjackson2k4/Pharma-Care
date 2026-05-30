package entity;

import java.time.LocalDate;

public class KhachHang {
    private String ma;
    private String hoTen;
    private String sdt;
    private String gioiTinh;
    private LocalDate ngayThamGia;
    private LocalDate ngaySinh;
    private int diemTichLuy;
    private String hang;
    private String email;
    private String diaChi;
    private boolean trangThai;
    // Constructor mặc định
    public KhachHang() {}

    // Constructor đầy đủ
    public KhachHang(String ma, String hoTen, String sdt, String gioiTinh,
    			LocalDate ngayThamGia, LocalDate ngaySinh,
                     int diemTichLuy, String hang, String email, String diaChi) {
        this.ma = ma;
        this.hoTen = hoTen;
        this.sdt = sdt;
        this.gioiTinh = gioiTinh;
        this.ngayThamGia = ngayThamGia;
        this.ngaySinh = ngaySinh;
        this.diemTichLuy = diemTichLuy;
        this.hang = hang;
        this.email = email;
        this.diaChi = diaChi;
    }

    // Getters & Setters
    public String getMa() { return ma; }
    public void setMa(String ma) { this.ma = ma; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }

    public LocalDate getNgayThamGia() { return ngayThamGia; }
    public void setNgayThamGia(LocalDate ngayThamGia) { this.ngayThamGia = ngayThamGia; }

    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }

    public int getDiemTichLuy() { return diemTichLuy; }
    public void setDiemTichLuy(int diemTichLuy) { this.diemTichLuy = diemTichLuy; }

    public String getHang() { return hang; }
    public void setHang(String hang) { this.hang = hang; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    
    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }
    
    @Override
    public String toString() {
        return "KhachHang{" +
                "ma='" + ma + '\'' +
                ", hoTen='" + hoTen + '\'' +
                ", sdt='" + sdt + '\'' +
                ", gioiTinh='" + gioiTinh + '\'' +
                ", ngayThamGia=" + ngayThamGia +
                ", ngaySinh=" + ngaySinh +
                ", diemTichLuy=" + diemTichLuy +
                ", hang='" + hang + '\'' +
                "email='"+email +'\''+
                "diaChi='" + diaChi +'\''+
                '}';
    }
}
