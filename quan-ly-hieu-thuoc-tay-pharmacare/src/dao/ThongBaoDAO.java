package dao;

import db.KetNoiDataBase;
import java.sql.*;
import java.time.LocalDate;

/**
 * DAO để lấy dữ liệu thông báo từ database
 * Hỗ trợ thống kê thuốc hết hạn, sắp hết hạn, phiếu đặt trước, tồn kho thấp
 */
public class ThongBaoDAO {
    private Connection conn;

    public ThongBaoDAO() {
        this.conn = KetNoiDataBase.layKetNoi();
        if (this.conn == null) {
            KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
            this.conn = ketNoi.ketNoi();
            if (this.conn == null) {
                throw new RuntimeException("Không thể thiết lập kết nối cơ sở dữ liệu");
            }
        }
    }

    /**
     * Đếm số thuốc đã hết hạn sử dụng
     * @return Số lượng thuốc hết hạn
     */
    public int demThuocHetHan() {
        String sql = "SELECT COUNT(DISTINCT ma) " +
                     "FROM Thuoc " +
                     "WHERE trangThai = 1 " +
                     "  AND hanSuDung < CAST(GETDATE() AS DATE)";
        
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi đếm thuốc hết hạn: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }

    /**
     * Đếm số thuốc sắp hết hạn trong vòng N ngày
     * @param soNgay Số ngày tính từ hôm nay (mặc định 90 ngày = 3 tháng)
     * @return Số lượng thuốc sắp hết hạn
     */
    public int demThuocSapHetHan(int soNgay) {
        String sql = "SELECT COUNT(DISTINCT ma) " +
                     "FROM Thuoc " +
                     "WHERE trangThai = 1 " +
                     "  AND hanSuDung >= CAST(GETDATE() AS DATE) " +
                     "  AND hanSuDung <= DATEADD(DAY, ?, CAST(GETDATE() AS DATE))";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, soNgay);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi đếm thuốc sắp hết hạn: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }

    /**
     * Đếm số phiếu đặt trước đến ngày nhận hàng hôm nay
     * @return Số lượng phiếu đặt trước cần xử lý
     */
    public int demPhieuDatTruocDenHan() {
        String sql = "SELECT COUNT(*) " +
                     "FROM PhieuDatTruoc " +
                     "WHERE trangThai = N'Đã đặt' " +
                     "  AND ngayNhanDuKien <= CAST(GETDATE() AS DATE)";
        
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi đếm phiếu đặt trước: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }

    /**
     * Đếm số thuốc có tồn kho thấp (dưới ngưỡng cảnh báo)
     * @param ngưỡngCanhBao Số lượng tối thiểu coi là đủ (mặc định 10)
     * @return Số lượng thuốc tồn kho thấp
     */
    public int demThuocTonKhoThap(int ngưỡngCanhBao) {
        String sql = "SELECT COUNT(DISTINCT ma) " +
                     "FROM Thuoc " +
                     "WHERE trangThai = 1 " +
                     "  AND soLuong > 0 " +
                     "  AND soLuong <= ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ngưỡngCanhBao);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi đếm thuốc tồn kho thấp: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }

    public void dongKetNoi() {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("✓ Đã đóng kết nối ThongBaoDAO");
            } catch (SQLException e) {
                System.err.println("❌ Lỗi đóng kết nối: " + e.getMessage());
            }
        }
    }
}