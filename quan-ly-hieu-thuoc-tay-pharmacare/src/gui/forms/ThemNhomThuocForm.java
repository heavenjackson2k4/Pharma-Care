package gui.forms;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.Connection;
import java.sql.SQLException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.DefaultTableCellRenderer;

import controller.ThemNhomThuocController;
import db.KetNoiDataBase;

import utils.MauGiaoDien;
import utils.TaiIconSVG;

public class ThemNhomThuocForm extends JPanel {
	private static final long serialVersionUID = 1L;

	// ========= PLACEHOLDER TÌM KIẾM =========
	private static final String SEARCH_PLACEHOLDER = "Tìm theo mã, tên nhóm thuốc";
	private static final Color MAU_PLACEHOLDER = new Color(150, 150, 150);
	private static final Color MAU_CHU_SEARCH = MauGiaoDien.MAU_CHU_CHINH;

	// Field nhập
	private JTextField txtMaNhom;
	private JTextField txtTenNhom;

	// Thanh công cụ
	private JTextField txtTimKiem;
	private JButton btnTimKiemIcon; // nút icon kính lúp

	// Nút dưới form
	private JButton btnXoa, btnCapNhat, btnLuuVaThemMoi;
	// Đã bỏ: btnLuu

	// Bảng
	private JTable tblNhomThuoc;
	private ThemNhomThuocController controller;
	private Connection ketNoi;
	private JButton btnXoaTrang;
	private DefaultTableModel mauBang;

	// Checkbox header "chọn tất cả"
	private JCheckBox chkHeaderAll;

	public ThemNhomThuocForm() {
		khoiTaoKetNoi();
		khoiTao();
		controller = new ThemNhomThuocController(this);
		ganSuKien();
	}

	private void khoiTao() {
		setLayout(new BorderLayout());
		setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlChinh = new JPanel(new BorderLayout());
		pnlChinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlChinh.setBorder(new EmptyBorder(5, 5, 5, 5));

		// Nội dung
		JPanel pnlNoiDung = new JPanel(new BorderLayout(0, 20));
		pnlNoiDung.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Form rút gọn (một hàng input + một hàng nút)
		pnlNoiDung.add(taoPanelForm(), BorderLayout.NORTH);

		// Khu vực bảng, thanh công cụ
		pnlNoiDung.add(taoPanelBang(), BorderLayout.CENTER);

		pnlChinh.add(pnlNoiDung, BorderLayout.CENTER);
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

	private JPanel taoPanelForm() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
				new EmptyBorder(20, 25, 20, 25)));

		// Hàng input: Mã nhóm | Tên nhóm (trên 1 hàng ngang)
		JPanel pnlFields = new JPanel(new GridBagLayout());
		pnlFields.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(0, 0, 15, 10);
		gbc.anchor = GridBagConstraints.WEST;

		// Mã nhóm
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0;
		pnlFields.add(taoLabel("Mã nhóm"), gbc);
		gbc.gridx = 1;
		gbc.gridy = 0;
		gbc.weightx = 0.33;
		txtMaNhom = taoTextField("", false);
		pnlFields.add(txtMaNhom, gbc);

		// Tên nhóm
		gbc.gridx = 2;
		gbc.gridy = 0;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 20, 15, 10);
		pnlFields.add(taoLabel("Tên nhóm *"), gbc);
		gbc.gridx = 3;
		gbc.gridy = 0;
		gbc.weightx = 0.33;
		gbc.insets = new Insets(0, 0, 15, 10);
		txtTenNhom = taoTextField("", true);
		pnlFields.add(txtTenNhom, gbc);

		panel.add(pnlFields, BorderLayout.CENTER);

		// Hàng nút
		panel.add(taoPanelCacNut(), BorderLayout.SOUTH);
		return panel;
	}

	private JLabel taoLabel(String text) {
		JLabel label = new JLabel(text);
		label.setFont(new Font("Segoe UI", Font.BOLD, 14));
		label.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		label.setPreferredSize(new Dimension(120, 40));
		return label;
	}

	private JTextField taoTextField(String text, boolean editable) {
		JTextField tf = new JTextField(text);
		tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		tf.setPreferredSize(new Dimension(240, 40));
		tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
				new EmptyBorder(9, 10, 9, 10)));
		tf.setEditable(editable);
		if (!editable)
			tf.setBackground(new Color(245, 245, 245));
		return tf;
	}

	private JPanel taoPanelCacNut() {
		JPanel pnlNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		pnlNut.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlNut.setBorder(new EmptyBorder(10, 0, 0, 0));

		btnXoaTrang = taoNutVien("Làm mới (Esc)", MauGiaoDien.MAU_XANH_LAM, "/icons/cap_nhat.svg");
		btnXoa = taoNutVien("Xóa (Del)", MauGiaoDien.MAU_DO, "/icons/xoa.svg");
		btnCapNhat = taoNutVien("Cập nhật (F11)", MauGiaoDien.MAU_XANH_LAM, "/icons/cap_nhat.svg");
		btnLuuVaThemMoi = taoNutDay("Lưu & Thêm mới (F10)", MauGiaoDien.MAU_XANH_LA, "/icons/them.svg");

		pnlNut.add(btnXoaTrang);
		pnlNut.add(btnXoa);
		pnlNut.add(btnCapNhat);
		pnlNut.add(btnLuuVaThemMoi);

		return pnlNut;
	}

	private JButton taoNutVien(String text, Color vienMau, String iconPath) {
		JButton b = new JButton(text);
		b.setFont(new Font("Segoe UI", Font.BOLD, 14));
		b.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		b.setForeground(vienMau);
		b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(vienMau, 1),
				new EmptyBorder(10, 20, 10, 20)));
		b.setPreferredSize(new Dimension(170, 35));
	    b.setMinimumSize(new Dimension(170, 35));
	    b.setMaximumSize(new Dimension(170, 35));
		b.setFocusPainted(false);
		b.setCursor(new Cursor(Cursor.HAND_CURSOR));
		if (iconPath != null) {
			try {
				ImageIcon icon = TaiIconSVG.taiIconSVG(iconPath, 16, 16);
				if (icon != null) {
					b.setIcon(icon);
					b.setIconTextGap(8);
				}
			} catch (Exception ignored) {
			}
		}
		return b;
	}

	private JButton taoNutDay(String text, Color nen, String iconPath) {
		JButton b = new JButton(text);
		b.setFont(new Font("Segoe UI", Font.BOLD, 14));
		b.setBackground(nen);
		b.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		b.setBorder(new EmptyBorder(9, 19, 9, 19));
		b.setPreferredSize(new Dimension(210, 35));
	    b.setMinimumSize(new Dimension(210, 35));
	    b.setMaximumSize(new Dimension(210, 35));
		b.setFocusPainted(false);
		b.setCursor(new Cursor(Cursor.HAND_CURSOR));
		b.setOpaque(true);
		b.setContentAreaFilled(true);
		b.setBorderPainted(false);
		if (iconPath != null) {
			try {
				ImageIcon icon = TaiIconSVG.taiIconSVG(iconPath, 16, 16);
				if (icon != null) {
					b.setIcon(icon);
					b.setIconTextGap(8);
				}
			} catch (Exception ignored) {
			}
		}
		return b;
	}

	private JPanel taoPanelBang() {
		JPanel panel = new JPanel(new BorderLayout(0, 15));
		panel.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		panel.add(taoPanelThanhCongCu(), BorderLayout.NORTH);

		taoBang();
		JScrollPane sp = new JScrollPane(tblNhomThuoc);
		sp.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));
		sp.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);
		panel.add(sp, BorderLayout.CENTER);

		return panel;
	}

	// ====== THANH TÌM KIẾM + ICON KÍNH LÚP ======
	private JPanel taoPanelThanhCongCu() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Tìm kiếm bên trái
		JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		left.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Khung chứa textbox + nút kính lúp
		JPanel wrap = new JPanel(new BorderLayout());
		wrap.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		wrap.setPreferredSize(new Dimension(800, 35));
		wrap.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
				new EmptyBorder(0, 5, 0, 5)));

		txtTimKiem = new JTextField();
		txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		txtTimKiem.setBorder(null); // border đã ở wrap
		txtTimKiem.setPreferredSize(new Dimension(0, 35));

		// ========== SETUP PLACEHOLDER CHO Ô TÌM KIẾM ==========
		caiDatPlaceholderTimKiem();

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

		wrap.add(txtTimKiem, BorderLayout.CENTER);
		wrap.add(btnTimKiemIcon, BorderLayout.EAST);

		left.add(wrap);
		panel.add(left, BorderLayout.WEST);

		return panel;
	}

	// Thiết lập placeholder cho ô tìm kiếm (chỉ add listener 1 lần)
	private void caiDatPlaceholderTimKiem() {
		txtTimKiem.setForeground(MAU_PLACEHOLDER);
		txtTimKiem.setText(SEARCH_PLACEHOLDER);

		txtTimKiem.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				String text = txtTimKiem.getText();
				if (SEARCH_PLACEHOLDER.equals(text)) {
					txtTimKiem.setText("");
					txtTimKiem.setForeground(MAU_CHU_SEARCH);
				}
			}

			@Override
			public void focusLost(FocusEvent e) {
				String text = txtTimKiem.getText();
				if (text == null || text.trim().isEmpty()) {
					txtTimKiem.setForeground(MAU_PLACEHOLDER);
					txtTimKiem.setText(SEARCH_PLACEHOLDER);
				}
			}
		});
	}

	// Hàm public để nút "Làm mới" gọi lại -> placeholder xuất hiện lại
	public void datLaiPlaceholderTimKiemSauLamMoi() {
		txtTimKiem.setForeground(MAU_PLACEHOLDER);
		txtTimKiem.setText(SEARCH_PLACEHOLDER);
	}

	private void taoBang() {
		String[] tieuDe = { "", "Mã nhóm", "Tên nhóm" };
		mauBang = new DefaultTableModel(tieuDe, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int col) {
				return col == 0;
			}

			@Override
			public Class<?> getColumnClass(int col) {
				return col == 0 ? Boolean.class : String.class;
			}
		};

		tblNhomThuoc = new JTable(mauBang);
		tblNhomThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		tblNhomThuoc.setRowHeight(40);
		tblNhomThuoc.setShowGrid(true);
		tblNhomThuoc.setGridColor(MauGiaoDien.MAU_LUOI);
		tblNhomThuoc.setSelectionBackground(MauGiaoDien.MAU_CHON);
		tblNhomThuoc.setSelectionForeground(Color.BLACK);
		tblNhomThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		tblNhomThuoc.getTableHeader().setReorderingAllowed(false);
		tblNhomThuoc.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

		TableColumnModel cm = tblNhomThuoc.getColumnModel();
		cm.getColumn(0).setPreferredWidth(40);
		cm.getColumn(0).setMaxWidth(40);
		cm.getColumn(0).setMinWidth(40);
		cm.getColumn(1).setPreferredWidth(200);
	    cm.getColumn(2).setPreferredWidth(400);

		// Renderer nội dung bảng
	    tblNhomThuoc.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
	        private static final long serialVersionUID = 1L;

	        @Override
	        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
	                boolean hasFocus, int row, int column) {
	            if (column == 0) {
	                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
	            }
	            
	            // Hiển thị 1 dòng với ellipsis nếu quá dài
	            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
	            
	            if (c instanceof JLabel) {
	                JLabel label = (JLabel) c;
	                label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
	                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
	                
	                if (isSelected) {
	                    label.setBackground(MauGiaoDien.MAU_CHON);
	                    label.setForeground(Color.BLACK);
	                } else {
	                    label.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	                    label.setForeground(table.getForeground());
	                }
	                
	                // Hiển thị text với ellipsis nếu quá dài
	                String text = value != null ? value.toString() : "";
	                label.setText(text);
	                label.setToolTipText(text); // Tooltip để xem full text
	            }
	            
	            return c;
	        }
	    });

		// ===== HEADER BẢNG =====
		JTableHeader header = tblNhomThuoc.getTableHeader();
		header.setFont(new Font("Segoe UI", Font.BOLD, 13));
		header.setBackground(MauGiaoDien.MAU_CHINH);
		header.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		header.setPreferredSize(new Dimension(header.getPreferredSize().width, 45));
		header.setOpaque(true);

		// Renderer mặc định cho các cột 1,2
		header.setDefaultRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				c.setBackground(MauGiaoDien.MAU_CHINH);
				c.setForeground(MauGiaoDien.MAU_NEN_TRANG);
				c.setFont(new Font("Segoe UI", Font.BOLD, 13));
				((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
				setBorder(BorderFactory.createMatteBorder(1, 0, 1, 1, MauGiaoDien.MAU_CHINH));
				return c;
			}
		});

		// ===== CHECKBOX HEADER CHỌN TẤT CẢ Ở CỘT 0 =====
		chkHeaderAll = new JCheckBox();
		chkHeaderAll.setOpaque(false);
		chkHeaderAll.setHorizontalAlignment(SwingConstants.CENTER);
		chkHeaderAll.setSelected(false);
		chkHeaderAll.setFocusable(false);

		// Renderer riêng cho cột 0 -> căn ngang thẳng hàng với các header khác
		cm.getColumn(0).setHeaderRenderer(new TableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JPanel p = new JPanel(new GridBagLayout());
				p.setBackground(MauGiaoDien.MAU_CHINH);
				p.add(chkHeaderAll);
				return p;
			}
		});

		// MouseListener: click vào header cột 0 -> tick/untick tất cả checkbox dòng
		header.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int col = header.columnAtPoint(e.getPoint());
				if (col == 0) {
					boolean newSelected = !chkHeaderAll.isSelected();
					chkHeaderAll.setSelected(newSelected);

					for (int i = 0; i < mauBang.getRowCount(); i++) {
						mauBang.setValueAt(newSelected, i, 0);
					}
					header.repaint();
					tblNhomThuoc.repaint();
				}
			}
		});
	}

	private void ganSuKien() {
		// Sự kiện nút Lưu & Thêm mới
		btnLuuVaThemMoi.addActionListener(e -> controller.xuLyLuuVaThemMoi());

		// Sự kiện nút Cập nhật
		btnCapNhat.addActionListener(e -> controller.xuLyCapNhat());

		// Sự kiện nút Xóa
		btnXoa.addActionListener(e -> controller.xuLyXoa());

		// Sự kiện nút Xóa trắng (Làm mới)
		btnXoaTrang.addActionListener(e -> {
			try {
				controller.xoaForm(); // reset dữ liệu
				// Sau khi reset xong -> set lại placeholder search, không để trống
				datLaiPlaceholderTimKiemSauLamMoi();
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
		});

		// Tìm kiếm realtime khi gõ
		txtTimKiem.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			private void searchNow() {
				controller.xuLyTimKiem();
			}

			@Override
			public void insertUpdate(javax.swing.event.DocumentEvent e) {
				searchNow();
			}

			@Override
			public void removeUpdate(javax.swing.event.DocumentEvent e) {
				searchNow();
			}

			@Override
			public void changedUpdate(javax.swing.event.DocumentEvent e) {
				searchNow();
			}
		});

		// Click vào icon kính lúp
		btnTimKiemIcon.addActionListener(e -> controller.xuLyTimKiem());

		// Sự kiện click vào bảng
		tblNhomThuoc.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				try {
					controller.xuLyClickBang();
				} catch (SQLException e1) {
					e1.printStackTrace();
				}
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

		// Phím tắt Escape cho nút Xóa trắng
		KeyStroke escape = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
		btnXoaTrang.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(escape, "escapePressed");
		btnXoaTrang.getActionMap().put("escapePressed", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					controller.xoaForm();
					datLaiPlaceholderTimKiemSauLamMoi();
				} catch (SQLException e1) {
					e1.printStackTrace();
				}
			}
		});
	}

	// ==================== GETTER/SETTER METHODS ====================

	public DefaultTableModel getMauBang() {
		return mauBang;
	}

	public JTextField getTxtMaNhom() {
		return txtMaNhom;
	}

	public JTextField getTxtTenNhom() {
		return txtTenNhom;
	}

	public JTable getTblNhomThuoc() {
		return tblNhomThuoc;
	}

	public JTextField getTxtTimKiem() {
		return txtTimKiem;
	}

	public String getSearchPlaceholder() {
		return SEARCH_PLACEHOLDER;
	}

	public JCheckBox getChkHeaderAll() {
		return chkHeaderAll;
	}
}