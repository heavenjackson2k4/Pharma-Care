package controller;

import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import dao.PhieuDatTruocDAO;
import entity.*;
import gui.forms.TaoPhieuDatTruocForm;
import utils.QuanLyPhien;

import com.toedter.calendar.JDateChooser;

/**
 * Controller xử lý logic cho màn hình tạo phiếu đặt trước
 */
public class TaoPhieuDatTruocController {

	// ==================== CONSTANTS ====================
	private static final int THOI_GIAN_TRE_TIM_KIEM_MS = 300;
	private static final int DO_DAI_TU_KHOA_TOI_THIEU = 2;
	private static final String GHI_CHU_MAC_DINH = "Ghi chú...";
	private static final String TIM_KIEM_MAC_DINH = "Nhập mã thuốc, tên thuốc";
	private static final String DINH_DANG_TIEN = "#,###";
	private static final String DINH_DANG_NGAY_GIO = "dd/MM/yyyy HH:mm";

	// ==================== ATTRIBUTES ====================
	private final TaoPhieuDatTruocForm giaoDien;
	private final PhieuDatTruocDAO phieuDatTruocDAO;
	private final DecimalFormat dinhDangTien;
	private final DateTimeFormatter dinhDangNgayGio;
	private String maNhanVienHienTai = "NV00000001";
	private Timer boHenThoiTimKiem;

	// ==================== CONSTRUCTOR ====================
	public TaoPhieuDatTruocController(TaoPhieuDatTruocForm giaoDien) {
		this.giaoDien = giaoDien;
		this.phieuDatTruocDAO = new PhieuDatTruocDAO();
		this.dinhDangTien = new DecimalFormat(DINH_DANG_TIEN);
		this.dinhDangNgayGio = DateTimeFormatter.ofPattern(DINH_DANG_NGAY_GIO);
		khoiTaoController();
	}

	// ==================== INITIALIZATION ====================
	private void khoiTaoController() {
		khoiTaoKhachVangLai();
		taoMaPhieuDatTruocMoi();
		capNhatThoiGianLapPhieu();
		dangKyTatCaSuKien();

		kiemTraVaCapNhatPhieuQuaHan();
	}

	private void dangKyTatCaSuKien() {
		dangKySuKienTimKiem();
		dangKySuKienQuetMa();
		dangKySuKienXoaThuoc();
		dangKySuKienThayDoiBang();
		dangKySuKienThayDoiTien();
		dangKySuKienDatTruoc();
		dangKySuKienBangDanhSachPhieu();
	}

	/**
	 * Đăng ký sự kiện cho bảng danh sách phiếu đặt trước
	 */
	private void dangKySuKienBangDanhSachPhieu() {
		JTable tblDanhSachPhieu = giaoDien.getTblDanhSachPhieu();
		if (tblDanhSachPhieu == null)
			return;

		DefaultTableModel mauBang = giaoDien.getMauBangDanhSachPhieu();
		if (mauBang == null)
			return;

		// ✅ 1. Sự kiện CLICK vào hàng để hiển thị chi tiết
		tblDanhSachPhieu.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				if (e.getClickCount() == 1) { // Click 1 lần
					int hang = tblDanhSachPhieu.getSelectedRow();
					if (hang >= 0) {
						String maPhieu = mauBang.getValueAt(hang, 1).toString();
						hienThiChiTietPhieuLenForm(maPhieu);
					}
				}
			}
		});

		// ✅ 2. Sự kiện thay đổi CELL trong bảng (bao gồm ComboBox trạng thái)
		mauBang.addTableModelListener(e -> {
			int hang = e.getFirstRow();
			int cot = e.getColumn();

			// Cột 7 = Trạng thái
			if (cot == 7 && hang >= 0) {
				SwingUtilities.invokeLater(() -> {
					try {
						String maPhieu = mauBang.getValueAt(hang, 1).toString();
						String trangThaiMoi = mauBang.getValueAt(hang, 7).toString();

						// Cập nhật trạng thái
						capNhatTrangThaiPhieuTuBang(maPhieu, trangThaiMoi);
					} catch (Exception ex) {
						System.err.println("Lỗi xử lý thay đổi trạng thái: " + ex.getMessage());
					}
				});
			}
		});

		// ✅ 3. Sự kiện ComboBox LỌC trạng thái (trên header)
		JComboBox<String> cboLocTrangThai = giaoDien.getCboLocTrangThai();
		if (cboLocTrangThai != null) {
			// XÓA tất cả ActionListener cũ để tránh duplicate
			for (java.awt.event.ActionListener al : cboLocTrangThai.getActionListeners()) {
				cboLocTrangThai.removeActionListener(al);
			}

			// THÊM ActionListener mới
			cboLocTrangThai.addActionListener(e -> {
				SwingUtilities.invokeLater(() -> {
					locPhieuTheoTrangThai();
				});
			});

			System.out.println("✓ Đã đăng ký sự kiện lọc trạng thái");
		}

		// ✅ 4. Sự kiện nút Làm mới
		if (giaoDien.getBtnLamMoiDanhSach() != null) {
			xoaActionListenerCu(giaoDien.getBtnLamMoiDanhSach());
			giaoDien.getBtnLamMoiDanhSach().addActionListener(e -> {
				lamMoiForm();
				kiemTraVaCapNhatPhieuQuaHan();
				taiDanhSachPhieuDatTruoc();
			});
		}
	}

	/**
	 * Hiển thị chi tiết phiếu đặt trước lên form bên phải
	 */
	private void hienThiChiTietPhieuLenForm(String maPhieu) {
		try {
			PhieuDatTruoc phieu = phieuDatTruocDAO.layPhieuDatTruocTheoMa(maPhieu);
			if (phieu == null) {
				hienThiLoi("Không tìm thấy phiếu đặt trước!");
				return;
			}

			List<ChiTietPhieuDatTruoc> danhSachChiTiet = phieuDatTruocDAO.layChiTietPhieuTheoMa(maPhieu);

			// Xóa dữ liệu cũ
			giaoDien.xoaTatCaThuoc();

			// Cập nhật thông tin phiếu
			giaoDien.getTxtMaPhieu().setText(phieu.getMa());

			if (phieu.getThoiGianLap() != null) {
				giaoDien.getTxtThoiGianLap().setText(phieu.getThoiGianLap().format(dinhDangNgayGio));
			}

			if (phieu.getNgayNhanDuKien() != null && giaoDien.getDateNgayNhanDuKien() != null) {
				java.util.Date ngayNhan = java.sql.Date.valueOf(phieu.getNgayNhanDuKien());
				giaoDien.getDateNgayNhanDuKien().setDate(ngayNhan);
			}

			// Khách hàng
			if (phieu.getKhachHang() != null) {
				giaoDien.setKhachHangDaChon(phieu.getKhachHang());
				giaoDien.getTxtKhachHang().setText(phieu.getKhachHang().getHoTen());
				giaoDien.getTxtKhachHang().setForeground(new Color(50, 50, 50));

				if (!phieu.getKhachHang().getMa().equals("KH00000000")) {
					giaoDien.getLblDiemTichLuy().setText("Điểm tích lũy: " + phieu.getKhachHang().getDiemTichLuy());
					giaoDien.getPnlDiemTichLuy().setVisible(true);
				} else {
					giaoDien.getPnlDiemTichLuy().setVisible(false);
				}
			}

			// Thêm thuốc vào bảng
			DefaultTableModel mauBangThuoc = giaoDien.getMauBangThuoc();
			if (danhSachChiTiet != null && !danhSachChiTiet.isEmpty()) {
				int stt = 1;
				for (ChiTietPhieuDatTruoc ct : danhSachChiTiet) {
					Thuoc thuoc = ct.getThuoc();
					if (thuoc == null)
						continue;

					String tenThuocInfo = String.format("%s\n%s", thuoc.getTenThuoc(),
							ct.getLieuDung() != null ? ct.getLieuDung() : giaoDien.getLieuDungMacDinh());

					String tenDVT = thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getTenDonViTinh() : "N/A";

					double thanhTien = ct.getSoLuong() * ct.getDonGia();

					Object[] hang = { String.valueOf(stt++), thuoc.getMa(), tenThuocInfo, tenDVT,
							String.valueOf(ct.getSoLuong()), dinhDangTien.format(ct.getDonGia()),
							dinhDangTien.format(thanhTien) };

					mauBangThuoc.addRow(hang);
				}
			}

			// Cập nhật thông tin tiền
			capNhatGiaTriTien(giaoDien.getTxtGiamGia(), phieu.getGiamGia());
			capNhatGiaTriTien(giaoDien.getTxtTienDatCoc(), phieu.getTienKhachTra());

			if (phieu.getPhuongThucThanhToan() != null) {
				giaoDien.getCboPhuongThucThanhToan().setSelectedItem(phieu.getPhuongThucThanhToan());
			}

			if (phieu.getGhiChu() != null && !phieu.getGhiChu().isEmpty()) {
				giaoDien.getTxaGhiChu().setText(phieu.getGhiChu());
				giaoDien.getTxaGhiChu().setForeground(new Color(50, 50, 50));
			} else {
				giaoDien.getTxaGhiChu().setText(GHI_CHU_MAC_DINH);
				giaoDien.getTxaGhiChu().setForeground(new Color(150, 150, 150));
			}

			capNhatTongTienPhieu();

			// ✅ VÔ HIỆU HÓA form - CHỈ XEM, KHÔNG SỬA
			// Muốn sửa phải thay đổi trạng thái từ bảng danh sách
			giaoDien.getBtnDatTruoc().setEnabled(false);
			giaoDien.getBtnDatTruoc().setText("🔍 Xem chi tiết");
			giaoDien.getTxtKhachHang().setEditable(false);
			giaoDien.getDateNgayNhanDuKien().setEnabled(false);

			System.out.println("✓ Đã hiển thị chi tiết phiếu: " + maPhieu + " - Trạng thái: " + phieu.getTrangThai());

		} catch (Exception e) {
			hienThiLoi("Lỗi hiển thị chi tiết phiếu: " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * Lọc phiếu theo trạng thái từ ComboBox
	 */
	private void locPhieuTheoTrangThai() {
		try {
			JComboBox<String> cboLocTrangThai = giaoDien.getCboLocTrangThai();
			if (cboLocTrangThai == null)
				return;

			String trangThaiChon = (String) cboLocTrangThai.getSelectedItem();
			if (trangThaiChon == null)
				return;

			List<PhieuDatTruoc> danhSach;

			if (trangThaiChon.equals("Tất cả trạng thái")) {
				danhSach = phieuDatTruocDAO.layTatCaPhieuDatTruoc();
				System.out.println("✓ Hiển thị tất cả phiếu");
			} else {
				// ✅ QUAN TRỌNG: Sử dụng đúng tên trạng thái
				danhSach = phieuDatTruocDAO.layPhieuTheoTrangThai(trangThaiChon);
				System.out.println("✓ Lọc phiếu với trạng thái: " + trangThaiChon);
			}

			giaoDien.hienThiDanhSachPhieuDatTruoc(danhSach);
			System.out.println("✓ Đã hiển thị " + (danhSach != null ? danhSach.size() : 0) + " phiếu");

		} catch (Exception e) {
			System.err.println("❌ Lỗi lọc phiếu: " + e.getMessage());
			e.printStackTrace();
			hienThiLoi("Lỗi lọc phiếu: " + e.getMessage());
		}
	}

	// ==================== LOAD DATA ====================
	private void khoiTaoKhachVangLai() {
		try {
			KhachHang khachVangLai = phieuDatTruocDAO.layKhachHangTheoMa("KH00000000");

			if (khachVangLai != null) {
				if (giaoDien.getTxtKhachHang() != null) {
					giaoDien.getTxtKhachHang().setText(khachVangLai.getHoTen());
					giaoDien.getTxtKhachHang().setForeground(new Color(150, 150, 150));
				}

				giaoDien.setKhachHangDaChon(khachVangLai);

				System.out.println("✓ Đã khởi tạo khách vãng lai cho phiếu đặt trước: " + khachVangLai.getHoTen());
			} else {
				System.err.println("⚠ Không tìm thấy khách vãng lai KH00000000");
			}
		} catch (Exception e) {
			System.err.println("❌ Lỗi khởi tạo khách vãng lai: " + e.getMessage());
			e.printStackTrace();
		}
	}

	// ==================== TÌM KIẾM THUỐC ====================
	private void dangKySuKienTimKiem() {
		JTextField txtTimKiem = giaoDien.getTxtTimKiem();
		if (txtTimKiem == null)
			return;

		txtTimKiem.addKeyListener(new java.awt.event.KeyAdapter() {
			@Override
			public void keyPressed(java.awt.event.KeyEvent e) {
				if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
					giaoDien.anKetQuaTimKiem();
					txtTimKiem.setText("");
				} else if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
					xuLyThemThuocTuTimKiem();
				}
			}
		});

		txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				timKiemVoiTreDelay();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				timKiemVoiTreDelay();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				timKiemVoiTreDelay();
			}
		});

		txtTimKiem.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (txtTimKiem.getText().equals(TIM_KIEM_MAC_DINH)) {
					txtTimKiem.setText("");
					txtTimKiem.setForeground(new Color(50, 50, 50));
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				Timer timer = new Timer(200, event -> {
					if (!txtTimKiem.hasFocus()) {
						giaoDien.anKetQuaTimKiem();
						if (txtTimKiem.getText().trim().isEmpty()) {
							txtTimKiem.setText(TIM_KIEM_MAC_DINH);
							txtTimKiem.setForeground(new Color(150, 150, 150));
						}
					}
				});
				timer.setRepeats(false);
				timer.start();
			}
		});

		JButton btnTimKiemIcon = giaoDien.getBtnTimKiemIcon();
		if (btnTimKiemIcon != null) {
			xoaActionListenerCu(btnTimKiemIcon);
			btnTimKiemIcon.addActionListener(e -> xuLyThemThuocTuTimKiem());
		}
	}

	private void timKiemVoiTreDelay() {
		if (boHenThoiTimKiem != null && boHenThoiTimKiem.isRunning()) {
			boHenThoiTimKiem.stop();
		}

		boHenThoiTimKiem = new Timer(THOI_GIAN_TRE_TIM_KIEM_MS, e -> {
			SwingUtilities.invokeLater(this::timKiemVaHienThi);
		});
		boHenThoiTimKiem.setRepeats(false);
		boHenThoiTimKiem.start();
	}

	private void timKiemVaHienThi() {
		String tuKhoa = layTuKhoaTimKiem();
		if (tuKhoa.isEmpty() || tuKhoa.length() < DO_DAI_TU_KHOA_TOI_THIEU) {
			giaoDien.anKetQuaTimKiem();
			return;
		}

		try {
			List<Thuoc> danhSachThuoc = phieuDatTruocDAO.timKiemThuoc(tuKhoa);
			giaoDien.hienThiKetQuaTimKiem(danhSachThuoc);
		} catch (Exception e) {
			hienThiLoi("Lỗi tìm kiếm: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private String layTuKhoaTimKiem() {
		JTextField txtTimKiem = giaoDien.getTxtTimKiem();
		if (txtTimKiem == null)
			return "";
		String tuKhoa = txtTimKiem.getText().trim();
		return tuKhoa.equals(TIM_KIEM_MAC_DINH) ? "" : tuKhoa;
	}

	private void xuLyThemThuocTuTimKiem() {
		String tenThuoc = layTuKhoaTimKiem();
		if (!tenThuoc.isEmpty()) {
			Thuoc thuoc = phieuDatTruocDAO.layThuocTheoMa(tenThuoc);
			if (thuoc != null) {
				themHoacTangSoLuongThuoc(thuoc);
				giaoDien.getTxtTimKiem().setText("");
				giaoDien.anKetQuaTimKiem();
			} else {
				hienThiLoi("Không tìm thấy thuốc: " + tenThuoc);
			}
		}
	}

	// ==================== QUÉT MÃ VẠCH ====================
	private void dangKySuKienQuetMa() {
		JButton btnScan = giaoDien.getBtnScan();
		if (btnScan == null)
			return;

		xoaActionListenerCu(btnScan);
		btnScan.addActionListener(e -> xuLyQuetMaThuoc());
	}

	private void xuLyQuetMaThuoc() {
		String maThuoc = JOptionPane.showInputDialog(giaoDien, "Nhập mã thuốc hoặc quét mã vạch:", "Quét mã thuốc",
				JOptionPane.PLAIN_MESSAGE);

		if (maThuoc == null || maThuoc.trim().isEmpty())
			return;

		try {
			Thuoc thuoc = phieuDatTruocDAO.layThuocTheoMa(maThuoc.trim());
			if (thuoc != null) {
				themHoacTangSoLuongThuoc(thuoc);
			} else {
				hienThiLoi("Không tìm thấy thuốc với mã: " + maThuoc);
			}
		} catch (Exception e) {
			hienThiLoi("Lỗi quét mã: " + e.getMessage());
		}
	}

	// ==================== QUẢN LÝ BẢNG THUỐC ====================
	private void dangKySuKienXoaThuoc() {
		if (giaoDien.getBtnXoaThuoc() == null)
			return;

		xoaActionListenerCu(giaoDien.getBtnXoaThuoc());
		giaoDien.getBtnXoaThuoc().addActionListener(e -> {
			giaoDien.xoaThuocDaChon();
			capNhatTongTienPhieu();
		});
	}

	private void dangKySuKienThayDoiBang() {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null)
			return;

		mauBang.addTableModelListener(e -> {
			int cot = e.getColumn();
			int hang = e.getFirstRow();

			// Cột 4 = Số lượng, Cột 5 = Đơn giá
			if ((cot == 4 || cot == 5) && hang >= 0) {
				xuLyThayDoiSoLieuTrongBang(hang);
			}
		});
	}

	private void xuLyThayDoiSoLieuTrongBang(int hang) {
		if (kiemTraSoLieuHopLe(hang)) {
			capNhatThanhTienChoHang(hang);
			capNhatTongTienPhieu();
		}
	}

	private boolean kiemTraSoLieuHopLe(int hang) {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null || hang < 0 || hang >= mauBang.getRowCount()) {
			return false;
		}

		try {
			String maThuoc = mauBang.getValueAt(hang, 1).toString();
			String soLuongStr = mauBang.getValueAt(hang, 4).toString().trim();
			String donGiaStr = mauBang.getValueAt(hang, 5).toString().replaceAll("[,.]", "");

			int soLuong = Integer.parseInt(soLuongStr);
			double donGia = Double.parseDouble(donGiaStr);

			if (soLuong <= 0) {
				hienThiLoi("Số lượng phải lớn hơn 0");
				// Reset về 1
				mauBang.setValueAt("1", hang, 4);
				capNhatThanhTienChoHang(hang);
				capNhatTongTienPhieu();
				return false;
			}

			if (donGia <= 0) {
				hienThiLoi("Đơn giá phải lớn hơn 0");
				return false;
			}

			// KIỂM TRA TỒN KHO - Phần quan trọng
			if (!kiemTraTonKho(maThuoc, soLuong)) {
				// Reset về số lượng tồn kho tối đa
				Thuoc thuoc = phieuDatTruocDAO.layThuocTheoMa(maThuoc);
				if (thuoc != null) {
					int tonKhoToiDa = thuoc.getSoLuong();
					mauBang.setValueAt(String.valueOf(tonKhoToiDa), hang, 4);
					capNhatThanhTienChoHang(hang);
					capNhatTongTienPhieu();
				}
				return false;
			}

			return true;
		} catch (NumberFormatException e) {
			hienThiLoi("Vui lòng nhập số hợp lệ");
			// Reset về 1
			mauBang.setValueAt("1", hang, 4);
			capNhatThanhTienChoHang(hang);
			capNhatTongTienPhieu();
			return false;
		}
	}

	public void themHoacTangSoLuongThuoc(Thuoc thuoc) {
		if (thuoc == null)
			return;

		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null)
			return;

		int viTriThuoc = timViTriThuocTrongBang(thuoc.getMa());

		if (viTriThuoc >= 0) {
			tangSoLuongThuocTaiHang(viTriThuoc);
		} else {
			themThuocMoiVaoBang(thuoc);
		}

		giaoDien.anKetQuaTimKiem();
		JTextField txtTimKiem = giaoDien.getTxtTimKiem();
		if (txtTimKiem != null) {
			txtTimKiem.setText("");
		}
	}

	private int timViTriThuocTrongBang(String maThuoc) {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null)
			return -1;

		for (int i = 0; i < mauBang.getRowCount(); i++) {
			String maThuocTrongBang = mauBang.getValueAt(i, 1).toString();
			if (maThuocTrongBang.equals(maThuoc)) {
				return i;
			}
		}
		return -1;
	}

	private void themThuocMoiVaoBang(Thuoc thuoc) {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null)
			return;

		DonViTinh dvtCoSo = thuoc.getDonViTinh();
		if (dvtCoSo == null) {
			hienThiLoi("Không tìm thấy thông tin đơn vị tính cho thuốc: " + thuoc.getTenThuoc());
			return;
		}

		// ✅ KIỂM TRA TỒN KHO TRƯỚC KHI THÊM
		int soLuongTon = thuoc.getSoLuong();
		if (soLuongTon <= 0) {
			hienThiLoi(String.format(
					"❌ Thuốc '%s' đã hết hàng!\n\n" + "Số lượng tồn: 0 %s\n" + "Không thể thêm vào phiếu đặt trước.",
					thuoc.getTenThuoc(), dvtCoSo.getTenDonViTinh()));
			return;
		}

		int stt = mauBang.getRowCount() + 1;
		double giaBanCoSo = thuoc.getGiaBan();

		String tenThuocInfo = String.format("%s\n%s", thuoc.getTenThuoc(), giaoDien.getLieuDungMacDinh());

		Object[] hangMoi = { String.valueOf(stt), thuoc.getMa(), tenThuocInfo, dvtCoSo.getTenDonViTinh(), "1", // Số
																												// lượng
																												// mặc
																												// định
																												// = 1
				dinhDangTien.format(giaBanCoSo), dinhDangTien.format(giaBanCoSo) };

		mauBang.addRow(hangMoi);
		capNhatTongTienPhieu();

		System.out.println(String.format("✓ Thêm thuốc: %s - ĐVT: %s - Giá: %s đ - Tồn kho: %d", thuoc.getTenThuoc(),
				dvtCoSo.getTenDonViTinh(), dinhDangTien.format(giaBanCoSo), soLuongTon));
	}

	private void tangSoLuongThuocTaiHang(int hang) {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null || hang < 0)
			return;

		try {
			String maThuoc = mauBang.getValueAt(hang, 1).toString();
			int soLuongHienTai = Integer.parseInt(mauBang.getValueAt(hang, 4).toString());
			int soLuongMoi = soLuongHienTai + 1;

			// ✅ KIỂM TRA TỒN KHO TRƯỚC KHI TĂNG
			if (!kiemTraTonKho(maThuoc, soLuongMoi)) {
				// Không tăng số lượng nếu vượt tồn kho
				return;
			}

			mauBang.setValueAt(String.valueOf(soLuongMoi), hang, 4);
			capNhatThanhTienChoHang(hang);
			capNhatTongTienPhieu();

			System.out.println(String.format("✓ Tăng số lượng thuốc %s: %d → %d", maThuoc, soLuongHienTai, soLuongMoi));
		} catch (NumberFormatException e) {
			hienThiLoi("Lỗi cập nhật số lượng: " + e.getMessage());
		}
	}

	private void capNhatThanhTienChoHang(int hang) {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null || hang < 0)
			return;

		try {
			String soLuongStr = mauBang.getValueAt(hang, 4).toString().trim();
			String donGiaStr = mauBang.getValueAt(hang, 5).toString().replaceAll("[,.]", "");

			int soLuong = Integer.parseInt(soLuongStr);
			double donGia = Double.parseDouble(donGiaStr);

			double thanhTien = soLuong * donGia;
			mauBang.setValueAt(dinhDangTien.format(thanhTien), hang, 6);

		} catch (Exception e) {
			System.err.println("Lỗi cập nhật thành tiền: " + e.getMessage());
		}
	}

	// ==================== TÍNH TOÁN TIỀN ====================
	private void dangKySuKienThayDoiTien() {
		themSuKienCapNhatTien(giaoDien.getTxtGiamGia());
		themSuKienCapNhatTienConLai(giaoDien.getTxtTienDatCoc());
	}

	private void themSuKienCapNhatTien(JTextField textField) {
		if (textField == null)
			return;

		textField.addKeyListener(new java.awt.event.KeyAdapter() {
			@Override
			public void keyReleased(java.awt.event.KeyEvent e) {
				capNhatTongTienPhieu();
			}
		});
	}

	private void themSuKienCapNhatTienConLai(JTextField textField) {
		if (textField == null)
			return;

		textField.addKeyListener(new java.awt.event.KeyAdapter() {
			@Override
			public void keyReleased(java.awt.event.KeyEvent e) {
				capNhatTienConLai();
			}
		});
	}

	public void capNhatTongTienPhieu() {
		double tongTienThuoc = tinhTongTienThuoc();
		double giamGia = layGiaTriTien(giaoDien.getTxtGiamGia());
		double tongThueVAT = tinhTongThueVAT();
		double khachCanTra = tongTienThuoc + tongThueVAT - giamGia;

		capNhatGiaTriTien(giaoDien.getTxtTongTien(), tongTienThuoc);
		capNhatGiaTriTien(giaoDien.getTxtThueVAT(), tongThueVAT);
		capNhatGiaTriTien(giaoDien.getTxtKhachCanTra(), khachCanTra);
		capNhatTienConLai();
	}

	private double tinhTongTienThuoc() {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null)
			return 0;

		double tongTien = 0;
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			try {
				String thanhTienStr = mauBang.getValueAt(i, 6).toString().replaceAll("[,.]", "");
				tongTien += layGiaTriTu(thanhTienStr);
			} catch (Exception e) {
				System.err.println("Lỗi tính tổng tiền hàng " + i + ": " + e.getMessage());
			}
		}
		return tongTien;
	}

	private void capNhatTienConLai() {
		double khachCanTra = layGiaTriTien(giaoDien.getTxtKhachCanTra());
		double tienDatCoc = layGiaTriTien(giaoDien.getTxtTienDatCoc());
		double tienConLai = khachCanTra - tienDatCoc;

		capNhatGiaTriTien(giaoDien.getTxtTienConLai(), tienConLai);
	}

	private double layGiaTriTien(JTextField textField) {
		if (textField == null)
			return 0;
		String text = textField.getText().replaceAll("[,.]", "");
		try {
			return text.isEmpty() ? 0 : Double.parseDouble(text);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private double layGiaTriTu(String chuoi) {
		if (chuoi == null || chuoi.trim().isEmpty())
			return 0;
		try {
			return Double.parseDouble(chuoi.replaceAll("[,.]", ""));
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private void capNhatGiaTriTien(JTextField textField, double giaTri) {
		if (textField != null) {
			textField.setText(dinhDangTien.format(giaTri));
		}
	}

	// ==================== ĐẶT TRƯỚC ====================
	private void dangKySuKienDatTruoc() {
		if (giaoDien.getBtnDatTruoc() == null)
			return;

		xoaActionListenerCu(giaoDien.getBtnDatTruoc());
		giaoDien.getBtnDatTruoc().addActionListener(e -> xuLyDatTruoc());
	}

	private void xuLyDatTruoc() {
		if (!kiemTraDuLieuHopLe())
			return;

		try {
			// SỬ DỤNG mã đã có trên form, KHÔNG tạo mới
			String maPhieu = giaoDien.getTxtMaPhieu().getText();

			PhieuDatTruoc phieu = taoPhieuDatTruocTuGiaoDien();
			List<ChiTietPhieuDatTruoc> danhSachChiTiet = taoChiTietPhieuDatTruocTuGiaoDien();

			System.out.println("Đang lưu phiếu đặt trước: " + phieu.getMa());

			boolean thanhCong = phieuDatTruocDAO.themPhieuDatTruocVaChiTietCoQuyDoi(phieu, danhSachChiTiet);

			if (thanhCong) {
				System.out.println("✓ Lưu phiếu đặt trước thành công: " + phieu.getMa());
				xuLyDatTruocThanhCong(phieu, danhSachChiTiet);
			} else {
				hienThiLoi("Lỗi khi đặt trước. Vui lòng thử lại!");
			}

		} catch (Exception e) {
			hienThiLoi("Lỗi: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private void xuLyDatTruocThanhCong(PhieuDatTruoc phieu, List<ChiTietPhieuDatTruoc> danhSachChiTiet) {
		// Xử lý điểm tích lũy (tương tự hóa đơn)
		KhachHang khachHang = giaoDien.getKhachHangDaChon();
		if (khachHang != null && !khachHang.getMa().equals("KH00000000")) {
			// Cập nhật điểm SAU KHI ĐỔI (nếu có)
			phieuDatTruocDAO.capNhatDiemTichLuy(khachHang.getMa(), khachHang.getDiemTichLuy());

			// Cộng điểm từ phiếu đặt trước (1,000 VNĐ = 1 điểm)
			double tongTienTichDiem = layGiaTriTien(giaoDien.getTxtTongTien());
			phieuDatTruocDAO.congDiemTichLuy(khachHang.getMa(), tongTienTichDiem);

			System.out.println("✓ Đã xử lý điểm tích lũy cho khách hàng: " + khachHang.getHoTen());
		}
		if (giaoDien.getChkInPhieuDatTruoc().isSelected()) {
			inPhieuDatTruocTuDong(phieu, danhSachChiTiet);
		}
		hienThiThongBao("Đặt trước thành công!\nMã phiếu: " + phieu.getMa());
		lamMoiForm();
	}

	private boolean kiemTraDuLieuHopLe() {
		if (!kiemTraKhachHangDaChon()) {
			hienThiLoi("Vui lòng chọn khách hàng!");
			return false;
		}

		if (!kiemTraCoThuocTrongBang()) {
			hienThiLoi("Vui lòng thêm ít nhất một thuốc trong phiếu đặt trước!");
			return false;
		}

		if (!kiemTraTienDatCoc()) {
			return false;
		}
		if (!kiemTraNgayNhanDuKien()) {
			hienThiLoi("Vui lòng chọn ngày nhận dự kiến!");
			return false;
		}

		return kiemTraSoLieuTatCaHang();
	}

	private boolean kiemTraKhachHangDaChon() {
		return giaoDien.getKhachHangDaChon() != null;
	}

	private boolean kiemTraCoThuocTrongBang() {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		return mauBang != null && mauBang.getRowCount() > 0;
	}

	private boolean kiemTraNgayNhanDuKien() {
		JDateChooser dateNgayNhan = giaoDien.getDateNgayNhanDuKien();
		return dateNgayNhan != null && dateNgayNhan.getDate() != null;
	}

	private boolean kiemTraTienDatCoc() {
		JTextField txtTienDatCoc = giaoDien.getTxtTienDatCoc();

		if (txtTienDatCoc == null) {
			hienThiLoi("Không tìm thấy trường tiền đặt cọc!");
			return false;
		}

		String tienDatCocStr = txtTienDatCoc.getText().trim();

		// Kiểm tra có nhập không
		if (tienDatCocStr.isEmpty() || tienDatCocStr.equals("0")) {
			hienThiLoi("Vui lòng nhập tiền đặt cọc!\n\nTiền đặt cọc phải lớn hơn 0.");
			txtTienDatCoc.requestFocus();
			return false;
		}

		try {
			// Lấy giá trị tiền đặt cọc
			double tienDatCoc = layGiaTriTien(txtTienDatCoc);

			// Kiểm tra phải lớn hơn 0
			if (tienDatCoc <= 0) {
				hienThiLoi("Tiền đặt cọc phải lớn hơn 0!\n\nVui lòng nhập số tiền hợp lệ.");
				txtTienDatCoc.requestFocus();
				txtTienDatCoc.selectAll();
				return false;
			}

			// Kiểm tra tiền đặt cọc không vượt quá tổng tiền
			double khachCanTra = layGiaTriTien(giaoDien.getTxtKhachCanTra());

			if (tienDatCoc > khachCanTra) {
				hienThiLoi(String.format(
						"⚠ Tiền đặt cọc vượt quá tổng tiền!\n\n" + "• Tổng tiền cần trả: %s VNĐ\n"
								+ "• Tiền đặt cọc: %s VNĐ\n\n" + "Tiền đặt cọc không được vượt quá tổng tiền cần trả.",
						dinhDangTien(khachCanTra), dinhDangTien(tienDatCoc)));
				txtTienDatCoc.requestFocus();
				txtTienDatCoc.selectAll();
				return false;
			}

			System.out.println("✓ Tiền đặt cọc hợp lệ: " + dinhDangTien(tienDatCoc) + " VNĐ");
			return true;

		} catch (NumberFormatException e) {
			hienThiLoi("Tiền đặt cọc không hợp lệ!\n\nVui lòng nhập số tiền hợp lệ.");
			txtTienDatCoc.requestFocus();
			txtTienDatCoc.selectAll();
			return false;
		}
	}

	private boolean kiemTraSoLieuTatCaHang() {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null)
			return false;

		for (int i = 0; i < mauBang.getRowCount(); i++) {
			if (!kiemTraSoLieuHangThu(i)) {
				return false;
			}
		}
		return true;
	}

	private boolean kiemTraSoLieuHangThu(int hang) {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		try {
			String maThuoc = mauBang.getValueAt(hang, 1).toString();
			int soLuong = Integer.parseInt(mauBang.getValueAt(hang, 4).toString());
			double donGia = layGiaTriTu(mauBang.getValueAt(hang, 5).toString());

			if (soLuong <= 0) {
				hienThiLoi("Số lượng phải lớn hơn 0 (dòng " + (hang + 1) + ")");
				return false;
			}

			if (donGia <= 0) {
				hienThiLoi("Đơn giá phải lớn hơn 0 (dòng " + (hang + 1) + ")");
				return false;
			}

			// KIỂM TRA TỒN KHO
			if (!kiemTraTonKho(maThuoc, soLuong)) {
				return false;
			}

			return true;
		} catch (Exception e) {
			hienThiLoi("Dữ liệu không hợp lệ ở dòng " + (hang + 1));
			return false;
		}
	}

	/**
	 * Kiểm tra và cập nhật trạng thái các phiếu đặt trước quá hạn Gọi khi mở form
	 * để tự động cập nhật phiếu quá ngày nhận dự kiến
	 */
	public void kiemTraVaCapNhatPhieuQuaHan() {
		try {
			LocalDate ngayHienTai = LocalDate.now();
			List<PhieuDatTruoc> danhSachPhieuQuaHan = phieuDatTruocDAO.layDanhSachPhieuQuaHan(ngayHienTai);

			int soLuongCapNhat = 0;
			for (PhieuDatTruoc phieu : danhSachPhieuQuaHan) {
				// ✅ CHỈ CẬP NHẬT phiếu "Chưa thanh toán" quá hạn
				if (phieu.getTrangThai().equals("Chưa thanh toán")) {
					boolean thanhCong = phieuDatTruocDAO.capNhatTrangThaiPhieu(phieu.getMa(), "Đã hủy");
					if (thanhCong)
						soLuongCapNhat++;
				}
			}

			if (soLuongCapNhat > 0) {
				System.out.println(String.format("✓ Đã tự động hủy %d phiếu quá hạn nhận", soLuongCapNhat));
			}
		} catch (Exception e) {
			System.err.println("❌ Lỗi kiểm tra phiếu quá hạn: " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * Tải danh sách phiếu đặt trước để hiển thị lên bảng
	 */
	public void taiDanhSachPhieuDatTruoc() {
		try {
			List<PhieuDatTruoc> danhSach = phieuDatTruocDAO.layTatCaPhieuDatTruoc();

			if (danhSach != null && !danhSach.isEmpty()) {
				giaoDien.hienThiDanhSachPhieuDatTruoc(danhSach);
				System.out.println("✓ Đã tải " + danhSach.size() + " phiếu đặt trước");
			} else {
				giaoDien.hienThiDanhSachPhieuDatTruoc(new ArrayList<>());
				System.out.println("Không có phiếu đặt trước nào");
			}
		} catch (Exception e) {
			hienThiLoi("Lỗi tải danh sách phiếu: " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * Cập nhật trạng thái phiếu khi thay đổi từ ComboBox trong bảng
	 */
	public void capNhatTrangThaiPhieuTuBang(String maPhieu, String trangThaiMoi) {
		try {
			// Lấy trạng thái hiện tại từ database
			PhieuDatTruoc phieu = phieuDatTruocDAO.layPhieuDatTruocTheoMa(maPhieu);
			if (phieu == null) {
				hienThiLoi("Không tìm thấy phiếu!");
				return;
			}

			String trangThaiCu = phieu.getTrangThai();

			// Nếu trạng thái không đổi thì bỏ qua
			if (trangThaiCu.equals(trangThaiMoi)) {
				System.out.println("Trạng thái không thay đổi: " + trangThaiCu);
				return;
			}

			// ✅ KIỂM TRA QUY TẮC CHUYỂN TRẠNG THÁI

			// Quy tắc 1: Không thay đổi phiếu đã thanh toán
			if (trangThaiCu.equals("Đã thanh toán")) {
				hienThiLoi("Không thể thay đổi trạng thái phiếu đã thanh toán!");
				taiLaiDanhSachTheoBoLoc();
				return;
			}

			// Quy tắc 2: Không chuyển từ "Đã hủy" về "Chưa thanh toán"
			if (trangThaiCu.equals("Đã hủy") && trangThaiMoi.equals("Chưa thanh toán")) {
				hienThiLoi(" Không thể khôi phục phiếu đã hủy về 'Chưa thanh toán'!");
				taiLaiDanhSachTheoBoLoc();
				return;
			}

			// Quy tắc 3: Kiểm tra ngày hết hạn khi chuyển từ "Đã hủy" sang "Đã thanh toán"
			if (trangThaiCu.equals("Đã hủy") && trangThaiMoi.equals("Đã thanh toán")) {
				LocalDate ngayHienTai = LocalDate.now();
				if (phieu.getNgayNhanDuKien() != null && phieu.getNgayNhanDuKien().isBefore(ngayHienTai)) {

					int confirm = JOptionPane.showConfirmDialog(giaoDien,
							"Phiếu này đã quá ngày nhận dự kiến!\n\n" + "Bạn vẫn muốn chuyển sang 'Đã thanh toán'?",
							"Cảnh báo", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

					if (confirm != JOptionPane.YES_OPTION) {
						taiLaiDanhSachTheoBoLoc();
						return;
					}
				}
			}

			// ✅ XÁC NHẬN THAY ĐỔI
			int xacNhan = JOptionPane
					.showConfirmDialog(giaoDien,
							String.format("Xác nhận thay đổi trạng thái?\n\n" + "• Mã phiếu: %s\n" + "• Từ: %s\n"
									+ "• Sang: %s", maPhieu, trangThaiCu, trangThaiMoi),
							"Xác nhận thay đổi trạng thái", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

			if (xacNhan != JOptionPane.YES_OPTION) {
				System.out.println(" Người dùng hủy thay đổi");
				taiLaiDanhSachTheoBoLoc();
				return;
			}

			// ✅ CẬP NHẬT TRẠNG THÁI VÀO DATABASE
			boolean thanhCong = phieuDatTruocDAO.capNhatTrangThaiPhieu(maPhieu, trangThaiMoi);

			if (thanhCong) {
				System.out.println(String.format(" Đã cập nhật: %s | %s → %s", maPhieu, trangThaiCu, trangThaiMoi));

				hienThiThongBao(String.format(" Đã cập nhật trạng thái phiếu %s\n• Từ: %s\n• Sang: %s", maPhieu,
						trangThaiCu, trangThaiMoi));

				// Reload lại danh sách với bộ lọc hiện tại
				taiLaiDanhSachTheoBoLoc();
			} else {
				hienThiLoi(" Không thể cập nhật trạng thái phiếu!");
				taiLaiDanhSachTheoBoLoc();
			}

		} catch (Exception e) {
			System.err.println(" Lỗi cập nhật trạng thái: " + e.getMessage());
			e.printStackTrace();
			hienThiLoi("Lỗi cập nhật trạng thái: " + e.getMessage());
			taiLaiDanhSachTheoBoLoc();
		}
	}

	private void taiLaiDanhSachTheoBoLoc() {
		try {
			JComboBox<String> cboLocTrangThai = giaoDien.getCboLocTrangThai();
			if (cboLocTrangThai == null) {
				taiDanhSachPhieuDatTruoc();
				return;
			}

			String trangThaiChon = (String) cboLocTrangThai.getSelectedItem();
			if (trangThaiChon == null || trangThaiChon.equals("Tất cả trạng thái")) {
				taiDanhSachPhieuDatTruoc();
			} else {
				List<PhieuDatTruoc> danhSach = phieuDatTruocDAO.layPhieuTheoTrangThai(trangThaiChon);
				giaoDien.hienThiDanhSachPhieuDatTruoc(danhSach);
				System.out.println("Đã reload danh sách với bộ lọc: " + trangThaiChon);
			}
		} catch (Exception e) {
			System.err.println(" Lỗi reload danh sách: " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * Xử lý thanh toán phiếu đặt trước
	 */
	public void xuLyThanhToanPhieu(String maPhieu) {
		try {
			PhieuDatTruoc phieu = phieuDatTruocDAO.layPhieuDatTruocTheoMa(maPhieu);

			if (phieu == null) {
				hienThiLoi("Không tìm thấy phiếu đặt trước!");
				return;
			}

			if (phieu.getTrangThai().equals("Đã thanh toán")) {
				hienThiThongBao("Phiếu này đã được thanh toán trước đó!");
				return;
			}

			if (phieu.getTrangThai().equals("Đã hủy")) {
				hienThiLoi("Không thể thanh toán phiếu đã hủy!");
				return;
			}

			// ✅ LẤY CHI TIẾT TRƯỚC KHI CẬP NHẬT
			List<ChiTietPhieuDatTruoc> danhSachChiTiet = phieuDatTruocDAO.layChiTietPhieuTheoMa(maPhieu);

			int xacNhan = JOptionPane.showConfirmDialog(giaoDien,
					"Xác nhận thanh toán phiếu đặt trước?\n\nMã phiếu: " + maPhieu, "Xác nhận thanh toán",
					JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

			if (xacNhan == JOptionPane.YES_OPTION) {
				boolean thanhCong = phieuDatTruocDAO.capNhatTrangThaiPhieu(maPhieu, "Đã thanh toán");

				if (thanhCong) {
					hienThiThongBao("Thanh toán thành công!");

					// ✅ IN PHIẾU NẾU CHECKBOX ĐƯỢC CHỌN
					if (giaoDien.getChkInPhieuDatTruoc().isSelected()) {
						inPhieuDatTruocTuDong(phieu, danhSachChiTiet);
					}

					// Reload danh sách
					taiDanhSachPhieuDatTruoc();
					lamMoiForm();
				} else {
					hienThiLoi("Không thể thanh toán phiếu!");
				}
			}
		} catch (Exception e) {
			hienThiLoi("Lỗi thanh toán: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private PhieuDatTruoc taoPhieuDatTruocTuGiaoDien() {
	    PhieuDatTruoc phieu = new PhieuDatTruoc();
	    phieu.setMa(giaoDien.getTxtMaPhieu().getText());
	    phieu.setThoiGianLap(LocalDateTime.now());
	    
	    TaiKhoan taiKhoan = QuanLyPhien.layTheBien().layTaiKhoanDangNhap();
	    
	    if (taiKhoan != null && taiKhoan.getNhanVien() != null) {
	        NhanVien nhanVien = new NhanVien();
	        nhanVien.setMa(taiKhoan.getNhanVien().getMa());
	        nhanVien.setHoTen(taiKhoan.getNhanVien().getHoTen());
	        phieu.setNhanVien(nhanVien);
	    } else {
	        // Fallback: lấy từ label giao diện
	        NhanVien nhanVien = new NhanVien();
	        nhanVien.setMa(maNhanVienHienTai);
	        
	        if (giaoDien.getLblNguoiDung() != null) {
	            nhanVien.setHoTen(giaoDien.getLblNguoiDung().getText());
	        }
	        
	        phieu.setNhanVien(nhanVien);
	    }
	    
	    KhachHang khachHang = giaoDien.getKhachHangDaChon();
	    if (khachHang == null) {
	        khachHang = phieuDatTruocDAO.layKhachHangTheoMa("KH00000000");
	    }
	    phieu.setKhachHang(khachHang);
	    
	    // Lấy ngày nhận dự kiến
	    JDateChooser dateNgayNhan = giaoDien.getDateNgayNhanDuKien();
	    if (dateNgayNhan != null && dateNgayNhan.getDate() != null) {
	        LocalDate ngayNhan = new java.sql.Date(dateNgayNhan.getDate().getTime()).toLocalDate();
	        phieu.setNgayNhanDuKien(ngayNhan);
	    }
	    
	    phieu.setThueVAT(layGiaTriTien(giaoDien.getTxtThueVAT()));
	    phieu.setGiamGia(layGiaTriTien(giaoDien.getTxtGiamGia()));
	    phieu.setPhuongThucThanhToan(giaoDien.layPhuongThucThanhToanDaChon());
	    phieu.setTienKhachTra(layGiaTriTien(giaoDien.getTxtTienDatCoc()));
	    
	    // Trạng thái mặc định khi tạo mới
	    phieu.setTrangThai("Chưa thanh toán");
	    
	    phieu.setGhiChu(giaoDien.layGhiChu());
	    
	    return phieu;
	}

	/**
	 * Kiểm tra số lượng tồn kho của thuốc
	 */
	/**
	 * Kiểm tra số lượng tồn kho của thuốc
	 * 
	 * @param maThuoc        Mã thuốc cần kiểm tra
	 * @param soLuongMuonDat Số lượng muốn đặt trước
	 * @return true nếu đủ tồn kho, false nếu không đủ
	 */
	private boolean kiemTraTonKho(String maThuoc, int soLuongMuonDat) {
		try {
			Thuoc thuoc = phieuDatTruocDAO.layThuocTheoMa(maThuoc);
			if (thuoc == null) {
				hienThiLoi("Không tìm thấy thông tin thuốc!");
				return false;
			}

			int soLuongTon = thuoc.getSoLuong();

			if (soLuongMuonDat > soLuongTon) {
				hienThiLoi(String.format(
						"⚠ Số lượng đặt trước vượt quá tồn kho!\n\n" + "• Thuốc: %s\n" + "• Số lượng tồn: %d %s\n"
								+ "• Số lượng muốn đặt: %d %s\n\n" + "➤ Số lượng tối đa có thể đặt: %d %s",
						thuoc.getTenThuoc(), soLuongTon,
						thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getTenDonViTinh() : "", soLuongMuonDat,
						thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getTenDonViTinh() : "", soLuongTon,
						thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getTenDonViTinh() : ""));
				return false;
			}

			return true;
		} catch (Exception e) {
			hienThiLoi("Lỗi kiểm tra tồn kho: " + e.getMessage());
			return false;
		}
	}

	private List<ChiTietPhieuDatTruoc> taoChiTietPhieuDatTruocTuGiaoDien() {
		List<ChiTietPhieuDatTruoc> danhSachChiTiet = new ArrayList<>();
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		String maPhieu = giaoDien.getTxtMaPhieu().getText();

		for (int i = 0; i < mauBang.getRowCount(); i++) {
			ChiTietPhieuDatTruoc chiTiet = taoChiTietTuHang(i, maPhieu);
			if (chiTiet != null) {
				danhSachChiTiet.add(chiTiet);
			}
		}

		return danhSachChiTiet;
	}

	private ChiTietPhieuDatTruoc taoChiTietTuHang(int hang, String maPhieu) {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		try {
			ChiTietPhieuDatTruoc chiTiet = new ChiTietPhieuDatTruoc();

			PhieuDatTruoc phieu = new PhieuDatTruoc();
			phieu.setMa(maPhieu);
			chiTiet.setPhieuDatTruoc(phieu);

			String maThuoc = mauBang.getValueAt(hang, 1).toString();
			String tenThuocInfo = mauBang.getValueAt(hang, 2).toString();
			String[] parts = tenThuocInfo.split("\\n");

			Thuoc thuoc = phieuDatTruocDAO.layThuocTheoMa(maThuoc);
			if (thuoc == null) {
				System.err.println("⚠ Không tìm thấy thuốc: " + maThuoc);
				return null;
			}
			chiTiet.setThuoc(thuoc);

			String lieuDung = parts.length >= 2 ? parts[1] : giaoDien.getLieuDungMacDinh();
			chiTiet.setLieuDung(lieuDung);

			chiTiet.setSoLuong(Integer.parseInt(mauBang.getValueAt(hang, 4).toString()));
			chiTiet.setDonGia(layGiaTriTu(mauBang.getValueAt(hang, 5).toString()));

			System.out.println(String.format("Chi tiết: %s - %d %s - Giá %s đ", thuoc.getTenThuoc(),
					chiTiet.getSoLuong(), thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getTenDonViTinh() : "N/A",
					dinhDangTien.format(chiTiet.getDonGia())));

			return chiTiet;
		} catch (Exception e) {
			System.err.println("Lỗi tạo chi tiết tại hàng " + hang + ": " + e.getMessage());
			e.printStackTrace();
			return null;
		}
	}

	// ==================== LÀM MỚI FORM ====================
	public void lamMoiForm() {
		xoaToanBoDuLieuForm();
		taoMaPhieuDatTruocMoi();
		capNhatThoiGianLapPhieu();
		khoiTaoKhachVangLai();

		// BẬT LẠI các nút và cho phép tạo phiếu mới
		giaoDien.getBtnDatTruoc().setEnabled(true);
		giaoDien.getBtnDatTruoc().setText("Đặt trước");
		giaoDien.getTxtKhachHang().setEditable(true);

		if (giaoDien.getDateNgayNhanDuKien() != null) {
			giaoDien.getDateNgayNhanDuKien().setEnabled(true);
		}

		// Bỏ chọn hàng trong bảng danh sách
		JTable tblDanhSach = giaoDien.getTblDanhSachPhieu();
		if (tblDanhSach != null) {
			tblDanhSach.clearSelection();
		}

		System.out.println(" Đã làm mới form - sẵn sàng tạo phiếu mới");
	}

	private void xoaToanBoDuLieuForm() {
		// Xóa bảng thuốc
		giaoDien.xoaTatCaThuoc();

		// Reset các trường nhập liệu
		resetCacTruongNhapLieu();

		// Reset tìm kiếm
		JTextField txtTimKiem = giaoDien.getTxtTimKiem();
		if (txtTimKiem != null) {
			txtTimKiem.setText(TIM_KIEM_MAC_DINH);
			txtTimKiem.setForeground(new Color(150, 150, 150));
		}

		// Reset ngày nhận dự kiến
		JDateChooser dateNgayNhan = giaoDien.getDateNgayNhanDuKien();
		if (dateNgayNhan != null) {
			dateNgayNhan.setDate(null);
		}

		// Ẩn panel điểm tích lũy
		JPanel pnlDiemTichLuy = giaoDien.getPnlDiemTichLuy();
		if (pnlDiemTichLuy != null) {
			pnlDiemTichLuy.setVisible(false);
		}
	}

	private void resetCacTruongNhapLieu() {
		capNhatGiaTriTien(giaoDien.getTxtGiamGia(), 0);
		capNhatGiaTriTien(giaoDien.getTxtTienDatCoc(), 0);
		capNhatGiaTriTien(giaoDien.getTxtTongTien(), 0);
		capNhatGiaTriTien(giaoDien.getTxtKhachCanTra(), 0);
		capNhatGiaTriTien(giaoDien.getTxtTienConLai(), 0);

		JTextArea txaGhiChu = giaoDien.getTxaGhiChu();
		if (txaGhiChu != null) {
			txaGhiChu.setText(GHI_CHU_MAC_DINH);
			txaGhiChu.setForeground(new Color(150, 150, 150));
		}
	}

	// ==================== TẠO MÃ VÀ THỜI GIAN ====================
	private void taoMaPhieuDatTruocMoi() {
		try {
			String maMoi = phieuDatTruocDAO.taoMaPhieuDatTruocTuDongAnToan();
			JTextField txtMaPhieu = giaoDien.getTxtMaPhieu();
			if (txtMaPhieu != null) {
				txtMaPhieu.setText(maMoi);
				System.out.println("✓ Đã tạo mã phiếu đặt trước: " + maMoi);
			}
		} catch (Exception e) {
			hienThiLoi("Lỗi tạo mã phiếu: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private void capNhatThoiGianLapPhieu() {
		JTextField txtThoiGian = giaoDien.getTxtThoiGianLap();
		if (txtThoiGian != null) {
			String thoiGian = LocalDateTime.now().format(dinhDangNgayGio);
			txtThoiGian.setText(thoiGian);
		}
	}

	// ==================== UTILITIES ====================
	private void xoaActionListenerCu(AbstractButton button) {
		if (button == null)
			return;
		for (java.awt.event.ActionListener listener : button.getActionListeners()) {
			button.removeActionListener(listener);
		}
	}

	private void hienThiThongBao(String thongDiep) {
		SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(giaoDien, thongDiep, "Thành công",
				JOptionPane.INFORMATION_MESSAGE));
	}

	private void hienThiLoi(String thongDiep) {
		SwingUtilities.invokeLater(
				() -> JOptionPane.showMessageDialog(giaoDien, thongDiep, "Lỗi", JOptionPane.ERROR_MESSAGE));
	}

	public void xuLyDoiDiem() {
		KhachHang khachHang = giaoDien.getKhachHangDaChon();

		if (khachHang == null || khachHang.getMa().equals("KH00000000")) {
			hienThiLoi("Khách vãng lai không có điểm tích lũy!");
			return;
		}

		int diemHienTai = khachHang.getDiemTichLuy();
		if (diemHienTai <= 0) {
			hienThiLoi("Khách hàng không có điểm để đổi!");
			return;
		}

		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null || mauBang.getRowCount() == 0) {
			hienThiLoi("Vui lòng thêm thuốc vào phiếu đặt trước trước khi đổi điểm!");
			return;
		}

		double tienGiamGia = diemHienTai * 10.0;
		double tongTien = layGiaTriTien(giaoDien.getTxtTongTien());
		double giamGiaHienTai = layGiaTriTien(giaoDien.getTxtGiamGia());
		double giaTriToiDa = tongTien - giamGiaHienTai;

		if (tongTien <= 0) {
			hienThiLoi("Phiếu đặt trước chưa có giá trị!\nVui lòng thêm thuốc trước khi đổi điểm.");
			return;
		}

		if (tienGiamGia > giaTriToiDa) {
			hienThiLoi(String.format("Số điểm quá lớn so với giá trị phiếu!\n\n" + "• Điểm hiện có: %d điểm\n"
					+ "• Giá trị quy đổi: %s VNĐ\n" + "• Tổng tiền phiếu: %s VNĐ\n" + "• Có thể giảm tối đa: %s VNĐ",
					diemHienTai, dinhDangTien(tienGiamGia), dinhDangTien(tongTien), dinhDangTien(giaTriToiDa)));
			return;
		}

		int confirmResult = JOptionPane.showConfirmDialog(giaoDien,
				String.format("Đổi TẤT CẢ điểm tích lũy?\n\n" + "• Điểm hiện có: %d điểm\n"
						+ "• Giá trị quy đổi: %s VNĐ\n" + "• Quy tắc: 100 điểm = 1,000 VNĐ", diemHienTai,
						dinhDangTien(tienGiamGia)),
				"Xác nhận đổi điểm", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

		if (confirmResult != JOptionPane.YES_OPTION) {
			return;
		}

		double giamGiaMoi = giamGiaHienTai + tienGiamGia;
		giaoDien.getTxtGiamGia().setText(dinhDangTien(giamGiaMoi));

		khachHang.setDiemTichLuy(0);
		giaoDien.getLblDiemTichLuy().setText("Điểm tích lũy: 0");

		if (giaoDien.getBtnDoiDiem() != null) {
			giaoDien.getBtnDoiDiem().setEnabled(false);
		}

		capNhatTongTienPhieu();

		hienThiThongBao(String.format("Đã đổi %d điểm thành %s VNĐ giảm giá!", diemHienTai, dinhDangTien(tienGiamGia)));

		System.out.println(String.format("✓ Đổi điểm cho phiếu đặt trước: %d điểm → %s VNĐ", diemHienTai,
				dinhDangTien(tienGiamGia)));
	}

	private double tinhTongThueVAT() {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null)
			return 0;

		double tongThue = 0;

		for (int i = 0; i < mauBang.getRowCount(); i++) {
			try {
				// Lấy mã thuốc từ cột 1
				String maThuoc = mauBang.getValueAt(i, 1).toString();

				// Lấy thông tin thuốc từ DAO
				Thuoc thuoc = phieuDatTruocDAO.layThuocTheoMa(maThuoc);
				if (thuoc == null) {
					System.err.println("⚠ Không tìm thấy thuốc: " + maThuoc);
					continue;
				}

				// Lấy số lượng từ cột 4
				int soLuong = Integer.parseInt(mauBang.getValueAt(i, 4).toString());

				// Lấy đơn giá từ cột 5 (sử dụng hàm layGiaTriTu)
				double donGia = layGiaTriTu(mauBang.getValueAt(i, 5).toString());

				// Tính thuế cho dòng này
				double thueVAT = layThueVAT(thuoc);
				double thanhTienChuaThue = soLuong * donGia;
				double tienThue = thanhTienChuaThue * thueVAT;

				tongThue += tienThue;

			} catch (Exception e) {
				System.err.println("Lỗi tính thuế tại hàng " + i + ": " + e.getMessage());
				e.printStackTrace();
			}
		}

		return tongThue;
	}

	private double layThueVAT(Thuoc thuoc) {
		if (thuoc == null || thuoc.getNhomThuoc() == null) {
			return 0.05; // Mặc định 5%
		}

		String maNhomThuoc = thuoc.getNhomThuoc().getMa();

		// Kiểm tra nếu là nhóm vật tư y tế
		if ("NT00000019".equals(maNhomThuoc)) {
			return 0.08; // 8% cho vật tư y tế
		}

		return 0.05; // 5% cho các nhóm khác
	}

	private String dinhDangTien(double soTien) {
		return dinhDangTien.format(soTien);
	}

	// ==================== IN HÓA ĐƠN TỰ ĐỘNG ====================
	private void inPhieuDatTruocTuDong(PhieuDatTruoc PhieuDatTruoc, List<ChiTietPhieuDatTruoc> danhSachChiTiet) {
		try {
			// Tạo JFileChooser để chọn nơi lưu
			javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
			chooser.setDialogTitle("Chọn nơi lưu phiêu đặt trước PDF");
			chooser.setSelectedFile(new java.io.File(PhieuDatTruoc.getMa() + ".pdf"));

			int ketQua = chooser.showSaveDialog(giaoDien);

			if (ketQua == javax.swing.JFileChooser.APPROVE_OPTION) {
				java.io.File fileOut = chooser.getSelectedFile();

				// Đảm bảo file có đuôi .pdf
				if (!fileOut.getName().toLowerCase().endsWith(".pdf")) {
					fileOut = new java.io.File(fileOut.getAbsolutePath() + ".pdf");
				}

				// Gọi hàm xuất PDF (giống TimKiemHoaDonForm)
				utils.XuatPhieuDatTruocPDF.xuatPhieuDatTruocPDF(PhieuDatTruoc, danhSachChiTiet, fileOut);

				// Thông báo thành công
				int confirm = JOptionPane.showConfirmDialog(giaoDien,
						"Đã lưu phiếu đặt trước thành công!\n" + "Đường dẫn: " + fileOut.getAbsolutePath() + "\n\n"
								+ "Bạn có muốn mở file PDF không?",
						"Xuất hóa đơn thành công", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);

				// Mở file PDF nếu người dùng chọn Yes
				if (confirm == JOptionPane.YES_OPTION) {
					try {
						if (java.awt.Desktop.isDesktopSupported()) {
							java.awt.Desktop.getDesktop().open(fileOut);
						}
					} catch (Exception ex) {
						System.err.println("Không thể mở file PDF: " + ex.getMessage());
					}
				}

				System.out.println("Đã xuất phiếu đặt trước PDF: " + fileOut.getAbsolutePath());

			} else {
				System.out.println("Người dùng đã hủy việc lưu phiếu đặt trước PDF");
			}

		} catch (Exception e) {
			hienThiLoi("Lỗi khi xuất phiếu đặt trước PDF: " + e.getMessage());
			e.printStackTrace();
		}
	}

	// ==================== GETTERS & SETTERS ====================
	public void datMaNhanVienHienTai(String maNhanVien) {
		if (maNhanVien != null && !maNhanVien.trim().isEmpty()) {
			this.maNhanVienHienTai = maNhanVien;
		}
	}

	public String layMaNhanVienHienTai() {
		return this.maNhanVienHienTai;
	}

	public PhieuDatTruocDAO layPhieuDatTruocDAO() {
		return this.phieuDatTruocDAO;
	}

	// ==================== CLEANUP ====================
	public void dongTaiNguyen() {
		if (boHenThoiTimKiem != null && boHenThoiTimKiem.isRunning()) {
			boHenThoiTimKiem.stop();
		}

		if (phieuDatTruocDAO != null) {
			phieuDatTruocDAO.dongKetNoi();
		}
	}
}