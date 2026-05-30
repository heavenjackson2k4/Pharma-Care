package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.Component;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
/**
 * Lớp tiện ích dùng chung để xuất JTable ra file Excel (.xlsx)
 * Có thể tái sử dụng cho mọi màn hình có JTable.
 */
public class NhapXuatFileExcel {

    // định dạng thời gian để nhúng vào tên file
	private static final DateTimeFormatter DF_FILE =
	        DateTimeFormatter.ofPattern("ddMMyyyy-HHmmss");



    /**
     * Xuất bảng ra file Excel và lưu vào thư mục "excel" trong project.
     * Hàm này sẽ tự tạo tên file theo mẫu:
     *   <tenSheet>-<timestamp>.xlsx
     *
     * @param thanhPhanCha form / panel gọi (dùng để JOptionPane báo kết quả)
     * @param bang JTable cần xuất
     * @param tenSheet tên sheet trong Excel và cũng dùng làm prefix cho tên file
     */
    public static void xuatBangRaExcel(Component thanhPhanCha, JTable bang, String tenSheet) {
        if (bang == null || bang.getModel() == null) {
            JOptionPane.showMessageDialog(thanhPhanCha,
                    "Không có dữ liệu để xuất.",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 1. Lấy thư mục gốc của project lúc runtime
        // user.dir = current working directory (thường chính là root project khi chạy từ Eclipse)
        String thuMucGocProject = System.getProperty("user.dir");

        // 2. Thư mục excel cố định trong project
        File thuMucExcel = new File(thuMucGocProject, "excel");
        if (!thuMucExcel.exists()) {
            thuMucExcel.mkdirs(); // tạo nếu chưa có
        }

        // 3. Tạo tên file kèm timestamp
        String timeStamp = LocalDateTime.now().format(DF_FILE);
        String prefix = (tenSheet == null || tenSheet.isBlank()) ? "BaoCao" : tenSheet;
        String tenFile = prefix + "-" + timeStamp + ".xlsx";

        // 4. Tạo File đích
        File tepDich = new File(thuMucExcel, tenFile);

        // 5. Ghi file thật sự
        boolean thanhCong = ghiBangRaFileExcel(bang, tenSheet, tepDich);

        // 6. Báo kết quả
        if (thanhCong) {
            JOptionPane.showMessageDialog(thanhPhanCha,
                    "Xuất Excel thành công!\n" + tepDich.getAbsolutePath(),
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(thanhPhanCha,
                    "Xuất Excel thất bại.",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Build workbook và ghi ra file .xlsx bằng Apache POI.
     * Trả về true nếu ghi OK.
     */
    private static boolean ghiBangRaFileExcel(JTable bang, String tenSheet, File tepDich) {
        Workbook wb = new XSSFWorkbook();

        try {
            Sheet sheet = wb.createSheet(
                    (tenSheet == null || tenSheet.isBlank()) ? "Sheet1" : tenSheet
            );

            TableModel model = bang.getModel();
            int soCot = model.getColumnCount();
            int soDong = model.getRowCount();

            // ===== STYLE HEADER =====
            CellStyle styleHeader = wb.createCellStyle();
            Font fontHeader = wb.createFont();
            fontHeader.setBold(true);
            styleHeader.setFont(fontHeader);
            styleHeader.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            styleHeader.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            styleHeader.setBorderBottom(BorderStyle.THIN);
            styleHeader.setBorderTop(BorderStyle.THIN);
            styleHeader.setBorderLeft(BorderStyle.THIN);
            styleHeader.setBorderRight(BorderStyle.THIN);

            // ===== STYLE Ô DỮ LIỆU =====
            CellStyle styleDuLieu = wb.createCellStyle();
            styleDuLieu.setBorderBottom(BorderStyle.THIN);
            styleDuLieu.setBorderTop(BorderStyle.THIN);
            styleDuLieu.setBorderLeft(BorderStyle.THIN);
            styleDuLieu.setBorderRight(BorderStyle.THIN);
            styleDuLieu.setWrapText(true); // ví dụ cột địa chỉ dài

            int dongExcel = 0;

            // ----- GHI DÒNG TIÊU ĐỀ (HEADER) -----
            Row rowHeader = sheet.createRow(dongExcel++);

            for (int c = 0; c < soCot; c++) {
                if (boCotKhongCanXuat(bang, c)) continue;

                String tenCot = model.getColumnName(c);

                Cell o = rowHeader.createCell(tinhChiSoCotExcel(bang, c));
                o.setCellValue(tenCot);
                o.setCellStyle(styleHeader);
            }

            // ----- GHI TỪNG DÒNG DỮ LIỆU -----
            for (int r = 0; r < soDong; r++) {
                Row rowData = sheet.createRow(dongExcel++);

                for (int c = 0; c < soCot; c++) {
                    if (boCotKhongCanXuat(bang, c)) continue;

                    Object giaTri = model.getValueAt(r, c);

                    Cell o = rowData.createCell(tinhChiSoCotExcel(bang, c));
                    o.setCellStyle(styleDuLieu);

                    if (giaTri == null) {
                        o.setCellValue("");
                    } else if (giaTri instanceof Number) {
                        o.setCellValue(((Number) giaTri).doubleValue());
                    } else if (giaTri instanceof Boolean) {
                        o.setCellValue((Boolean) giaTri ? "✔" : "");
                    } else {
                        o.setCellValue(giaTri.toString());
                    }
                }
            }

            // ----- AUTO-SIZE CỘT -----
            int soCotThucTe = demSoCotSeXuat(bang);
            for (int c = 0; c < soCotThucTe; c++) {
                sheet.autoSizeColumn(c);
                int doRongToiDa = 256 * 80; // tránh quá rộng (~80 ký tự)
                if (sheet.getColumnWidth(c) > doRongToiDa) {
                    sheet.setColumnWidth(c, doRongToiDa);
                }
            }

            try (FileOutputStream fos = new FileOutputStream(tepDich)) {
                wb.write(fos);
            }

            return true;
        } catch (IOException ex) {
            ex.printStackTrace();
            return false;
        } finally {
            try {
                wb.close();
            } catch (IOException e) {
                // ignore
            }
        }
    }

    /**
     * Quyết định bỏ cột nào khỏi file Excel.
     * Trong bảng Nhân Viên hiện tại:
     *  - cột 0 = checkbox chọn hàng => bỏ
     *  - cột tên ":" (cuối bảng) = cột thao tác => bỏ
     */
    private static boolean boCotKhongCanXuat(JTable bang, int chiSoCotModel) {
        String tenCot = bang.getColumnName(chiSoCotModel);
        if (chiSoCotModel == 0) return true;                 // checkbox chọn hàng
        if (":".equals(tenCot != null ? tenCot.trim() : "")) return true; // cột thao tác
        return false;
    }

    /**
     * Vì mình bỏ 1 số cột, chỉ số cột trong Excel phải "nén" lại.
     */
    private static int tinhChiSoCotExcel(JTable bang, int chiSoCotModel) {
        int chiSoExcel = 0;
        for (int c = 0; c < chiSoCotModel; c++) {
            if (!boCotKhongCanXuat(bang, c)) {
                chiSoExcel++;
            }
        }
        return chiSoExcel;
    }

    /**
     * Đếm tổng số cột sẽ thực sự xuất.
     */
    private static int demSoCotSeXuat(JTable bang) {
        int dem = 0;
        for (int c = 0; c < bang.getColumnCount(); c++) {
            if (!boCotKhongCanXuat(bang, c)) {
                dem++;
            }
        }
        return dem;
    }
    
  
}
