package gui.forms;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;
import utils.TaiIconSVG;
import utils.MauGiaoDien;
import utils.QuanLyPhien;
import gui.components.NutTuyChinh;
import controller.TaoPhieuHoanTraThuocController;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Form tạo phiếu hoàn trả thuốc
 * CLEAN VERSION - Tách biệt UI và logic hoàn toàn
 */
public class TaoPhieuHoanTraThuocForm extends JPanel {
    
    private static final long serialVersionUID = 1L;
    
    // ==================== CONSTANTS ====================
    private static final String PLACEHOLDER_GHI_CHU = "Ghi chú...";
    private static final String PLACEHOLDER_TIM_KIEM = "Tìm kiếm hóa đơn theo mã hoặc khách hàng...";
    private static final String PLACEHOLDER_KHACH_HANG = "Tìm kiếm khách hàng theo mã, tên hoặc SĐT...";

    // ==================== COMPONENTS ====================
    private JTable tblThuoc;
    private DefaultTableModel mauBangThuoc;
    private JTextField txtKhachHang;
    private JLabel lblTenNguoiDung;
    private JTextField txtMaPhieuHoanTra;
    private JTextField txtThoiGianLapPhieu;
    private JTextField txtMaHoaDon;
    private JTextField txtTongTienHoaDon;
    private JTextField txtTongTienPhieuHoanTra;
    private JTextField txtTienHoanTraKhach;
    private JCheckBox chkInPhieuHoanTra;
    private JTextArea txaGhiChu;
    private JTextField txtTimKiem;
    private JButton btnTimKiemIcon;
    private JPopupMenu popupKetQuaHoaDon;
    private JPanel pnlNoiDungKetQuaHoaDon;
    private JPopupMenu popupKetQuaKhachHang;
    private JPanel pnlNoiDungKetQuaKhachHang;
    private NutTuyChinh btnXoaThuoc;
    private NutTuyChinh btnXacNhan;

    // Controller
    private TaoPhieuHoanTraThuocController controller;

    // ==================== CONSTRUCTOR ====================
    public TaoPhieuHoanTraThuocForm() {
        khoiTao();
        controller = new TaoPhieuHoanTraThuocController(this);
    }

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
            new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel pnlTimKiem = taoPanelTimKiem();
        taoPanelKetQuaTimKiemHoaDon();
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
        if (iconTim != null) btnTimKiemIcon.setIcon(iconTim);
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

        pnlTimKiemWrapper.add(btnTimKiemIcon, BorderLayout.WEST);
        pnlTimKiemWrapper.add(txtTimKiem, BorderLayout.CENTER);
        pnlTrai.add(pnlTimKiemWrapper);
        pnl.add(pnlTrai, BorderLayout.WEST);

        return pnl;
    }

    private void taoPanelKetQuaTimKiemHoaDon() {
        pnlNoiDungKetQuaHoaDon = new JPanel();
        pnlNoiDungKetQuaHoaDon.setLayout(new BoxLayout(pnlNoiDungKetQuaHoaDon, BoxLayout.Y_AXIS));
        pnlNoiDungKetQuaHoaDon.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JScrollPane scrKetQua = new JScrollPane(pnlNoiDungKetQuaHoaDon);
        scrKetQua.setBorder(null);
        scrKetQua.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrKetQua.setPreferredSize(new Dimension(600, 200));

        popupKetQuaHoaDon = new JPopupMenu();
        popupKetQuaHoaDon.setLayout(new BorderLayout());
        popupKetQuaHoaDon.add(scrKetQua, BorderLayout.CENTER);
        popupKetQuaHoaDon.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        popupKetQuaHoaDon.setFocusable(false);
    }

    private JPanel taoItemKetQuaTimKiemHoaDon(String maHoaDon, String khachHang, String ngay, String tongTien) {
        JPanel pnlItem = new JPanel(new BorderLayout(10, 0));
        pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlItem.setPreferredSize(new Dimension(430, 60));
        pnlItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        pnlItem.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, MauGiaoDien.MAU_VIEN_NHE),
            new EmptyBorder(5, 10, 5, 10)
        ));
        pnlItem.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        pnlItem.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                pnlItem.setBackground(MauGiaoDien.MAU_CHON);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
            }
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                chonHoaDonTuKetQua(maHoaDon);
            }
        });

        // Icon hóa đơn
        JPanel pnlAnh = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pnlAnh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlAnh.setPreferredSize(new Dimension(40, 40));
        JLabel lblAnh = new JLabel();
        ImageIcon iconHoaDon = TaiIconSVG.taiIconSVG("/icons/hoa_don.svg", 30, 30, MauGiaoDien.MAU_CHU_CHINH);
        if (iconHoaDon != null) {
            lblAnh.setIcon(iconHoaDon);
        } else {
            lblAnh.setText("🧾");
            lblAnh.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        }
        pnlAnh.add(lblAnh);

        // Thông tin hóa đơn
        JPanel pnlThongTin = new JPanel();
        pnlThongTin.setLayout(new BoxLayout(pnlThongTin, BoxLayout.Y_AXIS));
        pnlThongTin.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        // Dòng 1: Mã và tổng tiền
        JPanel pnlDong1 = new JPanel(new BorderLayout(5, 0));
        pnlDong1.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlDong1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel lblMaHoaDon = new JLabel("HĐ: " + maHoaDon);
        lblMaHoaDon.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMaHoaDon.setForeground(MauGiaoDien.MAU_CHU_CHINH);

        JLabel lblTongTien = new JLabel(tongTien + " đ");
        lblTongTien.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTongTien.setForeground(new Color(0, 150, 0));

        pnlDong1.add(lblMaHoaDon, BorderLayout.WEST);
        pnlDong1.add(lblTongTien, BorderLayout.EAST);

        // Dòng 2: Khách hàng và ngày
        JPanel pnlDong2 = new JPanel(new BorderLayout(10, 0));
        pnlDong2.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlDong2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        JLabel lblKhachHang = new JLabel("KH: " + khachHang);
        lblKhachHang.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblKhachHang.setForeground(MauGiaoDien.MAU_CHU_PHU);

        JLabel lblNgay = new JLabel(ngay);
        lblNgay.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblNgay.setForeground(MauGiaoDien.MAU_CHU_PHU);
        lblNgay.setHorizontalAlignment(SwingConstants.RIGHT);

        pnlDong2.add(lblKhachHang, BorderLayout.WEST);
        pnlDong2.add(lblNgay, BorderLayout.EAST);

        pnlThongTin.add(pnlDong1);
        pnlThongTin.add(Box.createVerticalStrut(3));
        pnlThongTin.add(pnlDong2);

        pnlItem.add(pnlAnh, BorderLayout.WEST);
        pnlItem.add(pnlThongTin, BorderLayout.CENTER);

        return pnlItem;
    }

    public void hienThiKetQuaTimKiemHoaDon(List<Object[]> danhSach) {
        pnlNoiDungKetQuaHoaDon.removeAll();

        if (danhSach == null || danhSach.isEmpty()) {
            JLabel lblKhongCoKetQua = new JLabel("Không tìm thấy hóa đơn phù hợp");
            lblKhongCoKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            lblKhongCoKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
            lblKhongCoKetQua.setHorizontalAlignment(SwingConstants.CENTER);
            lblKhongCoKetQua.setBorder(new EmptyBorder(15, 10, 15, 10));
            pnlNoiDungKetQuaHoaDon.add(lblKhongCoKetQua);
            popupKetQuaHoaDon.setPopupSize(600, 50);
        } else {
            int soLuongHienThi = Math.min(danhSach.size(), 5);
            for (int i = 0; i < soLuongHienThi; i++) {
                Object[] hoaDon = danhSach.get(i);
                pnlNoiDungKetQuaHoaDon.add(taoItemKetQuaTimKiemHoaDon(
                    (String) hoaDon[0],
                    (String) hoaDon[1],
                    (String) hoaDon[2],
                    (String) hoaDon[3]
                ));
            }

            if (danhSach.size() > 5) {
                JLabel lblThemKetQua = new JLabel("+ " + (danhSach.size() - 5) + " kết quả khác...");
                lblThemKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 11));
                lblThemKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
                lblThemKetQua.setHorizontalAlignment(SwingConstants.CENTER);
                lblThemKetQua.setBorder(new EmptyBorder(8, 10, 8, 10));
                pnlNoiDungKetQuaHoaDon.add(lblThemKetQua);
            }

            int chieuCao = Math.min(soLuongHienThi * 60 + (danhSach.size() > 5 ? 30 : 0), 250);
            popupKetQuaHoaDon.setPopupSize(600, chieuCao);
        }

        pnlNoiDungKetQuaHoaDon.revalidate();
        pnlNoiDungKetQuaHoaDon.repaint();

        if (!popupKetQuaHoaDon.isVisible()) {
            popupKetQuaHoaDon.show(btnTimKiemIcon, 0, btnTimKiemIcon.getHeight());
        } else {
            popupKetQuaHoaDon.pack();
        }
    }

    public void anKetQuaTimKiemHoaDon() {
        if (popupKetQuaHoaDon != null && popupKetQuaHoaDon.isVisible()) {
            popupKetQuaHoaDon.setVisible(false);
        }
        pnlNoiDungKetQuaHoaDon.removeAll();
    }

    private void chonHoaDonTuKetQua(String maHoaDon) {
        anKetQuaTimKiemHoaDon();
        txtTimKiem.setText("");
        txtTimKiem.requestFocus();
        
        if (controller != null) {
            controller.taiHoaDon(maHoaDon);
        }
    }

    // ==================== TÌM KIẾM KHÁCH HÀNG ====================
    private void taoPanelKetQuaTimKiemKhachHang() {
        pnlNoiDungKetQuaKhachHang = new JPanel();
        pnlNoiDungKetQuaKhachHang.setLayout(new BoxLayout(pnlNoiDungKetQuaKhachHang, BoxLayout.Y_AXIS));
        pnlNoiDungKetQuaKhachHang.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JScrollPane scrKetQua = new JScrollPane(pnlNoiDungKetQuaKhachHang);
        scrKetQua.setBorder(null);
        scrKetQua.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrKetQua.setPreferredSize(new Dimension(Integer.MAX_VALUE, 200));

        popupKetQuaKhachHang = new JPopupMenu();
        popupKetQuaKhachHang.setLayout(new BorderLayout());
        popupKetQuaKhachHang.add(scrKetQua, BorderLayout.CENTER);
        popupKetQuaKhachHang.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        popupKetQuaKhachHang.setFocusable(false);
    }

    private JPanel taoItemKetQuaTimKiemKhachHang(String maKH, String tenKH, String sdt) {
        JPanel pnlItem = new JPanel(new BorderLayout(10, 0));
        pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlItem.setPreferredSize(new Dimension(340, 50));
        pnlItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        pnlItem.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, MauGiaoDien.MAU_VIEN_NHE),
            new EmptyBorder(5, 10, 5, 10)
        ));
        pnlItem.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        pnlItem.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                pnlItem.setBackground(MauGiaoDien.MAU_CHON);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
            }
//            @Override
////            public void mouseClicked(java.awt.event.MouseEvent e) {
////                chonKhachHangTuKetQua(maKH, tenKH, sdt);
////            }
        });

        // Icon khách hàng
        JPanel pnlAnh = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pnlAnh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlAnh.setPreferredSize(new Dimension(35, 35));
        JLabel lblAnh = new JLabel();
        ImageIcon iconKH = TaiIconSVG.taiIconSVG("/icons/nguoi_dung.svg", 24, 24, MauGiaoDien.MAU_CHU_CHINH);
        if (iconKH != null) {
            lblAnh.setIcon(iconKH);
        } else {
            lblAnh.setText("👤");
            lblAnh.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        }
        pnlAnh.add(lblAnh);

        // Thông tin khách hàng
        JPanel pnlThongTin = new JPanel();
        pnlThongTin.setLayout(new BoxLayout(pnlThongTin, BoxLayout.Y_AXIS));
        pnlThongTin.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JLabel lblTen = new JLabel(tenKH);
        lblTen.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTen.setForeground(MauGiaoDien.MAU_CHU_CHINH);

        JLabel lblMaVaSdt = new JLabel(maKH + " • " + sdt);
        lblMaVaSdt.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblMaVaSdt.setForeground(MauGiaoDien.MAU_CHU_PHU);

        pnlThongTin.add(lblTen);
        pnlThongTin.add(Box.createVerticalStrut(2));
        pnlThongTin.add(lblMaVaSdt);

        pnlItem.add(pnlAnh, BorderLayout.WEST);
        pnlItem.add(pnlThongTin, BorderLayout.CENTER);

        return pnlItem;
    }

    public void hienThiKetQuaTimKiemKhachHang(List<Object[]> danhSach) {
        pnlNoiDungKetQuaKhachHang.removeAll();

        if (danhSach == null || danhSach.isEmpty()) {
            JLabel lblKhongCoKetQua = new JLabel("Không tìm thấy khách hàng phù hợp");
            lblKhongCoKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            lblKhongCoKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
            lblKhongCoKetQua.setHorizontalAlignment(SwingConstants.CENTER);
            lblKhongCoKetQua.setBorder(new EmptyBorder(15, 10, 15, 10));
            pnlNoiDungKetQuaKhachHang.add(lblKhongCoKetQua);
            popupKetQuaKhachHang.setPopupSize(txtKhachHang.getWidth(), 50);
        } else {
            int soLuongHienThi = Math.min(danhSach.size(), 5);
            for (int i = 0; i < soLuongHienThi; i++) {
                Object[] kh = danhSach.get(i);
                pnlNoiDungKetQuaKhachHang.add(taoItemKetQuaTimKiemKhachHang(
                    (String) kh[0],
                    (String) kh[1],
                    (String) kh[2]
                ));
            }

            if (danhSach.size() > 5) {
                JLabel lblThemKetQua = new JLabel("+ " + (danhSach.size() - 5) + " kết quả khác...");
                lblThemKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 11));
                lblThemKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
                lblThemKetQua.setHorizontalAlignment(SwingConstants.CENTER);
                lblThemKetQua.setBorder(new EmptyBorder(8, 10, 8, 10));
                pnlNoiDungKetQuaKhachHang.add(lblThemKetQua);
            }

            int chieuCao = Math.min(soLuongHienThi * 50 + (danhSach.size() > 5 ? 30 : 0), 250);
            popupKetQuaKhachHang.setPopupSize(txtKhachHang.getWidth(), chieuCao);
        }

        pnlNoiDungKetQuaKhachHang.revalidate();
        pnlNoiDungKetQuaKhachHang.repaint();

        if (!popupKetQuaKhachHang.isVisible()) {
            popupKetQuaKhachHang.show(txtKhachHang, 0, txtKhachHang.getHeight());
        } else {
            popupKetQuaKhachHang.pack();
        }
    }

    public void anKetQuaTimKiemKhachHang() {
        if (popupKetQuaKhachHang != null && popupKetQuaKhachHang.isVisible()) {
            popupKetQuaKhachHang.setVisible(false);
        }
        pnlNoiDungKetQuaKhachHang.removeAll();
    }

//    private void chonKhachHangTuKetQua(String maKH, String tenKH, String sdt) {
//        anKetQuaTimKiemKhachHang();
//        
//        // Xóa focus khỏi txtKhachHang
//        if (txtKhachHang != null) {
//            txtKhachHang.transferFocus();
//        }
//        
//        if (controller != null) {
//            controller.chonKhachHang(maKH, tenKH, sdt);
//        }
//    }

    private void taoBangThuoc() {
        String[] tieuDe = {"#", "Mã thuốc", "Tên thuốc", "Số lô", 
                "Hạn sử dụng", "ĐVT", "SL", "Đơn giá", "Thành tiền"};

        mauBangThuoc = new DefaultTableModel(tieuDe, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int hang, int cot) {
                // KHÔNG CHO PHÉP chỉnh sửa bất kỳ cột nào
                return false;
            }
        };

        tblThuoc = new JTable(mauBangThuoc);
        tblThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblThuoc.setRowHeight(45);
        tblThuoc.setShowGrid(true);
        tblThuoc.setGridColor(MauGiaoDien.MAU_LUOI);
        tblThuoc.setSelectionBackground(MauGiaoDien.MAU_CHON);
        tblThuoc.setSelectionForeground(Color.BLACK);
        tblThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        tblThuoc.getTableHeader().setReorderingAllowed(false);

        int[] chieuRongCot = {40, 100, 258, 80, 100, 100, 100, 100, 100};
        for (int i = 0; i < tblThuoc.getColumnCount(); i++) {
            tblThuoc.getColumnModel().getColumn(i).setPreferredWidth(chieuRongCot[i]);
            tblThuoc.getColumnModel().getColumn(i).setMinWidth(chieuRongCot[i]);
            tblThuoc.getColumnModel().getColumn(i).setMaxWidth(chieuRongCot[i]);
        }
        tblThuoc.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // Header
        JTableHeader header = tblThuoc.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(MauGiaoDien.MAU_CHINH);
        header.setForeground(MauGiaoDien.MAU_NEN_TRANG);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable bang, Object gia,
                    boolean chon, boolean coTieuDiem, int hang, int cot) {
                Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
                c.setBackground(MauGiaoDien.MAU_CHINH);
                c.setForeground(MauGiaoDien.MAU_NEN_TRANG);
                c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                if (cot == 6 || cot == 7 || cot == 8) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                }
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                return c;
            }
        });

        // Cell renderer - Tất cả các cột đều có màu xám nhạt (không edit)
        tblThuoc.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable bang, Object gia,
                    boolean chon, boolean coTieuDiem, int hang, int cot) {
                Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
                
                if (cot == 6 || cot == 7 || cot == 8) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
                } else if (cot == 5) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    ((JLabel) c).setHorizontalAlignment(cot == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
                }
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                
                if (chon) {
                    c.setBackground(MauGiaoDien.MAU_CHON);
                    c.setForeground(Color.BLACK);
                } else {
                    // TẤT CẢ các cột đều có màu nền xám nhạt (disabled)
                    c.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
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
            new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel pnlNoiDung = new JPanel();
        pnlNoiDung.setLayout(new BoxLayout(pnlNoiDung, BoxLayout.Y_AXIS));
        pnlNoiDung.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        // Thông tin người dùng
        pnlNoiDung.add(taoPanelNguoiDung());
        pnlNoiDung.add(Box.createVerticalStrut(10));

        // Khách hàng (TextField thay ComboBox)
        pnlNoiDung.add(taoDongNhapKhachHang());
        pnlNoiDung.add(Box.createVerticalStrut(5));

        // Thời gian lập phiếu
        pnlNoiDung.add(taoDongNhapLieu("Thời gian lập phiếu", false, false));
        pnlNoiDung.add(Box.createVerticalStrut(5));

        // Mã phiếu hoàn trả
        pnlNoiDung.add(taoDongNhapLieu("Mã phiếu hoàn trả", false, false));
        pnlNoiDung.add(Box.createVerticalStrut(5));

        // Mã hóa đơn
        pnlNoiDung.add(taoDongNhapLieu("Mã hóa đơn", false, false));
        pnlNoiDung.add(Box.createVerticalStrut(10));

        // Thông tin tiền
        pnlNoiDung.add(taoSeparator());
        pnlNoiDung.add(Box.createVerticalStrut(10));
        themThongTinTien(pnlNoiDung, "Tổng tiền hóa đơn", "0", true);
        pnlNoiDung.add(Box.createVerticalStrut(5));
        themThongTinTien(pnlNoiDung, "Tổng tiền phiếu hoàn trả", "0", true);
        pnlNoiDung.add(Box.createVerticalStrut(5));
        themThongTinTien(pnlNoiDung, "Tiền hoàn trả khách", "0", true);
        pnlNoiDung.add(Box.createVerticalStrut(10));

        // Thông tin phụ
        pnlNoiDung.add(taoSeparator());
        pnlNoiDung.add(Box.createVerticalStrut(10));

        // Checkbox in phiếu hoàn trả
        JPanel pnlChkWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlChkWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlChkWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        chkInPhieuHoanTra = new JCheckBox("In phiếu hoàn trả");
        chkInPhieuHoanTra.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chkInPhieuHoanTra.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        chkInPhieuHoanTra.setFocusPainted(false);
        chkInPhieuHoanTra.setSelected(false);
        pnlChkWrapper.add(chkInPhieuHoanTra);
        pnlNoiDung.add(pnlChkWrapper);
        pnlNoiDung.add(Box.createVerticalStrut(5));

        // Ghi chú
        pnlNoiDung.add(taoDongGhiChu());
        pnlNoiDung.add(Box.createVerticalStrut(10));

        // Nút xác nhận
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

        String tenNhanVien = QuanLyPhien.layTheBien().layTenNhanVien();
        
        lblTenNguoiDung = new JLabel(tenNhanVien); // ← THÊM BIẾN INSTANCE
        lblTenNguoiDung.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTenNguoiDung.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        lblTenNguoiDung.setBorder(new EmptyBorder(0, 10, 0, 0));
        pnl.add(lblTenNguoiDung);

        return pnl;
    }

    private JPanel taoDongNhapKhachHang() {
        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        // Label khách hàng - dòng riêng
        JLabel lbl = new JLabel("Khách hàng");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        // TextField khách hàng - dòng riêng (READ-ONLY)
        txtKhachHang = new JTextField("");
        txtKhachHang.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtKhachHang.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        txtKhachHang.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        txtKhachHang.setPreferredSize(new Dimension(Integer.MAX_VALUE, 30));
        txtKhachHang.setMinimumSize(new Dimension(Integer.MAX_VALUE, 30));
        txtKhachHang.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        txtKhachHang.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // KHÓA input - không cho phép chỉnh sửa
        txtKhachHang.setEditable(false);
        txtKhachHang.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
        txtKhachHang.setFocusable(false); // Không cho focus vào
        txtKhachHang.setCursor(new Cursor(Cursor.DEFAULT_CURSOR)); // Con trỏ mặc định
        
        // Hiển thị text mặc định
        txtKhachHang.setText("Chọn hóa đơn để hiển thị khách hàng");
        txtKhachHang.setForeground(MauGiaoDien.MAU_CHU_PHU);

        pnl.add(lbl);
        pnl.add(Box.createVerticalStrut(5));
        pnl.add(txtKhachHang);

        // XÓA popup tìm kiếm khách hàng vì không cần nữa
        // taoPanelKetQuaTimKiemKhachHang();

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
                new EmptyBorder(6, 10, 6, 10)
            ));
            txt.setEditable(false);
            txt.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
            txt.setHorizontalAlignment(JTextField.RIGHT);

            if (nhan.equals("Thời gian lập phiếu")) {
                txt.setText(layThoiGianHienTai());
                txtThoiGianLapPhieu = txt;
            } else if (nhan.equals("Mã phiếu hoàn trả")) {
                txt.setText("PHT000001");
                txtMaPhieuHoanTra = txt;
            } else if (nhan.equals("Mã hóa đơn")) {
                txt.setText("");
                txtMaHoaDon = txt;
            }

            pnl.add(lbl, BorderLayout.WEST);
            pnl.add(txt, BorderLayout.CENTER);
        }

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
            new EmptyBorder(5, 10, 5, 10)
        ));
        txtGiaTri.setEditable(false);
        txtGiaTri.setBackground(MauGiaoDien.MAU_NEN_DISABLED);

        if (nhan.equals("Tổng tiền hóa đơn")) {
            txtTongTienHoaDon = txtGiaTri;
        } else if (nhan.equals("Tổng tiền phiếu hoàn trả")) {
            txtTongTienPhieuHoanTra = txtGiaTri;
        } else if (nhan.equals("Tiền hoàn trả khách")) {
            txtTienHoanTraKhach = txtGiaTri;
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
            new EmptyBorder(8, 10, 8, 10)
        ));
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

    // ==================== GETTERS ====================
    public JTable getTblThuoc() { return tblThuoc; }
    public DefaultTableModel getMauBangThuoc() { return mauBangThuoc; }
    public JTextField getTxtKhachHang() { return txtKhachHang; }
    public JTextField getTxtMaPhieuHoanTra() { return txtMaPhieuHoanTra; }
    public JTextField getTxtThoiGianLapPhieu() { return txtThoiGianLapPhieu; }
    public JTextField getTxtMaHoaDon() { return txtMaHoaDon; }
    public JTextField getTxtTongTienHoaDon() { return txtTongTienHoaDon; }
    public JTextField getTxtTongTienPhieuHoanTra() { return txtTongTienPhieuHoanTra; }
    public JTextField getTxtTienHoanTraKhach() { return txtTienHoanTraKhach; }
    public JCheckBox getChkInPhieuHoanTra() { return chkInPhieuHoanTra; }
    public JTextArea getTxaGhiChu() { return txaGhiChu; }
    public JTextField getTxtTimKiem() { return txtTimKiem; }
    public NutTuyChinh getBtnXacNhan() { return btnXacNhan; }
    public TaoPhieuHoanTraThuocController getController() { return controller; }
    public JLabel getLblTenNguoiDung() { return lblTenNguoiDung; }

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

    public boolean coInPhieuHoanTra() {
        return chkInPhieuHoanTra != null && chkInPhieuHoanTra.isSelected();
    }

    public void datMaHoaDon(String maHoaDon) {
        if (txtMaHoaDon != null) {
            txtMaHoaDon.setText(maHoaDon);
        }
    }

    public String layMaHoaDon() {
        return txtMaHoaDon != null ? txtMaHoaDon.getText() : "";
    }

    public String layMaPhieuHoanTra() {
        return txtMaPhieuHoanTra != null ? txtMaPhieuHoanTra.getText() : "";
    }

    public void datThoiGianLapPhieu(String thoiGian) {
        if (txtThoiGianLapPhieu != null) {
            txtThoiGianLapPhieu.setText(thoiGian);
        }
    }

    public void datKhachHang(String maKhachHang, String tenKhachHang, String soDienThoai) {
        if (txtKhachHang != null) {
            String thongTin = String.format("%s - %s - %s", maKhachHang, tenKhachHang, soDienThoai);
            txtKhachHang.setText(thongTin);
            txtKhachHang.setForeground(MauGiaoDien.MAU_CHU_CHINH); // Màu chữ đậm khi có dữ liệu
        }
    }

    public void themDongThuoc(String maThuoc, String tenThuoc, String soLo, String hanSuDung,
            String donViTinh, int soLuong, double donGia) {
        if (mauBangThuoc == null) return;

        int stt = mauBangThuoc.getRowCount() + 1;
        double thanhTien = soLuong * donGia;

        Object[] hangMoi = {
            stt,
            maThuoc,
            tenThuoc,
            soLo,
            hanSuDung,
            donViTinh,  // Thêm đơn vị tính
            soLuong,
            String.format("%,.0f", donGia).replace(",", "."),
            String.format("%,.0f", thanhTien).replace(",", ".")
        };

        mauBangThuoc.addRow(hangMoi);
    }

    public void capNhatTongTien(double tongTienHoaDon, double tongTienPhieuHoanTra, double tienHoanTra) {
        if (txtTongTienHoaDon != null) {
            txtTongTienHoaDon.setText(String.format("%,.0f", tongTienHoaDon).replace(",", "."));
        }
        if (txtTongTienPhieuHoanTra != null) {
            txtTongTienPhieuHoanTra.setText(String.format("%,.0f", tongTienPhieuHoanTra).replace(",", "."));
        }
        if (txtTienHoanTraKhach != null) {
            txtTienHoanTraKhach.setText(String.format("%,.0f", tienHoanTra).replace(",", "."));
        }
    }

    public void lamMoiForm() {
        xoaTatCaThuoc();

        if (txtTimKiem != null) {
            txtTimKiem.setText(PLACEHOLDER_TIM_KIEM);
            txtTimKiem.setForeground(new Color(150, 150, 150));
        }
        
        // Reset khách hàng về text mặc định
        if (txtKhachHang != null) {
            txtKhachHang.setText("Chọn hóa đơn để hiển thị khách hàng");
            txtKhachHang.setForeground(MauGiaoDien.MAU_CHU_PHU);
        }
        
        if (txaGhiChu != null) {
            txaGhiChu.setText(PLACEHOLDER_GHI_CHU);
            txaGhiChu.setForeground(new Color(150, 150, 150));
        }
        if (chkInPhieuHoanTra != null) {
            chkInPhieuHoanTra.setSelected(true);
        }
        if (txtThoiGianLapPhieu != null) {
            txtThoiGianLapPhieu.setText(layThoiGianHienTai());
        }

        datMaHoaDon("");
        capNhatTongTien(0, 0, 0);
    }
}