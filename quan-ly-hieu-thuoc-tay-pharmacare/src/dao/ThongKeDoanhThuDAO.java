package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JOptionPane;

import db.KetNoiDataBase;

public class ThongKeDoanhThuDAO {
	private static final Logger LOGGER = Logger.getLogger(ThongKeDoanhThuDAO.class.getName());
	private Connection conn;

	public ThongKeDoanhThuDAO() {
		khoiTaoKetNoi();
	}

	/**
	 * Khởi tạo kết nối database
	 */
	private void khoiTaoKetNoi() {
		try {
			this.conn = KetNoiDataBase.layKetNoi();
			if (this.conn == null) {
				KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
				this.conn = ketNoi.ketNoi();
				if (this.conn == null) {
					String errorMsg = "Không thể thiết lập kết nối cơ sở dữ liệu!";
					JOptionPane.showMessageDialog(null, errorMsg, "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
					throw new SQLException(errorMsg);
				}
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Lỗi khởi tạo ThongKeDoanhThuDAO", e);
			JOptionPane.showMessageDialog(null, "Lỗi khởi tạo ThongKeDoanhThuDAO:\n" + e.getMessage(), "Lỗi khởi tạo",
					JOptionPane.ERROR_MESSAGE);
			throw new RuntimeException("Lỗi khởi tạo ThongKeDoanhThuDAO: " + e.getMessage(), e);
		}
	}

	/**
	 * Lấy doanh thu theo thời gian (ngày/tháng/năm)
	 * 
	 * @param loaiThoiGian: "ngay", "thang", "nam"
	 * @param loaiBanHang:  "Tất cả", "Theo đơn", "Không theo đơn"
	 * @param maNhanVien:   Mã nhân viên hoặc null nếu chọn tất cả
	 * @return Map với key là thời gian, value là tổng doanh thu
	 */
	public Map<String, Double> getDoanhThuTheoThoiGian(String loaiThoiGian, String loaiBanHang, String maNhanVien) {
		Map<String, Double> result = new HashMap<>();
		String sql = buildQueryDoanhThuTheoThoiGian(loaiThoiGian, loaiBanHang, maNhanVien);

		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			int paramIndex = setParametersForDoanhThuQuery(stmt, maNhanVien);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					result.put(rs.getString("thoiGian"), rs.getDouble("tongDoanhThu"));
				}
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Lỗi khi lấy doanh thu theo thời gian", e);
			JOptionPane.showMessageDialog(null, "Lỗi khi lấy doanh thu: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}

		return result;
	}

	/**
	 * Xây dựng câu query cho doanh thu theo thời gian
	 */
	private String buildQueryDoanhThuTheoThoiGian(String loaiThoiGian, String loaiBanHang, String maNhanVien) {
		String formatThoiGian = getFormatThoiGian(loaiThoiGian);

		StringBuilder sql = new StringBuilder();
		sql.append("SELECT ").append(formatThoiGian).append(" as thoiGian, ");
		sql.append("SUM(cthd.soLuong * cthd.donGia) as tongDoanhThu ");
		sql.append("FROM HoaDon hd ");
		sql.append("JOIN ChiTietHoaDon cthd ON hd.ma = cthd.maHoaDon ");

		// Kiểm tra cả 'Hoàn thành' và 'Hoàn Thành' (chú ý chữ hoa)
		sql.append("WHERE (hd.trangThai = N'Hoàn thành' OR hd.trangThai = N'Đã thanh toán') ");

		// Lọc theo loại bán hàng
		sql.append(buildFilterLoaiBanHang(loaiBanHang));

		// Lọc theo nhân viên
		if (isValidMaNhanVien(maNhanVien)) {
			sql.append("AND hd.maNhanVien = ? ");
		}

		sql.append("GROUP BY ").append(formatThoiGian).append(" ");
		sql.append("ORDER BY thoiGian");

		return sql.toString();
	}

	public void kiemTraDuLieu() {
		String sql = "SELECT COUNT(*) as total FROM HoaDon";
		try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
			if (rs.next()) {
				int total = rs.getInt("total");
				System.out.println("Tổng số hóa đơn trong DB: " + total);
			}
		} catch (SQLException e) {
			System.err.println("Lỗi khi đếm hóa đơn: " + e.getMessage());
			e.printStackTrace();
		}

		// Kiểm tra trạng thái hóa đơn
		sql = "SELECT DISTINCT trangThai FROM HoaDon";
		System.out.println("\nCác trạng thái có trong dữ liệu:");
		try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
			while (rs.next()) {
				System.out.println("- '" + rs.getString("trangThai") + "'");
			}
		} catch (SQLException e) {
			System.err.println("Lỗi khi kiểm tra trạng thái: " + e.getMessage());
			e.printStackTrace();
		}
		System.out.println("=== KẾT THÚC KIỂM TRA ===\n");
	}

	/**
	 * Lấy format thời gian cho SQL query
	 */
	private String getFormatThoiGian(String loaiThoiGian) {
		switch (loaiThoiGian.toLowerCase()) {
		case "ngay":
			return "FORMAT(thoiGianLap, 'dd-MM-yyyy')";
		case "thang":
			return "FORMAT(thoiGianLap, 'MM-yyyy')";
		case "nam":
			return "FORMAT(thoiGianLap, 'yyyy')";
		default:
			return "FORMAT(thoiGianLap, 'yyyy')";
		}
	}

	/**
	 * Xây dựng điều kiện lọc theo loại bán hàng
	 */
	private String buildFilterLoaiBanHang(String loaiBanHang) {
		if (loaiBanHang.equals("Theo đơn")) {
			return "AND hd.maDonThuoc IS NOT NULL ";
		} else if (loaiBanHang.equals("Không theo đơn")) {
			return "AND hd.maDonThuoc IS NULL ";
		}
		return ""; // Tất cả
	}

	/**
	 * Kiểm tra mã nhân viên hợp lệ
	 */
	private boolean isValidMaNhanVien(String maNhanVien) {
		return maNhanVien != null && !maNhanVien.trim().isEmpty();
	}

	/**
	 * Set parameters cho query doanh thu
	 */
	private int setParametersForDoanhThuQuery(PreparedStatement stmt, String maNhanVien) throws SQLException {
		int paramIndex = 1;
		if (isValidMaNhanVien(maNhanVien)) {
			stmt.setString(paramIndex++, maNhanVien);
		}
		return paramIndex;
	}

	/**
	 * Lấy top thuốc bán chạy
	 * 
	 * @param limit Số lượng top cần lấy
	 * @return Map với key là tên thuốc, value là tổng doanh thu
	 */
	public Map<String, Double> getTopThuocBanChay(int limit) {
		Map<String, Double> result = new HashMap<>();

		String sql = "SELECT TOP (?) t.tenThuoc, SUM(cthd.soLuong * cthd.donGia) as tongDoanhThu "
				+ "FROM ChiTietHoaDon cthd " + "JOIN HoaDon hd ON cthd.maHoaDon = hd.ma "
				+ "JOIN Thuoc t ON cthd.maThuoc = t.ma "
				+ "WHERE (hd.trangThai = N'Hoàn thành' OR hd.trangThai = N'Đã thanh toán') " + "GROUP BY t.tenThuoc "
				+ "ORDER BY tongDoanhThu DESC";

		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, limit);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					result.put(rs.getString("tenThuoc"), rs.getDouble("tongDoanhThu"));
				}
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Lỗi khi lấy top thuốc bán chạy", e);
			JOptionPane.showMessageDialog(null, "Lỗi khi lấy top thuốc: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}

		return result;
	}

	/**
	 * Lấy tất cả thuốc và doanh thu
	 * 
	 * @return Map với key là tên thuốc, value là tổng doanh thu
	 */
	public Map<String, Double> getDoanhThuTheoThuoc() {
		Map<String, Double> result = new HashMap<>();

		String sql = "SELECT t.tenThuoc, SUM(cthd.soLuong * cthd.donGia) as tongDoanhThu " + "FROM ChiTietHoaDon cthd "
				+ "JOIN HoaDon hd ON cthd.maHoaDon = hd.ma " + "JOIN Thuoc t ON cthd.maThuoc = t.ma "
				+ "WHERE (hd.trangThai = N'Hoàn thành' OR hd.trangThai = N'Đã thanh toán') " + "GROUP BY t.tenThuoc "
				+ "ORDER BY tongDoanhThu DESC";

		try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

			while (rs.next()) {
				result.put(rs.getString("tenThuoc"), rs.getDouble("tongDoanhThu"));
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Lỗi khi lấy doanh thu theo thuốc", e);
			JOptionPane.showMessageDialog(null, "Lỗi khi lấy doanh thu thuốc: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}

		return result;
	}

	/**
	 * Lấy thống kê tổng hợp
	 * 
	 * @param tuNgay  Ngày bắt đầu (có thể null)
	 * @param denNgay Ngày kết thúc (có thể null)
	 * @return Map chứa các thông tin thống kê
	 */
	public Map<String, Object> getThongKeTongHop(Date tuNgay, Date denNgay) {
		Map<String, Object> thongKe = new HashMap<>();
		String sql = buildQueryThongKeTongHop(tuNgay, denNgay);

		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			setParametersForThongKeTongHop(stmt, tuNgay, denNgay);

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					populateThongKeTongHop(thongKe, rs);
				}
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Lỗi khi lấy thống kê tổng hợp", e);
			JOptionPane.showMessageDialog(null, "Lỗi khi lấy thống kê: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}

		return thongKe;
	}

	/**
	 * Xây dựng query cho thống kê tổng hợp
	 */
	private String buildQueryThongKeTongHop(Date tuNgay, Date denNgay) {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT ");
		sql.append("COUNT(DISTINCT hd.ma) as soHoaDon, ");
		sql.append("SUM(cthd.soLuong * cthd.donGia) as tongDoanhThu, ");
		sql.append("AVG(cthd.soLuong * cthd.donGia) as trungBinhDoanhThu, ");
		sql.append("SUM(CASE WHEN hd.maDonThuoc IS NOT NULL THEN 1 ELSE 0 END) as soHoaDonTheoDon, ");
		sql.append("SUM(CASE WHEN hd.maDonThuoc IS NULL THEN 1 ELSE 0 END) as soHoaDonKhongTheoDon ");
		sql.append("FROM HoaDon hd ");
		sql.append("JOIN ChiTietHoaDon cthd ON hd.ma = cthd.maHoaDon ");

		sql.append("WHERE (hd.trangThai = N'Hoàn thành' OR hd.trangThai = N'Đã thanh toán') ");

		if (tuNgay != null && denNgay != null) {
			sql.append("AND hd.thoiGianLap BETWEEN ? AND ?");
		}

		return sql.toString();
	}

	/**
	 * Set parameters cho query thống kê tổng hợp
	 */
	private void setParametersForThongKeTongHop(PreparedStatement stmt, Date tuNgay, Date denNgay) throws SQLException {
		if (tuNgay != null && denNgay != null) {
			stmt.setTimestamp(1, new java.sql.Timestamp(tuNgay.getTime()));
			stmt.setTimestamp(2, new java.sql.Timestamp(denNgay.getTime()));
		}
	}

	/**
	 * Đổ dữ liệu vào Map thống kê tổng hợp
	 */
	private void populateThongKeTongHop(Map<String, Object> thongKe, ResultSet rs) throws SQLException {
		thongKe.put("soHoaDon", rs.getInt("soHoaDon"));
		thongKe.put("tongDoanhThu", rs.getDouble("tongDoanhThu"));
		thongKe.put("trungBinhDoanhThu", rs.getDouble("trungBinhDoanhThu"));
		thongKe.put("soHoaDonTheoDon", rs.getInt("soHoaDonTheoDon"));
		thongKe.put("soHoaDonKhongTheoDon", rs.getInt("soHoaDonKhongTheoDon"));
	}

	/**
	 * Lấy doanh thu theo nhân viên
	 * 
	 * @return Map với key là tên nhân viên, value là tổng doanh thu
	 */
	public Map<String, Double> getDoanhThuTheoNhanVien() {
		Map<String, Double> result = new HashMap<>();

		String sql = "SELECT nv.hoTen, SUM(cthd.soLuong * cthd.donGia) as tongDoanhThu " + "FROM HoaDon hd "
				+ "JOIN ChiTietHoaDon cthd ON hd.ma = cthd.maHoaDon " + "JOIN NhanVien nv ON hd.maNhanVien = nv.ma "
				+ "WHERE hd.trangThai = N'Đã thanh toán' " + "GROUP BY nv.hoTen " + "ORDER BY tongDoanhThu DESC";

		try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

			while (rs.next()) {
				result.put(rs.getString("hoTen"), rs.getDouble("tongDoanhThu"));
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Lỗi khi lấy doanh thu theo nhân viên", e);
			JOptionPane.showMessageDialog(null, "Lỗi khi lấy doanh thu nhân viên: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}

		return result;
	}

	/**
	 * Đóng kết nối database
	 */
	public void closeConnection() {
		if (conn != null) {
			try {
				conn.close();
			} catch (SQLException e) {
				LOGGER.log(Level.WARNING, "Lỗi khi đóng kết nối", e);
			}
		}
	}
}