package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;

import db.KetNoiDataBase;
import entity.ChiTietHoaDon;
import entity.DonThuoc;
import entity.DonViTinh;
import entity.HoaDon;
import entity.KhachHang;
import entity.NhanVien;
import entity.NhomThuoc;
import entity.Thuoc;
import utils.QuyDoiDonViTinh;

public class HoaDonDAO {
	private Connection conn;

	public HoaDonDAO() {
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
			JOptionPane.showMessageDialog(null, "Lỗi khởi tạo HoaDonDAO:\n" + e.getMessage(), "Lỗi khởi tạo",
					JOptionPane.ERROR_MESSAGE);
			throw new RuntimeException("Lỗi khởi tạo HoaDonDAO: " + e.getMessage(), e);
		}
	}

	// Lấy tất cả hóa đơn
	public List<HoaDon> layTatCaHoaDon() {
		String sql = taoSelectCoJoin() + " ORDER BY hd.thoiGianLap DESC";
		return thucThiTruyVanHoaDon(sql, null);
	}

	// Lấy hóa đơn theo mã
	public HoaDon layHoaDonTheoMa(String maHoaDon) {
		String sql = "SELECT h.*, " + "       n.ma AS maNhanVien, n.hoTen AS tenNhanVien, "
				+ "       k.ma AS maKhachHang, k.hoTen AS tenKhachHang " + "FROM HoaDon h "
				+ "LEFT JOIN NhanVien n ON h.maNhanVien = n.ma " + "LEFT JOIN KhachHang k ON h.maKhachHang = k.ma "
				+ "WHERE h.ma = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, maHoaDon);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					HoaDon hd = new HoaDon();

					// ---- thông tin Hóa đơn ----
					hd.setMa(rs.getString("ma"));

					Timestamp ts = rs.getTimestamp("thoiGianLap");
					hd.setThoiGianLap(ts != null ? ts.toLocalDateTime() : null);

					hd.setThueVAT(rs.getDouble("thueVAT"));
					hd.setGiamGia(rs.getDouble("giamGia"));
					hd.setPhuongThucThanhToan(rs.getString("phuongThucThanhToan"));
					hd.setTienKhachTra(rs.getDouble("tienKhachTra"));
					hd.setTrangThai(rs.getString("trangThai"));
					hd.setGhiChu(rs.getString("ghiChu"));

					// giữ lại mã đơn thuốc nếu cần dùng sau
					String maDonThuoc = rs.getString("maDonThuoc");
					if (maDonThuoc != null) {
						entity.DonThuoc dt = new entity.DonThuoc();
						dt.setMaDonThuoc(maDonThuoc); // đúng với entity DonThuoc của bạn
						hd.setDonThuoc(dt);
					}

					// ---- Nhân viên ----
					String maNV = rs.getString("maNhanVien");
					if (maNV != null) {
						entity.NhanVien nv = new entity.NhanVien();
						nv.setMa(maNV);
						nv.setHoTen(rs.getString("tenNhanVien"));
						hd.setNhanVien(nv);
					}

					// ---- Khách hàng ----
					String maKH = rs.getString("maKhachHang");
					if (maKH != null) {
						entity.KhachHang kh = new entity.KhachHang();
						kh.setMa(maKH);
						kh.setHoTen(rs.getString("tenKhachHang"));
						hd.setKhachHang(kh);
					}

					return hd;
				}
			}
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Lỗi khi lấy hóa đơn theo mã: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
		return null;
	}

	// Lấy hóa đơn theo loại bán hàng
	public List<HoaDon> layHoaDonTheoLoaiBanHang(String loaiBanHang) {
		List<HoaDon> danhSach = new ArrayList<>();
		String sql = "SELECT h.*, n.ma AS maNhanVien, n.hoTen AS tenNhanVien, k.ma AS maKhachHang, k.hoTen AS tenKhachHang, d.ma AS maDonThuoc "
				+ "FROM HoaDon h " + "LEFT JOIN NhanVien n ON h.maNhanVien = n.ma "
				+ "LEFT JOIN KhachHang k ON h.maKhachHang = k.ma " + "LEFT JOIN DonThuoc d ON h.maDonThuoc = d.ma "
				+ "WHERE ? = 'Tất cả' OR (? = 'Theo đơn' AND h.maDonThuoc IS NOT NULL) OR (? = 'Không theo đơn' AND h.maDonThuoc IS NULL) "
				+ "ORDER BY h.thoiGianLap DESC";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, loaiBanHang);
			pstmt.setString(2, loaiBanHang);
			pstmt.setString(3, loaiBanHang);
			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					danhSach.add(taoHoaDonTuResultSet(rs));
				}
			}
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Lỗi khi lọc hóa đơn theo loại bán hàng: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
		return danhSach;
	}

	// Lấy doanh thu theo thời gian
	public Map<String, Double> layDoanhThuTheoThoiGian(String loaiThoiGian, String loaiBanHang, String maNhanVien) {
		Map<String, Double> doanhThuMap = new HashMap<>();
		String thoiGianColumn;
		if (loaiThoiGian.equals("Doanh thu theo ngày")) {
			thoiGianColumn = "CONVERT(VARCHAR, h.thoiGianLap, 23)";
		} else if (loaiThoiGian.equals("Doanh thu theo tháng")) {
			thoiGianColumn = "LEFT(CONVERT(VARCHAR, h.thoiGianLap, 23), 7)";
		} else {
			thoiGianColumn = "CAST(YEAR(h.thoiGianLap) AS VARCHAR)";
		}

		String sql = "SELECT " + thoiGianColumn + " AS thoiGian, SUM(h.tienKhachTra) AS tongTien " + "FROM HoaDon h "
				+ "WHERE (? = 'Tất cả' OR (? = 'Theo đơn' AND h.maDonThuoc IS NOT NULL) OR (? = 'Không theo đơn' AND h.maDonThuoc IS NULL)) "
				+ "AND (? = '' OR h.maNhanVien = ?) " + "GROUP BY " + thoiGianColumn;

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, loaiBanHang);
			pstmt.setString(2, loaiBanHang);
			pstmt.setString(3, loaiBanHang);
			pstmt.setString(4, maNhanVien);
			pstmt.setString(5, maNhanVien);
			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					doanhThuMap.put(rs.getString("thoiGian"), rs.getDouble("tongTien"));
				}
			}
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Lỗi khi tính doanh thu theo thời gian: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
		return doanhThuMap;
	}

	// Thêm hóa đơn
	public boolean themHoaDon(HoaDon hd) {
		String sql = "INSERT INTO HoaDon (ma, thoiGianLap, maNhanVien, maKhachHang, maDonThuoc, thueVAT, giamGia, "
				+ "phuongThucThanhToan, tienKhachTra, trangThai, ghiChu) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, hd.getMa());
			pstmt.setTimestamp(2, hd.getThoiGianLap() != null ? Timestamp.valueOf(hd.getThoiGianLap()) : null);
			pstmt.setString(3, hd.getNhanVien() != null ? hd.getNhanVien().getMa() : null);
			pstmt.setString(4, hd.getKhachHang() != null ? hd.getKhachHang().getMa() : null);
			pstmt.setString(5, hd.getDonThuoc() != null ? hd.getDonThuoc().getMaDonThuoc() : null);
			pstmt.setDouble(6, hd.getThueVAT());
			pstmt.setDouble(7, hd.getGiamGia());
			pstmt.setString(8, hd.getPhuongThucThanhToan());
			pstmt.setDouble(9, hd.getTienKhachTra());
			pstmt.setString(10, hd.getTrangThai());
			pstmt.setString(11, hd.getGhiChu());

			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Lỗi khi thêm hóa đơn: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
			return false;
		}
	}

	// Cập nhật hóa đơn
	public boolean capNhatHoaDon(HoaDon hd) {
		String sql = "UPDATE HoaDon SET thoiGianLap = ?, maNhanVien = ?, maKhachHang = ?, maDonThuoc = ?, "
				+ "thueVAT = ?, giamGia = ?, phuongThucThanhToan = ?, tienKhachTra = ?, trangThai = ?, ghiChu = ? "
				+ "WHERE ma = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setTimestamp(1, hd.getThoiGianLap() != null ? Timestamp.valueOf(hd.getThoiGianLap()) : null);
			pstmt.setString(2, hd.getNhanVien() != null ? hd.getNhanVien().getMa() : null);
			pstmt.setString(3, hd.getKhachHang() != null ? hd.getKhachHang().getMa() : null);
			pstmt.setString(4, hd.getDonThuoc() != null ? hd.getDonThuoc().getMaDonThuoc() : null);
			pstmt.setDouble(5, hd.getThueVAT());
			pstmt.setDouble(6, hd.getGiamGia());
			pstmt.setString(7, hd.getPhuongThucThanhToan());
			pstmt.setDouble(8, hd.getTienKhachTra());
			pstmt.setString(9, hd.getTrangThai());
			pstmt.setString(10, hd.getGhiChu());
			pstmt.setString(11, hd.getMa());

			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Lỗi khi cập nhật hóa đơn: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
			return false;
		}
	}

	// Xóa hóa đơn
	public boolean xoaHoaDon(String maHoaDon) {
		String sql = "DELETE FROM HoaDon WHERE ma = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, maHoaDon);
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Lỗi khi xóa hóa đơn: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
			return false;
		}
	}

	// Tạo đối tượng HoaDon từ ResultSet
	private HoaDon taoHoaDonTuResultSet(ResultSet rs) throws SQLException {
		HoaDon hd = new HoaDon();
		hd.setMa(rs.getString("ma"));
		Timestamp timestamp = rs.getTimestamp("thoiGianLap");
		hd.setThoiGianLap(timestamp != null ? timestamp.toLocalDateTime() : null);

		String maNhanVien = rs.getString("maNhanVien");
		if (maNhanVien != null) {
			NhanVien nv = new NhanVien();
			nv.setMa(maNhanVien);
			nv.setHoTen(rs.getString("tenNhanVien"));
			hd.setNhanVien(nv);
		}

		String maKhachHang = rs.getString("maKhachHang");
		if (maKhachHang != null) {
			KhachHang kh = new KhachHang();
			kh.setMa(maKhachHang);
			kh.setHoTen(rs.getString("tenKhachHang"));
			hd.setKhachHang(kh);
		}

		String maDonThuoc = rs.getString("maDonThuoc");
		if (maDonThuoc != null) {
			DonThuoc dt = new DonThuoc();
			dt.setMaDonThuoc(maDonThuoc);
			hd.setDonThuoc(dt);
		}

		hd.setThueVAT(rs.getDouble("thueVAT"));
		hd.setGiamGia(rs.getDouble("giamGia"));
		hd.setPhuongThucThanhToan(rs.getString("phuongThucThanhToan"));
		hd.setTienKhachTra(rs.getDouble("tienKhachTra"));
		hd.setTrangThai(rs.getString("trangThai"));
		hd.setGhiChu(rs.getString("ghiChu"));
		return hd;
	}

	// ======================================================================
	// CÂU SELECT CHUẨN + JOIN (KHÔNG JOIN DonThuoc vì dễ lỗi cột 'ma')
	// ======================================================================
	private String taoSelectCoJoin() {
		return "" + "SELECT " + "   hd.ma                AS hd_ma, " + "   hd.thoiGianLap       AS hd_thoiGianLap, "
				+ "   hd.thueVAT           AS hd_thueVAT, " + "   hd.giamGia           AS hd_giamGia, "
				+ "   hd.phuongThucThanhToan AS hd_phuongThucThanhToan, "
				+ "   hd.tienKhachTra      AS hd_tienKhachTra, " + "   hd.trangThai         AS hd_trangThai, "
				+ "   hd.ghiChu            AS hd_ghiChu, " + "   hd.maDonThuoc        AS hd_maDonThuoc, "
				+ "   nv.ma                AS nv_ma, " + "   nv.hoTen             AS nv_hoTen, "
				+ "   nv.sdt               AS nv_sdt, " + "   kh.ma                AS kh_ma, "
				+ "   kh.hoTen             AS kh_hoTen, " + "   kh.sdt               AS kh_sdt, "
				+ "   kh.gioiTinh          AS kh_gioiTinh, " + "   kh.email             AS kh_email, "
				+ "   kh.diaChi            AS kh_diaChi " + "FROM HoaDon hd "
				+ "LEFT JOIN NhanVien nv ON nv.ma = hd.maNhanVien "
				+ "LEFT JOIN KhachHang kh ON kh.ma = hd.maKhachHang ";
		// Không JOIN DonThuoc nữa (tránh lỗi cột 'ma' không tồn tại)
	}

	// ======================================================================
	// MAP 1 DÒNG KẾT QUẢ -> OBJECT HoaDon (gắn luôn NhanVien, KhachHang)
	// ======================================================================
	private HoaDon mapKetQua(ResultSet rs) throws SQLException {
		HoaDon hoaDon = new HoaDon();

		// --------- HÓA ĐƠN ----------
		hoaDon.setMa(rs.getString("hd_ma"));

		Timestamp ts = rs.getTimestamp("hd_thoiGianLap");
		hoaDon.setThoiGianLap(ts != null ? ts.toLocalDateTime() : null);

		hoaDon.setThueVAT(rs.getDouble("hd_thueVAT"));
		hoaDon.setGiamGia(rs.getDouble("hd_giamGia"));
		hoaDon.setPhuongThucThanhToan(rs.getString("hd_phuongThucThanhToan"));
		hoaDon.setTienKhachTra(rs.getDouble("hd_tienKhachTra"));
		hoaDon.setTrangThai(rs.getString("hd_trangThai"));
		hoaDon.setGhiChu(rs.getString("hd_ghiChu"));

		// Nếu bạn có field trong HoaDon để lưu mã đơn thuốc thì giữ, nếu không thì bỏ
		String maDonThuoc = rs.getString("hd_maDonThuoc");
		if (maDonThuoc != null) {
			DonThuoc dt = new DonThuoc();
			// giả định entity DonThuoc có setMaDonThuoc(String)
			dt.setMaDonThuoc(maDonThuoc);
			hoaDon.setDonThuoc(dt);
		} else {
			hoaDon.setDonThuoc(null);
		}

		// --------- NHÂN VIÊN ----------
		String nvMa = rs.getString("nv_ma");
		if (nvMa != null) {
			NhanVien nv = new NhanVien();
			nv.setMa(nvMa);
			nv.setHoTen(rs.getString("nv_hoTen"));
			nv.setSdt(rs.getString("nv_sdt"));
			hoaDon.setNhanVien(nv);
		} else {
			hoaDon.setNhanVien(null);
		}

		// --------- KHÁCH HÀNG ----------
		String khMa = rs.getString("kh_ma");
		if (khMa != null) {
			KhachHang kh = new KhachHang();
			kh.setMa(khMa);
			kh.setHoTen(rs.getString("kh_hoTen"));
			kh.setSdt(rs.getString("kh_sdt"));
			kh.setGioiTinh(rs.getString("kh_gioiTinh"));
			kh.setEmail(rs.getString("kh_email"));
			kh.setDiaChi(rs.getString("kh_diaChi"));
			hoaDon.setKhachHang(kh);
		} else {
			hoaDon.setKhachHang(null);
		}

		return hoaDon;
	}

	// ======================================================================
	// HÀM THỰC THI CÂU TRUY VẤN CÓ PARAMS (dùng cho tất cả load/tìm kiếm)
	// ======================================================================
	private List<HoaDon> thucThiTruyVanHoaDon(String sql, List<Object> dsThamSo) {
		List<HoaDon> ketQua = new ArrayList<>();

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

	// ======================================================================
	// LẤY DANH SÁCH HÓA ĐƠN (có thể bạn dùng riêng, giữ lại cho tiện)
	// ======================================================================
	public List<HoaDon> layDanhSachHoaDon() {
		String sql = taoSelectCoJoin() + " ORDER BY hd.thoiGianLap DESC";
		return thucThiTruyVanHoaDon(sql, null);
	}

	// ======================================================================
	// TÌM KIẾM NÂNG CAO (từ khóa + trạng thái + khoảng ngày)
	// ======================================================================
	public List<HoaDon> timKiemHoaDon(String tuKhoa, String trangThai, LocalDate ngayTu, LocalDate ngayDen) {
		StringBuilder sql = new StringBuilder(taoSelectCoJoin());
		sql.append(" WHERE 1=1 ");

		List<Object> dsThamSo = new ArrayList<>();

		// ----- Từ khóa: mã HD / tên KH / sđt KH / tên NV -----
		if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
			sql.append(" AND ( hd.ma LIKE ? ").append(" OR kh.hoTen LIKE ? ").append(" OR kh.sdt LIKE ? ")
					.append(" OR nv.hoTen LIKE ? ) ");

			String like = "%" + tuKhoa.trim() + "%";
			dsThamSo.add(like);
			dsThamSo.add(like);
			dsThamSo.add(like);
			dsThamSo.add(like);
		}

		// ----- Trạng thái -----
		if (trangThai != null && !trangThai.trim().isEmpty() && !trangThai.equalsIgnoreCase("Tất cả trạng thái")) {
			sql.append(" AND hd.trangThai = ? ");
			dsThamSo.add(trangThai);
		}

		// ----- Khoảng ngày lập -----
		if (ngayTu != null) {
			sql.append(" AND CAST(hd.thoiGianLap AS DATE) >= ? ");
			dsThamSo.add(java.sql.Date.valueOf(ngayTu));
		}

		if (ngayDen != null) {
			sql.append(" AND CAST(hd.thoiGianLap AS DATE) <= ? ");
			dsThamSo.add(java.sql.Date.valueOf(ngayDen));
		}

		sql.append(" ORDER BY hd.thoiGianLap DESC ");

		return thucThiTruyVanHoaDon(sql.toString(), dsThamSo);
	}

	// ======================================================================
	// TÍNH TỔNG TIỀN HÓA ĐƠN (SUM chiTiet.soLuong * chiTiet.donGia)
	// ======================================================================
	public double tinhTongTienHoaDon(String maHoaDon) {
		String sql = "SELECT SUM(ct.soLuong * ct.donGia) AS tongTien " + "FROM ChiTietHoaDon ct "
				+ "WHERE ct.maHoaDon = ?";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, maHoaDon);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getDouble("tongTien");
				}
			}

		} catch (SQLException e) {
			System.err.println("Lỗi tính tổng tiền hóa đơn: " + e.getMessage());
		}

		return 0.0;
	}

	public List<ChiTietHoaDon> layChiTietHoaDonTheoMa(String maHoaDon) {
		List<ChiTietHoaDon> ds = new ArrayList<>();

		String sql = "SELECT " + "   ct.maHoaDon        AS maHoaDon, " + "   ct.maThuoc         AS maThuoc, "
				+ "   ct.lieuDung        AS lieuDung, " + "   ct.soLuong         AS soLuong, "
				+ "   ct.donGia          AS donGia, " + "   t.tenThuoc         AS tenThuoc, "
				+ "   dvt.tenDonViTinh   AS tenDonViTinh, " + "   dvt.tyLeQuyDoi     AS tyLeQuyDoi "
				+ "FROM ChiTietHoaDon ct " + "JOIN Thuoc t ON t.ma = ct.maThuoc "
				+ "JOIN DonViTinh dvt ON dvt.ma = t.maDonViTinh " + // lấy ĐVT hiện tại của thuốc
				"WHERE ct.maHoaDon = ?";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, maHoaDon);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					ChiTietHoaDon ct = new ChiTietHoaDon();

					// set Hóa đơn (chỉ cần mã)
					HoaDon hd = new HoaDon();
					hd.setMa(rs.getString("maHoaDon"));
					ct.setHoaDon(hd);

					// set Thuốc
					Thuoc thuoc = new Thuoc();
					thuoc.setMa(rs.getString("maThuoc"));
					thuoc.setTenThuoc(rs.getString("tenThuoc"));

					// gán đơn vị tính cho thuốc
					DonViTinh dvt = new DonViTinh(null, // ma không cần thiết hiển thị, có thể rs.getString("ma") nếu
														// muốn
							rs.getString("tenDonViTinh"), rs.getInt("tyLeQuyDoi"));
					thuoc.setDonViTinh(dvt);

					ct.setThuoc(thuoc);

					// Liều dùng
					ct.setLieuDung(rs.getString("lieuDung"));

					// SL & Đơn giá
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
	 * Tổng thành tiền CHƯA VAT, CHƯA giảm giá: sum(soLuong * donGia) theo mã hóa
	 * đơn
	 */
	public double tinhTongThanhTienChuaThue(String maHoaDon) {
		String sql = "SELECT SUM(ct.soLuong * ct.donGia) AS tongThanhTien " + "FROM ChiTietHoaDon ct "
				+ "WHERE ct.maHoaDon = ?";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, maHoaDon);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getDouble("tongThanhTien");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return 0.0;
	}

	/**
	 * Lấy danh sách khách hàng
	 */
	public List<KhachHang> layDanhSachKhachHang() {
		List<KhachHang> danhSach = new ArrayList<>();
		String sql = "SELECT * FROM KhachHang ORDER BY hoTen ASC";

		try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				danhSach.add(taoKhachHangTuResultSet(rs));
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy danh sách khách hàng: " + e.getMessage());
		}

		return danhSach;
	}

	/**
	 * Lấy danh sách đơn vị tính
	 */
	public List<DonViTinh> layDanhSachDonViTinh() {
		List<DonViTinh> danhSach = new ArrayList<>();
		String sql = "SELECT * FROM DonViTinh ORDER BY tyLeQuyDoi ASC";

		try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				danhSach.add(taoDonViTinhTuResultSet(rs));
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy danh sách ĐVT: " + e.getMessage());
		}

		return danhSach;
	}

	/**
	 * Tìm kiếm thuốc theo từ khóa (mã, tên, số lô)
	 */
	public List<Thuoc> timKiemThuoc(String tuKhoa) {
		List<Thuoc> danhSach = new ArrayList<>();

		// ✅ THÊM JOIN NhomThuoc
		String sql = "SELECT TOP 10 " + "t.*, " + "nt.ma AS maNhomThuoc, " + "nt.tenNhomThuoc AS tenNhomThuoc "
				+ "FROM Thuoc t " + "LEFT JOIN NhomThuoc nt ON t.maNhomThuoc = nt.ma "
				+ "WHERE (t.ma LIKE ? OR t.tenThuoc LIKE ? OR t.soLo LIKE ?) " + "AND t.soLuong > 0 "
				+ "ORDER BY t.tenThuoc ASC";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			String pattern = "%" + tuKhoa + "%";
			pstmt.setString(1, pattern);
			pstmt.setString(2, pattern);
			pstmt.setString(3, pattern);

			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					Thuoc thuoc = taoThuocTuResultSet(rs);

					// SET NhomThuoc
					String maNhomThuoc = rs.getString("maNhomThuoc");
					if (maNhomThuoc != null) {
						NhomThuoc nhomThuoc = new entity.NhomThuoc();
						nhomThuoc.setMa(maNhomThuoc);
						nhomThuoc.setTenNhomThuoc(rs.getString("tenNhomThuoc"));
						thuoc.setNhomThuoc(nhomThuoc);
					}

					danhSach.add(thuoc);
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi tìm kiếm thuốc: " + e.getMessage());
		}

		return danhSach;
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

	/**
	 * Lấy thuốc theo mã
	 */
	public Thuoc layThuocTheoMa(String maThuoc) {
	    String sql = "SELECT t.*, " +
	                 "       nt.ma AS maNhomThuoc, " +
	                 "       nt.tenNhomThuoc AS tenNhomThuoc " +
	                 "FROM Thuoc t " +
	                 "LEFT JOIN NhomThuoc nt ON t.maNhomThuoc = nt.ma " +
	                 "WHERE t.ma = ?";

	    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
	        pstmt.setString(1, maThuoc);

	        try (ResultSet rs = pstmt.executeQuery()) {
	            if (rs.next()) {
	                Thuoc thuoc = taoThuocTuResultSet(rs);
	                
	                String maNhomThuoc = rs.getString("maNhomThuoc");
	                if (maNhomThuoc != null) {
	                    NhomThuoc nhomThuoc = new NhomThuoc();
	                    nhomThuoc.setMa(maNhomThuoc);
	                    nhomThuoc.setTenNhomThuoc(rs.getString("tenNhomThuoc"));
	                    thuoc.setNhomThuoc(nhomThuoc);
	                    
	                    System.out.println("✓ Đã load nhóm thuốc: " + maNhomThuoc + " cho " + thuoc.getTenThuoc());
	                }
	                
	                return thuoc;
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("Lỗi lấy thuốc: " + e.getMessage());
	    }

	    return null;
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
	 * Tạo mã hóa đơn tự động an toàn
	 */
	public String taoMaHoaDonTuDongAnToan() {
		String sql = "SELECT MAX(CAST(SUBSTRING(ma, 3, LEN(ma)) AS INT)) AS maxNumber " + "FROM HoaDon "
				+ "WHERE ma LIKE 'HD%' AND ISNUMERIC(SUBSTRING(ma, 3, LEN(ma))) = 1";

		try (PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {

			if (rs.next()) {
				int maxNumber = rs.getInt("maxNumber");

				// Nếu có mã hóa đơn trong DB
				if (maxNumber > 0) {
					String maMoi = String.format("HD%08d", maxNumber + 1);
					System.out.println(
							"✓ Tạo mã hóa đơn: " + maMoi + " (từ mã cuối: HD" + String.format("%08d", maxNumber) + ")");
					return maMoi;
				}
			}

			// Nếu chưa có hóa đơn nào
			System.out.println("✓ Tạo mã hóa đơn đầu tiên: HD00000001");
			return "HD00000001";

		} catch (SQLException e) {
			System.err.println("Lỗi tạo mã hóa đơn: " + e.getMessage());
			e.printStackTrace();
			return taoMaDuPhong();
		}
	}

	/**
	 * Tạo mã dự phòng khi có lỗi (dựa trên timestamp)
	 */
	private String taoMaDuPhong() {
		long timestamp = System.currentTimeMillis() % 100000000;
		String maDuPhong = String.format("HD%08d", timestamp);
		System.out.println("⚠ Sử dụng mã dự phòng: " + maDuPhong);
		return maDuPhong;
	}

	public boolean themHoaDonVaChiTietCoQuyDoi(HoaDon hoaDon, List<ChiTietHoaDon> danhSachChiTiet) {

		try {
			conn.setAutoCommit(false);

			// 1. Thêm hóa đơn
			if (!themHoaDon(hoaDon)) {
				conn.rollback();
				return false;
			}

			// 2. Thêm chi tiết và cập nhật tồn kho
			for (ChiTietHoaDon chiTiet : danhSachChiTiet) {
				// Thêm chi tiết
				if (!themChiTietHoaDon(chiTiet)) {
					conn.rollback();
					return false;
				}

				// Cập nhật tồn kho theo đơn vị cơ sở (TRỪ tồn kho)
				if (!capNhatTonKho(chiTiet)) {
					conn.rollback();
					return false;
				}
			}

			conn.commit();
			System.out.println("✓ Lưu hóa đơn thành công: " + hoaDon.getMa());
			return true;

		} catch (SQLException e) {
			try {
				conn.rollback();
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
			System.err.println("Lỗi lưu hóa đơn: " + e.getMessage());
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
	 * Thêm chi tiết hóa đơn
	 */
	private boolean themChiTietHoaDon(ChiTietHoaDon chiTiet) throws SQLException {
		String sql = "INSERT INTO ChiTietHoaDon (maHoaDon, maThuoc, "
				+ "lieuDung, soLuong, donGia) VALUES (?, ?, ?, ?, ?)";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, chiTiet.getHoaDon().getMa());
			pstmt.setString(2, chiTiet.getThuoc().getMa());
			pstmt.setString(3, chiTiet.getLieuDung());

			// LẤY ĐVT TỪ THUỐC
			String maDonViTinh = chiTiet.getThuoc().getDonViTinh() != null ? chiTiet.getThuoc().getDonViTinh().getMa()
					: null;

			pstmt.setInt(4, chiTiet.getSoLuong());
			pstmt.setDouble(5, chiTiet.getDonGia());

			return pstmt.executeUpdate() > 0;
		}
	}

	private boolean capNhatTonKho(ChiTietHoaDon chiTiet) throws SQLException {
		// LẤY ĐVT TỪ THUỐC
		DonViTinh donViBan = chiTiet.getThuoc().getDonViTinh();

		if (donViBan == null) {
			System.err.println("⚠ Thuốc không có thông tin đơn vị tính: " + chiTiet.getThuoc().getMa());
			return false;
		}

		int soLuongCoSo = QuyDoiDonViTinh.quyDoiVeDonViCoSo(chiTiet.getSoLuong(), donViBan);

		// TRỪ tồn kho
		String sql = "UPDATE Thuoc SET soLuong = soLuong - ? WHERE ma = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, soLuongCoSo);
			pstmt.setString(2, chiTiet.getThuoc().getMa());

			boolean ketQua = pstmt.executeUpdate() > 0;

			if (ketQua) {
				System.out.println(String.format("✓ Cập nhật tồn: %s -%d %s (= -%d đơn vị cơ sở)",
						chiTiet.getThuoc().getMa(), chiTiet.getSoLuong(), donViBan.getTenDonViTinh(), soLuongCoSo));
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

		java.sql.Date hanSuDung = rs.getDate("hanSuDung");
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

	private DonViTinh taoDonViTinhTuResultSet(ResultSet rs) throws SQLException {
		return new DonViTinh(rs.getString("ma"), rs.getString("tenDonViTinh"), rs.getInt("tyLeQuyDoi"));
	}

	public List<KhachHang> timKiemKhachHang(String tuKhoa) {
		List<KhachHang> danhSach = new ArrayList<>();

		// Chuẩn hóa từ khóa
		tuKhoa = tuKhoa.trim().toLowerCase();

		// Loại bỏ khách vãng lai khỏi kết quả tìm kiếm
		String sql = "SELECT TOP 10 * FROM KhachHang " + "WHERE ma != 'KH00000000' " + "AND (LOWER(hoTen) LIKE ? "
				+ "OR LOWER(ma) LIKE ? " + "OR sdt LIKE ?) " + "ORDER BY hoTen";
		try (PreparedStatement pst = conn.prepareStatement(sql)) {
			String pattern = "%" + tuKhoa + "%";
			pst.setString(1, pattern);
			pst.setString(2, pattern);
			pst.setString(3, pattern);

			ResultSet rs = pst.executeQuery();

			while (rs.next()) {
				KhachHang kh = new KhachHang();
				kh.setMa(rs.getString("ma"));
				kh.setHoTen(rs.getString("hoTen"));
				kh.setSdt(rs.getString("sdt"));
				kh.setDiemTichLuy(rs.getInt("diemTichLuy"));
				// ... set các field khác

				danhSach.add(kh);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return danhSach;
	}

	/**
	 * Cập nhật điểm tích lũy của khách hàng
	 */
	public boolean capNhatDiemTichLuy(String maKhachHang, int diemMoi) {
		String sql = "UPDATE KhachHang SET diemTichLuy = ? WHERE ma = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, diemMoi);
			pstmt.setString(2, maKhachHang);

			boolean ketQua = pstmt.executeUpdate() > 0;
			if (ketQua) {
				System.out.println(String.format("✓ Cập nhật điểm tích lũy: %s → %d điểm", maKhachHang, diemMoi));
			}
			return ketQua;
		} catch (SQLException e) {
			System.err.println("Lỗi cập nhật điểm tích lũy: " + e.getMessage());
			return false;
		}
	}

	/**
	 * Cộng điểm tích lũy cho khách hàng Quy tắc MỚI: Cứ mỗi 1,000 VNĐ = 1 điểm
	 */
	public boolean congDiemTichLuy(String maKhachHang, double tongTienHoaDon) {
		if (maKhachHang == null || maKhachHang.equals("KH00000000")) {
			return true; // Khách vãng lai không tích điểm
		}

		// Tính điểm: 1,000 VNĐ = 1 điểm
		int diemCong = (int) (tongTienHoaDon / 1000);

		if (diemCong <= 0) {
			return true; // Không đủ điều kiện tích điểm
		}

		String sql = "UPDATE KhachHang SET diemTichLuy = diemTichLuy + ? WHERE ma = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, diemCong);
			pstmt.setString(2, maKhachHang);

			boolean ketQua = pstmt.executeUpdate() > 0;
			if (ketQua) {
				System.out.println(String.format("✓ Cộng điểm tích lũy: %s + %d điểm (từ %s VNĐ)", maKhachHang,
						diemCong, dinhDangTien(tongTienHoaDon)));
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

	// Đóng kết nối
	public void dongKetNoi() {
		if (conn != null) {
			try {
				conn.close();
				System.out.println("Đã đóng kết nối HoaDonDAO.");
			} catch (SQLException e) {
				JOptionPane.showMessageDialog(null, "Lỗi khi đóng kết nối: " + e.getMessage(), "Lỗi",
						JOptionPane.ERROR_MESSAGE);
				e.printStackTrace();
			}
		}
	}
}
