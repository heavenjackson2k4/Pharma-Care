package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

import db.KetNoiDataBase;
import entity.ChiTietPhieuDatTruoc;
import entity.DonViTinh;
import entity.KhachHang;
import entity.NhanVien;
import entity.PhieuDatTruoc;
import entity.Thuoc;
import utils.QuyDoiDonViTinh;

public class PhieuDatTruocDAO {
    private Connection conn;

    public PhieuDatTruocDAO() {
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
            JOptionPane.showMessageDialog(null, "Lỗi khởi tạo PhieuDatTruocDAO:\n" + e.getMessage(), "Lỗi khởi tạo",
                    JOptionPane.ERROR_MESSAGE);
            throw new RuntimeException("Lỗi khởi tạo PhieuDatTruocDAO: " + e.getMessage(), e);
        }
    }


    // ==================== TẠO MÃ PHIẾU ĐẶT TRƯỚC ====================
    public String taoMaPhieuDatTruocTuDongAnToan() {
        // SUBSTRING bắt đầu từ vị trí 5 (bỏ "PDTT")
        String sql = "SELECT MAX(CAST(SUBSTRING(ma, 5, LEN(ma) - 4) AS INT)) AS maxNumber " +
                     "FROM PhieuDatTruoc " +
                     "WHERE ma LIKE 'PDTT%' AND LEN(ma) = 10 " +
                     "AND ISNUMERIC(SUBSTRING(ma, 5, 6)) = 1";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                int maxNumber = rs.getInt("maxNumber");
                
                // Kiểm tra có giá trị hay không (NULL sẽ trả về 0)
                if (!rs.wasNull() && maxNumber > 0) {
                    String maMoi = String.format("PDTT%06d", maxNumber + 1);
                    System.out.println("✓ Tạo mã phiếu đặt trước: " + maMoi);
                    return maMoi;
                }
            }
            
            // Nếu chưa có dữ liệu hoặc maxNumber = 0
            System.out.println("✓ Tạo mã phiếu đặt trước đầu tiên: PDTT000001");
            return "PDTT000001";
            
        } catch (SQLException e) {
            System.err.println("Lỗi tạo mã phiếu đặt trước: " + e.getMessage());
            e.printStackTrace();
            return taoMaDuPhong();
        }
    }

    private String taoMaDuPhong() {
        long timestamp = System.currentTimeMillis() % 1000000;
        String maDuPhong = String.format("PDTT%06d", timestamp);
        System.out.println("⚠ Sử dụng mã dự phòng: " + maDuPhong);
        return maDuPhong;
    }

    // ==================== THÊM PHIẾU ĐẶT TRƯỚC ====================
    public boolean themPhieuDatTruoc(PhieuDatTruoc phieu) {
    	String sql = "INSERT INTO PhieuDatTruoc (ma, thoiGianLap, maNhanVien, maKhachHang, " +
                "ngayNhanDuKien, thueVAT, giamGia, phuongThucThanhToan, tienKhachTra, " +
                "trangThai, ghiChu) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, phieu.getMa());
            pstmt.setTimestamp(2, phieu.getThoiGianLap() != null ? 
                Timestamp.valueOf(phieu.getThoiGianLap()) : null);
            pstmt.setString(3, phieu.getNhanVien() != null ? phieu.getNhanVien().getMa() : null);
            pstmt.setString(4, phieu.getKhachHang() != null ? phieu.getKhachHang().getMa() : null);
            pstmt.setDate(5, phieu.getNgayNhanDuKien() != null ? 
                java.sql.Date.valueOf(phieu.getNgayNhanDuKien()) : null);
            pstmt.setDouble(6, phieu.getThueVAT());
            pstmt.setDouble(7, phieu.getGiamGia());
            pstmt.setString(8, phieu.getPhuongThucThanhToan());
            pstmt.setDouble(9, phieu.getTienKhachTra());
            pstmt.setString(10, phieu.getTrangThai());
            pstmt.setString(11, phieu.getGhiChu());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Lỗi khi thêm phiếu đặt trước: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return false;
        }
    }

    // ==================== THÊM CHI TIẾT PHIẾU ĐẶT TRƯỚC ====================
    private boolean themChiTietPhieuDatTruoc(ChiTietPhieuDatTruoc chiTiet) throws SQLException {
        String sql = "INSERT INTO ChiTietPhieuDatTruoc (maPhieuDatTruoc, maThuoc, " +
                     "lieuDung, soLuong, donGia) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, chiTiet.getPhieuDatTruoc().getMa());
            pstmt.setString(2, chiTiet.getThuoc().getMa());
            pstmt.setString(3, chiTiet.getLieuDung());
            pstmt.setInt(4, chiTiet.getSoLuong());
            pstmt.setDouble(5, chiTiet.getDonGia());

            return pstmt.executeUpdate() > 0;
        }
    }

    // ==================== CẬP NHẬT TỒN KHO ====================
   private boolean capNhatTonKho(ChiTietPhieuDatTruoc chiTiet) throws SQLException {
    // ✅ KHÔNG CẦN QUY ĐỔI - Số lượng đã đúng theo đơn vị cơ sở
    int soLuongTru = chiTiet.getSoLuong();

    // TRỪ tồn kho (giữ thuốc cho khách)
    String sql = "UPDATE Thuoc SET soLuong = soLuong - ? WHERE ma = ?";

    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, soLuongTru);
        pstmt.setString(2, chiTiet.getThuoc().getMa());

        boolean ketQua = pstmt.executeUpdate() > 0;

        if (ketQua) {
            System.out.println(String.format(
                "✓ Cập nhật tồn: %s -%d (đơn vị cơ sở)",
                chiTiet.getThuoc().getMa(),
                soLuongTru
            ));
        }

        return ketQua;
    }
}

    // ==================== THÊM PHIẾU ĐẶT TRƯỚC VÀ CHI TIẾT ====================
    public boolean themPhieuDatTruocVaChiTietCoQuyDoi(
            PhieuDatTruoc phieu,
            List<ChiTietPhieuDatTruoc> danhSachChiTiet) {

        try {
            conn.setAutoCommit(false);

            // 1. Thêm phiếu đặt trước
            if (!themPhieuDatTruoc(phieu)) {
                conn.rollback();
                return false;
            }

            // 2. Thêm chi tiết và cập nhật tồn kho
            for (ChiTietPhieuDatTruoc chiTiet : danhSachChiTiet) {
                if (!themChiTietPhieuDatTruoc(chiTiet)) {
                    conn.rollback();
                    return false;
                }

                if (!capNhatTonKho(chiTiet)) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();
            System.out.println(" Lưu phiếu đặt trước thành công: " + phieu.getMa());
            return true;

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Lỗi lưu phiếu đặt trước: " + e.getMessage());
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

    // ==================== LẤY DANH SÁCH PHIẾU ĐẶT TRƯỚC ====================
    public List<PhieuDatTruoc> layTatCaPhieuDatTruoc() {
        String sql = taoSelectCoJoin() + " ORDER BY pdt.thoiGianLap DESC";
        return thucThiTruyVanPhieuDatTruoc(sql, null);
    }
    
    
    /**
     * Lấy danh sách phiếu đặt trước quá hạn (ngày nhận dự kiến < ngày hiện tại)
     * @param ngayHienTai Ngày hiện tại để so sánh
     * @return Danh sách phiếu quá hạn và chưa thanh toán
     */
    public List<PhieuDatTruoc> layDanhSachPhieuQuaHan(LocalDate ngayHienTai) {
        List<PhieuDatTruoc> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM PhieuDatTruoc " +
                     "WHERE ngayNhanDuKien < ? " +
                     "AND trangThai = 'Đã đặt' " +
                     "ORDER BY ngayNhanDuKien ASC";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            //  Chuyển LocalDate sang java.sql.Date
            pstmt.setDate(1, java.sql.Date.valueOf(ngayHienTai));
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                PhieuDatTruoc phieu = taoPhieuDatTruocTuResultSet(rs);
                if (phieu != null) {
                    danhSach.add(phieu);
                }
            }
            
            System.out.println(" Tìm thấy " + danhSach.size() + " phiếu quá hạn");
        } catch (SQLException e) {
            System.err.println(" Lỗi lấy danh sách phiếu quá hạn: " + e.getMessage());
            e.printStackTrace();
        }
        
        return danhSach;
    }
    /**
     * Cập nhật trạng thái phiếu đặt trước
     * @param maPhieu Mã phiếu cần cập nhật
     * @param trangThaiMoi Trạng thái mới ("Đã thanh toán", "Đã hủy", "Đã đặt")
     * @return true nếu cập nhật thành công
     */
    public boolean capNhatTrangThaiPhieu(String maPhieu, String trangThaiMoi) {
    String sql = "UPDATE PhieuDatTruoc SET trangThai = ? WHERE ma = ?";
    
    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, trangThaiMoi);
        pstmt.setString(2, maPhieu);
        
        int rows = pstmt.executeUpdate();
        
        if (rows > 0) {
            System.out.println(" Đã cập nhật trạng thái phiếu " + maPhieu + " thành: " + trangThaiMoi);
            return true;
        }
    } catch (SQLException e) {
        System.err.println(" Lỗi cập nhật trạng thái phiếu: " + e.getMessage());
        e.printStackTrace();
    }
    
    return false;
}
    
    /**
     * Hoàn trả tồn kho khi hủy phiếu đặt trước
     * @param maPhieu Mã phiếu bị hủy
     * @return true nếu hoàn trả thành công
     */
    private boolean hoanTraTonKhoKhiHuyPhieu(String maPhieu) {
        try {
            conn.setAutoCommit(false);
            
            // Lấy chi tiết phiếu
            List<ChiTietPhieuDatTruoc> danhSachChiTiet = layChiTietPhieuTheoMa(maPhieu);
            
            if (danhSachChiTiet == null || danhSachChiTiet.isEmpty()) {
                System.out.println(" Phiếu " + maPhieu + " không có chi tiết để hoàn trả");
                conn.commit();
                return true;
            }
            
            // Hoàn trả từng thuốc
            String sqlHoanTra = "UPDATE Thuoc SET soLuong = soLuong + ? WHERE ma = ?";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sqlHoanTra)) {
                for (ChiTietPhieuDatTruoc chiTiet : danhSachChiTiet) {
                    DonViTinh donViBan = chiTiet.getThuoc().getDonViTinh();
                    
                    if (donViBan == null) {
                        System.err.println(" Thuốc không có ĐVT: " + chiTiet.getThuoc().getMa());
                        continue;
                    }
                    
                    // Quy đổi về đơn vị cơ sở
                    int soLuongCoSo = QuyDoiDonViTinh.quyDoiVeDonViCoSo(
                        chiTiet.getSoLuong(),
                        donViBan
                    );
                    
                    pstmt.setInt(1, soLuongCoSo);
                    pstmt.setString(2, chiTiet.getThuoc().getMa());
                    pstmt.addBatch();
                    
                    System.out.println(String.format(
                        "  Hoàn trả: %s +%d %s (= +%d đơn vị cơ sở)",
                        chiTiet.getThuoc().getMa(),
                        chiTiet.getSoLuong(),
                        donViBan.getTenDonViTinh(),
                        soLuongCoSo
                    ));
                }
                
                pstmt.executeBatch();
            }
            
            conn.commit();
            System.out.println(" Đã hoàn trả tồn kho cho phiếu " + maPhieu);
            return true;
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println(" Lỗi hoàn trả tồn kho: " + e.getMessage());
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

    public PhieuDatTruoc layPhieuDatTruocTheoMa(String maPhieu) {
        String sql = "SELECT * FROM PhieuDatTruoc WHERE ma = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, maPhieu);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                PhieuDatTruoc phieu = taoPhieuDatTruocTuResultSet(rs);
                System.out.println(" Đã tìm thấy phiếu: " + maPhieu);
                return phieu;
            }
        } catch (SQLException e) {
            System.err.println(" Lỗi lấy phiếu theo mã: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    
    /**
     * Đếm số phiếu theo trạng thái
     * @param trangThai Trạng thái cần đếm (null = tất cả)
     * @return Số lượng phiếu
     */
    public int demPhieuTheoTrangThai(String trangThai) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) as soLuong FROM PhieuDatTruoc");
        
        if (trangThai != null && !trangThai.trim().isEmpty()) {
            sql.append(" WHERE trangThai = ?");
        }
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            if (trangThai != null && !trangThai.trim().isEmpty()) {
                pstmt.setString(1, trangThai);
            }
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("soLuong");
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi đếm phiếu: " + e.getMessage());
        }
        
        return 0;
    }
    // ==================== TÌM KIẾM ====================
    public List<PhieuDatTruoc> timKiemPhieuDatTruoc(
            String tuKhoa,
            String trangThai,
            LocalDate ngayTu,
            LocalDate ngayDen) {
        
        StringBuilder sql = new StringBuilder(taoSelectCoJoin());
        sql.append(" WHERE 1=1 ");

        List<Object> dsThamSo = new ArrayList<>();

        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            sql.append(" AND ( pdt.ma LIKE ? ")
               .append(" OR kh.hoTen LIKE ? ")
               .append(" OR kh.sdt LIKE ? ")
               .append(" OR nv.hoTen LIKE ? ) ");

            String like = "%" + tuKhoa.trim() + "%";
            dsThamSo.add(like);
            dsThamSo.add(like);
            dsThamSo.add(like);
            dsThamSo.add(like);
        }

        if (trangThai != null && !trangThai.trim().isEmpty()
                && !trangThai.equalsIgnoreCase("Tất cả trạng thái")) {
            sql.append(" AND pdt.trangThai = ? ");
            dsThamSo.add(trangThai);
        }

        if (ngayTu != null) {
            sql.append(" AND CAST(pdt.thoiGianLap AS DATE) >= ? ");
            dsThamSo.add(java.sql.Date.valueOf(ngayTu));
        }

        if (ngayDen != null) {
            sql.append(" AND CAST(pdt.thoiGianLap AS DATE) <= ? ");
            dsThamSo.add(java.sql.Date.valueOf(ngayDen));
        }

        sql.append(" ORDER BY pdt.thoiGianLap DESC ");

        return thucThiTruyVanPhieuDatTruoc(sql.toString(), dsThamSo);
    }

    // ==================== HỖ TRỢ ====================
    private String taoSelectCoJoin() {
        return "SELECT " +
               "   pdt.ma AS pdt_ma, " +
               "   pdt.thoiGianLap AS pdt_thoiGianLap, " +
               "   pdt.ngayNhanDuKien AS pdt_ngayNhanDuKien, " +
               "   pdt.thueVAT AS pdt_thueVAT, " +
               "   pdt.giamGia AS pdt_giamGia, " +
               "   pdt.phuongThucThanhToan AS pdt_phuongThucThanhToan, " +
               "   pdt.tienKhachTra AS pdt_tienKhachTra, " +
               "   pdt.trangThai AS pdt_trangThai, " +
               "   pdt.ghiChu AS pdt_ghiChu, " +
               "   nv.ma AS nv_ma, " +
               "   nv.hoTen AS nv_hoTen, " +
               "   nv.sdt AS nv_sdt, " +
               "   kh.ma AS kh_ma, " +
               "   kh.hoTen AS kh_hoTen, " +
               "   kh.sdt AS kh_sdt, " +
               "   kh.gioiTinh AS kh_gioiTinh, " +
               "   kh.email AS kh_email, " +
               "   kh.diaChi AS kh_diaChi " +
               "FROM PhieuDatTruoc pdt " +
               "LEFT JOIN NhanVien nv ON nv.ma = pdt.maNhanVien " +
               "LEFT JOIN KhachHang kh ON kh.ma = pdt.maKhachHang ";
    }

    private List<PhieuDatTruoc> thucThiTruyVanPhieuDatTruoc(String sql, List<Object> dsThamSo) {
        List<PhieuDatTruoc> ketQua = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (dsThamSo != null) {
                for (int i = 0; i < dsThamSo.size(); i++) {
                    ps.setObject(i + 1, dsThamSo.get(i));
                }
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(mapKetQua(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ketQua;
    }

    private PhieuDatTruoc mapKetQua(ResultSet rs) throws SQLException {
        PhieuDatTruoc phieu = new PhieuDatTruoc();

        phieu.setMa(rs.getString("pdt_ma"));

        Timestamp ts = rs.getTimestamp("pdt_thoiGianLap");
        phieu.setThoiGianLap(ts != null ? ts.toLocalDateTime() : null);

        java.sql.Date ngayNhan = rs.getDate("pdt_ngayNhanDuKien");
        phieu.setNgayNhanDuKien(ngayNhan != null ? ngayNhan.toLocalDate() : null);

        phieu.setThueVAT(rs.getDouble("pdt_thueVAT"));
        phieu.setGiamGia(rs.getDouble("pdt_giamGia"));
        phieu.setPhuongThucThanhToan(rs.getString("pdt_phuongThucThanhToan"));
        phieu.setTienKhachTra(rs.getDouble("pdt_tienKhachTra"));
        phieu.setTrangThai(rs.getString("pdt_trangThai"));
        phieu.setGhiChu(rs.getString("pdt_ghiChu"));

        String nvMa = rs.getString("nv_ma");
        if (nvMa != null) {
            NhanVien nv = new NhanVien();
            nv.setMa(nvMa);
            nv.setHoTen(rs.getString("nv_hoTen"));
            nv.setSdt(rs.getString("nv_sdt"));
            phieu.setNhanVien(nv);
        }

        String khMa = rs.getString("kh_ma");
        if (khMa != null) {
            KhachHang kh = new KhachHang();
            kh.setMa(khMa);
            kh.setHoTen(rs.getString("kh_hoTen"));
            kh.setSdt(rs.getString("kh_sdt"));
            kh.setGioiTinh(rs.getString("kh_gioiTinh"));
            kh.setEmail(rs.getString("kh_email"));
            kh.setDiaChi(rs.getString("kh_diaChi"));
            phieu.setKhachHang(kh);
        }

        return phieu;
    }

    // ==================== TÌM KIẾM THUỐC, KHÁCH HÀNG, ĐVT ====================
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

    public List<KhachHang> timKiemKhachHang(String tuKhoa) {
        List<KhachHang> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang WHERE " +
                    "ma LIKE ? OR hoTen LIKE ? OR sdt LIKE ? " +
                    "ORDER BY hoTen ASC";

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

    public DonViTinh layDonViTinhTheoMa(String ma) {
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

    public List<DonViTinh> layDanhSachDonViTinh() {
        List<DonViTinh> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM DonViTinh ORDER BY tyLeQuyDoi ASC";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                danhSach.add(new DonViTinh(
                    rs.getString("ma"),
                    rs.getString("tenDonViTinh"),
                    rs.getInt("tyLeQuyDoi")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách ĐVT: " + e.getMessage());
        }

        return danhSach;
    }

    private Thuoc taoThuocTuResultSet(ResultSet rs) throws SQLException {
        Thuoc thuoc = new Thuoc();
        thuoc.setMa(rs.getString("ma"));
        thuoc.setTenThuoc(rs.getString("tenThuoc"));
        thuoc.setSoLo(rs.getString("soLo"));
        
        java.sql.Date hanSuDung = rs.getDate("hanSuDung");
        if (hanSuDung != null) {
            thuoc.setHanSuDung(hanSuDung.toLocalDate());
        }
        
        thuoc.setSoLuong(rs.getInt("soLuong"));
        thuoc.setGiaNhap(rs.getDouble("giaNhap"));
        thuoc.setGiaBan(rs.getDouble("giaBan"));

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
        kh.setGioiTinh(rs.getString("gioiTinh"));
        kh.setEmail(rs.getString("email"));
        kh.setDiemTichLuy(rs.getInt("diemTichLuy"));
        kh.setDiaChi(rs.getString("diaChi"));
        
        java.sql.Date ngayThamGia = rs.getDate("ngayThamGia");
        if (ngayThamGia != null) {
            kh.setNgayThamGia(ngayThamGia.toLocalDate());
        }
        
        return kh;
    }
    
    public boolean capNhatDiemTichLuy(String maKhachHang, int diemMoi) {
        String sql = "UPDATE KhachHang SET diemTichLuy = ? WHERE ma = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, diemMoi);
            pstmt.setString(2, maKhachHang);
            
            boolean ketQua = pstmt.executeUpdate() > 0;
            if (ketQua) {
                System.out.println(String.format(
                    "✓ Cập nhật điểm tích lũy: %s → %d điểm",
                    maKhachHang, diemMoi
                ));
            }
            return ketQua;
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật điểm tích lũy: " + e.getMessage());
            return false;
        }
    }
    
    /**
    * Lấy danh sách phiếu đặt trước theo trạng thái
    * @param trangThai Trạng thái cần lọc ("Đã đặt", "Đã thanh toán", "Đã hủy")
    * @return Danh sách phiếu đặt trước
    */
   public List<PhieuDatTruoc> layPhieuTheoTrangThai(String trangThai) {
       List<PhieuDatTruoc> danhSach = new ArrayList<>();
       String sql = "SELECT * FROM PhieuDatTruoc WHERE trangThai = ? ORDER BY thoigianLap DESC";
       
       try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
           pstmt.setString(1, trangThai);
           ResultSet rs = pstmt.executeQuery();
           
           while (rs.next()) {
               PhieuDatTruoc phieu = taoPhieuDatTruocTuResultSet(rs);
               if (phieu != null) {
                   danhSach.add(phieu);
               }
           }
           
           System.out.println("✓ Đã lấy " + danhSach.size() + " phiếu với trạng thái: " + trangThai);
       } catch (SQLException e) {
           System.err.println("❌ Lỗi lấy phiếu theo trạng thái: " + e.getMessage());
           e.printStackTrace();
       }
       
       return danhSach;
   }

 // ==================== LẤY CHI TIẾT PHIẾU ====================
   public List<ChiTietPhieuDatTruoc> layChiTietPhieuTheoMa(String maPhieu) {
    List<ChiTietPhieuDatTruoc> danhSach = new ArrayList<>();
    
    // ✅ SỬA: JOIN với t.ma (không phải t.maThuoc)
    // Trong bảng Thuoc, cột primary key là 'ma', không phải 'maThuoc'
    String sql = "SELECT ct.*, t.tenThuoc, t.giaBan, dvt.tenDonViTinh " +
                 "FROM ChiTietPhieuDatTruoc ct " +
                 "JOIN Thuoc t ON ct.maThuoc = t.ma " +  // ✅ ĐÚNG: t.ma
                 "LEFT JOIN DonViTinh dvt ON t.maDonViTinh = dvt.ma " +  // ✅ ĐÚNG: dvt.ma
                 "WHERE ct.maPhieuDatTruoc = ?";
    
    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, maPhieu);
        ResultSet rs = pstmt.executeQuery();
        
        while (rs.next()) {
            ChiTietPhieuDatTruoc chiTiet = new ChiTietPhieuDatTruoc();
            
            // Set phiếu đặt trước
            PhieuDatTruoc phieu = new PhieuDatTruoc();
            phieu.setMa(maPhieu);
            chiTiet.setPhieuDatTruoc(phieu);
            
            // Set thuốc
            Thuoc thuoc = new Thuoc();
            thuoc.setMa(rs.getString("maThuoc"));  // Lấy từ cột ct.maThuoc
            thuoc.setTenThuoc(rs.getString("tenThuoc"));
            thuoc.setGiaBan(rs.getDouble("giaBan"));
            
            // Set đơn vị tính
            String tenDVT = rs.getString("tenDonViTinh");
            if (tenDVT != null) {
                DonViTinh dvt = new DonViTinh();
                dvt.setTenDonViTinh(tenDVT);
                thuoc.setDonViTinh(dvt);
            }
            
            chiTiet.setThuoc(thuoc);
            
            // Set thông tin chi tiết
            chiTiet.setSoLuong(rs.getInt("soLuong"));
            chiTiet.setDonGia(rs.getDouble("donGia"));
            chiTiet.setLieuDung(rs.getString("lieuDung"));
            
            danhSach.add(chiTiet);
        }
        
        System.out.println("✓ Đã lấy " + danhSach.size() + " chi tiết cho phiếu: " + maPhieu);
    } catch (SQLException e) {
        System.err.println("❌ Lỗi lấy chi tiết phiếu: " + e.getMessage());
        e.printStackTrace();
    }
    
    return danhSach;
}
    
    
    
    
    private ChiTietPhieuDatTruoc taoChiTietTuResultSet(ResultSet rs) throws SQLException {
        // Tạo đối tượng Thuoc
        Thuoc thuoc = new Thuoc();
        thuoc.setMa(rs.getString("maThuoc"));
        thuoc.setTenThuoc(rs.getString("tenThuoc"));
        thuoc.setSoLo(rs.getString("soLo"));
        
        java.sql.Date hanSuDung = rs.getDate("hanSuDung");
        if (hanSuDung != null) {
            thuoc.setHanSuDung(hanSuDung.toLocalDate());
        }
        
        // Tạo đơn vị tính
        String maDVT = rs.getString("maDonViTinh");
        if (maDVT != null) {
            DonViTinh dvt = new DonViTinh(
                maDVT,
                rs.getString("tenDonViTinh"),
                rs.getInt("tyLeQuyDoi")
            );
            thuoc.setDonViTinh(dvt);
        }
        
        // Tạo PhieuDatTruoc (chỉ cần mã để liên kết)
        PhieuDatTruoc phieu = new PhieuDatTruoc();
        phieu.setMa(rs.getString("maPhieuDatTruoc"));
        
        // Tạo ChiTietPhieuDatTruoc
        ChiTietPhieuDatTruoc chiTiet = new ChiTietPhieuDatTruoc();
        chiTiet.setPhieuDatTruoc(phieu);
        chiTiet.setThuoc(thuoc);
        chiTiet.setLieuDung(rs.getString("lieuDung"));
        chiTiet.setSoLuong(rs.getInt("soLuong"));
        chiTiet.setDonGia(rs.getDouble("donGia"));
        
        return chiTiet;
    }
    /**
     * Lấy phiếu đặt trước kèm chi tiết
     * @param maPhieu Mã phiếu cần lấy
     * @return PhieuDatTruoc với danh sách chi tiết hoặc null nếu không tìm thấy
     */
    public PhieuDatTruoc layPhieuDatTruocDayDu(String maPhieu) {
        String sql = taoSelectCoJoin() + " WHERE pdt.ma = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PhieuDatTruoc phieu = mapKetQua(rs);
                    
                    // Lấy chi tiết phiếu
                    List<ChiTietPhieuDatTruoc> danhSachChiTiet = layChiTietPhieuTheoMa(maPhieu);
                    // Nếu entity PhieuDatTruoc có setter cho danh sách chi tiết:
                    // phieu.setDanhSachChiTiet(danhSachChiTiet);
                    
                    System.out.println("✓ Đã lấy phiếu đầy đủ: " + maPhieu);
                    return phieu;
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Lỗi lấy phiếu đặt trước: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }

    /**
     * Cộng điểm tích lũy cho khách hàng
     * Quy tắc: 1,000 VNĐ = 1 điểm
     */
    public boolean congDiemTichLuy(String maKhachHang, double tongTienPhieu) {
        if (maKhachHang == null || maKhachHang.equals("KH00000000")) {
            return true; // Khách vãng lai không tích điểm
        }
        
        // Tính điểm: 1,000 VNĐ = 1 điểm
        int diemCong = (int) (tongTienPhieu / 1000);
        
        if (diemCong <= 0) {
            return true; // Không đủ điều kiện tích điểm
        }
        
        String sql = "UPDATE KhachHang SET diemTichLuy = diemTichLuy + ? WHERE ma = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, diemCong);
            pstmt.setString(2, maKhachHang);
            
            boolean ketQua = pstmt.executeUpdate() > 0;
            if (ketQua) {
                System.out.println(String.format(
                    "✓ Cộng điểm tích lũy: %s + %d điểm (từ %s VNĐ)",
                    maKhachHang, diemCong, dinhDangTien(tongTienPhieu)
                ));
            }
            return ketQua;
        } catch (SQLException e) {
            System.err.println("Lỗi cộng điểm tích lũy: " + e.getMessage());
            return false;
        }
    }

    private String dinhDangTien(double soTien) {
        return String.format("%,.0f", soTien).replace(",", ".");
    }
    
    private PhieuDatTruoc taoPhieuDatTruocTuResultSet(ResultSet rs) throws SQLException {
        PhieuDatTruoc phieu = new PhieuDatTruoc();
        
        // ✅ SỬA: Cột trong DB là 'ma' không phải 'maPhieuDatTruoc'
        phieu.setMa(rs.getString("ma"));
        
        // ✅ Thời gian lập - Cột trong DB là 'thoigianLap' (không có chữ G hoa)
        java.sql.Timestamp thoiGianLap = rs.getTimestamp("thoigianLap");
        if (thoiGianLap != null) {
            phieu.setThoiGianLap(thoiGianLap.toLocalDateTime());
        }
        
        // ✅ Ngày nhận dự kiến
        java.sql.Date ngayNhan = rs.getDate("ngayNhanDuKien");
        if (ngayNhan != null) {
            phieu.setNgayNhanDuKien(ngayNhan.toLocalDate());
        }
        
        // Nhân viên
        String maNV = rs.getString("maNhanVien");
        if (maNV != null) {
            NhanVien nv = new NhanVien();
            nv.setMa(maNV);
            phieu.setNhanVien(nv);
        }
        
        // Khách hàng
        String maKH = rs.getString("maKhachHang");
        if (maKH != null) {
            KhachHang kh = layKhachHangTheoMa(maKH);
            phieu.setKhachHang(kh);
        }
        
        // Thông tin tiền
        phieu.setThueVAT(rs.getDouble("thueVAT"));
        phieu.setGiamGia(rs.getDouble("giamGia"));
        phieu.setPhuongThucThanhToan(rs.getString("phuongThucThanhToan"));
        phieu.setTienKhachTra(rs.getDouble("tienKhachTra"));
        phieu.setTrangThai(rs.getString("trangThai"));
        phieu.setGhiChu(rs.getString("ghiChu"));
        
        return phieu;
    }


    public void dongKetNoi() {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("Đã đóng kết nối PhieuDatTruocDAO.");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Lỗi khi đóng kết nối: " + e.getMessage(), 
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
}