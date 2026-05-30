package controller;

import dao.ThuocDAO;
import entity.Thuoc;
import entity.NhomThuoc;
import entity.NhaSanXuat;
import gui.forms.TimKiemThuocForm;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.JTableHeader;
import javax.swing.RowFilter;
import java.awt.*;
import java.awt.Color;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileOutputStream;
import java.io.File;
import java.text.DecimalFormat;

/**
 * Controller cho màn Tìm kiếm thuốc
 */
public class TimKiemThuocController {

	private final TimKiemThuocForm view;
	private final ThuocDAO thuocDAO;
	private final TableRowSorter<DefaultTableModel> sorter;

	// ================== PLACEHOLDER SEARCH ==================
	private static final String SEARCH_PLACEHOLDER = "Tìm kiếm theo tên, mã thuốc, hoạt chất...";
	private static final Color PLACEHOLDER_COLOR = new Color(180, 180, 180);
	private static final Color INPUT_TEXT_COLOR = Color.BLACK;
	private boolean dangHienPlaceholderTimKiem = false;

	// =============== Định dạng tiền ==========================
	// ================== ĐỊNH DẠNG TIỀN ==================
	private static final String DINH_DANG_TIEN = "#,### đ";

	private String dinhDangTien(double soTien) {
		DecimalFormat df = new DecimalFormat(DINH_DANG_TIEN);
		return df.format(soTien);
	}

	// item gắn cho combo
	public static class ComboItem {
		private final String value;
		private final String label;

		public ComboItem(String value, String label) {
			this.value = value;
			this.label = label;
		}

		public String getValue() {
			return value;
		}

		@Override
		public String toString() {
			return label;
		}
	}

	public TimKiemThuocController(TimKiemThuocForm view) throws SQLException {
		this.view = view;

		ThuocDAO tmp = null;
		tmp = new ThuocDAO();
		this.thuocDAO = tmp;

		// sorter để lọc realtime tại chỗ
		this.sorter = new TableRowSorter<>(view.getModelBang());
		view.getTblThuoc().setRowSorter(this.sorter);

		// Khởi tạo placeholder cho ô tìm kiếm
		khoiTaoPlaceholderTimKiem();

		// khởi tạo dữ liệu
		napComboNhomThuoc();
		napComboNhaSanXuat();
		napComboTrangThaiMacDinh();

		loadTatCaThuocToTable();

		dangKySuKienSearchText();
		dangKySuKienXuatExcel();
		ganSuKienLoc();
		ganSuKienDong();
		ganSuKienCheckboxHeader();
		dangKySuKienClickDongToggleCheckbox();
	}

	// ================== HỖ TRỢ PLACEHOLDER SEARCH ==================

	/** Đặt placeholder cho ô tìm kiếm và gắn focus listener */
	private void khoiTaoPlaceholderTimKiem() {
		final JTextField txt = view.getTxtTimKiem();

		datLaiPlaceholderTimKiem(); // set text + màu + flag

		txt.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				// Nếu đang hiện placeholder -> xóa và đổi màu chữ
				if (dangHienPlaceholderTimKiem) {
					txt.setText("");
					txt.setForeground(INPUT_TEXT_COLOR);
					dangHienPlaceholderTimKiem = false;
				}
			}

			@Override
			public void focusLost(FocusEvent e) {
				// Nếu người dùng không nhập gì -> hiện lại placeholder
				if (txt.getText().trim().isEmpty()) {
					datLaiPlaceholderTimKiem();
					sorter.setRowFilter(null); // bỏ filter nếu có
				}
			}
		});
	}

	/** Đặt text + màu cho trạng thái placeholder */
	private void datLaiPlaceholderTimKiem() {
		JTextField txt = view.getTxtTimKiem();
		txt.setText(SEARCH_PLACEHOLDER);
		txt.setForeground(PLACEHOLDER_COLOR);
		dangHienPlaceholderTimKiem = true;
	}

	/** Đang hiển thị placeholder hay không */
	private boolean isDangHienPlaceholderTimKiem() {
		return dangHienPlaceholderTimKiem;
	}

	// ===================== SỰ KIỆN CHECKBOX HEADER =====================
	private void ganSuKienCheckboxHeader() {
		JTableHeader header = view.getTblThuoc().getTableHeader();

		header.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int col = view.getTblThuoc().columnAtPoint(e.getPoint());

				// Chỉ xử lý khi click vào cột checkbox (cột 0)
				if (col == 0) {
					DefaultTableModel model = view.getModelBang();

					// Kiểm tra xem có dòng nào chưa được chọn không
					boolean coHangChuaChon = false;
					for (int i = 0; i < model.getRowCount(); i++) {
						Boolean checked = (Boolean) model.getValueAt(i, 0);
						if (checked == null || !checked) {
							coHangChuaChon = true;
							break;
						}
					}

					// Nếu có hàng chưa chọn -> chọn tất cả, ngược lại -> bỏ chọn tất cả
					for (int i = 0; i < model.getRowCount(); i++) {
						model.setValueAt(coHangChuaChon, i, 0);
					}

					view.getTblThuoc().repaint();
				}
			}
		});
	}

	// ===================== NẠP COMBO =====================

	private void napComboNhomThuoc() {
		DefaultComboBoxModel<ComboItem> model = new DefaultComboBoxModel<>();
		model.addElement(new ComboItem("", "Tất cả nhóm thuốc"));

		if (thuocDAO != null) {
			List<NhomThuoc> ds = thuocDAO.layTatCaNhomThuoc();
			for (NhomThuoc nt : ds) {
				model.addElement(new ComboItem(nt.getMa(), nt.getTenNhomThuoc()));
			}
		}

		view.getCboNhomThuoc().setModel(model);
		view.getCboNhomThuoc().setSelectedIndex(0);
	}

	private void napComboNhaSanXuat() {
		DefaultComboBoxModel<ComboItem> model = new DefaultComboBoxModel<>();
		model.addElement(new ComboItem("", "Tất cả NSX"));

		if (thuocDAO != null) {
			List<NhaSanXuat> ds = thuocDAO.layTatCaNhaSanXuat();
			for (NhaSanXuat nsx : ds) {
				model.addElement(new ComboItem(nsx.getMa(), nsx.getTenNhaSX()));
			}
		}

		view.getCboHangSX().setModel(model);
		view.getCboHangSX().setSelectedIndex(0);
	}

	private void napComboTrangThaiMacDinh() {
		JComboBox<String> cbo = view.getCboTrangThai();
		if (cbo.getItemCount() == 0) {
			cbo.addItem("Tất cả");
			cbo.addItem("Còn hạn");
			cbo.addItem("Hết hạn");
			cbo.addItem("Sắp hết hạn");
		}
		cbo.setSelectedIndex(0);
	}

	// ===================== LOAD FULL =====================

	private void loadTatCaThuocToTable() {
		if (thuocDAO == null)
			return;
		List<Thuoc> ds = thuocDAO.layTatCaThuoc();
		doDuLieuLenBang(ds);

		sorter.setRowFilter(null);
	}

	// ===================== SEARCH REALTIME =====================

	private void dangKySuKienSearchText() {
		final JTextField txt = view.getTxtTimKiem();

		txt.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				locThuocTheoTuKhoaCucBo();
			}
		});
	}

	private void locThuocTheoTuKhoaCucBo() {
		JTextField txt = view.getTxtTimKiem();

		// Nếu đang hiển thị placeholder -> không lọc gì
		if (isDangHienPlaceholderTimKiem()) {
			sorter.setRowFilter(null);
			return;
		}

		String keyword = txt.getText().trim();
		if (keyword.isEmpty()) {
			sorter.setRowFilter(null);
			return;
		}

		// Lọc trên các cột nội dung chính
		try {
			sorter.setRowFilter(RowFilter.regexFilter("(?i)" + keyword, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12));
		} catch (Exception ex) {
			sorter.setRowFilter(null);
		}
	}

	// ===================== LỌC NÂNG CAO =====================

	private void ganSuKienLoc() {
		view.getBtnLoc().addActionListener(e -> thucHienLocNangCao());
	}

	private void thucHienLocNangCao() {
		if (thuocDAO == null)
			return;

		// Xử lý khoảng giá đúng định dạng
		Double giaTu = parseGiaChinhXac(view.getTxtKhoangGiaTu().getText());
		Double giaDen = parseGiaChinhXac(view.getTxtKhoangGiaDen().getText());

		// Biên cho phép 1đ - 10.000.000đ
		final double GIA_TOI_THIEU = 1;
		final double GIA_TOI_DA = 10000000;

		if (giaTu != null && (giaTu < GIA_TOI_THIEU || giaTu > GIA_TOI_DA)) {
			JOptionPane.showMessageDialog(view, "Giá từ phải trong khoảng 1đ - 10.000.000đ!", "Lỗi nhập liệu",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		if (giaDen != null && (giaDen < GIA_TOI_THIEU || giaDen > GIA_TOI_DA)) {
			JOptionPane.showMessageDialog(view, "Giá đến phải trong khoảng 1đ - 10.000.000đ!", "Lỗi nhập liệu",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		if (giaTu != null && giaDen != null && giaTu > giaDen) {
			JOptionPane.showMessageDialog(view, "Giá từ không được lớn hơn giá đến!", "Lỗi nhập liệu",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		ComboItem nhomItem = (ComboItem) view.getCboNhomThuoc().getSelectedItem();
		String maNhomThuoc = (nhomItem != null) ? nhomItem.getValue() : null;
		if (maNhomThuoc != null && maNhomThuoc.isEmpty()) {
			maNhomThuoc = null;
		}

		ComboItem nsxItem = (ComboItem) view.getCboHangSX().getSelectedItem();
		String maNhaSanXuat = (nsxItem != null) ? nsxItem.getValue() : null;
		if (maNhaSanXuat != null && maNhaSanXuat.isEmpty()) {
			maNhaSanXuat = null;
		}

		Date picked = view.getDateHanSuDung().getDate();
		LocalDate hanSuDungDen = null;
		if (picked != null) {
			hanSuDungDen = picked.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		}

		String trangThai = (String) view.getCboTrangThai().getSelectedItem();
		if (trangThai != null && (trangThai.equals("Tất cả") || trangThai.trim().isEmpty())) {
			trangThai = null;
		}

		List<Thuoc> ketQua = thuocDAO.timKiemThuoc(null, maNhomThuoc, maNhaSanXuat, hanSuDungDen, giaTu, giaDen,
				trangThai);

		doDuLieuLenBang(ketQua);

		sorter.setRowFilter(null);
		// Sau khi lọc xong, ô search trở lại placeholder
		datLaiPlaceholderTimKiem();

		JOptionPane.showMessageDialog(view, "Tìm thấy " + ketQua.size() + " thuốc phù hợp với điều kiện lọc.",
				"Kết quả lọc", JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * Parse giá: nhận string (có thể có dấu . , ₫, khoảng trắng), trả về Double Nếu
	 * rỗng / lỗi parse -> null
	 */
	private Double parseGiaChinhXac(String raw) {
		if (raw == null || raw.trim().isEmpty())
			return null;

		String cleaned = raw.replace("₫", "").replace(".", "").replace(",", "").replace(" ", "").trim();

		if (cleaned.isEmpty()) {
			return null;
		}

		try {
			return Double.parseDouble(cleaned);
		} catch (NumberFormatException ex) {
			return null;
		}
	}

	// ===================== ĐÓNG / RESET BỘ LỌC =====================

	private void ganSuKienDong() {
		view.getBtnDong().addActionListener(e -> {
			resetBoLocVaReload();
			view.toggleBoLoc();
		});
	}

	private void resetBoLocVaReload() {
		// Reset combo nhóm thuốc
		if (view.getCboNhomThuoc().getItemCount() > 0) {
			view.getCboNhomThuoc().setSelectedIndex(0);
		}

		// Reset combo hãng SX
		if (view.getCboHangSX().getItemCount() > 0) {
			view.getCboHangSX().setSelectedIndex(0);
		}

		// Reset ngày HSD
		view.getDateHanSuDung().setDate(null);

		// Reset khoảng giá về placeholder mặc định: "1" và "10000000"
		view.getTxtKhoangGiaTu().setText("1");
		view.getTxtKhoangGiaTu().setForeground(Color.GRAY);

		view.getTxtKhoangGiaDen().setText("10000000");
		view.getTxtKhoangGiaDen().setForeground(Color.GRAY);

		// Reset trạng thái
		if (view.getCboTrangThai().getItemCount() > 0) {
			view.getCboTrangThai().setSelectedIndex(0);
		}

		// Ô tìm kiếm: quay về placeholder, KHÔNG mất placeholder
		datLaiPlaceholderTimKiem();
		sorter.setRowFilter(null);

		// Bỏ chọn tất cả checkbox
		DefaultTableModel model = view.getModelBang();
		for (int i = 0; i < model.getRowCount(); i++) {
			model.setValueAt(false, i, 0);
		}

		// Load lại toàn bộ danh sách thuốc
		loadTatCaThuocToTable();
	}

	// =================================================================
	// XUẤT EXCEL CHỈ NHỮNG DÒNG ĐƯỢC CHỌN
	// =================================================================
	public void xuatExcelTuBang() {
		DefaultTableModel model = view.getModelBang();

		// Đếm số dòng được chọn
		List<Integer> cacDongDuocChon = new ArrayList<>();
		for (int i = 0; i < model.getRowCount(); i++) {
			Boolean checked = (Boolean) model.getValueAt(i, 0);
			if (checked != null && checked) {
				cacDongDuocChon.add(i);
			}
		}

		// Nếu không có dòng nào được chọn
		if (cacDongDuocChon.isEmpty()) {
			JOptionPane.showMessageDialog(view, "Vui lòng chọn ít nhất một thuốc để xuất file!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		// Xác nhận xuất
		int confirm = JOptionPane.showConfirmDialog(view,
				"Bạn đã chọn " + cacDongDuocChon.size() + " thuốc.\nXác nhận xuất file Excel?", "Xác nhận xuất file",
				JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

		if (confirm != JOptionPane.YES_OPTION) {
			return;
		}

		// Chọn nơi lưu file
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setDialogTitle("Lưu file Excel");
		fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel Files", "xlsx"));
		fileChooser.setSelectedFile(new File("DanhSachThuoc_" + System.currentTimeMillis() + ".xlsx"));

		int userSelection = fileChooser.showSaveDialog(view);

		if (userSelection == JFileChooser.APPROVE_OPTION) {
			File fileToSave = fileChooser.getSelectedFile();
			String filePath = fileToSave.getAbsolutePath();

			// Đảm bảo có đuôi .xlsx
			if (!filePath.toLowerCase().endsWith(".xlsx")) {
				filePath += ".xlsx";
				fileToSave = new File(filePath);
			}

			try {
				xuatExcelCacDongDuocChon(fileToSave, cacDongDuocChon);

				JOptionPane.showMessageDialog(view, "Xuất file thành công!\nĐã lưu tại: " + filePath, "Thành công",
						JOptionPane.INFORMATION_MESSAGE);

				// Mở file sau khi xuất
				if (Desktop.isDesktopSupported()) {
					Desktop.getDesktop().open(fileToSave);
				}

			} catch (Exception ex) {
				ex.printStackTrace();
				JOptionPane.showMessageDialog(view, "Xuất Excel thất bại: " + ex.getMessage(), "Lỗi",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private void xuatExcelCacDongDuocChon(File file, List<Integer> cacDong) throws Exception {
		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("Danh sách thuốc");

		DefaultTableModel model = view.getModelBang();

		// Tạo style cho header
		CellStyle headerStyle = workbook.createCellStyle();
		Font headerFont = workbook.createFont();
		headerFont.setBold(true);
		headerFont.setFontHeightInPoints((short) 12);
		headerStyle.setFont(headerFont);
		headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
		headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		headerStyle.setBorderBottom(BorderStyle.THIN);
		headerStyle.setBorderTop(BorderStyle.THIN);
		headerStyle.setBorderLeft(BorderStyle.THIN);
		headerStyle.setBorderRight(BorderStyle.THIN);

		// Tạo header (bỏ cột checkbox)
		Row headerRow = sheet.createRow(0);
		for (int col = 1; col < model.getColumnCount(); col++) {
			Cell cell = headerRow.createCell(col - 1);
			cell.setCellValue(model.getColumnName(col));
			cell.setCellStyle(headerStyle);
		}

		// Tạo style cho data
		CellStyle dataStyle = workbook.createCellStyle();
		dataStyle.setBorderBottom(BorderStyle.THIN);
		dataStyle.setBorderTop(BorderStyle.THIN);
		dataStyle.setBorderLeft(BorderStyle.THIN);
		dataStyle.setBorderRight(BorderStyle.THIN);

		// Ghi dữ liệu các dòng được chọn
		int excelRowNum = 1;
		for (int rowIndex : cacDong) {
			Row row = sheet.createRow(excelRowNum++);

			for (int col = 1; col < model.getColumnCount(); col++) {
				Cell cell = row.createCell(col - 1);
				Object value = model.getValueAt(rowIndex, col);

				if (value != null) {
					cell.setCellValue(value.toString());
				}
				cell.setCellStyle(dataStyle);
			}
		}

		// Auto-size columns
		for (int col = 0; col < model.getColumnCount() - 1; col++) {
			sheet.autoSizeColumn(col);
		}

		// Ghi file
		try (FileOutputStream fileOut = new FileOutputStream(file)) {
			workbook.write(fileOut);
		}

		workbook.close();
	}

	private void dangKySuKienXuatExcel() {
		view.getBtnXuatFile().addActionListener(e -> xuatExcelTuBang());
	}

	// ===================== ĐỔ DỮ LIỆU BẢNG =====================

	private void doDuLieuLenBang(List<Thuoc> ds) {
		DefaultTableModel model = view.getModelBang();
		model.setRowCount(0);

		for (Thuoc t : ds) {
			String tenNhom = "";
			if (t.getNhomThuoc() != null && t.getNhomThuoc().getTenNhomThuoc() != null) {
				tenNhom = t.getNhomThuoc().getTenNhomThuoc();
			}

			String viTriKeStr = "";
			if (t.getViTriKe() != null) {
				String hang = t.getViTriKe().getHang();
				String cot = t.getViTriKe().getCot();
				if (hang == null)
					hang = "";
				if (cot == null)
					cot = "";
				if (!hang.isEmpty() || !cot.isEmpty()) {
					viTriKeStr = "Hàng " + hang + " - Cột " + cot;
				}
			}

			String tenNSX = "";
			if (t.getNhaSanXuat() != null && t.getNhaSanXuat().getTenNhaSX() != null) {
				tenNSX = t.getNhaSanXuat().getTenNhaSX();
			}

			String tenDVT = "";
			if (t.getDonViTinh() != null && t.getDonViTinh().getTenDonViTinh() != null) {
				tenDVT = t.getDonViTinh().getTenDonViTinh();
			}

			String hanStr = "";
			if (t.getHanSuDung() != null) {
				LocalDate d = t.getHanSuDung();
				String dd = (d.getDayOfMonth() < 10 ? "0" + d.getDayOfMonth() : "" + d.getDayOfMonth());
				String MM = (d.getMonthValue() < 10 ? "0" + d.getMonthValue() : "" + d.getMonthValue());
				hanStr = dd + "/" + MM + "/" + d.getYear();
			}

			model.addRow(new Object[] { Boolean.FALSE, t.getMa(), tenNhom, viTriKeStr, t.getTenThuoc(), t.getHoatChat(),
					t.getHamLuong(), t.getDangBaoChe(), t.getQuyCachDongGoi(), t.getSoDangKy(), tenNSX, t.getSoLo(),
					hanStr, tenDVT, t.getSoLuong(), dinhDangTien(t.getGiaNhap()), dinhDangTien(t.getGiaBan()) });
		}
	}

	// ===================== TOGGLE CHECKBOX KHI CLICK DÒNG =====================
	/**
	 * Đăng ký sự kiện: click vào dòng bất kỳ (trừ cột checkbox) -> toggle checkbox
	 */
	public void dangKySuKienClickDongToggleCheckbox() {
		view.getTblThuoc().addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int row = view.getTblThuoc().rowAtPoint(e.getPoint());
				int col = view.getTblThuoc().columnAtPoint(e.getPoint());

				// Chỉ xử lý khi click vào dòng hợp lệ
				if (row >= 0) {
					// Nếu click vào cột checkbox (cột 0) -> để JTable tự xử lý
					if (col == 0) {
						return;
					}

					// Nếu click vào cột khác -> toggle checkbox
					DefaultTableModel model = view.getModelBang();
					Boolean currentValue = (Boolean) model.getValueAt(row, 0);
					boolean newValue = (currentValue == null || !currentValue);
					model.setValueAt(newValue, row, 0);
				}
			}
		});
	}
}
