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


import entity.ChiTietPhieuDatTruoc;
import entity.DonViTinh;
import entity.PhieuDatTruoc;
import entity.Thuoc;

public class XuatPhieuDatTruocPDF {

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
        if (FONT_TITLE != null) return; // tránh init lại nhiều lần

        String fontPath = "C:\\Windows\\Fonts\\arial.ttf";

        BaseFont base = BaseFont.createFont(
                fontPath,
                BaseFont.IDENTITY_H,
                BaseFont.EMBEDDED
        );

        FONT_TITLE = new Font(base, 14, Font.BOLD, BaseColor.BLACK);
        FONT_SUBTITLE = new Font(base, 11, Font.NORMAL, BaseColor.BLACK);
        FONT_TABLE_HEADER = new Font(base, 10, Font.BOLD, BaseColor.WHITE);
        FONT_TABLE_CELL = new Font(base, 10, Font.NORMAL, BaseColor.BLACK);
        FONT_TIEN_DAM = new Font(base, 11, Font.BOLD, BaseColor.BLACK);
        FONT_PHARMACY_NAME = new Font(base, 13, Font.BOLD, new BaseColor(80, 81, 219));
    }

    // =========================================================================
    // PUBLIC API #1: xuất theo đường dẫn CHỌN BẰNG JFileChooser
    // =========================================================================
    public static void xuatPhieuDatTruocPDF(
            PhieuDatTruoc phieuDatTruoc,
            List<ChiTietPhieuDatTruoc> dsChiTiet,
            File fileOut
    ) {
        if (phieuDatTruoc == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "Không có dữ liệu phiếu đặt trước để xuất!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // nếu user không chọn file hoặc chọn thư mục -> tự đặt tên mặc định
        File fileDich = fileOut;
        if (fileDich == null || fileDich.isDirectory()) {
            String fallbackTen = (phieuDatTruoc.getMa() != null ? phieuDatTruoc.getMa() : "PDTT_UNKNOWN") + ".pdf";
            fileDich = new File(fallbackTen);
        } else {
            // nếu họ quên gõ .pdf thì mình thêm vô
            if (!fileDich.getName().toLowerCase().endsWith(".pdf")) {
                fileDich = new File(fileDich.getAbsolutePath() + ".pdf");
            }
        }

        xuatNoiDungPDF(phieuDatTruoc, dsChiTiet, fileDich, true);
    }

    // =========================================================================
    // PUBLIC API #2: auto quăng vô thư mục /pdf của project (dùng nội bộ)
    // =========================================================================
    public static void xuatPhieuDatTruocPDF(
    		
    		PhieuDatTruoc PhieuDatTruoc,
            List<ChiTietPhieuDatTruoc> danhSachChiTiet
            
    ) {
        if (danhSachChiTiet == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "Không có dữ liệu phiếu đặt trước để xuất!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            String projectDir = System.getProperty("user.dir");
            File thuMucPDF = new File(projectDir, "pdf");
            if (!thuMucPDF.exists()) thuMucPDF.mkdirs();

            String tenFile = (PhieuDatTruoc.getMa() != null ? PhieuDatTruoc.getMa() : "PDTT_UNKNOWN") + ".pdf";
            File fileDich = new File(thuMucPDF, tenFile);

            xuatNoiDungPDF(PhieuDatTruoc, danhSachChiTiet, fileDich, false);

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
            PhieuDatTruoc phieuDatTruoc,
            List<ChiTietPhieuDatTruoc> dsChiTiet,
            File fileDich,
            boolean showPathChoUser
    ) {
        Document document = null;
        try {
            initFonts(); // đảm bảo font OK

            document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, new FileOutputStream(fileDich));
            document.open();

            // --- TRẠNG THÁI ---
            String trangThai = safe(phieuDatTruoc.getTrangThai());
            Paragraph pTrangThai = new Paragraph(trangThai,
                    new Font(FONT_TIEN_DAM.getBaseFont(), 10, Font.BOLD));
            document.add(pTrangThai);
            document.add(Chunk.NEWLINE);

            // --- TÊN NHÀ THUỐC ---
            Paragraph pPharmacy = new Paragraph("Nhà thuốc PharmaCare", FONT_PHARMACY_NAME);
            pPharmacy.setAlignment(Element.ALIGN_CENTER);
            pPharmacy.setSpacingAfter(8f);
            document.add(pPharmacy);

            // --- TIÊU ĐỀ PHIẾU ĐẶT TRƯỚC ---
            Paragraph tieuDe = new Paragraph("PHIẾU ĐẶT TRƯỚC", FONT_TITLE);
            tieuDe.setAlignment(Element.ALIGN_CENTER);
            document.add(tieuDe);

            Paragraph soPhieu = new Paragraph("Số: " + safe(phieuDatTruoc.getMa()), FONT_SUBTITLE);
            soPhieu.setAlignment(Element.ALIGN_CENTER);
            document.add(soPhieu);
            document.add(Chunk.NEWLINE);

            // --- THÔNG TIN TRÊN / DƯỚI (2 cột) ---
            PdfPTable tblInfo = new PdfPTable(2);
            tblInfo.setWidthPercentage(100f);
            tblInfo.setSpacingAfter(10f);
            tblInfo.setWidths(new float[]{50f, 50f});

            String ngayLap = "";
            if (phieuDatTruoc.getThoiGianLap() != null) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
                ngayLap = phieuDatTruoc.getThoiGianLap().format(fmt);
            }
            
            String ngayHen = "";
            if (phieuDatTruoc.getThoiGianLap() != null) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
                ngayHen = phieuDatTruoc.getThoiGianLap().format(fmt);
            }

            String nvLap = (phieuDatTruoc.getNhanVien() != null
                    && phieuDatTruoc.getNhanVien().getHoTen() != null)
                    ? phieuDatTruoc.getNhanVien().getHoTen()
                    : "";

            PdfPCell cellLeft = new PdfPCell();
            cellLeft.setBorder(Rectangle.NO_BORDER);
            cellLeft.addElement(makeInfoLine("Ngày lập:", ngayLap));
            cellLeft.addElement(makeInfoLine("Ngày hẹn:", ngayHen));
            cellLeft.addElement(makeInfoLine("NV lập phiếu:", nvLap));

            String tenKH = (phieuDatTruoc.getKhachHang() != null
                    && phieuDatTruoc.getKhachHang().getHoTen() != null)
                    ? phieuDatTruoc.getKhachHang().getHoTen()
                    : "";
            String sdtKH = (phieuDatTruoc.getKhachHang() != null
                    && phieuDatTruoc.getKhachHang().getSdt() != null)
                    ? phieuDatTruoc.getKhachHang().getSdt()
                    : "";

            PdfPCell cellRight = new PdfPCell();
            cellRight.setBorder(Rectangle.NO_BORDER);
            cellRight.addElement(makeInfoLine("Khách hàng:", tenKH));
            cellRight.addElement(makeInfoLine("Số điện thoại:", sdtKH));

            tblInfo.addCell(cellLeft);
            tblInfo.addCell(cellRight);

            document.add(tblInfo);

            // --- BẢNG CHI TIẾT ---
            PdfPTable tblChiTiet = new PdfPTable(6);
            tblChiTiet.setWidthPercentage(100f);
            tblChiTiet.setWidths(new float[]{28f, 12f, 25f, 10f, 12f, 13f});

            themHeader(tblChiTiet, "Tên thuốc");
            themHeader(tblChiTiet, "Đơn vị tính");
            themHeader(tblChiTiet, "Liều dùng");
            themHeader(tblChiTiet, "Số lượng");
            themHeader(tblChiTiet, "Đơn giá");
            themHeader(tblChiTiet, "Thành tiền");

            double tongThanhTienHang = 0.0;

            for (ChiTietPhieuDatTruoc ct : dsChiTiet) {
                Thuoc thuoc = ct.getThuoc();

                String tenThuoc = (thuoc != null && thuoc.getTenThuoc() != null)
                        ? thuoc.getTenThuoc()
                        : "";

                DonViTinh dvt = (thuoc != null) ? thuoc.getDonViTinh() : null;
                String tenDVT = (dvt != null && dvt.getTenDonViTinh() != null)
                        ? dvt.getTenDonViTinh()
                        : "";

                String lieuDung = safe(ct.getLieuDung());
                int soLuong = ct.getSoLuong();
                double donGia = ct.getDonGia();

                // Thành tiền dòng = SL * đơn giá
                double thanhTienDong = soLuong * donGia;
                tongThanhTienHang += thanhTienDong;

                themCell(tblChiTiet, tenThuoc, Element.ALIGN_LEFT);
                themCell(tblChiTiet, tenDVT, Element.ALIGN_LEFT);
                themCell(tblChiTiet, lieuDung, Element.ALIGN_LEFT);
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

            // --- KHU VỰC TỔNG TIỀN (PHẦN 1: Thành tiền, Giảm giá, Thuế VAT) ---
            double giamGia = phieuDatTruoc.getGiamGia();
            double tienVAT = phieuDatTruoc.getThueVAT();
            double tongThanhToan = tongThanhTienHang + tienVAT - giamGia;
            if (tongThanhToan < 0) tongThanhToan = 0;

            PdfPTable tblTong = new PdfPTable(2);
            tblTong.setWidthPercentage(100f);
            tblTong.setWidths(new float[]{70f, 30f});

            PdfPCell empty = new PdfPCell(new Phrase(""));
            empty.setBorder(Rectangle.NO_BORDER);

            PdfPCell moneyCell = new PdfPCell();
            moneyCell.setBorder(Rectangle.NO_BORDER);

            moneyCell.addElement(makeTienLine("Thành tiền:", DF.format(tongThanhTienHang), false));
            moneyCell.addElement(makeTienLine("Giảm giá:", DF.format(giamGia), false));
            moneyCell.addElement(makeTienLine("Thuế VAT:", DF.format(tienVAT), false));

            tblTong.addCell(empty);
            tblTong.addCell(moneyCell);
            document.add(tblTong);

            // Dòng gạch ngang giữa Thuế VAT và Tổng thanh toán
            LineSeparator separator2 = new LineSeparator();
            separator2.setLineWidth(1f);
            separator2.setPercentage(100f);
            document.add(new Chunk(separator2));
            document.add(Chunk.NEWLINE);

            // --- KHU VỰC TỔNG TIỀN (PHẦN 2: Tổng thanh toán, Tiền cọc) ---
            double tienCoc = phieuDatTruoc.getTienKhachTra();
            
            PdfPTable tblFinal = new PdfPTable(2);
            tblFinal.setWidthPercentage(100f);
            tblFinal.setWidths(new float[]{70f, 30f});

            PdfPCell emptyFinal = new PdfPCell(new Phrase(""));
            emptyFinal.setBorder(Rectangle.NO_BORDER);

            PdfPCell finalMoneyCell = new PdfPCell();
            finalMoneyCell.setBorder(Rectangle.NO_BORDER);

            finalMoneyCell.addElement(makeTienLine("Tổng thanh toán:", DF.format(tongThanhToan), true));
            finalMoneyCell.addElement(makeTienLine("Tiền cọc:", DF.format(tienCoc), false));

            tblFinal.addCell(emptyFinal);
            tblFinal.addCell(finalMoneyCell);

            document.add(tblFinal);
            
            // --- GHI CHÚ (nếu có) ---
            String ghiChu = safe(phieuDatTruoc.getGhiChu());
            if (!ghiChu.isEmpty()) {
                document.add(Chunk.NEWLINE);
                Paragraph pGhiChu = new Paragraph("Ghi chú: " + ghiChu, FONT_SUBTITLE);
                pGhiChu.setSpacingAfter(4f);
                document.add(pGhiChu);
            }

            // báo thành công
            if (showPathChoUser) {
                JOptionPane.showMessageDialog(
                        null,
                        "Xuất PDF thành công!\nFile: " + fileDich.getAbsolutePath(),
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        null,
                        "Xuất PDF thành công vào thư mục /pdf của project.",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    null,
                    "Lỗi xuất PDF: " + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        } finally {
            if (document != null && document.isOpen()) {
                document.close();
            }
        }
    }

    // ================= helpers =================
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
