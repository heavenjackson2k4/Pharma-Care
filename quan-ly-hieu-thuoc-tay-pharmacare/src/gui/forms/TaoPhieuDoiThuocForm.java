package gui.forms;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import controller.TaoPhieuDoiThuocController;
import entity.DonViTinh;
import gui.components.NutTuyChinh;
import utils.MauGiaoDien;
import utils.QuanLyPhien;
import utils.TaiIconSVG;

/**
 * Form tạo phiếu đổi thuốc CLEAN VERSION - Tách biệt UI và logic hoàn toàn
 */
public class TaoPhieuDoiThuocForm extends JPanel {
	private static final long serialVersionUID = 1L;

	// ==================== CONSTANTS ====================
	private static final String PLACEHOLDER_GHI_CHU = "Ghi chú...";
	private static final String PLACEHOLDER_TIM_KIEM_HD = "Tìm kiếm hóa đơn theo mã hoặc khách hàng...";
	private static final String PLACEHOLDER_TIM_KIEM_KH = "Tên khách hàng";
	private static final String PLACEHOLDER_TIM_KIEM_THUOC = "Tìm thuốc để đổi...";

	// ==================== COMPONENTS ====================
	private JTable bangThuoc;
	private DefaultTableModel mauBangThuoc;
	private JTextField txtKhachHang;
	private JTextField txtMaPhieuDoi;
	private JTextField txtThoiGianLapPhieu;
	private JTextField txtMaHoaDon;
	private JTextField txtTongTienHoaDon;
	private JTextField txtTongTienPhieuDoi;
	private JTextField txtKhachCanTra;
	private JTextField txtTienKhachTra;
	private JLabel lblTienThuaTraKhach;
	private JCheckBox chkInPhieuDoi;
	private JTextArea txaGhiChu;
	private JTextField txtTimKiem;
	private JButton btnTimKiemIcon;
	private JButton btnScan;
	private JPopupMenu popupKetQua;
	private JPanel pnlNoiDungKetQua;
	private JPopupMenu popupKhachHang;
	private JPanel pnlNoiDungKhachHang;
	private NutTuyChinh btnXoaThuoc;
	private NutTuyChinh btnXacNhan;
	private JTextField txtTimKiemThuoc;
	private JButton btnTimKiemThuocIcon;
	private JPopupMenu popupKetQuaThuoc;
	private JPanel pnlNoiDungKetQuaThuoc;
	private boolean daChonKhachHang = false;

	// Controller
	private TaoPhieuDoiThuocController controller;

	// Flag để phân biệt user nhập hay code set
	private boolean dangChonKhachHang = false;

	// ==================== CONSTRUCTOR ====================
	public TaoPhieuDoiThuocForm() {
		khoiTao();
		controller = new TaoPhieuDoiThuocController(this);
	}

	private void khoiTao() {
		setLayout(new BorderLayout(5, 5));
		setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);
		setBorder(new EmptyBorder(5, 5, 5, 5));

		JPanel pnlTrai = taoPanelBangThuoc();
		add(pnlTrai, BorderLayout.CENTER);

		JPanel pnlPhai = taoPanelThongTinPhieu();
		add(pnlPhai, BorderLayout.EAST);
	}

	// ==================== PANEL BẢNG THUỐC ====================
	private JPanel taoPanelBangThuoc() {
		JPanel pnl = new JPanel(new BorderLayout(0, 15));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
				new EmptyBorder(20, 20, 20, 20)));

		JPanel pnlTimKiem = taoPanelTimKiem();
		taoPanelKetQuaTimKiem();
		taoPanelKetQuaTimKiemThuoc();
		pnl.add(pnlTimKiem, BorderLayout.NORTH);

		taoBangThuoc();
		JScrollPane scrTable = new JScrollPane(bangThuoc);
		scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
		scrTable.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.add(scrTable, BorderLayout.CENTER);

		return pnl;
	}

	private JPanel taoPanelTimKiem() {
		JPanel pnl = new JPanel(new BorderLayout(10, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// ========== PANEL TRÁI - TÌM KIẾM ==========
		JPanel pnlTrai = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		pnlTrai.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Ô tìm kiếm hóa đơn
		JPanel pnlTimKiemHD = new JPanel(new BorderLayout());
		pnlTimKiemHD.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlTimKiemHD.setPreferredSize(new Dimension(350, 35));
		pnlTimKiemHD.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));

		btnTimKiemIcon = new JButton();
		ImageIcon iconTim = TaiIconSVG.taiIconSVG("/icons/hoa_don.svg", 18, 18, new Color(150, 150, 150));
		if (iconTim != null)
			btnTimKiemIcon.setIcon(iconTim);
		btnTimKiemIcon.setPreferredSize(new Dimension(40, 35));
		btnTimKiemIcon.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btnTimKiemIcon.setBorder(null);
		btnTimKiemIcon.setFocusPainted(false);
		btnTimKiemIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnTimKiemIcon.setContentAreaFilled(false);

		txtTimKiem = new JTextField(PLACEHOLDER_TIM_KIEM_HD);
		txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtTimKiem.setForeground(new Color(150, 150, 150));
		txtTimKiem.setBorder(new EmptyBorder(5, 5, 5, 5));
		txtTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		txtTimKiem.addFocusListener(new java.awt.event.FocusAdapter() {
			public void focusGained(java.awt.event.FocusEvent evt) {
				if (txtTimKiem.getText().equals(PLACEHOLDER_TIM_KIEM_HD)) {
					txtTimKiem.setText("");
					txtTimKiem.setForeground(MauGiaoDien.MAU_CHU_CHINH);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent evt) {
				if (txtTimKiem.getText().trim().isEmpty()) {
					txtTimKiem.setText(PLACEHOLDER_TIM_KIEM_HD);
					txtTimKiem.setForeground(new Color(150, 150, 150));
				}
			}
		});

		btnScan = new JButton();
		ImageIcon iconScan = TaiIconSVG.taiIconSVG("/icons/quet_ma.svg", 18, 18, MauGiaoDien.MAU_CHU_CHINH);
		if (iconScan != null)
			btnScan.setIcon(iconScan);
		btnScan.setPreferredSize(new Dimension(40, 35));
		btnScan.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btnScan.setBorder(null);
		btnScan.setFocusPainted(false);
		btnScan.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnScan.setContentAreaFilled(false);

		pnlTimKiemHD.add(btnTimKiemIcon, BorderLayout.WEST);
		pnlTimKiemHD.add(txtTimKiem, BorderLayout.CENTER);
		pnlTimKiemHD.add(btnScan, BorderLayout.EAST);
		pnlTrai.add(pnlTimKiemHD);

		// Ô tìm kiếm thuốc
		JPanel pnlTimKiemThuoc = new JPanel(new BorderLayout());
		pnlTimKiemThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlTimKiemThuoc.setPreferredSize(new Dimension(350, 35));
		pnlTimKiemThuoc.setBorder(BorderFactory.createLineBorder(new Color(40, 167, 69), 1));

		btnTimKiemThuocIcon = new JButton();
		ImageIcon iconTimThuoc = TaiIconSVG.taiIconSVG("/icons/thuoc.svg", 18, 18, new Color(40, 167, 69));
		if (iconTimThuoc != null)
			btnTimKiemThuocIcon.setIcon(iconTimThuoc);
		btnTimKiemThuocIcon.setPreferredSize(new Dimension(40, 35));
		btnTimKiemThuocIcon.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btnTimKiemThuocIcon.setBorder(null);
		btnTimKiemThuocIcon.setFocusPainted(false);
		btnTimKiemThuocIcon.setContentAreaFilled(false);

		txtTimKiemThuoc = new JTextField(PLACEHOLDER_TIM_KIEM_THUOC);
		txtTimKiemThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtTimKiemThuoc.setForeground(new Color(150, 150, 150));
		txtTimKiemThuoc.setBorder(new EmptyBorder(5, 5, 5, 5));
		txtTimKiemThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		txtTimKiemThuoc.addFocusListener(new java.awt.event.FocusAdapter() {
			public void focusGained(java.awt.event.FocusEvent evt) {
				if (txtTimKiemThuoc.getText().equals(PLACEHOLDER_TIM_KIEM_THUOC)) {
					txtTimKiemThuoc.setText("");
					txtTimKiemThuoc.setForeground(MauGiaoDien.MAU_CHU_CHINH);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				if (txtTimKiemThuoc.getText().trim().isEmpty()) {
					txtTimKiemThuoc.setText(PLACEHOLDER_TIM_KIEM_THUOC);
					txtTimKiemThuoc.setForeground(new Color(150, 150, 150));
				}
				// Đóng popup khi mất focus
				anKetQuaTimKiemThuoc();
			}
		});

		pnlTimKiemThuoc.add(btnTimKiemThuocIcon, BorderLayout.WEST);
		pnlTimKiemThuoc.add(txtTimKiemThuoc, BorderLayout.CENTER);
		pnlTrai.add(pnlTimKiemThuoc);

		JPanel pnlPhai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		pnlPhai.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		btnXoaThuoc = new NutTuyChinh("Xóa", NutTuyChinh.LoaiNut.NGUY_HIEM);
		btnXoaThuoc.setPreferredSize(new Dimension(100, 35));
		pnlPhai.add(btnXoaThuoc);

		pnl.add(pnlTrai, BorderLayout.WEST);
		pnl.add(pnlPhai, BorderLayout.EAST);

		return pnl;
	}

	private void taoPanelKetQuaTimKiem() {
		pnlNoiDungKetQua = new JPanel();
		pnlNoiDungKetQua.setLayout(new BoxLayout(pnlNoiDungKetQua, BoxLayout.Y_AXIS));
		pnlNoiDungKetQua.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JScrollPane scrKetQua = new JScrollPane(pnlNoiDungKetQua);
		scrKetQua.setBorder(null);
		scrKetQua.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrKetQua.setPreferredSize(new Dimension(600, 200));

		popupKetQua = new JPopupMenu();
		popupKetQua.setLayout(new BorderLayout());
		popupKetQua.add(scrKetQua, BorderLayout.CENTER);
		popupKetQua.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		popupKetQua.setFocusable(false);
	}

	private void taoPanelKetQuaTimKiemThuoc() {
		pnlNoiDungKetQuaThuoc = new JPanel();
		pnlNoiDungKetQuaThuoc.setLayout(new BoxLayout(pnlNoiDungKetQuaThuoc, BoxLayout.Y_AXIS));
		pnlNoiDungKetQuaThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JScrollPane scrKetQua = new JScrollPane(pnlNoiDungKetQuaThuoc);
		scrKetQua.setBorder(null);
		scrKetQua.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrKetQua.setPreferredSize(new Dimension(500, 200));

		popupKetQuaThuoc = new JPopupMenu();
		popupKetQuaThuoc.setLayout(new BorderLayout());
		popupKetQuaThuoc.add(scrKetQua, BorderLayout.CENTER);
		popupKetQuaThuoc
				.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(40, 167, 69), 2),
						BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		popupKetQuaThuoc.setFocusable(false);
	}

	private JPanel taoItemKetQuaTimKiemThuoc(String maThuoc, String tenThuoc, String donViTinh, double giaBan,
			int tonKho) {
		JPanel pnlItem = new JPanel(new BorderLayout(10, 0));
		pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlItem.setPreferredSize(new Dimension(480, 60));
		pnlItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
		pnlItem.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, MauGiaoDien.MAU_VIEN_NHE), new EmptyBorder(5, 10, 5, 10)));
		pnlItem.setCursor(new Cursor(Cursor.HAND_CURSOR));

		// Hover effect
		pnlItem.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseEntered(java.awt.event.MouseEvent e) {
				pnlItem.setBackground(new Color(232, 245, 233));
			}

			@Override
			public void mouseExited(java.awt.event.MouseEvent e) {
				pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
			}

			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				chonThuocMoiTuKetQua(maThuoc);
			}
		});

		// Thông tin thuốc
		JPanel pnlThongTin = new JPanel();
		pnlThongTin.setLayout(new BoxLayout(pnlThongTin, BoxLayout.Y_AXIS));
		pnlThongTin.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Dòng 1: Tên thuốc
		JLabel lblTen = new JLabel(tenThuoc);
		lblTen.setFont(new Font("Segoe UI", Font.BOLD, 13));
		lblTen.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		// Dòng 2: Mã, giá, tồn
		JPanel pnlDong2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		pnlDong2.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlDong2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

		JLabel lblMa = new JLabel("Mã: " + maThuoc);
		lblMa.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblMa.setForeground(MauGiaoDien.MAU_CHU_PHU);

		JLabel lblGia = new JLabel("Giá: " + dinhDangTien(giaBan) + " đ/" + donViTinh);
		lblGia.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblGia.setForeground(new Color(0, 150, 0));

		JLabel lblTon = new JLabel("Tồn: " + tonKho);
		lblTon.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblTon.setForeground(tonKho > 0 ? new Color(0, 150, 0) : Color.RED);

		pnlDong2.add(lblMa);
		pnlDong2.add(lblGia);
		pnlDong2.add(lblTon);

		pnlThongTin.add(lblTen);
		pnlThongTin.add(Box.createVerticalStrut(3));
		pnlThongTin.add(pnlDong2);

		pnlItem.add(pnlThongTin, BorderLayout.CENTER);

		return pnlItem;
	}

	public void hienThiKetQuaTimKiemThuoc(List<Object[]> danhSach) {
		pnlNoiDungKetQuaThuoc.removeAll();

		if (danhSach == null || danhSach.isEmpty()) {
			JLabel lblKhongCoKetQua = new JLabel("Không tìm thấy thuốc");
			lblKhongCoKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 13));
			lblKhongCoKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
			lblKhongCoKetQua.setHorizontalAlignment(SwingConstants.CENTER);
			lblKhongCoKetQua.setBorder(new EmptyBorder(15, 10, 15, 10));
			pnlNoiDungKetQuaThuoc.add(lblKhongCoKetQua);
			popupKetQuaThuoc.setPopupSize(500, 50);
		} else {
			int soLuongHienThi = Math.min(danhSach.size(), 5);
			for (int i = 0; i < soLuongHienThi; i++) {
				Object[] thuoc = danhSach.get(i);
				pnlNoiDungKetQuaThuoc.add(taoItemKetQuaTimKiemThuoc((String) thuoc[0], // mã thuốc
						(String) thuoc[1], // tên thuốc
						(String) thuoc[2], // đơn vị tính
						(Double) thuoc[3], // giá bán
						(Integer) thuoc[4] // tồn kho
				));
			}

			int chieuCao = Math.min(soLuongHienThi * 60, 250);
			popupKetQuaThuoc.setPopupSize(500, chieuCao);
		}

		pnlNoiDungKetQuaThuoc.revalidate();
		pnlNoiDungKetQuaThuoc.repaint();

		if (!popupKetQuaThuoc.isVisible()) {
			popupKetQuaThuoc.show(txtTimKiemThuoc, 0, txtTimKiemThuoc.getHeight());
		} else {
			popupKetQuaThuoc.pack();
		}
	}

	public void anKetQuaTimKiemThuoc() {
		if (popupKetQuaThuoc != null && popupKetQuaThuoc.isVisible()) {
			popupKetQuaThuoc.setVisible(false);
		}
		pnlNoiDungKetQuaThuoc.removeAll();
	}

	private void chonThuocMoiTuKetQua(String maThuoc) {
		anKetQuaTimKiemThuoc();
		txtTimKiemThuoc.setText("");

		// Gọi controller để xử lý thêm thuốc
		if (controller != null) {
			controller.themThuocMoi(maThuoc);
		}
	}

	private JPanel taoItemKetQuaTimKiemHoaDon(String maHoaDon, String khachHang, String ngay, String tongTien) {
		JPanel pnlItem = new JPanel(new BorderLayout(10, 0));
		pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlItem.setPreferredSize(new Dimension(430, 60));
		pnlItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
		pnlItem.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, MauGiaoDien.MAU_VIEN_NHE), new EmptyBorder(5, 10, 5, 10)));
		pnlItem.setCursor(new Cursor(Cursor.HAND_CURSOR));

		// Hover effect
		pnlItem.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseEntered(java.awt.event.MouseEvent e) {
				pnlItem.setBackground(MauGiaoDien.MAU_CHON);
			}

			@Override
			public void mouseExited(java.awt.event.MouseEvent e) {
				pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
			}

			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				chonHoaDonTuKetQua(maHoaDon);
			}
		});

		// Icon hóa đơn
		JPanel pnlAnh = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
		pnlAnh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlAnh.setPreferredSize(new Dimension(40, 40));

		JLabel lblAnh = new JLabel();
		ImageIcon iconHoaDon = TaiIconSVG.taiIconSVG("/icons/hoa_don.svg", 30, 30, MauGiaoDien.MAU_CHU_CHINH);
		if (iconHoaDon != null) {
			lblAnh.setIcon(iconHoaDon);
		} else {
			lblAnh.setText("🧾");
			lblAnh.setFont(new Font("Segoe UI", Font.PLAIN, 20));
		}
		pnlAnh.add(lblAnh);

		// Thông tin hóa đơn
		JPanel pnlThongTin = new JPanel();
		pnlThongTin.setLayout(new BoxLayout(pnlThongTin, BoxLayout.Y_AXIS));
		pnlThongTin.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Dòng 1: Mã và tổng tiền
		JPanel pnlDong1 = new JPanel(new BorderLayout(5, 0));
		pnlDong1.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlDong1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

		JLabel lblMaHoaDon = new JLabel("HĐ: " + maHoaDon);
		lblMaHoaDon.setFont(new Font("Segoe UI", Font.BOLD, 13));
		lblMaHoaDon.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		JLabel lblTongTien = new JLabel(tongTien + " đ");
		lblTongTien.setFont(new Font("Segoe UI", Font.BOLD, 13));
		lblTongTien.setForeground(new Color(0, 150, 0));

		pnlDong1.add(lblMaHoaDon, BorderLayout.WEST);
		pnlDong1.add(lblTongTien, BorderLayout.EAST);

		// Dòng 2: Khách hàng và ngày
		JPanel pnlDong2 = new JPanel(new BorderLayout(10, 0));
		pnlDong2.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlDong2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

		JLabel lblKhachHang = new JLabel("KH: " + khachHang);
		lblKhachHang.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblKhachHang.setForeground(MauGiaoDien.MAU_CHU_PHU);

		JLabel lblNgay = new JLabel(ngay);
		lblNgay.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblNgay.setForeground(MauGiaoDien.MAU_CHU_PHU);
		lblNgay.setHorizontalAlignment(SwingConstants.RIGHT);

		pnlDong2.add(lblKhachHang, BorderLayout.WEST);
		pnlDong2.add(lblNgay, BorderLayout.EAST);

		pnlThongTin.add(pnlDong1);
		pnlThongTin.add(Box.createVerticalStrut(3));
		pnlThongTin.add(pnlDong2);

		pnlItem.add(pnlAnh, BorderLayout.WEST);
		pnlItem.add(pnlThongTin, BorderLayout.CENTER);

		return pnlItem;
	}

	public void hienThiKetQuaTimKiemHoaDon(List<Object[]> danhSach) {
		pnlNoiDungKetQua.removeAll();

		if (danhSach == null || danhSach.isEmpty()) {
			JLabel lblKhongCoKetQua = new JLabel("Không tìm thấy hóa đơn phù hợp");
			lblKhongCoKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 13));
			lblKhongCoKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
			lblKhongCoKetQua.setHorizontalAlignment(SwingConstants.CENTER);
			lblKhongCoKetQua.setBorder(new EmptyBorder(15, 10, 15, 10));
			pnlNoiDungKetQua.add(lblKhongCoKetQua);
			popupKetQua.setPopupSize(600, 50);
		} else {
			int soLuongHienThi = Math.min(danhSach.size(), 5);
			for (int i = 0; i < soLuongHienThi; i++) {
				Object[] hoaDon = danhSach.get(i);
				pnlNoiDungKetQua.add(taoItemKetQuaTimKiemHoaDon((String) hoaDon[0], // mã hóa đơn
						(String) hoaDon[1], // khách hàng
						(String) hoaDon[2], // ngày
						(String) hoaDon[3] // tổng tiền
				));
			}

			if (danhSach.size() > 5) {
				JLabel lblThemKetQua = new JLabel("+ " + (danhSach.size() - 5) + " kết quả khác...");
				lblThemKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 11));
				lblThemKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
				lblThemKetQua.setHorizontalAlignment(SwingConstants.CENTER);
				lblThemKetQua.setBorder(new EmptyBorder(8, 10, 8, 10));
				pnlNoiDungKetQua.add(lblThemKetQua);
			}

			int chieuCao = Math.min(soLuongHienThi * 60 + (danhSach.size() > 5 ? 30 : 0), 250);
			popupKetQua.setPopupSize(600, chieuCao);
		}

		pnlNoiDungKetQua.revalidate();
		pnlNoiDungKetQua.repaint();

		if (!popupKetQua.isVisible()) {
			popupKetQua.show(btnTimKiemIcon, 0, btnTimKiemIcon.getHeight());
		} else {
			popupKetQua.pack();
		}
	}

	public void anKetQuaTimKiem() {
		if (popupKetQua != null && popupKetQua.isVisible()) {
			popupKetQua.setVisible(false);
		}
		pnlNoiDungKetQua.removeAll();
	}

	private void chonHoaDonTuKetQua(String maHoaDon) {
		anKetQuaTimKiem();
		txtTimKiem.setText("");
		txtTimKiem.requestFocus();

		// Gọi controller để xử lý logic tải hóa đơn
		if (controller != null) {
			controller.taiHoaDon(maHoaDon);
		}
	}

	public void xoaThuocDaChon() {
		int[] cacHangDaChon = bangThuoc.getSelectedRows();
		if (cacHangDaChon.length == 0) {
			JOptionPane.showMessageDialog(this, "Vui lòng chọn thuốc cần xóa!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		int confirmResult = JOptionPane.showConfirmDialog(this,
				"Bạn có chắc chắn muốn xóa " + cacHangDaChon.length + " thuốc?", "Xác nhận xóa",
				JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

		if (confirmResult == JOptionPane.YES_OPTION) {
			for (int i = cacHangDaChon.length - 1; i >= 0; i--) {
				mauBangThuoc.removeRow(cacHangDaChon[i]);
			}

			// Cập nhật lại STT
			for (int i = 0; i < mauBangThuoc.getRowCount(); i++) {
				mauBangThuoc.setValueAt(String.valueOf(i + 1), i, 0);
			}
		}
	}

	private void taoBangThuoc() {
		String[] tieuDe = { "#", "Mã thuốc", "Tên thuốc", "Số lô", "Hạn sử dụng", "ĐVT", "SL", "Đơn giá",
				"Thành tiền" };

		mauBangThuoc = new DefaultTableModel(tieuDe, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int hang, int cot) {
				// Chỉ cho phép sửa số lượng và đơn giá
				return cot == 6 || cot == 7;
			}
		};

		bangThuoc = new JTable(mauBangThuoc);
		bangThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		bangThuoc.setRowHeight(45);
		bangThuoc.setShowGrid(true);
		bangThuoc.setGridColor(MauGiaoDien.MAU_LUOI);
		bangThuoc.setSelectionBackground(MauGiaoDien.MAU_CHON);
		bangThuoc.setSelectionForeground(Color.BLACK);
		bangThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		bangThuoc.getTableHeader().setReorderingAllowed(false);

		int[] chieuRongCot = { 40, 100, 248, 100, 100, 120, 70, 100, 100 };
		for (int i = 0; i < bangThuoc.getColumnCount(); i++) {
			bangThuoc.getColumnModel().getColumn(i).setPreferredWidth(chieuRongCot[i]);
			bangThuoc.getColumnModel().getColumn(i).setMinWidth(chieuRongCot[i]);
			bangThuoc.getColumnModel().getColumn(i).setMaxWidth(chieuRongCot[i]);
		}
		bangThuoc.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

		// Header
		JTableHeader header = bangThuoc.getTableHeader();
		header.setFont(new Font("Segoe UI", Font.BOLD, 13));
		header.setBackground(MauGiaoDien.MAU_CHINH);
		header.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));

		header.setDefaultRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable bang, Object gia, boolean chon, boolean coTieuDiem,
					int hang, int cot) {
				Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
				c.setBackground(MauGiaoDien.MAU_CHINH);
				c.setForeground(MauGiaoDien.MAU_NEN_TRANG);
				c.setFont(new Font("Segoe UI", Font.BOLD, 13));

				if (cot == 6 || cot == 7 || cot == 8) {
					((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
				} else {
					((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
				}
				((JLabel) c).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
				return c;
			}
		});

		// Cell renderer
		bangThuoc.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable bang, Object gia, boolean chon, boolean coTieuDiem,
					int hang, int cot) {
				// Xử lý hiển thị DonViTinh
				if (cot == 5 && gia instanceof DonViTinh) {
					DonViTinh dvt = (DonViTinh) gia;
					gia = dvt.layTenDonGian();
				}

				Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);

				if (cot == 6 || cot == 7 || cot == 8) {
					((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
				} else {
					((JLabel) c).setHorizontalAlignment(cot == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
				}

				((JLabel) c).setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

				if (chon) {
					c.setBackground(MauGiaoDien.MAU_CHON);
					c.setForeground(Color.BLACK);
				} else {
					c.setBackground(MauGiaoDien.MAU_NEN_TRANG);
					c.setForeground(bang.getForeground());
				}
				return c;
			}
		});

		// Listener để tự động tính lại thành tiền khi thay đổi số lượng hoặc đơn giá
		mauBangThuoc.addTableModelListener(new TableModelListener() {
			@Override
			public void tableChanged(TableModelEvent e) {
				int type = e.getType();

				if (type == TableModelEvent.UPDATE) {
					// Xử lý khi UPDATE (thay đổi số lượng hoặc đơn giá)
					int hang = e.getFirstRow();
					int cot = e.getColumn();

					// Nếu thay đổi cột Số lượng (6) hoặc Đơn giá (7)
					if (hang >= 0 && (cot == 6 || cot == 7)) {
						capNhatThanhTienVaTongTien(hang);
					}

				} else if (type == TableModelEvent.INSERT || type == TableModelEvent.DELETE) {
					// Xử lý khi THÊM hoặc XÓA dòng
					// Dùng invokeLater để đảm bảo table đã cập nhật xong
					SwingUtilities.invokeLater(() -> {
						capNhatTongTienPhieuDoi();
					});
				}
			}
		});
	}

	private void capNhatThanhTienVaTongTien(int hang) {
		try {
			// Lấy giá trị từ bảng
			Object objSoLuong = mauBangThuoc.getValueAt(hang, 6);
			Object objDonGia = mauBangThuoc.getValueAt(hang, 7);

			if (objSoLuong == null || objDonGia == null) {
				return;
			}

			// Chuyển đổi sang số
			int soLuong = 0;
			double donGia = 0;

			// Xử lý số lượng
			if (objSoLuong instanceof Integer) {
				soLuong = (Integer) objSoLuong;
			} else if (objSoLuong instanceof String) {
				String slStr = ((String) objSoLuong).trim();
				if (!slStr.isEmpty()) {
					soLuong = Integer.parseInt(slStr);
				}
			}

			// Xử lý đơn giá
			if (objDonGia instanceof Double) {
				donGia = (Double) objDonGia;
			} else if (objDonGia instanceof String) {
				String dgStr = ((String) objDonGia).replace(".", "").trim();
				if (!dgStr.isEmpty()) {
					donGia = Double.parseDouble(dgStr);
				}
			}

			// Kiểm tra giá trị hợp lệ
			if (soLuong < 0 || donGia < 0) {
				JOptionPane.showMessageDialog(this, "Số lượng và đơn giá phải >= 0!", "Cảnh báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			// Tính thành tiền
			double thanhTien = soLuong * donGia;

			// Cập nhật cột thành tiền (không trigger listener vì chỉ update 1 cell)
			mauBangThuoc.setValueAt(dinhDangTien(thanhTien), hang, 8);

			// Tính lại tổng tiền phiếu đổi
			capNhatTongTienPhieuDoi();

		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);

			// Reset lại giá trị cũ nếu nhập sai
			if (hang >= 0 && hang < mauBangThuoc.getRowCount()) {
				mauBangThuoc.setValueAt(0, hang, 6); // Reset số lượng
			}
		}
	}

	public void capNhatTongTienPhieuDoi() {
		double tongTienPhieuDoi = 0;

		// Tính tổng tiền từ tất cả các dòng trong bảng
		for (int i = 0; i < mauBangThuoc.getRowCount(); i++) {
			Object objSoLuong = mauBangThuoc.getValueAt(i, 6);
			Object objDonGia = mauBangThuoc.getValueAt(i, 7);

			if (objSoLuong != null && objDonGia != null) {
				try {
					int soLuong = 0;
					double donGia = 0;

					if (objSoLuong instanceof Integer) {
						soLuong = (Integer) objSoLuong;
					} else if (objSoLuong instanceof String) {
						String slStr = ((String) objSoLuong).trim();
						if (!slStr.isEmpty()) {
							soLuong = Integer.parseInt(slStr);
						}
					}

					if (objDonGia instanceof Double) {
						donGia = (Double) objDonGia;
					} else if (objDonGia instanceof String) {
						String dgStr = ((String) objDonGia).replace(".", "").trim();
						if (!dgStr.isEmpty()) {
							donGia = Double.parseDouble(dgStr);
						}
					}

					tongTienPhieuDoi += soLuong * donGia;
				} catch (NumberFormatException ex) {
					// Bỏ qua dòng có lỗi
				}
			}
		}

		// Lấy tổng tiền hóa đơn (đã có từ lúc load)
		double tongTienHoaDon = 0;
		if (txtTongTienHoaDon != null && !txtTongTienHoaDon.getText().trim().isEmpty()) {
			try {
				String tthdStr = txtTongTienHoaDon.getText().replace(".", "").trim();
				tongTienHoaDon = Double.parseDouble(tthdStr);
			} catch (NumberFormatException ex) {
				tongTienHoaDon = 0;
			}
		}

		// Tính chênh lệch
		double chenhLech = tongTienPhieuDoi - tongTienHoaDon;

		// Cập nhật UI
		capNhatTongTien(tongTienHoaDon, tongTienPhieuDoi, chenhLech);

		// Cập nhật tiền thừa
		tinhTienThua();
	}

	// ==================== PANEL THÔNG TIN PHIẾU ====================
	private JPanel taoPanelThongTinPhieu() {
		JPanel pnl = new JPanel(new BorderLayout());
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setPreferredSize(new Dimension(400, 0));
		pnl.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
				new EmptyBorder(20, 20, 20, 20)));

		JPanel pnlNoiDung = new JPanel();
		pnlNoiDung.setLayout(new BoxLayout(pnlNoiDung, BoxLayout.Y_AXIS));
		pnlNoiDung.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Thông tin người dùng
		pnlNoiDung.add(taoPanelNguoiDung());
		pnlNoiDung.add(Box.createVerticalStrut(10));

		// Khách hàng (TextField với tìm kiếm)
		pnlNoiDung.add(taoDongKhachHang());
		pnlNoiDung.add(Box.createVerticalStrut(10));

		// Thời gian lập phiếu
		pnlNoiDung.add(taoDongNhapLieu("Thời gian lập phiếu", false));
		pnlNoiDung.add(Box.createVerticalStrut(5));

		// Mã phiếu đổi
		pnlNoiDung.add(taoDongNhapLieu("Mã phiếu đổi", false));
		pnlNoiDung.add(Box.createVerticalStrut(5));

		// Mã hóa đơn
		pnlNoiDung.add(taoDongNhapLieu("Mã hóa đơn", false));
		pnlNoiDung.add(Box.createVerticalStrut(10));

		// Thông tin tiền
		pnlNoiDung.add(taoSeparator());
		pnlNoiDung.add(Box.createVerticalStrut(10));

		themThongTinTien(pnlNoiDung, "Tổng tiền hóa đơn", "0", true);
		pnlNoiDung.add(Box.createVerticalStrut(5));
		themThongTinTien(pnlNoiDung, "Tổng tiền phiếu đổi", "0", true);
		pnlNoiDung.add(Box.createVerticalStrut(5));
		themThongTinTien(pnlNoiDung, "Khách cần trả", "0", true);
		pnlNoiDung.add(Box.createVerticalStrut(5));
		pnlNoiDung.add(taoDongTienKhachTra());
		pnlNoiDung.add(Box.createVerticalStrut(5));
		themThongTinTien(pnlNoiDung, "Tiền thừa trả khách", "0", true);
		pnlNoiDung.add(Box.createVerticalStrut(10));

		// Thông tin phụ
		pnlNoiDung.add(taoSeparator());
		pnlNoiDung.add(Box.createVerticalStrut(10));

		// Checkbox in phiếu đổi
		JPanel pnlChkWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		pnlChkWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlChkWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

		chkInPhieuDoi = new JCheckBox("In phiếu đổi");
		chkInPhieuDoi.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		chkInPhieuDoi.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		chkInPhieuDoi.setFocusPainted(false);
		chkInPhieuDoi.setSelected(false);
		pnlChkWrapper.add(chkInPhieuDoi);

		pnlNoiDung.add(pnlChkWrapper);
		pnlNoiDung.add(Box.createVerticalStrut(5));

		// Ghi chú
		pnlNoiDung.add(taoDongGhiChu());
		pnlNoiDung.add(Box.createVerticalStrut(10));

		// Nút xác nhận
		btnXacNhan = new NutTuyChinh("Xác nhận", NutTuyChinh.LoaiNut.CHINH);
		btnXacNhan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		btnXacNhan.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
		btnXacNhan.setAlignmentX(Component.CENTER_ALIGNMENT);
		pnlNoiDung.add(btnXacNhan);

		pnl.add(pnlNoiDung, BorderLayout.NORTH);
		return pnl;
	}

	private JPanel taoPanelNguoiDung() {
		JPanel pnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

		ImageIcon iconNguoiDung = TaiIconSVG.taiIconSVG("/icons/nguoi_dung.svg", 24, 24, MauGiaoDien.MAU_CHU_CHINH);
		if (iconNguoiDung != null) {
			JLabel lblIconNguoiDung = new JLabel(iconNguoiDung);
			pnl.add(lblIconNguoiDung);
		}

		String tenHienThi = QuanLyPhien.layTheBien().layTenNhanVien();
		JLabel lblTenNguoiDung = new JLabel(tenHienThi);
		lblTenNguoiDung.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lblTenNguoiDung.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		lblTenNguoiDung.setBorder(new EmptyBorder(0, 10, 0, 0));
		pnl.add(lblTenNguoiDung);

		return pnl;
	}

	private JPanel taoDongTienKhachTra() {
		JPanel pnl = new JPanel(new BorderLayout(10, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

		JLabel lblNhan = new JLabel("Tiền khách trả");
		lblNhan.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lblNhan.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		lblNhan.setPreferredSize(new Dimension(190, 30));

		txtTienKhachTra = new JTextField("0");
		txtTienKhachTra.setFont(new Font("Segoe UI", Font.BOLD, 14));
		txtTienKhachTra.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		txtTienKhachTra.setHorizontalAlignment(SwingConstants.RIGHT);
		txtTienKhachTra.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1), new EmptyBorder(5, 10, 5, 10)));
		txtTienKhachTra.setEditable(true); // ← CHO PHÉP NHẬP
		txtTienKhachTra.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Listener tính tiền thừa khi nhập
		txtTienKhachTra.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			@Override
			public void insertUpdate(javax.swing.event.DocumentEvent e) {
				tinhTienThua();
			}

			@Override
			public void removeUpdate(javax.swing.event.DocumentEvent e) {
				tinhTienThua();
			}

			@Override
			public void changedUpdate(javax.swing.event.DocumentEvent e) {
				tinhTienThua();
			}
		});

		pnl.add(lblNhan, BorderLayout.WEST);
		pnl.add(txtTienKhachTra, BorderLayout.CENTER);

		return pnl;
	}

	private void tinhTienThua() {
		try {
			// Kiểm tra xem txtTienKhachTra có được phép nhập không
			if (txtTienKhachTra == null || !txtTienKhachTra.isEditable()) {
				return; // Không tính nếu field bị disabled
			}

			// Lấy số tiền khách cần trả
			double khachCanTra = 0;
			if (txtKhachCanTra != null && !txtKhachCanTra.getText().trim().isEmpty()) {
				String text = txtKhachCanTra.getText().replace(".", "").trim();
				if (!text.isEmpty()) {
					khachCanTra = Double.parseDouble(text);
				}
			}

			// Lấy số tiền khách trả
			double tienKhachTra = 0;
			if (txtTienKhachTra != null && !txtTienKhachTra.getText().trim().isEmpty()) {
				String text = txtTienKhachTra.getText().replace(".", "").trim();
				if (!text.isEmpty()) {
					tienKhachTra = Double.parseDouble(text);
				}
			}

			// Tính tiền thừa
			double tienThua = tienKhachTra - khachCanTra;

			// Cập nhật label tiền thừa
			if (lblTienThuaTraKhach != null) {
				if (tienThua > 0) {
					lblTienThuaTraKhach.setText(dinhDangTien(tienThua));
					lblTienThuaTraKhach.setForeground(new Color(0, 150, 0));
				} else if (tienThua < 0) {
					lblTienThuaTraKhach.setText(dinhDangTien(Math.abs(tienThua)) + " (Thiếu)");
					lblTienThuaTraKhach.setForeground(Color.RED);
				} else {
					lblTienThuaTraKhach.setText("0");
					lblTienThuaTraKhach.setForeground(new Color(150, 150, 150));
				}
			}
		} catch (NumberFormatException ex) {
			// Không làm gì nếu nhập sai
		}
	}

	private JPanel taoDongKhachHang() {
		JPanel pnl = new JPanel();
		pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

		// Dòng 1: Label
		JPanel pnlLabel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		pnlLabel.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

		JLabel lbl = new JLabel("Khách hàng");
		lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		pnlLabel.add(lbl);

		// Dòng 2: TextField
		JPanel pnlTextField = new JPanel(new BorderLayout());
		pnlTextField.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlTextField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

		txtKhachHang = new JTextField(PLACEHOLDER_TIM_KIEM_KH);
		txtKhachHang.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtKhachHang.setForeground(new Color(150, 150, 150));
		txtKhachHang.setPreferredSize(new Dimension(0, 30));
		txtKhachHang.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1), new EmptyBorder(6, 10, 6, 10)));
		txtKhachHang.setEditable(false);
		txtKhachHang.setFocusable(false);
		txtKhachHang.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
		txtKhachHang.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (txtKhachHang.getText().equals(PLACEHOLDER_TIM_KIEM_KH)) {
					txtKhachHang.setText("");
					txtKhachHang.setForeground(MauGiaoDien.MAU_CHU_CHINH);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				// Đóng popup khi mất focus
				anKetQuaTimKiemKhachHang();
			}
		});

		pnlTextField.add(txtKhachHang, BorderLayout.CENTER);

		// Tạo popup tìm kiếm khách hàng
		taoPanelKetQuaTimKiemKhachHang();

		pnl.add(pnlLabel);
		pnl.add(Box.createVerticalStrut(5));
		pnl.add(pnlTextField);

		return pnl;
	}

	private void taoPanelKetQuaTimKiemKhachHang() {
		pnlNoiDungKhachHang = new JPanel();
		pnlNoiDungKhachHang.setLayout(new BoxLayout(pnlNoiDungKhachHang, BoxLayout.Y_AXIS));
		pnlNoiDungKhachHang.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JScrollPane scrKetQua = new JScrollPane(pnlNoiDungKhachHang);
		scrKetQua.setBorder(null);
		scrKetQua.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrKetQua.setPreferredSize(new Dimension(350, 200));

		popupKhachHang = new JPopupMenu();
		popupKhachHang.setLayout(new BorderLayout());
		popupKhachHang.add(scrKetQua, BorderLayout.CENTER);
		popupKhachHang.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		popupKhachHang.setFocusable(false);
	}

	private JPanel taoItemKetQuaTimKiemKhachHang(String ma, String hoTen, String sdt) {
		JPanel pnlItem = new JPanel(new BorderLayout(10, 0));
		pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlItem.setPreferredSize(new Dimension(330, 50));
		pnlItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
		pnlItem.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, MauGiaoDien.MAU_VIEN_NHE), new EmptyBorder(5, 10, 5, 10)));
		pnlItem.setCursor(new Cursor(Cursor.HAND_CURSOR));

		// Hover effect
		pnlItem.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseEntered(java.awt.event.MouseEvent e) {
				pnlItem.setBackground(MauGiaoDien.MAU_CHON);
			}

			@Override
			public void mouseExited(java.awt.event.MouseEvent e) {
				pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
			}

			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				chonKhachHangTuKetQua(ma, hoTen, sdt);
			}
		});

		// Thông tin khách hàng
		JPanel pnlThongTin = new JPanel();
		pnlThongTin.setLayout(new BoxLayout(pnlThongTin, BoxLayout.Y_AXIS));
		pnlThongTin.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JLabel lblTen = new JLabel(hoTen + " (" + ma + ")");
		lblTen.setFont(new Font("Segoe UI", Font.BOLD, 13));
		lblTen.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		JLabel lblSdt = new JLabel("SĐT: " + sdt);
		lblSdt.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblSdt.setForeground(MauGiaoDien.MAU_CHU_PHU);

		pnlThongTin.add(lblTen);
		pnlThongTin.add(Box.createVerticalStrut(3));
		pnlThongTin.add(lblSdt);

		pnlItem.add(pnlThongTin, BorderLayout.CENTER);

		return pnlItem;
	}

	public void anKetQuaTimKiemKhachHang() {
		if (popupKhachHang != null && popupKhachHang.isVisible()) {
			popupKhachHang.setVisible(false);
		}
		pnlNoiDungKhachHang.removeAll();
	}

	private void chonKhachHangTuKetQua(String ma, String hoTen, String sdt) {
		// Đánh dấu là đang set value (không phải user nhập)
		dangChonKhachHang = true;

		// Đóng popup
		anKetQuaTimKiemKhachHang();

		// Set text
		txtKhachHang.setText(hoTen + " - " + sdt + " (" + ma + ")");
		txtKhachHang.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		// Gọi controller để xử lý
		if (controller != null) {
			controller.chonKhachHang(ma);
		}

		// Bỏ focus khỏi txtKhachHang (chuyển focus sang component khác)
		SwingUtilities.invokeLater(() -> {
			// Chuyển focus sang nút xác nhận hoặc component khác
			if (btnXacNhan != null) {
				btnXacNhan.requestFocusInWindow();
			}
			// Reset flag sau khi đã hoàn tất
			dangChonKhachHang = false;
		});
	}

	private JPanel taoDongNhapLieu(String nhan, boolean batBuoc) {
		JPanel pnl = new JPanel(new BorderLayout(20, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

		JLabel lbl = new JLabel(nhan + (batBuoc ? " *" : ""));
		lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		lbl.setHorizontalAlignment(SwingConstants.LEFT);
		lbl.setPreferredSize(new Dimension(180, 30));

		JTextField txt = new JTextField();
		txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txt.setPreferredSize(new Dimension(180, 30));
		txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
				new EmptyBorder(6, 10, 6, 10)));
		txt.setEditable(false);
		txt.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
		txt.setHorizontalAlignment(JTextField.RIGHT);

		if (nhan.equals("Thời gian lập phiếu")) {
			txt.setText(layThoiGianHienTai());
			txtThoiGianLapPhieu = txt;
		} else if (nhan.equals("Mã phiếu đổi")) {
			txt.setText("PD000001");
			txtMaPhieuDoi = txt;
		} else if (nhan.equals("Mã hóa đơn")) {
			txt.setText("");
			txtMaHoaDon = txt;
		}

		pnl.add(lbl, BorderLayout.WEST);
		pnl.add(txt, BorderLayout.CENTER);

		return pnl;
	}

	private void themThongTinTien(JPanel pnlCha, String nhan, String giaTri, boolean dac) {
		JPanel pnl = new JPanel(new BorderLayout(10, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

		JLabel lblNhan = new JLabel(nhan);
		lblNhan.setFont(new Font("Segoe UI", dac ? Font.BOLD : Font.PLAIN, 14));
		lblNhan.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		lblNhan.setPreferredSize(new Dimension(190, 30));

		if (nhan.equals("Tiền thừa trả khách")) {
			lblTienThuaTraKhach = new JLabel(giaTri);
			lblTienThuaTraKhach.setFont(new Font("Segoe UI", Font.BOLD, 14));
			lblTienThuaTraKhach.setForeground(new Color(220, 53, 69));
			lblTienThuaTraKhach.setHorizontalAlignment(SwingConstants.RIGHT);
			pnl.add(lblNhan, BorderLayout.WEST);
			pnl.add(lblTienThuaTraKhach, BorderLayout.CENTER);
			pnlCha.add(pnl);
			return;
		}

		JTextField txtGiaTri = new JTextField(giaTri);
		txtGiaTri.setFont(new Font("Segoe UI", dac ? Font.BOLD : Font.PLAIN, 14));
		txtGiaTri.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		txtGiaTri.setHorizontalAlignment(SwingConstants.RIGHT);
		txtGiaTri.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
				new EmptyBorder(5, 10, 5, 10)));
		txtGiaTri.setEditable(false);
		txtGiaTri.setBackground(MauGiaoDien.MAU_NEN_DISABLED);

		if (nhan.equals("Tổng tiền hóa đơn")) {
			txtTongTienHoaDon = txtGiaTri;
		} else if (nhan.equals("Tổng tiền phiếu đổi")) {
			txtTongTienPhieuDoi = txtGiaTri;
		} else if (nhan.equals("Khách cần trả")) {
			txtKhachCanTra = txtGiaTri;
		}

		pnl.add(lblNhan, BorderLayout.WEST);
		pnl.add(txtGiaTri, BorderLayout.CENTER);
		pnlCha.add(pnl);
	}

	private JPanel taoDongGhiChu() {
		JPanel pnl = new JPanel(new BorderLayout(0, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

		txaGhiChu = new JTextArea(PLACEHOLDER_GHI_CHU, 3, 20);
		txaGhiChu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txaGhiChu.setForeground(new Color(150, 150, 150));
		txaGhiChu.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
				new EmptyBorder(8, 10, 8, 10)));
		txaGhiChu.setLineWrap(true);
		txaGhiChu.setWrapStyleWord(true);

		txaGhiChu.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (txaGhiChu.getText().equals(PLACEHOLDER_GHI_CHU)) {
					txaGhiChu.setText("");
					txaGhiChu.setForeground(MauGiaoDien.MAU_CHU_CHINH);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				if (txaGhiChu.getText().trim().isEmpty()) {
					txaGhiChu.setText(PLACEHOLDER_GHI_CHU);
					txaGhiChu.setForeground(new Color(150, 150, 150));
				}
			}
		});

		JScrollPane scrGhiChu = new JScrollPane(txaGhiChu);
		scrGhiChu.setBorder(null);
		pnl.add(scrGhiChu, BorderLayout.CENTER);

		return pnl;
	}

	private JSeparator taoSeparator() {
		JSeparator separator = new JSeparator();
		separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
		separator.setForeground(MauGiaoDien.MAU_VIEN_NHE);
		return separator;
	}

	private String layThoiGianHienTai() {
		return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
	}

	private String dinhDangTien(double soTien) {
		return String.format("%,.0f", soTien).replace(",", ".");
	}

	// ==================== GETTERS ====================
	public JTable getBangThuoc() {
		return bangThuoc;
	}

	public DefaultTableModel getMauBangThuoc() {
		return mauBangThuoc;
	}

	public JTextField getTxtTimKiemThuoc() {
		return txtTimKiemThuoc;
	}

	public NutTuyChinh getBtnXoaThuoc() {
		return btnXoaThuoc;
	}

	public JTextField getTxtKhachHang() {
		return txtKhachHang;
	}

	public JTextField getTxtMaPhieuDoi() {
		return txtMaPhieuDoi;
	}

	public JTextField getTxtThoiGianLapPhieu() {
		return txtThoiGianLapPhieu;
	}

	public JTextField getTxtMaHoaDon() {
		return txtMaHoaDon;
	}

	public JTextField getTxtTongTienHoaDon() {
		return txtTongTienHoaDon;
	}

	public JTextField getTxtTongTienPhieuDoi() {
		return txtTongTienPhieuDoi;
	}

	public JTextField getTxtKhachCanTra() {
		return txtKhachCanTra;
	}

	public JTextField getTxtTienKhachTra() {
		return txtTienKhachTra;
	}

	public JLabel getLblTienThuaTraKhach() {
		return lblTienThuaTraKhach;
	}

	public JCheckBox getChkInPhieuDoi() {
		return chkInPhieuDoi;
	}

	public JTextArea getTxaGhiChu() {
		return txaGhiChu;
	}

	public JTextField getTxtTimKiem() {
		return txtTimKiem;
	}

	public JButton getBtnScan() {
		return btnScan;
	}

	public NutTuyChinh getBtnXacNhan() {
		return btnXacNhan;
	}

	public TaoPhieuDoiThuocController getController() {
		return controller;
	}

	public boolean isDangChonKhachHang() {
		return dangChonKhachHang;
	}

	// ==================== PUBLIC METHODS ====================
	public void xoaTatCaThuoc() {
		if (mauBangThuoc != null) {
			mauBangThuoc.setRowCount(0);
		}
	}

	public String layGhiChu() {
		if (txaGhiChu != null) {
			String ghiChu = txaGhiChu.getText();
			return ghiChu.equals(PLACEHOLDER_GHI_CHU) ? "" : ghiChu;
		}
		return "";
	}

	public boolean coInPhieuDoi() {
		return chkInPhieuDoi != null && chkInPhieuDoi.isSelected();
	}

	public void datMaHoaDon(String maHoaDon) {
		if (txtMaHoaDon != null) {
			txtMaHoaDon.setText(maHoaDon);
		}
	}

	public String layMaHoaDon() {
		return txtMaHoaDon != null ? txtMaHoaDon.getText() : "";
	}

	public String layMaPhieuDoi() {
		return txtMaPhieuDoi != null ? txtMaPhieuDoi.getText() : "";
	}

	public void datThoiGianLapPhieu(String thoiGian) {
		if (txtThoiGianLapPhieu != null) {
			txtThoiGianLapPhieu.setText(thoiGian);
		}
	}

	public void datKhachHang(String ma, String hoTen, String sdt) {
		if (txtKhachHang != null) {
			// Đánh dấu là đang set value (không phải user nhập)
			dangChonKhachHang = true;

			txtKhachHang.setText(hoTen + " - " + sdt + " (" + ma + ")");
			txtKhachHang.setForeground(MauGiaoDien.MAU_CHU_CHINH);

			// Reset flag
			dangChonKhachHang = false;
		}
	}

	public void themDongThuoc(String maThuoc, String tenThuoc, String soLo, String hanSuDung, DonViTinh donViTinh,
			int soLuong, double donGia) {
		if (mauBangThuoc == null)
			return;

		int stt = mauBangThuoc.getRowCount() + 1;
		double thanhTien = soLuong * donGia;

		Object[] hangMoi = { stt, maThuoc, tenThuoc, soLo, hanSuDung, donViTinh, soLuong, dinhDangTien(donGia),
				dinhDangTien(thanhTien) };

		mauBangThuoc.addRow(hangMoi);
	}

	public double layTienKhachTra() {
		if (txtTienKhachTra != null && !txtTienKhachTra.getText().trim().isEmpty()) {
			try {
				String text = txtTienKhachTra.getText().replace(".", "").trim();
				return Double.parseDouble(text);
			} catch (NumberFormatException e) {
				return 0;
			}
		}
		return 0;
	}

	public void capNhatTongTien(double tongTienHoaDon, double tongTienPhieuDoi, double chenhLech) {
		// Cập nhật tổng tiền hóa đơn
		if (txtTongTienHoaDon != null) {
			txtTongTienHoaDon.setText(dinhDangTien(tongTienHoaDon));
		}

		// Cập nhật tổng tiền phiếu đổi
		if (txtTongTienPhieuDoi != null) {
			txtTongTienPhieuDoi.setText(dinhDangTien(tongTienPhieuDoi));
		}

		if (tongTienPhieuDoi < tongTienHoaDon) {
			// TRƯỜNG HỢP 1: Phiếu đổi rẻ hơn → Hoàn tiền cho khách

			// Khách cần trả = 0
			if (txtKhachCanTra != null) {
				txtKhachCanTra.setText("0");
				txtKhachCanTra.setForeground(new Color(150, 150, 150));
			}

			// Tiền khách trả = 0 và DISABLED
			if (txtTienKhachTra != null) {
				txtTienKhachTra.setText("0");
				txtTienKhachTra.setEditable(false);
				txtTienKhachTra.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
			}

			// Tiền thừa trả khách = Tiền hóa đơn - Tiền phiếu đổi
			double tienHoanLai = tongTienHoaDon - tongTienPhieuDoi;
			if (lblTienThuaTraKhach != null) {
				lblTienThuaTraKhach.setText(dinhDangTien(tienHoanLai));
				lblTienThuaTraKhach.setForeground(new Color(0, 150, 0)); // Màu xanh
			}

		} else {
			// TRƯỜNG HỢP 2: Phiếu đổi đắt hơn hoặc bằng → Khách trả thêm

			// Khách cần trả = Tiền phiếu đổi - Tiền hóa đơn
			double khachCanTra = tongTienPhieuDoi - tongTienHoaDon;
			if (txtKhachCanTra != null) {
				txtKhachCanTra.setText(dinhDangTien(khachCanTra));
				txtKhachCanTra.setForeground(new Color(220, 53, 69)); // Màu đỏ
			}

			// Tiền khách trả = ENABLED để nhập
			if (txtTienKhachTra != null) {
				txtTienKhachTra.setEditable(true);
				txtTienKhachTra.setBackground(MauGiaoDien.MAU_NEN_TRANG);
				// Tự động điền = khách cần trả
				if (txtTienKhachTra.getText().equals("0")) {
					txtTienKhachTra.setText("0");
				}
			}

			// Tiền thừa = 0 (chờ người dùng nhập tiền khách trả)
			if (lblTienThuaTraKhach != null) {
				lblTienThuaTraKhach.setText("0");
				lblTienThuaTraKhach.setForeground(new Color(150, 150, 150));
			}

			// Gọi tính tiền thừa ngay
			tinhTienThua();
		}
	}

	public void lamMoiForm() {
		xoaTatCaThuoc();

		if (txtTimKiem != null) {
			txtTimKiem.setText("");
		}

		if (txtKhachHang != null) {
			txtKhachHang.setText(PLACEHOLDER_TIM_KIEM_KH);
			txtKhachHang.setForeground(new Color(150, 150, 150));
		}

		if (txaGhiChu != null) {
			txaGhiChu.setText(PLACEHOLDER_GHI_CHU);
			txaGhiChu.setForeground(new Color(150, 150, 150));
		}

		if (chkInPhieuDoi != null) {
			chkInPhieuDoi.setSelected(true);
		}

		if (txtThoiGianLapPhieu != null) {
			txtThoiGianLapPhieu.setText(layThoiGianHienTai());
		}

		if (txtTienKhachTra != null) {
			txtTienKhachTra.setText("0");
		}

		datMaHoaDon("");
		capNhatTongTien(0, 0, 0);
	}
}