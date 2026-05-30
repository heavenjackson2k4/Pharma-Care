package dao;

import entity.*;
import db.KetNoiDataBase;
import java.sql.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GhiNhanNoDAO {
	private Connection conn;

	public GhiNhanNoDAO() {
		this.conn = KetNoiDataBase.layKetNoi();
		if (this.conn == null) {
			KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
			this.conn = ketNoi.ketNoi();
			if (this.conn == null) {
				throw new RuntimeException("Không thể thiết lập kết nối CSDL");
			}
		}
	}
	
	public String layTenNhanVienTheoMa(String maNhanVien) {
	    String sql = "SELECT hoTen FROM NhanVien WHERE ma = ?";
	    
	    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
	        pstmt.setString(1, maNhanVien);
	        
	        try (ResultSet rs = pstmt.executeQuery()) {
	            if (rs.next()) {
	                return rs.getString("hoTen");
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("Lỗi lấy tên nhân viên: " + e.getMessage());
	    }
	    
	    return "";
	}

	public DonViTinh layDonViTinhTheoMaThuoc(String maThuoc) {
	    String sql = "SELECT dvt.* FROM DonViTinh dvt " +
	                 "INNER JOIN Thuoc t ON t.maDonViTinhCoSo = dvt.ma " +
	                 "WHERE t.ma = ?";
	    
	    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
	        pstmt.setString(1, maThuoc);
	        
	        try (ResultSet rs = pstmt.executeQuery()) {
	            if (rs.next()) {
	                DonViTinh dvt = new DonViTinh();
	                dvt.setMa(rs.getString("ma"));
	                dvt.setTenDonViTinh(rs.getString("tenDonViTinh"));
	                return dvt;
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("Lỗi lấy đơn vị tính: " + e.getMessage());
	    }
	    
	    return null;
	}
	
	public List<ChiTietPhieuNhap> layDanhSachChiTietPhieuNhap(String maPhieuNhap) {
	    List<ChiTietPhieuNhap> danhSach = new ArrayList<>();
	    
	    String sql = "SELECT ct.*, " +
	                 "       t.tenThuoc, t.soLo, t.hanSuDung, " +
	                 "       dvt.tenDonViTinh " +
	                 "FROM ChiTietPhieuNhap ct " +
	                 "INNER JOIN Thuoc t ON ct.maThuoc = t.ma " +
	                 "LEFT JOIN DonViTinh dvt ON t.maDonViTinh = dvt.ma " +
	                 "WHERE ct.maPhieuNhap = ? " +
	                 "ORDER BY ct.maThuoc";
	    
	    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
	        pstmt.setString(1, maPhieuNhap);
	        
	        try (ResultSet rs = pstmt.executeQuery()) {
	            while (rs.next()) {
	                ChiTietPhieuNhap chiTiet = new ChiTietPhieuNhap();
	                
	                // Set phiếu nhập
	                PhieuNhap phieuNhap = new PhieuNhap();
	                phieuNhap.setMa(maPhieuNhap);
	                chiTiet.setPhieuNhap(phieuNhap);
	                
	                // Set thuốc
	                Thuoc thuoc = new Thuoc();
	                thuoc.setMa(rs.getString("maThuoc"));
	                thuoc.setTenThuoc(rs.getString("tenThuoc"));
	                thuoc.setSoLo(rs.getString("soLo"));
	                
	                Date hanSuDung = rs.getDate("hanSuDung");
	                if (hanSuDung != null) {
	                    thuoc.setHanSuDung(hanSuDung.toLocalDate());
	                }
	                
	                // Set đơn vị tính
	                String tenDVT = rs.getString("tenDonViTinh");
	                if (tenDVT != null) {
	                    DonViTinh dvt = new DonViTinh();
	                    dvt.setTenDonViTinh(tenDVT);
	                    thuoc.setDonViTinh(dvt);
	                }
	                
	                chiTiet.setThuoc(thuoc);
	                
	                // Set số lượng và đơn giá
	                chiTiet.setSoLuong(rs.getInt("soLuong"));
	                chiTiet.setDonGia(rs.getDouble("donGia"));
	                
	                danhSach.add(chiTiet);
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("Lỗi lấy chi tiết phiếu nhập: " + e.getMessage());
	        e.printStackTrace();
	    }
	    
	    return danhSach;
	}
	
	public PhieuNhap layPhieuNhapDayDu(String maPhieuNhap) {
	    String sql = "SELECT pn.*, " +
	                 "       ncc.tenNCC, ncc.sdt, ncc.diaChi, ncc.email, " +
	                 "       nv.hoTen " +
	                 "FROM PhieuNhap pn " +
	                 "INNER JOIN NhaCungCap ncc ON pn.maNhaCungCap = ncc.ma " +
	                 "LEFT JOIN NhanVien nv ON pn.maNhanVien = nv.ma " +
	                 "WHERE pn.ma = ?";
	    
	    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
	        pstmt.setString(1, maPhieuNhap);
	        
	        try (ResultSet rs = pstmt.executeQuery()) {
	            if (rs.next()) {
	                PhieuNhap phieuNhap = new PhieuNhap();
	                phieuNhap.setMa(rs.getString("ma"));
	                
	                Timestamp timestamp = rs.getTimestamp("thoiGianLap");
	                if (timestamp != null) {
	                    phieuNhap.setThoiGianLap(timestamp.toLocalDateTime());
	                }
	                
	                // Nhân viên
	                NhanVien nhanVien = new NhanVien();
	                nhanVien.setMa(rs.getString("maNhanVien"));
	                nhanVien.setHoTen(rs.getString("hoTen"));
	                phieuNhap.setNhanVien(nhanVien);
	                
	                // Nhà cung cấp
	                NhaCungCap nhaCungCap = new NhaCungCap();
	                nhaCungCap.setMa(rs.getString("maNhaCungCap"));
	                nhaCungCap.setTenNCC(rs.getString("tenNCC"));
	                nhaCungCap.setSdt(rs.getString("sdt"));
	                nhaCungCap.setDiaChi(rs.getString("diaChi"));
	                nhaCungCap.setEmail(rs.getString("email"));
	                phieuNhap.setNhaCungCap(nhaCungCap);
	                
	                phieuNhap.setThueVAT(rs.getDouble("thueVAT"));
	                phieuNhap.setChietKhau(rs.getDouble("chietKhau"));
	                phieuNhap.setPhuongThucThanhToan(rs.getString("phuongThucThanhToan"));
	                phieuNhap.setTienDaTra(rs.getDouble("tienDaTra"));
	                phieuNhap.setGhiChu(rs.getString("ghiChu"));
	                
	                return phieuNhap;
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("Lỗi lấy phiếu nhập đầy đủ: " + e.getMessage());
	        e.printStackTrace();
	    }
	    
	    return null;
	}
	
	// ==================== TÌM KIẾM PHIẾU NHẬP ====================

	// Tìm kiếm phiếu nhập và sắp xếp: Chưa thanh toán đủ lên trên, đã thanh toán đủ xuống dưới.
	public List<PhieuNhap> timKiemPhieuNhap(String tuKhoa, LocalDateTime tuNgay, LocalDateTime denNgay) {
		List<PhieuNhap> danhSach = new ArrayList<>();

		StringBuilder sql = new StringBuilder("SELECT pn.*, ncc.tenNCC " + "FROM PhieuNhap pn "
				+ "INNER JOIN NhaCungCap ncc ON pn.maNhaCungCap = ncc.ma " + "WHERE 1=1 ");

		// Lọc theo từ khóa
		if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
			sql.append("AND (pn.ma LIKE ? OR ncc.tenNCC LIKE ? OR ncc.ma LIKE ?) ");
		}

		// Lọc theo thời gian
		if (tuNgay != null) {
			sql.append("AND pn.thoiGianLap >= ? ");
		}

		if (denNgay != null) {
			sql.append("AND pn.thoiGianLap <= ? ");
		}

		// Sắp xếp: Tính toán nợ trong query và sắp xếp (còn nợ lên trước)
		sql.append(
				"ORDER BY CASE WHEN (SELECT SUM(ct.soLuong * ct.donGia) FROM ChiTietPhieuNhap ct WHERE ct.maPhieuNhap = pn.ma) + pn.thueVAT - pn.chietKhau - pn.tienDaTra > 0 THEN 0 ELSE 1 END, pn.thoiGianLap DESC");

		try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
			int paramIndex = 1;

			if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
				String pattern = "%" + tuKhoa + "%";
				pstmt.setString(paramIndex++, pattern);
				pstmt.setString(paramIndex++, pattern);
				pstmt.setString(paramIndex++, pattern);
			}

			if (tuNgay != null) {
				pstmt.setTimestamp(paramIndex++, Timestamp.valueOf(tuNgay));
			}

			if (denNgay != null) {
				pstmt.setTimestamp(paramIndex++, Timestamp.valueOf(denNgay));
			}

			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					PhieuNhap phieu = taoPhieuNhapTuResultSet(rs);
					danhSach.add(phieu);
				}
			}

		} catch (SQLException e) {
			System.err.println("Lỗi tìm kiếm phiếu nhập: " + e.getMessage());
			e.printStackTrace();
		}

		return danhSach;
	}

	public PhieuNhap layPhieuNhapTheoMa(String maPhieuNhap) {
		String sql = "SELECT pn.*, ncc.tenNCC, ncc.sdt, ncc.diaChi " + "FROM PhieuNhap pn "
				+ "INNER JOIN NhaCungCap ncc ON pn.maNhaCungCap = ncc.ma " + "WHERE pn.ma = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, maPhieuNhap);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return taoPhieuNhapTuResultSet(rs);
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy phiếu nhập: " + e.getMessage());
		}

		return null;
	}

	public double tinhTongTienPhieuNhap(String maPhieuNhap) {
		String sql = "SELECT SUM(soLuong * donGia) as tongTien " + "FROM ChiTietPhieuNhap " + "WHERE maPhieuNhap = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, maPhieuNhap);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return rs.getDouble("tongTien");
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi tính tổng tiền: " + e.getMessage());
		}

		return 0;
	}
	
	public List<Object[]> layChiTietPhieuNhap(String maPhieuNhap) {
	    List<Object[]> danhSach = new ArrayList<>();
	    
	    String sql = "SELECT ct.*, t.tenThuoc, t.soLo, t.hanSuDung " +
	                 "FROM ChiTietPhieuNhap ct " +
	                 "INNER JOIN Thuoc t ON ct.maThuoc = t.ma " +
	                 "WHERE ct.maPhieuNhap = ? " +
	                 "ORDER BY ct.maThuoc";
	    
	    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
	        pstmt.setString(1, maPhieuNhap);
	        
	        try (ResultSet rs = pstmt.executeQuery()) {
	            int stt = 1;
	            DecimalFormat df = new DecimalFormat("#,###");
	            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
	            
	            while (rs.next()) {
	                int soLuong = rs.getInt("soLuong");
	                double donGia = rs.getDouble("donGia");
	                double thanhTien = soLuong * donGia;
	                
	                // Xử lý hạn sử dụng
	                String hanSuDungStr = "";
	                Date hanSuDung = rs.getDate("hanSuDung");
	                if (hanSuDung != null) {
	                    hanSuDungStr = sdf.format(hanSuDung);
	                }
	                
	                Object[] hang = {
	                    stt++,
	                    rs.getString("maThuoc"),
	                    rs.getString("tenThuoc"),
	                    rs.getString("soLo") != null ? rs.getString("soLo") : "",
	                    hanSuDungStr,
	                    soLuong,
	                    df.format(donGia),
	                    df.format(thanhTien)
	                };
	                
	                danhSach.add(hang);
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("Lỗi lấy chi tiết phiếu: " + e.getMessage());
	        e.printStackTrace();
	    }
	    
	    return danhSach;
	}

	// ==================== CẬP NHẬT THANH TOÁN ====================
	public boolean capNhatThanhToan(String maPhieuNhap, double soTienThanhToan, String phuongThucThanhToan,
			String ghiChu) {
		try {
			conn.setAutoCommit(false);

			// 1. Lấy thông tin phiếu nhập hiện tại
			PhieuNhap phieuNhap = layPhieuNhapTheoMa(maPhieuNhap);
			if (phieuNhap == null) {
				conn.rollback();
				return false;
			}

			// 2. Tính số tiền mới
			double tienDaTraCu = phieuNhap.getTienDaTra();
			double tienDaTraMoi = tienDaTraCu + soTienThanhToan;

			// 3. Tính tổng tiền phiếu nhập (bao gồm VAT, trừ chiết khấu)
			double tongTienThuoc = tinhTongTienPhieuNhap(maPhieuNhap);
			double tongTien = tongTienThuoc + phieuNhap.getThueVAT() - phieuNhap.getChietKhau();

			// 4. Xác định trạng thái thanh toán (chỉ để log, không lưu vào DB)
			String trangThaiThanhToan = tienDaTraMoi >= tongTien ? "ĐÃ THANH TOÁN HẾT" : "CHƯA THANH TOÁN HẾT";

			// 5. Cập nhật phiếu nhập (không cập nhật trường trangThai nữa)
			String sql = "UPDATE PhieuNhap " + "SET tienDaTra = ?, " + "    phuongThucThanhToan = ?, "
					+ "    ghiChu = ? " + "WHERE ma = ?";

			try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
				pstmt.setDouble(1, tienDaTraMoi);
				pstmt.setString(2, phuongThucThanhToan);
				pstmt.setString(3, ghiChu);
				pstmt.setString(4, maPhieuNhap);

				int rowsAffected = pstmt.executeUpdate();

				if (rowsAffected > 0) {
					conn.commit();
					System.out.println(String.format("✓ Cập nhật thanh toán thành công: %s - %s (Đã trả: %.0f/%.0f)",
							maPhieuNhap, trangThaiThanhToan, tienDaTraMoi, tongTien));
					return true;
				} else {
					conn.rollback();
					return false;
				}
			}

		} catch (SQLException e) {
			try {
				conn.rollback();
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
			System.err.println("Lỗi cập nhật thanh toán: " + e.getMessage());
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

	// ==================== THỐNG KÊ ====================
	public double layTongNoTatCaNCC() {
		String sql = "SELECT SUM(calc.tongTien - pn.tienDaTra) as tongNo " + "FROM PhieuNhap pn " + "CROSS APPLY ( "
				+ "    SELECT SUM(ct.soLuong * ct.donGia) + pn.thueVAT - pn.chietKhau as tongTien "
				+ "    FROM ChiTietPhieuNhap ct " + "    WHERE ct.maPhieuNhap = pn.ma " + ") AS calc "
				+ "WHERE calc.tongTien - pn.tienDaTra > 0";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return rs.getDouble("tongNo");
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy tổng nợ: " + e.getMessage());
		}

		return 0;
	}

	public int demSoPhieuChuaThanhToan(String maNCC) {
	    String sql = "SELECT COUNT(*) as soPhieu " +
	                 "FROM PhieuNhap pn " +
	                 "CROSS APPLY ( " +
	                 "    SELECT SUM(ct.soLuong * ct.donGia) + pn.thueVAT - pn.chietKhau as tongTien " +
	                 "    FROM ChiTietPhieuNhap ct " +
	                 "    WHERE ct.maPhieuNhap = pn.ma " +
	                 ") AS calc " +
	                 "WHERE pn.maNhaCungCap = ? AND calc.tongTien - pn.tienDaTra > 0";
	    
	    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
	        pstmt.setString(1, maNCC);
	        
	        try (ResultSet rs = pstmt.executeQuery()) {
	            if (rs.next()) {
	                return rs.getInt("soPhieu");
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("Lỗi đếm số phiếu: " + e.getMessage());
	    }
	    
	    return 0;
	}

	// ==================== TẠO OBJECT TỪ RESULTSET ====================
	private PhieuNhap taoPhieuNhapTuResultSet(ResultSet rs) throws SQLException {
		PhieuNhap phieuNhap = new PhieuNhap();
		phieuNhap.setMa(rs.getString("ma"));

		Timestamp timestamp = rs.getTimestamp("thoiGianLap");
		if (timestamp != null) {
			phieuNhap.setThoiGianLap(timestamp.toLocalDateTime());
		}

		// Nhân viên
		NhanVien nhanVien = new NhanVien();
		nhanVien.setMa(rs.getString("maNhanVien"));
		phieuNhap.setNhanVien(nhanVien);

		// Nhà cung cấp
		NhaCungCap nhaCungCap = new NhaCungCap();
		nhaCungCap.setMa(rs.getString("maNhaCungCap"));
		try {
			nhaCungCap.setTenNCC(rs.getString("tenNCC"));
		} catch (SQLException e) {
			// Column không tồn tại trong query
		}
		phieuNhap.setNhaCungCap(nhaCungCap);

		phieuNhap.setThueVAT(rs.getDouble("thueVAT"));
		phieuNhap.setChietKhau(rs.getDouble("chietKhau"));
		phieuNhap.setPhuongThucThanhToan(rs.getString("phuongThucThanhToan"));
		phieuNhap.setTienDaTra(rs.getDouble("tienDaTra"));
		phieuNhap.setGhiChu(rs.getString("ghiChu"));

		return phieuNhap;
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