package controller;

import dao.NhaSanXuatDAO;
import db.KetNoiDataBase;
import entity.NhaSanXuat;
import gui.forms.ThemNhaSanXuatForm;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.io.File;
import java.io.FileInputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Apache POI (nhớ add thư viện poi-ooxml)
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ThemNhaSanXuatController {
	private ThemNhaSanXuatForm view;
	private NhaSanXuatDAO dao;
	private String maNhaSanXuatDangChon;

	// regex tên / quốc gia (bản gốc của bạn)
	private String regexTen = "^[A-Za-zÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ"
			+ "àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ0-9\\s\\-&,./()]+$";

	// regex mã NSX dạng NSX0000001
	private static final String REGEX_MA_NSX = "^NSX\\d{7}$";

	// regex SDT VN 10 số bắt đầu bằng 0
	private static final String REGEX_SDT_VN = "^0\\d{9}$";

	// Cấu hình cột trong file Excel
	// A - Mã NSX (có thể rỗng -> tự sinh)
	// B - Tên NSX
	// C - SĐT
	// D - Quốc gia
	// E - Địa chỉ
	private static final int COL_MA_NSX = 0;
	private static final int COL_TEN_NSX = 1;
	private static final int COL_SDT = 2;
	private static final int COL_QUOC_GIA = 3;
	private static final int COL_DIA_CHI = 4;

	public ThemNhaSanXuatController(ThemNhaSanXuatForm view) {
		this.view = view;
		this.dao = new NhaSanXuatDAO();
		this.maNhaSanXuatDangChon = null;
	}

	/**
	 * Đọc cell Excel an toàn -> String.trim()
	 */
	private String safeCell(Cell cell) {
		if (cell == null)
			return "";
		cell.setCellType(CellType.STRING);
		return cell.getStringCellValue().trim();
	}

	/**
	 * Tạo mã nhà sản xuất tự động + set lên textfield
	 */
	public String taoMaNhaSanXuatTuDong() {
		try {
			String maMoi = dao.taoMaNhaSanXuatTuDong();
			view.getTxtMaNhaSanXuat().setText(maMoi);
			return maMoi;
		} catch (Exception e) {
			System.err.println("Lỗi khi tạo mã nhà sản xuất: " + e.getMessage());
			String maMacDinh = "NSX0000001";
			view.getTxtMaNhaSanXuat().setText(maMacDinh);
			return maMacDinh;
		}
	}

	/**
	 * Kiểm tra dữ liệu nhập từ form (thêm tay / cập nhật)
	 */
	private boolean kiemTraDuLieu(boolean dangCapNhat) {
		// Kiểm tra mã khi thêm mới
		if (!dangCapNhat) {
			String ma = view.getTxtMaNhaSanXuat().getText().trim();

			// mã phải đúng format NSX0000001
			if (!ma.matches(REGEX_MA_NSX)) {
				JOptionPane.showMessageDialog(view, "Mã nhà sản xuất không hợp lệ!\nĐịnh dạng phải như: NSX0000001",
						"Thông báo", JOptionPane.WARNING_MESSAGE);
				view.getTxtMaNhaSanXuat().requestFocus();
				return false;
			}

			// không được trùng
			if (dao.kiemTraMaTonTai(ma)) {
				JOptionPane.showMessageDialog(view, "Mã nhà sản xuất đã tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
				return false;
			}
		}

		// Tên nhà sản xuất
		String tenNSX = view.getTxtTenNhaSanXuat().getText().trim();
		if (tenNSX.isEmpty()) {
			JOptionPane.showMessageDialog(view, "Vui lòng nhập tên nhà sản xuất!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			focusTruongLoi("tenNhaSX");
			return false;
		}
		if (tenNSX.length() < 2 || tenNSX.length() > 200) {
			JOptionPane.showMessageDialog(view, "Tên nhà sản xuất phải từ 2-200 ký tự!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			focusTruongLoi("tenNhaSX");
			return false;
		}
		if (!tenNSX.matches(regexTen)) {
			JOptionPane.showMessageDialog(view,
					"Tên nhà sản xuất không đúng định dạng!\n"
							+ "Mỗi từ phải bắt đầu bằng chữ IN HOA, theo sau là chữ thường.\n"
							+ "Ví dụ: Samsung, Apple, Lg Electronics",
					"Thông báo", JOptionPane.WARNING_MESSAGE);
			focusTruongLoi("tenNhaSX");
			return false;
		}
		if (dao.kiemTraTenTonTai(tenNSX, maNhaSanXuatDangChon)) {
			JOptionPane.showMessageDialog(view, "Tên nhà sản xuất đã tồn tại trong hệ thống!\nVui lòng nhập tên khác.",
					"Thông báo", JOptionPane.WARNING_MESSAGE);
			focusTruongLoi("tenNhaSX");
			return false;
		}

		// Số điện thoại
		String sdt = view.getTxtSoDienThoai().getText().trim();
		String sdtSauChuan = sdt.replaceAll("[\\s.-]", "");
		if (sdtSauChuan.isEmpty()) {
			JOptionPane.showMessageDialog(view, "Vui lòng nhập số điện thoại!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			focusTruongLoi("sdt");
			return false;
		}

		if (!sdtSauChuan.matches(REGEX_SDT_VN)) {
			JOptionPane.showMessageDialog(view,
					"Số điện thoại không hợp lệ!\n" + "Số điện thoại phải:\n" + "• Có 10 chữ số\n"
							+ "• Bắt đầu bằng: 03, 05, 07, 08, hoặc 09\n" + "Ví dụ: 0912345678, 0387654321",
					"Thông báo", JOptionPane.WARNING_MESSAGE);
			focusTruongLoi("sdt");
			return false;
		}

		// update lại field SDT đã chuẩn hóa
		view.getTxtSoDienThoai().setText(sdtSauChuan);

		// Kiểm tra trùng sđt
		if (dao.kiemTraSoDienThoaiTonTai(sdtSauChuan, maNhaSanXuatDangChon)) {
			JOptionPane.showMessageDialog(view, "Số điện thoại đã tồn tại trong hệ thống!\nVui lòng nhập số khác.",
					"Thông báo", JOptionPane.WARNING_MESSAGE);
			focusTruongLoi("sdt");
			return false;
		}

		// Quốc gia
		String quocGia = view.getTxtQuocGia().getText().trim();
		if (quocGia.isEmpty()) {
			JOptionPane.showMessageDialog(view, "Vui lòng nhập tên quốc gia!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			focusTruongLoi("quocGia");
			return false;
		}
		if (quocGia.length() > 100) {
			JOptionPane.showMessageDialog(view, "Tên quốc gia không được vượt quá 100 ký tự!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			focusTruongLoi("quocGia");
			return false;
		}
		if (!quocGia.matches(regexTen)) {
			JOptionPane.showMessageDialog(view,
					"Tên quốc gia không đúng định dạng!\n"
							+ "Mỗi từ phải bắt đầu bằng chữ IN HOA, theo sau là chữ thường.\n"
							+ "Ví dụ: Vietnam, Viet Nam, United States",
					"Thông báo", JOptionPane.WARNING_MESSAGE);
			focusTruongLoi("quocGia");
			return false;
		}

		// Địa chỉ
		String diaChi = view.getTxtDiaChi().getText().trim();
		if (diaChi.isEmpty()) {
			// Cho phép không nhập địa chỉ
			return true;
		}
		if (diaChi.length() > 500) {
			JOptionPane.showMessageDialog(view, "Địa chỉ không được vượt quá 500 ký tự!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			focusTruongLoi("diaChi");
			return false;
		}

		return true;
	}

	// Helper: hiển thị NSX đang chọn (chưa xóa) lên form
	private void hienThiNhaSanXuatLenForm(NhaSanXuat nsx) {
		if (nsx != null) {
			view.getTxtMaNhaSanXuat().setText(nsx.getMa());
			view.getTxtTenNhaSanXuat().setText(nsx.getTenNhaSX() != null ? nsx.getTenNhaSX() : "");
			view.getTxtSoDienThoai().setText(nsx.getSdt() != null ? nsx.getSdt() : "");
			view.getTxtQuocGia().setText(nsx.getQuocGia() != null ? nsx.getQuocGia() : "");
			view.getTxtDiaChi().setText(nsx.getDiaChi() != null ? nsx.getDiaChi() : "");
			batNutCapNhatVaXoa(true);
		}
	}

	// Helper: hiển thị NSX đã xóa lên form
	private void hienThiNhaSanXuatDaXoaLenForm(String maNSX) {
		try {
			NhaSanXuat nsx = dao.layNhaSanXuatDaXoaTheoMa(maNSX);
			if (nsx != null) {
				view.getTxtMaNhaSanXuat().setText(nsx.getMa());
				view.getTxtTenNhaSanXuat().setText(nsx.getTenNhaSX() != null ? nsx.getTenNhaSX() : "");
				view.getTxtSoDienThoai().setText(nsx.getSdt() != null ? nsx.getSdt() : "");
				view.getTxtQuocGia().setText(nsx.getQuocGia() != null ? nsx.getQuocGia() : "");
				view.getTxtDiaChi().setText(nsx.getDiaChi() != null ? nsx.getDiaChi() : "");
				batNutCapNhatVaXoa(false); // không cho update/xóa ở danh sách đã xóa
			} else {
				JOptionPane.showMessageDialog(view, "Không tìm thấy nhà sản xuất đã xóa với mã: " + maNSX, "Lỗi",
						JOptionPane.ERROR_MESSAGE);
			}
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(view, "Lỗi lấy thông tin nhà sản xuất đã xóa: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	public void hienThiDanhSachNhaSanXuatDaXoa() {
	    // ✅ ĐÁNH DẤU RÕ RÀNG ĐANG LOAD DANH SÁCH ẨN
	    view.setDangXemDanhSachAn(true); // Đồng bộ với View
	    
	    DefaultTableModel model = view.getMauBang();
	    model.setRowCount(0);

	    try {
	        List<NhaSanXuat> danhSach = dao.layDanhSachNhaSanXuatDaXoa();

	        if (danhSach == null || danhSach.isEmpty()) {
	            JOptionPane.showMessageDialog(null,
	                "Không có nhà sản xuất nào đã bị xóa!",
	                "Thông báo", JOptionPane.INFORMATION_MESSAGE);
	            return;
	        }

	        for (NhaSanXuat nsx : danhSach) {
	            model.addRow(new Object[]{
	                false,
	                nsx.getMa(),
	                nsx.getTenNhaSX() != null ? nsx.getTenNhaSX() : "",
	                nsx.getSdt() != null ? nsx.getSdt() : "",
	                nsx.getQuocGia() != null ? nsx.getQuocGia() : "",
	                nsx.getDiaChi() != null ? nsx.getDiaChi() : ""
	            });
	        }
	        
	        view.xoaForm();
	        
	        System.out.println("✓ Đã load danh sách ẨN: " + danhSach.size() + " nhà sản xuất");
	        
	    } catch (SQLException e) {
	        JOptionPane.showMessageDialog(null,
	            "Lỗi hiển thị danh sách nhà sản xuất đã xóa: " + e.getMessage(),
	            "Lỗi", JOptionPane.ERROR_MESSAGE);
	        
	        // Nếu lỗi thì reset về danh sách hoạt động
	        view.setDangXemDanhSachAn(false);
	        try {
	            taiDuLieuLenBang();
	        } catch (SQLException ex) {
	            ex.printStackTrace();
	        }
	    }
	}

	// Khôi phục các NSX đã chọn từ danh sách đã xóa
	public void xuLyKhoiPhuc() {
		List<String> danhSachMa = layDanhSachMaDaChon();

		if (danhSachMa.isEmpty()) {
			JOptionPane.showMessageDialog(view, "Vui lòng chọn nhà sản xuất cần khôi phục!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		int ketQua = JOptionPane.showConfirmDialog(view,
				"Bạn có chắc chắn muốn khôi phục " + danhSachMa.size() + " nhà sản xuất?", "Xác nhận khôi phục",
				JOptionPane.YES_NO_OPTION);

		if (ketQua == JOptionPane.YES_OPTION) {
			try {
				int soKhoiPhucThanhCong = dao.khoiPhucNhieuNhaSanXuat(danhSachMa);

				if (soKhoiPhucThanhCong > 0) {
					// Reload lại danh sách đã xóa
					hienThiDanhSachNhaSanXuatDaXoa();
				} else {
					JOptionPane.showMessageDialog(view, "Khôi phục thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
				}
			} catch (SQLException e) {
				JOptionPane.showMessageDialog(view, "Lỗi khi khôi phục nhà sản xuất: " + e.getMessage(), "Lỗi",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Load danh sách NSX đang hoạt động (trangThai = 1)
	public void taiDuLieuLenBang() throws SQLException {
	    view.setDangXemDanhSachAn(false); // Đồng bộ với View
	    
	    List<NhaSanXuat> danhSach = dao.layTatCaNhaSanXuat();
	    DefaultTableModel mauBang = view.getMauBang();
	    mauBang.setRowCount(0);
	    for (NhaSanXuat nsx : danhSach) {
	        mauBang.addRow(new Object[]{
	            false,
	            nsx.getMa(),
	            nsx.getTenNhaSX() != null ? nsx.getTenNhaSX() : "",
	            nsx.getSdt() != null ? nsx.getSdt() : "",
	            nsx.getQuocGia() != null ? nsx.getQuocGia() : "",
	            nsx.getDiaChi() != null ? nsx.getDiaChi() : ""
	        });
	    }
	    
	    System.out.println("✓ Đã load danh sách HOẠT ĐỘNG: " + danhSach.size() + " nhà sản xuất");
	}

	/**
	 * Xử lý lưu nhà sản xuất mới (thêm tay từ form)
	 */
	public void xuLyLuu() throws SQLException {
		if (!kiemTraDuLieu(false)) {
			view.resetTimKiem();
			return;
		}
		String maNSX = view.getTxtMaNhaSanXuat().getText().trim();

		NhaSanXuat nsx = new NhaSanXuat();
		nsx.setMa(maNSX);
		nsx.setTenNhaSX(view.getTxtTenNhaSanXuat().getText().trim());
		nsx.setSdt(view.getTxtSoDienThoai().getText().trim());
		nsx.setQuocGia(view.getTxtQuocGia().getText().trim());
		nsx.setDiaChi(view.getTxtDiaChi().getText().trim());

		boolean thanhCong = dao.themNhaSanXuat(nsx);
		if (thanhCong) {
			JOptionPane.showMessageDialog(view, "Thêm nhà sản xuất thành công!\nMã nhà sản xuất: " + maNSX, "Thông báo",
					JOptionPane.INFORMATION_MESSAGE);
			taiDuLieuLenBang();
			xoaForm();
		} else {
			JOptionPane.showMessageDialog(view, "Thêm nhà sản xuất thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * Xử lý lưu và thêm mới nhà sản xuất
	 */
	public void xuLyLuuVaThemMoi() throws SQLException {
		if (!kiemTraDuLieu(false)) {
			return;
		}
		xuLyLuu();
		if (!view.getTxtTenNhaSanXuat().getText().trim().isEmpty()) {
			view.getTxtTenNhaSanXuat().requestFocus();
			view.getTxtTenNhaSanXuat().selectAll();
		}
	}

	/**
	 * Xóa form và tạo mã mới
	 */
	public void xoaForm() {
		view.getTxtMaNhaSanXuat().setText("");
		view.getTxtTenNhaSanXuat().setText("");
		view.getTxtSoDienThoai().setText("");
		view.getTxtQuocGia().setText("");
		view.getTxtDiaChi().setText("");

		taoMaNhaSanXuatTuDong();
		view.getTxtMaNhaSanXuat().setEditable(false);
		batNutCapNhatVaXoa(false);

		// clear checkbox trong bảng
		for (int i = 0; i < view.getMauBang().getRowCount(); i++) {
			setCheckboxValue(i, false);
		}

		maNhaSanXuatDangChon = null;
		view.getTxtTenNhaSanXuat().requestFocus();
	}

	/**
	 * Xóa form nhưng KHÔNG clear checkbox trong bảng
	 */
	public void xoaFormKhongXoaCheckbox() {
		view.getTxtMaNhaSanXuat().setText("");
		view.getTxtTenNhaSanXuat().setText("");
		view.getTxtSoDienThoai().setText("");
		view.getTxtQuocGia().setText("");
		view.getTxtDiaChi().setText("");

		taoMaNhaSanXuatTuDong();
		view.getTxtMaNhaSanXuat().setEditable(false);
		batNutCapNhatVaXoa(false);

		maNhaSanXuatDangChon = null;
		view.getTxtTenNhaSanXuat().requestFocus();
	}

	/**
	 * Bật/tắt các nút Cập nhật và Xóa
	 */
	private void batNutCapNhatVaXoa(boolean bat) {
		view.getBtnCapNhat().setEnabled(bat);
		view.getBtnXoa().setEnabled(bat);
	}

	/**
	 * Xử lý xóa nhà sản xuất (xóa mềm nhiều dòng hoặc dòng đang chọn)
	 */
	public void xuLyXoa() throws SQLException {
		// NGĂN CHẶN XÓA KHI ĐANG XEM DANH SÁCH ẨN
		if (dangXemDanhSachAn()) {
			JOptionPane.showMessageDialog(view,
					"Không thể xóa khi đang xem danh sách ẩn!\n" + "Vui lòng chuyển về danh sách hoạt động.",
					"Thông báo", JOptionPane.WARNING_MESSAGE);
			return;
		}

		List<String> danhSachMaXoa = layDanhSachMaDaChon();
		if (danhSachMaXoa.isEmpty() && (maNhaSanXuatDangChon == null || maNhaSanXuatDangChon.isEmpty())) {
			JOptionPane.showMessageDialog(view, "Vui lòng chọn nhà sản xuất cần xóa!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (danhSachMaXoa.isEmpty()) {
			danhSachMaXoa.add(maNhaSanXuatDangChon);
		}

		String thongBao = danhSachMaXoa.size() == 1 ? "Bạn có chắc chắn muốn xóa nhà sản xuất này?"
				: "Bạn có chắc chắn muốn xóa " + danhSachMaXoa.size() + " nhà sản xuất?";

		int xacNhan = JOptionPane.showConfirmDialog(view, thongBao, "Xác nhận xóa", JOptionPane.YES_NO_OPTION,
				JOptionPane.WARNING_MESSAGE);

		if (xacNhan != JOptionPane.YES_OPTION) {
			return;
		}

		int soLuongXoaThanhCong = dao.xoaNhieuNhaSanXuat(danhSachMaXoa);
		if (soLuongXoaThanhCong > 0) {
			String thongBaoKetQua = "Đã xóa " + soLuongXoaThanhCong + " nhà sản xuất thành công!";
			if (soLuongXoaThanhCong < danhSachMaXoa.size()) {
				thongBaoKetQua += "\n" + (danhSachMaXoa.size() - soLuongXoaThanhCong)
						+ " nhà sản xuất xóa thất bại (có thể đang được sử dụng)!";
			}
			JOptionPane.showMessageDialog(view, thongBaoKetQua, "Thông báo", JOptionPane.INFORMATION_MESSAGE);

			taiDuLieuLenBang();
			xoaForm();
		} else {
			JOptionPane.showMessageDialog(view,
					"Xóa nhà sản xuất thất bại! Nhà sản xuất có thể đang được sử dụng trong hệ thống.", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * Xử lý cập nhật nhà sản xuất
	 */
	public void xuLyCapNhat() throws SQLException {
		if (maNhaSanXuatDangChon == null || maNhaSanXuatDangChon.isEmpty()) {
			JOptionPane.showMessageDialog(view, "Vui lòng chọn nhà sản xuất cần cập nhật!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		int soDongDuocChon = layDanhSachMaDaChon().size();
		if (soDongDuocChon == 0) {
			JOptionPane.showMessageDialog(view, "Vui lòng chọn nhà sản xuất cần cập nhật!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (soDongDuocChon > 1) {
			JOptionPane.showMessageDialog(view, "Chỉ được chọn DUY NHẤT 1 nhà sản xuất để cập nhật!\n"
					+ "Hiện tại bạn đang chọn " + soDongDuocChon + " nhà sản xuất.", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (!kiemTraDuLieu(true)) {
			return;
		}

		int xacNhan = JOptionPane.showConfirmDialog(view, "Bạn có chắc chắn muốn cập nhật thông tin nhà sản xuất này?",
				"Xác nhận cập nhật", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

		if (xacNhan != JOptionPane.YES_OPTION) {
			return;
		}

		NhaSanXuat nsxHienTai = dao.layNhaSanXuatTheoMa(maNhaSanXuatDangChon);
		if (nsxHienTai == null) {
			JOptionPane.showMessageDialog(view, "Không tìm thấy nhà sản xuất trong hệ thống!", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		NhaSanXuat nsx = new NhaSanXuat();
		nsx.setMa(maNhaSanXuatDangChon);
		nsx.setTenNhaSX(view.getTxtTenNhaSanXuat().getText().trim());
		nsx.setSdt(view.getTxtSoDienThoai().getText().trim());
		nsx.setQuocGia(view.getTxtQuocGia().getText().trim());
		nsx.setDiaChi(view.getTxtDiaChi().getText().trim());

		boolean thanhCong = dao.capNhatNhaSanXuat(nsx);
		if (thanhCong) {
			JOptionPane.showMessageDialog(view, "Cập nhật thông tin nhà sản xuất thành công!", "Thông báo",
					JOptionPane.INFORMATION_MESSAGE);
			taiDuLieuLenBang();
			xoaForm();
		} else {
			JOptionPane.showMessageDialog(view, "Cập nhật thất bại! Vui lòng thử lại.", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * Cập nhật chọn dòng trong bảng
	 */
	public void xuLyClickBang() throws SQLException {
		int dong = view.getTblNhaSanXuat().getSelectedRow();
		if (dong < 0)
			return;

		Boolean currentCheck = (Boolean) view.getMauBang().getValueAt(dong, 0);

		if (!currentCheck) {
			// Chọn dòng
			setCheckboxValue(dong, true);
			view.getTxtMaNhaSanXuat().setEditable(false);

			String maNSX = (String) view.getMauBang().getValueAt(dong, 1);
			maNhaSanXuatDangChon = maNSX;

			if (dangXemDanhSachAn()) {
				hienThiNhaSanXuatDaXoaLenForm(maNSX);
			} else {
				NhaSanXuat nsx = dao.layNhaSanXuatTheoMa(maNSX);
				hienThiNhaSanXuatLenForm(nsx);
			}
		} else {
			// Bỏ chọn dòng
			setCheckboxValue(dong, false);

			int dongGanNhat = timDongDuocChonGanNhat();
			if (dongGanNhat != -1) {
				String maNSX = (String) view.getMauBang().getValueAt(dongGanNhat, 1);
				maNhaSanXuatDangChon = maNSX;

				if (dangXemDanhSachAn()) {
					hienThiNhaSanXuatDaXoaLenForm(maNSX);
				} else {
					NhaSanXuat nsx = dao.layNhaSanXuatTheoMa(maNSX);
					hienThiNhaSanXuatLenForm(nsx);
				}
			} else {
				xoaFormKhongXoaCheckbox();
			}
		}
	}

	/**
	 * Tìm dòng được chọn gần nhất
	 */
	private int timDongDuocChonGanNhat() {
		for (int i = view.getMauBang().getRowCount() - 1; i >= 0; i--) {
			Boolean daChon = (Boolean) view.getMauBang().getValueAt(i, 0);
			if (daChon != null && daChon) {
				return i;
			}
		}
		return -1;
	}

	/**
	 * Đặt giá trị checkbox trong bảng
	 */
	public void setCheckboxValue(int dong, boolean giaTri) {
		view.getMauBang().setValueAt(giaTri, dong, 0);
	}

	/**
	 * Đặt giá trị checkbox theo mã nhà sản xuất
	 */
	public void setCheckboxValueTheoMa(String maNSX, boolean giaTri) {
		for (int i = 0; i < view.getMauBang().getRowCount(); i++) {
			if (maNSX.equals((String) view.getMauBang().getValueAt(i, 1))) {
				view.getMauBang().setValueAt(giaTri, i, 0);
				return;
			}
		}
	}

	/**
	 * Lấy danh sách mã nhà sản xuất được chọn
	 */
	public List<String> layDanhSachMaDaChon() {
		List<String> danhSach = new ArrayList<>();
		for (int i = 0; i < view.getMauBang().getRowCount(); i++) {
			if ((Boolean) view.getMauBang().getValueAt(i, 0)) {
				danhSach.add((String) view.getMauBang().getValueAt(i, 1));
			}
		}
		return danhSach;
	}

	/**
	 * Đặt focus cho trường lỗi
	 */
	public void focusTruongLoi(String truongLoi) {
		switch (truongLoi) {
		case "tenNhaSX":
			view.getTxtTenNhaSanXuat().requestFocus();
			break;
		case "sdt":
			view.getTxtSoDienThoai().requestFocus();
			break;
		case "quocGia":
			view.getTxtQuocGia().requestFocus();
			break;
		case "diaChi":
			view.getTxtDiaChi().requestFocus();
			break;
		}
	}

	public void timKiem(String tuKhoa) {
		// Nếu từ khóa là placeholder thì tìm tất cả
		if (tuKhoa.equals("Tìm kiếm theo mã, tên, SĐT, quốc gia, địa chỉ...")) {
			tuKhoa = "";
		}

		boolean timTrongDanhSachHoatDong = !dangXemDanhSachAn();

		List<NhaSanXuat> danhSach = dao.timKiemNhaSanXuat(tuKhoa, timTrongDanhSachHoatDong);

		DefaultTableModel mauBang = view.getMauBang();
		mauBang.setRowCount(0);
		for (NhaSanXuat nsx : danhSach) {
			mauBang.addRow(new Object[] { false, nsx.getMa(), nsx.getTenNhaSX() != null ? nsx.getTenNhaSX() : "",
					nsx.getSdt() != null ? nsx.getSdt() : "", nsx.getQuocGia() != null ? nsx.getQuocGia() : "",
					nsx.getDiaChi() != null ? nsx.getDiaChi() : "" });
		}

		System.out.println("🔍 Tìm kiếm: '" + tuKhoa + "' - Danh sách: "
				+ (timTrongDanhSachHoatDong ? "HOẠT ĐỘNG" : "ẨN") + " - Kết quả: " + danhSach.size());
	}
	
	// =================================================================
	// XUẤT EXCEL
	// =================================================================
	public void xuatExcelTuBang() {
		try {
			utils.NhapXuatFileExcel.xuatBangRaExcel(view, view.getTblNhaSanXuat(), "NhaSanXuat");
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(view, "Xuất Excel thất bại: " + ex.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	// =================================================================
	// NHẬP EXCEL
	// =================================================================
	/**
	 * Đọc file Excel .xlsx và thêm nhiều nhà sản xuất mới vào DB. Format file: A:
	 * Mã NSX (có thể để trống -> hệ thống tự sinh NSX0000001...) B: Tên nhà sản
	 * xuất C: Số điện thoại D: Quốc gia E: Địa chỉ
	 *
	 * Hàng 0 là header, data bắt đầu từ hàng 1.
	 */
	public void nhapExcelNhaSanXuat() {
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Chọn file Excel danh sách Nhà Sản Xuất");
		chooser.setFileFilter(new FileNameExtensionFilter("Excel Files (*.xlsx)", "xlsx"));

		int result = chooser.showOpenDialog(view);
		if (result != JFileChooser.APPROVE_OPTION) {
			return; // người dùng cancel
		}

		File file = chooser.getSelectedFile();
		if (file == null || !file.exists()) {
			JOptionPane.showMessageDialog(view, "File không hợp lệ hoặc không tồn tại!", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		int tongDongDoc = 0;
		int soDongThemThanhCong = 0;
		List<String> loiDong = new ArrayList<>();

		try (FileInputStream fis = new FileInputStream(file); Workbook workbook = new XSSFWorkbook(fis)) {

			Sheet sheet = workbook.getSheetAt(0);
			if (sheet == null) {
				JOptionPane.showMessageDialog(view, "File không có sheet dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
				return;
			}

			// Duyệt từ dòng 1 (bỏ header dòng 0)
			for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
				Row row = sheet.getRow(rowIndex);
				if (row == null)
					continue; // dòng trống

				tongDongDoc++;

				String maExcel = safeCell(row.getCell(COL_MA_NSX));
				String tenNSX = safeCell(row.getCell(COL_TEN_NSX));
				String sdtRaw = safeCell(row.getCell(COL_SDT));
				String quocGia = safeCell(row.getCell(COL_QUOC_GIA));
				String diaChi = safeCell(row.getCell(COL_DIA_CHI));

				// chuẩn hoá SDT: bỏ khoảng trắng, ., -
				String sdt = sdtRaw.replaceAll("[\\s.-]", "");

				// ======================
				// 1. XỬ LÝ MÃ
				// ======================
				String maFinal;
				if (maExcel.isEmpty()) {
					// không nhập mã -> tự sinh
					maFinal = dao.taoMaNhaSanXuatTuDong();
					if (maFinal == null || maFinal.isEmpty()) {
						loiDong.add("Dòng " + (rowIndex + 1) + ": Không tạo được mã NSX tự động");
						continue;
					}
				} else {
					// có nhập mã -> kiểm tra format NSX0000001
					if (!maExcel.matches(REGEX_MA_NSX)) {
						loiDong.add("Dòng " + (rowIndex + 1) + ": Mã NSX không hợp lệ (" + maExcel
								+ "). Định dạng phải NSX0000001");
						continue;
					}
					// kiểm tra trùng mã
					if (dao.kiemTraMaTonTai(maExcel)) {
						loiDong.add("Dòng " + (rowIndex + 1) + ": Mã NSX đã tồn tại trong hệ thống (" + maExcel + ")");
						continue;
					}
					maFinal = maExcel;
				}

				// ======================
				// 2. VALIDATE TÊN NSX
				// ======================
				if (tenNSX.isEmpty()) {
					loiDong.add("Dòng " + (rowIndex + 1) + ": Thiếu TÊN NSX");
					continue;
				}
				if (tenNSX.length() < 2 || tenNSX.length() > 200) {
					loiDong.add("Dòng " + (rowIndex + 1) + ": Tên NSX phải 2-200 ký tự");
					continue;
				}
				if (!tenNSX.matches(regexTen)) {
					loiDong.add("Dòng " + (rowIndex + 1) + ": Tên NSX sai định dạng");
					continue;
				}
				if (dao.kiemTraTenTonTai(tenNSX, null)) {
					loiDong.add("Dòng " + (rowIndex + 1) + ": Tên NSX đã tồn tại trong hệ thống");
					continue;
				}

				// ======================
				// 3. VALIDATE SĐT
				// ======================
				if (sdt.isEmpty()) {
					loiDong.add("Dòng " + (rowIndex + 1) + ": Thiếu SĐT");
					continue;
				}
				if (!sdt.matches(REGEX_SDT_VN)) {
					loiDong.add("Dòng " + (rowIndex + 1) + ": SĐT không hợp lệ (" + sdt + ")");
					continue;
				}
				if (dao.kiemTraSoDienThoaiTonTai(sdt, null)) {
					loiDong.add("Dòng " + (rowIndex + 1) + ": SĐT đã tồn tại trong hệ thống");
					continue;
				}

				// ======================
				// 4. VALIDATE QUỐC GIA
				// ======================
				if (quocGia.isEmpty()) {
					loiDong.add("Dòng " + (rowIndex + 1) + ": Thiếu QUỐC GIA");
					continue;
				}
				if (quocGia.length() > 100) {
					loiDong.add("Dòng " + (rowIndex + 1) + ": Quốc gia quá 100 ký tự");
					continue;
				}
				if (!quocGia.matches(regexTen)) {
					loiDong.add("Dòng " + (rowIndex + 1) + ": Quốc gia sai định dạng");
					continue;
				}

				// ======================
				// 5. VALIDATE ĐỊA CHỈ
				// ======================
				if (diaChi.isEmpty()) {
					loiDong.add("Dòng " + (rowIndex + 1) + ": Thiếu ĐỊA CHỈ");
					continue;
				}
				if (diaChi.length() > 500) {
					loiDong.add("Dòng " + (rowIndex + 1) + ": Địa chỉ quá 500 ký tự");
					continue;
				}

				// ======================
				// 6. TẠO OBJECT & GHI DB
				// ======================
				NhaSanXuat nsx = new NhaSanXuat();
				nsx.setMa(maFinal);
				nsx.setTenNhaSX(tenNSX);
				nsx.setSdt(sdt);
				nsx.setQuocGia(quocGia);
				nsx.setDiaChi(diaChi);

				boolean ok = dao.themNhaSanXuat(nsx);
				if (ok) {
					soDongThemThanhCong++;
				} else {
					loiDong.add("Dòng " + (rowIndex + 1) + ": Thêm DB thất bại");
				}
			}

		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(view, "Lỗi đọc file Excel: " + ex.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		// Reload bảng sau khi import
		try {
	        if (dangXemDanhSachAn()) {
	            // Nếu đang xem danh sách ẩn, reload danh sách ẩn
	            hienThiDanhSachNhaSanXuatDaXoa();
	        } else {
	            // Nếu đang xem danh sách hoạt động, reload danh sách hoạt động
	            taiDuLieuLenBang();
	        }
	        xoaForm();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

		// Popup summary kết quả
		StringBuilder sb = new StringBuilder();
		sb.append("Tổng dòng đọc: ").append(tongDongDoc).append("\n");
		sb.append("Thêm thành công: ").append(soDongThemThanhCong).append("\n");
		sb.append("Bị bỏ qua: ").append(tongDongDoc - soDongThemThanhCong).append("\n\n");

		if (!loiDong.isEmpty()) {
			sb.append("Chi tiết lỗi:\n");
			for (String err : loiDong) {
				sb.append("• ").append(err).append("\n");
			}
		}

		JTextArea textArea = new JTextArea(sb.toString());
		textArea.setEditable(false);
		textArea.setLineWrap(true);
		textArea.setWrapStyleWord(true);
		JScrollPane scroll = new JScrollPane(textArea);
		scroll.setPreferredSize(new java.awt.Dimension(480, 260));

		JOptionPane.showMessageDialog(view, scroll, "Kết quả nhập Excel", JOptionPane.INFORMATION_MESSAGE);
	}

	private boolean dangXemDanhSachAn() {
		return view.isDangXemDanhSachAn();
	}

	@Override
	protected void finalize() throws Throwable {
		KetNoiDataBase.ngatKetNoi();
		super.finalize();
	}
}
