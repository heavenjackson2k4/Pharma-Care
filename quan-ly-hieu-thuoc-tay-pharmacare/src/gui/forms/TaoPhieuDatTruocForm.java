package gui.forms;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;
import utils.TaiIconSVG;
import utils.MauGiaoDien;
import utils.QuanLyPhien;
import gui.components.NutTuyChinh;
import controller.TaoPhieuDatTruocController;
import entity.ChiTietPhieuDatTruoc;
import entity.KhachHang;
import entity.PhieuDatTruoc;
import entity.Thuoc;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import com.toedter.calendar.JDateChooser;

/**
 * Form tạo phiếu đặt trước thuốc
 */
public class TaoPhieuDatTruocForm extends JPanel {
	private static final long serialVersionUID = 1L;

	// ==================== CONSTANTS =====================
	private static final String PLACEHOLDER_GHI_CHU = "Ghi chú...";
	private static final String PLACEHOLDER_TIM_KIEM = "Nhập mã thuốc, tên thuốc";
	private static final String LIEU_DUNG_MAC_DINH = "Sáng 1 viên, chiều 1 viên";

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

	// Components thông tin phiếu đặt trước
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
	private JTextField txtMaPhieu;
	private JTextField txtThoiGianLap;
	private JDateChooser dateNgayNhanDuKien;
	private JTextField txtTongTien;
	private JTextField txtGiamGia;
	private JTextField txtKhachCanTra;
	private JComboBox<String> cboPhuongThucThanhToan;
	private JTextField txtTienDatCoc;
	private JTextField txtTienConLai;
	private JTextArea txaGhiChu;
	private NutTuyChinh btnDatTruoc;

	// Controller
	private TaoPhieuDatTruocController controller;
	// Components bảng danh sách phiếu đặt trước
	private JTable tblDanhSachPhieu;
	private DefaultTableModel mauBangDanhSachPhieu;
	private JTextField txtTimKiemPhieu;
	private JComboBox<String> cboLocTrangThai;
	private NutTuyChinh btnLamMoiDanhSach;

	private boolean danhSachPhieuDangMo = true;
	private JButton btnToggleDanhSach;
	private JPanel pnlNoiDungDanhSach; // Panel chứa bảng

	private JTextField txtThueVAT;

	private JCheckBox chkInPhieuDatTruoc;

	// ==================== CONSTRUCTOR ====================
	public TaoPhieuDatTruocForm() {
		khoiTao();
		controller = new TaoPhieuDatTruocController(this);
		dangKySuKienCheckBox();
		SwingUtilities.invokeLater(() -> {
	        if (controller != null) {
	            controller.kiemTraVaCapNhatPhieuQuaHan();
	            controller.taiDanhSachPhieuDatTruoc();
	        }
	    });
	}

	private void khoiTao() {
	    setLayout(new BorderLayout(5, 5));
	    setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);
	    setBorder(new EmptyBorder(5, 5, 5, 5));

	    // ✅ THAY ĐỔI: Panel bên trái gồm bảng thuốc VÀ danh sách phiếu
	    JPanel pnlTrai = new JPanel(new BorderLayout(0, 5));
	    pnlTrai.setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);
	    
	    // Panel bảng thuốc ở trên
	    JPanel pnlBangThuoc = taoPanelBangThuoc();
	    pnlTrai.add(pnlBangThuoc, BorderLayout.CENTER);
	    
	    // Panel danh sách phiếu ở dưới
	    JPanel pnlDanhSachPhieu = taoPanelDanhSachPhieu();
	    pnlDanhSachPhieu.setPreferredSize(new Dimension(0, 300)); // Chiều cao 300px
	    pnlTrai.add(pnlDanhSachPhieu, BorderLayout.SOUTH);
	    
	    // Panel bên phải - thông tin phiếu đặt trước
	    JPanel pnlPhai = taoPanelThongTinPhieuDatTruoc();
	    
	    // Thêm vào form chính
	    add(pnlTrai, BorderLayout.CENTER);
	    add(pnlPhai, BorderLayout.EAST);
	    
	    
	}
	private void dangKySuKienCheckBox() {
	    if (chkInPhieuDatTruoc != null) {
	        chkInPhieuDatTruoc.addActionListener(e -> {
	            boolean daChon = chkInPhieuDatTruoc.isSelected();
	            
	            if (daChon) {
	                System.out.println("✓ Sẽ in phiếu đặt trước sau khi tạo");
	            } else {
	                System.out.println("✗ Không in phiếu đặt trước");
	            }
	        });
	    }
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

		// Panel phải - nút Xóa
		JPanel pnlPhai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		pnlPhai.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		btnXoaThuoc = new NutTuyChinh("Xóa thuốc", NutTuyChinh.LoaiNut.NGUY_HIEM);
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
		popupKetQua.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
				BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		popupKetQua.setFocusable(false);
	}

	private JPanel taoItemKetQuaTimKiem(Thuoc thuoc) {
		JPanel pnlItem = new JPanel(new BorderLayout(10, 0));
		pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlItem.setPreferredSize(new Dimension(580, 50));
		pnlItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
		pnlItem.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, MauGiaoDien.MAU_VIEN_NHE),
				new EmptyBorder(5, 10, 5, 10)));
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
			int soLuongHienThi = Math.min(danhSach.size(), 5);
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

			int chieuCao = Math.min(soLuongHienThi * 50 + (danhSach.size() > 5 ? 30 : 0), 250);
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
	String[] tieuDe = { "#", "Mã thuốc", "Tên thuốc", "Đơn vị tính", "Số lượng", "Đơn giá", "Thành tiền" };

	mauBangThuoc = new DefaultTableModel(tieuDe, 0) {
		private static final long serialVersionUID = 1L;

		@Override
		public boolean isCellEditable(int hang, int cot) {
		    return cot == 2 || cot == 4 || cot == 5; // Thêm cột 5 (Đơn giá) có thể chỉnh sửa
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

	int[] chieuRongCot = { 40, 100, 258, 150, 150, 120, 160 };
	for (int i = 0; i < tblThuoc.getColumnCount(); i++) {
		tblThuoc.getColumnModel().getColumn(i).setPreferredWidth(chieuRongCot[i]);
		tblThuoc.getColumnModel().getColumn(i).setMinWidth(chieuRongCot[i]);
		tblThuoc.getColumnModel().getColumn(i).setMaxWidth(chieuRongCot[i]);
	}

	tblThuoc.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

	// Header
	JTableHeader header = tblThuoc.getTableHeader();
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

			if (cot == 4 || cot == 5 || cot == 6) {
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

			if (cot == 2 && giaTri != null) {
				JPanel pnlOThuoc = new JPanel(new BorderLayout());
				pnlOThuoc.setBackground(daChon ? MauGiaoDien.MAU_CHON : MauGiaoDien.MAU_NEN_TRANG);
				pnlOThuoc.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

				String noiDung = giaTri.toString();
				String[] phanTach = noiDung.split("\\n");

				JPanel pnlNoiDungThuoc = new JPanel();
				pnlNoiDungThuoc.setLayout(new BoxLayout(pnlNoiDungThuoc, BoxLayout.Y_AXIS));
				pnlNoiDungThuoc.setOpaque(false);

				if (phanTach.length >= 1) {
					JLabel lblTenThuoc = new JLabel(phanTach[0]);
					lblTenThuoc.setFont(new Font("Segoe UI", Font.BOLD, 14));
					lblTenThuoc.setForeground(daChon ? Color.BLACK : MauGiaoDien.MAU_CHU_CHINH);
					lblTenThuoc.setAlignmentX(Component.LEFT_ALIGNMENT);
					pnlNoiDungThuoc.add(lblTenThuoc);
					pnlNoiDungThuoc.add(Box.createVerticalStrut(8));
				}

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

			if (cot == 4 || cot == 5 || cot == 6) {
				((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
			} else if (cot == 0) {
				((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
			} else {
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

	// Editor cho cột Số lượng (cột 4)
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

	// THÊM EDITOR CHO CỘT ĐƠN GIÁ (CỘT 5)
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
	// ==================== PANEL DANH SÁCH PHIẾU ĐẶT TRƯỚC ====================
	private JPanel taoPanelDanhSachPhieu() {
	    JPanel pnl = new JPanel(new BorderLayout(0, 10));
	    pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    pnl.setBorder(BorderFactory.createCompoundBorder(
	        BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
	        new EmptyBorder(15, 20, 15, 20)
	    ));

	    // Header
	    JPanel pnlHeader = taoPanelHeaderDanhSach();
	    pnl.add(pnlHeader, BorderLayout.NORTH);

	    // Bảng danh sách phiếu
	    taoBangDanhSachPhieu();
	    JScrollPane scrTable = new JScrollPane(tblDanhSachPhieu);
	    scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
	    scrTable.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    scrTable.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
	    scrTable.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

	    pnl.add(scrTable, BorderLayout.CENTER);

	    return pnl;
	}

	private JPanel taoPanelHeaderDanhSach() {
    JPanel pnl = new JPanel(new BorderLayout(10, 0));
    pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
    pnl.setPreferredSize(new Dimension(0, 40));

    // Tiêu đề
    JLabel lblTieuDe = new JLabel("DANH SÁCH PHIẾU ĐẶT TRƯỚC");
    lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 16));
    lblTieuDe.setForeground(MauGiaoDien.MAU_CHU_CHINH);

    // Panel bộ lọc
    JPanel pnlLoc = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    pnlLoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);

    // ComboBox lọc trạng thái
    JLabel lblLoc = new JLabel("Trạng thái:");
    lblLoc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    

    cboLocTrangThai = new JComboBox<>(new String[]{
        "Tất cả trạng thái",
        "Chưa thanh toán",  
        "Đã thanh toán",
        "Đã hủy"
    });
    cboLocTrangThai.setPreferredSize(new Dimension(160, 32));
    cboLocTrangThai.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    cboLocTrangThai.setBackground(MauGiaoDien.MAU_NEN_TRANG);
    cboLocTrangThai.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));

    // Nút làm mới
    btnLamMoiDanhSach = new NutTuyChinh("Làm mới", NutTuyChinh.LoaiNut.CHINH);
    btnLamMoiDanhSach.setPreferredSize(new Dimension(100, 32));

    pnlLoc.add(lblLoc);
    pnlLoc.add(cboLocTrangThai);
    pnlLoc.add(btnLamMoiDanhSach);

    pnl.add(lblTieuDe, BorderLayout.WEST);
    pnl.add(pnlLoc, BorderLayout.EAST);

    return pnl;
}

	private void taoBangDanhSachPhieu() {
	    String[] tieuDe = {
	        "#", "Mã phiếu", "Khách hàng", "SĐT", 
	        "Ngày lập", "Ngày nhận DK", "Tổng tiền", "Trạng thái"
	    };

	    mauBangDanhSachPhieu = new DefaultTableModel(tieuDe, 0) {
	        private static final long serialVersionUID = 1L;

	        @Override
	        public boolean isCellEditable(int hang, int cot) {
	            // Chỉ cho phép chỉnh sửa cột Trạng thái (cột 7)
	            return cot == 7;
	        }
	    };

	    tblDanhSachPhieu = new JTable(mauBangDanhSachPhieu);
	    tblDanhSachPhieu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
	    tblDanhSachPhieu.setRowHeight(50);
	    tblDanhSachPhieu.setShowGrid(true);
	    tblDanhSachPhieu.setGridColor(MauGiaoDien.MAU_LUOI);
	    tblDanhSachPhieu.setSelectionBackground(MauGiaoDien.MAU_CHON);
	    tblDanhSachPhieu.setSelectionForeground(Color.BLACK);
	    tblDanhSachPhieu.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    tblDanhSachPhieu.getTableHeader().setReorderingAllowed(false);

	    // Độ rộng cột
	    int[] chieuRongCot = {50, 120, 150, 120, 140, 130, 100, 120};
	    for (int i = 0; i < tblDanhSachPhieu.getColumnCount(); i++) {
	        tblDanhSachPhieu.getColumnModel().getColumn(i).setPreferredWidth(chieuRongCot[i]);
	        tblDanhSachPhieu.getColumnModel().getColumn(i).setMinWidth(chieuRongCot[i]);
	        tblDanhSachPhieu.getColumnModel().getColumn(i).setMaxWidth(chieuRongCot[i]);
	    }

	    tblDanhSachPhieu.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

	    //  Header
	    cauHinhHeaderBangDanhSach();

	    //  Cell Renderer
	    cauHinhCellRendererBangDanhSach();

	    //  Cell Editor cho cột Trạng thái (ComboBox)
	    taoComboBoxTrangThai();
	}

	private void cauHinhHeaderBangDanhSach() {
	    JTableHeader header = tblDanhSachPhieu.getTableHeader();
	    header.setFont(new Font("Segoe UI", Font.BOLD, 13));
	    header.setBackground(MauGiaoDien.MAU_CHINH);
	    header.setForeground(MauGiaoDien.MAU_NEN_TRANG);
	    header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
	    header.setDefaultRenderer(new DefaultTableCellRenderer() {
	        private static final long serialVersionUID = 1L;

	        @Override
	        public Component getTableCellRendererComponent(JTable bang, Object gia, 
	                boolean chon, boolean coTieuDiem, int hang, int cot) {
	            Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
	            c.setBackground(MauGiaoDien.MAU_CHINH);
	            c.setForeground(MauGiaoDien.MAU_NEN_TRANG);
	            c.setFont(new Font("Segoe UI", Font.BOLD, 13));

	            if (cot == 0) {
	                ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
	            } else if (cot == 6) {
	                ((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
	            } else {
	                ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
	            }

	            ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
	            return c;
	        }
	    });
	}

private void cauHinhCellRendererBangDanhSach() {
    tblDanhSachPhieu.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable bang, Object giaTri, 
                boolean daChon, boolean coTieuDiem, int hang, int cot) {
            
            Component c = super.getTableCellRendererComponent(bang, giaTri, daChon, coTieuDiem, hang, cot);

            // Căn lề
            if (cot == 0) {
                ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
            } else if (cot == 6) {
                ((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
            } else {
                ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
            }

            ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(10, 10, 8, 10));

            // Màu nền
            if (daChon) {
                c.setBackground(MauGiaoDien.MAU_CHON);
                c.setForeground(Color.BLACK);
            } else {
                c.setBackground(MauGiaoDien.MAU_NEN_TRANG);
                c.setForeground(bang.getForeground());
            }

            // ✅ Tô màu cột Trạng thái (cột 7)
            if (cot == 7 && giaTri != null) {
                String trangThai = giaTri.toString();
                c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                
                switch (trangThai) {
                    case "Chưa thanh toán":  // ✅ Đổi từ "Đã đặt"
                        c.setForeground(new Color(255, 152, 0)); // Cam
                        break;
                    case "Đã thanh toán":
                        c.setForeground(new Color(76, 175, 80)); // Xanh lá
                        break;
                    case "Đã hủy":
                        c.setForeground(new Color(244, 67, 54)); // Đỏ
                        break;
                }
            }

            return c;
        }
    });
}


private void taoComboBoxTrangThai() {

    JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{
        "Chưa thanh toán",
        "Đã thanh toán",
        "Đã hủy"
    });
    
    cboTrangThai.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    cboTrangThai.setBackground(MauGiaoDien.MAU_NEN_TRANG);
    cboTrangThai.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
    
    // ✅ Custom renderer (màu sắc)
    cboTrangThai.setRenderer(new DefaultListCellRenderer() {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, 
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            setBorder(new EmptyBorder(8, 10, 8, 10));
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            
            if (value != null) {
                String trangThai = value.toString();
                switch (trangThai) {
                    case "Chưa thanh toán": 
                        setForeground(new Color(255, 152, 0)); // Cam
                        break;
                    case "Đã thanh toán":
                        setForeground(new Color(76, 175, 80)); // Xanh lá
                        break;
                    case "Đã hủy":
                        setForeground(new Color(244, 67, 54)); // Đỏ
                        break;
                }
            }
            
            return this;
        }
    });


    DefaultCellEditor editor = new DefaultCellEditor(cboTrangThai) {
        private static final long serialVersionUID = 1L;
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            
            if (value != null) {
                cboTrangThai.setSelectedItem(value.toString());
            }
            
            return cboTrangThai;
        }
        
        @Override
        public Object getCellEditorValue() {
            return cboTrangThai.getSelectedItem();
        }
    };
    
    // Click 1 lần để edit
    editor.setClickCountToStart(1);

    // Gắn vào cột 7
    tblDanhSachPhieu.getColumnModel().getColumn(7).setCellEditor(editor);
    
    System.out.println(" Đã cấu hình ComboBox trạng thái");
}

	// ==================== PANEL THÔNG TIN PHIẾU ĐẶT TRƯỚC ====================
	private JPanel taoPanelThongTinPhieuDatTruoc() {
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

		// Tiêu đề
	    pnlNoiDung.add(taoDongThongTinChiemNhin("Mã phiếu đặt trước", "PDT00000001"));
	    
	    // Ngày nhận dự kiến (sau Thời gian lập)
	    pnlNoiDung.add(taoDongThongTinChiemNhin("Thời gian lập", layThoiGianHienTai()));
	    pnlNoiDung.add(Box.createVerticalStrut(5));
	    pnlNoiDung.add(taoDongNgayNhanDuKien("Ngày nhận dự kiến", true));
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

		// Tiền đặt cọc (có thể chỉnh sửa)
		themThongTinTien(pnlNoiDung, "Tiền đặt cọc", "0", true);
		pnlNoiDung.add(Box.createVerticalStrut(5));

		// Tiền còn lại (tự động tính = Khách cần trả - Tiền đặt cọc)
		themThongTinTien(pnlNoiDung, "Tiền còn lại", "0", false);
		pnlNoiDung.add(Box.createVerticalStrut(10));

		// Thông tin phụ
		pnlNoiDung.add(taoSeparator());
		pnlNoiDung.add(Box.createVerticalStrut(10));

		// Ghi chú
		pnlNoiDung.add(taoDongGhiChu());
		pnlNoiDung.add(Box.createVerticalStrut(10));

		JPanel pnlChkWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		pnlChkWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlChkWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
		
		chkInPhieuDatTruoc = new JCheckBox("In phiếu tính tiền");
		chkInPhieuDatTruoc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		chkInPhieuDatTruoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		chkInPhieuDatTruoc.setFocusPainted(false);
		chkInPhieuDatTruoc.setSelected(false);
		pnlChkWrapper.add(chkInPhieuDatTruoc);
		pnlNoiDung.add(pnlChkWrapper);
		pnlNoiDung.add(Box.createVerticalStrut(5));
		
		
		// Nút đặt trước
		btnDatTruoc = new NutTuyChinh("Đặt trước", NutTuyChinh.LoaiNut.CHINH);
		btnDatTruoc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		btnDatTruoc.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
		btnDatTruoc.setAlignmentX(Component.CENTER_ALIGNMENT);
		
		pnlNoiDung.add(btnDatTruoc);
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

	    // Lấy tên từ SessionManager
	    String tenHienThi = QuanLyPhien.layTheBien().layTenNhanVien();
	    
	    lblNguoiDung = new JLabel(tenHienThi);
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
			cbo.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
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

		JLabel lbl = new JLabel(nhan + (batBuoc ? " *" : ""));
		lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		txtKhachHang = new JTextField("Khách vãng lai");
		txtKhachHang.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtKhachHang.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
				new EmptyBorder(6, 10, 6, 10)));

		txtKhachHang.setPreferredSize(new Dimension(Integer.MAX_VALUE, 35));
		txtKhachHang.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
		txtKhachHang.setMinimumSize(new Dimension(Integer.MAX_VALUE, 35));
		txtKhachHang.setAlignmentX(Component.LEFT_ALIGNMENT);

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

		taoPanelKetQuaTimKiemKhachHang();
		dangKySuKienTimKiemKhachHang();

		return pnl;
	}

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
		popupKhachHang.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
				BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		popupKhachHang.setFocusable(false);
	}

	private void dangKySuKienTimKiemKhachHang() {
		if (txtKhachHang == null)
			return;

		txtKhachHang.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (txtKhachHang.getText().equals("Khách vãng lai")) {
					txtKhachHang.setText("");
					txtKhachHang.setForeground(MauGiaoDien.MAU_CHU_CHINH);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				if (dangChonKhachHang) {
					dangChonKhachHang = false;
					return;
				}

				Timer timer = new Timer(200, event -> {
					if (!txtKhachHang.hasFocus()) {
						anPopupKhachHang();

						String textHienTai = txtKhachHang.getText().trim();

						if (textHienTai.isEmpty()
								&& (khachHangDaChon == null || khachHangDaChon.getMa().equals("KH00000000"))) {

							txtKhachHang.setText("Khách vãng lai");
							txtKhachHang.setForeground(new Color(150, 150, 150));

							if (controller != null && controller.layPhieuDatTruocDAO() != null) {
								try {
									KhachHang khachVangLai = controller.layPhieuDatTruocDAO().layKhachHangTheoMa("KH00000000");
									if (khachVangLai != null) {
										chonKhachHang(khachVangLai);
									}
								} catch (Exception ex) {
									System.err.println("Lỗi reset khách vãng lai: " + ex.getMessage());
								}
							}
						}
					}
				});
				timer.setRepeats(false);
				timer.start();
			}
		});

		txtKhachHang.addKeyListener(new java.awt.event.KeyAdapter() {
			@Override
			public void keyPressed(java.awt.event.KeyEvent e) {
				if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
					anPopupKhachHang();
					txtKhachHang.setText("Khách vãng lai");
					txtKhachHang.setForeground(new Color(150, 150, 150));

					if (controller != null && controller.layPhieuDatTruocDAO() != null) {
						try {
							KhachHang khachVangLai = controller.layPhieuDatTruocDAO().layKhachHangTheoMa("KH00000000");
							if (khachVangLai != null) {
								chonKhachHang(khachVangLai);
							}
						} catch (Exception ex) {
							System.err.println("Lỗi reset: " + ex.getMessage());
						}
					}
				} else if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
					if (popupKhachHang.isVisible() && pnlNoiDungKhachHang.getComponentCount() > 0) {
						anPopupKhachHang();
					}
				}
			}
		});

		txtKhachHang.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			@Override
			public void insertUpdate(javax.swing.event.DocumentEvent e) {
				if (!dangChonKhachHang) {
					timKiemKhachHangVoiDelay();
				}
			}

			@Override
			public void removeUpdate(javax.swing.event.DocumentEvent e) {
				if (!dangChonKhachHang) {
					timKiemKhachHangVoiDelay();
				}
			}

			@Override
			public void changedUpdate(javax.swing.event.DocumentEvent e) {
				if (!dangChonKhachHang) {
					timKiemKhachHangVoiDelay();
				}
			}
		});
	}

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

	private void timKiemVaHienThiKhachHang() {
		String tuKhoa = txtKhachHang.getText().trim();

		if (tuKhoa.isEmpty() || tuKhoa.length() < 2) {
			anPopupKhachHang();
			return;
		}

		try {
			if (controller != null && controller.layPhieuDatTruocDAO() != null) {
				List<KhachHang> danhSach = controller.layPhieuDatTruocDAO().timKiemKhachHang(tuKhoa);
				hienThiKetQuaTimKiemKhachHang(danhSach);
			}
		} catch (Exception e) {
			System.err.println("Lỗi tìm kiếm khách hàng: " + e.getMessage());
			anPopupKhachHang();
		}
	}

	private void hienThiKetQuaTimKiemKhachHang(List<KhachHang> danhSach) {
		pnlNoiDungKhachHang.removeAll();

		if (danhSach == null || danhSach.isEmpty()) {
			anPopupKhachHang();
			return;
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
		int chieuRong = txtKhachHang.getWidth();
		if (chieuRong < 300)
			chieuRong = 360;

		popupKhachHang.setPopupSize(chieuRong, chieuCao);

		pnlNoiDungKhachHang.revalidate();
		pnlNoiDungKhachHang.repaint();

		if (!popupKhachHang.isVisible()) {
			popupKhachHang.show(txtKhachHang, 0, txtKhachHang.getHeight());
		}
	}

	private JPanel taoItemKetQuaTimKiemKhachHang(KhachHang khachHang) {
		JPanel pnlItem = new JPanel(new BorderLayout(10, 5));
		pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlItem.setPreferredSize(new Dimension(340, 60));
		pnlItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
		pnlItem.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, MauGiaoDien.MAU_VIEN_NHE),
				new EmptyBorder(8, 10, 8, 10)));
		pnlItem.setCursor(new Cursor(Cursor.HAND_CURSOR));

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

		JPanel pnlThongTin = new JPanel();
		pnlThongTin.setLayout(new BoxLayout(pnlThongTin, BoxLayout.Y_AXIS));
		pnlThongTin.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlDong1 = new JPanel(new BorderLayout(5, 0));
		pnlDong1.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlDong1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

		JLabel lblTen = new JLabel(khachHang.getHoTen());
		lblTen.setFont(new Font("Segoe UI", Font.BOLD, 13));
		lblTen.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		JLabel lblDiem = new JLabel("");
		if (!khachHang.getMa().equals("KH00000000")) {
			lblDiem.setText("Điểm: " + khachHang.getDiemTichLuy());
			lblDiem.setFont(new Font("Segoe UI", Font.BOLD, 12));
			lblDiem.setForeground(new Color(255, 152, 0));
		}

		pnlDong1.add(lblTen, BorderLayout.WEST);
		pnlDong1.add(lblDiem, BorderLayout.EAST);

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
		dangChonKhachHang = true;

		khachHangDaChon = khachHang;
		txtKhachHang.setText(khachHang.getHoTen());
		anPopupKhachHang();

		if (!khachHang.getMa().equals("KH00000000")) {
			lblDiemTichLuy.setText("Điểm tích lũy: " + khachHang.getDiemTichLuy());
			pnlDiemTichLuy.setVisible(true);
		} else {
			pnlDiemTichLuy.setVisible(false);
		}

		System.out.println("✓ Đã chọn khách hàng: " + khachHang.getHoTen() + " - Điểm: " + khachHang.getDiemTichLuy());

		SwingUtilities.invokeLater(() -> {
			dangChonKhachHang = false;
		});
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
	
	private void xuLyDoiDiem() {
	    KhachHang khachHang = khachHangDaChon;
	    
	    if (khachHang == null || khachHang.getMa().equals("KH00000000")) {
	        hienThiLoi("Khách vãng lai không có điểm tích lũy!");
	        return;
	    }

	    int diemHienTai = khachHang.getDiemTichLuy();
	    if (diemHienTai <= 0) {
	        hienThiLoi("Khách hàng không có điểm để đổi!");
	        return;
	    }

	    // Kiểm tra có thuốc trong phiếu chưa
	    if (mauBangThuoc.getRowCount() == 0) {
	        hienThiLoi("Vui lòng thêm thuốc vào phiếu đặt trước trước khi đổi điểm!");
	        return;
	    }

	    double tienGiamGia = diemHienTai * 10.0;
	    double tongTien = layGiaTriTien(txtTongTien);
	    double giamGiaHienTai = layGiaTriTien(txtGiamGia);
	    double giaTriToiDa = tongTien - giamGiaHienTai;

	    if (tongTien <= 0) {
	        hienThiLoi("Phiếu đặt trước chưa có giá trị!\nVui lòng thêm thuốc trước khi đổi điểm.");
	        return;
	    }

	    if (tienGiamGia > giaTriToiDa) {
	        hienThiLoi(String.format(
	            "Số điểm quá lớn so với giá trị phiếu!\n\n" +
	            "• Điểm hiện có: %d điểm\n" +
	            "• Giá trị quy đổi: %s VNĐ\n" +
	            "• Tổng tiền phiếu: %s VNĐ\n" +
	            "• Có thể giảm tối đa: %s VNĐ",
	            diemHienTai, dinhDangTien(tienGiamGia), 
	            dinhDangTien(tongTien), dinhDangTien(giaTriToiDa)
	        ));
	        return;
	    }

	    // Xác nhận đổi điểm
	    int confirmResult = JOptionPane.showConfirmDialog(
	        this,
	        String.format(
	            "Đổi TẤT CẢ điểm tích lũy?\n\n" +
	            "• Điểm hiện có: %d điểm\n" +
	            "• Giá trị quy đổi: %s VNĐ\n" +
	            "• Quy tắc: 100 điểm = 1,000 VNĐ",
	            diemHienTai, dinhDangTien(tienGiamGia)
	        ),
	        "Xác nhận đổi điểm",
	        JOptionPane.YES_NO_OPTION,
	        JOptionPane.QUESTION_MESSAGE
	    );

	    if (confirmResult != JOptionPane.YES_OPTION) {
	        return;
	    }

	    // Cập nhật giảm giá
	    double giamGiaMoi = giamGiaHienTai + tienGiamGia;
	    txtGiamGia.setText(dinhDangTien(giamGiaMoi));

	    // Cập nhật điểm tạm thời (về 0)
	    khachHang.setDiemTichLuy(0);
	    lblDiemTichLuy.setText("Điểm tích lũy: 0");

	    // Vô hiệu hóa nút đổi điểm
	    if (btnDoiDiem != null) {
	        btnDoiDiem.setEnabled(false);
	    }

	    // Cập nhật tổng tiền
	    if (controller != null) {
	        controller.capNhatTongTienPhieu();
	    }

	    JOptionPane.showMessageDialog(this,
	        String.format("Đã đổi %d điểm thành %s VNĐ giảm giá!", 
	            diemHienTai, dinhDangTien(tienGiamGia)),
	        "Thành công",
	        JOptionPane.INFORMATION_MESSAGE
	    );

	    System.out.println(String.format(
	        "✓ Đổi điểm cho phiếu đặt trước: %d điểm → %s VNĐ",
	        diemHienTai, dinhDangTien(tienGiamGia)
	    ));
	}

	private void hienThiLoi(String thongDiep) {
	    JOptionPane.showMessageDialog(
	        this,
	        thongDiep,
	        "Lỗi",
	        JOptionPane.ERROR_MESSAGE
	    );
	}

	private String dinhDangTien(double soTien) {
	    return String.format("%,.0f", soTien).replace(",", ".");
	}

	public void resetKhachHang() {
		if (txtKhachHang != null) {
			// Reset về khách vãng lai
			if (controller != null && controller.layPhieuDatTruocDAO() != null) {
				try {
					KhachHang khachVangLai = controller.layPhieuDatTruocDAO().layKhachHangTheoMa("KH00000000");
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
		txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
				new EmptyBorder(6, 10, 6, 10)));
		txt.setEditable(false);
		txt.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
		txt.setHorizontalAlignment(JTextField.RIGHT);

		if (nhan.equals("Mã phiếu đặt trước")) {
			txtMaPhieu = txt;
		} else if (nhan.equals("Thời gian lập")) {
			txtThoiGianLap = txt;
		}

		pnl.add(lbl, BorderLayout.WEST);
		pnl.add(txt, BorderLayout.CENTER);

		return pnl;
	}

	private JPanel taoDongNgayNhanDuKien(String nhan, boolean batBuoc) {
	    JPanel pnl = new JPanel(new BorderLayout(20, 0));
	    pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

	    JLabel lbl = new JLabel(nhan + (batBuoc ? " *" : ""));
	    lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
	    lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
	    lbl.setPreferredSize(new Dimension(180, 35));

	    dateNgayNhanDuKien = new JDateChooser();
	    dateNgayNhanDuKien.setFont(new Font("Segoe UI", Font.PLAIN, 13));
	    dateNgayNhanDuKien.setDateFormatString("dd/MM/yyyy");
	    dateNgayNhanDuKien.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
	    dateNgayNhanDuKien.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    dateNgayNhanDuKien.setPreferredSize(new Dimension(180, 35));
	    
	    // Chỉ cho chọn từ hôm nay trở đi
	    dateNgayNhanDuKien.setMinSelectableDate(new java.util.Date());

	    pnl.add(lbl, BorderLayout.WEST);
	    pnl.add(dateNgayNhanDuKien, BorderLayout.CENTER);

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

		boolean coTheChinhSua = nhan.equals("Giảm giá") || nhan.equals("Tiền đặt cọc");

		JTextField txtGiaTri = new JTextField(giaTri);
		txtGiaTri.setFont(new Font("Segoe UI", dac ? Font.BOLD : Font.PLAIN, 14));
		txtGiaTri.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		txtGiaTri.setHorizontalAlignment(SwingConstants.RIGHT);
		txtGiaTri.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
				new EmptyBorder(5, 10, 5, 10)));
		txtGiaTri.setEditable(coTheChinhSua);

		if (coTheChinhSua) {
			txtGiaTri.setBackground(MauGiaoDien.MAU_NEN_TRANG);
			txtGiaTri.setCaretColor(MauGiaoDien.MAU_CHU_CHINH);
		} else {
			txtGiaTri.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
		}

		if (nhan.equals("Tổng tiền")) {
			txtTongTien = txtGiaTri;
		} else if (nhan.equals("Giảm giá")) {
			txtGiamGia = txtGiaTri;
		} else if (nhan.equals("Thuế VAT")) {
			txtThueVAT = txtGiaTri;
		}else if (nhan.equals("Khách cần trả")) {
			txtKhachCanTra = txtGiaTri;
		} else if (nhan.equals("Tiền đặt cọc")) {
			txtTienDatCoc = txtGiaTri;
		} else if (nhan.equals("Tiền còn lại")) {
			txtTienConLai = txtGiaTri;
		}
		txtGiaTri.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                char c = e.getKeyChar();
                // Chỉ cho phép nhập số
                if (!Character.isDigit(c) && c != java.awt.event.KeyEvent.VK_BACK_SPACE
                        && c != java.awt.event.KeyEvent.VK_DELETE) {
                    e.consume();
                }
            }
        });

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

	public JLabel getLblNguoiDung() {
		return lblNguoiDung;
	}

	public KhachHang getKhachHangDaChon() {
		return khachHangDaChon;
	}

	public JTextField getTxtKhachHang() {
		return txtKhachHang;
	}
	public JCheckBox getChkInPhieuDatTruoc() {
		return chkInPhieuDatTruoc;
	}
	
	public void setKhachHangDaChon(KhachHang kh) {
	    this.khachHangDaChon = kh;
	}

	public JPanel getPnlDiemTichLuy() {
		return pnlDiemTichLuy;
	}

	public JLabel getLblDiemTichLuy() {
		return lblDiemTichLuy;
	}

	public JTextField getTxtMaPhieu() {
		return txtMaPhieu;
	}

	public JButton getBtnDoiDiem() {
	    return btnDoiDiem;
	}

	public JTextField getTxtThoiGianLap() {
		return txtThoiGianLap;
	}

	public JDateChooser getDateNgayNhanDuKien() {
		return dateNgayNhanDuKien;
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

	public JTextField getTxtTienDatCoc() {
		return txtTienDatCoc;
	}

	public JTextField getTxtTienConLai() {
		return txtTienConLai;
	}

	public JTextArea getTxaGhiChu() {
		return txaGhiChu;
	}

	public NutTuyChinh getBtnDatTruoc() {
		return btnDatTruoc;
	}

	public TaoPhieuDatTruocController getController() {
		return controller;
	}
	public JTable getTblDanhSachPhieu() {
	    return tblDanhSachPhieu;
	}

	public DefaultTableModel getMauBangDanhSachPhieu() {
	    return mauBangDanhSachPhieu;
	}

	public JComboBox<String> getCboLocTrangThai() {
	    return cboLocTrangThai;
	}

	public NutTuyChinh getBtnLamMoiDanhSach() {
	    return btnLamMoiDanhSach;
	}
	public JTextField getTxtThueVAT() {
		return txtThueVAT;
	}
	// ==================== HIỂN THỊ DANH SÁCH PHIẾU ====================
	public void hienThiDanhSachPhieuDatTruoc(List<PhieuDatTruoc> danhSach) {
	    if (mauBangDanhSachPhieu == null) return;

	    mauBangDanhSachPhieu.setRowCount(0);

	    if (danhSach == null || danhSach.isEmpty()) {
	        System.out.println("ℹ Không có phiếu đặt trước nào để hiển thị");
	        return;
	    }

	    DateTimeFormatter dinhDangNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	    DateTimeFormatter dinhDangNgayGio = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
	    
	    int stt = 1;
	    for (PhieuDatTruoc phieu : danhSach) {
	        Object[] hang = new Object[8];
	        
	        hang[0] = String.valueOf(stt++);
	        hang[1] = phieu.getMa();
	        hang[2] = phieu.getKhachHang() != null ? phieu.getKhachHang().getHoTen() : "N/A";
	        hang[3] = phieu.getKhachHang() != null ? phieu.getKhachHang().getSdt() : "N/A";
	        hang[4] = phieu.getThoiGianLap() != null ? 
	                  phieu.getThoiGianLap().format(dinhDangNgayGio) : "N/A";
	        hang[5] = phieu.getNgayNhanDuKien() != null ? 
	                  phieu.getNgayNhanDuKien().format(dinhDangNgay) : "N/A";
	        
	        // Tính tổng tiền
	        double tongTien = tinhTongTienPhieu(phieu);
	        hang[6] = dinhDangTien(tongTien);
	        
	        hang[7] = phieu.getTrangThai() != null ? phieu.getTrangThai() : "Đã đặt";
	        
	        mauBangDanhSachPhieu.addRow(hang);
	    }

	    System.out.println("✓ Đã hiển thị " + danhSach.size() + " phiếu đặt trước");
	}

	private double tinhTongTienPhieu(PhieuDatTruoc phieu) {
	    // Lấy chi tiết từ database
	    if (controller != null && controller.layPhieuDatTruocDAO() != null) {
	        List<ChiTietPhieuDatTruoc> danhSachChiTiet = 
	            controller.layPhieuDatTruocDAO().layChiTietPhieuTheoMa(phieu.getMa());
	        
	        double tongTien = 0;
	        if (danhSachChiTiet != null) {
	            for (ChiTietPhieuDatTruoc ct : danhSachChiTiet) {
	                tongTien += ct.getSoLuong() * ct.getDonGia();
	            }
	        }
	        
	        // Trừ giảm giá
	        tongTien -= phieu.getGiamGia();
	        
	        return tongTien > 0 ? tongTien : 0;
	    }
	    
	    return 0;
	}
	
	
}