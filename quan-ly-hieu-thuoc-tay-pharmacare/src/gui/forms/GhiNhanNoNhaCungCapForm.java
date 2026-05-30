package gui.forms;

import java.awt.*;
import java.text.DecimalFormat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import com.toedter.calendar.JDateChooser;
import utils.TaiIconSVG;
import utils.MauGiaoDien;
import utils.QuanLyPhien;
import gui.components.NutTuyChinh;
import controller.GhiNhanNoNhaCungCapController;

public class GhiNhanNoNhaCungCapForm extends JPanel {
	private static final long serialVersionUID = 1L;

	private static final String PLACEHOLDER_GHI_CHU = "Ghi chú...";

	// ==================== COMPONENTS ====================
	private JTable bangPhieuNhap;
	private DefaultTableModel mauBangPhieuNhap;
	private JTextField txtTimKiem;
	private JDateChooser dateTuNgay;
	private JDateChooser dateDenNgay;
	private JTextField txtTongNo;
	private JPanel pnlThongTinDuoi;
	private JTable bangChiTietPhieu;
	private DefaultTableModel mauBangChiTietPhieu;
	private NutTuyChinh btnDongThongTin;
	private NutTuyChinh btnInPhieu;
	private JTextField txtNhanVienLap;
	private JTextField txtNhaCungCap;
	private JTextField txtThoiGianLapPhieu;
	private JTextField txtMaPhieu;
	private JTextField txtTongTien;
	private JTextField txtDaThanhToan;
	private JTextField txtNoCanTraNCC;
	private JComboBox<String> cboPhuongThucThanhToan;
	private JTextField txtTienDaThanhToan;
	private JTextArea txaGhiChu;
	private NutTuyChinh btnXacNhan;

	// Controller
	private GhiNhanNoNhaCungCapController controller;

	// ==================== CONSTRUCTOR ====================

	public GhiNhanNoNhaCungCapForm() {
		khoiTao();
		controller = new GhiNhanNoNhaCungCapController(this);
	}

	private void khoiTao() {
	    setLayout(new BorderLayout(5, 5));
	    setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);
	    setBorder(new EmptyBorder(5, 5, 5, 5));

	    // Panel bảng phiếu nhập ở trên
	    JPanel pnlTren = taoPanelBangPhieuNhap();
	    add(pnlTren, BorderLayout.CENTER);

	    // Panel thông tin phiếu ở dưới (ẩn ban đầu)
	    JPanel pnlDuoi = taoPanelThongTinPhieuMoi();
	    pnlDuoi.setVisible(false); // Ẩn ban đầu
	    add(pnlDuoi, BorderLayout.SOUTH);
	}

	// ==================== PANEL BẢNG PHIẾU NHẬP ====================

	private JPanel taoPanelBangPhieuNhap() {
		JPanel pnl = new JPanel(new BorderLayout(0, 15));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
				new EmptyBorder(20, 20, 20, 20)));

		// Panel tìm kiếm
		JPanel pnlTimKiem = taoPanelTimKiem();
		pnl.add(pnlTimKiem, BorderLayout.NORTH);

		// Bảng phiếu nhập
		taoBangPhieuNhap();
		JScrollPane scrTable = new JScrollPane(bangPhieuNhap);
		scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
		scrTable.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.add(scrTable, BorderLayout.CENTER);

		// Panel tổng nợ
		JPanel pnlTongNo = taoPanelTongNo();
		pnl.add(pnlTongNo, BorderLayout.SOUTH);

		return pnl;
	}

	private JPanel taoPanelTongNo() {
		JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, MauGiaoDien.MAU_VIEN_NHE));

		JLabel lblTongNo = new JLabel("Tổng cộng công nợ:");
		lblTongNo.setFont(new Font("Segoe UI", Font.BOLD, 15));
		lblTongNo.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		txtTongNo = new JTextField(15);
		txtTongNo.setFont(new Font("Segoe UI", Font.BOLD, 15));
		txtTongNo.setForeground(new Color(220, 53, 69));
		txtTongNo.setHorizontalAlignment(JTextField.RIGHT);
		txtTongNo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
				new EmptyBorder(5, 10, 5, 10)));
		txtTongNo.setEditable(false);
		txtTongNo.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
		txtTongNo.setText("0");

		pnl.add(lblTongNo);
		pnl.add(txtTongNo);

		return pnl;
	}

	private JPanel taoPanelTimKiem() {
		JPanel pnl = new JPanel(new BorderLayout(10, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Panel trái - ô tìm kiếm
		JPanel pnlTrai = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		pnlTrai.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Ô tìm kiếm
		JPanel pnlTimKiemWrapper = new JPanel(new BorderLayout());
		pnlTimKiemWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlTimKiemWrapper.setPreferredSize(new Dimension(400, 35));
		pnlTimKiemWrapper.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));

		JButton btnTimKiemIcon = new JButton();
		ImageIcon iconTim = TaiIconSVG.taiIconSVG("/icons/tim_kiem.svg", 18, 18, new Color(150, 150, 150));
		if (iconTim != null)
			btnTimKiemIcon.setIcon(iconTim);
		btnTimKiemIcon.setPreferredSize(new Dimension(40, 35));
		btnTimKiemIcon.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btnTimKiemIcon.setBorder(null);
		btnTimKiemIcon.setFocusPainted(false);
		btnTimKiemIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnTimKiemIcon.setContentAreaFilled(false);

		txtTimKiem = new JTextField("Nhập mã nhà cung cấp, tên nhà cung cấp, mã phiếu");
		txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtTimKiem.setForeground(new Color(150, 150, 150));
		txtTimKiem.setBorder(new EmptyBorder(5, 5, 5, 5));
		txtTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		txtTimKiem.addFocusListener(new java.awt.event.FocusAdapter() {
			public void focusGained(java.awt.event.FocusEvent evt) {
				if (txtTimKiem.getText().startsWith("Nhập")) {
					txtTimKiem.setText("");
					txtTimKiem.setForeground(MauGiaoDien.MAU_CHU_CHINH);
				}
			}
		});

		pnlTimKiemWrapper.add(btnTimKiemIcon, BorderLayout.WEST);
		pnlTimKiemWrapper.add(txtTimKiem, BorderLayout.CENTER);

		pnlTrai.add(pnlTimKiemWrapper);

		// Panel phải - lọc ngày
		JPanel pnlPhai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		pnlPhai.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		dateTuNgay = taoDateChooser();
		dateDenNgay = taoDateChooser();

		JLabel lblTu = new JLabel("Từ:");
		lblTu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblTu.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		JLabel lblDen = new JLabel("–");
		lblDen.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblDen.setForeground(MauGiaoDien.MAU_CHU_CHINH);

		pnlPhai.add(lblTu);
		pnlPhai.add(dateTuNgay);
		pnlPhai.add(lblDen);
		pnlPhai.add(dateDenNgay);

		pnl.add(pnlTrai, BorderLayout.WEST);
		pnl.add(pnlPhai, BorderLayout.EAST);

		return pnl;
	}

	private JDateChooser taoDateChooser() {
		JDateChooser dateChooser = new JDateChooser();
		dateChooser.setPreferredSize(new Dimension(140, 35));
		dateChooser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		dateChooser.setDateFormatString("dd/MM/yyyy");
		dateChooser.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
		return dateChooser;
	}

	private void taoBangPhieuNhap() {
		String[] tieuDe = {"#", "Mã phiếu", "Thời gian", "Tên nhà cung cấp", "Tổng tiền", "Đã thanh toán",
				"Nợ cần trả NCC"};

		mauBangPhieuNhap = new DefaultTableModel(tieuDe, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public Class<?> getColumnClass(int column) {
				return column == 0 ? Integer.class : String.class;
			}

			@Override
			public boolean isCellEditable(int hang, int cot) {
				return false;
			}
		};

		bangPhieuNhap = new JTable(mauBangPhieuNhap);
		bangPhieuNhap.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		bangPhieuNhap.setRowHeight(45);
		bangPhieuNhap.setShowGrid(true);
		bangPhieuNhap.setGridColor(MauGiaoDien.MAU_LUOI);
		bangPhieuNhap.setSelectionBackground(MauGiaoDien.MAU_CHON);
		bangPhieuNhap.setSelectionForeground(Color.BLACK);
		bangPhieuNhap.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		bangPhieuNhap.getTableHeader().setReorderingAllowed(false);
		bangPhieuNhap.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		// Thiết lập độ rộng cột
		int[] chieuRongCot = {50, 120, 150, 260, 120, 120, 120};
		for (int i = 0; i < bangPhieuNhap.getColumnCount(); i++) {
			bangPhieuNhap.getColumnModel().getColumn(i).setPreferredWidth(chieuRongCot[i]);
		}

		// Header
		JTableHeader header = bangPhieuNhap.getTableHeader();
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
				((JLabel) c).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
				return c;
			}
		});

		// Cell renderer - Disable các dòng đã thanh toán hết
		bangPhieuNhap.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable bang, Object gia, boolean chon, boolean coTieuDiem,
					int hang, int cot) {
				Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);

				// Kiểm tra nợ cần trả
				boolean daThanhToanHet = false;
				Object noCan = bang.getValueAt(hang, 6);
				if (noCan != null) {
					String noStr = noCan.toString().replaceAll("[,.]", "");
					try {
						double no = Double.parseDouble(noStr);
						daThanhToanHet = (no <= 0);
					} catch (NumberFormatException e) {
						daThanhToanHet = false;
					}
				}

				if (cot >= 4) { // Các cột tiền
					((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
				} else {
					((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
				}
				((JLabel) c).setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

				// Màu sắc
				if (daThanhToanHet) {
					// Dòng đã thanh toán hết - màu xám, chữ mờ
					c.setBackground(new Color(245, 245, 245));
					c.setForeground(new Color(150, 150, 150));
					c.setFont(new Font("Segoe UI", Font.ITALIC, 13));
				} else if (chon) {
					c.setBackground(MauGiaoDien.MAU_CHON);
					c.setForeground(Color.BLACK);
				} else {
					c.setBackground(MauGiaoDien.MAU_NEN_TRANG);
					c.setForeground(bang.getForeground());
				}

				return c;
			}
		});
	}

	public void capNhatTongNo(double tongNo) {
		if (txtTongNo != null) {
			DecimalFormat df = new DecimalFormat("#,###");
			txtTongNo.setText(df.format(tongNo));
		}
	}

	// ==================== PANEL THÔNG TIN PHIẾU ====================

	private JPanel taoPanelThongTinPhieuMoi() {
	    pnlThongTinDuoi = new JPanel(new BorderLayout(10, 10));
	    pnlThongTinDuoi.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    pnlThongTinDuoi.setBorder(BorderFactory.createCompoundBorder(
	        BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
	        new EmptyBorder(15, 20, 15, 20)
	    ));

	    // Panel thông tin cơ bản (3 dòng)
	    JPanel pnlThongTinCoBan = taoPanelThongTinCoBan();
	    pnlThongTinDuoi.add(pnlThongTinCoBan, BorderLayout.NORTH);

	    // Panel bảng chi tiết
	    JPanel pnlChiTiet = taoPanelBangChiTiet();
	    pnlThongTinDuoi.add(pnlChiTiet, BorderLayout.CENTER);

	    // Panel nút ở dưới
	    JPanel pnlNutDuoi = taoPanelNutDuoi();
	    pnlThongTinDuoi.add(pnlNutDuoi, BorderLayout.SOUTH);

	    return pnlThongTinDuoi;
	}

	private JPanel taoPanelThongTinCoBan() {
	    JPanel pnl = new JPanel();
	    pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
	    pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    pnl.setBorder(new EmptyBorder(0, 0, 15, 0));

	    // ===== TIÊU ĐỀ - CENTER =====
	    JPanel pnlTieuDe = new JPanel(new FlowLayout(FlowLayout.CENTER));
	    pnlTieuDe.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    pnlTieuDe.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
	    
	    JLabel lblTieuDe = new JLabel("THÔNG TIN PHIẾU NHẬP");
	    lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 16));
	    lblTieuDe.setForeground(MauGiaoDien.MAU_CHU_CHINH);
	    pnlTieuDe.add(lblTieuDe);
	    pnl.add(pnlTieuDe);
	    pnl.add(Box.createVerticalStrut(10));

	    // ===== DÒNG 1: Mã phiếu, Thời gian, Tổng tiền, Đã thanh toán, Nợ cần trả =====
	    JPanel pnlDong1 = new JPanel(new GridLayout(1, 5, 10, 0));
	    pnlDong1.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    pnlDong1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
	    
	    // Mã phiếu
	    pnlDong1.add(taoONhapLieuNgang("Mã phiếu:", 80));
	    txtMaPhieu = layTextFieldCuoi();
	    
	    // Thời gian
	    pnlDong1.add(taoONhapLieuNgang("Thời gian:", 90));
	    txtThoiGianLapPhieu = layTextFieldCuoi();
	    
	    // Tổng tiền
	    pnlDong1.add(taoONhapLieuNgang("Tổng tiền:", 80));
	    txtTongTien = layTextFieldCuoi();
	    txtTongTien.setFont(new Font("Segoe UI", Font.BOLD, 13));
	    
	    // Đã thanh toán
	    pnlDong1.add(taoONhapLieuNgang("Đã thanh toán:", 110));
	    txtDaThanhToan = layTextFieldCuoi();
	    
	    // Nợ cần trả
	    pnlDong1.add(taoONhapLieuNgang("Nợ cần trả:", 90));
	    txtNoCanTraNCC = layTextFieldCuoi();
	    txtNoCanTraNCC.setFont(new Font("Segoe UI", Font.BOLD, 13));
	    txtNoCanTraNCC.setForeground(new Color(220, 53, 69));
	    
	    pnl.add(pnlDong1);
	    pnl.add(Box.createVerticalStrut(8));

	    // ===== DÒNG 2: Nhà cung cấp, Nhân viên lập, Trống, PT thanh toán, Tiền thanh toán =====
	    JPanel pnlDong2 = new JPanel(new GridLayout(1, 5, 10, 0));
	    pnlDong2.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    pnlDong2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
	    
	    // Index 0: Nhà cung cấp
	    pnlDong2.add(taoONhapLieuNgang("Nhà cung cấp:", 110));
	    txtNhaCungCap = layTextFieldCuoi();
	    
	    // Index 1: Nhân viên lập
	    pnlDong2.add(taoONhapLieuNgang("Nhân viên lập:", 110));
	    txtNhanVienLap = layTextFieldCuoi();
	    
	    // Index 2: Trống
	    pnlDong2.add(new JPanel() {{
	        setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    }});
	    
	    // Index 3: Phương thức thanh toán
	    JPanel pnlPTTT = new JPanel(new BorderLayout(5, 0));
	    pnlPTTT.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    
	    JLabel lblPTTT = new JLabel("PT thanh toán:");
	    lblPTTT.setFont(new Font("Segoe UI", Font.PLAIN, 13));
	    lblPTTT.setForeground(MauGiaoDien.MAU_CHU_CHINH);
	    lblPTTT.setPreferredSize(new Dimension(100, 28));
	    
	    cboPhuongThucThanhToan = new JComboBox<>();
	    cboPhuongThucThanhToan.addItem("Chuyển khoản");
	    cboPhuongThucThanhToan.addItem("Tiền mặt");
	    cboPhuongThucThanhToan.addItem("Thẻ");
	    cboPhuongThucThanhToan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
	    cboPhuongThucThanhToan.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    cboPhuongThucThanhToan.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
	    
	    pnlPTTT.add(lblPTTT, BorderLayout.WEST);
	    pnlPTTT.add(cboPhuongThucThanhToan, BorderLayout.CENTER);
	    pnlDong2.add(pnlPTTT);
	    
	    // Index 4: Tiền thanh toán
	    pnlDong2.add(taoONhapLieuNgang("Tiền thanh toán:", 120));
	    txtTienDaThanhToan = layTextFieldCuoi();
	    txtTienDaThanhToan.setEditable(true);
	    txtTienDaThanhToan.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    txtTienDaThanhToan.setText("0");
	    
	    pnl.add(pnlDong2);
	    pnl.add(Box.createVerticalStrut(8));

	    // ===== DÒNG 3: Ghi chú chiếm 3 cột đầu (dùng GridBagLayout) =====
	    JPanel pnlDong3 = new JPanel(new GridBagLayout());
	    pnlDong3.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    pnlDong3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

	    GridBagConstraints gbc = new GridBagConstraints();
	    gbc.fill = GridBagConstraints.BOTH;
	    gbc.insets = new Insets(0, 0, 0, 10); // Margin giống như gap của GridLayout
	    gbc.gridy = 0;
	    gbc.weighty = 1.0;

	    // Tạo panel ghi chú
	    JPanel pnlGhiChuWrapper = new JPanel(new BorderLayout(5, 0));
	    pnlGhiChuWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);

	    JLabel lblGhiChu = new JLabel("Ghi chú:");
	    lblGhiChu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
	    lblGhiChu.setForeground(MauGiaoDien.MAU_CHU_CHINH);
	    lblGhiChu.setPreferredSize(new Dimension(70, 28));

	    txaGhiChu = new JTextArea(1, 20);
	    txaGhiChu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
	    txaGhiChu.setForeground(new Color(150, 150, 150));
	    txaGhiChu.setText(PLACEHOLDER_GHI_CHU);
	    txaGhiChu.setBorder(BorderFactory.createCompoundBorder(
	        BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
	        new EmptyBorder(5, 8, 5, 8)
	    ));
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

	    pnlGhiChuWrapper.add(lblGhiChu, BorderLayout.WEST);
	    pnlGhiChuWrapper.add(txaGhiChu, BorderLayout.CENTER);

	    // Ghi chú chiếm 3 cột (gridwidth = 3, weightx = 3.0)
	    gbc.gridx = 0;
	    gbc.gridwidth = 3;
	    gbc.weightx = 3.0;
	    pnlDong3.add(pnlGhiChuWrapper, gbc);

	    // 2 cột trống còn lại
	    gbc.gridwidth = 1;
	    gbc.weightx = 1.0;
	    gbc.insets = new Insets(0, 0, 0, 0);

	    gbc.gridx = 3;
	    pnlDong3.add(new JPanel() {{ setBackground(MauGiaoDien.MAU_NEN_TRANG); }}, gbc);

	    gbc.gridx = 4;
	    pnlDong3.add(new JPanel() {{ setBackground(MauGiaoDien.MAU_NEN_TRANG); }}, gbc);

	    pnl.add(pnlDong3);

	    return pnl;
	}

	// Tạo ô nhập liệu với label và input cùng dòng ngang
	private JPanel taoONhapLieuNgang(String nhan, int chieuRongNhan) {
	    JPanel pnl = new JPanel(new BorderLayout(5, 0));
	    pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    
	    JLabel lbl = new JLabel(nhan);
	    lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
	    lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
	    lbl.setPreferredSize(new Dimension(chieuRongNhan, 28));
	    
	    JTextField txt = new JTextField();
	    txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
	    txt.setBorder(BorderFactory.createCompoundBorder(
	        BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
	        new EmptyBorder(3, 8, 3, 8)
	    ));
	    txt.setEditable(false);
	    txt.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
	    
	    cacTextField = txt;
	    
	    pnl.add(lbl, BorderLayout.WEST);
	    pnl.add(txt, BorderLayout.CENTER);
	    
	    return pnl;
	}

	private JPanel taoPanelBangChiTiet() {
	    JPanel pnl = new JPanel(new BorderLayout(0, 10));
	    pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    
	    // Tiêu đề
	    JLabel lblTieuDe = new JLabel("Chi tiết phiếu nhập");
	    lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 14));
	    lblTieuDe.setForeground(MauGiaoDien.MAU_CHU_CHINH);
	    pnl.add(lblTieuDe, BorderLayout.NORTH);
	    
	    // Bảng chi tiết
	    String[] tieuDe = {"STT", "Mã thuốc", "Tên thuốc", "Số lô", "Hạn sử dụng", "Số lượng", "Đơn giá", "Thành tiền"};
	    
	    mauBangChiTietPhieu = new DefaultTableModel(tieuDe, 0) {
	        private static final long serialVersionUID = 1L;
	        
	        @Override
	        public boolean isCellEditable(int hang, int cot) {
	            return false;
	        }
	    };
	    
	    bangChiTietPhieu = new JTable(mauBangChiTietPhieu);
	    bangChiTietPhieu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
	    bangChiTietPhieu.setRowHeight(35);
	    bangChiTietPhieu.setShowGrid(true);
	    bangChiTietPhieu.setGridColor(MauGiaoDien.MAU_LUOI);
	    bangChiTietPhieu.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    bangChiTietPhieu.getTableHeader().setReorderingAllowed(false);
	    
	    // Header
	    JTableHeader header = bangChiTietPhieu.getTableHeader();
	    header.setFont(new Font("Segoe UI", Font.BOLD, 13));
	    header.setBackground(MauGiaoDien.MAU_CHINH);
	    header.setForeground(MauGiaoDien.MAU_NEN_TRANG);
	    header.setPreferredSize(new Dimension(header.getPreferredSize().width, 35));
	    
	    // Cell renderer
	    bangChiTietPhieu.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
	        private static final long serialVersionUID = 1L;
	        
	        @Override
	        public Component getTableCellRendererComponent(JTable bang, Object gia, boolean chon, 
	                boolean coTieuDiem, int hang, int cot) {
	            Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
	            
	            if (cot >= 5) { // Cột số lượng, đơn giá, thành tiền
	                ((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
	            } else {
	                ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
	            }
	            
	            ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
	            c.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	            c.setForeground(MauGiaoDien.MAU_CHU_CHINH);
	            
	            return c;
	        }
	    });
	    
	    JScrollPane scrTable = new JScrollPane(bangChiTietPhieu);
	    scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
	    scrTable.setPreferredSize(new Dimension(0, 200));
	    pnl.add(scrTable, BorderLayout.CENTER);
	    
	    return pnl;
	}

	private JPanel taoPanelNutDuoi() {
	    JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
	    pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    
	    btnDongThongTin = new NutTuyChinh("Đóng", NutTuyChinh.LoaiNut.PHU);
	    btnDongThongTin.setPreferredSize(new Dimension(120, 35));
	    
	    btnInPhieu = new NutTuyChinh("In phiếu", NutTuyChinh.LoaiNut.PHU);
	    btnInPhieu.setPreferredSize(new Dimension(120, 35));
	    
	    btnXacNhan = new NutTuyChinh("Xác nhận thanh toán", NutTuyChinh.LoaiNut.CHINH);
	    btnXacNhan.setPreferredSize(new Dimension(180, 35));
	    
	    pnl.add(btnDongThongTin);
	    pnl.add(btnInPhieu);
	    pnl.add(btnXacNhan);
	    
	    return pnl;
	}
	
	public void hienThiPanelThongTin() {
	    if (pnlThongTinDuoi != null) {
	        pnlThongTinDuoi.setVisible(true);
	        revalidate();
	        repaint();
	    }
	}

	public void anPanelThongTin() {
	    if (pnlThongTinDuoi != null) {
	        pnlThongTinDuoi.setVisible(false);
	        revalidate();
	        repaint();
	    }
	}

	public void capNhatBangChiTiet(java.util.List<Object[]> danhSachChiTiet) {
	    if (mauBangChiTietPhieu != null) {
	        mauBangChiTietPhieu.setRowCount(0);
	        for (Object[] hang : danhSachChiTiet) {
	            mauBangChiTietPhieu.addRow(hang);
	        }
	    }
	}

	// Getters cho các component mới
	public JTable getBangChiTietPhieu() {
	    return bangChiTietPhieu;
	}

	public DefaultTableModel getMauBangChiTietPhieu() {
	    return mauBangChiTietPhieu;
	}

	public NutTuyChinh getBtnDongThongTin() {
	    return btnDongThongTin;
	}

	public NutTuyChinh getBtnInPhieu() {
	    return btnInPhieu;
	}

	private JTextField cacTextField; // Biến tạm để lưu TextField vừa tạo

	private JTextField layTextFieldCuoi() {
		return cacTextField;
	}

	// ==================== PUBLIC METHODS ====================

	public void capNhatThongTinPhieu(String maNCC, String tenNCC, String thoiGian, String maPhieu, String tenNhanVien) {
	    if (txtMaPhieu != null)
	        txtMaPhieu.setText(maPhieu);
	    if (txtThoiGianLapPhieu != null)
	        txtThoiGianLapPhieu.setText(thoiGian);
	    if (txtNhaCungCap != null)
	        txtNhaCungCap.setText(maNCC + " - " + tenNCC);
	    if (txtNhanVienLap != null)
	        txtNhanVienLap.setText(tenNhanVien);
	}


	public void xoaThongTinPhieu() {
	    if (txtMaPhieu != null) txtMaPhieu.setText("");
	    if (txtThoiGianLapPhieu != null) txtThoiGianLapPhieu.setText("");
	    if (txtNhaCungCap != null) txtNhaCungCap.setText("");
	    if (txtNhanVienLap != null) txtNhanVienLap.setText("");
	    if (txaGhiChu != null) {
	        txaGhiChu.setText(PLACEHOLDER_GHI_CHU);
	        txaGhiChu.setForeground(new Color(150, 150, 150));
	    }
	}

	public String layPhuongThucThanhToanDaChon() {
		if (cboPhuongThucThanhToan != null && cboPhuongThucThanhToan.getSelectedItem() != null) {
			return cboPhuongThucThanhToan.getSelectedItem().toString();
		}
		return "Chuyển khoản";
	}

	public void hienThiGhiChuPhieu(String ghiChu) {
	    if (txaGhiChu != null) {
	        if (ghiChu != null && !ghiChu.trim().isEmpty()) {
	            txaGhiChu.setText(ghiChu);
	            txaGhiChu.setForeground(new Color(50, 50, 50));
	        } else {
	            txaGhiChu.setText(PLACEHOLDER_GHI_CHU);
	            txaGhiChu.setForeground(new Color(150, 150, 150));
	        }
	    }
	}

	public String layGhiChu() {
		if (txaGhiChu != null) {
			String ghiChu = txaGhiChu.getText().trim();
			// Nếu là placeholder hoặc rỗng thì trả về chuỗi rỗng
			if (ghiChu.equals(PLACEHOLDER_GHI_CHU) || ghiChu.isEmpty()) {
				return "";
			}
			return ghiChu;
		}
		return "";
	}

	// ==================== GETTERS ====================

	public JTable getBangPhieuNhap() {
		return bangPhieuNhap;
	}

	public DefaultTableModel getMauBangPhieuNhap() {
		return mauBangPhieuNhap;
	}

	public JTextField getTxtTimKiem() {
		return txtTimKiem;
	}

	public JDateChooser getDateTuNgay() {
		return dateTuNgay;
	}

	public JDateChooser getDateDenNgay() {
		return dateDenNgay;
	}

	public JTextField getTxtTongNo() {
		return txtTongNo;
	}
	
	public JTextField getTxtNhanVienLap() {
	    return txtNhanVienLap;
	}
	
	public JTextField getTxtNhaCungCap() {
	    return txtNhaCungCap;
	}
	
	public JTextField getTxtThoiGianLapPhieu() {
		return txtThoiGianLapPhieu;
	}

	public JTextField getTxtMaPhieu() {
		return txtMaPhieu;
	}

	public JTextField getTxtTongTien() {
		return txtTongTien;
	}

	public JTextField getTxtDaThanhToan() {
		return txtDaThanhToan;
	}

	public JTextField getTxtNoCanTraNCC() {
		return txtNoCanTraNCC;
	}

	public JComboBox<String> getCboPhuongThucThanhToan() {
		return cboPhuongThucThanhToan;
	}

	public JTextField getTxtTienDaThanhToan() {
		return txtTienDaThanhToan;
	}

	public JTextArea getTxaGhiChu() {
		return txaGhiChu;
	}

	public NutTuyChinh getBtnXacNhan() {
		return btnXacNhan;
	}

	public GhiNhanNoNhaCungCapController getController() {
		return controller;
	}
}