package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import db.KetNoiDataBase;
import entity.*;

/**
 * DAO xử lý các thao tác CSDL liên quan đến đơn thuốc
 */
public class DonThuocDAO {
    
    private Connection conn;
    
    public DonThuocDAO() {
        this.conn = KetNoiDataBase.layKetNoi();
        if (this.conn == null) {
            KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
            this.conn = ketNoi.ketNoi();
            if (this.conn == null) {
                throw new RuntimeException("Không thể thiết lập kết nối CSDL");
            }
        }
    }
    
    /**
     * Tạo mã đơn thuốc tự động
     */
    public String taoMaDonThuocTuDong() {
        String sql = "SELECT MAX(ma) FROM DonThuoc WHERE ma LIKE 'DT%'";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                String maLonNhat = rs.getString(1);
                if (maLonNhat != null && maLonNhat.startsWith("DT")) {
                    try {
                        int soThuTu = Integer.parseInt(maLonNhat.substring(2));
                        String maMoi = String.format("DT%08d", soThuTu + 1);
                        System.out.println("✓ Tạo mã đơn thuốc: " + maMoi);
                        return maMoi;
                    } catch (NumberFormatException e) {
                        System.err.println("Lỗi parse mã: " + maLonNhat);
                    }
                }
            }
            
            System.out.println("✓ Tạo mã đơn thuốc đầu tiên: DT00000001");
            return "DT0000001";
            
        } catch (SQLException e) {
            System.err.println("Lỗi tạo mã đơn thuốc: " + e.getMessage());
            return taoMaDuPhong();
        }
    }
    
    private String taoMaDuPhong() {
        long timestamp = System.currentTimeMillis() % 100000000;
        return String.format("DT%08d", timestamp);
    }
    
    /**
     * Thêm đơn thuốc và chi tiết vào CSDL
     */
    public boolean themDonThuocVaChiTiet(DonThuoc donThuoc, List<ChiTietDonThuoc> danhSachChiTiet) {
        try {
            conn.setAutoCommit(false);
            
            // 1. Thêm đơn thuốc
            if (!themDonThuoc(donThuoc)) {
                conn.rollback();
                return false;
            }
            
            // 2. Thêm chi tiết đơn thuốc
            for (ChiTietDonThuoc chiTiet : danhSachChiTiet) {
                if (!themChiTietDonThuoc(chiTiet)) {
                    conn.rollback();
                    return false;
                }
            }
            
            conn.commit();
            System.out.println("✓ Lưu đơn thuốc thành công: " + donThuoc.getMaDonThuoc());
            return true;
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Lỗi lưu đơn thuốc: " + e.getMessage());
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
    
    /**
     * Thêm đơn thuốc vào CSDL
     */
    private boolean themDonThuoc(DonThuoc donThuoc) throws SQLException {
    	String sql = "INSERT INTO DonThuoc (ma, ngayKe, tenBacSiKeDon, tenCoSoKhamBenh, " +
                     "tenBenhNhan, chuanDoan, ngaySinh, canNang, chieuCao, gioiTinh, " +
                     "diaChi, nguoiGiamHo, soCMND, soDienThoai, baoHiemYTe) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, donThuoc.getMaDonThuoc());
            pstmt.setDate(2, donThuoc.getNgayKe() != null ? Date.valueOf(donThuoc.getNgayKe()) : null);
            pstmt.setString(3, donThuoc.getTenBacSiKeDon());
            pstmt.setString(4, donThuoc.getTenCoSoKhamBenh());
            pstmt.setString(5, donThuoc.getTenBenhNhan());
            pstmt.setString(6, donThuoc.getChuanDoan());
            pstmt.setDate(7, donThuoc.getNgaySinh() != null ? Date.valueOf(donThuoc.getNgaySinh()) : null);
            pstmt.setDouble(8, donThuoc.getCanNang());
            pstmt.setDouble(9, donThuoc.getChieuCao());
            pstmt.setString(10, donThuoc.getGioiTinh());
            pstmt.setString(11, donThuoc.getDiaChi());
            pstmt.setString(12, donThuoc.getNguoiGiamHo());
            pstmt.setString(13, donThuoc.getSoCMND());
            pstmt.setString(14, donThuoc.getSoDienThoai());
            pstmt.setString(15, donThuoc.getBaoHiemYTe());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Thêm chi tiết đơn thuốc
     */
    private boolean themChiTietDonThuoc(ChiTietDonThuoc chiTiet) throws SQLException {
    	String sql = "INSERT INTO ChiTietDonThuoc (maDonThuoc, maThuoc, lieuDung, " +
                "soLuong, donGia) VALUES (?, ?, ?, ?, ?)";
   
    	try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    		pstmt.setString(1, chiTiet.getDonThuoc().getMaDonThuoc());
    		pstmt.setString(2, chiTiet.getThuoc().getMa());
    		pstmt.setString(3, chiTiet.getCachDung());
    		pstmt.setInt(4, chiTiet.getSoLuong());     
    		pstmt.setDouble(5, chiTiet.getDonGia()); 
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Lấy đơn thuốc theo mã
     */
    public DonThuoc layDonThuocTheoMa(String maDonThuoc) {
    	String sql = "SELECT * FROM DonThuoc WHERE ma = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, maDonThuoc);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return taoDonThuocTuResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy đơn thuốc: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Lấy chi tiết đơn thuốc theo mã
     */
    public List<ChiTietDonThuoc> layChiTietDonThuocTheoMa(String maDonThuoc) {
        List<ChiTietDonThuoc> danhSach = new ArrayList<>();
        String sql = "SELECT ct.*, t.tenThuoc, t.maDonViTinh, dvt.tenDonViTinh, dvt.tyLeQuyDoi " +
                "FROM ChiTietDonThuoc ct " +
                "JOIN Thuoc t ON t.ma = ct.maThuoc " +
                "LEFT JOIN DonViTinh dvt ON dvt.ma = t.maDonViTinh " +
                "WHERE ct.maDonThuoc = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, maDonThuoc);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(taoChiTietDonThuocTuResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy chi tiết đơn thuốc: " + e.getMessage());
        }
        
        return danhSach;
    }
    
    private DonThuoc taoDonThuocTuResultSet(ResultSet rs) throws SQLException {
        DonThuoc dt = new DonThuoc();
        dt.setMaDonThuoc(rs.getString("ma"));
        
        Date ngayKe = rs.getDate("ngayKe");
        if (ngayKe != null) {
            dt.setNgayKe(ngayKe.toLocalDate());
        }
        
        dt.setTenBacSiKeDon(rs.getString("tenBacSiKeDon"));
        dt.setTenCoSoKhamBenh(rs.getString("tenCoSoKhamBenh"));
        dt.setTenBenhNhan(rs.getString("tenBenhNhan"));
        dt.setChuanDoan(rs.getString("chuanDoan"));
        
        Date ngaySinh = rs.getDate("ngaySinh");
        if (ngaySinh != null) {
            dt.setNgaySinh(ngaySinh.toLocalDate());
        }
        
        dt.setCanNang(rs.getDouble("canNang"));
        dt.setChieuCao(rs.getDouble("chieuCao"));
        dt.setGioiTinh(rs.getString("gioiTinh"));
        dt.setDiaChi(rs.getString("diaChi"));
        dt.setNguoiGiamHo(rs.getString("nguoiGiamHo"));
        dt.setSoCMND(rs.getString("soCMND"));
        dt.setSoDienThoai(rs.getString("soDienThoai"));
        dt.setBaoHiemYTe(rs.getString("baoHiemYTe"));
        
        return dt;
    }
    
    private ChiTietDonThuoc taoChiTietDonThuocTuResultSet(ResultSet rs) throws SQLException {
        ChiTietDonThuoc ct = new ChiTietDonThuoc();
        
        DonThuoc dt = new DonThuoc();
        dt.setMaDonThuoc(rs.getString("maDonThuoc"));
        ct.setDonThuoc(dt);
        
        Thuoc thuoc = new Thuoc();
        thuoc.setMa(rs.getString("maThuoc"));
        thuoc.setTenThuoc(rs.getString("tenThuoc"));
        
        String maDVT = rs.getString("maDonViTinh");
        if (maDVT != null) {
            DonViTinh dvt = new DonViTinh();
            dvt.setMa(maDVT);
            dvt.setTenDonViTinh(rs.getString("tenDonViTinh"));
            dvt.setTyLeQuyDoi(rs.getInt("tyLeQuyDoi")); 
            thuoc.setDonViTinh(dvt);
        }
        ct.setThuoc(thuoc);
        
        ct.setCachDung(rs.getString("lieuDung"));
        ct.setSoLuong(rs.getInt("soLuong"));
        ct.setDonGia(rs.getDouble("donGia"));
        
        return ct;
    }
    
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