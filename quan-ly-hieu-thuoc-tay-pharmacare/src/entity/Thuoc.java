package entity;

import java.time.LocalDate;

public class Thuoc {
	private String ma;
	private NhomThuoc nhomThuoc;
	private ViTriKe viTriKe;
	private String tenThuoc;
	private String hoatChat;
	private String hamLuong;
	private String dangBaoChe;
	private String quyCachDongGoi;
	private String soDangKy;
	private NhaSanXuat nhaSanXuat;
	private String soLo;
	private LocalDate hanSuDung;
	private DonViTinh donViTinh;
	private int soLuong;
	private double giaNhap;
	private double giaBan;
	private boolean trangThai;
	private String urlAnhThuoc;

	public Thuoc() {
		super();
	}

	public Thuoc(String ma, NhomThuoc nhomThuoc, ViTriKe viTriKe, String tenThuoc, String hoatChat, String hamLuong,
			String dangBaoChe, String quyCachDongGoi, String soDangKy, NhaSanXuat nhaSanXuat, String soLo,
			LocalDate hanSuDung, DonViTinh donViTinh, int soLuong, double giaNhap, double giaBan) {
		super();
		this.ma = ma;
		this.nhomThuoc = nhomThuoc;
		this.viTriKe = viTriKe;
		this.tenThuoc = tenThuoc;
		this.hoatChat = hoatChat;
		this.hamLuong = hamLuong;
		this.dangBaoChe = dangBaoChe;
		this.quyCachDongGoi = quyCachDongGoi;
		this.soDangKy = soDangKy;
		this.nhaSanXuat = nhaSanXuat;
		this.soLo = soLo;
		this.hanSuDung = hanSuDung;
		this.donViTinh = donViTinh;
		this.soLuong = soLuong;
		this.giaNhap = giaNhap;
		this.giaBan = giaBan;
	}

	public String getMa() {
		return ma;
	}

	public void setMa(String ma) {
		this.ma = ma;
	}

	public NhomThuoc getNhomThuoc() {
		return nhomThuoc;
	}

	public void setNhomThuoc(NhomThuoc nhomThuoc) {
		this.nhomThuoc = nhomThuoc;
	}

	public ViTriKe getViTriKe() {
		return viTriKe;
	}

	public void setViTriKe(ViTriKe viTriKe) {
		this.viTriKe = viTriKe;
	}

	public String getTenThuoc() {
		return tenThuoc;
	}

	public void setTenThuoc(String tenThuoc) {
		this.tenThuoc = tenThuoc;
	}

	public String getHoatChat() {
		return hoatChat;
	}

	public void setHoatChat(String hoatChat) {
		this.hoatChat = hoatChat;
	}

	public String getHamLuong() {
		return hamLuong;
	}

	public void setHamLuong(String hamLuong) {
		this.hamLuong = hamLuong;
	}

	public String getDangBaoChe() {
		return dangBaoChe;
	}

	public void setDangBaoChe(String dangBaoChe) {
		this.dangBaoChe = dangBaoChe;
	}

	public String getQuyCachDongGoi() {
		return quyCachDongGoi;
	}

	public void setQuyCachDongGoi(String quyCachDongGoi) {
		this.quyCachDongGoi = quyCachDongGoi;
	}

	public String getSoDangKy() {
		return soDangKy;
	}

	public void setSoDangKy(String soDangKy) {
		this.soDangKy = soDangKy;
	}

	public NhaSanXuat getNhaSanXuat() {
		return nhaSanXuat;
	}

	public void setNhaSanXuat(NhaSanXuat nhaSanXuat) {
		this.nhaSanXuat = nhaSanXuat;
	}

	public String getSoLo() {
		return soLo;
	}

	public void setSoLo(String soLo) {
		this.soLo = soLo;
	}

	public LocalDate getHanSuDung() {
		return hanSuDung;
	}

	public void setHanSuDung(LocalDate hanSuDung) {
		this.hanSuDung = hanSuDung;
	}

	public DonViTinh getDonViTinh() {
		return donViTinh;
	}

	public void setDonViTinh(DonViTinh donViTinh) {
		this.donViTinh = donViTinh;
	}

	public int getSoLuong() {
		return soLuong;
	}

	public void setSoLuong(int soLuong) {
		this.soLuong = soLuong;
	}

	public double getGiaNhap() {
		return giaNhap;
	}

	public void setGiaNhap(double giaNhap) {
		this.giaNhap = giaNhap;
	}

	public double getGiaBan() {
		return giaBan;
	}

	public void setGiaBan(double giaBan) {
		this.giaBan = giaBan;
	}

	public boolean isTrangThai() {
		return trangThai;
	}

	public void setTrangThai(boolean trangThai) {
		this.trangThai = trangThai;
	}

	public String getUrlAnhThuoc() {
		return urlAnhThuoc;
	}

	public void setUrlAnhThuoc(String urlAnhThuoc) {
		this.urlAnhThuoc = urlAnhThuoc;
	}

	@Override
	public String toString() {
		return "Thuoc [ma=" + ma + ", nhomThuoc=" + nhomThuoc + ", viTriKe=" + viTriKe + ", tenThuoc=" + tenThuoc
				+ ", hoatChat=" + hoatChat + ", hamLuong=" + hamLuong + ", dangBaoChe=" + dangBaoChe
				+ ", quyCachDongGoi=" + quyCachDongGoi + ", soDangKy=" + soDangKy + ", nhaSanXuat=" + nhaSanXuat
				+ ", soLo=" + soLo + ", hanSuDung=" + hanSuDung + ", donViTinh=" + donViTinh + ", soLuong=" + soLuong
				+ ", giaNhap=" + giaNhap + ", giaBan=" + giaBan + "]";
	}
}