package controller;

import java.util.Date;
import java.util.List;

import javax.swing.JOptionPane;

import dao.ThongKeThuocDAO;

public class ThongKeThuocController {
	private ThongKeThuocDAO thongKeThuocDAO;

	public ThongKeThuocController() {
		this.thongKeThuocDAO = new ThongKeThuocDAO();
	}

	public Object[][] layDuLieuThuocBanChay(Date tuNgay, Date denNgay, String tenNhomThuoc, int soLuong) {
		if (!kiemTraNgayHopLe(tuNgay, denNgay)) {
			return new Object[0][0];
		}
		String maNhomThuoc = thongKeThuocDAO.layMaNhomThuocTheoTen(tenNhomThuoc);
		return thongKeThuocDAO.layDuLieuThuocBanChay(tuNgay, denNgay, maNhomThuoc, soLuong);
	}

	public Object[][] layDuLieuThuocBanCham(Date tuNgay, Date denNgay, String tenNhomThuoc, int soLuong) {
		if (!kiemTraNgayHopLe(tuNgay, denNgay)) {
			return new Object[0][0];
		}
		String maNhomThuoc = thongKeThuocDAO.layMaNhomThuocTheoTen(tenNhomThuoc);
		return thongKeThuocDAO.layDuLieuThuocBanCham(tuNgay, denNgay, maNhomThuoc, soLuong);
	}

	public Object[][] layDuLieuThuocDaHetHan(String tenNhomThuoc) {
		String maNhomThuoc = thongKeThuocDAO.layMaNhomThuocTheoTen(tenNhomThuoc);
		return thongKeThuocDAO.layDuLieuThuocDaHetHan(maNhomThuoc);
	}

	public Object[][] layDuLieuThuocSapHetHan(String tenNhomThuoc) {
		String maNhomThuoc = thongKeThuocDAO.layMaNhomThuocTheoTen(tenNhomThuoc);
		return thongKeThuocDAO.layDuLieuThuocSapHetHan(maNhomThuoc);
	}

	public List<String> layDanhSachTenNhomThuoc() {
		return thongKeThuocDAO.layDanhSachTenNhomThuoc();
	}

	public int layGiaTriXepHang(String xepHang) {
		if (xepHang == null || xepHang.isEmpty()) {
			return 10;
		}
		return Integer.parseInt(xepHang.replace("Top ", ""));
	}

	private boolean kiemTraNgayHopLe(Date tuNgay, Date denNgay) {
		if (tuNgay == null || denNgay == null) {
			JOptionPane.showMessageDialog(null, "Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc!", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			return false;
		}
		if (tuNgay.after(denNgay)) {
			JOptionPane.showMessageDialog(null, "Ngày bắt đầu phải trước ngày kết thúc!", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			return false;
		}
		return true;
	}

	public boolean kiemTraDuLieuRong(Object[][] duLieu) {
		return duLieu == null || duLieu.length == 0;
	}
}