package gui.forms;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.io.Serializable;
import java.sql.Connection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import controller.ThemDonViTinhController;
import db.KetNoiDataBase;

import javax.swing.table.DefaultTableCellRenderer;
import utils.TaiIconSVG;
import utils.MauGiaoDien;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class ThemDonViTinhForm extends JPanel implements Serializable {
	private static final long serialVersionUID = 1L;

	// --- Placeholder tìm kiếm ---
	private static final String PLACEHOLDER_TIM_KIEM = "Tìm kiếm theo mã, tên đơn vị tính";

	// Nút dưới form
	private JButton btnXoa;
	private JButton btnCapNhat;
	private JButton btnLuuVaThemMoi;
	// Đã bỏ: btnLuu, btnThoat
	private JCheckBox chkChonTatCa;
	// Components bảng
	private JTextField txtTimKiem;
	// Đã bỏ: btnNhapTuFile, btnXuatFile;
	private JButton btnTimKiemIcon;

	private DefaultTableModel mauBang;

	private JTable tblDonViTinh;
	private Connection ketNoi;
	private JTextField txtMaDonViTinh;
	private JTextField txtTenDonViTinh;
	private JTextField txtTyLeQuyDoi;
	private JButton btnXoaTrang;
	private ThemDonViTinhController controller;

	public ThemDonViTinhForm() {
		controller = new ThemDonViTinhController(this);
		khoiTaoKetNoi();
		khoiTao();
		controller.taoMaTuDong();
		controller.taiDuLieuLenBang();
		ganSuKien();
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

		// Panel form thêm đơn vị tính
		JPanel pnlForm = taoPanelForm();
		pnlNoiDungChinh.add(pnlForm, BorderLayout.NORTH);

		// Panel bảng thông tin đơn vị tính
		JPanel pnlBang = taoPanelBang();
		pnlNoiDungChinh.add(pnlBang, BorderLayout.CENTER);

		pnlChinh.add(pnlNoiDungChinh, BorderLayout.CENTER);

		add(pnlChinh, BorderLayout.CENTER);
	}

	private void ganSuKien() {
		// Sự kiện nút Lưu & Thêm mới
		btnLuuVaThemMoi.addActionListener(e -> controller.xuLyLuuVaThemMoi());

		// Sự kiện nút Cập nhật
		btnCapNhat.addActionListener(e -> controller.xuLyCapNhat());

		// Sự kiện nút Xóa
		btnXoa.addActionListener(e -> controller.xuLyXoa());

		// Gõ tới đâu lọc tới đó (bỏ qua khi đang là placeholder)
		txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
			private void searchNow() {
				String text = txtTimKiem.getText();
				if (text == null || text.trim().isEmpty() || text.equals(PLACEHOLDER_TIM_KIEM)) {
					controller.timKiem("");
				} else {
					controller.timKiem(text.trim());
				}
			}

			@Override
			public void insertUpdate(DocumentEvent e) {
				searchNow();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				searchNow();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				searchNow();
			}
		});

		// Click icon kính lúp cũng tìm (bỏ qua placeholder)
		btnTimKiemIcon.addActionListener(e -> {
			String text = txtTimKiem.getText();
			if (text == null || text.trim().isEmpty() || text.equals(PLACEHOLDER_TIM_KIEM)) {
				controller.timKiem("");
			} else {
				controller.timKiem(text.trim());
			}
		});

		// Sự kiện nút Xóa trắng
		btnXoaTrang.addActionListener(e -> controller.xoaForm());

		// Sự kiện click vào bảng
		tblDonViTinh.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				controller.xuLyClickBang();
			}
		});

		// Phím tắt F10 cho nút Lưu & Thêm mới
		KeyStroke f10 = KeyStroke.getKeyStroke(KeyEvent.VK_F10, 0);
		btnLuuVaThemMoi.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(f10, "f10Pressed");
		btnLuuVaThemMoi.getActionMap().put("f10Pressed", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				controller.xuLyLuuVaThemMoi();
			}
		});

		// Phím tắt F11 cho nút Cập nhật
		KeyStroke f11 = KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0);
		btnCapNhat.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(f11, "f11Pressed");
		btnCapNhat.getActionMap().put("f11Pressed", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				controller.xuLyCapNhat();
			}
		});

		// Phím tắt Delete cho nút Xóa
		KeyStroke delete = KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0);
		btnXoa.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(delete, "deletePressed");
		btnXoa.getActionMap().put("deletePressed", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				controller.xuLyXoa();
			}
		});

		// Phím tắt Escape cho nút Làm mới
		KeyStroke escape = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
		btnXoaTrang.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(escape, "escapePressed");
		btnXoaTrang.getActionMap().put("escapePressed", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				controller.xoaForm();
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
		gbc.insets = new Insets(0, 0, 15, 15);
		gbc.anchor = GridBagConstraints.WEST;

		// Hàng 1: Mã đơn vị, Tên đơn vị, Tỷ lệ quy đổi
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0;
		pnl.add(taoLabel("Mã đơn vị", 14, false), gbc);

		gbc.gridx = 1;
		gbc.gridy = 0;
		gbc.weightx = 1.0;
		txtMaDonViTinh = taoTextField("", false);
		pnl.add(txtMaDonViTinh, gbc);

		gbc.gridx = 2;
		gbc.gridy = 0;
		gbc.weightx = 0;
		pnl.add(taoLabel("Tên đơn vị *", 14, false), gbc);

		gbc.gridx = 3;
		gbc.gridy = 0;
		gbc.weightx = 1.0;
		txtTenDonViTinh = taoTextField("", true);
		pnl.add(txtTenDonViTinh, gbc);

		gbc.gridx = 4;
		gbc.gridy = 0;
		gbc.weightx = 0;
		pnl.add(taoLabel("Tỷ lệ quy đổi (Viên)", 14, false), gbc);

		gbc.gridx = 5;
		gbc.gridy = 0;
		gbc.weightx = 1.0;
		gbc.insets = new Insets(0, 0, 15, 0);
		txtTyLeQuyDoi = taoTextField("", true);
		pnl.add(txtTyLeQuyDoi, gbc);

		return pnl;
	}

	private JPanel taoPanelCacNut() {
		JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(new EmptyBorder(20, 0, 0, 0));

		btnXoaTrang = taoNutVien("Làm mới (Esc)", MauGiaoDien.MAU_XANH_LAM, "/icons/cap_nhat.svg");
		btnXoa = taoNutVien("Xóa (Del)", MauGiaoDien.MAU_DO, "/icons/xoa.svg");
		btnCapNhat = taoNutVien("Cập nhật (F11)", MauGiaoDien.MAU_XANH_LAM, "/icons/cap_nhat.svg");
		btnLuuVaThemMoi = taoNutMauDay("Lưu & Thêm mới (F10)", MauGiaoDien.MAU_XANH_LA, "/icons/them.svg");

		pnl.add(btnXoaTrang);
		pnl.add(btnXoa);
		pnl.add(btnCapNhat);
		pnl.add(btnLuuVaThemMoi);

		return pnl;
	}

	// ==================== BẢNG ====================

	private JPanel taoPanelBang() {
		JPanel pnl = new JPanel(new BorderLayout(0, 15));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlThanhCongCu = taoPanelThanhCongCu();
		pnl.add(pnlThanhCongCu, BorderLayout.NORTH);

		taoBang();

		// Tạo JScrollPane chứa bảng với thanh cuộn dọc
		JScrollPane scrollPane = new JScrollPane(tblDonViTinh);
		scrollPane.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		scrollPane.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
		scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Tùy chỉnh thanh cuộn
		scrollPane.getVerticalScrollBar().setUnitIncrement(16);
		scrollPane.getVerticalScrollBar().setBackground(MauGiaoDien.MAU_NEN_TRANG);

		pnl.add(scrollPane, BorderLayout.CENTER);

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

		// ---- ĐẶT PLACEHOLDER CHO Ô TÌM KIẾM ----
		datPlaceholderTimKiem();

		txtTimKiem.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				if (txtTimKiem.getText().equals(PLACEHOLDER_TIM_KIEM)) {
					txtTimKiem.setText("");
					txtTimKiem.setForeground(MauGiaoDien.MAU_CHU_CHINH);
				}
			}

			@Override
			public void focusLost(FocusEvent e) {
				if (txtTimKiem.getText().trim().isEmpty()) {
					datPlaceholderTimKiem();
				}
			}
		});

		btnTimKiemIcon = new JButton();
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

		pnl.add(pnlTimKiem, BorderLayout.WEST);

		return pnl;
	}

	// Hàm đặt placeholder + màu xám
	public void datPlaceholderTimKiem() {
		if (txtTimKiem != null) {
			txtTimKiem.setText(PLACEHOLDER_TIM_KIEM);
			txtTimKiem.setForeground(new Color(170, 170, 170));
		}
	}

	private void taoBang() {
		String[] tieuDe = { "", "Mã đơn vị tính", "Tên đơn vị tính", "Tỷ lệ quy đổi" };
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

		tblDonViTinh = new JTable(mauBang);
		tblDonViTinh.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		tblDonViTinh.setRowHeight(40);
		tblDonViTinh.setShowGrid(true);
		tblDonViTinh.setGridColor(MauGiaoDien.MAU_LUOI);
		tblDonViTinh.setSelectionBackground(MauGiaoDien.MAU_CHON);
		tblDonViTinh.setSelectionForeground(Color.BLACK);
		tblDonViTinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		tblDonViTinh.getTableHeader().setReorderingAllowed(false);
		tblDonViTinh.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

		TableColumnModel mauCot = tblDonViTinh.getColumnModel();

		mauCot.getColumn(0).setPreferredWidth(50);
	    mauCot.getColumn(0).setMinWidth(50);
	    mauCot.getColumn(0).setMaxWidth(50);
	    mauCot.getColumn(1).setPreferredWidth(200);
	    mauCot.getColumn(2).setPreferredWidth(300);
	    mauCot.getColumn(3).setPreferredWidth(200);

		// Tạo checkbox "Chọn tất cả" cho header
		chkChonTatCa = new JCheckBox();
		chkChonTatCa.setBackground(MauGiaoDien.MAU_CHINH);
		chkChonTatCa.setHorizontalAlignment(SwingConstants.CENTER);
		chkChonTatCa.setOpaque(false);
		chkChonTatCa.addActionListener(e -> {
			boolean daChon = chkChonTatCa.isSelected();
			for (int i = 0; i < mauBang.getRowCount(); i++) {
				mauBang.setValueAt(daChon, i, 0);
			}
		});

		// Header renderer cho cột checkbox
		mauCot.getColumn(0).setHeaderRenderer((table, value, isSelected, hasFocus, row, column) -> {
			JPanel pnl = new JPanel(new BorderLayout());
			pnl.setBackground(MauGiaoDien.MAU_CHINH);
			pnl.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

			JPanel checkboxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
			checkboxPanel.setBackground(MauGiaoDien.MAU_CHINH);
			checkboxPanel.add(chkChonTatCa);

			pnl.add(checkboxPanel, BorderLayout.WEST);
			return pnl;
		});

		JTableHeader tableHeader = tblDonViTinh.getTableHeader();
		tableHeader.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int columnIndex = tableHeader.columnAtPoint(e.getPoint());
				if (columnIndex == 0) { // Click vào cột checkbox
					Rectangle headerRect = tableHeader.getHeaderRect(0);
					int checkboxX = 15; // padding left
					int checkboxWidth = chkChonTatCa.getPreferredSize().width;

					if (e.getX() >= checkboxX && e.getX() <= checkboxX + checkboxWidth + 20) {
						chkChonTatCa.setSelected(!chkChonTatCa.isSelected());

						boolean daChon = chkChonTatCa.isSelected();
						for (int i = 0; i < mauBang.getRowCount(); i++) {
							mauBang.setValueAt(daChon, i, 0);
						}

						tableHeader.repaint();
					}
				}
			}
		});

		// Header renderer cho các cột còn lại
		for (int i = 1; i < tblDonViTinh.getColumnCount(); i++) {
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

		tblDonViTinh.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
	        private static final long serialVersionUID = 1L;

	        @Override
	        public Component getTableCellRendererComponent(JTable bang, Object gia,
	                                                       boolean chon, boolean coTieuDiem, int hang, int cot) {

	            if (cot == 0) {
	                return super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
	            }

	            Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
	            
	            if (c instanceof JLabel) {
	                JLabel label = (JLabel) c;
	                label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
	                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
	                
	                if (chon) {
	                    label.setBackground(MauGiaoDien.MAU_CHON);
	                    label.setForeground(Color.BLACK);
	                } else {
	                    label.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	                    label.setForeground(bang.getForeground());
	                }
	                
	                String text = gia != null ? gia.toString() : "";
	                label.setText(text);
	                label.setToolTipText(text);
	            }
	            
	            return c;
	        }
	    });

		JTableHeader pheader = tblDonViTinh.getTableHeader();
		pheader.setFont(new Font("Segoe UI", Font.BOLD, 13));
		pheader.setBackground(MauGiaoDien.MAU_CHINH);
		pheader.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		pheader.setPreferredSize(new Dimension(pheader.getPreferredSize().width, 45));
		pheader.setOpaque(true);
	}

	// Getter cho controller

	public JTextField getTxtTimKiem() {
		return txtTimKiem;
	}

	public DefaultTableModel getMauBang() {
		return mauBang;
	}

	public JTextField getTxtMaDonViTinh() {
		return txtMaDonViTinh;
	}

	public JTextField getTxtTenDonViTinh() {
		return txtTenDonViTinh;
	}

	public JTextField getTxtTyLeQuyDoi() {
		return txtTyLeQuyDoi;
	}

	public JTable getTblDonViTinh() {
		return tblDonViTinh;
	}

	public JCheckBox getChkChonTatCa() {
		return chkChonTatCa;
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

	private JButton taoNutVien(String vanBan, Color mauVien, String duongDanIcon) {
		JButton btn = new JButton(vanBan);
		btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
		btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btn.setForeground(mauVien);
		btn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(mauVien, 1),
				new EmptyBorder(6, 15, 6, 15)));
		btn.setPreferredSize(new Dimension(170, 35));
		btn.setMinimumSize(new Dimension(170, 35));
		btn.setMaximumSize(new Dimension(170, 35));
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
		btn.setPreferredSize(new Dimension(210, 35));
		btn.setMinimumSize(new Dimension(210, 35));
		btn.setMaximumSize(new Dimension(210, 35));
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
}