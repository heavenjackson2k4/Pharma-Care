package dao;

import entity.NhaSanXuat;
import entity.NhanVien;
import db.KetNoiDataBase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

public class NhaSanXuatDAO {
	public NhaSanXuatDAO() {}
	
	// ==================== CÁC PHƯƠNG THỨC CHÍNH ====================

	public List<NhaSanXuat> layTatCaNhaSanXuat() throws SQLException {
        List<NhaSanXuat> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM NhaSanXuat WHERE trangThai = 1 ORDER BY ma ASC";
        
        try (Connection conn = KetNoiDataBase.layKetNoi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                danhSach.add(mapResultSetToNhaSanXuat(rs));
            }
        } catch (SQLException e) {
            throw new SQLException("Lỗi lấy danh sách nhà sản xuất: " + e.getMessage(), e);
        }
        return danhSach;
    }

	public NhaSanXuat layNhaSanXuatTheoMa(String maNhaSanXuat) throws SQLException {
        String sql = "SELECT * FROM NhaSanXuat WHERE ma = ? AND trangThai = 1";
        
        try (Connection conn = KetNoiDataBase.layKetNoi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhaSanXuat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToNhaSanXuat(rs);
                }
            }
        } catch (SQLException e) {
            throw new SQLException("Lỗi lấy nhà sản xuất theo mã: " + e.getMessage(), e);
        }
        return null;
    }

	public NhaSanXuat layNhaSanXuatDaXoaTheoMa(String maNhaSanXuat) throws SQLException {
        String sql = "SELECT * FROM NhaSanXuat WHERE ma = ? AND trangThai = 0";
        
        try (Connection conn = KetNoiDataBase.layKetNoi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhaSanXuat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToNhaSanXuat(rs);
                }
            }
        } catch (SQLException e) {
            throw new SQLException("Lỗi lấy nhà sản xuất đã xóa theo mã: " + e.getMessage(), e);
        }
        return null;
    }

	public int khoiPhucNhieuNhaSanXuat(List<String> danhSachMa) throws SQLException {
        if (danhSachMa == null || danhSachMa.isEmpty()) {
            return 0;
        }
        
        String sql = "UPDATE NhaSanXuat SET trangThai = 1 WHERE ma = ? AND trangThai = 0";
        int soKhoiPhuc = 0;
        
        Connection conn = null;
        try {
            conn = KetNoiDataBase.layKetNoi();
            conn.setAutoCommit(false);
            
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (String ma : danhSachMa) {
                    ps.setString(1, ma);
                    soKhoiPhuc += ps.executeUpdate();
                }
            }
            conn.commit();
            
            JOptionPane.showMessageDialog(null,
                "Đã khôi phục thành công " + soKhoiPhuc + " nhà sản xuất!",
                "Thành công",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new SQLException("Lỗi rollback: " + ex.getMessage(), ex);
                }
            }
            throw new SQLException("Lỗi khôi phục nhiều nhà sản xuất: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    throw new SQLException("Lỗi đóng kết nối: " + e.getMessage(), e);
                }
            }
        }
        return soKhoiPhuc;
    }

	public List<NhaSanXuat> layDanhSachNhaSanXuatDaXoa() throws SQLException {
        List<NhaSanXuat> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM NhaSanXuat WHERE trangThai = 0 ORDER BY ma ASC";
        
        try (Connection conn = KetNoiDataBase.layKetNoi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                danhSach.add(mapResultSetToNhaSanXuat(rs));
            }
        } catch (SQLException e) {
            throw new SQLException("Lỗi lấy danh sách nhà sản xuất đã xóa: " + e.getMessage(), e);
        }
        return danhSach;
    }

	public List<NhaSanXuat> timKiemNhaSanXuat(String tuKhoa, boolean trangThai) {
        List<NhaSanXuat> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM NhaSanXuat WHERE trangThai = ? AND (" +
                     "ma LIKE ? OR tenNhaSX LIKE ? OR sdt LIKE ? OR " +
                     "quocGia LIKE ? OR diaChi LIKE ?) " +
                     "ORDER BY ma ASC";
        
        try (Connection conn = KetNoiDataBase.layKetNoi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, trangThai ? 1 : 0);
            
            String timKiem = "%" + tuKhoa.trim() + "%";
            for (int i = 2; i <= 6; i++) {
                ps.setString(i, timKiem);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(mapResultSetToNhaSanXuat(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm kiếm nhà sản xuất: " + e.getMessage(), e);
        }
        return danhSach;
    }

	public boolean themNhaSanXuat(NhaSanXuat nsx) {
        if (kiemTraMaTonTai(nsx.getMa())) {
            System.err.println("Mã nhà sản xuất đã tồn tại: " + nsx.getMa());
            return false;
        }
        
        String sql = "INSERT INTO NhaSanXuat (ma, tenNhaSX, sdt, quocGia, diaChi) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = KetNoiDataBase.layKetNoi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nsx.getMa());
            ps.setString(2, nsx.getTenNhaSX());
            ps.setString(3, nsx.getSdt());
            ps.setString(4, nsx.getQuocGia());
            ps.setString(5, nsx.getDiaChi());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi thêm nhà sản xuất: " + e.getMessage());
            return false;
        }
    }

	// Cập nhật thông tin nhà sản xuất
	public boolean capNhatNhaSanXuat(NhaSanXuat nsx) {
        String sql = "UPDATE NhaSanXuat SET tenNhaSX = ?, sdt = ?, quocGia = ?, diaChi = ? WHERE ma = ?";
        try (Connection conn = KetNoiDataBase.layKetNoi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nsx.getTenNhaSX());
            ps.setString(2, nsx.getSdt());
            ps.setString(3, nsx.getQuocGia());
            ps.setString(4, nsx.getDiaChi());
            ps.setString(5, nsx.getMa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật nhà sản xuất: " + e.getMessage());
            return false;
        }
    }

	public boolean xoaNhaSanXuat(String ma) {
        String sql = "UPDATE NhaSanXuat SET trangThai = 0 WHERE ma = ? AND trangThai = 1";
        try (Connection conn = KetNoiDataBase.layKetNoi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ma);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi xóa nhà sản xuất: " + e.getMessage());
            return false;
        }
    }

	public int xoaNhieuNhaSanXuat(List<String> danhSachMa) throws SQLException {
        if (danhSachMa == null || danhSachMa.isEmpty()) {
            return 0;
        }
        
        String sql = "UPDATE NhaSanXuat SET trangThai = 0 WHERE ma = ? AND trangThai = 1";
        int soXoa = 0;
        
        Connection conn = null;
        try {
            conn = KetNoiDataBase.layKetNoi();
            conn.setAutoCommit(false);
            
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (String ma : danhSachMa) {
                    ps.setString(1, ma);
                    soXoa += ps.executeUpdate();
                }
            }
            conn.commit();
            
            JOptionPane.showMessageDialog(null,
                "Đã xóa thành công " + soXoa + " nhà sản xuất!",
                "Thành công",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new SQLException("Lỗi rollback: " + ex.getMessage(), ex);
                }
            }
            throw new SQLException("Lỗi xóa nhiều nhà sản xuất: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    throw new SQLException("Lỗi đóng kết nối: " + e.getMessage(), e);
                }
            }
        }
        return soXoa;
    }

	// ==================== KIỂM TRA TRÙNG LẶP ====================

	public boolean kiemTraMaTonTai(String ma) {
        String sql = "SELECT COUNT(*) FROM NhaSanXuat WHERE ma = ?";
        try (Connection conn = KetNoiDataBase.layKetNoi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ma);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra mã: " + e.getMessage());
        }
        return false;
    }

	public boolean kiemTraTenTonTai(String ten, String maLoaiTru) {
        String sql = "SELECT COUNT(*) FROM NhaSanXuat WHERE LOWER(TRIM(tenNhaSX)) = LOWER(?)";
        if (maLoaiTru != null && !maLoaiTru.trim().isEmpty()) sql += " AND ma != ?";
        
        try (Connection conn = KetNoiDataBase.layKetNoi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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

	public boolean kiemTraSoDienThoaiTonTai(String sdt, String maLoaiTru) {
        String sql = "SELECT COUNT(*) FROM NhaSanXuat WHERE TRIM(sdt) = ?";
        if (maLoaiTru != null && !maLoaiTru.trim().isEmpty()) sql += " AND ma != ?";
        
        try (Connection conn = KetNoiDataBase.layKetNoi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sdt.trim());
            if (maLoaiTru != null && !maLoaiTru.trim().isEmpty()) {
                ps.setString(2, maLoaiTru.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra số điện thoại: " + e.getMessage());
        }
        return false;
    }

	public String taoMaNhaSanXuatTuDong() {
        try {
            int soThuTu = 1;
            String maDayDu;
            do {
                maDayDu = String.format("NSX%07d", soThuTu);
                if (!kiemTraMaTonTai(maDayDu)) {
                    return maDayDu;
                }
                soThuTu++;
            } while (soThuTu <= 9999999);
            throw new SQLException("Vượt quá giới hạn mã nhà sản xuất!");
        } catch (SQLException e) {
            System.err.println("Lỗi tạo mã nhà sản xuất: " + e.getMessage());
            return taoMaNhaSanXuatDuPhong();
        }
    }

	private String taoMaNhaSanXuatDuPhong() {
        long timestamp = System.currentTimeMillis() % 1000000;
        String maDuPhong = String.format("NSX%07d", timestamp);
        while (kiemTraMaTonTai(maDuPhong)) {
            timestamp = (timestamp + 1) % 1000000;
            maDuPhong = String.format("NSX%07d", timestamp);
        }
        return maDuPhong;
    }

	public int demTongSoNhaSanXuat() {
        String sql = "SELECT COUNT(*) FROM NhaSanXuat";
        try (Connection conn = KetNoiDataBase.layKetNoi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi đếm tổng số nhà sản xuất: " + e.getMessage());
        }
        return 0;
    }

	// ==================== HÀM MAP KẾT QUẢ ====================

	private NhaSanXuat mapResultSetToNhaSanXuat(ResultSet rs) throws SQLException {
        NhaSanXuat nsx = new NhaSanXuat();
        nsx.setMa(rs.getString("ma"));
        nsx.setTenNhaSX(rs.getString("tenNhaSX"));
        nsx.setSdt(rs.getString("sdt"));
        nsx.setQuocGia(rs.getString("quocGia"));
        nsx.setDiaChi(rs.getString("diaChi"));
        nsx.setTrangThai(rs.getBoolean("trangThai"));
        return nsx;
    }
}