package gui.forms;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import com.toedter.calendar.JDateChooser;

import controller.LichSuPhieuHuyController;
import dao.PhieuHuyThuocDAO;
import entity.ChiTietPhieuHuyThuoc;
import entity.PhieuHuyThuoc;
import utils.MauGiaoDien;
import utils.TaiIconSVG;
import utils.XuatPhieuHuyThuocPDF;

public class LichSuPhieuHuyForm extends JPanel {
	private static final long serialVersionUID = 1L;

	// ====== THUỘC TÍNH CHÍNH ======
	private JTable bangPhieuHuy;
	private DefaultTableModel moHinhBangPhieuHuy;

	private JTextField txtTimKiem;
	private JDateChooser dateFrom;
	private JDateChooser dateTo;

	// nút làm mới để controller gán sự kiện
	private JButton btnLamMoi;

	// Khối bao toàn bộ phần danh sách + chi tiết
	private JPanel pnlBaoNoiDungChinh;

	// Panel chi tiết phiếu hủy inline (ẩn/hiện khi double click)
	private JPanel pnlChiTietPhieuHuy;

	// Panel dọc chứa bảng + panel chi tiết (được đặt trong JScrollPane)
	private JPanel pnlDanhSachVaChiTiet;

	// ==== Controller=====
	private LichSuPhieuHuyController controller;

	// định dạng tiền/ ngày cho phần chi tiết (nếu cần)
	private final DecimalFormat dfTien = new DecimalFormat("#,###");
	private final SimpleDateFormat sdfNgayGio = new SimpleDateFormat("HH:mm dd/MM/yyyy");
	private final SimpleDateFormat sdfNgay = new SimpleDateFormat("dd/MM/yyyy");

	// Lưu mã phiếu hủy hiện tại đang xem chi tiết
	private String maPhieuHuyHienTai = null;

	public LichSuPhieuHuyForm() {
		khoiTaoGiaoDien();

		try {
			controller = new LichSuPhieuHuyController(this);
		} catch (Exception e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "Lỗi khởi tạo controller Lịch sử phiếu hủy: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	// =========================================================================
	// ============= KHỞI TẠO GIAO DIỆN TỔNG ===================================
	// =========================================================================
	private void khoiTaoGiaoDien() {
		setLayout(new BorderLayout(10, 10));
		setBackground(new Color(249, 250, 251));
		setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
		setPreferredSize(new Dimension(1920, 1080));

		JPanel pnlGoc = new JPanel();
		pnlGoc.setLayout(new BoxLayout(pnlGoc, BoxLayout.Y_AXIS));
		pnlGoc.setBackground(new Color(249, 250, 251));

		pnlGoc.add(taoThanhCongCuTimKiem());
		pnlGoc.add(taoKhuVucBangVaChiTiet());

		add(pnlGoc, BorderLayout.CENTER);
	}

	// =========================================================================
	// ============= THANH TÌM KIẾM / KHOẢNG NGÀY ==============================
	// =========================================================================
	private JPanel taoThanhCongCuTimKiem() {
		JPanel pnl = new JPanel(new BorderLayout());
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setPreferredSize(new Dimension(1780, 70));
		pnl.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN),
				new EmptyBorder(10, 20, 10, 20)));

		// Trái: ô tìm kiếm + khoảng ngày + làm mới
		JPanel benTrai = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		benTrai.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JLabel lblIconTim = new JLabel(TaiIconSVG.taiIconSVG("/icons/tim_kiem.svg", 20, 20, MauGiaoDien.MAU_CHU_CHINH));

		txtTimKiem = new JTextField("Nhập mã phiếu hủy, nhân viên, lý do, địa điểm");
		txtTimKiem.setPreferredSize(new Dimension(600, 35));
		txtTimKiem.setForeground(Color.GRAY);
		txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtTimKiem.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN),
				new EmptyBorder(5, 8, 5, 8)));

		dateFrom = new JDateChooser();
		dateFrom.setPreferredSize(new Dimension(140, 35));
		dateFrom.setDateFormatString("dd/MM/yyyy");
		dateFrom.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		dateFrom.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN));

		JLabel lblGachNoi = new JLabel("-");
		lblGachNoi.setFont(new Font("Segoe UI", Font.BOLD, 16));

		dateTo = new JDateChooser();
		dateTo.setPreferredSize(new Dimension(140, 35));
		dateTo.setDateFormatString("dd/MM/yyyy");
		dateTo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		dateTo.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN));

		btnLamMoi = new JButton(TaiIconSVG.taiIconSVG("/icons/cap_nhat.svg", 20, 20, MauGiaoDien.MAU_CHU_CHINH));
		btnLamMoi.setPreferredSize(new Dimension(35, 35));
		btnLamMoi.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btnLamMoi.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN));
		btnLamMoi.setFocusPainted(false);
		btnLamMoi.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnLamMoi.setToolTipText("Làm mới");

		benTrai.add(lblIconTim);
		benTrai.add(txtTimKiem);
		benTrai.add(dateFrom);
		benTrai.add(lblGachNoi);
		benTrai.add(dateTo);
		benTrai.add(btnLamMoi);

		pnl.add(benTrai, BorderLayout.WEST);

		return pnl;
	}

	// =========================================================================
	// ============= KHỐI DANH SÁCH + CHI TIẾT ================================
	// =========================================================================
	private JPanel taoKhuVucBangVaChiTiet() {
		pnlBaoNoiDungChinh = new JPanel(new BorderLayout());
		pnlBaoNoiDungChinh.setBackground(Color.WHITE);
		pnlBaoNoiDungChinh.setPreferredSize(new Dimension(1780, 650));
		pnlBaoNoiDungChinh.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN), new EmptyBorder(10, 10, 10, 10)));

		// 1. Bảng phiếu hủy
		JScrollPane cuonBangPhieuHuy = taoBangPhieuHuy();

		// 2. Panel chi tiết phiếu hủy (ẩn lúc đầu)
		pnlChiTietPhieuHuy = taoPanelChiTietPhieuHuyRong();
		pnlChiTietPhieuHuy.setVisible(false);

		// 3. Dàn dọc
		pnlDanhSachVaChiTiet = new JPanel();
		pnlDanhSachVaChiTiet.setLayout(new BoxLayout(pnlDanhSachVaChiTiet, BoxLayout.Y_AXIS));
		pnlDanhSachVaChiTiet.setBackground(Color.WHITE);

		cuonBangPhieuHuy.setAlignmentX(Component.LEFT_ALIGNMENT);
		pnlChiTietPhieuHuy.setAlignmentX(Component.LEFT_ALIGNMENT);

		pnlDanhSachVaChiTiet.add(cuonBangPhieuHuy);
		pnlDanhSachVaChiTiet.add(Box.createVerticalStrut(10));
		pnlDanhSachVaChiTiet.add(pnlChiTietPhieuHuy);

		// 4. Scroll cho toàn bộ
		JScrollPane cuonDanhSachVaChiTiet = new JScrollPane(pnlDanhSachVaChiTiet,
				JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		cuonDanhSachVaChiTiet.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN));
		cuonDanhSachVaChiTiet.getViewport().setBackground(Color.WHITE);

		pnlBaoNoiDungChinh.add(cuonDanhSachVaChiTiet, BorderLayout.CENTER);

		return pnlBaoNoiDungChinh;
	}

	// =========================================================================
	// ============= BẢNG PHIẾU HỦY ===========================================
	// =========================================================================
	private JScrollPane taoBangPhieuHuy() {
		// Cấu trúc cột match với controller
		String[] tieuDeCot = { "#", // 0: STT
				"Mã phiếu hủy", // 1
				"Nhân viên hủy", // 2
				"Thời gian lập", // 3
				"Giá trị hủy", // 4
				"Phương thức", // 5
				"Địa điểm", // 6
				"Ngày duyệt" // 7
		};

		moHinhBangPhieuHuy = new DefaultTableModel(tieuDeCot, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false; // không cho phép sửa bất kỳ cột nào
			}
		};

		bangPhieuHuy = new JTable(moHinhBangPhieuHuy);
		bangPhieuHuy.setRowHeight(50);
		bangPhieuHuy.setFont(new Font("Arial", Font.PLAIN, 13));
		bangPhieuHuy.setGridColor(new Color(230, 230, 230));
		bangPhieuHuy.setShowGrid(true);
		bangPhieuHuy.setIntercellSpacing(new Dimension(1, 1));
		bangPhieuHuy.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

		JTableHeader header = bangPhieuHuy.getTableHeader();
		header.setFont(new Font("Arial", Font.BOLD, 13));
		header.setBackground(MauGiaoDien.MAU_CHINH);
		header.setForeground(Color.WHITE);
		header.setPreferredSize(new Dimension(0, 45));
		header.setReorderingAllowed(false);
		header.setOpaque(true);

		int[] doRongCot = { 50, // STT
				150, // mã
				200, // nhân viên
				180, // thời gian lập
				150, // giá trị
				150, // phương thức
				200, // địa điểm
				150 // ngày duyệt
		};

		TableColumnModel colModel = bangPhieuHuy.getColumnModel();
		for (int i = 0; i < doRongCot.length; i++) {
			TableColumn col = colModel.getColumn(i);
			col.setPreferredWidth(doRongCot[i]);
		}

		// căn giữa cho 1 số cột
		DefaultTableCellRenderer canGiua = new DefaultTableCellRenderer();
		canGiua.setHorizontalAlignment(JLabel.CENTER);

		colModel.getColumn(0).setCellRenderer(canGiua); // STT
		colModel.getColumn(1).setCellRenderer(canGiua); // mã
		colModel.getColumn(3).setCellRenderer(canGiua); // thời gian lập
		colModel.getColumn(4).setCellRenderer(canGiua); // giá trị
		colModel.getColumn(5).setCellRenderer(canGiua); // phương thức
		colModel.getColumn(7).setCellRenderer(canGiua); // ngày duyệt

		// renderer ô thường
		DefaultTableCellRenderer oRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {

				JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
						column);
				lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
				lbl.setOpaque(true);

				if (isSelected) {
					lbl.setBackground(new Color(232, 240, 254));
					lbl.setForeground(Color.BLACK);
				} else {
					lbl.setBackground(Color.WHITE);
					lbl.setForeground(Color.BLACK);
				}
				return lbl;
			}
		};

		for (int i = 0; i < colModel.getColumnCount(); i++) {
		    colModel.getColumn(i).setCellRenderer(oRenderer);
		}

		// header text renderer
		DefaultTableCellRenderer headerTextRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {

				JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
						column);
				lbl.setOpaque(true);
				lbl.setBackground(MauGiaoDien.MAU_CHINH);
				lbl.setForeground(Color.WHITE);
				lbl.setFont(new Font("Arial", Font.BOLD, 13));
				lbl.setHorizontalAlignment(JLabel.LEFT);
				lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
				return lbl;
			}
		};
		
		for (int i = 0; i < colModel.getColumnCount(); i++) {
		    colModel.getColumn(i).setHeaderRenderer(headerTextRenderer);
		}

		bangPhieuHuy.setSelectionBackground(new Color(232, 240, 254));
		bangPhieuHuy.setSelectionForeground(Color.BLACK);

		// Double click -> show chi tiết
		bangPhieuHuy.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					int viewRow = bangPhieuHuy.getSelectedRow();
					if (viewRow >= 0) {
						int modelRow = bangPhieuHuy.convertRowIndexToModel(viewRow);
						capNhatNoiDungChiTietPhieuHuy(modelRow);

						SwingUtilities.invokeLater(() -> {
							pnlChiTietPhieuHuy.scrollRectToVisible(
									new Rectangle(0, 0, pnlChiTietPhieuHuy.getWidth(), pnlChiTietPhieuHuy.getHeight()));
						});
					}
				}
			}
		});

		JScrollPane cuonBang = new JScrollPane(bangPhieuHuy, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
				JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		cuonBang.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN));
		cuonBang.getViewport().setBackground(Color.WHITE);

		cuonBang.setPreferredSize(new Dimension(0, 260));

		return cuonBang;
	}

	// =========================================================================
	// ============= PANEL CHI TIẾT PHIẾU HỦY (INLINE) =========================
	// =========================================================================
	private JPanel taoPanelChiTietPhieuHuyRong() {
		JPanel wrapper = new JPanel(new BorderLayout());
		wrapper.setBackground(Color.WHITE);

		JPanel pnlNoiDungChinh = new JPanel(new BorderLayout(10, 10));
		pnlNoiDungChinh.setBackground(Color.WHITE);
		pnlNoiDungChinh.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN), new EmptyBorder(12, 16, 12, 16)));

		// ===== HEADER PHIẾU HỦY =====
		JPanel pnlHeader = new JPanel(new BorderLayout());
		pnlHeader.setBackground(Color.WHITE);

		JLabel lblTrangThai = new JLabel("Chưa duyệt");
		lblTrangThai.setOpaque(true);
		lblTrangThai.setBackground(new Color(255, 240, 200));
		lblTrangThai.setForeground(new Color(160, 90, 0));
		lblTrangThai.setFont(new Font("Segoe UI", Font.BOLD, 11));
		lblTrangThai.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(160, 90, 0), 1), new EmptyBorder(3, 10, 3, 10)));

		JPanel pnlBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		pnlBadge.setBackground(Color.WHITE);
		pnlBadge.add(lblTrangThai);

		JLabel lblTieuDe = new JLabel("PHIẾU HỦY THUỐC");
		lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 15));
		lblTieuDe.setHorizontalAlignment(SwingConstants.CENTER);

		JLabel lblSoPhieu = new JLabel("Số: PHY0000001");
		lblSoPhieu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblSoPhieu.setHorizontalAlignment(SwingConstants.CENTER);

		JPanel pnlTieuDe = new JPanel();
		pnlTieuDe.setLayout(new BoxLayout(pnlTieuDe, BoxLayout.Y_AXIS));
		pnlTieuDe.setBackground(Color.WHITE);
		lblTieuDe.setAlignmentX(Component.CENTER_ALIGNMENT);
		lblSoPhieu.setAlignmentX(Component.CENTER_ALIGNMENT);
		pnlTieuDe.add(lblTieuDe);
		pnlTieuDe.add(Box.createVerticalStrut(5));
		pnlTieuDe.add(lblSoPhieu);

		pnlHeader.add(pnlBadge, BorderLayout.NORTH);
		pnlHeader.add(pnlTieuDe, BorderLayout.CENTER);

		// ===== THÔNG TIN 2x3 =====
		JPanel pnlThongTin = new JPanel(new GridLayout(3, 2, 20, 6));
		pnlThongTin.setBackground(Color.WHITE);
		pnlThongTin.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

		JLabel lblNgayLapValue = new JLabel("");
		JLabel lblNhanVienValue = new JLabel("");
		JLabel lblDiaDiemValue = new JLabel("");
		JLabel lblPhuongThucValue = new JLabel("");
		JLabel lblLyDoHuyValue = new JLabel("");
		JLabel lblNgayDuyetValue = new JLabel("");

		pnlThongTin.add(taoKhoiThongTin("Ngày lập:", lblNgayLapValue));
		pnlThongTin.add(taoKhoiThongTin("Nhân viên hủy:", lblNhanVienValue));
		pnlThongTin.add(taoKhoiThongTin("Địa điểm:", lblDiaDiemValue));
		pnlThongTin.add(taoKhoiThongTin("Phương thức:", lblPhuongThucValue));
		pnlThongTin.add(taoKhoiThongTin("Lý do hủy:", lblLyDoHuyValue));
		pnlThongTin.add(taoKhoiThongTin("Ngày duyệt:", lblNgayDuyetValue));

		// ===== BẢNG CHI TIẾT THUỐC HỦY =====
		String[] tieuDeCT = { "Tên thuốc", "Đơn vị tính", "Số lô", "Số lượng", "Đơn giá", "Thành tiền" };

		DefaultTableModel moHinhChiTiet = new DefaultTableModel(tieuDeCT, 0) {
			private static final long serialVersionUID = 1L;
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		JTable bangChiTiet = new JTable(moHinhChiTiet);
		bangChiTiet.setRowHeight(24);
		bangChiTiet.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		bangChiTiet.setGridColor(new Color(230, 230, 230));
		JTableHeader headerChiTiet = bangChiTiet.getTableHeader();
		headerChiTiet.setBackground(MauGiaoDien.MAU_CHINH);
		headerChiTiet.setForeground(Color.WHITE);
		headerChiTiet.setFont(new Font("Segoe UI", Font.BOLD, 12));
		headerChiTiet.setPreferredSize(new Dimension(0, 35));

		// header renderer
		DefaultTableCellRenderer headerRendererChiTiet = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {

				JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
						column);

				lbl.setOpaque(true);
				lbl.setBackground(MauGiaoDien.MAU_CHINH);
				lbl.setForeground(Color.WHITE);
				lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
				lbl.setHorizontalAlignment(JLabel.CENTER);
				lbl.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

				return lbl;
			}
		};

		TableColumnModel colModelChiTiet = bangChiTiet.getColumnModel();
		for (int i = 0; i < colModelChiTiet.getColumnCount(); i++) {
			colModelChiTiet.getColumn(i).setHeaderRenderer(headerRendererChiTiet);
		}

		// cell renderer
		DefaultTableCellRenderer cellRendererChiTiet = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {

				JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
						column);

				lbl.setOpaque(true);
				lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

				if (isSelected) {
					lbl.setBackground(new Color(232, 240, 254));
					lbl.setForeground(Color.BLACK);
				} else {
					lbl.setBackground(Color.WHITE);
					lbl.setForeground(Color.BLACK);
				}

				return lbl;
			}
		};

		DefaultTableCellRenderer cellRendererCenter = new DefaultTableCellRenderer();
		cellRendererCenter.setHorizontalAlignment(JLabel.CENTER);

		for (int i = 0; i < colModelChiTiet.getColumnCount(); i++) {
			if (i == 1 || i == 3 || i == 4 || i == 5) {
				colModelChiTiet.getColumn(i).setCellRenderer(cellRendererCenter);
			} else {
				colModelChiTiet.getColumn(i).setCellRenderer(cellRendererChiTiet);
			}
		}

		JScrollPane cuonBangChiTiet = new JScrollPane(bangChiTiet);
		cuonBangChiTiet.setPreferredSize(new Dimension(850, 120));

		// ===== TỔNG GIÁ TRỊ HỦY =====
		JPanel pnlTongTien = new JPanel();
		pnlTongTien.setLayout(new BoxLayout(pnlTongTien, BoxLayout.Y_AXIS));
		pnlTongTien.setBackground(Color.WHITE);
		pnlTongTien.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

		JLabel lblTongGiaTriValue = new JLabel("0");

		pnlTongTien.add(taoDongTien("Tổng giá trị hủy:", lblTongGiaTriValue, true));

		// ===== NÚT HÀNH ĐỘNG =====
		JPanel pnlHanhDong = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
		pnlHanhDong.setBackground(Color.WHITE);

		JButton btnInPhieu = new JButton("In phiếu hủy");
		btnInPhieu.setPreferredSize(new Dimension(120, 32));
		btnInPhieu.setBackground(MauGiaoDien.MAU_CHINH);
		btnInPhieu.setForeground(Color.WHITE);
		btnInPhieu.setFont(new Font("Segoe UI", Font.BOLD, 12));
		btnInPhieu.setFocusPainted(false);
		btnInPhieu.setBorderPainted(false);
		btnInPhieu.setOpaque(true);
		btnInPhieu.setCursor(new Cursor(Cursor.HAND_CURSOR));

		btnInPhieu.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				btnInPhieu.setBackground(MauGiaoDien.MAU_CHINH.brighter());
			}

			@Override
			public void mouseExited(MouseEvent e) {
				btnInPhieu.setBackground(MauGiaoDien.MAU_CHINH);
			}

			@Override
			public void mousePressed(MouseEvent e) {
				btnInPhieu.setBackground(MauGiaoDien.MAU_CHINH.darker());
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				btnInPhieu.setBackground(MauGiaoDien.MAU_CHINH.brighter());
			}
		});

		// Xử lý sự kiện in phiếu
		btnInPhieu.addActionListener(ev -> xuatPhieuHuyPDF());

		JButton btnThoatChiTiet = new JButton("Thoát");
		btnThoatChiTiet.setPreferredSize(new Dimension(120, 32));
		btnThoatChiTiet.setBackground(Color.WHITE);
		btnThoatChiTiet.setForeground(Color.DARK_GRAY);
		btnThoatChiTiet.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		btnThoatChiTiet.setFocusPainted(false);
		btnThoatChiTiet.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN));
		btnThoatChiTiet.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnThoatChiTiet.addActionListener(ev -> {
			pnlChiTietPhieuHuy.setVisible(false);
			maPhieuHuyHienTai = null;
			pnlBaoNoiDungChinh.revalidate();
			pnlBaoNoiDungChinh.repaint();
		});

		pnlHanhDong.add(btnInPhieu);
		pnlHanhDong.add(btnThoatChiTiet);

		// ===== GHÉP NỘI DUNG CHI TIẾT =====
		JPanel pnlNoiDungStack = new JPanel();
		pnlNoiDungStack.setLayout(new BoxLayout(pnlNoiDungStack, BoxLayout.Y_AXIS));
		pnlNoiDungStack.setBackground(Color.WHITE);

		pnlNoiDungStack.add(pnlThongTin);
		pnlNoiDungStack.add(cuonBangChiTiet);
		pnlNoiDungStack.add(pnlTongTien);

		pnlNoiDungChinh.add(pnlHeader, BorderLayout.NORTH);
		pnlNoiDungChinh.add(pnlNoiDungStack, BorderLayout.CENTER);
		pnlNoiDungChinh.add(pnlHanhDong, BorderLayout.SOUTH);

		wrapper.add(pnlNoiDungChinh, BorderLayout.CENTER);

		// Lưu tham chiếu vào clientProperty để cập nhật khi double click
		wrapper.putClientProperty("lblTrangThai", lblTrangThai);
		wrapper.putClientProperty("lblSoPhieu", lblSoPhieu);

		wrapper.putClientProperty("lblNgayLapValue", lblNgayLapValue);
		wrapper.putClientProperty("lblNhanVienValue", lblNhanVienValue);
		wrapper.putClientProperty("lblDiaDiemValue", lblDiaDiemValue);
		wrapper.putClientProperty("lblPhuongThucValue", lblPhuongThucValue);
		wrapper.putClientProperty("lblLyDoHuyValue", lblLyDoHuyValue);
		wrapper.putClientProperty("lblNgayDuyetValue", lblNgayDuyetValue);

		wrapper.putClientProperty("bangChiTiet", bangChiTiet);
		wrapper.putClientProperty("lblTongGiaTriValue", lblTongGiaTriValue);

		return wrapper;
	}

	// =========================================================================
	// ============= XUẤT PHIẾU HỦY PDF =======================================
	// =========================================================================
	private void xuatPhieuHuyPDF() {
		if (maPhieuHuyHienTai == null || maPhieuHuyHienTai.isEmpty()) {
			JOptionPane.showMessageDialog(
					this,
					"Vui lòng chọn một phiếu hủy để xuất!",
					"Thông báo",
					JOptionPane.WARNING_MESSAGE
			);
			return;
		}

		try {
			// Lấy thông tin phiếu hủy và chi tiết
			PhieuHuyThuocDAO dao = controller.getPhieuHuyThuocDAO();
			PhieuHuyThuoc phieuHuy = dao.layPhieuHuyTheoMa(maPhieuHuyHienTai);
			java.util.List<ChiTietPhieuHuyThuoc> dsChiTiet = dao.layChiTietPhieuHuyTheoMa(maPhieuHuyHienTai);

			if (phieuHuy == null) {
				JOptionPane.showMessageDialog(
						this,
						"Không tìm thấy thông tin phiếu hủy!",
						"Lỗi",
						JOptionPane.ERROR_MESSAGE
				);
				return;
			}

			// Hiển thị hộp thoại chọn nơi lưu file
			JFileChooser fileChooser = new JFileChooser();
			fileChooser.setDialogTitle("Lưu phiếu hủy PDF");
			
			// Đặt tên file mặc định
			String tenFileMacDinh = phieuHuy.getMa() + ".pdf";
			fileChooser.setSelectedFile(new File(tenFileMacDinh));
			
			// Chỉ cho phép chọn file PDF
			FileNameExtensionFilter filter = new FileNameExtensionFilter("PDF Files", "pdf");
			fileChooser.setFileFilter(filter);

			int userSelection = fileChooser.showSaveDialog(this);

			if (userSelection == JFileChooser.APPROVE_OPTION) {
				File fileToSave = fileChooser.getSelectedFile();
				
				// Đảm bảo file có đuôi .pdf
				if (!fileToSave.getName().toLowerCase().endsWith(".pdf")) {
					fileToSave = new File(fileToSave.getAbsolutePath() + ".pdf");
				}

				// Kiểm tra nếu file đã tồn tại
				if (fileToSave.exists()) {
					int confirm = JOptionPane.showConfirmDialog(
							this,
							"File đã tồn tại. Bạn có muốn ghi đè không?",
							"Xác nhận",
							JOptionPane.YES_NO_OPTION
					);
					
					if (confirm != JOptionPane.YES_OPTION) {
						return;
					}
				}

				// Xuất PDF
				XuatPhieuHuyThuocPDF.xuatPhieuHuyThuocPDF(phieuHuy, dsChiTiet, fileToSave);
			}

		} catch (Exception e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(
					this,
					"Lỗi xuất phiếu hủy PDF: " + e.getMessage(),
					"Lỗi",
					JOptionPane.ERROR_MESSAGE
			);
		}
	}

	// =========================================================================
	// ============= CÁC KHỐI CON DÙNG TRONG PANEL CHI TIẾT ====================
	// =========================================================================

	private JPanel taoKhoiThongTin(String tieuDe, JLabel lblGiaTri) {
		JPanel p = new JPanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		p.setBackground(Color.WHITE);

		JLabel lblTieuDe = new JLabel(tieuDe);
		lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 11));
		lblTieuDe.setForeground(new Color(100, 100, 100));

		lblGiaTri.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblGiaTri.setForeground(Color.BLACK);

		p.add(lblTieuDe);
		p.add(Box.createVerticalStrut(3));
		p.add(lblGiaTri);

		return p;
	}

	private JPanel taoDongTien(String tieuDe, JLabel lblGiaTri, boolean inDam) {
		JPanel p = new JPanel(new BorderLayout());
		p.setBackground(Color.WHITE);
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

		JLabel lblTieuDe = new JLabel(tieuDe);
		lblTieuDe.setFont(new Font("Segoe UI", inDam ? Font.BOLD : Font.PLAIN, inDam ? 14 : 12));
		lblTieuDe.setForeground(Color.BLACK);

		lblGiaTri.setFont(new Font("Segoe UI", inDam ? Font.BOLD : Font.PLAIN, inDam ? 14 : 12));
		lblGiaTri.setForeground(Color.BLACK);
		lblGiaTri.setHorizontalAlignment(SwingConstants.RIGHT);

		p.add(lblTieuDe, BorderLayout.WEST);
		p.add(lblGiaTri, BorderLayout.EAST);

		return p;
	}

	// =========================================================================
	// ============= CẬP NHẬT NỘI DUNG PANEL CHI TIẾT KHI DOUBLE CLICK =========
	// =========================================================================
	private void capNhatNoiDungChiTietPhieuHuy(int dongModel) {
		String maPH = (String) bangPhieuHuy.getModel().getValueAt(dongModel, 1);
		
		// Lưu mã phiếu hủy hiện tại
		maPhieuHuyHienTai = maPH;

		JLabel lblTrangThai = (JLabel) pnlChiTietPhieuHuy.getClientProperty("lblTrangThai");
		JLabel lblSoPhieu = (JLabel) pnlChiTietPhieuHuy.getClientProperty("lblSoPhieu");

		JLabel lblNgayLapValue = (JLabel) pnlChiTietPhieuHuy.getClientProperty("lblNgayLapValue");
		JLabel lblNhanVienValue = (JLabel) pnlChiTietPhieuHuy.getClientProperty("lblNhanVienValue");
		JLabel lblDiaDiemValue = (JLabel) pnlChiTietPhieuHuy.getClientProperty("lblDiaDiemValue");
		JLabel lblPhuongThucValue = (JLabel) pnlChiTietPhieuHuy.getClientProperty("lblPhuongThucValue");
		JLabel lblLyDoHuyValue = (JLabel) pnlChiTietPhieuHuy.getClientProperty("lblLyDoHuyValue");
		JLabel lblNgayDuyetValue = (JLabel) pnlChiTietPhieuHuy.getClientProperty("lblNgayDuyetValue");

		JTable bangChiTiet = (JTable) pnlChiTietPhieuHuy.getClientProperty("bangChiTiet");
		JLabel lblTongGiaTriValue = (JLabel) pnlChiTietPhieuHuy.getClientProperty("lblTongGiaTriValue");

		// Lấy phiếu hủy đầy đủ từ DAO
		PhieuHuyThuocDAO dao = controller.getPhieuHuyThuocDAO();
		PhieuHuyThuoc phieu = dao.layPhieuHuyTheoMa(maPH);
		if (phieu == null) {
			phieu = new PhieuHuyThuoc();
			phieu.setMa(maPH);
		}

		// Lấy chi tiết
		java.util.List<ChiTietPhieuHuyThuoc> dsChiTiet = dao.layChiTietPhieuHuyTheoMa(maPH);

		DefaultTableModel modelCT = (DefaultTableModel) bangChiTiet.getModel();
		modelCT.setRowCount(0);

		double tongGiaTri = 0.0;

		for (ChiTietPhieuHuyThuoc ct : dsChiTiet) {
			String tenThuoc = "";
			String tenDonViTinh = "";
			String soLo = "";
			int soLuong = ct.getSoLuong();
			double donGia = ct.getDonGia();

			if (ct.getThuoc() != null) {
				if (ct.getThuoc().getTenThuoc() != null) {
					tenThuoc = ct.getThuoc().getTenThuoc();
				}
				if (ct.getThuoc().getDonViTinh() != null && ct.getThuoc().getDonViTinh().getTenDonViTinh() != null) {
					tenDonViTinh = ct.getThuoc().getDonViTinh().getTenDonViTinh();
				}
				if (ct.getThuoc().getSoLo() != null) {
					soLo = ct.getThuoc().getSoLo();
				}
			}

			double thanhTienDong = soLuong * donGia;
			tongGiaTri += thanhTienDong;

			modelCT.addRow(new Object[] { tenThuoc, tenDonViTinh, soLo, String.valueOf(soLuong), dfTien.format(donGia),
					dfTien.format(thanhTienDong) });
		}

		lblTongGiaTriValue.setText(dfTien.format(tongGiaTri));

		// Cập nhật các label thông tin chung
		lblSoPhieu.setText("Số: " + maPH);

		if (phieu.getThoiGianLap() != null) {
			java.util.Date date = java.util.Date
					.from(phieu.getThoiGianLap().atZone(java.time.ZoneId.systemDefault()).toInstant());
			lblNgayLapValue.setText(sdfNgayGio.format(date));
		} else {
			lblNgayLapValue.setText("");
		}

		if (phieu.getNhanVien() != null && phieu.getNhanVien().getHoTen() != null) {
			lblNhanVienValue.setText(phieu.getNhanVien().getHoTen());
		} else {
			lblNhanVienValue.setText("");
		}

		lblDiaDiemValue.setText(phieu.getDiaDiem() != null ? phieu.getDiaDiem() : "");
		lblPhuongThucValue.setText(phieu.getPhuongThuc() != null ? phieu.getPhuongThuc() : "");
		lblLyDoHuyValue.setText(phieu.getLyDoHuy() != null ? phieu.getLyDoHuy() : "");

		if (phieu.getNgayDuyet() != null) {
			java.util.Date d = java.util.Date
					.from(phieu.getNgayDuyet().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
			lblNgayDuyetValue.setText(sdfNgay.format(d));

			// đã duyệt
			lblTrangThai.setText("Đã duyệt");
			lblTrangThai.setBackground(new Color(217, 249, 217));
			lblTrangThai.setForeground(new Color(34, 139, 34));
			lblTrangThai.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(new Color(34, 139, 34), 1), new EmptyBorder(3, 10, 3, 10)));
		} else {
			lblNgayDuyetValue.setText("");
			lblTrangThai.setText("Chưa duyệt");
			lblTrangThai.setBackground(new Color(255, 240, 200));
			lblTrangThai.setForeground(new Color(160, 90, 0));
			lblTrangThai.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(new Color(160, 90, 0), 1), new EmptyBorder(3, 10, 3, 10)));
		}

		pnlChiTietPhieuHuy.setVisible(true);
		pnlDanhSachVaChiTiet.revalidate();
		pnlDanhSachVaChiTiet.repaint();
	}

	// =========================================================================
	// ============= GETTERS ===================================================
	// =========================================================================
	public JTable getBangPhieuHuy() {
		return bangPhieuHuy;
	}

	public DefaultTableModel getMoHinhBangPhieuHuy() {
		return moHinhBangPhieuHuy;
	}

	public JTextField getTxtTimKiem() {
		return txtTimKiem;
	}

	public JDateChooser getDateFrom() {
		return dateFrom;
	}

	public JDateChooser getDateTo() {
		return dateTo;
	}

	public JButton getBtnLamMoi() {
		return btnLamMoi;
	}

	public JPanel getPnlChiTietPhieuHuy() {
		return pnlChiTietPhieuHuy;
	}

	public JPanel getPnlBaoNoiDungChinh() {
		return pnlBaoNoiDungChinh;
	}

	public JPanel getPnlDanhSachVaChiTiet() {
		return pnlDanhSachVaChiTiet;
	}
}