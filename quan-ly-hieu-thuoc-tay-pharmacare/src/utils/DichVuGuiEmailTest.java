package utils;

// Mock service để test - In mã PIN ra console thay vì gửi email
public class DichVuGuiEmailTest {
    
    public static boolean guiMaPIN(String emailNhan, String maPIN, String tenNhanVien) {
        System.out.println("═══════════════════════════════════════");
        System.out.println("📧 EMAIL GỬI ĐẾN: " + emailNhan);
        System.out.println("👤 TÊN NHÂN VIÊN: " + tenNhanVien);
        System.out.println("🔐 MÃ PIN: " + maPIN);
        System.out.println("⏰ THỜI HẠN: 10 phút");
        System.out.println("═══════════════════════════════════════");
        return true;
    }
}