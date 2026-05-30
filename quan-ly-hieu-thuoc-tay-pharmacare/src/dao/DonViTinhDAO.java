package dao;

import entity.DonViTinh;
import db.KetNoiDataBase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DonViTinhDAO {
    private Connection conn;

    /**
     * Constructor thiết lập kết nối cơ sở dữ liệu
     */
    public DonViTinhDAO() {
        this.conn = KetNoiDataBase.layKetNoi();
        if (this.conn == null) {
            KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
            this.conn = ketNoi.ketNoi();
            if (this.conn == null) {
                throw new RuntimeException("Không thể thiết lập kết nối cơ sở dữ liệu");
            }
        }
    }

    // ==================== CÁC PHƯƠNG THỨC CHÍNH ====================

    /**
     * Lấy tất cả đơn vị tính từ database
     */
    public List<DonViTinh> layTatCaDonViTinh() {
        List<DonViTinh> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM DonViTinh ORDER BY ma ASC";
        
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                danhSach.add(mapDonViTinh(rs));
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách đơn vị tính: " + e.getMessage());
        }
        return danhSach;
    }

    /**
     * Lấy đơn vị tính theo mã
     */
    public DonViTinh layDonViTinhTheoMa(String ma) {
        String sql = "SELECT * FROM DonViTinh WHERE ma = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ma);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapDonViTinh(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy đơn vị tính theo mã: " + e.getMessage());
        }
        return null;
    }

    /**
     * Tìm kiếm đơn vị tính theo từ khóa
     */

   public List<DonViTinh> timKiemDonViTinh(String tuKhoa) {
       List<DonViTinh> danhSach = new ArrayList<>();
       
       // Tối ưu: Tìm kiếm không phân biệt hoa thường
       String sql = "SELECT * FROM DonViTinh WHERE " +
                    "LOWER(ma) LIKE LOWER(?) OR " +
                    "LOWER(tenDonViTinh) LIKE LOWER(?) OR " +
                    "CAST(tyLeQuyDoi AS VARCHAR) LIKE ? " +
                    "ORDER BY ma ASC";
       
       try (PreparedStatement ps = conn.prepareStatement(sql)) {
           String timKiem = "%" + tuKhoa.trim() + "%";
           ps.setString(1, timKiem);
           ps.setString(2, timKiem);
           ps.setString(3, timKiem);
           
           try (ResultSet rs = ps.executeQuery()) {
               while (rs.next()) {
                   danhSach.add(mapDonViTinh(rs));
               }
           }
       } catch (SQLException e) {
           System.err.println("Lỗi tìm kiếm đơn vị tính: " + e.getMessage());
           e.printStackTrace();
       }
       return danhSach;
   }

    /**
     * Thêm đơn vị tính mới
     */
    public boolean themDonViTinh(DonViTinh dvt) {
        String sql = "INSERT INTO DonViTinh (ma, tenDonViTinh, tyLeQuyDoi) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dvt.getMa());
            ps.setString(2, dvt.getTenDonViTinh());
            ps.setInt(3, dvt.getTyLeQuyDoi());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi thêm đơn vị tính: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cập nhật thông tin đơn vị tính
     */
    public boolean capNhatDonViTinh(DonViTinh dvt) {
        String sql = "UPDATE DonViTinh SET tenDonViTinh = ?, tyLeQuyDoi = ? WHERE ma = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dvt.getTenDonViTinh());
            ps.setInt(2, dvt.getTyLeQuyDoi());
            ps.setString(3, dvt.getMa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật đơn vị tính: " + e.getMessage());
            return false;
        }
    }

    /**
     * Xóa đơn vị tính theo mã
     */
    public boolean xoaDonViTinh(String ma) {
        String sql = "DELETE FROM DonViTinh WHERE ma = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ma);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi xóa đơn vị tính: " + e.getMessage());
            return false;
        }
    }

    /**
     * Xóa nhiều đơn vị tính (transaction)
     */
    public int xoaNhieuDonViTinh(List<String> danhSachMa) {
        if (danhSachMa == null || danhSachMa.isEmpty()) return 0;
        String sql = "DELETE FROM DonViTinh WHERE ma = ?";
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
                System.err.println("Lỗi rollback khi xóa nhiều đơn vị tính: " + ex.getMessage());
            }
            System.err.println("Lỗi xóa nhiều đơn vị tính: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Lỗi set auto commit: " + e.getMessage());
            }
        }
        return soXoa;
    }

    // ==================== KIỂM TRA TRÙNG LẶP ====================

    /**
     * Kiểm tra mã đơn vị tính đã tồn tại
     * Kiểm tra cả dạng đầy đủ (DVT0000001) và dạng rút gọn (DVT1)
     */
    public boolean kiemTraMaTonTai(String ma) {
        String sql = "SELECT COUNT(*) FROM DonViTinh WHERE ma = ? OR ma = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ma);
            ps.setString(2, taoMaRutGon(ma));
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra mã đơn vị tính: " + e.getMessage());
        }
        return false;
    }


    /**
     * Kiểm tra tên đơn vị tính tồn tại
     */
    public boolean kiemTraTenTonTai(String ten, String maLoaiTru) {
        String sql = "SELECT COUNT(*) FROM DonViTinh WHERE LOWER(TRIM(tenDonViTinh)) = LOWER(?)";
        if (maLoaiTru != null && !maLoaiTru.trim().isEmpty()) sql += " AND ma != ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ten.trim());
            if (maLoaiTru != null && !maLoaiTru.trim().isEmpty()) ps.setString(2, maLoaiTru.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra tên tồn tại: " + e.getMessage());
        }
        return false;
    }



    /**
     * Kiểm tra tính hợp lệ của mã đơn vị tính
     */
    public boolean kiemTraMaHopLe(String maDonViTinh) {
        if (maDonViTinh == null || !maDonViTinh.startsWith("DVT") || maDonViTinh.length() != 9) {
            return false;
        }
        try {
            String phanSo = maDonViTinh.substring(3);
            long soThuTu = Long.parseLong(phanSo);
            return soThuTu >= 1 && soThuTu <= 999999;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Tạo mã đơn vị tính tự động theo format DVT + 7 chữ số
     * Tìm kiếm tuần tự từ số nhỏ nhất chưa được sử dụng
     */
    public String taoMaDonViTinhTuDong() {
        try {
            // Lấy mã lớn nhất hiện có
            String sql = "SELECT MAX(CAST(SUBSTRING(ma, 4, 7) AS INT)) as maxNum FROM DonViTinh WHERE ma LIKE 'DVT%'";
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                int soThuTu = 1;
                if (rs.next() && rs.getObject("maxNum") != null) {
                    soThuTu = rs.getInt("maxNum") + 1;
                }

                // Tìm mã đầu tiên chưa được sử dụng (tương tự logic NV)
                String maMoi;
                while (soThuTu <= 9999999) {
                    maMoi = String.format("DVT%07d", soThuTu);
                    if (!kiemTraMaTonTai(maMoi)) {
                        return maMoi;
                    }
                    soThuTu++;
                }
                
                // Nếu vượt quá giới hạn, dùng mã dự phòng
                return taoMaDonViTinhDuPhong();
            }
        } catch (SQLException e) {
            System.err.println("Lỗi tạo mã đơn vị tính: " + e.getMessage());
            return taoMaDonViTinhDuPhong();
        }
    }

    /**
     * Tạo mã dự phòng khi không thể tạo mã tuần tự
     */
    private String taoMaDonViTinhDuPhong() {
        long timestamp = System.currentTimeMillis() % 10000000;
        String maDuPhong = String.format("DVT%07d", timestamp);
        
        // Đảm bảo mã dự phòng chưa tồn tại
        while (kiemTraMaTonTai(maDuPhong)) {
            timestamp = (timestamp + 1) % 10000000;
            maDuPhong = String.format("DVT%07d", timestamp);
        }
        return maDuPhong;
    }

    /**
     * Rút gọn mã đơn vị tính (loại bỏ các số 0 đầu)
     * DVT0000001 -> DVT1
     */
    private String taoMaRutGon(String maDonViTinh) {
        if (maDonViTinh == null || !maDonViTinh.startsWith("DVT")) {
            return maDonViTinh;
        }
        try {
            String phanSo = maDonViTinh.substring(3);
            int so = Integer.parseInt(phanSo);
            return "DVT" + so;
        } catch (Exception e) {
            return maDonViTinh;
        }
    }

    /**
     * Lấy danh sách đơn vị tính phân trang
     */
    public List<DonViTinh> layDanhSachPhanTrang(int trang, int soDongMoiTrang) {
        List<DonViTinh> danhSach = new ArrayList<>();
        int offset = (trang - 1) * soDongMoiTrang;
        String sql = "SELECT * FROM DonViTinh ORDER BY ma ASC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, offset);
            ps.setInt(2, soDongMoiTrang);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(mapDonViTinh(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách phân trang: " + e.getMessage());
        }
        return danhSach;
    }

    /**
     * Đếm tổng số đơn vị tính
     */
    public int demTongSoDonViTinh() {
        String sql = "SELECT COUNT(*) FROM DonViTinh";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi đếm tổng số đơn vị tính: " + e.getMessage());
        }
        return 0;
    }

    // ==================== HÀM MAP KẾT QUẢ ====================

    /**
     * Tạo đối tượng DonViTinh từ ResultSet
     */
    private DonViTinh mapDonViTinh(ResultSet rs) throws SQLException {
        DonViTinh dvt = new DonViTinh();
        dvt.setMa(rs.getString("ma"));
        dvt.setTenDonViTinh(rs.getString("tenDonViTinh"));
        int tyLeQuyDoi = rs.getInt("tyLeQuyDoi");
        dvt.setTyLeQuyDoi(tyLeQuyDoi);
        return dvt;
    }

    /**
     * Đóng kết nối cơ sở dữ liệu
     */
    public void closeConnection() {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Lỗi đóng kết nối: " + e.getMessage());
            }
        }
    }
}