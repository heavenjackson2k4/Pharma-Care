package dao;

import entity.*;
import db.KetNoiDataBase;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý các thao tác CSDL liên quan đến phiếu hủy thuốc
 * - Dùng cho tạo phiếu hủy + chỉnh tồn kho
 * - Dùng cho màn LỊCH SỬ PHIẾU HỦY (load danh sách, tìm kiếm, xem chi tiết)
 */
public class PhieuHuyThuocDAO {

    private Connection conn;

    // ==================== CONSTRUCTOR & CONNECTION ====================

    public PhieuHuyThuocDAO() {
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

    /**
     * Tạo mã phiếu hủy tự động
     */
    public String taoMaPhieuHuyTuDongAnToan() {
        String sql = "SELECT MAX(ma) FROM PhieuHuyThuoc WHERE ma LIKE 'PHY%'";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                String maLonNhat = rs.getString(1);

                if (maLonNhat != null && maLonNhat.startsWith("PHY")) {
                    try {
                        int soThuTu = Integer.parseInt(maLonNhat.substring(3));
                        String maMoi = String.format("PHY%07d", soThuTu + 1);
                        return maMoi;
                    } catch (NumberFormatException e) {
                        System.err.println("Lỗi parse mã: " + maLonNhat);
                    }
                }
            }

            System.out.println("✓ Tạo mã phiếu hủy đầu tiên: PHY0000001");
            return "PHY0000001";

        } catch (SQLException e) {
            System.err.println("Lỗi tạo mã phiếu hủy: " + e.getMessage());
            return taoMaDuPhong();
        }
    }

    /**
     * Tạo mã dự phòng khi có lỗi (dùng timestamp)
     */
    private String taoMaDuPhong() {
        long timestamp = System.currentTimeMillis() % 10000000;
        String maDuPhong = String.format("PHY%07d", timestamp);
        System.out.println("⚠ Dùng mã dự phòng: " + maDuPhong);
        return maDuPhong;
    }

    // ==================== TÌM KIẾM & LẤY THUỐC HẾT HẠN ====================

    /**
     * Tìm kiếm thuốc theo từ khóa (mã, tên, số lô) CHỈ các thuốc đã hết hạn
     */
    public List<Thuoc> timKiemThuoc(String tuKhoa) {
        List<Thuoc> danhSach = new ArrayList<>();

        String sql = "SELECT TOP 10 * FROM Thuoc WHERE "
                + "(ma LIKE ? OR tenThuoc LIKE ? OR soLo LIKE ?) "
                + "AND soLuong > 0 "
                + "AND hanSuDung <= CAST(GETDATE() AS DATE) "
                + "ORDER BY hanSuDung ASC, tenThuoc ASC";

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

            System.out.println("✓ Tìm thấy " + danhSach.size() + " thuốc HẾT HẠN phù hợp");

        } catch (SQLException e) {
            System.err.println("Lỗi tìm kiếm thuốc: " + e.getMessage());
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
                    Thuoc thuoc = taoThuocTuResultSet(rs);

                    if (thuoc.getHanSuDung() != null &&
                            thuoc.getHanSuDung().isAfter(java.time.LocalDate.now())) {
                        System.out.println("⚠ Thuốc " + maThuoc + " CHƯA hết hạn (HSD: "
                                + thuoc.getHanSuDung() + ")");
                    }

                    return thuoc;
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy thuốc: " + e.getMessage());
        }
        return null;
    }

    // ==================== THÊM PHIẾU HỦY (DÙNG KHI TẠO PHIẾU) ====================

    /**
     * Thêm phiếu hủy vào CSDL
     */
    private boolean themPhieuHuy(PhieuHuyThuoc phieuHuy) throws SQLException {
        String sql = "INSERT INTO PhieuHuyThuoc (ma, maNhanVien, thoiGianLap, "
                + "lyDoHuy, phuongThuc, diaDiemHuy, ngayDuyet, ghiChu) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, phieuHuy.getMa());
            pstmt.setString(2, phieuHuy.getNhanVien() != null ? phieuHuy.getNhanVien().getMa() : null);
            pstmt.setTimestamp(3, Timestamp.valueOf(phieuHuy.getThoiGianLap()));
            pstmt.setString(4, phieuHuy.getLyDoHuy());
            pstmt.setString(5, phieuHuy.getPhuongThuc());
            pstmt.setString(6, phieuHuy.getDiaDiem());

            if (phieuHuy.getNgayDuyet() != null) {
                pstmt.setDate(7, Date.valueOf(phieuHuy.getNgayDuyet()));
            } else {
                pstmt.setNull(7, Types.DATE);
            }

            pstmt.setString(8, phieuHuy.getGhiChu());

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Thêm chi tiết phiếu hủy
     */
    private boolean themChiTietPhieuHuy(ChiTietPhieuHuyThuoc chiTiet) throws SQLException {
        String sql = "INSERT INTO ChiTietPhieuHuyThuoc (maPhieuHuyThuoc, maThuoc, "
                + "soLuong, donGia) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, chiTiet.getPhieuHuyThuoc().getMa());
            pstmt.setString(2, chiTiet.getThuoc().getMa());
            pstmt.setInt(3, chiTiet.getSoLuong());
            pstmt.setDouble(4, chiTiet.getDonGia());

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Thêm phiếu hủy + chi tiết + SET tồn kho về 0
     */
    public boolean themPhieuHuyVaChiTiet(
            PhieuHuyThuoc phieuHuy,
            List<ChiTietPhieuHuyThuoc> danhSachChiTiet) {

        try {
            conn.setAutoCommit(false);

            // 1. Thêm phiếu hủy
            if (!themPhieuHuy(phieuHuy)) {
                conn.rollback();
                return false;
            }

            // 2. Thêm chi tiết và cập nhật tồn kho
            for (ChiTietPhieuHuyThuoc chiTiet : danhSachChiTiet) {
                if (!themChiTietPhieuHuy(chiTiet)) {
                    conn.rollback();
                    return false;
                }

                // ✅ SET SỐ LƯỢNG = 0 thay vì trừ
                if (!setTonKhoThuocVeKhong(chiTiet)) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();
            System.out.println("✓ Lưu phiếu hủy thành công: " + phieuHuy.getMa());
            return true;

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Lỗi lưu phiếu hủy: " + e.getMessage());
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
     * ✅ SET SỐ LƯỢNG TỒN KHO = 0 (thay vì trừ)
     */
    private boolean setTonKhoThuocVeKhong(ChiTietPhieuHuyThuoc chiTiet) throws SQLException {
        String maThuoc = chiTiet.getThuoc().getMa();
        int soLuongHuy = chiTiet.getSoLuong();

        // Kiểm tra tồn kho hiện tại
        String sqlCheck = "SELECT soLuong FROM Thuoc WHERE ma = ?";
        try (PreparedStatement pstmtCheck = conn.prepareStatement(sqlCheck)) {
            pstmtCheck.setString(1, maThuoc);
            try (ResultSet rs = pstmtCheck.executeQuery()) {
                if (rs.next()) {
                    int tonKhoHienTai = rs.getInt("soLuong");
                    System.out.println(String.format(
                            "ℹ Thuốc %s - Tồn hiện tại: %d, Sẽ hủy: %d",
                            maThuoc, tonKhoHienTai, soLuongHuy
                    ));
                }
            }
        }

        // ✅ SET = 0 thay vì trừ
        String sql = "UPDATE Thuoc SET soLuong = 0 WHERE ma = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, maThuoc);

            boolean ketQua = pstmt.executeUpdate() > 0;

            if (ketQua) {
                System.out.println(String.format(
                        "✓ Đã SET tồn kho = 0: %s (Đã hủy %d %s)",
                        maThuoc,
                        soLuongHuy,
                        chiTiet.getThuoc().getDonViTinh().getTenDonViTinh()
                ));
            }

            return ketQua;
        }
    }

    // ==================== SELECT + MAP DÙNG CHO LỊCH SỬ PHIẾU HỦY ====================

    /**
     * SELECT chuẩn join PhieuHuyThuoc với NhanVien
     */
    private String taoSelectCoJoin() {
        return ""
                + "SELECT "
                + "   ph.ma            AS ph_ma, "
                + "   ph.maNhanVien    AS ph_maNhanVien, "
                + "   ph.thoiGianLap   AS ph_thoiGianLap, "
                + "   ph.lyDoHuy       AS ph_lyDoHuy, "
                + "   ph.phuongThuc    AS ph_phuongThuc, "
                + "   ph.diaDiemHuy    AS ph_diaDiemHuy, "
                + "   ph.ngayDuyet     AS ph_ngayDuyet, "
                + "   ph.ghiChu        AS ph_ghiChu, "
                + "   nv.ma            AS nv_ma, "
                + "   nv.hoTen         AS nv_hoTen, "
                + "   nv.sdt           AS nv_sdt "
                + "FROM PhieuHuyThuoc ph "
                + "LEFT JOIN NhanVien nv ON nv.ma = ph.maNhanVien ";
    }

    /**
     * Map 1 dòng kết quả -> object PhieuHuyThuoc (gắn luôn NhanVien)
     */
    private PhieuHuyThuoc mapKetQua(ResultSet rs) throws SQLException {
        PhieuHuyThuoc ph = new PhieuHuyThuoc();

        // ----- PHIẾU HỦY -----
        ph.setMa(rs.getString("ph_ma"));

        Timestamp tsLap = rs.getTimestamp("ph_thoiGianLap");
        ph.setThoiGianLap(tsLap != null ? tsLap.toLocalDateTime() : null);

        ph.setLyDoHuy(rs.getString("ph_lyDoHuy"));
        ph.setPhuongThuc(rs.getString("ph_phuongThuc"));
        ph.setDiaDiem(rs.getString("ph_diaDiemHuy"));

        Date ngayDuyetSql = rs.getDate("ph_ngayDuyet");
        ph.setNgayDuyet(ngayDuyetSql != null ? ngayDuyetSql.toLocalDate() : null);

        ph.setGhiChu(rs.getString("ph_ghiChu"));

        // ----- NHÂN VIÊN -----
        String nvMa = rs.getString("nv_ma");
        if (nvMa != null) {
            NhanVien nv = new NhanVien();
            nv.setMa(nvMa);
            nv.setHoTen(rs.getString("nv_hoTen"));
            nv.setSdt(rs.getString("nv_sdt"));
            ph.setNhanVien(nv);
        } else {
            ph.setNhanVien(null);
        }

        return ph;
    }

    /**
     * Thực thi câu truy vấn lấy danh sách phiếu hủy
     */
    private List<PhieuHuyThuoc> thucThiTruyVanPhieuHuy(String sql, List<Object> dsThamSo) {
        List<PhieuHuyThuoc> ketQua = new ArrayList<>();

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

    // ==================== LẤY DANH SÁCH / TÌM KIẾM PHIẾU HỦY ====================

    /**
     * Lấy toàn bộ phiếu hủy (dùng cho load ban đầu màn Lịch sử)
     */
    public List<PhieuHuyThuoc> layTatCaPhieuHuy() {
        String sql = taoSelectCoJoin() + " ORDER BY ph.thoiGianLap DESC";
        return thucThiTruyVanPhieuHuy(sql, null);
    }

    /**
     * Lấy phiếu hủy theo mã (dùng khi double click xem chi tiết)
     */
    public PhieuHuyThuoc layPhieuHuyTheoMa(String ma) {
        String sql = taoSelectCoJoin() + " WHERE ph.ma = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ma);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapKetQua(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Tìm kiếm phiếu hủy theo:
     * - từ khóa (mã phiếu, tên NV, lý do, phương thức, địa điểm)
     * - khoảng ngày lập (thoiGianLap)
     */
    public List<PhieuHuyThuoc> timKiemPhieuHuy(String tuKhoa,
                                               LocalDate ngayTu,
                                               LocalDate ngayDen) {

        StringBuilder sql = new StringBuilder(taoSelectCoJoin());
        sql.append(" WHERE 1=1 ");

        List<Object> dsThamSo = new ArrayList<>();

        // ----- Từ khóa -----
        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            sql.append(" AND ( ph.ma LIKE ? ")
               .append(" OR nv.hoTen LIKE ? ")
               .append(" OR ph.lyDoHuy LIKE ? ")
               .append(" OR ph.phuongThuc LIKE ? ")
               .append(" OR ph.diaDiemHuy LIKE ? ) ");

            String like = "%" + tuKhoa.trim() + "%";
            dsThamSo.add(like);
            dsThamSo.add(like);
            dsThamSo.add(like);
            dsThamSo.add(like);
            dsThamSo.add(like);
        }

        // ----- Khoảng ngày lập -----
        if (ngayTu != null) {
            sql.append(" AND CAST(ph.thoiGianLap AS DATE) >= ? ");
            dsThamSo.add(Date.valueOf(ngayTu));
        }

        if (ngayDen != null) {
            sql.append(" AND CAST(ph.thoiGianLap AS DATE) <= ? ");
            dsThamSo.add(Date.valueOf(ngayDen));
        }

        sql.append(" ORDER BY ph.thoiGianLap DESC ");

        return thucThiTruyVanPhieuHuy(sql.toString(), dsThamSo);
    }

    // ==================== CHI TIẾT PHIẾU HỦY + TỔNG GIÁ TRỊ ====================

    /**
     * Lấy danh sách chi tiết phiếu hủy theo mã phiếu
     */
    public List<ChiTietPhieuHuyThuoc> layChiTietPhieuHuyTheoMa(String maPhieuHuy) {
        List<ChiTietPhieuHuyThuoc> ds = new ArrayList<>();

        String sql = ""
                + "SELECT "
                + "   ct.maPhieuHuyThuoc AS maPhieuHuyThuoc, "
                + "   ct.maThuoc         AS maThuoc, "
                + "   ct.soLuong         AS soLuong, "
                + "   ct.donGia          AS donGia, "
                + "   t.tenThuoc         AS tenThuoc, "
                + "   t.soLo             AS soLo, "
                + "   dvt.ma             AS maDonViTinh, "
                + "   dvt.tenDonViTinh   AS tenDonViTinh, "
                + "   dvt.tyLeQuyDoi     AS tyLeQuyDoi "
                + "FROM ChiTietPhieuHuyThuoc ct "
                + "JOIN Thuoc t ON t.ma = ct.maThuoc "
                + "JOIN DonViTinh dvt ON dvt.ma = t.maDonViTinh "
                + "WHERE ct.maPhieuHuyThuoc = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhieuHuy);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietPhieuHuyThuoc ct = new ChiTietPhieuHuyThuoc();

                    // Phiếu hủy (chỉ cần mã)
                    PhieuHuyThuoc ph = new PhieuHuyThuoc();
                    ph.setMa(rs.getString("maPhieuHuyThuoc"));
                    ct.setPhieuHuyThuoc(ph);

                    // Thuốc
                    Thuoc thuoc = new Thuoc();
                    thuoc.setMa(rs.getString("maThuoc"));
                    thuoc.setTenThuoc(rs.getString("tenThuoc"));
                    thuoc.setSoLo(rs.getString("soLo"));

                    DonViTinh dvt = new DonViTinh(
                            rs.getString("maDonViTinh"),
                            rs.getString("tenDonViTinh"),
                            rs.getInt("tyLeQuyDoi")
                    );
                    thuoc.setDonViTinh(dvt);

                    ct.setThuoc(thuoc);

                    // SL và đơn giá
                    ct.setSoLuong(rs.getInt("soLuong"));
                    ct.setDonGia(rs.getDouble("donGia"));

                    ds.add(ct);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ds;
    }

    /**
     * Tính tổng giá trị hủy: SUM(soLuong * donGia) theo mã phiếu hủy
     */
    public double tinhTongGiaTriHuy(String maPhieuHuy) {
        String sql = "SELECT SUM(ct.soLuong * ct.donGia) AS tongGiaTri "
                + "FROM ChiTietPhieuHuyThuoc ct "
                + "WHERE ct.maPhieuHuyThuoc = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhieuHuy);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("tongGiaTri");
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi tính tổng giá trị phiếu hủy: " + e.getMessage());
        }

        return 0.0;
    }

    // ==================== TẠO OBJECT TỪ RESULTSET (THUỐC / ĐVT) ====================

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

        String maDonViTinh = rs.getString("maDonViTinh");
        DonViTinh donViTinh = layDonViTinhTrucTiep(maDonViTinh);
        thuoc.setDonViTinh(donViTinh);

        return thuoc;
    }

    private DonViTinh layDonViTinhTrucTiep(String ma) {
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
