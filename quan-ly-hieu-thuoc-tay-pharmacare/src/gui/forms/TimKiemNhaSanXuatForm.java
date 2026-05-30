package gui.forms;

import controller.TimKiemNhaSanXuatController;
import utils.MauGiaoDien;
import utils.TaiIconSVG;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TimKiemNhaSanXuatForm extends JPanel {
	private static final long serialVersionUID = 1L;

	// ===== UI components =====
	private JTable bangNSX;
	private DefaultTableModel moHinhBangNSX;
	private TableRowSorter<DefaultTableModel> sorter;

	private JTextField txtTimKiem;
	private JButton btnXuatFile;

	// checkbox "chọn tất cả" nằm ở header cột 0
	private JCheckBox chkSelectAllHeader;

	// Controller
	private TimKiemNhaSanXuatController controller;

	public TimKiemNhaSanXuatForm() {
		khoiTaoUI();
		controller = new TimKiemNhaSanXuatController(this);
	}

	private void khoiTaoUI() {
		setLayout(new BorderLayout(10, 10));
		setBackground(new Color(249, 250, 251));
		setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
		setPreferredSize(new Dimension(1920, 1080));

		JPanel root = new JPanel();
		root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
		root.setBackground(new Color(249, 250, 251));

		root.add(taoThanhTimKiem());
		root.add(taoBangNSX());

		add(root, BorderLayout.CENTER);
	}

	// ================== Thanh tìm kiếm ==================
	private JPanel taoThanhTimKiem() {
	    JPanel pnl = new JPanel(new BorderLayout());
	    pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
	    pnl.setPreferredSize(new Dimension(1780, 70));
	    pnl.setBorder(BorderFactory.createCompoundBorder(
	            BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN),
	            new EmptyBorder(10, 20, 10, 20)));

	    JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
	    left.setBackground(MauGiaoDien.MAU_NEN_TRANG);

	    JLabel lblIconSearch = new JLabel(
	            TaiIconSVG.taiIconSVG("/icons/tim_kiem.svg", 20, 20, MauGiaoDien.MAU_CHU_CHINH));

	    txtTimKiem = new JTextField("Nhập mã, tên, số điện thoại, quốc gia hoặc địa chỉ...");
	    txtTimKiem.setPreferredSize(new Dimension(500, 35));
	    txtTimKiem.setForeground(Color.GRAY);
	    txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
	    txtTimKiem.setBorder(BorderFactory.createCompoundBorder(
	            BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN),
	            new EmptyBorder(5, 8, 5, 8)));

	    left.add(lblIconSearch);
	    left.add(txtTimKiem);

	    JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
	    right.setBackground(MauGiaoDien.MAU_NEN_TRANG);

	    btnXuatFile = taoNutSVG("Xuất file", "/icons/xuat_file.svg", 
	            MauGiaoDien.MAU_NEN_TRANG, MauGiaoDien.MAU_VIEN,
	            MauGiaoDien.MAU_HOVER, MauGiaoDien.MAU_CHON);

	    right.add(btnXuatFile);

	    pnl.add(left, BorderLayout.WEST);
	    pnl.add(right, BorderLayout.EAST);

	    return pnl;
	}

	// ====== Nút SVG ======
	private JButton taoNutSVG(String text, String svgPath, Color mauNen, Color mauVien, Color mauHover, Color mauChon) {
		JButton btn = new JButton(text, TaiIconSVG.taiIconSVG(svgPath, 20, 20, MauGiaoDien.MAU_CHINH));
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

	// ================== BẢNG NHÀ SẢN XUẤT ==================
	private JPanel taoBangNSX() {
		JPanel pnlBang = new JPanel(new BorderLayout());
		pnlBang.setBackground(Color.WHITE);
		pnlBang.setPreferredSize(new Dimension(1780, 650));
		pnlBang.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)),
				new EmptyBorder(10, 10, 10, 10)));

		// Cấu trúc cột:
		// 0: checkbox
		// 1: Mã NSX
		// 2: Tên nhà sản xuất
		// 3: Số điện thoại
		// 4: Quốc gia
		// 5: Địa chỉ
		// 6: ":" (action)
		String[] tieuDeCot = { "", "Mã NSX", "Tên nhà sản xuất", "Số điện thoại", "Quốc gia", "Địa chỉ"};

		moHinhBangNSX = new DefaultTableModel(tieuDeCot, 0) {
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

		bangNSX = new JTable(moHinhBangNSX);
		bangNSX.setRowHeight(50);
		bangNSX.setFont(new Font("Arial", Font.PLAIN, 13));
		bangNSX.setGridColor(new Color(230, 230, 230));
		bangNSX.setShowGrid(true);
		bangNSX.setIntercellSpacing(new Dimension(1, 1));
		bangNSX.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		bangNSX.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		sorter = new TableRowSorter<>(moHinhBangNSX);
		bangNSX.setRowSorter(sorter);

		JTableHeader header = bangNSX.getTableHeader();
		header.setFont(new Font("Arial", Font.BOLD, 13));
		header.setBackground(new Color(80, 81, 219));
		header.setForeground(Color.WHITE);
		header.setPreferredSize(new Dimension(0, 45));
		header.setReorderingAllowed(false);

		int[] doRongCot = { 50, 120, 250, 150, 200, 400};
	    TableColumnModel colModel = bangNSX.getColumnModel();
	    for (int i = 0; i < doRongCot.length; i++) {
	        TableColumn col = colModel.getColumn(i);
	        col.setPreferredWidth(doRongCot[i]);
	        if (i == 0) {
	            col.setMaxWidth(50); // Chỉ cố định cột checkbox
	        }
	    }

		// Renderer căn giữa cho cột
		DefaultTableCellRenderer canGiua = new DefaultTableCellRenderer();
		canGiua.setHorizontalAlignment(JLabel.CENTER);
		colModel.getColumn(1).setCellRenderer(canGiua); // mã NSX
		colModel.getColumn(3).setCellRenderer(canGiua); // sđt
		colModel.getColumn(4).setCellRenderer(canGiua); // quốc gia

		// Renderer padding
	    DefaultTableCellRenderer cellRendererPadding = new DefaultTableCellRenderer() {
	        private static final long serialVersionUID = 1L;

	        @Override
	        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
	                boolean hasFocus, int row, int column) {
	            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
	                    column);
	            lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
	            lbl.setOpaque(true);
	            lbl.setBackground(isSelected ? new Color(232, 240, 254) : Color.WHITE);
	            lbl.setForeground(Color.BLACK);
	            return lbl;
	        }
	    };
	    for (int i = 1; i < colModel.getColumnCount(); i++) {
	        colModel.getColumn(i).setCellRenderer(cellRendererPadding);
	    }

	    // Header checkbox "chọn tất cả"
	    chkSelectAllHeader = new JCheckBox();
	    chkSelectAllHeader.setHorizontalAlignment(SwingConstants.CENTER);
	    chkSelectAllHeader.setOpaque(false);

	    colModel.getColumn(0).setHeaderRenderer(new DefaultTableCellRenderer() {
	        private static final long serialVersionUID = 1L;

	        @Override
	        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
	                boolean hasFocus, int row, int column) {
	            JPanel panel = new JPanel(new GridBagLayout());
	            panel.setOpaque(true);
	            panel.setBackground(new Color(80, 81, 219));
	            chkSelectAllHeader.setOpaque(false);
	            chkSelectAllHeader.setForeground(Color.WHITE);
	            panel.add(chkSelectAllHeader);
	            return panel;
	        }
	    });

	    // Header text renderer
	    DefaultTableCellRenderer headerTextRenderer = new DefaultTableCellRenderer() {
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
	        colModel.getColumn(i).setHeaderRenderer(headerTextRenderer);
	    }

	    // selection màu riêng
	    bangNSX.setSelectionBackground(new Color(232, 240, 254));
	    bangNSX.setSelectionForeground(Color.BLACK);

	    JScrollPane cuonBang = new JScrollPane(bangNSX);
	    cuonBang.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
	    cuonBang.getViewport().setBackground(Color.WHITE);

	    // Lắng nghe click header chọn tất cả
	    JTableHeader headerTable = bangNSX.getTableHeader();
	    headerTable.addMouseListener(new MouseAdapter() {
	        @Override
	        public void mouseClicked(MouseEvent e) {
	            int col = bangNSX.columnAtPoint(e.getPoint());
	            if (col == 0) {
	                boolean hienTai = chkSelectAllHeader.isSelected();
	                boolean moi = !hienTai;
	                chkSelectAllHeader.setSelected(moi);
	                DefaultTableModel model = (DefaultTableModel) bangNSX.getModel();
	                for (int i = 0; i < model.getRowCount(); i++) {
	                    model.setValueAt(moi, i, 0);
	                }
	                headerTable.repaint();
	                bangNSX.repaint(); // Thêm repaint để cập nhật màu
	            }
	        }
	    });

	    // Sự kiện click dòng
	    bangNSX.addMouseListener(new MouseAdapter() {
	        private int pressedRow = -1;
	        private int pressedCol = -1;
	        
	        @Override
	        public void mousePressed(MouseEvent e) {
	            pressedRow = bangNSX.rowAtPoint(e.getPoint());
	            pressedCol = bangNSX.columnAtPoint(e.getPoint());
	            
	            if (pressedRow >= 0) {
	                bangNSX.setRowSelectionInterval(pressedRow, pressedRow);
	            }
	        }
	        
	        @Override
	        public void mouseReleased(MouseEvent e) {
	            int releasedRow = bangNSX.rowAtPoint(e.getPoint());
	            int releasedCol = bangNSX.columnAtPoint(e.getPoint());
	            
	            if (pressedRow >= 0 && releasedRow == pressedRow && 
	                pressedCol > 0 && releasedCol == pressedCol) {
	                
	                Boolean currentValue = (Boolean) bangNSX.getValueAt(releasedRow, 0);
	                boolean newValue = (currentValue == null || !currentValue);
	                bangNSX.setValueAt(newValue, releasedRow, 0);
	                
	                SwingUtilities.invokeLater(() -> {
	                    capNhatTrangThaiCheckboxHeader();
	                    bangNSX.repaint(); // Cập nhật màu sau khi tick
	                });
	            }
	            
	            pressedRow = -1;
	            pressedCol = -1;
	        }
	    });

	    pnlBang.add(cuonBang, BorderLayout.CENTER);
	    return pnlBang;
	}
	
	private void capNhatTrangThaiCheckboxHeader() {
	    DefaultTableModel model = (DefaultTableModel) bangNSX.getModel();
	    boolean tatCaDeuChon = true;
	    
	    for (int i = 0; i < model.getRowCount(); i++) {
	        Boolean value = (Boolean) model.getValueAt(i, 0);
	        if (value == null || !value) {
	            tatCaDeuChon = false;
	            break;
	        }
	    }
	    
	    chkSelectAllHeader.setSelected(tatCaDeuChon);
	    bangNSX.getTableHeader().repaint();
	}

	// ===== getters cho Controller =====
	public JTable getBangNSX() {
		return bangNSX;
	}

	public DefaultTableModel getMoHinhBangNSX() {
		return moHinhBangNSX;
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