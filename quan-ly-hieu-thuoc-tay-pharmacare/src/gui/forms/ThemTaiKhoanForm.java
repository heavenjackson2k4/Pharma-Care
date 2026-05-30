package gui.forms;

import java.awt.*;
import java.awt.event.*;
import java.io.Serializable;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import controller.ThemTaiKhoanController;
import utils.TaiIconSVG;
import utils.MauGiaoDien;
import entity.NhanVien;

public class ThemTaiKhoanForm extends JPanel implements Serializable {
	private static final long serialVersionUID = 1L;
	
	// Components
	private JTextField txtTenNguoiDung;
	private JButton btnCapNhat;
	private JButton btnLuuVaThemMoi;
	private JButton btnXoaTrang;
	private JTextField txtTimKiem;
	private DefaultTableModel mauBang;
	private JComboBox<NhanVien> cboMaNhanVien;
	private JTable tblTaiKhoan;
	private JComboBox<String> cboVaiTro;
	private ThemTaiKhoanController controller;

	// Constructor
	public ThemTaiKhoanForm() throws SQLException {
		khoiTao();
		controller = new ThemTaiKhoanController(this);
		ganSuKien();
		controller.taiDuLieuBang();
		controller.loadComboBoxNhanVien();
	}

	// Khởi tạo giao diện
	private void khoiTao() {
		setLayout(new BorderLayout());
		setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlChinh = new JPanel(new BorderLayout());
		pnlChinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlChinh.setBorder(new EmptyBorder(5, 5, 5, 5));

		JPanel pnlNoiDungChinh = new JPanel(new BorderLayout(0, 20));
		pnlNoiDungChinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlForm = taoPanelForm();
		pnlNoiDungChinh.add(pnlForm, BorderLayout.NORTH);

		JPanel pnlBang = taoPanelBang();
		pnlNoiDungChinh.add(pnlBang, BorderLayout.CENTER);

		pnlChinh.add(pnlNoiDungChinh, BorderLayout.CENTER);
		add(pnlChinh, BorderLayout.CENTER);
	}

	// Tạo panel form nhập liệu
	private JPanel taoPanelForm() {
		JPanel pnl = new JPanel(new BorderLayout());
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
			new EmptyBorder(25, 25, 25, 25)
		));

		JPanel pnlNoiDung = new JPanel(new BorderLayout(30, 0));
		pnlNoiDung.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlFormChinh = new JPanel(new BorderLayout());
		pnlFormChinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlCacTruong = taoPanelCacTruong();
		pnlFormChinh.add(pnlCacTruong, BorderLayout.CENTER);

		JPanel pnlCacNut = taoPanelCacNut();
		pnlFormChinh.add(pnlCacNut, BorderLayout.SOUTH);

		pnlNoiDung.add(pnlFormChinh, BorderLayout.CENTER);
		pnl.add(pnlNoiDung, BorderLayout.CENTER);

		return pnl;
	}

	// Tạo panel các trường nhập liệu - hiển thị trên 1 dòng
	private JPanel taoPanelCacTruong() {
		JPanel pnl = new JPanel(new GridBagLayout());
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 0, 10);

		// Mã nhân viên
		gbc.gridx = 0;
		gbc.weightx = 0;
		pnl.add(taoLabel("Mã nhân viên*", 14, true), gbc);

		gbc.gridx = 1;
		gbc.weightx = 0.33;
		cboMaNhanVien = taoComboBoxNV();
		pnl.add(cboMaNhanVien, gbc);

		// Tên đăng nhập
		gbc.gridx = 2;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 40, 0, 10);
		pnl.add(taoLabel("Tên đăng nhập*", 14, true), gbc);

		gbc.gridx = 3;
		gbc.weightx = 0.33;
		gbc.insets = new Insets(0, 0, 0, 10);
		txtTenNguoiDung = taoTextField("", true);
		pnl.add(txtTenNguoiDung, gbc);

		// Vai trò
		gbc.gridx = 4;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 40, 0, 10);
		pnl.add(taoLabel("Vai trò*", 14, true), gbc);

		gbc.gridx = 5;
		gbc.weightx = 0.33;
		gbc.insets = new Insets(0, 0, 0, 0);
		cboVaiTro = taoComboBoxVaiTro();
		pnl.add(cboVaiTro, gbc);

		return pnl;
	}

	// Tạo panel các nút chức năng
	private JPanel taoPanelCacNut() {
		JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(new EmptyBorder(20, 0, 0, 0));
		
		btnXoaTrang = taoNutVien("Làm mới (F5)", MauGiaoDien.MAU_XANH_LAM, "/icons/cap_nhat.svg");
		btnCapNhat = taoNutVien("Cập nhật (F9)", MauGiaoDien.MAU_VANG, "/icons/cap_nhat.svg");
		btnLuuVaThemMoi = taoNutMauDay("Thêm mới (Ctrl+N)", MauGiaoDien.MAU_XANH_LA, "/icons/them.svg");
		
		pnl.add(btnXoaTrang);
		pnl.add(btnCapNhat);
		pnl.add(btnLuuVaThemMoi);
		
		return pnl;
	}

	// Tạo panel bảng dữ liệu
	private JPanel taoPanelBang() {
		JPanel pnl = new JPanel(new BorderLayout(0, 15));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlThanhCongCu = taoPanelThanhCongCu();
		pnl.add(pnlThanhCongCu, BorderLayout.NORTH);

		taoBang();
		JScrollPane scrTable = new JScrollPane(tblTaiKhoan);
		scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
		scrTable.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);

		pnl.add(scrTable, BorderLayout.CENTER);
		return pnl;
	}

	// Tạo bảng hiển thị danh sách tài khoản
	private void taoBang() {
		String[] tieuDe = { "#", "Mã NV", "Tên đăng nhập", "Vai trò", "Tên nhân viên" };
		mauBang = new DefaultTableModel(tieuDe, 0) {
			private static final long serialVersionUID = 1L;
			
			@Override
			public boolean isCellEditable(int hang, int cot) {
				return false;
			}
		};

		tblTaiKhoan = new JTable(mauBang);
		tblTaiKhoan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		tblTaiKhoan.setRowHeight(40);
		tblTaiKhoan.setShowGrid(true);
		tblTaiKhoan.setGridColor(MauGiaoDien.MAU_LUOI);
		tblTaiKhoan.setSelectionBackground(MauGiaoDien.MAU_CHON);
		tblTaiKhoan.setSelectionForeground(Color.BLACK);
		tblTaiKhoan.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		tblTaiKhoan.getTableHeader().setReorderingAllowed(false);
		tblTaiKhoan.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

		// Header renderer
		DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;
			
			@Override
			public Component getTableCellRendererComponent(JTable bang, Object gia,
					boolean chon, boolean coTieuDiem, int hang, int cot) {
				Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
				c.setBackground(MauGiaoDien.MAU_CHINH);
				c.setForeground(MauGiaoDien.MAU_NEN_TRANG);
				c.setFont(new Font("Segoe UI", Font.BOLD, 13));
				((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
				((JLabel) c).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
				return c;
			}
		};

		for (int i = 0; i < tblTaiKhoan.getColumnCount(); i++) {
			tblTaiKhoan.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
		}

		// Cell renderer - hiển thị 1 dòng
		DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;
			
			@Override
			public Component getTableCellRendererComponent(JTable bang, Object gia,
					boolean chon, boolean coTieuDiem, int hang, int cot) {
				super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
				setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
				setVerticalAlignment(SwingConstants.CENTER);
				return this;
			}
		};

		for (int i = 0; i < tblTaiKhoan.getColumnCount(); i++) {
			tblTaiKhoan.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
		}
		
		// Căn giữa cột STT
		DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
		    private static final long serialVersionUID = 1L;
		    
		    @Override
		    public Component getTableCellRendererComponent(JTable bang, Object gia,
		            boolean chon, boolean coTieuDiem, int hang, int cot) {
		        super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
		        setHorizontalAlignment(SwingConstants.CENTER);
		        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		        return this;
		    }
		};
		tblTaiKhoan.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

		// Đặt độ rộng cố định cho cột STT
		tblTaiKhoan.getColumnModel().getColumn(0).setPreferredWidth(60);
		tblTaiKhoan.getColumnModel().getColumn(0).setMaxWidth(80);
		tblTaiKhoan.getColumnModel().getColumn(0).setMinWidth(50);
	}

	// Tạo thanh công cụ tìm kiếm
	private JPanel taoPanelThanhCongCu() {
		JPanel pnl = new JPanel(new BorderLayout());
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		
		JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		pnlTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		
		JPanel pnlTimKiemWrapper = new JPanel(new BorderLayout());
		pnlTimKiemWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlTimKiemWrapper.setPreferredSize(new Dimension(600, 35));
		pnlTimKiemWrapper.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
		
		txtTimKiem = new JTextField(40);
		txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		txtTimKiem.setBorder(new EmptyBorder(5, 12, 5, 5));
		txtTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		txtTimKiem.setText("Tìm kiếm theo mã NV, tên đăng nhập, vai trò...");
		txtTimKiem.setForeground(new Color(150, 150, 150));
		
		txtTimKiem.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				if (txtTimKiem.getText().equals("Tìm kiếm theo mã NV, tên đăng nhập, vai trò...")) {
					txtTimKiem.setText("");
					txtTimKiem.setForeground(MauGiaoDien.MAU_CHU_CHINH);
				}
			}
			
			@Override
			public void focusLost(FocusEvent e) {
				if (txtTimKiem.getText().isEmpty()) {
					txtTimKiem.setText("Tìm kiếm theo mã NV, tên đăng nhập, vai trò...");
					txtTimKiem.setForeground(new Color(150, 150, 150));
				}
			}
		});
		
		JButton btnTimKiemIcon = new JButton();
		ImageIcon iconTim = TaiIconSVG.taiIconSVG("/icons/tim_kiem.svg", 18, 18, new Color(150, 150, 150));
		if (iconTim != null) {
			btnTimKiemIcon.setIcon(iconTim);
		}
		btnTimKiemIcon.setPreferredSize(new Dimension(40, 35));
		btnTimKiemIcon.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btnTimKiemIcon.setBorder(null);
		btnTimKiemIcon.setFocusPainted(false);
		btnTimKiemIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnTimKiemIcon.setContentAreaFilled(false);
		
		pnlTimKiemWrapper.add(txtTimKiem, BorderLayout.CENTER);
		pnlTimKiemWrapper.add(btnTimKiemIcon, BorderLayout.EAST);
		pnlTimKiem.add(pnlTimKiemWrapper);
		
		pnl.add(pnlTimKiem, BorderLayout.WEST);
		
		return pnl;
	}

	// Tạo label
	private JLabel taoLabel(String text, int coChu, boolean dac) {
		JLabel lbl = new JLabel(text);
		lbl.setFont(new Font("Segoe UI", dac ? Font.BOLD : Font.PLAIN, coChu));
		lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		lbl.setPreferredSize(new Dimension(150, 35));
		return lbl;
	}

	// Tạo text field
	private JTextField taoTextField(String vanBan, boolean coTheChinhSua) {
		JTextField txt = new JTextField(vanBan);
		txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txt.setPreferredSize(new Dimension(200, 35));
		txt.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
			new EmptyBorder(6, 10, 6, 10)
		));
		txt.setEditable(coTheChinhSua);
		if (!coTheChinhSua) {
			txt.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
		}
		return txt;
	}

	// Tạo combo box nhân viên
	private JComboBox<NhanVien> taoComboBoxNV() {
		JComboBox<NhanVien> cbo = new JComboBox<>();
		cbo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cbo.setPreferredSize(new Dimension(200, 35));
		cbo.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		cbo.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
		return cbo;
	}

	// Tạo combo box vai trò
	private JComboBox<String> taoComboBoxVaiTro() {
		JComboBox<String> cbo = new JComboBox<>();
		cbo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cbo.setPreferredSize(new Dimension(200, 35));
		cbo.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		cbo.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
		cbo.addItem("Chọn vai trò");
		cbo.addItem("Nhân viên quản lý");
		cbo.addItem("Nhân viên bán hàng");
		return cbo;
	}

	// Tạo nút có viền
	private JButton taoNutVien(String vanBan, Color mauVien, String duongDanIcon) {
		JButton btn = new JButton(vanBan);
		btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
		btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btn.setForeground(mauVien);
		btn.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(mauVien, 1),
			new EmptyBorder(6, 15, 6, 15)
		));
		btn.setPreferredSize(new Dimension(170, 35));
		btn.setFocusPainted(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		
		if (duongDanIcon != null) {
			ImageIcon icon = TaiIconSVG.taiIconSVG(duongDanIcon, 16, 16, mauVien);
			if (icon != null) {
				btn.setIcon(icon);
				btn.setIconTextGap(8);
			}
		}
		return btn;
	}

	// Tạo nút có màu đầy
	private JButton taoNutMauDay(String vanBan, Color mauNen, String duongDanIcon) {
		JButton btn = new JButton(vanBan);
		btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
		btn.setBackground(mauNen);
		btn.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		btn.setBorder(new EmptyBorder(6, 15, 6, 15));
		btn.setPreferredSize(new Dimension(190, 35));
		btn.setFocusPainted(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btn.setOpaque(true);
		btn.setBorderPainted(false);
		
		if (duongDanIcon != null) {
			ImageIcon icon = TaiIconSVG.taiIconSVG(duongDanIcon, 16, 16, MauGiaoDien.MAU_NEN_TRANG);
			if (icon != null) {
				btn.setIcon(icon);
				btn.setIconTextGap(8);
			}
		}
		return btn;
	}

	// Gán sự kiện cho các components
	private void ganSuKien() {
		// Nút thêm mới
		btnLuuVaThemMoi.addActionListener(e -> controller.xuLyThemTaiKhoan());
		
		// Nút cập nhật
		btnCapNhat.addActionListener(e -> controller.xuLyCapNhat());
		
		// Nút làm mới
		btnXoaTrang.addActionListener(e -> controller.xoaForm());

		// Tìm kiếm real-time
		txtTimKiem.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			public void insertUpdate(javax.swing.event.DocumentEvent e) { timKiemRealTime(); }
			public void removeUpdate(javax.swing.event.DocumentEvent e) { timKiemRealTime(); }
			public void changedUpdate(javax.swing.event.DocumentEvent e) { timKiemRealTime(); }
			
			private void timKiemRealTime() {
				String keyword = txtTimKiem.getText();
				if (!keyword.equals("Tìm kiếm theo mã NV, tên đăng nhập, vai trò...")) {
					controller.timKiem(keyword);
				}
			}
		});

		// Sự kiện click vào bảng
		tblTaiKhoan.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				controller.xuLyClickBang();
			}
		});

		// Kiểm tra tên đăng nhập khi nhập
		txtTenNguoiDung.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				String text = txtTenNguoiDung.getText();
				if (!text.matches("^[a-zA-Z0-9_]*$")) {
					txtTenNguoiDung.setForeground(Color.RED);
				} else {
					txtTenNguoiDung.setForeground(Color.BLACK);
				}
			}
		});

		// Thiết lập phím tắt
		thietLapPhimTat();
	}

	// Thiết lập phím tắt
	private void thietLapPhimTat() {
		InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
		ActionMap actionMap = getActionMap();
		
		// F5 - Làm mới
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "lamMoi");
		actionMap.put("lamMoi", new AbstractAction() {
			private static final long serialVersionUID = 1L;
			@Override
			public void actionPerformed(ActionEvent e) {
				btnXoaTrang.doClick();
			}
		});
		
		// F9 - Cập nhật
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F9, 0), "capNhat");
		actionMap.put("capNhat", new AbstractAction() {
			private static final long serialVersionUID = 1L;
			@Override
			public void actionPerformed(ActionEvent e) {
				btnCapNhat.doClick();
			}
		});
		
		// Ctrl+N - Thêm mới
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "themMoi");
		actionMap.put("themMoi", new AbstractAction() {
			private static final long serialVersionUID = 1L;
			@Override
			public void actionPerformed(ActionEvent e) {
				btnLuuVaThemMoi.doClick();
			}
		});
		
		// Ctrl+F - Focus vào ô tìm kiếm
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "timKiem");
		actionMap.put("timKiem", new AbstractAction() {
			private static final long serialVersionUID = 1L;
			@Override
			public void actionPerformed(ActionEvent e) {
				txtTimKiem.requestFocus();
				txtTimKiem.selectAll();
			}
		});
	}

	// Getters
	public JComboBox<NhanVien> getCboMaNhanVien() { return cboMaNhanVien; }
	public JComboBox<String> getCboVaiTro() { return cboVaiTro; }
	public JTextField getTxtTenNguoiDung() { return txtTenNguoiDung; }
	public JTable getTblTaiKhoan() { return tblTaiKhoan; }
	public DefaultTableModel getMauBang() { return mauBang; }
}