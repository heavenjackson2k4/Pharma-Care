package controller;

import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import dao.HoaDonDAO;
import entity.HoaDon;
import gui.forms.TimKiemHoaDonForm;

/**
 * Controller cho màn Tìm kiếm hóa đơn
 */
public class TimKiemHoaDonController {

	private final TimKiemHoaDonForm view;
	private final HoaDonDAO hoaDonDAO;
	private final TableRowSorter<DefaultTableModel> sorter;

	private final DecimalFormat dfTien = new DecimalFormat("#,###");
	private final SimpleDateFormat sdfNgay = new SimpleDateFormat("HH:mm dd/MM/yyyy");

	public TimKiemHoaDonController(TimKiemHoaDonForm view) {
		this.view = view;
		this.hoaDonDAO = new HoaDonDAO();

		// sorter để lọc realtime tại chỗ
		this.sorter = new TableRowSorter<>(view.getMoHinhBangHD());
		view.getBangHoaDon().setRowSorter(this.sorter);

		// khởi tạo
		loadTatCaHoaDonToTable();

		dangKySuKienSearchText();
		ganSuKienLoc();
		ganSuKienLamMoi(); // <-- gắn listener cho nút làm mới
	}

	// ===================== LOAD FULL =====================

	private void loadTatCaHoaDonToTable() {
		if (hoaDonDAO == null)
			return;
		List<HoaDon> ds = hoaDonDAO.layTatCaHoaDon();
		doDuLieuLenBang(ds);
		sorter.setRowFilter(null);
	}

	// ===================== SEARCH REALTIME =====================

	private void dangKySuKienSearchText() {
		final JTextField txt = view.getTxtTimKiem();

		// Xử lý placeholder
		txt.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				if (txt.getText().equals("Nhập mã hóa đơn, khách hàng, nhân viên bán hàng")) {
					txt.setText("");
					txt.setForeground(Color.BLACK);
				}
			}

			@Override
			public void focusLost(FocusEvent e) {
				if (txt.getText().trim().isEmpty()) {
					txt.setText("Nhập mã hóa đơn, khách hàng, nhân viên bán hàng");
					txt.setForeground(Color.GRAY);
				}
			}
		});

		txt.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				locHoaDonTheoTuKhoaCucBo();
			}
		});
	}

	private void locHoaDonTheoTuKhoaCucBo() {
		String keyword = view.getTxtTimKiem().getText().trim();

		// Bỏ qua placeholder
		if (keyword.isEmpty() || keyword.equals("Nhập mã hóa đơn, khách hàng, nhân viên bán hàng")) {
			sorter.setRowFilter(null);
			return;
		}

		try {
			sorter.setRowFilter(RowFilter.regexFilter("(?i)" + keyword, 1, // mã hóa đơn
					2, // khách hàng
					3, // số điện thoại
					4 // nhân viên bán hàng
			));
		} catch (Exception ex) {
			sorter.setRowFilter(null);
		}
	}

	// ===================== LỌC NÂNG CAO (trạng thái + ngày) =====================

	private void ganSuKienLoc() {
		// Lọc khi thay đổi trạng thái
		view.getCboTrangThai().addActionListener(e -> thucHienLocNangCao());

		// Lọc khi thay đổi ngày
		view.getDateFrom().addPropertyChangeListener("date", e -> thucHienLocNangCao());
		view.getDateTo().addPropertyChangeListener("date", e -> thucHienLocNangCao());
	}

	private void thucHienLocNangCao() {
		if (hoaDonDAO == null)
			return;

		// Lấy từ khóa từ ô search (nếu có)
		String tuKhoa = view.getTxtTimKiem().getText().trim();
		if (tuKhoa.equals("Nhập mã hóa đơn, khách hàng, nhân viên bán hàng")) {
			tuKhoa = null;
		}

		// Trạng thái
		String trangThai = (String) view.getCboTrangThai().getSelectedItem();
		if (trangThai != null && trangThai.equals("Tất cả trạng thái")) {
			trangThai = null;
		}

		// Khoảng ngày
		Date dateFromPicked = view.getDateFrom().getDate();
		LocalDate ngayTu = null;
		if (dateFromPicked != null) {
			ngayTu = dateFromPicked.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		}

		Date dateToPicked = view.getDateTo().getDate();
		LocalDate ngayDen = null;
		if (dateToPicked != null) {
			ngayDen = dateToPicked.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		}

		// Gọi DAO lọc theo DB
		List<HoaDon> ketQua = hoaDonDAO.timKiemHoaDon(tuKhoa, trangThai, ngayTu, ngayDen);

		doDuLieuLenBang(ketQua);

		// Tắt filter cục bộ
		sorter.setRowFilter(null);
	}

	// ===================== LÀM MỚI =====================

	private void ganSuKienLamMoi() {
		// Gắn action cho nút làm mới từ view
		if (view.getBtnLamMoi() != null) {
			view.getBtnLamMoi().addActionListener(e -> lamMoiDuLieu());
		}
	}

	public void lamMoiDuLieu() {
		// 1. Reset ô tìm kiếm về placeholder
		view.getTxtTimKiem().setText("Nhập mã hóa đơn, khách hàng, nhân viên bán hàng");
		view.getTxtTimKiem().setForeground(Color.GRAY);

		// 2. Reset combo trạng thái về index 0 ("Tất cả trạng thái")
		if (view.getCboTrangThai().getItemCount() > 0) {
			view.getCboTrangThai().setSelectedIndex(0);
		}

		// 3. Clear 2 ô ngày
		view.getDateFrom().setDate(null);
		view.getDateTo().setDate(null);

		// 4. Bỏ mọi filter RowSorter
		sorter.setRowFilter(null);

		// 5. Load lại toàn bộ danh sách full từ DB
		loadTatCaHoaDonToTable();

		// 6. Ẩn panel chi tiết hóa đơn nếu đang mở (vì đã "làm mới")
		if (view.getPnlChiTietHoaDon() != null) {
			view.getPnlChiTietHoaDon().setVisible(false);
		}
		if (view.getPnlBaoNoiDungChinh() != null) {
			view.getPnlBaoNoiDungChinh().revalidate();
			view.getPnlBaoNoiDungChinh().repaint();
		}
	}

	// ===================== ĐỔ DỮ LIỆU BẢNG =====================

	private void doDuLieuLenBang(List<HoaDon> ds) {
		DefaultTableModel model = view.getMoHinhBangHD();
		model.setRowCount(0);

		for (HoaDon hd : ds) {
			// Mã hóa đơn
			String maHD = hd.getMa();

			// Khách hàng
			String tenKH = "";
			if (hd.getKhachHang() != null && hd.getKhachHang().getHoTen() != null) {
				tenKH = hd.getKhachHang().getHoTen();
			}

			// Số điện thoại khách hàng
			String sdtKH = "";
			if (hd.getKhachHang() != null && hd.getKhachHang().getSdt() != null) {
				sdtKH = hd.getKhachHang().getSdt();
			}

			// Nhân viên bán hàng
			String tenNV = "";
			if (hd.getNhanVien() != null && hd.getNhanVien().getHoTen() != null) {
				tenNV = hd.getNhanVien().getHoTen();
			}

			// Ngày lập hóa đơn
			String ngayLap = "";
			if (hd.getThoiGianLap() != null) {
				Date date = Date.from(hd.getThoiGianLap().atZone(ZoneId.systemDefault()).toInstant());
				ngayLap = sdfNgay.format(date);
			}

			double khachCanTra = hd.getTienKhachTra(); // Tiền khách đã trả
			String giaTriPhieu = dfTien.format(khachCanTra) + " đ";

			// Phương thức thanh toán
			String phuongThuc = hd.getPhuongThucThanhToan() != null ? hd.getPhuongThucThanhToan() : "";

			// Trạng thái
			String trangThai = hd.getTrangThai() != null ? hd.getTrangThai() : "";

			model.addRow(new Object[] { Boolean.FALSE, // 0 checkbox
					maHD, // 1 Mã hóa đơn
					tenKH, // 2 Khách hàng
					sdtKH, // 3 Số điện thoại
					tenNV, // 4 Nhân viên bán hàng
					ngayLap, // 5 Ngày lập hóa đơn
					giaTriPhieu, // 6 Giá trị phiếu
					phuongThuc, // 7 Phương thức
					trangThai, // 8 Trạng thái
			});
		}
	}

	// ===================== GETTERS =====================

	public HoaDonDAO getHoaDonDAO() {
		return hoaDonDAO;
	}
}
