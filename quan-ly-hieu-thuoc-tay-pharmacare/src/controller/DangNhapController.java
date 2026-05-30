package controller;

import dao.TaiKhoanDAO;
import entity.TaiKhoan;
import utils.KiemSoatDangNhap;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class DangNhapController {
    
    private KiemSoatDangNhap kiemSoatDangNhap = KiemSoatDangNhap.getInstance();
    private TaiKhoanDAO taiKhoanDAO;
    
    public DangNhapController() {
        this.taiKhoanDAO = new TaiKhoanDAO();
    }
    
    // Kiểm tra đăng nhập
    public TaiKhoan kiemTraDangNhap(String tenNguoiDung, String matKhau) {
        if (tenNguoiDung == null || tenNguoiDung.trim().isEmpty()) {
            return null;
        }
        
        if (matKhau == null || matKhau.isEmpty()) {
            return null;
        }
        
        return taiKhoanDAO.dangNhap(tenNguoiDung.trim(), matKhau);
    }

    // Xử lý đăng nhập từ GUI
    public TaiKhoan xuLyDangNhap(JTextField txtTenNguoiDung, 
                                  JPasswordField txtMatKhau,
                                  java.awt.Component guiComponent) {
        
        String tenNguoiDung = txtTenNguoiDung.getText().trim();
        String matKhau = new String(txtMatKhau.getPassword());
        
        if (tenNguoiDung.isEmpty()) {
            JOptionPane.showMessageDialog(guiComponent, 
                "Vui lòng nhập tên đăng nhập!", 
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
            txtTenNguoiDung.requestFocus();
            return null;
        }
        
        if (matKhau.isEmpty()) {
            JOptionPane.showMessageDialog(guiComponent, 
                "Vui lòng nhập mật khẩu!", 
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
            txtMatKhau.requestFocus();
            return null;
        }
        
        // Kiểm tra tài khoản bị khóa
        if (kiemSoatDangNhap.kiemTraBiKhoa(tenNguoiDung)) {
            long phutConLai = kiemSoatDangNhap.layThoiGianKhoaConLai(tenNguoiDung);
            JOptionPane.showMessageDialog(guiComponent, 
                "Tài khoản bị khóa do đăng nhập sai quá nhiều!\n" +
                "Vui lòng thử lại sau " + phutConLai + " phút.", 
                "Tài khoản bị khóa", 
                JOptionPane.WARNING_MESSAGE);
            return null;
        }
        
        TaiKhoan taiKhoan = kiemTraDangNhap(tenNguoiDung, matKhau);
        
        if (taiKhoan == null) {
            kiemSoatDangNhap.dangNhapThatBai(tenNguoiDung);
            int conLai = kiemSoatDangNhap.laySoLanConLai(tenNguoiDung);
            
            String thongBao = "Tên đăng nhập hoặc mật khẩu không đúng!";
            if (conLai > 0 && conLai <= 3) {
                thongBao += "\nCòn " + conLai + " lần thử.";
            }
            
            JOptionPane.showMessageDialog(guiComponent, 
                thongBao, 
                "Đăng nhập thất bại", 
                JOptionPane.ERROR_MESSAGE);
            
            txtMatKhau.setText("");
            txtTenNguoiDung.requestFocus();
            return null;
        }
        
        kiemSoatDangNhap.dangNhapThanhCong(tenNguoiDung);
        
        return taiKhoan;
    }
    
    // Kiểm tra quyền truy cập theo vai trò
    public boolean kiemTraQuyen(TaiKhoan taiKhoan, String vaiTroYeuCau) {
        if (taiKhoan == null || vaiTroYeuCau == null) {
            return false;
        }
        return taiKhoan.getVaiTro().equalsIgnoreCase(vaiTroYeuCau);
    }
    
    // Kiểm tra quyền truy cập nhiều vai trò
    public boolean kiemTraQuyen(TaiKhoan taiKhoan, String... cacVaiTro) {
        if (taiKhoan == null || cacVaiTro == null) {
            return false;
        }
        
        for (String vaiTro : cacVaiTro) {
            if (taiKhoan.getVaiTro().equalsIgnoreCase(vaiTro)) {
                return true;
            }
        }
        return false;
    }
}