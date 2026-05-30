package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import db.KetNoiDataBase;
import entity.NhanVien;

public class NhanVienDAO {
	private Connection conn;

	public NhanVienDAO() {
		this.conn = KetNoiDataBase.layKetNoi(); // LẤY KẾT NỐI TỪ SINGLETON
		if (this.conn == null) {
			KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
			this.conn = ketNoi.ketNoi();
			if (this.conn == null) {
				throw new RuntimeException("Không thể thiết lập kết nối cơ sở dữ liệu");
			}
		}
	}

	// ==================== LẤY DỮ LIỆU - CHỈ LẤY NHÂN VIÊN CHƯA XÓA
	// ====================

	// Lấy tất cả nhân viên CHƯA BỊ XÓA (cho ComboBox trong form tài khoản)
	public List<NhanVien> layTatCaNhanVienChuaXoa() throws SQLException {
		List<NhanVien> danhSach = new ArrayList<>();
		String sql = "SELECT * FROM NhanVien WHERE trangThai = 1 ORDER BY ma";

		try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				danhSach.add(taoNhanVienTuResultSet(rs));
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy danh sách nhân viên chưa xóa: " + e.getMessage());
			e.printStackTrace();
			throw e;
		}
		return danhSach;
	}

	// Lấy tất cả nhân viên (bao gồm cả đã xóa - dùng cho các mục đích khác)
	public List<NhanVien> layTatCaNhanVien() throws SQLException {
		List<NhanVien> danhSach = new ArrayList<>();
		String sql = "SELECT * FROM NhanVien ORDER BY ma";

		try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				danhSach.add(taoNhanVienTuResultSet(rs));
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy danh sách nhân viên: " + e.getMessage());
			e.printStackTrace();
			throw e;
		}
		return danhSach;
	}

	public NhanVien layNhanVienTheoMa(String maNhanVien) {
		// CHỈ LẤY NHÂN VIÊN ĐANG HOẠT ĐỘNG (trangThai = 1)
		String sql = "SELECT * FROM NhanVien WHERE ma = ? AND trangThai = 1";

		try {
			if (conn == null || conn.isClosed()) {
				conn = KetNoiDataBase.taoKetNoiMoi();
			}

			try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
				pstmt.setString(1, maNhanVien);
				try (ResultSet rs = pstmt.executeQuery()) {
					if (rs.next()) {
						return taoNhanVienTuResultSet(rs);
					}
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi khi lấy nhân viên theo mã: " + e.getMessage());
			e.printStackTrace();
		}
		return null;
	}

	// ==================== PHƯƠNG THỨC TÌM KIẾM ====================

	public List<NhanVien> timKiemNhanVien(String tuKhoa) {
		List<NhanVien> danhSach = new ArrayList<>();
		// ✅ THÊM ĐIỀU KIỆN trangThai = 1
		String sql = "SELECT * FROM NhanVien WHERE " + "(ma LIKE ? OR hoTen LIKE ? OR sdt LIKE ? OR "
				+ "gioiTinh LIKE ? OR email LIKE ? OR diaChi LIKE ? OR soCMND LIKE ?) " + "AND trangThai = 1";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			String timKiem = "%" + tuKhoa.trim() + "%";
			for (int i = 1; i <= 7; i++) {
				pstmt.setString(i, timKiem);
			}

			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					danhSach.add(taoNhanVienTuResultSet(rs));
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi khi tìm kiếm nhân viên: " + e.getMessage());
			e.printStackTrace();
		}
		return danhSach;
	}

	public List<NhanVien> getNhanVienTheoTenTimKiem(String ten) {
		List<NhanVien> danhSachNhanVien = new ArrayList<>();
		// ✅ THÊM ĐIỀU KIỆN trangThai = 1
		String sql = "SELECT TOP 10 * FROM NhanVien WHERE hoTen LIKE ? AND trangThai = 1";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, "%" + ten + "%");
			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					NhanVien nv = new NhanVien();
					nv.setMa(rs.getString("ma"));
					nv.setHoTen(rs.getString("hoTen"));
					nv.setSdt(rs.getString("sdt"));
					nv.setGioiTinh(rs.getString("gioiTinh"));
					nv.setNgaySinh((rs.getDate("ngaySinh")).toLocalDate());
					Date ngayVaoLam = rs.getDate("ngayVaoLam");
					nv.setNgayVaoLam(ngayVaoLam != null ? ngayVaoLam.toLocalDate() : null);
					nv.setEmail(rs.getString("email"));
					nv.setDiaChi(rs.getString("diaChi"));
					nv.setSoCMND(rs.getString("soCMND"));
					danhSachNhanVien.add(nv);
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi truy vấn cơ sở dữ liệu: " + e.getMessage());
			e.printStackTrace();
		}
		return danhSachNhanVien;
	}

	// ==================== PHƯƠNG THỨC THÊM, SỬA, XÓA ====================

	public boolean themNhanVien(NhanVien nv) {
		String sql = "INSERT INTO NhanVien (ma, hoTen, sdt, gioiTinh, ngaySinh, "
				+ "ngayVaoLam, email, diaChi, soCMND, trangThai) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1)";

		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, nv.getMa());
			stmt.setString(2, nv.getHoTen());
			stmt.setString(3, nv.getSdt());
			stmt.setString(4, nv.getGioiTinh());
			stmt.setDate(5, nv.getNgaySinh() != null ? Date.valueOf(nv.getNgaySinh()) : null);
			stmt.setDate(6, nv.getNgayVaoLam() != null ? Date.valueOf(nv.getNgayVaoLam()) : null);
			stmt.setString(7, nv.getEmail());
			stmt.setString(8, nv.getDiaChi());
			stmt.setString(9, nv.getSoCMND());

			return stmt.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Lỗi thêm nhân viên: " + e.getMessage());
			e.printStackTrace();
			return false;
		}
	}

	public boolean capNhatNhanVien(NhanVien nv) {
		// ✅ SỬA: Chỉ cập nhật nhân viên đang hoạt động (trangThai = 1)
		String sql = "UPDATE NhanVien SET hoTen = ?, sdt = ?, gioiTinh = ?, "
				+ "ngaySinh = ?, ngayVaoLam = ?, email = ?, diaChi = ?, soCMND = ? " + "WHERE ma = ? AND trangThai = 1";

		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, nv.getHoTen());
			stmt.setString(2, nv.getSdt());
			stmt.setString(3, nv.getGioiTinh());
			stmt.setDate(4, nv.getNgaySinh() != null ? Date.valueOf(nv.getNgaySinh()) : null);
			stmt.setDate(5, nv.getNgayVaoLam() != null ? Date.valueOf(nv.getNgayVaoLam()) : null);
			stmt.setString(6, nv.getEmail());
			stmt.setString(7, nv.getDiaChi());
			stmt.setString(8, nv.getSoCMND());
			stmt.setString(9, nv.getMa());

			return stmt.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Lỗi cập nhật nhân viên: " + e.getMessage());
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * XÓA MỀM - Cập nhật trangThai = 0 (đã xóa)
	 */
	public boolean xoaNhanVien(String maNhanVien) {
		// ✅ SỬA: Set trangThai = 0 khi xóa
		String sql = "UPDATE NhanVien SET trangThai = 0 WHERE ma = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, maNhanVien);
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Lỗi khi xóa nhân viên: " + e.getMessage());
			e.printStackTrace();
			return false;
		}
	}

	public int xoaNhieuNhanVien(List<String> danhSachMa) {
		if (danhSachMa == null || danhSachMa.isEmpty())
			return 0;

		// ✅ SỬA: Set trangThai = 0 khi xóa
		String sql = "UPDATE NhanVien SET trangThai = 0 WHERE ma = ?";
		int soXoa = 0;

		try {
			conn.setAutoCommit(false);
			try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
				for (String ma : danhSachMa) {
					pstmt.setString(1, ma);
					soXoa += pstmt.executeUpdate();
				}
			}
			conn.commit();
		} catch (SQLException e) {
			try {
				conn.rollback();
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
			System.err.println("Lỗi khi xóa nhiều nhân viên: " + e.getMessage());
			e.printStackTrace();
		} finally {
			try {
				conn.setAutoCommit(true);
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return soXoa;
	}

	/**
	 * KHÔI PHỤC NHÂN VIÊN ĐÃ XÓA
	 */
	public boolean khoiPhucNhanVien(String maNhanVien) {
		// ✅ ĐÚNG: Set trangThai = 1 khi khôi phục
		String sql = "UPDATE NhanVien SET trangThai = 1 WHERE ma = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, maNhanVien);
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Lỗi khi khôi phục nhân viên: " + e.getMessage());
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * KHÔI PHỤC NHIỀU NHÂN VIÊN
	 */
	public int khoiPhucNhieuNhanVien(List<String> danhSachMa) {
		if (danhSachMa == null || danhSachMa.isEmpty())
			return 0;

		String sql = "UPDATE NhanVien SET trangThai = 1 WHERE ma = ?";
		int soKhoiPhuc = 0;

		try {
			conn.setAutoCommit(false);
			try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
				for (String ma : danhSachMa) {
					pstmt.setString(1, ma);
					soKhoiPhuc += pstmt.executeUpdate();
				}
			}
			conn.commit();
		} catch (SQLException e) {
			try {
				conn.rollback();
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
			System.err.println("Lỗi khi khôi phục nhiều nhân viên: " + e.getMessage());
			e.printStackTrace();
		} finally {
			try {
				conn.setAutoCommit(true);
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return soKhoiPhuc;
	}

	/**
	 * XÓA CỨNG - Xóa vĩnh viễn khỏi database (dùng khi cần thiết)
	 */
	public boolean xoaVinhVienNhanVien(String maNhanVien) {
		String sql = "DELETE FROM NhanVien WHERE ma = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, maNhanVien);
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Lỗi khi xóa vĩnh viễn nhân viên: " + e.getMessage());
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * LẤY DANH SÁCH NHÂN VIÊN ĐÃ XÓA (trangThai = 0)
	 */
	public List<NhanVien> layDanhSachNhanVienDaXoa() {
		List<NhanVien> danhSach = new ArrayList<>();
		// ✅ SỬA: Lấy trangThai = 0 (đã xóa)
		String sql = "SELECT * FROM NhanVien WHERE trangThai = 0 ORDER BY ma ASC";

		try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				danhSach.add(taoNhanVienTuResultSet(rs));
			}
		} catch (SQLException e) {
			System.err.println("Lỗi khi lấy danh sách nhân viên đã xóa: " + e.getMessage());
			e.printStackTrace();
		}
		return danhSach;
	}

	// ==================== TẠO MÃ TỰ ĐỘNG ====================

	public String taoMaNhanVienTuDong() {
		int soThuTu = 1;
		String maMoi;
		while (soThuTu <= 99999999) {
			maMoi = String.format("NV%08d", soThuTu);
			if (!kiemTraMaNhanVienTonTai(maMoi)) {
				return maMoi;
			}
			soThuTu++;
		}
		return taoMaNhanVienDuPhong();
	}

	private String taoMaRutGon(String maNhanVien) {
		if (maNhanVien == null || !maNhanVien.startsWith("NV"))
			return maNhanVien;
		try {
			String phanSo = maNhanVien.substring(2);
			int so = Integer.parseInt(phanSo);
			return "NV" + so;
		} catch (Exception e) {
			return maNhanVien;
		}
	}

	private String taoMaNhanVienDuPhong() {
		long timestamp = System.currentTimeMillis() % 100000000;
		return String.format("NV%08d", timestamp);
	}

	public boolean kiemTraMaNhanVienTonTai(String maNhanVien) {
		// CHỈ KIỂM TRA NHÂN VIÊN ĐANG HOẠT ĐỘNG (trangThai = 1)
		String sql = "SELECT COUNT(*) FROM NhanVien WHERE (ma = ? OR ma = ?) AND trangThai = 1";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, maNhanVien);
			pstmt.setString(2, taoMaRutGon(maNhanVien));
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next())
					return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			System.err.println("Lỗi kiểm tra mã nhân viên: " + e.getMessage());
		}
		return false;
	}

	// ==================== KIỂM TRA TRÙNG LẶP ====================

	public boolean kiemTraSoDienThoaiTonTai(String soDienThoai, String maNhanVienLoaiTru) {
		// CHỈ KIỂM TRA NHÂN VIÊN ĐANG HOẠT ĐỘNG (trangThai = 1)
		String sql = "SELECT COUNT(*) FROM NhanVien WHERE sdt = ? AND ma != ? AND trangThai = 1";
		return kiemTraTonTai(sql, soDienThoai, maNhanVienLoaiTru);
	}

	public boolean kiemTraSoCMNDTonTai(String soCMND, String maNhanVienLoaiTru) {
		String sql = "SELECT COUNT(*) FROM NhanVien WHERE soCMND = ? AND ma != ? AND trangThai = 1";
		return kiemTraTonTai(sql, soCMND, maNhanVienLoaiTru);
	}

	public boolean kiemTraEmailTonTai(String email, String maNhanVienLoaiTru) {
		String sql = "SELECT COUNT(*) FROM NhanVien WHERE email = ? AND ma != ? AND trangThai = 1";
		return kiemTraTonTai(sql, email, maNhanVienLoaiTru);
	}

	private boolean kiemTraTonTai(String sql, String giaTri, String maLoaiTru) {
		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, giaTri);
			pstmt.setString(2, maLoaiTru != null ? maLoaiTru : "");

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next())
					return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	public boolean kiemTraMaTonTai(String maNV) throws SQLException {
		String sql = "SELECT COUNT(*) FROM NhanVien WHERE ma = ? AND trangThai = 1";
		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, maNV);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				return rs.getInt(1) > 0;
			}
		}
		return false;
	}
	public List<NhanVien> layNhanVienChuaCoTaiKhoan() {
		      List<NhanVien> ds = new ArrayList<>();
		      String sql = "SELECT * FROM NhanVien nv " +
		                   "WHERE nv.trangThai = 0 " +
		                   "AND NOT EXISTS (SELECT 1 FROM TaiKhoan tk WHERE tk.maNhanVien = nv.ma)";
		      try (PreparedStatement ps = conn.prepareStatement(sql);
		           ResultSet rs = ps.executeQuery()) {
		          while (rs.next()) {
		              // Map ResultSet sang NhanVien object
		              ds.add(taoNhanVienTuResultSet(rs));
		          }
		      } catch (SQLException e) {
		          e.printStackTrace();
		      }
		      return ds;
		  }
	// ==================== PHÂN TRANG ====================

	public List<NhanVien> layDanhSachPhanTrang(int trang, int soDongMoiTrang) {
		List<NhanVien> danhSach = new ArrayList<>();
		int offset = (trang - 1) * soDongMoiTrang;

		// ✅ THÊM ĐIỀU KIỆN trangThai = 1
		String sql = "SELECT * FROM NhanVien WHERE trangThai = 1 ORDER BY ma OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, offset);
			pstmt.setInt(2, soDongMoiTrang);

			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					danhSach.add(taoNhanVienTuResultSet(rs));
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi khi lấy danh sách phân trang: " + e.getMessage());
		}
		return danhSach;
	}

	public int demTongSoNhanVien() {
		// ✅ ĐÚNG: Chỉ đếm nhân viên đang hoạt động
		String sql = "SELECT COUNT(*) FROM NhanVien WHERE trangThai = 1";
		try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
			if (rs.next())
				return rs.getInt(1);
		} catch (SQLException e) {
			System.err.println("Lỗi khi đếm số nhân viên: " + e.getMessage());
		}
		return 0;
	}

	public int demNhanVienDaXoa() {
		// ✅ SỬA: Đếm nhân viên đã xóa (trangThai = 0)
		String sql = "SELECT COUNT(*) FROM NhanVien WHERE trangThai = 0";
		try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
			if (rs.next())
				return rs.getInt(1);
		} catch (SQLException e) {
			System.err.println("Lỗi khi đếm nhân viên đã xóa: " + e.getMessage());
		}
		return 0;
	}

	// ==================== HỖ TRỢ ====================

	private NhanVien taoNhanVienTuResultSet(ResultSet rs) throws SQLException {
		NhanVien nv = new NhanVien();
		nv.setMa(rs.getString("ma"));
		nv.setHoTen(rs.getString("hoTen"));
		nv.setSdt(rs.getString("sdt"));
		nv.setGioiTinh(rs.getString("gioiTinh"));

		Date ngaySinh = rs.getDate("ngaySinh");
		if (ngaySinh != null)
			nv.setNgaySinh(ngaySinh.toLocalDate());

		Date ngayVaoLam = rs.getDate("ngayVaoLam");
		nv.setNgayVaoLam(ngayVaoLam != null ? ngayVaoLam.toLocalDate() : null);
		nv.setEmail(rs.getString("email"));
		nv.setDiaChi(rs.getString("diaChi"));
		nv.setSoCMND(rs.getString("soCMND"));

		// LẤY GIÁ TRỊ trangThai
		nv.setDaXoa(rs.getBoolean("trangThai"));

		return nv;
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