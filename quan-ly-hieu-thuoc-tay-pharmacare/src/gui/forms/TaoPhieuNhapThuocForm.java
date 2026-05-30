package gui.forms;

import java.awt.*;
import java.text.DecimalFormat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;
import utils.TaiIconSVG;
import utils.MauGiaoDien;
import utils.QuanLyPhien;
import gui.components.NutTuyChinh;
import controller.TaoPhieuNhapThuocController;
import entity.NhaCungCap;
import entity.Thuoc;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TaoPhieuNhapThuocForm extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String PLACEHOLDER_GHI_CHU = "Ghi chú...";
    private static final String PLACEHOLDER_TIM_KIEM = "Tìm kiếm thuốc theo mã, tên hoặc số lô...";
    private static final String PLACEHOLDER_NHA_CUNG_CAP = "Tìm kiếm nhà cung cấp...";

    // ==================== COMPONENTS ====================
    private JTable tblThuoc;
    private DefaultTableModel mauBangThuoc;
    private JTextField txtNhaCungCap;
    private JPopupMenu popupNhaCungCap;
    private JPanel pnlNoiDungNCC;
    private JLabel lblTenNguoiDung;
    private JTextField txtMaPhieuNhap;
    private JTextField txtThoiGianLapPhieu;
    private JTextField txtTongTienThuoc;
    private JTextField txtThueVAT;
    private JTextField txtChietKhau;
    private JTextField txtTongTien;
    private JComboBox<String> cboPhuongThucThanhToan;
    private JTextField txtTienDaThanhToan;
    private JLabel lblTienConLai;
    private JCheckBox chkInPhieuNhap;
    private JTextArea txaGhiChu;
    private JButton btnTimKiemIcon;
    private JTextField txtTimKiem;
    private JButton btnScan;
    private JPopupMenu popupKetQua;
    private JPanel pnlNoiDungKetQua;
    private NutTuyChinh btnXoaThuoc;
    private NutTuyChinh btnNhapThuoc;
    
    private TaoPhieuNhapThuocController controller;

    // ==================== CONSTRUCTOR ====================
    public TaoPhieuNhapThuocForm() {
        khoiTao();
        controller = new TaoPhieuNhapThuocController(this);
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
        pnlTimKiemWrapper.setPreferredSize(new Dimension(800, 35));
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

        // Nút scan
        btnScan = new JButton();
        ImageIcon iconScan = TaiIconSVG.taiIconSVG("/icons/quet_ma.svg", 18, 18, MauGiaoDien.MAU_CHU_CHINH);
        if (iconScan != null) btnScan.setIcon(iconScan);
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
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        popupKetQua.setFocusable(false);
    }

    private JPanel taoItemKetQuaTimKiem(Thuoc thuoc) {
        JPanel pnlItem = new JPanel(new BorderLayout(10, 0));
        pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlItem.setPreferredSize(new Dimension(430, 50));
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
        ImageIcon iconThuoc = TaiIconSVG.taiIconSVG("/icons/thuoc.svg", 30, 30, MauGiaoDien.MAU_CHU_CHINH);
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

        JLabel lblGiaNhap = new JLabel(dinhDangTien(thuoc.getGiaNhap()) + " đ");
        lblGiaNhap.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblGiaNhap.setForeground(new Color(0, 150, 0));

        pnlDong1.add(lblTenThuoc, BorderLayout.WEST);
        pnlDong1.add(lblGiaNhap, BorderLayout.EAST);

        // Dòng 2: Mã, ĐVT, Tồn kho
        JPanel pnlDong2 = new JPanel(new BorderLayout(10, 0));
        pnlDong2.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlDong2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        JLabel lblMaThuoc = new JLabel("Mã: " + thuoc.getMa());
        lblMaThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblMaThuoc.setForeground(MauGiaoDien.MAU_CHU_PHU);

        String tenDVT = thuoc.getDonViTinh() != null ? 
            thuoc.getDonViTinh().getTenDonViTinh() : "N/A";

        JLabel lblDVT = new JLabel("ĐVT: " + tenDVT);
        lblDVT.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDVT.setForeground(MauGiaoDien.MAU_CHU_PHU);
        lblDVT.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblSoLuong = new JLabel("Tồn: " + thuoc.getSoLuong());
        lblSoLuong.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSoLuong.setForeground(thuoc.getSoLuong() > 0 ? MauGiaoDien.MAU_CHU_PHU : Color.RED);
        lblSoLuong.setHorizontalAlignment(SwingConstants.RIGHT);

        pnlDong2.add(lblMaThuoc, BorderLayout.WEST);
        pnlDong2.add(lblDVT, BorderLayout.CENTER);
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
            popupKetQua.show(btnTimKiemIcon, 0, txtTimKiem.getHeight());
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
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirmResult == JOptionPane.YES_OPTION) {
            // Thông báo cho controller về các hàng bị xóa
            if (controller != null) {
                controller.xoaDanhDauGiaCacHang(cacHangDaChon);
            }
            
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
        String[] tieuDe = {"#", "Mã thuốc", "Tên thuốc", "Số lô",
                           "Hạn sử dụng", "ĐVT", "SL", "Đơn giá", "Thành tiền"};
        
        mauBangThuoc = new DefaultTableModel(tieuDe, 0) {
            private static final long serialVersionUID = 1L;
            
            @Override
            public boolean isCellEditable(int hang, int cot) {
                return cot == 6 || cot == 7;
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
        
        int[] chieuRongCot = {40, 100, 246, 100, 100, 120, 70, 100, 100};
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
        
        // Cell renderer
        tblThuoc.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            
            @Override
            public Component getTableCellRendererComponent(JTable bang, Object gia,
                    boolean chon, boolean coTieuDiem, int hang, int cot) {
                Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
                
                if (cot == 6 || cot == 7 || cot == 8) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    ((JLabel) c).setHorizontalAlignment(cot == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
                }
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                
                if (chon) {
                    c.setBackground(MauGiaoDien.MAU_CHON);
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
            new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel pnlNoiDung = new JPanel();
        pnlNoiDung.setLayout(new BoxLayout(pnlNoiDung, BoxLayout.Y_AXIS));
        pnlNoiDung.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        pnlNoiDung.add(taoPanelNguoiDung());
        pnlNoiDung.add(Box.createVerticalStrut(10));

        pnlNoiDung.add(taoDongNhaCungCap());
        pnlNoiDung.add(Box.createVerticalStrut(5));
        pnlNoiDung.add(taoDongNhapLieu("Thời gian lập phiếu", false, false));
        pnlNoiDung.add(Box.createVerticalStrut(5));
        pnlNoiDung.add(taoDongNhapLieu("Mã phiếu nhập", false, false));
        pnlNoiDung.add(Box.createVerticalStrut(10));
        pnlNoiDung.add(taoSeparator());
        pnlNoiDung.add(Box.createVerticalStrut(10));

        themThongTinTien(pnlNoiDung, "Tổng tiền thuốc", "0", true);
        pnlNoiDung.add(Box.createVerticalStrut(5));
        themThongTinTien(pnlNoiDung, "Thuế VAT", "0", false);
        pnlNoiDung.add(Box.createVerticalStrut(5));
        themThongTinTien(pnlNoiDung, "Chiết khấu", "0", false);
        pnlNoiDung.add(Box.createVerticalStrut(5));
        themThongTinTien(pnlNoiDung, "Tiền cần trả", "0", true);
        pnlNoiDung.add(Box.createVerticalStrut(5));
        pnlNoiDung.add(taoDongNhapLieu("Phương thức thanh toán", false, true));
        pnlNoiDung.add(Box.createVerticalStrut(5));
        themThongTinTien(pnlNoiDung, "Tiền đã thanh toán", "0", false);
        pnlNoiDung.add(Box.createVerticalStrut(10));
        themThongTinTien(pnlNoiDung, "Tiền còn lại", "0", true);
        pnlNoiDung.add(Box.createVerticalStrut(10));
        pnlNoiDung.add(taoSeparator());
        pnlNoiDung.add(Box.createVerticalStrut(10));

        JPanel pnlChkWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlChkWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlChkWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        chkInPhieuNhap = new JCheckBox("In phiếu nhập");
        chkInPhieuNhap.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chkInPhieuNhap.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        chkInPhieuNhap.setFocusPainted(false);
        chkInPhieuNhap.setSelected(false);
        pnlChkWrapper.add(chkInPhieuNhap);
        pnlNoiDung.add(pnlChkWrapper);
        pnlNoiDung.add(Box.createVerticalStrut(5));

        pnlNoiDung.add(taoDongGhiChu());
        pnlNoiDung.add(Box.createVerticalStrut(10));

        btnNhapThuoc = new NutTuyChinh("Nhập thuốc", NutTuyChinh.LoaiNut.CHINH);
        btnNhapThuoc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnNhapThuoc.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        btnNhapThuoc.setAlignmentX(Component.CENTER_ALIGNMENT);
        pnlNoiDung.add(btnNhapThuoc);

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

        // Lấy tên từ SessionManager
        String tenNhanVien = QuanLyPhien.layTheBien().layTenNhanVien();
        
        lblTenNguoiDung = new JLabel(tenNhanVien); // ← SỬA DÒNG NÀY
        lblTenNguoiDung.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTenNguoiDung.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        lblTenNguoiDung.setBorder(new EmptyBorder(0, 10, 0, 0));
        pnl.add(lblTenNguoiDung);

        return pnl;
    }

    private JPanel taoDongNhaCungCap() {
        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        
        // Label
        JLabel lbl = new JLabel("Nhà cung cấp *");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // TextField
        txtNhaCungCap = new JTextField(PLACEHOLDER_NHA_CUNG_CAP);
        txtNhaCungCap.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtNhaCungCap.setForeground(new Color(150, 150, 150));
        txtNhaCungCap.setPreferredSize(new Dimension(Integer.MAX_VALUE, 30));
        txtNhaCungCap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        txtNhaCungCap.setMinimumSize(new Dimension(Integer.MAX_VALUE, 30));
        txtNhaCungCap.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtNhaCungCap.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        
        // Placeholder behavior
        txtNhaCungCap.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (txtNhaCungCap.getText().equals(PLACEHOLDER_NHA_CUNG_CAP)) {
                    txtNhaCungCap.setText("");
                    txtNhaCungCap.setForeground(MauGiaoDien.MAU_CHU_CHINH);
                }
            }
            
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (txtNhaCungCap.getText().trim().isEmpty()) {
                    txtNhaCungCap.setText(PLACEHOLDER_NHA_CUNG_CAP);
                    txtNhaCungCap.setForeground(new Color(150, 150, 150));
                }
            }
        });
        
        // Tạo popup kết quả
        taoPanelKetQuaNhaCungCap();
        
        pnl.add(lbl);
        pnl.add(Box.createVerticalStrut(5));
        pnl.add(txtNhaCungCap);
        
        return pnl;
    }
    
    private void taoPanelKetQuaNhaCungCap() {
        pnlNoiDungNCC = new JPanel();
        pnlNoiDungNCC.setLayout(new BoxLayout(pnlNoiDungNCC, BoxLayout.Y_AXIS));
        pnlNoiDungNCC.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        
        JScrollPane scrKetQua = new JScrollPane(pnlNoiDungNCC);
        scrKetQua.setBorder(null);
        scrKetQua.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrKetQua.setPreferredSize(new Dimension(360, 200));
        
        popupNhaCungCap = new JPopupMenu();
        popupNhaCungCap.setLayout(new BorderLayout());
        popupNhaCungCap.add(scrKetQua, BorderLayout.CENTER);
        popupNhaCungCap.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        popupNhaCungCap.setFocusable(false);
    }
    
    private JPanel taoItemKetQuaNhaCungCap(NhaCungCap ncc) {
        JPanel pnlItem = new JPanel(new BorderLayout(10, 0));
        pnlItem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlItem.setPreferredSize(new Dimension(340, 60));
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
                chonNhaCungCapTuKetQua(ncc);
            }
        });

        // Icon nhà cung cấp
        JPanel pnlAnh = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pnlAnh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlAnh.setPreferredSize(new Dimension(40, 40));

        JLabel lblAnh = new JLabel();
        ImageIcon iconNCC = TaiIconSVG.taiIconSVG("/icons/nha_cung_cap.svg", 30, 30, MauGiaoDien.MAU_CHU_CHINH);
        if (iconNCC != null) {
            lblAnh.setIcon(iconNCC);
        } else {
            lblAnh.setText("🏢");
            lblAnh.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        }
        pnlAnh.add(lblAnh);

        // Thông tin nhà cung cấp
        JPanel pnlThongTin = new JPanel();
        pnlThongTin.setLayout(new BoxLayout(pnlThongTin, BoxLayout.Y_AXIS));
        pnlThongTin.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        // Dòng 1: Tên nhà cung cấp
        JPanel pnlTenWrapper = new JPanel(new BorderLayout());
        pnlTenWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlTenWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        
        JLabel lblTenNCC = new JLabel(ncc.getTenNCC());
        lblTenNCC.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTenNCC.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        
        pnlTenWrapper.add(lblTenNCC, BorderLayout.WEST);

        // Dòng 2: Mã và SĐT
        JPanel pnlDong2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlDong2.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlDong2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        JLabel lblMaNCC = new JLabel("Mã: " + ncc.getMa());
        lblMaNCC.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblMaNCC.setForeground(MauGiaoDien.MAU_CHU_PHU);

        JLabel lblSDT = new JLabel("SĐT: " + ncc.getSdt());
        lblSDT.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSDT.setForeground(MauGiaoDien.MAU_CHU_PHU);

        pnlDong2.add(lblMaNCC);
        pnlDong2.add(Box.createHorizontalStrut(10));
        pnlDong2.add(lblSDT);

        pnlThongTin.add(pnlTenWrapper);
        pnlThongTin.add(Box.createVerticalStrut(3));
        pnlThongTin.add(pnlDong2);

        pnlItem.add(pnlAnh, BorderLayout.WEST);
        pnlItem.add(pnlThongTin, BorderLayout.CENTER);

        return pnlItem;
    }
    
    public void hienThiKetQuaNhaCungCap(List<NhaCungCap> danhSach) {
        pnlNoiDungNCC.removeAll();
        
        int width = txtNhaCungCap != null ? txtNhaCungCap.getWidth() : 360;
        
        if (danhSach == null || danhSach.isEmpty()) {
            JLabel lblKhongCoKetQua = new JLabel("Không tìm thấy nhà cung cấp phù hợp");
            lblKhongCoKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            lblKhongCoKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
            lblKhongCoKetQua.setHorizontalAlignment(SwingConstants.CENTER);
            lblKhongCoKetQua.setBorder(new EmptyBorder(15, 10, 15, 10));
            pnlNoiDungNCC.add(lblKhongCoKetQua);
            popupNhaCungCap.setPopupSize(width, 50);
        } else {
            int soLuongHienThi = Math.min(danhSach.size(), 5);
            for (int i = 0; i < soLuongHienThi; i++) {
                pnlNoiDungNCC.add(taoItemKetQuaNhaCungCap(danhSach.get(i)));
            }
            
            if (danhSach.size() > 5) {
                JLabel lblThemKetQua = new JLabel("+ " + (danhSach.size() - 5) + " kết quả khác...");
                lblThemKetQua.setFont(new Font("Segoe UI", Font.ITALIC, 11));
                lblThemKetQua.setForeground(MauGiaoDien.MAU_CHU_PHU);
                lblThemKetQua.setHorizontalAlignment(SwingConstants.CENTER);
                lblThemKetQua.setBorder(new EmptyBorder(8, 10, 8, 10));
                pnlNoiDungNCC.add(lblThemKetQua);
            }
            
            int chieuCao = Math.min(soLuongHienThi * 60 + (danhSach.size() > 5 ? 30 : 0), 300);
            popupNhaCungCap.setPopupSize(width, chieuCao);
        }
        
        pnlNoiDungNCC.revalidate();
        pnlNoiDungNCC.repaint();
        
        if (!popupNhaCungCap.isVisible()) {
            popupNhaCungCap.show(txtNhaCungCap, 0, txtNhaCungCap.getHeight());
        } else {
            popupNhaCungCap.pack();
        }
    }
    
    public void anKetQuaNhaCungCap() {
        if (popupNhaCungCap != null && popupNhaCungCap.isVisible()) {
            popupNhaCungCap.setVisible(false);
        }
        pnlNoiDungNCC.removeAll();
    }
    
    private void chonNhaCungCapTuKetQua(NhaCungCap ncc) {
        anKetQuaNhaCungCap();
        
        txtNhaCungCap.setText(ncc.getMa() + " - " + ncc.getTenNCC());
        txtNhaCungCap.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        
        // Lưu mã NCC để sử dụng khi lưu phiếu
        txtNhaCungCap.putClientProperty("maNCC", ncc.getMa());
    }
    
    public String layMaNhaCungCapDaChon() {
        if (txtNhaCungCap != null) {
            Object maNCC = txtNhaCungCap.getClientProperty("maNCC");
            return maNCC != null ? maNCC.toString() : null;
        }
        return null;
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
            
            if (nhan.equals("Phương thức thanh toán")) {
                cbo.addItem("Tiền mặt");
                cbo.addItem("Chuyển khoản");
                cbo.addItem("Thẻ");
                cboPhuongThucThanhToan = cbo;
            }
            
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
            } else if (nhan.equals("Mã phiếu nhập")) {
                txt.setText("PN000001");
                txtMaPhieuNhap = txt;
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

        boolean coTheChinhSua = nhan.equals("Chiết khấu") || 
                				nhan.equals("Tiền đã thanh toán");

        if (nhan.equals("Tiền còn lại")) {
            lblTienConLai = new JLabel(giaTri);
            lblTienConLai.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lblTienConLai.setForeground(new Color(220, 53, 69));
            lblTienConLai.setHorizontalAlignment(SwingConstants.RIGHT);
            pnl.add(lblNhan, BorderLayout.WEST);
            pnl.add(lblTienConLai, BorderLayout.CENTER);
            pnlCha.add(pnl);
            return;
        }

        JTextField txtGiaTri = new JTextField(giaTri);
        txtGiaTri.setFont(new Font("Segoe UI", dac ? Font.BOLD : Font.PLAIN, 14));
        txtGiaTri.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        txtGiaTri.setHorizontalAlignment(SwingConstants.RIGHT);
        txtGiaTri.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
        txtGiaTri.setEditable(coTheChinhSua);

        if (coTheChinhSua) {
            txtGiaTri.setBackground(MauGiaoDien.MAU_NEN_TRANG);
            txtGiaTri.setCaretColor(MauGiaoDien.MAU_CHU_CHINH);
        } else {
            txtGiaTri.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
        }

        if (nhan.equals("Tổng tiền thuốc")) {
            txtTongTienThuoc = txtGiaTri;
        } else if (nhan.equals("Thuế VAT")) {
            txtThueVAT = txtGiaTri;
        } else if (nhan.equals("Chiết khấu")) {
            txtChietKhau = txtGiaTri;
        } else if (nhan.equals("Tiền cần trả")) {
            txtTongTien = txtGiaTri;
        } else if (nhan.equals("Tiền đã thanh toán")) {
            txtTienDaThanhToan = txtGiaTri;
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

    private String dinhDangTien(double soTien) {
        DecimalFormat df = new DecimalFormat("#,###");
        return df.format(soTien);
    }

    // ==================== GETTERS ====================
    public JTable getBangThuoc() { return tblThuoc; }
    public DefaultTableModel getMauBangThuoc() { return mauBangThuoc; }
    public NutTuyChinh getBtnXoaThuoc() { return btnXoaThuoc; }
    public JTextField getTxtNhaCungCap() { return txtNhaCungCap; }
    public JLabel getLblTenNguoiDung() { return lblTenNguoiDung; }
    public JTextField getTxtMaPhieuNhap() { return txtMaPhieuNhap; }
    public JTextField getTxtThoiGianLapPhieu() { return txtThoiGianLapPhieu; }
    public JTextField getTxtTongTienThuoc() { return txtTongTienThuoc; }
    public JTextField getTxtThueVAT() { return txtThueVAT; }
    public JTextField getTxtChietKhau() { return txtChietKhau; }
    public JTextField getTxtTongTien() { return txtTongTien; }
    public JComboBox<String> getCboPhuongThucThanhToan() { return cboPhuongThucThanhToan; }
    public JTextField getTxtTienDaThanhToan() { return txtTienDaThanhToan; }
    public JLabel getLblTienConLai() { return lblTienConLai; }
    public JCheckBox getChkInPhieuNhap() { return chkInPhieuNhap; }
    public JTextArea getTxaGhiChu() { return txaGhiChu; }
    public JTextField getTxtTimKiem() { return txtTimKiem; }
    public JButton getBtnScan() { return btnScan; }
    public NutTuyChinh getBtnNhapThuoc() { return btnNhapThuoc; }
    public TaoPhieuNhapThuocController getController() { return controller; }

    // ==================== PUBLIC METHODS ====================
    public void xoaTatCaThuoc() {
        if (mauBangThuoc != null) {
            mauBangThuoc.setRowCount(0);
        }
    }

    public String layPhuongThucThanhToanDaChon() {
        if (cboPhuongThucThanhToan != null && cboPhuongThucThanhToan.getSelectedItem() != null) {
            return cboPhuongThucThanhToan.getSelectedItem().toString();
        }
        return "Tiền mặt";
    }

    public String layGhiChu() {
        if (txaGhiChu != null) {
            String ghiChu = txaGhiChu.getText();
            return ghiChu.equals(PLACEHOLDER_GHI_CHU) ? "" : ghiChu;
        }
        return "";
    }

    public boolean coInPhieuNhap() {
        return chkInPhieuNhap != null && chkInPhieuNhap.isSelected();
    }
}