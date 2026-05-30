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

import entity.ChiTietPhieuHuyThuoc;
import entity.DonViTinh;
import entity.PhieuHuyThuoc;
import entity.Thuoc;

/**
 * Class xuất phiếu hủy thuốc ra file PDF
 */
public class XuatPhieuHuyThuocPDF {

    // ==== FONT UNICODE (cache sau khi init) ====
    private static Font FONT_TITLE;
    private static Font FONT_SUBTITLE;
    private static Font FONT_TABLE_HEADER;
    private static Font FONT_TABLE_CELL;
    private static Font FONT_TIEN_DAM;
    private static Font FONT_PHARMACY_NAME;

    private static final BaseColor HEADER_BG = new BaseColor(255, 69, 0); // Màu cam đỏ cho phiếu hủy
    private static final DecimalFormat DF = new DecimalFormat("#,###");

    private static void initFonts() throws Exception {
        if (FONT_TITLE != null) return;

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
        FONT_PHARMACY_NAME = new Font(base, 13, Font.BOLD, new BaseColor(255, 69, 0));
    }

    // =========================================================================
    // PUBLIC API #1: xuất theo đường dẫn CHỌN BẰNG JFileChooser
    // =========================================================================
    public static void xuatPhieuHuyThuocPDF(
            PhieuHuyThuoc phieuHuy,
            List<ChiTietPhieuHuyThuoc> dsChiTiet,
            File fileOut
    ) {
        if (phieuHuy == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "Không có dữ liệu phiếu hủy để xuất!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        File fileDich = fileOut;
        if (fileDich == null || fileDich.isDirectory()) {
            String fallbackTen = (phieuHuy.getMa() != null ? phieuHuy.getMa() : "PHY_UNKNOWN") + ".pdf";
            fileDich = new File(fallbackTen);
        } else {
            if (!fileDich.getName().toLowerCase().endsWith(".pdf")) {
                fileDich = new File(fileDich.getAbsolutePath() + ".pdf");
            }
        }

        xuatNoiDungPDF(phieuHuy, dsChiTiet, fileDich, true);
    }

    // =========================================================================
    // PUBLIC API #2: auto quăng vô thư mục /pdf của project
    // =========================================================================
    public static void xuatPhieuHuyThuocPDF(
            PhieuHuyThuoc phieuHuy,
            List<ChiTietPhieuHuyThuoc> dsChiTiet
    ) {
        if (phieuHuy == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "Không có dữ liệu phiếu hủy để xuất!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            String projectDir = System.getProperty("user.dir");
            File thuMucPDF = new File(projectDir, "pdf");
            if (!thuMucPDF.exists()) thuMucPDF.mkdirs();

            String tenFile = (phieuHuy.getMa() != null ? phieuHuy.getMa() : "PHY_UNKNOWN") + ".pdf";
            File fileDich = new File(thuMucPDF, tenFile);

            xuatNoiDungPDF(phieuHuy, dsChiTiet, fileDich, false);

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
            PhieuHuyThuoc phieuHuy,
            List<ChiTietPhieuHuyThuoc> dsChiTiet,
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

            // --- TIÊU ĐỀ PHIẾU HỦY ---
            Paragraph tieuDe = new Paragraph("PHIẾU HỦY THUỐC", FONT_TITLE);
            tieuDe.setAlignment(Element.ALIGN_CENTER);
            document.add(tieuDe);

            Paragraph soPhieu = new Paragraph("Số: " + safe(phieuHuy.getMa()), FONT_SUBTITLE);
            soPhieu.setAlignment(Element.ALIGN_CENTER);
            document.add(soPhieu);
            document.add(Chunk.NEWLINE);

            // --- THÔNG TIN PHIẾU (2 cột) ---
            PdfPTable tblInfo = new PdfPTable(2);
            tblInfo.setWidthPercentage(100f);
            tblInfo.setSpacingAfter(10f);
            tblInfo.setWidths(new float[]{50f, 50f});

            String ngayLap = "";
            if (phieuHuy.getThoiGianLap() != null) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
                ngayLap = phieuHuy.getThoiGianLap().format(fmt);
            }
            
            String ngayDuyet = "";
            if (phieuHuy.getNgayDuyet() != null) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                ngayDuyet = phieuHuy.getNgayDuyet().format(fmt);
            }
            
            String nvLap = (phieuHuy.getNhanVien() != null
                    && phieuHuy.getNhanVien().getHoTen() != null)
                    ? phieuHuy.getNhanVien().getHoTen()
                    : "";

            PdfPCell cellLeft = new PdfPCell();
            cellLeft.setBorder(Rectangle.NO_BORDER);
            cellLeft.addElement(makeInfoLine("Ngày lập:", ngayLap));
            cellLeft.addElement(makeInfoLine("Người lập:", nvLap));
            cellLeft.addElement(makeInfoLine("Lý do hủy:", safe(phieuHuy.getLyDoHuy())));

            PdfPCell cellRight = new PdfPCell();
            cellRight.setBorder(Rectangle.NO_BORDER);
            cellRight.addElement(makeInfoLine("Ngày phê duyệt:", ngayDuyet));
            cellRight.addElement(makeInfoLine("Phương thức:", safe(phieuHuy.getPhuongThuc())));
            cellRight.addElement(makeInfoLine("Địa điểm:", safe(phieuHuy.getDiaDiem())));

            tblInfo.addCell(cellLeft);
            tblInfo.addCell(cellRight);

            document.add(tblInfo);

            // --- BẢNG CHI TIẾT THUỐC HỦY (Thêm 2 cột: Đơn giá và Thành tiền) ---
            PdfPTable tblChiTiet = new PdfPTable(7);
            tblChiTiet.setWidthPercentage(100f);
            tblChiTiet.setWidths(new float[]{8f, 28f, 15f, 12f, 12f, 12f, 13f});

            themHeader(tblChiTiet, "STT");
            themHeader(tblChiTiet, "Tên thuốc");
            themHeader(tblChiTiet, "Số lô");
            themHeader(tblChiTiet, "ĐVT");
            themHeader(tblChiTiet, "Số lượng");
            themHeader(tblChiTiet, "Đơn giá");
            themHeader(tblChiTiet, "Thành tiền");

            int stt = 1;
            double tongGiaTriHuy = 0;
            
            for (ChiTietPhieuHuyThuoc ct : dsChiTiet) {
                Thuoc thuoc = ct.getThuoc();

                String tenThuoc = (thuoc != null && thuoc.getTenThuoc() != null)
                        ? thuoc.getTenThuoc()
                        : "";
                
                String soLo = (thuoc != null && thuoc.getSoLo() != null)
                        ? thuoc.getSoLo()
                        : "";

                DonViTinh dvt = (thuoc != null) ? thuoc.getDonViTinh() : null;
                String tenDVT = (dvt != null && dvt.getTenDonViTinh() != null)
                        ? dvt.getTenDonViTinh()
                        : "";

                int soLuong = ct.getSoLuong();
                
                // Lấy đơn giá từ ChiTietPhieuHuyThuoc (không phải từ Thuoc)
                double donGia = ct.getDonGia();
                double thanhTien = soLuong * donGia;
                tongGiaTriHuy += thanhTien;

                themCell(tblChiTiet, String.valueOf(stt++), Element.ALIGN_CENTER);
                themCell(tblChiTiet, tenThuoc, Element.ALIGN_LEFT);
                themCell(tblChiTiet, soLo, Element.ALIGN_CENTER);
                themCell(tblChiTiet, tenDVT, Element.ALIGN_CENTER);
                themCell(tblChiTiet, String.valueOf(soLuong), Element.ALIGN_CENTER);
                themCell(tblChiTiet, DF.format(donGia), Element.ALIGN_RIGHT);
                themCell(tblChiTiet, DF.format(thanhTien), Element.ALIGN_RIGHT);
            }

            document.add(tblChiTiet);

            // Dòng gạch ngang sau bảng chi tiết
            LineSeparator separator1 = new LineSeparator();
            separator1.setLineWidth(1f);
            separator1.setPercentage(100f);
            document.add(new Chunk(separator1));
            document.add(Chunk.NEWLINE);

            // --- TỔNG GIÁ TRỊ HỦY ---
            Paragraph pTong = new Paragraph(
                "Tổng giá trị hủy:                                                                                       " 
                + DF.format(tongGiaTriHuy) + " VNĐ", 
                FONT_TIEN_DAM
            );
            pTong.setAlignment(Element.ALIGN_RIGHT);
            pTong.setSpacingBefore(5f);
            pTong.setSpacingAfter(10f);
            document.add(pTong);

            // --- GHI CHÚ (nếu có) ---
            String ghiChu = safe(phieuHuy.getGhiChu());
            if (!ghiChu.isEmpty()) {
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
            
            PdfPCell cellNguoiLap = new PdfPCell();
            cellNguoiLap.setBorder(Rectangle.NO_BORDER);
            Paragraph pNL = new Paragraph("Người lập phiếu", FONT_SUBTITLE);
            pNL.setAlignment(Element.ALIGN_CENTER);
            cellNguoiLap.addElement(pNL);
            
            PdfPCell cellNguoiDuyet = new PdfPCell();
            cellNguoiDuyet.setBorder(Rectangle.NO_BORDER);
            Paragraph pND = new Paragraph("Người phê duyệt", FONT_SUBTITLE);
            pND.setAlignment(Element.ALIGN_CENTER);
            cellNguoiDuyet.addElement(pND);
            
            tblChuKy.addCell(cellNguoiLap);
            tblChuKy.addCell(cellNguoiDuyet);
            document.add(tblChuKy);

            // Báo thành công
            if (showPathChoUser) {
                JOptionPane.showMessageDialog(
                        null,
                        "Xuất phiếu hủy thành công!\nFile: " + fileDich.getAbsolutePath(),
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                System.out.println("✓ Xuất phiếu hủy PDF: " + fileDich.getAbsolutePath());
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    null,
                    "Lỗi xuất phiếu hủy PDF: " + ex.getMessage(),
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

    private static String safe(String s) {
        return (s == null ? "" : s);
    }
}