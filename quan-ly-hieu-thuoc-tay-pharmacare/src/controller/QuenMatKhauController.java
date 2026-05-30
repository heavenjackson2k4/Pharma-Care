package controller;

import dao.TaiKhoanDAO;
import entity.NhanVien;
import entity.TaiKhoan;
import utils.DichVuGuiEmail;
import utils.DichVuGuiEmailTest;
import utils.QuanLyMaPIN;

import javax.swing.*;
import java.awt.Component;

public class QuenMatKhauController {
    
    private TaiKhoanDAO taiKhoanDAO;
    private QuanLyMaPIN quanLyMaPIN;
    private String emailDangXuLy;
    private String tenNguoiDungDangXuLy;
    
    public QuenMatKhauController() {
        this.taiKhoanDAO = new TaiKhoanDAO();
        this.quanLyMaPIN = QuanLyMaPIN.getInstance();
    }
    
    // Bước 1: Yêu cầu mã PIN
    public boolean yeuCauMaPIN(String email, Component guiComponent) {
        if (email == null || email.trim().isEmpty()) {
            JOptionPane.showMessageDialog(guiComponent,
                "Vui lòng nhập email!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        TaiKhoan taiKhoan = taiKhoanDAO.layTaiKhoanTheoEmail(email.trim());
        
        if (taiKhoan == null) {
            JOptionPane.showMessageDialog(guiComponent,
                "Email này không tồn tại trong hệ thống!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        NhanVien nhanVien = taiKhoan.getNhanVien();
        if (nhanVien == null) {
            JOptionPane.showMessageDialog(guiComponent,
                "Không tìm thấy thông tin nhân viên!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        String maPIN = quanLyMaPIN.taoMaPIN();
        quanLyMaPIN.luuMaPIN(email, maPIN);
        
        // PRODUCTION: Dùng email thật
         boolean daGui = DichVuGuiEmail.guiMaPIN(email, maPIN, nhanVien.getHoTen());

        // DEVELOPMENT: Dùng mock
//        boolean daGui = DichVuGuiEmailTest.guiMaPIN(email, maPIN, nhanVien.getHoTen());
        
        if (daGui) {
            this.emailDangXuLy = email;
            this.tenNguoiDungDangXuLy = taiKhoan.getTenNguoiDung();
            
            JOptionPane.showMessageDialog(guiComponent,
                "Mã PIN đã được gửi đến email của bạn!",
                "Thành công",
                JOptionPane.INFORMATION_MESSAGE);
            return true;
        } else {
            JOptionPane.showMessageDialog(guiComponent,
                "Không thể gửi email. Vui lòng thử lại sau!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    // Bước 2: Xác thực mã PIN
    public boolean xacThucMaPIN(String[] cacChuSoMaPIN, Component guiComponent) {
        if (emailDangXuLy == null) {
            JOptionPane.showMessageDialog(guiComponent,
                "Vui lòng yêu cầu mã PIN trước!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        StringBuilder maPIN = new StringBuilder();
        for (String chuSo : cacChuSoMaPIN) {
            if (chuSo == null || chuSo.isEmpty()) {
                JOptionPane.showMessageDialog(guiComponent,
                    "Vui lòng nhập đầy đủ 6 chữ số!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            maPIN.append(chuSo);
        }
        
        boolean hopLe = quanLyMaPIN.xacThucMaPIN(emailDangXuLy, maPIN.toString());
        
        if (!hopLe) {
            JOptionPane.showMessageDialog(guiComponent,
                "Mã PIN không đúng hoặc đã hết hạn!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    // Bước 3: Thiết lập mật khẩu mới
    public boolean thietLapMatKhauMoi(String matKhauMoi, String xacNhanMatKhau, Component guiComponent) {
        if (tenNguoiDungDangXuLy == null) {
            JOptionPane.showMessageDialog(guiComponent,
                "Phiên làm việc không hợp lệ!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (matKhauMoi == null || matKhauMoi.trim().isEmpty()) {
            JOptionPane.showMessageDialog(guiComponent,
                "Vui lòng nhập mật khẩu mới!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (!matKhauMoi.equals(xacNhanMatKhau)) {
            JOptionPane.showMessageDialog(guiComponent,
                "Mật khẩu xác nhận không khớp!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (!kiemTraDoManhMatKhau(matKhauMoi)) {
            JOptionPane.showMessageDialog(guiComponent,
                "Mật khẩu phải có ít nhất 8 ký tự,\n" +
                "bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt!",
                "Mật khẩu không đủ mạnh",
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        boolean thanhCong = taiKhoanDAO.thietLapMatKhauMoi(tenNguoiDungDangXuLy, matKhauMoi);
        
        if (thanhCong) {
            quanLyMaPIN.xoaMaPIN(emailDangXuLy);
            
            this.emailDangXuLy = null;
            this.tenNguoiDungDangXuLy = null;
            
            JOptionPane.showMessageDialog(guiComponent,
                "Thiết lập mật khẩu thành công!\n" +
                "Vui lòng đăng nhập lại với mật khẩu mới.",
                "Thành công",
                JOptionPane.INFORMATION_MESSAGE);
            return true;
        } else {
            JOptionPane.showMessageDialog(guiComponent,
                "Không thể thiết lập mật khẩu. Vui lòng thử lại!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    // Kiểm tra độ mạnh mật khẩu
    private boolean kiemTraDoManhMatKhau(String matKhau) {
        if (matKhau.length() < 8) {
            return false;
        }
        
        boolean coSo = matKhau.matches(".*\\d.*");
        boolean coChuHoa = matKhau.matches(".*[A-Z].*");
        boolean coChuThuong = matKhau.matches(".*[a-z].*");
        boolean coKyTuDacBiet = matKhau.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
        
        return coSo && coChuHoa && coChuThuong && coKyTuDacBiet;
    }
    
    // Lấy thời gian còn lại của mã PIN (giây)
    public long layThoiGianConLaiMaPIN() {
        if (emailDangXuLy == null) {
            return 0;
        }
        return quanLyMaPIN.layThoiGianConLai(emailDangXuLy);
    }
    
    public String getEmailDangXuLy() {
        return emailDangXuLy;
    }
    
    public void reset() {
        if (emailDangXuLy != null) {
            quanLyMaPIN.xoaMaPIN(emailDangXuLy);
        }
        this.emailDangXuLy = null;
        this.tenNguoiDungDangXuLy = null;
    }
}