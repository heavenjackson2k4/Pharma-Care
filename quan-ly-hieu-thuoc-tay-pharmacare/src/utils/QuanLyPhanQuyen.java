package utils;

import java.util.*;

/**
 * Class quản lý phân quyền truy cập chức năng theo vai trò
 * 
 * @author PharmaCare Team
 * @version 1.0
 */
public class QuanLyPhanQuyen {
    
    // Định nghĩa các vai trò
    public static final String VAI_TRO_QUAN_LY = "Nhân viên quản lý";
    public static final String VAI_TRO_BAN_HANG = "Nhân viên bán hàng";
    
    // Map lưu menu được phép truy cập theo vai trò
    private static final Map<String, Set<String>> MENU_THEO_VAI_TRO = new HashMap<>();
    
    // Map lưu submenu được phép truy cập theo vai trò
    private static final Map<String, Set<String>> SUBMENU_THEO_VAI_TRO = new HashMap<>();
    
    static {
        khoiTaoPhanQuyen();
    }
    
    /**
     * Khởi tạo cấu hình phân quyền cho từng vai trò
     */
    private static void khoiTaoPhanQuyen() {
        // ============ NHÂN VIÊN BÁN HÀNG ============
        Set<String> menuBanHang = new HashSet<>(Arrays.asList(
            "Hóa đơn",
            "Thuốc",
            "Nhân viên", 
            "Khách hàng"
        ));
        MENU_THEO_VAI_TRO.put(VAI_TRO_BAN_HANG, menuBanHang);
        
        Set<String> submenuBanHang = new HashSet<>(Arrays.asList(
            // Hóa đơn
            "Tìm kiếm hóa đơn",
            "Thống kê doanh thu",
            
            // Thuốc
            "Tìm kiếm thuốc",
            "Thống kê thuốc",
            
            // Khách hàng
            "Thêm khách hàng",
            "Tìm kiếm khách hàng",
            "Xem lịch sử mua thuốc",
            
            // Giao dịch
            "Tạo hóa đơn",
            "Tạo phiếu đặt trước",
            "Tạo phiếu đổi thuốc",
            "Tạo phiếu hoàn trả thuốc"
        ));
        SUBMENU_THEO_VAI_TRO.put(VAI_TRO_BAN_HANG, submenuBanHang);
        
        // ============ NHÂN VIÊN QUẢN LÝ ============
        Set<String> menuQuanLy = new HashSet<>(Arrays.asList(
            "Hóa đơn",
            "Thuốc",
            "Nhân viên",
            "Khách hàng",
            "Nhà cung cấp",
            "Nhà sản xuất",
            "Tài khoản"
        ));
        MENU_THEO_VAI_TRO.put(VAI_TRO_QUAN_LY, menuQuanLy);
        
        // Quản lý có tất cả quyền - để null để đánh dấu full access
        SUBMENU_THEO_VAI_TRO.put(VAI_TRO_QUAN_LY, null);
    }
    
    /**
     * Kiểm tra xem vai trò có được phép truy cập menu không
     */
    public static boolean kiemTraQuyenTruyCap(String vaiTro, String tenMenu) {
        if (vaiTro == null || tenMenu == null) {
            return false;
        }
        
        // Quản lý có full quyền
        if (VAI_TRO_QUAN_LY.equalsIgnoreCase(vaiTro)) {
            return true;
        }
        
        Set<String> menuChoPhep = MENU_THEO_VAI_TRO.get(vaiTro);
        return menuChoPhep != null && menuChoPhep.contains(tenMenu);
    }
    
    /**
     * Kiểm tra xem vai trò có được phép truy cập submenu không
     */
    public static boolean kiemTraQuyenTruyCapSubmenu(String vaiTro, String tenSubmenu) {
        if (vaiTro == null || tenSubmenu == null) {
            return false;
        }
        
        // Quản lý có full quyền
        if (VAI_TRO_QUAN_LY.equalsIgnoreCase(vaiTro)) {
            return true;
        }
        
        Set<String> submenuChoPhep = SUBMENU_THEO_VAI_TRO.get(vaiTro);
        return submenuChoPhep != null && submenuChoPhep.contains(tenSubmenu);
    }
    
    /**
     * Lấy danh sách menu được phép truy cập theo vai trò
     */
    public static Set<String> layDanhSachMenuChoPhep(String vaiTro) {
        if (vaiTro == null) {
            return Collections.emptySet();
        }
        
        Set<String> menu = MENU_THEO_VAI_TRO.get(vaiTro);
        return menu != null ? menu : Collections.emptySet();
    }
    
    /**
     * Lấy danh sách submenu được phép truy cập theo vai trò
     */
    public static Set<String> layDanhSachSubmenuChoPhep(String vaiTro) {
        if (vaiTro == null) {
            return Collections.emptySet();
        }
        
        // Quản lý có tất cả quyền
        if (VAI_TRO_QUAN_LY.equalsIgnoreCase(vaiTro)) {
            return null; // null = full access
        }
        
        Set<String> submenu = SUBMENU_THEO_VAI_TRO.get(vaiTro);
        return submenu != null ? submenu : Collections.emptySet();
    }
    
    /**
     * Kiểm tra vai trò có phải là quản lý không
     */
    public static boolean laQuanLy(String vaiTro) {
        return VAI_TRO_QUAN_LY.equalsIgnoreCase(vaiTro);
    }
    
    /**
     * Kiểm tra vai trò có phải là nhân viên bán hàng không
     */
    public static boolean laNhanVienBanHang(String vaiTro) {
        return VAI_TRO_BAN_HANG.equalsIgnoreCase(vaiTro);
    }
}