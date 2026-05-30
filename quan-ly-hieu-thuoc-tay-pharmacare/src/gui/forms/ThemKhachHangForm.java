package gui.forms;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import javax.swing.table.DefaultTableCellRenderer;

//import com.sun.tools.javac.util.Convert;
import com.toedter.calendar.JDateChooser;
import db.KetNoiDataBase;

import utils.TaiIconSVG;
import utils.MauGiaoDien;

import controller.ThemKhachHangController;
import entity.KhachHang;

import java.util.List;
import java.util.ArrayList;

public class ThemKhachHangForm extends JPanel {
	private static final long serialVersionUID = 1L;

	// ==================== KHAI BÁO COMPONENTS ====================
	private JTextField txtMaKhachHang;
	private JTextField txtTenKhachHang;
	private JTextField txtSoDienThoai;
	private JDateChooser txtNgaySinh;
	private JDateChooser txtNgayThamGia;
	private JTextField txtEmail;

	private JTextField txtDiaChi;

	private JButton btnXoa;
	private JButton btnLuu;

	private JTextField txtTimKiem;
	private JButton btnNhapTuFile;
	private JButton btnXuatFile;
	private DefaultTableModel mauBang;
	private JTable tblKhachHang;
	private JCheckBox chkChonTatCa;
	private boolean dangHienThiDanhSachAn = false;
	// ==================== BIẾN LƯU TRỮ ====================
	private Connection ketNoi;
	private String maKhachHangDangChon = "";

	// Thêm biến DAO vào phần khai báo biến
	private JRadioButton rdoNam;
	private JRadioButton rdoNu;
	private JButton btnXoaTrang;
	private ButtonGroup nhom;
	// khai báo trước DAO
	private ThemKhachHangController controller;

	private JButton btnXemLuoi;

	private JButton btnKhoiPhuc;

	private JButton btnThemMoi;

	// ==================== CONSTRUCTOR ====================
	public ThemKhachHangForm() {
		controller = new ThemKhachHangController(this);
		khoiTaoKetNoi();
		khoiTao();
		controller.taoMaTuDong();
		controller.taiDuLieuLenBang();

		ganSuKien();
	}

	// ==================== KHỞI TẠO GIAO DIỆN ====================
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

	// ==================== TẠO PANEL FORM ====================
	private JPanel taoPanelForm() {
		JPanel pnl = new JPanel(new BorderLayout());
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
				new EmptyBorder(25, 25, 25, 25)));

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

	private JPanel taoPanelCacTruong() {
		JPanel pnl = new JPanel(new GridBagLayout());
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(0, 0, 15, 10);
		gbc.anchor = GridBagConstraints.WEST;

		// Hàng 1: Mã khách hàng và Tên khách hàng
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0;
		pnl.add(taoLabel("Mã khách hàng", 14, true), gbc);

		gbc.gridx = 1;
		gbc.gridy = 0;
		gbc.weightx = 1.0;
		txtMaKhachHang = taoTextField("", false);
		pnl.add(txtMaKhachHang, gbc);

		gbc.gridx = 2;
		gbc.gridy = 0;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 40, 15, 10);
		pnl.add(taoLabel("Tên khách hàng *", 14, true), gbc);

		gbc.gridx = 3;
		gbc.gridy = 0;
		gbc.weightx = 1.0;
		gbc.insets = new Insets(0, 0, 15, 0);
		txtTenKhachHang = taoTextField("", true);
		pnl.add(txtTenKhachHang, gbc);

		// Hàng 2: Số điện thoại và Giới tính
		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 0, 15, 10);
		pnl.add(taoLabel("Số điện thoại *", 14, true), gbc);

		gbc.gridx = 1;
		gbc.gridy = 1;
		gbc.weightx = 1.0;
		txtSoDienThoai = taoTextField("", true);
		pnl.add(txtSoDienThoai, gbc);

		gbc.gridx = 2;
		gbc.gridy = 1;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 40, 15, 10);
		pnl.add(taoLabel("Giới tính", 14, false), gbc);

		gbc.gridx = 3;
		gbc.gridy = 1;
		gbc.weightx = 1.0;
		gbc.insets = new Insets(0, 0, 15, 0);
		gbc.fill = GridBagConstraints.NONE;
		pnl.add(taoPanelRadioGioiTinh(), gbc);

		// Hàng 3: Email và Địa chỉ chi tiết
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 0, 15, 10);
		pnl.add(taoLabel("Email", 14, false), gbc);

		gbc.gridx = 1;
		gbc.gridy = 2;
		gbc.weightx = 1.0;
		txtEmail = taoTextField("", true);
		pnl.add(txtEmail, gbc);

		gbc.gridx = 2;
		gbc.gridy = 2;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 40, 15, 10);
		pnl.add(taoLabel("Địa chỉ chi tiết", 14, false), gbc);

		gbc.gridx = 3;
		gbc.gridy = 2;
		gbc.weightx = 1.0;
		gbc.insets = new Insets(0, 0, 15, 0);
		txtDiaChi = taoTextField("", true);
		pnl.add(txtDiaChi, gbc);

		// Hàng 4: Ngày sinh và Ngày tham gia
		gbc.gridx = 0;
		gbc.gridy = 3;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 0, 15, 10);
		pnl.add(taoLabel("Ngày sinh", 14, false), gbc);

		gbc.gridx = 1;
		gbc.gridy = 3;
		gbc.weightx = 1.0;
		txtNgaySinh = taoDateField();
		pnl.add(txtNgaySinh, gbc);

		gbc.gridx = 2;
		gbc.gridy = 3;
		gbc.weightx = 0;
		gbc.insets = new Insets(0, 40, 15, 10);
		pnl.add(taoLabel("Ngày tham gia", 14, false), gbc);

		gbc.gridx = 3;
		gbc.gridy = 3;
		gbc.weightx = 1.0;
		gbc.insets = new Insets(0, 0, 15, 0);
		txtNgayThamGia = taoDateField();
		pnl.add(txtNgayThamGia, gbc);

		return pnl;
	}

	private JDateChooser taoDateField() {
		JDateChooser dateChooser = new JDateChooser();
		dateChooser.setDateFormatString("dd/MM/yyyy");
		dateChooser.setPreferredSize(new Dimension(260, 35));
		dateChooser.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1), new EmptyBorder(0, 8, 0, 0)));
		dateChooser.setBackground(Color.WHITE);

		JTextField txtDate = (JTextField) dateChooser.getDateEditor().getUiComponent();
		txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtDate.setBorder(new EmptyBorder(6, 2, 6, 5));
		txtDate.setForeground(new Color(100, 100, 100));
		txtDate.setBackground(Color.WHITE);

		JButton btnCalendar = (JButton) dateChooser.getCalendarButton();
		btnCalendar.setPreferredSize(new Dimension(35, 35));
		btnCalendar.setBorder(null);
		btnCalendar.setBackground(Color.WHITE);
		btnCalendar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnCalendar.setFocusPainted(false);

		return dateChooser;
	}

	private JPanel taoPanelCacNut() {
		JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(new EmptyBorder(20, 0, 0, 0));

		btnXoaTrang = taoNutVien("Làm mới (F5)", MauGiaoDien.MAU_XANH_LAM, "/icons/cap_nhat.svg");
		btnXoa = taoNutVien("Xóa (Del)", MauGiaoDien.MAU_DO, "/icons/xoa.svg");
		btnThemMoi = taoNutMauDay("Thêm mới (Ctrl+N)", MauGiaoDien.MAU_XANH_LA, "/icons/them.svg");
		btnLuu = taoNutMauDay("Lưu (F9)", MauGiaoDien.MAU_CHINH, "/icons/luu.svg");
		btnKhoiPhuc = taoNutVien("Khôi phục", MauGiaoDien.MAU_CHINH, "/icons/khoi_phuc.svg");

		pnl.add(btnXoaTrang);
		pnl.add(btnXoa);
		pnl.add(btnThemMoi);
		pnl.add(btnLuu);
		pnl.add(btnKhoiPhuc);

		return pnl;
	}

	// ==================== TẠO PANEL BẢNG ====================
	private JPanel taoPanelBang() {
		JPanel pnl = new JPanel(new BorderLayout(0, 15));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JPanel pnlThanhCongCu = taoPanelThanhCongCu();
		pnl.add(pnlThanhCongCu, BorderLayout.NORTH);

		taoBang();
		JScrollPane scrTable = new JScrollPane(tblKhachHang);
		scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
		scrTable.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Bật scroll ngang
		scrTable.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		scrTable.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

		pnl.add(scrTable, BorderLayout.CENTER);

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
		txtTimKiem.setText("Tìm kiếm theo mã, tên, SĐT...");
		txtTimKiem.setForeground(new Color(150, 150, 150));

		txtTimKiem.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (txtTimKiem.getText().equals("Tìm kiếm theo mã, tên, SĐT...")) {
					txtTimKiem.setText("");
					txtTimKiem.setForeground(MauGiaoDien.MAU_CHU_CHINH);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				if (txtTimKiem.getText().isEmpty()) {
					txtTimKiem.setText("Tìm kiếm theo mã, tên, SĐT...");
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
		btnXemLuoi = taoNutThanhCongCu("Danh sách ẩn", "/icons/an.svg");

		pnlCacNut.add(btnNhapTuFile);
		pnlCacNut.add(btnXuatFile);
		pnlCacNut.add(btnXemLuoi);

		pnl.add(pnlTimKiem, BorderLayout.WEST);
		pnl.add(pnlCacNut, BorderLayout.EAST);

		return pnl;
	}

	private void taoBang() {
		String[] tieuDe = { "", "Mã khách hàng", "Tên khách hàng", "Số điện thoại", "Giới tính", "Ngày tham gia",
				"Ngày sinh", "Điểm tích lũy", "Hạng", "Email", "Địa chỉ" };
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

		tblKhachHang = new JTable(mauBang);
		tblKhachHang.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		tblKhachHang.setRowHeight(55);
		tblKhachHang.setShowGrid(true);
		tblKhachHang.setGridColor(MauGiaoDien.MAU_LUOI);
		tblKhachHang.setSelectionBackground(MauGiaoDien.MAU_CHON);
		tblKhachHang.setSelectionForeground(Color.BLACK);
		tblKhachHang.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		tblKhachHang.getTableHeader().setReorderingAllowed(false);

		TableColumnModel mauCot = tblKhachHang.getColumnModel();

		// Đặt kích thước cố định cho các cột
		int[] chieuRongCot = { 45, 130, 180, 130, 100, 120, 120, 100, 100, 200, 250 };
		for (int i = 0; i < chieuRongCot.length; i++) {
			mauCot.getColumn(i).setPreferredWidth(chieuRongCot[i]);
			mauCot.getColumn(i).setMinWidth(chieuRongCot[i]);
			mauCot.getColumn(i).setMaxWidth(chieuRongCot[i]);
		}

		// Tắt AUTO_RESIZE để có scroll ngang
		tblKhachHang.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

		// Header renderer
		for (int i = 0; i < tblKhachHang.getColumnCount(); i++) {
			if (i == 0) {
				// Cột checkbox - thêm checkbox vào header
				mauCot.getColumn(i).setHeaderRenderer(new TableCellRenderer() {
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

		// Thêm listener để bắt sự kiện click vào header checkbox
		tblKhachHang.getTableHeader().addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int col = tblKhachHang.columnAtPoint(e.getPoint());
				if (col == 0) {
					if (chkChonTatCa != null) {
						chkChonTatCa.doClick();
						tblKhachHang.getTableHeader().repaint();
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
		if (chkChonTatCa == null || mauBang.getRowCount() == 0) {
			if (chkChonTatCa != null) {
				chkChonTatCa.setSelected(false);
			}
			return;
		}

		int tongDong = mauBang.getRowCount();
		int dongDaChon = 0;

		for (int i = 0; i < tongDong; i++) {
			Boolean daChon = (Boolean) mauBang.getValueAt(i, 0);
			if (daChon != null && daChon) {
				dongDaChon++;
			}
		}

		// Cập nhật trạng thái checkbox mà không trigger listener
		chkChonTatCa.removeItemListener(chkChonTatCa.getItemListeners()[0]);

		if (dongDaChon == 0) {
			chkChonTatCa.setSelected(false);
		} else if (dongDaChon == tongDong) {
			chkChonTatCa.setSelected(true);
		} else {
			// Một số được chọn - có thể dùng indeterminate state nếu muốn
			chkChonTatCa.setSelected(false);
		}

		// Thêm lại listener
		chkChonTatCa.addItemListener(evt -> {
			boolean selected = chkChonTatCa.isSelected();
			for (int i = 0; i < mauBang.getRowCount(); i++) {
				mauBang.setValueAt(selected, i, 0);
			}
		});

		tblKhachHang.getTableHeader().repaint();
	}

	// ==================== CÁC PHƯƠNG THỨC TẠO COMPONENTS ====================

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

	// ==================== EVENT HANDLING ====================

	private void ganSuKien() {
		thietLapPhimTat();
		thietLapPhimTatThanhCongCu();

		// Sự kiện nút Lưu
		btnLuu.addActionListener(e -> {
			controller.xuLyCapNhat();
		});

		// Sự kiện nút Thêm mới
		btnThemMoi.addActionListener(e -> {
			try {
				controller.xuLyLuuVaThemMoi();
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
		});

		// Sự kiện nút Xóa
		btnXoa.addActionListener(e -> controller.xuLyXoa());

		// Sự kiện nút Xóa trang (Làm mới)
		btnXoaTrang.addActionListener(e -> xoaForm());

		// Thiết lập trạng thái ban đầu cho nút Khôi phục
		btnKhoiPhuc.setEnabled(false);
		capNhatTrangThaiNut(btnKhoiPhuc, false);
		btnKhoiPhuc.addActionListener(e -> controller.xuLyKhoiPhuc());

		// Sự kiện nút Nhập từ file
		btnNhapTuFile.addActionListener(e -> controller.nhapExcelKhachHang());

		// Sự kiện nút Xuất file
		btnXuatFile.addActionListener(e -> controller.xuatExcelTuBang());

		// Chỉ dùng ActionListener cho Enter - đơn giản và hiệu quả
		txtTimKiem.addActionListener(new ActionListener() {
		    @Override
		    public void actionPerformed(ActionEvent e) {
		        String tuKhoa = txtTimKiem.getText().trim();
		        // Bỏ qua nếu là placeholder text
		        if (!tuKhoa.equals("Tìm kiếm theo mã, tên, SĐT...")) {
		            controller.timKiem(tuKhoa);
		        }
		    }
		});

		// Toggle giữa danh sách thường và danh sách ẩn
		btnXemLuoi.addActionListener(e -> xuLyChuyenDoiDanhSach());

		// Sự kiện click vào bảng
		tblKhachHang.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				controller.xuLyClickBang();
			}
		});
	}

// ==================== PHƯƠNG THỨC CẬP NHẬT TRẠNG THÁI NÚT ====================

	public void capNhatTrangThaiNut(JButton btn, boolean enabled) {
		if (enabled) {
			// Khôi phục màu gốc dựa vào loại nút
			if (btn == btnKhoiPhuc) {
				btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
				btn.setForeground(MauGiaoDien.MAU_CHINH);
				btn.setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createLineBorder(MauGiaoDien.MAU_CHINH, 1), new EmptyBorder(6, 15, 6, 15)));
				ImageIcon icon = TaiIconSVG.taiIconSVG("/icons/khoi_phuc.svg", 16, 16, MauGiaoDien.MAU_CHINH);
				if (icon != null) {
					btn.setIcon(icon);
				}
			} else if (btn == btnXoa) {
				btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
				btn.setForeground(MauGiaoDien.MAU_DO);
				btn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_DO, 1),
						new EmptyBorder(6, 15, 6, 15)));
				ImageIcon icon = TaiIconSVG.taiIconSVG("/icons/xoa.svg", 16, 16, MauGiaoDien.MAU_DO);
				if (icon != null) {
					btn.setIcon(icon);
				}
			} else if (btn == btnLuu) {
				btn.setBackground(MauGiaoDien.MAU_CHINH);
				btn.setForeground(MauGiaoDien.MAU_NEN_TRANG);
				btn.setBorder(new EmptyBorder(6, 15, 6, 15));
				ImageIcon icon = TaiIconSVG.taiIconSVG("/icons/luu.svg", 16, 16, MauGiaoDien.MAU_NEN_TRANG);
				if (icon != null) {
					btn.setIcon(icon);
				}
			} else if (btn == btnThemMoi) {
				btn.setBackground(MauGiaoDien.MAU_XANH_LA);
				btn.setForeground(MauGiaoDien.MAU_NEN_TRANG);
				btn.setBorder(new EmptyBorder(6, 15, 6, 15));
				ImageIcon icon = TaiIconSVG.taiIconSVG("/icons/them.svg", 16, 16, MauGiaoDien.MAU_NEN_TRANG);
				if (icon != null) {
					btn.setIcon(icon);
				}
			}
		} else {
			// Áp dụng màu disabled
			btn.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
			btn.setForeground(MauGiaoDien.MAU_CHU_DISABLED);

			// Xác định loại nút để set border phù hợp
			if (btn == btnLuu || btn == btnThemMoi) {
				// Nút màu đầy - không có viền khi enable
				btn.setBorder(new EmptyBorder(6, 15, 6, 15));
			} else {
				// Nút có viền
				btn.setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_DISABLED, 1),
						new EmptyBorder(6, 15, 6, 15)));
			}

			// Cập nhật icon với màu disabled
			String iconPath = null;
			if (btn == btnKhoiPhuc) {
				iconPath = "/icons/khoi_phuc.svg";
			} else if (btn == btnXoa) {
				iconPath = "/icons/xoa.svg";
			} else if (btn == btnLuu) {
				iconPath = "/icons/luu.svg";
			} else if (btn == btnThemMoi) {
				iconPath = "/icons/them.svg";
			}

			if (iconPath != null) {
				ImageIcon icon = TaiIconSVG.taiIconSVG(iconPath, 16, 16, MauGiaoDien.MAU_CHU_DISABLED);
				if (icon != null) {
					btn.setIcon(icon);
				}
			}
		}
	}
// ==================== THÊM PHÍM TẮT CHO THANH CÔNG CỤ ====================

	private void thietLapPhimTatThanhCongCu() {
		InputMap inputMap = this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
		ActionMap actionMap = this.getActionMap();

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

		// Ctrl+I - Nhập từ file
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK), "nhapFile");
		actionMap.put("nhapFile", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				if (btnNhapTuFile.isEnabled()) {
					btnNhapTuFile.doClick();
				}
			}
		});

		// Ctrl+E - Xuất file
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK), "xuatFile");
		actionMap.put("xuatFile", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				if (btnXuatFile.isEnabled()) {
					btnXuatFile.doClick();
				}
			}
		});

		// Escape - Thoát
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "thoat");
		actionMap.put("thoat", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				xuLyThoat();
			}
		});
	}

	private void thietLapPhimTat() {
		InputMap inputMap = this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
		ActionMap actionMap = this.getActionMap();

		// F9 - Cập nhật (Lưu)
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F9, 0), "capNhat");
		actionMap.put("capNhat", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				if (btnLuu.isEnabled()) {
					btnLuu.doClick();
				}
			}
		});

		// Ctrl+S - Cập nhật (Lưu)
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "capNhatCtrl");
		actionMap.put("capNhatCtrl", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				if (btnLuu.isEnabled()) {
					btnLuu.doClick();
				}
			}
		});

		// Ctrl+N - Thêm mới
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "themMoi");
		actionMap.put("themMoi", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				if (btnThemMoi.isEnabled()) {
					btnThemMoi.doClick();
				}
			}
		});

		// Delete - Xóa
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "xoa");
		actionMap.put("xoa", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				if (btnXoa.isEnabled()) {
					btnXoa.doClick();
				}
			}
		});

		// F5 - Làm mới
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "lamMoi");
		actionMap.put("lamMoi", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				if (btnXoaTrang.isEnabled()) {
					btnXoaTrang.doClick();
				}
			}
		});
	}

	private void xuLyThoat() {
		int xacNhan = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn thoát?", "Xác nhận",
				JOptionPane.YES_NO_OPTION);
		if (xacNhan == JOptionPane.YES_OPTION) {
			// Tìm TrangChinh từ parent hierarchy
			Container parent = this;
			while (parent != null && !(parent instanceof gui.TrangChinh)) {
				parent = parent.getParent();
			}
			if (parent instanceof gui.TrangChinh) {
				((gui.TrangChinh) parent).quayLaiTrangChu();
			}
		}
	}

	public void resetTimKiem() {
		txtTimKiem.setText("Tìm kiếm theo mã, tên, SĐT...");
		txtTimKiem.setForeground(new Color(150, 150, 150));
	}

	// ==================== VIEW METHODS FOR CONTROLLER ====================

	public JTextField getTxtMaKhachHang() {
		return txtMaKhachHang;
	}

	public JTextField getTxtTenKhachHang() {
		return txtTenKhachHang;
	}

	public JTextField getTxtSoDienThoai() {
		return txtSoDienThoai;
	}

	public JTextField getTxtEmail() {
		return txtEmail;
	}

	public JTextField getTxtDiaChi() {
		return txtDiaChi;
	}

	public JDateChooser getTxtNgaySinh() {
		return txtNgaySinh;
	}

	public JDateChooser getTxtNgayThamGia() {
		return txtNgayThamGia;
	}

	public JRadioButton getRdoNam() {
		return rdoNam;
	}

	public JRadioButton getRdoNu() {
		return rdoNu;
	}

	public JTable getTblKhachHang() {
		return tblKhachHang;
	}

	public JTextField txtMaKhachHang() {
		return txtMaKhachHang;
	}

	public DefaultTableModel getMauBang() {
		return mauBang;
	}

	public void setMaKhachHangDangChon(String maKhachHang) {
		this.maKhachHangDangChon = maKhachHang;
	}

	public void setCheckboxValue(int row, boolean value) {
		mauBang.setValueAt(value, row, 0);
	}

	public void setCheckboxValueTheoMa(String maKH, boolean value) {
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			if (maKH.equals(mauBang.getValueAt(i, 1))) {
				mauBang.setValueAt(value, i, 0);
				break;
			}
		}
	}

	public List<String> layDanhSachMaDaChon() {
		List<String> danhSachMa = new ArrayList<>();
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			Boolean isChecked = (Boolean) mauBang.getValueAt(i, 0);
			if (isChecked != null && isChecked) {
				danhSachMa.add((String) mauBang.getValueAt(i, 1));
			}
		}
		return danhSachMa;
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

	public void hienThiKhachHangLenForm(KhachHang kh) {
		txtMaKhachHang.setText(kh.getMa());
		txtTenKhachHang.setText(kh.getHoTen());
		txtSoDienThoai.setText(kh.getSdt());
		txtEmail.setText(kh.getEmail() != null ? kh.getEmail() : "");
		txtDiaChi.setText(kh.getDiaChi() != null ? kh.getDiaChi() : "");
//        txtNgaySinh.setDate(Date.valueOf(kh.getNgaySinh()));
//        txtNgayThamGia.setDate(Date.valueOf(kh.getNgayThamGia()));
		if (kh.getNgaySinh() != null) {
			txtNgaySinh.setDate(Date.valueOf(kh.getNgaySinh()));
		} else {
			txtNgaySinh.setDate(null);
		}

		if (kh.getNgayThamGia() != null) {
			txtNgayThamGia.setDate(Date.valueOf(kh.getNgayThamGia()));
		} else {
			txtNgayThamGia.setDate(null);
		}
		String gioiTinh = kh.getGioiTinh();
		if (gioiTinh != null) {
			if ("Nam".equals(gioiTinh)) {
				rdoNam.setSelected(true);
			} else if ("Nữ".equals(gioiTinh)) {
				rdoNu.setSelected(true);
			} else {
				nhom.clearSelection();
			}
		} else {
			nhom.clearSelection();
		}
	}

	private void xuLyChuyenDoiDanhSach() {
		if (!dangHienThiDanhSachAn) {
			// Hiển thị danh sách đã xóa
			controller.hienThiDanhSachKhachHangDaXoa();
			btnXemLuoi.setText("Danh sách hiển thị");
			ImageIcon iconHienThi = TaiIconSVG.taiIconSVG("/icons/hien_thi.svg", 16, 16, MauGiaoDien.MAU_CHU_CHINH);
			if (iconHienThi != null) {
				btnXemLuoi.setIcon(iconHienThi);
			}

			// Enable nút khôi phục
			btnKhoiPhuc.setEnabled(true);
			capNhatTrangThaiNut(btnKhoiPhuc, true);

			dangHienThiDanhSachAn = true;
		} else {
			// Quay lại danh sách thường
			controller.taiDuLieuLenBang();
			btnXemLuoi.setText("Danh sách ẩn");
			ImageIcon iconAn = TaiIconSVG.taiIconSVG("/icons/an.svg", 16, 16, MauGiaoDien.MAU_CHU_CHINH);
			if (iconAn != null) {
				btnXemLuoi.setIcon(iconAn);
			}

			// Disable nút khôi phục
			btnKhoiPhuc.setEnabled(false);
			capNhatTrangThaiNut(btnKhoiPhuc, false);

			dangHienThiDanhSachAn = false;
			xoaForm();
		}
	}

	public void xoaForm() {
		controller.taoMaTuDong();
		txtTenKhachHang.setText("");
		txtSoDienThoai.setText("");
		txtEmail.setText("");
		txtDiaChi.setText("");
		txtNgaySinh.setDate(null);
		txtNgayThamGia.setDate(new java.util.Date());
		rdoNam.setSelected(true);
		nhom.clearSelection();
		rdoNam.setSelected(true);
		txtMaKhachHang.setEditable(true);

		// Bỏ chọn tất cả checkbox
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			mauBang.setValueAt(false, i, 0);
		}

		// Reset checkbox chọn tất cả
		if (chkChonTatCa != null) {
			chkChonTatCa.setSelected(false);
			tblKhachHang.getTableHeader().repaint();
		}

		tblKhachHang.clearSelection();
		maKhachHangDangChon = null;
		txtTenKhachHang.requestFocus();
	}

	public void xoaFormKhongXoaCheckbox() {
		controller.taoMaTuDong();
		txtTenKhachHang.setText("");
		txtSoDienThoai.setText("");
		txtEmail.setText("");
		txtDiaChi.setText("");
		txtNgaySinh.setDate(null);
		txtNgayThamGia.setDate(new java.util.Date());
		rdoNam.setSelected(true);
		nhom.clearSelection();
		rdoNam.setSelected(true);
		txtMaKhachHang.setEditable(true);
		maKhachHangDangChon = null;
		txtTenKhachHang.requestFocus();
	}

	public void focusTruongLoi(String truongLoi) {
		switch (truongLoi) {
		case "tenKH":
			txtTenKhachHang.requestFocus();
			txtTenKhachHang.selectAll();
			break;
		case "sdt":
			txtSoDienThoai.requestFocus();
			txtSoDienThoai.selectAll();
			break;
		case "email":
			txtEmail.requestFocus();
			txtEmail.selectAll();
			break;
		case "diaChi":
			txtDiaChi.requestFocus();
			txtDiaChi.selectAll();
			break;
		case "gioiTinh":
			rdoNam.requestFocus();
			break;
		case "ngaySinh":
			txtNgaySinh.requestFocus();
			break;
		case "ngayThamGia":
			txtNgayThamGia.requestFocus();
			break;
		}
	}
}