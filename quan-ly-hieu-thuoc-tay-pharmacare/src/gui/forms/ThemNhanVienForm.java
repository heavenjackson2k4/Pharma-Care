package gui.forms;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import com.toedter.calendar.JDateChooser;

import controller.ThemNhanVienController;
import db.KetNoiDataBase;
import utils.MauGiaoDien;
import utils.TaiIconSVG;

public class ThemNhanVienForm extends JPanel {
	private static final long serialVersionUID = 1L;

	private static final String PLACEHOLDER_TIM_KIEM = "Nhập mã, tên nhân viên";

	private JTextField txtSoDienThoai;
	private JTextField txtNgayVaoLam;

	private JRadioButton rdoNam;
	private JRadioButton rdoNu;

	private JTextField txtDiaChi;
	private JButton btnXoa;
	private JButton btnCapNhat;
	private JButton btnLuuVaThemMoi;
	private JButton btnThoat;
	private boolean dangXemDanhSachAn = false;
	private JCheckBox chkChonTatCaHeader;

	// Components bảng
	private JTextField txtTimKiem;
	private JButton btnNhapTuFile;
	private JButton btnXuatFile;
	private DefaultTableModel mauBang;
	private JTextField txtMaNhanVien;
	private JTextField txtTenNhanVien;
	private JDateChooser txtNgaySinh;
	private JTextField txtEmail;
	private JTextField txtSoCMND;
	private JTable tblNhanVien;
	private Connection ketNoi;
	private JButton btnXoaTrang;
	private ButtonGroup nhom;
	private ThemNhanVienController controller;
	private JButton btnKhoiPhuc;
	// FIELD
	private String maNhanVienDangChon = null;

	private JButton btnXemLuoi;

	public ThemNhanVienForm() throws SQLException {
		khoiTao();
		khoiTaoKetNoi();
		controller = new ThemNhanVienController(this);
		ganSuKien();

		// Đăng ký phím tắt sau khi form được add vào container
		this.addAncestorListener(new javax.swing.event.AncestorListener() {
			@Override
			public void ancestorAdded(javax.swing.event.AncestorEvent event) {
				ganPhimTat(); // Gọi khi form được thêm vào container
			}

			@Override
			public void ancestorRemoved(javax.swing.event.AncestorEvent event) {
			}

			@Override
			public void ancestorMoved(javax.swing.event.AncestorEvent event) {
			}
		});

		controller.taoMaTuDong();
		controller.taiDuLieuLenBang();
	}

	private void ganPhimTat() {
		InputMap inputMap = this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
		ActionMap actionMap = this.getActionMap();

		InputMap tableInputMap = tblNhanVien.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
		ActionMap tableActionMap = tblNhanVien.getActionMap();

		// CTRL + R
		KeyStroke lamMoiKey = KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK);
		AbstractAction lamMoiAction = new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				System.out.println("CTRL+R - Làm mới");
				controller.xoaForm();
			}
		};
		inputMap.put(lamMoiKey, "lamMoi");
		actionMap.put("lamMoi", lamMoiAction);
		tableInputMap.put(lamMoiKey, "lamMoi");
		tableActionMap.put("lamMoi", lamMoiAction);

		// DELETE - Xóa
		KeyStroke xoaKey = KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0);
		AbstractAction xoaAction = new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				System.out.println("DELETE - Xóa");
				try {
					controller.xuLyXoa();
				} catch (SQLException ex) {
					ex.printStackTrace();
				}
			}
		};
		inputMap.put(xoaKey, "xoa");
		actionMap.put("xoa", xoaAction);
		tableInputMap.put(xoaKey, "xoa");
		tableActionMap.put("xoa", xoaAction);

		// CTRL + U
		KeyStroke capNhatKey = KeyStroke.getKeyStroke(KeyEvent.VK_U, InputEvent.CTRL_DOWN_MASK);
		AbstractAction capNhatAction = new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				System.out.println("CTRL+U - Cập nhật");
				try {
					controller.xuLyCapNhat();
				} catch (SQLException ex) {
					ex.printStackTrace();
				}
			}
		};
		inputMap.put(capNhatKey, "capNhat");
		actionMap.put("capNhat", capNhatAction);
		tableInputMap.put(capNhatKey, "capNhat");
		tableActionMap.put("capNhat", capNhatAction);

		// CTRL + S
		KeyStroke luuKey = KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK);
		AbstractAction luuAction = new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				System.out.println("CTRL+S - Lưu");
				controller.xuLyLuu();
			}
		};
		inputMap.put(luuKey, "luu");
		actionMap.put("luu", luuAction);
		tableInputMap.put(luuKey, "luu");
		tableActionMap.put("luu", luuAction);
		// CTRL + I - Nhập file
		KeyStroke nhapFileKey = KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK);
		AbstractAction nhapFileAction = new AbstractAction() {
			private static final long serialVersionUID = 1L;
			@Override
			public void actionPerformed(ActionEvent e) {
				System.out.println("CTRL+I - Nhập file");
				controller.nhapExcelNhanVien();
			}
		};
		inputMap.put(nhapFileKey, "nhapFile");
		actionMap.put("nhapFile", nhapFileAction);
		tableInputMap.put(nhapFileKey, "nhapFile");
		tableActionMap.put("nhapFile", nhapFileAction);

		// CTRL + E - Xuất file
		KeyStroke xuatFileKey = KeyStroke.getKeyStroke(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK);
		AbstractAction xuatFileAction = new AbstractAction() {
			private static final long serialVersionUID = 1L;
			@Override
			public void actionPerformed(ActionEvent e) {
				System.out.println("CTRL+E - Xuất file");
				controller.xuatExcelTuBang();
			}
		};
		inputMap.put(xuatFileKey, "xuatFile");
		actionMap.put("xuatFile", xuatFileAction);
		tableInputMap.put(xuatFileKey, "xuatFile");
		tableActionMap.put("xuatFile", xuatFileAction);
		// CTRL + K - Khôi phục
		KeyStroke khoiPhucKey = KeyStroke.getKeyStroke(KeyEvent.VK_K, InputEvent.CTRL_DOWN_MASK);
		AbstractAction khoiPhucAction = new AbstractAction() {
			private static final long serialVersionUID = 1L;
			@Override
			public void actionPerformed(ActionEvent e) {
				System.out.println("CTRL+K - Khôi phục");
				try {
					controller.xuLyKhoiPhuc();
				} catch (SQLException ex) {
					ex.printStackTrace();
				}
			}
		};
		inputMap.put(khoiPhucKey, "khoiPhuc");
		actionMap.put("khoiPhuc", khoiPhucAction);
		tableInputMap.put(khoiPhucKey, "khoiPhuc");
		tableActionMap.put("khoiPhuc", khoiPhucAction);
	}

	private void ganSuKien() {
		// NÚT
		btnLuuVaThemMoi.addActionListener(e -> controller.xuLyLuuVaThemMoi());
		btnCapNhat.addActionListener(e -> {
			try {
				controller.xuLyCapNhat();
			} catch (SQLException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		btnXoa.addActionListener(e -> {
			try {
				controller.xuLyXoa();
			} catch (SQLException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		btnXoaTrang.addActionListener(e -> controller.xoaForm());
		btnNhapTuFile.addActionListener(e -> controller.nhapExcelNhanVien());
		btnXuatFile.addActionListener(e -> controller.xuatExcelTuBang());
		// NÚT XEM LƯỚI - Hiển thị nhân viên đã xóa
		btnXemLuoi.addActionListener(e -> {
			try {
				if (dangXemDanhSachAn) {
					controller.taiDuLieuLenBang();
					btnXemLuoi.setText("Danh sách ẩn");

					// Đổi icon về mặc định
					ImageIcon iconMenu = TaiIconSVG.taiIconSVG("/icons/an.svg", 16, 16, MauGiaoDien.MAU_CHU_CHINH);
					if (iconMenu != null)
						btnXemLuoi.setIcon(iconMenu);

					btnLuuVaThemMoi.setEnabled(true);
					btnCapNhat.setEnabled(true);
					btnXoa.setEnabled(true);
					btnKhoiPhuc.setVisible(false);

					dangXemDanhSachAn = false;
				} else {
					controller.hienThiNhanVienDaXoa();
					btnXemLuoi.setText("Danh sách chính");

					// Đổi icon sang icon "trở về"
					ImageIcon iconBack = TaiIconSVG.taiIconSVG("/icons/hien_thi.svg", 16, 16,
							MauGiaoDien.MAU_CHU_CHINH);
					if (iconBack != null)
						btnXemLuoi.setIcon(iconBack);

					btnLuuVaThemMoi.setEnabled(false);
					btnCapNhat.setEnabled(false);
					btnXoa.setEnabled(false);
					btnKhoiPhuc.setVisible(true);

					dangXemDanhSachAn = true;
				}
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
		});

		btnKhoiPhuc.addActionListener(e -> {
			try {
				controller.xuLyKhoiPhuc();
			} catch (SQLException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		// CLICK BẢNG
		tblNhanVien.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseClicked(java.awt.event.MouseEvent e) {
				controller.xuLyClickBang();
			}
		});

		// TÌM KIẾM
		txtTimKiem.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			public void insertUpdate(javax.swing.event.DocumentEvent e) {
				try {
					controller.timKiem(txtTimKiem.getText());
				} catch (SQLException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
			}

			public void removeUpdate(javax.swing.event.DocumentEvent e) {
				try {
					controller.timKiem(txtTimKiem.getText());
				} catch (SQLException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
			}

			public void changedUpdate(javax.swing.event.DocumentEvent e) {
				try {
					controller.timKiem(txtTimKiem.getText());
				} catch (SQLException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
			}
		});

	}

	private void khoiTaoKetNoi() {
		try {
			ketNoi = KetNoiDataBase.layTheHien().ketNoi();
			if (ketNoi != null) {
				System.out.println("Kết nối database thành công từ form!");
			} else {
				JOptionPane.showMessageDialog(this, "Không thể kết nối đến database!", "Lỗi",
						JOptionPane.ERROR_MESSAGE);
			}
		} catch (Exception e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "Lỗi kết nối database: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void khoiTao() {
		setLayout(new BorderLayout());
		setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlChinh = new JPanel(new BorderLayout());
		pnlChinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlChinh.setBorder(new EmptyBorder(5, 5, 5, 5));

		// Panel nội dung chính
		JPanel pnlNoiDungChinh = new JPanel(new BorderLayout(0, 20));
		pnlNoiDungChinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Panel form thêm nhân viên
		JPanel pnlForm = taoPanelForm();
		pnlNoiDungChinh.add(pnlForm, BorderLayout.NORTH);

		// Panel bảng thông tin nhân viên
		JPanel pnlBang = taoPanelBang();
		pnlNoiDungChinh.add(pnlBang, BorderLayout.CENTER);

		pnlChinh.add(pnlNoiDungChinh, BorderLayout.CENTER);

		add(pnlChinh, BorderLayout.CENTER);
	}

	// ==================== FORM ====================

	private JPanel taoPanelForm() {
		JPanel pnl = new JPanel(new BorderLayout());
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
				new EmptyBorder(25, 25, 25, 25)));

		JPanel pnlNoiDung = new JPanel(new BorderLayout(30, 0));
		pnlNoiDung.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Panel form chính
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

	private JPanel taoPanelCacTruong() {
		JPanel pnl = new JPanel(new GridBagLayout());
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(0, 0, 15, 15);
		gbc.anchor = GridBagConstraints.WEST;

		// Hàng 1: Mã nhân viên, Tên nhân viên, Ngày sinh
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0;
		pnl.add(taoLabel("Mã nhân viên", 14, false), gbc);

		gbc.gridx = 1;
		gbc.gridy = 0;
		gbc.weightx = 1.0;
		txtMaNhanVien = taoTextField("", false);
		pnl.add(txtMaNhanVien, gbc);

		gbc.gridx = 2;
		gbc.gridy = 0;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 20, 15, 15);
		pnl.add(taoLabel("Tên nhân viên *", 14, false), gbc);

		gbc.gridx = 3;
		gbc.gridy = 0;
		gbc.weightx = 1.0;
		gbc.insets = new Insets(0, 0, 15, 15);
		txtTenNhanVien = taoTextField("", true);
		kiemTraRegex(txtTenNhanVien, "TEN");
		pnl.add(txtTenNhanVien, gbc);

		gbc.gridx = 4;
		gbc.gridy = 0;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 20, 15, 15);
		pnl.add(taoLabel("Ngày sinh", 14, false), gbc);

		gbc.gridx = 5;
		gbc.gridy = 0;
		gbc.weightx = 1.0;
		gbc.insets = new Insets(0, 0, 15, 0);
		txtNgaySinh = taoDateField();
		pnl.add(txtNgaySinh, gbc);

		// Hàng 2: Số điện thoại, Giới tính, Email
		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 0, 15, 15);
		pnl.add(taoLabel("Số điện thoại *", 14, false), gbc);

		gbc.gridx = 1;
		gbc.gridy = 1;
		gbc.weightx = 1.0;
		txtSoDienThoai = taoTextField("", true);
		kiemTraRegex(txtSoDienThoai, "SDT");
		pnl.add(txtSoDienThoai, gbc);

		gbc.gridx = 2;
		gbc.gridy = 1;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 20, 15, 15);
		pnl.add(taoLabel("Giới tính", 14, false), gbc);

		gbc.gridx = 3;
		gbc.gridy = 1;
		gbc.weightx = 1.0;
		gbc.insets = new Insets(0, 0, 15, 15);
		gbc.fill = GridBagConstraints.NONE;
		pnl.add(taoPanelRadioGioiTinh(), gbc);

		gbc.gridx = 4;
		gbc.gridy = 1;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 20, 15, 15);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		pnl.add(taoLabel("Email", 14, false), gbc);

		gbc.gridx = 5;
		gbc.gridy = 1;
		gbc.weightx = 1.0;
		gbc.insets = new Insets(0, 0, 15, 0);
		txtEmail = taoTextField("", true);
		kiemTraRegex(txtEmail, "EMAIL");
		pnl.add(txtEmail, gbc);
		// Hàng 3: Ngày vào làm, Địa chỉ, Số CMND/CCCD
		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 0, 15, 15);
		pnl.add(taoLabel("Ngày vào làm", 14, false), gbc);

		gbc.gridx = 1;
		gbc.gridy = 2;
		gbc.weightx = 1.0;
		txtNgayVaoLam = taoTextField(layThoiGianHienTai(), false);
		pnl.add(txtNgayVaoLam, gbc);

		gbc.gridx = 2;
		gbc.gridy = 2;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 20, 15, 15);
		pnl.add(taoLabel("Địa chỉ chi tiết", 14, false), gbc);

		gbc.gridx = 3;
		gbc.gridy = 2;
		gbc.weightx = 1.0;
		gbc.insets = new Insets(0, 0, 15, 15);
		txtDiaChi = taoTextField("", true);
		kiemTraRegex(txtDiaChi, "DIACHI");
		pnl.add(txtDiaChi, gbc);

		gbc.gridx = 4;
		gbc.gridy = 2;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 20, 15, 15);
		pnl.add(taoLabel("Số CMND/CCCD *", 14, false), gbc);

		gbc.gridx = 5;
		gbc.gridy = 2;
		gbc.weightx = 1.0;
		gbc.insets = new Insets(0, 0, 15, 0);
		txtSoCMND = taoTextField("", true);
		kiemTraRegex(txtSoCMND, "CMND");
		pnl.add(txtSoCMND, gbc);

		return pnl;
	}

// ==================== METHODS CHO CONTROLLER ====================

	public String layGioiTinhTuRadio() {
		if (rdoNam.isSelected())
			return "Nam";
		if (rdoNu.isSelected())
			return "Nữ";
		return null;
	}

	// Getter methods
	public JTextField getTxtMaNhanVien() {
		return txtMaNhanVien;
	}

	public JTextField getTxtTenNhanVien() {
		return txtTenNhanVien;
	}

	public JTextField getTxtSoDienThoai() {
		return txtSoDienThoai;
	}

	public JTextField getTxtEmail() {
		return txtEmail;
	}

	public JTextField getTxtSoCMND() {
		return txtSoCMND;
	}

	public JTextField getTxtDiaChi() {
		return txtDiaChi;
	}

	public JDateChooser getTxtNgaySinh() {
		return txtNgaySinh;
	}

	public JTextField getTxtNgayVaoLam() {
		return txtNgayVaoLam;
	}

	public JRadioButton getRdoNam() {
		return rdoNam;
	}

	public JRadioButton getRdoNu() {
		return rdoNu;
	}

	public JTextField getTxtTimKiem() {
		return txtTimKiem;
	}

	public JTable getTblNhanVien() {
		return tblNhanVien;
	}

	public DefaultTableModel getMauBang() {
		return mauBang;
	}

	public JButton getBtnLuuVaThemMoi() {
		return btnLuuVaThemMoi;
	}

	public JButton getBtnCapNhat() {
		return btnCapNhat;
	}

	public JButton getBtnXoa() {
		return btnXoa;
	}

	public JButton getBtnXoaTrang() {
		return btnXoaTrang;
	}

	public JButton getBtnThoat() {
		return btnThoat;
	}

	public JButton getBtnNhapTuFile() {
		return btnNhapTuFile;
	}

	public JButton getBtnXuatFile() {
		return btnXuatFile;
	}

// GET/SET MA
	public String getMaNhanVienDangChon() {
		return maNhanVienDangChon;
	}

	public void setMaNhanVienDangChon(String ma) {
		this.maNhanVienDangChon = ma;
	}

// Phương thức tạo date field 
	private JDateChooser taoDateField() {
		JDateChooser dateChooser = new JDateChooser();
		dateChooser.setDateFormatString("dd/MM/yyyy");
		dateChooser.setPreferredSize(new Dimension(260, 35));
		dateChooser.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1), new EmptyBorder(0, 8, 0, 0)));
		dateChooser.setBackground(Color.WHITE);

		// Tùy chỉnh JTextField
		JTextField txtDate = (JTextField) dateChooser.getDateEditor().getUiComponent();
		txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtDate.setBorder(new EmptyBorder(6, 2, 6, 5));
		txtDate.setForeground(new Color(100, 100, 100));
		txtDate.setBackground(Color.WHITE);

		// Tùy chỉnh button calendar
		JButton btnCalendar = (JButton) dateChooser.getCalendarButton();
		btnCalendar.setPreferredSize(new Dimension(35, 35));
		btnCalendar.setBorder(null);
		btnCalendar.setBackground(Color.WHITE);
		btnCalendar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnCalendar.setFocusPainted(false);

		return dateChooser;
	}

	private JPanel taoPanelRadioGioiTinh() {
		JPanel pnl = new JPanel(new GridLayout(1, 2, 15, 10));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		rdoNam = new JRadioButton("Nam");
		rdoNam.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		rdoNam.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		rdoNam.setSelected(true);
		rdoNam.setFocusPainted(false);
		rdoNam.setPreferredSize(new Dimension(80, 35));
		rdoNam.setIconTextGap(8);

		rdoNu = new JRadioButton("Nữ");
		rdoNu.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		rdoNu.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		rdoNu.setFocusPainted(false);
		rdoNu.setPreferredSize(new Dimension(80, 35));
		rdoNu.setIconTextGap(8);

		nhom = new ButtonGroup();
		nhom.add(rdoNam);
		nhom.add(rdoNu);

		pnl.add(rdoNam);
		pnl.add(rdoNu);

		return pnl;
	}

	private JPanel taoPanelCacNut() {
		JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(new EmptyBorder(20, 0, 0, 0));

		btnXoaTrang = taoNutVien("Làm mới", MauGiaoDien.MAU_XANH_LAM, "/icons/lam_moi.svg");
		btnXoaTrang.setToolTipText("Nhấn Ctrl+R để làm mới form");

		btnXoa = taoNutVien("Xóa", MauGiaoDien.MAU_DO, "/icons/xoa.svg");
		btnXoa.setToolTipText("Nhấn Delete để xóa nhân viên đã chọn");

		btnCapNhat = taoNutVien("Cập nhật", MauGiaoDien.MAU_XANH_LAM, "/icons/cap_nhat.svg");
		btnCapNhat.setToolTipText("Nhấn Ctrl+U để cập nhật thông tin");

		btnLuuVaThemMoi = taoNutMauDay("Thêm", MauGiaoDien.MAU_XANH_LA, "/icons/them.svg");
		btnLuuVaThemMoi.setToolTipText("Nhấn Ctrl+S để thêm mới");

		btnKhoiPhuc = taoNutVien("Khôi Phục", MauGiaoDien.MAU_CHINH, "/icons/khoi_phuc.svg");
		btnKhoiPhuc.setToolTipText("Nhấn Ctrl+K để khôi phục nhân viên");

		pnl.add(btnXoaTrang);
		pnl.add(btnXoa);
		pnl.add(btnCapNhat);
		pnl.add(btnLuuVaThemMoi);
		pnl.add(btnKhoiPhuc);

		return pnl;
	}

	private JPanel taoPanelBang() {
		JPanel pnl = new JPanel(new BorderLayout(0, 15));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Thanh công cụ
		JPanel pnlThanhCongCu = taoPanelThanhCongCu();
		pnl.add(pnlThanhCongCu, BorderLayout.NORTH);

		// TẠO BẢNG
		taoBang();

		// SCROLL PANE - KHÔNG GIỚI HẠN CHiều CAO
		JScrollPane scrTable = new JScrollPane(tblNhanVien);
		scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
		scrTable.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);
		scrTable.setPreferredSize(new Dimension(0, 400)); // CHỈNH 400px HOẶC 500px

		pnl.add(scrTable, BorderLayout.CENTER); // THÊM SCROLL PANE

		return pnl;
	}

	private JPanel taoPanelThanhCongCu() {
		JPanel pnl = new JPanel(new BorderLayout());
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		pnlTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlTimKiemWrapper = new JPanel(new BorderLayout());
		pnlTimKiemWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlTimKiemWrapper.setPreferredSize(new Dimension(800, 35));
		pnlTimKiemWrapper.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));

		txtTimKiem = new JTextField(40);
		txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		txtTimKiem.setBorder(new EmptyBorder(5, 12, 5, 5));
		txtTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		txtTimKiem.setText(PLACEHOLDER_TIM_KIEM);
		txtTimKiem.setForeground(new Color(160, 160, 160)); // Màu xám nhạt cho placeholder

		txtTimKiem.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (txtTimKiem.getText().equals(PLACEHOLDER_TIM_KIEM)) {
					txtTimKiem.setText("");
					txtTimKiem.setForeground(MauGiaoDien.MAU_CHU_CHINH);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				if (txtTimKiem.getText().trim().isEmpty()) {
					txtTimKiem.setText(PLACEHOLDER_TIM_KIEM);
					txtTimKiem.setForeground(new Color(160, 160, 160));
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
		btnTimKiemIcon.setOpaque(false);
		btnTimKiemIcon.setContentAreaFilled(false);
		btnTimKiemIcon.setBorderPainted(false);

		pnlTimKiemWrapper.add(txtTimKiem, BorderLayout.CENTER);
		pnlTimKiemWrapper.add(btnTimKiemIcon, BorderLayout.EAST);

		pnlTimKiem.add(pnlTimKiemWrapper);

		JPanel pnlCacNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		pnlCacNut.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		btnNhapTuFile = taoNutThanhCongCu("Nhập từ file", "/icons/nhap_file.svg");
		btnNhapTuFile.setToolTipText("Dùng Ctrl+I để nhập");
		btnXuatFile = taoNutThanhCongCu("Xuất file", "/icons/xuat_file.svg");
		btnXuatFile.setToolTipText("Dùng Ctrl+E để xuất");
		btnXemLuoi = taoNutThanhCongCu("Danh sách ẩn", "/icons/an.svg");

		pnlCacNut.add(btnNhapTuFile);
		pnlCacNut.add(btnXuatFile);
		pnlCacNut.add(btnXemLuoi);

		pnl.add(pnlTimKiem, BorderLayout.WEST);
		pnl.add(pnlCacNut, BorderLayout.EAST);

		return pnl;
	}

	private void taoBang() {
		String[] tieuDe = { "", "Mã NV", "Họ tên", "Số điện thoại", "Giới tính", "Ngày sinh", "Ngày vào làm", "Email",
				"Địa chỉ", "Số CMND" };
		mauBang = new DefaultTableModel(tieuDe, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int hang, int cot) {
				return cot == 0;
			}

			@Override
			public Class<?> getColumnClass(int chiSo) {
				return chiSo == 0 ? Boolean.class : String.class;
			}
		};

		tblNhanVien = new JTable(mauBang);
		tblNhanVien.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		tblNhanVien.setRowHeight(55);
		tblNhanVien.setShowGrid(true);
		tblNhanVien.setGridColor(MauGiaoDien.MAU_LUOI);
		tblNhanVien.setSelectionBackground(MauGiaoDien.MAU_CHON);
		tblNhanVien.setSelectionForeground(Color.BLACK);
		tblNhanVien.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		tblNhanVien.getTableHeader().setReorderingAllowed(false);

		TableColumnModel mauCot = tblNhanVien.getColumnModel();

		// Cố định kích thước các cột (10 cột)
		int[] chieuRongCot = { 50, 100, 180, 120, 80, 100, 110, 200, 250, 200 };
		for (int i = 0; i < tblNhanVien.getColumnCount(); i++) {
			mauCot.getColumn(i).setPreferredWidth(chieuRongCot[i]);
			mauCot.getColumn(i).setMinWidth(chieuRongCot[i]);
			if (i != 8 && i != 9) {
				mauCot.getColumn(i).setMaxWidth(chieuRongCot[i]);
			}

		}

		// Điều chỉnh cột Địa chỉ
		mauCot.getColumn(8).setPreferredWidth(400);
		mauCot.getColumn(8).setMinWidth(300);
		// Điều chỉnh cột CMND
		mauCot.getColumn(9).setPreferredWidth(400);
		mauCot.getColumn(9).setMinWidth(300);

		// tao CheckBox tong cột 0
		chkChonTatCaHeader = new JCheckBox();
		chkChonTatCaHeader.setHorizontalAlignment(SwingConstants.CENTER);
		chkChonTatCaHeader.setOpaque(false);
		chkChonTatCaHeader.setBackground(MauGiaoDien.MAU_CHINH);
		// Renderer cho cột 0 (checkbox header)
		mauCot.getColumn(0).setHeaderRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable bang, Object gia, boolean chon, boolean coTieuDiem,
					int hang, int cot) {
				JPanel pnl = new JPanel(new GridBagLayout());
				pnl.setOpaque(true);
				pnl.setBackground(MauGiaoDien.MAU_CHINH);
				pnl.add(chkChonTatCaHeader);
				return pnl;
			}
		});

		// Renderer cho header các cột còn lại (1-9)
		DefaultTableCellRenderer headerTextRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable bang, Object gia, boolean chon, boolean coTieuDiem,
					int hang, int cot) {
				JLabel lbl = (JLabel) super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
				lbl.setOpaque(true);
				lbl.setBackground(MauGiaoDien.MAU_CHINH);
				lbl.setForeground(MauGiaoDien.MAU_NEN_TRANG);
				lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
				lbl.setHorizontalAlignment(SwingConstants.LEFT);
				lbl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
				return lbl;
			}
		};

		// Áp dụng renderer cho các cột từ 1-9
		for (int i = 1; i < mauCot.getColumnCount(); i++) {
			mauCot.getColumn(i).setHeaderRenderer(headerTextRenderer);
		}
		// Renderer cho cell - CHỈ ÁP DỤNG CHO CÁC CỘT TỪ 1-9 (KHÔNG PHẢI CỘT CHECKBOX)
		DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable bang, Object gia, boolean chon, boolean coTieuDiem,
					int hang, int cot) {

				// Nếu là cột checkbox (cột 0), trả về renderer mặc định
				if (cot == 0) {
					return super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
				}

				// Các cột text khác dùng KhoRenderBang
				return new KhoRenderBang().getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
			}
		};

		tblNhanVien.setDefaultRenderer(Object.class, cellRenderer);

		// Header
		JTableHeader pheader = tblNhanVien.getTableHeader();
		pheader.setFont(new Font("Segoe UI", Font.BOLD, 13));
		pheader.setBackground(MauGiaoDien.MAU_CHINH);
		pheader.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		pheader.setPreferredSize(new Dimension(pheader.getPreferredSize().width, 45));
		pheader.setOpaque(true);

		// ===== SỰ KIỆN CLICK VÀO CHECKBOX HEADER ĐỂ CHỌN/BỎ CHỌN TẤT CẢ =====
		pheader.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				int col = tblNhanVien.columnAtPoint(e.getPoint());
				if (col == 0) { // Chỉ xử lý khi click vào cột checkbox
					boolean hienTai = chkChonTatCaHeader.isSelected();
					boolean moi = !hienTai;
					chkChonTatCaHeader.setSelected(moi);

					// Cập nhật tất cả các checkbox trong bảng
					DefaultTableModel model = (DefaultTableModel) tblNhanVien.getModel();
					for (int i = 0; i < model.getRowCount(); i++) {
						model.setValueAt(moi, i, 0);
					}
					pheader.repaint();
				}
			}
		});
	}

	// ==================== CÁC PHƯƠNG THỨC HỖ TRỢ ====================

	private JLabel taoLabel(String text, int coChu, boolean dac) {
		JLabel lbl = new JLabel(text);
		lbl.setFont(new Font("Segoe UI", dac ? Font.BOLD : Font.PLAIN, coChu));
		lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		lbl.setPreferredSize(new Dimension(240, 35));
		return lbl;
	}

	private JTextField taoTextField(String vanBan, boolean coTheChinhSua) {
		JTextField txt = new JTextField(vanBan);
		txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txt.setPreferredSize(new Dimension(260, 35));
		txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
				new EmptyBorder(6, 10, 6, 10)));
		txt.setEditable(coTheChinhSua);
		if (!coTheChinhSua) {
			txt.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
		}
		return txt;
	}
	
	private JButton taoNutVien(String vanBan, Color mauVien, String duongDanIcon) {
		JButton btn = new JButton(vanBan);
		btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
		btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btn.setForeground(mauVien);
		btn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(mauVien, 1),
				new EmptyBorder(6, 15, 6, 15)));
		btn.setPreferredSize(new Dimension(130, 35));
		btn.setMinimumSize(new Dimension(130, 35));
		btn.setMaximumSize(new Dimension(130, 35));
		btn.setFocusPainted(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btn.setOpaque(true);
		btn.setContentAreaFilled(true);

		if (duongDanIcon != null) {
			ImageIcon icon = TaiIconSVG.taiIconSVG(duongDanIcon, 16, 16, mauVien);
			if (icon != null) {
				btn.setIcon(icon);
				btn.setIconTextGap(8);
			}
		}

		return btn;
	}

	private JButton taoNutMauDay(String vanBan, Color mauNen, String duongDanIcon) {
		JButton btn = new JButton(vanBan);
		btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
		btn.setBackground(mauNen);
		btn.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		btn.setBorder(new EmptyBorder(6, 15, 6, 15));
		btn.setPreferredSize(new Dimension(170, 35));
		btn.setMinimumSize(new Dimension(170, 35));
		btn.setMaximumSize(new Dimension(170, 35));
		btn.setFocusPainted(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btn.setOpaque(true);
		btn.setContentAreaFilled(true);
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

	private JButton taoNutThanhCongCu(String vanBan, String duongDanIcon) {
		JButton btn = new JButton(vanBan);
		btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btn.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		btn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
				new EmptyBorder(6, 15, 6, 15)));
		btn.setPreferredSize(new Dimension(150, 35));
		btn.setMinimumSize(new Dimension(150, 35));
		btn.setMaximumSize(new Dimension(150, 35));
		btn.setFocusPainted(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

		if (duongDanIcon != null) {
			ImageIcon icon = TaiIconSVG.taiIconSVG(duongDanIcon, 16, 16, MauGiaoDien.MAU_CHU_CHINH);
			if (icon != null) {
				btn.setIcon(icon);
				btn.setIconTextGap(8);
			}
		}

		return btn;
	}

	// ==================== INNER CLASS RENDERER ====================

	private class KhoRenderBang extends DefaultTableCellRenderer {
		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable bang, Object gia, boolean chon, boolean coTieuDiem,
				int hang, int cot) {

			if (cot == 0) {
				return super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
			}

			JPanel pnl = new JPanel(new BorderLayout());
			pnl.setOpaque(true);
			pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

			if (chon) {
				pnl.setBackground(MauGiaoDien.MAU_CHON);
			} else {
				pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
			}

			String vanBan = gia != null ? gia.toString() : "";
			String vanBanHienThi = vanBan;

			if (!vanBan.isEmpty()) {
				int chieuRongCot = bang.getColumnModel().getColumn(cot).getWidth();
				int chieuRongCoDung = chieuRongCot - 15;

				FontMetrics fm = getFontMetrics(new Font("Segoe UI", Font.PLAIN, 13));

				String[] tuDung = vanBan.split("\\s+");
				StringBuilder dong1 = new StringBuilder();
				StringBuilder dong2 = new StringBuilder();
				StringBuilder dongHienTai = dong1;
				int soDong = 1;

				for (String tu : tuDung) {
					String dongKiem = dongHienTai.length() == 0 ? tu : dongHienTai + " " + tu;
					int chieuRongDong = fm.stringWidth(dongKiem);

					if (chieuRongDong <= chieuRongCoDung) {
						if (dongHienTai.length() > 0) {
							dongHienTai.append(" ");
						}
						dongHienTai.append(tu);
					} else {
						if (soDong == 1) {
							soDong = 2;
							dongHienTai = dong2;
							dongHienTai.append(tu);
						} else {
							String dong2Str = dong2.toString();
							while (fm.stringWidth(dong2Str + "...") > chieuRongCoDung && dong2Str.length() > 0) {
								int viTriCuoi = dong2Str.lastIndexOf(' ');
								if (viTriCuoi > 0) {
									dong2Str = dong2Str.substring(0, viTriCuoi);
								} else {
									dong2Str = dong2Str.substring(0, Math.max(0, dong2Str.length() - 1));
								}
							}
							vanBanHienThi = dong1.toString().trim() + "\n" + dong2Str.trim() + "...";
							break;
						}
					}
				}

				if (soDong <= 2 && !vanBanHienThi.contains("...")) {
					vanBanHienThi = dong1.toString().trim();
					if (dong2.length() > 0) {
						vanBanHienThi += "\n" + dong2.toString().trim();
					}
				}
			}

			String htmlVanBan = vanBanHienThi.replace("\n", "<br>");
			JLabel lbl = new JLabel("<html>" + htmlVanBan + "</html>");
			lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
			lbl.setVerticalAlignment(SwingConstants.TOP);

			if (chon) {
				lbl.setForeground(Color.BLACK);
			} else {
				lbl.setForeground(bang.getForeground());
			}

			pnl.add(lbl, BorderLayout.CENTER);

			return pnl;
		}
	}

	public boolean coDongDuocChon() {
		int soLuongChon = 0;
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			Boolean checked = (Boolean) mauBang.getValueAt(i, 0);
			if (checked != null && checked) {
				soLuongChon++;
			}
		}
		// Nếu số lượng chọn = 0 hoặc = tổng số dòng => coi như không chọn
		return soLuongChon > 0 && soLuongChon < mauBang.getRowCount();
	}

	public java.util.List<Integer> layDanhSachDongDuocChon() {
		java.util.List<Integer> danhSach = new java.util.ArrayList<>();
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			Boolean checked = (Boolean) mauBang.getValueAt(i, 0);
			if (checked != null && checked) {
				danhSach.add(i);
			}
		}
		return danhSach;
	}

	private void kiemTraRegex(JTextField txt, String loaiTruong) {
		String regex = null;
		String thongBao = null;
		int maxLength = -1;

		switch (loaiTruong) {
		case "TEN":
			regex = "^\\p{Lu}\\p{L}*(\\s\\p{Lu}\\p{L}*)*$";
			thongBao = "Chỉ chấp nhận chữ cái";
			maxLength = 100;
			break;

		case "SDT":
			regex = "^[0-9]{10}$";
			thongBao = "Số điện thoại phải có đúng 10 chữ số";
			maxLength = 10;
			break;

		case "CMND":
			regex = "^[0-9]{12}$";
			thongBao = "CMND phải có đúng 12 chữ số";
			maxLength = 12;
			break;

		case "EMAIL":
			regex = "^[a-z0-9]+@gmail\\.com$";
			thongBao = "Email không đúng định dạng (vd: example@gmail.com)";
			maxLength = 100;
			break;

		case "DIACHI":
			regex = "^.{5,200}$";
			thongBao = "Địa chỉ phải từ 5-200 ký tự";
			maxLength = 200;
			break;
		}

		if (regex == null)
			return;

		final String finalRegex = regex;
		final String finalThongBao = thongBao;
		final int finalMaxLength = maxLength;

		// KeyListener - Validate realtime khi gõ
		txt.addKeyListener(new java.awt.event.KeyAdapter() {
			@Override
			public void keyReleased(java.awt.event.KeyEvent e) {
				String text = txt.getText();

				// Bỏ qua khi đang xóa hoặc trống
				if (text.isEmpty()) {
					txt.setBorder(BorderFactory.createCompoundBorder(
							BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1), new EmptyBorder(6, 10, 6, 10)));
					txt.setToolTipText(null);
					return;
				}

				// Kiểm tra độ dài
				if (finalMaxLength > 0 && text.length() > finalMaxLength) {
					txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.RED, 2),
							new EmptyBorder(6, 10, 6, 10)));
					txt.setToolTipText(finalThongBao);
					return;
				}

				// Kiểm tra regex
				boolean hopLe = text.matches(finalRegex);

				if (hopLe) {
					txt.setBorder(BorderFactory.createCompoundBorder(
							BorderFactory.createLineBorder(MauGiaoDien.MAU_XANH_LA, 2), new EmptyBorder(6, 10, 6, 10)));
					txt.setToolTipText(null);
				} else {
					txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.RED, 2),
							new EmptyBorder(6, 10, 6, 10)));
					txt.setToolTipText(finalThongBao);
				}
			}
		});

		// FocusListener - Kiểm tra cuối cùng khi mất focus
		txt.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				String text = txt.getText().trim();

				if (!text.isEmpty() && !text.matches(finalRegex)) {
					JOptionPane.showMessageDialog(txt.getParent(), finalThongBao, "Lỗi nhập liệu",
							JOptionPane.WARNING_MESSAGE);
					txt.requestFocus();
				}
			}
		});
	}

	private String layThoiGianHienTai() {
		return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

}