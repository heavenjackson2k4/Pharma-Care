package gui.forms;

import controller.TimKiemNhaCungCapController;
import utils.MauGiaoDien;
import utils.TaiIconSVG;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TimKiemNhaCungCapForm extends JPanel {
	private static final long serialVersionUID = 1L;

	// ===== Các thành phần giao diện =====
	private JTable tblNhaCungCap;
	private DefaultTableModel modelBangNCC;
	private TableRowSorter<DefaultTableModel> sorter;

	private JTextField txtTimKiem;
	private JButton btnXuatFile;

	// Checkbox "chọn tất cả" nằm ở header cột 0
	private JCheckBox chkChonTatCaHeader;

	// Controller
	private TimKiemNhaCungCapController controller;

	public TimKiemNhaCungCapForm() {
		khoiTaoGiaoDien();
		controller = new TimKiemNhaCungCapController(this);
	}

	private void khoiTaoGiaoDien() {
		setLayout(new BorderLayout(10, 10));
		setBackground(new Color(249, 250, 251));
		setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
		setPreferredSize(new Dimension(1920, 1080));

		JPanel pnlGoc = new JPanel();
		pnlGoc.setLayout(new BoxLayout(pnlGoc, BoxLayout.Y_AXIS));
		pnlGoc.setBackground(new Color(249, 250, 251));

		pnlGoc.add(taoThanhTimKiem());
		pnlGoc.add(taoBangNhaCungCap());

		add(pnlGoc, BorderLayout.CENTER);
	}

	// ================== Thanh tìm kiếm và các nút chức năng ==================
	private JPanel taoThanhTimKiem() {
		JPanel pnlTimKiem = new JPanel(new BorderLayout());
		pnlTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlTimKiem.setPreferredSize(new Dimension(1780, 70));
		pnlTimKiem.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN),
				new EmptyBorder(10, 0, 10, 0)));

		// Bên trái: Panel chứa ô tìm kiếm với nút tìm kiếm bên trong
		JPanel pnlOTimKiem = new JPanel(new BorderLayout());
		pnlOTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlOTimKiem.setPreferredSize(new Dimension(1000, 40));
		pnlOTimKiem.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN));

		txtTimKiem = new JTextField();
		txtTimKiem.setText("Tìm kiếm theo mã, tên, SĐT, MST, email, địa chỉ...");
		txtTimKiem.setForeground(Color.GRAY);
		txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtTimKiem.setBorder(new EmptyBorder(5, 10, 5, 5));

		JButton btnTimKiem = new JButton(
				TaiIconSVG.taiIconSVG("/icons/tim_kiem.svg", 20, 20, MauGiaoDien.MAU_CHU_CHINH));
		btnTimKiem.setPreferredSize(new Dimension(40, 40));
		btnTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btnTimKiem.setBorder(null);
		btnTimKiem.setFocusPainted(false);
		btnTimKiem.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnTimKiem.setContentAreaFilled(false);

		pnlOTimKiem.add(txtTimKiem, BorderLayout.CENTER);
		pnlOTimKiem.add(btnTimKiem, BorderLayout.EAST);

		JPanel pnlTrai = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		pnlTrai.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlTrai.add(pnlOTimKiem);

		// Bên phải: chỉ còn nút xuất file
		JPanel pnlPhai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
		pnlPhai.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		btnXuatFile = taoNutChucNang("Xuất file", "/icons/xuat_file.svg", MauGiaoDien.MAU_NEN_TRANG,
				MauGiaoDien.MAU_VIEN, MauGiaoDien.MAU_HOVER, MauGiaoDien.MAU_CHON);

		pnlPhai.add(btnXuatFile);

		pnlTimKiem.add(pnlTrai, BorderLayout.WEST);
		pnlTimKiem.add(pnlPhai, BorderLayout.EAST);

		return pnlTimKiem;
	}

	// Tạo nút chức năng với icon SVG
	private JButton taoNutChucNang(String text, String svgPath, Color mauNen, Color mauVien, Color mauHover,
			Color mauChon) {
		Color mauMacDinh = new Color(124, 129, 139);

		JButton btn = new JButton(text, TaiIconSVG.taiIconSVG(svgPath, 20, 20, mauMacDinh));

		btn.setPreferredSize(new Dimension(120, 40));
		btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		btn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(mauVien),
				new EmptyBorder(5, 10, 5, 10)));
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
				btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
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

	// ================== Bảng nhà cung cấp ==================
	private JPanel taoBangNhaCungCap() {
		JPanel pnlBang = new JPanel(new BorderLayout());
		pnlBang.setBackground(Color.WHITE);
		pnlBang.setPreferredSize(new Dimension(1780, 900));
		pnlBang.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)),
				new EmptyBorder(10, 10, 10, 10)));

		String[] tieuDeCot = { "", "Mã NCC", "Tên nhà cung cấp", "Số điện thoại", "Mã số thuế", "Email", "Địa chỉ" };

		modelBangNCC = new DefaultTableModel(tieuDeCot, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return column == 0;
			}

			@Override
			public Class<?> getColumnClass(int columnIndex) {
				if (columnIndex == 0)
					return Boolean.class;
				return String.class;
			}
		};

		tblNhaCungCap = new JTable(modelBangNCC);
		tblNhaCungCap.setRowHeight(50);
		tblNhaCungCap.setFont(new Font("Arial", Font.PLAIN, 13));
		tblNhaCungCap.setGridColor(new Color(230, 230, 230));
		tblNhaCungCap.setShowGrid(true);
		tblNhaCungCap.setIntercellSpacing(new Dimension(1, 1));
		tblNhaCungCap.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

		sorter = new TableRowSorter<>(modelBangNCC);
		tblNhaCungCap.setRowSorter(sorter);

		JTableHeader header = tblNhaCungCap.getTableHeader();
		header.setFont(new Font("Arial", Font.BOLD, 13));
		header.setBackground(new Color(80, 81, 219));
		header.setForeground(Color.WHITE);
		header.setPreferredSize(new Dimension(0, 45));
		header.setReorderingAllowed(false);

		// Thiết lập độ rộng cột
		TableColumnModel colModel = tblNhaCungCap.getColumnModel();

		colModel.getColumn(0).setPreferredWidth(50);
		colModel.getColumn(0).setMaxWidth(50);
		colModel.getColumn(0).setMinWidth(50);

		colModel.getColumn(1).setPreferredWidth(120);
		colModel.getColumn(2).setPreferredWidth(300);
		colModel.getColumn(3).setPreferredWidth(140);
		colModel.getColumn(4).setPreferredWidth(140);
		colModel.getColumn(5).setPreferredWidth(220);
		colModel.getColumn(6).setPreferredWidth(800);

		// Căn giữa các cột
		DefaultTableCellRenderer rendererCanGiua = new DefaultTableCellRenderer();
		rendererCanGiua.setHorizontalAlignment(JLabel.CENTER);

		colModel.getColumn(1).setCellRenderer(rendererCanGiua);
		colModel.getColumn(3).setCellRenderer(rendererCanGiua);
		colModel.getColumn(4).setCellRenderer(rendererCanGiua);

		// Renderer padding và màu chọn
		DefaultTableCellRenderer rendererPadding = new DefaultTableCellRenderer() {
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

		// Thêm sự kiện click dòng để check checkbox
		tblNhaCungCap.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int row = tblNhaCungCap.rowAtPoint(e.getPoint());
				int col = tblNhaCungCap.columnAtPoint(e.getPoint());

				if (row >= 0 && col != 0) { // Nếu click không phải cột checkbox
					int modelRow = tblNhaCungCap.convertRowIndexToModel(row);
					Boolean currentValue = (Boolean) modelBangNCC.getValueAt(modelRow, 0);
					modelBangNCC.setValueAt(!currentValue, modelRow, 0);
				}
			}
		});

		for (int i = 1; i < colModel.getColumnCount(); i++) {
			colModel.getColumn(i).setCellRenderer(rendererPadding);
		}

		// Checkbox "chọn tất cả" ở header cột 0
		chkChonTatCaHeader = new JCheckBox();
		chkChonTatCaHeader.setHorizontalAlignment(SwingConstants.CENTER);
		chkChonTatCaHeader.setOpaque(false);

		colModel.getColumn(0).setHeaderRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {

				JPanel panel = new JPanel(new GridBagLayout());
				panel.setOpaque(true);
				panel.setBackground(new Color(80, 81, 219));

				chkChonTatCaHeader.setOpaque(false);
				chkChonTatCaHeader.setForeground(Color.WHITE);

				panel.add(chkChonTatCaHeader);
				return panel;
			}
		});

		// Renderer header text cho các cột còn lại
		DefaultTableCellRenderer rendererHeaderText = new DefaultTableCellRenderer() {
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
		for (int i = 1; i < colModel.getColumnCount(); i++) {
			colModel.getColumn(i).setHeaderRenderer(rendererHeaderText);
		}

		// Màu chọn dòng
		tblNhaCungCap.setSelectionBackground(new Color(232, 240, 254));
		tblNhaCungCap.setSelectionForeground(Color.BLACK);

		JScrollPane scrBang = new JScrollPane(tblNhaCungCap);
		scrBang.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
		scrBang.getViewport().setBackground(Color.WHITE);

		pnlBang.add(scrBang, BorderLayout.CENTER);

		// ===== Lắng nghe click trên header để chọn tất cả =====
		JTableHeader headerTable = tblNhaCungCap.getTableHeader();
		headerTable.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int col = tblNhaCungCap.columnAtPoint(e.getPoint());
				if (col == 0) {
					boolean hienTai = chkChonTatCaHeader.isSelected();
					boolean moi = !hienTai;
					chkChonTatCaHeader.setSelected(moi);

					DefaultTableModel model = (DefaultTableModel) tblNhaCungCap.getModel();
					for (int i = 0; i < model.getRowCount(); i++) {
						model.setValueAt(moi, i, 0);
					}
					headerTable.repaint();
				}
			}
		});

		return pnlBang;
	}

	// ===== Getters cho Controller =====
	public JTable getTblNhaCungCap() {
		return tblNhaCungCap;
	}

	public DefaultTableModel getModelBangNCC() {
		return modelBangNCC;
	}

	public TableRowSorter<DefaultTableModel> getSorter() {
		return sorter;
	}

	public JTextField getTxtTimKiem() {
		return txtTimKiem;
	}

	public JCheckBox getChkChonTatCaHeader() {
		return chkChonTatCaHeader;
	}

	public JButton getBtnXuatFile() {
		return btnXuatFile;
	}
}