package utils;

import org.apache.batik.transcoder.TranscoderException;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.ImageTranscoder;

import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayInputStream;

public class TaiIconSVG {
    
    // Method với màu mặc định (không đổi màu)
    public static ImageIcon taiIconSVG(String duongDan, int chieuRong, int chieuCao) {
        return taiIconSVG(duongDan, chieuRong, chieuCao, null);
    }
    
    // Method với tham số màu
    public static ImageIcon taiIconSVG(String duongDan, int chieuRong, int chieuCao, Color mau) {
        try {
            BufferedImage hinhAnh = taiSVG(duongDan, chieuRong, chieuCao, mau);
            return new ImageIcon(hinhAnh);
        } catch (Exception loi) {
            System.err.println("Lỗi khi tải SVG: " + duongDan);
            loi.printStackTrace();
            return null;
        }
    }
    
    // Method load SVG với màu
    public static BufferedImage taiSVG(String duongDan, int chieuRong, int chieuCao, Color mau) 
            throws IOException, TranscoderException {
        
        InputStream duLieuVao = TaiIconSVG.class.getResourceAsStream(duongDan);
        if (duLieuVao == null) {
            throw new IOException("Không tìm thấy file SVG: " + duongDan);
        }
        
        // Đọc nội dung SVG
        String svgContent = docNoiDungSVG(duLieuVao);
        duLieuVao.close();
        
        // Thay đổi màu nếu có
        if (mau != null) {
            svgContent = thayDoiMauSVG(svgContent, mau);
        }
        
        // Convert lại thành InputStream
        InputStream svgStream = new ByteArrayInputStream(svgContent.getBytes("UTF-8"));
        TranscoderInput nguonVao = new TranscoderInput(svgStream);
        
        BoChuyenDoiHinhAnh boChuyenDoi = new BoChuyenDoiHinhAnh();
        boChuyenDoi.addTranscodingHint(ImageTranscoder.KEY_WIDTH, (float) chieuRong);
        boChuyenDoi.addTranscodingHint(ImageTranscoder.KEY_HEIGHT, (float) chieuCao);
        
        boChuyenDoi.transcode(nguonVao, null);
        svgStream.close();
        
        return boChuyenDoi.layHinhAnh();
    }
    
    // Đọc nội dung SVG thành String
    private static String docNoiDungSVG(InputStream input) throws IOException {
        StringBuilder content = new StringBuilder();
        byte[] buffer = new byte[1024];
        int length;
        
        while ((length = input.read(buffer)) != -1) {
            content.append(new String(buffer, 0, length, "UTF-8"));
        }
        
        return content.toString();
    }
    
    // Thay đổi màu trong SVG
    private static String thayDoiMauSVG(String svgContent, Color mau) {
        // Convert Color thành hex string
        String hexColor = String.format("#%02x%02x%02x", mau.getRed(), mau.getGreen(), mau.getBlue());
        
        // Thay thế các thuộc tính màu phổ biến
        // fill="..." hoặc fill='...'
        svgContent = svgContent.replaceAll("fill=\"[^\"]*\"", "fill=\"" + hexColor + "\"");
        svgContent = svgContent.replaceAll("fill='[^']*'", "fill='" + hexColor + "'");
        
        // stroke="..." hoặc stroke='...'
        svgContent = svgContent.replaceAll("stroke=\"[^\"]*\"", "stroke=\"" + hexColor + "\"");
        svgContent = svgContent.replaceAll("stroke='[^']*'", "stroke='" + hexColor + "'");
        
        // Xử lý style attribute có fill hoặc stroke
        svgContent = svgContent.replaceAll("fill:\\s*[^;\"']*", "fill:" + hexColor);
        svgContent = svgContent.replaceAll("stroke:\\s*[^;\"']*", "stroke:" + hexColor);
        
        return svgContent;
    }
    
    // Inner class
    private static class BoChuyenDoiHinhAnh extends ImageTranscoder {
        private BufferedImage hinhAnh;
        
        @Override
        public BufferedImage createImage(int chieuRong, int chieuCao) {
            hinhAnh = new BufferedImage(chieuRong, chieuCao, BufferedImage.TYPE_INT_ARGB);
            return hinhAnh;
        }
        
        @Override
        public void writeImage(BufferedImage anhVao, TranscoderOutput nguonRa) {
            this.hinhAnh = anhVao;
        }
        
        public BufferedImage layHinhAnh() {
            return hinhAnh;
        }
    }
}