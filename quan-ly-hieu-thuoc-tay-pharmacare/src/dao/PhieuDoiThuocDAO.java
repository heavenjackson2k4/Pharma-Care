package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import db.KetNoiDataBase;
import entity.ChiTietHoaDon;
import entity.ChiTietPhieuDoiThuoc;
import entity.DonViTinh;
import entity.HoaDon;
import entity.KhachHang;
import entity.NhanVien;
import entity.PhieuDoiThuoc;
import entity.Thuoc;
import utils.QuyDoiDonViTinh;

/**
 * DAO xử lý các thao tác CSDL liên quan đến phiếu đổi thuốc
 */
public class PhieuDoiThuocDAO {
	private Connection conn;

	// ==================== CONSTRUCTOR & CONNECTION ====================

	public PhieuDoiThuocDAO() {
		this.conn = KetNoiDataBase.layKetNoi();
		if (this.conn == null) {
			KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
			this.conn = ketNoi.ketNoi();
			if (this.conn == null) {
				throw new RuntimeException("Không thể thiết lập kết nối CSDL");
			}
		}
	}

	// ==================== TẠO MÃ TỰ ĐỘNG ====================

	/**
	 * Tạo mã phiếu đổi tự động an toàn
	 */
	public String taoMaPhieuDoiTuDongAnToan() {
		String sql = "SELECT MAX(ma) FROM PhieuDoiThuoc WHERE ma LIKE 'PDT%'";
		try (PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {

			if (rs.next()) {
				String maLonNhat = rs.getString(1);
				if (maLonNhat != null && maLonNhat.startsWith("PDT")) {
					try {
						int soThuTu = Integer.parseInt(maLonNhat.substring(3)); // Lấy từ vị trí 3
						return String.format("PDT%07d", soThuTu + 1); // Format: PDT + 7 số
					} catch (NumberFormatException e) {
						System.err.println("Lỗi parse mã: " + maLonNhat);
					}
				}
			}
			return "PDT000001";

		} catch (SQLException e) {
			System.err.println("Lỗi tạo mã phiếu đổi: " + e.getMessage());
			return taoMaDuPhong();
		}
	}

	private String taoMaDuPhong() {
		long timestamp = System.currentTimeMillis() % 1000000;
		return String.format("PDT%07d", timestamp);
	}

	// ==================== TÌM KIẾM & LẤY DỮ LIỆU ====================

	public List<Thuoc> timKiemThuoc(String tuKhoa) {
		List<Thuoc> danhSach = new ArrayList<>();
		String sql = "SELECT TOP 10 * FROM Thuoc WHERE " + "(ma LIKE ? OR tenThuoc LIKE ?) "
				+ "AND trangThai = 1 AND soLuong > 0 " + "ORDER BY tenThuoc ASC";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			String pattern = "%" + tuKhoa + "%";
			pstmt.setString(1, pattern);
			pstmt.setString(2, pattern);

			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					danhSach.add(taoThuocTuResultSet(rs));
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi tìm kiếm thuốc: " + e.getMessage());
		}
		return danhSach;
	}

	/**
	 * Tìm kiếm hóa đơn theo mã hoặc khách hàng CHỈ LẤY HÓA ĐƠN ĐÃ HOÀN THÀNH (để
	 * đổi trả)
	 */
	public List<HoaDon> timKiemHoaDon(String tuKhoa, LocalDate tuNgay, LocalDate denNgay) {
	    List<HoaDon> danhSach = new ArrayList<>();
	    StringBuilder sql = new StringBuilder("SELECT TOP 10 * FROM HoaDon WHERE trangThai = N'Đã thanh toán' ");
	    
	    // Kiểm tra CHƯA CÓ phiếu đổi
	    sql.append("AND NOT EXISTS (");
	    sql.append("    SELECT 1 FROM PhieuDoiThuoc WHERE maHoaDon = HoaDon.ma");
	    sql.append(") ");
	    
	    // Kiểm tra CHƯA CÓ phiếu hoàn trả
	    sql.append("AND NOT EXISTS (");
	    sql.append("    SELECT 1 FROM PhieuHoanTraThuoc WHERE maHoaDon = HoaDon.ma");
	    sql.append(") ");
	    
	    if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
	        sql.append("AND (ma LIKE ? OR maKhachHang LIKE ?) ");
	    }
	    if (tuNgay != null) {
	        sql.append("AND thoiGianLap >= ? ");
	    }
	    if (denNgay != null) {
	        sql.append("AND thoiGianLap <= ? ");
	    }
	    sql.append("ORDER BY thoiGianLap DESC");

	    try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
	        int index = 1;
	        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
	            String pattern = "%" + tuKhoa + "%";
	            pstmt.setString(index++, pattern);
	            pstmt.setString(index++, pattern);
	        }
	        if (tuNgay != null) {
	            pstmt.setDate(index++, Date.valueOf(tuNgay));
	        }
	        if (denNgay != null) {
	            pstmt.setDate(index++, Date.valueOf(denNgay.plusDays(1)));
	        }

	        try (ResultSet rs = pstmt.executeQuery()) {
	            while (rs.next()) {
	                danhSach.add(taoHoaDonTuResultSet(rs));
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("Lỗi tìm kiếm hóa đơn: " + e.getMessage());
	        e.printStackTrace();
	    }
	    return danhSach;
	}

	/**
	 * Lấy hóa đơn theo mã
	 */
	public HoaDon layHoaDonTheoMa(String maHoaDon) {
		String sql = "SELECT * FROM HoaDon WHERE ma = ?";
		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, maHoaDon);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return taoHoaDonTuResultSet(rs);
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy hóa đơn: " + e.getMessage());
		}
		return null;
	}

	/**
	 * Lấy chi tiết hóa đơn (có đơn vị tính từ thuốc)
	 */
	public List<ChiTietHoaDon> layChiTietHoaDon(String maHoaDon) {
		List<ChiTietHoaDon> danhSach = new ArrayList<>();
		String sql = "SELECT * FROM ChiTietHoaDon WHERE maHoaDon = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, maHoaDon);
			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					ChiTietHoaDon chiTiet = new ChiTietHoaDon();

					// Set hóa đơn
					HoaDon hoaDon = new HoaDon();
					hoaDon.setMa(maHoaDon);
					chiTiet.setHoaDon(hoaDon);

					// Lấy thông tin thuốc (có đơn vị tính)
					String maThuoc = rs.getString("maThuoc");
					Thuoc thuoc = layThuocTheoMa(maThuoc);
					chiTiet.setThuoc(thuoc);

					chiTiet.setLieuDung(rs.getString("lieuDung"));
					chiTiet.setSoLuong(rs.getInt("soLuong"));
					chiTiet.setDonGia(rs.getDouble("donGia"));

					danhSach.add(chiTiet);
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy chi tiết hóa đơn: " + e.getMessage());
		}
		return danhSach;
	}

	/**
	 * Lấy thuốc theo mã (có đơn vị tính)
	 */
	public Thuoc layThuocTheoMa(String maThuoc) {
		String sql = "SELECT * FROM Thuoc WHERE ma = ?";
		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, maThuoc);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return taoThuocTuResultSet(rs);
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy thuốc: " + e.getMessage());
		}
		return null;
	}

	/**
	 * Tìm kiếm khách hàng theo mã, tên hoặc số điện thoại
	 */
	public List<KhachHang> timKiemKhachHang(String tuKhoa) {
		List<KhachHang> danhSach = new ArrayList<>();
		String sql = "SELECT TOP 10 * FROM KhachHang WHERE " + "ma LIKE ? OR hoTen LIKE ? OR sdt LIKE ? "
				+ "ORDER BY hoTen ASC";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			String pattern = "%" + tuKhoa + "%";
			pstmt.setString(1, pattern);
			pstmt.setString(2, pattern);
			pstmt.setString(3, pattern);

			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					danhSach.add(taoKhachHangTuResultSet(rs));
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi tìm kiếm khách hàng: " + e.getMessage());
		}
		return danhSach;
	}

	/**
	 * Lấy khách hàng theo mã
	 */
	public KhachHang layKhachHangTheoMa(String ma) {
		String sql = "SELECT * FROM KhachHang WHERE ma = ?";
		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, ma);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return taoKhachHangTuResultSet(rs);
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy khách hàng: " + e.getMessage());
		}
		return null;
	}

	/**
	 * Lấy đơn vị tính theo mã
	 */
	public DonViTinh layDonViTinhTheoMa(String ma) {
		String sql = "SELECT * FROM DonViTinh WHERE ma = ?";
		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, ma);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return taoDonViTinhTuResultSet(rs);
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy ĐVT: " + e.getMessage());
		}
		return null;
	}

	public NhanVien layNhanVienMacDinh() {
		String sql = "SELECT TOP 1 * FROM NhanVien WHERE trangThai = 1 ORDER BY ma";
		try (PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {
			if (rs.next()) {
				return taoNhanVienTuResultSet(rs);
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy nhân viên mặc định: " + e.getMessage());
		}
		return null;
	}

	private NhanVien taoNhanVienTuResultSet(ResultSet rs) throws SQLException {
		NhanVien nv = new NhanVien();
		nv.setMa(rs.getString("ma"));
		nv.setHoTen(rs.getString("hoTen"));
		nv.setSdt(rs.getString("sdt"));
		nv.setEmail(rs.getString("email"));
		nv.setDiaChi(rs.getString("diaChi"));

		return nv;
	}

	// ==================== THÊM PHIẾU ĐỔI ====================

	/**
	 * Thêm phiếu đổi và chi tiết với quy đổi đơn vị tính QUAN TRỌNG: Tồn kho LUÔN
	 * cập nhật theo đơn vị cơ sở
	 */
	public boolean themPhieuDoiVaChiTiet(PhieuDoiThuoc phieuDoi, List<ChiTietPhieuDoiThuoc> danhSachChiTiet) {
		try {
			conn.setAutoCommit(false);

			// 1. Thêm phiếu đổi
			if (!themPhieuDoi(phieuDoi)) {
				conn.rollback();
				return false;
			}

			// 2. Thêm chi tiết và cập nhật tồn kho
			for (ChiTietPhieuDoiThuoc chiTiet : danhSachChiTiet) {
				// Thêm chi tiết
				if (!themChiTietPhieuDoi(chiTiet)) {
					conn.rollback();
					return false;
				}

				// Cập nhật tồn kho (CỘNG lại số lượng do đổi trả)
				if (!capNhatTonKho(chiTiet)) {
					conn.rollback();
					return false;
				}
			}

			conn.commit();
			System.out.println("✓ Lưu phiếu đổi thành công: " + phieuDoi.getMa());
			return true;

		} catch (SQLException e) {
			try {
				conn.rollback();
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
			System.err.println("Lỗi lưu phiếu đổi: " + e.getMessage());
			e.printStackTrace();
			return false;
		} finally {
			try {
				conn.setAutoCommit(true);
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	/**
	 * Thêm phiếu đổi vào CSDL
	 */
	private boolean themPhieuDoi(PhieuDoiThuoc phieuDoi) throws SQLException {
		String sql = "INSERT INTO PhieuDoiThuoc (ma, thoiGianLap, maHoaDon, "
				+ "maNhanVien, maKhachHang, tienKhachTraThem, ghiChu) " + "VALUES (?, ?, ?, ?, ?, ?, ?)";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, phieuDoi.getMa());
			pstmt.setTimestamp(2, Timestamp.valueOf(phieuDoi.getThoiGianLap()));
			pstmt.setString(3, phieuDoi.getHoaDon() != null ? phieuDoi.getHoaDon().getMa() : null);
			pstmt.setString(4, phieuDoi.getNhanVien() != null ? phieuDoi.getNhanVien().getMa() : null);
			pstmt.setString(5, phieuDoi.getKhachHang() != null ? phieuDoi.getKhachHang().getMa() : null);
			pstmt.setDouble(6, phieuDoi.getTienKhachTraThem());
			pstmt.setString(7, phieuDoi.getGhiChu());

			return pstmt.executeUpdate() > 0;
		}
	}

	/**
	 * Thêm chi tiết phiếu đổi (lấy đơn vị tính từ thuốc)
	 */
	private boolean themChiTietPhieuDoi(ChiTietPhieuDoiThuoc chiTiet) throws SQLException {
		String sql = "INSERT INTO ChiTietPhieuDoiThuoc (maPhieuDoiThuoc, maThuoc, soLuong, donGia) "
				+ "VALUES (?, ?, ?, ?)";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, chiTiet.getPhieuDoiThuoc().getMa());
			pstmt.setString(2, chiTiet.getThuoc().getMa());
			pstmt.setInt(3, chiTiet.getSoLuong());
			pstmt.setDouble(4, chiTiet.getDonGia());

			return pstmt.executeUpdate() > 0;
		}
	}

	/**
	 * Cập nhật tồn kho thuốc (CỘNG lại do đổi trả) QUAN TRỌNG: Tồn kho LUÔN theo
	 * đơn vị cơ sở
	 */
	private boolean capNhatTonKho(ChiTietPhieuDoiThuoc chiTiet) throws SQLException {
		// Quy đổi số lượng về đơn vị cơ sở
		DonViTinh donViDoi = chiTiet.getThuoc().getDonViTinh();
		int soLuongCoSo = QuyDoiDonViTinh.quyDoiVeDonViCoSo(chiTiet.getSoLuong(), donViDoi);

		// CỘNG lại vào tồn kho (do đổi trả)
		String sql = "UPDATE Thuoc SET soLuong = soLuong + ? WHERE ma = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, soLuongCoSo);
			pstmt.setString(2, chiTiet.getThuoc().getMa());

			boolean ketQua = pstmt.executeUpdate() > 0;
			if (ketQua) {
				System.out.println(String.format("✓ Cập nhật tồn (đổi trả): %s +%d %s (= +%d đơn vị cơ sở)",
						chiTiet.getThuoc().getMa(), chiTiet.getSoLuong(), donViDoi.getTenDonViTinh(), soLuongCoSo));
			}
			return ketQua;
		}
	}

	// ==================== TẠO OBJECT TỪ RESULTSET ====================

	private HoaDon taoHoaDonTuResultSet(ResultSet rs) throws SQLException {
		HoaDon hoaDon = new HoaDon();
		hoaDon.setMa(rs.getString("ma"));

		Timestamp thoiGianLap = rs.getTimestamp("thoiGianLap");
		if (thoiGianLap != null) {
			hoaDon.setThoiGianLap(thoiGianLap.toLocalDateTime());
		}

		// Lấy thông tin khách hàng
		String maKhachHang = rs.getString("maKhachHang");
		if (maKhachHang != null) {
			KhachHang khachHang = layKhachHangTheoMa(maKhachHang);
			hoaDon.setKhachHang(khachHang);
		}

		hoaDon.setTrangThai(rs.getString("trangThai"));

		// QUAN TRỌNG: thueVAT là tỷ lệ % (0.08 = 8%), không phải tiền
		hoaDon.setThueVAT(rs.getDouble("thueVAT"));

		// giamGia là số tiền
		hoaDon.setGiamGia(rs.getDouble("giamGia"));

		return hoaDon;
	}

	private Thuoc taoThuocTuResultSet(ResultSet rs) throws SQLException {
		Thuoc thuoc = new Thuoc();
		thuoc.setMa(rs.getString("ma"));
		thuoc.setTenThuoc(rs.getString("tenThuoc"));
		thuoc.setSoLo(rs.getString("soLo"));

		Date hanSuDung = rs.getDate("hanSuDung");
		if (hanSuDung != null) {
			thuoc.setHanSuDung(hanSuDung.toLocalDate());
		}

		thuoc.setSoLuong(rs.getInt("soLuong"));
		thuoc.setGiaNhap(rs.getDouble("giaNhap"));
		thuoc.setGiaBan(rs.getDouble("giaBan"));

		// Lấy đơn vị tính
		String maDonViTinh = rs.getString("maDonViTinh");
		DonViTinh donViTinh = layDonViTinhTheoMa(maDonViTinh);
		thuoc.setDonViTinh(donViTinh);

		return thuoc;
	}

	private KhachHang taoKhachHangTuResultSet(ResultSet rs) throws SQLException {
		KhachHang kh = new KhachHang();
		kh.setMa(rs.getString("ma"));
		kh.setHoTen(rs.getString("hoTen"));
		kh.setSdt(rs.getString("sdt"));
		kh.setDiaChi(rs.getString("diaChi"));
		kh.setEmail(rs.getString("email"));
		return kh;
	}

	private DonViTinh taoDonViTinhTuResultSet(ResultSet rs) throws SQLException {
		return new DonViTinh(rs.getString("ma"), rs.getString("tenDonViTinh"), rs.getInt("tyLeQuyDoi"));
	}

	// ==================== ĐÓNG KẾT NỐI ====================

	public void dongKetNoi() {
		if (conn != null) {
			try {
				conn.close();
			} catch (SQLException e) {
				System.err.println("Lỗi đóng kết nối: " + e.getMessage());
			}
		}
	}
}