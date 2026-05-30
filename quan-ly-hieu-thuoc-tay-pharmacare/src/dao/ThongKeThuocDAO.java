package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.swing.JOptionPane;

import db.KetNoiDataBase;

public class ThongKeThuocDAO {
	private Connection conn;

	public ThongKeThuocDAO() {
		try {
			this.conn = KetNoiDataBase.layKetNoi();
			if (this.conn == null) {
				KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
				this.conn = ketNoi.ketNoi();
				if (this.conn == null) {
					JOptionPane.showMessageDialog(null, "Không thể thiết lập kết nối cơ sở dữ liệu!", "Lỗi kết nối",
							JOptionPane.ERROR_MESSAGE);
					throw new SQLException("Không thể thiết lập kết nối cơ sở dữ liệu");
				}
			}
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Lỗi khởi tạo ThongKeDAO:\n" + e.getMessage(), "Lỗi khởi tạo",
					JOptionPane.ERROR_MESSAGE);
			throw new RuntimeException("Lỗi khởi tạo ThongKeDAO: " + e.getMessage(), e);
		}
	}

	/**
	 * Lấy danh sách thuốc bán chạy theo khoảng thời gian và nhóm thuốc
	 */
	public Object[][] layDuLieuThuocBanChay(Date tuNgay, Date denNgay, String maNhomThuoc, int soLuong) {
		List<Object[]> danhSach = new ArrayList<>();
		String sql = "SELECT TOP (?) t.ma, t.tenThuoc, nt.tenNhomThuoc, " + "SUM(cthd.soLuong) as tongSoLuongBan, "
				+ "SUM(cthd.soLuong * cthd.donGia) as tongDoanhThu " + "FROM ChiTietHoaDon cthd "
				+ "JOIN HoaDon hd ON cthd.maHoaDon = hd.ma " + "JOIN Thuoc t ON cthd.maThuoc = t.ma "
				+ "JOIN NhomThuoc nt ON t.maNhomThuoc = nt.ma " + "WHERE hd.trangThai = N'Đã thanh toán' "
				+ "AND t.trangThai = 1 AND hd.thoiGianLap BETWEEN ? AND ? ";

		if (maNhomThuoc != null && !maNhomThuoc.equals("Tất cả nhóm thuốc")) {
			sql += "AND nt.ma = ? ";
		}

		sql += "GROUP BY t.ma, t.tenThuoc, nt.tenNhomThuoc " + "ORDER BY tongSoLuongBan DESC";

		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, soLuong);
			stmt.setTimestamp(2, new java.sql.Timestamp(tuNgay.getTime()));
			stmt.setTimestamp(3, new java.sql.Timestamp(denNgay.getTime()));

			if (maNhomThuoc != null && !maNhomThuoc.equals("Tất cả nhóm thuốc")) {
				stmt.setString(4, maNhomThuoc);
			}

			ResultSet rs = stmt.executeQuery();
			while (rs.next()) {
				Object[] dong = new Object[5];
				dong[0] = rs.getString("ma");
				dong[1] = rs.getString("tenThuoc");
				dong[2] = rs.getString("tenNhomThuoc");
				dong[3] = rs.getInt("tongSoLuongBan");
				dong[4] = rs.getDouble("tongDoanhThu");
				danhSach.add(dong);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return danhSach.toArray(new Object[0][]);
	}

	/**
	 * Lấy danh sách thuốc bán chậm theo khoảng thời gian
	 */
	public Object[][] layDuLieuThuocBanCham(Date tuNgay, Date denNgay, String maNhomThuoc, int soLuong) {
		List<Object[]> danhSach = new ArrayList<>();
		String sql = "SELECT TOP (?) t.ma, t.tenThuoc, nt.tenNhomThuoc, " + "SUM(cthd.soLuong) as tongSoLuongBan, "
				+ "SUM(cthd.soLuong * cthd.donGia) as tongDoanhThu " + "FROM ChiTietHoaDon cthd "
				+ "JOIN HoaDon hd ON cthd.maHoaDon = hd.ma " + "JOIN Thuoc t ON cthd.maThuoc = t.ma "
				+ "JOIN NhomThuoc nt ON t.maNhomThuoc = nt.ma " + "WHERE hd.trangThai = N'Đã thanh toán' "
				+ "AND t.trangThai = 1 " + "AND hd.thoiGianLap BETWEEN ? AND ? ";

		if (maNhomThuoc != null && !maNhomThuoc.equals("Tất cả nhóm thuốc")) {
			sql += "AND nt.ma = ? ";
		}

		sql += "GROUP BY t.ma, t.tenThuoc, nt.tenNhomThuoc " + "ORDER BY tongSoLuongBan ASC";

		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, soLuong);
			stmt.setTimestamp(2, new java.sql.Timestamp(tuNgay.getTime()));
			stmt.setTimestamp(3, new java.sql.Timestamp(denNgay.getTime()));

			if (maNhomThuoc != null && !maNhomThuoc.equals("Tất cả nhóm thuốc")) {
				stmt.setString(4, maNhomThuoc);
			}

			ResultSet rs = stmt.executeQuery();
			while (rs.next()) {
				Object[] dong = new Object[5];
				dong[0] = rs.getString("ma");
				dong[1] = rs.getString("tenThuoc");
				dong[2] = rs.getString("tenNhomThuoc");
				dong[3] = rs.getInt("tongSoLuongBan");
				dong[4] = rs.getDouble("tongDoanhThu");
				danhSach.add(dong);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return danhSach.toArray(new Object[0][]);
	}

	/**
	 * Lấy danh sách thuốc ĐÃ hết hạn
	 */
	public Object[][] layDuLieuThuocDaHetHan(String maNhomThuoc) {
		List<Object[]> danhSach = new ArrayList<>();

		String sql = "SELECT t.ma, t.tenThuoc, nt.tenNhomThuoc, " + "t.hanSuDung, t.soLuong " + "FROM Thuoc t "
				+ "JOIN NhomThuoc nt ON t.maNhomThuoc = nt.ma " + "WHERE t.hanSuDung < GETDATE() "
				+ "AND t.trangThai = 1 ";

		if (maNhomThuoc != null && !maNhomThuoc.equals("Tất cả nhóm thuốc")) {
			sql += "AND nt.ma = ? ";
		}

		sql += "ORDER BY t.hanSuDung ASC";

		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			if (maNhomThuoc != null && !maNhomThuoc.equals("Tất cả nhóm thuốc")) {
				stmt.setString(1, maNhomThuoc);
			}

			ResultSet rs = stmt.executeQuery();
			while (rs.next()) {
				Object[] dong = new Object[5];
				dong[0] = rs.getString("ma");
				dong[1] = rs.getString("tenThuoc");
				dong[2] = rs.getString("tenNhomThuoc");
				dong[3] = rs.getDate("hanSuDung");
				dong[4] = rs.getInt("soLuong");
				danhSach.add(dong);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return danhSach.toArray(new Object[0][]);
	}

	/**
	 * Lấy danh sách thuốc SẮP hết hạn (trong vòng 1 tháng)
	 */
	public Object[][] layDuLieuThuocSapHetHan(String maNhomThuoc) {
		List<Object[]> danhSach = new ArrayList<>();

		String sql = "SELECT t.ma, t.tenThuoc, nt.tenNhomThuoc, " + "t.hanSuDung, t.soLuong " + "FROM Thuoc t "
				+ "JOIN NhomThuoc nt ON t.maNhomThuoc = nt.ma " + "WHERE t.hanSuDung >= GETDATE() " // Chưa hết hạn
				+ "AND t.hanSuDung < DATEADD(MONTH, 3, GETDATE()) " + "AND t.trangThai = 1 "; // Trong vòng 3 tháng

		if (maNhomThuoc != null && !maNhomThuoc.equals("Tất cả nhóm thuốc")) {
			sql += "AND nt.ma = ? ";
		}

		sql += "ORDER BY t.hanSuDung ASC";

		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			if (maNhomThuoc != null && !maNhomThuoc.equals("Tất cả nhóm thuốc")) {
				stmt.setString(1, maNhomThuoc);
			}

			ResultSet rs = stmt.executeQuery();
			while (rs.next()) {
				Object[] dong = new Object[5];
				dong[0] = rs.getString("ma");
				dong[1] = rs.getString("tenThuoc");
				dong[2] = rs.getString("tenNhomThuoc");
				dong[3] = rs.getDate("hanSuDung");
				dong[4] = rs.getInt("soLuong");
				danhSach.add(dong);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return danhSach.toArray(new Object[0][]);
	}

	// ... (Các hàm hỗ trợ layDanhSachTenNhomThuoc, layMaNhomThuocTheoTen GIỮ
	// NGUYÊN) ...
	public List<String> layDanhSachTenNhomThuoc() {
		List<String> danhSach = new ArrayList<>();
		danhSach.add("Tất cả nhóm thuốc");

		String sql = "SELECT ma, tenNhomThuoc FROM NhomThuoc ORDER BY tenNhomThuoc";

		try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
			while (rs.next()) {
				danhSach.add(rs.getString("tenNhomThuoc"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return danhSach;
	}

	public String layMaNhomThuocTheoTen(String tenNhomThuoc) {
		if (tenNhomThuoc == null || tenNhomThuoc.equals("Tất cả nhóm thuốc")) {
			return "Tất cả nhóm thuốc";
		}

		String sql = "SELECT ma FROM NhomThuoc WHERE tenNhomThuoc = ?";

		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, tenNhomThuoc);
			ResultSet rs = stmt.executeQuery();

			if (rs.next()) {
				return rs.getString("ma");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return "Tất cả nhóm thuốc";
	}
}