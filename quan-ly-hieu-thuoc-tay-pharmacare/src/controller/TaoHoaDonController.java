package controller;

import java.awt.Color;
import java.awt.Font;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import com.toedter.calendar.JDateChooser;

import dao.DonThuocDAO;
import dao.HoaDonDAO;
import entity.ChiTietDonThuoc;
import entity.ChiTietHoaDon;
import entity.DonThuoc;
import entity.DonViTinh;
import entity.HoaDon;
import entity.KhachHang;
import entity.NhanVien;
import entity.Thuoc;
import gui.forms.TaoHoaDonForm;

public class TaoHoaDonController {

	// ==================== CONSTANTS ====================
	private static final int THOI_GIAN_TRE_TIM_KIEM_MS = 300;
	private static final int DO_DAI_TU_KHOA_TOI_THIEU = 1;
	private static final String GHI_CHU_MAC_DINH = "Ghi chú...";
	private static final String TIM_KIEM_MAC_DINH = "Nhập mã thuốc, tên thuốc";
	private static final String DINH_DANG_TIEN = "#,###";
	private static final String DINH_DANG_NGAY_GIO = "dd/MM/yyyy HH:mm";

	// ==================== ATTRIBUTES ====================
	private final TaoHoaDonForm giaoDien;
	private final DonThuocDAO donThuocDAO;
	private final HoaDonDAO hoaDonDAO;
	private final DecimalFormat dinhDangTien;
	private final DateTimeFormatter dinhDangNgayGio;
	private String maNhanVienHienTai = "NV00000001";
	private Timer boHenThoiTimKiem;

	// ==================== CONSTRUCTOR ====================
	public TaoHoaDonController(TaoHoaDonForm giaoDien) {
		this.giaoDien = giaoDien;
		this.donThuocDAO = new DonThuocDAO();
		this.hoaDonDAO = new HoaDonDAO();
		this.dinhDangTien = new DecimalFormat(DINH_DANG_TIEN);
		this.dinhDangNgayGio = DateTimeFormatter.ofPattern(DINH_DANG_NGAY_GIO);
		khoiTaoController();
	}

	// ==================== INITIALIZATION ====================
	private void khoiTaoController() {
		khoiTaoKhachVangLai();
		taoMaHoaDonMoi();
		capNhatThoiGianLapHoaDon();
		dangKyTatCaSuKien();
	}

	private void dangKyTatCaSuKien() {
		dangKySuKienTimKiem();
		dangKySuKienQuetMa();
		dangKySuKienXoaThuoc();
		dangKySuKienThayDoiBang();
		dangKySuKienThayDoiTien();
		dangKySuKienThanhToan();
		dangKySuKienBanTheoDon();
	}

	// ==================== LOAD DATA ====================
	private void khoiTaoKhachVangLai() {
		try {
			KhachHang khachVangLai = hoaDonDAO.layKhachHangTheoMa("KH00000000");

			if (khachVangLai != null) {
				// SET KHÁCH HÀNG VÀO GIAO DIỆN (gọi qua method private)
				if (giaoDien.getTxtKhachHang() != null) {
					giaoDien.getTxtKhachHang().setText(khachVangLai.getHoTen());
					giaoDien.getTxtKhachHang().setForeground(new Color(150, 150, 150)); // Màu placeholder
				}

				// GÁN TRỰC TIẾP khachHangDaChon (thêm getter/setter trong GUI)
				giaoDien.setKhachHangDaChon(khachVangLai);

				System.out.println("✓ Đã khởi tạo khách vãng lai: " + khachVangLai.getHoTen());
			} else {
				System.err.println("Không tìm thấy khách vãng lai KH00000000 trong DB");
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

		// Đăng ký sự kiện cho nút tìm kiếm icon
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
			JCheckBox chkBanTheoDon = giaoDien.getChkBanTheoDon();
			boolean daBanTheoDon = (chkBanTheoDon != null && chkBanTheoDon.isSelected());

			List<Thuoc> danhSachThuoc = hoaDonDAO.timKiemThuoc(tuKhoa);
			System.out.println("Số thuốc tìm được: " + danhSachThuoc.size());

			// ===== LOGIC MỚI: LỌC DỰA VÀO TRẠNG THÁI CHECKBOX =====
			List<Thuoc> danhSachLoc = new ArrayList<>();
			
			for (Thuoc thuoc : danhSachThuoc) {
				String maNhom = (thuoc.getNhomThuoc() != null) ? thuoc.getNhomThuoc().getMa() : "NULL";
				boolean laThuocBanTheoDon = "NT00000021".equals(maNhom);
				
				System.out.println("  - " + thuoc.getTenThuoc() + " | Nhóm: " + maNhom);

				// TRƯỜNG HỢP 1: Đã tích "Bán theo đơn" → CHỈ LẤY THUỐC NT00000021
				if (daBanTheoDon) {
					if (laThuocBanTheoDon) {
						danhSachLoc.add(thuoc);
						System.out.println("✓ Được thêm (thuốc bán theo đơn)");
					} else {
						System.out.println("✗ BỊ LỌC (không phải thuốc bán theo đơn)");
					}
				} 
				// TRƯỜNG HỢP 2: CHƯA tích "Bán theo đơn" → BỎ QUA THUỐC NT00000021
				else {
					if (!laThuocBanTheoDon) {
						danhSachLoc.add(thuoc);
						System.out.println("✓ Được thêm (thuốc bán lẻ)");
					} else {
						System.out.println("✗ BỊ LỌC (thuốc bán theo đơn)");
					}
				}
			}
			
			danhSachThuoc = danhSachLoc;
			System.out.println("Số thuốc sau khi lọc: " + danhSachThuoc.size());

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
			Thuoc thuoc = hoaDonDAO.layThuocTheoMa(tenThuoc);
			if (thuoc != null) {
				boolean daBanTheoDon = giaoDien.getChkBanTheoDon().isSelected();
				boolean laThuocBanTheoDon = thuoc.getNhomThuoc() != null
						&& thuoc.getNhomThuoc().getMa().equals("NT00000021");

				// Nếu chưa tích "Bán theo đơn" nhưng thuốc thuộc nhóm bán theo đơn
				if (!daBanTheoDon && laThuocBanTheoDon) {
					hienThiLoi("Thuốc này thuộc nhóm BÁN THEO ĐƠN!\n\n" 
						+ "Thuốc: " + thuoc.getTenThuoc() + "\n"
						+ "→ Vui lòng tích checkbox 'Bán theo đơn' để thêm thuốc này.");
					giaoDien.getTxtTimKiem().setText("");
					giaoDien.anKetQuaTimKiem();
					return;
				}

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
			Thuoc thuoc = hoaDonDAO.layThuocTheoMa(maThuoc.trim());
			if (thuoc != null) {
				boolean daBanTheoDon = giaoDien.getChkBanTheoDon().isSelected();
				boolean laThuocBanTheoDon = thuoc.getNhomThuoc() != null
						&& thuoc.getNhomThuoc().getMa().equals("NT00000021");

				// Nếu chưa tích "Bán theo đơn" nhưng thuốc thuộc nhóm bán theo đơn
				if (!daBanTheoDon && laThuocBanTheoDon) {
					hienThiLoi("Thuốc này thuộc nhóm BÁN THEO ĐƠN!\n\n" + "Mã: " + thuoc.getMa() + "\n" + "Tên: "
							+ thuoc.getTenThuoc());
					return;
				}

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
			capNhatTongTienHoaDon();
		});
	}

	private void dangKySuKienThayDoiBang() {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null)
			return;

		mauBang.addTableModelListener(e -> {
			int cot = e.getColumn();
			int hang = e.getFirstRow();

			// Chỉ xử lý khi thay đổi số lượng hoặc liều dùng (cột 2)
			if ((cot == 2 || cot == 4) && hang >= 0) {
				xuLyThayDoiSoLieuTrongBang(hang);
			}
		});
	}

	private void xuLyThayDoiSoLieuTrongBang(int hang) {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();

		try {
			Object valueObj = mauBang.getValueAt(hang, 4);
			String soLuongStr = (valueObj != null) ? valueObj.toString().trim() : "1";
			int soLuongMoi = Integer.parseInt(soLuongStr);

			if (soLuongMoi <= 0) {
				hienThiLoi("Số lượng phải lớn hơn 0!");
				mauBang.setValueAt("1", hang, 4);
				return;
			}

			// KIỂM TRA TỒN KHO
			if (kiemTraSoLuongVuotTonKho(hang, soLuongMoi)) {
				String maThuoc = mauBang.getValueAt(hang, 1).toString();
				Thuoc thuoc = hoaDonDAO.layThuocTheoMa(maThuoc);
				int tonKho = thuoc != null ? thuoc.getSoLuong() : 0;

				hienThiLoi("Số lượng vượt quá tồn kho!\n" + "• Thuốc: " + thuoc.getTenThuoc() + "\n" + "• Tồn kho: "
						+ tonKho + "\n" + "• Đã chọn: " + tinhSoLuongDaChon(maThuoc) + "\n" + "• Tối đa thêm: "
						+ (tonKho - tinhSoLuongDaChon(maThuoc)));

				// Khôi phục số lượng cũ
				int soLuongCu = tinhSoLuongCu(hang);
				mauBang.setValueAt(soLuongCu, hang, 4);
				return;
			}

			capNhatThanhTienChoHang(hang);
			capNhatTongTienHoaDon();

		} catch (NumberFormatException e) {
			hienThiLoi("Vui lòng nhập số hợp lệ!");
			mauBang.setValueAt(1, hang, 4);
		}
	}

	private int tinhSoLuongDaChon(String maThuoc) {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		int tong = 0;
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			if (mauBang.getValueAt(i, 1).toString().equals(maThuoc)) {
				try {
					tong += Integer.parseInt(mauBang.getValueAt(i, 4).toString());
				} catch (Exception ignored) {
				}
			}
		}
		return tong;
	}

	private int tinhSoLuongCu(int hang) {
		// Lấy giá trị trước khi thay đổi (nếu có thể)
		// Nếu không, mặc định 1
		return 1;
	}

	/**
	 * Thêm thuốc mới hoặc tăng số lượng nếu đã có PUBLIC - được gọi từ GUI khi chọn
	 * thuốc từ kết quả tìm kiếm
	 */
	public void themHoacTangSoLuongThuoc(Thuoc thuoc) {
		if (thuoc == null)
			return;
		boolean daBanTheoDon = giaoDien.getChkBanTheoDon().isSelected();
		boolean laThuocBanTheoDon = thuoc.getNhomThuoc() != null && thuoc.getNhomThuoc().getMa().equals("NT00000021");

		if (!daBanTheoDon && laThuocBanTheoDon) {
			hienThiLoi("Không thể thêm thuốc BÁN THEO ĐƠN!\n\n" + "Thuốc: " + thuoc.getTenThuoc());
			return;
		}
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

		// Kiểm tra đơn vị tính
		DonViTinh dvtCoSo = thuoc.getDonViTinh();
		if (dvtCoSo == null) {
			hienThiLoi("Không tìm thấy thông tin đơn vị tính cho thuốc: " + thuoc.getTenThuoc());
			return;
		}

		int stt = mauBang.getRowCount() + 1;

		// Giá từ DB luôn theo đơn vị cơ sở
		double giaBanCoSo = thuoc.getGiaBan();

		// Format cho cột Tên thuốc: TênThuốc\nLiềuDùng
		String tenThuocInfo = String.format("%s\n%s", thuoc.getTenThuoc(), giaoDien.getLieuDungMacDinh());

		// Không tính thuế VAT vào thành tiền
		double thanhTien = 1 * giaBanCoSo; // 1 là số lượng mặc định

		int tonKho = thuoc.getSoLuong();
		String tonKhoText = tonKho + " " + dvtCoSo.getTenDonViTinh();
		Object[] hangMoi = { String.valueOf(stt), thuoc.getMa(), // Cột Mã thuốc
				tenThuocInfo, // Cột Tên thuốc (có liều dùng)
				dvtCoSo.getTenDonViTinh(), 
				1, // Số lượng
				dinhDangTien.format(giaBanCoSo), // Đơn giá
				dinhDangTien.format(thanhTien),
				tonKhoText };

		mauBang.addRow(hangMoi);
		capNhatTongTienHoaDon();

		System.out.println(String.format("✓ Thêm thuốc: %s - ĐVT: %s - Giá: %s đ - Thành tiền: %s đ", 
			    thuoc.getTenThuoc(),
			    dvtCoSo.getTenDonViTinh(), 
			    dinhDangTien.format(giaBanCoSo),
			    dinhDangTien.format(thanhTien)));
	}

	private void tangSoLuongThuocTaiHang(int hang) {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null || hang < 0)
			return;

		try {
			Object value = mauBang.getValueAt(hang, 4);
			int soLuongHienTai;

			// Xử lý cả String và Integer
			if (value instanceof Integer) {
				soLuongHienTai = (Integer) value;
			} else {
				soLuongHienTai = Integer.parseInt(value.toString());
			}

			mauBang.setValueAt(soLuongHienTai + 1, hang, 4); // Set Integer
			capNhatThanhTienChoHang(hang);
			capNhatTongTienHoaDon();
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

			// Không tính thuế VAT vào thành tiền
			double thanhTien = soLuong * donGia;

			mauBang.setValueAt(dinhDangTien.format(thanhTien), hang, 6);

		} catch (Exception e) {
			System.err.println("Lỗi cập nhật thành tiền: " + e.getMessage());
		}
	}

	// ==================== TÍNH TOÁN TIỀN ====================
	private void dangKySuKienThayDoiTien() {
		themSuKienCapNhatTien(giaoDien.getTxtGiamGia());
		themSuKienCapNhatTienThua(giaoDien.getTxtTienKhachDua());
		if (giaoDien.getCboPhuongThucThanhToan() != null) {
			giaoDien.getCboPhuongThucThanhToan().addActionListener(e -> {
				xuLyThayDoiPhuongThucThanhToan();
			});
		}

	}

	private void xuLyThayDoiPhuongThucThanhToan() {
		// TODO Auto-generated method stub
		String phuongThuc = giaoDien.layPhuongThucThanhToanDaChon();

		if (phuongThuc.equals("Chuyển khoản") || phuongThuc.equals("Thẻ")) {
			// Tự động điền tiền khách đưa = khách cần trả
			double khachCanTra = layGiaTriTien(giaoDien.getTxtKhachCanTra());
			capNhatGiaTriTien(giaoDien.getTxtTienKhachDua(), khachCanTra);
			capNhatGiaTriTien(giaoDien.getTxtTienThuaTraKhach(), 0);

			// Disable ô tiền khách đưa (không cho sửa)
			if (giaoDien.getTxtTienKhachDua() != null) {
				giaoDien.getTxtTienKhachDua().setEditable(false);
				giaoDien.getTxtTienKhachDua().setBackground(new Color(245, 245, 245));
			}
		} else {
			// Enable ô tiền khách đưa (cho phép sửa)
			if (giaoDien.getTxtTienKhachDua() != null) {
				giaoDien.getTxtTienKhachDua().setEditable(true);
				giaoDien.getTxtTienKhachDua().setBackground(Color.WHITE);
			}
		}
	}

	private void themSuKienCapNhatTien(JTextField textField) {
		if (textField == null)
			return;

		textField.addKeyListener(new java.awt.event.KeyAdapter() {
			@Override
			public void keyReleased(java.awt.event.KeyEvent e) {
				capNhatTongTienHoaDon();
			}
		});
	}

	private void themSuKienCapNhatTienThua(JTextField textField) {
		if (textField == null)
			return;

		textField.addKeyListener(new java.awt.event.KeyAdapter() {
			@Override
			public void keyReleased(java.awt.event.KeyEvent e) {
				capNhatTienThua();
			}
		});
	}

	public void capNhatTongTienHoaDon() {
	    double tongTienThuoc = tinhTongTienThuoc(); // Tổng tiền chưa thuế
	    double tongThueVAT = tinhTongThueVAT();     // Tổng thuế VAT
	    double giamGia = layGiaTriTien(giaoDien.getTxtGiamGia());
	    
	    // Công thức đúng
	    double khachCanTra = tongTienThuoc + tongThueVAT - giamGia;

	    capNhatGiaTriTien(giaoDien.getTxtTongTien(), tongTienThuoc);
	    capNhatGiaTriTien(giaoDien.getTxtThueVAT(), tongThueVAT);
	    capNhatGiaTriTien(giaoDien.getTxtKhachCanTra(), khachCanTra);
	    capNhatTienThua();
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

	private void capNhatTienThua() {
		double khachCanTra = layGiaTriTien(giaoDien.getTxtKhachCanTra());
		double tienKhachDua = layGiaTriTien(giaoDien.getTxtTienKhachDua());
		double tienThua = tienKhachDua - khachCanTra;

		JTextField txtTienThua = giaoDien.getTxtTienThuaTraKhach();
		if (txtTienThua != null) {
			if (tienThua < 0) {
				// Hiển thị số âm màu đỏ
				txtTienThua.setForeground(Color.RED);
				txtTienThua.setFont(new Font("Segoe UI", Font.BOLD, 14));
			} else {
				// Màu bình thường
				txtTienThua.setForeground(new Color(50, 50, 50));
				txtTienThua.setFont(new Font("Segoe UI", Font.PLAIN, 14));
			}
			capNhatGiaTriTien(txtTienThua, tienThua);
		}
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

	// ==================== BÁN THEO ĐƠN ====================
	private void dangKySuKienBanTheoDon() {
		JCheckBox chkBanTheoDon = giaoDien.getChkBanTheoDon();
		if (chkBanTheoDon == null)
			return;

		chkBanTheoDon.addActionListener(e -> {
			boolean isSelected = chkBanTheoDon.isSelected();
			
			// KIỂM TRA KHI TÍCH CHỌN "BÁN THEO ĐƠN"
			if (isSelected) {
				List<String> danhSachThuocKhongHopLe = kiemTraThuocTrongBangKhongPhaiBanTheoDon();
				
				if (!danhSachThuocKhongHopLe.isEmpty()) {
					// Hiển thị cảnh báo với danh sách thuốc
					StringBuilder thongBao = new StringBuilder();
					thongBao.append("Có thuốc KHÔNG THUỘC nhóm 'Bán theo đơn' trong giỏ hàng!\n\n");
					thongBao.append("Danh sách thuốc:\n");
					for (int i = 0; i < danhSachThuocKhongHopLe.size(); i++) {
						thongBao.append((i + 1)).append(". ").append(danhSachThuocKhongHopLe.get(i)).append("\n");
					}
					thongBao.append("\nBạn muốn:");
					
					String[] options = {"Xóa các thuốc này", "Hủy"};
					int choice = JOptionPane.showOptionDialog(
						giaoDien,
						thongBao.toString(),
						"Xác nhận thay đổi",
						JOptionPane.YES_NO_CANCEL_OPTION,
						JOptionPane.WARNING_MESSAGE,
						null,
						options,
						options[0]
					);
					
					if (choice == 0) {
						// XÓA CÁC THUỐC KHÔNG HỢP LỆ
						xoaThuocKhongPhaiBanTheoDon();
						giaoDien.getPnlBanTheoDon().setVisible(true);
						System.out.println("✓ Đã xóa các thuốc không thuộc nhóm bán theo đơn");
					} else {
						// HỦY - BỎ TÍCH CHECKBOX
						chkBanTheoDon.setSelected(false);
						System.out.println("✓ Người dùng hủy thao tác");
						return;
					}
				} else {
					// Không có thuốc không hợp lệ -> hiển thị panel bình thường
					giaoDien.getPnlBanTheoDon().setVisible(true);
				}
			} 
			// KIỂM TRA KHI BỎ TÍCH "BÁN THEO ĐƠN"
			else {
				List<String> danhSachThuocBanTheoDon = kiemTraThuocTrongBangLaBanTheoDon();
				
				if (!danhSachThuocBanTheoDon.isEmpty()) {
					// Hiển thị cảnh báo với danh sách thuốc bán theo đơn
					StringBuilder thongBao = new StringBuilder();
					thongBao.append("Có thuốc THUỘC nhóm 'Bán theo đơn' trong giỏ hàng!\n\n");
					thongBao.append("Danh sách thuốc:\n");
					for (int i = 0; i < danhSachThuocBanTheoDon.size(); i++) {
						thongBao.append((i + 1)).append(". ").append(danhSachThuocBanTheoDon.get(i)).append("\n");
					}
					thongBao.append("\nBạn muốn:");
					
					String[] options = {"Xóa các thuốc này", "Hủy"};
					int choice = JOptionPane.showOptionDialog(
						giaoDien,
						thongBao.toString(),
						"Xác nhận thay đổi",
						JOptionPane.YES_NO_CANCEL_OPTION,
						JOptionPane.WARNING_MESSAGE,
						null,
						options,
						options[0]
					);
					
					if (choice == 0) {
						// XÓA CÁC THUỐC BÁN THEO ĐƠN
						xoaThuocLaBanTheoDon();
						giaoDien.getPnlBanTheoDon().setVisible(false);
						System.out.println("✓ Đã xóa các thuốc thuộc nhóm bán theo đơn");
					} else {
						// HỦY - GIỮ LẠI TÍCH CHECKBOX
						chkBanTheoDon.setSelected(true);
						giaoDien.getPnlBanTheoDon().setVisible(true);
						System.out.println("✓ Người dùng hủy thao tác");
						return;
					}
				} else {
					// Không có thuốc bán theo đơn -> ẩn panel bình thường
					giaoDien.getPnlBanTheoDon().setVisible(false);
				}
			}
			
			// Cập nhật giao diện
			giaoDien.getPnlTrai().revalidate();
			giaoDien.getPnlTrai().repaint();
			capNhatTongTienHoaDon();
		});
	}

	/**
	 * Kiểm tra và trả về danh sách tên thuốc KHÔNG PHẢI thuộc nhóm bán theo đơn
	 */
	private List<String> kiemTraThuocTrongBangKhongPhaiBanTheoDon() {
		List<String> danhSachThuocKhongHopLe = new ArrayList<>();
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		
		if (mauBang == null) return danhSachThuocKhongHopLe;
		
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			String maThuoc = mauBang.getValueAt(i, 1).toString();
			Thuoc thuoc = hoaDonDAO.layThuocTheoMa(maThuoc);
			
			if (thuoc != null) {
				String maNhom = (thuoc.getNhomThuoc() != null) ? thuoc.getNhomThuoc().getMa() : "NULL";
				boolean laThuocBanTheoDon = "NT00000021".equals(maNhom);
				
				if (!laThuocBanTheoDon) {
					// Lấy tên thuốc từ cột 2 (có thể có \n với liều dùng)
					String tenThuocInfo = mauBang.getValueAt(i, 2).toString();
					String tenThuoc = tenThuocInfo.split("\\n")[0]; // Chỉ lấy tên, bỏ liều dùng
					danhSachThuocKhongHopLe.add(tenThuoc);
				}
			}
		}
		
		return danhSachThuocKhongHopLe;
	}

	/**
	 * Kiểm tra và trả về danh sách tên thuốc THUỘC nhóm bán theo đơn
	 */
	private List<String> kiemTraThuocTrongBangLaBanTheoDon() {
		List<String> danhSachThuocBanTheoDon = new ArrayList<>();
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		
		if (mauBang == null) return danhSachThuocBanTheoDon;
		
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			String maThuoc = mauBang.getValueAt(i, 1).toString();
			Thuoc thuoc = hoaDonDAO.layThuocTheoMa(maThuoc);
			
			if (thuoc != null) {
				String maNhom = (thuoc.getNhomThuoc() != null) ? thuoc.getNhomThuoc().getMa() : "NULL";
				boolean laThuocBanTheoDon = "NT00000021".equals(maNhom);
				
				if (laThuocBanTheoDon) {
					String tenThuocInfo = mauBang.getValueAt(i, 2).toString();
					String tenThuoc = tenThuocInfo.split("\\n")[0];
					danhSachThuocBanTheoDon.add(tenThuoc);
				}
			}
		}
		
		return danhSachThuocBanTheoDon;
	}

	/**
	 * Xóa tất cả các thuốc KHÔNG PHẢI là bán theo đơn khỏi bảng
	 */
	private void xoaThuocKhongPhaiBanTheoDon() {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null) return;
		
		// Duyệt ngược để tránh lỗi index khi xóa
		for (int i = mauBang.getRowCount() - 1; i >= 0; i--) {
			String maThuoc = mauBang.getValueAt(i, 1).toString();
			Thuoc thuoc = hoaDonDAO.layThuocTheoMa(maThuoc);
			
			if (thuoc != null) {
				String maNhom = (thuoc.getNhomThuoc() != null) ? thuoc.getNhomThuoc().getMa() : "NULL";
				boolean laThuocBanTheoDon = "NT00000021".equals(maNhom);
				
				if (!laThuocBanTheoDon) {
					mauBang.removeRow(i);
					System.out.println("Đã xóa thuốc: " + thuoc.getTenThuoc());
				}
			}
		}
		
		// Cập nhật lại STT
		capNhatLaiSTT();
		capNhatTongTienHoaDon();
	}

	/**
	 * Xóa tất cả các thuốc THUỘC nhóm bán theo đơn khỏi bảng
	 */
	private void xoaThuocLaBanTheoDon() {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null) return;
		
		// Duyệt ngược để tránh lỗi index khi xóa
		for (int i = mauBang.getRowCount() - 1; i >= 0; i--) {
			String maThuoc = mauBang.getValueAt(i, 1).toString();
			Thuoc thuoc = hoaDonDAO.layThuocTheoMa(maThuoc);
			
			if (thuoc != null) {
				String maNhom = (thuoc.getNhomThuoc() != null) ? thuoc.getNhomThuoc().getMa() : "NULL";
				boolean laThuocBanTheoDon = "NT00000021".equals(maNhom);
				
				if (laThuocBanTheoDon) {
					mauBang.removeRow(i);
					System.out.println("Đã xóa thuốc bán theo đơn: " + thuoc.getTenThuoc());
				}
			}
		}
		
		// Cập nhật lại STT
		capNhatLaiSTT();
		capNhatTongTienHoaDon();
	}

	/**
	 * Cập nhật lại số thứ tự sau khi xóa
	 */
	private void capNhatLaiSTT() {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null) return;
		
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			mauBang.setValueAt(String.valueOf(i + 1), i, 0);
		}
	}

	// ==================== THÊM PHƯƠNG THỨC KIỂM TRA ====================

	/**
	 * Kiểm tra xem có bán theo đơn hay không
	 */
	private boolean laBanTheoDon() {
		JCheckBox chk = giaoDien.getChkBanTheoDon();
		return chk != null && chk.isSelected();
	}

	/**
	 * Validate thông tin đơn thuốc
	 */
	private boolean kiemTraThongTinDonThuocHopLe() {
		java.util.Map<String, Object> inputs = giaoDien.layTatCaInputFormDonThuoc();

		// REGEX PATTERNS
		final String REGEX_TEN_NGUOI = "^\\p{Lu}\\p{L}*(\\s\\p{Lu}\\p{L}*)*$";
		final String REGEX_TEN_CO_SO = "^\\p{Lu}\\p{L}*(\\s+\\p{Lu}\\p{L}*)*$";
		final String REGEX_CHUAN_DOAN = "^[\\p{L}\\s,]{2,100}$";

		// Chỉ kiểm tra các trường BẮT BUỘC
		String[] camTruongBatBuoc = { "Ngày kê", "Bác sĩ kê đơn", "Cơ sở khám bệnh", "Bệnh nhân" };

		for (String tenTruong : camTruongBatBuoc) {
			Object obj = inputs.get(tenTruong);

			if (obj instanceof JTextField) {
				JTextField txt = (JTextField) obj;
				String giaTri = txt.getText().trim();

				// Kiểm tra rỗng
				if (giaTri.isEmpty()) {
					chuyenVeViewFormDonThuoc();
					hienThiLoi("Vui lòng nhập: " + tenTruong);
					SwingUtilities.invokeLater(() -> txt.requestFocusInWindow());
					return false;
				}

				// KIỂM TRA REGEX
				boolean hopLe = true;
				String thongBaoLoi = "";

				if (tenTruong.equals("Bác sĩ kê đơn") || tenTruong.equals("Bệnh nhân")) {
					hopLe = giaTri.matches(REGEX_TEN_NGUOI);
					thongBaoLoi = "chỉ chấp nhận chữ cái và viết hoa chữ cái đầu";
				} else if (tenTruong.equals("Cơ sở khám bệnh")) {
					hopLe = giaTri.matches(REGEX_TEN_CO_SO);
					thongBaoLoi = "có chấp nhận chữ, số và ký tự, nếu là chữ số thì nên viết hoa chữ cái đầu";
				} else if (tenTruong.equals("Bệnh nhân")) {
					hopLe = giaTri.matches(REGEX_CHUAN_DOAN);
					thongBaoLoi = "chỉ chấp nhận chữ cái";
				}

				if (!hopLe) {
					chuyenVeViewFormDonThuoc();
					hienThiLoi(tenTruong + " không hợp lệ!\n" + thongBaoLoi);
					SwingUtilities.invokeLater(() -> txt.requestFocusInWindow());
					return false;
				}

			} else if (obj instanceof JDateChooser) {
				JDateChooser date = (JDateChooser) obj;

				// KIỂM TRA NGÀY KÊ
				if (date.getDate() == null) {
					chuyenVeViewFormDonThuoc();
					hienThiLoi("Vui lòng chọn: " + tenTruong);
					SwingUtilities.invokeLater(() -> date.requestFocusInWindow());
					return false;
				}

				// KIỂM TRA NGÀY KÊ KHÔNG VƯỢT QUÁ HÔM NAY
				if (tenTruong.equals("Ngày kê")) {
					java.util.Date ngayKe = date.getDate();
					java.util.Date ngayHienTai = new java.util.Date();

					if (ngayKe.after(ngayHienTai)) {
						chuyenVeViewFormDonThuoc();
						hienThiLoi("Ngày kê không được sau ngày hiện tại!");
						SwingUtilities.invokeLater(() -> date.requestFocusInWindow());
						return false;
					}
				}
			}
		}

		// Kiểm tra có ít nhất một thuốc trong bảng
		DefaultTableModel model = giaoDien.getMauBangTheoDonThuoc();
		if (model == null || model.getRowCount() == 0) {
			hienThiLoi("Vui lòng thêm ít nhất một thuốc vào đơn thuốc!");
			return false;
		}

		return true;
	}

	private void chuyenVeViewFormDonThuoc() {
		JPanel pnlFormDonThuoc = giaoDien.getPnlFormDonThuoc();
		JPanel pnlTableDonThuoc = giaoDien.getPnlTableDonThuoc();
		JPanel pnlBanTheoDon = giaoDien.getPnlBanTheoDon();

		if (pnlFormDonThuoc != null && pnlTableDonThuoc != null) {
			// Hiển thị form, ẩn table
			pnlFormDonThuoc.setVisible(true);
			pnlTableDonThuoc.setVisible(false);

			// Revalidate để cập nhật layout
			if (pnlBanTheoDon != null) {
				pnlBanTheoDon.revalidate();
				pnlBanTheoDon.repaint();
			}

			System.out.println("✓ Đã tự động chuyển về view form thông tin đơn thuốc");
		}
	}

	// ==================== THÊM PHƯƠNG THỨC TẠO ĐƠN THUỐC ====================

	/**
	 * Tạo đối tượng DonThuoc từ form
	 */
	private DonThuoc taoDonThuocTuGiaoDien() {
		java.util.Map<String, Object> inputs = giaoDien.layTatCaInputFormDonThuoc();

		DonThuoc donThuoc = new DonThuoc();

		// LẤY MÃ TỪ FORM (đã được set sẵn trong xuLyThanhToan)
		Object objMaDonThuoc = inputs.get("Mã đơn thuốc");
		if (objMaDonThuoc instanceof JTextField) {
			String maDonThuoc = ((JTextField) objMaDonThuoc).getText().trim();
			if (!maDonThuoc.isEmpty()) {
				donThuoc.setMaDonThuoc(maDonThuoc);
			} else {
				// Trường hợp bất thường - không nên xảy ra
				System.err.println("⚠ Mã đơn thuốc rỗng!");
			}
		}

		// Ngày kê - Lấy từ JDateChooser
		Object objNgayKe = inputs.get("Ngày kê");
		if (objNgayKe instanceof JDateChooser) {
			Date ngayKeDate = ((JDateChooser) objNgayKe).getDate();
			if (ngayKeDate != null) {
				donThuoc.setNgayKe(new java.sql.Date(ngayKeDate.getTime()).toLocalDate());
			} else {
				donThuoc.setNgayKe(java.time.LocalDate.now());
			}
		} else {
			donThuoc.setNgayKe(java.time.LocalDate.now());
		}

		// Thông tin bác sĩ và cơ sở
		donThuoc.setTenBacSiKeDon(layGiaTriInput(inputs, "Bác sĩ kê đơn"));
		donThuoc.setTenCoSoKhamBenh(layGiaTriInput(inputs, "Cơ sở khám bệnh"));

		// Thông tin bệnh nhân
		donThuoc.setTenBenhNhan(layGiaTriInput(inputs, "Bệnh nhân"));
		donThuoc.setChuanDoan(layGiaTriInput(inputs, "Chuẩn đoán"));
		donThuoc.setDiaChi(layGiaTriInput(inputs, "Địa chỉ"));

		// Ngày sinh - Lấy từ JDateChooser
		Object objNgaySinh = inputs.get("Ngày sinh");
		if (objNgaySinh instanceof JDateChooser) {
			Date ngaySinhDate = ((JDateChooser) objNgaySinh).getDate();
			if (ngaySinhDate != null) {
				donThuoc.setNgaySinh(new java.sql.Date(ngaySinhDate.getTime()).toLocalDate());
			}
		}

		// Cân nặng
		String canNangStr = layGiaTriInput(inputs, "Cân nặng (kg)");
		try {
			donThuoc.setCanNang(Double.parseDouble(canNangStr));
		} catch (Exception e) {
			donThuoc.setCanNang(0);
		}

		// Giới tính - Lấy từ radio button
		donThuoc.setGioiTinh(layGioiTinhDaChon());

		// Thông tin khác
		donThuoc.setNguoiGiamHo(layGiaTriInput(inputs, "Người giám hộ"));
		donThuoc.setSoCMND(layGiaTriInput(inputs, "CMND"));
		donThuoc.setSoDienThoai(layGiaTriInput(inputs, "Điện thoại"));

		// Bảo hiểm y tế
		donThuoc.setBaoHiemYTe(layBaoHiemYTeDaChon());

		return donThuoc;
	}

	/**
	 * Tạo danh sách chi tiết đơn thuốc từ bảng
	 */
	private List<ChiTietDonThuoc> taoChiTietDonThuocTuGiaoDien(DonThuoc donThuoc) {
		List<ChiTietDonThuoc> danhSach = new ArrayList<>();
		DefaultTableModel model = giaoDien.getMauBangTheoDonThuoc();

		for (int i = 0; i < model.getRowCount(); i++) {
			String tenThuoc = model.getValueAt(i, 2).toString().trim();

			if (tenThuoc.isEmpty()) {
				continue;
			}

			String maThuoc = model.getValueAt(i, 1).toString().trim();

			if (maThuoc.isEmpty()) {
				continue;
			}

			Thuoc thuoc = hoaDonDAO.layThuocTheoMa(maThuoc);

			if (thuoc == null) {
				System.err.println("⚠ Không tìm thấy thuốc: " + maThuoc + " nhưng vẫn tiếp tục lưu");
				thuoc = new Thuoc();
				thuoc.setMa(maThuoc);
				thuoc.setTenThuoc(model.getValueAt(i, 2).toString());
			}

			ChiTietDonThuoc chiTiet = new ChiTietDonThuoc();
			chiTiet.setDonThuoc(donThuoc);
			chiTiet.setThuoc(thuoc);

			String soLuongStr = model.getValueAt(i, 4).toString().replaceAll("[^0-9]", "");
			int soLuong = soLuongStr.isEmpty() ? 1 : Integer.parseInt(soLuongStr);
			chiTiet.setSoLuong(soLuong);

			// KHÔNG CẦN SET ĐVT - đã có trong Thuoc

			String cachDung = model.getValueAt(i, 6).toString().trim();
			chiTiet.setCachDung(cachDung.isEmpty() ? giaoDien.getLieuDungMacDinh() : cachDung);

			chiTiet.setDonGia(thuoc.getGiaBan());

			danhSach.add(chiTiet);

			System.out.println(String.format("Chi tiết đơn thuốc: %s - %d %s", thuoc.getTenThuoc(), soLuong,
					thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getTenDonViTinh() : "N/A"));
		}

		return danhSach;
	}

	// ==================== PHƯƠNG THỨC HỖ TRỢ ====================

	private String layGiaTriInput(java.util.Map<String, Object> inputs, String key) {
		Object obj = inputs.get(key);
		if (obj instanceof JTextField) {
			return ((JTextField) obj).getText().trim();
		}
		return "";
	}

	private String layGioiTinhDaChon() {
		return giaoDien.layGioiTinhDaChon();
	}

	private String layBaoHiemYTeDaChon() {
		return giaoDien.layBaoHiemYTeDaChon();
	}

	// ==================== THANH TOÁN ====================
	private void dangKySuKienThanhToan() {
		if (giaoDien.getBtnThanhToan() == null)
			return;

		xoaActionListenerCu(giaoDien.getBtnThanhToan());
		giaoDien.getBtnThanhToan().addActionListener(e -> xuLyThanhToan());
	}

	private void xuLyThanhToan() {
		if (!kiemTraDuLieuHopLe())
			return;

		// KIỂM TRA BÁN THEO ĐƠN
		if (laBanTheoDon()) {
			if (!kiemTraThongTinDonThuocHopLe()) {
				return;
			}
		}

		try {
			// TẠO MÃ HÓA ĐƠN MỚI NGAY KHI BẮT ĐẦU THANH TOÁN (CHỈ 1 LẦN)
			String maHoaDonMoi = hoaDonDAO.taoMaHoaDonTuDongAnToan();
			giaoDien.getTxtMaHoaDon().setText(maHoaDonMoi);
			System.out.println("✓ Tạo mã hóa đơn mới: " + maHoaDonMoi);

			// 1. Tạo đơn thuốc nếu cần
			DonThuoc donThuoc = null;
			List<ChiTietDonThuoc> danhSachChiTietDonThuoc = null;

			if (laBanTheoDon()) {
				// TẠO MÃ ĐƠN THUỐC MỚI (CHỈ 1 LẦN)
				String maDonThuocMoi = donThuocDAO.taoMaDonThuocTuDong();
				System.out.println("✓ Tạo mã đơn thuốc mới: " + maDonThuocMoi);

				// CẬP NHẬT MÃ VÀO FORM
				java.util.Map<String, Object> inputs = giaoDien.layTatCaInputFormDonThuoc();
				Object objMaDonThuoc = inputs.get("Mã đơn thuốc");
				if (objMaDonThuoc instanceof JTextField) {
					((JTextField) objMaDonThuoc).setText(maDonThuocMoi);
				}

				// Tạo đối tượng đơn thuốc
				donThuoc = taoDonThuocTuGiaoDien();

				// Đảm bảo mã đúng
				donThuoc.setMaDonThuoc(maDonThuocMoi);

				danhSachChiTietDonThuoc = taoChiTietDonThuocTuGiaoDien(donThuoc);

				// Lưu đơn thuốc
				boolean luuDonThuocThanhCong = donThuocDAO.themDonThuocVaChiTiet(donThuoc, danhSachChiTietDonThuoc);

				if (!luuDonThuocThanhCong) {
					hienThiLoi("Lỗi khi lưu đơn thuốc. Vui lòng thử lại!");
					return;
				}

				System.out.println("Đã lưu đơn thuốc: " + donThuoc.getMaDonThuoc());
			}

			// 2. Tạo hóa đơn
			HoaDon hoaDon = taoHoaDonTuGiaoDien(donThuoc);
			List<ChiTietHoaDon> danhSachChiTiet = taoChiTietHoaDonTuGiaoDien();

			System.out.println("Đang lưu hóa đơn: " + hoaDon.getMa());

			boolean thanhCong = hoaDonDAO.themHoaDonVaChiTietCoQuyDoi(hoaDon, danhSachChiTiet);

			if (thanhCong) {
				System.out.println("✓ Lưu hóa đơn thành công: " + hoaDon.getMa());
				xuLyThanhToanThanhCong(hoaDon, danhSachChiTiet);
			} else {
				hienThiLoi("Lỗi khi thanh toán. Vui lòng thử lại!");
			}

		} catch (Exception e) {
			hienThiLoi("Lỗi: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private void xuLyThanhToanThanhCong(HoaDon hoaDon, List<ChiTietHoaDon> danhSachChiTiet) {
		// Cập nhật điểm tích lũy cho khách hàng
		KhachHang khachHang = giaoDien.getKhachHangDaChon();
		if (khachHang != null && !khachHang.getMa().equals("KH00000000")) {
			try {
				// 1. LẤY ĐIỂM HIỆN TẠI TỪ DB (đã được cập nhật = 0 nếu đổi điểm)
				KhachHang khachHangMoiNhat = hoaDonDAO.layKhachHangTheoMa(khachHang.getMa());
				int diemHienTaiTrongDB = khachHangMoiNhat != null ? khachHangMoiNhat.getDiemTichLuy() : 0;

				System.out.println("Điểm hiện tại trong DB: " + diemHienTaiTrongDB);

				// 2. CỘNG ĐIỂM MỚI TỪ HÓA ĐƠN NÀY (1,000 VNĐ = 1 điểm)
				double tongTienTichDiem = layGiaTriTien(giaoDien.getTxtTongTien());
				int diemMoi = (int) (tongTienTichDiem / 1000);

				if (diemMoi > 0) {
					boolean congDiemThanhCong = hoaDonDAO.congDiemTichLuy(khachHang.getMa(), tongTienTichDiem);

					if (congDiemThanhCong) {
						System.out.println(
								String.format("Đã cộng %d điểm mới cho KH: %s", diemMoi, khachHang.getHoTen()));
					} else {
						System.err.println("Lỗi khi cộng điểm mới");
					}
				}

				// 3. CẬP NHẬT HIỂN THỊ TRONG OBJECT (để reset form đúng)
				khachHang.setDiemTichLuy(diemHienTaiTrongDB + diemMoi);

				System.out.println("Tổng điểm sau thanh toán: " + (diemHienTaiTrongDB + diemMoi));

			} catch (Exception e) {
				System.err.println("Lỗi xử lý điểm tích lũy: " + e.getMessage());
				e.printStackTrace();
			}
		}

		hienThiThongBao("Thanh toán thành công!\nMã hóa đơn: " + hoaDon.getMa());

		if (giaoDien.getChkInPhieuTinhTien().isSelected()) {
			inHoaDonTuDong(hoaDon, danhSachChiTiet);
		}

		lamMoiForm();
	}

	private boolean kiemTraDuLieuHopLe() {
		if (!kiemTraKhachHangDaChon()) {
			hienThiLoi("Vui lòng chọn khách hàng!");
			return false;
		}

		if (!kiemTraCoThuocTrongBang()) {
			hienThiLoi("Vui lòng thêm ít nhất một thuốc trong hóa đơn!");
			return false;
		}

		if (!kiemTraSoLieuTatCaHang()) {
			return false;
		}
		if (!kiemTraTienKhachDuaHopLe()) {
			return false;
		}
		return true;
	}

	private boolean kiemTraTienKhachDuaHopLe() {
		double khachCanTra = layGiaTriTien(giaoDien.getTxtKhachCanTra());
		double tienKhachDua = layGiaTriTien(giaoDien.getTxtTienKhachDua());
		double tienThua = layGiaTriTien(giaoDien.getTxtTienThuaTraKhach());

		// KIỂM TRA 1: Tiền khách đưa phải lớn hơn 0 (trừ trường hợp chuyển khoản)
		String phuongThuc = giaoDien.layPhuongThucThanhToanDaChon();

		if (phuongThuc.equals("Tiền mặt")) {
			if (tienKhachDua <= 0) {
				hienThiLoi("Vui lòng nhập tiền khách đưa!");
				// Focus vào ô tiền khách đưa
				SwingUtilities.invokeLater(() -> {
					if (giaoDien.getTxtTienKhachDua() != null) {
						giaoDien.getTxtTienKhachDua().requestFocusInWindow();
					}
				});
				return false;
			}

			// KIỂM TRA 2: Tiền khách đưa phải >= Khách cần trả (tránh tiền thừa âm)
			if (tienKhachDua < khachCanTra) {
				double thieu = khachCanTra - tienKhachDua;
				hienThiLoi(String.format(
						"Tiền khách đưa không đủ!\n\n" + "• Khách cần trả: %s đ\n" + "• Tiền khách đưa: %s đ\n"
								+ "• Còn thiếu: %s đ\n\n" + "Vui lòng nhập đủ số tiền!",
						dinhDangTien(khachCanTra), dinhDangTien(tienKhachDua), dinhDangTien(thieu)));

				// Focus vào ô tiền khách đưa
				SwingUtilities.invokeLater(() -> {
					if (giaoDien.getTxtTienKhachDua() != null) {
						giaoDien.getTxtTienKhachDua().selectAll();
						giaoDien.getTxtTienKhachDua().requestFocusInWindow();
					}
				});
				return false;
			}
		} else if (phuongThuc.equals("Chuyển khoản") || phuongThuc.equals("Thẻ")) {
			// VỚI CHUYỂN KHOẢN/THẺ: Tự động set tiền khách đưa = khách cần trả
			if (tienKhachDua <= 0 || tienKhachDua != khachCanTra) {
				// Tự động điền
				capNhatGiaTriTien(giaoDien.getTxtTienKhachDua(), khachCanTra);
				capNhatGiaTriTien(giaoDien.getTxtTienThuaTraKhach(), 0);
				System.out.println("✓ Tự động set tiền khách đưa = khách cần trả cho " + phuongThuc);
			}
		}

		return true;
	}

	private boolean kiemTraKhachHangDaChon() {
		return giaoDien.getKhachHangDaChon() != null;
	}

	private boolean kiemTraCoThuocTrongBang() {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		return mauBang != null && mauBang.getRowCount() > 0;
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

			return true;
		} catch (Exception e) {
			hienThiLoi("Dữ liệu không hợp lệ ở dòng " + (hang + 1));
			return false;
		}
	}

	private HoaDon taoHoaDonTuGiaoDien(DonThuoc donThuoc) {
		HoaDon hoaDon = new HoaDon();
		hoaDon.setMa(giaoDien.getTxtMaHoaDon().getText());
		hoaDon.setThoiGianLap(LocalDateTime.now());

		NhanVien nhanVien = new NhanVien();
		nhanVien.setMa(maNhanVienHienTai);
		hoaDon.setNhanVien(nhanVien);

		// Lấy khách hàng đã chọn
		KhachHang khachHang = giaoDien.getKhachHangDaChon();
		if (khachHang == null) {
			// Fallback: Lấy khách vãng lai
			khachHang = hoaDonDAO.layKhachHangTheoMa("KH00000000");
		}
		hoaDon.setKhachHang(khachHang);

		hoaDon.setDonThuoc(donThuoc);
		double tongTienThueVAT = layGiaTriTien(giaoDien.getTxtThueVAT());
	    hoaDon.setThueVAT(tongTienThueVAT);
		hoaDon.setGiamGia(layGiaTriTien(giaoDien.getTxtGiamGia()));
		hoaDon.setPhuongThucThanhToan(giaoDien.layPhuongThucThanhToanDaChon());
		hoaDon.setTienKhachTra(layGiaTriTien(giaoDien.getTxtTienKhachDua()));
		hoaDon.setTrangThai("Đã thanh toán");
		hoaDon.setGhiChu(giaoDien.layGhiChu());

		return hoaDon;
	}

	private List<ChiTietHoaDon> taoChiTietHoaDonTuGiaoDien() {
		List<ChiTietHoaDon> danhSachChiTiet = new ArrayList<>();
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		String maHoaDon = giaoDien.getTxtMaHoaDon().getText();

		for (int i = 0; i < mauBang.getRowCount(); i++) {
			ChiTietHoaDon chiTiet = taoChiTietTuHang(i, maHoaDon);
			if (chiTiet != null) {
				danhSachChiTiet.add(chiTiet);
			}
		}

		return danhSachChiTiet;
	}

	private ChiTietHoaDon taoChiTietTuHang(int hang, String maHoaDon) {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		try {
			ChiTietHoaDon chiTiet = new ChiTietHoaDon();

			// Set HoaDon object
			HoaDon hoaDon = new HoaDon();
			hoaDon.setMa(maHoaDon);
			chiTiet.setHoaDon(hoaDon);

			// Get và set Thuoc object
			String maThuoc = mauBang.getValueAt(hang, 1).toString();
			String tenThuocInfo = mauBang.getValueAt(hang, 2).toString();
			String[] parts = tenThuocInfo.split("\\n");

			Thuoc thuoc = hoaDonDAO.layThuocTheoMa(maThuoc);
			if (thuoc == null) {
				System.err.println("Không tìm thấy thuốc: " + maThuoc);
				return null;
			}
			chiTiet.setThuoc(thuoc);

			// Liều dùng
			String lieuDung = parts.length >= 2 ? parts[1] : giaoDien.getLieuDungMacDinh();
			chiTiet.setLieuDung(lieuDung);

			chiTiet.setSoLuong(Integer.parseInt(mauBang.getValueAt(hang, 4).toString()));

			// QUAN TRỌNG: Lấy đơn giá từ cột 5 (đã format) và parse lại
			String donGiaStr = mauBang.getValueAt(hang, 5).toString().replaceAll("[,.]", "");
			double donGia = Double.parseDouble(donGiaStr);

			// KIỂM TRA VÀ ĐIỀU CHỈNH NẾU SAI SÓT (tạm thời)
			if (donGia > thuoc.getGiaBan() * 10) {
				// Nếu đơn giá lớn hơn 10 lần giá gốc -> có thể do lỗi nhập liệu
				System.err.println("Phát hiện đơn giá bất thường: " + donGia + " cho thuốc " + thuoc.getTenThuoc());
				System.err.println("Sử dụng giá từ database: " + thuoc.getGiaBan());
				donGia = thuoc.getGiaBan();
			}

			chiTiet.setDonGia(donGia);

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

	// ==================== IN HÓA ĐƠN TỰ ĐỘNG ====================
	private void inHoaDonTuDong(HoaDon hoaDon, List<ChiTietHoaDon> danhSachChiTiet) {
		try {
			// Tạo JFileChooser để chọn nơi lưu
			javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
			chooser.setDialogTitle("Chọn nơi lưu hóa đơn PDF");
			chooser.setSelectedFile(new java.io.File(hoaDon.getMa() + ".pdf"));

			int ketQua = chooser.showSaveDialog(giaoDien);

			if (ketQua == javax.swing.JFileChooser.APPROVE_OPTION) {
				java.io.File fileOut = chooser.getSelectedFile();

				// Đảm bảo file có đuôi .pdf
				if (!fileOut.getName().toLowerCase().endsWith(".pdf")) {
					fileOut = new java.io.File(fileOut.getAbsolutePath() + ".pdf");
				}

				// Gọi hàm xuất PDF (giống TimKiemHoaDonForm)
				utils.XuatHoaDonPDF.xuatHoaDonPDF(hoaDon, danhSachChiTiet, fileOut);

				// Thông báo thành công
				int confirm = JOptionPane.showConfirmDialog(giaoDien,
						"Đã lưu hóa đơn thành công!\n" + "Đường dẫn: " + fileOut.getAbsolutePath() + "\n\n"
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

				System.out.println("Đã xuất hóa đơn PDF: " + fileOut.getAbsolutePath());

			} else {
				System.out.println("Người dùng đã hủy việc lưu hóa đơn PDF");
			}

		} catch (Exception e) {
			hienThiLoi("Lỗi khi xuất hóa đơn PDF: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private double tinhTongThueVAT() {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null)
			return 0;

		double tongThue = 0;

		for (int i = 0; i < mauBang.getRowCount(); i++) {
			try {
				// Lấy mã thuốc
				String maThuoc = mauBang.getValueAt(i, 1).toString();
				Thuoc thuoc = hoaDonDAO.layThuocTheoMa(maThuoc);

				// Lấy số lượng và đơn giá
				String soLuongStr = mauBang.getValueAt(i, 4).toString().trim();
				String donGiaStr = mauBang.getValueAt(i, 5).toString().replaceAll("[,.]", "");

				int soLuong = Integer.parseInt(soLuongStr);
				double donGia = Double.parseDouble(donGiaStr);

				// Tính thuế cho dòng này
				double thueVAT = layThueVAT(thuoc);
				double thanhTienChuaThue = soLuong * donGia;
				double tienThue = thanhTienChuaThue * thueVAT;

				tongThue += tienThue;

			} catch (Exception e) {
				System.err.println("Lỗi tính thuế tại hàng " + i + ": " + e.getMessage());
			}
		}

		return tongThue;
	}

	// ==================== LÀM MỚI FORM ====================
	public void lamMoiForm() {
		xoaToanBoDuLieuForm();
		taoMaHoaDonMoi();
		capNhatThoiGianLapHoaDon();
		giaoDien.xoaTatCaThuocTheoDon();
	}

	private void xoaToanBoDuLieuForm() {
		giaoDien.xoaTatCaThuoc();
		resetCacTruongNhapLieu();
		giaoDien.resetKhachHang();

		JTextField txtTimKiem = giaoDien.getTxtTimKiem();
		if (txtTimKiem != null) {
			txtTimKiem.setText(TIM_KIEM_MAC_DINH);
			txtTimKiem.setForeground(new Color(150, 150, 150));
		}

		JTextField txtKhachHang = giaoDien.getTxtKhachHang();
		if (txtKhachHang != null) {
			txtKhachHang.setText("Khách vãng lai");
		}

		JPanel pnlDiemTichLuy = giaoDien.getPnlDiemTichLuy();
		if (pnlDiemTichLuy != null) {
			pnlDiemTichLuy.setVisible(false);
		}
	}

	private void resetCacTruongNhapLieu() {
		capNhatGiaTriTien(giaoDien.getTxtGiamGia(), 0);
		capNhatGiaTriTien(giaoDien.getTxtTienKhachDua(), 0);
		capNhatGiaTriTien(giaoDien.getTxtTongTien(), 0);
		capNhatGiaTriTien(giaoDien.getTxtThueVAT(), 0);
		capNhatGiaTriTien(giaoDien.getTxtKhachCanTra(), 0);
		capNhatGiaTriTien(giaoDien.getTxtTienThuaTraKhach(), 0);
		if (giaoDien.getTxtTienThuaTraKhach() != null) {
			giaoDien.getTxtTienThuaTraKhach().setForeground(new Color(50, 50, 50));
			giaoDien.getTxtTienThuaTraKhach().setFont(new Font("Segoe UI", Font.PLAIN, 14));
		}

		if (giaoDien.getTxtTienKhachDua() != null) {
			giaoDien.getTxtTienKhachDua().setEditable(true);
			giaoDien.getTxtTienKhachDua().setBackground(Color.WHITE);
		}

		JTextArea txaGhiChu = giaoDien.getTxaGhiChu();
		if (txaGhiChu != null) {
			txaGhiChu.setText(GHI_CHU_MAC_DINH);
			txaGhiChu.setForeground(new Color(150, 150, 150));
		}

		JCheckBox chkBanTheoDon = giaoDien.getChkBanTheoDon();
		if (chkBanTheoDon != null) {
			chkBanTheoDon.setSelected(false);
			giaoDien.getPnlBanTheoDon().setVisible(false);
		}
		if (giaoDien.getCboPhuongThucThanhToan() != null) {
			giaoDien.getCboPhuongThucThanhToan().setSelectedIndex(0); // "Tiền mặt"
		}
		JCheckBox chkInPhieuTinhTien = giaoDien.getChkInPhieuTinhTien();
		if (chkInPhieuTinhTien != null) {
			chkInPhieuTinhTien.setSelected(false);
		}
	}

	// ==================== TẠO MÃ VÀ THỜI GIAN ====================
	private void taoMaHoaDonMoi() {
		try {
			String maMoi = hoaDonDAO.taoMaHoaDonTuDongAnToan();
			JTextField txtMaHoaDon = giaoDien.getTxtMaHoaDon();
			if (txtMaHoaDon != null) {
				txtMaHoaDon.setText(maMoi);
				System.out.println("✓ Đã tạo mã hóa đơn: " + maMoi);
			}
		} catch (Exception e) {
			hienThiLoi("Lỗi tạo mã hóa đơn: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private void capNhatThoiGianLapHoaDon() {
		JTextField txtThoiGian = giaoDien.getTxtThoiGianLap();
		if (txtThoiGian != null) {
			String thoiGian = LocalDateTime.now().format(dinhDangNgayGio);
			txtThoiGian.setText(thoiGian);
		}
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

	// ==================== UTILITIES ====================
	private void xoaActionListenerCu(AbstractButton button) {
		if (button == null)
			return;
		for (java.awt.event.ActionListener listener : button.getActionListeners()) {
			button.removeActionListener(listener);
		}
	}
	
	private void hienThiThongBao(String thongDiep) {
	    SwingUtilities.invokeLater(() -> 
	        JOptionPane.showMessageDialog(
	            giaoDien, 
	            thongDiep, 
	            "Thông báo", 
	            JOptionPane.INFORMATION_MESSAGE
	        )
	    );
	}

	private void hienThiLoi(String thongDiep) {
		SwingUtilities.invokeLater(
				() -> JOptionPane.showMessageDialog(giaoDien, thongDiep, "Lỗi", JOptionPane.ERROR_MESSAGE));
	}

	private String dinhDangTien(double soTien) {
		return dinhDangTien.format(soTien);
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

	public HoaDonDAO layHoaDonDAO() {
		return this.hoaDonDAO;
	}

	public DonThuocDAO layDonThuocDAO() {
		return this.donThuocDAO;
	}

	// kiểm tra tồn kho
	private boolean kiemTraSoLuongVuotTonKho(int hang, int soLuongMoi) {
		DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
		if (mauBang == null || hang < 0 || hang >= mauBang.getRowCount())
			return false;

		String maThuoc = mauBang.getValueAt(hang, 1).toString();
		Thuoc thuoc = hoaDonDAO.layThuocTheoMa(maThuoc);
		if (thuoc == null)
			return false;

		int tonKho = thuoc.getSoLuong(); // ← Số lượng tồn trong DB

		// Tính tổng số lượng đã chọn của thuốc này (trừ hàng hiện tại)
		int tongDaChon = 0;
		for (int i = 0; i < mauBang.getRowCount(); i++) {
			if (i == hang)
				continue;
			String maTrongBang = mauBang.getValueAt(i, 1).toString();
			if (maTrongBang.equals(maThuoc)) {
				try {
					tongDaChon += Integer.parseInt(mauBang.getValueAt(i, 4).toString());
				} catch (Exception ignored) {
				}
			}
		}

		return (tongDaChon + soLuongMoi) > tonKho;
	}

	// ==================== CLEANUP ====================
	public void dongTaiNguyen() {
		if (boHenThoiTimKiem != null && boHenThoiTimKiem.isRunning()) {
			boHenThoiTimKiem.stop();
		}

		if (hoaDonDAO != null) {
			hoaDonDAO.dongKetNoi();
		}

		// ĐÓNG KẾT NỐI ĐƠN THUỐC DAO
		if (donThuocDAO != null) {
			donThuocDAO.dongKetNoi();
		}
	}
}
