package gui.forms;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import com.toedter.calendar.JDateChooser;

import controller.ThongKeThuocController;
import utils.MauGiaoDien;

public class ThongKeThuocForm extends JPanel {
	private static final long serialVersionUID = 1L;

	// Controls
	private JComboBox<String> cmbXepHang;
	private JPanel pnlThoiGian;
	private JComboBox<String> cmbNhomThuoc;
	private JPanel pnlNhomThuoc; 
	private JDateChooser dtcTuNgay;
	private JDateChooser dtcDenNgay;
	private ChartPanel pnlBieuDo;
	private JPanel pnlBoLoc;

	// Đưa panel chứa xếp hạng ra ngoài để điều khiển ẩn hiện
	private JPanel pnlXepHang;

	private String tabHienTai = "Thuốc bán chạy";
	private ThongKeThuocController controller;

	public ThongKeThuocForm() {
		setLayout(new BorderLayout(10, 10));
		setBackground(MauGiaoDien.MAU_NEN_TRANG);
		setPreferredSize(new Dimension(1000, 650));

		controller = new ThongKeThuocController();

		JPanel pnlTab = taoPanelTab();
		pnlBoLoc = taoPanelBoLoc();
		pnlBieuDo = taoPanelBieuDo();

		JPanel pnlTop = new JPanel();
		pnlTop.setLayout(new BoxLayout(pnlTop, BoxLayout.Y_AXIS));
		pnlTop.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlTop.add(Box.createVerticalStrut(5));
		pnlTop.add(pnlTab);
		pnlTop.add(Box.createVerticalStrut(5));
		pnlTop.add(pnlBoLoc);

		add(pnlTop, BorderLayout.NORTH);
		add(pnlBieuDo, BorderLayout.CENTER);

		capNhatBieuDo();
	}

	private JPanel taoPanelTab() {
		JPanel pnlTab = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		pnlTab.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		String[] danhSachTab = { "Thuốc bán chạy", "Thuốc bán chậm", "Thuốc đã hết hạn", "Thuốc sắp hết hạn" };

		for (String tab : danhSachTab) {
			JButton btnTab = new JButton(tab);
			btnTab.setFocusPainted(false);
			btnTab.setBorderPainted(false);
			btnTab.setContentAreaFilled(false);
			btnTab.setForeground(tab.equals(tabHienTai) ? Color.BLUE : Color.GRAY);
			btnTab.setFont(new Font("Segoe UI", tab.equals(tabHienTai) ? Font.BOLD : Font.PLAIN, 13));

			btnTab.addActionListener(e -> {
				tabHienTai = tab;

				// Ẩn/Hiện panel xếp hạng và thời gian dựa trên tab
				if (tabHienTai.equals("Thuốc đã hết hạn") || tabHienTai.equals("Thuốc sắp hết hạn")) {
					pnlXepHang.setVisible(false);
					pnlThoiGian.setVisible(false);
					pnlNhomThuoc.setVisible(false);
				} else {
					pnlXepHang.setVisible(true);
					pnlThoiGian.setVisible(true);
					pnlNhomThuoc.setVisible(true);
				}
				
				if (tabHienTai.equals("Thuốc đã hết hạn") || tabHienTai.equals("Thuốc sắp hết hạn")) {
				    pnlBoLoc.setVisible(false);
				} else {
				    pnlBoLoc.setVisible(true);
				}

				for (int i = 0; i < pnlTab.getComponentCount(); i++) {
					JButton btn = (JButton) pnlTab.getComponent(i);
					boolean daChon = btn.getText().equals(tabHienTai);
					btn.setForeground(daChon ? Color.BLUE : Color.GRAY);
					btn.setFont(new Font("Segoe UI", daChon ? Font.BOLD : Font.PLAIN, 13));
				}
				capNhatBieuDo();
			});

			pnlTab.add(btnTab);
		}
		return pnlTab;
	}

	private JPanel taoPanelBoLoc() {
		JPanel pnlBoLoc = new JPanel(new BorderLayout(0, 10));
		pnlBoLoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlBoLoc.setBorder(new CompoundBorder(new TitledBorder("Bộ lọc thống kê"), new EmptyBorder(10, 10, 10, 10)));

		JPanel pnlLoc = new JPanel(new GridLayout(1, 3, 20, 10));
		pnlLoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Gán vào biến instance pnlXepHang
		pnlXepHang = new JPanel(new BorderLayout(5, 5));
		pnlXepHang.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		JLabel lblXepHang = new JLabel("Xếp hạng:");
		cmbXepHang = new JComboBox<>(new String[] { "Top 5", "Top 10", "Top 20" });
		cmbXepHang.setSelectedIndex(0);
		pnlXepHang.add(lblXepHang, BorderLayout.NORTH);
		pnlXepHang.add(cmbXepHang, BorderLayout.CENTER);

		// Nhóm thuốc
		pnlNhomThuoc = new JPanel(new BorderLayout(5, 5));
		pnlNhomThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		JLabel lblNhomThuoc = new JLabel("Nhóm thuốc:");
		List<String> danhSachNhomThuoc = controller.layDanhSachTenNhomThuoc();
		cmbNhomThuoc = new JComboBox<>(danhSachNhomThuoc.toArray(new String[0]));
		pnlNhomThuoc.add(lblNhomThuoc, BorderLayout.NORTH);
		pnlNhomThuoc.add(cmbNhomThuoc, BorderLayout.CENTER);

		// Thời gian
		pnlThoiGian = new JPanel(new BorderLayout(5, 5));
		pnlThoiGian.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		JLabel lblThoiGian = new JLabel("Thời gian:");
		JPanel pnlNgay = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
		pnlNgay.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		dtcTuNgay = new JDateChooser();
		dtcTuNgay.setDateFormatString("dd/MM/yyyy");
		dtcTuNgay.setPreferredSize(new Dimension(120, 25));

		dtcDenNgay = new JDateChooser();
		dtcDenNgay.setDateFormatString("dd/MM/yyyy");
		dtcDenNgay.setPreferredSize(new Dimension(120, 25));

		Calendar cal = Calendar.getInstance();
		dtcDenNgay.setDate(cal.getTime());
		cal.add(Calendar.DAY_OF_MONTH, -30);
		dtcTuNgay.setDate(cal.getTime());

		pnlNgay.add(dtcTuNgay);
		pnlNgay.add(new JLabel(" - "));
		pnlNgay.add(dtcDenNgay);
		pnlThoiGian.add(lblThoiGian, BorderLayout.NORTH);
		pnlThoiGian.add(pnlNgay, BorderLayout.CENTER);

		pnlLoc.add(pnlXepHang);
		pnlLoc.add(pnlNhomThuoc);
		pnlLoc.add(pnlThoiGian);

		// --- Nút chức năng ---
		JPanel pnlNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
		pnlNut.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JButton btnLoc = new JButton("Lọc");
		// [ĐÃ SỬA] Đã xóa nút "Xuất file" ở đây

		btnLoc.setBackground(MauGiaoDien.MAU_CHINH);
		btnLoc.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		btnLoc.setFocusPainted(false);
		btnLoc.addActionListener(e -> capNhatBieuDo());

		pnlNut.add(btnLoc);
		// pnlNut.add(btnXuatFile); // Đã xóa

		pnlBoLoc.add(pnlLoc, BorderLayout.CENTER);
		pnlBoLoc.add(pnlNut, BorderLayout.SOUTH);

		return pnlBoLoc;
	}

	private ChartPanel taoPanelBieuDo() {
		DefaultCategoryDataset dataset = new DefaultCategoryDataset();
		JFreeChart chart = ChartFactory.createBarChart("Thống kê thuốc bán chạy", "Thuốc", "Số lượng bán", dataset,
				PlotOrientation.VERTICAL, false, true, false);
		CategoryPlot plot = chart.getCategoryPlot();
		plot.setBackgroundPaint(MauGiaoDien.MAU_NEN_TRANG);
		plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
		chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 16));

		ChartPanel panel = new ChartPanel(chart);
		panel.setPreferredSize(new Dimension(900, 400));
		return panel;
	}

	private void capNhatBieuDo() {
		try {
			String xepHang = (String) cmbXepHang.getSelectedItem();
			int soLuong = controller.layGiaTriXepHang(xepHang);

			String tenNhomThuoc = (String) cmbNhomThuoc.getSelectedItem();
			Date tuNgay = dtcTuNgay.getDate();
			Date denNgay = dtcDenNgay.getDate();

			DefaultCategoryDataset dataset = new DefaultCategoryDataset();
			String tieuDe = "";
			String nhanY = "";
			Object[][] duLieu = null;

			if (tabHienTai.equals("Thuốc bán chạy")) {
				duLieu = controller.layDuLieuThuocBanChay(tuNgay, denNgay, tenNhomThuoc, soLuong);
				for (Object[] dong : duLieu) {
					dataset.addValue((int) dong[3], "Số lượng", (String) dong[1]);
				}
				tieuDe = "Thống kê thuốc bán chạy";
				nhanY = "Số lượng bán";

			} else if (tabHienTai.equals("Thuốc bán chậm")) {
				duLieu = controller.layDuLieuThuocBanCham(tuNgay, denNgay, tenNhomThuoc, soLuong);
				for (Object[] dong : duLieu) {
					dataset.addValue((int) dong[3], "Số lượng", (String) dong[1]);
				}
				tieuDe = "Thống kê thuốc bán chậm";
				nhanY = "Số lượng bán";

			} else if (tabHienTai.equals("Thuốc đã hết hạn")) {
				duLieu = controller.layDuLieuThuocDaHetHan(tenNhomThuoc);

				for (Object[] dong : duLieu) {
					String tenThuoc = (String) dong[1];
					int soLuongTon = (int) dong[4];
					dataset.addValue(soLuongTon, "Số lượng", tenThuoc);
				}
				tieuDe = "Thống kê thuốc đã hết hạn";
				nhanY = "Số lượng tồn kho";

			} else if (tabHienTai.equals("Thuốc sắp hết hạn")) {
				duLieu = controller.layDuLieuThuocSapHetHan(tenNhomThuoc);

				for (Object[] dong : duLieu) {
					String tenThuoc = (String) dong[1];
					int soLuongTon = (int) dong[4];
					dataset.addValue(soLuongTon, "Số lượng", tenThuoc);
				}
				tieuDe = "Thống kê thuốc sắp hết hạn";
				nhanY = "Số lượng tồn kho";
			}

			if (controller.kiemTraDuLieuRong(duLieu)) {
			    String thongBao = "Không có dữ liệu ";
			    if (tabHienTai.equals("Thuốc đã hết hạn")) {
			        thongBao += "thuốc đã hết hạn!";
			    } else if (tabHienTai.equals("Thuốc sắp hết hạn")) {
			        thongBao += "thuốc sắp hết hạn!";
			    } else {
			        thongBao += "trong khoảng thời gian này!";
			    }
			    JOptionPane.showMessageDialog(this, thongBao, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
			}

			JFreeChart chart = ChartFactory.createBarChart(tieuDe, "Thuốc", nhanY, dataset, PlotOrientation.VERTICAL,
					false, true, false);
			CategoryPlot plot = chart.getCategoryPlot();
			plot.setBackgroundPaint(MauGiaoDien.MAU_NEN_TRANG);
			plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
			chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 16));

			pnlBieuDo.setChart(chart);

		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
	}
	// [ĐÃ SỬA] Hàm xuatFile() đã được xóa
}