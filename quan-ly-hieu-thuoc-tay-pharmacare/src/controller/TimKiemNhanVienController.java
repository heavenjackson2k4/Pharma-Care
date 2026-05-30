package controller;

import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingWorker;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import dao.NhanVienDAO;
import entity.NhanVien;
import gui.forms.TimKiemNhanVienForm;

public class TimKiemNhanVienController {

	private final TimKiemNhanVienForm view;
	private final NhanVienDAO nhanVienDAO;

	// Formatter kiểu dd/MM/yyyy cho LocalDate
	private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	public TimKiemNhanVienController(TimKiemNhanVienForm view) {
		this.view = view;
		this.nhanVienDAO = new NhanVienDAO();
		khoiTaoController();
	}

	private void khoiTaoController() {
		loadNhanVienToTable();
		dangKySuKienTimKiem();
		dangKySuKienXuatExcel();
		dangKySuKienSelectAll();
		dangKyDongBoHeaderCheckBox();
		dangKySuKienClickDong();
	}

	// Format LocalDate -> String
	private String fmt(LocalDate d) {
		return d == null ? "" : d.format(DF);
	}

	// =================================================================
	// LOAD DỮ LIỆU VÀO BẢNG
	// =================================================================
	public void loadNhanVienToTable() {
		new SwingWorker<List<NhanVien>, Void>() {
			@Override
			protected List<NhanVien> doInBackground() throws SQLException {
				return nhanVienDAO.layTatCaNhanVienChuaXoa();
			}

			@Override
			protected void done() {
				try {
					List<NhanVien> ds = get();
					DefaultTableModel model = view.getMoHinhBangNhanVien();
					model.setRowCount(0);

					for (NhanVien nv : ds) {
						model.addRow(new Object[] { Boolean.FALSE, // cột checkbox ban đầu false
								nv.getMa(), nv.getHoTen(), nv.getGioiTinh(), fmt(nv.getNgaySinh()), // <-- dùng fmt() đã
																									// fix
								nv.getSdt(), nv.getEmail(), nv.getDiaChi(), nv.getSoCMND(), ":" // cột hành động
						});
					}

					// reset trạng thái "chọn tất cả" trên header
					view.getChkSelectAllHeader().setSelected(false);

					TableRowSorter<DefaultTableModel> sorter = view.getSorter();
					if (sorter != null) {
						sorter.modelStructureChanged();
					}

				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
		}.execute();
	}

	// =================================================================
	// TÌM KIẾM / LỌC
	// =================================================================
	private void dangKySuKienTimKiem() {
		final JTextField txtTimKiem = view.getTxtTimKiem();

		// Placeholder focus in/out
		txtTimKiem.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				if (txtTimKiem.getText().equals("Nhập thông tin tìm kiếm...")) {
					txtTimKiem.setText("");
					txtTimKiem.setForeground(Color.BLACK);
				}
			}

			@Override
			public void focusLost(FocusEvent e) {
				if (txtTimKiem.getText().isEmpty()) {
					txtTimKiem.setForeground(Color.GRAY);
					txtTimKiem.setText("Nhập thông tin tìm kiếm...");
				}
			}
		});

		// Gõ realtime -> lọc
		txtTimKiem.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				locBangNhanVien();
			}
		});
	}

	private void locBangNhanVien() {
		JTextField txtTimKiem = view.getTxtTimKiem();
		TableRowSorter<DefaultTableModel> sorter = view.getSorter();

		String query = txtTimKiem.getText().trim();

		if (query.equals("Nhập thông tin tìm kiếm...") || query.isEmpty()) {
			sorter.setRowFilter(null);
			return;
		}

		try {
			// Tìm kiếm trên nhiều cột: Mã NV (1), Tên NV (2), SĐT (5), Email (6)
			RowFilter<DefaultTableModel, Object> filter = RowFilter.regexFilter("(?i)" + query, 1, 2, 5, 6);
			sorter.setRowFilter(filter);
		} catch (Exception e) {
			sorter.setRowFilter(null);
		}
	}

	// =================================================================
	// CHỌN / BỎ CHỌN TẤT CẢ HÀNG
	// =================================================================
	private void dangKySuKienSelectAll() {
		JCheckBox chkAll = view.getChkSelectAllHeader();
		DefaultTableModel model = view.getMoHinhBangNhanVien();

		// Khi click checkbox ở header:
		chkAll.addActionListener(e -> {
			boolean chonHet = chkAll.isSelected();
			for (int i = 0; i < model.getRowCount(); i++) {
				model.setValueAt(chonHet, i, 0); // cột 0 là checkbox Boolean
			}
		});
	}

	// =================================================================
	// XUẤT EXCEL
	// =================================================================
	public void xuatExcelTuBang() {
		try {
			JTable bangNhanVien = view.getBangNhanVien();
			DefaultTableModel model = view.getMoHinhBangNhanVien();

			// Kiểm tra xem có dòng nào được chọn không
			List<Integer> cacDongDuocChon = new ArrayList<>();
			for (int i = 0; i < model.getRowCount(); i++) {
				Object value = model.getValueAt(i, 0);
				if (value instanceof Boolean && (Boolean) value) {
					cacDongDuocChon.add(i);
				}
			}

			// KIỂM TRA CHƯA CHỌN DÒNG NÀO
			if (cacDongDuocChon.isEmpty()) {
				JOptionPane.showMessageDialog(view, "Bạn chưa chọn dòng nào để xuất file!", "Cảnh báo",
						JOptionPane.WARNING_MESSAGE);
				return; // Dừng lại, không xuất
			}

			// TRƯỜNG HỢP CHỌN TẤT CẢ DÒNG
			if (cacDongDuocChon.size() == model.getRowCount()) {
				// Xuất toàn bộ bảng
				utils.NhapXuatFileExcel.xuatBangRaExcel(view, bangNhanVien, "NhanVien");
				JOptionPane.showMessageDialog(view,
						"Đã xuất toàn bộ " + model.getRowCount() + " nhân viên ra file Excel!", "Thành công",
						JOptionPane.INFORMATION_MESSAGE);
			}
			// TRƯỜNG HỢP CHỌN MỘT SỐ DÒNG
			else {
				// Tạo bảng tạm chỉ chứa các dòng đã chọn
				DefaultTableModel modelTam = new DefaultTableModel();

				// Copy header (bỏ cột checkbox đầu tiên)
				for (int i = 1; i < model.getColumnCount(); i++) {
					modelTam.addColumn(model.getColumnName(i));
				}

				// Copy các dòng được chọn (bỏ cột checkbox)
				for (int rowIndex : cacDongDuocChon) {
					Object[] rowData = new Object[model.getColumnCount() - 1];
					for (int col = 1; col < model.getColumnCount(); col++) {
						rowData[col - 1] = model.getValueAt(rowIndex, col);
					}
					modelTam.addRow(rowData);
				}

				// Tạo JTable tạm để xuất
				JTable bangTam = new JTable(modelTam);

				// Copy style từ bảng gốc
				bangTam.setFont(bangNhanVien.getFont());
				bangTam.setRowHeight(bangNhanVien.getRowHeight());
				bangTam.getTableHeader().setFont(bangNhanVien.getTableHeader().getFont());

				// Xuất bảng tạm
				utils.NhapXuatFileExcel.xuatBangRaExcel(view, bangTam, "NhanVien");

				JOptionPane.showMessageDialog(view,
						"Đã xuất " + cacDongDuocChon.size() + " nhân viên được chọn ra file Excel!", "Thành công",
						JOptionPane.INFORMATION_MESSAGE);
			}

		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(view, "Xuất Excel thất bại: " + ex.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void dangKySuKienXuatExcel() {
		view.getBtnXuatFile().addActionListener(e -> xuatExcelTuBang());
	}

	// =================================================================
	// ĐỒNG BỘ LẠI TRẠNG THÁI CHECKBOX HEADER
	// =================================================================
	private void dangKyDongBoHeaderCheckBox() {
		final DefaultTableModel model = view.getMoHinhBangNhanVien();
		final JCheckBox chkAll = view.getChkSelectAllHeader();

		// Lắng nghe mỗi khi người dùng tick thủ công từng dòng
		model.addTableModelListener(new TableModelListener() {
			@Override
			public void tableChanged(TableModelEvent e) {
				// chỉ quan tâm thay đổi cột 0 (checkbox) hoặc thay đổi dữ liệu kéo theo
				if (e.getColumn() == 0 || e.getColumn() == TableModelEvent.ALL_COLUMNS) {
					dongBoTrangThaiHeader();
				}
			}

			private void dongBoTrangThaiHeader() {
				int rowCount = model.getRowCount();
				if (rowCount == 0) {
					chkAll.setSelected(false);
					return;
				}

				boolean allSelected = true;
				for (int i = 0; i < rowCount; i++) {
					Object val = model.getValueAt(i, 0);
					boolean checked = (val instanceof Boolean) ? (Boolean) val : false;
					if (!checked) {
						allSelected = false;
						break;
					}
				}

				// cập nhật header checkbox mà không kích hoạt vòng lặp vô hạn
				chkAll.removeActionListener(chkAll.getActionListeners()[0]);
				chkAll.setSelected(allSelected);
				// đăng ký lại listener sau khi setSelected
				chkAll.addActionListener(e -> {
					boolean chonHet = chkAll.isSelected();
					for (int i = 0; i < model.getRowCount(); i++) {
						model.setValueAt(chonHet, i, 0);
					}
				});
			}
		});
	}
	
	// =================================================================
	// CLICK DÒNG ĐỂ TOGGLE CHECKBOX
	// =================================================================
	private void dangKySuKienClickDong() {
		JTable bangNhanVien = view.getBangNhanVien();
		DefaultTableModel model = view.getMoHinhBangNhanVien();
		
		bangNhanVien.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				int row = bangNhanVien.rowAtPoint(e.getPoint());
				int col = bangNhanVien.columnAtPoint(e.getPoint());
				
				// Chỉ xử lý khi click vào dòng hợp lệ
				if (row >= 0) {
					// Nếu click vào cột checkbox (cột 0), để JTable xử lý mặc định
					if (col == 0) {
						return; // Không làm gì, để checkbox tự toggle
					}
					
					// Nếu click vào cột khác -> toggle checkbox của dòng đó
					Boolean currentValue = (Boolean) model.getValueAt(row, 0);
					boolean newValue = (currentValue == null || !currentValue);
					model.setValueAt(newValue, row, 0);
				}
			}
		});
	}
}
