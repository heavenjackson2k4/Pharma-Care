package gui.forms;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableRowSorter;

import com.toedter.calendar.JDateChooser;

import controller.TimKiemHoaDonController;
import entity.HoaDon;
import utils.MauGiaoDien;
import utils.TaiIconSVG;

public class TimKiemHoaDonForm extends JPanel {
	private static final long serialVersionUID = 1L;

	// ====== THUỘC TÍNH CHÍNH ======
	private JTable bangHoaDon;
	private DefaultTableModel moHinhBangHD;
	private TableRowSorter<DefaultTableModel> sapXepBangHD;

	private JTextField txtTimKiem;
	private JComboBox<String> cboTrangThai;
	private JDateChooser dateFrom;
	private JDateChooser dateTo;

	// thêm: giữ tham chiếu nút làm mới để controller gán sự kiện
	private JButton btnLamMoi;
	// thêm: tham chiếu nút tạo hóa đơn (sau này bạn xài tiếp)
	private JButton btnTaoHoaDon;

	// Khối bao toàn bộ phần danh sách + chi tiết + phân trang
	private JPanel pnlBaoNoiDungChinh;

	// Panel chi tiết hóa đơn inline (ẩn/hiện khi double click)
	private JPanel pnlChiTietHoaDon;

	// Panel dọc chứa bảng + panel chi tiết (được đặt trong JScrollPane)
	private JPanel pnlDanhSachVaChiTiet;

	// ==== Controller=====
	private TimKiemHoaDonController controller;

	public TimKiemHoaDonForm() {
		khoiTaoGiaoDien();

		try {
			controller = new TimKiemHoaDonController(this);
		} catch (Exception e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "Lỗi khởi tạo controller: " + e.getMessage(), "Lỗi",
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
	// ============= THANH TÌM KIẾM / LỌC / NGÀY ===============================
	// =========================================================================
	private JPanel taoThanhCongCuTimKiem() {
		JPanel pnl = new JPanel(new BorderLayout());
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setPreferredSize(new Dimension(1780, 70));
		pnl.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN),
				new EmptyBorder(10, 20, 10, 20)));

		// Trái: ô tìm kiếm + lọc + khoảng ngày
		JPanel benTrai = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		benTrai.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JLabel lblIconTim = new JLabel(TaiIconSVG.taiIconSVG("/icons/tim_kiem.svg", 20, 20, MauGiaoDien.MAU_CHU_CHINH));

		txtTimKiem = new JTextField("Nhập mã hóa đơn, khách hàng, nhân viên bán hàng");
		txtTimKiem.setPreferredSize(new Dimension(500, 35));
		txtTimKiem.setForeground(Color.GRAY);
		txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtTimKiem.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN),
				new EmptyBorder(5, 8, 5, 8)));

		String[] dsTrangThai = { "Tất cả trạng thái", "Đã thanh toán", "Chưa thanh toán"

		};
		cboTrangThai = new JComboBox<>(dsTrangThai);
		cboTrangThai.setPreferredSize(new Dimension(150, 35));
		cboTrangThai.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cboTrangThai.setBackground(Color.WHITE);
		cboTrangThai.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN));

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

		// GÁN VÀO FIELD btnLamMoi để Controller có thể addActionListener
		btnLamMoi = new JButton(TaiIconSVG.taiIconSVG("/icons/cap_nhat.svg", 20, 20, MauGiaoDien.MAU_CHU_CHINH));
		btnLamMoi.setPreferredSize(new Dimension(35, 35));
		btnLamMoi.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btnLamMoi.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN));
		btnLamMoi.setFocusPainted(false);
		btnLamMoi.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnLamMoi.setToolTipText("Làm mới");

		benTrai.add(lblIconTim);
		benTrai.add(txtTimKiem);
		benTrai.add(cboTrangThai);
		benTrai.add(dateFrom);
		benTrai.add(lblGachNoi);
		benTrai.add(dateTo);
		benTrai.add(btnLamMoi);

		pnl.add(benTrai, BorderLayout.WEST);

		return pnl;
	}

	private JButton taoNutCoIcon(String text, String svgPath, Color nenMacDinh, Color mauVienNut, Color nenHover,
			Color nenClick) {

		JButton btn = new JButton(text, TaiIconSVG.taiIconSVG(svgPath, 20, 20, MauGiaoDien.MAU_CHU_CHINH));
		btn.setPreferredSize(new Dimension(140, 35));
		btn.setBackground(nenMacDinh);
		btn.setBorder(BorderFactory.createLineBorder(mauVienNut));
		btn.setFocusPainted(false);
		btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		btn.setHorizontalAlignment(SwingConstants.LEFT);
		btn.setIconTextGap(8);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

		btn.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				btn.setBackground(nenHover);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				btn.setBackground(nenMacDinh);
			}

			@Override
			public void mousePressed(MouseEvent e) {
				btn.setBackground(nenClick.darker());
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				btn.setBackground(nenHover);
			}
		});

		return btn;
	}

	// =========================================================================
	// ============= KHỐI DANH SÁCH + CHI TIẾT + PHÂN TRANG ====================
	// =========================================================================
	private JPanel taoKhuVucBangVaChiTiet() {
		pnlBaoNoiDungChinh = new JPanel(new BorderLayout());
		pnlBaoNoiDungChinh.setBackground(Color.WHITE);
		pnlBaoNoiDungChinh.setPreferredSize(new Dimension(1780, 650));
		pnlBaoNoiDungChinh.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN), new EmptyBorder(10, 10, 10, 10)));

		// 1. Tạo phần bảng hóa đơn
		JScrollPane cuonBangHoaDon = taoBangHoaDon();

		// 2. Panel chi tiết hóa đơn inline (ẩn lúc đầu)
		pnlChiTietHoaDon = taoPanelChiTietHoaDonRong();
		pnlChiTietHoaDon.setVisible(false);

		// 3. Dàn dọc
		pnlDanhSachVaChiTiet = new JPanel();
		pnlDanhSachVaChiTiet.setLayout(new BoxLayout(pnlDanhSachVaChiTiet, BoxLayout.Y_AXIS));
		pnlDanhSachVaChiTiet.setBackground(Color.WHITE);

		cuonBangHoaDon.setAlignmentX(Component.LEFT_ALIGNMENT);
		pnlChiTietHoaDon.setAlignmentX(Component.LEFT_ALIGNMENT);

		pnlDanhSachVaChiTiet.add(cuonBangHoaDon);
		pnlDanhSachVaChiTiet.add(Box.createVerticalStrut(10));
		pnlDanhSachVaChiTiet.add(pnlChiTietHoaDon);

		// 4. Scroll cho toàn bộ
		JScrollPane cuonDanhSachVaChiTiet = new JScrollPane(pnlDanhSachVaChiTiet,
				JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		cuonDanhSachVaChiTiet.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN));
		cuonDanhSachVaChiTiet.getViewport().setBackground(Color.WHITE);

		pnlBaoNoiDungChinh.add(cuonDanhSachVaChiTiet, BorderLayout.CENTER);

		return pnlBaoNoiDungChinh;
	}

	// =========================================================================
	// ============= BẢNG HÓA ĐƠN =============================================
	// =========================================================================
	private JScrollPane taoBangHoaDon() {

		String[] tieuDeCot = { "#", "Mã hóa đơn", "Khách hàng", "Số điện thoại", "Nhân viên bán hàng",
				"Ngày lập hóa đơn", "Giá trị phiếu", "Phương thức", "Trạng thái" };

		moHinhBangHD = new DefaultTableModel(tieuDeCot, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false; // tất cả không cho edit
			}

			@Override
			public Class<?> getColumnClass(int columnIndex) {
				return String.class; // tất cả đều String
			}
		};

		bangHoaDon = new JTable(moHinhBangHD);
		bangHoaDon.setRowHeight(50);
		bangHoaDon.setFont(new Font("Arial", Font.PLAIN, 13));
		bangHoaDon.setGridColor(new Color(230, 230, 230));
		bangHoaDon.setShowGrid(true);
		bangHoaDon.setIntercellSpacing(new Dimension(1, 1));
		bangHoaDon.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

		sapXepBangHD = new TableRowSorter<>(moHinhBangHD);
		bangHoaDon.setRowSorter(sapXepBangHD);

		JTableHeader header = bangHoaDon.getTableHeader();
		header.setFont(new Font("Arial", Font.BOLD, 13));
		header.setBackground(MauGiaoDien.MAU_CHINH);
		header.setForeground(Color.WHITE);
		header.setPreferredSize(new Dimension(0, 45));
		header.setReorderingAllowed(false);
		header.setOpaque(true);
		int[] doRongCot = { 50, // STT (#)
				150, // mã hóa đơn
				200, // khách hàng
				140, // sđt
				200, // nhân viên
				180, // ngày lập
				150, // giá trị
				150, // phương thức
				150, // trạng thái
		};

		TableColumnModel colModel = bangHoaDon.getColumnModel();
		for (int i = 0; i < doRongCot.length; i++) {
		    TableColumn col = colModel.getColumn(i);
		    col.setPreferredWidth(doRongCot[i]);
		    if (i == 0) { // Chỉ cố định cột STT
		        col.setMaxWidth(doRongCot[i]);
		    }
		}

		// căn giữa cho 1 số cột
		DefaultTableCellRenderer canGiua = new DefaultTableCellRenderer();
		canGiua.setHorizontalAlignment(JLabel.CENTER);

		colModel.getColumn(1).setCellRenderer(canGiua);
		colModel.getColumn(3).setCellRenderer(canGiua);
		colModel.getColumn(5).setCellRenderer(canGiua);
		colModel.getColumn(6).setCellRenderer(canGiua);
		colModel.getColumn(7).setCellRenderer(canGiua);
		colModel.getColumn(8).setCellRenderer(canGiua);

		// render nền khi chọn
		DefaultTableCellRenderer oRenderer = new DefaultTableCellRenderer() {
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

		for (int i = 1; i < colModel.getColumnCount(); i++) {
			colModel.getColumn(i).setCellRenderer(oRenderer);
		}

		// header text renderer
		DefaultTableCellRenderer headerTextRenderer = new DefaultTableCellRenderer() {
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

		DefaultTableCellRenderer rendererSTT = new DefaultTableCellRenderer() {
		    @Override
		    public Component getTableCellRendererComponent(JTable table, Object value, 
		            boolean isSelected, boolean hasFocus, int row, int column) {
		        
		        JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, 
		                isSelected, hasFocus, row, column);
		        
		        lbl.setHorizontalAlignment(JLabel.CENTER);
		        lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
		        lbl.setOpaque(true);
		        
		        // Hiển thị số thứ tự: row + 1
		        lbl.setText(String.valueOf(row + 1));
		        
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

		// Áp dụng renderer cho cột STT
		colModel.getColumn(0).setCellRenderer(rendererSTT);

		// Đảm bảo tất cả header dùng cùng 1 renderer
		for (int i = 0; i < colModel.getColumnCount(); i++) {
		    colModel.getColumn(i).setHeaderRenderer(headerTextRenderer);
		}

		bangHoaDon.setSelectionBackground(new Color(232, 240, 254));
		bangHoaDon.setSelectionForeground(Color.BLACK);

		// Double click -> show chi tiết
		bangHoaDon.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					int viewRow = bangHoaDon.getSelectedRow();
					if (viewRow >= 0) {
						int modelRow = bangHoaDon.convertRowIndexToModel(viewRow);
						capNhatNoiDungChiTietHoaDon(modelRow);

						SwingUtilities.invokeLater(() -> {
							pnlChiTietHoaDon.scrollRectToVisible(
									new Rectangle(0, 0, pnlChiTietHoaDon.getWidth(), pnlChiTietHoaDon.getHeight()));
						});
					}
				}
			}
		});

		// JScrollPane CHUẨN: có thanh cuộn dọc
		JScrollPane cuonBang = new JScrollPane(bangHoaDon, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
				JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		cuonBang.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN));
		cuonBang.getViewport().setBackground(Color.WHITE);

		// Giới hạn chiều cao để không đẩy panel chi tiết ra quá xa
		cuonBang.setPreferredSize(new Dimension(0, 260));

		return cuonBang;
	}

	// =========================================================================
	// ============= PANEL CHI TIẾT HÓA ĐƠN (INLINE) ===========================
	// =========================================================================
	private JPanel taoPanelChiTietHoaDonRong() {
		JPanel wrapper = new JPanel(new BorderLayout());
		wrapper.setBackground(Color.WHITE);

		JPanel pnlNoiDungChinh = new JPanel(new BorderLayout(10, 10));
		pnlNoiDungChinh.setBackground(Color.WHITE);
		pnlNoiDungChinh.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN), new EmptyBorder(12, 16, 12, 16)));

		// ===== HEADER HÓA ĐƠN =====
		JPanel pnlHeaderHD = new JPanel(new BorderLayout());
		pnlHeaderHD.setBackground(Color.WHITE);

		JLabel lblTrangThai = new JLabel("Đã thanh toán");
		lblTrangThai.setOpaque(true);
		lblTrangThai.setBackground(new Color(217, 249, 217));
		lblTrangThai.setForeground(new Color(34, 139, 34));
		lblTrangThai.setFont(new Font("Segoe UI", Font.BOLD, 11));
		lblTrangThai.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(34, 139, 34), 1), new EmptyBorder(3, 10, 3, 10)));

		JPanel pnlBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		pnlBadge.setBackground(Color.WHITE);
		pnlBadge.add(lblTrangThai);

		JLabel lblTieuDeHD = new JLabel("HÓA ĐƠN");
		lblTieuDeHD.setFont(new Font("Segoe UI", Font.BOLD, 15));
		lblTieuDeHD.setHorizontalAlignment(SwingConstants.CENTER);

		JLabel lblSoHoaDon = new JLabel("Số: HD012345678");
		lblSoHoaDon.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblSoHoaDon.setHorizontalAlignment(SwingConstants.CENTER);

		JPanel pnlTieuDe = new JPanel();
		pnlTieuDe.setLayout(new BoxLayout(pnlTieuDe, BoxLayout.Y_AXIS));
		pnlTieuDe.setBackground(Color.WHITE);
		lblTieuDeHD.setAlignmentX(Component.CENTER_ALIGNMENT);
		lblSoHoaDon.setAlignmentX(Component.CENTER_ALIGNMENT);
		pnlTieuDe.add(lblTieuDeHD);
		pnlTieuDe.add(Box.createVerticalStrut(5));
		pnlTieuDe.add(lblSoHoaDon);

		pnlHeaderHD.add(pnlBadge, BorderLayout.NORTH);
		pnlHeaderHD.add(pnlTieuDe, BorderLayout.CENTER);

		// ===== KHỐI THÔNG TIN (2x2) =====
		JPanel pnlThongTin = new JPanel(new GridLayout(2, 2, 20, 6));
		pnlThongTin.setBackground(Color.WHITE);
		pnlThongTin.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

		JLabel lblNgayValue = new JLabel("");
		JLabel lblKhachHangValue = new JLabel("");
		JLabel lblNhanVienValue = new JLabel("");
		JLabel lblSdtValue = new JLabel("");

		pnlThongTin.add(taoKhoiThongTin("Ngày:", lblNgayValue));
		pnlThongTin.add(taoKhoiThongTin("Khách hàng:", lblKhachHangValue));
		pnlThongTin.add(taoKhoiThongTin("NV bán hàng:", lblNhanVienValue));
		pnlThongTin.add(taoKhoiThongTin("Số điện thoại:", lblSdtValue));

		// ===== BẢNG CHI TIẾT THUỐC =====
		String[] tieuDeCT = { "Tên thuốc", "Đơn vị tính", "Liều dùng", "Số lượng", "Đơn giá", "Thành tiền" };

		DefaultTableModel moHinhChiTiet = new DefaultTableModel(tieuDeCT, 0) {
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

		// THÊM RENDERER CHO HEADER ĐỂ ĐẢM BẢO MÀU KHÔNG BỊ MẤT
		DefaultTableCellRenderer headerRendererChiTiet = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {

				JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
						column);

				lbl.setOpaque(true);
				lbl.setBackground(MauGiaoDien.MAU_CHINH); // hoặc MAU_CHON
				lbl.setForeground(Color.WHITE);
				lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
				lbl.setHorizontalAlignment(JLabel.CENTER);
				lbl.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

				return lbl;
			}
		};

		// Áp dụng renderer cho tất cả các cột header
		TableColumnModel colModelChiTiet = bangChiTiet.getColumnModel();
		for (int i = 0; i < colModelChiTiet.getColumnCount(); i++) {
			colModelChiTiet.getColumn(i).setHeaderRenderer(headerRendererChiTiet);
		}

		// THÊM RENDERER CHO CELL ĐỂ ĐẸP HƠN (tùy chọn)
		DefaultTableCellRenderer cellRendererChiTiet = new DefaultTableCellRenderer() {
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

		// Áp dụng renderer cho cell - căn giữa một số cột
		DefaultTableCellRenderer cellRendererCenter = new DefaultTableCellRenderer();
		cellRendererCenter.setHorizontalAlignment(JLabel.CENTER);

		for (int i = 0; i < colModelChiTiet.getColumnCount(); i++) {
			if (i == 1 || i == 3 || i == 4 || i == 5) { // Đơn vị, số lượng, đơn giá, thành tiền
				colModelChiTiet.getColumn(i).setCellRenderer(cellRendererCenter);
			} else {
				colModelChiTiet.getColumn(i).setCellRenderer(cellRendererChiTiet);
			}
		}

		JScrollPane cuonBangChiTiet = new JScrollPane(bangChiTiet);
		cuonBangChiTiet.setPreferredSize(new Dimension(850, 120));

		// ===== TỔNG TIỀN / THANH TOÁN =====
		JPanel pnlTongTien = new JPanel();
		pnlTongTien.setLayout(new BoxLayout(pnlTongTien, BoxLayout.Y_AXIS));
		pnlTongTien.setBackground(Color.WHITE);
		pnlTongTien.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

		JLabel lblThanhTienValue = new JLabel("0");
		JLabel lblGiamGiaValue = new JLabel("0");
		JLabel lblVATValue = new JLabel("0");
		JLabel lblTongThanhToanValue = new JLabel("0");
		JLabel lblTienMatValue = new JLabel("0");

		pnlTongTien.add(taoDongTien("Thành tiền:", lblThanhTienValue, false));
		pnlTongTien.add(Box.createVerticalStrut(4));
		pnlTongTien.add(taoDongTien("Giảm giá:", lblGiamGiaValue, false));
		pnlTongTien.add(Box.createVerticalStrut(4));
		pnlTongTien.add(taoDongTien("Thuế VAT:", lblVATValue, false));
		pnlTongTien.add(Box.createVerticalStrut(6));
		pnlTongTien.add(new JSeparator());
		pnlTongTien.add(Box.createVerticalStrut(6));
		pnlTongTien.add(taoDongTien("Tổng thanh toán:", lblTongThanhToanValue, true));
		pnlTongTien.add(Box.createVerticalStrut(4));
		pnlTongTien.add(taoDongTien("Tiền mặt:", lblTienMatValue, false));

		// ===== NÚT HÀNH ĐỘNG =====
		JPanel pnlHanhDong = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
		pnlHanhDong.setBackground(Color.WHITE);

		JButton btnInHoaDon = new JButton("In hóa đơn");
		btnInHoaDon.setPreferredSize(new Dimension(120, 32));
		btnInHoaDon.setBackground(MauGiaoDien.MAU_CHINH);
		btnInHoaDon.setForeground(Color.WHITE);
		btnInHoaDon.setFont(new Font("Segoe UI", Font.BOLD, 12));
		btnInHoaDon.setFocusPainted(false);
		btnInHoaDon.setBorderPainted(false);
		btnInHoaDon.setOpaque(true);
		btnInHoaDon.setCursor(new Cursor(Cursor.HAND_CURSOR));

		// THÊM MOUSE LISTENER ĐỂ GIỮ MÀU
		btnInHoaDon.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				btnInHoaDon.setBackground(MauGiaoDien.MAU_CHINH.brighter()); // Sáng hơn khi hover
			}

			@Override
			public void mouseExited(MouseEvent e) {
				btnInHoaDon.setBackground(MauGiaoDien.MAU_CHINH); // Trở về màu gốc
			}

			@Override
			public void mousePressed(MouseEvent e) {
				btnInHoaDon.setBackground(MauGiaoDien.MAU_CHINH.darker()); // Tối hơn khi click
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				btnInHoaDon.setBackground(MauGiaoDien.MAU_CHINH.brighter()); // Về màu hover
			}
		});
		btnInHoaDon.addActionListener(e -> {
			// lấy lại thông tin hiện đang hiển thị
			String maHD = ((JLabel) wrapper.getClientProperty("lblSoHoaDon")).getText().replace("Số: ", "").trim();

			// gọi DAO để lấy object đầy đủ
			entity.HoaDon hoaDonDayDu = controller.getHoaDonDAO().layHoaDonTheoMa(maHD);
			java.util.List<entity.ChiTietHoaDon> dsCT = controller.getHoaDonDAO().layChiTietHoaDonTheoMa(maHD);

			// mở JFileChooser để hỏi nơi lưu
			javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
			chooser.setDialogTitle("Chọn nơi lưu hóa đơn PDF");
			chooser.setSelectedFile(new java.io.File(maHD + ".pdf")); // gợi ý tên file

			int kq = chooser.showSaveDialog(wrapper);
			if (kq == javax.swing.JFileChooser.APPROVE_OPTION) {
				java.io.File fileOut = chooser.getSelectedFile();

				utils.XuatHoaDonPDF.xuatHoaDonPDF(hoaDonDayDu, dsCT, fileOut);
			}
		});

		JButton btnThoatChiTiet = new JButton("Thoát");
		btnThoatChiTiet.setPreferredSize(new Dimension(120, 32));
		btnThoatChiTiet.setBackground(Color.WHITE);
		btnThoatChiTiet.setForeground(Color.DARK_GRAY);
		btnThoatChiTiet.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		btnThoatChiTiet.setFocusPainted(false);
		btnThoatChiTiet.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN));
		btnThoatChiTiet.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnThoatChiTiet.addActionListener(ev -> {
			pnlChiTietHoaDon.setVisible(false);
			pnlBaoNoiDungChinh.revalidate();
			pnlBaoNoiDungChinh.repaint();
		});

		pnlHanhDong.add(btnInHoaDon);
		pnlHanhDong.add(btnThoatChiTiet);

		// ===== GHÉP NỘI DUNG CHI TIẾT =====
		JPanel pnlNoiDungStack = new JPanel();
		pnlNoiDungStack.setLayout(new BoxLayout(pnlNoiDungStack, BoxLayout.Y_AXIS));
		pnlNoiDungStack.setBackground(Color.WHITE);

		pnlNoiDungStack.add(pnlThongTin);
		pnlNoiDungStack.add(cuonBangChiTiet);
		pnlNoiDungStack.add(pnlTongTien);

		pnlNoiDungChinh.add(pnlHeaderHD, BorderLayout.NORTH);
		pnlNoiDungChinh.add(pnlNoiDungStack, BorderLayout.CENTER);
		pnlNoiDungChinh.add(pnlHanhDong, BorderLayout.SOUTH);

		wrapper.add(pnlNoiDungChinh, BorderLayout.CENTER);

		// Lưu tham chiếu để cập nhật khi double click
		wrapper.putClientProperty("lblTrangThai", lblTrangThai);
		wrapper.putClientProperty("lblSoHoaDon", lblSoHoaDon);

		wrapper.putClientProperty("lblNgayValue", lblNgayValue);
		wrapper.putClientProperty("lblKhachHangValue", lblKhachHangValue);
		wrapper.putClientProperty("lblNhanVienValue", lblNhanVienValue);
		wrapper.putClientProperty("lblSdtValue", lblSdtValue);

		wrapper.putClientProperty("bangChiTiet", bangChiTiet);

		wrapper.putClientProperty("lblThanhTienValue", lblThanhTienValue);
		wrapper.putClientProperty("lblGiamGiaValue", lblGiamGiaValue);
		wrapper.putClientProperty("lblVATValue", lblVATValue);
		wrapper.putClientProperty("lblTongThanhToanValue", lblTongThanhToanValue);
		wrapper.putClientProperty("lblTienMatValue", lblTienMatValue);

		return wrapper;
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
	private void capNhatNoiDungChiTietHoaDon(int dongModel) {
		String maHD = (String) bangHoaDon.getModel().getValueAt(dongModel, 1);
		String tenKH = (String) bangHoaDon.getModel().getValueAt(dongModel, 2);
		String sdt = (String) bangHoaDon.getModel().getValueAt(dongModel, 3);
		String nhanVien = (String) bangHoaDon.getModel().getValueAt(dongModel, 4);
		String ngayLap = (String) bangHoaDon.getModel().getValueAt(dongModel, 5);
		String trangThai = (String) bangHoaDon.getModel().getValueAt(dongModel, 8);

		JLabel lblTrangThai = (JLabel) pnlChiTietHoaDon.getClientProperty("lblTrangThai");
		JLabel lblSoHoaDon = (JLabel) pnlChiTietHoaDon.getClientProperty("lblSoHoaDon");

		JLabel lblNgayValue = (JLabel) pnlChiTietHoaDon.getClientProperty("lblNgayValue");
		JLabel lblKhachHangValue = (JLabel) pnlChiTietHoaDon.getClientProperty("lblKhachHangValue");
		JLabel lblNhanVienValue = (JLabel) pnlChiTietHoaDon.getClientProperty("lblNhanVienValue");
		JLabel lblSdtValue = (JLabel) pnlChiTietHoaDon.getClientProperty("lblSdtValue");

		JTable bangChiTiet = (JTable) pnlChiTietHoaDon.getClientProperty("bangChiTiet");

		JLabel lblThanhTienValue = (JLabel) pnlChiTietHoaDon.getClientProperty("lblThanhTienValue");
		JLabel lblGiamGiaValue = (JLabel) pnlChiTietHoaDon.getClientProperty("lblGiamGiaValue");
		JLabel lblVATValue = (JLabel) pnlChiTietHoaDon.getClientProperty("lblVATValue");
		JLabel lblTongThanhToanValue = (JLabel) pnlChiTietHoaDon.getClientProperty("lblTongThanhToanValue");
		JLabel lblTienMatValue = (JLabel) pnlChiTietHoaDon.getClientProperty("lblTienMatValue");

		HoaDon hoaDonDayDu = controller.getHoaDonDAO().layHoaDonTheoMa(maHD);
		if (hoaDonDayDu == null) {
			hoaDonDayDu = new HoaDon();
		}

		double thueVAT = hoaDonDayDu.getThueVAT();
		double giamGia = hoaDonDayDu.getGiamGia();

		java.util.List<entity.ChiTietHoaDon> dsChiTiet = controller.getHoaDonDAO().layChiTietHoaDonTheoMa(maHD);

		DefaultTableModel modelCT = (DefaultTableModel) bangChiTiet.getModel();
		modelCT.setRowCount(0);

		double tongThanhTienHang = 0.0;
		DecimalFormat df = new DecimalFormat("#,###");

		// duyệt từng dòng chi tiết
		for (entity.ChiTietHoaDon ct : dsChiTiet) {

			String tenThuoc = "";
			String tenDonViTinh = "";
			String lieuDung = (ct.getLieuDung() != null) ? ct.getLieuDung() : "";
			int soLuong = ct.getSoLuong();
			double donGia = ct.getDonGia();

			if (ct.getThuoc() != null) {
				if (ct.getThuoc().getTenThuoc() != null) {
					tenThuoc = ct.getThuoc().getTenThuoc();
				}

				if (ct.getThuoc().getDonViTinh() != null) {
					if (ct.getThuoc().getDonViTinh().getTenDonViTinh() != null) {
						tenDonViTinh = ct.getThuoc().getDonViTinh().getTenDonViTinh();
					}
				}
			}

			// Thành tiền dòng = SL * đơn giá
			double thanhTienDong = soLuong * donGia;
			tongThanhTienHang += thanhTienDong;

			modelCT.addRow(new Object[] { tenThuoc, tenDonViTinh, lieuDung, String.valueOf(soLuong), df.format(donGia),
					df.format(thanhTienDong) });

		}

		double tienVAT = thueVAT;

		double tongThanhToan = tongThanhTienHang + tienVAT - giamGia;
		if (tongThanhToan < 0)
			tongThanhToan = 0;

		// cập nhật label
		lblThanhTienValue.setText(df.format(tongThanhTienHang));
		lblGiamGiaValue.setText(df.format(giamGia));
		lblVATValue.setText(df.format(tienVAT));
		lblTongThanhToanValue.setText(df.format(tongThanhToan));
		lblTienMatValue.setText(df.format(tongThanhToan));

		lblTrangThai.setText(trangThai != null ? trangThai : "");
		if ("Đã thanh toán".equalsIgnoreCase(trangThai) || "Hoàn thành".equalsIgnoreCase(trangThai)) {
			lblTrangThai.setBackground(new Color(217, 249, 217));
			lblTrangThai.setForeground(new Color(34, 139, 34));
			lblTrangThai.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(new Color(34, 139, 34), 1), new EmptyBorder(3, 10, 3, 10)));
		} else if ("Đã hoàn trả".equalsIgnoreCase(trangThai)) {
			lblTrangThai.setBackground(new Color(255, 220, 220));
			lblTrangThai.setForeground(new Color(200, 0, 0));
			lblTrangThai.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(new Color(200, 0, 0), 1), new EmptyBorder(3, 10, 3, 10)));
		} else {
			lblTrangThai.setBackground(new Color(255, 240, 200));
			lblTrangThai.setForeground(new Color(160, 90, 0));
			lblTrangThai.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(new Color(160, 90, 0), 1), new EmptyBorder(3, 10, 3, 10)));
		}

		lblSoHoaDon.setText("Số: " + maHD);
		lblNgayValue.setText(ngayLap != null ? ngayLap : "");
		lblKhachHangValue.setText(tenKH != null ? tenKH : "");
		lblNhanVienValue.setText(nhanVien != null ? nhanVien : "");
		lblSdtValue.setText(sdt != null ? sdt : "");

		pnlChiTietHoaDon.setVisible(true);
		pnlDanhSachVaChiTiet.revalidate();
		pnlDanhSachVaChiTiet.repaint();
	}

	private String loaiBoDonViTien(String raw) {
		if (raw == null)
			return "0";
		return raw.replace(" đ", "");
	}

	// =========================================================================
	// ============= GETTERS ===================================================
	// =========================================================================
	public JTable getBangHoaDon() {
		return bangHoaDon;
	}

	public DefaultTableModel getMoHinhBangHD() {
		return moHinhBangHD;
	}

	public JTextField getTxtTimKiem() {
		return txtTimKiem;
	}

	public JComboBox<String> getCboTrangThai() {
		return cboTrangThai;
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

	public JPanel getPnlChiTietHoaDon() {
		return pnlChiTietHoaDon;
	}

	public JPanel getPnlBaoNoiDungChinh() {
		return pnlBaoNoiDungChinh;
	}

	public JPanel getPnlDanhSachVaChiTiet() {
		return pnlDanhSachVaChiTiet;
	}

	public JButton getBtnTaoHoaDon() {
		return btnTaoHoaDon;
	}
}