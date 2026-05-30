package gui.forms;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import controller.ThemNhaSanXuatController;
import dao.NhaSanXuatDAO;
import db.KetNoiDataBase;

import javax.swing.table.DefaultTableCellRenderer;
import utils.TaiIconSVG;
import utils.MauGiaoDien;

public class ThemNhaSanXuatForm extends JPanel {
	private static final long serialVersionUID = 1L;

	// Khai báo các biến
	private JTextField txtMaNhaSanXuat, txtTenNhaSanXuat, txtDiaChi, txtSoDienThoai;

	private JButton btnXoa;
	private JButton btnLuu;

	// Components bảng
	private JTextField txtTimKiem;
	private JButton btnNhapTuFile;
	private JButton btnXuatFile;
	private JButton btnXoaTrang;
	private JTable tblNhaSanXuat;
	private DefaultTableModel mauBang;
	private JTextField txtQuocGia;
	private String maNhaSanXuatDangChon;

	private Connection ketNoi;
	private ThemNhaSanXuatController controller;

	private JButton btnXemLuoi;
	private JCheckBox chkChonTatCa;
	private boolean dangHienThiDanhSachAn = false;
	private JButton btnKhoiPhuc;

	private JButton btnThemMoi;

	private JButton btnXemDanhSachAn;

	private boolean dangXemDanhSachAn;

	private static NhaSanXuatDAO nhaSanXuatDAO = new NhaSanXuatDAO();

	public ThemNhaSanXuatForm() throws SQLException {
		controller = new ThemNhaSanXuatController(this);

		khoiTaoKetNoi();

		khoiTao();

		ganSuKien();
		controller.taoMaNhaSanXuatTuDong();
		controller.taiDuLieuLenBang();
//        xuatBaoCaoTrungLap();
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

		// Panel form thêm nhà sản xuất
		JPanel pnlForm = taoPanelForm();
		pnlNoiDungChinh.add(pnlForm, BorderLayout.NORTH);

		// Panel bảng thông tin nhà sản xuất
		JPanel pnlBang = taoPanelBang();
		pnlNoiDungChinh.add(pnlBang, BorderLayout.CENTER);

		pnlChinh.add(pnlNoiDungChinh, BorderLayout.CENTER);

		add(pnlChinh, BorderLayout.CENTER);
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

	private void ganSuKien() {
		// ===== NÚT LƯU - CHỈ DÙNG CHO CẬP NHẬT =====
		btnLuu.addActionListener(e -> {
			try {
				controller.xuLyCapNhat();
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
		});

		// ===== NÚT THÊM MỚI - CHỈ DÙNG CHO THÊM MỚI =====
		btnThemMoi.addActionListener(e -> {
			try {
				controller.xuLyLuuVaThemMoi();
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
		});

		// ===== NÚT KHÔI PHỤC - Disabled mặc định =====
		btnKhoiPhuc.setEnabled(false);
		capNhatTrangThaiNut(btnKhoiPhuc, false);
		btnKhoiPhuc.addActionListener(e -> controller.xuLyKhoiPhuc());

		// ===== CÁC NÚT KHÁC =====
		btnXoa.addActionListener(e -> {
			try {
				controller.xuLyXoa();
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
		});

		btnXoaTrang.addActionListener(e -> controller.xoaForm());
		btnNhapTuFile.addActionListener(e -> controller.nhapExcelNhaSanXuat());
		btnXuatFile.addActionListener(e -> controller.xuatExcelTuBang());

		// ===== XÓA DÒNG BỊ TRÙNG - CHỈ GIỮ LẠI MỘT SỰ KIỆN =====
		btnXemDanhSachAn.addActionListener(e -> xuLyChuyenDoiDanhSach());

		// ===== TÌM KIẾM REAL-TIME =====
		txtTimKiem.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
		    public void insertUpdate(javax.swing.event.DocumentEvent e) { timKiemRealTime(); }
		    public void removeUpdate(javax.swing.event.DocumentEvent e) { timKiemRealTime(); }
		    public void changedUpdate(javax.swing.event.DocumentEvent e) { timKiemRealTime(); }
		    
		    private void timKiemRealTime() {
		        String keyword = txtTimKiem.getText();
		        
		        if (keyword.equals("Tìm kiếm theo mã, tên, SĐT, quốc gia, địa chỉ...")) {
		            // Nếu là placeholder, tải lại danh sách đầy đủ
		            try {
		                if (dangXemDanhSachAn) {
		                    controller.hienThiDanhSachNhaSanXuatDaXoa();
		                } else {
		                    controller.taiDuLieuLenBang();
		                }
		            } catch (SQLException ex) {
		                ex.printStackTrace();
		            }
		        } else {
		            // Nếu không phải placeholder, thực hiện tìm kiếm
		            controller.timKiem(keyword);
		        }
		    }
		});

		// ===== SỰ KIỆN CLICK BẢNG - CHỈ XỬ LÝ HIỂN THỊ THÔNG TIN =====
		tblNhaSanXuat.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				int hang = tblNhaSanXuat.getSelectedRow();
				if (hang >= 0) {
					try {
						controller.xuLyClickBang();
					} catch (SQLException e1) {
						e1.printStackTrace();
					}
				}
			}
		});

		tblNhaSanXuat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tblNhaSanXuat.setRowSelectionAllowed(true);
		tblNhaSanXuat.setColumnSelectionAllowed(false);

		// ===== SỰ KIỆN CHECKBOX HEADER =====
		JTableHeader header = tblNhaSanXuat.getTableHeader();
		header.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int col = tblNhaSanXuat.columnAtPoint(e.getPoint());
				if (col == 0) {
					boolean hienTai = chkChonTatCa.isSelected();
					boolean moi = !hienTai;
					chkChonTatCa.setSelected(moi);

					for (int i = 0; i < mauBang.getRowCount(); i++) {
						mauBang.setValueAt(moi, i, 0);
					}
					header.repaint();
				}
			}
		});

		// Đồng bộ trạng thái checkbox header khi thay đổi checkbox dòng
		mauBang.addTableModelListener(new javax.swing.event.TableModelListener() {
			@Override
			public void tableChanged(javax.swing.event.TableModelEvent e) {
				if (e.getColumn() == 0 || e.getColumn() == javax.swing.event.TableModelEvent.ALL_COLUMNS) {
					int rowCount = mauBang.getRowCount();
					if (rowCount == 0) {
						chkChonTatCa.setSelected(false);
						header.repaint();
						return;
					}

					boolean tatCaDaChon = true;
					for (int i = 0; i < rowCount; i++) {
						Object val = mauBang.getValueAt(i, 0);
						boolean checked = (val instanceof Boolean) ? (Boolean) val : false;
						if (!checked) {
							tatCaDaChon = false;
							break;
						}
					}

					chkChonTatCa.setSelected(tatCaDaChon);
					header.repaint();
				}
			}
		});

		// Thiết lập phím tắt
		thietLapPhimTat();
	}

	private void thietLapPhimTat() {
		InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
		ActionMap actionMap = getActionMap();

		// F5 - Làm mới
		inputMap.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F5, 0), "lamMoi");
		actionMap.put("lamMoi", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(java.awt.event.ActionEvent e) {
				if (btnXoaTrang.isEnabled()) {
					btnXoaTrang.doClick();
				}
			}
		});

		// F7 - Cập nhật (btnLuu)
		inputMap.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F7, 0), "capNhat");
		actionMap.put("capNhat", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(java.awt.event.ActionEvent e) {
				if (btnLuu.isEnabled()) {
					btnLuu.doClick();
				}
			}
		});

		// Delete - Xóa
		inputMap.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_DELETE, 0), "xoa");
		actionMap.put("xoa", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(java.awt.event.ActionEvent e) {
				if (btnXoa.isEnabled()) {
					btnXoa.doClick();
				}
			}
		});

		// Ctrl+N - Thêm mới
		inputMap.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_N, java.awt.event.InputEvent.CTRL_DOWN_MASK),
				"themMoi");
		actionMap.put("themMoi", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(java.awt.event.ActionEvent e) {
				if (btnThemMoi.isEnabled()) {
					btnThemMoi.doClick();
				}
			}
		});

		// Ctrl+F - Focus vào ô tìm kiếm
		inputMap.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F, java.awt.event.InputEvent.CTRL_DOWN_MASK),
				"timKiem");
		actionMap.put("timKiem", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(java.awt.event.ActionEvent e) {
				txtTimKiem.requestFocus();
				txtTimKiem.selectAll();
			}
		});

		// Ctrl+I - Nhập từ file
		inputMap.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_I, java.awt.event.InputEvent.CTRL_DOWN_MASK),
				"nhapFile");
		actionMap.put("nhapFile", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(java.awt.event.ActionEvent e) {
				if (btnNhapTuFile.isEnabled()) {
					btnNhapTuFile.doClick();
				}
			}
		});

		// Ctrl+E - Xuất file
		inputMap.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_E, java.awt.event.InputEvent.CTRL_DOWN_MASK),
				"xuatFile");
		actionMap.put("xuatFile", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(java.awt.event.ActionEvent e) {
				if (btnXuatFile.isEnabled()) {
					btnXuatFile.doClick();
				}
			}
		});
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
		gbc.insets = new Insets(0, 0, 15, 10);
		gbc.anchor = GridBagConstraints.WEST;

		// Hàng 1: Mã nhà sản xuất và Tên nhà sản xuất
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0;
		pnl.add(taoLabel("Mã nhà sản xuất", 14, false), gbc);

		gbc.gridx = 1;
		gbc.gridy = 0;
		gbc.weightx = 0.5;
		txtMaNhaSanXuat = taoTextField(taoMaNhaSanXuatTuDong(), false);
		pnl.add(txtMaNhaSanXuat, gbc);

		gbc.gridx = 2;
		gbc.gridy = 0;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 40, 15, 10);
		pnl.add(taoLabel("Tên nhà sản xuất *", 14, true), gbc);

		gbc.gridx = 3;
		gbc.gridy = 0;
		gbc.weightx = 0.5;
		gbc.insets = new Insets(0, 0, 15, 0);
		txtTenNhaSanXuat = taoTextField("", true);
		pnl.add(txtTenNhaSanXuat, gbc);

		// Hàng 2: Số điện thoại và Email
		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 0, 15, 10);
		pnl.add(taoLabel("Số điện thoại *", 14, true), gbc);

		gbc.gridx = 1;
		gbc.gridy = 1;
		gbc.weightx = 0.5;
		txtSoDienThoai = taoTextField("", true);
		pnl.add(txtSoDienThoai, gbc);

		gbc.gridx = 2;
		gbc.gridy = 1;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 40, 15, 10);
		pnl.add(taoLabel("Địa chỉ", 14, true), gbc);

		gbc.gridx = 3;
		gbc.gridy = 1;
		gbc.weightx = 0.5;
		gbc.insets = new Insets(0, 0, 15, 0);
		txtDiaChi = taoTextField("", true);
		pnl.add(txtDiaChi, gbc);

		// Hàng 3: Quốc gia và Trạng thái
		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 0, 15, 10);
		pnl.add(taoLabel("Quốc gia *", 14, true), gbc);

		gbc.gridx = 1;
		gbc.gridy = 2;
		gbc.weightx = 0.5;
		gbc.insets = new Insets(0, 0, 15, 10);
//    cboQuocGia = taoComboBox();
//    pnl.add(cboQuocGia, gbc);
		txtQuocGia = taoTextField("", true);
		pnl.add(txtQuocGia, gbc);

		return pnl;
	}

	private JPanel taoPanelCacNut() {
		JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(new EmptyBorder(20, 0, 0, 0));

		btnXoaTrang = taoNutVien("Làm mới (F5)", MauGiaoDien.MAU_XANH_LAM, "/icons/cap_nhat.svg");
		btnXoa = taoNutVien("Xóa (Del)", MauGiaoDien.MAU_DO, "/icons/xoa.svg");
		btnThemMoi = taoNutMauDay("Thêm mới (Ctrl+N)", MauGiaoDien.MAU_XANH_LA, "/icons/them.svg");
		btnLuu = taoNutMauDay("Lưu (F9)", MauGiaoDien.MAU_CHINH, "/icons/cap_nhat.svg");
		btnKhoiPhuc = taoNutVien("Khôi phục", MauGiaoDien.MAU_CHINH, "/icons/khoi_phuc.svg");

		// Disable nút khôi phục mặc định
		btnKhoiPhuc.setEnabled(false);
		capNhatTrangThaiNut(btnKhoiPhuc, false);

		pnl.add(btnXoaTrang);
		pnl.add(btnXoa);
		pnl.add(btnThemMoi);
		pnl.add(btnLuu);
		pnl.add(btnKhoiPhuc);

		return pnl;
	}

	public void capNhatTrangThaiNut(JButton btn, boolean enabled) {
		if (enabled) {
			// Khôi phục màu gốc
			if (btn == btnKhoiPhuc) {
				btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
				btn.setForeground(MauGiaoDien.MAU_CHINH);
				btn.setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createLineBorder(MauGiaoDien.MAU_CHINH, 1), new EmptyBorder(6, 15, 6, 15)));
				ImageIcon icon = TaiIconSVG.taiIconSVG("/icons/khoi_phuc.svg", 16, 16, MauGiaoDien.MAU_CHINH);
				if (icon != null)
					btn.setIcon(icon);

			} else if (btn == btnXoa) {
				btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
				btn.setForeground(MauGiaoDien.MAU_DO);
				btn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_DO, 1),
						new EmptyBorder(6, 15, 6, 15)));
				ImageIcon icon = TaiIconSVG.taiIconSVG("/icons/xoa.svg", 16, 16, MauGiaoDien.MAU_DO);
				if (icon != null)
					btn.setIcon(icon);

			} else if (btn == btnXoaTrang) {
				btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
				btn.setForeground(MauGiaoDien.MAU_XANH_LAM);
				btn.setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createLineBorder(MauGiaoDien.MAU_XANH_LAM, 1), new EmptyBorder(6, 15, 6, 15)));
				ImageIcon icon = TaiIconSVG.taiIconSVG("/icons/cap_nhat.svg", 16, 16, MauGiaoDien.MAU_XANH_LAM);
				if (icon != null)
					btn.setIcon(icon);

			} else if (btn == btnLuu) {
				btn.setBackground(MauGiaoDien.MAU_CHINH);
				btn.setForeground(MauGiaoDien.MAU_NEN_TRANG);
				btn.setBorder(new EmptyBorder(6, 15, 6, 15));
				ImageIcon icon = TaiIconSVG.taiIconSVG("/icons/cap_nhat.svg", 16, 16, MauGiaoDien.MAU_NEN_TRANG);
				if (icon != null)
					btn.setIcon(icon);

			} else if (btn == btnThemMoi) {
				btn.setBackground(MauGiaoDien.MAU_XANH_LA);
				btn.setForeground(MauGiaoDien.MAU_NEN_TRANG);
				btn.setBorder(new EmptyBorder(6, 15, 6, 15));
				ImageIcon icon = TaiIconSVG.taiIconSVG("/icons/them.svg", 16, 16, MauGiaoDien.MAU_NEN_TRANG);
				if (icon != null)
					btn.setIcon(icon);
			}

		} else {
			// Trạng thái disabled
			btn.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
			btn.setForeground(MauGiaoDien.MAU_CHU_DISABLED);

			if (btn == btnLuu || btn == btnThemMoi) {
				btn.setBorder(new EmptyBorder(6, 15, 6, 15));
			} else {
				btn.setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_DISABLED, 1),
						new EmptyBorder(6, 15, 6, 15)));
			}

			// Cập nhật icon với màu disabled
			String iconPath = null;
			if (btn == btnKhoiPhuc)
				iconPath = "/icons/khoi_phuc.svg";
			else if (btn == btnXoa)
				iconPath = "/icons/xoa.svg";
			else if (btn == btnXoaTrang)
				iconPath = "/icons/cap_nhat.svg";
			else if (btn == btnLuu)
				iconPath = "/icons/cap_nhat.svg";
			else if (btn == btnThemMoi)
				iconPath = "/icons/them.svg";

			if (iconPath != null) {
				ImageIcon icon = TaiIconSVG.taiIconSVG(iconPath, 16, 16, MauGiaoDien.MAU_CHU_DISABLED);
				if (icon != null)
					btn.setIcon(icon);
			}
		}
	}
	// ==================== BẢNG ====================

	private JPanel taoPanelBang() {
		JPanel pnl = new JPanel(new BorderLayout(0, 15));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlThanhCongCu = taoPanelThanhCongCu();
		pnl.add(pnlThanhCongCu, BorderLayout.NORTH);

		taoBang();
		JScrollPane scrTable = new JScrollPane(tblNhaSanXuat);
		scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
		scrTable.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Bật scroll ngang
		scrTable.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		scrTable.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

		pnl.add(scrTable, BorderLayout.CENTER);

		// BỎ phần pnlPhanTrang

		return pnl;
	}

	private JPanel taoPanelThanhCongCu() {
		JPanel pnl = new JPanel(new BorderLayout());
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Panel tìm kiếm bên trái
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
		txtTimKiem.setText("Tìm kiếm theo mã, tên, SĐT, quốc gia, địa chỉ...");
		txtTimKiem.setForeground(new Color(150, 150, 150));

		txtTimKiem.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (txtTimKiem.getText().equals("Tìm kiếm theo mã, tên, SĐT, quốc gia, địa chỉ...")) {
					txtTimKiem.setText("");
					txtTimKiem.setForeground(MauGiaoDien.MAU_CHU_CHINH);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				if (txtTimKiem.getText().isEmpty()) {
					txtTimKiem.setText("Tìm kiếm theo mã, tên, SĐT, quốc gia, địa chỉ...");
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
		btnTimKiemIcon.setOpaque(false);
		btnTimKiemIcon.setContentAreaFilled(false);
		btnTimKiemIcon.setBorderPainted(false);

		pnlTimKiemWrapper.add(txtTimKiem, BorderLayout.CENTER);
		pnlTimKiemWrapper.add(btnTimKiemIcon, BorderLayout.EAST);
		pnlTimKiem.add(pnlTimKiemWrapper);

		// Panel các nút bên phải
		JPanel pnlCacNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		pnlCacNut.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		btnNhapTuFile = taoNutThanhCongCu("Nhập từ file (Ctrl+I)", "/icons/nhap_file.svg");
		btnXuatFile = taoNutThanhCongCu("Xuất file (Ctrl+E)", "/icons/xuat_file.svg");
		btnXemDanhSachAn = taoNutThanhCongCu("Danh sách ẩn", "/icons/an.svg");

		pnlCacNut.add(btnNhapTuFile);
		pnlCacNut.add(btnXuatFile);
		pnlCacNut.add(btnXemDanhSachAn);

		pnl.add(pnlTimKiem, BorderLayout.WEST);
		pnl.add(pnlCacNut, BorderLayout.EAST);

		return pnl;
	}

	private void taoBang() {
		String[] tieuDe = { "", "Mã nhà sản xuất", "Tên nhà sản xuất", "Số điện thoại", "Quốc gia", "Địa chỉ" };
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

		tblNhaSanXuat = new JTable(mauBang);
		tblNhaSanXuat.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		tblNhaSanXuat.setRowHeight(55);
		tblNhaSanXuat.setShowGrid(true);
		tblNhaSanXuat.setGridColor(MauGiaoDien.MAU_LUOI);
		tblNhaSanXuat.setSelectionBackground(MauGiaoDien.MAU_CHON);
		tblNhaSanXuat.setSelectionForeground(Color.BLACK);
		tblNhaSanXuat.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		tblNhaSanXuat.getTableHeader().setReorderingAllowed(false);
		tblNhaSanXuat.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

		TableColumnModel mauCot = tblNhaSanXuat.getColumnModel();

		int[] doRongCot = { 50, 120, 250, 150, 150, 400 };
	    TableColumnModel colModel = tblNhaSanXuat.getColumnModel();
	    for (int i = 0; i < doRongCot.length; i++) {
	        TableColumn col = colModel.getColumn(i);
	        col.setPreferredWidth(doRongCot[i]);
	        if (i == 0) {
	            col.setMaxWidth(50); // Chỉ cố định cột checkbox
	        }
	    }

		// Header renderer
		for (int i = 0; i < tblNhaSanXuat.getColumnCount(); i++) {
			if (i == 0) {
				// Cột checkbox - thêm checkbox vào header
				mauCot.getColumn(i).setHeaderRenderer(new javax.swing.table.TableCellRenderer() {
					private JCheckBox checkbox = createHeaderCheckbox();

					@Override
					public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
							boolean hasFocus, int row, int column) {
						return checkbox;
					}

					private JCheckBox createHeaderCheckbox() {
						JCheckBox chk = new JCheckBox();
						chk.setBackground(MauGiaoDien.MAU_CHINH);
						chk.setHorizontalAlignment(SwingConstants.CENTER);
						chk.setBorderPainted(false);
						chk.setFocusPainted(false);

						chk.addItemListener(e -> {
							boolean selected = chk.isSelected();
							for (int i = 0; i < mauBang.getRowCount(); i++) {
								mauBang.setValueAt(selected, i, 0);
							}
						});

						chkChonTatCa = chk;
						return chk;
					}
				});
			} else {
				mauCot.getColumn(i).setHeaderRenderer(new DefaultTableCellRenderer() {
					private static final long serialVersionUID = 1L;

					@Override
					public Component getTableCellRendererComponent(JTable bang, Object gia, boolean chon,
							boolean coTieuDiem, int hang, int cot) {
						Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
						c.setBackground(MauGiaoDien.MAU_CHINH);
						c.setForeground(MauGiaoDien.MAU_NEN_TRANG);
						c.setFont(new Font("Segoe UI", Font.BOLD, 13));
						((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
						((JLabel) c).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
						return c;
					}
				});
			}
		}

		tblNhaSanXuat.setDefaultRenderer(Object.class, new KhoRenderBang());

		// Thêm listener để bắt sự kiện click vào header checkbox
		tblNhaSanXuat.getTableHeader().addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int col = tblNhaSanXuat.columnAtPoint(e.getPoint());
				if (col == 0) {
					if (chkChonTatCa != null) {
						chkChonTatCa.doClick();
						tblNhaSanXuat.getTableHeader().repaint();
					}
				}
			}
		});

		// Thêm listener để cập nhật trạng thái checkbox "Chọn tất cả" khi dữ liệu thay
		// đổi
		mauBang.addTableModelListener(e -> {
			SwingUtilities.invokeLater(() -> capNhatTrangThaiCheckboxChonTatCa());
		});
	}

	private void capNhatTrangThaiCheckboxChonTatCa() {
		if (chkChonTatCa == null)
			return;

		int rowCount = mauBang.getRowCount();
		if (rowCount == 0) {
			chkChonTatCa.setSelected(false);
			tblNhaSanXuat.getTableHeader().repaint();
			return;
		}

		boolean tatCaDaChon = true;
		for (int i = 0; i < rowCount; i++) {
			Object val = mauBang.getValueAt(i, 0);
			boolean checked = (val instanceof Boolean) ? (Boolean) val : false;
			if (!checked) {
				tatCaDaChon = false;
				break;
			}
		}

		chkChonTatCa.setSelected(tatCaDaChon);
		tblNhaSanXuat.getTableHeader().repaint();
	}

	// tạo mã đơn vị tự động
	private String taoMaNhaSanXuatTuDong() {
		try {
			return nhaSanXuatDAO.taoMaNhaSanXuatTuDong();
		} catch (Exception e) {
			e.printStackTrace();
			return "NSX0000001";
		}
	}

	// =============================
	// Getter methods
	public JTextField getTxtMaNhaSanXuat() {
		return txtMaNhaSanXuat;
	}

	public JTextField getTxtTenNhaSanXuat() {
		return txtTenNhaSanXuat;
	}

	public JTextField getTxtSoDienThoai() {
		return txtSoDienThoai;
	}

	public JTextField getTxtQuocGia() {
		return txtQuocGia;
	}

	public JTextField getTxtDiaChi() {
		return txtDiaChi;
	}

	public JTextField getTxtTimKiem() {
		return txtTimKiem;
	}

	public JTable getTblNhaSanXuat() {
		return tblNhaSanXuat;
	}

	public DefaultTableModel getMauBang() {
		return mauBang;
	}

	public JButton getBtnLuu() {
		return btnLuu;
	}

	public JButton getBtnThemMoi() {
		return btnThemMoi;
	}

	public JButton getBtnCapNhat() {
		return btnLuu;
	}

	public JButton getBtnXoa() {
		return btnXoa;
	}

	public JButton getBtnXoaTrang() {
		return btnXoaTrang;
	}

	public JButton getBtnNhapTuFile() {
		return btnNhapTuFile;
	}

	public JButton getBtnXuatFile() {
		return btnXuatFile;
	}

	public String getMaNhaSanXuatDangChon() {
		return maNhaSanXuatDangChon;
	}

	// Setter methods
	public void setMaNhaSanXuatDangChon(String ma) {
		this.maNhaSanXuatDangChon = ma;
	}

	public void setCheckboxValue(int dong, boolean giaTri) {
		mauBang.setValueAt(giaTri, dong, 0);
	}

	public void xoaForm() {
		txtMaNhaSanXuat.setText("");
		txtTenNhaSanXuat.setText("");
		txtSoDienThoai.setText("");
		txtQuocGia.setText("");
		txtDiaChi.setText("");

		controller.taoMaNhaSanXuatTuDong();
		txtMaNhaSanXuat.setEditable(false);

		// Bỏ chọn tất cả checkbox
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			mauBang.setValueAt(false, i, 0);
		}

		// Reset checkbox chọn tất cả
		if (chkChonTatCa != null) {
			chkChonTatCa.setSelected(false);
			tblNhaSanXuat.getTableHeader().repaint();
		}

		maNhaSanXuatDangChon = null;
		txtTenNhaSanXuat.requestFocus();
	}

	public void resetTimKiem() {
		txtTimKiem.setText("Tìm kiếm theo mã, tên, SĐT...");
		txtTimKiem.setForeground(new Color(150, 150, 150));
	}

	public void xoaFormKhongXoaCheckbox() {
		txtMaNhaSanXuat.setEditable(false);
		txtMaNhaSanXuat.setText("");
		txtTenNhaSanXuat.setText("");
		txtSoDienThoai.setText("");
		txtQuocGia.setText("");
		txtDiaChi.setText("");
		controller.taoMaNhaSanXuatTuDong();
		maNhaSanXuatDangChon = null;
		txtTenNhaSanXuat.requestFocus();
	}

	public int timDongDuocChonGanNhat() {
		for (int i = mauBang.getRowCount() - 1; i >= 0; i--) {
			Boolean daChon = (Boolean) mauBang.getValueAt(i, 0);
			if (daChon != null && daChon) {
				return i;
			}
		}
		return -1;
	}

	public List<String> layDanhSachMaDaChon() {
		List<String> danhSach = new ArrayList<>();
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			if ((Boolean) mauBang.getValueAt(i, 0)) {
				danhSach.add((String) mauBang.getValueAt(i, 1));
			}
		}
		return danhSach;
	}

	public void focusTruongLoi(String truongLoi) {
		switch (truongLoi) {
		case "tenNhaSX":
			txtTenNhaSanXuat.requestFocus();
			break;
		case "sdt":
			txtSoDienThoai.requestFocus();
			break;
		case "quocGia":
			txtQuocGia.requestFocus();
			break;
		case "diaChi":
			txtDiaChi.requestFocus();
			break;
		}
	}

	public void setCheckboxValueTheoMa(String maNSX, boolean giaTri) {
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			if (maNSX.equals((String) mauBang.getValueAt(i, 1))) {
				mauBang.setValueAt(giaTri, i, 0);
				return;
			}
		}
	}

	// ==================== CÁC PHƯƠNG THỨC HỖ TRỢ ====================

	private JLabel taoLabel(String text, int coChu, boolean dac) {
		JLabel lbl = new JLabel(text);
		lbl.setFont(new Font("Segoe UI", dac ? Font.BOLD : Font.PLAIN, coChu));
		lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		lbl.setPreferredSize(new Dimension(196, 35));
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

	private JComboBox<String> taoComboBox() {
		JComboBox<String> cbo = new JComboBox<>();
		cbo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cbo.setPreferredSize(new Dimension(0, 35));
		cbo.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		cbo.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
		return cbo;
	}

	private JButton taoNutVien(String vanBan, Color mauVien, String duongDanIcon) {
		JButton btn = new JButton(vanBan);
		btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
		btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btn.setForeground(mauVien);
		btn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(mauVien, 1),
				new EmptyBorder(6, 15, 6, 15)));
		btn.setPreferredSize(new Dimension(155, 35));
		btn.setMinimumSize(new Dimension(155, 35));
		btn.setMaximumSize(new Dimension(155, 35));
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
		btn.setPreferredSize(new Dimension(190, 35));
		btn.setMinimumSize(new Dimension(190, 35));
		btn.setMaximumSize(new Dimension(190, 35));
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
		btn.setPreferredSize(new Dimension(170, 35));
		btn.setMinimumSize(new Dimension(170, 35));
		btn.setMaximumSize(new Dimension(170, 35));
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

	private void xuLyChuyenDoiDanhSach() {
	    if (!dangXemDanhSachAn) {
	        // ========== CHUYỂN SANG DANH SÁCH ẨN ==========
	        controller.hienThiDanhSachNhaSanXuatDaXoa();
	        
	        // ✅ Kiểm tra xem có chuyển thành công không
	        // Nếu controller vẫn giữ dangHienThiNhaSanXuatDaXoa = true 
	        // thì mới cập nhật giao diện
	        
	        btnXemDanhSachAn.setText("Danh sách hoạt động");
	        ImageIcon iconHienThi = TaiIconSVG.taiIconSVG("/icons/hien_thi.svg", 16, 16, MauGiaoDien.MAU_CHU_CHINH);
	        if (iconHienThi != null) {
	            btnXemDanhSachAn.setIcon(iconHienThi);
	        }
	        
	        // Enable nút khôi phục
	        btnKhoiPhuc.setEnabled(true);
	        capNhatTrangThaiNut(btnKhoiPhuc, true);
	        
	        btnLuu.setEnabled(false);
	        capNhatTrangThaiNut(btnLuu, false);
	        
	        btnThemMoi.setEnabled(false);
	        capNhatTrangThaiNut(btnThemMoi, false);
	        
	        btnXoa.setEnabled(false);
	        capNhatTrangThaiNut(btnXoa, false);
	        
	        dangXemDanhSachAn = true;
	        
	    } else {
	        // ========== CHUYỂN VỀ DANH SÁCH HOẠT ĐỘNG ==========
	        try {
	            controller.taiDuLieuLenBang();
	        } catch (SQLException ex) {
	            ex.printStackTrace();
	        }
	        
	        btnXemDanhSachAn.setText("Danh sách ẩn");
	        ImageIcon iconAn = TaiIconSVG.taiIconSVG("/icons/an.svg", 16, 16, MauGiaoDien.MAU_CHU_CHINH);
	        if (iconAn != null) {
	            btnXemDanhSachAn.setIcon(iconAn);
	        }
	        
	        // Disable nút khôi phục
	        btnKhoiPhuc.setEnabled(false);
	        capNhatTrangThaiNut(btnKhoiPhuc, false);
	        
	        controller.xoaForm();
	        
	        // Enable lại các nút chính
	        btnThemMoi.setEnabled(true);
	        capNhatTrangThaiNut(btnThemMoi, true);
	        
	        btnXoa.setEnabled(true);
	        capNhatTrangThaiNut(btnXoa, true);
	        
	        btnLuu.setEnabled(true);
	        capNhatTrangThaiNut(btnLuu, true);
	        
	        dangXemDanhSachAn = false;
	    }
	    
	    // Reset ô tìm kiếm khi chuyển danh sách
	    txtTimKiem.setText("Tìm kiếm theo mã, tên, SĐT, quốc gia, địa chỉ...");
	    txtTimKiem.setForeground(new Color(150, 150, 150));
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
	
	public boolean isDangXemDanhSachAn() {
	    return dangXemDanhSachAn;
	}

	public void setDangXemDanhSachAn(boolean dangXem) {
	    this.dangXemDanhSachAn = dangXem;
	}
}