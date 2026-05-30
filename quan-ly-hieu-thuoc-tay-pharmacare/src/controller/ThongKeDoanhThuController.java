package controller;

import java.awt.Color;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import org.jfree.data.category.DefaultCategoryDataset;

import dao.NhanVienDAO;
import dao.ThongKeDoanhThuDAO;
import entity.NhanVien;
import gui.forms.ThongKeDoanhThuForm;

public class ThongKeDoanhThuController {
	private ThongKeDoanhThuForm view;
	private ThongKeDoanhThuDAO thongKeDoanhThuDAO;
	private NhanVienDAO nhanVienDAO;
	private String maNhanVienDaChon = null;

	/* ------------------- DEBOUNCE ------------------- */
	private Timer searchTimer;
	private static final int DEBOUNCE_DELAY = 300; // ms

	public ThongKeDoanhThuController(ThongKeDoanhThuForm view) {
		this.view = view;
		khoiTaoDAO();
		khoiTaoDebounce();
	}

	private void khoiTaoDAO() {
		thongKeDoanhThuDAO = new ThongKeDoanhThuDAO();
		nhanVienDAO = new NhanVienDAO();
	}

	private void khoiTaoDebounce() {
		searchTimer = new Timer(DEBOUNCE_DELAY, e -> {
			capNhatGoiYThucTe();
			searchTimer.stop();
		});
		searchTimer.setRepeats(false);
	}

	public void khoiTaoSuKien() {
		/* ---------- Focus cho text field nhân viên ---------- */
		view.getTxtNhanVien().addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				String text = view.getTxtNhanVien().getText();
				if (text.equals("Tìm theo tên nhân viên")) {
					view.getTxtNhanVien().setText("");
					view.getTxtNhanVien().setForeground(Color.BLACK);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				String text = view.getTxtNhanVien().getText().trim();
				if (text.isEmpty() || text.equals("Tìm theo tên nhân viên")) {
					view.getTxtNhanVien().setText("Tìm theo tên nhân viên");
					view.getTxtNhanVien().setForeground(Color.GRAY);
					maNhanVienDaChon = null;
				} else {
					view.getTxtNhanVien().setForeground(Color.BLACK);
				}
			}
		});

		/* ---------- Xử lý nhấn Enter trong text field ---------- */
		view.getTxtNhanVien().addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					if (!view.getModelGoiY().isEmpty()) {
						NhanVien nv = view.getModelGoiY().get(0);
						view.getTxtNhanVien().setText(nv.getHoTen());
						view.getTxtNhanVien().setForeground(Color.BLACK);
						maNhanVienDaChon = nv.getMa();
						view.getPmnGoiY().setVisible(false);
						capNhatBieuDo();
					} else {
						String text = view.getTxtNhanVien().getText().trim();
						if (!text.isEmpty() && !text.equals("Tìm theo tên nhân viên")) {
							view.getPmnGoiY().setVisible(false);
							capNhatBieuDo();
						}
					}
					e.consume();
				}
			}
		});

		/* ---------- DocumentListener + Debounce ---------- */
		view.getTxtNhanVien().getDocument().addDocumentListener(new DocumentListener() {
			private void scheduleSearch() {
				if (searchTimer.isRunning()) {
					searchTimer.stop();
				}
				searchTimer.restart();
			}

			@Override
			public void insertUpdate(DocumentEvent e) {
				scheduleSearch();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				scheduleSearch();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				scheduleSearch();
			}
		});

		/* ---------- Click vào item gợi ý ---------- */
		view.getLstGoiY().addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 1) {
					NhanVien nv = view.getLstGoiY().getSelectedValue();
					if (nv != null) {
						view.getTxtNhanVien().setText(nv.getHoTen());
						view.getTxtNhanVien().setForeground(Color.BLACK);
						maNhanVienDaChon = nv.getMa();
						view.getPmnGoiY().setVisible(false);
					}
				}
			}
		});

		/* ---------- Nút Lọc ---------- */
		view.getBtnLoc().addActionListener(e -> {
			thongKeDoanhThuDAO.kiemTraDuLieu();
			capNhatBieuDo();
		});
	}

	/* ------------------- GỢI Ý (debounce) ------------------- */
	private void capNhatGoiYThucTe() {
		String tuKhoa = view.getTxtNhanVien().getText().trim();
		view.getModelGoiY().clear();

		if (!tuKhoa.isEmpty() && !tuKhoa.equals("Tìm theo tên nhân viên")) {
			SwingUtilities.invokeLater(() -> {
				try {
					List<NhanVien> dsGoiY = nhanVienDAO.getNhanVienTheoTenTimKiem(tuKhoa);

					if (dsGoiY.isEmpty()) {
						// Không tìm thấy nhân viên nào
						view.getPmnGoiY().setVisible(false);
						view.getTxtNhanVien().setForeground(Color.RED);
						maNhanVienDaChon = null;
					} else {
						// Có gợi ý
						for (NhanVien nv : dsGoiY) {
							view.getModelGoiY().addElement(nv);
						}

						view.getTxtNhanVien().setForeground(Color.BLACK);

						int height = Math.min(view.getModelGoiY().size() * 35, 150);
						view.getPmnGoiY().setPopupSize(view.getTxtNhanVien().getWidth(), height);
						if (view.getTxtNhanVien().hasFocus()) {
							view.getPmnGoiY().show(view.getTxtNhanVien(), 0, view.getTxtNhanVien().getHeight());
							// ✅ Giữ focus cho text field sau khi hiện popup
							SwingUtilities.invokeLater(() -> {
								view.getTxtNhanVien().requestFocusInWindow();
							});
						}
					}
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(view, "Lỗi khi tìm kiếm nhân viên: " + ex.getMessage(), "Lỗi",
							JOptionPane.ERROR_MESSAGE);
					ex.printStackTrace();
				}
			});
		} else {
			view.getPmnGoiY().setVisible(false);
			maNhanVienDaChon = null;
		}
	}

	/* ------------------- CẬP NHẬT BIỂU ĐỒ ------------------- */
	private void capNhatBieuDo() {
		capNhatBieuDo(true); // Mặc định hiển thị thông báo
	}

	private void capNhatBieuDo(boolean hienThongBao) {
		try {
			// KIỂM TRA NHÂN VIÊN TRƯỚC KHI LỌC
			String textNhanVien = view.getTxtNhanVien().getText().trim();

			// Nếu đã nhập tên nhân viên
			if (!textNhanVien.isEmpty() && !textNhanVien.equals("Tìm theo tên nhân viên")) {

				// Kiểm tra xem có chọn nhân viên từ gợi ý chưa
				if (maNhanVienDaChon == null) {
					// Chưa chọn từ gợi ý - kiểm tra xem có tồn tại nhân viên này không
					try {
						List<NhanVien> dsKiemTra = nhanVienDAO.getNhanVienTheoTenTimKiem(textNhanVien);

						if (dsKiemTra.isEmpty()) {
							// Không tìm thấy nhân viên nào
							hienThiThongBao("Tên nhân viên không hợp lệ!\nKhông tìm thấy nhân viên: " + textNhanVien);
							return;
						} else if (dsKiemTra.size() == 1) {
							NhanVien nvDuyNhat = dsKiemTra.get(0);
							maNhanVienDaChon = nvDuyNhat.getMa();
							view.getTxtNhanVien().setText(nvDuyNhat.getHoTen());
							view.getTxtNhanVien().setForeground(Color.BLACK);
							System.out.println(
									"Tự động chọn nhân viên: " + nvDuyNhat.getHoTen() + " (" + nvDuyNhat.getMa() + ")");
						} else {
							StringBuilder danhSach = new StringBuilder(
									"Tìm thấy " + dsKiemTra.size() + " nhân viên:\n");
							for (NhanVien nv : dsKiemTra) {
								danhSach.append("- ").append(nv.getHoTen()).append(" (").append(nv.getMa())
										.append(")\n");
							}
							danhSach.append("\nVui lòng chọn nhân viên từ danh sách gợi ý!");
							hienThiThongBao(danhSach.toString());

							// Hiện popup gợi ý
							view.getModelGoiY().clear();
							for (NhanVien nv : dsKiemTra) {
								view.getModelGoiY().addElement(nv);
							}
							int height = Math.min(view.getModelGoiY().size() * 35, 150);
							view.getPmnGoiY().setPopupSize(view.getTxtNhanVien().getWidth(), height);
							view.getPmnGoiY().show(view.getTxtNhanVien(), 0, view.getTxtNhanVien().getHeight());
							return;
						}
					} catch (Exception ex) {
						hienThiThongBao("Lỗi khi kiểm tra nhân viên: " + ex.getMessage());
						return;
					}
				}
			}

			String thoiGian = (String) view.getCmbThoiGian().getSelectedItem();
			String loaiBanHang = (String) view.getCmbLoaiBanHang().getSelectedItem();
			String sanPham = (String) view.getCmbSanPham().getSelectedItem();

			System.out.println("=== BẮT ĐẦU LẤY DỮ LIỆU ===");
			System.out.println("Thời gian: " + thoiGian);
			System.out.println("Loại bán hàng: " + loaiBanHang);
			System.out.println("Sản phẩm: " + sanPham);
			System.out.println("Mã nhân viên: " + maNhanVienDaChon);

			DefaultCategoryDataset duLieu = new DefaultCategoryDataset();
			String tieuDeBieuDo = "Doanh số bán hàng (VNĐ)";
			String nhanTrucX = "";

			String loaiThoiGian = xacDinhLoaiThoiGian(thoiGian);
			nhanTrucX = layNhanTrucX(thoiGian);

			if (sanPham.equals("Tất cả")) {
				Map<String, Double> mapDoanhThu = thongKeDoanhThuDAO.getDoanhThuTheoThoiGian(loaiThoiGian, loaiBanHang,
						maNhanVienDaChon);

				System.out.println("Số bản ghi trả về: " + mapDoanhThu.size());
				mapDoanhThu.forEach((k, v) -> System.out.println(k + ": " + v));

				if (mapDoanhThu.isEmpty()) {
					hienThiThongBao("Không có dữ liệu doanh thu!\nVui lòng kiểm tra:\n"
							+ "1. Có hóa đơn trong database không?\n"
							+ "2. Trạng thái hóa đơn có đúng là 'Đã thanh toán' không?\n"
							+ "3. Điều kiện lọc có quá chặt không?");
					return;
				}

				// Series name = Category name để mỗi cột khác màu
				mapDoanhThu.forEach((key, value) -> duLieu.addValue(value, key, key));

			} else if (sanPham.equals("Top thuốc bán chạy")) {
				Map<String, Double> topThuoc = thongKeDoanhThuDAO.getTopThuocBanChay(5);

				System.out.println("Top thuốc - Số bản ghi: " + topThuoc.size());

				if (topThuoc.isEmpty()) {
					hienThiThongBao("Không có dữ liệu thuốc!");
					return;
				}

				// Series name = Category name
				topThuoc.forEach((tenThuoc, soLuong) -> {
					// Rút gọn tên thuốc nếu quá dài
					String tenNgan = tenThuoc.length() > 20 ? tenThuoc.substring(0, 17) + "..." : tenThuoc;
					duLieu.addValue(soLuong, tenNgan, tenNgan);
				});

				tieuDeBieuDo = "Top 5 thuốc bán chạy nhất";
				nhanTrucX = "Thuốc";

			} else {
				Map<String, Double> doanhThuThuoc = thongKeDoanhThuDAO.getDoanhThuTheoThuoc();

				System.out.println("Doanh thu thuốc - Số bản ghi: " + doanhThuThuoc.size());

				if (doanhThuThuoc.isEmpty()) {
					hienThiThongBao("Không có dữ liệu thuốc!");
					return;
				}

				// Series name = Category name
				doanhThuThuoc.forEach((tenThuoc, doanhThu) -> {
					// Rút gọn tên thuốc nếu quá dài
					String tenNgan = tenThuoc.length() > 20 ? tenThuoc.substring(0, 17) + "..." : tenThuoc;
					duLieu.addValue(doanhThu, tenNgan, tenNgan);
				});

				tieuDeBieuDo = "Doanh thu theo thuốc";
				nhanTrucX = "Thuốc";
			}

			view.capNhatBieuDo(duLieu, tieuDeBieuDo, nhanTrucX);
			System.out.println("=== CẬP NHẬT BIỂU ĐỒ THÀNH CÔNG ===");

			// Hiển thị thông báo lọc thành công (chỉ khi hienThongBao = true)
			if (hienThongBao) {
				hienThiThongBaoThanhCong("Lọc dữ liệu thành công!");
			}

		} catch (Exception e) {
			JOptionPane.showMessageDialog(view, "Lỗi khi tải dữ liệu: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
	}

	private String xacDinhLoaiThoiGian(String thoiGian) {
		return switch (thoiGian) {
		case "Doanh thu theo ngày" -> "ngay";
		case "Doanh thu theo tháng" -> "thang";
		default -> "nam";
		};
	}

	private String layNhanTrucX(String thoiGian) {
		return switch (thoiGian) {
		case "Doanh thu theo ngày" -> "Ngày";
		case "Doanh thu theo tháng" -> "Tháng";
		default -> "Năm";
		};
	}

	private void hienThiThongBao(String thongBao) {
		JOptionPane.showMessageDialog(view, thongBao, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
	}

	private void hienThiThongBaoThanhCong(String thongBao) {
		JOptionPane.showMessageDialog(view, thongBao, "Thành công", JOptionPane.INFORMATION_MESSAGE);
	}

	public void taiDuLieuBanDau() {
		capNhatBieuDo(false); // Không hiển thị thông báo khi tải dữ liệu ban đầu
	}
}