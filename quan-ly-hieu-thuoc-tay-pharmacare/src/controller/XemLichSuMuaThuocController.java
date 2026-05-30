package controller;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import dao.XemLichSuMuaThuocDAO;
import dao.XemLichSuMuaThuocDAO.ChiTietPhieuChung;
import dao.XemLichSuMuaThuocDAO.PhieuTongHop;
import entity.KhachHang;
import gui.forms.XemLSMuaThuocForm;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class XemLichSuMuaThuocController {
    
    // ==================== CONSTANTS ====================
    
    private static final int DO_DAI_SDT_TOI_THIEU = 10;
    private static final String DINH_DANG_TIEN = "#,###";
    private static final String DINH_DANG_NGAY_GIO = "dd/MM/yyyy HH:mm";
    private static final String DINH_DANG_NGAY = "dd/MM/yyyy";
    private static final String PLACEHOLDER_SDT = "Nhập số điện thoại khách hàng...";
    
    // ==================== ATTRIBUTES ====================
    
    private final XemLSMuaThuocForm giaoDien;
    private final XemLichSuMuaThuocDAO lichSuDAO;
    private final DecimalFormat dinhDangTien;
    private final DateTimeFormatter dinhDangNgayGio;
    private final DateTimeFormatter dinhDangNgay;
    private Timer boHenThoiTimKiem;
    
    // Components
    private JTextField txtTimKiemSDT;
    private JButton btnLamMoi;
    private JTable tablePhieu;
    private DefaultTableModel modelPhieu;
    private JTable tableChiTietPhieu;
    private DefaultTableModel modelChiTiet;
    
    // Labels thông tin khách hàng
    private JLabel lblTenKhachHang;
    private JLabel lblDiemTichLuy;
    
    private KhachHang khachHangDaChon;
    
    // ==================== CONSTRUCTOR ====================
    
    public XemLichSuMuaThuocController(XemLSMuaThuocForm giaoDien) {
        this.giaoDien = giaoDien;
        this.lichSuDAO = new XemLichSuMuaThuocDAO();
        this.dinhDangTien = new DecimalFormat(DINH_DANG_TIEN);
        this.dinhDangNgayGio = DateTimeFormatter.ofPattern(DINH_DANG_NGAY_GIO);
        this.dinhDangNgay = DateTimeFormatter.ofPattern(DINH_DANG_NGAY);
        
        khoiTaoController();
    }
    
    // ==================== INITIALIZATION ====================
    
    private void khoiTaoController() {
        layComponentsTuGiaoDien();
        dangKySuKien();
        System.out.println("✓ Controller đã khởi tạo");
    }
    
    private void layComponentsTuGiaoDien() {
        txtTimKiemSDT = giaoDien.getTxtTimKiemSDT();       
        tablePhieu = giaoDien.getTablePhieu();
        modelPhieu = giaoDien.getModelPhieu();
        tableChiTietPhieu = giaoDien.getTableChiTietPhieu();
        modelChiTiet = giaoDien.getModelChiTiet();
        
        lblTenKhachHang = giaoDien.getLblTenKhachHang();
        lblDiemTichLuy = giaoDien.getLblDiemTichLuy();
    }
    
    private void dangKySuKien() {
        dangKySuKienTimKiemSDT();
        dangKySuKienLamMoi();
    }
    
    // ==================== TÌM KIẾM KHÁCH HÀNG ====================
    
private void dangKySuKienTimKiemSDT() {
    if (txtTimKiemSDT == null) return;
    
    // Xử lý placeholder
    txtTimKiemSDT.addFocusListener(new FocusAdapter() {
        @Override
        public void focusGained(FocusEvent e) {
            if (txtTimKiemSDT.getText().equals(PLACEHOLDER_SDT)) {
                txtTimKiemSDT.setText("");
                txtTimKiemSDT.setForeground(new Color(50, 50, 50));
            }
        }
        
        @Override
        public void focusLost(FocusEvent e) {
            String text = txtTimKiemSDT.getText().trim();
            if (text.isEmpty()) {
                txtTimKiemSDT.setText(PLACEHOLDER_SDT);
                txtTimKiemSDT.setForeground(new Color(150, 150, 150));
            }
            // Không tự động tìm kiếm khi blur
        }
    });
    
    // CHỈ tìm kiếm khi nhấn Enter
    txtTimKiemSDT.addActionListener(e -> timKiemKhachHang());
}
    

    
private void timKiemKhachHang() {
    String soDienThoai = laySDTTimKiem();
    
    // Kiểm tra điều kiện trước khi tìm
    if (soDienThoai.isEmpty()) {
        JOptionPane.showMessageDialog(giaoDien, 
            "Vui lòng nhập số điện thoại!",
            "Thông báo",
            JOptionPane.WARNING_MESSAGE);
        xoaThongTinKhachHang();
        return;
    }
    
    if (soDienThoai.length() < DO_DAI_SDT_TOI_THIEU) {
        JOptionPane.showMessageDialog(giaoDien, 
            "Số điện thoại phải có ít nhất " + DO_DAI_SDT_TOI_THIEU + " số!",
            "Thông báo",
            JOptionPane.WARNING_MESSAGE);
        xoaThongTinKhachHang();
        return;
    }
    
    try {
        // DEBUG: In ra số điện thoại đang tìm
        System.out.println("Dang tim kiem SDT: [" + soDienThoai + "] - Do dai: " + soDienThoai.length());
        
        khachHangDaChon = lichSuDAO.timKhachHangTheoSDT(soDienThoai);
        
        if (khachHangDaChon != null) {
            // DEBUG: In thông tin khách hàng tìm được
            System.out.println("Tim thay: " + khachHangDaChon.getHoTen() + " - SDT DB: [" + khachHangDaChon.getSdt() + "]");
            
            giaoDien.setKhachHangDaChon(khachHangDaChon);
            hienThiThongTinKhachHang(khachHangDaChon);
            loadTatCaPhieu(khachHangDaChon.getMa());
        } else {
            // DEBUG: In ra thông báo không tìm thấy
            System.err.println("KHONG tim thay khach hang voi SDT: [" + soDienThoai + "]");
            
            xoaThongTinKhachHang();
            JOptionPane.showMessageDialog(giaoDien, 
                "Không tìm thấy khách hàng với số điện thoại: " + soDienThoai,
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE);
        }
        
    } catch (Exception e) {
        hienThiLoi("Lỗi tìm kiếm: " + e.getMessage());
        e.printStackTrace();
    }
}
    
    private String laySDTTimKiem() {
        if (txtTimKiemSDT == null) return "";
        String sdt = txtTimKiemSDT.getText().trim();
        return sdt.equals(PLACEHOLDER_SDT) ? "" : sdt;
    }
    
    private void hienThiThongTinKhachHang(KhachHang kh) {
        if (kh == null) {
            xoaThongTinKhachHang();
            return;
        }
        
        if (lblTenKhachHang != null) {
            lblTenKhachHang.setText(kh.getHoTen());
        }
        
        if (lblDiemTichLuy != null) {
            lblDiemTichLuy.setText(kh.getDiemTichLuy() + " điểm");
        }
    }
    
    private void xoaThongTinKhachHang() {
        if (lblTenKhachHang != null) lblTenKhachHang.setText("---");
        if (lblDiemTichLuy != null) lblDiemTichLuy.setText("--- điểm");
        
        if (modelPhieu != null) modelPhieu.setRowCount(0);
        if (modelChiTiet != null) modelChiTiet.setRowCount(0);
    }
    
    // ==================== LOAD TẤT CẢ PHIẾU ====================
    
    private void loadTatCaPhieu(String maKhachHang) {
        try {
            List<PhieuTongHop> danhSachPhieu = lichSuDAO.layTatCaPhieuTheoKhachHang(maKhachHang);
            hienThiDanhSachPhieu(danhSachPhieu);
            
        } catch (Exception e) {
            hienThiLoi("Lỗi load phiếu: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void hienThiDanhSachPhieu(List<PhieuTongHop> danhSachPhieu) {
        modelPhieu.setRowCount(0);
        
        if (danhSachPhieu == null || danhSachPhieu.isEmpty()) {
            System.out.println("ℹ Không có phiếu nào");
            return;
        }
        
        int stt = 1;
        for (PhieuTongHop phieu : danhSachPhieu) {
            Object[] hang = {
                stt++,
                phieu.getMaPhieu(),
                phieu.getThoiGianLap() != null ? phieu.getThoiGianLap().format(dinhDangNgayGio) : "N/A",
                phieu.getTenNhanVien() != null ? phieu.getTenNhanVien() : "N/A",
                phieu.getTenKhachHang() != null ? phieu.getTenKhachHang() : "N/A"
            };
            
            modelPhieu.addRow(hang);
        }
        
        System.out.println("✓ Hiển thị " + danhSachPhieu.size() + " phiếu");
    }
    
    // ==================== HIỂN THỊ CHI TIẾT PHIẾU ====================
    
    /**
     * Phương thức public để gọi từ Form khi chọn phiếu
     */
    public void hienThiChiTietPhieuTheoMa(String maPhieu) {
        if (maPhieu == null || maPhieu.isEmpty()) {
            System.err.println("❌ Mã phiếu rỗng");
            return;
        }
        
        try {
            // Phát hiện loại phiếu từ mã
            String loaiPhieu = phatHienLoaiPhieu(maPhieu);
            List<ChiTietPhieuChung> danhSachChiTiet = null;
            
            switch (loaiPhieu) {
                case "Hóa đơn":
                    giaoDien.themCotLieuDung(); // Hóa đơn CÓ liều dùng
                    danhSachChiTiet = lichSuDAO.layChiTietHoaDon(maPhieu);
                    break;
                    
                case "Phiếu đặt trước":
                    giaoDien.themCotLieuDung(); // Phiếu đặt trước CÓ liều dùng
                    danhSachChiTiet = lichSuDAO.layChiTietPhieuDatTruoc(maPhieu);
                    break;
                    
                case "Phiếu đổi":
                    giaoDien.xoaCotLieuDung(); // Phiếu đổi KHÔNG có liều dùng
                    danhSachChiTiet = lichSuDAO.layChiTietPhieuDoi(maPhieu);
                    break;
                    
                case "Phiếu hoàn trả":
                    giaoDien.xoaCotLieuDung(); // Phiếu hoàn trả KHÔNG có liều dùng
                    danhSachChiTiet = lichSuDAO.layChiTietPhieuHoanTra(maPhieu);
                    break;
                    
                default:
                    System.err.println("❌ Không xác định được loại phiếu: " + maPhieu);
                    return;
            }
            
            hienThiChiTietPhieu(danhSachChiTiet, loaiPhieu);
            
        } catch (Exception e) {
            System.err.println("✗ Lỗi hiển thị chi tiết phiếu: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(giaoDien, 
                "Không thể tải chi tiết phiếu: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private String phatHienLoaiPhieu(String maPhieu) {
        if (maPhieu.startsWith("HD")) {
            return "Hóa đơn";
        } else if (maPhieu.startsWith("PDTT")) {  // ✅ Kiểm tra PDTT trước (4 ký tự)
            return "Phiếu đặt trước";
        } else if (maPhieu.startsWith("PHT")) {
            return "Phiếu hoàn trả";
        } else if (maPhieu.startsWith("PD")) {   // ✅ Kiểm tra PD sau (2 ký tự) - sẽ match PDT
            return "Phiếu đổi";
        }
        return "Không xác định";
    }
    
    /**
     * Hiển thị chi tiết phiếu lên bảng
     */
    private void hienThiChiTietPhieu(List<ChiTietPhieuChung> danhSachChiTiet, String loaiPhieu) {
        modelChiTiet.setRowCount(0);
        
        if (danhSachChiTiet == null || danhSachChiTiet.isEmpty()) {
            System.out.println("ℹ Không có chi tiết thuốc");
            return;
        }
        
        int stt = 1;
        for (ChiTietPhieuChung ct : danhSachChiTiet) {
            double thanhTien = ct.getSoLuong() * ct.getDonGia();
            
            // Hóa đơn và Phiếu đặt trước CÓ cột liều dùng
            if (loaiPhieu.equals("Hóa đơn") || loaiPhieu.equals("Phiếu đặt trước")) {
                Object[] hang = {
                    stt++,
                    ct.getMaThuoc(),
                    ct.getTenThuoc(),
                    ct.getSoLo() != null ? ct.getSoLo() : "N/A",
                    ct.getHanSuDung() != null ? ct.getHanSuDung().format(dinhDangNgay) : "N/A",
                    ct.getDonViTinh() != null ? ct.getDonViTinh() : "N/A",
                    ct.getSoLuong(),
                    dinhDangTien.format(ct.getDonGia()) + " đ",
                    dinhDangTien.format(thanhTien) + " đ",
                    ct.getLieuDung() != null ? ct.getLieuDung() : "N/A" // Cột liều dùng
                };
                modelChiTiet.addRow(hang);
            } else {
                // Phiếu đổi và Phiếu hoàn trả KHÔNG có cột liều dùng
                Object[] hang = {
                    stt++,
                    ct.getMaThuoc(),
                    ct.getTenThuoc(),
                    ct.getSoLo() != null ? ct.getSoLo() : "N/A",
                    ct.getHanSuDung() != null ? ct.getHanSuDung().format(dinhDangNgay) : "N/A",
                    ct.getDonViTinh() != null ? ct.getDonViTinh() : "N/A",
                    ct.getSoLuong(),
                    dinhDangTien.format(ct.getDonGia()) + " đ",
                    dinhDangTien.format(thanhTien) + " đ"
                };
                modelChiTiet.addRow(hang);
            }
        }
        
        System.out.println("✓ Hiển thị " + danhSachChiTiet.size() + " chi tiết - Loại: " + loaiPhieu);
    }
    
    // ==================== LÀM MỚI ====================
    
    private void dangKySuKienLamMoi() {
        if (btnLamMoi == null) return;
        btnLamMoi.addActionListener(e -> lamMoi());
    }
    
    public void lamMoi() {
        if (txtTimKiemSDT != null) {
            txtTimKiemSDT.setText(PLACEHOLDER_SDT);
            txtTimKiemSDT.setForeground(new Color(150, 150, 150));
        }
        
        if (modelPhieu != null) modelPhieu.setRowCount(0);
        if (modelChiTiet != null) modelChiTiet.setRowCount(0);
        
        xoaThongTinKhachHang();
        khachHangDaChon = null;
        giaoDien.setKhachHangDaChon(null);
        
        // Reset về dạng không có cột liều dùng
        giaoDien.xoaCotLieuDung();
        
        System.out.println("✓ Đã làm mới giao diện");
    }
    
    // ==================== UTILITIES ====================
    
    private void hienThiLoi(String thongDiep) {
        SwingUtilities.invokeLater(() ->
            JOptionPane.showMessageDialog(
                giaoDien,
                thongDiep,
                "Lỗi",
                JOptionPane.ERROR_MESSAGE
            )
        );
    }
    
    // ==================== CLEANUP ====================
    
    public void dongTaiNguyen() {
        if (boHenThoiTimKiem != null && boHenThoiTimKiem.isRunning()) {
            boHenThoiTimKiem.stop();
        }
        
        if (lichSuDAO != null) {
            lichSuDAO.dongKetNoi();
        }
        
        System.out.println("✓ Đã đóng tài nguyên");
    }
}