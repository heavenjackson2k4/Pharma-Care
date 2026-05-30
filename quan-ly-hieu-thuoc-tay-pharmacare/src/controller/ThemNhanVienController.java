package controller;

import java.io.File;
import java.io.FileInputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import dao.NhanVienDAO;
import db.KetNoiDataBase;
import entity.NhanVien;
import gui.forms.ThemNhanVienForm;

public class ThemNhanVienController {
	// Constants
	private static final String REGEX_TEN_KHONG_DAU = "^[A-Z][a-z]+(\\s[A-Z][a-z]*)*$";
	private static final String REGEX_TEN_CO_DAU = "([A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]"
			+ "[a-zàáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ]*)"
			+ "(\\s[A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]"
			+ "[a-zàáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ]*)*";
	private static final String REGEX_SDT = "^0\\d{9}$";
	private static final String REGEX_CMND = "^\\d{9}(\\d{3})?$";
	private static final String REGEX_EMAIL = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
	private static final int TEN_MIN_LENGTH = 2;
	private static final int TEN_MAX_LENGTH = 100;
	private static final int EMAIL_MAX_LENGTH = 100;
	private static final int DIA_CHI_MAX_LENGTH = 200;
	private static final int TUOI_TOI_THIEU = 18;
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	private NhanVienDAO dao;
	private ThemNhanVienForm view;
	private String maNhanVienDangChon;

	public ThemNhanVienController(ThemNhanVienForm view) {
		this.view = view;
		this.dao = new NhanVienDAO();
		this.maNhanVienDangChon = null;
	}

	// Getters and Setters
	public NhanVienDAO getDao() {
		return dao;
	}

	public String getMaNhanVienDangChon() {
		return maNhanVienDangChon;
	}

	public void setMaNhanVienDangChon(String ma) {
		this.maNhanVienDangChon = ma;
	}

	// ============== Inner Class - Kết quả kiểm tra ==============

	public static class KetQuaKiemTra {
		public boolean hopLe;
		public String thongBaoLoi;
		public String truongLoi;

		public static KetQuaKiemTra thanhCong() {
			return new KetQuaKiemTra(true, null, null);
		}

		public static KetQuaKiemTra thatBai(String loi, String truong) {
			return new KetQuaKiemTra(false, loi, truong);
		}

		private KetQuaKiemTra(boolean hopLe, String thongBaoLoi, String truongLoi) {
			this.hopLe = hopLe;
			this.thongBaoLoi = thongBaoLoi;
			this.truongLoi = truongLoi;
		}
	}

	// ============== Validation Methods ==============

	public KetQuaKiemTra kiemTraDuLieuForm() {
		String maNV = view.getTxtMaNhanVien().getText().trim();
		String tenNV = view.getTxtTenNhanVien().getText().trim();
		String sdt = view.getTxtSoDienThoai().getText().trim();
		String email = view.getTxtEmail().getText().trim();
		String soCMND = view.getTxtSoCMND().getText().trim();
		String diaChi = view.getTxtDiaChi().getText().trim();
		Date ngaySinh = view.getTxtNgaySinh().getDate();
		String gioiTinh = view.layGioiTinhTuRadio();

		return kiemTraDuLieu(maNV, tenNV, sdt, email, soCMND, diaChi, ngaySinh, gioiTinh);
	}

	private KetQuaKiemTra kiemTraDuLieu(String maNV, String tenNV, String sdt, String email, String soCMND,
			String diaChi, Date ngaySinh, String gioiTinh) {
		// Kiểm tra mã nhân viên
		if (maNV.isEmpty()) {
			return KetQuaKiemTra.thatBai("Vui lòng nhập mã nhân viên!", "maNV");
		}

		if (maNhanVienDangChon == null && dao.kiemTraMaNhanVienTonTai(maNV)) {
			return KetQuaKiemTra.thatBai("Mã nhân viên '" + maNV + "' đã tồn tại!", "maNV");
		}

		if (maNhanVienDangChon != null && !maNhanVienDangChon.equals(maNV) && dao.kiemTraMaNhanVienTonTai(maNV)) {
			return KetQuaKiemTra.thatBai("Mã nhân viên '" + maNV + "' đã tồn tại!", "maNV");
		}

		// Các kiểm tra khác
		KetQuaKiemTra ketQua = kiemTraTenNhanVien(tenNV);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraSoDienThoai(sdt);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraSoCMND(soCMND);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraEmail(email);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraDiaChi(diaChi);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraNgaySinh(ngaySinh);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraGioiTinh(gioiTinh);
		if (!ketQua.hopLe)
			return ketQua;

		String maLoaiTru = maNhanVienDangChon != null ? maNhanVienDangChon : "";
		return kiemTraTrungLapDB(maNV, sdt, soCMND, email, maLoaiTru);
	}

	private KetQuaKiemTra kiemTraDuLieuCoBan() {
		String tenNV = view.getTxtTenNhanVien().getText().trim();
		String sdt = view.getTxtSoDienThoai().getText().trim();
		String email = view.getTxtEmail().getText().trim();
		String soCMND = view.getTxtSoCMND().getText().trim();
		String diaChi = view.getTxtDiaChi().getText().trim();
		Date ngaySinh = view.getTxtNgaySinh().getDate();
		String gioiTinh = view.layGioiTinhTuRadio();

		KetQuaKiemTra ketQua = kiemTraTenNhanVien(tenNV);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraSoDienThoai(sdt);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraSoCMND(soCMND);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraEmail(email);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraDiaChi(diaChi);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraNgaySinh(ngaySinh);
		if (!ketQua.hopLe)
			return ketQua;

		return kiemTraGioiTinh(gioiTinh);
	}

	private KetQuaKiemTra kiemTraTenNhanVien(String tenNV) {
		if (tenNV.isEmpty()) {
			return KetQuaKiemTra.thatBai("Vui lòng nhập họ tên!", "tenNV");
		}

		if (tenNV.length() < TEN_MIN_LENGTH || tenNV.length() > TEN_MAX_LENGTH) {
			return KetQuaKiemTra.thatBai("Họ tên phải từ " + TEN_MIN_LENGTH + "-" + TEN_MAX_LENGTH + " ký tự!",
					"tenNV");
		}

		if (!(tenNV.matches(REGEX_TEN_CO_DAU) || tenNV.matches(REGEX_TEN_KHONG_DAU))) {
			return KetQuaKiemTra.thatBai("Họ tên phải viết HOA chữ cái đầu mỗi từ!", "tenNV");
		}

		return KetQuaKiemTra.thanhCong();
	}

	private KetQuaKiemTra kiemTraSoDienThoai(String sdt) {
		if (sdt.isEmpty()) {
			return KetQuaKiemTra.thatBai("Vui lòng nhập số điện thoại!", "sdt");
		}

		if (!sdt.matches(REGEX_SDT)) {
			return KetQuaKiemTra.thatBai("SĐT phải có 10 số, bắt đầu bằng 0!", "sdt");
		}

		return KetQuaKiemTra.thanhCong();
	}

	private KetQuaKiemTra kiemTraSoCMND(String soCMND) {
		if (soCMND.isEmpty()) {
			return KetQuaKiemTra.thatBai("Vui lòng nhập số CMND/CCCD!", "soCMND");
		}

		if (!soCMND.matches(REGEX_CMND)) {
			return KetQuaKiemTra.thatBai("CMND/CCCD phải 9 hoặc 12 số!", "soCMND");
		}

		return KetQuaKiemTra.thanhCong();
	}

	private KetQuaKiemTra kiemTraEmail(String email) {
		if (email.isEmpty()) {
			return KetQuaKiemTra.thatBai("Vui lòng nhập email!", "email");
		}

		if (!email.matches(REGEX_EMAIL)) {
			return KetQuaKiemTra.thatBai("Email không đúng định dạng!", "email");
		}

		if (email.length() > EMAIL_MAX_LENGTH) {
			return KetQuaKiemTra.thatBai("Email quá dài!", "email");
		}

		return KetQuaKiemTra.thanhCong();
	}

	private KetQuaKiemTra kiemTraDiaChi(String diaChi) {
		if (diaChi.isEmpty()) {
			return KetQuaKiemTra.thatBai("Vui lòng nhập địa chỉ!", "diaChi");
		}

		if (diaChi.length() > DIA_CHI_MAX_LENGTH) {
			return KetQuaKiemTra.thatBai("Địa chỉ quá dài!", "diaChi");
		}

		return KetQuaKiemTra.thanhCong();
	}

	private KetQuaKiemTra kiemTraNgaySinh(Date ngaySinh) {
		if (ngaySinh == null) {
			return KetQuaKiemTra.thatBai("Vui lòng chọn ngày sinh!", "ngaySinh");
		}

		LocalDate ngaySinhLocal = ngaySinh.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		LocalDate ngayHienTai = LocalDate.now();

		if (ngaySinhLocal.isAfter(ngayHienTai)) {
			return KetQuaKiemTra.thatBai("Ngày sinh không được lớn hơn ngày hiện tại!", "ngaySinh");
		}

		Period tuoi = Period.between(ngaySinhLocal, ngayHienTai);
		if (tuoi.getYears() < TUOI_TOI_THIEU) {
			return KetQuaKiemTra.thatBai("Nhân viên phải đủ " + TUOI_TOI_THIEU + " tuổi!", "ngaySinh");
		}

		return KetQuaKiemTra.thanhCong();
	}

	private KetQuaKiemTra kiemTraGioiTinh(String gioiTinh) {
		if (gioiTinh == null || gioiTinh.isEmpty()) {
			return KetQuaKiemTra.thatBai("Vui lòng chọn giới tính!", "gioiTinh");
		}
		return KetQuaKiemTra.thanhCong();
	}

	private KetQuaKiemTra kiemTraTrungLapDB(String ma, String sdt, String soCMND, String email, String maLoaiTru) {

		dao.kiemTraMaNhanVienTonTai(ma);

		if (dao.kiemTraSoDienThoaiTonTai(sdt, maLoaiTru)) {
			return KetQuaKiemTra.thatBai("SĐT '" + sdt + "' đã tồn tại!", "sdt");
		}

		if (dao.kiemTraSoCMNDTonTai(soCMND, maLoaiTru)) {
			return KetQuaKiemTra.thatBai("CMND '" + soCMND + "' đã tồn tại!", "soCMND");
		}

		if (!email.isEmpty() && dao.kiemTraEmailTonTai(email, maLoaiTru)) {
			return KetQuaKiemTra.thatBai("Email '" + email + "' đã tồn tại!", "email");
		}

		return KetQuaKiemTra.thanhCong();
	}

	// ============== CRUD Operations ==============

	public void xuLyLuu() {
		KetQuaKiemTra ketQua = kiemTraDuLieuForm();

		if (!ketQua.hopLe) {
			showError(ketQua.thongBaoLoi);
			focusTruongLoi(ketQua.truongLoi);
			return;
		}

		NhanVien nv = taoDoiTuongTuForm();

		try {
			// Kiểm tra và tạo mã mới nếu mã hiện tại trống hoặc đã tồn tại
			String maHienTai = nv.getMa();
			if (maHienTai == null || maHienTai.trim().isEmpty() || dao.kiemTraMaTonTai(maHienTai)) {
				String maMoi = dao.taoMaNhanVienTuDong();
				nv.setMa(maMoi);
				view.getTxtMaNhanVien().setText(maMoi);
			}

			boolean thanhCong = dao.themNhanVien(nv);

			if (thanhCong) {
				showInfo("Thêm thành công!\nMã: " + nv.getMa());
				xoaForm();
				taiDuLieuLenBang();
			} else {
				showError("Thêm thất bại!");
			}

		} catch (SQLException e) {
			// In lỗi ra console để debug
			e.printStackTrace();

			// Kiểm tra lỗi trùng khóa chính (PRIMARY KEY)
			if (e.getMessage() != null && (e.getMessage().contains("PRIMARY KEY")
					|| e.getMessage().contains("duplicate key") || e.getMessage().contains("đã tồn tại"))) {

				String maMoi = dao.taoMaNhanVienTuDong();
				view.getTxtMaNhanVien().setText(maMoi);
				showWarning("Mã bị trùng! Đã tạo mã mới: " + maMoi + "\nVui lòng thử lại.");

			} else {
				showError("Lỗi khi thêm nhân viên: " + e.getMessage());
			}
		}
	}

	public void xuLyLuuVaThemMoi() {
		xuLyLuu();
		if (!view.getTxtTenNhanVien().getText().trim().isEmpty()) {
			view.getTxtTenNhanVien().requestFocus();
			view.getTxtTenNhanVien().selectAll();
		}
	}

	public void xuLyCapNhat() throws SQLException {

		List<String> danhSachMa = layDanhSachMaDaChon();
		if (danhSachMa.isEmpty()) {
			showWarning("Vui lòng chọn 1 dòng để cập nhật!");
			return;
		} else if (danhSachMa.size() != 1) {
			showError("Cập nhật chỉ áp dụng cho 1 NHÂN VIÊN!\nVui lòng bỏ chọn các dòng khác.");
			return;
		}

		String maNV = danhSachMa.get(0);
		KetQuaKiemTra ketQua = kiemTraDuLieuCoBan();
		if (!ketQua.hopLe) {
			showError(ketQua.thongBaoLoi);
			focusTruongLoi(ketQua.truongLoi);
			return;
		}

		int xacNhan = JOptionPane.showConfirmDialog(view,
				"Bạn có chắc chắn muốn CẬP NHẬT thông tin nhân viên?\n\n" + "Mã NV: " + maNV + " (không đổi)\n"
						+ "Họ tên: " + view.getTxtTenNhanVien().getText().trim(),
				"Xác nhận cập nhật", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

		if (xacNhan != JOptionPane.YES_OPTION) {
			return;
		}

		NhanVien nv = taoDoiTuongTuForm();
		nv.setMa(maNV);

		if (dao.capNhatNhanVien(nv)) {
			showInfo("CẬP NHẬT THÀNH CÔNG!\n" + "Mã NV: " + maNV + "\n" + "Họ tên: " + nv.getHoTen());
			taiDuLieuLenBang();
			setCheckboxValueTheoMa(maNV, true);
			setMaNhanVienDangChon(maNV);
			hienThiNhanVienLenForm(dao.layNhanVienTheoMa(maNV));
		} else {
			showError("CẬP NHẬT THẤT BẠI!\nMã NV: " + maNV + "\nVui lòng thử lại!");
		}
	}

	public void xuLyXoa() throws SQLException {
		List<String> danhSachMa = layDanhSachMaDaChon();
		if (danhSachMa.isEmpty()) {
			showWarning("Vui lòng chọn nhân viên cần xóa!");
			return;
		}

		String thongBao = danhSachMa.size() == 1 ? "Bạn có chắc chắn muốn xóa nhân viên này?"
				: "Bạn có chắc chắn muốn xóa " + danhSachMa.size() + " nhân viên?";

		int ketQua = JOptionPane.showConfirmDialog(view, thongBao, "Xác nhận xóa", JOptionPane.YES_NO_OPTION,
				JOptionPane.WARNING_MESSAGE);

		if (ketQua == JOptionPane.YES_OPTION) {
			int soXoaThanhCong = dao.xoaNhieuNhanVien(danhSachMa);
			if (soXoaThanhCong > 0) {
				String thongBaoKetQua = "Đã xóa " + soXoaThanhCong + " nhân viên thành công!";
				if (soXoaThanhCong < danhSachMa.size()) {
					thongBaoKetQua += "\n" + (danhSachMa.size() - soXoaThanhCong)
							+ " nhân viên xóa thất bại (có thể đang được sử dụng)!";
				}
				showInfo(thongBaoKetQua);
				taiDuLieuLenBang();
				xoaForm();
			} else {
				showError("Xóa thất bại! Nhân viên có thể đang được sử dụng.");
			}
		}
	}

	// ============== Form Operations ==============

	public void xoaForm() {
		for (int i = 0; i < view.getMauBang().getRowCount(); i++) {
			setCheckboxValue(i, false);
		}
		xoaFormKhongXoaCheckbox();
	}

	public void xoaFormKhongXoaCheckbox() {
		view.getTxtMaNhanVien().setText(dao.taoMaNhanVienTuDong());
		view.getTxtTenNhanVien().setText("");
		view.getTxtSoDienThoai().setText("");
		view.getTxtEmail().setText("");
		view.getTxtSoCMND().setText("");
		view.getTxtDiaChi().setText("");
		view.getTxtNgaySinh().setDate(null);
		view.getTxtNgayVaoLam().setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
		view.getRdoNam().setSelected(true);
		setMaNhanVienDangChon(null);
		view.getTxtMaNhanVien().setEditable(true);
		view.getTxtTenNhanVien().requestFocus();
	}

	public void hienThiNhanVienLenForm(NhanVien nv) {
		if (nv == null)
			return;

		view.getTxtMaNhanVien().setText(nv.getMa());
		view.getTxtTenNhanVien().setText(nv.getHoTen() != null ? nv.getHoTen() : "");
		view.getTxtSoDienThoai().setText(nv.getSdt() != null ? nv.getSdt() : "");
		view.getTxtEmail().setText(nv.getEmail() != null ? nv.getEmail() : "");
		view.getTxtSoCMND().setText(nv.getSoCMND() != null ? nv.getSoCMND() : "");
		view.getTxtDiaChi().setText(nv.getDiaChi() != null ? nv.getDiaChi() : "");

		if (nv.getNgaySinh() != null) {
			view.getTxtNgaySinh().setDate(java.sql.Date.valueOf(nv.getNgaySinh()));
		} else {
			view.getTxtNgaySinh().setDate(null);
		}

		if (nv.getNgayVaoLam() != null) {
			view.getTxtNgayVaoLam().setText(nv.getNgayVaoLam().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
		} else {
			view.getTxtNgayVaoLam().setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
		}

		if ("Nam".equals(nv.getGioiTinh())) {
			view.getRdoNam().setSelected(true);
		} else if ("Nữ".equals(nv.getGioiTinh())) {
			view.getRdoNu().setSelected(true);
		}

		view.getTxtMaNhanVien().setEditable(false);
		view.getTxtTenNhanVien().requestFocus();
	}

	private NhanVien taoDoiTuongTuForm() {
		NhanVien nv = new NhanVien();
		nv.setMa(maNhanVienDangChon != null ? maNhanVienDangChon : dao.taoMaNhanVienTuDong());
		nv.setHoTen(view.getTxtTenNhanVien().getText().trim());
		nv.setSdt(view.getTxtSoDienThoai().getText().trim());
		nv.setGioiTinh(view.layGioiTinhTuRadio());

		Date ngaySinh = view.getTxtNgaySinh().getDate();
		if (ngaySinh != null) {
			nv.setNgaySinh(ngaySinh.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
		}

		nv.setEmail(view.getTxtEmail().getText().trim());
		nv.setSoCMND(view.getTxtSoCMND().getText().trim());
		nv.setDiaChi(view.getTxtDiaChi().getText().trim());

		String ngayVaoLamStr = view.getTxtNgayVaoLam().getText().trim();
		if (!ngayVaoLamStr.isEmpty()) {
			try {
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
				LocalDate ngayVaoLam = LocalDate.parse(ngayVaoLamStr, formatter);
				nv.setNgayVaoLam(ngayVaoLam);
			} catch (Exception e) {
				// Nếu parse lỗi, dùng thời gian hiện tại
				nv.setNgayVaoLam(LocalDate.now());
			}
		} else {
			nv.setNgayVaoLam(LocalDate.now());
		}
		return nv;
	}

	// ============== Table Operations ==============

	public void taoMaTuDong() {
		view.getTxtMaNhanVien().setText(dao.taoMaNhanVienTuDong());
	}

	public void taiDuLieuLenBang() throws SQLException {
		DefaultTableModel model = view.getMauBang();
		model.setRowCount(0);

		List<NhanVien> danhSach = dao.layTatCaNhanVienChuaXoa();
		for (NhanVien nv : danhSach) {
			String ngaySinhStr = nv.getNgaySinh() != null ? nv.getNgaySinh().format(DATE_FORMATTER) : "";
			String ngayVaoLamStr = nv.getNgayVaoLam() != null ? nv.getNgayVaoLam().format(DATE_FORMATTER) : "";

			model.addRow(new Object[] { false, nv.getMa(), nv.getHoTen(), nv.getSdt(), nv.getGioiTinh(), ngaySinhStr,
					ngayVaoLamStr, nv.getEmail(), nv.getDiaChi(), nv.getSoCMND() });
		}
	}

	public void timKiem(String tuKhoa) throws SQLException {
		DefaultTableModel model = view.getMauBang();
		model.setRowCount(0);

		List<NhanVien> ketQua = tuKhoa.trim().isEmpty() ? dao.layTatCaNhanVienChuaXoa()
				: dao.timKiemNhanVien(tuKhoa.trim());

		for (NhanVien nv : ketQua) {
			String ngaySinhStr = nv.getNgaySinh() != null ? nv.getNgaySinh().format(DATE_FORMATTER) : "";
			String ngayVaoLamStr = nv.getNgayVaoLam() != null ? nv.getNgayVaoLam().format(DATE_FORMATTER) : "";

			model.addRow(new Object[] { false, nv.getMa(), nv.getHoTen(), nv.getSdt(), nv.getGioiTinh(), ngaySinhStr,
					ngayVaoLamStr, nv.getEmail(), nv.getDiaChi(), nv.getSoCMND() });
		}
	}

	public void xuLyClickBang() {
		int dong = view.getTblNhanVien().getSelectedRow();
		if (dong < 0)
			return;

		Boolean currentCheck = (Boolean) view.getMauBang().getValueAt(dong, 0);
		if (!currentCheck) {
			setCheckboxValue(dong, true);
			String maNV = (String) view.getMauBang().getValueAt(dong, 1);
			setMaNhanVienDangChon(maNV);
			NhanVien nv = dao.layNhanVienTheoMa(maNV);
			if (nv != null) {
				hienThiNhanVienLenForm(nv);
			}
		} else {
			setCheckboxValue(dong, false);
			int dongGanNhat = timDongDuocChonGanNhat();
			if (dongGanNhat != -1) {
				String maNV = (String) view.getMauBang().getValueAt(dongGanNhat, 1);
				setMaNhanVienDangChon(maNV);
				NhanVien nv = dao.layNhanVienTheoMa(maNV);
				if (nv != null) {
					hienThiNhanVienLenForm(nv);
				}
			} else {
				xoaFormKhongXoaCheckbox();
			}
		}
	}

	/**
	 * Khôi phục nhân viên đã xóa
	 * 
	 * @throws SQLException
	 */
	public void xuLyKhoiPhuc() throws SQLException {
		List<String> danhSachMa = layDanhSachMaDaChon();

		if (danhSachMa.isEmpty()) {
			showWarning("Vui lòng chọn nhân viên cần khôi phục!");
			return;
		}

		String thongBao = danhSachMa.size() == 1 ? "Bạn có chắc chắn muốn khôi phục nhân viên này?"
				: "Bạn có chắc chắn muốn khôi phục " + danhSachMa.size() + " nhân viên?";

		int xacNhan = JOptionPane.showConfirmDialog(view, thongBao, "Xác nhận khôi phục", JOptionPane.YES_NO_OPTION,
				JOptionPane.QUESTION_MESSAGE);

		if (xacNhan != JOptionPane.YES_OPTION) {
			return;
		}

		int soKhoiPhuc = 0;
		for (String ma : danhSachMa) {
			if (dao.khoiPhucNhanVien(ma)) {
				soKhoiPhuc++;
			}
		}

		if (soKhoiPhuc > 0) {
			String ketQua = "Đã khôi phục " + soKhoiPhuc + " nhân viên thành công!";
			if (soKhoiPhuc < danhSachMa.size()) {
				ketQua += "\n" + (danhSachMa.size() - soKhoiPhuc) + " nhân viên khôi phục thất bại!";
			}
			showInfo(ketQua);

			// Tải lại dữ liệu (tùy theo đang xem danh sách nào)
			taiDuLieuLenBang();
			xoaForm();
			view.getBtnLuuVaThemMoi().setEnabled(true);
			view.getBtnCapNhat().setEnabled(true);
			view.getBtnXoa().setEnabled(true);
		} else {
			showError("❌ Khôi phục thất bại!");
		}
	}

	/**
	 * Hiển thị TẤT CẢ nhân viên (bao gồm cả đã xóa)
	 * 
	 * @throws SQLException
	 */
	public void hienThiTatCaNhanVien() throws SQLException {
		DefaultTableModel model = view.getMauBang();
		model.setRowCount(0);

		// Lấy TẤT CẢ nhân viên (kể cả đã xóa)
		List<NhanVien> danhSachTatCa = dao.layTatCaNhanVien();

		for (NhanVien nv : danhSachTatCa) {
			String ngaySinhStr = nv.getNgaySinh() != null ? nv.getNgaySinh().format(DATE_FORMATTER) : "";
			String ngayVaoLamStr = nv.getNgayVaoLam() != null ? nv.getNgayVaoLam().format(DATE_FORMATTER) : "";

			// Thêm dấu hiệu cho nhân viên đã xóa
			String maNV = nv.getMa();
			String tenNV = nv.getHoTen();

			if (nv.isDaXoa()) {
				tenNV = tenNV + " (Đã xóa)";
			}

			model.addRow(new Object[] { false, maNV, tenNV, nv.getSdt(), nv.getGioiTinh(), ngaySinhStr, ngayVaoLamStr,
					nv.getEmail(), nv.getDiaChi(), nv.getSoCMND() });
		}

	}

	/**
	 * Hiển thị CHỈ nhân viên đã xóa
	 */
	public void hienThiNhanVienDaXoa() {
		DefaultTableModel model = view.getMauBang();
		model.setRowCount(0);

		List<NhanVien> danhSachDaXoa = dao.layDanhSachNhanVienDaXoa();

		if (danhSachDaXoa.isEmpty()) {
			showInfo("Không có nhân viên nào đã xóa!");
			return;
		}

		for (NhanVien nv : danhSachDaXoa) {
			String ngaySinhStr = nv.getNgaySinh() != null ? nv.getNgaySinh().format(DATE_FORMATTER) : "";
			String ngayVaoLamStr = nv.getNgayVaoLam() != null ? nv.getNgayVaoLam().format(DATE_FORMATTER) : "";

			model.addRow(new Object[] { false, nv.getMa(), nv.getHoTen() + " (Đã nghỉ việc)", nv.getSdt(),
					nv.getGioiTinh(), ngaySinhStr, ngayVaoLamStr, nv.getEmail(), nv.getDiaChi(), nv.getSoCMND() });
		}

//    showInfo("Đang hiển thị " + danhSachDaXoa.size() + " nhân viên đã xóa");
	}

	/**
	 * Xóa VĨNH VIỄN nhân viên (cẩn thận!)
	 * 
	 * @throws SQLException
	 */
	public void xuLyXoaVinhVien() throws SQLException {
		List<String> danhSachMa = layDanhSachMaDaChon();

		if (danhSachMa.isEmpty()) {
			showWarning("Vui lòng chọn nhân viên cần xóa vĩnh viễn!");
			return;
		}

		String thongBao = "CẢNH BÁO: Xóa vĩnh viễn sẽ XÓA HOÀN TOÀN dữ liệu!\n" + "Không thể khôi phục sau khi xóa!\n\n"
				+ (danhSachMa.size() == 1 ? "Bạn có CHẮC CHẮN muốn xóa vĩnh viễn nhân viên này?"
						: "Bạn có CHẮC CHẮN muốn xóa vĩnh viễn " + danhSachMa.size() + " nhân viên?");

		int xacNhan = JOptionPane.showConfirmDialog(view, thongBao, "⚠️ Xác nhận xóa vĩnh viễn",
				JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

		if (xacNhan != JOptionPane.YES_OPTION) {
			return;
		}

		// Xác nhận lần 2
		int xacNhanLai = JOptionPane.showConfirmDialog(view, "Xác nhận LẦN CUỐI!\nDữ liệu sẽ MẤT VĨNH VIỄN!",
				"Xác nhận lại", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);

		if (xacNhanLai != JOptionPane.YES_OPTION) {
			return;
		}

		int soXoa = 0;
		for (String ma : danhSachMa) {
			if (dao.xoaVinhVienNhanVien(ma)) {
				soXoa++;
			}
		}

		if (soXoa > 0) {
			showInfo(" Đã xóa vĩnh viễn " + soXoa + " nhân viên!");
			taiDuLieuLenBang();
			xoaForm();
		} else {
			showError("Xóa vĩnh viễn thất bại!");
		}
	}

	// ============== Helper Methods ==============

	public void setCheckboxValue(int dong, boolean giaTri) {
		view.getMauBang().setValueAt(giaTri, dong, 0);
	}

	public void setCheckboxValueTheoMa(String maNV, boolean giaTri) {
		for (int i = 0; i < view.getMauBang().getRowCount(); i++) {
			if (maNV.equals((String) view.getMauBang().getValueAt(i, 1))) {
				view.getMauBang().setValueAt(giaTri, i, 0);
				return;
			}
		}
	}

	public List<String> layDanhSachMaDaChon() {
		List<String> danhSach = new ArrayList<>();
		for (int i = 0; i < view.getMauBang().getRowCount(); i++) {
			Boolean isChecked = (Boolean) view.getMauBang().getValueAt(i, 0);
			if (isChecked != null && isChecked) {
				danhSach.add((String) view.getMauBang().getValueAt(i, 1));
			}
		}
		return danhSach;
	}

	public int timDongDuocChonGanNhat() {
		for (int i = view.getMauBang().getRowCount() - 1; i >= 0; i--) {
			Boolean isChecked = (Boolean) view.getMauBang().getValueAt(i, 0);
			if (isChecked != null && isChecked) {
				return i;
			}
		}
		return -1;
	}

	public void focusTruongLoi(String truongLoi) {
		if (truongLoi == null)
			return;

		switch (truongLoi) {
		case "maNV":
			view.getTxtMaNhanVien().requestFocus();
			view.getTxtMaNhanVien().selectAll();
			break;
		case "tenNV":
			view.getTxtTenNhanVien().requestFocus();
			view.getTxtTenNhanVien().selectAll();
			break;
		case "sdt":
			view.getTxtSoDienThoai().requestFocus();
			view.getTxtSoDienThoai().selectAll();
			break;
		case "soCMND":
			view.getTxtSoCMND().requestFocus();
			view.getTxtSoCMND().selectAll();
			break;
		case "email":
			view.getTxtEmail().requestFocus();
			view.getTxtEmail().selectAll();
			break;
		case "diaChi":
			view.getTxtDiaChi().requestFocus();
			view.getTxtDiaChi().selectAll();
			break;
		case "ngaySinh":
			view.getTxtNgaySinh().requestFocus();
			break;
		case "gioiTinh":
			view.getRdoNam().requestFocus();
			break;
		}
	}

	// =================================================================
	// XUẤT EXCEL
	// =================================================================
	public void xuatExcelTuBang() {
		try {
			// Kiểm tra xem có dòng được chọn không
			boolean coDongChon = view.coDongDuocChon();
			java.util.List<Integer> cacDongDuocChon = view.layDanhSachDongDuocChon();

			String thongBao = "";
			if (coDongChon) {
				thongBao = "Bạn đã chọn " + cacDongDuocChon.size() + " dòng.\n"
						+ "Bạn có muốn xuất chỉ các dòng đã chọn ra file Excel?";
			} else {
				thongBao = "Bạn có muốn xuất toàn bộ dữ liệu ra file Excel?";
			}

			int confirm = JOptionPane.showConfirmDialog(view, thongBao, "Xác nhận xuất Excel",
					JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

			if (confirm == JOptionPane.YES_OPTION) {
				if (coDongChon) {
					// Xuất chỉ các dòng được chọn
					xuatCacDongDaChon(cacDongDuocChon);
				} else {
					// Xuất toàn bộ bảng
					utils.NhapXuatFileExcel.xuatBangRaExcel(view, view.getTblNhanVien(), "NhanVien");
				}
			}

		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(view, "Xuất Excel thất bại: " + ex.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * Xuất các dòng đã chọn ra Excel
	 */
	private void xuatCacDongDaChon(java.util.List<Integer> cacDongChon) throws Exception {
		// Tạo bảng tạm chỉ chứa các dòng được chọn
		DefaultTableModel modelGoc = view.getMauBang();

		// Tạo model mới với cùng cấu trúc (bỏ cột checkbox)
		int soCotMoi = modelGoc.getColumnCount() - 1;
		String[] tieuDe = new String[soCotMoi];

		for (int i = 1; i < modelGoc.getColumnCount(); i++) {
			tieuDe[i - 1] = modelGoc.getColumnName(i);
		}

		DefaultTableModel modelTam = new DefaultTableModel(tieuDe, 0);

		// Copy chỉ các dòng được chọn (bỏ cột checkbox)
		for (Integer dongChon : cacDongChon) {
			Object[] dong = new Object[soCotMoi];
			for (int col = 1; col < modelGoc.getColumnCount(); col++) {
				dong[col - 1] = modelGoc.getValueAt(dongChon, col);
			}
			modelTam.addRow(dong);
		}

		// Tạo JTable tạm
		JTable bangTam = new JTable(modelTam);

		// Copy style từ bảng gốc
		bangTam.setFont(view.getTblNhanVien().getFont());
		bangTam.setRowHeight(view.getTblNhanVien().getRowHeight());
		bangTam.getTableHeader().setFont(view.getTblNhanVien().getTableHeader().getFont());
		bangTam.getTableHeader().setBackground(view.getTblNhanVien().getTableHeader().getBackground());
		bangTam.getTableHeader().setForeground(view.getTblNhanVien().getTableHeader().getForeground());

		// Xuất bảng tạm ra Excel
		utils.NhapXuatFileExcel.xuatBangRaExcel(view, bangTam, "NhanVien");
	}

	// =================================================================
	// NHẬP EXCEL NHÂN VIÊN
	// =================================================================
	@SuppressWarnings("resource")
	public void nhapExcelNhanVien() {
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Chọn file Excel danh sách nhân viên");
		chooser.setFileFilter(new FileNameExtensionFilter("Excel (.xlsx)", "xlsx"));

		int kq = chooser.showOpenDialog(view);
		if (kq != JFileChooser.APPROVE_OPTION) {
			return; // user bấm cancel
		}

		File file = chooser.getSelectedFile();
		if (file == null || !file.exists()) {
			showError("File không hợp lệ hoặc không tồn tại!");
			return;
		}

		List<String> danhSachLoi = new ArrayList<>();
		int soDongThanhCong = 0;
		int soDongLoi = 0;

		try (FileInputStream fis = new FileInputStream(file); Workbook workbook = new XSSFWorkbook(fis)) {

			Sheet sheet = workbook.getSheetAt(0); // lấy sheet đầu tiên
			if (sheet == null) {
				showError("File trống hoặc không có sheet!");
				return;
			}

			// Giả định format cột trong file Excel đúng thứ tự như:
			// ma | hoTen | sdt | gioiTinh | ngaySinh | ngayVaoLam | email | diaChi | soCMND
			// Nếu file của bạn có thêm cột STT đầu tiên thì chỉ cần đổi offsetStartCol = 1
			final int offsetStartCol = 0;

			// Bỏ dòng header (row 0), đọc từ rowIndex = 1
			for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
				Row row = sheet.getRow(rowIndex);
				if (row == null) {
					continue;
				}

				// Đọc từng cell an toàn
				String maNV = getStringCell(row, offsetStartCol + 0).trim();
				String hoTen = chuanHoaChuoi(getStringCell(row, offsetStartCol + 1));
				String sdt = getStringCell(row, offsetStartCol + 2).trim();
				String gioiTinh = getStringCell(row, offsetStartCol + 3).trim();
				String ngaySinhStr = getStringCell(row, offsetStartCol + 4).trim();
				String ngayVaoLamStr = getStringCell(row, offsetStartCol + 5).trim();
				String email = getStringCell(row, offsetStartCol + 6).trim();
				String diaChi = chuanHoaChuoi(getStringCell(row, offsetStartCol + 7));
				String soCMND = getStringCell(row, offsetStartCol + 8).trim();

				// Nếu cả dòng cơ bản đều rỗng -> bỏ qua luôn
				if (hoTen.isEmpty() && sdt.isEmpty() && email.isEmpty() && soCMND.isEmpty()) {
					continue;
				}

				// Chuẩn hóa giới tính
				if (gioiTinh.equalsIgnoreCase("nam") || gioiTinh.equalsIgnoreCase("male")
						|| gioiTinh.equalsIgnoreCase("m")) {
					gioiTinh = "Nam";
				} else if (gioiTinh.equalsIgnoreCase("nữ") || gioiTinh.equalsIgnoreCase("nu")
						|| gioiTinh.equalsIgnoreCase("female") || gioiTinh.equalsIgnoreCase("f")) {
					gioiTinh = "Nữ";
				} else if (gioiTinh.isEmpty()) {
					gioiTinh = null;
				}

				// Parse ngày từ Excel (có thể là ô date numeric hoặc text)
				Date ngaySinhDate = parseNgayExcel(row.getCell(offsetStartCol + 4), ngaySinhStr);
				Date ngayVaoLamDate = parseNgayExcel(row.getCell(offsetStartCol + 5), ngayVaoLamStr);

				// Convert java.util.Date -> LocalDate an toàn
				LocalDate ngaySinhLocal = null;
				if (ngaySinhDate != null) {
					ngaySinhLocal = ngaySinhDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
				}

				LocalDate ngayVaoLamLocal = null;
				if (ngayVaoLamDate != null) {
					ngayVaoLamLocal = ngayVaoLamDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
				} else {
					ngayVaoLamLocal = LocalDate.now();
				}

				// Build object tạm
				NhanVien nv = new NhanVien();
				nv.setMa(maNV);
				nv.setHoTen(hoTen);
				nv.setSdt(sdt);
				nv.setGioiTinh(gioiTinh);
				nv.setNgaySinh(ngaySinhLocal);
				nv.setNgayVaoLam(ngayVaoLamLocal);
				nv.setEmail(email);
				nv.setDiaChi(diaChi);
				nv.setSoCMND(soCMND);

				// Validate từng trường bằng rule đã có
				KetQuaKiemTra loikq;

				// 1. Mã NV: nếu trống hoặc trùng -> cấp mã mới tự động
				if (maNV == null || maNV.isEmpty() || dao.kiemTraMaNhanVienTonTai(maNV)) {
					String maMoi = dao.taoMaNhanVienTuDong();
					nv.setMa(maMoi);
				}

				// 2. Họ tên
				loikq = kiemTraTenNhanVien(nv.getHoTen());
				if (!loikq.hopLe) {
					danhSachLoi.add("Hàng " + (rowIndex + 1) + ", Cột 'Họ tên': " + loikq.thongBaoLoi);
					soDongLoi++;
					continue; // bỏ dòng này, không insert
				}

				// 3. SĐT
				loikq = kiemTraSoDienThoai(nv.getSdt());
				if (!loikq.hopLe) {
					danhSachLoi.add("Hàng " + (rowIndex + 1) + ", Cột 'SĐT': " + loikq.thongBaoLoi);
					soDongLoi++;
					continue;
				}
				// check trùng DB
				if (dao.kiemTraSoDienThoaiTonTai(nv.getSdt(), "")) {
					danhSachLoi.add("Hàng " + (rowIndex + 1) + ", Cột 'SĐT': SĐT '" + nv.getSdt()
							+ "' đã tồn tại trong hệ thống!");
					soDongLoi++;
					continue;
				}

				// 4. CMND / CCCD
				loikq = kiemTraSoCMND(nv.getSoCMND());
				if (!loikq.hopLe) {
					danhSachLoi.add("Hàng " + (rowIndex + 1) + ", Cột 'CMND/CCCD': " + loikq.thongBaoLoi);
					soDongLoi++;
					continue;
				}
				if (dao.kiemTraSoCMNDTonTai(nv.getSoCMND(), "")) {
					danhSachLoi.add("Hàng " + (rowIndex + 1) + ", Cột 'CMND/CCCD': '" + nv.getSoCMND()
							+ "' đã tồn tại trong hệ thống!");
					soDongLoi++;
					continue;
				}

				// 5. Email
				loikq = kiemTraEmail(nv.getEmail());
				if (!loikq.hopLe) {
					danhSachLoi.add("Hàng " + (rowIndex + 1) + ", Cột 'Email': " + loikq.thongBaoLoi);
					soDongLoi++;
					continue;
				}
				if (dao.kiemTraEmailTonTai(nv.getEmail(), "")) {
					danhSachLoi.add("Hàng " + (rowIndex + 1) + ", Cột 'Email': '" + nv.getEmail()
							+ "' đã tồn tại trong hệ thống!");
					soDongLoi++;
					continue;
				}

				// 6. Địa chỉ
				loikq = kiemTraDiaChi(nv.getDiaChi());
				if (!loikq.hopLe) {
					danhSachLoi.add("Hàng " + (rowIndex + 1) + ", Cột 'Địa chỉ': " + loikq.thongBaoLoi);
					soDongLoi++;
					continue;
				}

				// 7. Ngày sinh (>= 18 tuổi, không vượt hiện tại)
				if (ngaySinhLocal == null) {
					danhSachLoi.add("Hàng " + (rowIndex + 1)
							+ ", Cột 'Ngày sinh': Vui lòng cung cấp ngày sinh hợp lệ (dd/MM/yyyy hoặc ô Date Excel)!");
					soDongLoi++;
					continue;
				}
				loikq = kiemTraNgaySinh(Date.from(ngaySinhLocal.atStartOfDay(ZoneId.systemDefault()).toInstant()));
				if (!loikq.hopLe) {
					danhSachLoi.add("Hàng " + (rowIndex + 1) + ", Cột 'Ngày sinh': " + loikq.thongBaoLoi);
					soDongLoi++;
					continue;
				}

				// 8. Giới tính
				loikq = kiemTraGioiTinh(nv.getGioiTinh());
				if (!loikq.hopLe) {
					danhSachLoi.add("Hàng " + (rowIndex + 1) + ", Cột 'Giới tính': " + loikq.thongBaoLoi);
					soDongLoi++;
					continue;
				}

				// Nếu qua hết -> INSERT DB
				boolean ok = dao.themNhanVien(nv);
				if (ok) {
					soDongThanhCong++;
				} else {
					danhSachLoi.add("Hàng " + (rowIndex + 1) + ": LỖI DB - không thể insert (có thể do ràng buộc).");
					soDongLoi++;
				}
			}

		} catch (Exception ex) {
			ex.printStackTrace();
			showError("Lỗi đọc file Excel: " + ex.getMessage());
			return;
		}

		// Sau khi import -> reload bảng
		try {
			taiDuLieuLenBang();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		// Tổng kết kết quả
		if (soDongLoi == 0) {
			showInfo("Nhập thành công " + soDongThanhCong + " dòng từ Excel!");
		} else {
			StringBuilder sb = new StringBuilder();
			sb.append("Import xong.\n").append("✔ Thành công: ").append(soDongThanhCong).append(" dòng\n")
					.append("✘ Lỗi: ").append(soDongLoi).append(" dòng\n\n");

			// Hiển thị tối đa 15 lỗi đầu cho gọn
			int gioiHan = Math.min(danhSachLoi.size(), 15);
			for (int i = 0; i < gioiHan; i++) {
				sb.append("- ").append(danhSachLoi.get(i)).append("\n");
			}
			if (danhSachLoi.size() > gioiHan) {
				sb.append("... còn ").append(danhSachLoi.size() - gioiHan).append(" lỗi nữa");
			}

			showWarning(sb.toString());
		}
	}

	// =================================================================
	// HÀM HỖ TRỢ ĐỌC VALUE TỪ EXCEL
	// =================================================================

	// Lấy text từ cell an toàn (dù cell là số hay text)
	private String getStringCell(Row row, int colIndex) {
		Cell cell = row.getCell(colIndex);
		if (cell == null)
			return "";
		cell.setCellType(CellType.STRING);
		return cell.getStringCellValue() != null ? cell.getStringCellValue() : "";
	}

	// Chuẩn hóa chuỗi: trim và gộp nhiều khoảng trắng còn 1
	private String chuanHoaChuoi(String s) {
		if (s == null)
			return "";
		s = s.trim().replaceAll("\\s+", " ");
		return s;
	}

	// Parse ngày từ cell excel:
	// - Nếu cell là kiểu numeric date (ô Excel dạng Date) => lấy trực tiếp
	// - Nếu là text dd/MM/yyyy hoặc yyyy-MM-dd => chuyển sang java.util.Date
	private Date parseNgayExcel(Cell cell, String textBackup) {
		try {
			if (cell != null && cell.getCellType() == CellType.NUMERIC
					&& org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {

				// cell.getDateCellValue() trả về java.util.Date
				return cell.getDateCellValue();
			}
		} catch (Exception ignored) {
		}

		if (textBackup != null && !textBackup.trim().isEmpty()) {
			// thử dd/MM/yyyy
			try {
				DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
				LocalDate ld = LocalDate.parse(textBackup.trim(), f);
				return Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant());
			} catch (Exception ignored) {
			}

			// thử yyyy-MM-dd
			try {
				LocalDate ld2 = LocalDate.parse(textBackup.trim());
				return Date.from(ld2.atStartOfDay(ZoneId.systemDefault()).toInstant());
			} catch (Exception ignored) {
			}
		}

		return null;
	}

	// ============== Utility Methods ==============

	private void showInfo(String message) {
		JOptionPane.showMessageDialog(view, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
	}

	private void showWarning(String message) {
		JOptionPane.showMessageDialog(view, message, "Thông báo", JOptionPane.WARNING_MESSAGE);
	}

	private void showError(String message) {
		JOptionPane.showMessageDialog(view, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
	}

	@Override
	protected void finalize() throws Throwable {
		KetNoiDataBase.ngatKetNoi();
		super.finalize();
	}
}