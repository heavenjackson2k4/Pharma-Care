package dao;
import entity.*;
import db.KetNoiDataBase;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhieuNhapDAO {
    
    private Connection conn;
    
    public PhieuNhapDAO() {
        this.conn = KetNoiDataBase.layKetNoi();
        if (this.conn == null) {
            KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
            this.conn = ketNoi.ketNoi();
            if (this.conn == null) {
                throw new RuntimeException("Không thể thiết lập kết nối CSDL");
            }
        }
    }
    
    // ==================== TẠO MÃ TỰ ĐỘNG ====================
    public String taoMaPhieuNhapTuDongAnToan() {
        String sql = "SELECT MAX(ma) FROM PhieuNhap WHERE ma LIKE 'PN%'";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                String maLonNhat = rs.getString(1);
                
                if (maLonNhat != null && maLonNhat.startsWith("PN")) {
                    try {
                        int soThuTu = Integer.parseInt(maLonNhat.substring(2));
                        String maMoi = String.format("PN%08d", soThuTu + 1);
                        return maMoi;
                    } catch (NumberFormatException e) {
                        System.err.println("Lỗi parse mã: " + maLonNhat);
                    }
                }
            }
            
            System.out.println("✓ Tạo mã phiếu nhập đầu tiên: PN00000001");
            return "PN00000001";
            
        } catch (SQLException e) {
            System.err.println("Lỗi tạo mã phiếu nhập: " + e.getMessage());
            return taoMaDuPhong();
        }
    }
    
    private String taoMaDuPhong() {
        long timestamp = System.currentTimeMillis() % 100000000;
        String maDuPhong = String.format("PN%08d", timestamp);
        System.out.println("⚠ Dùng mã dự phòng: " + maDuPhong);
        return maDuPhong;
    }
    
    // ==================== TÌM KIẾM & LẤY DỮ LIỆU ====================
    public List<Thuoc> timKiemThuoc(String tuKhoa) {
        List<Thuoc> danhSach = new ArrayList<>();
        String sql = "SELECT TOP 10 * FROM Thuoc WHERE " +
                    "ma LIKE ? OR tenThuoc LIKE ? OR soLo LIKE ? " +
                    "ORDER BY tenThuoc ASC";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String pattern = "%" + tuKhoa + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(taoThuocTuResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi tìm kiếm thuốc: " + e.getMessage());
        }
        
        return danhSach;
    }
    
    public Thuoc layThuocTheoMa(String maThuoc) {
        String sql = "SELECT * FROM Thuoc WHERE ma = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, maThuoc);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return taoThuocTuResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy thuốc: " + e.getMessage());
        }
        
        return null;
    }
    
    private NhomThuoc layNhomThuocTheoMa(String maNhomThuoc) {
        String sql = "SELECT * FROM NhomThuoc WHERE ma = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, maNhomThuoc);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    NhomThuoc nhomThuoc = new NhomThuoc();
                    nhomThuoc.setMa(rs.getString("ma"));
                    nhomThuoc.setTenNhomThuoc(rs.getString("tenNhomThuoc"));
                    return nhomThuoc;
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy nhóm thuốc: " + e.getMessage());
        }
        
        return null;
    }
    
    public List<NhaCungCap> timKiemNhaCungCap(String tuKhoa) {
        List<NhaCungCap> danhSach = new ArrayList<>();
        String sql = "SELECT TOP 10 * FROM NhaCungCap WHERE " +
                     "ma LIKE ? OR tenNCC LIKE ? OR sdt LIKE ? " +
                     "ORDER BY tenNCC ASC";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String pattern = "%" + tuKhoa + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(taoNhaCungCapTuResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi tìm kiếm nhà cung cấp: " + e.getMessage());
        }
        
        return danhSach;
    }
    
    public NhaCungCap layNhaCungCapTheoMa(String ma) {
        String sql = "SELECT * FROM NhaCungCap WHERE ma = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ma);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return taoNhaCungCapTuResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy NCC: " + e.getMessage());
        }
        
        return null;
    }
    
    // ==================== THÊM PHIẾU NHẬP ====================
    public boolean themPhieuNhapVaChiTietCoQuyDoi(
            PhieuNhap phieuNhap,
            List<ChiTietPhieuNhap> danhSachChiTiet) {
        
        try {
            conn.setAutoCommit(false);
            
            // 1. Thêm phiếu nhập
            if (!themPhieuNhap(phieuNhap)) {
                conn.rollback();
                return false;
            }
            
            // 2. Thêm chi tiết và cập nhật tồn kho
            for (ChiTietPhieuNhap chiTiet : danhSachChiTiet) {
                // Thêm chi tiết
                if (!themChiTietPhieuNhap(chiTiet)) {
                    conn.rollback();
                    return false;
                }
                
                // Cập nhật tồn kho theo đơn vị cơ sở
                if (!capNhatTonKho(chiTiet)) {
                    conn.rollback();
                    return false;
                }
            }
            
            conn.commit();
            System.out.println("✓ Lưu phiếu nhập thành công: " + phieuNhap.getMa());
            return true;
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Lỗi lưu phiếu nhập: " + e.getMessage());
            e.printStackTrace();
            return false;
            
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    private boolean themPhieuNhap(PhieuNhap phieuNhap) throws SQLException {
    	String sql = "INSERT INTO PhieuNhap (ma, thoiGianLap, maNhanVien, maNhaCungCap, " +
                "thueVAT, chietKhau, phuongThucThanhToan, tienDaTra, ghiChu) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
        	pstmt.setString(1, phieuNhap.getMa());
        	pstmt.setTimestamp(2, Timestamp.valueOf(phieuNhap.getThoiGianLap()));
        	pstmt.setString(3, phieuNhap.getNhanVien().getMa());
        	pstmt.setString(4, phieuNhap.getNhaCungCap().getMa());
        	pstmt.setDouble(5, phieuNhap.getThueVAT());
        	pstmt.setDouble(6, phieuNhap.getChietKhau());
        	pstmt.setString(7, phieuNhap.getPhuongThucThanhToan());
        	pstmt.setDouble(8, phieuNhap.getTienDaTra());
        	pstmt.setString(9, phieuNhap.getGhiChu());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    private boolean themChiTietPhieuNhap(ChiTietPhieuNhap chiTiet) throws SQLException {
        String sql = "INSERT INTO ChiTietPhieuNhap (maPhieuNhap, maThuoc, " +
                     "soLuong, donGia) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, chiTiet.getPhieuNhap().getMa());
            pstmt.setString(2, chiTiet.getThuoc().getMa());
            pstmt.setInt(3, chiTiet.getSoLuong());
            pstmt.setDouble(4, chiTiet.getDonGia());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    private boolean capNhatTonKho(ChiTietPhieuNhap chiTiet) throws SQLException {
        Thuoc thuoc = chiTiet.getThuoc();
        if (thuoc == null || thuoc.getDonViTinh() == null) {
            System.err.println("⚠ Không có thông tin thuốc hoặc đơn vị tính");
            return false;
        }
        
        int soLuongNhap = chiTiet.getSoLuong();
        
        String sql = "UPDATE Thuoc SET soLuong = soLuong + ? WHERE ma = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, soLuongNhap);
            pstmt.setString(2, thuoc.getMa());
            
            boolean ketQua = pstmt.executeUpdate() > 0;
            if (ketQua) {
                System.out.println(String.format(
                    "✓ Cập nhật tồn: %s +%d (đơn vị cơ sở: %s)",
                    thuoc.getMa(),
                    soLuongNhap,
                    thuoc.getDonViTinh().getTenDonViTinh()
                ));
            }
            return ketQua;
        }
    }
    
    // ==================== TẠO OBJECT TỪ RESULTSET ====================
    private Thuoc taoThuocTuResultSet(ResultSet rs) throws SQLException {
        Thuoc thuoc = new Thuoc();
        thuoc.setMa(rs.getString("ma"));
        thuoc.setTenThuoc(rs.getString("tenThuoc"));
        thuoc.setSoLo(rs.getString("soLo"));
        
        Date hanSuDung = rs.getDate("hanSuDung");
        if (hanSuDung != null) {
            thuoc.setHanSuDung(hanSuDung.toLocalDate());
        }
        
        thuoc.setSoLuong(rs.getInt("soLuong"));
        thuoc.setGiaNhap(rs.getDouble("giaNhap"));
        thuoc.setGiaBan(rs.getDouble("giaBan"));
        
        String maNhomThuoc = rs.getString("maNhomThuoc");
        if (maNhomThuoc != null && !maNhomThuoc.trim().isEmpty()) {
            NhomThuoc nhomThuoc = layNhomThuocTheoMa(maNhomThuoc);
            thuoc.setNhomThuoc(nhomThuoc);
        }
        
        // Lấy đơn vị tính
        String maDonViTinh = rs.getString("maDonViTinh");
        if (maDonViTinh != null) {
            DonViTinh donViTinh = layDonViTinhTheoMa(maDonViTinh);
            thuoc.setDonViTinh(donViTinh);
        }
        
        return thuoc;
    }
    
    private DonViTinh layDonViTinhTheoMa(String ma) {
        String sql = "SELECT * FROM DonViTinh WHERE ma = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ma);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new DonViTinh(
                        rs.getString("ma"),
                        rs.getString("tenDonViTinh"),
                        rs.getInt("tyLeQuyDoi")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy ĐVT: " + e.getMessage());
        }
        return null;
    }
    
    private NhaCungCap taoNhaCungCapTuResultSet(ResultSet rs) throws SQLException {
        return new NhaCungCap(
            rs.getString("ma"),
            rs.getString("tenNCC"),
            rs.getString("sdt"),
            rs.getString("maSoThue"),
            rs.getString("diaChi"),
            rs.getString("email")
        );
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