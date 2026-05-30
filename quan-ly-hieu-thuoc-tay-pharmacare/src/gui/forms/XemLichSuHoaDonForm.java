package gui.forms;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import com.toedter.calendar.JDateChooser;

public class XemLichSuHoaDonForm extends JPanel {
	private JTable tblHoaDon;
	private DefaultTableModel model;
	private JTextArea txtChiTiet;
	private JPanel pnlBottom;

	public XemLichSuHoaDonForm() {
		setSize(1100, 650);
		setLayout(new BorderLayout(10, 10));
		// panel tim kiem va bo loc
		JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 40, 10));

		// icon search
		ImageIcon iconSearch = new ImageIcon("icons/search");
		JLabel lblIcon = new JLabel(iconSearch);

		// panel tim kiem
		JTextField txtSearch = new JTextField("Nhập mã hóa đơn, khách hàng, nhân viên bán hàng");
		txtSearch.setColumns(40);
		txtSearch.setPreferredSize(new Dimension(700, 30));
		txtSearch.setForeground(Color.GRAY);
		txtSearch.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (txtSearch.getText().equals("Nhập mã hóa đơn, khách hàng, nhân viên bán hàng")) {
					txtSearch.setText("");
					txtSearch.setForeground(Color.BLACK); // khi nhập thì màu đen bình thường
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				if (txtSearch.getText().isEmpty()) {
					txtSearch.setForeground(Color.GRAY);
					txtSearch.setText("Nhập mã hóa đơn, khách hàng, nhân viên bán hàng");
				}
			}
		});

		// Tạo panel con chứa icon + ô tìm kiếm
		JPanel pnlSearchBox = new JPanel(new BorderLayout());
		pnlSearchBox.add(lblIcon, BorderLayout.WEST);
		pnlSearchBox.add(txtSearch, BorderLayout.CENTER);
		pnlSearchBox.setBorder(BorderFactory.createLineBorder(Color.GRAY));

		String[] trangThai = { "Đã thanh toán", "Chưa thanh toán" };
		JComboBox<String> cbTrangThai = new JComboBox<>(trangThai);

		JDateChooser txtDate = new JDateChooser();
		txtDate.setDateFormatString("dd/MM/yyyy");
		JButton btnAdd = new JButton("+ Tạo hóa đơn");
		btnAdd.setForeground(new Color(0, 153, 0));
		btnAdd.setFont(btnAdd.getFont().deriveFont(Font.BOLD));

		pnlTop.add(txtSearch);
		pnlTop.add(cbTrangThai);
		pnlTop.add(txtDate);
		pnlTop.add(btnAdd);

		add(pnlTop, BorderLayout.NORTH);

		// --- BẢNG DANH SÁCH HÓA ĐƠN ---
		JPanel pnlCenter = new JPanel(new BorderLayout());
		String[] colNames = { "Mã hóa đơn", "Khách hàng", "Số điện thoại", "Nhân viên bán hàng", "Ngày lập hóa đơn",
				"Giá trị phiếu", "Phương thức", "Trạng thái" };
		model = new DefaultTableModel(colNames, 0);
		tblHoaDon = new JTable(model);

		model.addRow(new Object[] { "HD012345678", "Võ Văn Chương", "0333222111", "Nguyễn Văn An", "11:30 24/12/2024",
				"145.000", "Tiền mặt", "Đã thanh toán" });
		model.addRow(new Object[] { "HD012345678", "Võ Văn Chương", "0333222111", "Nguyễn Văn An", "11:30 24/12/2024",
				"145.000", "Tiền mặt", "Đã thanh toán" });

		JTableHeader header = tblHoaDon.getTableHeader();
		header.setForeground(Color.BLUE);
		header.setFont(new Font("Segoe UI", Font.BOLD, 13));

		JScrollPane scroll = new JScrollPane(tblHoaDon);
		pnlCenter.add(scroll, BorderLayout.CENTER);

		// ===== THANH PHÂN TRANG =====
		JPanel pagerWrap = new JPanel(new BorderLayout());
		JPanel pager = new JPanel(new FlowLayout(FlowLayout.CENTER));

		pager.add(new JLabel("Số dòng/trang"));
		JComboBox<Integer> cbo = new JComboBox<>(new Integer[] { 10, 20, 30, 50, 100 });
		cbo.setSelectedItem(50);
		pager.add(cbo);
		pager.add(new JLabel("  1 - 1  "));
		pager.add(new JButton("⏮"));
		pager.add(new JButton("◀"));
		pager.add(new JButton("▶"));
		pager.add(new JButton("⏭"));

		pagerWrap.add(pager);
		pnlCenter.add(pagerWrap, BorderLayout.SOUTH);

		add(pnlCenter, BorderLayout.CENTER);

		// --- PANEL CHI TIẾT HÓA ĐƠN ---
		pnlBottom = new JPanel();
		pnlBottom.setLayout(new BorderLayout());
		pnlBottom.setBorder(BorderFactory.createTitledBorder("Chi tiết hóa đơn"));

		// Thông tin hóa đơn
		JPanel pnlInfo = new JPanel(new GridLayout(3, 2, 10, 5));
		pnlInfo.add(new JLabel("Số HĐ: HD012345"));
		pnlInfo.add(new JLabel("Khách hàng: Võ Văn Chương"));
		pnlInfo.add(new JLabel("Ngày: 11:30 24/12/2024"));
		pnlInfo.add(new JLabel("NV bán hàng: 012345 - Nguyễn Văn An"));
		pnlInfo.add(new JLabel("SĐT: 0333222111"));
		pnlInfo.add(new JLabel("Trạng thái: Đã thanh toán"));
		pnlBottom.add(pnlInfo, BorderLayout.NORTH);

		// Bảng chi tiết sản phẩm
		String[] colChiTiet = { "Tên thuốc", "DVT", "SL", "Đơn giá", "Thành tiền" };
		DefaultTableModel modelCT = new DefaultTableModel(colChiTiet, 0);
		JTable tblChiTiet = new JTable(modelCT);
		modelCT.addRow(new Object[] { "Vitamin 3B", "Hộp", "20", "100.000", "2.000.000" });
		JScrollPane scrollCT = new JScrollPane(tblChiTiet);
		pnlBottom.add(scrollCT, BorderLayout.CENTER);

		// Tổng tiền
		JPanel pnlTotal = new JPanel(new GridLayout(4, 2));
		pnlTotal.add(new JLabel("Thành tiền:"));
		pnlTotal.add(new JLabel("2.000.000"));
		pnlTotal.add(new JLabel("Giảm giá:"));
		pnlTotal.add(new JLabel("0"));
		pnlTotal.add(new JLabel("Thuế VAT:"));
		pnlTotal.add(new JLabel("0"));
		pnlTotal.add(new JLabel("Tổng thanh toán:"));
		pnlTotal.add(new JLabel("2.000.000"));
		pnlBottom.add(pnlTotal, BorderLayout.SOUTH);

		// Nút chức năng
		JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton btnIn = new JButton("In hóa đơn");
		JButton btnThoat = new JButton("Thoát");
		pnlButtons.add(btnIn);
		pnlButtons.add(btnThoat);
		pnlBottom.add(pnlButtons, BorderLayout.PAGE_END);

		// Ban đầu ẩn panel chi tiết
		pnlBottom.setVisible(false);
		add(pnlBottom, BorderLayout.SOUTH);

		// ===== SỰ KIỆN =====
		btnAdd.addActionListener(e -> {
			int selectedRow = tblHoaDon.getSelectedRow();
			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn trong bảng trước khi tạo!", "Thông báo",
						JOptionPane.WARNING_MESSAGE);
			} else {
				// Lấy dữ liệu từ dòng được chọn
				String maHD = (String) model.getValueAt(selectedRow, 0);
				String khachHang = (String) model.getValueAt(selectedRow, 1);
				String soDienThoai = (String) model.getValueAt(selectedRow, 2);
				String nhanVien = (String) model.getValueAt(selectedRow, 3);
				String ngayLap = (String) model.getValueAt(selectedRow, 4);
				String giaTri = (String) model.getValueAt(selectedRow, 5);
				String phuongThuc = (String) model.getValueAt(selectedRow, 6);

				// Mở form chi tiết hóa đơn và truyền dữ liệu
				HoaDonChiTietForm form = new HoaDonChiTietForm();
				form.setVisible(true);
			}
		});

		btnThoat.addActionListener(e -> {
			pnlBottom.setVisible(false);
			revalidate();
			repaint();
		});
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			javax.swing.JFrame frame = new javax.swing.JFrame("Xem Lịch Sử Hóa Đơn");
			frame.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
			frame.add(new XemLichSuHoaDonForm());
			frame.pack();
			frame.setSize(500, 700);
			frame.setLocationRelativeTo(null);
			frame.setVisible(true);
		});
	}
}
