package controller;

import java.awt.*;
import java.io.File;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import dao.PhieuHuyThuocDAO;
import entity.*;
import gui.forms.TaoPhieuHuyThuocForm;
import utils.QuanLyPhien;
import utils.XuatPhieuHuyThuocPDF;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Controller xử lý logic cho màn hình tạo phiếu hủy thuốc
 * CLEAN VERSION - Tách biệt rõ ràng giữa UI và Business Logic
 */
public class TaoPhieuHuyThuocController {
    
    // ==================== CONSTANTS ====================
    
    private static final int THOI_GIAN_TRE_TIM_KIEM_MS = 300;
    private static final int DO_DAI_TU_KHOA_TOI_THIEU = 2;
    private static final String TIM_KIEM_MAC_DINH = "Tìm kiếm thuốc HẾT HẠN theo mã, tên hoặc số lô...";
    private static final String DINH_DANG_TIEN = "#,###";
    private static final String DINH_DANG_NGAY_GIO = "dd/MM/yyyy HH:mm";
    private static final String DINH_DANG_NGAY = "dd/MM/yyyy";
    
    // ==================== ATTRIBUTES ====================
    
    private final TaoPhieuHuyThuocForm giaoDien;
    private final PhieuHuyThuocDAO phieuHuyDAO;
    private final DecimalFormat dinhDangTien;
    private final DateTimeFormatter dinhDangNgayGio;
    private final DateTimeFormatter dinhDangNgay;
    
    // Nhân viên đang đăng nhập (lấy từ phiên đăng nhập)
    private NhanVien nhanVienDangNhap;
    private String maNhanVienHienTai;
    
    private Timer boHenThoiTimKiem;
    
    // ==================== CONSTRUCTOR ====================
    
    /**
     * Constructor cũ (nếu chỗ khác còn dùng) - không biết nhân viên
     * -> có thể set sau bằng datNhanVienDangNhap(...)
     */
    public TaoPhieuHuyThuocController(TaoPhieuHuyThuocForm giaoDien) {
        this(giaoDien, null);
    }
    
    /**
     * Constructor mới: nhận luôn nhân viên đang đăng nhập
     */
    public TaoPhieuHuyThuocController(TaoPhieuHuyThuocForm giaoDien, NhanVien nhanVienDangNhap) {
        this.giaoDien = giaoDien;
        this.phieuHuyDAO = new PhieuHuyThuocDAO();
        this.dinhDangTien = new DecimalFormat(DINH_DANG_TIEN);
        this.dinhDangNgayGio = DateTimeFormatter.ofPattern(DINH_DANG_NGAY_GIO);
        this.dinhDangNgay = DateTimeFormatter.ofPattern(DINH_DANG_NGAY);
        this.nhanVienDangNhap = nhanVienDangNhap;
        
        khoiTaoController();
    }
    
    // ==================== INITIALIZATION ====================
    
    private void khoiTaoController() {
    	layThongTinNhanVienDangNhap(); 
        taoMaPhieuHuyMoi();
        capNhatThoiGianLapPhieu();
        dangKyTatCaSuKien();
    }
    
    private void dangKyTatCaSuKien() {
        dangKySuKienTimKiem();
        dangKySuKienQuetMa();
        dangKySuKienXoaThuoc();
        dangKySuKienXacNhan();
    }
    
    //============= Lấy thông tin nhân viên====================
    
    private void layThongTinNhanVienDangNhap() {
        TaiKhoan taiKhoan = QuanLyPhien.layTheBien().layTaiKhoanDangNhap();
        
        if (taiKhoan != null && taiKhoan.getNhanVien() != null) {
            this.maNhanVienHienTai = taiKhoan.getNhanVien().getMa();
            
            // Cập nhật tên nhân viên trên giao diện
            String tenNhanVien = taiKhoan.getNhanVien().getHoTen();
            if (giaoDien.getLblTenNguoiDung() != null) {
                giaoDien.getLblTenNguoiDung().setText(tenNhanVien);
            }
            
            System.out.println("✓ Nhân viên lập phiếu hủy: " + tenNhanVien + " (" + maNhanVienHienTai + ")");
        } else {
            System.err.println("⚠ Không tìm thấy thông tin nhân viên đang đăng nhập!");
            this.maNhanVienHienTai = "NV00000001"; // Giá trị dự phòng
        }
    }
    
    
    // ==================== TÌM KIẾM THUỐC ====================
    
    private void dangKySuKienTimKiem() {
        JTextField txtTimKiem = giaoDien.getTxtTimKiem();
        if (txtTimKiem == null) return;
        
        txtTimKiem.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
                    giaoDien.anKetQuaTimKiem();
                    txtTimKiem.setText("");
                }
            }
        });
        
        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { timKiemVoiTreDelay(); }
            @Override
            public void removeUpdate(DocumentEvent e) { timKiemVoiTreDelay(); }
            @Override
            public void changedUpdate(DocumentEvent e) { timKiemVoiTreDelay(); }
        });
        
        txtTimKiem.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                Timer timer = new Timer(200, event -> {
                    if (!txtTimKiem.hasFocus()) {
                        giaoDien.anKetQuaTimKiem();
                        if (txtTimKiem.getText().trim().isEmpty()) {
                            txtTimKiem.setText(TIM_KIEM_MAC_DINH);
                            txtTimKiem.setForeground(new Color(150, 150, 150));
                        }
                    }
                });
                timer.setRepeats(false);
                timer.start();
            }
        });
    }
    
    private void timKiemVoiTreDelay() {
        if (boHenThoiTimKiem != null && boHenThoiTimKiem.isRunning()) {
            boHenThoiTimKiem.stop();
        }
        
        boHenThoiTimKiem = new Timer(THOI_GIAN_TRE_TIM_KIEM_MS, e -> {
            SwingUtilities.invokeLater(this::timKiemVaHienThi);
        });
        boHenThoiTimKiem.setRepeats(false);
        boHenThoiTimKiem.start();
    }
    
    private void timKiemVaHienThi() {
        String tuKhoa = layTuKhoaTimKiem();
        
        if (tuKhoa.isEmpty() || tuKhoa.length() < DO_DAI_TU_KHOA_TOI_THIEU) {
            giaoDien.anKetQuaTimKiem();
            return;
        }
        
        try {
            List<Thuoc> danhSachThuoc = phieuHuyDAO.timKiemThuoc(tuKhoa);
            giaoDien.hienThiKetQuaTimKiem(danhSachThuoc);
        } catch (Exception e) {
            hienThiLoi("Lỗi tìm kiếm: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private String layTuKhoaTimKiem() {
        JTextField txtTimKiem = giaoDien.getTxtTimKiem();
        if (txtTimKiem == null) return "";
        
        String tuKhoa = txtTimKiem.getText().trim();
        return tuKhoa.equals(TIM_KIEM_MAC_DINH) ? "" : tuKhoa;
    }
    
    // ==================== QUÉT MÃ VẠCH ====================
    
    private void dangKySuKienQuetMa() {
        JButton btnScan = giaoDien.getBtnScan();
        if (btnScan == null) return;
        
        xoaActionListenerCu(btnScan);
        btnScan.addActionListener(e -> xuLyQuetMaThuoc());
    }
    
    private void xuLyQuetMaThuoc() {
        String maThuoc = JOptionPane.showInputDialog(
            giaoDien,
            "Nhập mã thuốc hoặc quét mã vạch:",
            "Quét mã thuốc",
            JOptionPane.PLAIN_MESSAGE
        );
        
        if (maThuoc == null || maThuoc.trim().isEmpty()) return;
        
        try {
            Thuoc thuoc = phieuHuyDAO.layThuocTheoMa(maThuoc.trim());
            if (thuoc != null) {
                if (!kiemTraThuocHetHan(thuoc)) {
                    String thongBao = layThongBaoHanSuDung(thuoc);
                    hienThiLoi(thongBao != null ? thongBao : "Không thể thêm thuốc chưa hết hạn!");
                    return;
                }
                themHoacTangSoLuongThuoc(thuoc);
            } else {
                hienThiLoi("Không tìm thấy thuốc với mã: " + maThuoc);
            }
        } catch (Exception e) {
            hienThiLoi("Lỗi quét mã: " + e.getMessage());
        }
    }
    
    // ==================== QUẢN LÝ BẢNG THUỐC ====================
    private void dangKySuKienXoaThuoc() {
        if (giaoDien.getBtnXoaThuoc() == null) return;
        
        xoaActionListenerCu(giaoDien.getBtnXoaThuoc());
        giaoDien.getBtnXoaThuoc().addActionListener(e -> {
            giaoDien.xoaThuocDaChon();
        });
    }

    public void themHoacTangSoLuongThuoc(Thuoc thuoc) {
        if (thuoc == null) return;
        
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null) return;
        
        int viTriThuoc = timViTriThuocTrongBang(thuoc.getMa());
        
        if (viTriThuoc >= 0) {
            // ✅ NẾU ĐÃ CÓ TRONG BẢNG -> THÔNG BÁO (không tăng số lượng nữa)
            hienThiThongBao("Thuốc '" + thuoc.getTenThuoc() + "' đã có trong danh sách hủy!");
        } else {
            themThuocMoiVaoBang(thuoc);
        }
        
        giaoDien.anKetQuaTimKiem();
        giaoDien.getTxtTimKiem().setText("");
    }
    
    private boolean kiemTraThuocHetHan(Thuoc thuoc) {
        if (thuoc.getHanSuDung() == null) {
            return false; // Không có thông tin hạn sử dụng -> không cho thêm
        }
        
        LocalDate ngayHienTai = LocalDate.now();
        return thuoc.getHanSuDung().isBefore(ngayHienTai) || 
               thuoc.getHanSuDung().isEqual(ngayHienTai);
    }
    
    private String layThongBaoHanSuDung(Thuoc thuoc) {
        if (thuoc.getHanSuDung() == null) {
            return "Thuốc không có thông tin hạn sử dụng!";
        }
        
        LocalDate ngayHienTai = LocalDate.now();
        LocalDate hanSuDung = thuoc.getHanSuDung();
        
        if (hanSuDung.isAfter(ngayHienTai)) {
            long soNgayConLai = java.time.temporal.ChronoUnit.DAYS.between(ngayHienTai, hanSuDung);
            return String.format("Thuốc '%s' chưa hết hạn!\nHạn sử dụng: %s (còn %d ngày)\n\nChỉ được thêm thuốc đã hết hạn vào phiếu hủy.",
                thuoc.getTenThuoc(),
                hanSuDung.format(dinhDangNgay),
                soNgayConLai);
        }
        
        return null; // Đã hết hạn, OK
    }
    

    
    private int timViTriThuocTrongBang(String maThuoc) {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null) return -1;
        
        for (int i = 0; i < mauBang.getRowCount(); i++) {
            String maTrongBang = mauBang.getValueAt(i, 1).toString();
            if (maTrongBang.equals(maThuoc)) {
                return i;
            }
        }
        return -1;
    }
    
    private void themThuocMoiVaoBang(Thuoc thuoc) {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null) return;
        
        // Kiểm tra đơn vị tính
        DonViTinh dvtCoSo = thuoc.getDonViTinh();
        if (dvtCoSo == null) {
            hienThiLoi("Không tìm thấy thông tin đơn vị tính cho thuốc: " + thuoc.getTenThuoc());
            return;
        }
        
        if (!kiemTraThuocHetHan(thuoc)) {
            String thongBao = layThongBaoHanSuDung(thuoc);
            hienThiLoi(thongBao != null ? thongBao : "Không thể thêm thuốc chưa hết hạn!");
            return;
        }
        
        // Kiểm tra tồn kho
        if (thuoc.getSoLuong() <= 0) {
            hienThiLoi("Thuốc " + thuoc.getTenThuoc() + " đã hết hàng!");
            return;
        }
        
        int stt = mauBang.getRowCount() + 1;
        
        // ✅ SỐ LƯỢNG = TOÀN BỘ TỒN KHO (không cho sửa)
        Object[] hangMoi = {
            stt,
            thuoc.getMa(),
            thuoc.getTenThuoc(),
            thuoc.getSoLo(),
            thuoc.getHanSuDung(),
            dvtCoSo.getTenDonViTinh(),
            thuoc.getSoLuong()  // ✅ TOÀN BỘ SỐ LƯỢNG TỒN
        };
        
        mauBang.addRow(hangMoi);
        
        System.out.println(String.format(
            "✓ Thêm thuốc HẾT HẠN (hủy toàn bộ): %s - SL: %d %s (HSD: %s)",
            thuoc.getTenThuoc(),
            thuoc.getSoLuong(),
            dvtCoSo.getTenDonViTinh(),
            thuoc.getHanSuDung().format(dinhDangNgay)
        ));
    }
    
    // ==================== LƯU PHIẾU HỦY ====================
    
    private void dangKySuKienXacNhan() {
        JButton btnXacNhan = giaoDien.getBtnXacNhan();
        if (btnXacNhan == null) return;
        
        xoaActionListenerCu(btnXacNhan);
        btnXacNhan.addActionListener(e -> xuLyLuuPhieuHuy());
    }
    
    private void xuLyLuuPhieuHuy() {
        if (!kiemTraDuLieuHopLe()) return;
        
        try {
            PhieuHuyThuoc phieuHuy = taoPhieuHuyTuGiaoDien();
            List<ChiTietPhieuHuyThuoc> danhSachChiTiet = taoChiTietPhieuHuyTuGiaoDien();
            
            System.out.println("Đang lưu phiếu hủy: " + phieuHuy.getMa());
            
            boolean thanhCong = phieuHuyDAO.themPhieuHuyVaChiTiet(
                phieuHuy,
                danhSachChiTiet
            );
            
            if (thanhCong) {
                System.out.println("✓ Lưu phiếu hủy thành công: " + phieuHuy.getMa());
                xuLyLuuThanhCong(phieuHuy, danhSachChiTiet);
            } else {
                hienThiLoi("Lỗi khi hủy thuốc. Vui lòng thử lại!");
            }
        } catch (Exception e) {
            hienThiLoi("Lỗi: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void xuLyLuuThanhCong(PhieuHuyThuoc phieuHuy, List<ChiTietPhieuHuyThuoc> danhSachChiTiet) {
        hienThiThongBao("Hủy thuốc thành công!\nMã phiếu: " + phieuHuy.getMa());
        
        if (giaoDien.coInPhieuHuy()) {
            inPhieuHuy(phieuHuy, danhSachChiTiet);
        }
        
        lamMoiForm();
    }
    
    private boolean kiemTraDuLieuHopLe() {
        // ✅ KIỂM TRA MÃ NHÂN VIÊN
        if (maNhanVienHienTai == null || maNhanVienHienTai.trim().isEmpty()) {
            hienThiLoi("Không xác định được nhân viên đang đăng nhập!\nVui lòng đăng nhập lại.");
            return false;
        }
        
        if (!kiemTraCoThuocTrongBang()) {
            hienThiLoi("Vui lòng thêm ít nhất một loại thuốc!");
            return false;
        }
        
        if (!kiemTraLyDoHuy()) {
            hienThiLoi("Vui lòng nhập lý do hủy!");
            return false;
        }
        
        return kiemTraSoLieuTatCaHang();
    }
    
    private boolean kiemTraCoThuocTrongBang() {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        return mauBang != null && mauBang.getRowCount() > 0;
    }
    
    private boolean kiemTraLyDoHuy() {
        String lyDoHuy = giaoDien.layLyDoHuy();
        return lyDoHuy != null && !lyDoHuy.trim().isEmpty();
    }
    
    private boolean kiemTraSoLieuTatCaHang() {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null) return false;
        
        // ✅ CHỈ CẦN KIỂM TRA CÓ DỮ LIỆU HAY KHÔNG
        // Vì số lượng đã được lấy từ tồn kho, đảm bảo > 0
        
        for (int i = 0; i < mauBang.getRowCount(); i++) {
            try {
                int soLuong = Integer.parseInt(mauBang.getValueAt(i, 6).toString());
                if (soLuong <= 0) {
                    hienThiLoi("Dữ liệu không hợp lệ ở dòng " + (i + 1));
                    return false;
                }
            } catch (Exception e) {
                hienThiLoi("Dữ liệu không hợp lệ ở dòng " + (i + 1));
                return false;
            }
        }
        
        return true;
    }
    
    private PhieuHuyThuoc taoPhieuHuyTuGiaoDien() {
        PhieuHuyThuoc phieuHuy = new PhieuHuyThuoc();
        
        phieuHuy.setMa(giaoDien.layMaPhieuHuy());
        phieuHuy.setThoiGianLap(LocalDateTime.now());
        
        // ✅ SỬ DỤNG MÃ NHÂN VIÊN TỪ SESSION
        NhanVien nhanVien = new NhanVien();
        nhanVien.setMa(maNhanVienHienTai);
        phieuHuy.setNhanVien(nhanVien);
        phieuHuy.setLyDoHuy(giaoDien.layLyDoHuy());
        phieuHuy.setPhuongThuc(giaoDien.layPhuongThucHuy());
        phieuHuy.setDiaDiem(giaoDien.layDiaDiemHuy());
        
        // Parse ngày phê duyệt
        String ngayPheDuyetStr = giaoDien.layNgayPheDuyet();
        if (ngayPheDuyetStr != null && !ngayPheDuyetStr.trim().isEmpty()) {
            try {
                phieuHuy.setNgayDuyet(LocalDate.parse(ngayPheDuyetStr, dinhDangNgay));
            } catch (Exception e) {
                phieuHuy.setNgayDuyet(LocalDate.now());
            }
        } else {
            phieuHuy.setNgayDuyet(LocalDate.now());
        }
        
        phieuHuy.setGhiChu(giaoDien.layGhiChu());
        
        return phieuHuy;
    }
    
    private List<ChiTietPhieuHuyThuoc> taoChiTietPhieuHuyTuGiaoDien() {
        List<ChiTietPhieuHuyThuoc> danhSachChiTiet = new ArrayList<>();
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        String maPhieuHuy = giaoDien.layMaPhieuHuy();
        
        for (int i = 0; i < mauBang.getRowCount(); i++) {
            ChiTietPhieuHuyThuoc chiTiet = taoChiTietTuHang(i, maPhieuHuy);
            if (chiTiet != null) {
                danhSachChiTiet.add(chiTiet);
            }
        }
        
        return danhSachChiTiet;
    }
    
    private ChiTietPhieuHuyThuoc taoChiTietTuHang(int hang, String maPhieuHuy) {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        
        try {
            ChiTietPhieuHuyThuoc chiTiet = new ChiTietPhieuHuyThuoc();
            
            // Set PhieuHuyThuoc object
            PhieuHuyThuoc phieuHuy = new PhieuHuyThuoc();
            phieuHuy.setMa(maPhieuHuy);
            chiTiet.setPhieuHuyThuoc(phieuHuy);
            
            // Get và set Thuoc object
            String maThuoc = mauBang.getValueAt(hang, 1).toString();
            Thuoc thuoc = phieuHuyDAO.layThuocTheoMa(maThuoc);
            if (thuoc == null) {
                System.err.println("⚠ Không tìm thấy thuốc: " + maThuoc);
                return null;
            }
            chiTiet.setThuoc(thuoc);
            
            // ✅ LẤY SỐ LƯỢNG TỪ CỘT 6 (TOÀN BỘ TỒN KHO)
            int soLuongHuy = Integer.parseInt(mauBang.getValueAt(hang, 6).toString());
            chiTiet.setSoLuong(soLuongHuy);
            
            // Set đơn giá từ thuốc
            chiTiet.setDonGia(thuoc.getGiaBan());
            
            System.out.println(String.format(
                "Chi tiết hủy: %s - %d %s (Toàn bộ tồn kho)",
                thuoc.getTenThuoc(),
                chiTiet.getSoLuong(),
                thuoc.getDonViTinh().getTenDonViTinh()
            ));
            
            return chiTiet;
        } catch (Exception e) {
            System.err.println("Lỗi tạo chi tiết tại hàng " + hang + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
 // ==================== IN PHIẾU HỦY ====================
    private void inPhieuHuy(PhieuHuyThuoc phieuHuy, List<ChiTietPhieuHuyThuoc> danhSachChiTiet) {
        try {
            // ✅ Lấy thông tin nhân viên từ Session (GIỐNG PHIẾU HOÀN TRẢ)
            NhanVien nhanVienHienTai = QuanLyPhien.layTheBien().layNhanVienDangNhap();
            if (nhanVienHienTai != null) {
                phieuHuy.setNhanVien(nhanVienHienTai);
                System.out.println("✓ Nhân viên in phiếu hủy: " + nhanVienHienTai.getHoTen());
            } else {
                System.err.println("⚠ Không tìm thấy thông tin nhân viên trong session!");
                // Vẫn tiếp tục in, nhưng có thể thiếu tên nhân viên
            }
            
            // Mở dialog chọn nơi lưu
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Lưu phiếu hủy thuốc");
            fileChooser.setSelectedFile(new File(phieuHuy.getMa() + ".pdf"));
            
            FileNameExtensionFilter filter = new FileNameExtensionFilter("PDF Files", "pdf");
            fileChooser.setFileFilter(filter);
            
            int userSelection = fileChooser.showSaveDialog(giaoDien);
            
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                
                // Xuất PDF
                XuatPhieuHuyThuocPDF.xuatPhieuHuyThuocPDF(
                    phieuHuy,
                    danhSachChiTiet,
                    fileToSave
                );
                
                System.out.println("✓ Đã in phiếu hủy: " + fileToSave.getAbsolutePath());
            }
        } catch (Exception e) {
            hienThiLoi("Lỗi in phiếu: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ==================== LÀM MỚI FORM ====================
    
    public void lamMoiForm() {
        xoaToanBoDuLieuForm();
        taoMaPhieuHuyMoi();
        capNhatThoiGianLapPhieu();
    }
    
    private void xoaToanBoDuLieuForm() {
        giaoDien.lamMoiForm();
    }
    
    // ==================== TẠO MÃ VÀ THỜI GIAN ====================
    
    private void taoMaPhieuHuyMoi() {
        try {
            String maMoi = phieuHuyDAO.taoMaPhieuHuyTuDongAnToan();
            JTextField txtMaPhieuHuy = giaoDien.getTxtMaPhieuHuy();
            if (txtMaPhieuHuy != null) {
                txtMaPhieuHuy.setText(maMoi);
                System.out.println("✓ Đã tạo mã phiếu hủy: " + maMoi);
            }
        } catch (Exception e) {
            hienThiLoi("Lỗi tạo mã phiếu hủy: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void capNhatThoiGianLapPhieu() {
        String thoiGian = LocalDateTime.now().format(dinhDangNgayGio);
        giaoDien.datThoiGianLapPhieu(thoiGian);
    }
    
    // ==================== UTILITIES ====================
    
    private void xoaActionListenerCu(AbstractButton button) {
        if (button == null) return;
        for (java.awt.event.ActionListener listener : button.getActionListeners()) {
            button.removeActionListener(listener);
        }
    }
    
    private void hienThiThongBao(String thongDiep) {
        SwingUtilities.invokeLater(() ->
            JOptionPane.showMessageDialog(
                giaoDien,
                thongDiep,
                "Thành công",
                JOptionPane.INFORMATION_MESSAGE
            )
        );
    }
    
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
    
//    private boolean kiemTraNhanVienDangNhap() {
//        if (nhanVienDangNhap == null ||
//            nhanVienDangNhap.getMa() == null ||
//            nhanVienDangNhap.getMa().trim().isEmpty()) {
//            
//            hienThiLoi("Không xác định được nhân viên đang đăng nhập.\nVui lòng đăng nhập lại hoặc truyền NhanVien vào controller!");
//            return false;
//        }
//        return true;
//    }
    
    
    
    public PhieuHuyThuocDAO layPhieuHuyDAO() {
        return this.phieuHuyDAO;
    }
    
    // ==================== CLEANUP ====================
    
    public void dongTaiNguyen() {
        if (boHenThoiTimKiem != null && boHenThoiTimKiem.isRunning()) {
            boHenThoiTimKiem.stop();
        }
        
        if (phieuHuyDAO != null) {
            phieuHuyDAO.dongKetNoi();
        }
    }
}
