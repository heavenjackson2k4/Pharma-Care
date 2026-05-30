package controller;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import dao.PhieuHoanTraThuocDAO;
import entity.*;
import gui.forms.TaoPhieuHoanTraThuocForm;
import utils.QuanLyPhien;
import utils.XuatPhieuHoanTraPDF;

/**
 * Controller xử lý logic cho màn hình tạo phiếu hoàn trả thuốc
 * CLEAN VERSION - Tách biệt rõ ràng giữa UI và Business Logic
 */
public class TaoPhieuHoanTraThuocController {

    // ==================== CONSTANTS ====================
    private static final int THOI_GIAN_TRE_TIM_KIEM_MS = 300;
    private static final int DO_DAI_TU_KHOA_TOI_THIEU = 2;
    private static final String DINH_DANG_TIEN = "#,###";
    private static final String DINH_DANG_NGAY_GIO = "dd/MM/yyyy HH:mm";
    private static final String DINH_DANG_NGAY = "dd/MM/yyyy";
    private static final String PLACEHOLDER_TIM_KIEM = "Tìm kiếm hóa đơn theo mã hoặc khách hàng...";

    // ==================== ATTRIBUTES ====================
    private final TaoPhieuHoanTraThuocForm giaoDien;
    private final PhieuHoanTraThuocDAO phieuHoanTraDAO;
    private final DecimalFormat dinhDangTien;
    private final DateTimeFormatter dinhDangNgayGio;
    private final DateTimeFormatter dinhDangNgay;
    private String maNhanVienHienTai;

    private Timer boHenThoiTimKiem;
    private HoaDon hoaDonHienTai;
    private List<ChiTietHoaDon> chiTietHoaDonHienTai;

    // ==================== CONSTRUCTOR ====================
    public TaoPhieuHoanTraThuocController(TaoPhieuHoanTraThuocForm giaoDien) {
        this.giaoDien = giaoDien;
        this.phieuHoanTraDAO = new PhieuHoanTraThuocDAO();
        this.dinhDangTien = new DecimalFormat(DINH_DANG_TIEN);
        this.dinhDangNgayGio = DateTimeFormatter.ofPattern(DINH_DANG_NGAY_GIO);
        this.dinhDangNgay = DateTimeFormatter.ofPattern(DINH_DANG_NGAY);

        
        khoiTaoController();
    }

    // ==================== INITIALIZATION ====================
    private void khoiTaoController() {
    	layThongTinNhanVienDangNhap();
        taoMaPhieuHoanTraMoi();
        capNhatThoiGianLapPhieu();
        dangKyTatCaSuKien();
    }

    private void dangKyTatCaSuKien() {
        dangKySuKienTimKiemHoaDon();
        dangKySuKienLuuPhieuHoanTra();
    }
    
//    private String layMaNhanVienTuSession() {
//        return SessionManager.getInstance().getNhanVienDangNhap().getMa();
//    }

    // ==================== TÌM KIẾM HÓA ĐƠN ====================
    private void dangKySuKienTimKiemHoaDon() {
        JTextField txtTimKiem = giaoDien.getTxtTimKiem();
        if (txtTimKiem == null) return;

        txtTimKiem.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
                    giaoDien.anKetQuaTimKiemHoaDon();
                    txtTimKiem.setText("");
                }
            }
        });

        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { timKiemHoaDonVoiTreDelay(); }
            @Override
            public void removeUpdate(DocumentEvent e) { timKiemHoaDonVoiTreDelay(); }
            @Override
            public void changedUpdate(DocumentEvent e) { timKiemHoaDonVoiTreDelay(); }
        });

        txtTimKiem.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                Timer timer = new Timer(200, event -> {
                    if (!txtTimKiem.hasFocus()) {
                        giaoDien.anKetQuaTimKiemHoaDon();
                    }
                });
                timer.setRepeats(false);
                timer.start();
            }
        });
    }
    
    private void layThongTinNhanVienDangNhap() {
        TaiKhoan taiKhoan = QuanLyPhien.layTheBien().layTaiKhoanDangNhap();
        
        if (taiKhoan != null && taiKhoan.getNhanVien() != null) {
            this.maNhanVienHienTai = taiKhoan.getNhanVien().getMa();
            
            // Cập nhật tên nhân viên trên giao diện
            String tenNhanVien = taiKhoan.getNhanVien().getHoTen();
            if (giaoDien.getLblTenNguoiDung() != null) {
                giaoDien.getLblTenNguoiDung().setText(tenNhanVien);
            }
            
            System.out.println("✓ Nhân viên lập phiếu: " + tenNhanVien + " (" + maNhanVienHienTai + ")");
        } else {
            System.err.println("⚠ Không tìm thấy thông tin nhân viên đang đăng nhập!");
            this.maNhanVienHienTai = "NV00000001"; // Giá trị dự phòng
        }
    }

    private void timKiemHoaDonVoiTreDelay() {
        if (boHenThoiTimKiem != null && boHenThoiTimKiem.isRunning()) {
            boHenThoiTimKiem.stop();
        }

        boHenThoiTimKiem = new Timer(THOI_GIAN_TRE_TIM_KIEM_MS, e -> {
            SwingUtilities.invokeLater(this::timKiemVaHienThiHoaDon);
        });
        boHenThoiTimKiem.setRepeats(false);
        boHenThoiTimKiem.start();
    }

    private void timKiemVaHienThiHoaDon() {
        String tuKhoa = layTuKhoaTimKiemHoaDon();

        if (tuKhoa.isEmpty() || tuKhoa.length() < DO_DAI_TU_KHOA_TOI_THIEU) {
            giaoDien.anKetQuaTimKiemHoaDon();
            return;
        }

        try {
            List<HoaDon> danhSachHoaDon = phieuHoanTraDAO.timKiemHoaDon(tuKhoa, null, null);

            // Chuyển đổi sang định dạng hiển thị
            List<Object[]> danhSachHienThi = new ArrayList<>();
            for (HoaDon hd : danhSachHoaDon) {
                String khachHang = hd.getKhachHang() != null ?
                    hd.getKhachHang().getHoTen() : "Khách lẻ";
                String ngay = hd.getThoiGianLap() != null ?
                    hd.getThoiGianLap().format(dinhDangNgayGio) : "";

                // Tính tổng tiền từ chi tiết
                List<ChiTietHoaDon> chiTiet = phieuHoanTraDAO.layChiTietHoaDon(hd.getMa());
                double tongTienThuoc = chiTiet.stream()
                    .mapToDouble(ct -> ct.getSoLuong() * ct.getDonGia())
                    .sum();
                double tongTien = tongTienThuoc + hd.getThueVAT() - hd.getGiamGia();

                danhSachHienThi.add(new Object[]{
                    hd.getMa(),
                    khachHang,
                    ngay,
                    dinhDangTien.format(tongTien)
                });
            }

            giaoDien.hienThiKetQuaTimKiemHoaDon(danhSachHienThi);

        } catch (Exception e) {
            hienThiLoi("Lỗi tìm kiếm hóa đơn: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String layTuKhoaTimKiemHoaDon() {
        JTextField txtTimKiem = giaoDien.getTxtTimKiem();
        if (txtTimKiem == null) return "";

        String tuKhoa = txtTimKiem.getText().trim();
        return tuKhoa.equals(PLACEHOLDER_TIM_KIEM) ? "" : tuKhoa;
    }

    // ==================== XỬ LÝ HÓA ĐƠN ====================
    /**
     * Load hóa đơn và chi tiết vào form
     */
    public void taiHoaDon(String maHoaDon) {
        try {
            // Kiểm tra hóa đơn đã hoàn trả chưa
            if (phieuHoanTraDAO.kiemTraHoaDonDaHoanTra(maHoaDon)) {
                hienThiLoi("Hóa đơn " + maHoaDon + " đã được hoàn trả trước đó!\nVui lòng chọn hóa đơn khác.");
                return;
            }

            HoaDon hoaDon = phieuHoanTraDAO.layHoaDonTheoMa(maHoaDon);
            if (hoaDon == null) {
                hienThiLoi("Không tìm thấy hóa đơn: " + maHoaDon);
                return;
            }

            hoaDonHienTai = hoaDon;

            // Cập nhật thông tin hóa đơn
            giaoDien.datMaHoaDon(hoaDon.getMa());

            // Cập nhật khách hàng
            if (hoaDon.getKhachHang() != null) {
                giaoDien.datKhachHang(
                    hoaDon.getKhachHang().getMa(),
                    hoaDon.getKhachHang().getHoTen(),
                    hoaDon.getKhachHang().getSdt()
                );
            }

            // Load chi tiết hóa đơn
            chiTietHoaDonHienTai = phieuHoanTraDAO.layChiTietHoaDon(maHoaDon);
            hienThiChiTietHoaDon(chiTietHoaDonHienTai);

            // Cập nhật tổng tiền
            capNhatTongTienPhieu();

            System.out.println("✓ Đã load hóa đơn: " + maHoaDon);

        } catch (Exception e) {
            hienThiLoi("Lỗi tải hóa đơn: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Hiển thị danh sách thuốc từ hóa đơn
     * Đơn vị tính lấy từ thuốc (không cho chỉnh sửa)
     */
    private void hienThiChiTietHoaDon(List<ChiTietHoaDon> danhSachChiTiet) {
        // Xóa dữ liệu cũ
        giaoDien.xoaTatCaThuoc();

        // Thêm từng dòng vào bảng
        for (ChiTietHoaDon chiTiet : danhSachChiTiet) {
            Thuoc thuoc = chiTiet.getThuoc();
            if (thuoc == null) continue;

            // Lấy đơn vị tính từ thuốc (đơn vị cơ sở)
            String donViTinh = thuoc.getDonViTinh() != null ? 
                thuoc.getDonViTinh().getTenDonViTinh() : "N/A";

            giaoDien.themDongThuoc(
                thuoc.getMa(),
                thuoc.getTenThuoc(),
                thuoc.getSoLo() != null ? thuoc.getSoLo() : "N/A",
                thuoc.getHanSuDung() != null ? thuoc.getHanSuDung().format(dinhDangNgay) : "N/A",
                donViTinh,
                chiTiet.getSoLuong(),
                chiTiet.getDonGia()
            );
        }
    }

    // ==================== TÍNH TOÁN TIỀN ====================
    private void capNhatTongTienPhieu() {
        double tongTienHoaDon = tinhTongTienHoaDon();
        double tongTienPhieuHoanTra = tinhTongTienPhieuHoanTra();
        double tienHoanTra = tongTienPhieuHoanTra;

        giaoDien.capNhatTongTien(tongTienHoaDon, tongTienPhieuHoanTra, tienHoanTra);
    }

    /**
     * Tính tổng tiền hóa đơn gốc
     * Công thức: Tổng tiền thuốc + VAT - Giảm giá
     */
    private double tinhTongTienHoaDon() {
        if (hoaDonHienTai == null || chiTietHoaDonHienTai == null) {
            return 0;
        }

        // Tính tổng tiền thuốc từ chi tiết
        double tongTienThuoc = chiTietHoaDonHienTai.stream()
            .mapToDouble(ct -> ct.getSoLuong() * ct.getDonGia())
            .sum();

        // Tổng tiền = Tổng tiền thuốc + VAT - Giảm giá
        double tongTien = tongTienThuoc + hoaDonHienTai.getThueVAT() - hoaDonHienTai.getGiamGia();

        System.out.println(String.format(
            "Tính tổng HĐ gốc: Thuốc=%s + VAT=%s - Giảm giá=%s = %s",
            dinhDangTien.format(tongTienThuoc),
            dinhDangTien.format(hoaDonHienTai.getThueVAT()),
            dinhDangTien.format(hoaDonHienTai.getGiamGia()),
            dinhDangTien.format(tongTien)
        ));

        return tongTien;
    }

    /**
     * Tính tổng tiền phiếu hoàn trả (thuốc trả lại)
     */
    private double tinhTongTienPhieuHoanTra() {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null) return 0;

        double tongTien = 0;
        for (int i = 0; i < mauBang.getRowCount(); i++) {
            try {
                String thanhTienStr = mauBang.getValueAt(i, 8).toString().replaceAll("[,.]", "");
                tongTien += Double.parseDouble(thanhTienStr);
            } catch (Exception e) {
                System.err.println("Lỗi tính tổng tiền hàng " + i + ": " + e.getMessage());
            }
        }

        return tongTien;
    }

    // ==================== LƯU PHIẾU HOÀN TRẢ ====================
    private void dangKySuKienLuuPhieuHoanTra() {
        JButton btnXacNhan = giaoDien.getBtnXacNhan();
        if (btnXacNhan == null) return;

        xoaActionListenerCu(btnXacNhan);
        btnXacNhan.addActionListener(e -> xuLyLuuPhieuHoanTra());
    }

    private void xuLyLuuPhieuHoanTra() {
        if (!kiemTraDuLieuHopLe()) return;

        try {
            PhieuHoanTraThuoc phieuHoanTra = taoPhieuHoanTraTuGiaoDien();
            List<ChiTietPhieuHoanTraThuoc> danhSachChiTiet = taoChiTietPhieuHoanTraTuGiaoDien();

            System.out.println("Đang lưu phiếu hoàn trả: " + phieuHoanTra.getMa());

            boolean thanhCong = phieuHoanTraDAO.themPhieuHoanTraVaChiTiet(
                phieuHoanTra,
                danhSachChiTiet
            );

            if (thanhCong) {
                System.out.println("✓ Lưu phiếu hoàn trả thành công: " + phieuHoanTra.getMa());
                xuLyLuuThanhCong(phieuHoanTra, danhSachChiTiet);
            } else {
                hienThiLoi("Lỗi khi lưu phiếu hoàn trả. Vui lòng thử lại!");
            }

        } catch (Exception e) {
            hienThiLoi("Lỗi: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void xuLyLuuThanhCong(PhieuHoanTraThuoc phieuHoanTra, List<ChiTietPhieuHoanTraThuoc> danhSachChiTiet) {
        hienThiThongBao("Lưu phiếu hoàn trả thành công!\nMã phiếu: " + phieuHoanTra.getMa());

        if (giaoDien.coInPhieuHoanTra()) {
            inPhieuHoanTra(phieuHoanTra, danhSachChiTiet);
        }

        lamMoiForm();
    }

    private boolean kiemTraDuLieuHopLe() {
        if (!kiemTraCoHoaDon()) {
            hienThiLoi("Vui lòng chọn hóa đơn cần hoàn trả!");
            return false;
        }

        // Kiểm tra lần nữa trước khi lưu
        if (phieuHoanTraDAO.kiemTraHoaDonDaHoanTra(hoaDonHienTai.getMa())) {
            hienThiLoi("Hóa đơn " + hoaDonHienTai.getMa() + " đã được hoàn trả!\nVui lòng làm mới và chọn hóa đơn khác.");
            return false;
        }

        // Kiểm tra khách hàng từ hóa đơn
        if (hoaDonHienTai == null || hoaDonHienTai.getKhachHang() == null) {
            hienThiLoi("Hóa đơn không có thông tin khách hàng!");
            return false;
        }

        if (!kiemTraCoThuocTrongBang()) {
            hienThiLoi("Vui lòng thêm ít nhất một loại thuốc cần hoàn trả!");
            return false;
        }

        return true;
    }

    private boolean kiemTraCoHoaDon() {
        return hoaDonHienTai != null;
    }

    private boolean kiemTraCoThuocTrongBang() {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        return mauBang != null && mauBang.getRowCount() > 0;
    }

    private PhieuHoanTraThuoc taoPhieuHoanTraTuGiaoDien() {
        PhieuHoanTraThuoc phieuHoanTra = new PhieuHoanTraThuoc();
        phieuHoanTra.setMa(giaoDien.layMaPhieuHoanTra());
        phieuHoanTra.setThoiGianLap(LocalDateTime.now());

        // Set nhân viên
        NhanVien nhanVien = new NhanVien();
        nhanVien.setMa(maNhanVienHienTai);
        phieuHoanTra.setNhanVien(nhanVien);

        // Khách hàng luôn lấy từ hóa đơn
        if (hoaDonHienTai != null && hoaDonHienTai.getKhachHang() != null) {
            phieuHoanTra.setKhachHang(hoaDonHienTai.getKhachHang());
        } else {
            throw new IllegalStateException("Hóa đơn không có thông tin khách hàng!");
        }

        // Set hóa đơn
        phieuHoanTra.setHoaDon(hoaDonHienTai);
        phieuHoanTra.setGhiChu(giaoDien.layGhiChu());

        return phieuHoanTra;
    }

    private List<ChiTietPhieuHoanTraThuoc> taoChiTietPhieuHoanTraTuGiaoDien() {
        List<ChiTietPhieuHoanTraThuoc> danhSachChiTiet = new ArrayList<>();
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        String maPhieuHoanTra = giaoDien.layMaPhieuHoanTra();

        for (int i = 0; i < mauBang.getRowCount(); i++) {
            ChiTietPhieuHoanTraThuoc chiTiet = taoChiTietTuHang(i, maPhieuHoanTra);
            if (chiTiet != null) {
                danhSachChiTiet.add(chiTiet);
            }
        }

        return danhSachChiTiet;
    }

    private ChiTietPhieuHoanTraThuoc taoChiTietTuHang(int hang, String maPhieuHoanTra) {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();

        try {
            ChiTietPhieuHoanTraThuoc chiTiet = new ChiTietPhieuHoanTraThuoc();

            // Set PhieuHoanTraThuoc
            PhieuHoanTraThuoc phieuHoanTra = new PhieuHoanTraThuoc();
            phieuHoanTra.setMa(maPhieuHoanTra);
            chiTiet.setPhieuHoanTraThuoc(phieuHoanTra);

            // Get và set Thuoc
            String maThuoc = mauBang.getValueAt(hang, 1).toString();
            Thuoc thuoc = phieuHoanTraDAO.layThuocTheoMa(maThuoc);
            if (thuoc == null) {
                System.err.println("⚠ Không tìm thấy thuốc: " + maThuoc);
                return null;
            }
            chiTiet.setThuoc(thuoc);

            // Số lượng và đơn giá
            chiTiet.setSoLuong(Integer.parseInt(mauBang.getValueAt(hang, 6).toString()));
            chiTiet.setDonGia(layGiaTriTu(mauBang.getValueAt(hang, 7).toString()));

            System.out.println(String.format(
                "Chi tiết: %s - %d %s - Giá %s đ",
                thuoc.getTenThuoc(),
                chiTiet.getSoLuong(),
                thuoc.getDonViTinh().getTenDonViTinh(),
                dinhDangTien.format(chiTiet.getDonGia())
            ));

            return chiTiet;
        } catch (Exception e) {
            System.err.println("Lỗi tạo chi tiết tại hàng " + hang + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private void inPhieuHoanTra(PhieuHoanTraThuoc phieuHoanTra, List<ChiTietPhieuHoanTraThuoc> danhSachChiTiet) {
        try {
            // Đơn giản: Lấy thông tin nhân viên từ Session (đã có đầy đủ)
            NhanVien nhanVienHienTai = QuanLyPhien.layTheBien().layNhanVienDangNhap();
            if (nhanVienHienTai != null) {
                phieuHoanTra.setNhanVien(nhanVienHienTai);
                System.out.println("✓ Nhân viên in phiếu: " + nhanVienHienTai.getHoTen());
            }
            
            // Xuất PDF vào thư mục /pdf của project
            XuatPhieuHoanTraPDF.xuatPhieuHoanTraPDF(phieuHoanTra, danhSachChiTiet);
            System.out.println("✓ In phiếu hoàn trả thành công: " + phieuHoanTra.getMa());
        } catch (Exception e) {
            System.err.println("Lỗi in phiếu hoàn trả: " + e.getMessage());
            e.printStackTrace();
            hienThiLoi("Không thể in phiếu hoàn trả: " + e.getMessage());
        }
    }

    // ==================== LÀM MỚI FORM ====================
    public void lamMoiForm() {
        giaoDien.lamMoiForm();
        hoaDonHienTai = null;
        chiTietHoaDonHienTai = null;
        taoMaPhieuHoanTraMoi();
        capNhatThoiGianLapPhieu();
    }

    // ==================== TẠO MÃ VÀ THỜI GIAN ====================
    private void taoMaPhieuHoanTraMoi() {
        try {
            String maMoi = phieuHoanTraDAO.taoMaPhieuHoanTraTuDongAnToan();
            JTextField txtMaPhieuHoanTra = giaoDien.getTxtMaPhieuHoanTra();
            if (txtMaPhieuHoanTra != null) {
                txtMaPhieuHoanTra.setText(maMoi);
                System.out.println("✓ Đã tạo mã phiếu hoàn trả: " + maMoi);
            }
        } catch (Exception e) {
            hienThiLoi("Lỗi tạo mã phiếu hoàn trả: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void capNhatThoiGianLapPhieu() {
        JTextField txtThoiGian = giaoDien.getTxtThoiGianLapPhieu();
        if (txtThoiGian != null) {
            String thoiGian = LocalDateTime.now().format(dinhDangNgayGio);
            txtThoiGian.setText(thoiGian);
        }
    }

    // ==================== UTILITIES ====================
    private double layGiaTriTu(String chuoi) {
        if (chuoi == null || chuoi.trim().isEmpty()) return 0;
        try {
            return Double.parseDouble(chuoi.replaceAll("[,.]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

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

    // ==================== GETTERS & SETTERS ====================
    public void datMaNhanVienHienTai(String maNhanVien) {
        if (maNhanVien != null && !maNhanVien.trim().isEmpty()) {
            this.maNhanVienHienTai = maNhanVien;
        }
    }

    public String layMaNhanVienHienTai() {
        return this.maNhanVienHienTai;
    }

    public PhieuHoanTraThuocDAO layPhieuHoanTraDAO() {
        return this.phieuHoanTraDAO;
    }

    // ==================== CLEANUP ====================
    public void dongTaiNguyen() {
        if (boHenThoiTimKiem != null && boHenThoiTimKiem.isRunning()) {
            boHenThoiTimKiem.stop();
        }
        if (phieuHoanTraDAO != null) {
            phieuHoanTraDAO.dongKetNoi();
        }
    }
}