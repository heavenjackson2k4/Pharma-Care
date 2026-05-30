package gui.forms;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultCellEditor;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import com.toedter.calendar.JDateChooser;

import controller.TaoHoaDonController;
import entity.DonViTinh;
import entity.KhachHang;
import entity.Thuoc;
import gui.components.NutTuyChinh;
import utils.MauGiaoDien;
import utils.QuanLyPhien;
import utils.TaiIconSVG;

public class TaoHoaDonForm extends JPanel {
	private static final long serialVersionUID = 1L;

	// ==================== CONSTANTS ====================
	private static final String PLACEHOLDER_GHI_CHU = "Ghi chú...";
	private static final String PLACEHOLDER_TIM_KIEM = "Nhập mã thuốc, tên thuốc";
	private static final String LIEU_DUNG_MAC_DINH = "Sáng 1 viên, chiều 1 viên";
	private static final String REGEX_TEN_NGUOI = "^\\p{Lu}\\p{L}*(\\s\\p{Lu}\\p{L}*)*$";// Chữ cái và khoảng

	private static final String REGEX_TEN_CO_SO = "^\\p{Lu}\\p{L}*(\\s+\\p{Lu}\\p{L}*)*$"; // Chữ, số, khoảng trắng và
																							// ký tự đặc
	private static final String REGEX_CHUAN_DOAN = "^[\\p{L}\\s,]{2,100}$";
	private static final String REGEX_DIA_CHI = "^[\\p{L}0-9\\s,./-]+$";
	private static final String REGEX_CMND = "^\\d{12}$";
	private static final String REGEX_SDT = "^0[2-9]\\d{8}$";
	private static final String REGEX_CAN_NANG = "^\\s*(0*[1-9][0-9]{0,2}([.,]\\d{1,2})?|300)\\s*(kg|KG)?\\s*$";

	// ==================== COMPONENTS ====================
	// Components bảng thuốc
	private JTable tblThuoc;
	private DefaultTableModel mauBangThuoc;
	private JTextField txtTimKiem;
	private JButton btnScan;
	private JButton btnTimKiemIcon;
	private JPopupMenu popupKetQua;
	private JPanel pnlNoiDungKetQua;
	private NutTuyChinh btnXoaThuoc;

	// Components bán theo đơn
	private JCheckBox chkBanTheoDon;
	private JPanel pnlBanTheoDon;
	private JPanel pnlTrai;
	private JPanel pnlFormDonThuoc;
	private JPanel pnlTableDonThuoc;
	private JTable tblTheoDonThuoc;
	private DefaultTableModel mauBangTheoDonThuoc;
	private boolean dangHienThiTable = false;

	// Popup tìm kiếm cho bảng đơn thuốc
	private JPopupMenu popupTimKiemDonThuoc;
	private JPanel pnlNoiDungTimKiemDonThuoc;
	private Timer boHenThoiTimKiemDonThuoc;
	private int dongDangTimKiem = -1;
	private Map<Integer, String> mapDongThuocMaThuoc = new HashMap<>();
	private JTextField txtDangEditTenThuoc;
	private JDateChooser dateNgayKe;
	private JRadioButton rdoNam;
	private JRadioButton rdoNu;

	// Components thông tin hóa đơn
	private boolean dangChonKhachHang = false;
	private JLabel lblNguoiDung;
	private JTextField txtKhachHang;
	private JPopupMenu popupKhachHang;
	private JPanel pnlNoiDungKhachHang;
	private Timer boHenThoiTimKiemKhachHang;
	private KhachHang khachHangDaChon;
	private JLabel lblDiemTichLuy;
	private JButton btnDoiDiem;
	private JPanel pnlDiemTichLuy;
	private JTextField txtMaHoaDon;
	private JTextField txtThoiGianLap;
	private JTextField txtTongTien;
	private JTextField txtGiamGia;
	private JTextField txtKhachCanTra;
	private JComboBox<String> cboPhuongThucThanhToan;
	private JTextField txtTienKhachDua;
	private JTextField txtTienThuaTraKhach;
	private JCheckBox chkInPhieuTinhTien;
	private JTextArea txaGhiChu;
	private NutTuyChinh btnThanhToan;
	private JTextField txtThueVAT;

	// Controller
	private TaoHoaDonController controller;

	// Danh sách đơn vị tính để dùng cho bảng đơn thuốc
	private List<DonViTinh> danhSachDonViTinh;

	// ==================== CONSTRUCTOR ====================
	public TaoHoaDonForm() {
		khoiTao();
		controller = new TaoHoaDonController(this);
		khoiTaoKhachVangLai();
	}

	private void khoiTao() {
		setLayout(new BorderLayout(5, 5));
		setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);
		setBorder(new EmptyBorder(5, 5, 5, 5));

		pnlTrai = taoPanelBangThuoc();
		add(pnlTrai, BorderLayout.CENTER);

		JPanel pnlPhai = taoPanelThongTinHoaDon();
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
		pnl.add(pnlTimKiem, BorderLayout.NORTH);

		taoBangThuoc();
		JScrollPane scrTable = new JScrollPane(tblThuoc);
		scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
		scrTable.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);
		scrTable.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrTable.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

		pnl.add(scrTable, BorderLayout.CENTER);

		// Panel bán theo đơn
		pnlBanTheoDon = taoPanelBanTheoDon();
		pnlBanTheoDon.setVisible(false);
		pnl.add(pnlBanTheoDon, BorderLayout.SOUTH);

		return pnl;
	}

	private JPanel taoPanelTimKiem() {
		JPanel pnl = new JPanel(new BorderLayout(10, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Panel trái - ô tìm kiếm
		JPanel pnlTrai = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		pnlTrai.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlTimKiemWrapper = new JPanel(new BorderLayout());
		pnlTimKiemWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlTimKiemWrapper.setPreferredSize(new Dimension(600, 35));
		pnlTimKiemWrapper.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));

		// Icon tìm kiếm
		btnTimKiemIcon = new JButton();
		ImageIcon iconTim = TaiIconSVG.taiIconSVG("/icons/tim_kiem.svg", 18, 18, new Color(150, 150, 150));
		if (iconTim != null)
			btnTimKiemIcon.setIcon(iconTim);
		btnTimKiemIcon.setPreferredSize(new Dimension(40, 35));
		btnTimKiemIcon.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btnTimKiemIcon.setBorderPainted(false);
		btnTimKiemIcon.setFocusPainted(false);
		btnTimKiemIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnTimKiemIcon.setContentAreaFilled(false);

		// TextField tìm kiếm
		txtTimKiem = new JTextField(PLACEHOLDER_TIM_KIEM);
		txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtTimKiem.setForeground(new Color(150, 150, 150));
		txtTimKiem.setBorder(new EmptyBorder(5, 5, 5, 5));
		txtTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		txtTimKiem.setPreferredSize(new Dimension(700, 35));
		txtTimKiem.setMinimumSize(new Dimension(700, 35));

		// Nút scan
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

		pnlTimKiemWrapper.add(btnTimKiemIcon, BorderLayout.WEST);
		pnlTimKiemWrapper.add(txtTimKiem, BorderLayout.CENTER);
		pnlTimKiemWrapper.add(btnScan, BorderLayout.EAST);

		pnlTrai.add(pnlTimKiemWrapper);

		// Panel giữa - Checkbox bán theo đơn
		JPanel pnlGiua = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
		pnlGiua.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		chkBanTheoDon = new JCheckBox("Bán theo đơn");
		chkBanTheoDon.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		chkBanTheoDon.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		chkBanTheoDon.setFocusPainted(false);
		chkBanTheoDon.setCursor(new Cursor(Cursor.HAND_CURSOR));
		pnlGiua.add(chkBanTheoDon);

		// Panel phải - nút Xóa
		JPanel pnlPhai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		pnlPhai.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		btnXoaThuoc = new NutTuyChinh("Xóa thuốc", NutTuyChinh.LoaiNut.NGUY_HIEM);
		btnXoaThuoc.setPreferredSize(new Dimension(100, 35));
		pnlPhai.add(btnXoaThuoc);

		pnl.add(pnlTrai, BorderLayout.WEST);
		pnl.add(pnlGiua, BorderLayout.CENTER);
		pnl.add(pnlPhai, BorderLayout.EAST);

		return pnl;
	}

	private void resetToanBoDonThuoc() {
		// 1. Xóa toàn bộ thuốc trong bảng đơn
		xoaTatCaThuocTheoDon();

		// 2. Reset form nhập liệu (xóa text, reset ngày, radio, etc.)
		java.util.Map<String, Object> inputs = layTatCaInputFormDonThuoc();
		for (java.util.Map.Entry<String, Object> entry : inputs.entrySet()) {
			Object comp = entry.getValue();

			if (comp instanceof JTextField) {
				JTextField txt = (JTextField) comp;
				txt.setText("");
				// Reset màu viền nếu có validation
				txt.setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1), new EmptyBorder(5, 8, 5, 8)));
			} else if (comp instanceof JDateChooser) {
				JDateChooser date = (JDateChooser) comp;
				String label = entry.getKey();
				if (label.equals("Ngày kê")) {
					date.setDate(new java.util.Date()); // Hôm nay
				} else {
					date.setDate(null);
				}
			}
		}

		// 3. Reset radio button giới tính
		if (rdoNam != null)
			rdoNam.setSelected(false);
		if (rdoNu != null)
			rdoNu.setSelected(false);

		// 4. Reset toggle view về form (không hiện bảng)
		if (dangHienThiTable) {
			dangHienThiTable = false;
			pnlFormDonThuoc.setVisible(true);
			pnlTableDonThuoc.setVisible(false);
			// Cập nhật nút toggle
			Component[] comps = pnlFormDonThuoc.getComponents();
			for (Component c : comps) {
				if (c instanceof JPanel) {
					JPanel p = (JPanel) c;
					if (p.getComponentCount() > 0 && p.getComponent(0) instanceof JButton) {
						JButton btn = (JButton) p.getComponent(0);
						if (btn.getText().contains("Xem danh sách")) {
							btn.doClick(); // Reset về "Xem danh sách thuốc"
							break;
						}
					}
				}
			}
		}

		// 5. Reset các biến trạng thái
		mapDongThuocMaThuoc.clear();
		dongDangTimKiem = -1;
		if (txtDangEditTenThuoc != null) {
			txtDangEditTenThuoc = null;
		}

		System.out.println("Đã reset toàn bộ thông tin đơn thuốc.");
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
		popupKetQua.setBorder(
				BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
						BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		popupKetQua.setFocusable(false);
	}

	private JPanel taoItemKetQuaTimKiem(Thuoc thuoc) {
		JPanel pnlItem = new JPanel(new BorderLayout(10, 0));
		pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlItem.setPreferredSize(new Dimension(580, 50));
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
				chonThuocTuKetQua(thuoc);
			}
		});

		// Icon thuốc
		JPanel pnlAnh = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
		pnlAnh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlAnh.setPreferredSize(new Dimension(40, 40));

		JLabel lblAnh = new JLabel();
		ImageIcon iconThuoc = TaiIconSVG.taiIconSVG("/icons/thuoc.svg", 30, 30, MauGiaoDien.MAU_CHU_CHINH);
		if (iconThuoc != null) {
			lblAnh.setIcon(iconThuoc);
		} else {
			lblAnh.setText("💊");
			lblAnh.setFont(new Font("Segoe UI", Font.PLAIN, 20));
		}
		pnlAnh.add(lblAnh);

		// Thông tin thuốc
		JPanel pnlThongTin = new JPanel();
		pnlThongTin.setLayout(new BoxLayout(pnlThongTin, BoxLayout.Y_AXIS));
		pnlThongTin.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Dòng 1: Tên và giá
		JPanel pnlDong1 = new JPanel(new BorderLayout(5, 0));
		pnlDong1.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlDong1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

		JLabel lblTenThuoc = new JLabel(thuoc.getTenThuoc());
		lblTenThuoc.setFont(new Font("Segoe UI", Font.BOLD, 13));
		lblTenThuoc.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		JLabel lblGiaBan = new JLabel(dinhDangTien(thuoc.getGiaBan()) + " đ");
		lblGiaBan.setFont(new Font("Segoe UI", Font.BOLD, 13));
		lblGiaBan.setForeground(new Color(0, 150, 0));

		pnlDong1.add(lblTenThuoc, BorderLayout.WEST);
		pnlDong1.add(lblGiaBan, BorderLayout.EAST);

		// Dòng 2: Mã, ĐVT, Tồn kho
		JPanel pnlDong2 = new JPanel(new BorderLayout(10, 0));
		pnlDong2.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlDong2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

		JLabel lblMaThuoc = new JLabel("Mã: " + thuoc.getMa());
		lblMaThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblMaThuoc.setForeground(MauGiaoDien.MAU_CHU_PHU);

		String tenDVT = thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getTenDonViTinh() : "N/A";
		JLabel lblDVT = new JLabel("ĐVT: " + tenDVT);
		lblDVT.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblDVT.setForeground(MauGiaoDien.MAU_CHU_PHU);
		lblDVT.setHorizontalAlignment(SwingConstants.CENTER);

		JLabel lblSoLuong = new JLabel("Tồn: " + thuoc.getSoLuong());
		lblSoLuong.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblSoLuong.setForeground(thuoc.getSoLuong() > 0 ? MauGiaoDien.MAU_CHU_PHU : Color.RED);
		lblSoLuong.setHorizontalAlignment(SwingConstants.RIGHT);

		pnlDong2.add(lblMaThuoc, BorderLayout.WEST);
		pnlDong2.add(lblDVT, BorderLayout.CENTER);
		pnlDong2.add(lblSoLuong, BorderLayout.EAST);

		pnlThongTin.add(pnlDong1);
		pnlThongTin.add(Box.createVerticalStrut(3));
		pnlThongTin.add(pnlDong2);

		pnlItem.add(pnlAnh, BorderLayout.WEST);
		pnlItem.add(pnlThongTin, BorderLayout.CENTER);

		return pnlItem;
	}

	public void hienThiKetQuaTimKiem(List<Thuoc> danhSach) {
		pnlNoiDungKetQua.removeAll();

		if (danhSach == null || danhSach.isEmpty()) {
			JLabel lblKhongCoKetQua = new JLabel("Không tìm thấy thuốc phù hợp");
			lblKhongCoKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 13));
			lblKhongCoKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
			lblKhongCoKetQua.setHorizontalAlignment(SwingConstants.CENTER);
			lblKhongCoKetQua.setBorder(new EmptyBorder(15, 10, 15, 10));
			pnlNoiDungKetQua.add(lblKhongCoKetQua);
			popupKetQua.setPopupSize(600, 50);
		} else {
			int soLuongHienThi = Math.min(danhSach.size(), 8);
			for (int i = 0; i < soLuongHienThi; i++) {
				pnlNoiDungKetQua.add(taoItemKetQuaTimKiem(danhSach.get(i)));
			}

			if (danhSach.size() > 5) {
				JLabel lblThemKetQua = new JLabel("+ " + (danhSach.size() - 5) + " kết quả khác...");
				lblThemKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 11));
				lblThemKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
				lblThemKetQua.setHorizontalAlignment(SwingConstants.CENTER);
				lblThemKetQua.setBorder(new EmptyBorder(8, 10, 8, 10));
				pnlNoiDungKetQua.add(lblThemKetQua);
			}

			int chieuCao = Math.min(soLuongHienThi * 65 + (danhSach.size() > 8 ? 30 : 0), 700);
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

	private void chonThuocTuKetQua(Thuoc thuoc) {
		anKetQuaTimKiem();
		txtTimKiem.setText("");
		txtTimKiem.requestFocus();

		if (controller != null) {
			controller.themHoacTangSoLuongThuoc(thuoc);
		}
	}

	public void xoaThuocDaChon() {
		int[] cacHangDaChon = tblThuoc.getSelectedRows();
		if (cacHangDaChon.length == 0) {
			JOptionPane.showMessageDialog(this, "Vui lòng chọn thuốc cần xóa!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		int confirmResult = JOptionPane.showConfirmDialog(this,
				"Bạn có chắc chắn muốn xóa " + cacHangDaChon.length + " thuốc đã chọn?", "Xác nhận xóa",
				JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

		if (confirmResult == JOptionPane.YES_OPTION) {
			for (int i = cacHangDaChon.length - 1; i >= 0; i--) {
				mauBangThuoc.removeRow(cacHangDaChon[i]);
			}

			// Cập nhật lại STT
			for (int i = 0; i < mauBangThuoc.getRowCount(); i++) {
				mauBangThuoc.setValueAt(String.valueOf(i + 1), i, 0);
			}

			JOptionPane.showMessageDialog(this, "Đã xóa " + cacHangDaChon.length + " thuốc!", "Thông báo",
					JOptionPane.INFORMATION_MESSAGE);
		}
	}

	private void taoBangThuoc() {
		String[] tieuDe = { "#", "Mã thuốc", "Tên thuốc", "Đơn vị tính", "Số lượng", "Đơn giá", "Thành tiền",
				"Tồn kho" };

		mauBangThuoc = new DefaultTableModel(tieuDe, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int hang, int cot) {
				return cot == 4 || cot == 5; // Số lượng
			}
		};

		tblThuoc = new JTable(mauBangThuoc);
		tblThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		tblThuoc.setRowHeight(70);
		tblThuoc.setShowGrid(true);
		tblThuoc.setGridColor(MauGiaoDien.MAU_LUOI);
		tblThuoc.setSelectionBackground(MauGiaoDien.MAU_CHON);
		tblThuoc.setSelectionForeground(Color.BLACK);
		tblThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		tblThuoc.getTableHeader().setReorderingAllowed(false);

		int[] chieuRongCot = { 40, 100, 228, 130, 130, 120, 110, 110 };
		for (int i = 0; i < tblThuoc.getColumnCount(); i++) {
			tblThuoc.getColumnModel().getColumn(i).setPreferredWidth(chieuRongCot[i]);
			tblThuoc.getColumnModel().getColumn(i).setMinWidth(chieuRongCot[i]);
			tblThuoc.getColumnModel().getColumn(i).setMaxWidth(chieuRongCot[i]);
		}

		tblThuoc.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

		// Header
		JTableHeader header = tblThuoc.getTableHeader();
		header.setFont(new Font("Segoe UI", Font.BOLD, 13));
		header.setBackground(MauGiaoDien.MAU_TIM);
		header.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
		header.setDefaultRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable bang, Object gia, boolean chon, boolean coTieuDiem,
					int hang, int cot) {
				Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
				c.setBackground(MauGiaoDien.MAU_TIM);
				c.setForeground(MauGiaoDien.MAU_NEN_TRANG);
				c.setFont(new Font("Segoe UI", Font.BOLD, 13));
				if (gia == null || gia.toString().trim().isEmpty()) {
					((JLabel) c).setText("-");
				}
				if (cot == 4 || cot == 5 || cot == 6 || cot == 7) {
					((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
				} else {
					((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
				}

				((JLabel) c).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
				return c;
			}
		});

		// Cell renderer
		tblThuoc.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable bang, Object giaTri, boolean daChon,
					boolean coTieuDiem, int hang, int cot) {

				// THÊM xử lý cho cột 2 (Tên thuốc):
				if (cot == 2 && giaTri != null) {
					JPanel pnlOThuoc = new JPanel(new BorderLayout());
					pnlOThuoc.setBackground(daChon ? MauGiaoDien.MAU_CHON : MauGiaoDien.MAU_NEN_TRANG);
					pnlOThuoc.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

					String noiDung = giaTri.toString();
					String[] phanTach = noiDung.split("\\n");

					JPanel pnlNoiDungThuoc = new JPanel();
					pnlNoiDungThuoc.setLayout(new BoxLayout(pnlNoiDungThuoc, BoxLayout.Y_AXIS));
					pnlNoiDungThuoc.setOpaque(false);

					// Dòng 1: Tên thuốc
					if (phanTach.length >= 1) {
						JLabel lblTenThuoc = new JLabel(phanTach[0]);
						lblTenThuoc.setFont(new Font("Segoe UI", Font.BOLD, 14));
						lblTenThuoc.setForeground(daChon ? Color.BLACK : MauGiaoDien.MAU_CHU_CHINH);
						lblTenThuoc.setAlignmentX(Component.LEFT_ALIGNMENT);
						pnlNoiDungThuoc.add(lblTenThuoc);
						pnlNoiDungThuoc.add(Box.createVerticalStrut(8));
					}

					// Dòng 2: Liều dùng
					if (phanTach.length >= 2) {
						JPanel pnlLieuDung = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
						pnlLieuDung.setOpaque(false);
						pnlLieuDung.setAlignmentX(Component.LEFT_ALIGNMENT);

						JLabel lblNhanLieuDung = new JLabel("Liều dùng:");
						lblNhanLieuDung.setFont(new Font("Segoe UI", Font.PLAIN, 12));
						lblNhanLieuDung.setForeground(MauGiaoDien.MAU_CHU_PHU);

						JLabel lblLieuDung = new JLabel(phanTach[1]);
						lblLieuDung.setFont(new Font("Segoe UI", Font.PLAIN, 12));
						lblLieuDung.setForeground(MauGiaoDien.MAU_CHU_CHINH);

						pnlLieuDung.add(lblNhanLieuDung);
						pnlLieuDung.add(lblLieuDung);
						pnlNoiDungThuoc.add(pnlLieuDung);
					}

					pnlOThuoc.add(pnlNoiDungThuoc, BorderLayout.CENTER);
					return pnlOThuoc;
				}

				Component c = super.getTableCellRendererComponent(bang, giaTri, daChon, coTieuDiem, hang, cot);

				if (cot == 4 || cot == 5 || cot == 6) { // Số lượng, Đơn giá, Thành tiền
					((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
				} else if (cot == 0) { // STT
					((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
				} else { // Mã thuốc, Tên thuốc, ĐVT
					((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
				}

				((JLabel) c).setBorder(BorderFactory.createEmptyBorder(10, 10, 8, 10));

				if (daChon) {
					c.setBackground(MauGiaoDien.MAU_CHON);
					c.setForeground(Color.BLACK);
				} else {
					c.setBackground(MauGiaoDien.MAU_NEN_TRANG);
					c.setForeground(bang.getForeground());
				}

				return c;
			}
		});

		// Editor cho cột Số lượng (cột 3)
		JTextField txtSoLuong = new JTextField();
		txtSoLuong.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtSoLuong.setHorizontalAlignment(SwingConstants.RIGHT);
		txtSoLuong.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
		txtSoLuong.addKeyListener(new java.awt.event.KeyAdapter() {
			@Override
			public void keyTyped(java.awt.event.KeyEvent e) {
				char c = e.getKeyChar();
				if (!Character.isDigit(c) && c != java.awt.event.KeyEvent.VK_BACK_SPACE
						&& c != java.awt.event.KeyEvent.VK_DELETE) {
					e.consume();
				}
			}
		});

		tblThuoc.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(txtSoLuong));
		// THÊM EDITOR CHO CỘT ĐỚN GIÁ (CỘT 5)
		JTextField txtDonGia = new JTextField();
		txtDonGia.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtDonGia.setHorizontalAlignment(SwingConstants.RIGHT);
		txtDonGia.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

		// Chỉ cho phép nhập số
		txtDonGia.addKeyListener(new java.awt.event.KeyAdapter() {
			@Override
			public void keyTyped(java.awt.event.KeyEvent e) {
				char c = e.getKeyChar();
				String currentText = txtDonGia.getText();

				// Cho phép số, dấu chấm/phẩy (cho số thập phân), backspace và delete
				if (!Character.isDigit(c) && c != '.' && c != ',' && c != java.awt.event.KeyEvent.VK_BACK_SPACE
						&& c != java.awt.event.KeyEvent.VK_DELETE) {
					e.consume();
				}

				// Chỉ cho phép 1 dấu thập phân
				if ((c == '.' || c == ',') && (currentText.contains(".") || currentText.contains(","))) {
					e.consume();
				}
			}
		});

		// CUSTOM EDITOR ĐỂ TỰ ĐỘNG CẬP NHẬT THÀNH TIỀN KHI THAY ĐỔI ĐƠN GIÁ
		DefaultCellEditor editorDonGia = new DefaultCellEditor(txtDonGia) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean stopCellEditing() {
				String giaTriMoi = txtDonGia.getText().trim();

				try {
					// Xóa dấu phân cách hàng nghìn nếu có
					giaTriMoi = giaTriMoi.replaceAll("[,.]", "");

					if (!giaTriMoi.isEmpty()) {
						double donGiaMoi = Double.parseDouble(giaTriMoi);

						// Cập nhật giá trị đơn giá đã format
						super.stopCellEditing();

						// Tự động cập nhật thành tiền
						SwingUtilities.invokeLater(() -> {
							int hangDangSua = tblThuoc.getSelectedRow();
							if (hangDangSua >= 0) {
								// Lấy số lượng
								String soLuongStr = mauBangThuoc.getValueAt(hangDangSua, 4).toString();
								int soLuong = Integer.parseInt(soLuongStr.replaceAll("[^0-9]", ""));

								// Tính thành tiền (KHÔNG bao gồm thuế VAT)
								double thanhTien = donGiaMoi * soLuong;

								// Cập nhật đơn giá và thành tiền với format
								mauBangThuoc.setValueAt(dinhDangTien(donGiaMoi), hangDangSua, 5);
								mauBangThuoc.setValueAt(dinhDangTien(thanhTien), hangDangSua, 6);

								// Cập nhật tổng tiền hóa đơn
								if (controller != null) {
									controller.capNhatTongTienHoaDon();
								}
							}
						});

						return true;
					}
				} catch (NumberFormatException e) {
					JOptionPane.showMessageDialog(tblThuoc, "Đơn giá không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
					return false;
				}

				return super.stopCellEditing();
			}
		};

		tblThuoc.getColumnModel().getColumn(5).setCellEditor(editorDonGia);
	}

	// ==================== PANEL BÁN THEO ĐƠN ====================
	private JPanel taoPanelBanTheoDon() {
		JPanel pnl = new JPanel(new BorderLayout(0, 15));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
				new EmptyBorder(20, 20, 20, 20)));
		pnl.setPreferredSize(new Dimension(0, 320));

		// Panel tiêu đề
		JLabel lblTieuDe = new JLabel("Thông tin đơn thuốc");
		lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 16));
		lblTieuDe.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		JPanel pnlTieuDe = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		pnlTieuDe.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlTieuDe.add(lblTieuDe);

		pnl.add(pnlTieuDe, BorderLayout.NORTH);

		// Panel form thông tin đơn thuốc (CENTER sẽ chứa cả form và table)
		JPanel pnlForm = taoPanelFormDonThuoc();
		pnl.add(pnlForm, BorderLayout.CENTER);

		return pnl;
	}

	private JPanel taoPanelFormDonThuoc() {
		JPanel pnl = new JPanel(new BorderLayout(0, 10));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
				new EmptyBorder(5, 5, 5, 5)));

		// Panel form thông tin với GridBagLayout
		pnlFormDonThuoc = new JPanel(new GridBagLayout());
		pnlFormDonThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.BOTH;
		gbc.insets = new Insets(5, 10, 10, 5);
		gbc.weightx = 1.0;
		gbc.weighty = 0;
		gbc.ipady = 5;

		// ============= DÒNG 0 =============
		// Cột 0: Mã đơn thuốc
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.gridwidth = 1;
		pnlFormDonThuoc.add(taoDongInputForm("Mã đơn thuốc", "", false), gbc); // false = không cho edit

		// Cột 1: Ngày kê
		gbc.gridx = 1;
		pnlFormDonThuoc.add(taoDongInputForm("Ngày kê", "", true), gbc);

		// Cột 2: Bác sĩ kê đơn
		gbc.gridx = 2;
		pnlFormDonThuoc.add(taoDongInputForm("Bác sĩ kê đơn", "", true), gbc);

		// Cột 3-4: Cơ sở khám bệnh (span 2 cột)
		gbc.gridx = 3;
		gbc.gridwidth = 2;
		pnlFormDonThuoc.add(taoDongInputForm("Cơ sở khám bệnh", "", true), gbc);

		// Cột 5: Bệnh nhân
		gbc.gridx = 5;
		gbc.gridwidth = 1;
		pnlFormDonThuoc.add(taoDongInputForm("Bệnh nhân", "", true), gbc);

		// ============= DÒNG 1 =============
		// Cột 0-1: Chuẩn đoán (span 2 cột)
		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.gridwidth = 2;
		pnlFormDonThuoc.add(taoDongInputForm("Chuẩn đoán", "", true), gbc);

		// Cột 2: Ngày sinh
		gbc.gridx = 2;
		gbc.gridwidth = 1;
		pnlFormDonThuoc.add(taoDongInputForm("Ngày sinh", "", true), gbc);

		// Cột 3: Cân nặng (kg)
		gbc.gridx = 3;
		pnlFormDonThuoc.add(taoDongInputForm("Cân nặng (kg)", "", true), gbc);

		// Cột 4: Giới tính (radio)
		gbc.gridx = 4;
		pnlFormDonThuoc.add(taoDongGioiTinh(), gbc);

		// Cột 5: Người giám hộ
		gbc.gridx = 5;
		pnlFormDonThuoc.add(taoDongInputForm("Người giám hộ", "", true), gbc);

		// ============= DÒNG 2 =============
		// Cột 0-1: Địa chỉ (span 2 cột)
		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.gridwidth = 2;
		pnlFormDonThuoc.add(taoDongInputForm("Địa chỉ ", "", true), gbc);

		// Cột 2: CMND
		gbc.gridx = 2;
		gbc.gridwidth = 1;
		pnlFormDonThuoc.add(taoDongInputForm("CMND", "", true), gbc);

		// Cột 3: Điện thoại
		gbc.gridx = 3;
		pnlFormDonThuoc.add(taoDongInputForm("Điện thoại", "", true), gbc);

		// Cột 4: Bảo hiểm y tế (với radio Có/Không có)
		gbc.gridx = 4;
		pnlFormDonThuoc.add(taoDongBaoHiemYTe(), gbc);

		// Cột 5: Xem danh sách
		gbc.gridx = 5;
		pnlFormDonThuoc.add(taoNutToggleView(), gbc);

		pnl.add(pnlFormDonThuoc, BorderLayout.NORTH);

		// Bảng danh sách thuốc trong đơn (ẩn mặc định)
		pnlTableDonThuoc = taoPanelBangTheoDon();
		pnlTableDonThuoc.setVisible(false);
		pnl.add(pnlTableDonThuoc, BorderLayout.CENTER);

		return pnl;
	}

	private JPanel taoNutToggleView() {
		JPanel pnl = new JPanel(new BorderLayout(5, 5));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JLabel lbl = new JLabel(" ");
		lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));

		JButton btn = new JButton("Xem danh sách thuốc");
		btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		btn.setBackground(MauGiaoDien.MAU_TIM);
		btn.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		btn.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_TIM, 1));
		btn.setFocusPainted(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

		btn.addActionListener(e -> {
			dangHienThiTable = !dangHienThiTable;

			// Toggle hiển thị - QUAN TRỌNG: ẩn form khi hiện table và ngược lại
			pnlFormDonThuoc.setVisible(!dangHienThiTable);
			pnlTableDonThuoc.setVisible(dangHienThiTable);

			// Đổi text button
			btn.setText(dangHienThiTable ? "Xem thông tin" : "Xem danh sách thuốc");

			// Revalidate để cập nhật layout
			pnlBanTheoDon.revalidate();
			pnlBanTheoDon.repaint();
		});

		pnl.add(lbl, BorderLayout.NORTH);
		pnl.add(btn, BorderLayout.CENTER);

		return pnl;
	}

	private JPanel taoDongGioiTinh() {
		JPanel pnl = new JPanel(new BorderLayout(5, 5));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JLabel lbl = new JLabel("Giới tính *");
		lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
		lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		JPanel pnlRadio = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		pnlRadio.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		ButtonGroup group = new ButtonGroup();

		// LƯU REFERENCE
		rdoNam = new JRadioButton("Nam");
		rdoNam.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		rdoNam.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		rdoNam.setFocusPainted(false);

		rdoNu = new JRadioButton("Nữ");
		rdoNu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		rdoNu.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		rdoNu.setFocusPainted(false);

		group.add(rdoNam);
		group.add(rdoNu);

		pnlRadio.add(rdoNam);
		pnlRadio.add(rdoNu);

		pnl.add(lbl, BorderLayout.NORTH);
		pnl.add(pnlRadio, BorderLayout.CENTER);

		return pnl;
	}

	private JPanel taoDongBaoHiemYTe() {
		JPanel pnl = new JPanel(new BorderLayout(5, 5));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JLabel lbl = new JLabel("Bảo hiểm y tế");
		lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
		lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		JPanel pnlRadio = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		pnlRadio.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		ButtonGroup group = new ButtonGroup();

		JRadioButton rdoCo = new JRadioButton("Có");
		rdoCo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		rdoCo.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		rdoCo.setFocusPainted(false);

		JRadioButton rdoKhongCo = new JRadioButton("Không có");
		rdoKhongCo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		rdoKhongCo.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		rdoKhongCo.setFocusPainted(false);

		group.add(rdoCo);
		group.add(rdoKhongCo);

		pnlRadio.add(rdoCo);
		pnlRadio.add(rdoKhongCo);

		pnl.add(lbl, BorderLayout.NORTH);
		pnl.add(pnlRadio, BorderLayout.CENTER);

		return pnl;
	}

	private JPanel taoDongInputForm(String nhan, String giaTri, boolean coTheChinhSua) {
		JPanel pnl = new JPanel(new BorderLayout(5, 5));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JLabel lbl = new JLabel(nhan);
		lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
		lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		// Kiểm tra nếu là trường "Ngày kê" hoặc "Ngày sinh" thì dùng JDateChooser
		if (nhan.equals("Ngày kê") || nhan.equals("Ngày sinh")) {
			JDateChooser dateChooser = new JDateChooser();
			dateChooser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
			dateChooser.setDateFormatString("dd/MM/yyyy");
			dateChooser.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
			dateChooser.setBackground(MauGiaoDien.MAU_NEN_TRANG);

			// GIỚI HẠN NGÀY: Ngày kê tối đa = hôm nay, Ngày sinh tối đa = hôm nay - 1 năm
			java.util.Calendar maxCal = java.util.Calendar.getInstance();
			if (nhan.equals("Ngày sinh")) {
				maxCal.add(java.util.Calendar.YEAR, -1); // Ít nhất 1 tuổi
			}
			dateChooser.setMaxSelectableDate(maxCal.getTime());

			// Set ngày hiện tại cho "Ngày kê"
			if (nhan.equals("Ngày kê")) {
				dateChooser.setDate(new java.util.Date());
				dateNgayKe = dateChooser;
			}

			pnl.add(lbl, BorderLayout.NORTH);
			pnl.add(dateChooser, BorderLayout.CENTER);

			return pnl;
		}

		// Các trường khác vẫn dùng JTextField
		JTextField txt = new JTextField(giaTri);
		txt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
				new EmptyBorder(5, 8, 5, 8)));
		txt.setEditable(coTheChinhSua);
		txt.setBackground(coTheChinhSua ? MauGiaoDien.MAU_NEN_TRANG : MauGiaoDien.MAU_NEN_DISABLED);

		// THÊM VALIDATION CHO CÁC TRƯỜNG CẦN KIỂM TRA
		if (coTheChinhSua) {
			themValidationChoTextField(txt, nhan);
		}

		pnl.add(lbl, BorderLayout.NORTH);
		pnl.add(txt, BorderLayout.CENTER);

		return pnl;
	}

	private void themValidationChoTextField(JTextField txt, String nhanTruong) {
		txt.addKeyListener(new java.awt.event.KeyAdapter() {
			@Override
			public void keyReleased(java.awt.event.KeyEvent e) {
				String text = txt.getText();

				// Bỏ qua khi đang xóa
				if (text.isEmpty()) {
					txt.setBorder(BorderFactory.createCompoundBorder(
							BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1), new EmptyBorder(5, 8, 5, 8)));
					return;
				}

				boolean hopLe = true;
				String thongBaoLoi = "";

				// Kiểm tra theo từng loại trường
				if (nhanTruong.equals("Bác sĩ kê đơn") || nhanTruong.equals("Bệnh nhân")
						|| nhanTruong.equals("Người giám hộ")) {

					hopLe = text.matches(REGEX_TEN_NGUOI);
					if (!hopLe) {
						thongBaoLoi = "Chỉ chấp nhận chữ cái và khoảng trắng (2-100 ký tự)";
					}

				} else if (nhanTruong.equals("Chuẩn đoán")) {
					hopLe = text.matches(REGEX_CHUAN_DOAN);
					if (!hopLe) {
						thongBaoLoi = "Chỉ chấp nhận chữ cái và khoảng trắng (2-100 ký tự)";
					}
				} else if (nhanTruong.equals("Cơ sở khám bệnh")) {

					hopLe = text.matches(REGEX_TEN_CO_SO);
					if (!hopLe) {
						thongBaoLoi = "Chỉ chấp nhận chữ, số và ký tự , . - (5-200 ký tự)";
					}
				} else if (nhanTruong.equals("Địa chỉ")) {
					hopLe = text.matches(REGEX_DIA_CHI);
					if (!hopLe) {
						thongBaoLoi = "Địa chỉ không hợp lệ";
					}
				} else if (nhanTruong.equals("CMND")) {
					hopLe = text.matches(REGEX_CMND);
					if (!hopLe) {
						thongBaoLoi = "CMND không hợp lệ";
					}
				} else if (nhanTruong.equals("Điện thoại")) {
					hopLe = text.matches(REGEX_SDT);
					if (!hopLe) {
						thongBaoLoi = "Số điện thoại không hợp lệ";
					}
				} else if (nhanTruong.equals("Cân nặng (kg)")) {
					hopLe = text.matches(REGEX_CAN_NANG);
					if (!hopLe) {
						thongBaoLoi = "cân nặng  không hợp lệ";
					}
				}

				// Thay đổi viền theo kết quả
				if (hopLe) {
					txt.setBorder(BorderFactory.createCompoundBorder(
							BorderFactory.createLineBorder(MauGiaoDien.MAU_XANH_LA, 2), new EmptyBorder(5, 8, 5, 8)));
					txt.setToolTipText(null);
				} else {
					txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.RED, 2),
							new EmptyBorder(5, 8, 5, 8)));
					txt.setToolTipText(thongBaoLoi);
				}
			}
		});
	}

	private JPanel taoPanelBangTheoDon() {
		JPanel pnl = new JPanel(new BorderLayout(0, 10));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(new EmptyBorder(5, 5, 5, 5));

		// Panel header với 3 nút
		JPanel pnlHeader = new JPanel(new BorderLayout());
		pnlHeader.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlHeader.setPreferredSize(new Dimension(0, 40));

		// Nút Xem thông tin (bên trái)
		JButton btnXemThongTin = new JButton("← Xem thông tin");
		btnXemThongTin.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		btnXemThongTin.setBackground(MauGiaoDien.MAU_TIM);
		btnXemThongTin.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		btnXemThongTin.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_TIM, 1));
		btnXemThongTin.setFocusPainted(false);
		btnXemThongTin.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnXemThongTin.setPreferredSize(new Dimension(150, 35));

		btnXemThongTin.addActionListener(e -> {
			dangHienThiTable = false;
			pnlFormDonThuoc.setVisible(true);
			pnlTableDonThuoc.setVisible(false);
			pnlBanTheoDon.revalidate();
			pnlBanTheoDon.repaint();
		});

		// Panel chứa 2 nút bên phải
		JPanel pnlRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		pnlRight.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Nút Tạo dòng mới
		JButton btnTaoDongMoi = new JButton("+ Tạo dòng mới");
		btnTaoDongMoi.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		btnTaoDongMoi.setBackground(new Color(108, 117, 125));
		btnTaoDongMoi.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		btnTaoDongMoi.setBorder(BorderFactory.createLineBorder(new Color(108, 117, 125), 1));
		btnTaoDongMoi.setFocusPainted(false);
		btnTaoDongMoi.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnTaoDongMoi.setPreferredSize(new Dimension(140, 35));
		btnTaoDongMoi.addActionListener(e -> themDongThuocMoiVaoTheoDon());

		// THÊM NÚT XÓA DÒNG
		JButton btnXoaDong = new JButton("Xóa dòng");
		btnXoaDong.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		btnXoaDong.setBackground(new Color(220, 53, 69)); // Màu đỏ
		btnXoaDong.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		btnXoaDong.setBorder(BorderFactory.createLineBorder(new Color(220, 53, 69), 1));
		btnXoaDong.setFocusPainted(false);
		btnXoaDong.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnXoaDong.setPreferredSize(new Dimension(100, 35));
		btnXoaDong.addActionListener(e -> xoaCacDongThuocDaChon());

		// Nút Thêm vào hóa đơn
		JButton btnThemVaoHoaDon = new JButton("+ Thêm vào hóa đơn");
		btnThemVaoHoaDon.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		btnThemVaoHoaDon.setBackground(MauGiaoDien.MAU_XANH_LA);
		btnThemVaoHoaDon.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		btnThemVaoHoaDon.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_XANH_LA, 1));
		btnThemVaoHoaDon.setFocusPainted(false);
		btnThemVaoHoaDon.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnThemVaoHoaDon.setPreferredSize(new Dimension(160, 35));
		btnThemVaoHoaDon.addActionListener(e -> themCacThuocDaChonVaoHoaDon());

		pnlRight.add(btnTaoDongMoi);
		pnlRight.add(btnXoaDong);
		pnlRight.add(btnThemVaoHoaDon);

		JPanel pnlLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		pnlLeft.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlLeft.add(btnXemThongTin);

		pnlHeader.add(pnlLeft, BorderLayout.WEST);
		pnlHeader.add(pnlRight, BorderLayout.EAST);

		pnl.add(pnlHeader, BorderLayout.NORTH);

		// Bảng thuốc
		taoBangTheoDon();
		JScrollPane scrTable = new JScrollPane(tblTheoDonThuoc);
		scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
		scrTable.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);
		scrTable.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrTable.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

		pnl.add(scrTable, BorderLayout.CENTER);

		return pnl;
	}

	private void taoBangTheoDon() {
		String[] tieuDe = { "#", "Mã thuốc", "Tên thuốc", "Hoạt chất", "SL", "ĐVT", "Cách dùng" };

		mauBangTheoDonThuoc = new DefaultTableModel(tieuDe, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int hang, int cot) {
				return cot != 0 && cot != 1; // Cột # và Mã thuốc không edit được
			}
		};

		tblTheoDonThuoc = new JTable(mauBangTheoDonThuoc);
		tblTheoDonThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tblTheoDonThuoc.setRowHeight(35);
		tblTheoDonThuoc.setShowGrid(true);
		tblTheoDonThuoc.setGridColor(MauGiaoDien.MAU_LUOI);
		tblTheoDonThuoc.setSelectionBackground(MauGiaoDien.MAU_CHON);
		tblTheoDonThuoc.setSelectionForeground(Color.BLACK);
		tblTheoDonThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		tblTheoDonThuoc.getTableHeader().setReorderingAllowed(false);

		// Cố định kích thước cột
		int[] chieuRongCot = { 40, 100, 180, 200, 60, 100, 234 };
		for (int i = 0; i < tblTheoDonThuoc.getColumnCount(); i++) {
			tblTheoDonThuoc.getColumnModel().getColumn(i).setPreferredWidth(chieuRongCot[i]);
			tblTheoDonThuoc.getColumnModel().getColumn(i).setMinWidth(chieuRongCot[i]);
			tblTheoDonThuoc.getColumnModel().getColumn(i).setMaxWidth(chieuRongCot[i]);
		}
		tblTheoDonThuoc.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

		// Header
		JTableHeader header = tblTheoDonThuoc.getTableHeader();
		header.setFont(new Font("Segoe UI", Font.BOLD, 12));
		header.setBackground(MauGiaoDien.MAU_TIM);
		header.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		header.setPreferredSize(new Dimension(header.getPreferredSize().width, 35));

		// Tạo popup tìm kiếm
		taoPanelTimKiemDonThuoc();

		// ===== EDITOR CẢI TIẾN CHO CỘT TÊN THUỐC (Cột 2) =====
		txtDangEditTenThuoc = new JTextField();
		txtDangEditTenThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		txtDangEditTenThuoc.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

		DefaultCellEditor editorTenThuoc = new DefaultCellEditor(txtDangEditTenThuoc) {
			private static final long serialVersionUID = 1L;
			private String giaTriBanDau = "";
			private boolean daTuChonTuPopup = false;

			@Override
			public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
					int column) {
				dongDangTimKiem = row;
				giaTriBanDau = value != null ? value.toString() : "";
				daTuChonTuPopup = false; // Reset flag

				JTextField txt = (JTextField) super.getTableCellEditorComponent(table, value, isSelected, row, column);

				// Xóa listeners cũ
				for (var listener : txt.getKeyListeners()) {
					txt.removeKeyListener(listener);
				}

				// Thêm listener mới
				txt.addKeyListener(new java.awt.event.KeyAdapter() {
					@Override
					public void keyReleased(java.awt.event.KeyEvent e) {
						if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
							anPopupTimKiemDonThuoc();
						} else if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
							anPopupTimKiemDonThuoc();
						} else {
							// Reset flag khi user đang gõ
							daTuChonTuPopup = false;
							// Tìm kiếm khi nhập
							timKiemThuocChoTheoDon(txt.getText());
						}
					}
				});

				String displayText = value != null ? value.toString() : "";
				txt.setText(displayText);

				return txt;
			}

			@Override
			public boolean stopCellEditing() {
				String giaTriMoi = txtDangEditTenThuoc.getText().trim();

				// Nếu giá trị thay đổi và KHÔNG phải từ popup chọn thuốc
				if (!giaTriMoi.equals(giaTriBanDau) && !daTuChonTuPopup) {
					// Kiểm tra xem có phải vừa chọn từ popup không
					String maThuocHienTai = mapDongThuocMaThuoc.get(dongDangTimKiem);

					// Nếu đang có mã thuốc nhưng text thay đổi thủ công
					if (maThuocHienTai != null && !maThuocHienTai.isEmpty()) {
						// Đợi stopCellEditing hoàn thành rồi mới reset
						SwingUtilities.invokeLater(() -> {
							if (dongDangTimKiem >= 0 && dongDangTimKiem < mauBangTheoDonThuoc.getRowCount()) {
								// Kiểm tra xem text hiện tại có khớp với thuốc đã chọn không
								String maThuoc = mapDongThuocMaThuoc.get(dongDangTimKiem);
								if (maThuoc != null && controller != null && controller.layHoaDonDAO() != null) {
									Thuoc thuoc = controller.layHoaDonDAO().layThuocTheoMa(maThuoc);
									if (thuoc != null && !giaTriMoi.equals(thuoc.getTenThuoc())) {
										// Text không khớp -> reset tất cả
										mapDongThuocMaThuoc.remove(dongDangTimKiem);
										mauBangTheoDonThuoc.setValueAt("", dongDangTimKiem, 1); // Mã thuốc
										mauBangTheoDonThuoc.setValueAt("", dongDangTimKiem, 3); // Hoạt chất
										mauBangTheoDonThuoc.setValueAt("", dongDangTimKiem, 6); // Cách dùng
										System.out.println("⚠ Đã reset thông tin thuốc do thay đổi tên thủ công");
									}
								}
							}
						});
					}
				}

				return super.stopCellEditing();
			}

			// THÊM phương thức này để đánh dấu khi chọn từ popup
			public void datFlagChonTuPopup() {
				daTuChonTuPopup = true;
			}
		};

		tblTheoDonThuoc.getColumnModel().getColumn(2).setCellEditor(editorTenThuoc);

		// Gán ComboBox cho cột ĐVT nếu danhSachDonViTinh đã có
		if (danhSachDonViTinh != null && !danhSachDonViTinh.isEmpty()) {
			ganComboBoxDonViTinhChoBangTheoDon(danhSachDonViTinh);
		}
	}

	// ==================== TÌM KIẾM THUỐC CHO BẢNG ĐƠN THUỐC ====================

	private void taoPanelTimKiemDonThuoc() {
		pnlNoiDungTimKiemDonThuoc = new JPanel();
		pnlNoiDungTimKiemDonThuoc.setLayout(new BoxLayout(pnlNoiDungTimKiemDonThuoc, BoxLayout.Y_AXIS));
		pnlNoiDungTimKiemDonThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JScrollPane scrKetQua = new JScrollPane(pnlNoiDungTimKiemDonThuoc);
		scrKetQua.setBorder(null);
		scrKetQua.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrKetQua.setPreferredSize(new Dimension(350, 150));

		popupTimKiemDonThuoc = new JPopupMenu();
		popupTimKiemDonThuoc.setLayout(new BorderLayout());
		popupTimKiemDonThuoc.add(scrKetQua, BorderLayout.CENTER);
		popupTimKiemDonThuoc.setBorder(
				BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
						BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		popupTimKiemDonThuoc.setFocusable(false);
	}

	private void timKiemThuocChoTheoDon(String tuKhoa) {
		if (boHenThoiTimKiemDonThuoc != null && boHenThoiTimKiemDonThuoc.isRunning()) {
			boHenThoiTimKiemDonThuoc.stop();
		}

		boHenThoiTimKiemDonThuoc = new Timer(300, e -> {
			SwingUtilities.invokeLater(() -> {
				// Nếu từ khóa trống hoặc quá ngắn → ẨN POPUP
				if (tuKhoa.trim().isEmpty() || tuKhoa.length() < 2) {
					anPopupTimKiemDonThuoc();
					return;
				}

				try {
					if (controller != null && controller.layHoaDonDAO() != null) {
						List<Thuoc> danhSachThuoc = controller.layHoaDonDAO().timKiemThuoc(tuKhoa);

						// Phương thức này sẽ tự xử lý:
						// - Nếu có kết quả: hiển thị popup
						// - Nếu không có: ẩn popup
						hienThiKetQuaTimKiemDonThuoc(danhSachThuoc);
					}
				} catch (Exception ex) {
					System.err.println("Lỗi tìm kiếm thuốc: " + ex.getMessage());
					anPopupTimKiemDonThuoc(); // Ẩn popup khi có lỗi
				}
			});
		});

		boHenThoiTimKiemDonThuoc.setRepeats(false);
		boHenThoiTimKiemDonThuoc.start();
	}

	private void hienThiKetQuaTimKiemDonThuoc(List<Thuoc> danhSach) {
		pnlNoiDungTimKiemDonThuoc.removeAll();

		// Nếu không có kết quả → ẨN POPUP, KHÔNG HIỂN THỊ GÌ
		if (danhSach == null || danhSach.isEmpty()) {
			anPopupTimKiemDonThuoc(); // Đóng popup nếu đang mở
			return; // Không làm gì thêm
		}

		// Chỉ hiển thị khi CÓ kết quả
		int soLuongHienThi = Math.min(danhSach.size(), 5);

		for (int i = 0; i < soLuongHienThi; i++) {
			pnlNoiDungTimKiemDonThuoc.add(taoItemKetQuaTimKiemDonThuoc(danhSach.get(i)));
		}

		if (danhSach.size() > 5) {
			JLabel lblThemKetQua = new JLabel("+ " + (danhSach.size() - 5) + " kết quả khác...");
			lblThemKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 11));
			lblThemKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
			lblThemKetQua.setHorizontalAlignment(SwingConstants.CENTER);
			lblThemKetQua.setBorder(new EmptyBorder(8, 10, 8, 10));
			pnlNoiDungTimKiemDonThuoc.add(lblThemKetQua);
		}

		int chieuCao = Math.min(soLuongHienThi * 55 + (danhSach.size() > 5 ? 25 : 0), 300);
		popupTimKiemDonThuoc.setPopupSize(350, chieuCao);

		pnlNoiDungTimKiemDonThuoc.revalidate();
		pnlNoiDungTimKiemDonThuoc.repaint();

		if (!popupTimKiemDonThuoc.isVisible() && tblTheoDonThuoc.isEditing()) {
			// Hiển thị popup tại vị trí cell đang edit
			Rectangle cellRect = tblTheoDonThuoc.getCellRect(dongDangTimKiem, 2, true);
			Point location = tblTheoDonThuoc.getLocationOnScreen();
			popupTimKiemDonThuoc.setLocation(location.x + cellRect.x, location.y + cellRect.y + cellRect.height);
			popupTimKiemDonThuoc.setVisible(true);
		}
	}

	private JPanel taoItemKetQuaTimKiemDonThuoc(Thuoc thuoc) {
		JPanel pnlItem = new JPanel(new BorderLayout(10, 0));
		pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlItem.setPreferredSize(new Dimension(330, 55));
		pnlItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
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
				chonThuocChoTheoDon(thuoc);
			}
		});

		// Icon thuốc
		JPanel pnlAnh = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
		pnlAnh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlAnh.setPreferredSize(new Dimension(30, 30));

		JLabel lblAnh = new JLabel();
		ImageIcon iconThuoc = TaiIconSVG.taiIconSVG("/icons/thuoc.svg", 24, 24, MauGiaoDien.MAU_CHU_CHINH);
		if (iconThuoc != null) {
			lblAnh.setIcon(iconThuoc);
		} else {
			lblAnh.setText("💊");
			lblAnh.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		}
		pnlAnh.add(lblAnh);

		// Thông tin thuốc
		JPanel pnlThongTin = new JPanel();
		pnlThongTin.setLayout(new BoxLayout(pnlThongTin, BoxLayout.Y_AXIS));
		pnlThongTin.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Dòng 1: Tên và giá
		JPanel pnlDong1 = new JPanel(new BorderLayout(5, 0));
		pnlDong1.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlDong1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

		JLabel lblTenThuoc = new JLabel(thuoc.getTenThuoc());
		lblTenThuoc.setFont(new Font("Segoe UI", Font.BOLD, 11));
		lblTenThuoc.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		JLabel lblGiaBan = new JLabel(dinhDangTien(thuoc.getGiaBan()) + " đ");
		lblGiaBan.setFont(new Font("Segoe UI", Font.BOLD, 11));
		lblGiaBan.setForeground(new Color(0, 150, 0));

		pnlDong1.add(lblTenThuoc, BorderLayout.WEST);
		pnlDong1.add(lblGiaBan, BorderLayout.EAST);

		// Dòng 2: Mã, ĐVT, Tồn kho
		JPanel pnlDong2 = new JPanel(new BorderLayout(10, 0));
		pnlDong2.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlDong2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));

		JLabel lblMaThuoc = new JLabel("Mã: " + thuoc.getMa());
		lblMaThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 9));
		lblMaThuoc.setForeground(MauGiaoDien.MAU_CHU_PHU);

		String tenDVT = thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getTenDonViTinh() : "N/A";
		JLabel lblDVT = new JLabel("ĐVT: " + tenDVT);
		lblDVT.setFont(new Font("Segoe UI", Font.PLAIN, 9));
		lblDVT.setForeground(MauGiaoDien.MAU_CHU_PHU);
		lblDVT.setHorizontalAlignment(SwingConstants.CENTER);

		JLabel lblSoLuong = new JLabel("Tồn: " + thuoc.getSoLuong());
		lblSoLuong.setFont(new Font("Segoe UI", Font.PLAIN, 9));
		lblSoLuong.setForeground(thuoc.getSoLuong() > 0 ? MauGiaoDien.MAU_CHU_PHU : Color.RED);
		lblSoLuong.setHorizontalAlignment(SwingConstants.RIGHT);

		pnlDong2.add(lblMaThuoc, BorderLayout.WEST);
		pnlDong2.add(lblDVT, BorderLayout.CENTER);
		pnlDong2.add(lblSoLuong, BorderLayout.EAST);

		pnlThongTin.add(pnlDong1);
		pnlThongTin.add(Box.createVerticalStrut(2));
		pnlThongTin.add(pnlDong2);

		pnlItem.add(pnlAnh, BorderLayout.WEST);
		pnlItem.add(pnlThongTin, BorderLayout.CENTER);

		return pnlItem;
	}

	private void chonThuocChoTheoDon(Thuoc thuoc) {
		if (dongDangTimKiem >= 0 && dongDangTimKiem < mauBangTheoDonThuoc.getRowCount()) {
			// LƯU MÃ THUỐC VÀO MAP
			mapDongThuocMaThuoc.put(dongDangTimKiem, thuoc.getMa());

			// Đánh dấu là đang chọn từ popup (để editor không reset)
			if (tblTheoDonThuoc.isEditing()) {
				var editor = tblTheoDonThuoc.getCellEditor();
				if (editor != null && editor.getClass().getName().contains("$")) {
					// Set flag thông qua reflection hoặc đơn giản là stop editing trước
					try {
						var method = editor.getClass().getDeclaredMethod("datFlagChonTuPopup");
						method.setAccessible(true);
						method.invoke(editor);
					} catch (Exception e) {
						// Ignore - fallback method
					}
				}
			}

			// TỰ ĐỘNG ĐIỀN TẤT CẢ THÔNG TIN THUỐC VÀO DÒNG ĐANG CHỌN

			// Cột 1: Mã thuốc
			mauBangTheoDonThuoc.setValueAt(thuoc.getMa(), dongDangTimKiem, 1);

			// Cột 2: Tên thuốc
			mauBangTheoDonThuoc.setValueAt(thuoc.getTenThuoc(), dongDangTimKiem, 2);

			// Cột 3: Hoạt chất
			mauBangTheoDonThuoc.setValueAt(thuoc.getHoatChat(), dongDangTimKiem, 3);

			// Cột 5: ĐVT
			if (thuoc.getDonViTinh() != null) {
				mauBangTheoDonThuoc.setValueAt(thuoc.getDonViTinh(), dongDangTimKiem, 5);
			}

			// Cột 6: Cách dùng - TỰ ĐỘNG GÁN giá trị mặc định
			mauBangTheoDonThuoc.setValueAt(getLieuDungMacDinh(), dongDangTimKiem, 6);

			// Đóng popup
			anPopupTimKiemDonThuoc();

			// Stop editing và cập nhật giá trị trong text field
			if (tblTheoDonThuoc.isEditing()) {
				// Cập nhật text field của editor với tên thuốc mới
				if (txtDangEditTenThuoc != null) {
					txtDangEditTenThuoc.setText(thuoc.getTenThuoc());
				}

				// Stop editing để lưu giá trị
				tblTheoDonThuoc.getCellEditor().stopCellEditing();
			}

			// Force repaint để cập nhật hiển thị ngay lập tức
			SwingUtilities.invokeLater(() -> {
				tblTheoDonThuoc.repaint();
				tblTheoDonThuoc.revalidate();
			});

			System.out.println("✓ Đã tự động gán đầy đủ thông tin thuốc:");
			System.out.println("  - Mã: " + thuoc.getMa());
			System.out.println("  - Tên: " + thuoc.getTenThuoc());
			System.out.println("  - Hoạt chất: " + thuoc.getHoatChat());
			System.out.println(
					"  - ĐVT: " + (thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getTenDonViTinh() : "N/A"));
			System.out.println("  - Dòng: " + dongDangTimKiem);
		}
	}

	private void anPopupTimKiemDonThuoc() {
		if (popupTimKiemDonThuoc != null && popupTimKiemDonThuoc.isVisible()) {
			popupTimKiemDonThuoc.setVisible(false);
		}
		pnlNoiDungTimKiemDonThuoc.removeAll();
	}

	private void ganComboBoxDonViTinhChoBangTheoDon(List<DonViTinh> danhSachDVT) {
		if (tblTheoDonThuoc == null || danhSachDVT == null || danhSachDVT.isEmpty()) {
			return;
		}

		JComboBox<DonViTinh> cboDonViTinh = new JComboBox<>();
		for (DonViTinh dvt : danhSachDVT) {
			cboDonViTinh.addItem(dvt);
		}

		cboDonViTinh.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		cboDonViTinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		cboDonViTinh.setRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
					boolean cellHasFocus) {
				super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

				if (value instanceof DonViTinh) {
					DonViTinh dvt = (DonViTinh) value;
					setText(dvt.toString());
				}

				setBorder(new EmptyBorder(5, 10, 5, 10));
				return this;
			}
		});

		tblTheoDonThuoc.getColumnModel().getColumn(5).setCellEditor(new DefaultCellEditor(cboDonViTinh));
		System.out.println("✓ Đã gán ComboBox ĐVT cho bảng đơn thuốc");
	}

	private void themDongThuocMoiVaoTheoDon() {
		int stt = mauBangTheoDonThuoc.getRowCount() + 1;

		// Lấy đơn vị tính mặc định
		DonViTinh dvtMacDinh = null;
		if (danhSachDonViTinh != null && !danhSachDonViTinh.isEmpty()) {
			dvtMacDinh = danhSachDonViTinh.get(0);
		}

		mauBangTheoDonThuoc.addRow(new Object[] { String.valueOf(stt), // #
				"", // Mã thuốc
				"", // Tên thuốc
				"", // Hoạt chất
				"1", // SL
				dvtMacDinh, // ĐVT
				"" // Cách dùng
		});

		// Scroll đến dòng mới
		int lastRow = tblTheoDonThuoc.getRowCount() - 1;
		tblTheoDonThuoc.scrollRectToVisible(tblTheoDonThuoc.getCellRect(lastRow, 0, true));
	}

	private void xoaCacDongThuocDaChon() {
		int[] cacHangDaChon = tblTheoDonThuoc.getSelectedRows();

		if (cacHangDaChon.length == 0) {
			JOptionPane.showMessageDialog(this, "Vui lòng chọn ít nhất một dòng để xóa!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		int confirmResult = JOptionPane.showConfirmDialog(this,
				"Bạn có chắc chắn muốn xóa " + cacHangDaChon.length + " dòng đã chọn?", "Xác nhận xóa",
				JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

		if (confirmResult == JOptionPane.YES_OPTION) {
			// Xóa từ dưới lên trên để không bị lỗi index
			for (int i = cacHangDaChon.length - 1; i >= 0; i--) {
				int hang = cacHangDaChon[i];
				xoaDongThuocTheoDon(hang);
			}
			capNhatSoThuTuBangTheoDon();
			JOptionPane.showMessageDialog(this, "Đã xóa " + cacHangDaChon.length + " dòng!", "Thành công",
					JOptionPane.INFORMATION_MESSAGE);
		}

	}

	private void themCacThuocDaChonVaoHoaDon() {
		int[] cacHangDaChon = tblTheoDonThuoc.getSelectedRows();

		if (cacHangDaChon.length == 0) {
			JOptionPane.showMessageDialog(this, "Vui lòng chọn ít nhất một thuốc để thêm vào hóa đơn!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		int soThuocDaThemThanhCong = 0;
		StringBuilder thongBaoLoi = new StringBuilder();

		for (int hang : cacHangDaChon) {
			// Lấy mã thuốc từ map
			String maThuoc = mapDongThuocMaThuoc.get(hang);

			if (maThuoc == null || maThuoc.trim().isEmpty()) {
				String tenThuoc = mauBangTheoDonThuoc.getValueAt(hang, 2).toString();
				thongBaoLoi.append("- Dòng ").append(hang + 1).append(": \"").append(tenThuoc)
						.append("\" chưa có mã thuốc hợp lệ\n");
				continue;
			}

			// Lấy thông tin thuốc từ DB
			Thuoc thuoc = null;
			if (controller != null && controller.layHoaDonDAO() != null) {
				thuoc = controller.layHoaDonDAO().layThuocTheoMa(maThuoc);
			}

			if (thuoc == null) {
				thongBaoLoi.append("- Dòng ").append(hang + 1).append(": Không tìm thấy thông tin thuốc mã ")
						.append(maThuoc).append("\n");
				continue;
			}

			// Lấy thông tin từ bảng
			String soLuongStr = mauBangTheoDonThuoc.getValueAt(hang, 4).toString();
			Object dvtObj = mauBangTheoDonThuoc.getValueAt(hang, 5);
			String cachDung = mauBangTheoDonThuoc.getValueAt(hang, 6).toString();

			// Xử lý số lượng
			String soLuong = soLuongStr.replaceAll("[^0-9]", "");
			if (soLuong.isEmpty())
				soLuong = "1";

			// Xử lý đơn vị tính
			DonViTinh donVi = null;
			if (dvtObj instanceof DonViTinh) {
				donVi = (DonViTinh) dvtObj;
			} else if (thuoc.getDonViTinh() != null) {
				donVi = thuoc.getDonViTinh();
			} else if (danhSachDonViTinh != null && !danhSachDonViTinh.isEmpty()) {
				donVi = danhSachDonViTinh.get(0);
			}

			// Lấy giá từ thuốc
			double giaBan = thuoc.getGiaBan();
			int soLuongInt = Integer.parseInt(soLuong);
			double thanhTien = giaBan * soLuongInt;

			// Format: Tên\nLiều dùng
			String thuocInfo = String.format("%s\n%s", thuoc.getTenThuoc(),
					cachDung.isEmpty() ? getLieuDungMacDinh() : cachDung);

			String tenDVT = donVi != null ? donVi.getTenDonViTinh() : "N/A";
			String tonKhoText = thuoc.getSoLuong() + " " + tenDVT;
			mauBangThuoc.addRow(new Object[] { String.valueOf(mauBangThuoc.getRowCount() + 1), thuoc.getMa(), thuocInfo,
					donVi, soLuong, dinhDangTien(giaBan), dinhDangTien(thanhTien), tonKhoText });

			soThuocDaThemThanhCong++;
		}

		if (soThuocDaThemThanhCong > 0) {
			capNhatSoThuTuBangHoaDon();
			if (controller != null) {
				controller.capNhatTongTienHoaDon();
			}

			String thongBao = "Đã thêm " + soThuocDaThemThanhCong + " thuốc vào hóa đơn!";
			if (thongBaoLoi.length() > 0) {
				thongBao += "\n\nCác thuốc không thể thêm:\n" + thongBaoLoi.toString();
			}

			JOptionPane.showMessageDialog(this, thongBao,
					soThuocDaThemThanhCong == cacHangDaChon.length ? "Thành công" : "Cảnh báo",
					soThuocDaThemThanhCong == cacHangDaChon.length ? JOptionPane.INFORMATION_MESSAGE
							: JOptionPane.WARNING_MESSAGE);

			// Bỏ chọn các dòng đã thêm
			tblTheoDonThuoc.clearSelection();
		} else {
			JOptionPane.showMessageDialog(this, "Không thể thêm thuốc nào vào hóa đơn!\n\n" + thongBaoLoi.toString(),
					"Lỗi", JOptionPane.ERROR_MESSAGE);
		}
	}

	public void xoaDongThuocTheoDon(int hang) {
		if (hang >= 0 && hang < mauBangTheoDonThuoc.getRowCount()) {
			// Xóa mã thuốc khỏi map
			mapDongThuocMaThuoc.remove(hang);

			// Xóa dòng
			mauBangTheoDonThuoc.removeRow(hang);

			// Cập nhật lại map (giảm index của các dòng sau)
			java.util.Map<Integer, String> mapMoi = new java.util.HashMap<>();
			for (java.util.Map.Entry<Integer, String> entry : mapDongThuocMaThuoc.entrySet()) {
				int dongCu = entry.getKey();
				if (dongCu > hang) {
					mapMoi.put(dongCu - 1, entry.getValue());
				} else {
					mapMoi.put(dongCu, entry.getValue());
				}
			}
			mapDongThuocMaThuoc = mapMoi;

			// Cập nhật lại STT
			for (int i = 0; i < mauBangTheoDonThuoc.getRowCount(); i++) {
				mauBangTheoDonThuoc.setValueAt(String.valueOf(i + 1), i, 1);
			}
		}
	}

	public String layMaThuocTaiDong(int hang) {
		return mapDongThuocMaThuoc.get(hang);
	}

	private void capNhatSoThuTuBangHoaDon() {
		for (int i = 0; i < mauBangThuoc.getRowCount(); i++) {
			mauBangThuoc.setValueAt(String.valueOf(i + 1), i, 0);
		}
	}

	private void capNhatSoThuTuBangTheoDon() {
		for (int i = 0; i < mauBangTheoDonThuoc.getRowCount(); i++) {
			mauBangTheoDonThuoc.setValueAt(i + 1, i, 0);
		}
	}

	public void xoaTatCaThuocTheoDon() {
		if (mauBangTheoDonThuoc != null) {
			mauBangTheoDonThuoc.setRowCount(0);
		}
		mapDongThuocMaThuoc.clear();
	}

	public java.util.Map<String, Object> layTatCaInputFormDonThuoc() {
		java.util.Map<String, Object> mapInputs = new java.util.HashMap<>();

		if (pnlFormDonThuoc != null) {
			Component[] components = pnlFormDonThuoc.getComponents();
			for (Component comp : components) {
				if (comp instanceof JPanel) {
					JPanel panel = (JPanel) comp;
					Component[] subComps = panel.getComponents();
					JLabel label = null;
					Object inputComponent = null;

					for (Component subComp : subComps) {
						if (subComp instanceof JLabel) {
							label = (JLabel) subComp;
						} else if (subComp instanceof JTextField) {
							inputComponent = subComp;
						} else if (subComp instanceof JDateChooser) {
							inputComponent = subComp;
						}
					}

					if (label != null && inputComponent != null) {
						String key = label.getText().replace(" *", "").trim();
						mapInputs.put(key, inputComponent);
					}
				}
			}
		}

		return mapInputs;
	}

	public String layGioiTinhDaChon() {
		if (rdoNam != null && rdoNam.isSelected()) {
			return "Nam";
		} else if (rdoNu != null && rdoNu.isSelected()) {
			return "Nữ";
		}
		return "";
	}

	public String layBaoHiemYTeDaChon() {
		if (pnlFormDonThuoc == null)
			return "";

		Component[] components = pnlFormDonThuoc.getComponents();
		for (Component comp : components) {
			if (comp instanceof JPanel) {
				JPanel panel = (JPanel) comp;
				Component[] subComps = panel.getComponents();
				boolean foundLabel = false;

				for (Component subComp : subComps) {
					if (subComp instanceof JLabel) {
						JLabel lbl = (JLabel) subComp;
						if (lbl.getText().equals("Bảo hiểm y tế")) { // Khớp chính xác
							foundLabel = true;
							break;
						}
					}
				}

				if (foundLabel) {
					for (Component subComp : subComps) {
						if (subComp instanceof JPanel) {
							JPanel radioPanel = (JPanel) subComp;
							for (Component radio : radioPanel.getComponents()) {
								if (radio instanceof JRadioButton) {
									JRadioButton rdoBtn = (JRadioButton) radio;
									if (rdoBtn.isSelected()) {
										return rdoBtn.getText(); // "Có" hoặc "Không có"
									}
								}
							}
						}
					}
					break;
				}
			}
		}
		return "";
	}

	// ==================== PANEL THÔNG TIN HÓA ĐƠN ====================
	private JPanel taoPanelThongTinHoaDon() {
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

		// Khách hàng
		pnlNoiDung.add(taoDongNhapLieuKhachHang("Khách hàng", true));
		pnlNoiDung.add(Box.createVerticalStrut(5));

		// Mã hóa đơn
		pnlNoiDung.add(taoDongThongTinChiemNhin("Mã hóa đơn", "HD00000001"));
		pnlNoiDung.add(Box.createVerticalStrut(5));

		// Thời gian lập
		pnlNoiDung.add(taoDongThongTinChiemNhin("Thời gian lập", layThoiGianHienTai()));
		pnlNoiDung.add(Box.createVerticalStrut(10));

		// Thông tin tiền
		pnlNoiDung.add(taoSeparator());
		pnlNoiDung.add(Box.createVerticalStrut(10));

		themThongTinTien(pnlNoiDung, "Tổng tiền", "0", true);
		pnlNoiDung.add(Box.createVerticalStrut(5));

		themThongTinTien(pnlNoiDung, "Thuế VAT", "0", true);
		pnlNoiDung.add(Box.createVerticalStrut(5));

		themThongTinTien(pnlNoiDung, "Giảm giá", "0", true);
		pnlNoiDung.add(Box.createVerticalStrut(5));

		themThongTinTien(pnlNoiDung, "Khách cần trả", "0", true);
		pnlNoiDung.add(Box.createVerticalStrut(5));

		// Phương thức thanh toán
		pnlNoiDung.add(taoDongNhapLieu("Phương thức thanh toán", false, true));
		pnlNoiDung.add(Box.createVerticalStrut(5));

		themThongTinTien(pnlNoiDung, "Tiền khách đưa", "0", true);
		pnlNoiDung.add(Box.createVerticalStrut(5));

		themThongTinTien(pnlNoiDung, "Tiền thừa trả khách", "0", true);
		pnlNoiDung.add(Box.createVerticalStrut(10));

		// Thông tin phụ
		pnlNoiDung.add(taoSeparator());
		pnlNoiDung.add(Box.createVerticalStrut(10));

		// Checkbox in phiếu tính tiền
		JPanel pnlChkWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		pnlChkWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlChkWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

		chkInPhieuTinhTien = new JCheckBox("In phiếu tính tiền");
		chkInPhieuTinhTien.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		chkInPhieuTinhTien.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		chkInPhieuTinhTien.setFocusPainted(false);
		chkInPhieuTinhTien.setSelected(false);

		pnlChkWrapper.add(chkInPhieuTinhTien);
		pnlNoiDung.add(pnlChkWrapper);
		pnlNoiDung.add(Box.createVerticalStrut(5));

		// Ghi chú
		pnlNoiDung.add(taoDongGhiChu());
		pnlNoiDung.add(Box.createVerticalStrut(10));

		// Nút thanh toán
		btnThanhToan = new NutTuyChinh("Thanh toán", NutTuyChinh.LoaiNut.CHINH);
		btnThanhToan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		btnThanhToan.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
		btnThanhToan.setAlignmentX(Component.CENTER_ALIGNMENT);
		pnlNoiDung.add(btnThanhToan);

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

		lblNguoiDung = new JLabel(QuanLyPhien.layTheBien().layTenNhanVien());
		lblNguoiDung.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lblNguoiDung.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		lblNguoiDung.setBorder(new EmptyBorder(0, 10, 0, 0));

		pnl.add(lblNguoiDung);

		return pnl;
	}

	private JPanel taoDongNhapLieu(String nhan, boolean batBuoc, boolean laComboBox) {
		JPanel pnl = new JPanel(new BorderLayout(20, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

		JLabel lbl = new JLabel(nhan + (batBuoc ? " *" : ""));
		lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		lbl.setHorizontalAlignment(SwingConstants.LEFT);
		lbl.setPreferredSize(new Dimension(180, 30));

		if (laComboBox) {
			JComboBox<String> cbo = new JComboBox<>();
			cbo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
			cbo.setPreferredSize(new Dimension(180, 30));
			cbo.setBackground(MauGiaoDien.MAU_NEN_TRANG);
			cbo.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
			cbo.setRenderer(new DefaultListCellRenderer() {
				private static final long serialVersionUID = 1L;

				@Override
				public Component getListCellRendererComponent(JList<?> list, Object value, int index,
						boolean isSelected, boolean cellHasFocus) {
					super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
					setBorder(new EmptyBorder(5, 10, 5, 10));
					return this;
				}
			});

			if (nhan.equals("Phương thức thanh toán")) {
				cbo.addItem("Tiền mặt");
				cbo.addItem("Chuyển khoản");
				cbo.addItem("Thẻ");
				cboPhuongThucThanhToan = cbo;
			}

			pnl.add(lbl, BorderLayout.WEST);
			pnl.add(cbo, BorderLayout.CENTER);
		}

		return pnl;
	}

	private JPanel taoDongNhapLieuKhachHang(String nhan, boolean batBuoc) {
		JPanel pnl = new JPanel();
		pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

		// Label
		JLabel lbl = new JLabel(nhan + (batBuoc ? " *" : ""));
		lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		// TextField tìm kiếm khách hàng - QUAN TRỌNG: setPreferredSize và
		// setMaximumSize
		txtKhachHang = new JTextField("Khách vãng lai");
		txtKhachHang.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtKhachHang.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1), new EmptyBorder(6, 10, 6, 10)));

		// ĐẶT KÍCH THƯỚC ĐẦY ĐỦ
		txtKhachHang.setPreferredSize(new Dimension(Integer.MAX_VALUE, 35)); // Đặt chiều rộng cố định
		txtKhachHang.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
		txtKhachHang.setMinimumSize(new Dimension(Integer.MAX_VALUE, 35));
		txtKhachHang.setAlignmentX(Component.LEFT_ALIGNMENT);

		// Panel điểm tích lũy (ẩn mặc định)
		pnlDiemTichLuy = new JPanel(new BorderLayout(10, 0));
		pnlDiemTichLuy.setBackground(new Color(240, 248, 255));
		pnlDiemTichLuy.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(100, 149, 237), 1), new EmptyBorder(10, 10, 10, 10)));
		pnlDiemTichLuy.setPreferredSize(new Dimension(360, 45));
		pnlDiemTichLuy.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
		pnlDiemTichLuy.setAlignmentX(Component.LEFT_ALIGNMENT);
		pnlDiemTichLuy.setVisible(false);

		lblDiemTichLuy = new JLabel("Điểm tích lũy: 0");
		lblDiemTichLuy.setFont(new Font("Segoe UI", Font.BOLD, 13));
		lblDiemTichLuy.setForeground(new Color(25, 118, 210));
		lblDiemTichLuy.setPreferredSize(new Dimension(200, 25));

		btnDoiDiem = new JButton("Đổi điểm");
		btnDoiDiem.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		btnDoiDiem.setBackground(new Color(76, 175, 80));
		btnDoiDiem.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		btnDoiDiem.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
		btnDoiDiem.setPreferredSize(new Dimension(90, 30));
		btnDoiDiem.setFocusPainted(false);
		btnDoiDiem.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnDoiDiem.addActionListener(e -> xuLyDoiDiem());

		pnlDiemTichLuy.add(lblDiemTichLuy, BorderLayout.WEST);
		pnlDiemTichLuy.add(btnDoiDiem, BorderLayout.EAST);

		pnl.add(lbl);
		pnl.add(Box.createVerticalStrut(5));
		pnl.add(txtKhachHang);
		pnl.add(Box.createVerticalStrut(5));
		pnl.add(pnlDiemTichLuy);

		// Tạo popup tìm kiếm
		taoPanelKetQuaTimKiemKhachHang();

		// Đăng ký sự kiện
		dangKySuKienTimKiemKhachHang();

		return pnl;
	}

	// Tạo popup kết quả tìm kiếm khách hàng
	private void taoPanelKetQuaTimKiemKhachHang() {
		pnlNoiDungKhachHang = new JPanel();
		pnlNoiDungKhachHang.setLayout(new BoxLayout(pnlNoiDungKhachHang, BoxLayout.Y_AXIS));
		pnlNoiDungKhachHang.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JScrollPane scrKetQua = new JScrollPane(pnlNoiDungKhachHang);
		scrKetQua.setBorder(null);
		scrKetQua.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrKetQua.setPreferredSize(new Dimension(360, 200));

		popupKhachHang = new JPopupMenu();
		popupKhachHang.setLayout(new BorderLayout());
		popupKhachHang.add(scrKetQua, BorderLayout.CENTER);
		popupKhachHang.setBorder(
				BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
						BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		popupKhachHang.setFocusable(false);
		popupKhachHang.setLightWeightPopupEnabled(true);
	}

	// Đăng ký sự kiện tìm kiếm khách hàng
	private void dangKySuKienTimKiemKhachHang() {
		if (txtKhachHang == null)
			return;

		// Xử lý placeholder
		txtKhachHang.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				// Chỉ xóa placeholder khi đang là text mặc định
				if (txtKhachHang.getText().equals("Khách vãng lai")) {
					dangChonKhachHang = true;
					txtKhachHang.setText("");
					txtKhachHang.setForeground(MauGiaoDien.MAU_CHU_CHINH);
					SwingUtilities.invokeLater(() -> dangChonKhachHang = false);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				Timer timer = new Timer(200, event -> {
					if (!txtKhachHang.hasFocus()) {
						anPopupKhachHang();

						String textHienTai = txtKhachHang.getText().trim();

						if (textHienTai.isEmpty()
								&& (khachHangDaChon == null || khachHangDaChon.getMa().equals("KH00000000"))) {

							dangChonKhachHang = true;
							txtKhachHang.setText("Khách vãng lai");
							txtKhachHang.setForeground(new Color(150, 150, 150));

							if (controller != null && controller.layHoaDonDAO() != null) {
								try {
									KhachHang khachVangLai = controller.layHoaDonDAO().layKhachHangTheoMa("KH00000000");
									if (khachVangLai != null) {
										chonKhachHang(khachVangLai);
									}
								} catch (Exception ex) {
									System.err.println("Lỗi reset khách vãng lai: " + ex.getMessage());
								}
							}
							SwingUtilities.invokeLater(() -> dangChonKhachHang = false);
						}
					}
				});
				timer.setRepeats(false);
				timer.start();
			}
		});

		// Xử lý phím tắt
		txtKhachHang.addKeyListener(new java.awt.event.KeyAdapter() {
			@Override
			public void keyPressed(java.awt.event.KeyEvent e) {
				if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
					anPopupKhachHang();
					dangChonKhachHang = true;
					txtKhachHang.setText("Khách vãng lai");
					txtKhachHang.setForeground(new Color(150, 150, 150));

					if (controller != null && controller.layHoaDonDAO() != null) {
						try {
							KhachHang khachVangLai = controller.layHoaDonDAO().layKhachHangTheoMa("KH00000000");
							if (khachVangLai != null) {
								chonKhachHang(khachVangLai);
							}
						} catch (Exception ex) {
							System.err.println("Lỗi reset: " + ex.getMessage());
						}
					}
					SwingUtilities.invokeLater(() -> dangChonKhachHang = false);
				} else if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
					if (popupKhachHang.isVisible() && pnlNoiDungKhachHang.getComponentCount() > 0) {
						anPopupKhachHang();
					}
				}
			}
		});

		// Tìm kiếm real-time
		txtKhachHang.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			@Override
			public void insertUpdate(javax.swing.event.DocumentEvent e) {
				// CHỈ TÌM KIẾM KHI KHÔNG ĐANG CHỌN
				if (!dangChonKhachHang) {
					timKiemKhachHangVoiDelay();
				}
			}

			@Override
			public void removeUpdate(javax.swing.event.DocumentEvent e) {
				// CHỈ TÌM KIẾM KHI KHÔNG ĐANG CHỌN
				if (!dangChonKhachHang) {
					timKiemKhachHangVoiDelay();
				}
			}

			@Override
			public void changedUpdate(javax.swing.event.DocumentEvent e) {
				// CHỈ TÌM KIẾM KHI KHÔNG ĐANG CHỌN
				if (!dangChonKhachHang) {
					timKiemKhachHangVoiDelay();
				}
			}
		});
	}

	// Tìm kiếm khách hàng với delay
	private void timKiemKhachHangVoiDelay() {
		if (boHenThoiTimKiemKhachHang != null && boHenThoiTimKiemKhachHang.isRunning()) {
			boHenThoiTimKiemKhachHang.stop();
		}

		boHenThoiTimKiemKhachHang = new Timer(300, e -> {
			SwingUtilities.invokeLater(this::timKiemVaHienThiKhachHang);
		});
		boHenThoiTimKiemKhachHang.setRepeats(false);
		boHenThoiTimKiemKhachHang.start();
	}

	// Tìm kiếm và hiển thị khách hàng
	private void timKiemVaHienThiKhachHang() {
		String tuKhoa = txtKhachHang.getText().trim();

		System.out.println("Đang tìm kiếm: '" + tuKhoa + "' (Độ dài: " + tuKhoa.length() + ")");

		// KIỂM TRA: Bỏ qua nếu đang trong quá trình chọn khách hàng
		if (dangChonKhachHang) {
			System.out.println("Bỏ qua tìm kiếm vì đang chọn khách hàng");
			return;
		}

		// KIỂM TRA: Từ khóa quá ngắn hoặc là placeholder
		if (tuKhoa.isEmpty() || tuKhoa.equals("Khách vãng lai")) {
			System.out.println("Từ khóa không hợp lệ, không tìm kiếm");
			anPopupKhachHang();
			return;
		}

		// CHỜ USER NHẬP ÍT NHẤT 1 KÝ TỰ
		if (tuKhoa.length() < 1) {
			System.out.println("Từ khóa quá ngắn (" + tuKhoa.length() + " ký tự)");
			anPopupKhachHang();
			return;
		}

		try {
			if (controller != null && controller.layHoaDonDAO() != null) {
				List<KhachHang> danhSach = controller.layHoaDonDAO().timKiemKhachHang(tuKhoa);
				hienThiKetQuaTimKiemKhachHang(danhSach);
				// LỌC KẾT QUẢ: Chỉ hiển thị khách hàng có tên/SĐT chứa từ khóa
				List<KhachHang> ketQuaLoc = new ArrayList<>();
				String tuKhoaLower = tuKhoa.toLowerCase();

				for (KhachHang kh : danhSach) {
					String hoTen = kh.getHoTen().toLowerCase();
					String ma = kh.getMa().toLowerCase();
					String sdt = kh.getSdt() != null ? kh.getSdt() : "";

					// Chỉ thêm nếu thực sự match
					if (hoTen.contains(tuKhoaLower) || ma.contains(tuKhoaLower) || sdt.contains(tuKhoaLower)) {
						ketQuaLoc.add(kh);
					}
				}

				System.out.println("Tìm thấy " + ketQuaLoc.size() + " khách hàng");
				hienThiKetQuaTimKiemKhachHang(ketQuaLoc);
			} else {
				System.err.println("Controller hoặc DAO null!");
			}
		} catch (Exception e) {
			System.err.println("Lỗi tìm kiếm khách hàng: " + e.getMessage());
			e.printStackTrace();
			anPopupKhachHang();
		}
	}

	// Hiển thị kết quả tìm kiếm khách hàng
	private void hienThiKetQuaTimKiemKhachHang(List<KhachHang> danhSach) {
		pnlNoiDungKhachHang.removeAll();

		if (danhSach == null || danhSach.isEmpty()) {
			// HIỂN THỊ THÔNG BÁO KHÔNG CÓ KẾT QUẢ
			JLabel lblKhongCoKetQua = new JLabel("Không tìm thấy khách hàng phù hợp");
			lblKhongCoKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 13));
			lblKhongCoKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
			lblKhongCoKetQua.setHorizontalAlignment(SwingConstants.CENTER);
			lblKhongCoKetQua.setBorder(new EmptyBorder(15, 10, 15, 10));
			pnlNoiDungKhachHang.add(lblKhongCoKetQua);

			// Đặt kích thước popup nhỏ cho thông báo
			popupKhachHang.setPopupSize(360, 50);

			pnlNoiDungKhachHang.revalidate();
			pnlNoiDungKhachHang.repaint();

			// HIỂN THỊ POPUP với thông báo
			if (!popupKhachHang.isVisible()) {
				popupKhachHang.show(txtKhachHang, 0, txtKhachHang.getHeight());
			} else {
				popupKhachHang.pack();
			}

			return; // Kết thúc phương thức
		}

		int soLuongHienThi = Math.min(danhSach.size(), 5);
		for (int i = 0; i < soLuongHienThi; i++) {
			pnlNoiDungKhachHang.add(taoItemKetQuaTimKiemKhachHang(danhSach.get(i)));
		}

		if (danhSach.size() > 5) {
			JLabel lblThemKetQua = new JLabel("+ " + (danhSach.size() - 5) + " kết quả khác...");
			lblThemKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 11));
			lblThemKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
			lblThemKetQua.setHorizontalAlignment(SwingConstants.CENTER);
			lblThemKetQua.setBorder(new EmptyBorder(8, 10, 8, 10));
			pnlNoiDungKhachHang.add(lblThemKetQua);
		}

		int chieuCao = Math.min(soLuongHienThi * 60 + (danhSach.size() > 5 ? 30 : 0), 300);

		// QUAN TRỌNG: Đặt width của popup bằng với width của TextField
		int chieuRong = txtKhachHang.getWidth();
		if (chieuRong < 300)
			chieuRong = 360; // Fallback nếu chưa render

		popupKhachHang.setPopupSize(chieuRong, chieuCao);

		pnlNoiDungKhachHang.revalidate();
		pnlNoiDungKhachHang.repaint();

		if (!popupKhachHang.isVisible()) {
			// Hiển thị popup ngay dưới TextField
			popupKhachHang.show(txtKhachHang, 0, txtKhachHang.getHeight());
		}
	}

	// Tạo item kết quả tìm kiếm khách hàng
	private JPanel taoItemKetQuaTimKiemKhachHang(KhachHang khachHang) {
		JPanel pnlItem = new JPanel(new BorderLayout(10, 5));
		pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlItem.setPreferredSize(new Dimension(340, 60));
		pnlItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
		pnlItem.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, MauGiaoDien.MAU_VIEN_NHE), new EmptyBorder(8, 10, 8, 10)));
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
				chonKhachHang(khachHang);
			}
		});

		// Icon khách hàng
		JPanel pnlIcon = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
		pnlIcon.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlIcon.setPreferredSize(new Dimension(40, 40));

		JLabel lblIcon = new JLabel();
		ImageIcon iconKH = TaiIconSVG.taiIconSVG("/icons/nguoi_dung.svg", 30, 30, MauGiaoDien.MAU_CHU_CHINH);
		if (iconKH != null) {
			lblIcon.setIcon(iconKH);
		} else {
			lblIcon.setText("👤");
			lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 20));
		}
		pnlIcon.add(lblIcon);

		// Thông tin khách hàng
		JPanel pnlThongTin = new JPanel();
		pnlThongTin.setLayout(new BoxLayout(pnlThongTin, BoxLayout.Y_AXIS));
		pnlThongTin.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Dòng 1: Tên và điểm
		JPanel pnlDong1 = new JPanel(new BorderLayout(5, 0));
		pnlDong1.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlDong1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

		JLabel lblTen = new JLabel(khachHang.getHoTen());
		lblTen.setFont(new Font("Segoe UI", Font.BOLD, 13));
		lblTen.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		// Chỉ hiển thị điểm nếu không phải khách vãng lai
		JLabel lblDiem = new JLabel("");
		if (!khachHang.getMa().equals("KH00000000")) {
			lblDiem.setText("Điểm: " + khachHang.getDiemTichLuy());
			lblDiem.setFont(new Font("Segoe UI", Font.BOLD, 12));
			lblDiem.setForeground(new Color(255, 152, 0));
		}

		pnlDong1.add(lblTen, BorderLayout.WEST);
		pnlDong1.add(lblDiem, BorderLayout.EAST);

		// Dòng 2: Mã và SĐT
		JPanel pnlDong2 = new JPanel(new BorderLayout(10, 0));
		pnlDong2.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlDong2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

		JLabel lblMa = new JLabel("Mã: " + khachHang.getMa());
		lblMa.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblMa.setForeground(MauGiaoDien.MAU_CHU_PHU);

		String sdt = khachHang.getSdt() != null ? khachHang.getSdt() : "N/A";
		JLabel lblSDT = new JLabel("SĐT: " + sdt);
		lblSDT.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblSDT.setForeground(MauGiaoDien.MAU_CHU_PHU);
		lblSDT.setHorizontalAlignment(SwingConstants.RIGHT);

		pnlDong2.add(lblMa, BorderLayout.WEST);
		pnlDong2.add(lblSDT, BorderLayout.EAST);

		pnlThongTin.add(pnlDong1);
		pnlThongTin.add(Box.createVerticalStrut(3));
		pnlThongTin.add(pnlDong2);

		pnlItem.add(pnlIcon, BorderLayout.WEST);
		pnlItem.add(pnlThongTin, BorderLayout.CENTER);

		return pnlItem;
	}

	private void chonKhachHang(KhachHang khachHang) {
		// ĐẶT FLAG NGAY LẬP TỨC
		dangChonKhachHang = true;

		System.out.println("🎯 BẮT ĐẦU chọn khách hàng: " + khachHang.getHoTen());

		// Lưu khách hàng
		khachHangDaChon = khachHang;

		// Đóng popup TRƯỚC
		anPopupKhachHang();

		// Cập nhật text - flag đã được set nên không trigger tìm kiếm
		txtKhachHang.setText(khachHang.getHoTen());
		txtKhachHang.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		// Hiển thị điểm tích lũy nếu không phải khách vãng lai
		if (!khachHang.getMa().equals("KH00000000")) {
			lblDiemTichLuy.setText("Điểm tích lũy: " + khachHang.getDiemTichLuy());
			pnlDiemTichLuy.setVisible(true);
		} else {
			pnlDiemTichLuy.setVisible(false);
		}

		// Bật lại nút đổi điểm khi chọn khách hàng mới
		if (btnDoiDiem != null) {
			btnDoiDiem.setEnabled(khachHang.getDiemTichLuy() > 0);
		}

		System.out.println("✓ Đã chọn khách hàng: " + khachHang.getHoTen() + " - Điểm: " + khachHang.getDiemTichLuy());

		// RESET FLAG SAU MỘT DELAY ĐỦ DÀI (200ms)
		Timer resetTimer = new Timer(200, e -> {
			dangChonKhachHang = false;
			System.out.println("Đã reset flag dangChonKhachHang");
		});
		resetTimer.setRepeats(false);
		resetTimer.start();
	}

	/**
	 * Xử lý đổi điểm - ĐỔI TOÀN BỘ ĐIỂM Quy đổi: 100 điểm = 1,000 VNĐ (1 điểm = 10
	 * VNĐ)
	 */
	private void xuLyDoiDiem() {
		if (khachHangDaChon == null || khachHangDaChon.getMa().equals("KH00000000")) {
			JOptionPane.showMessageDialog(this, "Khách vãng lai không có điểm tích lũy!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		int diemHienTai = khachHangDaChon.getDiemTichLuy();
		if (diemHienTai <= 0) {
			JOptionPane.showMessageDialog(this, "Khách hàng không có điểm để đổi!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		// KIỂM TRA CÓ THUỐC TRONG HÓA ĐƠN CHƯA
		if (mauBangThuoc.getRowCount() == 0) {
			JOptionPane.showMessageDialog(this, "Vui lòng thêm thuốc vào hóa đơn trước khi đổi điểm!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		double tienGiamGia = diemHienTai * 10.0;
		double tongTien = layGiaTriTien(txtTongTien);
		double giamGiaHienTai = layGiaTriTien(txtGiamGia);
		double giaTriToiDa = tongTien - giamGiaHienTai;

		// KIỂM TRA TỔNG TIỀN
		if (tongTien <= 0) {
			JOptionPane.showMessageDialog(this, "Hóa đơn chưa có giá trị!\nVui lòng thêm thuốc trước khi đổi điểm.",
					"Thông báo", JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (tienGiamGia > giaTriToiDa) {
			JOptionPane.showMessageDialog(this, String.format("Số điểm quá lớn so với giá trị hóa đơn!\n\n"
					+ "• Điểm hiện có: %d điểm\n" + "• Giá trị quy đổi: %s VNĐ\n" + "• Tổng tiền hóa đơn: %s VNĐ\n"
					+ "• Có thể giảm tối đa: %s VNĐ\n\n" + "Vui lòng mua thêm sản phẩm hoặc thanh toán hóa đơn khác!",
					diemHienTai, dinhDangTien(tienGiamGia), dinhDangTien(tongTien), dinhDangTien(giaTriToiDa)),
					"Không thể đổi điểm", JOptionPane.WARNING_MESSAGE);
			return;
		}

		// Xác nhận đổi điểm
		int confirmResult = JOptionPane.showConfirmDialog(this,
				String.format("Đổi TẤT CẢ điểm tích lũy?\n\n" + "• Điểm hiện có: %d điểm\n"
						+ "• Giá trị quy đổi: %s VNĐ\n" + "• Quy tắc: 100 điểm = 1,000 VNĐ", diemHienTai,
						dinhDangTien(tienGiamGia)),
				"Xác nhận đổi điểm", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

		if (confirmResult != JOptionPane.YES_OPTION) {
			return;
		}
		// CẬP NHẬT ĐIỂM VÀO DATABASE NGAY LẬP TỨC
		if (controller != null && controller.layHoaDonDAO() != null) {
			try {
				boolean capNhatThanhCong = controller.layHoaDonDAO().capNhatDiemTichLuy(khachHangDaChon.getMa(), 0 // Đặt
																													// điểm
																													// =
																													// 0
																													// sau
																													// khi
																													// đổi
				);

				if (!capNhatThanhCong) {
					JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật điểm vào database!\nVui lòng thử lại.", "Lỗi",
							JOptionPane.ERROR_MESSAGE);
					return;
				}

				System.out.println("✓ Đã cập nhật điểm xuống 0 trong DB cho KH: " + khachHangDaChon.getMa());

			} catch (Exception e) {
				System.err.println("✗ Lỗi cập nhật điểm vào DB: " + e.getMessage());
				e.printStackTrace();
				JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật điểm: " + e.getMessage(), "Lỗi",
						JOptionPane.ERROR_MESSAGE);
				return;
			}
		}
		// Cập nhật giảm giá
		double giamGiaMoi = giamGiaHienTai + tienGiamGia;
		txtGiamGia.setText(dinhDangTien(giamGiaMoi));

		// Cập nhật điểm tạm thời (về 0)
		khachHangDaChon.setDiemTichLuy(0);
		lblDiemTichLuy.setText("Điểm tích lũy: 0");

		// Vô hiệu hóa nút đổi điểm (đã đổi hết)
		btnDoiDiem.setEnabled(false);

		// Cập nhật tổng tiền
		if (controller != null) {
			controller.capNhatTongTienHoaDon();
		}

		JOptionPane.showMessageDialog(this,
				String.format("Đã đổi %d điểm thành %s VNĐ giảm giá!", diemHienTai, dinhDangTien(tienGiamGia)),
				"Thành công", JOptionPane.INFORMATION_MESSAGE);

		System.out.println(String.format(" Đổi điểm: %d điểm → %s VNĐ", diemHienTai, dinhDangTien(tienGiamGia)));
	}

	// Ẩn popup khách hàng
	private void anPopupKhachHang() {
		if (popupKhachHang != null && popupKhachHang.isVisible()) {
			popupKhachHang.setVisible(false);
		}
		pnlNoiDungKhachHang.removeAll();
	}

	// Lấy giá trị tiền từ TextField
	private double layGiaTriTien(JTextField textField) {
		if (textField == null)
			return 0;
		try {
			String text = textField.getText().replaceAll("[,.]", "");
			return text.isEmpty() ? 0 : Double.parseDouble(text);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	public void resetKhachHang() {
		if (txtKhachHang != null) {
			// Reset về khách vãng lai
			if (controller != null && controller.layHoaDonDAO() != null) {
				try {
					KhachHang khachVangLai = controller.layHoaDonDAO().layKhachHangTheoMa("KH00000000");
					if (khachVangLai != null) {
						txtKhachHang.setText(khachVangLai.getHoTen());
						khachHangDaChon = khachVangLai;
					}
				} catch (Exception e) {
					txtKhachHang.setText("Khách vãng lai");
					khachHangDaChon = null;
				}
			} else {
				txtKhachHang.setText("Khách vãng lai");
				khachHangDaChon = null;
			}

			// Ẩn panel điểm tích lũy
			if (pnlDiemTichLuy != null) {
				pnlDiemTichLuy.setVisible(false);
			}

			// Bật lại nút đổi điểm
			if (btnDoiDiem != null) {
				btnDoiDiem.setEnabled(true);
			}
		}
	}

	private JPanel taoDongThongTinChiemNhin(String nhan, String giaTri) {
		JPanel pnl = new JPanel(new BorderLayout(20, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

		JLabel lbl = new JLabel(nhan);
		lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		lbl.setPreferredSize(new Dimension(180, 30));

		JTextField txt = new JTextField(giaTri);
		txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txt.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
				new EmptyBorder(6, 10, 6, 10)));
		txt.setEditable(false);
		txt.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
		txt.setHorizontalAlignment(JTextField.RIGHT);

		if (nhan.equals("Mã hóa đơn")) {
			txtMaHoaDon = txt;
		} else if (nhan.equals("Thời gian lập")) {
			txtThoiGianLap = txt;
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

		boolean coTheChinhSua = nhan.equals("Giảm giá") || nhan.equals("Tiền khách đưa");

		JTextField txtGiaTri = new JTextField(giaTri);
		txtGiaTri.setFont(new Font("Segoe UI", dac ? Font.BOLD : Font.PLAIN, 14));
		txtGiaTri.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		txtGiaTri.setHorizontalAlignment(SwingConstants.RIGHT);
		txtGiaTri.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1), new EmptyBorder(5, 10, 5, 10)));
		txtGiaTri.setEditable(coTheChinhSua);

		if (coTheChinhSua) {
			txtGiaTri.setBackground(MauGiaoDien.MAU_NEN_TRANG);
			txtGiaTri.setCaretColor(MauGiaoDien.MAU_CHU_CHINH);
		} else {
			txtGiaTri.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
		}

		if (nhan.equals("Tổng tiền")) {
			txtTongTien = txtGiaTri;
		} else if (nhan.equals("Thuế VAT")) {
			txtThueVAT = txtGiaTri;
		} else if (nhan.equals("Giảm giá")) {
			txtGiamGia = txtGiaTri;
		} else if (nhan.equals("Khách cần trả")) {
			txtKhachCanTra = txtGiaTri;
		} else if (nhan.equals("Tiền khách đưa")) {
			txtTienKhachDua = txtGiaTri;
		} else if (nhan.equals("Tiền thừa trả khách")) {
			txtTienThuaTraKhach = txtGiaTri;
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
		txaGhiChu.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1), new EmptyBorder(8, 10, 8, 10)));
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

	// ==================== PUBLIC METHODS ====================
	public void xoaTatCaThuoc() {
		if (mauBangThuoc != null) {
			mauBangThuoc.setRowCount(0);
		}
	}

	public String layPhuongThucThanhToanDaChon() {
		if (cboPhuongThucThanhToan != null && cboPhuongThucThanhToan.getSelectedItem() != null) {
			return cboPhuongThucThanhToan.getSelectedItem().toString();
		}
		return "Tiền mặt";
	}

	public String layGhiChu() {
		if (txaGhiChu != null) {
			String ghiChu = txaGhiChu.getText();
			return ghiChu.equals(PLACEHOLDER_GHI_CHU) ? "" : ghiChu;
		}
		return "";
	}

	private void khoiTaoKhachVangLai() {
		if (controller != null && controller.layHoaDonDAO() != null) {
			try {
				KhachHang khachVangLai = controller.layHoaDonDAO().layKhachHangTheoMa("KH00000000");
				if (khachVangLai != null) {
					khachHangDaChon = khachVangLai;
					txtKhachHang.setText(khachVangLai.getHoTen());
					txtKhachHang.setForeground(new Color(150, 150, 150));
					pnlDiemTichLuy.setVisible(false);
				}
			} catch (Exception e) {
				System.err.println("Lỗi khởi tạo khách vãng lai: " + e.getMessage());
			}
		}

	}

	public String getLieuDungMacDinh() {
		return LIEU_DUNG_MAC_DINH;
	}

	// ==================== GETTERS ====================
	public JTable getTblThuoc() {
		return tblThuoc;
	}

	public DefaultTableModel getMauBangThuoc() {
		return mauBangThuoc;
	}

	public JTextField getTxtTimKiem() {
		return txtTimKiem;
	}

	public JButton getBtnScan() {
		return btnScan;
	}

	public JButton getBtnTimKiemIcon() {
		return btnTimKiemIcon;
	}

	public NutTuyChinh getBtnXoaThuoc() {
		return btnXoaThuoc;
	}

	public JCheckBox getChkBanTheoDon() {
		return chkBanTheoDon;
	}

	public JPanel getPnlBanTheoDon() {
		return pnlBanTheoDon;
	}

	public JPanel getPnlTrai() {
		return pnlTrai;
	}

	public JLabel getLblNguoiDung() {
		return lblNguoiDung;
	}

	public void setKhachHangDaChon(KhachHang kh) {
		this.khachHangDaChon = kh;
	}

	public KhachHang getKhachHangDaChon() {
		return khachHangDaChon;
	}

	public JTextField getTxtKhachHang() {
		return txtKhachHang;
	}

	public JPanel getPnlDiemTichLuy() {
		return pnlDiemTichLuy;
	}

	public JLabel getLblDiemTichLuy() {
		return lblDiemTichLuy;
	}

	public JTextField getTxtMaHoaDon() {
		return txtMaHoaDon;
	}

	public JTextField getTxtThoiGianLap() {
		return txtThoiGianLap;
	}

	public JTextField getTxtTongTien() {
		return txtTongTien;
	}

	public JTextField getTxtGiamGia() {
		return txtGiamGia;
	}

	public JTextField getTxtKhachCanTra() {
		return txtKhachCanTra;
	}

	public JComboBox<String> getCboPhuongThucThanhToan() {
		return cboPhuongThucThanhToan;
	}

	public JTextField getTxtTienKhachDua() {
		return txtTienKhachDua;
	}

	public JTextField getTxtTienThuaTraKhach() {
		return txtTienThuaTraKhach;
	}

	public JCheckBox getChkInPhieuTinhTien() {
		return chkInPhieuTinhTien;
	}

	public JTextArea getTxaGhiChu() {
		return txaGhiChu;
	}

	public NutTuyChinh getBtnThanhToan() {
		return btnThanhToan;
	}

	public TaoHoaDonController getController() {
		return controller;
	}

	public JPanel getPnlFormDonThuoc() {
		return pnlFormDonThuoc;
	}

	// Getters cho bảng đơn thuốc
	public JTable getTblTheoDonThuoc() {
		return tblTheoDonThuoc;
	}

	public DefaultTableModel getMauBangTheoDonThuoc() {
		return mauBangTheoDonThuoc;
	}

	public JDateChooser getDateNgayKe() {
		return dateNgayKe;
	}

	public JPanel getPnlTableDonThuoc() {
		return pnlTableDonThuoc;
	}

	public JTextField getTxtThueVAT() {
		return txtThueVAT;
	}
}
