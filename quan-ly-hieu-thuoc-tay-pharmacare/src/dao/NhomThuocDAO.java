package dao;

import entity.NhomThuoc;
import db.KetNoiDataBase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NhomThuocDAO {
    private Connection conn;

    public NhomThuocDAO() {
        this.conn = KetNoiDataBase.layKetNoi();
        if (this.conn == null) {
            KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
            this.conn = ketNoi.ketNoi();
            if (this.conn == null) {
                throw new RuntimeException("Không thể thiết lập kết nối cơ sở dữ liệu");
            }
        }
    }

    // ============== TẠO MÃ TỰ ĐỘNG: NT00000001 ==============
    public String taoMaNhomThuocTuDong() throws SQLException {
        for (int i = 1; i <= 99_999_999; i++) {
            String maNhomThuoc = String.format("NT%08d", i);
            if (!kiemTraMaTonTai(maNhomThuoc)) {
                return maNhomThuoc;
            }
        }
        throw new SQLException("Không tìm thấy mã nhóm thuốc khả dụng! Đã hết dải mã.");
    }

    // ============== KIỂM TRA MÃ/ TRẠNG THÁI SỬ DỤNG ==============
    public boolean kiemTraNhomThuocDangDuocSuDung(String maNhomThuoc) {
        String sql = "SELECT COUNT(*) FROM Thuoc WHERE maNhomThuoc = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhomThuoc);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra nhóm thuốc đang sử dụng: " + e.getMessage());
        }
        return false;
    }

    public boolean kiemTraMaHopLe(String maNhomThuoc) {
        if (maNhomThuoc == null || !maNhomThuoc.startsWith("NT") || maNhomThuoc.length() != 10) {
            return false;
        }
        try {
            String phanSo = maNhomThuoc.substring(2);
            long soThuTu = Long.parseLong(phanSo);
            return soThuTu >= 1 && soThuTu <= 99_999_999;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public boolean kiemTraMaTonTai(String ma) {
        String sql = "SELECT COUNT(*) FROM NhomThuoc WHERE ma = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ma);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra mã tồn tại: " + e.getMessage());
        }
        return false;
    }

    // ============== SELECT DANH SÁCH ==============
    public List<NhomThuoc> layTatCaNhomThuoc() {
        List<NhomThuoc> ds = new ArrayList<>();
        String sql = "SELECT ma, tenNhomThuoc FROM NhomThuoc ORDER BY ma ASC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                ds.add(mapNhomThuoc(rs));
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách nhóm thuốc: " + e.getMessage());
        }
        return ds;
    }

    // alias gọn cho controller
    public List<NhomThuoc> layTatCa() {
        return layTatCaNhomThuoc();
    }

    public NhomThuoc layNhomThuocTheoMa(String ma) {
        String sql = "SELECT ma, tenNhomThuoc FROM NhomThuoc WHERE ma = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ma);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapNhomThuoc(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy nhóm thuốc theo mã: " + e.getMessage());
        }
        return null;
    }

    public List<NhomThuoc> timKiemNhomThuoc(String tuKhoa) {
        List<NhomThuoc> ds = new ArrayList<>();

        String sql = "SELECT ma, tenNhomThuoc FROM NhomThuoc " +
                     "WHERE ma LIKE ? OR tenNhomThuoc LIKE ? " +
                     "ORDER BY ma ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String timKiem = "%" + tuKhoa.trim() + "%";
            ps.setString(1, timKiem);
            ps.setString(2, timKiem);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(mapNhomThuoc(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi tìm kiếm nhóm thuốc: " + e.getMessage());
        }
        return ds;
    }

    // ============== INSERT / UPDATE / DELETE ==============
    public boolean themNhomThuoc(NhomThuoc nhomThuoc) {
        String sql = "INSERT INTO NhomThuoc (ma, tenNhomThuoc) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nhomThuoc.getMa());
            ps.setString(2, nhomThuoc.getTenNhomThuoc());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi thêm nhóm thuốc: " + e.getMessage());
            return false;
        }
    }

    public boolean capNhatNhomThuoc(NhomThuoc nhomThuoc) {
        String sql = "UPDATE NhomThuoc SET tenNhomThuoc = ? WHERE ma = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nhomThuoc.getTenNhomThuoc());
            ps.setString(2, nhomThuoc.getMa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật nhóm thuốc: " + e.getMessage());
            return false;
        }
    }

    public boolean xoaNhomThuoc(String ma) {
        // kiểm tra FK
        if (kiemTraNhomThuocDangDuocSuDung(ma)) {
            System.err.println("Không thể xóa! Nhóm thuốc đang được sử dụng bởi các thuốc khác.");
            return false;
        }

        String sql = "DELETE FROM NhomThuoc WHERE ma = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ma);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi xóa nhóm thuốc: " + e.getMessage());
            return false;
        }
    }

    public int xoaNhieuNhomThuoc(List<String> dsMa) {
        if (dsMa == null || dsMa.isEmpty()) return 0;

        String sql = "DELETE FROM NhomThuoc WHERE ma = ?";
        int demXoa = 0;
        List<String> khongXoaDuoc = new ArrayList<>();

        try {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (String ma : dsMa) {
                    if (kiemTraNhomThuocDangDuocSuDung(ma)) {
                        khongXoaDuoc.add(ma);
                        continue;
                    }
                    ps.setString(1, ma);
                    demXoa += ps.executeUpdate();
                }
            }

            conn.commit();

            if (!khongXoaDuoc.isEmpty()) {
                System.err.println("Không thể xóa các nhóm thuốc đang được sử dụng: " +
                        String.join(", ", khongXoaDuoc));
            }

        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignored) {}
            System.err.println("Lỗi xóa nhiều nhóm thuốc: " + e.getMessage());
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }

        return demXoa;
    }

    public boolean kiemTraTenTonTai(String ten, String maLoaiTru) {
        String sql = "SELECT COUNT(*) FROM NhomThuoc WHERE LOWER(TRIM(tenNhomThuoc)) = LOWER(?)";
        if (maLoaiTru != null && !maLoaiTru.trim().isEmpty()) {
            sql += " AND ma != ?";
        }

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ten.trim());
            if (maLoaiTru != null && !maLoaiTru.trim().isEmpty()) {
                ps.setString(2, maLoaiTru.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra tên tồn tại: " + e.getMessage());
        }
        return false;
    }

    public List<NhomThuoc> layDanhSachPhanTrang(int trang, int soDongMoiTrang) {
        List<NhomThuoc> ds = new ArrayList<>();
        int offset = (trang - 1) * soDongMoiTrang;
        String sql = "SELECT ma, tenNhomThuoc FROM NhomThuoc " +
                     "ORDER BY ma ASC " +
                     "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, offset);
            ps.setInt(2, soDongMoiTrang);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(mapNhomThuoc(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách phân trang: " + e.getMessage());
        }
        return ds;
    }

    public int demTongSoNhomThuoc() {
        String sql = "SELECT COUNT(*) FROM NhomThuoc";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Lỗi đếm tổng số nhóm thuốc: " + e.getMessage());
        }
        return 0;
    }

    private NhomThuoc mapNhomThuoc(ResultSet rs) throws SQLException {
        NhomThuoc n = new NhomThuoc();
        n.setMa(rs.getString("ma"));
        n.setTenNhomThuoc(rs.getString("tenNhomThuoc"));
        return n;
    }

    public void closeConnection() {
        if (conn != null) {
            try { conn.close(); } catch (SQLException e) {
                System.err.println("Lỗi đóng kết nối: " + e.getMessage());
            }
        }
    }
}
