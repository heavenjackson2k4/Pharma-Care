package entity;

import java.time.LocalDate;
import java.util.Objects;

public class DonThuoc {
    private String ma;
    private LocalDate ngayKe;
    private String tenBacSiKeDon;
    private String tenCoSoKhamBenh;
    private String tenBenhNhan;
    private String chuanDoan;
    private LocalDate ngaySinh;
    private double canNang;
    private double chieuCao;
    private String gioiTinh;
    private String diaChi;
    private String nguoiGiamHo;
    private String soCMND;
    private String soDienThoai;
    private String baoHiemYTe;

    public DonThuoc() {}
    public DonThuoc(String ma, LocalDate ngayKe, String tenBacSiKeDon, String tenCoSoKhamBenh, String tenBenhNhan, String chuanDoan, LocalDate ngaySinh, double canNang, double chieuCao, String gioiTinh, String diaChi, String nguoiGiamHo, String soCMND, String soDienThoai, String baoHiemYTe) {
        this.ma = ma;
        this.ngayKe = ngayKe;
        this.tenBacSiKeDon = tenBacSiKeDon;
        this.tenCoSoKhamBenh = tenCoSoKhamBenh;
        this.tenBenhNhan = tenBenhNhan;
        this.chuanDoan = chuanDoan;
        this.ngaySinh = ngaySinh;
        this.canNang = canNang;
        this.chieuCao = chieuCao;
        this.gioiTinh = gioiTinh;
        this.diaChi = diaChi;
        this.nguoiGiamHo = nguoiGiamHo;
        this.soCMND = soCMND;
        this.soDienThoai = soDienThoai;
        this.baoHiemYTe = baoHiemYTe;
    }
    
    public DonThuoc(String ma) {
		super();
		this.ma = ma;
	}
	public String getMaDonThuoc() { return ma; }
    public void setMaDonThuoc(String ma) { this.ma = ma; }
    public LocalDate getNgayKe() { return ngayKe; }
    public void setNgayKe(LocalDate ngayKe) { this.ngayKe = ngayKe; }
    public String getTenBacSiKeDon() { return tenBacSiKeDon; }
    public void setTenBacSiKeDon(String tenBacSiKeDon) { this.tenBacSiKeDon = tenBacSiKeDon; }
    public String getTenCoSoKhamBenh() { return tenCoSoKhamBenh; }
    public void setTenCoSoKhamBenh(String tenCoSoKhamBenh) { this.tenCoSoKhamBenh = tenCoSoKhamBenh; }
    public String getTenBenhNhan() { return tenBenhNhan; }
    public void setTenBenhNhan(String tenBenhNhan) { this.tenBenhNhan = tenBenhNhan; }
    public String getChuanDoan() { return chuanDoan; }
    public void setChuanDoan(String chuanDoan) { this.chuanDoan = chuanDoan; }
    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }
    public double getCanNang() { return canNang; }
    public void setCanNang(double canNang) { this.canNang = canNang; }
    public double getChieuCao() { return chieuCao; }
    public void setChieuCao(double chieuCao) { this.chieuCao = chieuCao; }
    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public String getNguoiGiamHo() { return nguoiGiamHo; }
    public void setNguoiGiamHo(String nguoiGiamHo) { this.nguoiGiamHo = nguoiGiamHo; }
    public String getSoCMND() { return soCMND; }
    public void setSoCMND(String soCMND) { this.soCMND = soCMND; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public String getBaoHiemYTe() { return baoHiemYTe; }
    public void setBaoHiemYTe(String baoHiemYTe) { this.baoHiemYTe = baoHiemYTe; }

	@Override
	public boolean equals(Object o) {
	    if (this == o) return true;
	    if (o == null || getClass() != o.getClass()) return false;
	    DonThuoc that = (DonThuoc) o;
	    return Objects.equals(ma, that.ma);
	}
	@Override
	public int hashCode() { return Objects.hash(ma); }
	
	@Override
	public String toString() {
	    return "DonThuoc[" + "ma=" + ma + ", " + "ngayKe=" + ngayKe + ", " + "tenBacSiKeDon=" + tenBacSiKeDon + ", " + "tenCoSoKhamBenh=" + tenCoSoKhamBenh + ", " + "tenBenhNhan=" + tenBenhNhan + ", " + "chuanDoan=" + chuanDoan + ", " + "ngaySinh=" + ngaySinh + ", " + "canNang=" + canNang + ", " + "chieuCao=" + chieuCao + ", " + "gioiTinh=" + gioiTinh + ", " + "diaChi=" + diaChi + ", " + "nguoiGiamHo=" + nguoiGiamHo + ", " + "soCMND=" + soCMND + ", " + "soDienThoai=" + soDienThoai + ", " + "baoHiemYTe=" + baoHiemYTe + "]";
	}
}