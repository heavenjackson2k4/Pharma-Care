package utils;

import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JOptionPane;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;

import entity.ChiTietPhieuHoanTraThuoc;
import entity.DonViTinh;
import entity.PhieuHoanTraThuoc;
import entity.Thuoc;

/**
 * Class xuất phiếu hoàn trả thuốc ra file PDF
 */
public class XuatPhieuHoanTraPDF {

    // ==== FONT UNICODE (cache sau khi init) ====
    private static Font FONT_TITLE;
    private static Font FONT_SUBTITLE;
    private static Font FONT_TABLE_HEADER;
    private static Font FONT_TABLE_CELL;
    private static Font FONT_TIEN_DAM;
    private static Font FONT_PHARMACY_NAME;

    private static final BaseColor HEADER_BG = new BaseColor(220, 53, 69); // Màu đỏ cho phiếu hoàn trả
    private static final DecimalFormat DF = new DecimalFormat("#,###");

    private static void initFonts() throws Exception {
        if (FONT_TITLE != null) return; // tránh init lại nhiều lần

        String fontPath = "C:\\Windows\\Fonts\\arial.ttf";

        BaseFont base = BaseFont.createFont(
                fontPath,
                BaseFont.IDENTITY_H,
                BaseFont.EMBEDDED
        );

        FONT_TITLE        = new Font(base, 14, Font.BOLD, BaseColor.BLACK);
        FONT_SUBTITLE     = new Font(base, 11, Font.NORMAL, BaseColor.BLACK);
        FONT_TABLE_HEADER = new Font(base, 10, Font.BOLD, BaseColor.WHITE);
        FONT_TABLE_CELL   = new Font(base, 10, Font.NORMAL, BaseColor.BLACK);
        FONT_TIEN_DAM     = new Font(base, 11, Font.BOLD, BaseColor.BLACK);
        FONT_PHARMACY_NAME = new Font(base, 13, Font.BOLD, new BaseColor(220, 53, 69));
    }

    // =========================================================================
    // PUBLIC API #1: xuất theo đường dẫn CHỌN BẰNG JFileChooser
    // =========================================================================
    public static void xuatPhieuHoanTraPDF(
            PhieuHoanTraThuoc phieuHoanTra,
            List<ChiTietPhieuHoanTraThuoc> dsChiTiet,
            File fileOut
    ) {
        if (phieuHoanTra == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "Không có dữ liệu phiếu hoàn trả để xuất!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        File fileDich = fileOut;
        if (fileDich == null || fileDich.isDirectory()) {
            String fallbackTen = (phieuHoanTra.getMa() != null ? phieuHoanTra.getMa() : "PHT_UNKNOWN") + ".pdf";
            fileDich = new File(fallbackTen);
        } else {
            if (!fileDich.getName().toLowerCase().endsWith(".pdf")) {
                fileDich = new File(fileDich.getAbsolutePath() + ".pdf");
            }
        }

        xuatNoiDungPDF(phieuHoanTra, dsChiTiet, fileDich, true);
    }

    // =========================================================================
    // PUBLIC API #2: auto quăng vô thư mục /pdf của project
    // =========================================================================
    public static void xuatPhieuHoanTraPDF(
            PhieuHoanTraThuoc phieuHoanTra,
            List<ChiTietPhieuHoanTraThuoc> dsChiTiet
    ) {
        if (phieuHoanTra == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "Không có dữ liệu phiếu hoàn trả để xuất!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            String projectDir = System.getProperty("user.dir");
            File thuMucPDF = new File(projectDir, "pdf");
            if (!thuMucPDF.exists()) thuMucPDF.mkdirs();

            String tenFile = (phieuHoanTra.getMa() != null ? phieuHoanTra.getMa() : "PHT_UNKNOWN") + ".pdf";
            File fileDich = new File(thuMucPDF, tenFile);

            xuatNoiDungPDF(phieuHoanTra, dsChiTiet, fileDich, false);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Lỗi tạo thư mục pdf: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================================
    // HÀM DÙNG CHUNG: render PDF ra fileDich
    // =========================================================================
    private static void xuatNoiDungPDF(
            PhieuHoanTraThuoc phieuHoanTra,
            List<ChiTietPhieuHoanTraThuoc> dsChiTiet,
            File fileDich,
            boolean showPathChoUser
    ) {
        Document document = null;
        try {
            initFonts();

            document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, new FileOutputStream(fileDich));
            document.open();

            // --- TÊN NHÀ THUỐC ---
            Paragraph pPharmacy = new Paragraph("Nhà thuốc PharmaCare", FONT_PHARMACY_NAME);
            pPharmacy.setAlignment(Element.ALIGN_CENTER);
            pPharmacy.setSpacingAfter(8f);
            document.add(pPharmacy);

            // --- TIÊU ĐỀ PHIẾU HOÀN TRẢ ---
            Paragraph tieuDe = new Paragraph("PHIẾU HOÀN TRẢ THUỐC", FONT_TITLE);
            tieuDe.setAlignment(Element.ALIGN_CENTER);
            document.add(tieuDe);

            Paragraph soPhieu = new Paragraph("Số: " + safe(phieuHoanTra.getMa()), FONT_SUBTITLE);
            soPhieu.setAlignment(Element.ALIGN_CENTER);
            document.add(soPhieu);
            document.add(Chunk.NEWLINE);

            // --- THÔNG TIN PHIẾU (2 cột) ---
            PdfPTable tblInfo = new PdfPTable(2);
            tblInfo.setWidthPercentage(100f);
            tblInfo.setSpacingAfter(10f);
            tblInfo.setWidths(new float[]{50f, 50f});

            String ngayLap = "";
            if (phieuHoanTra.getThoiGianLap() != null) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
                ngayLap = phieuHoanTra.getThoiGianLap().format(fmt);
            }
            String nvXuLy = (phieuHoanTra.getNhanVien() != null
                    && phieuHoanTra.getNhanVien().getHoTen() != null)
                    ? phieuHoanTra.getNhanVien().getHoTen()
                    : "";

            PdfPCell cellLeft = new PdfPCell();
            cellLeft.setBorder(Rectangle.NO_BORDER);
            cellLeft.addElement(makeInfoLine("Ngày hoàn trả:", ngayLap));
            cellLeft.addElement(makeInfoLine("NV xử lý:", nvXuLy));
            
            // Thêm mã hóa đơn gốc
            String maHoaDon = (phieuHoanTra.getHoaDon() != null 
                    && phieuHoanTra.getHoaDon().getMa() != null)
                    ? phieuHoanTra.getHoaDon().getMa()
                    : "";
            cellLeft.addElement(makeInfoLine("Mã hóa đơn:", maHoaDon));

            String tenKH = (phieuHoanTra.getKhachHang() != null
                    && phieuHoanTra.getKhachHang().getHoTen() != null)
                    ? phieuHoanTra.getKhachHang().getHoTen()
                    : "";
            String sdtKH = (phieuHoanTra.getKhachHang() != null
                    && phieuHoanTra.getKhachHang().getSdt() != null)
                    ? phieuHoanTra.getKhachHang().getSdt()
                    : "";

            PdfPCell cellRight = new PdfPCell();
            cellRight.setBorder(Rectangle.NO_BORDER);
            cellRight.addElement(makeInfoLine("Khách hàng:", tenKH));
            cellRight.addElement(makeInfoLine("Số điện thoại:", sdtKH));

            tblInfo.addCell(cellLeft);
            tblInfo.addCell(cellRight);

            document.add(tblInfo);

            // --- BẢNG CHI TIẾT THUỐC HOÀN TRẢ ---
            PdfPTable tblChiTiet = new PdfPTable(5);
            tblChiTiet.setWidthPercentage(100f);
            tblChiTiet.setWidths(new float[]{35f, 15f, 15f, 17f, 18f});

            themHeader(tblChiTiet, "Tên thuốc");
            themHeader(tblChiTiet, "Đơn vị tính");
            themHeader(tblChiTiet, "Số lượng");
            themHeader(tblChiTiet, "Đơn giá");
            themHeader(tblChiTiet, "Thành tiền");

            double tongTienHoanTra = 0.0;

            for (ChiTietPhieuHoanTraThuoc ct : dsChiTiet) {
                Thuoc thuoc = ct.getThuoc();

                String tenThuoc = (thuoc != null && thuoc.getTenThuoc() != null)
                        ? thuoc.getTenThuoc()
                        : "";

                DonViTinh dvt = (thuoc != null) ? thuoc.getDonViTinh() : null;
                String tenDVT = (dvt != null && dvt.getTenDonViTinh() != null)
                        ? dvt.getTenDonViTinh()
                        : "";

                int soLuong = ct.getSoLuong();
                double donGia = ct.getDonGia();

                double thanhTienDong = soLuong * donGia;
                tongTienHoanTra += thanhTienDong;

                themCell(tblChiTiet, tenThuoc, Element.ALIGN_LEFT);
                themCell(tblChiTiet, tenDVT, Element.ALIGN_CENTER);
                themCell(tblChiTiet, String.valueOf(soLuong), Element.ALIGN_CENTER);
                themCell(tblChiTiet, DF.format(donGia), Element.ALIGN_RIGHT);
                themCell(tblChiTiet, DF.format(thanhTienDong), Element.ALIGN_RIGHT);
            }

            document.add(tblChiTiet);

            // Dòng gạch ngang sau bảng chi tiết
            LineSeparator separator1 = new LineSeparator();
            separator1.setLineWidth(1f);
            separator1.setPercentage(100f);
            document.add(new Chunk(separator1));
            document.add(Chunk.NEWLINE);

            // --- TỔNG TIỀN HOÀN TRẢ ---
            PdfPTable tblTong = new PdfPTable(2);
            tblTong.setWidthPercentage(100f);
            tblTong.setWidths(new float[]{70f, 30f});

            PdfPCell empty = new PdfPCell(new Phrase(""));
            empty.setBorder(Rectangle.NO_BORDER);

            PdfPCell moneyCell = new PdfPCell();
            moneyCell.setBorder(Rectangle.NO_BORDER);
            moneyCell.addElement(makeTienLine("Tổng tiền hoàn trả:", DF.format(tongTienHoanTra), true));

            tblTong.addCell(empty);
            tblTong.addCell(moneyCell);
            document.add(tblTong);

            // --- GHI CHÚ (nếu có) ---
            String ghiChu = safe(phieuHoanTra.getGhiChu());
            if (!ghiChu.isEmpty()) {
                document.add(Chunk.NEWLINE);
                Paragraph pGhiChu = new Paragraph("Ghi chú: " + ghiChu, FONT_SUBTITLE);
                pGhiChu.setSpacingBefore(10f);
                document.add(pGhiChu);
            }

            // --- CHỮ KÝ ---
            document.add(Chunk.NEWLINE);
            document.add(Chunk.NEWLINE);
            
            PdfPTable tblChuKy = new PdfPTable(2);
            tblChuKy.setWidthPercentage(100f);
            tblChuKy.setWidths(new float[]{50f, 50f});
            
            PdfPCell cellKhachHang = new PdfPCell();
            cellKhachHang.setBorder(Rectangle.NO_BORDER);
            Paragraph pKH = new Paragraph("Khách hàng", FONT_SUBTITLE);
            pKH.setAlignment(Element.ALIGN_CENTER);
            cellKhachHang.addElement(pKH);
            
            PdfPCell cellNhanVien = new PdfPCell();
            cellNhanVien.setBorder(Rectangle.NO_BORDER);
            Paragraph pNV = new Paragraph("Nhân viên xử lý", FONT_SUBTITLE);
            pNV.setAlignment(Element.ALIGN_CENTER);
            cellNhanVien.addElement(pNV);
            
            tblChuKy.addCell(cellKhachHang);
            tblChuKy.addCell(cellNhanVien);
            document.add(tblChuKy);

            // Báo thành công
            if (showPathChoUser) {
                JOptionPane.showMessageDialog(
                        null,
                        "Xuất phiếu hoàn trả thành công!\nFile: " + fileDich.getAbsolutePath(),
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                System.out.println("✓ Xuất phiếu hoàn trả PDF: " + fileDich.getAbsolutePath());
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    null,
                    "Lỗi xuất phiếu hoàn trả PDF: " + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        } finally {
            if (document != null && document.isOpen()) {
                document.close();
            }
        }
    }

    // ================= HELPER METHODS =================
    private static Paragraph makeInfoLine(String label, String value) {
        Paragraph p = new Paragraph(label + " " + safe(value), FONT_SUBTITLE);
        p.setSpacingAfter(4f);
        return p;
    }

    private static void themHeader(PdfPTable tbl, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FONT_TABLE_HEADER));
        cell.setBackgroundColor(HEADER_BG);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(5f);
        tbl.addCell(cell);
    }

    private static void themCell(PdfPTable tbl, String text, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(safe(text), FONT_TABLE_CELL));
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(5f);
        tbl.addCell(cell);
    }

    private static Paragraph makeTienLine(String label, String value, boolean bold) {
        Font f = bold ? FONT_TIEN_DAM : FONT_SUBTITLE;
        
        // Sử dụng non-breaking space (\u00A0) thay vì space thông thường
        // để chữ "đ" KHÔNG BAO GIỜ bị tách khỏi số tiền
        String valueWithCurrency = value + "\u00A0đ";
        
        Paragraph p = new Paragraph();
        p.add(new Chunk(label + " ", f));
        p.add(new Chunk(valueWithCurrency, f));
        p.setAlignment(Element.ALIGN_RIGHT);
        p.setSpacingAfter(4f);
        
        return p;
    }

    private static String safe(String s) {
        return (s == null ? "" : s);
    }
}