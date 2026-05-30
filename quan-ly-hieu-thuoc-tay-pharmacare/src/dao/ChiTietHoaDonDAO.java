package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JOptionPane;

import db.KetNoiDataBase;

public class ChiTietHoaDonDAO {
	private Connection conn;

	public ChiTietHoaDonDAO() {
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
			JOptionPane.showMessageDialog(null, "Lỗi khởi tạo ChiTietHoaDonDAO:\n" + e.getMessage(), "Lỗi khởi tạo",
					JOptionPane.ERROR_MESSAGE);
			throw new RuntimeException("Lỗi khởi tạo ChiTietHoaDonDAO: " + e.getMessage(), e);
		}
	}

	public Map<String, Double> layDoanhThuThuoc(boolean top5, String loaiBanHang, String maNhanVien) {
		Map<String, Double> thuocMap = new HashMap<>();
		String sql = "SELECT " + (top5 ? "TOP 5 " : "") + "t.tenThuoc, SUM(c.soLuong * c.donGia) AS doanhThu "
				+ "FROM ChiTietHoaDon c " + "JOIN Thuoc t ON c.maThuoc = t.ma " + "JOIN HoaDon h ON c.maHoaDon = h.ma "
				+ "WHERE (? = 'Tất cả' OR (? = 'Theo đơn' AND h.maDonThuoc IS NOT NULL) OR (? = 'Không theo đơn' AND h.maDonThuoc IS NULL)) "
				+ "AND (? = '' OR h.maNhanVien = ?) " + "GROUP BY t.tenThuoc " + (top5 ? "ORDER BY doanhThu DESC" : "");

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, loaiBanHang);
			pstmt.setString(2, loaiBanHang);
			pstmt.setString(3, loaiBanHang);
			pstmt.setString(4, maNhanVien);
			pstmt.setString(5, maNhanVien);
			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					thuocMap.put(rs.getString("tenThuoc"), rs.getDouble("doanhThu"));
				}
			}
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Lỗi khi tính doanh thu thuốc: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
		return thuocMap;
	}

	public void dongKetNoi() {
		if (conn != null) {
			try {
				conn.close();
				System.out.println("Đã đóng kết nối ChiTietHoaDonDAO.");
			} catch (SQLException e) {
				JOptionPane.showMessageDialog(null, "Lỗi khi đóng kết nối: " + e.getMessage(), "Lỗi",
						JOptionPane.ERROR_MESSAGE);
				e.printStackTrace();
			}
		}
	}
}