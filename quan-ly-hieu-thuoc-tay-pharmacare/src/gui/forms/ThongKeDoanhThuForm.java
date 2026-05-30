package gui.forms;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import controller.ThongKeDoanhThuController;
import entity.NhanVien;
import utils.MauGiaoDien;

public class ThongKeDoanhThuForm extends JPanel {
	private static final long serialVersionUID = 1L;
	private static final Font FONT_CHU = new Font("Segoe UI", Font.PLAIN, 16);
	private static final Font FONT_CHU_DAM = new Font("Segoe UI", Font.BOLD, 16);
	private static final Font FONT_NUT = new Font("Segoe UI", Font.BOLD, 16);

	// Mảng màu sắc cho biểu đồ
	private static final Color[] MAU_SAC_BIEU_DO = { new Color(66, 133, 244), // Xanh dương
			new Color(52, 168, 83), // Xanh lá
			new Color(251, 188, 5), // Vàng
			new Color(234, 67, 53), // Đỏ
			new Color(156, 39, 176), // Tím
			new Color(255, 112, 67), // Cam
			new Color(0, 172, 193), // Xanh ngọc
			new Color(121, 85, 72), // Nâu
			new Color(158, 158, 158), // Xám
			new Color(255, 193, 7) // Vàng đậm
	};

	// Controls
	private JTextField txtNhanVien;
	private JPopupMenu pmnGoiY;
	private JList<NhanVien> lstGoiY;
	private DefaultListModel<NhanVien> modelGoiY;
	private JComboBox<String> cmbThoiGian;
	private JComboBox<String> cmbLoaiBanHang;
	private JComboBox<String> cmbSanPham;
	private ChartPanel pnlBieuDo;
	private JButton btnLoc;
	private JButton btnXuatFile;

	// Controller
	private ThongKeDoanhThuController controller;

	public ThongKeDoanhThuForm() {
		khoiTaoGiaoDien();
		controller = new ThongKeDoanhThuController(this);
		controller.khoiTaoSuKien();
		controller.taiDuLieuBanDau();
	}

	private void khoiTaoGiaoDien() {
		setLayout(new BorderLayout());
		setBackground(MauGiaoDien.MAU_NEN_TRANG);
		setBorder(new EmptyBorder(15, 15, 15, 15));

		// Panel trên
		JPanel pnlTren = taoPanelTren();

		// Panel biểu đồ
		pnlBieuDo = taoPanelBieuDoMacDinh();

		add(pnlTren, BorderLayout.NORTH);
		add(pnlBieuDo, BorderLayout.CENTER);
	}

	private JPanel taoPanelTren() {
		JPanel pnlTren = new JPanel();
		pnlTren.setLayout(new BoxLayout(pnlTren, BoxLayout.Y_AXIS));
		pnlTren.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		pnlTren.add(Box.createVerticalStrut(10));
		pnlTren.add(taoPanelBoLoc());
		pnlTren.add(Box.createVerticalStrut(5));
		pnlTren.add(taoPanelNutChucNang());

		return pnlTren;
	}

	private JPanel taoPanelBoLoc() {
		JPanel pnlBoLoc = new JPanel(new GridLayout(1, 4, 15, 10));
		pnlBoLoc.setBorder(BorderFactory.createTitledBorder("Bộ lọc thống kê"));
		pnlBoLoc.setFont(FONT_CHU);
		pnlBoLoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		// Ô 1: Thời gian
		cmbThoiGian = new JComboBox<>(
				new String[] { "Doanh thu theo ngày", "Doanh thu theo tháng", "Doanh thu theo năm" });
		cmbThoiGian.setFont(FONT_CHU);
		pnlBoLoc.add(taoOBoLoc("Thời gian:", cmbThoiGian));

		// Ô 2: Loại bán hàng
		cmbLoaiBanHang = new JComboBox<>(new String[] { "Tất cả", "Theo đơn", "Không theo đơn" });
		cmbLoaiBanHang.setFont(FONT_CHU);
		pnlBoLoc.add(taoOBoLoc("Loại bán hàng:", cmbLoaiBanHang));

		// Ô 3: Sản phẩm
		cmbSanPham = new JComboBox<>(new String[] { "Tất cả", "Top thuốc bán chạy", "Doanh thu cao nhất" });
		cmbSanPham.setFont(FONT_CHU);
		pnlBoLoc.add(taoOBoLoc("Sản phẩm:", cmbSanPham));

		// Ô 4: Nhân viên
		pnlBoLoc.add(taoPanelNhanVien());

		return pnlBoLoc;
	}

	private JPanel taoOBoLoc(String nhan, JComboBox<String> cmb) {
		JPanel pnl = new JPanel(new BorderLayout(5, 5));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JLabel lbl = new JLabel(nhan);
		lbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));

		pnl.add(lbl, BorderLayout.NORTH);
		pnl.add(cmb, BorderLayout.CENTER);

		return pnl;
	}

	private JPanel taoPanelNhanVien() {
		JPanel pnlNhanVien = new JPanel(new BorderLayout(5, 5));
		pnlNhanVien.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		JLabel lblNhanVien = new JLabel("Nhân viên:");
		lblNhanVien.setFont(FONT_CHU);

		txtNhanVien = new JTextField("Tìm theo tên nhân viên");
		txtNhanVien.setFont(FONT_CHU);
		txtNhanVien.setForeground(Color.GRAY);

		// Khởi tạo popup gợi ý
		khoiTaoPopupGoiY();

		pnlNhanVien.add(lblNhanVien, BorderLayout.NORTH);
		pnlNhanVien.add(txtNhanVien, BorderLayout.CENTER);

		return pnlNhanVien;
	}

	private void khoiTaoPopupGoiY() {
		modelGoiY = new DefaultListModel<>();
		lstGoiY = new JList<>(modelGoiY);
		lstGoiY.setFont(FONT_CHU);
		lstGoiY.setFixedCellHeight(35);
		lstGoiY.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
					boolean cellHasFocus) {
				JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				NhanVien nv = (NhanVien) value;
				lbl.setText(nv.getHoTen() + " (" + nv.getMa() + ")");
				lbl.setBorder(new EmptyBorder(5, 10, 5, 10));
				return lbl;
			}
		});

		pmnGoiY = new JPopupMenu();
		pmnGoiY.add(new JScrollPane(lstGoiY));
		pmnGoiY.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
	}

	private JPanel taoPanelNutChucNang() {
		JPanel pnlNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
		pnlNut.setBackground(MauGiaoDien.MAU_NEN_TRANG);

		btnLoc = new JButton("Lọc");
		btnLoc.setBackground(MauGiaoDien.MAU_CHINH);
		btnLoc.setForeground(Color.WHITE);
		btnLoc.setFocusPainted(false);
		btnLoc.setFont(FONT_NUT);

		pnlNut.add(btnLoc);

		return pnlNut;
	}

	private ChartPanel taoPanelBieuDoMacDinh() {
		DefaultCategoryDataset duLieu = new DefaultCategoryDataset();

		JFreeChart bieuDo = ChartFactory.createBarChart("Doanh số bán hàng (VNĐ)", "Thời gian", "Doanh thu", duLieu,
				PlotOrientation.VERTICAL, true, // Bật legend
				true, false);

		bieuDo.getTitle().setFont(FONT_CHU_DAM);
		CategoryPlot plot = (CategoryPlot) bieuDo.getPlot();
		plot.setBackgroundPaint(MauGiaoDien.MAU_NEN_TRANG);
		plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

		ChartPanel pnl = new ChartPanel(bieuDo);
		pnl.setPreferredSize(new Dimension(700, 500)); // Tăng chiều cao
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setBorder(new EmptyBorder(10, 0, 30, 0)); // Tăng padding dưới

		return pnl;
	}

	public void capNhatBieuDo(DefaultCategoryDataset duLieu, String tieuDe, String nhanX) {
		JFreeChart bieuDo = ChartFactory.createBarChart(tieuDe, nhanX, "Doanh thu (VNĐ)", duLieu,
				PlotOrientation.VERTICAL, true, // Bật legend (chú thích)
				true, false);

		bieuDo.getTitle().setFont(FONT_CHU_DAM);
		CategoryPlot plot = (CategoryPlot) bieuDo.getPlot();
		plot.setBackgroundPaint(MauGiaoDien.MAU_NEN_TRANG);
		plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

		// Xoay nhãn trục X 45 độ để tránh bị che
		CategoryAxis domainAxis = plot.getDomainAxis();
		domainAxis.setCategoryLabelPositions(CategoryLabelPositions.createUpRotationLabelPositions(Math.PI / 4.0));
		domainAxis.setMaximumCategoryLabelLines(2);
		domainAxis.setLabelFont(FONT_CHU);

		// Tạo màu sắc cho các cột
		BarRenderer renderer = (BarRenderer) plot.getRenderer();

		// Áp dụng màu cho từng cột với hiệu ứng gradient
		int soLuongCot = duLieu.getColumnCount();
		for (int i = 0; i < soLuongCot; i++) {
			Color mauChinh = MAU_SAC_BIEU_DO[i % MAU_SAC_BIEU_DO.length];
			Color mauSang = mauChinh.brighter();

			// Tạo gradient từ sáng xuống tối
			GradientPaint gradient = new GradientPaint(0.0f, 0.0f, mauSang, 0.0f, 0.0f, mauChinh);

			renderer.setSeriesPaint(i, gradient);
			renderer.setSeriesOutlinePaint(i, mauChinh.darker()); // Viền cột
		}

		// Tùy chỉnh thêm cho renderer
		renderer.setDrawBarOutline(true);
		renderer.setMaximumBarWidth(0.08); // Độ rộng cột
		renderer.setShadowVisible(false); // Tắt bóng

		// Tùy chỉnh legend (chú thích)
		if (bieuDo.getLegend() != null) {
			bieuDo.getLegend().setItemFont(new Font("Segoe UI", Font.PLAIN, 13));
		}

		pnlBieuDo.setChart(bieuDo);
	}

	// Getters
	public JTextField getTxtNhanVien() {
		return txtNhanVien;
	}

	public JPopupMenu getPmnGoiY() {
		return pmnGoiY;
	}

	public JList<NhanVien> getLstGoiY() {
		return lstGoiY;
	}

	public DefaultListModel<NhanVien> getModelGoiY() {
		return modelGoiY;
	}

	public JComboBox<String> getCmbThoiGian() {
		return cmbThoiGian;
	}

	public JComboBox<String> getCmbLoaiBanHang() {
		return cmbLoaiBanHang;
	}

	public JComboBox<String> getCmbSanPham() {
		return cmbSanPham;
	}

	public JButton getBtnLoc() {
		return btnLoc;
	}

	public JButton getBtnXuatFile() {
		return btnXuatFile;
	}
}