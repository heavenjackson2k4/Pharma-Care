package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import db.KetNoiDataBase;
import entity.NhaCungCap;

public class NhaCungCapDAO {
	private Connection conn;

	public NhaCungCapDAO() {
		this.conn = KetNoiDataBase.layKetNoi();
		if (this.conn == null) {
			KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
			this.conn = ketNoi.ketNoi();
		}
	}

	// ==================== CÁC PHƯƠNG THỨC CHÍNH ====================

	// Lấy tất cả nhà cung cấp CHƯA BỊ XÓA
	public List<NhaCungCap> layTatCaNhaCungCapChuaXoa() throws SQLException {
		List<NhaCungCap> danhSach = new ArrayList<>();
		String sql = "SELECT * FROM NhaCungCap WHERE trangThai = 1 ORDER BY ma";

		try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				danhSach.add(mapNhaCungCap(rs));
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy danh sách nhà cung cấp chưa xóa: " + e.getMessage());
			e.printStackTrace();
			throw e;
		}
		return danhSach;
	}

	// Lấy tất cả nhà cung cấp (chỉ lấy những nhà cung cấp đang hoạt động)
	public List<NhaCungCap> layTatCaNhaCungCap() {
		List<NhaCungCap> danhSach = new ArrayList<>();
		String sql = "SELECT * FROM NhaCungCap WHERE trangThai = 1 ORDER BY ma ASC";

		try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				danhSach.add(mapNhaCungCap(rs));
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy danh sách nhà cung cấp: " + e.getMessage());
		}

		return danhSach;
	}

	// Lấy nhà cung cấp theo mã (chỉ lấy nếu đang hoạt động)
	public NhaCungCap layNhaCungCapTheoMa(String ma) {
		String sql = "SELECT * FROM NhaCungCap WHERE ma = ? AND trangThai = 1";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, ma);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				return mapNhaCungCap(rs);
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy nhà cung cấp theo mã: " + e.getMessage());
		}

		return null;
	}

	// Tìm kiếm nhà cung cấp theo từ khóa
	public List<NhaCungCap> timKiemNhaCungCap(String tuKhoa) {
		List<NhaCungCap> danhSach = new ArrayList<>();
		String sql = "SELECT * FROM NhaCungCap WHERE trangThai = 1 AND ("
				+ "ma LIKE ? OR tenNCC LIKE ? OR sdt LIKE ? OR maSoThue LIKE ? OR email LIKE ? OR diaChi LIKE ?) "
				+ "ORDER BY ma ASC";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			String timKiem = "%" + tuKhoa.trim() + "%";
			for (int i = 1; i <= 6; i++) {
				ps.setString(i, timKiem);
			}
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				danhSach.add(mapNhaCungCap(rs));
			}
		} catch (SQLException e) {
			System.err.println("Lỗi tìm kiếm nhà cung cấp: " + e.getMessage());
		}
		return danhSach;
	}

	public boolean themNhaCungCap(NhaCungCap ncc) throws SQLException {
		String sql = "INSERT INTO NhaCungCap (ma, tenNCC, sdt, maSoThue, email, diaChi, trangThai) VALUES (?, ?, ?, ?, ?, ?, ?)";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, ncc.getMa());
			ps.setString(2, ncc.getTenNCC());
			ps.setString(3, ncc.getSdt());
			ps.setString(4, ncc.getMaSoThue());
			ps.setString(5, ncc.getEmail());
			ps.setString(6, ncc.getDiaChi());
			ps.setBoolean(7, true); // Mặc định trangThai = 1 (đang hoạt động)

			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Lỗi thêm nhà cung cấp: " + e.getMessage());
			throw e;
		}
	}

	// Cập nhật thông tin nhà cung cấp
	public boolean capNhatNhaCungCap(NhaCungCap ncc) {
		String sql = "UPDATE NhaCungCap SET tenNCC = ?, sdt = ?, maSoThue = ?, email = ?, diaChi = ? WHERE ma = ? AND trangThai = 1";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, ncc.getTenNCC());
			ps.setString(2, ncc.getSdt());
			ps.setString(3, ncc.getMaSoThue());
			ps.setString(4, ncc.getEmail());
			ps.setString(5, ncc.getDiaChi());
			ps.setString(6, ncc.getMa());

			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Lỗi cập nhật nhà cung cấp: " + e.getMessage());
			return false;
		}
	}

	// XÓA MỀM - Đánh dấu nhà cung cấp là đã xóa (không xóa khỏi database)
	public boolean xoaNhaCungCap(String maNCC) {
		String sql = "UPDATE NhaCungCap SET trangThai = 0 WHERE ma = ?";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, maNCC);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Lỗi xóa nhà cung cấp: " + e.getMessage());
			return false;
		}
	}

	// XÓA MỀM NHIỀU nhà cung cấp (transaction)
	public int xoaNhieuNhaCungCap(List<String> danhSachMa) {
		if (danhSachMa == null || danhSachMa.isEmpty())
			return 0;

		String sql = "UPDATE NhaCungCap SET trangThai = 0 WHERE ma = ?";
		int soXoa = 0;

		try {
			conn.setAutoCommit(false);
			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				for (String ma : danhSachMa) {
					ps.setString(1, ma);
					soXoa += ps.executeUpdate();
				}
			}
			conn.commit();
		} catch (SQLException e) {
			try {
				conn.rollback();
			} catch (SQLException ex) {
				System.err.println("Lỗi rollback khi xóa nhiều nhà cung cấp: " + ex.getMessage());
			}
			System.err.println("Lỗi xóa nhiều nhà cung cấp: " + e.getMessage());
		} finally {
			try {
				conn.setAutoCommit(true);
			} catch (SQLException e) {
				System.err.println("Lỗi set auto commit: " + e.getMessage());
			}
		}

		return soXoa;
	}

	// KHÔI PHỤC nhà cung cấp đã xóa
	public boolean khoiPhucNhaCungCap(String maNCC) {
		String sql = "UPDATE NhaCungCap SET trangThai = 1 WHERE ma = ?";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, maNCC);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Lỗi khôi phục nhà cung cấp: " + e.getMessage());
			return false;
		}
	}

	// KHÔI PHỤC NHIỀU nhà cung cấp
	public int khoiPhucNhieuNhaCungCap(List<String> danhSachMa) {
		if (danhSachMa == null || danhSachMa.isEmpty())
			return 0;

		String sql = "UPDATE NhaCungCap SET trangThai = 1 WHERE ma = ?";
		int soKhoiPhuc = 0;

		try {
			conn.setAutoCommit(false);
			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				for (String ma : danhSachMa) {
					ps.setString(1, ma);
					soKhoiPhuc += ps.executeUpdate();
				}
			}
			conn.commit();
		} catch (SQLException e) {
			try {
				conn.rollback();
			} catch (SQLException ex) {
				System.err.println("Lỗi rollback khi khôi phục: " + ex.getMessage());
			}
			System.err.println("Lỗi khôi phục nhiều nhà cung cấp: " + e.getMessage());
		} finally {
			try {
				conn.setAutoCommit(true);
			} catch (SQLException e) {
				System.err.println("Lỗi set auto commit: " + e.getMessage());
			}
		}

		return soKhoiPhuc;
	}

	// Lấy danh sách nhà cung cấp đã xóa
	public List<NhaCungCap> layNhaCungCapDaXoa() {
		List<NhaCungCap> danhSach = new ArrayList<>();
		String sql = "SELECT * FROM NhaCungCap WHERE trangThai = 0 ORDER BY ma ASC";

		try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				danhSach.add(mapNhaCungCap(rs));
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy danh sách nhà cung cấp đã xóa: " + e.getMessage());
		}

		return danhSach;
	}

	// ==================== KIỂM TRA TRÙNG LẶP ====================
	public boolean kiemTraMaTonTai(String maNCC) {
		String sql = "SELECT COUNT(*) FROM NhaCungCap WHERE ma = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, maNCC);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			System.err.println("Lỗi kiểm tra mã: " + e.getMessage());
		}
		return false;
	}

	public boolean kiemTraTenTonTai(String tenNCC, String maLoaiTru) {
		String sql = "SELECT COUNT(*) FROM NhaCungCap WHERE tenNCC = ?";
		if (maLoaiTru != null && !maLoaiTru.isEmpty()) {
			sql += " AND ma != ?";
		}

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, tenNCC);
			if (maLoaiTru != null && !maLoaiTru.isEmpty()) {
				ps.setString(2, maLoaiTru);
			}

			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			System.err.println("Lỗi kiểm tra tên: " + e.getMessage());
		}
		return false;
	}

	public boolean kiemTraSoDienThoaiTonTai(String sdt, String maLoaiTru) {
		String sql = "SELECT COUNT(*) FROM NhaCungCap WHERE sdt = ?";
		if (maLoaiTru != null && !maLoaiTru.isEmpty()) {
			sql += " AND ma != ?";
		}

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, sdt);
			if (maLoaiTru != null && !maLoaiTru.isEmpty()) {
				ps.setString(2, maLoaiTru);
			}

			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			System.err.println("Lỗi kiểm tra SĐT: " + e.getMessage());
		}
		return false;
	}

	public boolean kiemTraMaSoThueTonTai(String maSoThue, String maLoaiTru) {
		String sql = "SELECT COUNT(*) FROM NhaCungCap WHERE maSoThue = ?";
		if (maLoaiTru != null && !maLoaiTru.isEmpty()) {
			sql += " AND ma != ?";
		}

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, maSoThue);
			if (maLoaiTru != null && !maLoaiTru.isEmpty()) {
				ps.setString(2, maLoaiTru);
			}

			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			System.err.println("Lỗi kiểm tra mã số thuế: " + e.getMessage());
		}
		return false;
	}

	public boolean kiemTraEmailTonTai(String email, String maLoaiTru) {
		String sql = "SELECT COUNT(*) FROM NhaCungCap WHERE email = ?";
		if (maLoaiTru != null && !maLoaiTru.isEmpty()) {
			sql += " AND ma != ?";
		}

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, email);
			if (maLoaiTru != null && !maLoaiTru.isEmpty()) {
				ps.setString(2, maLoaiTru);
			}

			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			System.err.println("Lỗi kiểm tra email: " + e.getMessage());
		}
		return false;
	}

	// ==================== HÀM MAP KẾT QUẢ ====================
	private NhaCungCap mapNhaCungCap(ResultSet rs) throws SQLException {
		NhaCungCap ncc = new NhaCungCap();
		ncc.setMa(rs.getString("ma"));
		ncc.setTenNCC(rs.getString("tenNCC"));
		ncc.setSdt(rs.getString("sdt"));
		ncc.setMaSoThue(rs.getString("maSoThue"));
		ncc.setEmail(rs.getString("email"));
		ncc.setDiaChi(rs.getString("diaChi"));
		return ncc;
	}
}
