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

import entity.ChiTietPhieuNhap;
import entity.DonViTinh;
import entity.PhieuNhap;
import entity.Thuoc;

public class XuatPhieuNhapPDF {

    // ==== FONT UNICODE (cache sau khi init) ====
    private static Font FONT_TITLE;
    private static Font FONT_SUBTITLE;
    private static Font FONT_TABLE_HEADER;
    private static Font FONT_TABLE_CELL;
    private static Font FONT_TIEN_DAM;
    private static Font FONT_PHARMACY_NAME;

    private static final BaseColor HEADER_BG = new BaseColor(80, 81, 219);
    private static final DecimalFormat DF = new DecimalFormat("#,###");

    private static void initFonts() throws Exception {
        if (FONT_TITLE != null) return;

        String fontPath = "C:\\Windows\\Fonts\\arial.ttf";
        BaseFont base = BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

        FONT_TITLE = new Font(base, 14, Font.BOLD, BaseColor.BLACK);
        FONT_SUBTITLE = new Font(base, 11, Font.NORMAL, BaseColor.BLACK);
        FONT_TABLE_HEADER = new Font(base, 10, Font.BOLD, BaseColor.WHITE);
        FONT_TABLE_CELL = new Font(base, 10, Font.NORMAL, BaseColor.BLACK);
        FONT_TIEN_DAM = new Font(base, 11, Font.BOLD, BaseColor.BLACK);
        FONT_PHARMACY_NAME = new Font(base, 13, Font.BOLD, new BaseColor(80, 81, 219));
    }

    // PUBLIC API: xuất phiếu nhập theo đường dẫn
    public static void xuatPhieuNhapPDF(PhieuNhap phieuNhap, List<ChiTietPhieuNhap> dsChiTiet, File fileOut) {
        if (phieuNhap == null) {
            JOptionPane.showMessageDialog(null, "Không có dữ liệu phiếu nhập để xuất!", "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        File fileDich = fileOut;
        if (fileDich == null || fileDich.isDirectory()) {
            String fallbackTen = (phieuNhap.getMa() != null ? phieuNhap.getMa() : "PN_UNKNOWN") + ".pdf";
            fileDich = new File(fallbackTen);
        } else {
            if (!fileDich.getName().toLowerCase().endsWith(".pdf")) {
                fileDich = new File(fileDich.getAbsolutePath() + ".pdf");
            }
        }

        xuatNoiDungPDF(phieuNhap, dsChiTiet, fileDich);
    }

    private static void xuatNoiDungPDF(PhieuNhap phieuNhap, List<ChiTietPhieuNhap> dsChiTiet, File fileDich) {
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

            // --- TIÊU ĐỀ PHIẾU NHẬP ---
            Paragraph tieuDe = new Paragraph("PHIẾU NHẬP THUỐC", FONT_TITLE);
            tieuDe.setAlignment(Element.ALIGN_CENTER);
            document.add(tieuDe);

            Paragraph soPN = new Paragraph("Số: " + safe(phieuNhap.getMa()), FONT_SUBTITLE);
            soPN.setAlignment(Element.ALIGN_CENTER);
            document.add(soPN);
            document.add(Chunk.NEWLINE);

            // --- THÔNG TIN 2 CỘT ---
            PdfPTable tblInfo = new PdfPTable(2);
            tblInfo.setWidthPercentage(100f);
            tblInfo.setSpacingAfter(10f);
            tblInfo.setWidths(new float[] { 50f, 50f });

            String ngayLap = "";
            if (phieuNhap.getThoiGianLap() != null) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
                ngayLap = phieuNhap.getThoiGianLap().format(fmt);
            }

            String nvNhap = (phieuNhap.getNhanVien() != null && phieuNhap.getNhanVien().getHoTen() != null)
                    ? phieuNhap.getNhanVien().getHoTen()
                    : "";

            PdfPCell cellLeft = new PdfPCell();
            cellLeft.setBorder(Rectangle.NO_BORDER);
            cellLeft.addElement(makeInfoLine("Ngày nhập:", ngayLap));
            cellLeft.addElement(makeInfoLine("Nhân viên nhập:", nvNhap));

            String tenNCC = (phieuNhap.getNhaCungCap() != null && phieuNhap.getNhaCungCap().getTenNCC() != null)
                    ? phieuNhap.getNhaCungCap().getTenNCC()
                    : "";
            String sdtNCC = (phieuNhap.getNhaCungCap() != null && phieuNhap.getNhaCungCap().getSdt() != null)
                    ? phieuNhap.getNhaCungCap().getSdt()
                    : "";

            PdfPCell cellRight = new PdfPCell();
            cellRight.setBorder(Rectangle.NO_BORDER);
            cellRight.addElement(makeInfoLine("Nhà cung cấp:", tenNCC));
            cellRight.addElement(makeInfoLine("Số điện thoại:", sdtNCC));

            tblInfo.addCell(cellLeft);
            tblInfo.addCell(cellRight);

            document.add(tblInfo);

            // --- BẢNG CHI TIẾT ---
            PdfPTable tblChiTiet = new PdfPTable(5);
            tblChiTiet.setWidthPercentage(100f);
            tblChiTiet.setWidths(new float[] { 35f, 15f, 15f, 17f, 18f });

            themHeader(tblChiTiet, "Tên thuốc");
            themHeader(tblChiTiet, "Đơn vị tính");
            themHeader(tblChiTiet, "Số lượng");
            themHeader(tblChiTiet, "Đơn giá");
            themHeader(tblChiTiet, "Thành tiền");

            double tongTienThuoc = 0.0;

            for (ChiTietPhieuNhap ct : dsChiTiet) {
                Thuoc thuoc = ct.getThuoc();

                String tenThuoc = (thuoc != null && thuoc.getTenThuoc() != null) ? thuoc.getTenThuoc() : "";

                DonViTinh dvt = (thuoc != null) ? thuoc.getDonViTinh() : null;
                String tenDVT = (dvt != null && dvt.getTenDonViTinh() != null) ? dvt.getTenDonViTinh() : "";

                int soLuong = ct.getSoLuong();
                double donGia = ct.getDonGia();
                double thanhTienDong = soLuong * donGia;
                tongTienThuoc += thanhTienDong;

                themCell(tblChiTiet, tenThuoc, Element.ALIGN_LEFT);
                themCell(tblChiTiet, tenDVT, Element.ALIGN_LEFT);
                themCell(tblChiTiet, String.valueOf(soLuong), Element.ALIGN_CENTER);
                themCell(tblChiTiet, DF.format(donGia), Element.ALIGN_RIGHT);
                themCell(tblChiTiet, DF.format(thanhTienDong), Element.ALIGN_RIGHT);
            }

            document.add(tblChiTiet);

            // Dòng gạch ngang
            LineSeparator separator1 = new LineSeparator();
            separator1.setLineWidth(1f);
            separator1.setPercentage(100f);
            document.add(new Chunk(separator1));
            document.add(Chunk.NEWLINE);

            // --- TỔNG TIỀN (PHẦN 1: Tổng tiền thuốc, Thuế VAT, Chiết khấu) ---
            double tienThueVAT = phieuNhap.getThueVAT();
            double chietKhau = phieuNhap.getChietKhau();
            double tongThanhToan = tongTienThuoc + tienThueVAT - chietKhau;
            if (tongThanhToan < 0)
                tongThanhToan = 0;

            PdfPTable tblTong = new PdfPTable(2);
            tblTong.setWidthPercentage(100f);
            tblTong.setWidths(new float[] { 70f, 30f });

            PdfPCell empty = new PdfPCell(new Phrase(""));
            empty.setBorder(Rectangle.NO_BORDER);

            PdfPCell moneyCell = new PdfPCell();
            moneyCell.setBorder(Rectangle.NO_BORDER);

            moneyCell.addElement(makeTienLine("Tổng tiền thuốc:", DF.format(tongTienThuoc), false));
            moneyCell.addElement(makeTienLine("Thuế VAT:", DF.format(tienThueVAT), false));
            moneyCell.addElement(makeTienLine("Chiết khấu:", DF.format(chietKhau), false));

            tblTong.addCell(empty);
            tblTong.addCell(moneyCell);
            document.add(tblTong);

            // Dòng gạch ngang
            LineSeparator separator2 = new LineSeparator();
            separator2.setLineWidth(1f);
            separator2.setPercentage(100f);
            document.add(new Chunk(separator2));
            document.add(Chunk.NEWLINE);

            // --- TỔNG TIỀN (PHẦN 2: Tổng thanh toán, Tiền đã trả) ---
            double tienDaTra = phieuNhap.getTienDaTra();
            double conLai = tongThanhToan - tienDaTra;
            if (conLai < 0)
                conLai = 0;

            PdfPTable tblFinal = new PdfPTable(2);
            tblFinal.setWidthPercentage(100f);
            tblFinal.setWidths(new float[] { 70f, 30f });

            PdfPCell emptyFinal = new PdfPCell(new Phrase(""));
            emptyFinal.setBorder(Rectangle.NO_BORDER);

            PdfPCell finalMoneyCell = new PdfPCell();
            finalMoneyCell.setBorder(Rectangle.NO_BORDER);

            finalMoneyCell.addElement(makeTienLine("Tổng thanh toán:", DF.format(tongThanhToan), true));
            finalMoneyCell.addElement(makeTienLine("Tiền đã trả:", DF.format(tienDaTra), false));
            finalMoneyCell.addElement(makeTienLine("Còn lại:", DF.format(conLai), false));

            tblFinal.addCell(emptyFinal);
            tblFinal.addCell(finalMoneyCell);

            document.add(tblFinal);

            // --- GHI CHÚ (nếu có) ---
            if (phieuNhap.getGhiChu() != null && !phieuNhap.getGhiChu().trim().isEmpty()) {
                document.add(Chunk.NEWLINE);
                Paragraph pGhiChu = new Paragraph("Ghi chú: " + phieuNhap.getGhiChu(), FONT_SUBTITLE);
                document.add(pGhiChu);
            }

            System.out.println("✓ Xuất PDF thành công: " + fileDich.getAbsolutePath());

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi xuất PDF: " + ex.getMessage(), "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            if (document != null && document.isOpen()) {
                document.close();
            }
        }
    }

    // ================= HELPERS =================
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
        Paragraph p = new Paragraph(label + " " + value, f);
        p.setAlignment(Element.ALIGN_RIGHT);
        p.setSpacingAfter(4f);
        return p;
    }

    private static String safe(String s) {
        return (s == null ? "" : s);
    }
}