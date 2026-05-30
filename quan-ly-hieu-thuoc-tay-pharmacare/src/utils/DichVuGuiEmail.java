package utils;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

// Dịch vụ gửi email cho hệ thống
public class DichVuGuiEmail {
    
    // Cấu hình email gửi
    private static final String EMAIL_GUI = "pharmacare.hcmc@gmail.com";
    private static final String MAT_KHAU_EMAIL = "lmua kunu cutr aesp";
    
    // Gửi mã PIN qua email
    public static boolean guiMaPIN(String emailNhan, String maPIN, String tenNhanVien) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");
            props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
            
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(EMAIL_GUI, MAT_KHAU_EMAIL);
                }
            });
            
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_GUI, "PharmaCare System"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(emailNhan));
            message.setSubject("Mã PIN thiết lập mật khẩu - PharmaCare");
            
            String noiDung = taoNoiDungEmail(maPIN, tenNhanVien);
            message.setContent(noiDung, "text/html; charset=UTF-8");
            
            Transport.send(message);
            
            System.out.println("✓ Đã gửi mã PIN đến email: " + emailNhan);
            return true;
            
        } catch (Exception e) {
            System.err.println("✗ Lỗi gửi email: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Tạo nội dung email HTML
    private static String taoNoiDungEmail(String maPIN, String tenNhanVien) {
        return String.format(
            "<html><body style='font-family: Arial, sans-serif;'>" +
            "<div style='max-width: 600px; margin: 0 auto; padding: 20px;'>" +
            "<h2>Thiết lập mật khẩu - PharmaCare</h2>" +
            "<p>Xin chào <strong>%s</strong>,</p>" +
            "<p>Bạn đã yêu cầu thiết lập lại mật khẩu. Đây là mã PIN của bạn:</p>" +
            "<div style='background-color: #f3f4f6; padding: 20px; text-align: center; font-size: 32px; font-weight: bold; letter-spacing: 5px;'>" +
            "%s" +
            "</div>" +
            "<p style='color: #dc2626; font-weight: bold;'>Mã PIN có hiệu lực trong 10 phút</p>" +
            "<p style='color: #6b7280;'>Nếu bạn không yêu cầu thiết lập lại mật khẩu, vui lòng bỏ qua email này.</p>" +
            "<hr style='margin-top: 30px; border: none; border-top: 1px solid #e5e7eb;'/>" +
            "<p style='font-size: 12px; color: #9ca3af;'>Email này được gửi tự động từ hệ thống PharmaCare. Vui lòng không trả lời email này.</p>" +
            "</div></body></html>",
            tenNhanVien, maPIN
        );
    }
}