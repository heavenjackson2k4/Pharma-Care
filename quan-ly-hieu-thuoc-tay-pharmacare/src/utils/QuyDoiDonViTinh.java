package utils;

import entity.DonViTinh;

/**
 * Tiện ích quy đổi đơn vị tính thuốc
 * Quy tắc: Tồn kho luôn lưu theo đơn vị CƠ SỞ (đơn vị nhỏ nhất)
 */
public class QuyDoiDonViTinh {
    
    /**
     * Quy đổi về đơn vị cơ sở (đơn vị nhỏ nhất)
     * Công thức: Số lượng cơ sở = Số lượng × Tỷ lệ quy đổi
     * 
     * @param soLuong Số lượng cần quy đổi
     * @param donViTinh Đơn vị tính hiện tại
     * @return Số lượng theo đơn vị cơ sở
     */
    public static int quyDoiVeDonViCoSo(int soLuong, DonViTinh donViTinh) {
        if (donViTinh == null) return soLuong;
        return soLuong * donViTinh.getTyLeQuyDoi();
    }
    
    /**
     * Quy đổi từ đơn vị cơ sở ra đơn vị khác
     * Công thức: Số lượng mới = Số lượng cơ sở ÷ Tỷ lệ quy đổi
     * 
     * @param soLuongCoSo Số lượng đơn vị cơ sở
     * @param donViTinhMoi Đơn vị tính muốn quy đổi
     * @return Số lượng theo đơn vị mới
     */
    public static double quyDoiTuDonViCoSo(int soLuongCoSo, DonViTinh donViTinhMoi) {
        if (donViTinhMoi == null || donViTinhMoi.getTyLeQuyDoi() == 0) {
            return soLuongCoSo;
        }
        return (double) soLuongCoSo / donViTinhMoi.getTyLeQuyDoi();
    }
    
    /**
     * Quy đổi giữa hai đơn vị khác nhau
     * Công thức: Số lượng mới = (Số lượng cũ × Tỷ lệ quy đổi cũ) ÷ Tỷ lệ quy đổi mới
     * 
     * @param soLuong Số lượng hiện tại
     * @param donViTinhCu Đơn vị tính cũ
     * @param donViTinhMoi Đơn vị tính mới
     * @return Số lượng theo đơn vị mới
     */
    public static double quyDoiGiuaHaiDonVi(int soLuong, DonViTinh donViTinhCu, 
                                             DonViTinh donViTinhMoi) {
        if (donViTinhCu == null || donViTinhMoi == null) return soLuong;
        
        // Bước 1: Quy về đơn vị cơ sở
        int soLuongCoSo = quyDoiVeDonViCoSo(soLuong, donViTinhCu);
        
        // Bước 2: Quy đổi sang đơn vị mới
        return quyDoiTuDonViCoSo(soLuongCoSo, donViTinhMoi);
    }
    
    /**
     * Tính giá theo đơn vị cơ sở
     * Dùng khi giá bán theo hộp nhưng muốn biết giá 1 viên
     * 
     * @param giaBan Giá bán hiện tại
     * @param donViTinh Đơn vị tính hiện tại
     * @return Giá theo đơn vị cơ sở
     */
    public static double tinhGiaDonViCoSo(double giaBan, DonViTinh donViTinh) {
        if (donViTinh == null || donViTinh.getTyLeQuyDoi() == 0) {
            return giaBan;
        }
        return giaBan / donViTinh.getTyLeQuyDoi();
    }
    
    /**
     * Tính giá theo đơn vị mới
     * Dùng khi biết giá 1 viên, muốn tính giá 1 hộp
     * 
     * @param giaCoSo Giá đơn vị cơ sở
     * @param donViTinhMoi Đơn vị tính mới
     * @return Giá theo đơn vị mới
     */
    public static double tinhGiaDonViMoi(double giaCoSo, DonViTinh donViTinhMoi) {
        if (donViTinhMoi == null) return giaCoSo;
        return giaCoSo * donViTinhMoi.getTyLeQuyDoi();
    }
    
    /**
     * Tính thành tiền với quy đổi đơn vị
     * Dùng khi nhập theo hộp nhưng giá theo viên (hoặc ngược lại)
     * 
     * @param soLuong Số lượng nhập
     * @param donViNhap Đơn vị nhập
     * @param donGia Đơn giá
     * @param donViGia Đơn vị của giá
     * @return Thành tiền
     */
    public static double tinhThanhTien(int soLuong, DonViTinh donViNhap, 
                                        double donGia, DonViTinh donViGia) {
        // Nếu cùng đơn vị thì tính trực tiếp
        if (donViNhap == null || donViGia == null || 
            donViNhap.getMa().equals(donViGia.getMa())) {
            return soLuong * donGia;
        }
        
        // Quy đổi số lượng về cùng đơn vị với giá
        double soLuongQuyDoi = quyDoiGiuaHaiDonVi(soLuong, donViNhap, donViGia);
        
        return soLuongQuyDoi * donGia;
    }
    
    /**
     * Hiển thị số lượng tồn kho theo đơn vị mong muốn
     * 
     * @param soLuongCoSo Số lượng tồn (đơn vị cơ sở)
     * @param donViTinhHienThi Đơn vị muốn hiển thị
     * @return Chuỗi hiển thị (ví dụ: "5 hộp", "50.5 viên")
     */
    public static String hienThiSoLuong(int soLuongCoSo, DonViTinh donViTinhHienThi) {
        if (donViTinhHienThi == null) {
            return String.valueOf(soLuongCoSo);
        }
        
        double soLuongHienThi = quyDoiTuDonViCoSo(soLuongCoSo, donViTinhHienThi);
        
        // Làm tròn nếu là số nguyên
        if (soLuongHienThi == (int) soLuongHienThi) {
            return String.format("%d %s", 
                (int) soLuongHienThi, 
                donViTinhHienThi.getTenDonViTinh());
        } else {
            return String.format("%.2f %s", 
                soLuongHienThi, 
                donViTinhHienThi.getTenDonViTinh());
        }
    }
}