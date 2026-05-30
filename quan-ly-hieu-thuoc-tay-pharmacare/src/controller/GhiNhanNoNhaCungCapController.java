package controller;

import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import dao.GhiNhanNoDAO;
import entity.*;
import gui.forms.GhiNhanNoNhaCungCapForm;
import utils.MauGiaoDien;

/**
 * Controller xử lý logic cho màn hình ghi nhận nợ nhà cung cấp
 * CLEAN VERSION - Tách biệt rõ ràng giữa UI và Business Logic
 */
public class GhiNhanNoNhaCungCapController {

    // ==================== CONSTANTS ====================
    private static final int THOI_GIAN_TRE_TIM_KIEM_MS = 300;
    private static final String DINH_DANG_TIEN = "#,###";
    private static final String DINH_DANG_NGAY_GIO = "dd/MM/yyyy HH:mm";

    // ==================== ATTRIBUTES ====================
    private final GhiNhanNoNhaCungCapForm giaoDien;
    private final GhiNhanNoDAO ghiNhanNoDAO;
    private final DecimalFormat dinhDangTien;
    private final DateTimeFormatter dinhDangNgayGio;
    
    private Timer boHenThoiTimKiem;
    private PhieuNhap phieuNhapDangChon = null;

    // ==================== CONSTRUCTOR ====================
    public GhiNhanNoNhaCungCapController(GhiNhanNoNhaCungCapForm giaoDien) {
        this.giaoDien = giaoDien;
        this.ghiNhanNoDAO = new GhiNhanNoDAO();
        this.dinhDangTien = new DecimalFormat(DINH_DANG_TIEN);
        this.dinhDangNgayGio = DateTimeFormatter.ofPattern(DINH_DANG_NGAY_GIO);
        
        khoiTaoController();
    }

    // ==================== INITIALIZATION ====================
    private void khoiTaoController() {
        taiDanhSachPhieuNhap();
        dangKyTatCaSuKien();
    }

    private void dangKyTatCaSuKien() {
        dangKySuKienTimKiem();
        dangKySuKienChonPhieu();
        dangKySuKienXacNhan();
        dangKySuKienThayDoiTien();
        dangKySuKienDongThongTin();
        dangKySuKienInPhieu();
    }

    // ==================== TẢI DỮ LIỆU ====================
    public void taiDanhSachPhieuNhap() {
        try {
            String tuKhoa = layTuKhoaTimKiem();
            LocalDateTime tuNgay = layTuNgay();
            LocalDateTime denNgay = layDenNgay();
            
            java.util.List<PhieuNhap> danhSach = ghiNhanNoDAO.timKiemPhieuNhap(tuKhoa, tuNgay, denNgay);
            
            hienThiDanhSachPhieuNhap(danhSach);
            
            // Cập nhật tổng nợ
            capNhatTongNo();
            
            System.out.println("✓ Đã tải " + danhSach.size() + " phiếu nhập");
            
        } catch (Exception e) {
            hienThiLoi("Lỗi tải danh sách phiếu nhập: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void hienThiDanhSachPhieuNhap(java.util.List<PhieuNhap> danhSach) {
        DefaultTableModel mauBang = giaoDien.getMauBangPhieuNhap();
        if (mauBang == null) return;
        
        mauBang.setRowCount(0);
        
        int stt = 1;
        for (PhieuNhap phieu : danhSach) {
            double tongTien = ghiNhanNoDAO.tinhTongTienPhieuNhap(phieu.getMa());
            tongTien = tongTien + phieu.getThueVAT() - phieu.getChietKhau();
            double noCanTra = tongTien - phieu.getTienDaTra();
            
            // Đảm bảo nợ cần trả không âm
            if (noCanTra < 0) noCanTra = 0;
            
            Object[] hang = {
                stt++,
                phieu.getMa(),
                phieu.getThoiGianLap().format(dinhDangNgayGio),
                phieu.getNhaCungCap() != null ? phieu.getNhaCungCap().getTenNCC() : "N/A",
                dinhDangTien.format(tongTien),
                dinhDangTien.format(phieu.getTienDaTra()),
                dinhDangTien.format(noCanTra)
            };
            
            mauBang.addRow(hang);
        }
    }
    
    private void capNhatTongNo() {
        try {
            double tongNo = ghiNhanNoDAO.layTongNoTatCaNCC();
            giaoDien.capNhatTongNo(tongNo);
            System.out.println("✓ Tổng nợ: " + dinhDangTien.format(tongNo));
        } catch (Exception e) {
            System.err.println("Lỗi cập nhật tổng nợ: " + e.getMessage());
        }
    }

    // ==================== TÌM KIẾM ====================
    private void dangKySuKienTimKiem() {
        JTextField txtTimKiem = giaoDien.getTxtTimKiem();
        if (txtTimKiem == null) return;

        // Xóa placeholder khi focus
        txtTimKiem.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (txtTimKiem.getText().startsWith("Nhập")) {
                    txtTimKiem.setText("");
                    txtTimKiem.setForeground(new Color(50, 50, 50));
                }
            }
        });

        // Tìm kiếm khi nhập
        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { timKiemVoiTreDelay(); }
            @Override
            public void removeUpdate(DocumentEvent e) { timKiemVoiTreDelay(); }
            @Override
            public void changedUpdate(DocumentEvent e) { timKiemVoiTreDelay(); }
        });

        // Tìm kiếm khi thay đổi ngày
        if (giaoDien.getDateTuNgay() != null) {
            giaoDien.getDateTuNgay().addPropertyChangeListener("date", e -> taiDanhSachPhieuNhap());
        }
        if (giaoDien.getDateDenNgay() != null) {
            giaoDien.getDateDenNgay().addPropertyChangeListener("date", e -> taiDanhSachPhieuNhap());
        }
    }

    private void timKiemVoiTreDelay() {
        if (boHenThoiTimKiem != null && boHenThoiTimKiem.isRunning()) {
            boHenThoiTimKiem.stop();
        }

        boHenThoiTimKiem = new Timer(THOI_GIAN_TRE_TIM_KIEM_MS, e -> {
            SwingUtilities.invokeLater(this::taiDanhSachPhieuNhap);
        });
        boHenThoiTimKiem.setRepeats(false);
        boHenThoiTimKiem.start();
    }

    private String layTuKhoaTimKiem() {
        JTextField txtTimKiem = giaoDien.getTxtTimKiem();
        if (txtTimKiem == null) return "";
        
        String tuKhoa = txtTimKiem.getText().trim();
        return tuKhoa.startsWith("Nhập") ? "" : tuKhoa;
    }

    private LocalDateTime layTuNgay() {
        if (giaoDien.getDateTuNgay() == null) return null;
        Date date = giaoDien.getDateTuNgay().getDate();
        if (date == null) return null;
        
        return new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }

    private LocalDateTime layDenNgay() {
        if (giaoDien.getDateDenNgay() == null) return null;
        Date date = giaoDien.getDateDenNgay().getDate();
        if (date == null) return null;
        
        return new java.sql.Timestamp(date.getTime()).toLocalDateTime().withHour(23).withMinute(59).withSecond(59);
    }

    // ==================== CHỌN PHIẾU ====================
    private void dangKySuKienChonPhieu() {
        JTable bangPhieuNhap = giaoDien.getBangPhieuNhap();
        if (bangPhieuNhap == null) return;
        
        bangPhieuNhap.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int hangDaChon = bangPhieuNhap.getSelectedRow();
                if (hangDaChon >= 0) {
                    hienThiThongTinPhieu(hangDaChon);
                    giaoDien.hienThiPanelThongTin(); // Hiển thị panel thông tin
                }
            }
        });
    }

    private void hienThiThongTinPhieu(int hang) {
        DefaultTableModel mauBang = giaoDien.getMauBangPhieuNhap();
        if (mauBang == null || hang < 0) return;

        try {
            String maPhieu = mauBang.getValueAt(hang, 1).toString();
            PhieuNhap phieu = ghiNhanNoDAO.layPhieuNhapTheoMa(maPhieu);
            
            if (phieu == null) {
                hienThiLoi("Không tìm thấy thông tin phiếu nhập!");
                return;
            }

            phieuNhapDangChon = phieu;

            // Hiển thị thông tin lên form
            String maNCC = phieu.getNhaCungCap() != null ? phieu.getNhaCungCap().getMa() : "";
            String tenNCC = phieu.getNhaCungCap() != null ? phieu.getNhaCungCap().getTenNCC() : "";
            String thoiGian = phieu.getThoiGianLap().format(dinhDangNgayGio);
            
            // Lấy tên nhân viên: Ưu tiên lấy từ phiếu, nếu không có thì lấy từ session
            String tenNhanVien = "";
            if (phieu.getNhanVien() != null && phieu.getNhanVien().getMa() != null) {
                // Nếu là nhân viên đang đăng nhập
                if (phieu.getNhanVien().getMa().equals(utils.QuanLyPhien.layTheBien().layMaNhanVien())) {
                    tenNhanVien = utils.QuanLyPhien.layTheBien().layTenNhanVien();
                } else {
                    // Nếu không, lấy từ DAO
                    tenNhanVien = ghiNhanNoDAO.layTenNhanVienTheoMa(phieu.getNhanVien().getMa());
                }
            }

            giaoDien.capNhatThongTinPhieu(maNCC, tenNCC, thoiGian, maPhieu, tenNhanVien);

            // Hiển thị ghi chú của phiếu nhập vào txaGhiChu
            String ghiChuPhieu = phieu.getGhiChu() != null ? phieu.getGhiChu() : "";
            giaoDien.hienThiGhiChuPhieu(ghiChuPhieu);

            // Tính toán và hiển thị số tiền
            double tongTienThuoc = ghiNhanNoDAO.tinhTongTienPhieuNhap(maPhieu);
            double tongTien = tongTienThuoc + phieu.getThueVAT() - phieu.getChietKhau();
            double noCanTra = tongTien - phieu.getTienDaTra();

            capNhatGiaTriTien(giaoDien.getTxtTongTien(), tongTien);
            capNhatGiaTriTien(giaoDien.getTxtDaThanhToan(), phieu.getTienDaTra());
            capNhatGiaTriTien(giaoDien.getTxtNoCanTraNCC(), noCanTra);

            // Reset tiền đã thanh toán về 0
            capNhatGiaTriTien(giaoDien.getTxtTienDaThanhToan(), 0);
            
            // Kiểm tra đã thanh toán hết chưa
            boolean daThanhToanHet = (tongTien <= phieu.getTienDaTra());
            
            // Disable field tiền đã thanh toán nếu đã thanh toán hết
            if (giaoDien.getTxtTienDaThanhToan() != null) {
                giaoDien.getTxtTienDaThanhToan().setEditable(!daThanhToanHet);
                if (daThanhToanHet) {
                    giaoDien.getTxtTienDaThanhToan().setBackground(MauGiaoDien.MAU_NEN_DISABLED);
                } else {
                    giaoDien.getTxtTienDaThanhToan().setBackground(MauGiaoDien.MAU_NEN_TRANG);
                }
            }
            
            // Disable nút xác nhận nếu đã thanh toán hết
            if (giaoDien.getBtnXacNhan() != null) {
                giaoDien.getBtnXacNhan().setEnabled(!daThanhToanHet);
            }

            // Tải chi tiết phiếu nhập
            taiChiTietPhieuNhap(maPhieu);

            System.out.println(String.format(
                "✓ Đã chọn phiếu: %s - Tổng tiền: %s - Nợ: %s%s",
                maPhieu,
                dinhDangTien.format(tongTien),
                dinhDangTien.format(noCanTra),
                daThanhToanHet ? " [ĐÃ THANH TOÁN HẾT]" : ""
            ));

        } catch (Exception e) {
            hienThiLoi("Lỗi hiển thị thông tin phiếu: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void taiChiTietPhieuNhap(String maPhieu) {
        try {
            java.util.List<Object[]> chiTiet = ghiNhanNoDAO.layChiTietPhieuNhap(maPhieu);
            giaoDien.capNhatBangChiTiet(chiTiet);
        } catch (Exception e) {
            System.err.println("Lỗi tải chi tiết phiếu: " + e.getMessage());
        }
    }

    // ==================== THANH TOÁN ====================
    private void dangKySuKienXacNhan() {
        if (giaoDien.getBtnXacNhan() == null) return;

        xoaActionListenerCu(giaoDien.getBtnXacNhan());
        giaoDien.getBtnXacNhan().addActionListener(e -> xuLyThanhToan());
    }

    private void xuLyThanhToan() {
        if (!kiemTraDuLieuHopLe()) return;
        
        try {
            String maPhieu = phieuNhapDangChon.getMa();
            double soTienThanhToan = layGiaTriTien(giaoDien.getTxtTienDaThanhToan());
            String phuongThuc = giaoDien.layPhuongThucThanhToanDaChon();
            String ghiChu = giaoDien.layGhiChu();
            
            int confirm = JOptionPane.showConfirmDialog(
                giaoDien,
                String.format("Xác nhận thanh toán %s đ cho phiếu %s?",
                    dinhDangTien.format(soTienThanhToan), maPhieu),
                "Xác nhận thanh toán",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (confirm != JOptionPane.YES_OPTION) return;
            
            boolean thanhCong = ghiNhanNoDAO.capNhatThanhToan(
                maPhieu,
                soTienThanhToan,
                phuongThuc,
                ghiChu
            );
            
            if (thanhCong) {
                hienThiThongBao("Thanh toán thành công!");
                
                // Làm mới form và tải lại danh sách
                lamMoiForm();
                taiDanhSachPhieuNhap();
                
                // Kiểm tra xem phiếu đã thanh toán hết chưa
                PhieuNhap phieuMoi = ghiNhanNoDAO.layPhieuNhapTheoMa(maPhieu);
                if (phieuMoi != null) {
                    double tongTien = ghiNhanNoDAO.tinhTongTienPhieuNhap(maPhieu);
                    tongTien = tongTien + phieuMoi.getThueVAT() - phieuMoi.getChietKhau();
                    double conLai = tongTien - phieuMoi.getTienDaTra();
                    
                    if (conLai <= 0) {
                        hienThiThongBao("Phiếu " + maPhieu + " đã thanh toán hết nợ!");
                    }
                }
                
            } else {
                hienThiLoi("Thanh toán thất bại. Vui lòng thử lại!");
            }
            
        } catch (Exception e) {
            hienThiLoi("Lỗi: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean kiemTraDuLieuHopLe() {
        if (phieuNhapDangChon == null) {
            hienThiLoi("Vui lòng chọn phiếu nhập cần thanh toán!");
            return false;
        }

        double soTienThanhToan = layGiaTriTien(giaoDien.getTxtTienDaThanhToan());
        if (soTienThanhToan <= 0) {
            hienThiLoi("Số tiền thanh toán phải lớn hơn 0!");
            return false;
        }

        double noCanTra = layGiaTriTien(giaoDien.getTxtNoCanTraNCC());
        if (soTienThanhToan > noCanTra) {
            int confirm = JOptionPane.showConfirmDialog(
                giaoDien,
                String.format("Số tiền thanh toán (%s đ) lớn hơn nợ cần trả (%s đ).\nBạn có muốn tiếp tục?",
                    dinhDangTien.format(soTienThanhToan),
                    dinhDangTien.format(noCanTra)),
                "Cảnh báo",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            return confirm == JOptionPane.YES_OPTION;
        }

        return true;
    }

    // ==================== TÍNH TOÁN TIỀN ====================
    private void dangKySuKienThayDoiTien() {
        JTextField txtTienDaThanhToan = giaoDien.getTxtTienDaThanhToan();
        if (txtTienDaThanhToan == null) return;

        txtTienDaThanhToan.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                // Có thể thêm validation hoặc auto-format ở đây nếu cần
            }
        });
    }

    private double layGiaTriTien(JTextField textField) {
        if (textField == null) return 0;
        return layGiaTriTu(textField.getText());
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

    // ==================== IN PHIẾU ====================
    private void dangKySuKienDongThongTin() {
        if (giaoDien.getBtnDongThongTin() == null) return;
        
        xoaActionListenerCu(giaoDien.getBtnDongThongTin());
        giaoDien.getBtnDongThongTin().addActionListener(e -> {
            giaoDien.anPanelThongTin();
            giaoDien.getBangPhieuNhap().clearSelection();
            lamMoiForm();
        });
    }

    private void dangKySuKienInPhieu() {
        if (giaoDien.getBtnInPhieu() == null) return;
        
        xoaActionListenerCu(giaoDien.getBtnInPhieu());
        giaoDien.getBtnInPhieu().addActionListener(e -> inPhieuNhap());
    }
    
    private void inPhieuNhap() {
        try {
            // Lấy mã phiếu từ textfield trên giao diện
            String maPhieu = giaoDien.getTxtMaPhieu().getText().trim();
            
            if (maPhieu.isEmpty()) {
                hienThiLoi("Không tìm thấy mã phiếu nhập!");
                return;
            }
            
            // Lấy toàn bộ dữ liệu từ database
            PhieuNhap phieuNhap = ghiNhanNoDAO.layPhieuNhapDayDu(maPhieu);
            if (phieuNhap == null) {
                hienThiLoi("Không tìm thấy thông tin phiếu nhập: " + maPhieu);
                return;
            }
            
            List<ChiTietPhieuNhap> danhSachChiTiet = ghiNhanNoDAO.layDanhSachChiTietPhieuNhap(maPhieu);
            if (danhSachChiTiet.isEmpty()) {
                hienThiLoi("Phiếu nhập không có chi tiết!");
                return;
            }
            
            // Gọi hàm in PDF
            inPhieuNhapPDF(phieuNhap, danhSachChiTiet);
            
        } catch (Exception e) {
            hienThiLoi("Lỗi khi in phiếu nhập: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void inPhieuNhapPDF(PhieuNhap phieuNhap, List<ChiTietPhieuNhap> danhSachChiTiet) {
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
                        "Đã lưu phiếu nhập thuốc thành công!\n" + 
                        "Đường dẫn: " + fileOut.getAbsolutePath() + "\n\n" +
                        "Bạn có muốn mở file PDF không?",
                        "Xuất phiếu nhập thành công", 
                        JOptionPane.YES_NO_OPTION, 
                        JOptionPane.INFORMATION_MESSAGE);
                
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
                
                System.out.println("✓ Đã xuất phiếu nhập thuốc PDF: " + fileOut.getAbsolutePath());
                
            } else {
                System.out.println("Người dùng đã hủy việc lưu phiếu nhập thuốc PDF");
            }
            
        } catch (Exception e) {
            hienThiLoi("Lỗi khi xuất phiếu nhập thuốc PDF: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== LÀM MỚI FORM ====================
    public void lamMoiForm() {
        phieuNhapDangChon = null;
        giaoDien.xoaThongTinPhieu();
        
        capNhatGiaTriTien(giaoDien.getTxtTongTien(), 0);
        capNhatGiaTriTien(giaoDien.getTxtDaThanhToan(), 0);
        capNhatGiaTriTien(giaoDien.getTxtNoCanTraNCC(), 0);
        capNhatGiaTriTien(giaoDien.getTxtTienDaThanhToan(), 0);
        
        // Xóa bảng chi tiết
        if (giaoDien.getMauBangChiTietPhieu() != null) {
            giaoDien.getMauBangChiTietPhieu().setRowCount(0);
        }

        if (giaoDien.getBangPhieuNhap() != null) {
            giaoDien.getBangPhieuNhap().clearSelection();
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

    // ==================== GETTERS ====================
    public PhieuNhap layPhieuNhapDangChon() {
        return phieuNhapDangChon;
    }

    public GhiNhanNoDAO layGhiNhanNoDAO() {
        return ghiNhanNoDAO;
    }

    // ==================== CLEANUP ====================
    public void dongTaiNguyen() {
        if (boHenThoiTimKiem != null && boHenThoiTimKiem.isRunning()) {
            boHenThoiTimKiem.stop();
        }
        if (ghiNhanNoDAO != null) {
            ghiNhanNoDAO.dongKetNoi();
        }
    }
}