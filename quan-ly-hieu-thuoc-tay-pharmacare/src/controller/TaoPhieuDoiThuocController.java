package controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import dao.PhieuDoiThuocDAO;
import entity.ChiTietHoaDon;
import entity.ChiTietPhieuDoiThuoc;
import entity.HoaDon;
import entity.KhachHang;
import entity.NhanVien;
import entity.PhieuDoiThuoc;
import entity.Thuoc;
import gui.forms.TaoPhieuDoiThuocForm;

/**
 * Controller xử lý logic cho form tạo phiếu đổi thuốc CLEAN VERSION - Tách biệt
 * hoàn toàn khỏi UI
 */
public class TaoPhieuDoiThuocController {
	private TaoPhieuDoiThuocForm view;
	private PhieuDoiThuocDAO dao;

	// Dữ liệu hiện tại
	private HoaDon hoaDonHienTai;
	private List<ChiTietHoaDon> chiTietHoaDonHienTai;
	private KhachHang khachHangHienTai;
	private String maKhachHangHienTai;
	private NhanVien nhanVienHienTai;

	// ==================== CONSTRUCTOR ====================

	public TaoPhieuDoiThuocController(TaoPhieuDoiThuocForm view) {
		this.view = view;
		this.dao = new PhieuDoiThuocDAO();
		this.nhanVienHienTai = layNhanVienHienTai();

		khoiTaoDuLieu();
		ganSuKien();
	}

	// ==================== KHỞI TẠO ====================

	private NhanVien layNhanVienHienTai() {
		// TODO: Thay bằng logic lấy từ session/context thật của bạn
		// Ví dụ: return SessionManager.getInstance().getNhanVienDangNhap();

		// GIẢI PHÁP TẠM THỜI: Lấy nhân viên đầu tiên từ DB
		NhanVien nv = dao.layNhanVienMacDinh();
		if (nv != null) {
			System.out.println("✓ Đã lấy nhân viên: " + nv.getHoTen());
			return nv;
		}

		System.err.println("⚠ CẢNH BÁO: Không tìm thấy nhân viên!");
		return null;
	}

	private void khoiTaoDuLieu() {
		// Tạo mã phiếu đổi tự động
		String maPhieuDoi = dao.taoMaPhieuDoiTuDongAnToan();
		view.getTxtMaPhieuDoi().setText(maPhieuDoi);

		System.out.println("✓ Controller khởi tạo thành công");
	}

	private void ganSuKien() {
		// Sự kiện tìm kiếm hóa đơn
		view.getTxtTimKiem().getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				timKiemHoaDon();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				timKiemHoaDon();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				timKiemHoaDon();
			}
		});

		// Sự kiện tìm kiếm khách hàng
		view.getTxtKhachHang().getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				timKiemKhachHang();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				timKiemKhachHang();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				timKiemKhachHang();
			}
		});

		// Tìm kiếm thuốc
		view.getTxtTimKiemThuoc().getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				timKiemThuoc();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				timKiemThuoc();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				timKiemThuoc();
			}
		});

		// Nút xóa thuốc
		view.getBtnXoaThuoc().addActionListener(e -> view.xoaThuocDaChon());

		// Nút xác nhận
		view.getBtnXacNhan().addActionListener(e -> xacNhanTaoPhieuDoi());
	}

	private void timKiemThuoc() {
		String tuKhoa = view.getTxtTimKiemThuoc().getText().trim();

		if (tuKhoa.isEmpty() || tuKhoa.equals("Tìm thuốc để đổi...")) {
			view.anKetQuaTimKiemThuoc();
			return;
		}

		// Tìm kiếm thuốc từ database
		List<Thuoc> danhSachThuoc = dao.timKiemThuoc(tuKhoa);

		// Chuyển đổi sang định dạng hiển thị
		List<Object[]> ketQua = new ArrayList<>();
		for (Thuoc thuoc : danhSachThuoc) {
			String donViTinh = thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().layTenDonGian() : "";

			ketQua.add(new Object[] { thuoc.getMa(), thuoc.getTenThuoc(), donViTinh, thuoc.getGiaBan(),
					thuoc.getSoLuong() });
		}

		view.hienThiKetQuaTimKiemThuoc(ketQua);
	}

	public void themThuocMoi(String maThuoc) {
		// Lấy thông tin thuốc từ database
		Thuoc thuoc = dao.layThuocTheoMa(maThuoc);
		if (thuoc == null) {
			JOptionPane.showMessageDialog(view, "Không tìm thấy thuốc: " + maThuoc, "Lỗi", JOptionPane.ERROR_MESSAGE);
			return;
		}

		// Kiểm tra tồn kho
		if (thuoc.getSoLuong() <= 0) {
			JOptionPane.showMessageDialog(view, "Thuốc " + thuoc.getTenThuoc() + " đã hết hàng!", "Cảnh báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		// Kiểm tra thuốc đã có trong bảng chưa
		for (int i = 0; i < view.getMauBangThuoc().getRowCount(); i++) {
			String maCoSan = view.getMauBangThuoc().getValueAt(i, 1).toString();
			if (maCoSan.equals(maThuoc)) {
				// Nếu đã có, tăng số lượng
				int soLuongCu = Integer.parseInt(view.getMauBangThuoc().getValueAt(i, 6).toString());
				view.getMauBangThuoc().setValueAt(soLuongCu + 1, i, 6);

				view.anKetQuaTimKiemThuoc();
				view.getTxtTimKiemThuoc().setText("");
				return;
			}
		}

		// Thêm thuốc mới vào bảng
		String hanSuDung = thuoc.getHanSuDung() != null
				? thuoc.getHanSuDung().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
				: "";

		view.themDongThuoc(thuoc.getMa(), thuoc.getTenThuoc(), thuoc.getSoLo(), hanSuDung, thuoc.getDonViTinh(), 1, // Số
																													// lượng
																													// mặc
																													// định
																													// =
																													// 1
				thuoc.getGiaBan());

		// Xóa ô tìm kiếm và đóng popup
		view.anKetQuaTimKiemThuoc();
		view.getTxtTimKiemThuoc().setText("");

		System.out.println("✓ Đã thêm thuốc: " + thuoc.getTenThuoc());
	}

	// ==================== TÌM KIẾM HÓA ĐƠN ====================

	private void timKiemHoaDon() {
		String tuKhoa = view.getTxtTimKiem().getText().trim();

		if (tuKhoa.isEmpty() || tuKhoa.equals("Tìm kiếm hóa đơn theo mã hoặc khách hàng...")) {
			view.anKetQuaTimKiem();
			return;
		}

		// Tìm kiếm từ database
		List<HoaDon> danhSachHoaDon = dao.timKiemHoaDon(tuKhoa, null, null);

		// Chuyển đổi sang định dạng hiển thị
		List<Object[]> ketQua = new ArrayList<>();
		for (HoaDon hd : danhSachHoaDon) {
			String maHD = hd.getMa();
			String tenKH = hd.getKhachHang() != null ? hd.getKhachHang().getHoTen() : "Khách vãng lai";
			String ngayLap = hd.getThoiGianLap() != null
					? hd.getThoiGianLap().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
					: "";

			// Lấy chi tiết hóa đơn để tính tiền
			List<ChiTietHoaDon> chiTietHD = dao.layChiTietHoaDon(maHD);
			double tongTien = tinhTongTienTuChiTiet(chiTietHD);
	        String tongTienStr = dinhDangTien(tongTien);

			ketQua.add(new Object[] { maHD, tenKH, ngayLap, tongTienStr });
		}

		view.hienThiKetQuaTimKiemHoaDon(ketQua);
	}

	// ==================== TÌM KIẾM KHÁCH HÀNG ====================

	private void timKiemKhachHang() {
		String tuKhoa = view.getTxtKhachHang().getText().trim();

		if (tuKhoa.isEmpty() || tuKhoa.equals("Tìm kiếm khách hàng theo mã, tên hoặc SĐT...")) {
			view.anKetQuaTimKiemKhachHang();
			return;
		}

		// Tìm kiếm từ database
		List<KhachHang> danhSachKH = dao.timKiemKhachHang(tuKhoa);

		// Chuyển đổi sang định dạng hiển thị
		List<Object[]> ketQua = new ArrayList<>();
		for (KhachHang kh : danhSachKH) {
			ketQua.add(new Object[] { kh.getMa(), kh.getHoTen(), kh.getSdt() });
		}

	}

	// ==================== TẢI HÓA ĐƠN ====================

	public void taiHoaDon(String maHoaDon) {
		try {
			// Lấy hóa đơn từ database
			HoaDon hoaDon = dao.layHoaDonTheoMa(maHoaDon);
			if (hoaDon == null) {
				JOptionPane.showMessageDialog(view, "Không tìm thấy hóa đơn: " + maHoaDon, "Lỗi",
						JOptionPane.ERROR_MESSAGE);
				return;
			}

			// Lấy chi tiết hóa đơn
			List<ChiTietHoaDon> chiTiet = dao.layChiTietHoaDon(maHoaDon);
			if (chiTiet == null || chiTiet.isEmpty()) {
				JOptionPane.showMessageDialog(view, "Hóa đơn không có chi tiết!", "Lỗi", JOptionPane.ERROR_MESSAGE);
				return;
			}

			// Lưu dữ liệu
			this.hoaDonHienTai = hoaDon;
			this.chiTietHoaDonHienTai = chiTiet;

			// Cập nhật UI
			hienThiThongTinHoaDon(hoaDon, chiTiet);

			System.out.println("✓ Đã tải hóa đơn: " + maHoaDon);

		} catch (Exception e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(view, "Lỗi khi tải hóa đơn: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void hienThiThongTinHoaDon(HoaDon hoaDon, List<ChiTietHoaDon> chiTiet) {
		// Xóa dữ liệu cũ
		view.xoaTatCaThuoc();

		// Hiển thị thông tin hóa đơn
		view.datMaHoaDon(hoaDon.getMa());

		// Hiển thị khách hàng
		if (hoaDon.getKhachHang() != null) {
			KhachHang kh = hoaDon.getKhachHang();
			view.datKhachHang(kh.getMa(), kh.getHoTen(), kh.getSdt());
			this.khachHangHienTai = kh;
			this.maKhachHangHienTai = kh.getMa();
		}

		// Hiển thị chi tiết thuốc (lấy đơn vị tính từ thuốc)
		for (ChiTietHoaDon ct : chiTiet) {
			Thuoc thuoc = ct.getThuoc();
			if (thuoc != null) {
				String hanSuDung = thuoc.getHanSuDung() != null
						? thuoc.getHanSuDung().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
						: "";

				// Đơn vị tính lấy từ thuốc, không cho phép chỉnh sửa
				view.themDongThuoc(thuoc.getMa(), thuoc.getTenThuoc(), thuoc.getSoLo(), hanSuDung, thuoc.getDonViTinh(), // Lấy
																															// đơn
																															// vị
																															// tính
																															// từ
																															// thuốc
						ct.getSoLuong(), ct.getDonGia());
			}
		}

		// Tính và hiển thị tổng tiền
		double tongTienHD = tinhTongTienTuChiTiet(chiTiet);
		double tongTienPhieuDoi = tinhTongTienPhieuDoi();
		double chenhLech = tongTienPhieuDoi - tongTienHD;
		view.capNhatTongTien(tongTienHD, tongTienPhieuDoi, chenhLech);
		SwingUtilities.invokeLater(() -> {
			view.capNhatTongTienPhieuDoi();
		});
	}

	private double tinhTongTienTuChiTiet(List<ChiTietHoaDon> chiTiet) {
		if (chiTiet == null || chiTiet.isEmpty()) {
			return 0;
		}

		double tongTien = 0;
		for (ChiTietHoaDon ct : chiTiet) {
			tongTien += ct.getSoLuong() * ct.getDonGia();
		}

		return tongTien;
	}

	private double tinhTongTienPhieuDoi() {
		double tongTien = 0;

		// Duyệt qua tất cả các dòng trong bảng
		for (int i = 0; i < view.getMauBangThuoc().getRowCount(); i++) {
			try {
				Object objSoLuong = view.getMauBangThuoc().getValueAt(i, 6);
				Object objDonGia = view.getMauBangThuoc().getValueAt(i, 7);

				if (objSoLuong != null && objDonGia != null) {
					int soLuong = 0;
					double donGia = 0;

					// Xử lý số lượng
					if (objSoLuong instanceof Integer) {
						soLuong = (Integer) objSoLuong;
					} else if (objSoLuong instanceof String) {
						String slStr = ((String) objSoLuong).trim();
						if (!slStr.isEmpty()) {
							soLuong = Integer.parseInt(slStr);
						}
					}

					// Xử lý đơn giá
					if (objDonGia instanceof Double) {
						donGia = (Double) objDonGia;
					} else if (objDonGia instanceof String) {
						String dgStr = ((String) objDonGia).replace(".", "").trim();
						if (!dgStr.isEmpty()) {
							donGia = Double.parseDouble(dgStr);
						}
					}

					tongTien += soLuong * donGia;
				}
			} catch (NumberFormatException ex) {
				System.err.println("Lỗi tính tổng tiền dòng " + i + ": " + ex.getMessage());
			}
		}

		return tongTien;
	}

	// ==================== CHỌN KHÁCH HÀNG ====================

	public void chonKhachHang(String maKhachHang) {
		this.maKhachHangHienTai = maKhachHang;

		// Lấy thông tin chi tiết khách hàng
		KhachHang kh = dao.layKhachHangTheoMa(maKhachHang);
		if (kh != null) {
			this.khachHangHienTai = kh;
			System.out.println("✓ Đã chọn khách hàng: " + kh.getHoTen());
		}
	}

// ==================== XÁC NHẬN TẠO PHIẾU ĐỔI ====================

	private void xacNhanTaoPhieuDoi() {
		// Kiểm tra dữ liệu
		if (!kiemTraDuLieu()) {
			return;
		}
		if (!kiemTraTienKhachTra()) {
			return;
		}

		// Xác nhận từ người dùng
		int confirm = JOptionPane.showConfirmDialog(view, "Bạn có chắc chắn muốn tạo phiếu đổi thuốc?", "Xác nhận",
				JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

		if (confirm != JOptionPane.YES_OPTION) {
			return;
		}

		try {
			// Tạo phiếu đổi
			PhieuDoiThuoc phieuDoi = taoPhieuDoiTuForm();

			// Tạo chi tiết phiếu đổi (truyền phieuDoi vào)
			List<ChiTietPhieuDoiThuoc> chiTiet = taoChiTietPhieuDoiTuBang(phieuDoi);

			// Lưu vào database
			boolean thanhCong = dao.themPhieuDoiVaChiTiet(phieuDoi, chiTiet);

			if (thanhCong) {
				JOptionPane.showMessageDialog(view, "Tạo phiếu đổi thuốc thành công!\nMã phiếu: " + phieuDoi.getMa(),
						"Thành công", JOptionPane.INFORMATION_MESSAGE);

				// In phiếu nếu được chọn
				if (view.coInPhieuDoi()) {
					inPhieuDoi(phieuDoi, chiTiet);
				}

				// Làm mới form
				view.lamMoiForm();
				khoiTaoDuLieu();

			} else {
				JOptionPane.showMessageDialog(view, "Lỗi khi lưu phiếu đổi thuốc!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}

		} catch (Exception e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(view, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
		}
	}

	private boolean kiemTraTienKhachTra() {
		try {
			// Lấy tổng tiền hóa đơn
			double tongTienHoaDon = 0;
			String txtTongHD = view.getTxtTongTienHoaDon().getText().replace(".", "").trim();
			if (!txtTongHD.isEmpty()) {
				tongTienHoaDon = Double.parseDouble(txtTongHD);
			}

			// Lấy tổng tiền phiếu đổi
			double tongTienPhieuDoi = 0;
			String txtTongPD = view.getTxtTongTienPhieuDoi().getText().replace(".", "").trim();
			if (!txtTongPD.isEmpty()) {
				tongTienPhieuDoi = Double.parseDouble(txtTongPD);
			}

			// Nếu phiếu đổi rẻ hơn hoặc bằng → không cần kiểm tra
			if (tongTienPhieuDoi <= tongTienHoaDon) {
				return true;
			}

			// Nếu phiếu đổi đắt hơn → kiểm tra tiền khách trả
			double khachCanTra = tongTienPhieuDoi - tongTienHoaDon;
			double tienKhachTra = view.layTienKhachTra();

			// Kiểm tra tiền khách trả có đủ không
			if (tienKhachTra < khachCanTra) {
				double thieu = khachCanTra - tienKhachTra;
				JOptionPane.showMessageDialog(view,
						"Tiền khách trả chưa đủ!\n" + "Khách cần trả: " + dinhDangTien(khachCanTra) + " đ\n"
								+ "Khách đã trả: " + dinhDangTien(tienKhachTra) + " đ\n" + "Còn thiếu: "
								+ dinhDangTien(thieu) + " đ",
						"Cảnh báo", JOptionPane.WARNING_MESSAGE);
				return false;
			}

			return true;

		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(view, "Lỗi định dạng số tiền!\nVui lòng kiểm tra lại.", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			return false;
		}
	}

	private boolean kiemTraDuLieu() {
		// Kiểm tra có hóa đơn
		if (hoaDonHienTai == null) {
			JOptionPane.showMessageDialog(view, "Vui lòng chọn hóa đơn cần đổi thuốc!", "Cảnh báo",
					JOptionPane.WARNING_MESSAGE);
			return false;
		}

		// Kiểm tra có thuốc trong bảng
		if (view.getMauBangThuoc().getRowCount() == 0) {
			JOptionPane.showMessageDialog(view, "Chưa có thuốc nào để đổi!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
			return false;
		}

		// Kiểm tra có thay đổi gì so với hóa đơn gốc
		if (!kiemTraCoThayDoi()) {
			JOptionPane.showMessageDialog(view,
					"Không có thay đổi nào so với hóa đơn gốc!\n" + "Vui lòng thêm/xóa/sửa thuốc để tạo phiếu đổi.",
					"Cảnh báo", JOptionPane.WARNING_MESSAGE);
			return false;
		}

		return true;
	}

	/**
	 * Kiểm tra xem có thay đổi gì so với hóa đơn gốc không Trả về true nếu có thay
	 * đổi, false nếu giống hệt
	 */
	private boolean kiemTraCoThayDoi() {
		// Lấy danh sách thuốc trong phiếu đổi hiện tại
		List<ThuocTrongPhieu> thuocPhieuDoi = new ArrayList<>();
		for (int i = 0; i < view.getMauBangThuoc().getRowCount(); i++) {
			String maThuoc = view.getMauBangThuoc().getValueAt(i, 1).toString();
			int soLuong = Integer.parseInt(view.getMauBangThuoc().getValueAt(i, 6).toString());
			thuocPhieuDoi.add(new ThuocTrongPhieu(maThuoc, soLuong));
		}

		// Lấy danh sách thuốc trong hóa đơn gốc
		List<ThuocTrongPhieu> thuocHoaDon = new ArrayList<>();
		if (chiTietHoaDonHienTai != null) {
			for (ChiTietHoaDon ct : chiTietHoaDonHienTai) {
				thuocHoaDon.add(new ThuocTrongPhieu(ct.getThuoc().getMa(), ct.getSoLuong()));
			}
		}

		// Kiểm tra số lượng thuốc có khác nhau không
		if (thuocPhieuDoi.size() != thuocHoaDon.size()) {
			return true; // Có thêm hoặc bớt thuốc
		}

		// Kiểm tra từng thuốc
		for (ThuocTrongPhieu thuocPD : thuocPhieuDoi) {
			boolean timThay = false;
			for (ThuocTrongPhieu thuocHD : thuocHoaDon) {
				if (thuocPD.maThuoc.equals(thuocHD.maThuoc)) {
					timThay = true;
					// Kiểm tra số lượng có thay đổi không
					if (thuocPD.soLuong != thuocHD.soLuong) {
						return true; // Số lượng thay đổi
					}
					break;
				}
			}
			if (!timThay) {
				return true; // Có thuốc mới không có trong hóa đơn gốc
			}
		}

		// Nếu đến đây nghĩa là giống hệt
		return false;
	}

	/**
	 * Class helper để so sánh thuốc
	 */
	private static class ThuocTrongPhieu {
		String maThuoc;
		int soLuong;

		ThuocTrongPhieu(String maThuoc, int soLuong) {
			this.maThuoc = maThuoc;
			this.soLuong = soLuong;
		}
	}

	private PhieuDoiThuoc taoPhieuDoiTuForm() {
		PhieuDoiThuoc phieuDoi = new PhieuDoiThuoc();

		phieuDoi.setMa(view.layMaPhieuDoi());
		phieuDoi.setThoiGianLap(LocalDateTime.now());
		phieuDoi.setHoaDon(hoaDonHienTai);
		phieuDoi.setNhanVien(nhanVienHienTai);
		phieuDoi.setKhachHang(khachHangHienTai);
		double tienKhachTra = view.layTienKhachTra();
		phieuDoi.setTienKhachTraThem(tienKhachTra);
		phieuDoi.setGhiChu(view.layGhiChu());

		return phieuDoi;
	}

	private List<ChiTietPhieuDoiThuoc> taoChiTietPhieuDoiTuBang(PhieuDoiThuoc phieuDoi) {
		List<ChiTietPhieuDoiThuoc> danhSach = new ArrayList<>();

		for (int i = 0; i < view.getMauBangThuoc().getRowCount(); i++) {
			String maThuoc = view.getMauBangThuoc().getValueAt(i, 1).toString();
			int soLuong = Integer.parseInt(view.getMauBangThuoc().getValueAt(i, 6).toString());
			String donGiaStr = view.getMauBangThuoc().getValueAt(i, 7).toString().replace(".", "");
			double donGia = Double.parseDouble(donGiaStr);

			// Lấy thuốc từ database (có đơn vị tính)
			Thuoc thuoc = dao.layThuocTheoMa(maThuoc);

			if (thuoc != null) {
				ChiTietPhieuDoiThuoc chiTiet = new ChiTietPhieuDoiThuoc();
				chiTiet.setPhieuDoiThuoc(phieuDoi); // Set phiếu đổi
				chiTiet.setThuoc(thuoc); // Thuốc đã có đơn vị tính
				chiTiet.setSoLuong(soLuong);
				chiTiet.setDonGia(donGia);

				danhSach.add(chiTiet);
			}
		}

		return danhSach;
	}

	// ==================== IN PHIẾU ĐỔI ====================

	/**
	 * In phiếu đổi thuốc ra PDF Gọi từ phương thức xacNhanTaoPhieuDoi() khi
	 * checkbox "In phiếu đổi" được tích
	 */
	private void inPhieuDoi(PhieuDoiThuoc phieuDoi, List<ChiTietPhieuDoiThuoc> chiTiet) {
		try {
			// Tính tổng tiền
			double tongTienHoaDon = tinhTongTienTuChiTiet(chiTietHoaDonHienTai);
			double tongTienPhieuDoi = tinhTongTienPhieuDoi();

			// Gọi hàm in tự động
			inPhieuDoiTuDong(phieuDoi, chiTiet, tongTienHoaDon, tongTienPhieuDoi);

			System.out.println("Đã in phiếu đổi: " + phieuDoi.getMa());

		} catch (Exception e) {
			System.err.println("Lỗi khi in phiếu đổi: " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * In phiếu đổi tự động - Tương tự inHoaDonTuDong() trong TaoHoaDonController
	 */
	private void inPhieuDoiTuDong(PhieuDoiThuoc phieuDoi, List<ChiTietPhieuDoiThuoc> chiTiet, double tongTienHoaDon,
			double tongTienPhieuDoi) {
		try {
			// Tạo JFileChooser để chọn nơi lưu
			javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
			chooser.setDialogTitle("Chọn nơi lưu phiếu đổi thuốc PDF");
			chooser.setSelectedFile(new java.io.File(phieuDoi.getMa() + ".pdf"));

			int ketQua = chooser.showSaveDialog(view);

			if (ketQua == javax.swing.JFileChooser.APPROVE_OPTION) {
				java.io.File fileOut = chooser.getSelectedFile();

				// Đảm bảo file có đuôi .pdf
				if (!fileOut.getName().toLowerCase().endsWith(".pdf")) {
					fileOut = new java.io.File(fileOut.getAbsolutePath() + ".pdf");
				}

				entity.HoaDon hoaDonGia = chuyenDoiPhieuDoiThanhHoaDon(phieuDoi, chiTiet);
				List<entity.ChiTietHoaDon> chiTietHD = chuyenDoiChiTietPhieuDoiThanhChiTietHoaDon(chiTiet, hoaDonGia);

				utils.XuatHoaDonPDF.xuatHoaDonPDF(hoaDonGia, chiTietHD, fileOut);

				// Thông báo thành công
				int confirm = JOptionPane.showConfirmDialog(view,
						"Đã lưu phiếu đổi thuốc thành công!\n" + "Đường dẫn: " + fileOut.getAbsolutePath() + "\n\n"
								+ "Bạn có muốn mở file PDF không?",
						"Xuất phiếu đổi thành công", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);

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

				System.out.println("Đã xuất phiếu đổi thuốc PDF: " + fileOut.getAbsolutePath());

			} else {
				System.out.println("Người dùng đã hủy việc lưu phiếu đổi thuốc PDF");
			}

		} catch (Exception e) {
			JOptionPane.showMessageDialog(view, "Lỗi khi xuất phiếu đổi thuốc PDF: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
	}

	// ==================== HELPER METHODS - CHUYỂN ĐỔI DỮ LIỆU ====================

	/**
	 * Chuyển đổi PhieuDoiThuoc thành HoaDon để sử dụng XuatHoaDonPDF
	 */
	private entity.HoaDon chuyenDoiPhieuDoiThanhHoaDon(PhieuDoiThuoc phieuDoi, List<ChiTietPhieuDoiThuoc> chiTiet) {
		entity.HoaDon hoaDon = new entity.HoaDon();

		// Sử dụng mã phiếu đổi làm mã hóa đơn
		hoaDon.setMa("PHIẾU ĐỔI: " + phieuDoi.getMa());
		hoaDon.setThoiGianLap(phieuDoi.getThoiGianLap());
		hoaDon.setNhanVien(phieuDoi.getNhanVien());
		hoaDon.setKhachHang(phieuDoi.getKhachHang());

		// Thông tin thanh toán
		hoaDon.setThueVAT(0); // Phiếu đổi không tính VAT
		hoaDon.setGiamGia(0);
		hoaDon.setPhuongThucThanhToan("Đổi thuốc");
		hoaDon.setGhiChu(phieuDoi.getGhiChu());

		return hoaDon;
	}

	/**
	 * Chuyển đổi danh sách ChiTietPhieuDoiThuoc thành ChiTietHoaDon
	 */
	private List<entity.ChiTietHoaDon> chuyenDoiChiTietPhieuDoiThanhChiTietHoaDon(
			List<ChiTietPhieuDoiThuoc> chiTietPhieuDoi, entity.HoaDon hoaDon) {

		List<entity.ChiTietHoaDon> chiTietHD = new ArrayList<>();

		for (ChiTietPhieuDoiThuoc ct : chiTietPhieuDoi) {
			entity.ChiTietHoaDon chiTiet = new entity.ChiTietHoaDon();

			chiTiet.setHoaDon(hoaDon);
			chiTiet.setThuoc(ct.getThuoc());
			chiTiet.setSoLuong(ct.getSoLuong());
			chiTiet.setDonGia(ct.getDonGia());
			chiTiet.setLieuDung(""); // Phiếu đổi không có liều dùng

			chiTietHD.add(chiTiet);
		}

		return chiTietHD;
	}

	// ==================== HELPER METHODS ====================

	private String dinhDangTien(double soTien) {
		return String.format("%,.0f", soTien).replace(",", ".");
	}
}