package dao;

import entity.ViTriKe;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import db.KetNoiDataBase;

public class ViTriKeDAO {
    private Connection conn;

    public ViTriKeDAO() {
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
     * Kiểm tra và khôi phục kết nối nếu bị đóng
     */
    private void kiemTraKetNoi() throws SQLException {
        if (conn == null || conn.isClosed()) {
            KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
            this.conn = ketNoi.ketNoi();
            if (this.conn == null) {
                throw new SQLException("Không thể khôi phục kết nối cơ sở dữ liệu");
            }
        }
    }

    public List<ViTriKe> layTatCaViTriKe() throws SQLException {
        kiemTraKetNoi();
        List<ViTriKe> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM ViTriKe";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ViTriKe vtk = new ViTriKe();
                vtk.setMa(rs.getString("ma"));
                vtk.setHang(rs.getString("hang"));
                vtk.setCot(rs.getString("cot"));
                danhSach.add(vtk);
            }
        }
        return danhSach;
    }

    public boolean themViTriKe(ViTriKe vtk) throws SQLException {
        kiemTraKetNoi();
        if (kiemTraMaTonTai(vtk.getMa())) {
            System.err.println("Mã vị trí kệ đã tồn tại: " + vtk.getMa());
            return false;
        }

        String sql = "INSERT INTO ViTriKe (ma, hang, cot) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, vtk.getMa());
            pstmt.setString(2, vtk.getHang());
            pstmt.setString(3, vtk.getCot());
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Lỗi thêm vị trí kệ: " + e.getMessage());
            return false;
        }
    }

    public boolean xoaViTriKe(String ma) throws SQLException {
        kiemTraKetNoi();
        String sql = "DELETE FROM ViTriKe WHERE ma = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ma);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean capNhatViTriKe(ViTriKe vtk) throws SQLException {
        kiemTraKetNoi();
        String sql = "UPDATE ViTriKe SET hang = ?, cot = ? WHERE ma = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, vtk.getHang());
            pstmt.setString(2, vtk.getCot());
            pstmt.setString(3, vtk.getMa());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean kiemTraMaTonTai(String ma) throws SQLException {
        kiemTraKetNoi();
        String sql = "SELECT COUNT(*) FROM ViTriKe WHERE ma = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ma);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public String taoMaViTriKeTuDong() throws SQLException {
        kiemTraKetNoi();
        String maMoi = "VTK000001";
        int soThuTu = 1;
        while (kiemTraMaTonTai(maMoi)) {
            soThuTu++;
            maMoi = String.format("VTK%06d", soThuTu);
        }
        return maMoi;
    }

    public ViTriKe layViTriKeTheoMa(String ma) throws SQLException {
        kiemTraKetNoi();
        String sql = "SELECT * FROM ViTriKe WHERE ma = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ma);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                ViTriKe vtk = new ViTriKe();
                vtk.setMa(rs.getString("ma"));
                vtk.setHang(rs.getString("hang"));
                vtk.setCot(rs.getString("cot"));
                return vtk;
            }
            return null;
        }
    }
    
    /**
     * Kiểm tra vị trí (hàng + cột) đã tồn tại chưa
     * @param hang Hàng cần kiểm tra
     * @param cot Cột cần kiểm tra
     * @return ViTriKe nếu đã tồn tại, null nếu chưa tồn tại
     * @throws SQLException
     */
    public ViTriKe kiemTraViTriTonTai(String hang, String cot) throws SQLException {
        String sql = "SELECT * FROM ViTriKe WHERE hang = ? AND cot = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = KetNoiDataBase.layKetNoi();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, hang);
            stmt.setString(2, cot);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                ViTriKe vtk = new ViTriKe();
                vtk.setMa(rs.getString("ma"));
                vtk.setHang(rs.getString("hang"));
                vtk.setCot(rs.getString("cot"));
                return vtk;
            }
        } catch (SQLException e) {
            System.err.println("[DAO] Lỗi kiểm tra vị trí tồn tại: " + e.getMessage());
            throw e;
        } finally {
            // Đóng ResultSet
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    System.err.println("[DAO] Lỗi đóng ResultSet: " + e.getMessage());
                }
            }
            // Đóng PreparedStatement
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    System.err.println("[DAO] Lỗi đóng PreparedStatement: " + e.getMessage());
                }
            }
            // Không đóng Connection vì dùng chung
        }
        
        return null;
    }
    
    /**
     * Xóa nhiều vị trí kệ - ĐÃ SỬA LỖI
     * Sử dụng batch update để tăng hiệu suất và tránh lỗi connection
     */
    public int xoaNhieuViTriKe(List<String> danhSachMa) throws SQLException {
        if (danhSachMa == null || danhSachMa.isEmpty()) {
            return 0;
        }
        
        kiemTraKetNoi();
        String sql = "DELETE FROM ViTriKe WHERE ma = ?";
        int soLuongXoaThanhCong = 0;
        
        PreparedStatement pstmt = null;
        try {
            // Tắt auto-commit để xử lý batch
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            
            pstmt = conn.prepareStatement(sql);
            
            for (String ma : danhSachMa) {
                try {
                    pstmt.setString(1, ma);
                    pstmt.addBatch();
                } catch (SQLException e) {
                    System.err.println("Lỗi khi thêm batch cho mã: " + ma + " - " + e.getMessage());
                }
            }
            
            // Thực thi batch
            int[] ketQua = pstmt.executeBatch();
            
            // Đếm số lượng xóa thành công
            for (int kq : ketQua) {
                if (kq > 0 || kq == Statement.SUCCESS_NO_INFO) {
                    soLuongXoaThanhCong++;
                }
            }
            
            // Commit transaction
            conn.commit();
            
            // Khôi phục auto-commit
            conn.setAutoCommit(autoCommit);
            
        } catch (SQLException e) {
            // Rollback nếu có lỗi
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                System.err.println("Lỗi khi rollback: " + ex.getMessage());
            }
            System.err.println("Lỗi khi xóa nhiều vị trí kệ: " + e.getMessage());
            throw e;
        } finally {
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    System.err.println("Lỗi khi đóng PreparedStatement: " + e.getMessage());
                }
            }
        }
        
        return soLuongXoaThanhCong;
    }
    
    public List<ViTriKe> timKiemViTriKe(String tuKhoa) throws SQLException {
        kiemTraKetNoi();
        List<ViTriKe> ds = new ArrayList<>();

        // Tìm theo mã, hàng, cột (không phân biệt hoa/thường)
        String sql = 
            "SELECT * FROM ViTriKe " +
            "WHERE LOWER(ma) LIKE LOWER(?) " +
            "   OR LOWER(hang) LIKE LOWER(?) " +
            "   OR CAST(cot AS VARCHAR) LIKE ? " +
            "ORDER BY ma ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + tuKhoa.trim() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ViTriKe vtk = new ViTriKe();
                    vtk.setMa(rs.getString("ma"));
                    vtk.setHang(rs.getString("hang"));
                    vtk.setCot(rs.getString("cot"));
                    ds.add(vtk);
                }
            }
        }
        return ds;
    }

    public void closeConnection() throws SQLException {
        if (conn != null && !conn.isClosed()) {
            conn.close();
        }
    }
}