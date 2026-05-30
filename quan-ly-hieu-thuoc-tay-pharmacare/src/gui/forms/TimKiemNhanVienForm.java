package gui.forms;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;

import controller.TimKiemNhanVienController;
import utils.MauGiaoDien;
import utils.TaiIconSVG;

public class TimKiemNhanVienForm extends JPanel {
	private static final long serialVersionUID = 1L;

	// ==== UI components =====
	private JTable bangNhanVien;
	private DefaultTableModel moHinhBangNhanVien;
	private TableRowSorter<DefaultTableModel> sorter;
	private JTextField txtTimKiem;
	private JButton btnXuatFile;
	private JCheckBox chkSelectAllHeader;

	// Controller
	private TimKiemNhanVienController controller;

	public TimKiemNhanVienForm() {
		khoiTao();
		controller = new TimKiemNhanVienController(this);
	}

	private void khoiTao() {
		setLayout(new BorderLayout(10, 10));
		setBackground(new Color(249, 250, 251));
		setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
		setPreferredSize(new Dimension(1920, 1080));

		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(new Color(249, 250, 251));

		panel.add(timKiemNhanVienChinh());
		panel.add(taoBangNhanVien());

		add(panel, BorderLayout.CENTER);
	}

	// ================== Thanh tìm kiếm (trên cùng) ==================
	public Component timKiemNhanVienChinh() {
		JPanel timKiemPanel = new JPanel(new BorderLayout());
		timKiemPanel.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		timKiemPanel.setPreferredSize(new Dimension(1780, 70));
		timKiemPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN),
				new EmptyBorder(10, 20, 10, 20)));

		// --- Panel trái: icon search + ô nhập + tiêu chí ---
		JPanel traiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		traiPanel.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JLabel lblIconSearch = new JLabel(
				TaiIconSVG.taiIconSVG("/icons/tim_kiem.svg", 20, 20, MauGiaoDien.MAU_CHU_CHINH));

		txtTimKiem = new JTextField("Nhập thông tin tìm kiếm...");
		txtTimKiem.setPreferredSize(new Dimension(380, 35));
		txtTimKiem.setForeground(Color.GRAY);
		txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtTimKiem.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN),
				new EmptyBorder(5, 8, 5, 8)));

		traiPanel.add(lblIconSearch);
		traiPanel.add(txtTimKiem);

		// --- Panel phải: các nút hành động (ví dụ Xuất file, Chế độ xem) ---
		JPanel phaiPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
		phaiPanel.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		btnXuatFile = taoNutSVG("Xuất file", "/icons/xuat_file.svg", MauGiaoDien.MAU_NEN_TRANG, MauGiaoDien.MAU_VIEN,
				MauGiaoDien.MAU_HOVER, MauGiaoDien.MAU_CHON);

		phaiPanel.add(btnXuatFile);

		timKiemPanel.add(traiPanel, BorderLayout.WEST);
		timKiemPanel.add(phaiPanel, BorderLayout.EAST);

		return timKiemPanel;
	}

	private JButton taoNutSVG(String text, String svgPath, Color mauNen, Color mauVien, Color mauHover, Color mauChon) {
		Color mauMacDinh = new Color(124, 129, 139);

		JButton btn = new JButton(text, TaiIconSVG.taiIconSVG(svgPath, 20, 20, mauMacDinh));

		btn.setPreferredSize(new Dimension(120, 35));
		btn.setBackground(mauNen);
		btn.setBorder(BorderFactory.createLineBorder(mauVien));
		btn.setFocusPainted(false);
		btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		btn.setHorizontalAlignment(SwingConstants.LEFT);
		btn.setIconTextGap(8);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

		btn.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseEntered(java.awt.event.MouseEvent e) {
				btn.setBackground(mauHover);
			}

			@Override
			public void mouseExited(java.awt.event.MouseEvent e) {
				btn.setBackground(mauNen);
			}

			@Override
			public void mousePressed(java.awt.event.MouseEvent e) {
				btn.setBackground(mauChon.darker());
			}

			@Override
			public void mouseReleased(java.awt.event.MouseEvent e) {
				btn.setBackground(mauHover);
			}
		});

		return btn;
	}

	// ================== BẢNG NHÂN VIÊN ==================
	public JPanel taoBangNhanVien() {
		JPanel pnlBangNhanVien = new JPanel(new BorderLayout());
		pnlBangNhanVien.setBackground(Color.WHITE);
		pnlBangNhanVien.setPreferredSize(new Dimension(1780, 650));
		pnlBangNhanVien.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(220, 220, 220)), new EmptyBorder(10, 10, 10, 10)));

		// Cột 0 là checkbox Boolean -> để tick chọn nhiều dòng
		String[] tieuDeCot = { "", // sẽ hiển thị checkbox select-all
				"Mã nhân viên", "Tên nhân viên", "Giới tính", "Ngày sinh", "Số điện thoại", "Email", "Địa chỉ",
				"Số CMND/CCCD", ":" // cột hành động
		};

		// Custom model: cột 0 kiểu Boolean
		moHinhBangNhanVien = new DefaultTableModel(tieuDeCot, 0) {
			private static final long serialVersionUID = 1L;
			@Override
			public boolean isCellEditable(int row, int column) {
				// chỉ cho phép tick ở cột 0
				return column == 0;
			}

			@Override
			public Class<?> getColumnClass(int columnIndex) {
				if (columnIndex == 0) {
					return Boolean.class; // để JTable render checkbox
				}
				return String.class;
			}
		};

		bangNhanVien = new JTable(moHinhBangNhanVien);
		bangNhanVien.setRowHeight(50);
		bangNhanVien.setFont(new Font("Arial", Font.PLAIN, 13));
		bangNhanVien.setGridColor(new Color(230, 230, 230));
		bangNhanVien.setShowGrid(true);
		bangNhanVien.setIntercellSpacing(new Dimension(1, 1));
		bangNhanVien.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

		sorter = new TableRowSorter<>(moHinhBangNhanVien);
		bangNhanVien.setRowSorter(sorter);

		JTableHeader header = bangNhanVien.getTableHeader();
		header.setFont(new Font("Arial", Font.BOLD, 13));
		header.setBackground(new Color(80, 81, 219));
		header.setForeground(Color.WHITE);
		header.setPreferredSize(new Dimension(0, 45));
		header.setReorderingAllowed(false);

		// ----- WIDTH COLUMN -----
		int[] doRongCot = { 50, // checkbox
				130, // mã
				250, // tên
				120, // giới tính
				120, // ngày sinh
				150, // sđt
				200, // email
				600, // địa chỉ
				150, // cmnd/cccd
				50 // :
		};

		for (int i = 0; i < bangNhanVien.getColumnModel().getColumnCount(); i++) {
			TableColumn col = bangNhanVien.getColumnModel().getColumn(i);
			col.setPreferredWidth(doRongCot[i]);

			// cột 0 và cột ":" fix max width
			if (i == 0 || i == 9) {
				col.setMaxWidth(doRongCot[i]);
			}
		}

		// ----- RENDERER CHO CÁC CỘT KHÁC -----
		DefaultTableCellRenderer canGiua = new DefaultTableCellRenderer();
		canGiua.setHorizontalAlignment(JLabel.CENTER);

		// căn giữa 1 số cột
		bangNhanVien.getColumnModel().getColumn(1).setCellRenderer(canGiua); // mã
		bangNhanVien.getColumnModel().getColumn(3).setCellRenderer(canGiua); // giới tính
		bangNhanVien.getColumnModel().getColumn(4).setCellRenderer(canGiua); // ngày sinh
		bangNhanVien.getColumnModel().getColumn(5).setCellRenderer(canGiua); // sđt
		bangNhanVien.getColumnModel().getColumn(8).setCellRenderer(canGiua); // cmnd/cccd
		bangNhanVien.getColumnModel().getColumn(9).setCellRenderer(canGiua); // :

		// custom cell renderer chung cho padding và màu select
		DefaultTableCellRenderer cellRendererPadding = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {

				JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
						column);
				lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
				lbl.setOpaque(true);
				if (isSelected) {
					lbl.setBackground(new Color(232, 240, 254));
					lbl.setForeground(Color.BLACK);
				} else {
					lbl.setBackground(Color.WHITE);
					lbl.setForeground(Color.BLACK);
				}
				return lbl;
			}
		};

		// áp renderer padding cho tất cả cột text (trừ checkbox boolean)
		for (int i = 1; i < bangNhanVien.getColumnCount(); i++) {
			if (i != 0) {
				bangNhanVien.getColumnModel().getColumn(i).setCellRenderer(cellRendererPadding);
			}
		}

		// ===== HEADER CHECKBOX CHO CỘT 0 =====
		chkSelectAllHeader = new JCheckBox(); // sẽ hiển thị trong header
		chkSelectAllHeader.setHorizontalAlignment(SwingConstants.CENTER);
		chkSelectAllHeader.setOpaque(false); // nền trong suốt để lộ màu header tím

		bangNhanVien.getColumnModel().getColumn(0).setHeaderRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {

				JPanel panel = new JPanel(new java.awt.GridBagLayout());
				panel.setOpaque(true);
				panel.setBackground(new Color(80, 81, 219)); // cùng tím với header còn lại

				// đảm bảo checkbox không ăn nền trắng nhìn kỳ
				chkSelectAllHeader.setOpaque(false);
				chkSelectAllHeader.setForeground(Color.WHITE);

				panel.add(chkSelectAllHeader); // GridBagLayout mặc định là center cả ngang lẫn dọc

				return panel;
			}
		});

		// Renderer header mặc định (tím + trắng) cho các cột còn lại
		DefaultTableCellRenderer headerRendererText = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {

				JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
						column);
				lbl.setBackground(new Color(80, 81, 219));
				lbl.setForeground(Color.WHITE);
				lbl.setFont(new Font("Arial", Font.BOLD, 13));
				lbl.setHorizontalAlignment(JLabel.LEFT);
				lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
				return lbl;
			}
		};

		for (int i = 1; i < bangNhanVien.getColumnModel().getColumnCount(); i++) {
			bangNhanVien.getColumnModel().getColumn(i).setHeaderRenderer(headerRendererText);
		}

		// selection màu xanh nhạt
		bangNhanVien.setSelectionBackground(new Color(232, 240, 254));
		bangNhanVien.setSelectionForeground(Color.BLACK);

		JScrollPane cuonBang = new JScrollPane(bangNhanVien);
		cuonBang.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
		cuonBang.getViewport().setBackground(Color.WHITE);

		pnlBangNhanVien.add(cuonBang, BorderLayout.CENTER);
		// ====== FIX CLICK HEADER CHECKBOX KHÔNG NHẬN SỰ KIỆN ======
		JTableHeader headerTable = bangNhanVien.getTableHeader();
		headerTable.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				int col = bangNhanVien.columnAtPoint(e.getPoint());
				if (col == 0) { // cột checkbox
					boolean hienTai = chkSelectAllHeader.isSelected();
					chkSelectAllHeader.setSelected(!hienTai);

					// cập nhật tất cả dòng
					DefaultTableModel model = (DefaultTableModel) bangNhanVien.getModel();
					for (int i = 0; i < model.getRowCount(); i++) {
						model.setValueAt(!hienTai, i, 0);
					}

					// refresh header hiển thị
					headerTable.repaint();
				}
			}
		});

		return pnlBangNhanVien;

	}

	public boolean coDongDuocChon() {
		for (int i = 0; i < moHinhBangNhanVien.getRowCount(); i++) {
			Boolean isChecked = (Boolean) moHinhBangNhanVien.getValueAt(i, 0);
			if (isChecked != null && isChecked) {
				return true;
			}
		}
		return false;
	}

	public java.util.List<Integer> layDanhSachDongDuocChon() {
		java.util.List<Integer> danhSach = new java.util.ArrayList<>();
		for (int i = 0; i < moHinhBangNhanVien.getRowCount(); i++) {
			Boolean isChecked = (Boolean) moHinhBangNhanVien.getValueAt(i, 0);
			if (isChecked != null && isChecked) {
				danhSach.add(i);
			}
		}
		return danhSach;
	}

	public boolean tatCaDongDuocChon() {
		if (moHinhBangNhanVien.getRowCount() == 0) {
			return false;
		}
		for (int i = 0; i < moHinhBangNhanVien.getRowCount(); i++) {
			Boolean isChecked = (Boolean) moHinhBangNhanVien.getValueAt(i, 0);
			if (isChecked == null || !isChecked) {
				return false;
			}
		}
		return true;
	}

	// ======= Getter để Controller thao tác =======
	public JTable getBangNhanVien() {
		return bangNhanVien;
	}

	public DefaultTableModel getMoHinhBangNhanVien() {
		return moHinhBangNhanVien;
	}

	public TableRowSorter<DefaultTableModel> getSorter() {
		return sorter;
	}

	public JTextField getTxtTimKiem() {
		return txtTimKiem;
	}

	public JCheckBox getChkSelectAllHeader() {
		return chkSelectAllHeader;
	}

	public JButton getBtnXuatFile() {
		return btnXuatFile;
	}
}
