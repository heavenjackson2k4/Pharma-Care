package controller;

import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import dao.PhieuNhapDAO;
import entity.*;
import gui.forms.TaoPhieuNhapThuocForm;
import utils.QuanLyPhien;

public class TaoPhieuNhapThuocController {

    private static final int THOI_GIAN_TRE_TIM_KIEM_MS = 300;
    private static final int DO_DAI_TU_KHOA_TOI_THIEU = 2;
    private static final String GHI_CHU_MAC_DINH = "Ghi chú...";
    private static final String TIM_KIEM_MAC_DINH = "Tìm kiếm thuốc theo mã, tên hoặc số lô...";
    private static final String DINH_DANG_TIEN = "#,###";
    private static final String DINH_DANG_NGAY_GIO = "dd/MM/yyyy HH:mm";
    private static final double THUE_VAT_THUONG = 0.05; // 5%
    private static final double THUE_VAT_VAT_TU_Y_TE = 0.08; // 8%
    private static final String MA_NHOM_VAT_TU_Y_TE = "NT00000019";

    private final TaoPhieuNhapThuocForm giaoDien;
    private final PhieuNhapDAO phieuNhapDAO;
    private final DecimalFormat dinhDangTien;
    private final DateTimeFormatter dinhDangNgayGio;
    private String maNhanVienHienTai;
    private Timer boHenThoiTimKiem;
    private Timer boHenThoiTimKiemNCC;
    private final Set<Integer> cacHangDaChinhSuaGia = new HashSet<>();
    private boolean dangCapNhatBang = false; 

    // ==================== CONSTRUCTOR ====================
    public TaoPhieuNhapThuocController(TaoPhieuNhapThuocForm giaoDien) {
        this.giaoDien = giaoDien;
        this.phieuNhapDAO = new PhieuNhapDAO();
        this.dinhDangTien = new DecimalFormat(DINH_DANG_TIEN);
        this.dinhDangNgayGio = DateTimeFormatter.ofPattern(DINH_DANG_NGAY_GIO);
        khoiTaoController();
    }

    private void khoiTaoController() {
    	layThongTinNhanVienDangNhap();
        taoMaPhieuNhapMoi();
        capNhatThoiGianLapPhieu();
        thietLapThueVATMacDinh();
        dangKyTatCaSuKien();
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
            
            System.out.println("Nhân viên lập phiếu: " + tenNhanVien + " (" + maNhanVienHienTai + ")");
        } else {
            System.err.println("Không tìm thấy thông tin nhân viên đang đăng nhập!");
            this.maNhanVienHienTai = "NV00000001"; // Giá trị dự phòng
        }
    }

    private void dangKyTatCaSuKien() {
        dangKySuKienTimKiem();
        dangKySuKienTimKiemNhaCungCap();
        dangKySuKienQuetMa();
        dangKySuKienXoaThuoc();
        dangKySuKienThayDoiBang();
        dangKySuKienThayDoiTien();
        dangKySuKienLuuPhieuNhap();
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
            List<Thuoc> danhSachThuoc = phieuNhapDAO.timKiemThuoc(tuKhoa);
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
    
    // ==================== TÌM KIẾM NHÀ CUNG CẤP ====================
    private void dangKySuKienTimKiemNhaCungCap() {
        JTextField txtNhaCungCap = giaoDien.getTxtNhaCungCap();
        if (txtNhaCungCap == null) return;
        
        txtNhaCungCap.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
                    giaoDien.anKetQuaNhaCungCap();
                }
            }
        });
        
        txtNhaCungCap.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { timKiemNhaCungCapVoiTreDelay(); }
            @Override
            public void removeUpdate(DocumentEvent e) { timKiemNhaCungCapVoiTreDelay(); }
            @Override
            public void changedUpdate(DocumentEvent e) { timKiemNhaCungCapVoiTreDelay(); }
        });
        
        txtNhaCungCap.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                String text = txtNhaCungCap.getText();
                if (text.equals("Tìm kiếm nhà cung cấp...")) {
                    txtNhaCungCap.setText("");
                    txtNhaCungCap.setForeground(new Color(0, 0, 0));
                }
            }
            
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                Timer timer = new Timer(200, event -> {
                    if (!txtNhaCungCap.hasFocus()) {
                        giaoDien.anKetQuaNhaCungCap();
                    }
                });
                timer.setRepeats(false);
                timer.start();
            }
        });
    }
    
    private void timKiemNhaCungCapVoiTreDelay() {
        if (boHenThoiTimKiemNCC != null && boHenThoiTimKiemNCC.isRunning()) {
            boHenThoiTimKiemNCC.stop();
        }
        
        boHenThoiTimKiemNCC = new Timer(THOI_GIAN_TRE_TIM_KIEM_MS, e -> {
            SwingUtilities.invokeLater(this::timKiemVaHienThiNhaCungCap);
        });
        boHenThoiTimKiemNCC.setRepeats(false);
        boHenThoiTimKiemNCC.start();
    }
    
    private void timKiemVaHienThiNhaCungCap() {
        JTextField txtNhaCungCap = giaoDien.getTxtNhaCungCap();
        if (txtNhaCungCap == null) return;
        
        String tuKhoa = txtNhaCungCap.getText().trim();
        
        // Nếu đã chọn NCC (có maNCC trong clientProperty), không tìm kiếm
        if (txtNhaCungCap.getClientProperty("maNCC") != null) {
            return;
        }
        
        if (tuKhoa.isEmpty() || tuKhoa.equals("Tìm kiếm nhà cung cấp...") 
            || tuKhoa.length() < DO_DAI_TU_KHOA_TOI_THIEU) {
            giaoDien.anKetQuaNhaCungCap();
            return;
        }
        
        try {
            List<NhaCungCap> danhSach = phieuNhapDAO.timKiemNhaCungCap(tuKhoa);
            giaoDien.hienThiKetQuaNhaCungCap(danhSach);
        } catch (Exception e) {
            hienThiLoi("Lỗi tìm kiếm nhà cung cấp: " + e.getMessage());
            e.printStackTrace();
        }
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
            Thuoc thuoc = phieuNhapDAO.layThuocTheoMa(maThuoc.trim());
            if (thuoc != null) {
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
            capNhatTongTienPhieu();
        });
    }

    private void dangKySuKienThayDoiBang() {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null) return;
        
        mauBang.addTableModelListener(e -> {
            int cot = e.getColumn();
            int hang = e.getFirstRow();
            
            if (hang < 0) return;
            
            if (cot == 6) {
                // Thay đổi Số lượng
                xuLyThayDoiSoLuongTrongBang(hang);
            } else if (cot == 7) {
                // Thay đổi Đơn giá
                xuLyThayDoiDonGiaTrongBang(hang);
            }
        });
    }
    
    private void xuLyThayDoiSoLuongTrongBang(int hang) {
        if (dangCapNhatBang) return; // Ngăn đệ quy
        
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null || hang < 0 || hang >= mauBang.getRowCount()) {
            return;
        }
        
        try {
            dangCapNhatBang = true; // Bắt đầu cập nhật
            
            String soLuongStr = mauBang.getValueAt(hang, 6).toString().trim();
            int soLuongMoi = Integer.parseInt(soLuongStr);
            
            if (soLuongMoi <= 0) {
                hienThiLoi("Số lượng phải lớn hơn 0");
                mauBang.setValueAt(1, hang, 6);
                return;
            }
            
            capNhatThanhTienChoHang(hang);
            capNhatTongTienPhieu();
            
        } catch (NumberFormatException e) {
            hienThiLoi("Vui lòng nhập số hợp lệ");
            mauBang.setValueAt(1, hang, 6);
        } finally {
            dangCapNhatBang = false; // Kết thúc cập nhật
        }
    }
    
    public void xoaDanhDauGiaCacHang(int[] cacHangBiXoa) {
        Set<Integer> setMoi = new HashSet<>();
        
        for (Integer hang : cacHangDaChinhSuaGia) {
            int viTriMoi = hang;
            
            // Đếm số hàng bị xóa ở trước hàng này
            for (int hangBiXoa : cacHangBiXoa) {
                if (hangBiXoa < hang) {
                    viTriMoi--;
                }
            }
            
            // Nếu hàng này không bị xóa, thêm vào set với index mới
            boolean biBiXoa = false;
            for (int hangBiXoa : cacHangBiXoa) {
                if (hangBiXoa == hang) {
                    biBiXoa = true;
                    break;
                }
            }
            
            if (!biBiXoa && viTriMoi >= 0) {
                setMoi.add(viTriMoi);
            }
        }
        
        cacHangDaChinhSuaGia.clear();
        cacHangDaChinhSuaGia.addAll(setMoi);
        
        System.out.println("✓ Cập nhật danh sách hàng đã chỉnh sửa giá: " + cacHangDaChinhSuaGia);
    }
    
    private void xuLyThayDoiDonGiaTrongBang(int hang) {
        if (dangCapNhatBang) return; // Ngăn đệ quy
        
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null || hang < 0 || hang >= mauBang.getRowCount()) {
            return;
        }
        
        try {
            dangCapNhatBang = true; // Bắt đầu cập nhật
            
            String donGiaStr = mauBang.getValueAt(hang, 7).toString().replaceAll("[,.]", "");
            double donGiaMoi = Double.parseDouble(donGiaStr);
            
            if (donGiaMoi < 0) {
                hienThiLoi("Đơn giá không được âm");
                // Reset về giá nhập gốc
                String maThuoc = mauBang.getValueAt(hang, 1).toString();
                Thuoc thuoc = phieuNhapDAO.layThuocTheoMa(maThuoc);
                if (thuoc != null) {
                    mauBang.setValueAt(dinhDangTien.format(thuoc.getGiaNhap()), hang, 7);
                }
                return;
            }
            
            // Đánh dấu dòng này đã chỉnh sửa giá thủ công
            cacHangDaChinhSuaGia.add(hang);
            
            // Định dạng lại số (không gọi setValueAt nữa để tránh đệ quy)
            
            // Cập nhật thành tiền
            capNhatThanhTienChoHang(hang);
            capNhatTongTienPhieu();
            
            System.out.println(String.format(
                "✓ User chỉnh sửa đơn giá hàng %d: %s đ",
                hang + 1,
                dinhDangTien.format(donGiaMoi)
            ));
            
        } catch (NumberFormatException e) {
            hienThiLoi("Vui lòng nhập số hợp lệ");
        } finally {
            dangCapNhatBang = false; // Kết thúc cập nhật
        }
    }
   
    public void themHoacTangSoLuongThuoc(Thuoc thuoc) {
        if (thuoc == null) return;

        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null) return;

        int viTriThuoc = timViTriThuocTrongBang(thuoc.getMa());
        if (viTriThuoc >= 0) {
            tangSoLuongThuocTaiHang(viTriThuoc);
        } else {
            themThuocMoiVaoBang(thuoc);
        }

        giaoDien.anKetQuaTimKiem();
        giaoDien.getTxtTimKiem().setText("");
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
        
        DonViTinh dvtCoSo = thuoc.getDonViTinh();
        if (dvtCoSo == null) {
            hienThiLoi("Không tìm thấy thông tin đơn vị tính cho thuốc: " + thuoc.getTenThuoc());
            return;
        }
        
        int stt = mauBang.getRowCount() + 1;
        double giaNhap = thuoc.getGiaNhap();
        int soLuongMacDinh = 1;

        double donGia = giaNhap;
        double thanhTien = soLuongMacDinh * donGia;
        
        Object[] hangMoi = {
            stt,
            thuoc.getMa(),
            thuoc.getTenThuoc(),
            thuoc.getSoLo(),
            thuoc.getHanSuDung(),
            dvtCoSo.getTenDonViTinh(), // Hiển thị ĐVT cơ sở
            soLuongMacDinh,
            dinhDangTien.format(donGia),
            dinhDangTien.format(thanhTien)
        };
        
        mauBang.addRow(hangMoi);
        capNhatTongTienPhieu();
        
        System.out.println(String.format(
            "✓ Thêm thuốc: %s - ĐVT: %s - Đơn giá nhập: %s đ/%s - SL: %d - Thành tiền: %s đ", // ← THAY ĐỔI
            thuoc.getTenThuoc(),
            dvtCoSo.getTenDonViTinh(),
            dinhDangTien.format(donGia),
            dvtCoSo.getTenDonViTinh(),
            soLuongMacDinh,
            dinhDangTien.format(thanhTien)
        ));
    }

    private void tangSoLuongThuocTaiHang(int hang) {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null || hang < 0) return;
        
        try {
            int soLuongHienTai = Integer.parseInt(mauBang.getValueAt(hang, 6).toString());
            int soLuongMoi = soLuongHienTai + 1;
            
            mauBang.setValueAt(soLuongMoi, hang, 6);
            
            capNhatThanhTienChoHang(hang);
            
            capNhatTongTienPhieu();
        } catch (NumberFormatException e) {
            hienThiLoi("Lỗi cập nhật số lượng: " + e.getMessage());
        }
    }
    
    /**
     * Cập nhật thành tiền cho hàng
     * Thành tiền = Số lượng × Đơn giá
     */
    private void capNhatThanhTienChoHang(int hang) {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null || hang < 0) return;
        
        try {
            int soLuong = Integer.parseInt(mauBang.getValueAt(hang, 6).toString().trim());
            String donGiaStr = mauBang.getValueAt(hang, 7).toString().replaceAll("[,.]", "");
            double donGia = Double.parseDouble(donGiaStr);
            
            double thanhTien = soLuong * donGia;
            
            dangCapNhatBang = true;
            mauBang.setValueAt(dinhDangTien.format(thanhTien), hang, 8);
            dangCapNhatBang = false;
            
            System.out.println(String.format(
        	    "Thành tiền: %d × %s đ = %s đ",
        	    soLuong,
        	    dinhDangTien.format(donGia),
        	    dinhDangTien.format(thanhTien)
        	));
        } catch (Exception e) {
            System.err.println("Lỗi cập nhật thành tiền: " + e.getMessage());
        }
    }
    
    // ==================== TÍNH TOÁN TIỀN ====================
    private void dangKySuKienThayDoiTien() {
        themSuKienCapNhatTien(giaoDien.getTxtChietKhau());
        themSuKienCapNhatTienConLai(giaoDien.getTxtTienDaThanhToan());
    }

    private void themSuKienCapNhatTien(JTextField textField) {
        if (textField == null) return;
        
        textField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                // Kiểm tra nếu là trường Chiết khấu
                if (textField == giaoDien.getTxtChietKhau()) {
                    double tongTienThuoc = layGiaTriTien(giaoDien.getTxtTongTienThuoc());
                    double chietKhau = layGiaTriTien(textField);
                    double chietKhauToiDa = tongTienThuoc / 2; // 50% tổng tiền
                    
                    if (chietKhau > chietKhauToiDa) {
                        SwingUtilities.invokeLater(() -> {
                            hienThiLoi("Chiết khấu không được lớn hơn 50% tổng tiền thuốc!\nTối đa: " + 
                                       dinhDangTien.format(chietKhauToiDa) + " đ");
                            textField.setText(dinhDangTien.format(chietKhauToiDa));
                        });
                        return;
                    }
                }
                capNhatTongTienPhieu();
            }
        });
    }

    private void themSuKienCapNhatTienConLai(JTextField textField) {
        if (textField == null) return;
        
        textField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                capNhatTienConLai();
            }
        });
    }

    private void capNhatTongTienPhieu() {
        if (dangCapNhatBang) return;
        
        double tongTienThuoc = tinhTongTienThuoc();
        
        // Tính thuế VAT theo nhóm thuốc
        double thueVAT = tinhThueVATTheoNhomThuoc();
        
        double chietKhau = layGiaTriTien(giaoDien.getTxtChietKhau());
        double tongTien = tongTienThuoc + thueVAT - chietKhau;

        capNhatGiaTriTien(giaoDien.getTxtTongTienThuoc(), tongTienThuoc);
        capNhatGiaTriTien(giaoDien.getTxtThueVAT(), thueVAT);
        capNhatGiaTriTien(giaoDien.getTxtTongTien(), tongTien);
        capNhatTienConLai();
    }
    
    /**
     * Tính thuế VAT dựa trên nhóm thuốc:
     * - Nhóm NT00000019: 8%
     * - Nhóm khác: 5%
     */
    private double tinhThueVATTheoNhomThuoc() {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null) return 0;
        
        double tongThueVAT = 0;
        
        for (int i = 0; i < mauBang.getRowCount(); i++) {
            try {
                String maThuoc = mauBang.getValueAt(i, 1).toString();
                Thuoc thuoc = phieuNhapDAO.layThuocTheoMa(maThuoc);
                
                if (thuoc == null) continue;
                
                String thanhTienStr = mauBang.getValueAt(i, 8).toString().replaceAll("[,.]", "");
                double thanhTien = layGiaTriTu(thanhTienStr);
                
                // Xác định thuế suất dựa trên nhóm thuốc
                double thueSuat = THUE_VAT_THUONG; // Mặc định 5%
                
                if (thuoc.getNhomThuoc() != null && 
                	MA_NHOM_VAT_TU_Y_TE.equals(thuoc.getNhomThuoc().getMa())) {
                    thueSuat = THUE_VAT_VAT_TU_Y_TE; // 8% cho nhóm vật tư y tế
                }
                
                tongThueVAT += thanhTien * thueSuat;
                
                System.out.println(String.format(
                    "Thuế VAT: %s - Nhóm: %s - Suất thuế: %.0f%% - Thành tiền: %s - Thuế: %s",
                    thuoc.getTenThuoc(),
                    thuoc.getNhomThuoc() != null ? thuoc.getNhomThuoc().getMa() : "N/A",
                    thueSuat * 100,
                    dinhDangTien.format(thanhTien),
                    dinhDangTien.format(thanhTien * thueSuat)
                ));
                
            } catch (Exception e) {
                System.err.println("Lỗi tính thuế VAT hàng " + i + ": " + e.getMessage());
            }
        }
        
        return tongThueVAT;
    }

    private double tinhTongTienThuoc() {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null) return 0;

        double tongTien = 0;
        for (int i = 0; i < mauBang.getRowCount(); i++) {
            try {
                String thanhTienStr = mauBang.getValueAt(i, 8).toString().replaceAll("[,.]", "");
                tongTien += layGiaTriTu(thanhTienStr);
            } catch (Exception e) {
                System.err.println("Lỗi tính tổng tiền hàng " + i + ": " + e.getMessage());
            }
        }
        return tongTien;
    }

    private void capNhatTienConLai() {
        double tongTien = layGiaTriTien(giaoDien.getTxtTongTien());
        double tienDaTra = layGiaTriTien(giaoDien.getTxtTienDaThanhToan());
        double tienConLai = tongTien - tienDaTra;

        JLabel lblTienConLai = giaoDien.getLblTienConLai();
        if (lblTienConLai == null) return;

        lblTienConLai.setText(dinhDangTien.format(Math.abs(tienConLai)));
        lblTienConLai.setForeground(tienConLai < 0 ? 
            new Color(0, 150, 0) : new Color(220, 53, 69));
    }
    
    private double layGiaTriTien(JTextField textField) {
        return textField == null ? 0 : layGiaTriTu(textField.getText());
    }

    private double layGiaTriTu(String chuoi) {
        if (chuoi == null || chuoi.trim().isEmpty()) return 0;
        try {
            return Double.parseDouble(chuoi.replaceAll("[,.]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void capNhatGiaTriTien(JTextField textField, double giaTri) {
        if (textField != null) {
            textField.setText(dinhDangTien.format(giaTri));
        }
    }

    // ==================== LƯU PHIẾU NHẬP ====================
    private void dangKySuKienLuuPhieuNhap() {
        JButton btnNhapThuoc = giaoDien.getBtnNhapThuoc();
        if (btnNhapThuoc == null) return;
        
        xoaActionListenerCu(btnNhapThuoc);
        btnNhapThuoc.addActionListener(e -> xuLyLuuPhieuNhap());
    }

    private void xuLyLuuPhieuNhap() {
        if (!kiemTraDuLieuHopLe()) return;
        
        try {
            PhieuNhap phieuNhap = taoPhieuNhapTuGiaoDien();
            List<ChiTietPhieuNhap> danhSachChiTiet = taoChiTietPhieuNhapTuGiaoDien();
            
            System.out.println("Đang lưu phiếu nhập: " + phieuNhap.getMa());
            
            boolean thanhCong = phieuNhapDAO.themPhieuNhapVaChiTietCoQuyDoi(
                phieuNhap,
                danhSachChiTiet
            );
            
            if (thanhCong) {
                System.out.println("✓ Lưu phiếu nhập thành công: " + phieuNhap.getMa());
                xuLyLuuThanhCong(phieuNhap, danhSachChiTiet);
            } else {
                hienThiLoi("Lỗi khi nhập thuốc. Vui lòng thử lại!");
            }
        } catch (Exception e) {
            hienThiLoi("Lỗi: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void xuLyLuuThanhCong(PhieuNhap phieuNhap, List<ChiTietPhieuNhap> danhSachChiTiet) {
        if (giaoDien.coInPhieuNhap()) {
            inPhieuNhap(phieuNhap, danhSachChiTiet);
        }
        
        hienThiThongBao("Nhập thuốc thành công!\nMã phiếu: " + phieuNhap.getMa());

        lamMoiForm();
    }

    private boolean kiemTraDuLieuHopLe() {
        if (!kiemTraNhaCungCapDaChon()) {
            hienThiLoi("Vui lòng chọn nhà cung cấp!");
            return false;
        }

        if (!kiemTraCoThuocTrongBang()) {
            hienThiLoi("Vui lòng thêm ít nhất một loại thuốc!");
            return false;
        }
        
        // Kiểm tra chiết khấu
        double tongTienThuoc = layGiaTriTien(giaoDien.getTxtTongTienThuoc());
        double chietKhau = layGiaTriTien(giaoDien.getTxtChietKhau());
        double chietKhauToiDa = tongTienThuoc / 2; // 50% tổng tiền
        
        if (chietKhau > chietKhauToiDa) {
            hienThiLoi("Chiết khấu không được lớn hơn 50% tổng tiền thuốc!\n" +
                       "Tối đa: " + dinhDangTien.format(chietKhauToiDa) + " đ");
            return false;
        }

        return kiemTraSoLieuTatCaHang();
    }

    private boolean kiemTraNhaCungCapDaChon() {
        return giaoDien.layMaNhaCungCapDaChon() != null;
    }

    private boolean kiemTraCoThuocTrongBang() {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        return mauBang != null && mauBang.getRowCount() > 0;
    }

    private boolean kiemTraSoLieuTatCaHang() {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        if (mauBang == null) return false;
        
        for (int i = 0; i < mauBang.getRowCount(); i++) {
            if (!kiemTraSoLieuHangThu(i)) {
                return false;
            }
        }
        
        return true;
    }

    private boolean kiemTraSoLieuHangThu(int hang) {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        
        try {
            int soLuong = Integer.parseInt(mauBang.getValueAt(hang, 6).toString());
            double donGia = layGiaTriTu(mauBang.getValueAt(hang, 7).toString());
            
            if (soLuong <= 0) {
                hienThiLoi("Số lượng phải lớn hơn 0 (dòng " + (hang + 1) + ")");
                return false;
            }
            
            if (donGia < 0) {
                hienThiLoi("Đơn giá không được âm (dòng " + (hang + 1) + ")");
                return false;
            }
            
            return true;
        } catch (Exception e) {
            hienThiLoi("Dữ liệu không hợp lệ ở dòng " + (hang + 1));
            return false;
        }
    }

    private PhieuNhap taoPhieuNhapTuGiaoDien() {
        PhieuNhap phieuNhap = new PhieuNhap();
        phieuNhap.setMa(giaoDien.getTxtMaPhieuNhap().getText());
        phieuNhap.setThoiGianLap(LocalDateTime.now());

        TaiKhoan taiKhoan = QuanLyPhien.layTheBien().layTaiKhoanDangNhap();
        
        if (taiKhoan != null && taiKhoan.getNhanVien() != null) {
            NhanVien nhanVien = new NhanVien();
            nhanVien.setMa(taiKhoan.getNhanVien().getMa());
            nhanVien.setHoTen(taiKhoan.getNhanVien().getHoTen());
            phieuNhap.setNhanVien(nhanVien);
        } else {
            NhanVien nhanVien = new NhanVien();
            nhanVien.setMa(maNhanVienHienTai);
            
            if (giaoDien.getLblTenNguoiDung() != null) {
                nhanVien.setHoTen(giaoDien.getLblTenNguoiDung().getText());
            }
            
            phieuNhap.setNhanVien(nhanVien);
        }

        String maNCC = giaoDien.layMaNhaCungCapDaChon();
        NhaCungCap nhaCungCap = phieuNhapDAO.layNhaCungCapTheoMa(maNCC);
        phieuNhap.setNhaCungCap(nhaCungCap);

        phieuNhap.setThueVAT(layGiaTriTien(giaoDien.getTxtThueVAT()));
        phieuNhap.setChietKhau(layGiaTriTien(giaoDien.getTxtChietKhau()));
        phieuNhap.setPhuongThucThanhToan(giaoDien.layPhuongThucThanhToanDaChon());
        phieuNhap.setTienDaTra(layGiaTriTien(giaoDien.getTxtTienDaThanhToan()));
        phieuNhap.setGhiChu(giaoDien.layGhiChu());

        return phieuNhap;
    }

    private List<ChiTietPhieuNhap> taoChiTietPhieuNhapTuGiaoDien() {
        List<ChiTietPhieuNhap> danhSachChiTiet = new ArrayList<>();
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        String maPhieuNhap = giaoDien.getTxtMaPhieuNhap().getText();

        for (int i = 0; i < mauBang.getRowCount(); i++) {
            ChiTietPhieuNhap chiTiet = taoChiTietTuHang(i, maPhieuNhap);
            if (chiTiet != null) {
                danhSachChiTiet.add(chiTiet);
            }
        }
        return danhSachChiTiet;
    }

    private ChiTietPhieuNhap taoChiTietTuHang(int hang, String maPhieuNhap) {
        DefaultTableModel mauBang = giaoDien.getMauBangThuoc();
        
        try {
            ChiTietPhieuNhap chiTiet = new ChiTietPhieuNhap();
            
            PhieuNhap phieuNhap = new PhieuNhap();
            phieuNhap.setMa(maPhieuNhap);
            chiTiet.setPhieuNhap(phieuNhap);
            
            String maThuoc = mauBang.getValueAt(hang, 1).toString();
            Thuoc thuoc = phieuNhapDAO.layThuocTheoMa(maThuoc);
            
            if (thuoc == null) {
                System.err.println("⚠ Không tìm thấy thuốc: " + maThuoc);
                return null;
            }
            
            chiTiet.setThuoc(thuoc);
            
            int soLuong = Integer.parseInt(mauBang.getValueAt(hang, 6).toString());
            double donGia = layGiaTriTu(mauBang.getValueAt(hang, 7).toString());
            
            chiTiet.setSoLuong(soLuong);
            chiTiet.setDonGia(donGia);
            
            System.out.println(String.format(
                "Chi tiết: %s - SL: %d %s - Đơn giá: %s đ (= %d × %s đ)",
                thuoc.getTenThuoc(),
                soLuong,
                thuoc.getDonViTinh().getTenDonViTinh(),
                dinhDangTien.format(donGia),
                soLuong,
                dinhDangTien.format(thuoc.getGiaBan())
            ));
            
            return chiTiet;
        } catch (Exception e) {
            System.err.println("Lỗi tạo chi tiết tại hàng " + hang + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private void inPhieuNhap(PhieuNhap phieuNhap, List<ChiTietPhieuNhap> danhSachChiTiet) {
        try {
            double tongTienThuoc = tinhTongTienTuChiTiet(danhSachChiTiet);
            double thueVAT = phieuNhap.getThueVAT();
            double chietKhau = phieuNhap.getChietKhau();
            double tongTien = tongTienThuoc + thueVAT - chietKhau;
            
            inPhieuNhapTuDong(phieuNhap, danhSachChiTiet, tongTienThuoc, thueVAT, chietKhau, tongTien);

            System.out.println("Đã in phiếu nhập: " + phieuNhap.getMa());

        } catch (Exception e) {
            System.err.println("Lỗi khi in phiếu nhập: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void inPhieuNhapTuDong(PhieuNhap phieuNhap, List<ChiTietPhieuNhap> danhSachChiTiet,
            double tongTienThuoc, double thueVAT, double chietKhau, double tongTien) {
        try {
            // Tạo JFileChooser để chọn nơi lưu
            javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
            chooser.setDialogTitle("Chọn nơi lưu phiếu nhập thuốc PDF");
            chooser.setSelectedFile(new java.io.File(phieuNhap.getMa() + ".pdf"));

            int ketQua = chooser.showSaveDialog(giaoDien);

            if (ketQua == javax.swing.JFileChooser.APPROVE_OPTION) {
                java.io.File fileOut = chooser.getSelectedFile();

                // Đảm bảo file có đuôi .pdf
                if (!fileOut.getName().toLowerCase().endsWith(".pdf")) {
                    fileOut = new java.io.File(fileOut.getAbsolutePath() + ".pdf");
                }
                
                // Xuất PDF
                utils.XuatPhieuNhapPDF.xuatPhieuNhapPDF(phieuNhap, danhSachChiTiet, fileOut);

                int confirm = JOptionPane.showConfirmDialog(giaoDien,
                        "Đã xuất phiếu nhập thuốc PDF thành công!\n" + "Đường dẫn: " + fileOut.getAbsolutePath() + "\n\n"
                                + "Bạn có muốn mở file PDF không?",
                        "Xuất PDF thành công", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);

                // Mở file PDF nếu người dùng chọn Yes
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        if (java.awt.Desktop.isDesktopSupported()) {
                            java.awt.Desktop.getDesktop().open(fileOut);
                        }
                    } catch (Exception ex) {
                        System.err.println("Không thể mở file PDF: " + ex.getMessage());
                    }
                }

                System.out.println("Đã xuất phiếu nhập thuốc PDF: " + fileOut.getAbsolutePath());

            } else {
                System.out.println("Người dùng đã hủy việc lưu phiếu nhập thuốc PDF");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(giaoDien, "Lỗi khi xuất phiếu nhập thuốc PDF: " + e.getMessage(), "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private double tinhTongTienTuChiTiet(List<ChiTietPhieuNhap> danhSachChiTiet) {
        double tongTien = 0;
        for (ChiTietPhieuNhap ct : danhSachChiTiet) {
            tongTien += ct.getSoLuong() * ct.getDonGia();
        }
        return tongTien;
    }

    // ==================== LÀM MỚI FORM ====================
    public void lamMoiForm() {
        xoaToanBoDuLieuForm();
        taoMaPhieuNhapMoi();
        cacHangDaChinhSuaGia.clear();
        capNhatThoiGianLapPhieu();
    }
    
    private void thietLapThueVATMacDinh() {
        JTextField txtThueVAT = giaoDien.getTxtThueVAT();
        if (txtThueVAT != null) {
            // Khởi tạo thuế = 0 (sẽ tính lại khi có thuốc)
            txtThueVAT.setText(dinhDangTien.format(0));
            
            // Vô hiệu hóa chỉnh sửa
            txtThueVAT.setEditable(false);
            txtThueVAT.setBackground(new Color(240, 240, 240));
        }
    }

    private void xoaToanBoDuLieuForm() {
        giaoDien.xoaTatCaThuoc();
        resetCacTruongNhapLieu();

        JTextField txtTimKiem = giaoDien.getTxtTimKiem();
        if (txtTimKiem != null) {
            txtTimKiem.setText("");
        }
        
        // Reset nhà cung cấp
        JTextField txtNhaCungCap = giaoDien.getTxtNhaCungCap();
        if (txtNhaCungCap != null) {
            txtNhaCungCap.setText("Tìm kiếm nhà cung cấp...");
            txtNhaCungCap.setForeground(new Color(150, 150, 150));
            txtNhaCungCap.putClientProperty("maNCC", null);
        }
    }

    private void resetCacTruongNhapLieu() {
        capNhatGiaTriTien(giaoDien.getTxtThueVAT(), 0);
        capNhatGiaTriTien(giaoDien.getTxtChietKhau(), 0);
        capNhatGiaTriTien(giaoDien.getTxtTienDaThanhToan(), 0);
        capNhatGiaTriTien(giaoDien.getTxtTongTienThuoc(), 0);
        capNhatGiaTriTien(giaoDien.getTxtTongTien(), 0);

        JTextArea txaGhiChu = giaoDien.getTxaGhiChu();
        if (txaGhiChu != null) {
            txaGhiChu.setText(GHI_CHU_MAC_DINH);
            txaGhiChu.setForeground(new Color(150, 150, 150));
        }

        JLabel lblTienConLai = giaoDien.getLblTienConLai();
        if (lblTienConLai != null) {
            lblTienConLai.setText("0");
            lblTienConLai.setForeground(new Color(220, 53, 69));
        }
    }

    // ==================== TẠO MÃ VÀ THỜI GIAN ====================
    private void taoMaPhieuNhapMoi() {
        try {
            String maMoi = phieuNhapDAO.taoMaPhieuNhapTuDongAnToan();
            JTextField txtMaPhieuNhap = giaoDien.getTxtMaPhieuNhap();
            if (txtMaPhieuNhap != null) {
                txtMaPhieuNhap.setText(maMoi);
                System.out.println("✓ Đã tạo mã phiếu nhập: " + maMoi);
            }
        } catch (Exception e) {
            hienThiLoi("Lỗi tạo mã phiếu nhập: " + e.getMessage());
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

    public PhieuNhapDAO layPhieuNhapDAO() {
        return this.phieuNhapDAO;
    }

    // ==================== CLEANUP ====================
    public void dongTaiNguyen() {
        if (boHenThoiTimKiem != null && boHenThoiTimKiem.isRunning()) {
            boHenThoiTimKiem.stop();
        }
        
        if (boHenThoiTimKiemNCC != null && boHenThoiTimKiemNCC.isRunning()) {
            boHenThoiTimKiemNCC.stop();
        }
        
        if (phieuNhapDAO != null) {
            phieuNhapDAO.dongKetNoi();
        }
    }
}