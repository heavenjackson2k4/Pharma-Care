package dao;

import db.KetNoiDataBase;
import entity.Thuoc;
import entity.ViTriKe;
import entity.NhomThuoc;
import entity.NhaSanXuat;
import entity.DonViTinh;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ThuocDAO {
	private Connection conn;

	public ThuocDAO() {
		this.conn = KetNoiDataBase.layKetNoi();
		if (this.conn == null) {
			KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
			this.conn = ketNoi.ketNoi();
			if (this.conn == null) {
				throw new RuntimeException("Không thể thiết lập kết nối cơ sở dữ liệu");
			}
		}
	}

	// ============== Phương thức tạo mã tự động ==============
	public String taoMaThuocTuDong() throws SQLException {
		// Bắt đầu kiểm tra từ TH00000001
		for (int i = 1; i <= 99999999; i++) {
			String maThuoc = String.format("TH%08d", i);

			// Kiểm tra mã này đã tồn tại chưa
			if (!kiemTraMaTonTai(maThuoc)) {
				return maThuoc; // Tìm thấy mã khả dụng đầu tiên
			}
		}

		// Nếu tất cả mã từ TH00000001 đến TH99999999 đều đã tồn tại
		throw new SQLException("Không tìm thấy mã thuốc khả dụng! Đã hết dải mã.");
	}

	public boolean kiemTraMaTonTai(String ma) throws SQLException {
		String sql = "SELECT COUNT(*) FROM Thuoc WHERE ma = ?";
		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, ma);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1) > 0;
				}
			}
		}
		return false;
	}

	public boolean kiemTraTenTonTai(String tenThuoc, String maLoaiTru) {
		String sql = "SELECT COUNT(*) FROM Thuoc WHERE LOWER(TRIM(tenThuoc)) = LOWER(?)";
		if (maLoaiTru != null && !maLoaiTru.trim().isEmpty())
			sql += " AND ma != ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, tenThuoc.trim());
			if (maLoaiTru != null && !maLoaiTru.trim().isEmpty())
				ps.setString(2, maLoaiTru.trim());
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1) > 0;
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi kiểm tra tên tồn tại: " + e.getMessage());
		}
		return false;
	}

	// ============== CONSOLIDATED: Lấy thuốc với điều kiện trạng thái
	// ==============
	private String getBaseSelectJoin(boolean includeDeleted) {
		StringBuilder sql = new StringBuilder("SELECT " + " t.ma, t.tenThuoc, t.hoatChat, t.hamLuong, t.dangBaoChe, "
				+ " t.quyCachDongGoi, t.soDangKy, t.soLo, t.hanSuDung, "
				+ " t.soLuong, t.giaNhap, t.giaBan, t.urlAnhThuoc, t.trangThai, " +
				" nt.ma AS nt_ma, nt.tenNhomThuoc AS nt_ten, "
				+ " vtk.ma AS vtk_ma, vtk.hang AS vtk_hang, vtk.cot AS vtk_cot, "
				+ " nsx.ma AS nsx_ma, nsx.tenNhaSX AS nsx_ten, nsx.sdt AS nsx_sdt, "
				+ " nsx.quocGia AS nsx_quocGia, nsx.diaChi AS nsx_diaChi, "
				+ " dvt.ma AS dvt_ma, dvt.tenDonViTinh AS dvt_ten " + "FROM Thuoc t "
				+ "LEFT JOIN NhomThuoc nt ON nt.ma = t.maNhomThuoc " + "LEFT JOIN ViTriKe vtk ON vtk.ma = t.maViTriKe "
				+ "LEFT JOIN NhaSanXuat nsx ON nsx.ma = t.maNhaSanXuat "
				+ "LEFT JOIN DonViTinh dvt ON dvt.ma = t.maDonViTinh ");

		if (!includeDeleted) {
			sql.append("WHERE t.trangThai = 1 ");
		}

		return sql.toString();
	}

	// ============== Mapper cập nhật - thêm trangThai ==============
	private Thuoc mapDongJoin(ResultSet rs) throws SQLException {
		Thuoc t = new Thuoc();

		// Thuoc
		t.setMa(rs.getString("ma"));
		t.setTenThuoc(rs.getString("tenThuoc"));
		t.setHoatChat(rs.getString("hoatChat"));
		t.setHamLuong(rs.getString("hamLuong"));
		t.setDangBaoChe(rs.getString("dangBaoChe"));
		t.setQuyCachDongGoi(rs.getString("quyCachDongGoi"));
		t.setSoDangKy(rs.getString("soDangKy"));
		t.setSoLo(rs.getString("soLo"));

		Date hanSQL = rs.getDate("hanSuDung");
		t.setHanSuDung(hanSQL != null ? hanSQL.toLocalDate() : null);

		t.setSoLuong(rs.getInt("soLuong"));
		t.setGiaNhap(rs.getDouble("giaNhap"));
		t.setGiaBan(rs.getDouble("giaBan"));
		t.setUrlAnhThuoc(rs.getString("urlAnhThuoc"));
		t.setTrangThai(rs.getInt("trangThai") == 1); // ✅ THÊM MỚI

		// NhomThuoc
		String nt_ma = rs.getString("nt_ma");
		String nt_ten = rs.getString("nt_ten");
		if (nt_ma != null) {
			t.setNhomThuoc(new NhomThuoc(nt_ma, nt_ten));
		} else {
			t.setNhomThuoc(null);
		}

		// ViTriKe
		String vtk_ma = rs.getString("vtk_ma");
		String vtk_hang = rs.getString("vtk_hang");
		String vtk_cot = rs.getString("vtk_cot");
		if (vtk_ma != null) {
			t.setViTriKe(new ViTriKe(vtk_ma, vtk_hang, vtk_cot));
		} else {
			t.setViTriKe(null);
		}

		// NhaSanXuat
		String nsx_ma = rs.getString("nsx_ma");
		String nsx_ten = rs.getString("nsx_ten");
		String nsx_sdt = rs.getString("nsx_sdt");
		String nsx_qg = rs.getString("nsx_quocGia");
		String nsx_dc = rs.getString("nsx_diaChi");
		if (nsx_ma != null) {
			t.setNhaSanXuat(new NhaSanXuat(nsx_ma, nsx_ten, nsx_sdt, nsx_qg, nsx_dc));
		} else {
			t.setNhaSanXuat(null);
		}

		// DonViTinh
		String dvt_ma = rs.getString("dvt_ma");
		String dvt_ten = rs.getString("dvt_ten");
		if (dvt_ma != null) {
			t.setDonViTinh(new DonViTinh(dvt_ma, dvt_ten));
		} else {
			t.setDonViTinh(null);
		}

		return t;
	}

	// XÓA 2 HÀM CŨ, CHỈ GIÙ MỘT HÀM NÀY
	public List<Thuoc> layTatCaThuoc(boolean includeDeleted) {
		String sql = getBaseSelectJoin(includeDeleted) + " ORDER BY t.tenThuoc ASC";
		return thucThiTruyVanThuoc(sql, null);
	}

	// ============== OVERLOAD: Mặc định chỉ lấy thuốc chưa xóa ==============
	public List<Thuoc> layTatCaThuoc() {
		return layTatCaThuoc(false);
	}

	// ============== Helper thực thi query thuốc JOIN với params động
	// ==============
	private List<Thuoc> thucThiTruyVanThuoc(String sql, List<Object> params) {
		List<Thuoc> ds = new ArrayList<>();

		try {
			// QUAN TRỌNG: Kiểm tra connection
			DamBaoKetNoi();

			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				if (params != null) {
					for (int i = 0; i < params.size(); i++) {
						ps.setObject(i + 1, params.get(i));
					}
				}

				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						ds.add(mapDongJoin(rs));
					}
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
			System.err.println("Lỗi thực thi truy vấn: " + e.getMessage());
		}

		return ds;
	}

	private void DamBaoKetNoi() throws SQLException {
		if (this.conn == null || this.conn.isClosed()) {
			System.out.println("ThuocDAO: Reconnecting...");
			KetNoiDataBase ketNoi = KetNoiDataBase.layTheHien();
			this.conn = ketNoi.ketNoi();

			if (this.conn == null) {
				throw new SQLException("Không thể kết nối lại cơ sở dữ liệu");
			}
		}
	}

	// ============== Các phương thức CRUD cơ bản ==============
	public List<Thuoc> layDanhSachThuoc() {
		List<Thuoc> danhSach = new ArrayList<>();
		String sql = "SELECT t.*, " + "nt.ma AS maNhomThuoc, nt.tenNhomThuoc AS tenNhomThuoc, "
				+ "nsx.ma AS maNhaSanXuat, nsx.tenNhaSX AS tenNhaSanXuat, "
				+ "dvt.ma AS maDonViTinh, dvt.tenDonViTinh AS tenDonViTinh, "
				+ "vtk.ma AS maViTriKe, vtk.hang AS hang, vtk.cot AS cot " + "FROM Thuoc t "
				+ "LEFT JOIN NhomThuoc nt ON t.maNhomThuoc = nt.ma "
				+ "LEFT JOIN NhaSanXuat nsx ON t.maNhaSanXuat = nsx.ma "
				+ "LEFT JOIN DonViTinh dvt ON t.maDonViTinh = dvt.ma "
				+ "LEFT JOIN ViTriKe vtk ON t.maViTriKe = vtk.ma " + "ORDER BY t.ma ASC";
		try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				danhSach.add(mapThuoc(rs));
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy danh sách thuốc: " + e.getMessage());
		}
		return danhSach;
	}

//    public List<Thuoc> layTatCaThuoc() {
//        String sql = getBaseSelectJoin() +
//                     " ORDER BY t.tenThuoc ASC";
//        return thucThiTruyVanThuoc(sql, null);
//    }

	public Thuoc layThuocTheoMa(String ma) {
		String sql = "SELECT t.*, " + "nt.ma AS maNhomThuoc, nt.tenNhomThuoc AS tenNhomThuoc, "
				+ "nsx.ma AS maNhaSanXuat, nsx.tenNhaSX AS tenNhaSanXuat, "
				+ "dvt.ma AS maDonViTinh, dvt.tenDonViTinh AS tenDonViTinh, "
				+ "vtk.ma AS maViTriKe, vtk.hang AS hang, vtk.cot AS cot " + "FROM Thuoc t "
				+ "LEFT JOIN NhomThuoc nt ON t.maNhomThuoc = nt.ma "
				+ "LEFT JOIN NhaSanXuat nsx ON t.maNhaSanXuat = nsx.ma "
				+ "LEFT JOIN DonViTinh dvt ON t.maDonViTinh = dvt.ma "
				+ "LEFT JOIN ViTriKe vtk ON t.maViTriKe = vtk.ma " + "WHERE t.ma = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, ma);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapThuoc(rs);
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy thuốc theo mã: " + e.getMessage());
		}
		return null;
	}

	// ============== Thêm / Cập nhật / Xóa ==============
	public boolean themThuoc(Thuoc thuoc) {
		String sql = "INSERT INTO Thuoc (ma, maNhomThuoc, maViTriKe, tenThuoc, hoatChat, hamLuong, dangBaoChe, "
				+ "quyCachDongGoi, soDangKy, maNhaSanXuat, soLo, hanSuDung, maDonViTinh, soLuong, giaNhap, giaBan, urlAnhThuoc) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, thuoc.getMa());
			ps.setString(2, thuoc.getNhomThuoc() != null ? thuoc.getNhomThuoc().getMa() : null);
			ps.setString(3, thuoc.getViTriKe() != null ? thuoc.getViTriKe().getMa() : null);
			ps.setString(4, thuoc.getTenThuoc());
			ps.setString(5, thuoc.getHoatChat());
			ps.setString(6, thuoc.getHamLuong());
			ps.setString(7, thuoc.getDangBaoChe());
			ps.setString(8, thuoc.getQuyCachDongGoi());
			ps.setString(9, thuoc.getSoDangKy());
			ps.setString(10, thuoc.getNhaSanXuat() != null ? thuoc.getNhaSanXuat().getMa() : null);
			ps.setString(11, thuoc.getSoLo());
			ps.setDate(12, thuoc.getHanSuDung() != null ? Date.valueOf(thuoc.getHanSuDung()) : null);
			ps.setString(13, thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getMa() : null);
			ps.setInt(14, thuoc.getSoLuong());
			ps.setDouble(15, thuoc.getGiaNhap());
			ps.setDouble(16, thuoc.getGiaBan());

			// ✅ MỚI: url ảnh thuốc
			ps.setString(17, thuoc.getUrlAnhThuoc());

			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Lỗi thêm thuốc: " + e.getMessage());
			return false;
		}
	}

	public boolean capNhatThuoc(Thuoc thuoc) {
		String sql = "UPDATE Thuoc SET maNhomThuoc = ?, maViTriKe = ?, tenThuoc = ?, hoatChat = ?, hamLuong = ?, "
				+ "dangBaoChe = ?, quyCachDongGoi = ?, soDangKy = ?, maNhaSanXuat = ?, soLo = ?, hanSuDung = ?, "
				+ "maDonViTinh = ?, soLuong = ?, giaNhap = ?, giaBan = ?, urlAnhThuoc = ? WHERE ma = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, thuoc.getNhomThuoc() != null ? thuoc.getNhomThuoc().getMa() : null);
			ps.setString(2, thuoc.getViTriKe() != null ? thuoc.getViTriKe().getMa() : null);
			ps.setString(3, thuoc.getTenThuoc());
			ps.setString(4, thuoc.getHoatChat());
			ps.setString(5, thuoc.getHamLuong());
			ps.setString(6, thuoc.getDangBaoChe());
			ps.setString(7, thuoc.getQuyCachDongGoi());
			ps.setString(8, thuoc.getSoDangKy());
			ps.setString(9, thuoc.getNhaSanXuat() != null ? thuoc.getNhaSanXuat().getMa() : null);
			ps.setString(10, thuoc.getSoLo());
			ps.setDate(11, thuoc.getHanSuDung() != null ? Date.valueOf(thuoc.getHanSuDung()) : null);
			ps.setString(12, thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getMa() : null);
			ps.setInt(13, thuoc.getSoLuong());
			ps.setDouble(14, thuoc.getGiaNhap());
			ps.setDouble(15, thuoc.getGiaBan());

			// ✅ MỚI
			ps.setString(16, thuoc.getUrlAnhThuoc());

			ps.setString(17, thuoc.getMa());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Lỗi cập nhật thuốc: " + e.getMessage());
			return false;
		}
	}

	// ============== Xóa mềm - UPDATE trangThai thay vì DELETE ==============
	public boolean xoaThuoc(String ma) {
		String sql = "UPDATE Thuoc SET trangThai = 0 WHERE ma = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, ma);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Lỗi xóa mềm thuốc: " + e.getMessage());
			return false;
		}
	}

	// ============== Xóa mềm nhiều thuốc ==============
	public int xoaNhieuThuoc(List<String> danhSachMa) {
		if (danhSachMa == null || danhSachMa.isEmpty())
			return 0;

		String sql = "UPDATE Thuoc SET trangThai = 0 WHERE ma = ?";
		int soXoa = 0;

		try {
			conn.setAutoCommit(false);
			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				for (String ma : danhSachMa) {
					ps.setString(1, ma);
					soXoa += ps.executeUpdate();
				}
			}
			conn.commit();
		} catch (SQLException e) {
			try {
				conn.rollback();
			} catch (SQLException ex) {
				System.err.println("Lỗi rollback: " + ex.getMessage());
			}
			System.err.println("Lỗi xóa nhiều thuốc: " + e.getMessage());
		} finally {
			try {
				conn.setAutoCommit(true);
			} catch (SQLException e) {
				System.err.println("Lỗi set auto commit: " + e.getMessage());
			}
		}

		return soXoa;
	}

	// ============== THÊM MỚI: Khôi phục thuốc đã xóa ==============
	public boolean khoiPhucThuoc(String ma) {
		String sql = "UPDATE Thuoc SET trangThai = 1 WHERE ma = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, ma);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Lỗi khôi phục thuốc: " + e.getMessage());
			return false;
		}
	}

	// ============== Phương thức tìm kiếm nâng cao ==============
	public List<Thuoc> timKiemThuoc(String tuKhoa, String maNhomThuoc, String maNhaSanXuat, LocalDate hanSuDungDen,
			Double giaTu, Double giaDen, String trangThaiHanDung // "Còn hạn" / "Hết hạn" / "Sắp hết hạn" / null
	) {
		List<Thuoc> ds = new ArrayList<>();

		StringBuilder sql = new StringBuilder("SELECT " + "   t.ma, t.tenThuoc, t.hoatChat, t.hamLuong, t.dangBaoChe, "
				+ "   t.quyCachDongGoi, t.soDangKy, t.soLo, t.hanSuDung, "
				+ "   t.soLuong, t.giaNhap, t.giaBan, t.urlAnhThuoc, " + // ✅ THÊM
				"   t.trangThai, " + // đã có
				"   nt.ma  AS nt_ma,  nt.tenNhomThuoc AS nt_ten, "
				+ "   vtk.ma AS vtk_ma, vtk.hang AS vtk_hang, vtk.cot AS vtk_cot, "
				+ "   nsx.ma AS nsx_ma, nsx.tenNhaSX AS nsx_ten, nsx.sdt AS nsx_sdt, "
				+ "   nsx.quocGia AS nsx_quocGia, nsx.diaChi AS nsx_diaChi, "
				+ "   dvt.ma AS dvt_ma, dvt.tenDonViTinh AS dvt_ten " + "FROM Thuoc t "
				+ "LEFT JOIN NhomThuoc nt ON nt.ma = t.maNhomThuoc " + "LEFT JOIN ViTriKe vtk ON vtk.ma = t.maViTriKe "
				+ "LEFT JOIN NhaSanXuat nsx ON nsx.ma = t.maNhaSanXuat "
				+ "LEFT JOIN DonViTinh dvt ON dvt.ma = t.maDonViTinh " + "WHERE 1=1 " + "  AND t.trangThai = 1 ");

		List<Object> params = new ArrayList<>();

		// ----- từ khóa chung -----
		if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
			sql.append(
					" AND (t.ma LIKE ? OR t.tenThuoc LIKE ? OR t.hoatChat LIKE ? OR t.soDangKy LIKE ? OR t.soLo LIKE ?) ");
			String like = "%" + tuKhoa.trim() + "%";
			params.add(like);
			params.add(like);
			params.add(like);
			params.add(like);
			params.add(like);
		}

		// ----- lọc theo nhóm thuốc -----
		if (maNhomThuoc != null && !maNhomThuoc.isEmpty()) {
			sql.append(" AND t.maNhomThuoc = ? ");
			params.add(maNhomThuoc);
		}

		// ----- lọc theo NSX -----
		if (maNhaSanXuat != null && !maNhaSanXuat.isEmpty()) {
			sql.append(" AND t.maNhaSanXuat = ? ");
			params.add(maNhaSanXuat);
		}

		// ----- hạn sử dụng <= ngày được chọn -----
		if (hanSuDungDen != null) {
			sql.append(" AND t.hanSuDung <= ? ");
			params.add(Date.valueOf(hanSuDungDen));
		}

		// ----- khoảng giá bán -----
		if (giaTu != null) {
			sql.append(" AND t.giaBan >= ? ");
			params.add(giaTu);
		}
		if (giaDen != null) {
			sql.append(" AND t.giaBan <= ? ");
			params.add(giaDen);
		}

		// ----- trạng thái HẠN DÙNG (không phải xóa mềm) -----
		if (trangThaiHanDung != null && !trangThaiHanDung.isEmpty()) {
			if (trangThaiHanDung.equalsIgnoreCase("Còn hạn")) {
				sql.append(" AND t.hanSuDung >= GETDATE() ");
			} else if (trangThaiHanDung.equalsIgnoreCase("Hết hạn")) {
				sql.append(" AND t.hanSuDung < GETDATE() ");
			} else if (trangThaiHanDung.equalsIgnoreCase("Sắp hết hạn")) {
				sql.append(" AND t.hanSuDung BETWEEN GETDATE() AND DATEADD(DAY, 30, GETDATE()) ");
			}
			// "Tất cả" hoặc null thì không add điều kiện
		}

		sql.append(" ORDER BY t.tenThuoc ASC ");

		try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
			// gán tham số ? theo thứ tự
			for (int i = 0; i < params.size(); i++) {
				ps.setObject(i + 1, params.get(i));
			}

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Thuoc t = mapDongJoin(rs); // mapDongJoin đọc được trangThai rồi nên KHÔNG CRASH nữa
					ds.add(t);
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi tìm kiếm thuốc: " + e.getMessage());
		}

		return ds;
	}

	// ============== Phương thức lấy thuốc theo đơn ==============
	public List<Thuoc> getThuocTheoDon(String maDonThuoc) {
		List<Thuoc> list = new ArrayList<>();
		String sql = "SELECT t.*, " + "nt.ma AS maNhomThuoc, nt.tenNhomThuoc AS tenNhomThuoc, "
				+ "nsx.ma AS maNhaSanXuat, nsx.tenNhaSX AS tenNhaSanXuat, "
				+ "dvt.ma AS maDonViTinh, dvt.tenDonViTinh AS tenDonViTinh, "
				+ "vtk.ma AS maViTriKe, vtk.hang AS hang, vtk.cot AS cot " + "FROM Thuoc t "
				+ "LEFT JOIN NhomThuoc nt ON t.maNhomThuoc = nt.ma "
				+ "LEFT JOIN NhaSanXuat nsx ON t.maNhaSanXuat = nsx.ma "
				+ "LEFT JOIN DonViTinh dvt ON t.maDonViTinh = dvt.ma "
				+ "LEFT JOIN ViTriKe vtk ON t.maViTriKe = vtk.ma " + "JOIN ChiTietDonThuoc ct ON t.ma = ct.maThuoc "
				+ "WHERE ct.maDonThuoc = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, maDonThuoc);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					list.add(mapThuoc(rs));
				}
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy thuốc theo đơn: " + e.getMessage());
		}
		return list;
	}

	// ================= TÌM KIẾM ĐƠN GIẢN CHO FORM THUỐC =================
	public List<Thuoc> timKiemThuocDonGian(String tuKhoa) {
		List<Object> params = new ArrayList<>();
		StringBuilder sql = new StringBuilder("SELECT " + " t.ma, t.tenThuoc, t.hoatChat, t.hamLuong, t.dangBaoChe, "
				+ " t.quyCachDongGoi, t.soDangKy, t.soLo, t.hanSuDung, "
				+ " t.soLuong, t.giaNhap, t.giaBan, t.urlAnhThuoc, t.trangThai, " + // ✅ THÊM urlAnhThuoc
				" nt.ma AS nt_ma, nt.tenNhomThuoc AS nt_ten, "
				+ " vtk.ma AS vtk_ma, vtk.hang AS vtk_hang, vtk.cot AS vtk_cot, "
				+ " nsx.ma AS nsx_ma, nsx.tenNhaSX AS nsx_ten, nsx.sdt AS nsx_sdt, "
				+ " nsx.quocGia AS nsx_quocGia, nsx.diaChi AS nsx_diaChi, "
				+ " dvt.ma AS dvt_ma, dvt.tenDonViTinh AS dvt_ten " + "FROM Thuoc t "
				+ "LEFT JOIN NhomThuoc  nt  ON nt.ma  = t.maNhomThuoc "
				+ "LEFT JOIN ViTriKe    vtk ON vtk.ma = t.maViTriKe "
				+ "LEFT JOIN NhaSanXuat nsx ON nsx.ma = t.maNhaSanXuat "
				+ "LEFT JOIN DonViTinh  dvt ON dvt.ma = t.maDonViTinh " + "WHERE t.trangThai = 1 ");

		if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
			String like = "%" + tuKhoa.trim() + "%";
			sql.append(
					" AND (t.ma LIKE ? OR t.tenThuoc LIKE ? OR t.hoatChat LIKE ? OR t.soDangKy LIKE ? OR t.soLo LIKE ?)");
			params.add(like);
			params.add(like);
			params.add(like);
			params.add(like);
			params.add(like);
		}

		sql.append(" ORDER BY t.tenThuoc ASC");
		return thucThiTruyVanThuoc(sql.toString(), params);
	}

	// ============== Phương thức lấy danh sách cho ComboBox ==============
	public List<NhomThuoc> layDanhSachNhomThuoc() {
		List<NhomThuoc> danhSach = new ArrayList<>();
		String sql = "SELECT ma, tenNhomThuoc FROM NhomThuoc ORDER BY tenNhomThuoc";
		try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				NhomThuoc nt = new NhomThuoc();
				nt.setMa(rs.getString("ma"));
				nt.setTenNhomThuoc(rs.getString("tenNhomThuoc"));
				danhSach.add(nt);
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy danh sách nhóm thuốc: " + e.getMessage());
		}
		return danhSach;
	}

	public List<NhaSanXuat> layDanhSachNhaSanXuat() {
		List<NhaSanXuat> danhSach = new ArrayList<>();
		String sql = "SELECT ma, tenNhaSX, sdt, quocGia, diaChi, trangThai FROM NhaSanXuat WHERE trangThai = 1 ORDER BY tenNhaSX";
		try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				NhaSanXuat nsx = new NhaSanXuat();
				nsx.setMa(rs.getString("ma"));
				nsx.setTenNhaSX(rs.getString("tenNhaSX"));
				nsx.setSdt(rs.getString("sdt"));
				nsx.setQuocGia(rs.getString("quocGia"));
				nsx.setDiaChi(rs.getString("diaChi"));
				nsx.setTrangThai(rs.getInt("trangThai") == 1); // Convert 1/0 to true/false
				danhSach.add(nsx);
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy danh sách nhà sản xuất: " + e.getMessage());
		}
		return danhSach;
	}

	public List<NhomThuoc> layTatCaNhomThuoc() {
		List<NhomThuoc> ds = new ArrayList<>();
		String sql = "SELECT ma, tenNhomThuoc FROM NhomThuoc ORDER BY tenNhomThuoc";

		try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				String ma = rs.getString("ma");
				String ten = rs.getString("tenNhomThuoc");
				ds.add(new NhomThuoc(ma, ten));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return ds;
	}

	public List<NhaSanXuat> layTatCaNhaSanXuat() {
		List<NhaSanXuat> ds = new ArrayList<>();
		String sql = "SELECT ma, tenNhaSX, sdt, quocGia, diaChi " + "FROM NhaSanXuat ORDER BY tenNhaSX";

		try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				String ma = rs.getString("ma");
				String ten = rs.getString("tenNhaSX");
				String sdt = rs.getString("sdt");
				String quocGia = rs.getString("quocGia");
				String diaChi = rs.getString("diaChi");

				ds.add(new NhaSanXuat(ma, ten, sdt, quocGia, diaChi));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return ds;
	}

	public List<DonViTinh> layDanhSachDonViTinh() {
		List<DonViTinh> danhSach = new ArrayList<>();
		String sql = "SELECT ma, tenDonViTinh FROM DonViTinh ORDER BY tenDonViTinh";
		try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				DonViTinh dvt = new DonViTinh();
				dvt.setMa(rs.getString("ma"));
				dvt.setTenDonViTinh(rs.getString("tenDonViTinh"));
				danhSach.add(dvt);
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy danh sách đơn vị tính: " + e.getMessage());
		}
		return danhSach;
	}

	public List<ViTriKe> layDanhSachViTriKe() {
		List<ViTriKe> danhSach = new ArrayList<>();
		String sql = "SELECT ma, hang, cot FROM ViTriKe ORDER BY ma";
		try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				ViTriKe vtk = new ViTriKe();
				vtk.setMa(rs.getString("ma"));
				vtk.setHang(rs.getString("hang"));
				vtk.setCot(rs.getString("cot"));
				danhSach.add(vtk);
			}
		} catch (SQLException e) {
			System.err.println("Lỗi lấy danh sách vị trí kệ: " + e.getMessage());
		}
		return danhSach;
	}

	// ============== THÊM MỚI: Lấy danh sách thuốc đã xóa ==============
	public List<Thuoc> layDanhSachThuocDaXoa() {
		String sql = "SELECT " + " t.ma, t.tenThuoc, t.hoatChat, t.hamLuong, t.dangBaoChe, "
				+ " t.quyCachDongGoi, t.soDangKy, t.soLo, t.hanSuDung, "
				+ " t.soLuong, t.giaNhap, t.giaBan, t.urlAnhThuoc, t.trangThai, " + // ✅ THÊM urlAnhThuoc
				" nt.ma AS nt_ma, nt.tenNhomThuoc AS nt_ten, "
				+ " vtk.ma AS vtk_ma, vtk.hang AS vtk_hang, vtk.cot AS vtk_cot, "
				+ " nsx.ma AS nsx_ma, nsx.tenNhaSX AS nsx_ten, nsx.sdt AS nsx_sdt, "
				+ " nsx.quocGia AS nsx_quocGia, nsx.diaChi AS nsx_diaChi, "
				+ " dvt.ma AS dvt_ma, dvt.tenDonViTinh AS dvt_ten " + "FROM Thuoc t "
				+ "LEFT JOIN NhomThuoc nt ON nt.ma = t.maNhomThuoc " + "LEFT JOIN ViTriKe vtk ON vtk.ma = t.maViTriKe "
				+ "LEFT JOIN NhaSanXuat nsx ON nsx.ma = t.maNhaSanXuat "
				+ "LEFT JOIN DonViTinh dvt ON dvt.ma = t.maDonViTinh " + "WHERE t.trangThai = 0 "
				+ "ORDER BY t.tenThuoc ASC";

		return thucThiTruyVanThuoc(sql, null);
	}

	// ============== THÊM MỚI: Lấy danh sách thuốc chưa xóa (đang hoạt động)
	// ==============
	public List<Thuoc> layDanhSachThuocChuaXoa() {
		String sql = "SELECT " + " t.ma, t.tenThuoc, t.hoatChat, t.hamLuong, t.dangBaoChe, "
				+ " t.quyCachDongGoi, t.soDangKy, t.soLo, t.hanSuDung, "
				+ " t.soLuong, t.giaNhap, t.giaBan, t.urlAnhThuoc, t.trangThai, " + // ✅ THÊM urlAnhThuoc
				" nt.ma AS nt_ma, nt.tenNhomThuoc AS nt_ten, "
				+ " vtk.ma AS vtk_ma, vtk.hang AS vtk_hang, vtk.cot AS vtk_cot, "
				+ " nsx.ma AS nsx_ma, nsx.tenNhaSX AS nsx_ten, nsx.sdt AS nsx_sdt, "
				+ " nsx.quocGia AS nsx_quocGia, nsx.diaChi AS nsx_diaChi, "
				+ " dvt.ma AS dvt_ma, dvt.tenDonViTinh AS dvt_ten " + "FROM Thuoc t "
				+ "LEFT JOIN NhomThuoc nt ON nt.ma = t.maNhomThuoc " + "LEFT JOIN ViTriKe vtk ON vtk.ma = t.maViTriKe "
				+ "LEFT JOIN NhaSanXuat nsx ON nsx.ma = t.maNhaSanXuat "
				+ "LEFT JOIN DonViTinh dvt ON dvt.ma = t.maDonViTinh " + "WHERE t.trangThai = 1 "
				+ "ORDER BY t.tenThuoc ASC";

		return thucThiTruyVanThuoc(sql, null);
	}

	// ============== CONSOLIDATED: mapThuoc cập nhật ==============
	private Thuoc mapThuoc(ResultSet rs) throws SQLException {
		Thuoc thuoc = new Thuoc();

		thuoc.setMa(rs.getString("ma"));
		thuoc.setTenThuoc(rs.getString("tenThuoc"));
		thuoc.setHoatChat(rs.getString("hoatChat"));
		thuoc.setHamLuong(rs.getString("hamLuong"));
		thuoc.setDangBaoChe(rs.getString("dangBaoChe"));
		thuoc.setQuyCachDongGoi(rs.getString("quyCachDongGoi"));
		thuoc.setSoDangKy(rs.getString("soDangKy"));
		thuoc.setSoLo(rs.getString("soLo"));

		Date hanSuDungDate = rs.getDate("hanSuDung");
		if (hanSuDungDate != null) {
			thuoc.setHanSuDung(hanSuDungDate.toLocalDate());
		}

		thuoc.setSoLuong(rs.getInt("soLuong"));
		thuoc.setGiaNhap(rs.getDouble("giaNhap"));
		thuoc.setGiaBan(rs.getDouble("giaBan"));
		thuoc.setUrlAnhThuoc(rs.getString("urlAnhThuoc"));
		thuoc.setTrangThai(rs.getInt("trangThai") == 1); // ✅ THÊM MỚI

		// Map NhomThuoc
		String maNhomThuoc = rs.getString("maNhomThuoc");
		if (maNhomThuoc != null) {
			NhomThuoc nhomThuoc = new NhomThuoc();
			nhomThuoc.setMa(maNhomThuoc);
			nhomThuoc.setTenNhomThuoc(rs.getString("tenNhomThuoc"));
			thuoc.setNhomThuoc(nhomThuoc);
		}

		// Map ViTriKe
		String maViTriKe = rs.getString("maViTriKe");
		if (maViTriKe != null) {
			ViTriKe viTriKe = new ViTriKe();
			viTriKe.setMa(maViTriKe);
			viTriKe.setHang(rs.getString("hang"));
			viTriKe.setCot(rs.getString("cot"));
			thuoc.setViTriKe(viTriKe);
		}

		// Map NhaSanXuat
		String maNhaSanXuat = rs.getString("maNhaSanXuat");
		if (maNhaSanXuat != null) {
			NhaSanXuat nhaSanXuat = new NhaSanXuat();
			nhaSanXuat.setMa(maNhaSanXuat);
			nhaSanXuat.setTenNhaSX(rs.getString("tenNhaSanXuat"));
			thuoc.setNhaSanXuat(nhaSanXuat);
		}

		// Map DonViTinh
		String maDonViTinh = rs.getString("maDonViTinh");
		if (maDonViTinh != null) {
			DonViTinh donViTinh = new DonViTinh();
			donViTinh.setMa(maDonViTinh);
			donViTinh.setTenDonViTinh(rs.getString("tenDonViTinh"));
			thuoc.setDonViTinh(donViTinh);
		}

		return thuoc;
	}

	// ============== Đóng kết nối ==============
	public void closeConnection() {
		if (conn != null) {
			try {
				conn.close();
			} catch (SQLException e) {
				System.err.println("Lỗi đóng kết nối: " + e.getMessage());
			}
		}
	}
}