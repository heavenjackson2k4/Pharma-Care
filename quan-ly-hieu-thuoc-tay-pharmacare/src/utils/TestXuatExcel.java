package utils;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Date;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class TestXuatExcel {

    public static void main(String[] args) {

        // ==== ĐỔI ĐƯỜNG DẪN LƯU FILE Ở CHỖ BẠN CÓ QUYỀN GHI ====
        // GỢI Ý 1: Desktop
        String duongDan = System.getProperty("user.home") + "/Documents/test_xuat_excel.xlsx";

        // GỢI Ý 2 (nếu bạn muốn tự fix tay): ví dụ "D:/test_xuat_excel.xlsx"
        // String duongDan = "D:/test_xuat_excel.xlsx";

        Workbook wb = new XSSFWorkbook();

        try {
            Sheet sheet = wb.createSheet("DemoPOI");

            // ====== STYLE HEADER ======
            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // ====== STYLE NGÀY ======
            CellStyle dateStyle = wb.createCellStyle();
            DataFormat fmt = wb.createDataFormat();
            dateStyle.setDataFormat(fmt.getFormat("dd/MM/yyyy"));

            // ====== STYLE TIỀN ======
            CellStyle moneyStyle = wb.createCellStyle();
            moneyStyle.setDataFormat(fmt.getFormat("#,##0.00"));

            int rowIndex = 0;

            // Header
            Row headerRow = sheet.createRow(rowIndex++);
            String[] tieuDe = { "Mã HD", "Ngày lập", "Khách hàng", "Thành tiền (VND)" };
            for (int i = 0; i < tieuDe.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(tieuDe[i]);
                cell.setCellStyle(headerStyle);
            }

            // Dòng data 1
            Row dataRow1 = sheet.createRow(rowIndex++);
            dataRow1.createCell(0).setCellValue("HD00001");

            Cell cellNgay1 = dataRow1.createCell(1);
            cellNgay1.setCellValue(new Date());
            cellNgay1.setCellStyle(dateStyle);

            dataRow1.createCell(2).setCellValue("Nguyen Van A");

            Cell cellTien1 = dataRow1.createCell(3);
            cellTien1.setCellValue(125000.0);
            cellTien1.setCellStyle(moneyStyle);

            // Dòng data 2
            Row dataRow2 = sheet.createRow(rowIndex++);
            dataRow2.createCell(0).setCellValue("HD00002");

            Cell cellNgay2 = dataRow2.createCell(1);
            cellNgay2.setCellValue(new Date(System.currentTimeMillis() - 24L*60*60*1000));
            cellNgay2.setCellStyle(dateStyle);

            dataRow2.createCell(2).setCellValue("Tran Thi B");

            Cell cellTien2 = dataRow2.createCell(3);
            cellTien2.setCellValue(987654.32);
            cellTien2.setCellStyle(moneyStyle);

            // Auto-size cột
            for (int i = 0; i < tieuDe.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Ghi file
            FileOutputStream fos = new FileOutputStream(duongDan);
            wb.write(fos);
            fos.close();

            System.out.println("Xuất Excel thành công! File nằm ở: " + duongDan);

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Xuất Excel thất bại: " + e.getMessage());
        } finally {
            try {
                wb.close();
            } catch (IOException e) {
                // ignore
            }
        }
    }
}
