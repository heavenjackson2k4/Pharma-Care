package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import db.KetNoiDataBase;
import entity.NhanVien;
import entity.TaiKhoan;
import utils.MaHoaMatKhau;

public class TaiKhoanDAO {
    private Connection conn;
    private NhanVienDAO nhanVienDAO = new NhanVienDAO();
    
    public TaiKhoanDAO() {
        this.conn = KetNoiDataBase.layKetNoi();
        if (this.conn == null) {
            KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
            this.conn = ketNoi.ketNoi();
            if (this.conn == null) {
                throw new RuntimeException("Không thể thiết lập kết nối cơ sở dữ liệu");
            }
        }
    }
    
    public List<TaiKhoan> layTatCaTaiKhoan() {
        List<TaiKhoan> dsTaiKhoan = new ArrayList<>();
        // JOIN với bảng NhanVien và kiểm tra daXoa = 0
        String sql = "SELECT tk.* FROM TaiKhoan tk " +
                     "INNER JOIN NhanVien nv ON tk.maNhanVien = nv.ma " +
                     "WHERE nv.trangThai = 1";
        
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                dsTaiKhoan.add(taoTaiKhoanTuResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách tài khoản: " + e.getMessage());
            e.printStackTrace();
        }
        return dsTaiKhoan;
    }

    // Thêm tài khoản mới - MÃ HÓA MẬT KHẨU
    public boolean themTaiKhoan(TaiKhoan tk) throws SQLException {
        String sql = "INSERT INTO TaiKhoan (tenNguoiDung, matKhau, maNhanVien, vaiTro) VALUES (?, ?, ?, ?)";
        
        // Kiểm tra tên người dùng đã tồn tại
        if (kiemTraTenNguoiDungTonTai(tk.getTenNguoiDung())) {
            System.err.println("Tên người dùng đã tồn tại!");
            return false;
        }
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tk.getTenNguoiDung());
            // MÃ HÓA MẬT KHẨU TRƯỚC KHI LƯU
            String matKhauDaMaHoa = MaHoaMatKhau.maHoaMatKhau(tk.getMatKhau());
            ps.setString(2, matKhauDaMaHoa);
            ps.setString(3, tk.getNhanVien().getMa());
            ps.setString(4, tk.getVaiTro());
            
            return ps.executeUpdate() > 0;
        }
    }

    public boolean capNhatTaiKhoan(TaiKhoan tk) {
        // Chỉ cập nhật vai trò, giữ nguyên mã nhân viên và mật khẩu
        String sql = "UPDATE TaiKhoan SET vaiTro = ? WHERE tenNguoiDung = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tk.getVaiTro());
            ps.setString(2, tk.getTenNguoiDung());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật tài khoản: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Xóa tài khoản
    public boolean xoaTaiKhoan(String tenNguoiDung) {
        String sql = "DELETE FROM TaiKhoan WHERE tenNguoiDung = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenNguoiDung);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi xóa tài khoản: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }


    // Tìm kiếm tài khoản (CHỈ TÌM TRONG TÀI KHOẢN CỦA NHÂN VIÊN CHƯA BỊ XÓA)
    public List<TaiKhoan> timKiemTaiKhoan(String tuKhoa) {
        List<TaiKhoan> dsTaiKhoan = new ArrayList<>();
        String sql = "SELECT tk.* FROM TaiKhoan tk " +
                     "INNER JOIN NhanVien nv ON tk.maNhanVien = nv.ma " +
                     "WHERE nv.trangThai = 1 AND (tk.tenNguoiDung LIKE ? OR tk.vaiTro LIKE ? OR nv.hoTen LIKE ?)";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String keyword = "%" + tuKhoa + "%";
            ps.setString(1, keyword);
            ps.setString(2, keyword);
            ps.setString(3, keyword);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    dsTaiKhoan.add(taoTaiKhoanTuResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi tìm kiếm tài khoản: " + e.getMessage());
            e.printStackTrace();
        }
        return dsTaiKhoan;
    }

	// Lấy tài khoản theo vai trò (CHỈ HIỂN THỊ TÀI KHOẢN CỦA NHÂN VIÊN CHƯA BỊ XÓA)
	public List<TaiKhoan> layTaiKhoanTheoVaiTro(String vaiTro) {
	    List<TaiKhoan> dsTaiKhoan = new ArrayList<>();
	    String sql = "SELECT tk.* FROM TaiKhoan tk " +
	                 "INNER JOIN NhanVien nv ON tk.maNhanVien = nv.ma " +
	                 "WHERE nv.trangThai = 0 AND tk.vaiTro = ?";
	    
	    try (PreparedStatement ps = conn.prepareStatement(sql)) {
	        ps.setString(1, vaiTro);
	        try (ResultSet rs = ps.executeQuery()) {
	            while (rs.next()) {
	                dsTaiKhoan.add(taoTaiKhoanTuResultSet(rs));
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("Lỗi lấy tài khoản theo vai trò: " + e.getMessage());
	        e.printStackTrace();
	    }
	    return dsTaiKhoan;
	}
	
	// Lấy tài khoản theo tên người dùng (VẪN CHO PHÉP LẤY KỂ CẢ TÀI KHOẢN CỦA NHÂN VIÊN ĐÃ XÓA - dùng cho các mục đích khác)
	public TaiKhoan layTaiKhoanTheoTen(String tenNguoiDung) {
	    String sql = "SELECT * FROM TaiKhoan WHERE tenNguoiDung = ?";
	    try (PreparedStatement ps = conn.prepareStatement(sql)) {
	        ps.setString(1, tenNguoiDung);
	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	                return taoTaiKhoanTuResultSet(rs);
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("Lỗi lấy tài khoản: " + e.getMessage());
	        e.printStackTrace();
	    }
	    return null;
	}

	public TaiKhoan dangNhap(String tenNguoiDung, String matKhauNhap) {
	    String sql = "SELECT tk.*, " +
	                 "       nv.trangThai as nhanVienTrangThai " +
	                 "FROM TaiKhoan tk " +
	                 "INNER JOIN NhanVien nv ON tk.maNhanVien = nv.ma " +
	                 "WHERE tk.tenNguoiDung = ?";
	    
	    try (PreparedStatement ps = conn.prepareStatement(sql)) {
	        ps.setString(1, tenNguoiDung);
	        
	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	                // Kiểm tra trạng thái nhân viên
	                boolean nhanVienActive = rs.getBoolean("nhanVienTrangThai");
	                if (!nhanVienActive) {
	                    System.out.println("✗ Tài khoản đã bị vô hiệu hóa");
	                    return null;
	                }
	                
	                String matKhauDaMaHoa = rs.getString("matKhau");
	                
	                // Kiểm tra mật khẩu
	                if (MaHoaMatKhau.kiemTraMatKhau(matKhauNhap, matKhauDaMaHoa)) {
	                    // Cập nhật lần đăng nhập cuối
	                    capNhatLanDangNhapCuoi(tenNguoiDung);
	                    
	                    System.out.println("✓ Đăng nhập thành công");
	                    return taoTaiKhoanTuResultSet(rs);
	                } else {
	                    System.out.println("✗ Mật khẩu không khớp");
	                }
	            } else {
	                System.out.println("✗ Không tìm thấy tài khoản");
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("Lỗi đăng nhập: " + e.getMessage());
	        e.printStackTrace();
	    }
	    
	    return null;
	}

	private void capNhatLanDangNhapCuoi(String tenNguoiDung) {
	    String sql = "UPDATE TaiKhoan SET lanDangNhapCuoi = GETDATE() WHERE tenNguoiDung = ?";
	    try (PreparedStatement ps = conn.prepareStatement(sql)) {
	        ps.setString(1, tenNguoiDung);
	        ps.executeUpdate();
	    } catch (SQLException e) {
	        System.err.println("Lỗi cập nhật lần đăng nhập: " + e.getMessage());
	    }
	}

	// Lấy tài khoản theo mã nhân viên (VẪN CHO PHÉP LẤY KỂ CẢ TÀI KHOẢN CỦA NHÂN VIÊN ĐÃ XÓA)
	public TaiKhoan layTaiKhoanTheoMaNhanVien(String maNhanVien) {
	    TaiKhoan tk = null;
	    String sql = "SELECT * FROM TaiKhoan WHERE maNhanVien = ?";
	    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
	        pstmt.setString(1, maNhanVien);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            tk = taoTaiKhoanTuResultSet(rs);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return tk;
	}
	
	// Phương thức kiểm tra nhân viên đã bị xóa mềm chưa
	public boolean kiemTraNhanVienDaXoa(String maNhanVien) {
	    String sql = "SELECT daXoa FROM NhanVien WHERE ma = ?";
	    try (PreparedStatement ps = conn.prepareStatement(sql)) {
	        ps.setString(1, maNhanVien);
	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	                return rs.getBoolean("trangThai");
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("Lỗi kiểm tra trạng thái nhân viên: " + e.getMessage());
	        e.printStackTrace();
	    }
	    return false;
	}

    // Đổi mật khẩu - MÃ HÓA MẬT KHẨU MỚI
    public boolean doiMatKhau(String tenNguoiDung, String matKhauCu, String matKhauMoi) {
        // Kiểm tra mật khẩu cũ
        TaiKhoan tk = dangNhap(tenNguoiDung, matKhauCu);
        if (tk == null) {
            System.err.println("Mật khẩu cũ không đúng!");
            return false;
        }
        
        String sql = "UPDATE TaiKhoan SET matKhau = ? WHERE tenNguoiDung = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // MÃ HÓA MẬT KHẨU MỚI
            String matKhauMoiDaMaHoa = MaHoaMatKhau.maHoaMatKhau(matKhauMoi);
            ps.setString(1, matKhauMoiDaMaHoa);
            ps.setString(2, tenNguoiDung);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi đổi mật khẩu: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Kiểm tra tên người dùng tồn tại
    public boolean kiemTraTenNguoiDungTonTai(String tenNguoiDung) {
        String sql = "SELECT COUNT(*) FROM TaiKhoan WHERE tenNguoiDung = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenNguoiDung);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra tên người dùng: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Tạo đối tượng TaiKhoan từ ResultSet
    private TaiKhoan taoTaiKhoanTuResultSet(ResultSet rs) throws SQLException {
        if (nhanVienDAO == null) {
            throw new SQLException("NhanVienDAO chưa được khởi tạo!");
        }
        
        String tenNguoiDung = rs.getString("tenNguoiDung");
        String matKhau = rs.getString("matKhau"); // Mật khẩu đã mã hóa từ DB
        String maNhanVien = rs.getString("maNhanVien");
        String vaiTro = rs.getString("vaiTro");
       
        // Lấy thông tin nhân viên
        NhanVien nv = nhanVienDAO.layNhanVienTheoMa(maNhanVien);
        if (nv == null) {
            System.err.println("Không tìm thấy nhân viên với mã: " + maNhanVien);
            return new TaiKhoan(tenNguoiDung, matKhau, null, vaiTro);
        }
        
        return new TaiKhoan(tenNguoiDung, matKhau, nv, vaiTro);
    }
    
    /**
     * Tìm tài khoản theo email nhân viên
     */
    public TaiKhoan layTaiKhoanTheoEmail(String email) {
        String sql = "SELECT tk.* FROM TaiKhoan tk " +
                     "INNER JOIN NhanVien nv ON tk.maNhanVien = nv.ma " +
                     "WHERE nv.email = ? AND nv.trangThai = 1";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return taoTaiKhoanTuResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy tài khoản theo email: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Thiết lập mật khẩu mới (không cần mật khẩu cũ)
     */
    public boolean thietLapMatKhauMoi(String tenNguoiDung, String matKhauMoi) {
        String sql = "UPDATE TaiKhoan SET matKhau = ? WHERE tenNguoiDung = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String matKhauMoiDaMaHoa = MaHoaMatKhau.maHoaMatKhau(matKhauMoi);
            ps.setString(1, matKhauMoiDaMaHoa);
            ps.setString(2, tenNguoiDung);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi thiết lập mật khẩu mới: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    public boolean kiemTraNhanVienDaCoTaiKhoan(String maNV) {
    	      String sql = "SELECT COUNT(*) FROM TaiKhoan WHERE maNhanVien = ?";
    	      try (PreparedStatement ps = conn.prepareStatement(sql)) {
    	          ps.setString(1, maNV);
    	          ResultSet rs = ps.executeQuery();
    	          if (rs.next()) {
    	              return rs.getInt(1) > 0;
    	          }
    	      } catch (SQLException e) {
    	          e.printStackTrace();
    	      }
    	     return false;
    	 }
    
    // Đóng kết nối
    public void close() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Lỗi đóng kết nối: " + e.getMessage());
            e.printStackTrace();
        }
    }
}