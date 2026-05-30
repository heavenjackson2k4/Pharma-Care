package dao;

import entity.KhachHang;
import db.KetNoiDataBase;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JOptionPane;

public class KhachHangDAO {
    private Connection conn;
    private static final Logger LOGGER = Logger.getLogger(KhachHangDAO.class.getName());
    private static final String MA_PREFIX = "KH";
    private static final int MA_LENGTH = 10;
    private static final int MAX_SO_THU_TU = 99999999;

    public KhachHangDAO() {
        try {
            this.conn = KetNoiDataBase.layKetNoi();
            if (this.conn == null) {
                KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
                this.conn = ketNoi.ketNoi();
                if (this.conn == null) {
                    JOptionPane.showMessageDialog(null, 
                        "Không thể thiết lập kết nối cơ sở dữ liệu!", 
                        "Lỗi kết nối", 
                        JOptionPane.ERROR_MESSAGE);
                    throw new SQLException("Không thể thiết lập kết nối cơ sở dữ liệu");
                }
            }
            taoBangKhachHang();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Lỗi khởi tạo KhachHangDAO:\n" + e.getMessage(), 
                "Lỗi khởi tạo", 
                JOptionPane.ERROR_MESSAGE);
            throw new RuntimeException("Lỗi khởi tạo KhachHangDAO: " + e.getMessage(), e);
        }
    }

    // Kiểm tra bảng tồn tại
    public boolean kiemTraBangTonTai() throws SQLException {
        try {
            DatabaseMetaData metaData = conn.getMetaData();
            try (ResultSet rs = metaData.getTables(null, null, "KhachHang", new String[]{"TABLE"})) {
                return rs.next();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Lỗi khi kiểm tra bảng KhachHang:\n" + e.getMessage(), 
                "Lỗi kiểm tra bảng", 
                JOptionPane.ERROR_MESSAGE);
            throw new SQLException("Lỗi khi kiểm tra bảng KhachHang: " + e.getMessage(), e);
        }
    }
 // 1. CẬP NHẬT: taoBangKhachHang() - Thêm cột trangThai
    public void taoBangKhachHang() throws SQLException {
        String sql = "IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'KhachHang') " +
            "CREATE TABLE KhachHang (" +
            "ma VARCHAR(10) PRIMARY KEY, " +
            "hoTen NVARCHAR(200) NOT NULL, " +
            "sdt VARCHAR(10) NOT NULL, " +
            "email VARCHAR(100), " +
            "diaChi NVARCHAR(300), " +
            "gioiTinh NVARCHAR(10), " +
            "ngaySinh DATE, " +
            "ngayThamGia DATE, " +
            "diemTichLuy INT DEFAULT 0, " +
            "hang NVARCHAR(20), " +
            "trangThai BIT DEFAULT 1" +  // THÊM DÒNG NÀY
            ")";
        
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Lỗi khi tạo bảng KhachHang:\n" + e.getMessage(),
                "Lỗi tạo bảng",
                JOptionPane.ERROR_MESSAGE);
            throw new SQLException("Lỗi khi tạo bảng KhachHang: " + e.getMessage(), e);
        }
    }



 // 2. CẬP NHẬT: layTatCaKhachHang() - Chỉ lấy khách hàng chưa xóa
    public List<KhachHang> layTatCaKhachHang() throws SQLException {
        List<KhachHang> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang WHERE trangThai = 1 ORDER BY ma ASC";  // THÊM WHERE
        
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                danhSach.add(taoKhachHangTuResultSet(rs));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Lỗi lấy danh sách khách hàng:\n" + e.getMessage(),
                "Lỗi truy vấn",
                JOptionPane.ERROR_MESSAGE);
            throw new SQLException("Lỗi lấy danh sách khách hàng: " + e.getMessage(), e);
        }
        return danhSach;
    }
    // 3. CẬP NHẬT: layTatCaKhachHangBanHang()
    public List<KhachHang> layTatCaKhachHangBanHang() {
        List<KhachHang> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang WHERE trangThai = 1 ORDER BY ma ASC";  // THÊM WHERE
        
        try (Connection conn = KetNoiDataBase.layKetNoi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                KhachHang kh = new KhachHang();
                kh.setMa(rs.getString("ma"));
                kh.setHoTen(rs.getString("hoTen"));
                kh.setSdt(rs.getString("sdt"));
                kh.setGioiTinh(rs.getString("gioiTinh"));
                kh.setNgayThamGia(rs.getDate("ngayThamGia") != null ? 
                    rs.getDate("ngayThamGia").toLocalDate() : null);
                kh.setNgaySinh(rs.getDate("ngaySinh") != null ? 
                    rs.getDate("ngaySinh").toLocalDate() : null);
                kh.setDiemTichLuy(rs.getInt("diemTichLuy"));
                kh.setHang(rs.getString("hang"));
                kh.setEmail(rs.getString("email"));
                kh.setDiaChi(rs.getString("diaChi"));
                kh.setTrangThai(rs.getBoolean("trangThai"));  // THÊM DÒNG NÀY
                danhSach.add(kh);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách khách hàng: " + e.getMessage(), e);
        }
        return danhSach;
    }

 // 4. CẬP NHẬT: layTatCa()
    public List<KhachHang> layTatCa() {
        List<KhachHang> ds = new ArrayList<>();
        String sql = "SELECT ma, hoTen, sdt, gioiTinh, ngayThamGia, ngaySinh, " +
                     "diemTichLuy, hang, email, diaChi, trangThai " +  // THÊM trangThai
                     "FROM KhachHang WHERE trangThai = 1";  // THÊM WHERE
        
        try (Connection conn = KetNoiDataBase.layKetNoi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(mapDong(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ds;
    }

    // 5. CẬP NHẬT: layKhachHangTheoMa()
    public KhachHang layKhachHangTheoMa(String maKhachHang) throws SQLException {
        String sql = "SELECT * FROM KhachHang WHERE ma = ? AND trangThai = 1";  // THÊM AND
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKhachHang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return taoKhachHangTuResultSet(rs);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Lỗi lấy khách hàng theo mã:\n" + e.getMessage(),
                "Lỗi truy vấn",
                JOptionPane.ERROR_MESSAGE);
            throw new SQLException("Lỗi lấy khách hàng theo mã: " + e.getMessage(), e);
        }
        return null;
    }
    /**
     * Lấy thông tin khách hàng đã xóa theo mã
     * @param maKhachHang mã khách hàng cần lấy
     * @return KhachHang nếu tìm thấy, null nếu không tìm thấy
     * @throws SQLException nếu có lỗi truy vấn
     */
    public KhachHang layKhachHangDaXoaTheoMa(String maKhachHang) throws SQLException {
        String sql = "SELECT * FROM KhachHang WHERE ma = ? AND trangThai = 0";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKhachHang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return taoKhachHangTuResultSet(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi lấy khách hàng đã xóa theo mã: " + maKhachHang, e);
            throw new SQLException("Lỗi lấy khách hàng đã xóa theo mã: " + e.getMessage(), e);
        }
        return null;
    }

    // 6. CẬP NHẬT: mapDong() - Thêm trangThai
    private KhachHang mapDong(ResultSet rs) throws SQLException {
        KhachHang kh = new KhachHang();
        kh.setMa(rs.getString("ma"));
        kh.setHoTen(rs.getNString("hoTen"));
        kh.setSdt(rs.getString("sdt"));
        kh.setGioiTinh(rs.getNString("gioiTinh"));
        
        Date sqlNgayThamGia = rs.getDate("ngayThamGia");
        if (sqlNgayThamGia != null) {
            kh.setNgayThamGia(sqlNgayThamGia.toLocalDate());
        }
        
        Date sqlNgaySinh = rs.getDate("ngaySinh");
        if (sqlNgaySinh != null) {
            kh.setNgaySinh(sqlNgaySinh.toLocalDate());
        }
        
        kh.setDiemTichLuy(rs.getInt("diemTichLuy"));
        kh.setHang(rs.getString("hang"));
        kh.setEmail(rs.getString("email"));
        kh.setDiaChi(rs.getNString("diaChi"));
        kh.setTrangThai(rs.getBoolean("trangThai"));  // THÊM DÒNG NÀY
        return kh;
    }

 // 7. CẬP NHẬT: timKiemKhachHang()
    public List<KhachHang> timKiemKhachHang(String tuKhoa) throws SQLException {
        List<KhachHang> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang WHERE trangThai = 1 AND (" +  // THÊM trangThai = 1
                     "ma LIKE ? OR hoTen LIKE ? OR sdt LIKE ? OR gioiTinh LIKE ? OR " +
                     "hang LIKE ? OR email LIKE ? OR diaChi LIKE ?) " +
                     "ORDER BY ma ASC";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String timKiem = "%" + tuKhoa.trim() + "%";
            for (int i = 1; i <= 7; i++) {
                ps.setString(i, timKiem);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(taoKhachHangTuResultSet(rs));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Lỗi tìm kiếm khách hàng:\n" + e.getMessage(),
                "Lỗi tìm kiếm",
                JOptionPane.ERROR_MESSAGE);
            throw new SQLException("Lỗi tìm kiếm khách hàng: " + e.getMessage(), e);
        }
        return danhSach;
    }

    // 8. CẬP NHẬT: themKhachHang() - Set trangThai = true
    public boolean themKhachHang(KhachHang kh) throws SQLException {
        if (kh.getMa() == null || kh.getMa().trim().isEmpty()) {
            throw new SQLException("Mã khách hàng không được để trống!");
        }
        
        if (kiemTraMaTonTai(kh.getMa())) {
            throw new SQLException("Mã khách hàng '" + kh.getMa() + "' đã tồn tại trong hệ thống!");
        }
        
        String sql = "INSERT INTO KhachHang (ma, hoTen, sdt, gioiTinh, ngayThamGia, " +
                     "ngaySinh, diemTichLuy, hang, email, diaChi, trangThai) " +  // THÊM trangThai
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";  // THÊM ?
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kh.getMa().trim());
            ps.setString(2, kh.getHoTen());
            ps.setString(3, kh.getSdt());
            ps.setString(4, kh.getGioiTinh());
            ps.setDate(5, kh.getNgayThamGia() != null ? Date.valueOf(kh.getNgayThamGia()) : null);
            ps.setDate(6, kh.getNgaySinh() != null ? Date.valueOf(kh.getNgaySinh()) : null);
            ps.setInt(7, kh.getDiemTichLuy());
            ps.setString(8, kh.getHang());
            ps.setString(9, kh.getEmail());
            ps.setString(10, kh.getDiaChi());
            ps.setBoolean(11, true);  // THÊM DÒNG NÀY - mặc định là chưa xóa
            
            int result = ps.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null,
                    "Thêm khách hàng thành công!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new SQLException("Lỗi thêm khách hàng: " + e.getMessage(), e);
        }
    }

    // 9. THAY ĐỔI: xoaKhachHang() - Xóa mềm thay vì xóa cứng
    public boolean xoaKhachHang(String maKhachHang) throws SQLException {
        String sql = "UPDATE KhachHang SET trangThai = 0 WHERE ma = ? AND trangThai = 1";  // ĐỔI DELETE -> UPDATE
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKhachHang);
            int result = ps.executeUpdate();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(null,
                    "Xóa khách hàng thành công!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
                return true;
            } else {
                JOptionPane.showMessageDialog(null,
                    "Không tìm thấy khách hàng với mã: " + maKhachHang,
                    "Không tìm thấy",
                    JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (SQLException e) {
            throw new SQLException("Lỗi xóa khách hàng: " + e.getMessage(), e);
        }
    }

    // 10. THAY ĐỔI: xoaNhieuKhachHang() - Xóa mềm nhiều khách hàng
    public int xoaNhieuKhachHang(List<String> danhSachMa) throws SQLException {
        if (danhSachMa == null || danhSachMa.isEmpty()) {
            return 0;
        }
        
        String sql = "UPDATE KhachHang SET trangThai = 0 WHERE ma = ? AND trangThai = 1";  // ĐỔI DELETE -> UPDATE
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
            
            JOptionPane.showMessageDialog(null,
                "Đã xóa thành công " + soXoa + " khách hàng!",
                "Thành công",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                throw new SQLException("Lỗi rollback: " + ex.getMessage(), ex);
            }
            throw new SQLException("Lỗi xóa nhiều khách hàng: " + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                throw new SQLException("Lỗi set auto commit: " + e.getMessage(), e);
            }
        }
        return soXoa;
    }
 // Cập nhật thông tin khách hàng
    public boolean capNhatKhachHang(KhachHang kh) throws SQLException {
        String sql = "UPDATE KhachHang SET hoTen = ?, sdt = ?, gioiTinh = ?, ngayThamGia = ?, " +
                     "ngaySinh = ?, diemTichLuy = ?, hang = ?, email = ?, diaChi = ? WHERE ma = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kh.getHoTen());
            ps.setString(2, kh.getSdt());
            ps.setString(3, kh.getGioiTinh());
            ps.setDate(4, kh.getNgayThamGia() != null ? Date.valueOf(kh.getNgayThamGia()) : null);
            ps.setDate(5, kh.getNgaySinh() != null ? Date.valueOf(kh.getNgaySinh()) : null);
            ps.setInt(6, kh.getDiemTichLuy());
            ps.setString(7, kh.getHang());
            ps.setString(8, kh.getEmail());
            ps.setString(9, kh.getDiaChi());
            ps.setString(10, kh.getMa());
            
            int result = ps.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, 
                    "Cập nhật khách hàng thành công!", 
                    "Thành công", 
                    JOptionPane.INFORMATION_MESSAGE);
                return true;
            } else {
                JOptionPane.showMessageDialog(null, 
                    "Không tìm thấy khách hàng với mã: " + kh.getMa(), 
                    "Không tìm thấy", 
                    JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Lỗi cập nhật khách hàng:\n" + e.getMessage(), 
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
            throw new SQLException("Lỗi cập nhật khách hàng: " + e.getMessage(), e);
        }
    }
    
    
    // 2. Khôi phục một khách hàng
    public boolean khoiPhucKhachHang(String maKhachHang) throws SQLException {
        String sql = "UPDATE KhachHang SET trangThai = 1 WHERE ma = ? AND trangThai = 0";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKhachHang);
            int result = ps.executeUpdate();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(null,
                    "Khôi phục khách hàng thành công!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
                return true;
            } else {
                JOptionPane.showMessageDialog(null,
                    "Không tìm thấy khách hàng đã xóa với mã: " + maKhachHang,
                    "Không tìm thấy",
                    JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Lỗi khôi phục khách hàng:\n" + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            throw new SQLException("Lỗi khôi phục khách hàng: " + e.getMessage(), e);
        }
    }

    // 3. Khôi phục nhiều khách hàng (transaction)
    public int khoiPhucNhieuKhachHang(List<String> danhSachMa) throws SQLException {
        if (danhSachMa == null || danhSachMa.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Danh sách mã khách hàng rỗng!",
                "Không có dữ liệu",
                JOptionPane.WARNING_MESSAGE);
            return 0;
        }
        
        String sql = "UPDATE KhachHang SET trangThai = 1 WHERE ma = ? AND trangThai = 0";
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
            
            JOptionPane.showMessageDialog(null,
                "Đã khôi phục thành công " + soKhoiPhuc + " khách hàng!",
                "Thành công",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            try {
                conn.rollback();
                JOptionPane.showMessageDialog(null,
                    "Lỗi khôi phục nhiều khách hàng, đã rollback:\n" + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                throw new SQLException("Lỗi rollback khi khôi phục: " + ex.getMessage(), ex);
            }
            throw new SQLException("Lỗi khôi phục nhiều khách hàng: " + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                throw new SQLException("Lỗi set auto commit: " + e.getMessage(), e);
            }
        }
        return soKhoiPhuc;
    }
    // 11. CẬP NHẬT: kiemTraMaTonTai() - Chỉ kiểm tra khách hàng chưa xóa
    public boolean kiemTraMaTonTai(String ma) throws SQLException {
        String sql = "SELECT COUNT(*) FROM KhachHang WHERE ma = ? AND trangThai = 1";  // THÊM AND
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ma);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new SQLException("Lỗi kiểm tra mã tồn tại: " + e.getMessage(), e);
        }
        return false;
    }

    // 12. CẬP NHẬT: kiemTraSoDienThoaiTonTai()
    public boolean kiemTraSoDienThoaiTonTai(String soDienThoai, String maKhachHangLoaiTru) 
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM KhachHang WHERE TRIM(sdt) = ? AND trangThai = 1";  // THÊM AND
        
        if (maKhachHangLoaiTru != null && !maKhachHangLoaiTru.trim().isEmpty()) {
            sql += " AND ma != ?";
        }
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, soDienThoai.trim());
            if (maKhachHangLoaiTru != null && !maKhachHangLoaiTru.trim().isEmpty()) {
                ps.setString(2, maKhachHangLoaiTru.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new SQLException("Lỗi kiểm tra số điện thoại: " + e.getMessage(), e);
        }
        return false;
    }

    // 13. CẬP NHẬT: kiemTraEmailTonTai()
    public boolean kiemTraEmailTonTai(String email, String maKhachHangLoaiTru) 
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM KhachHang WHERE LOWER(TRIM(email)) = LOWER(?) " +
                     "AND trangThai = 1";  // THÊM AND
        
        if (maKhachHangLoaiTru != null && !maKhachHangLoaiTru.trim().isEmpty()) {
            sql += " AND ma != ?";
        }
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            if (maKhachHangLoaiTru != null && !maKhachHangLoaiTru.trim().isEmpty()) {
                ps.setString(2, maKhachHangLoaiTru.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new SQLException("Lỗi kiểm tra email tồn tại: " + e.getMessage(), e);
        }
        return false;
    }

 
 // 15. CẬP NHẬT: demTongSoKhachHang()
    public int demTongSoKhachHang() throws SQLException {
        String sql = "SELECT COUNT(*) FROM KhachHang WHERE trangThai = 1";  // THÊM WHERE
        
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new SQLException("Lỗi đếm tổng số khách hàng: " + e.getMessage(), e);
        }
        return 0;
    }

    // Cập nhật hạng khách hàng dựa trên điểm tích lũy
    public void capNhatHangKhachHang(String maKhachHang, int diemTichLuy) throws SQLException {
        String hang;
        if (diemTichLuy >= 1000) {
            hang = "Vang";
        } else if (diemTichLuy >= 500) {
            hang = "Bac";
        } else {
            hang = "Dong";
        }
        String sql = "UPDATE KhachHang SET hang = ? WHERE ma = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hang);
            ps.setString(2, maKhachHang);
            int result = ps.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, 
                    "Cập nhật hạng khách hàng thành công!", 
                    "Thành công", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Lỗi cập nhật hạng khách hàng:\n" + e.getMessage(), 
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
            throw new SQLException("Lỗi cập nhật hạng khách hàng: " + e.getMessage(), e);
        }
    }


 // 16. CẬP NHẬT: taoKhachHangTuResultSet()
 private KhachHang taoKhachHangTuResultSet(ResultSet rs) throws SQLException {
     KhachHang kh = new KhachHang();
     kh.setMa(rs.getString("ma"));
     kh.setHoTen(rs.getString("hoTen"));
     kh.setSdt(rs.getString("sdt"));
     kh.setGioiTinh(rs.getString("gioiTinh"));
     
     Date ngayThamGia = rs.getDate("ngayThamGia");
     kh.setNgayThamGia(ngayThamGia != null ? ngayThamGia.toLocalDate() : null);
     
     Date ngaySinh = rs.getDate("ngaySinh");
     kh.setNgaySinh(ngaySinh != null ? ngaySinh.toLocalDate() : null);
     
     kh.setDiemTichLuy(rs.getInt("diemTichLuy"));
     kh.setHang(rs.getString("hang"));
     kh.setEmail(rs.getString("email"));
     kh.setDiaChi(rs.getString("diaChi"));
     kh.setTrangThai(rs.getBoolean("trangThai"));  // THÊM DÒNG NÀY
     return kh;
 }


//17. CẬP NHẬT: taoMaKhachHangTuDong()
public String taoMaKhachHangTuDong() throws SQLException {
  String sql = "SELECT MAX(CAST(SUBSTRING(ma, 3, 8) AS INT)) " +
               "FROM KhachHang " +
               "WHERE ma LIKE 'KH%' AND LEN(ma) = 10 AND trangThai = 1";  // THÊM AND
  
  try (PreparedStatement pstmt = conn.prepareStatement(sql);
       ResultSet rs = pstmt.executeQuery()) {
      
      int maxNumber = 0;
      if (rs.next()) {
          maxNumber = rs.getInt(1);
      }
      
      int soThuTu = maxNumber + 1;
      if (soThuTu > MAX_SO_THU_TU) {
          throw new SQLException("Vượt quá giới hạn mã khách hàng!");
      }
      
      String maDayDu = String.format("KH%08d", soThuTu);
      
      if (kiemTraMaTonTai(maDayDu)) {
          return timMaTrong();
      }
      
      return maDayDu;
  } catch (NumberFormatException e) {
      LOGGER.log(Level.WARNING, "Lỗi parse mã khách hàng", e);
      return timMaTrong();
  }
}

//19. THÊM MỚI: Lấy danh sách khách hàng đã xóa (optional)
public List<KhachHang> layDanhSachKhachHangDaXoa() throws SQLException {
  List<KhachHang> danhSach = new ArrayList<>();
  String sql = "SELECT * FROM KhachHang WHERE trangThai = 0 ORDER BY ma ASC";
  
  try (Statement stmt = conn.createStatement();
       ResultSet rs = stmt.executeQuery(sql)) {
      while (rs.next()) {
          danhSach.add(taoKhachHangTuResultSet(rs));
      }
  } catch (SQLException e) {
      throw new SQLException("Lỗi lấy danh sách khách hàng đã xóa: " + e.getMessage(), e);
  }
  return danhSach;
}
    private String timMaTrong() throws SQLException {
        for (int i = 1; i <= MAX_SO_THU_TU; i++) {
            String maDayDu = String.format("KH%08d", i);
            if (kiemTraMaHopLe(maDayDu) && !kiemTraMaTonTai(maDayDu)) {
                return maDayDu;
            }
        }
        throw new SQLException("Không tìm thấy mã khách hàng khả dụng!");
    }
    
    public boolean kiemTraMaHopLe(String maKhachHang) {
        if (maKhachHang == null || !maKhachHang.startsWith(MA_PREFIX) || 
            maKhachHang.length() != MA_LENGTH) {
            return false;
        }
        
        try {
            String phanSo = maKhachHang.substring(2);
            long soThuTu = Long.parseLong(phanSo);
            return soThuTu >= 1 && soThuTu <= MAX_SO_THU_TU;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    // Đóng kết nối
    public void dongKetNoi() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Lỗi đóng kết nối:\n" + e.getMessage(), 
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
            System.err.println("Lỗi đóng kết nối: " + e.getMessage());
        }
    }
}