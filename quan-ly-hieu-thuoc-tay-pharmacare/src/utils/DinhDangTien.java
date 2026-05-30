package utils;

import java.text.NumberFormat;
import java.util.Locale;

public class DinhDangTien {
    private static final NumberFormat dinhDang = NumberFormat.getInstance(new Locale("vi", "VN"));
    
    /**
     * Định dạng số tiền thành chuỗi có dấu phân cách
     * VD: 1000000 -> "1.000.000"
     */
    public static String dinhDang(double soTien) {
        return dinhDang.format(soTien);
    }
    
    /**
     * Chuyển chuỗi tiền có định dạng thành số
     * VD: "1.000.000" -> 1000000
     */
    public static double chuyenThanhSo(String chuoiTien) {
        try {
            String chuoiSach = chuoiTien.replace(".", "").replace(",", "").trim();
            return Double.parseDouble(chuoiSach);
        } catch (Exception e) {
            return 0;
        }
    }
    
    /**
     * Kiểm tra chuỗi có phải là số hợp lệ không
     */
    public static boolean laSoHopLe(String chuoi) {
        try {
            chuyenThanhSo(chuoi);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}