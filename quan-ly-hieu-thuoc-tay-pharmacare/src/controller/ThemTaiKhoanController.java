package controller;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.List;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import dao.NhanVienDAO;
import dao.TaiKhoanDAO;
import entity.NhanVien;
import entity.TaiKhoan;
import gui.forms.ThemTaiKhoanForm;

import java.awt.Component;

public class ThemTaiKhoanController implements Serializable {
	private static final long serialVersionUID = 1L;
	private TaiKhoanDAO taiKhoanDAO;
	private NhanVienDAO nhanVienDAO;
	private ThemTaiKhoanForm view;

	public ThemTaiKhoanController(ThemTaiKhoanForm view) {
		this.view = view;
		this.taiKhoanDAO = new TaiKhoanDAO();
		this.nhanVienDAO = new NhanVienDAO();
		
		if (this.nhanVienDAO == null || this.taiKhoanDAO == null) {
			JOptionPane.showMessageDialog(view, "Lỗi: Không thể khởi tạo DAO!", "Lỗi", 
					JOptionPane.ERROR_MESSAGE);
		}
	}

	// Load ComboBox Nhân Viên - chỉ hiển thị nhân viên chưa có tài khoản
	public void loadComboBoxNhanVien() throws SQLException {
		JComboBox<NhanVien> cbo = view.getCboMaNhanVien();
		if (cbo == null) {
			JOptionPane.showMessageDialog(view, "Lỗi: ComboBox mã nhân viên chưa được khởi tạo!", 
					"Lỗi", JOptionPane.ERROR_MESSAGE);
			return;
		}

		cbo.removeAllItems();
		cbo.addItem(null);

		List<NhanVien> dsNhanVienChuaCoTaiKhoan = nhanVienDAO.layNhanVienChuaCoTaiKhoan();
		dsNhanVienChuaCoTaiKhoan.forEach(cbo::addItem);

		cbo.setRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;
			
			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, 
					boolean isSelected, boolean cellHasFocus) {
				super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				if (value instanceof NhanVien) {
					setText(((NhanVien) value).getMa());
				} else if (value == null) {
					setText("-- Chọn mã nhân viên --");
				}
				return this;
			}
		});
	}

	// Load dữ liệu lên bảng
	public void taiDuLieuBang() {
		DefaultTableModel model = view.getMauBang();
		model.setRowCount(0);
		
		try {
			List<TaiKhoan> dsTaiKhoan = taiKhoanDAO.layTatCaTaiKhoan();
			int stt = 1;
			for (TaiKhoan tk : dsTaiKhoan) {
				Object[] row = {
				    stt++,
					tk.getNhanVien() != null ? tk.getNhanVien().getMa() : "N/A",
					tk.getTenNguoiDung(), 
					tk.getVaiTro(),
					tk.getNhanVien() != null ? tk.getNhanVien().getHoTen() : "N/A" 
				};
				model.addRow(row);
			}
		} catch (Exception e) {
			JOptionPane.showMessageDialog(view, "Lỗi khi tải dữ liệu bảng: " + e.getMessage(), 
					"Lỗi", JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
	}

	// Xử lý thêm tài khoản
	public void xuLyThemTaiKhoan() {
		if (themTaiKhoan()) {
			xoaForm();
			try {
				loadComboBoxNhanVien();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			view.getCboMaNhanVien().requestFocus();
		}
	}

	// Xử lý cập nhật tài khoản
	public void xuLyCapNhat() {
		int dong = view.getTblTaiKhoan().getSelectedRow();
		if (dong < 0) {
			JOptionPane.showMessageDialog(view, "Vui lòng chọn tài khoản cần cập nhật!", 
					"Thông báo", JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (capNhatTaiKhoan()) {
			xoaForm();
		}
	}

	// Xử lý click vào bảng
	public void xuLyClickBang() {
		int dong = view.getTblTaiKhoan().getSelectedRow();
		if (dong >= 0) {
			try {
				hienThiThongTinLenForm(dong);
			} catch (SQLException e) {
				e.printStackTrace();
				JOptionPane.showMessageDialog(view, "Lỗi khi hiển thị thông tin: " + e.getMessage(), 
						"Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Hiển thị thông tin lên form khi chọn dòng
	private void hienThiThongTinLenForm(int selectedRow) throws SQLException {
		DefaultTableModel model = view.getMauBang();
		JComboBox<NhanVien> cboMaNV = view.getCboMaNhanVien();
		JTextField txtTenDangNhap = view.getTxtTenNguoiDung();
		JComboBox<String> cboVaiTro = view.getCboVaiTro();

		if (selectedRow >= 0) {
			String maNV = model.getValueAt(selectedRow, 1).toString();
			String tenDangNhap = model.getValueAt(selectedRow, 2).toString();
			String vaiTro = model.getValueAt(selectedRow, 3).toString();

			// Load ComboBox bao gồm nhân viên hiện tại
			loadComboBoxNhanVienKhiCapNhat(maNV);

			// Đặt giá trị cho ComboBox Nhân viên
			for (int i = 0; i < cboMaNV.getItemCount(); i++) {
				NhanVien nv = cboMaNV.getItemAt(i);
				if (nv != null && nv.getMa().equals(maNV)) {
					cboMaNV.setSelectedIndex(i);
					break;
				}
			}

			txtTenDangNhap.setText(tenDangNhap);
			cboVaiTro.setSelectedItem(vaiTro);
			txtTenDangNhap.setEditable(false); // Không cho đổi username khi cập nhật
		}
	}

	// Load ComboBox nhân viên khi cập nhật (bao gồm nhân viên hiện tại)
	private void loadComboBoxNhanVienKhiCapNhat(String maNhanVienHienTai) throws SQLException {
		JComboBox<NhanVien> cbo = view.getCboMaNhanVien();
		if (cbo == null) return;

		cbo.removeAllItems();
		cbo.addItem(null);

		NhanVien nvHienTai = nhanVienDAO.layNhanVienTheoMa(maNhanVienHienTai);
		if (nvHienTai != null) {
			cbo.addItem(nvHienTai);
		}

		List<NhanVien> dsNhanVienChuaCoTaiKhoan = nhanVienDAO.layNhanVienChuaCoTaiKhoan();
		for (NhanVien nv : dsNhanVienChuaCoTaiKhoan) {
			if (!nv.getMa().equals(maNhanVienHienTai)) {
				cbo.addItem(nv);
			}
		}

		cbo.setRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, 
					boolean isSelected, boolean cellHasFocus) {
				super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				if (value instanceof NhanVien) {
					setText(((NhanVien) value).getMa());
				} else if (value == null) {
					setText("-- Chọn mã nhân viên --");
				}
				return this;
			}
		});
	}

	// Tìm kiếm tài khoản
	public void timKiem(String tuKhoa) {
		if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
			taiDuLieuBang();
			return;
		}

		DefaultTableModel model = view.getMauBang();
		model.setRowCount(0);
		List<TaiKhoan> dsTaiKhoan = taiKhoanDAO.timKiemTaiKhoan(tuKhoa.trim());

		int stt = 1;
		for (TaiKhoan tk : dsTaiKhoan) {
			Object[] row = { 
			    stt++,
				tk.getNhanVien() != null ? tk.getNhanVien().getMa() : "N/A", 
				tk.getTenNguoiDung(),
				tk.getVaiTro(), 
				tk.getNhanVien() != null ? tk.getNhanVien().getHoTen() : "N/A" 
			};
			model.addRow(row);
		}

		if (dsTaiKhoan.isEmpty()) {
			JOptionPane.showMessageDialog(view, "Không tìm thấy tài khoản nào!", "Thông báo",
					JOptionPane.INFORMATION_MESSAGE);
		}
	}

	// Thêm tài khoản mới
	private boolean themTaiKhoan() {
		JComboBox<NhanVien> cboMaNV = view.getCboMaNhanVien();
		JTextField txtTenDangNhap = view.getTxtTenNguoiDung();
		JComboBox<String> cboVaiTro = view.getCboVaiTro();

		String validate = kiemTraDuLieu(cboMaNV, txtTenDangNhap, cboVaiTro);
		if (!validate.equals("OK")) {
			JOptionPane.showMessageDialog(view, validate, "Lỗi", JOptionPane.ERROR_MESSAGE);
			return false;
		}

		String maNV = layMaNhanVienTuComboBox(cboMaNV);
		String tenDangNhap = txtTenDangNhap.getText().trim();
		String vaiTro = cboVaiTro.getSelectedItem().toString();

		if (taiKhoanDAO.kiemTraNhanVienDaCoTaiKhoan(maNV)) {
			JOptionPane.showMessageDialog(view, "Nhân viên này đã có tài khoản!", "Lỗi", 
					JOptionPane.ERROR_MESSAGE);
			return false;
		}

		String matKhau = "111111"; // Mật khẩu mặc định

		NhanVien nv = nhanVienDAO.layNhanVienTheoMa(maNV);
		if (nv == null) {
			JOptionPane.showMessageDialog(view, "Không tìm thấy nhân viên!", "Lỗi", 
					JOptionPane.ERROR_MESSAGE);
			return false;
		}

		TaiKhoan tk = new TaiKhoan(tenDangNhap, matKhau, nv, vaiTro);

		try {
			if (taiKhoanDAO.themTaiKhoan(tk)) {
				JOptionPane.showMessageDialog(view, "Thêm tài khoản thành công!\nMật khẩu mặc định: 111111",
						"Thông báo", JOptionPane.INFORMATION_MESSAGE);
				taiDuLieuBang();
				return true;
			} else {
				JOptionPane.showMessageDialog(view, "Tên đăng nhập đã tồn tại!", "Lỗi", 
						JOptionPane.ERROR_MESSAGE);
				return false;
			}
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(view, "Lỗi khi thêm tài khoản: " + e.getMessage(), 
					"Lỗi", JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
			return false;
		}
	}

	// Cập nhật tài khoản
	private boolean capNhatTaiKhoan() {
	    JComboBox<String> cboVaiTro = view.getCboVaiTro();
	    
	    int dongDuocChon = view.getTblTaiKhoan().getSelectedRow();
	    if (dongDuocChon < 0) {
	        JOptionPane.showMessageDialog(view, "Vui lòng chọn tài khoản cần cập nhật!", 
	                "Lỗi", JOptionPane.ERROR_MESSAGE);
	        return false;
	    }
	    
	    // Kiểm tra vai trò đã được chọn
	    if (cboVaiTro.getSelectedIndex() == 0) {
	        JOptionPane.showMessageDialog(view, "Vui lòng chọn vai trò!", 
	                "Lỗi", JOptionPane.ERROR_MESSAGE);
	        return false;
	    }
	    
	    // Lấy thông tin từ bảng
	    String tenDangNhapBanDau = view.getMauBang().getValueAt(dongDuocChon, 2).toString();
	    String vaiTro = cboVaiTro.getSelectedItem().toString();
	    
	    // Lấy tài khoản hiện tại
	    TaiKhoan tkHienTai = taiKhoanDAO.layTaiKhoanTheoTen(tenDangNhapBanDau);
	    if (tkHienTai == null) {
	        JOptionPane.showMessageDialog(view, "Không tìm thấy tài khoản!", 
	                "Lỗi", JOptionPane.ERROR_MESSAGE);
	        return false;
	    }
	    
	    // Chỉ cập nhật vai trò
	    tkHienTai.setVaiTro(vaiTro);
	    
	    // Thực hiện cập nhật
	    if (taiKhoanDAO.capNhatTaiKhoan(tkHienTai)) {
	        JOptionPane.showMessageDialog(view, "Cập nhật vai trò thành công!", 
	                "Thông báo", JOptionPane.INFORMATION_MESSAGE);
	        taiDuLieuBang();
	        return true;
	    } else {
	        JOptionPane.showMessageDialog(view, "Cập nhật vai trò thất bại!", 
	                "Lỗi", JOptionPane.ERROR_MESSAGE);
	        return false;
	    }
	}

	// Xóa form
	public void xoaForm() {
		view.getCboMaNhanVien().setSelectedIndex(0);
		view.getTxtTenNguoiDung().setText("");
		view.getCboVaiTro().setSelectedIndex(0);
		view.getTblTaiKhoan().clearSelection();
		view.getTxtTenNguoiDung().setEditable(true);

		try {
			loadComboBoxNhanVien();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// Kiểm tra dữ liệu đầu vào
	private String kiemTraDuLieu(JComboBox<NhanVien> cboMaNV, JTextField txtTenDangNhap, 
			JComboBox<String> cboVaiTro) {
		
		if (cboMaNV.getSelectedIndex() == 0 || cboMaNV.getSelectedItem() == null) {
			return "Vui lòng chọn nhân viên!";
		}

		String tenDangNhap = txtTenDangNhap.getText().trim();
		if (tenDangNhap.isEmpty()) {
			return "Tên đăng nhập không được để trống!";
		}
		if (tenDangNhap.length() < 3) {
			return "Tên đăng nhập phải có ít nhất 3 ký tự!";
		}
		if (!tenDangNhap.matches("^[a-zA-Z0-9_]+$")) {
			return "Tên đăng nhập chỉ được chứa chữ cái, số và dấu gạch dưới!";
		}

		if (cboVaiTro.getSelectedIndex() == 0) {
			return "Vui lòng chọn vai trò!";
		}

		return "OK";
	}

	// Lấy mã nhân viên từ ComboBox
	private String layMaNhanVienTuComboBox(JComboBox<NhanVien> cbo) {
		NhanVien nv = (NhanVien) cbo.getSelectedItem();
		return nv != null ? nv.getMa() : "";
	}
}