package dao;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import db.KetNoiDataBase;
import entity.*;

public class XemLichSuMuaThuocDAO {
    
    private Connection connection;
    
    // ==================== CONSTRUCTOR ====================
    
    public XemLichSuMuaThuocDAO() {
        this.connection = KetNoiDataBase.layKetNoi();
    }
    
    // ==================== TÌM KIẾM KHÁCH HÀNG ====================
    
    /**
     * Tìm khách hàng theo số điện thoại chính xác
     */
    public KhachHang timKhachHangTheoSDT(String soDienThoai) {
        String sql = "SELECT * FROM KhachHang " +
                     "WHERE sdt = ? AND trangThai = 1";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, soDienThoai);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    KhachHang kh = new KhachHang();
                    kh.setMa(rs.getString("ma"));
                    kh.setHoTen(rs.getString("hoTen"));
                    kh.setSdt(rs.getString("sdt"));
                    kh.setDiaChi(rs.getString("diaChi"));
                    kh.setEmail(rs.getString("email"));
                    kh.setGioiTinh(rs.getString("gioiTinh"));
                    
                    Date ngaySinh = rs.getDate("ngaySinh");
                    if (ngaySinh != null) {
                        kh.setNgaySinh(ngaySinh.toLocalDate());
                    }
                    
                    kh.setDiemTichLuy(rs.getInt("diemTichLuy"));
                    
                    System.out.println("✓ Tìm thấy khách hàng: " + kh.getHoTen());
                    return kh;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tìm khách hàng: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    // ==================== LẤY TẤT CẢ PHIẾU ====================
    
    /**
     * Class wrapper để chứa thông tin tổng hợp của tất cả loại phiếu
     */
    public static class PhieuTongHop {
        private String maPhieu;
        private LocalDateTime thoiGianLap;
        private String tenNhanVien;
        private String tenKhachHang;
        private String loaiPhieu;
        
        public PhieuTongHop(String maPhieu, LocalDateTime thoiGianLap, 
                           String tenNhanVien, String tenKhachHang, String loaiPhieu) {
            this.maPhieu = maPhieu;
            this.thoiGianLap = thoiGianLap;
            this.tenNhanVien = tenNhanVien;
            this.tenKhachHang = tenKhachHang;
            this.loaiPhieu = loaiPhieu;
        }
        
        // Getters
        public String getMaPhieu() { return maPhieu; }
        public LocalDateTime getThoiGianLap() { return thoiGianLap; }
        public String getTenNhanVien() { return tenNhanVien; }
        public String getTenKhachHang() { return tenKhachHang; }
        public String getLoaiPhieu() { return loaiPhieu; }
    }
    
    /**
     * Lấy tất cả phiếu của khách hàng
     */
    public List<PhieuTongHop> layTatCaPhieuTheoKhachHang(String maKhachHang) {
        List<PhieuTongHop> danhSachPhieu = new ArrayList<>();
        
        // 1. Lấy Hóa đơn
        String sqlHoaDon = "SELECT hd.ma, hd.thoiGianLap, " +
                          "nv.hoTen as tenNhanVien, kh.hoTen as tenKhachHang " +
                          "FROM HoaDon hd " +
                          "INNER JOIN NhanVien nv ON hd.maNhanVien = nv.ma " +
                          "INNER JOIN KhachHang kh ON hd.maKhachHang = kh.ma " +
                          "WHERE hd.maKhachHang = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sqlHoaDon)) {
            stmt.setString(1, maKhachHang);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    PhieuTongHop phieu = new PhieuTongHop(
                        rs.getString("ma"),
                        rs.getTimestamp("thoiGianLap").toLocalDateTime(),
                        rs.getString("tenNhanVien"),
                        rs.getString("tenKhachHang"),
                        "Hóa đơn"
                    );
                    danhSachPhieu.add(phieu);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy hóa đơn: " + e.getMessage());
        }
        
        // 2. Lấy Phiếu đặt trước
        String sqlPhieuDatTruoc = "SELECT pdt.ma, pdt.thoigianLap, " +
                                 "nv.hoTen as tenNhanVien, kh.hoTen as tenKhachHang " +
                                 "FROM PhieuDatTruoc pdt " +
                                 "INNER JOIN NhanVien nv ON pdt.maNhanVien = nv.ma " +
                                 "INNER JOIN KhachHang kh ON pdt.maKhachHang = kh.ma " +
                                 "WHERE pdt.maKhachHang = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sqlPhieuDatTruoc)) {
            stmt.setString(1, maKhachHang);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    PhieuTongHop phieu = new PhieuTongHop(
                        rs.getString("ma"),
                        rs.getTimestamp("thoigianLap").toLocalDateTime(),
                        rs.getString("tenNhanVien"),
                        rs.getString("tenKhachHang"),
                        "Phiếu đặt trước"
                    );
                    danhSachPhieu.add(phieu);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy phiếu đặt trước: " + e.getMessage());
        }
        
        // 3. Lấy Phiếu đổi
        String sqlPhieuDoi = "SELECT pd.ma, pd.thoiGianLap, " +
                            "nv.hoTen as tenNhanVien, kh.hoTen as tenKhachHang " +
                            "FROM PhieuDoiThuoc pd " +
                            "INNER JOIN NhanVien nv ON pd.maNhanVien = nv.ma " +
                            "INNER JOIN KhachHang kh ON pd.maKhachHang = kh.ma " +
                            "WHERE pd.maKhachHang = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sqlPhieuDoi)) {
            stmt.setString(1, maKhachHang);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    PhieuTongHop phieu = new PhieuTongHop(
                        rs.getString("ma"),
                        rs.getTimestamp("thoiGianLap").toLocalDateTime(),
                        rs.getString("tenNhanVien"),
                        rs.getString("tenKhachHang"),
                        "Phiếu đổi"
                    );
                    danhSachPhieu.add(phieu);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy phiếu đổi: " + e.getMessage());
        }
        
        // 4. Lấy Phiếu hoàn trả
        String sqlPhieuHoanTra = "SELECT pht.ma, pht.thoiGianLap, " +
                                "nv.hoTen as tenNhanVien, kh.hoTen as tenKhachHang " +
                                "FROM PhieuHoanTraThuoc pht " +
                                "INNER JOIN NhanVien nv ON pht.maNhanVien = nv.ma " +
                                "INNER JOIN KhachHang kh ON pht.maKhachHang = kh.ma " +
                                "WHERE pht.maKhachHang = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sqlPhieuHoanTra)) {
            stmt.setString(1, maKhachHang);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    PhieuTongHop phieu = new PhieuTongHop(
                        rs.getString("ma"),
                        rs.getTimestamp("thoiGianLap").toLocalDateTime(),
                        rs.getString("tenNhanVien"),
                        rs.getString("tenKhachHang"),
                        "Phiếu hoàn trả"
                    );
                    danhSachPhieu.add(phieu);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy phiếu hoàn trả: " + e.getMessage());
        }
        
        // Sắp xếp theo thời gian giảm dần
        danhSachPhieu.sort((p1, p2) -> p2.getThoiGianLap().compareTo(p1.getThoiGianLap()));
        
        System.out.println("✓ Tìm thấy tổng " + danhSachPhieu.size() + " phiếu");
        return danhSachPhieu;
    }
    
    // ==================== LẤY CHI TIẾT CÁC LOẠI PHIẾU ====================
    
    /**
     * Class wrapper cho chi tiết phiếu chung
     */
    public static class ChiTietPhieuChung {
        private String maThuoc;
        private String tenThuoc;
        private String soLo;
        private java.time.LocalDate hanSuDung;
        private String donViTinh;
        private int soLuong;
        private double donGia;
        private String lieuDung;
        
        // Getters and Setters
        public String getMaThuoc() { return maThuoc; }
        public void setMaThuoc(String maThuoc) { this.maThuoc = maThuoc; }
        
        public String getTenThuoc() { return tenThuoc; }
        public void setTenThuoc(String tenThuoc) { this.tenThuoc = tenThuoc; }
        
        public String getSoLo() { return soLo; }
        public void setSoLo(String soLo) { this.soLo = soLo; }
        
        public java.time.LocalDate getHanSuDung() { return hanSuDung; }
        public void setHanSuDung(java.time.LocalDate hanSuDung) { this.hanSuDung = hanSuDung; }
        
        public String getDonViTinh() { return donViTinh; }
        public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }
        
        public int getSoLuong() { return soLuong; }
        public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
        
        public double getDonGia() { return donGia; }
        public void setDonGia(double donGia) { this.donGia = donGia; }
        
        public String getLieuDung() { return lieuDung; }
        public void setLieuDung(String lieuDung) { this.lieuDung = lieuDung; }
    }
    
    /**
     * Lấy chi tiết Hóa đơn (CÓ LIỀU DÙNG)
     * FIX: Lấy soLo và hanSuDung trực tiếp từ bảng Thuoc
     */
    public List<ChiTietPhieuChung> layChiTietHoaDon(String maHoaDon) {
        List<ChiTietPhieuChung> danhSach = new ArrayList<>();
        
        String sql = "SELECT cthd.maThuoc, cthd.lieuDung, cthd.soLuong, cthd.donGia, " +
                     "t.tenThuoc, t.soLo, t.hanSuDung, dvt.tenDonViTinh " +
                     "FROM ChiTietHoaDon cthd " +
                     "INNER JOIN Thuoc t ON cthd.maThuoc = t.ma " +
                     "LEFT JOIN DonViTinh dvt ON t.maDonViTinh = dvt.ma " +
                     "WHERE cthd.maHoaDon = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, maHoaDon);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ChiTietPhieuChung ct = new ChiTietPhieuChung();
                    ct.setMaThuoc(rs.getString("maThuoc"));
                    ct.setTenThuoc(rs.getString("tenThuoc"));
                    ct.setSoLo(rs.getString("soLo") != null ? rs.getString("soLo") : "N/A");
                    
                    Date hanSuDung = rs.getDate("hanSuDung");
                    if (hanSuDung != null) {
                        ct.setHanSuDung(hanSuDung.toLocalDate());
                    }
                    
                    ct.setDonViTinh(rs.getString("tenDonViTinh"));
                    ct.setSoLuong(rs.getInt("soLuong"));
                    ct.setDonGia(rs.getDouble("donGia"));
                    ct.setLieuDung(rs.getString("lieuDung"));
                    
                    danhSach.add(ct);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy chi tiết hóa đơn: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("✓ Lấy được " + danhSach.size() + " chi tiết hóa đơn");
        return danhSach;
    }
    
    /**
     * Lấy chi tiết Phiếu đặt trước (CÓ LIỀU DÙNG)
     * FIX: Lấy soLo và hanSuDung từ bảng Thuoc
     */
    public List<ChiTietPhieuChung> layChiTietPhieuDatTruoc(String maPhieu) {
        List<ChiTietPhieuChung> danhSach = new ArrayList<>();
        
        String sql = "SELECT ctpdt.maThuoc, ctpdt.lieuDung, ctpdt.soLuong, ctpdt.donGia, " +
                     "t.tenThuoc, t.soLo, t.hanSuDung, dvt.tenDonViTinh " +
                     "FROM ChiTietPhieuDatTruoc ctpdt " +
                     "INNER JOIN Thuoc t ON ctpdt.maThuoc = t.ma " +
                     "LEFT JOIN DonViTinh dvt ON t.maDonViTinh = dvt.ma " +
                     "WHERE ctpdt.maPhieuDatTruoc = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, maPhieu);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ChiTietPhieuChung ct = new ChiTietPhieuChung();
                    ct.setMaThuoc(rs.getString("maThuoc"));
                    ct.setTenThuoc(rs.getString("tenThuoc"));
                    ct.setSoLo(rs.getString("soLo") != null ? rs.getString("soLo") : "N/A");
                    
                    Date hanSuDung = rs.getDate("hanSuDung");
                    if (hanSuDung != null) {
                        ct.setHanSuDung(hanSuDung.toLocalDate());
                    }
                    
                    ct.setDonViTinh(rs.getString("tenDonViTinh"));
                    ct.setSoLuong(rs.getInt("soLuong"));
                    ct.setDonGia(rs.getDouble("donGia"));
                    ct.setLieuDung(rs.getString("lieuDung"));
                    
                    danhSach.add(ct);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy chi tiết phiếu đặt trước: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("✓ Lấy được " + danhSach.size() + " chi tiết phiếu đặt trước");
        return danhSach;
    }
    
    /**
     * Lấy chi tiết Phiếu đổi
     * FIX: Lấy soLo và hanSuDung từ bảng Thuoc
     */
    public List<ChiTietPhieuChung> layChiTietPhieuDoi(String maPhieu) {
        List<ChiTietPhieuChung> danhSach = new ArrayList<>();
        
        String sql = "SELECT ctpd.maThuoc, ctpd.soLuong, ctpd.donGia, " +
                     "t.tenThuoc, t.soLo, t.hanSuDung, dvt.tenDonViTinh " +
                     "FROM ChiTietPhieuDoiThuoc ctpd " +
                     "INNER JOIN Thuoc t ON ctpd.maThuoc = t.ma " +
                     "LEFT JOIN DonViTinh dvt ON t.maDonViTinh = dvt.ma " +
                     "WHERE ctpd.maPhieuDoiThuoc = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, maPhieu);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ChiTietPhieuChung ct = new ChiTietPhieuChung();
                    ct.setMaThuoc(rs.getString("maThuoc"));
                    ct.setTenThuoc(rs.getString("tenThuoc"));
                    ct.setSoLo(rs.getString("soLo") != null ? rs.getString("soLo") : "N/A");
                    
                    Date hanSuDung = rs.getDate("hanSuDung");
                    if (hanSuDung != null) {
                        ct.setHanSuDung(hanSuDung.toLocalDate());
                    }
                    
                    ct.setDonViTinh(rs.getString("tenDonViTinh"));
                    ct.setSoLuong(rs.getInt("soLuong"));
                    ct.setDonGia(rs.getDouble("donGia"));
                    
                    danhSach.add(ct);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy chi tiết phiếu đổi: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("✓ Lấy được " + danhSach.size() + " chi tiết phiếu đổi");
        return danhSach;
    }
    
    /**
     * Lấy chi tiết Phiếu hoàn trả
     * FIX: Lấy soLo và hanSuDung từ bảng Thuoc
     */
    public List<ChiTietPhieuChung> layChiTietPhieuHoanTra(String maPhieu) {
        List<ChiTietPhieuChung> danhSach = new ArrayList<>();
        
        String sql = "SELECT ctpht.maThuoc, ctpht.soLuong, ctpht.donGia, " +
                     "t.tenThuoc, t.soLo, t.hanSuDung, dvt.tenDonViTinh " +
                     "FROM ChiTietPhieuHoanTraThuoc ctpht " +
                     "INNER JOIN Thuoc t ON ctpht.maThuoc = t.ma " +
                     "LEFT JOIN DonViTinh dvt ON t.maDonViTinh = dvt.ma " +
                     "WHERE ctpht.maPhieuHoanTraThuoc = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, maPhieu);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ChiTietPhieuChung ct = new ChiTietPhieuChung();
                    ct.setMaThuoc(rs.getString("maThuoc"));
                    ct.setTenThuoc(rs.getString("tenThuoc"));
                    ct.setSoLo(rs.getString("soLo") != null ? rs.getString("soLo") : "N/A");
                    
                    Date hanSuDung = rs.getDate("hanSuDung");
                    if (hanSuDung != null) {
                        ct.setHanSuDung(hanSuDung.toLocalDate());
                    }
                    
                    ct.setDonViTinh(rs.getString("tenDonViTinh"));
                    ct.setSoLuong(rs.getInt("soLuong"));
                    ct.setDonGia(rs.getDouble("donGia"));
                    
                    danhSach.add(ct);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy chi tiết phiếu hoàn trả: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("✓ Lấy được " + danhSach.size() + " chi tiết phiếu hoàn trả");
        return danhSach;
    }
    
    // ==================== ĐÓNG KẾT NỐI ====================
    
    public void dongKetNoi() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Đã đóng kết nối database");
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi đóng kết nối: " + e.getMessage());
        }
    }
}