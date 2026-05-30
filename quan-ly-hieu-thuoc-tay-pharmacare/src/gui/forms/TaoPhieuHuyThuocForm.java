package gui.forms;

import java.awt.*;
import java.text.SimpleDateFormat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;

import utils.TaiIconSVG;
import utils.MauGiaoDien;
import utils.QuanLyPhien;
import gui.components.NutTuyChinh;
import controller.TaoPhieuHuyThuocController;
import entity.Thuoc;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.toedter.calendar.JDateChooser;

/**
 * Form tạo phiếu hủy thuốc
 * CLEAN VERSION - Tách biệt UI và logic hoàn toàn
 */
public class TaoPhieuHuyThuocForm extends JPanel {

    private static final long serialVersionUID = 1L;

    // ==================== CONSTANTS ====================
    private static final Color MAU_NEN_INPUT_DISABLED = MauGiaoDien.MAU_NEN_XAM;
    private static final Color MAU_TIM = MauGiaoDien.MAU_CHINH;
    private static final Color MAU_CHON = new Color(232, 240, 254);
    private static final Color MAU_LUOI = new Color(240, 240, 240);

    private static final String PLACEHOLDER_GHI_CHU = "Ghi chú...";
    private static final String PLACEHOLDER_TIM_KIEM = "Tìm kiếm thuốc HẾT HẠN theo mã, tên hoặc số lô...";

    // ==================== COMPONENTS ====================

    private JTable tblThuoc;
    private DefaultTableModel mauBangThuoc;

    // Components thanh tìm kiếm
    private JTextField txtTimKiem;
    private JButton btnScan;
    private JButton btnTimKiemIcon;
    private JPopupMenu popupKetQua;
    private JPanel pnlNoiDungKetQua;
    private NutTuyChinh btnXoaThuoc;

    // Components panel bên phải
    private JTextField txtThoiGianLapPhieu;
    private JTextField txtMaPhieuHuy;

    private JTextField txtTongTienThuoc;
    private JTextField txtLyDoHuy;
    private JTextField txtPhuongThucHuy;
    private JTextField txtDiaDiemHuy;
    private JDateChooser dateNgayPheDuyet;
    private JCheckBox chkInPhieuHuy;
    private JTextArea txaGhiChu;
    private NutTuyChinh btnXacNhan;

    // Controller & nhân viên
    private TaoPhieuHuyThuocController controller;
    private JLabel lblTenNguoiDung;


    // ==================== CONSTRUCTOR ====================

    // Constructor chính: luôn ưu tiên dùng cái này
    public TaoPhieuHuyThuocForm() {
        khoiTao();
        controller = new TaoPhieuHuyThuocController(this);
    }

    // Constructor rỗng (cho Form Designer / trường hợp cũ)
    // Nếu dùng cái này, nhớ gọi datNhanVienDangNhap(...) từ bên ngoài.
//    public TaoPhieuHuyThuocForm() {
//        this(null);
//    }

    private void khoiTao() {
        setLayout(new BorderLayout(5, 5));
        setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);
        setBorder(new EmptyBorder(5, 5, 5, 5));

        JPanel pnlTrai = taoPanelBangThuoc();
        add(pnlTrai, BorderLayout.CENTER);

        JPanel pnlPhai = taoPanelThongTinPhieu();
        add(pnlPhai, BorderLayout.EAST);
    }

    // ==================== PANEL BẢNG THUỐC ====================

    private JPanel taoPanelBangThuoc() {
        JPanel pnl = new JPanel(new BorderLayout(0, 15));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
                new EmptyBorder(20, 20, 20, 20)));

        JPanel pnlTimKiem = taoPanelTimKiem();
        taoPanelKetQuaTimKiem();

        pnl.add(pnlTimKiem, BorderLayout.NORTH);

        taoBangThuoc();
        JScrollPane scrTable = new JScrollPane(tblThuoc);
        scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
        scrTable.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);

        pnl.add(scrTable, BorderLayout.CENTER);

        return pnl;
    }

    private JPanel taoPanelTimKiem() {
        JPanel pnl = new JPanel(new BorderLayout(10, 0));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        // Panel trái - ô tìm kiếm
        JPanel pnlTrai = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlTrai.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JPanel pnlTimKiemWrapper = new JPanel(new BorderLayout());
        pnlTimKiemWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlTimKiemWrapper.setPreferredSize(new Dimension(600, 35));
        pnlTimKiemWrapper.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));

        // Icon tìm kiếm
        btnTimKiemIcon = new JButton();
        ImageIcon iconTim = TaiIconSVG.taiIconSVG("/icons/tim_kiem.svg", 18, 18, new Color(150, 150, 150));
        if (iconTim != null)
            btnTimKiemIcon.setIcon(iconTim);
        btnTimKiemIcon.setPreferredSize(new Dimension(40, 35));
        btnTimKiemIcon.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        btnTimKiemIcon.setBorder(null);
        btnTimKiemIcon.setFocusPainted(false);
        btnTimKiemIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTimKiemIcon.setContentAreaFilled(false);

        // TextField tìm kiếm
        txtTimKiem = new JTextField(PLACEHOLDER_TIM_KIEM);
        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtTimKiem.setForeground(new Color(150, 150, 150));
        txtTimKiem.setBorder(new EmptyBorder(5, 5, 5, 5));
        txtTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        txtTimKiem.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (txtTimKiem.getText().equals(PLACEHOLDER_TIM_KIEM)) {
                    txtTimKiem.setText("");
                    txtTimKiem.setForeground(MauGiaoDien.MAU_CHU_CHINH);
                }
            }
        });

        // Nút scan
        btnScan = new JButton();
        ImageIcon iconScan = TaiIconSVG.taiIconSVG("/icons/quet_ma.svg", 18, 18, MauGiaoDien.MAU_CHU_CHINH);
        if (iconScan != null)
            btnScan.setIcon(iconScan);
        btnScan.setPreferredSize(new Dimension(40, 35));
        btnScan.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        btnScan.setBorder(null);
        btnScan.setFocusPainted(false);
        btnScan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnScan.setContentAreaFilled(false);

        pnlTimKiemWrapper.add(btnTimKiemIcon, BorderLayout.WEST);
        pnlTimKiemWrapper.add(txtTimKiem, BorderLayout.CENTER);
        pnlTimKiemWrapper.add(btnScan, BorderLayout.EAST);
        pnlTrai.add(pnlTimKiemWrapper);

        // Panel phải - nút Xóa
        JPanel pnlPhai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pnlPhai.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        btnXoaThuoc = new NutTuyChinh("Xóa", NutTuyChinh.LoaiNut.NGUY_HIEM);
        btnXoaThuoc.setPreferredSize(new Dimension(100, 35));
        pnlPhai.add(btnXoaThuoc);

        pnl.add(pnlTrai, BorderLayout.WEST);
        pnl.add(pnlPhai, BorderLayout.EAST);

        return pnl;
    }

    private void taoPanelKetQuaTimKiem() {
        pnlNoiDungKetQua = new JPanel();
        pnlNoiDungKetQua.setLayout(new BoxLayout(pnlNoiDungKetQua, BoxLayout.Y_AXIS));
        pnlNoiDungKetQua.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JScrollPane scrKetQua = new JScrollPane(pnlNoiDungKetQua);
        scrKetQua.setBorder(null);
        scrKetQua.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrKetQua.setPreferredSize(new Dimension(600, 200));

        popupKetQua = new JPopupMenu();
        popupKetQua.setLayout(new BorderLayout());
        popupKetQua.add(scrKetQua, BorderLayout.CENTER);
        popupKetQua.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        popupKetQua.setFocusable(false);
    }

    private JPanel taoItemKetQuaTimKiem(Thuoc thuoc) {
        JPanel pnlItem = new JPanel(new BorderLayout(10, 0));
        pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlItem.setPreferredSize(new Dimension(430, 50));
        pnlItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        pnlItem.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, MauGiaoDien.MAU_VIEN_NHE),
                new EmptyBorder(5, 10, 5, 10)));
        pnlItem.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        pnlItem.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                pnlItem.setBackground(MAU_CHON);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
            }

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                chonThuocTuKetQua(thuoc);
            }
        });

        // Icon thuốc
        JPanel pnlAnh = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pnlAnh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlAnh.setPreferredSize(new Dimension(40, 40));

        JLabel lblAnh = new JLabel();
        ImageIcon iconThuoc = TaiIconSVG.taiIconSVG("/icons/thuoc.svg", 30, 30, Color.RED);
        if (iconThuoc != null) {
            lblAnh.setIcon(iconThuoc);
        } else {
            lblAnh.setText("💊");
            lblAnh.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        }
        pnlAnh.add(lblAnh);

        // Thông tin thuốc
        JPanel pnlThongTin = new JPanel();
        pnlThongTin.setLayout(new BoxLayout(pnlThongTin, BoxLayout.Y_AXIS));
        pnlThongTin.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        // Dòng 1: Tên và giá
        JPanel pnlDong1 = new JPanel(new BorderLayout(5, 0));
        pnlDong1.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlDong1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel lblTenThuoc = new JLabel(thuoc.getTenThuoc());
        lblTenThuoc.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTenThuoc.setForeground(MauGiaoDien.MAU_CHU_CHINH);

        JLabel lblGiaBan = new JLabel(dinhDangTien(thuoc.getGiaBan()) + " đ");
        lblGiaBan.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblGiaBan.setForeground(new Color(0, 150, 0));

        pnlDong1.add(lblTenThuoc, BorderLayout.WEST);
        pnlDong1.add(lblGiaBan, BorderLayout.EAST);

        // Dòng 2: Mã, HSD, Tồn kho
        JPanel pnlDong2 = new JPanel(new BorderLayout(10, 0));
        pnlDong2.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlDong2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        JLabel lblMaThuoc = new JLabel("Mã: " + thuoc.getMa());
        lblMaThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblMaThuoc.setForeground(MauGiaoDien.MAU_CHU_PHU);

        String hsdText = thuoc.getHanSuDung() != null
                ? "HSD: " + thuoc.getHanSuDung().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : "HSD: N/A";
        JLabel lblHSD = new JLabel(hsdText);
        lblHSD.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblHSD.setForeground(Color.RED);
        lblHSD.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblSoLuong = new JLabel("Tồn: " + thuoc.getSoLuong());
        lblSoLuong.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSoLuong.setForeground(thuoc.getSoLuong() > 0 ? MauGiaoDien.MAU_CHU_PHU : Color.RED);
        lblSoLuong.setHorizontalAlignment(SwingConstants.RIGHT);

        pnlDong2.add(lblMaThuoc, BorderLayout.WEST);
        pnlDong2.add(lblHSD, BorderLayout.CENTER);
        pnlDong2.add(lblSoLuong, BorderLayout.EAST);

        pnlThongTin.add(pnlDong1);
        pnlThongTin.add(Box.createVerticalStrut(3));
        pnlThongTin.add(pnlDong2);

        pnlItem.add(pnlAnh, BorderLayout.WEST);
        pnlItem.add(pnlThongTin, BorderLayout.CENTER);

        return pnlItem;
    }

    public void hienThiKetQuaTimKiem(List<Thuoc> danhSach) {
        pnlNoiDungKetQua.removeAll();

        if (danhSach == null || danhSach.isEmpty()) {
            JLabel lblKhongCoKetQua = new JLabel("Không tìm thấy thuốc phù hợp");
            lblKhongCoKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            lblKhongCoKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
            lblKhongCoKetQua.setHorizontalAlignment(SwingConstants.CENTER);
            lblKhongCoKetQua.setBorder(new EmptyBorder(15, 10, 15, 10));

            pnlNoiDungKetQua.add(lblKhongCoKetQua);
            popupKetQua.setPopupSize(600, 50);
        } else {
            int soLuongHienThi = Math.min(danhSach.size(), 5);

            for (int i = 0; i < soLuongHienThi; i++) {
                pnlNoiDungKetQua.add(taoItemKetQuaTimKiem(danhSach.get(i)));
            }

            if (danhSach.size() > 5) {
                JLabel lblThemKetQua = new JLabel("+ " + (danhSach.size() - 5) + " kết quả khác...");
                lblThemKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 11));
                lblThemKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
                lblThemKetQua.setHorizontalAlignment(SwingConstants.CENTER);
                lblThemKetQua.setBorder(new EmptyBorder(8, 10, 8, 10));
                pnlNoiDungKetQua.add(lblThemKetQua);
            }

            int chieuCao = Math.min(soLuongHienThi * 50 + (danhSach.size() > 5 ? 30 : 0), 250);
            popupKetQua.setPopupSize(600, chieuCao);
        }

        pnlNoiDungKetQua.revalidate();
        pnlNoiDungKetQua.repaint();

        if (!popupKetQua.isVisible()) {
            popupKetQua.show(btnTimKiemIcon, 0, btnTimKiemIcon.getHeight());
        } else {
            popupKetQua.pack();
        }
    }

    public void anKetQuaTimKiem() {
        if (popupKetQua != null && popupKetQua.isVisible()) {
            popupKetQua.setVisible(false);
        }
        pnlNoiDungKetQua.removeAll();
    }

    private void chonThuocTuKetQua(Thuoc thuoc) {
        anKetQuaTimKiem();
        txtTimKiem.setText("");
        txtTimKiem.requestFocus();

        if (controller != null) {
            controller.themHoacTangSoLuongThuoc(thuoc);
        }
    }

    public void xoaThuocDaChon() {
        int[] cacHangDaChon = tblThuoc.getSelectedRows();
        if (cacHangDaChon.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn thuốc cần xóa!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        StringBuilder danhSachThuoc = new StringBuilder();
        for (int i = 0; i < Math.min(cacHangDaChon.length, 3); i++) {
            String tenThuoc = mauBangThuoc.getValueAt(cacHangDaChon[i], 2).toString();
            danhSachThuoc.append("• ").append(tenThuoc).append("\n");
        }
        if (cacHangDaChon.length > 3) {
            danhSachThuoc.append("• ... và ").append(cacHangDaChon.length - 3).append(" thuốc khác");
        }

        int confirmResult = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa " + cacHangDaChon.length + " thuốc?\n\n" + danhSachThuoc.toString(),
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirmResult == JOptionPane.YES_OPTION) {
            for (int i = cacHangDaChon.length - 1; i >= 0; i--) {
                mauBangThuoc.removeRow(cacHangDaChon[i]);
            }

            // Cập nhật lại STT
            for (int i = 0; i < mauBangThuoc.getRowCount(); i++) {
                mauBangThuoc.setValueAt(String.valueOf(i + 1), i, 0);
            }

            JOptionPane.showMessageDialog(this,
                    "Đã xóa " + cacHangDaChon.length + " thuốc!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void taoBangThuoc() {
        // ✅ CỘT SỐ LƯỢNG HIỂN THỊ TOÀN BỘ TỒN KHO (KHÔNG CHO SỬA)
        String[] tieuDe = { "#", "Mã thuốc", "Tên thuốc", "Số lô",
                "Hạn sử dụng", "ĐVT", "SL Tồn Hủy" };

        mauBangThuoc = new DefaultTableModel(tieuDe, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int hang, int cot) {
                // ✅ KHÔNG CHO SỬA BẤT KỲ CỘT NÀO
                return false;
            }
        };

        tblThuoc = new JTable(mauBangThuoc);
        tblThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblThuoc.setRowHeight(45);
        tblThuoc.setShowGrid(true);
        tblThuoc.setGridColor(MAU_LUOI);
        tblThuoc.setSelectionBackground(MAU_CHON);
        tblThuoc.setSelectionForeground(Color.BLACK);
        tblThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        tblThuoc.getTableHeader().setReorderingAllowed(false);

        // CẬP NHẬT CHIỀU RỘNG CỘT
        int[] chieuRongCot = { 40, 100, 300, 120, 120, 80, 100 }; // ✅ Tăng độ rộng cột SL
        for (int i = 0; i < tblThuoc.getColumnCount(); i++) {
            tblThuoc.getColumnModel().getColumn(i).setPreferredWidth(chieuRongCot[i]);
            tblThuoc.getColumnModel().getColumn(i).setMinWidth(chieuRongCot[i]);
            tblThuoc.getColumnModel().getColumn(i).setMaxWidth(chieuRongCot[i]);
        }
        tblThuoc.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // Header
        JTableHeader header = tblThuoc.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(MAU_TIM);
        header.setForeground(MauGiaoDien.MAU_NEN_TRANG);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable bang, Object gia,
                    boolean chon, boolean coTieuDiem, int hang, int cot) {
                Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
                c.setBackground(MAU_TIM);
                c.setForeground(MauGiaoDien.MAU_NEN_TRANG);
                c.setFont(new Font("Segoe UI", Font.BOLD, 13));

                if (cot == 6) { // CỘT SỐ LƯỢNG CĂN PHẢI
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                }

                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                return c;
            }
        });

        // Cell renderer
        tblThuoc.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable bang, Object gia,
                    boolean chon, boolean coTieuDiem, int hang, int cot) {

                Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);

                if (cot == 6) { // CỘT SỐ LƯỢNG
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    ((JLabel) c)
                            .setHorizontalAlignment(cot == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
                }

                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                if (chon) {
                    c.setBackground(MAU_CHON);
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(MauGiaoDien.MAU_NEN_TRANG);
                    c.setForeground(bang.getForeground());
                }

                return c;
            }
        });
    }

    // ==================== PANEL THÔNG TIN PHIẾU ====================
    private JPanel taoPanelThongTinPhieu() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setPreferredSize(new Dimension(400, 0));
        pnl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
                new EmptyBorder(20, 20, 20, 20)));

        JPanel pnlNoiDung = new JPanel();
        pnlNoiDung.setLayout(new BoxLayout(pnlNoiDung, BoxLayout.Y_AXIS));
        pnlNoiDung.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        pnlNoiDung.add(taoPanelNguoiDung());
        pnlNoiDung.add(Box.createVerticalStrut(10));
        pnlNoiDung.add(taoDongNhapLieu("Thời gian lập phiếu", false, false));
        pnlNoiDung.add(Box.createVerticalStrut(5));
        pnlNoiDung.add(taoDongNhapLieu("Mã phiếu hủy", false, false));
        // ❌ XÓA DÒNG NÀY:
        // pnlNoiDung.add(Box.createVerticalStrut(5));
        // pnlNoiDung.add(taoDongNhapLieu("Trạng thái", false, false));

        pnlNoiDung.add(Box.createVerticalStrut(10));
        pnlNoiDung.add(taoDongChuThichToanChieuDai("Lý do hủy *"));
        pnlNoiDung.add(Box.createVerticalStrut(5));
        pnlNoiDung.add(taoDongChuThichToanChieuDai("Phương thức hủy"));
        pnlNoiDung.add(Box.createVerticalStrut(5));
        pnlNoiDung.add(taoDongChuThichToanChieuDai("Địa điểm hủy"));
        pnlNoiDung.add(Box.createVerticalStrut(5));
        pnlNoiDung.add(taoDongChuThichToanChieuDai("Ngày phê duyệt"));
        pnlNoiDung.add(Box.createVerticalStrut(10));

        pnlNoiDung.add(taoSeparator());
        pnlNoiDung.add(Box.createVerticalStrut(10));

        JPanel pnlChkWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlChkWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlChkWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        chkInPhieuHuy = new JCheckBox("In phiếu hủy");
        chkInPhieuHuy.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chkInPhieuHuy.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        chkInPhieuHuy.setFocusPainted(false);
        chkInPhieuHuy.setSelected(false);

        pnlChkWrapper.add(chkInPhieuHuy);
        pnlNoiDung.add(pnlChkWrapper);
        pnlNoiDung.add(Box.createVerticalStrut(5));
        pnlNoiDung.add(taoDongGhiChu());
        pnlNoiDung.add(Box.createVerticalStrut(10));

        btnXacNhan = new NutTuyChinh("Xác nhận", NutTuyChinh.LoaiNut.CHINH);
        btnXacNhan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnXacNhan.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        btnXacNhan.setAlignmentX(Component.CENTER_ALIGNMENT);

        pnlNoiDung.add(btnXacNhan);

        pnl.add(pnlNoiDung, BorderLayout.NORTH);

        return pnl;
    }

    private JPanel taoPanelNguoiDung() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        
        ImageIcon iconNguoiDung = TaiIconSVG.taiIconSVG("/icons/nguoi_dung.svg", 24, 24, MauGiaoDien.MAU_CHU_CHINH);
        if (iconNguoiDung != null) {
            JLabel lblIconNguoiDung = new JLabel(iconNguoiDung);
            pnl.add(lblIconNguoiDung);
        }
        
        JLabel lblTenNguoiDung = new JLabel(QuanLyPhien.layTheBien().layTenNhanVien());
        lblTenNguoiDung.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTenNguoiDung.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        lblTenNguoiDung.setBorder(new EmptyBorder(0, 10, 0, 0));
        
        pnl.add(lblTenNguoiDung);
        
        return pnl;
    }

    private JPanel taoDongNhapLieu(String nhan, boolean batBuoc, boolean laComboBox) {
        JPanel pnl = new JPanel(new BorderLayout(20, 0));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel lbl = new JLabel(nhan + (batBuoc ? " *" : ""));
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        lbl.setHorizontalAlignment(SwingConstants.LEFT);
        lbl.setPreferredSize(new Dimension(180, 30));

        if (laComboBox) {
            JComboBox<String> cbo = new JComboBox<>();
            cbo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            cbo.setPreferredSize(new Dimension(180, 30));
            cbo.setBackground(MauGiaoDien.MAU_NEN_TRANG);
            cbo.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
            cbo.setRenderer(new DefaultListCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value,
                        int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    setBorder(new EmptyBorder(5, 10, 5, 10));
                    return this;
                }
            });

            pnl.add(lbl, BorderLayout.WEST);
            pnl.add(cbo, BorderLayout.CENTER);
        } else {
            JTextField txt = new JTextField();
            txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            txt.setPreferredSize(new Dimension(180, 30));
            txt.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
                    new EmptyBorder(6, 10, 6, 10)));
            txt.setEditable(false);
            txt.setBackground(MAU_NEN_INPUT_DISABLED);
            txt.setHorizontalAlignment(JTextField.RIGHT);

            if (nhan.equals("Thời gian lập phiếu")) {
                txt.setText(layThoiGianHienTai());
                txtThoiGianLapPhieu = txt;
            } else if (nhan.equals("Mã phiếu hủy")) {
                txt.setText("PH000001");
                txtMaPhieuHuy = txt;
            } 

            pnl.add(lbl, BorderLayout.WEST);
            pnl.add(txt, BorderLayout.CENTER);
        }

        return pnl;
    }

    private JPanel taoDongChuThichToanChieuDai(String nhan) {
        JPanel pnl = new JPanel(new BorderLayout(0, 5));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel lbl = new JLabel(nhan);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);

        // ✅ XỬ LÝ ĐẶC BIỆT CHO NGÀY PHÊ DUYỆT
        if (nhan.equals("Ngày phê duyệt")) {
            dateNgayPheDuyet = new JDateChooser();
            dateNgayPheDuyet.setDateFormatString("dd/MM/yyyy");
            dateNgayPheDuyet.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            dateNgayPheDuyet.setPreferredSize(new Dimension(Integer.MAX_VALUE, 35));
            dateNgayPheDuyet.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
            dateNgayPheDuyet.setBackground(MauGiaoDien.MAU_NEN_TRANG);
            
            // Set ngày hiện tại làm mặc định
            dateNgayPheDuyet.setDate(new java.util.Date());
            
            pnl.add(lbl, BorderLayout.NORTH);
            pnl.add(dateNgayPheDuyet, BorderLayout.CENTER);
            
            return pnl;
        }
        
        // Xử lý các trường khác như cũ
        JTextField txt = new JTextField();
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
                new EmptyBorder(8, 10, 8, 10)));
        txt.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        txt.setEditable(true);
        txt.setPreferredSize(new Dimension(Integer.MAX_VALUE, 35));

        if (nhan.equals("Lý do hủy *")) {
            txtLyDoHuy = txt;
        } else if (nhan.equals("Phương thức hủy")) {
            txtPhuongThucHuy = txt;
        } else if (nhan.equals("Địa điểm hủy")) {
            txtDiaDiemHuy = txt;
        }

        pnl.add(lbl, BorderLayout.NORTH);
        pnl.add(txt, BorderLayout.CENTER);

        return pnl;
    }

    private void themThongTinTien(JPanel pnlCha, String nhan, String giaTri, boolean dac) {
        JPanel pnl = new JPanel(new BorderLayout(10, 0));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel lblNhan = new JLabel(nhan);
        lblNhan.setFont(new Font("Segoe UI", dac ? Font.BOLD : Font.PLAIN, 14));
        lblNhan.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        lblNhan.setPreferredSize(new Dimension(190, 30));

        JTextField txtGiaTri = new JTextField(giaTri);
        txtGiaTri.setFont(new Font("Segoe UI", dac ? Font.BOLD : Font.PLAIN, 14));
        txtGiaTri.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        txtGiaTri.setHorizontalAlignment(SwingConstants.RIGHT);
        txtGiaTri.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
                new EmptyBorder(5, 10, 5, 10)));
        txtGiaTri.setEditable(false);
        txtGiaTri.setBackground(MAU_NEN_INPUT_DISABLED);

        if (nhan.equals("Tổng tiền thuốc")) {
            txtTongTienThuoc = txtGiaTri;
        }

        pnl.add(lblNhan, BorderLayout.WEST);
        pnl.add(txtGiaTri, BorderLayout.CENTER);

        pnlCha.add(pnl);
    }

    private JPanel taoDongGhiChu() {
        JPanel pnl = new JPanel(new BorderLayout(0, 0));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        txaGhiChu = new JTextArea(PLACEHOLDER_GHI_CHU, 3, 20);
        txaGhiChu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txaGhiChu.setForeground(new Color(150, 150, 150));
        txaGhiChu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
                new EmptyBorder(8, 10, 8, 10)));
        txaGhiChu.setLineWrap(true);
        txaGhiChu.setWrapStyleWord(true);

        txaGhiChu.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (txaGhiChu.getText().equals(PLACEHOLDER_GHI_CHU)) {
                    txaGhiChu.setText("");
                    txaGhiChu.setForeground(MauGiaoDien.MAU_CHU_CHINH);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (txaGhiChu.getText().trim().isEmpty()) {
                    txaGhiChu.setText(PLACEHOLDER_GHI_CHU);
                    txaGhiChu.setForeground(new Color(150, 150, 150));
                }
            }
        });

        JScrollPane scrGhiChu = new JScrollPane(txaGhiChu);
        scrGhiChu.setBorder(null);

        pnl.add(scrGhiChu, BorderLayout.CENTER);

        return pnl;
    }

    private JSeparator taoSeparator() {
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setForeground(MauGiaoDien.MAU_VIEN_NHE);
        return separator;
    }

    private String layThoiGianHienTai() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    private String dinhDangTien(double soTien) {
        return String.format("%,.0f", soTien).replace(",", ".");
    }

    // ==================== GETTERS ====================

    public JTable getTblThuoc() {
        return tblThuoc;
    }

    public DefaultTableModel getMauBangThuoc() {
        return mauBangThuoc;
    }

    public JTextField getTxtTimKiem() {
        return txtTimKiem;
    }

    public NutTuyChinh getBtnXoaThuoc() {
        return btnXoaThuoc;
    }

    public JButton getBtnScan() {
        return btnScan;
    }

    public JTextField getTxtMaPhieuHuy() {
        return txtMaPhieuHuy;
    }


    public JTextField getTxtLyDoHuy() {
        return txtLyDoHuy;
    }

    public JTextField getTxtPhuongThucHuy() {
        return txtPhuongThucHuy;
    }

    public JTextField getTxtDiaDiemHuy() {
        return txtDiaDiemHuy;
    }

    public JDateChooser getDateNgayPheDuyet() {
        return dateNgayPheDuyet;
    }

    public JCheckBox getChkInPhieuHuy() {
        return chkInPhieuHuy;
    }

    public JTextArea getTxaGhiChu() {
        return txaGhiChu;
    }

    public NutTuyChinh getBtnXacNhan() {
        return btnXacNhan;
    }

    public TaoPhieuHuyThuocController getController() {
        return controller;
    }
    
    // ==================== GETTERS ====================
    public JLabel getLblTenNguoiDung() { return lblTenNguoiDung; } // ← THÊM



    // ==================== PUBLIC METHODS ====================

    public void xoaTatCaThuoc() {
        if (mauBangThuoc != null) {
            mauBangThuoc.setRowCount(0);
        }
    }

    public String layGhiChu() {
        if (txaGhiChu != null) {
            String ghiChu = txaGhiChu.getText();
            return ghiChu.equals(PLACEHOLDER_GHI_CHU) ? "" : ghiChu;
        }
        return "";
    }

    public boolean coInPhieuHuy() {
        return chkInPhieuHuy != null && chkInPhieuHuy.isSelected();
    }

    public String layMaPhieuHuy() {
        return txtMaPhieuHuy != null ? txtMaPhieuHuy.getText() : "";
    }

    public String layLyDoHuy() {
        return txtLyDoHuy != null ? txtLyDoHuy.getText() : "";
    }

    public String layPhuongThucHuy() {
        return txtPhuongThucHuy != null ? txtPhuongThucHuy.getText() : "";
    }

    public String layDiaDiemHuy() {
        return txtDiaDiemHuy != null ? txtDiaDiemHuy.getText() : "";
    }

    public String layNgayPheDuyet() {
        if (dateNgayPheDuyet != null && dateNgayPheDuyet.getDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            return sdf.format(dateNgayPheDuyet.getDate());
        }
        return "";
    }

    public void datThoiGianLapPhieu(String thoiGian) {
        if (txtThoiGianLapPhieu != null) {
            txtThoiGianLapPhieu.setText(thoiGian);
        }
    }

    public void capNhatTongTienThuoc(double tongTien) {
        if (txtTongTienThuoc != null) {
            String tongTienDinhDang = dinhDangTien(tongTien);
            txtTongTienThuoc.setText(tongTienDinhDang);
        }
    }

    public void lamMoiForm() {
        xoaTatCaThuoc();

        if (txtTimKiem != null) {
            txtTimKiem.setText(PLACEHOLDER_TIM_KIEM);
            txtTimKiem.setForeground(new Color(150, 150, 150));
        }

        if (txtLyDoHuy != null) {
            txtLyDoHuy.setText("");
        }

        if (txtPhuongThucHuy != null) {
            txtPhuongThucHuy.setText("");
        }

        if (txtDiaDiemHuy != null) {
            txtDiaDiemHuy.setText("");
        }

        if (txaGhiChu != null) {
            txaGhiChu.setText(PLACEHOLDER_GHI_CHU);
            txaGhiChu.setForeground(new Color(150, 150, 150));
        }

        if (chkInPhieuHuy != null) {
            chkInPhieuHuy.setSelected(true);
        }

        if (txtThoiGianLapPhieu != null) {
            txtThoiGianLapPhieu.setText(layThoiGianHienTai());
        }

        // ✅ RESET DATE PICKER VỀ NGÀY HIỆN TẠI
        if (dateNgayPheDuyet != null) {
            dateNgayPheDuyet.setDate(new java.util.Date());
        }

        if (txtTongTienThuoc != null) {
            txtTongTienThuoc.setText("0");
        }
    }
}
