package gui.forms;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class HoaDonChiTietForm extends JFrame {

	public HoaDonChiTietForm() {
		setTitle("Chi tiết hóa đơn");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setSize(900, 700);
		setLocationRelativeTo(null);

		// ===== Panel chính =====
		JPanel panelMain = new JPanel(new BorderLayout(10, 10));
		panelMain.setBorder(new EmptyBorder(10, 10, 10, 10));
		add(panelMain);

		// ===== Phần trên: tiêu đề =====
		JPanel topPanel = new JPanel(new BorderLayout());
		topPanel.setBackground(Color.WHITE);

		// --- Tiêu đề ---
		JPanel titlePanel = new JPanel(new GridLayout(2, 1));
		titlePanel.setBackground(Color.WHITE);
		JLabel lblTitle = new JLabel("HÓA ĐƠN", SwingConstants.CENTER);
		lblTitle.setFont(new Font("Arial", Font.BOLD, 20));

		JLabel lblMaHD = new JLabel("Số: HD012345", SwingConstants.CENTER);
		lblMaHD.setFont(new Font("Arial", Font.PLAIN, 14));

		titlePanel.add(lblTitle);
		titlePanel.add(lblMaHD);
		topPanel.add(titlePanel, BorderLayout.NORTH);

		// --- Thông tin hóa đơn ---
		JPanel pnlInfo = new JPanel(new GridLayout(2, 2, 40, 5));
		pnlInfo.setBackground(Color.WHITE);
		pnlInfo.setBorder(new EmptyBorder(10, 0, 10, 0));

		JLabel lblNgay = new JLabel("Ngày: 11:30 24/12/2024");
		pnlInfo.add(lblNgay);

		JLabel lblKhachHang = new JLabel("Khách hàng: 000002 - Võ Văn Chương");
		pnlInfo.add(lblKhachHang);

		JLabel lblNV = new JLabel("NV bán hàng: 012345 - Nguyễn Văn An");
		pnlInfo.add(lblNV);

		JLabel lblsdt = new JLabel("Số điện thoại: 0333222111");
		pnlInfo.add(lblsdt);
		topPanel.add(pnlInfo, BorderLayout.SOUTH);
		panelMain.add(topPanel, BorderLayout.NORTH);

		// --- Bảng chi tiết ---
		String[] colNames = { "Tên thuốc", "DVT", "SL", "Đơn giá", "Thành tiền" };
		DefaultTableModel model = new DefaultTableModel(colNames, 0);
		model.addRow(new Object[] { "Vitamin 3B", "Hộp", "20", "100.000", "2.000.000" });
		model.addRow(new Object[] { "Paracetamol", "Vỉ", "10", "50.000", "500.000" });
		model.addRow(new Object[] { "Panadol Extra", "Hộp", "5", "120.000", "600.000" });

		JTable table = new JTable(model);
		table.setRowHeight(28);
		table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		table.setGridColor(Color.LIGHT_GRAY);
		table.setShowHorizontalLines(true);
		table.setShowVerticalLines(false);

		JTableHeader header = table.getTableHeader();
		header.setBackground(new Color(60, 90, 200));
		header.setForeground(Color.GREEN);
		header.setFont(new Font("Segoe UI", Font.BOLD, 13));

		DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
		centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
		for (int i = 1; i < table.getColumnCount(); i++)
			table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);

		JScrollPane scroll = new JScrollPane(table);
		panelMain.add(scroll, BorderLayout.CENTER);

		// --- Ghi chú ---
		JLabel lblNote = new JLabel("Ghi chú: Ngày 1 viên sau ăn");
		lblNote.setFont(new Font("Segoe UI", Font.ITALIC, 12));
		lblNote.setBorder(new EmptyBorder(5, 5, 5, 5));
		panelMain.add(lblNote, BorderLayout.AFTER_LAST_LINE);

		// --- Tổng tiền ---
		JPanel pnlTotal = new JPanel(new GridLayout(5, 2, 10, 5));
		pnlTotal.setBackground(Color.WHITE);
		pnlTotal.setBorder(new EmptyBorder(10, 300, 10, 30));

		pnlTotal.add(new JLabel("Thành tiền:"));
		pnlTotal.add(new JLabel("2.000.000", SwingConstants.RIGHT));

		pnlTotal.add(new JLabel("Giảm giá:"));
		pnlTotal.add(new JLabel("0", SwingConstants.RIGHT));

		pnlTotal.add(new JLabel("Thuế VAT:"));
		pnlTotal.add(new JLabel("0", SwingConstants.RIGHT));

		JLabel lblTong = new JLabel("Tổng thanh toán:");
		lblTong.setFont(new Font("Segoe UI", Font.BOLD, 13));
		JLabel lblTongTien = new JLabel("2.000.000", SwingConstants.RIGHT);
		lblTongTien.setFont(new Font("Segoe UI", Font.BOLD, 13));
		pnlTotal.add(lblTong);
		pnlTotal.add(lblTongTien);

		pnlTotal.add(new JLabel("Tiền mặt:"));
		pnlTotal.add(new JLabel("2.000.000", SwingConstants.RIGHT));

		// --- Nút chức năng ---
		JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
		pnlButtons.setBackground(Color.WHITE);

		JButton btnIn = new JButton("In hóa đơn");
		btnIn.setBackground(new Color(100, 100, 255));
		btnIn.setForeground(Color.GREEN);
		btnIn.setFocusPainted(false);
		btnIn.setFont(new Font("Segoe UI", Font.BOLD, 13));

		JButton btnThoat = new JButton("Thoát");
		btnThoat.setFocusPainted(false);
		btnThoat.addActionListener(e -> dispose());

		pnlButtons.add(btnIn);
		pnlButtons.add(btnThoat);

		// Gộp phần tổng tiền + nút
		JPanel pnlBottom = new JPanel(new BorderLayout());
		pnlBottom.setBackground(Color.WHITE);
		pnlBottom.add(pnlTotal, BorderLayout.CENTER);
		pnlBottom.add(pnlButtons, BorderLayout.SOUTH);

		add(pnlBottom, BorderLayout.SOUTH);
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new HoaDonChiTietForm().setVisible(true));
	}
}