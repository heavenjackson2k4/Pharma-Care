package dao;

import entity.*;
import db.KetNoiDataBase;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý các thao tác CSDL liên quan đến phiếu hoàn trả thuốc
 */
public class PhieuHoanTraThuocDAO {

    private Connection conn;

    // ==================== CONSTRUCTOR & CONNECTION ====================
    public PhieuHoanTraThuocDAO() {
        this.conn = KetNoiDataBase.layKetNoi();
        if (this.conn == null) {
            KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
            this.conn = ketNoi.ketNoi();
            if (this.conn == null) {
                throw new RuntimeException("Không thể thiết lập kết nối CSDL");
            }
        }
    }
    
    public Connection getConnection() {
        return this.conn;
    }

    // ==================== TẠO MÃ TỰ ĐỘNG ====================
    /**
     * Tạo mã phiếu hoàn trả tự động
     */
    public String taoMaPhieuHoanTraTuDongAnToan() {
        String sql = "SELECT MAX(ma) FROM PhieuHoanTraThuoc WHERE ma LIKE 'PHT%'";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                String maLonNhat = rs.getString(1);
                
                if (maLonNhat != null && maLonNhat.startsWith("PHT")) {
                    try {
                        // Lấy phần số từ mã (bỏ "PHT")
                        int soThuTu = Integer.parseInt(maLonNhat.substring(3));
                        String maMoi = String.format("PHT%07d", soThuTu + 1); // Format: PHT + 7 số
                        return maMoi;
                    } catch (NumberFormatException e) {
                        System.err.println("Lỗi parse mã: " + maLonNhat);
                    }
                }
            }
            
            // Nếu chưa có phiếu nào, bắt đầu từ PHT0000001
            System.out.println("✓ Tạo mã phiếu hoàn trả đầu tiên: PHT0000001");
            return "PHT0000001";
            
        } catch (SQLException e) {
            System.err.println("Lỗi tạo mã phiếu hoàn trả: " + e.getMessage());
            // Fallback: dùng timestamp
            return taoMaDuPhong();
        }
    }

    /**
     * Tạo mã dự phòng khi có lỗi (dùng timestamp)
     */
    private String taoMaDuPhong() {
        long timestamp = System.currentTimeMillis() % 1000000;
        String maDuPhong = String.format("PHT%07d", timestamp);
        System.out.println("⚠ Dùng mã dự phòng: " + maDuPhong);
        return maDuPhong;
    }

    // ==================== TÌM KIẾM & LẤY DỮ LIỆU ====================
    /**
     * Tìm kiếm hóa đơn theo mã hoặc khách hàng
     * CHỈ LẤY HÓA ĐƠN ĐÃ HOÀN THÀNH (để hoàn trả)
     */
    public List<HoaDon> timKiemHoaDon(String tuKhoa, LocalDate tuNgay, LocalDate denNgay) {
        List<HoaDon> danhSach = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT TOP 10 hd.* FROM HoaDon hd " +
            "WHERE hd.trangThai = N'Đã thanh toán' "
        );
        
        // Loại bỏ hóa đơn đã có phiếu hoàn trả
        sql.append("AND NOT EXISTS (SELECT 1 FROM PhieuHoanTraThuoc pht WHERE pht.maHoaDon = hd.ma) ");
        
        // Loại bỏ hóa đơn đã có phiếu đổi
        sql.append("AND NOT EXISTS (SELECT 1 FROM PhieuDoiThuoc pdt WHERE pdt.maHoaDon = hd.ma) ");

        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            sql.append("AND (hd.ma LIKE ? OR hd.maKhachHang LIKE ?) ");
        }
        if (tuNgay != null) {
            sql.append("AND hd.thoiGianLap >= ? ");
        }
        if (denNgay != null) {
            sql.append("AND hd.thoiGianLap <= ? ");
        }
        sql.append("ORDER BY hd.thoiGianLap DESC");

        try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            int index = 1;
            if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
                String pattern = "%" + tuKhoa + "%";
                pstmt.setString(index++, pattern);
                pstmt.setString(index++, pattern);
            }
            if (tuNgay != null) {
                pstmt.setDate(index++, Date.valueOf(tuNgay));
            }
            if (denNgay != null) {
                pstmt.setDate(index++, Date.valueOf(denNgay.plusDays(1)));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(taoHoaDonTuResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi tìm kiếm hóa đơn: " + e.getMessage());
            e.printStackTrace();
        }

        return danhSach;
    }

    /**
     * Lấy hóa đơn theo mã
     */
    public boolean kiemTraHoaDonDaHoanTra(String maHoaDon) {
        String sql = "SELECT COUNT(*) FROM PhieuHoanTraThuoc WHERE maHoaDon = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, maHoaDon);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra hóa đơn đã hoàn trả: " + e.getMessage());
        }
        return false;
    }
    
    public HoaDon layHoaDonTheoMa(String maHoaDon) {
        String sql = "SELECT * FROM HoaDon WHERE ma = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, maHoaDon);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return taoHoaDonTuResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy hóa đơn: " + e.getMessage());
        }
        return null;
    }

    /**
     * Lấy chi tiết hóa đơn
     */
    public List<ChiTietHoaDon> layChiTietHoaDon(String maHoaDon) {
        List<ChiTietHoaDon> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM ChiTietHoaDon WHERE maHoaDon = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, maHoaDon);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ChiTietHoaDon chiTiet = new ChiTietHoaDon();
                    
                    // Set hóa đơn
                    HoaDon hoaDon = new HoaDon();
                    hoaDon.setMa(maHoaDon);
                    chiTiet.setHoaDon(hoaDon);

                    // Lấy thông tin thuốc
                    String maThuoc = rs.getString("maThuoc");
                    Thuoc thuoc = layThuocTheoMa(maThuoc);
                    chiTiet.setThuoc(thuoc);

                    chiTiet.setLieuDung(rs.getString("lieuDung"));
                    chiTiet.setSoLuong(rs.getInt("soLuong"));
                    chiTiet.setDonGia(rs.getDouble("donGia"));

                    danhSach.add(chiTiet);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy chi tiết hóa đơn: " + e.getMessage());
        }

        return danhSach;
    }

    /**
     * Lấy thuốc theo mã
     */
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

    /**
     * Tìm kiếm khách hàng theo từ khóa (mã, tên, số điện thoại)
     */
    public List<KhachHang> timKiemKhachHang(String tuKhoa) {
        List<KhachHang> danhSach = new ArrayList<>();
        String sql = "SELECT TOP 10 * FROM KhachHang WHERE ma LIKE ? OR hoTen LIKE ? OR sdt LIKE ? ORDER BY hoTen ASC";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String pattern = "%" + tuKhoa + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(taoKhachHangTuResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi tìm kiếm khách hàng: " + e.getMessage());
        }

        return danhSach;
    }

    /**
     * Lấy khách hàng theo mã
     */
    public KhachHang layKhachHangTheoMa(String ma) {
        String sql = "SELECT * FROM KhachHang WHERE ma = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ma);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return taoKhachHangTuResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy khách hàng: " + e.getMessage());
        }
        return null;
    }

    /**
     * Lấy đơn vị tính theo mã
     */
    public DonViTinh layDonViTinhTheoMa(String ma) {
        String sql = "SELECT * FROM DonViTinh WHERE ma = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ma);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return taoDonViTinhTuResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy ĐVT: " + e.getMessage());
        }
        return null;
    }

    // ==================== THÊM PHIẾU HOÀN TRẢ ====================
    /**
     * Thêm phiếu hoàn trả và chi tiết với quy đổi đơn vị tính
     * QUAN TRỌNG: Tồn kho LUÔN cập nhật theo đơn vị cơ sở
     */
    public boolean themPhieuHoanTraVaChiTiet(
            PhieuHoanTraThuoc phieuHoanTra,
            List<ChiTietPhieuHoanTraThuoc> danhSachChiTiet) {
        
        try {
            conn.setAutoCommit(false);

            // 1. Thêm phiếu hoàn trả
            if (!themPhieuHoanTra(phieuHoanTra)) {
                conn.rollback();
                return false;
            }

            // 2. Thêm chi tiết và cập nhật tồn kho
            for (ChiTietPhieuHoanTraThuoc chiTiet : danhSachChiTiet) {
                // Thêm chi tiết
                if (!themChiTietPhieuHoanTra(chiTiet)) {
                    conn.rollback();
                    return false;
                }

                // Cập nhật tồn kho (CỘNG lại số lượng do hoàn trả)
                if (!capNhatTonKho(chiTiet)) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();
            System.out.println("✓ Lưu phiếu hoàn trả thành công: " + phieuHoanTra.getMa());
            return true;

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Lỗi lưu phiếu hoàn trả: " + e.getMessage());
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
     * Thêm phiếu hoàn trả vào CSDL
     */
    private boolean themPhieuHoanTra(PhieuHoanTraThuoc phieuHoanTra) throws SQLException {
        String sql = "INSERT INTO PhieuHoanTraThuoc (ma, thoiGianLap, maHoaDon, " +
                     "maKhachHang, maNhanVien, ghiChu) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, phieuHoanTra.getMa());
            pstmt.setTimestamp(2, Timestamp.valueOf(phieuHoanTra.getThoiGianLap()));
            pstmt.setString(3, phieuHoanTra.getHoaDon() != null ? phieuHoanTra.getHoaDon().getMa() : null);
            pstmt.setString(4, phieuHoanTra.getKhachHang() != null ? phieuHoanTra.getKhachHang().getMa() : null);
            pstmt.setString(5, phieuHoanTra.getNhanVien() != null ? phieuHoanTra.getNhanVien().getMa() : null);
            pstmt.setString(6, phieuHoanTra.getGhiChu()); // ← SỬA: từ index 7 thành 6

            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✓ Đã thêm phiếu hoàn trả: " + phieuHoanTra.getMa());
                return true;
            }
            
            return false;
        }
    }

    /**
     * Thêm chi tiết phiếu hoàn trả
     * LƯU Ý: Lưu mã đơn vị tính từ thuốc (đơn vị cơ sở)
     */
    private boolean themChiTietPhieuHoanTra(ChiTietPhieuHoanTraThuoc chiTiet) throws SQLException {
        String sql = "INSERT INTO ChiTietPhieuHoanTraThuoc (maPhieuHoanTraThuoc, maThuoc, " +
                     "soLuong, donGia) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, chiTiet.getPhieuHoanTraThuoc().getMa());
            pstmt.setString(2, chiTiet.getThuoc().getMa());
            pstmt.setInt(3, chiTiet.getSoLuong());
            pstmt.setDouble(4, chiTiet.getDonGia());

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Cập nhật tồn kho thuốc (CỘNG lại do hoàn trả)
     * Số lượng đã là đơn vị cơ sở từ thuốc
     */
    private boolean capNhatTonKho(ChiTietPhieuHoanTraThuoc chiTiet) throws SQLException {
        // Số lượng hoàn trả (đã là đơn vị cơ sở)
        int soLuongHoanTra = chiTiet.getSoLuong();

        // CỘNG lại vào tồn kho (do hoàn trả)
        String sql = "UPDATE Thuoc SET soLuong = soLuong + ? WHERE ma = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, soLuongHoanTra);
            pstmt.setString(2, chiTiet.getThuoc().getMa());

            boolean ketQua = pstmt.executeUpdate() > 0;

            if (ketQua) {
                System.out.println(String.format(
                    "✓ Cập nhật tồn (hoàn trả): %s +%d %s",
                    chiTiet.getThuoc().getMa(),
                    soLuongHoanTra,
                    chiTiet.getThuoc().getDonViTinh().getTenDonViTinh()
                ));
            }

            return ketQua;
        }
    }

    // ==================== TẠO OBJECT TỪ RESULTSET ====================
    private HoaDon taoHoaDonTuResultSet(ResultSet rs) throws SQLException {
        HoaDon hoaDon = new HoaDon();
        hoaDon.setMa(rs.getString("ma"));

        Timestamp thoiGianLap = rs.getTimestamp("thoiGianLap");
        if (thoiGianLap != null) {
            hoaDon.setThoiGianLap(thoiGianLap.toLocalDateTime());
        }

        // Lấy thông tin khách hàng
        String maKhachHang = rs.getString("maKhachHang");
        if (maKhachHang != null) {
            KhachHang khachHang = layKhachHangTheoMa(maKhachHang);
            hoaDon.setKhachHang(khachHang);
        }

        hoaDon.setTrangThai(rs.getString("trangThai"));
        hoaDon.setThueVAT(rs.getDouble("thueVAT"));
        hoaDon.setGiamGia(rs.getDouble("giamGia"));

        return hoaDon;
    }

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

        // Lấy đơn vị tính
        String maDonViTinh = rs.getString("maDonViTinh");
        DonViTinh donViTinh = layDonViTinhTheoMa(maDonViTinh);
        thuoc.setDonViTinh(donViTinh);

        return thuoc;
    }

    private KhachHang taoKhachHangTuResultSet(ResultSet rs) throws SQLException {
        KhachHang kh = new KhachHang();
        kh.setMa(rs.getString("ma"));
        kh.setHoTen(rs.getString("hoTen"));
        kh.setSdt(rs.getString("sdt"));
        kh.setDiaChi(rs.getString("diaChi"));
        kh.setEmail(rs.getString("email"));
        return kh;
    }

    private DonViTinh taoDonViTinhTuResultSet(ResultSet rs) throws SQLException {
        return new DonViTinh(
            rs.getString("ma"),
            rs.getString("tenDonViTinh"),
            rs.getInt("tyLeQuyDoi")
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