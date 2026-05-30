package controller;

import dao.NhaCungCapDAO;
import db.KetNoiDataBase;
import entity.NhaCungCap;
import gui.forms.ThemNhaCungCapForm;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.io.File;
import java.io.FileInputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ThemNhaCungCapController {

	// ==================== REGEX ====================
	private static final String REGEX_MA_NCC = "^NCC\\d{7}$"; // Định dạng NCC + 7 chữ số (VD: NCC0000001)

	// Tên NCC: Viết hoa chữ cái đầu từ đầu tiên, các từ sau có thể viết hoa hoặc thường
	private static final String REGEX_TEN_NCC = "^[A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]"
			+ "[a-zàáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ0-9&.,()/\\-]*" + "(\\s+"
			+ "([A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]+"
			+ "[A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ0-9&.,()/\\-]*|"
			+ "[A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]"
			+ "[a-zàáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ0-9&.,()/\\-]*|"
			+ "[a-zàáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ0-9&.,()/\\-]+)" + ")*$";

	// Số điện thoại: Hỗ trợ cả SĐT 10 số (03,05,07,08,09) và SĐT 11 số (02x)
	private static final String REGEX_SDT = "^((03|05|07|08|09)[0-9]{8}|02[0-9]{9})$";

	// Mã số thuế: 10 chữ số, 2 chữ số đầu từ 01-96
	private static final String REGEX_MA_SO_THUE = "^(0[1-9]|[1-8][0-9]|9[0-6])\\d{8}$";

	// Email: Định dạng chuẩn example@domain.com
	private static final String REGEX_EMAIL = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

	// Địa chỉ: Cho phép bắt đầu bằng số hoặc chữ, hỗ trợ nhiều ký tự đặc biệt
	// Cho phép: số nhà, tên đường, phường/xã, quận/huyện, tỉnh/thành phố
	private static final String REGEX_DIA_CHI = "^[0-9A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]"
			+ "[A-Za-z0-9ÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ"
			+ "àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ\\s,./\\-():\\[\\]]*$";

	// ==================== GIỚI HẠN ĐỘ DÀI ====================
	private static final int TEN_MIN_LENGTH = 2;
	private static final int TEN_MAX_LENGTH = 200;
	private static final int EMAIL_MAX_LENGTH = 100;
	private static final int DIA_CHI_MAX_LENGTH = 100;

	// ==================== MAPPING CỘT EXCEL ====================
	private static final int COT_MA = 0;
	private static final int COT_TEN = 1;
	private static final int COT_SDT = 2;
	private static final int COT_MST = 3;
	private static final int COT_EMAIL = 4;
	private static final int COT_DIACHI = 5;

	// ==================== THUỘC TÍNH ====================
	private NhaCungCapDAO dao;
	private ThemNhaCungCapForm view;
	private String maNhaCungCapDangChon;

	// ==================== CONSTRUCTOR ====================
	public ThemNhaCungCapController(ThemNhaCungCapForm view) {
		this.view = view;
		this.dao = new NhaCungCapDAO();
		this.maNhaCungCapDangChon = null;
	}

	// ==================== GETTERS / SETTERS ====================
	public NhaCungCapDAO getDao() {
		return dao;
	}

	public String getMaNhaCungCapDangChon() {
		return maNhaCungCapDangChon;
	}

	public void setMaNhaCungCapDangChon(String ma) {
		this.maNhaCungCapDangChon = ma;
	}

	// ==================== INNER CLASS KẾT QUẢ KIỂM TRA ====================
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

	// ==================== VALIDATION - THÊM MỚI ====================
	public KetQuaKiemTra kiemTraDuLieuThemMoi() {
		String maNCC = view.getTxtMaNhaCungCap().getText().trim();
		String tenNCC = view.getTxtTenNhaCungCap().getText().trim();
		String sdt = view.getTxtSoDienThoai().getText().trim();
		String maSoThue = view.getTxtMaSoThue().getText().trim();
		String email = view.getTxtEmail().getText().trim();
		String diaChi = view.getTxtDiaChiChiTiet().getText().trim();

		if (maNCC.isEmpty()) {
			return KetQuaKiemTra.thatBai("Vui lòng nhập mã nhà cung cấp!", "maNCC");
		}
		if (!maNCC.matches(REGEX_MA_NCC)) {
			return KetQuaKiemTra.thatBai("Mã nhà cung cấp phải có dạng NCC0000001!", "maNCC");
		}
		if (dao.kiemTraMaTonTai(maNCC)) {
			return KetQuaKiemTra.thatBai("Mã '" + maNCC + "' đã tồn tại trong hệ thống!", "maNCC");
		}

		return kiemTraDuLieuChung(tenNCC, sdt, maSoThue, email, diaChi, null);
	}

	// ==================== VALIDATION - CHUNG ====================
	private KetQuaKiemTra kiemTraDuLieuChung(String tenNCC, String sdt, String maSoThue, String email, String diaChi,
			String maLoaiTru) {
		KetQuaKiemTra ketQua;

		ketQua = kiemTraTenNhaCungCap(tenNCC);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraSoDienThoai(sdt);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraMaSoThue(maSoThue);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraEmail(email);
		if (!ketQua.hopLe)
			return ketQua;

		ketQua = kiemTraDiaChi(diaChi);
		if (!ketQua.hopLe)
			return ketQua;

		if (maLoaiTru == null) {
			return kiemTraTrungLapDB(tenNCC, sdt, maSoThue, email, maLoaiTru != null ? maLoaiTru : "");
		}

		return KetQuaKiemTra.thanhCong();
	}

	private KetQuaKiemTra kiemTraTenNhaCungCap(String tenNCC) {
		if (tenNCC.isEmpty()) {
			return KetQuaKiemTra.thatBai("Vui lòng nhập tên nhà cung cấp!", "tenNCC");
		}
		if (tenNCC.length() < TEN_MIN_LENGTH || tenNCC.length() > TEN_MAX_LENGTH) {
			return KetQuaKiemTra.thatBai(
					"Tên nhà cung cấp phải từ " + TEN_MIN_LENGTH + " đến " + TEN_MAX_LENGTH + " ký tự!", "tenNCC");
		}
		if (!tenNCC.matches(REGEX_TEN_NCC)) {
			return KetQuaKiemTra.thatBai("Tên nhà cung cấp phải viết hoa chữ cái đầu của từ đầu tiên!\n"
					+ "Các từ tiếp theo có thể viết hoa chữ cái đầu hoặc viết thường toàn bộ.", "tenNCC");
		}
		return KetQuaKiemTra.thanhCong();
	}

	private KetQuaKiemTra kiemTraSoDienThoai(String sdt) {
		if (sdt.isEmpty()) {
			return KetQuaKiemTra.thatBai("Vui lòng nhập số điện thoại!", "sdt");
		}
		if (!sdt.matches(REGEX_SDT)) {
			return KetQuaKiemTra.thatBai("Số điện thoại không hợp lệ!\n"
					+ "- Di động (10 số): bắt đầu bằng 03, 05, 07, 08, 09\n" + "- Cố định (11 số): bắt đầu bằng 02",
					"sdt");
		}
		return KetQuaKiemTra.thanhCong();
	}

	private KetQuaKiemTra kiemTraMaSoThue(String maSoThue) {
		if (maSoThue.isEmpty()) {
			return KetQuaKiemTra.thatBai("Vui lòng nhập mã số thuế!", "maSoThue");
		}
		if (!maSoThue.matches(REGEX_MA_SO_THUE)) {
			return KetQuaKiemTra.thatBai("Mã số thuế phải có 10 chữ số, 2 chữ số đầu từ 01-96!", "maSoThue");
		}
		return KetQuaKiemTra.thanhCong();
	}

	private KetQuaKiemTra kiemTraEmail(String email) {
		if (email.isEmpty()) {
			return KetQuaKiemTra.thatBai("Vui lòng nhập email!", "email");
		}
		if (!email.matches(REGEX_EMAIL)) {
			return KetQuaKiemTra.thatBai("Email không đúng định dạng (ví dụ: example@domain.com)!", "email");
		}
		if (email.length() > EMAIL_MAX_LENGTH) {
			return KetQuaKiemTra.thatBai("Email không được vượt quá " + EMAIL_MAX_LENGTH + " ký tự!", "email");
		}
		return KetQuaKiemTra.thanhCong();
	}

	private KetQuaKiemTra kiemTraDiaChi(String diaChi) {
		if (diaChi.isEmpty()) {
			return KetQuaKiemTra.thatBai("Vui lòng nhập địa chỉ!", "diaChi");
		}
		if (!diaChi.matches(REGEX_DIA_CHI)) {
			return KetQuaKiemTra.thatBai("Địa chỉ không hợp lệ!\n"
					+ "Địa chỉ có thể bắt đầu bằng số hoặc chữ cái viết hoa,\n"
					+ "và chứa các ký tự: chữ cái, số, dấu phẩy, chấm, gạch ngang, gạch chéo, ngoặc đơn, hai chấm.",
					"diaChi");
		}
		if (diaChi.length() > DIA_CHI_MAX_LENGTH) {
			return KetQuaKiemTra.thatBai("Địa chỉ không được vượt quá " + DIA_CHI_MAX_LENGTH + " ký tự!", "diaChi");
		}
		return KetQuaKiemTra.thanhCong();
	}

	private KetQuaKiemTra kiemTraTrungLapDB(String tenNCC, String sdt, String maSoThue, String email,
			String maLoaiTru) {
		if (dao.kiemTraTenTonTai(tenNCC, maLoaiTru)) {
			return KetQuaKiemTra.thatBai("Tên nhà cung cấp '" + tenNCC + "' đã tồn tại!", "tenNCC");
		}
		if (dao.kiemTraSoDienThoaiTonTai(sdt, maLoaiTru)) {
			return KetQuaKiemTra.thatBai("Số điện thoại '" + sdt + "' đã được sử dụng!", "sdt");
		}
		if (dao.kiemTraMaSoThueTonTai(maSoThue, maLoaiTru)) {
			return KetQuaKiemTra.thatBai("Mã số thuế '" + maSoThue + "' đã được sử dụng!", "maSoThue");
		}
		if (!email.isEmpty() && dao.kiemTraEmailTonTai(email, maLoaiTru)) {
			return KetQuaKiemTra.thatBai("Email '" + email + "' đã được sử dụng!", "email");
		}
		return KetQuaKiemTra.thanhCong();
	}

	// ==================== XỬ LÝ ====================
	public void xuLyCapNhat() throws SQLException {
		if (maNhaCungCapDangChon == null || maNhaCungCapDangChon.isEmpty()) {
			JOptionPane.showMessageDialog(view,
					"Chức năng 'Cập nhật' chỉ dùng để cập nhật!\n"
							+ "Vui lòng chọn nhà cung cấp cần cập nhật hoặc dùng 'Thêm mới'.",
					"Thông báo", JOptionPane.WARNING_MESSAGE);
			return;
		}

		String maNCC = view.getTxtMaNhaCungCap().getText().trim();
		String tenNCC = view.getTxtTenNhaCungCap().getText().trim();
		String sdt = view.getTxtSoDienThoai().getText().trim();
		String maSoThue = view.getTxtMaSoThue().getText().trim();
		String email = view.getTxtEmail().getText().trim();
		String diaChi = view.getTxtDiaChiChiTiet().getText().trim();

		if (maNCC.isEmpty()) {
			JOptionPane.showMessageDialog(view, "Mã nhà cung cấp không được rỗng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			focusTruongLoi("maNCC");
			return;
		}
		if (!maNCC.matches(REGEX_MA_NCC)) {
			JOptionPane.showMessageDialog(view, "Mã nhà cung cấp phải có dạng NCC0000001!", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			focusTruongLoi("maNCC");
			return;
		}

		KetQuaKiemTra ketQua = kiemTraDuLieuChung(tenNCC, sdt, maSoThue, email, diaChi, maNhaCungCapDangChon);
		if (!ketQua.hopLe) {
			JOptionPane.showMessageDialog(view, ketQua.thongBaoLoi, "Lỗi", JOptionPane.ERROR_MESSAGE);
			focusTruongLoi(ketQua.truongLoi);
			return;
		}

		int xacNhan = JOptionPane.showConfirmDialog(view,
				"Bạn có chắc chắn muốn cập nhật thông tin nhà cung cấp:\n" + "Mã: " + maNhaCungCapDangChon + "\n"
						+ "Tên: " + tenNCC + "?",
				"Xác nhận cập nhật", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

		if (xacNhan != JOptionPane.YES_OPTION)
			return;

		NhaCungCap ncc = taoDoiTuongTuForm();
		ncc.setMa(maNhaCungCapDangChon);

		boolean thanhCong = dao.capNhatNhaCungCap(ncc);

		if (thanhCong) {
			JOptionPane.showMessageDialog(view, "Cập nhật nhà cung cấp thành công!\nMã: " + maNhaCungCapDangChon,
					"Thành công", JOptionPane.INFORMATION_MESSAGE);
			taiDuLieuLenBang();
			xoaForm();
			maNhaCungCapDangChon = null;
		} else {
			JOptionPane.showMessageDialog(view, "Cập nhật nhà cung cấp thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
		}
	}

	public void xuLyThemMoi() throws SQLException {
		KetQuaKiemTra ketQua = kiemTraDuLieuThemMoi();
		if (!ketQua.hopLe) {
			JOptionPane.showMessageDialog(view, ketQua.thongBaoLoi, "Lỗi", JOptionPane.ERROR_MESSAGE);
			focusTruongLoi(ketQua.truongLoi);
			return;
		}

		NhaCungCap ncc = taoDoiTuongTuForm();
		boolean thanhCong = dao.themNhaCungCap(ncc);

		if (thanhCong) {
			JOptionPane.showMessageDialog(view, "Thêm nhà cung cấp thành công!\nMã: " + ncc.getMa(), "Thành công",
					JOptionPane.INFORMATION_MESSAGE);
			taiDuLieuLenBang();

			// Xóa form nhưng giữ mã mới
			view.getTxtTenNhaCungCap().setText("");
			view.getTxtSoDienThoai().setText("");
			view.getTxtMaSoThue().setText("");
			view.getTxtEmail().setText("");
			view.getTxtDiaChiChiTiet().setText("");

			taoMaTuDong();
			view.getTxtTenNhaCungCap().requestFocus();
		} else {
			JOptionPane.showMessageDialog(view, "Thêm nhà cung cấp thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
		}
	}

	public void xuLyXoa() {
		List<String> danhSachMa = layDanhSachMaDaChon();
		if (danhSachMa.isEmpty()) {
			JOptionPane.showMessageDialog(view, "Vui lòng chọn nhà cung cấp cần xóa!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		String thongBao = danhSachMa.size() == 1 ? "Bạn có chắc chắn muốn xóa nhà cung cấp này?"
				: "Bạn có chắc chắn muốn xóa " + danhSachMa.size() + " nhà cung cấp?";

		int ketQua = JOptionPane.showConfirmDialog(view, thongBao, "Xác nhận xóa", JOptionPane.YES_NO_OPTION,
				JOptionPane.WARNING_MESSAGE);

		if (ketQua != JOptionPane.YES_OPTION)
			return;

		int soXoaThanhCong = dao.xoaNhieuNhaCungCap(danhSachMa);
		if (soXoaThanhCong > 0) {
			String thongBaoKetQua = "Đã xóa " + soXoaThanhCong + " nhà cung cấp thành công!";
			if (soXoaThanhCong < danhSachMa.size()) {
				thongBaoKetQua += "\n" + (danhSachMa.size() - soXoaThanhCong) + " nhà cung cấp xóa thất bại!";
			}
			JOptionPane.showMessageDialog(view, thongBaoKetQua, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
			taiDuLieuLenBang();
			xoaForm();
		} else {
			JOptionPane.showMessageDialog(view, "Xóa thất bại! Nhà cung cấp có thể đang được sử dụng.", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	public void xuLyKhoiPhuc() {
		List<String> danhSachMa = layDanhSachMaDaChon();

	    if (danhSachMa.isEmpty()) {
	        JOptionPane.showMessageDialog(view,
	            "Vui lòng chọn nhà cung cấp cần khôi phục!",
	            "Thông báo",
	            JOptionPane.WARNING_MESSAGE);
	        return;
	    }

	    int xacNhan = JOptionPane.showConfirmDialog(view,
	        "Bạn có chắc chắn muốn khôi phục " + danhSachMa.size() + " nhà cung cấp?",
	        "Xác nhận khôi phục",
	        JOptionPane.YES_NO_OPTION,
	        JOptionPane.QUESTION_MESSAGE);

	    if (xacNhan != JOptionPane.YES_OPTION) return;

	    int soKhoiPhuc = dao.khoiPhucNhieuNhaCungCap(danhSachMa);

	    if (soKhoiPhuc > 0) {
	        JOptionPane.showMessageDialog(view,
	            "Đã khôi phục " + soKhoiPhuc + " nhà cung cấp thành công!",
	            "Thành công",
	            JOptionPane.INFORMATION_MESSAGE);
	        
	        xoaForm();
	        
	        // Tải lại danh sách ẩn
	        hienThiNhaCungCapDaXoa();
	    } else {
	        JOptionPane.showMessageDialog(view,
	            "Khôi phục thất bại!",
	            "Lỗi",
	            JOptionPane.ERROR_MESSAGE);
	    }
	}

	public void hienThiNhaCungCapDaXoa() {
		DefaultTableModel model = view.getMauBang();
		model.setRowCount(0);

		List<NhaCungCap> danhSach = dao.layNhaCungCapDaXoa();
		for (NhaCungCap ncc : danhSach) {
			model.addRow(new Object[] { false, ncc.getMa(), ncc.getTenNCC() + " (Đã ngừng dịch vụ)", ncc.getSdt(),
					ncc.getMaSoThue(), ncc.getEmail(), ncc.getDiaChi() });
		}
	}

	// ==================== XUẤT EXCEL ====================
	public void xuatExcelTuBang() {
		try {
			List<String> danhSachMaDaChon = layDanhSachMaDaChon();

			if (danhSachMaDaChon.isEmpty()) {
				JOptionPane.showMessageDialog(view, "Vui lòng chọn ít nhất một nhà cung cấp để xuất!", "Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			// Có checkbox được chọn -> xuất những dòng đã chọn
			JTable tblTemp = new JTable(view.getMauBang());
			DefaultTableModel mauBangTemp = new DefaultTableModel();

			// Copy header (bỏ cột checkbox)
			String[] headers = { "Mã nhà cung cấp", "Tên nhà cung cấp", "Số điện thoại", "Mã số thuế", "Email",
					"Địa chỉ" };
			for (String header : headers) {
				mauBangTemp.addColumn(header);
			}

			// Copy chỉ các dòng được chọn (bỏ cột checkbox)
			for (int i = 0; i < view.getMauBang().getRowCount(); i++) {
				if ((Boolean) view.getMauBang().getValueAt(i, 0)) {
					Object[] duLieuDong = new Object[6];
					for (int j = 0; j < 6; j++) {
						duLieuDong[j] = view.getMauBang().getValueAt(i, j + 1); // +1 để bỏ qua cột checkbox
					}
					mauBangTemp.addRow(duLieuDong);
				}
			}

			tblTemp.setModel(mauBangTemp);
			utils.NhapXuatFileExcel.xuatBangRaExcel(view, tblTemp, "NhaCungCap");

		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(view, "Xuất Excel thất bại: " + ex.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	// ==================== NHẬP EXCEL ====================
	private String docGiaTriCell(Cell cell) {
		if (cell == null)
			return "";
		return switch (cell.getCellType()) {
		case STRING -> cell.getStringCellValue().trim();
		case NUMERIC -> {
			double giaTriSo = cell.getNumericCellValue();
			long giaTriNguyen = (long) giaTriSo;
			if (Math.abs(giaTriSo - giaTriNguyen) < 0.000001d) {
				yield String.valueOf(giaTriNguyen);
			} else {
				yield String.valueOf(giaTriSo);
			}
		}
		case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
		case FORMULA -> {
			try {
				yield cell.getStringCellValue().trim();
			} catch (IllegalStateException e) {
				try {
					double giaTriSo = cell.getNumericCellValue();
					long giaTriNguyen = (long) giaTriSo;
					if (Math.abs(giaTriSo - giaTriNguyen) < 0.000001d) {
						yield String.valueOf(giaTriNguyen);
					} else {
						yield String.valueOf(giaTriSo);
					}
				} catch (Exception ex) {
					yield "";
				}
			}
		}
		default -> "";
		};
	}

	private String taoMaNccMoiTuDong() {
		int soThuTu = 1;
		String maMoi = String.format("NCC%07d", soThuTu);
		while (dao.kiemTraMaTonTai(maMoi)) {
			soThuTu++;
			maMoi = String.format("NCC%07d", soThuTu);
		}
		return maMoi;
	}

	public void nhapExcelNhaCungCap() {
		JFileChooser chonFile = new JFileChooser();
		chonFile.setDialogTitle("Chọn file Excel (.xlsx)");
		int ketQua = chonFile.showOpenDialog(view);
		if (ketQua != JFileChooser.APPROVE_OPTION) {
			return;
		}

		File file = chonFile.getSelectedFile();
		if (file == null || !file.exists()) {
			JOptionPane.showMessageDialog(view, "File không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			return;
		}

		int tongDongDoc = 0;
		int soDongThemThanhCong = 0;
		List<String> danhSachLoiDong = new ArrayList<>();

		try (FileInputStream fis = new FileInputStream(file); Workbook workbook = new XSSFWorkbook(fis)) {

			Sheet sheet = workbook.getSheetAt(0);
			if (sheet == null) {
				JOptionPane.showMessageDialog(view, "File không có sheet nào!", "Lỗi", JOptionPane.ERROR_MESSAGE);
				return;
			}

			for (int chiSoDong = 1; chiSoDong <= sheet.getLastRowNum(); chiSoDong++) {
				Row dong = sheet.getRow(chiSoDong);
				if (dong == null)
					continue;

				tongDongDoc++;

				String maNCCExcel = docGiaTriCell(dong.getCell(COT_MA));
				String tenNCC = docGiaTriCell(dong.getCell(COT_TEN));
				String sdtRaw = docGiaTriCell(dong.getCell(COT_SDT));
				String maSoThue = docGiaTriCell(dong.getCell(COT_MST));
				String email = docGiaTriCell(dong.getCell(COT_EMAIL));
				String diaChi = docGiaTriCell(dong.getCell(COT_DIACHI));

				String sdt = sdtRaw.replaceAll("[\\s.-]", "");

				String maFinal;
				if (maNCCExcel.isEmpty()) {
					maFinal = taoMaNccMoiTuDong();
				} else {
					if (!maNCCExcel.matches(REGEX_MA_NCC)) {
						danhSachLoiDong.add("Dòng " + (chiSoDong + 1) + ": Mã NCC không hợp lệ (" + maNCCExcel
								+ "). Phải dạng NCC0000001");
						continue;
					}
					if (dao.kiemTraMaTonTai(maNCCExcel)) {
						danhSachLoiDong.add("Dòng " + (chiSoDong + 1) + ": Mã NCC đã tồn tại (" + maNCCExcel + ")");
						continue;
					}
					maFinal = maNCCExcel;
				}

				KetQuaKiemTra ketQuaForm = kiemTraDuLieuChung(tenNCC, sdt, maSoThue, email, diaChi, null);

				if (!ketQuaForm.hopLe) {
					danhSachLoiDong.add("Dòng " + (chiSoDong + 1) + ": " + ketQuaForm.thongBaoLoi);
					continue;
				}

				KetQuaKiemTra kqTrung = kiemTraTrungLapDB(tenNCC, sdt, maSoThue, email, "");
				if (!kqTrung.hopLe) {
					danhSachLoiDong.add("Dòng " + (chiSoDong + 1) + ": " + kqTrung.thongBaoLoi);
					continue;
				}

				NhaCungCap ncc = new NhaCungCap();
				ncc.setMa(maFinal);
				ncc.setTenNCC(tenNCC);
				ncc.setSdt(sdt);
				ncc.setMaSoThue(maSoThue);
				ncc.setEmail(email);
				ncc.setDiaChi(diaChi);

				try {
					boolean ok = dao.themNhaCungCap(ncc);
					if (ok) {
						soDongThemThanhCong++;
					} else {
						danhSachLoiDong.add("Dòng " + (chiSoDong + 1) + ": Thêm vào DB thất bại");
					}
				} catch (SQLException ex) {
					danhSachLoiDong.add("Dòng " + (chiSoDong + 1) + ": Lỗi SQL: " + ex.getMessage());
				}
			}

		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(view, "Lỗi đọc file Excel: " + ex.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		taiDuLieuLenBang();

		StringBuilder sb = new StringBuilder();
		sb.append("Đã đọc ").append(tongDongDoc).append(" dòng dữ liệu.\n");
		sb.append("Thêm thành công ").append(soDongThemThanhCong).append(" dòng.\n");

		if (!danhSachLoiDong.isEmpty()) {
			sb.append("\nCác dòng lỗi:\n");
			for (String err : danhSachLoiDong) {
				sb.append("- ").append(err).append("\n");
			}
		}

		JOptionPane.showMessageDialog(view, sb.toString(), "Kết quả nhập Excel",
				danhSachLoiDong.isEmpty() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
	}

	// ==================== TÌM KIẾM ====================
	public void timKiem(String tuKhoa) {
	    if (tuKhoa.equals("Tìm kiếm theo mã, tên, SĐT, MST, email, địa chỉ...")) {
	        taiDuLieuLenBang();
	        return;
	    }

	    DefaultTableModel model = view.getMauBang();
	    model.setRowCount(0);

	    if (tuKhoa.trim().isEmpty()) {
	        taiDuLieuLenBang();
	        return;
	    }

	    List<NhaCungCap> ketQua = dao.timKiemNhaCungCap(tuKhoa.trim());

	    for (NhaCungCap ncc : ketQua) {
	        model.addRow(new Object[] { false, ncc.getMa(), ncc.getTenNCC(), ncc.getSdt(), 
	                ncc.getMaSoThue(), ncc.getEmail(), ncc.getDiaChi() });
	    }
	}
	
	public void timKiemDanhSachDaXoa(String tuKhoa) {
	    if (tuKhoa.equals("Tìm kiếm theo mã, tên, SĐT, MST, email, địa chỉ...")) {
	        hienThiNhaCungCapDaXoa();
	        return;
	    }

	    DefaultTableModel model = view.getMauBang();
	    model.setRowCount(0);

	    if (tuKhoa.trim().isEmpty()) {
	        hienThiNhaCungCapDaXoa();
	        return;
	    }

	    // Lấy tất cả nhà cung cấp đã xóa
	    List<NhaCungCap> danhSachDaXoa = dao.layNhaCungCapDaXoa();
	    List<NhaCungCap> ketQua = new ArrayList<>();
	    
	    String tuKhoaLower = tuKhoa.trim().toLowerCase();
	    
	    // Lọc theo từ khóa
	    for (NhaCungCap ncc : danhSachDaXoa) {
	        if (ncc.getMa().toLowerCase().contains(tuKhoaLower) ||
	            ncc.getTenNCC().toLowerCase().contains(tuKhoaLower) ||
	            ncc.getSdt().toLowerCase().contains(tuKhoaLower) ||
	            ncc.getMaSoThue().toLowerCase().contains(tuKhoaLower) ||
	            (ncc.getEmail() != null && ncc.getEmail().toLowerCase().contains(tuKhoaLower)) ||
	            (ncc.getDiaChi() != null && ncc.getDiaChi().toLowerCase().contains(tuKhoaLower))) {
	            ketQua.add(ncc);
	        }
	    }

	    for (NhaCungCap ncc : ketQua) {
	        model.addRow(new Object[] { false, ncc.getMa(), 
	                ncc.getTenNCC() + " (Đã ngừng dịch vụ)", 
	                ncc.getSdt(), ncc.getMaSoThue(), ncc.getEmail(), ncc.getDiaChi() });
	    }
	}

	// ==================== HỖ TRỢ FORM ====================
	public void xoaForm() {
		view.getTxtMaNhaCungCap().setText("");
		view.getTxtTenNhaCungCap().setText("");
		view.getTxtSoDienThoai().setText("");
		view.getTxtMaSoThue().setText("");
		view.getTxtEmail().setText("");
		view.getTxtDiaChiChiTiet().setText("");
		taoMaTuDong();
		view.getTxtMaNhaCungCap().setEditable(false);

		for (int i = 0; i < view.getMauBang().getRowCount(); i++) {
			datGiaTriCheckbox(i, false);
		}
		maNhaCungCapDangChon = null;
		view.getTxtTenNhaCungCap().requestFocus();
	}

	private void xoaFormKhongXoaCheckbox() {
		view.getTxtMaNhaCungCap().setText("");
		view.getTxtTenNhaCungCap().setText("");
		view.getTxtSoDienThoai().setText("");
		view.getTxtMaSoThue().setText("");
		view.getTxtEmail().setText("");
		view.getTxtDiaChiChiTiet().setText("");
		taoMaTuDong();
		view.getTxtMaNhaCungCap().setEditable(false);
		maNhaCungCapDangChon = null;
		view.getTxtTenNhaCungCap().requestFocus();
	}

	public void datGiaTriCheckbox(int dong, boolean giaTri) {
		view.getMauBang().setValueAt(giaTri, dong, 0);
	}

	public List<String> layDanhSachMaDaChon() {
		List<String> danhSach = new ArrayList<>();
		for (int i = 0; i < view.getMauBang().getRowCount(); i++) {
			if ((Boolean) view.getMauBang().getValueAt(i, 0)) {
				danhSach.add((String) view.getMauBang().getValueAt(i, 1));
			}
		}
		return danhSach;
	}

	public void focusTruongLoi(String truongLoi) {
		switch (truongLoi) {
		case "maNCC" -> view.getTxtMaNhaCungCap().requestFocus();
		case "tenNCC" -> view.getTxtTenNhaCungCap().requestFocus();
		case "sdt" -> view.getTxtSoDienThoai().requestFocus();
		case "maSoThue" -> view.getTxtMaSoThue().requestFocus();
		case "email" -> view.getTxtEmail().requestFocus();
		case "diaChi" -> view.getTxtDiaChiChiTiet().requestFocus();
		}
	}

	public void hienThiNhaCungCapLenForm(NhaCungCap ncc) {
		view.getTxtMaNhaCungCap().setText(ncc.getMa());
		view.getTxtTenNhaCungCap().setText(ncc.getTenNCC() != null ? ncc.getTenNCC() : "");
		view.getTxtSoDienThoai().setText(ncc.getSdt() != null ? ncc.getSdt() : "");
		view.getTxtMaSoThue().setText(ncc.getMaSoThue() != null ? ncc.getMaSoThue() : "");
		view.getTxtEmail().setText(ncc.getEmail() != null ? ncc.getEmail() : "");
		view.getTxtDiaChiChiTiet().setText(ncc.getDiaChi() != null ? ncc.getDiaChi() : "");
		view.getTxtMaNhaCungCap().setEditable(false);
		view.getTxtTenNhaCungCap().requestFocus();
	}

	private NhaCungCap taoDoiTuongTuForm() {
		NhaCungCap ncc = new NhaCungCap();
		ncc.setMa(view.getTxtMaNhaCungCap().getText().trim());
		ncc.setTenNCC(view.getTxtTenNhaCungCap().getText().trim());
		ncc.setSdt(view.getTxtSoDienThoai().getText().trim());
		ncc.setMaSoThue(view.getTxtMaSoThue().getText().trim());
		ncc.setEmail(view.getTxtEmail().getText().trim());
		ncc.setDiaChi(view.getTxtDiaChiChiTiet().getText().trim());
		return ncc;
	}

	public void taoMaTuDong() {
		String maMoi = taoMaNccMoiTuDong();
		view.getTxtMaNhaCungCap().setText(maMoi);
	}

	public void taiDuLieuLenBang() {
		DefaultTableModel model = view.getMauBang();
		model.setRowCount(0);

		List<NhaCungCap> danhSach = dao.layTatCaNhaCungCap();
		for (NhaCungCap ncc : danhSach) {
			model.addRow(new Object[] { false, ncc.getMa(), ncc.getTenNCC(), ncc.getSdt(), ncc.getMaSoThue(),
					ncc.getEmail(), ncc.getDiaChi() });
		}
	}

	public void xuLyClickBang() {
	    int dong = view.getTblNhaCungCap().getSelectedRow();
	    if (dong < 0) return;

	    int modelRow = dong;
	    
	    // Toggle checkbox
	    Boolean checkboxHienTai = (Boolean) view.getMauBang().getValueAt(modelRow, 0);
	    view.getMauBang().setValueAt(!checkboxHienTai, modelRow, 0);
	    
	    // Bỏ selection để cho phép click lại cùng dòng
	    view.getTblNhaCungCap().clearSelection();
	    
	    // Hiển thị thông tin dòng cuối cùng được chọn
	    int dongGanNhat = timDongDuocChonGanNhat();
	    if (dongGanNhat != -1) {
	        String maNCC = (String) view.getMauBang().getValueAt(dongGanNhat, 1);
	        setMaNhaCungCapDangChon(maNCC);
	        
	        NhaCungCap ncc = dao.layNhaCungCapTheoMa(maNCC);
	        if (ncc != null) {
	            hienThiNhaCungCapLenForm(ncc);
	        }
	    } else {
	        xoaFormKhongXoaCheckbox();
	    }
	}

	private int timDongDuocChonGanNhat() {
		for (int i = view.getMauBang().getRowCount() - 1; i >= 0; i--) {
			Boolean daChon = (Boolean) view.getMauBang().getValueAt(i, 0);
			if (daChon != null && daChon) {
				return i;
			}
		}
		return -1;
	}

	@Override
	protected void finalize() throws Throwable {
		KetNoiDataBase.ngatKetNoi();
		super.finalize();
	}
}