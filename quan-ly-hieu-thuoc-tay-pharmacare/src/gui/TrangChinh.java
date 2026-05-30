package gui;

import gui.forms.*;
import entity.NhanVien;
import entity.TaiKhoan;
import utils.MauGiaoDien;
import utils.QuanLyPhanQuyen;
import utils.QuanLyPhien;
import utils.TaiIconSVG;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import dao.ThongBaoDAO;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.*;
import java.util.List;

public class TrangChinh extends JFrame implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String TEXT_CHAO_MUNG = "Chào mừng bạn đến với PharmaCare!";
    private static final String TEXT_DANG_XUAT = "Đăng xuất";
    private static final Dimension SIZE_SIDEBAR = new Dimension(100, 860);
    private static final Dimension SIZE_HEADER = new Dimension(1920, 60);
    private static final Dimension SIZE_MENU_ITEM = new Dimension(220, 78);
    private static final Dimension SIZE_MIN_WINDOW = new Dimension(1200, 700);

    private JPanel pnlSidebar;
    private JPanel pnlHeader;
    private JPanel pnlBody;
    private JLabel lblTieuDeBreadcrumb;
    private JButton btnTroGiup;
    private JButton btnThongBao;
    private JLabel lblNguoiDung;
    private JPopupMenu popupThongTinNguoiDung;
    private JPopupMenu popupTroGiup;
    private JPopupMenu popupThongBao;
    private JPanel btnDangChon = null;
    private JPopupMenu currentSubPopup = null;
    private TaiKhoan taiKhoanDangNhap;
    private Map<JPanel, Map<String, ImageIcon>> iconCache = new HashMap<>();
    private Map<String, List<String>> subItems = new HashMap<>();
    private ThongBaoDAO thongBaoDAO;

    public TrangChinh() {
        if (QuanLyPhien.layTheBien().daDangNhap()) {
            this.taiKhoanDangNhap = QuanLyPhien.layTheBien().layTaiKhoanDangNhap();
            khoiTaoGiaoDien();
            khoiTaoSubMenus();
            capNhatThongTinNguoiDung();
        } else {
            JOptionPane.showMessageDialog(null, "Vui lòng đăng nhập để sử dụng hệ thống!", 
                "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            SwingUtilities.invokeLater(() -> new DangNhap().setVisible(true));
        }
    }

    public TrangChinh(TaiKhoan taiKhoanDangNhap) {
        this.taiKhoanDangNhap = taiKhoanDangNhap;
        
        if (taiKhoanDangNhap != null) {
            QuanLyPhien.layTheBien().datTaiKhoanDangNhap(taiKhoanDangNhap);
        }

        khoiTaoGiaoDien();
        khoiTaoSubMenus();
        this.thongBaoDAO = new ThongBaoDAO();
        capNhatThongTinNguoiDung();
    }

    private void khoiTaoGiaoDien() {
        setIconImage(Toolkit.getDefaultToolkit().getImage(TrangChinh.class.getResource("/images/logo.png")));
        setTitle("Hệ thống quản lý nhà thuốc PharmaCare");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(SIZE_MIN_WINDOW);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());

        pnlHeader = taoHeader();
        getContentPane().add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlChinh = new JPanel(new BorderLayout());
        pnlSidebar = taoSidebar();
        pnlChinh.add(pnlSidebar, BorderLayout.WEST);
        pnlBody = taoBody();
        pnlChinh.add(pnlBody, BorderLayout.CENTER);

        getContentPane().add(pnlChinh, BorderLayout.CENTER);
        setVisible(true);
    }

    private void khoiTaoSubMenus() {
        subItems.put("Hóa đơn", Arrays.asList("Tìm kiếm hóa đơn", "Thống kê doanh thu"));
        subItems.put("Thuốc", Arrays.asList("Thêm thuốc", "Tìm kiếm thuốc", "Thống kê thuốc", 
            "Thêm nhóm thuốc", "Thêm đơn vị tính", "Thêm vị trí kệ"));
        subItems.put("Nhân viên", Arrays.asList("Thêm nhân viên", "Tìm kiếm nhân viên", "Tạo hóa đơn", 
            "Tạo phiếu hủy thuốc", "Tạo phiếu đặt trước", "Tạo phiếu đổi thuốc", "Tạo phiếu hoàn trả thuốc",
            "Tạo phiếu nhập thuốc", "Ghi nhận nợ nhà cung cấp", "Xem lịch sử hủy thuốc"));
        subItems.put("Khách hàng", Arrays.asList("Thêm khách hàng", "Tìm kiếm khách hàng", "Xem lịch sử mua thuốc"));
        subItems.put("Nhà cung cấp", Arrays.asList("Thêm nhà cung cấp", "Tìm kiếm nhà cung cấp"));
        subItems.put("Nhà sản xuất", Arrays.asList("Thêm nhà sản xuất", "Tìm kiếm nhà sản xuất"));
        subItems.put("Tài khoản", Arrays.asList("Thêm tài khoản"));
    }

    private void capNhatThongTinNguoiDung() {
        if (taiKhoanDangNhap != null && taiKhoanDangNhap.getNhanVien() != null) {
            String tenNhanVien = taiKhoanDangNhap.getNhanVien().getHoTen();
            if (lblNguoiDung != null) {
                lblNguoiDung.setText(tenNhanVien);
            }
        }
    }

    private JPanel taoHeader() {
        JPanel header = new JPanel();
        header.setPreferredSize(SIZE_HEADER);
        header.setBackground(MauGiaoDien.MAU_CHINH_DAM);
        header.setLayout(new BorderLayout(10, 0));
        header.add(taoHeaderPanelTrai(), BorderLayout.WEST);
        header.add(taoHeaderPanelPhai(), BorderLayout.EAST);
        return header;
    }

    private JPanel taoHeaderPanelTrai() {
        JPanel pnlTrai = new JPanel();
        pnlTrai.setLayout(new BoxLayout(pnlTrai, BoxLayout.X_AXIS));
        pnlTrai.setBorder(BorderFactory.createEmptyBorder(7, 0, 7, 0));
        pnlTrai.setOpaque(false);
        pnlTrai.add(Box.createHorizontalStrut(27));

        ImageIcon iconLogo = TaiIconSVG.taiIconSVG("/icons/logo.svg", 46, 46);
        if (iconLogo != null) {
            JLabel lblLogo = new JLabel(iconLogo);
            lblLogo.setAlignmentY(Component.CENTER_ALIGNMENT);
            pnlTrai.add(lblLogo);
        }

        pnlTrai.add(Box.createHorizontalStrut(27));

        lblTieuDeBreadcrumb = new JLabel(TEXT_CHAO_MUNG);
        lblTieuDeBreadcrumb.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTieuDeBreadcrumb.setForeground(Color.WHITE);
        lblTieuDeBreadcrumb.setAlignmentY(Component.CENTER_ALIGNMENT);
        pnlTrai.add(lblTieuDeBreadcrumb);

        return pnlTrai;
    }

    private JPanel taoHeaderPanelPhai() {
        JPanel pnlPhai = new JPanel();
        pnlPhai.setLayout(new BoxLayout(pnlPhai, BoxLayout.X_AXIS));
        pnlPhai.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
        pnlPhai.setOpaque(false);

        btnTroGiup = taoNutIconHeader("/icons/cau_hoi.svg", 28, 28, Color.WHITE);
        btnTroGiup.setAlignmentY(Component.CENTER_ALIGNMENT);
        btnTroGiup.addActionListener(e -> hienThiPopupTroGiup(btnTroGiup));
        pnlPhai.add(btnTroGiup);
        pnlPhai.add(Box.createHorizontalStrut(20));

        btnThongBao = taoNutIconHeader("/icons/thong_bao.svg", 28, 28, Color.WHITE);
        btnThongBao.setAlignmentY(Component.CENTER_ALIGNMENT);
        btnThongBao.addActionListener(e -> hienThiPopupThongBao(btnThongBao));
        pnlPhai.add(btnThongBao);
        pnlPhai.add(Box.createHorizontalStrut(20));

        JPanel pnlNguoiDung = taoPanelNguoiDungCoTheClick();
        pnlPhai.add(pnlNguoiDung);
        pnlPhai.add(Box.createHorizontalStrut(20));

        return pnlPhai;
    }

    private JButton taoNutIconHeader(String duongDanIcon, int rong, int cao, Color mau) {
        JButton btn = new JButton();
        ImageIcon icon = TaiIconSVG.taiIconSVG(duongDanIcon, rong, cao, mau);
        if (icon != null) {
            btn.setIcon(icon);
        }
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(30, 30));
        return btn;
    }

    private JPanel taoPanelNguoiDungCoTheClick() {
        String tenNguoiDung = QuanLyPhien.layTheBien().layTenNhanVien();
        if ("Chưa đăng nhập".equals(tenNguoiDung) && taiKhoanDangNhap != null) {
            tenNguoiDung = QuanLyPhien.layTheBien().layMaNhanVien();
        }

        JPanel pnlNguoiDung = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getBackground();
                if (bg != null && bg.getAlpha() > 0) {
                    g2d.setColor(bg);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }
                g2d.dispose();
                super.paintComponent(g);
            }
        };

        pnlNguoiDung.setOpaque(false);
        pnlNguoiDung.setBackground(new Color(0, 0, 0, 0));
        pnlNguoiDung.setAlignmentY(Component.CENTER_ALIGNMENT);
        pnlNguoiDung.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pnlNguoiDung.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        ImageIcon iconNguoiDung = TaiIconSVG.taiIconSVG("/icons/nguoi_dung.svg", 28, 28, Color.WHITE);
        if (iconNguoiDung != null) {
            pnlNguoiDung.add(new JLabel(iconNguoiDung));
        }

        lblNguoiDung = new JLabel(tenNguoiDung);
        lblNguoiDung.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblNguoiDung.setForeground(Color.WHITE);
        pnlNguoiDung.add(lblNguoiDung);

        JLabel lblArrow = new JLabel("▼");
        lblArrow.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblArrow.setForeground(new Color(255, 255, 255, 200));
        pnlNguoiDung.add(lblArrow);

        themHoverEffectChoNguoiDung(pnlNguoiDung);
        return pnlNguoiDung;
    }

    private void themHoverEffectChoNguoiDung(JPanel pnlNguoiDung) {
        final Color mauGoc = new Color(0, 0, 0, 0);
        final Color mauHoverEffect = new Color(255, 255, 255, 30);

        pnlNguoiDung.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                hienThiPopupThongTinNguoiDung(pnlNguoiDung);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                pnlNguoiDung.setBackground(mauHoverEffect);
                pnlNguoiDung.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                pnlNguoiDung.setBackground(mauGoc);
                pnlNguoiDung.repaint();
            }
        });
    }

    private JPanel taoSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(SIZE_SIDEBAR);
        sidebar.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, MauGiaoDien.MAU_VIEN));

        String vaiTro = (taiKhoanDangNhap != null) ? taiKhoanDangNhap.getVaiTro() : null;
        
        themMenuItemNeuCoQuyen(sidebar, "Hóa đơn", "/icons/hoa_don.svg", vaiTro);
        themMenuItemNeuCoQuyen(sidebar, "Thuốc", "/icons/thuoc.svg", vaiTro);
        themMenuItemNeuCoQuyen(sidebar, "Nhân viên", "/icons/nhan_vien.svg", vaiTro);
        themMenuItemNeuCoQuyen(sidebar, "Khách hàng", "/icons/khach_hang.svg", vaiTro);
        themMenuItemNeuCoQuyen(sidebar, "Nhà cung cấp", "/icons/nha_cung_cap.svg", vaiTro);
        themMenuItemNeuCoQuyen(sidebar, "Nhà sản xuất", "/icons/nha_san_xuat.svg", vaiTro);
        themMenuItemNeuCoQuyen(sidebar, "Tài khoản", "/icons/tai_khoan.svg", vaiTro);

        sidebar.add(Box.createVerticalGlue());
        themMenuItem(sidebar, TEXT_DANG_XUAT, "/icons/dang_xuat.svg", false);

        return sidebar;
    }
    
    private void themMenuItemNeuCoQuyen(JPanel sidebar, String tieuDe, String duongDanIcon, String vaiTro) {
        if (QuanLyPhanQuyen.kiemTraQuyenTruyCap(vaiTro, tieuDe)) {
            themMenuItem(sidebar, tieuDe, duongDanIcon, false);
        }
    }

    private void themMenuItem(JPanel sidebar, String tieuDe, String duongDanIcon, boolean daChon) {
        JPanel pnlItem = new JPanel();
        pnlItem.setLayout(new BoxLayout(pnlItem, BoxLayout.Y_AXIS));
        pnlItem.setMaximumSize(SIZE_MENU_ITEM);
        pnlItem.setMinimumSize(SIZE_MENU_ITEM);
        pnlItem.setPreferredSize(SIZE_MENU_ITEM);
        pnlItem.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlItem.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pnlItem.setBorder(new EmptyBorder(10, 0, 10, 0));
        pnlItem.setBackground(daChon ? MauGiaoDien.MAU_CHON : MauGiaoDien.MAU_NEN_TRANG);

        if (daChon) btnDangChon = pnlItem;

        pnlItem.add(Box.createVerticalGlue());

        ImageIcon iconDefault = TaiIconSVG.taiIconSVG(duongDanIcon, 38, 38, MauGiaoDien.MAU_CHU_PHU);
        ImageIcon iconSelected = TaiIconSVG.taiIconSVG(duongDanIcon, 38, 38, MauGiaoDien.MAU_CHINH_DAM);

        Map<String, ImageIcon> itemCache = new HashMap<>();
        itemCache.put("default", iconDefault);
        itemCache.put("selected", iconSelected);
        iconCache.put(pnlItem, itemCache);

        JLabel lblIcon = new JLabel();
        lblIcon.setIcon(daChon && iconSelected != null ? iconSelected : iconDefault);
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        pnlItem.add(lblIcon);
        pnlItem.add(Box.createVerticalStrut(4));

        JLabel lblTieuDe = new JLabel(tieuDe);
        lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTieuDe.setForeground(daChon ? MauGiaoDien.MAU_CHINH_DAM : MauGiaoDien.MAU_CHU_PHU);
        lblTieuDe.setAlignmentX(Component.CENTER_ALIGNMENT);
        pnlItem.add(lblTieuDe);
        pnlItem.add(Box.createVerticalGlue());

        themEventChoMenuItem(pnlItem, lblIcon, lblTieuDe, tieuDe);
        sidebar.add(pnlItem);
    }

    private void themEventChoMenuItem(JPanel pnlItem, JLabel lblIcon, JLabel lblTieuDe, String tieuDe) {
        pnlItem.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (pnlItem != btnDangChon) {
                    pnlItem.setBackground(MauGiaoDien.MAU_CHON);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                pnlItem.setBackground(pnlItem == btnDangChon ? MauGiaoDien.MAU_CHON : MauGiaoDien.MAU_NEN_TRANG);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                chonMenuItem(pnlItem, lblIcon, lblTieuDe, tieuDe);
            }
        });
    }

    private void chonMenuItem(JPanel pnlMoi, JLabel lblIconMoi, JLabel lblTieuDeMoi, String tieuDe) {
        if (TEXT_DANG_XUAT.equals(tieuDe)) {
            xuLyDangXuat();
            return;
        }

        if (btnDangChon != null && btnDangChon != pnlMoi) {
            capNhatTrangThaiMenuItem(btnDangChon, false);
        }

        if (btnDangChon != pnlMoi) {
            capNhatTrangThaiMenuItem(pnlMoi, true);
            lblIconMoi.setIcon(iconCache.get(pnlMoi).get("selected"));
            lblTieuDeMoi.setForeground(MauGiaoDien.MAU_CHINH_DAM);
        }

        btnDangChon = pnlMoi;

        if (subItems.containsKey(tieuDe)) {
            hienThiSubMenu(pnlMoi, tieuDe);
        }
    }

    private void capNhatTrangThaiMenuItem(JPanel pnlItem, boolean daChon) {
        pnlItem.setBackground(daChon ? MauGiaoDien.MAU_CHON : MauGiaoDien.MAU_NEN_TRANG);

        Map<String, ImageIcon> cache = iconCache.get(pnlItem);
        if (cache != null) {
            ImageIcon icon = cache.get(daChon ? "selected" : "default");
            if (icon != null) {
                ((JLabel) pnlItem.getComponent(1)).setIcon(icon);
            }
        }

        ((JLabel) pnlItem.getComponent(3)).setForeground(daChon ? MauGiaoDien.MAU_CHINH_DAM : MauGiaoDien.MAU_CHU_PHU);
    }

    private void hienThiSubMenu(JPanel pnlMoi, String tieuDe) {
        if (currentSubPopup != null && currentSubPopup.isVisible()) {
            currentSubPopup.setVisible(false);
        }

        JPanel subPnl = taoSubMenuPanel(tieuDe);
        JPopupMenu popup = new JPopupMenu();
        popup.add(subPnl);
        popup.setLightWeightPopupEnabled(false);
        SwingUtilities.invokeLater(() -> popup.show(pnlMoi, pnlMoi.getWidth(), 0));
        currentSubPopup = popup;
    }

    private JPanel taoSubMenuPanel(String menuChinh) {
        JPanel subPnl = new JPanel();
        subPnl.setLayout(new BoxLayout(subPnl, BoxLayout.Y_AXIS));
        subPnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        subPnl.setMaximumSize(new Dimension(220, Integer.MAX_VALUE));

        String vaiTro = (taiKhoanDangNhap != null) ? taiKhoanDangNhap.getVaiTro() : null;
        List<String> danhSachSubmenu = subItems.get(menuChinh);
        
        if (danhSachSubmenu == null) return subPnl;

        for (String subLabelText : danhSachSubmenu) {
            if (QuanLyPhanQuyen.kiemTraQuyenTruyCapSubmenu(vaiTro, subLabelText)) {
                JLabel subLbl = taoSubMenuItem(menuChinh, subLabelText);
                subPnl.add(subLbl);
            }
        }

        return subPnl;
    }

    private JLabel taoSubMenuItem(String menuChinh, String subLabelText) {
        JLabel subLbl = new JLabel(subLabelText);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subLbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        subLbl.setBorder(new EmptyBorder(10, 15, 10, 15));
        subLbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        subLbl.setOpaque(false);
        subLbl.setPreferredSize(new Dimension(220, 35));
        subLbl.setMinimumSize(new Dimension(220, 35));
        subLbl.setMaximumSize(new Dimension(220, 35));

        subLbl.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (currentSubPopup != null) currentSubPopup.setVisible(false);
                capNhatBreadcrumb(menuChinh, subLabelText);
                try {
                    xuLyChonSubMenu(subLabelText);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                subLbl.setForeground(MauGiaoDien.MAU_CHINH_DAM);
                subLbl.setBackground(MauGiaoDien.MAU_CHON);
                subLbl.setOpaque(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                subLbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
                subLbl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
                subLbl.setOpaque(false);
            }
        });

        return subLbl;
    }

    private JPanel taoBody() {
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(new Color(249, 250, 251));

        try {
            ImageIcon anhBia = new ImageIcon(getClass().getResource("/images/background.jpg"));
            Image img = anhBia.getImage();

            JLabel lblAnhBia = new JLabel() {
                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (img != null) {
                        g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                    }
                }
            };
            lblAnhBia.setOpaque(false);
            body.add(lblAnhBia, BorderLayout.CENTER);

        } catch (Exception e) {
            JLabel lblThongBao = new JLabel("Chào mừng đến với PharmaCare", SwingConstants.CENTER);
            lblThongBao.setFont(new Font("Segoe UI", Font.BOLD, 32));
            lblThongBao.setForeground(new Color(107, 114, 128));
            body.add(lblThongBao, BorderLayout.CENTER);
        }

        return body;
    }

    private void khoiTaoPopupThongTinNguoiDung() {
        if (popupThongTinNguoiDung == null) {
            popupThongTinNguoiDung = new JPopupMenu();
            popupThongTinNguoiDung.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0, 0, 0, 30), 1),
                    BorderFactory.createLineBorder(Color.WHITE, 2)
                )
            );
        }
    }

    private void hienThiPopupThongTinNguoiDung(JPanel pnlNguoiDung) {
        if (taiKhoanDangNhap == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin đăng nhập!", 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        NhanVien nv = taiKhoanDangNhap.getNhanVien();
        if (nv == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin nhân viên!", 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        khoiTaoPopupThongTinNguoiDung();
        popupThongTinNguoiDung.removeAll();

        JPanel panelThongTin = taoThanhPhanPopupThongTinNguoiDung(nv, taiKhoanDangNhap);
        popupThongTinNguoiDung.add(panelThongTin);
        popupThongTinNguoiDung.show(pnlNguoiDung, 0, pnlNguoiDung.getHeight() + 5);
    }

    private JPanel taoThanhPhanPopupThongTinNguoiDung(NhanVien nv, TaiKhoan tk) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(300, 320));
        panel.add(taoHeaderPopupNguoiDung());
        panel.add(taoThongTinPopupNguoiDung(nv, tk));
        return panel;
    }

    private JPanel taoHeaderPopupNguoiDung() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setPreferredSize(new Dimension(300, 55));
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        headerPanel.setBackground(new Color(102, 126, 234));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JPanel headerContent = new JPanel();
        headerContent.setLayout(new BoxLayout(headerContent, BoxLayout.Y_AXIS));
        headerContent.setOpaque(false);

        JLabel lblHeader = new JLabel("Thông tin tài khoản");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerContent.add(lblHeader);

        String vaiTro = (taiKhoanDangNhap != null) ? taiKhoanDangNhap.getVaiTro() : "Chưa xác định";
        JLabel lblSubHeader = new JLabel("Vai trò: " + vaiTro);
        lblSubHeader.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSubHeader.setForeground(new Color(255, 255, 255, 180));
        lblSubHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerContent.add(lblSubHeader);

        headerPanel.add(headerContent, BorderLayout.CENTER);
        return headerPanel;
    }

    private JPanel taoThongTinPopupNguoiDung(NhanVien nv, TaiKhoan tk) {
        JPanel thongTinPanel = new JPanel();
        thongTinPanel.setLayout(new BoxLayout(thongTinPanel, BoxLayout.Y_AXIS));
        thongTinPanel.setBackground(Color.WHITE);
        thongTinPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        thongTinPanel.add(taoHangThongTinHeader("Mã NV:", nv.getMa(), true));
        thongTinPanel.add(Box.createVerticalStrut(5));
        thongTinPanel.add(taoHangThongTinHeader("Họ tên:", nv.getHoTen(), false));
        thongTinPanel.add(Box.createVerticalStrut(5));
        thongTinPanel.add(taoHangThongTinHeader("SĐT:", nv.getSdt(), false));
        thongTinPanel.add(Box.createVerticalStrut(5));

        if (nv.getEmail() != null && !nv.getEmail().isEmpty()) {
            thongTinPanel.add(taoHangThongTinHeader("Email:", nv.getEmail(), false));
            thongTinPanel.add(Box.createVerticalStrut(10));
        }

        thongTinPanel.add(taoSeparator());
        thongTinPanel.add(Box.createVerticalStrut(5));

        thongTinPanel.add(taoHangThongTinHeader("Tài khoản:", tk.getTenNguoiDung(), false));
        thongTinPanel.add(Box.createVerticalStrut(5));
        thongTinPanel.add(taoHangThongTinHeader("Vai trò:", tk.getVaiTro(), false));
        thongTinPanel.add(Box.createVerticalStrut(5));

        thongTinPanel.add(taoSeparator());
        thongTinPanel.add(Box.createVerticalStrut(5));

        JButton btnDangXuat = taoNutDangXuatPopup();
        thongTinPanel.add(btnDangXuat);

        return thongTinPanel;
    }

    private JSeparator taoSeparator() {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new Color(230, 230, 230));
        return sep;
    }

    private JButton taoNutDangXuatPopup() {
        JButton btnDangXuat = new JButton("Đăng xuất");
        btnDangXuat.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnDangXuat.setForeground(Color.WHITE);
        btnDangXuat.setBackground(new Color(220, 53, 69));
        btnDangXuat.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnDangXuat.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDangXuat.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnDangXuat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnDangXuat.setFocusPainted(false);

        btnDangXuat.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnDangXuat.setBackground(new Color(200, 35, 51));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnDangXuat.setBackground(new Color(220, 53, 69));
            }
        });

        btnDangXuat.addActionListener(e -> {
            popupThongTinNguoiDung.setVisible(false);
            xuLyDangXuat();
        });

        return btnDangXuat;
    }

    private JPanel taoHangThongTinHeader(String label, String value, boolean lamNoi) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        panel.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));

        JLabel lblTen = new JLabel(label);
        lblTen.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTen.setForeground(new Color(70, 70, 70));
        lblTen.setPreferredSize(new Dimension(90, 22));
        lblTen.setMinimumSize(new Dimension(90, 22));
        lblTen.setMaximumSize(new Dimension(90, 22));
        panel.add(lblTen);

        JLabel lblGiaTri = new JLabel(value != null ? value : "");
        lblGiaTri.setFont(new Font("Segoe UI", lamNoi ? Font.BOLD : Font.PLAIN, 13));
        lblGiaTri.setForeground(lamNoi ? new Color(102, 126, 234) : new Color(100, 100, 100));
        panel.add(lblGiaTri);
        panel.add(Box.createHorizontalGlue());

        return panel;
    }

    private void hienThiPopupTroGiup(JButton btn) {
        if (popupTroGiup == null) {
            popupTroGiup = taoPopupTroGiup();
        }
        popupTroGiup.show(btn, -350, btn.getHeight() + 5);
    }

    private JPopupMenu taoPopupTroGiup() {
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 0, 0, 30), 1),
            BorderFactory.createLineBorder(Color.WHITE, 2)
        ));
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setPreferredSize(new Dimension(450, 550));
        
        JPanel headerPanel = taoHeaderPopup(
            "Trợ giúp nghiệp vụ",
            "Hướng dẫn nhanh về quy trình và quy định",
            MauGiaoDien.MAU_XANH_LA
        );
        headerPanel.setPreferredSize(new Dimension(450, 60));
        mainPanel.add(headerPanel);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        contentPanel.add(taoTieuDeMuc("QUY TRÌNH NGHIỆP VỤ CHÍNH"));
        contentPanel.add(Box.createVerticalStrut(12));
        
        contentPanel.add(taoMucTroGiup("1. Nhập thuốc từ nhà cung cấp", 
            new String[]{
                "• Kiểm tra số lô, hạn sử dụng (phải > 6 tháng)",
                "• Đối chiếu thực tế với chứng từ",
                "• Hệ thống tự động ghi nhận công nợ NCC"
            }
        ));
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(taoMucTroGiup("2. Bán thuốc", 
            new String[]{
                "• Thuốc kê đơn: Kiểm tra đơn theo TT 52/2017",
                "• Tích điểm tự động cho khách hàng thân thiết",
                "• Hướng dẫn cách dùng, bảo quản cho khách"
            }
        ));
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(taoMucTroGiup("3. Đổi trả thuốc", 
            new String[]{
                "• Thời hạn: Trong vòng 30 ngày kể từ ngày mua",
                "• Lỗi NSX: Đổi/trả miễn phí (biến màu, vỡ vụn, vón cục)",
                "• Điều kiện: Sản phẩm còn nguyên tem/niêm phong"
            }
        ));
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(taoMucTroGiup("4. Hủy thuốc hết hạn", 
            new String[]{
                "• Lập biên bản hủy theo quy định",
                "• Hệ thống tự động cập nhật tồn kho về 0"
            }
        ));
        
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(taoSeparator());
        contentPanel.add(Box.createVerticalStrut(15));
        
        contentPanel.add(taoTieuDeMuc("QUY ĐỊNH NHÀ THUỐC"));
        contentPanel.add(Box.createVerticalStrut(12));
        
        contentPanel.add(taoMucTroGiup("1. Vệ sinh hàng ngày (trước giờ làm)", 
            new String[]{
                "• Quét lau sàn, lau kính tủ thuốc (trên xuống, trong ra)",
                "• Lau sạch bề mặt: bàn, ghế, giá kệ",
                "• Sắp xếp thuốc ngăn nắp, lau sạch bao bì",
                "• Chuẩn bị trang phục: áo công tác, thẻ nhân viên"
            }
        ));
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(taoMucTroGiup("2. An toàn và chất lượng thuốc", 
            new String[]{
                "• Luôn kiểm tra hạn sử dụng trước khi bán",
                "• Từ chối bán thuốc kê đơn nếu: Đơn không hợp lệ,",
                "  nghi vấn sai sót, KH không đủ năng lực tiếp nhận",
                "• Hỏi tiền sử dị ứng và thuốc đang dùng",
                "• Giải thích rõ tác dụng phụ, cách bảo quản"
            }
        ));
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(taoMucTroGiup("3. Bảo mật và lưu trữ", 
            new String[]{
                "• Không chia sẻ tài khoản, đăng xuất khi rời máy",
                "• Bảo mật thông tin khách hàng",
                "• Kiểm tra kỹ trước khi lưu dữ liệu",
                "• Hóa đơn và chứng từ lưu trữ tối thiểu 5 năm"
            }
        ));
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(taoMucTroGiup("4. Tiêu chuẩn phục vụ khách hàng", 
            new String[]{
                "• Tư vấn chuyên nghiệp, tận tình",
                "• Không áp đặt, tôn trọng lựa chọn của khách",
                "• Ghi nhận lịch sử mua hàng để phục vụ tốt hơn",
                "• Khuyến khích khách liên hệ lại nếu có vấn đề"
            }
        ));
        
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(taoSeparator());
        contentPanel.add(Box.createVerticalStrut(12));
        
        JPanel contactPanel = new JPanel();
        contactPanel.setLayout(new BoxLayout(contactPanel, BoxLayout.Y_AXIS));
        contactPanel.setBackground(new Color(249, 250, 251));
        contactPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        contactPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblContact = new JLabel("Hỗ trợ kỹ thuật: 1900 xxxx (6:00-21:00)");
        lblContact.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblContact.setForeground(MauGiaoDien.MAU_CHU_PHU);
        contactPanel.add(lblContact);
        
        contentPanel.add(contactPanel);
        
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setPreferredSize(new Dimension(450, 495));
        
        mainPanel.add(scrollPane);
        popup.add(mainPanel);
        
        return popup;
    }
    
    private JPanel taoTieuDeMuc(String tieuDe) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        
        JLabel lblTieuDe = new JLabel(tieuDe);
        lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTieuDe.setForeground(MauGiaoDien.MAU_CHINH_DAM);
        panel.add(lblTieuDe);
        
        return panel;
    }

    private JPanel taoMucTroGiup(String tieuDe, String[] noiDung) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblTieuDe = new JLabel(tieuDe);
        lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTieuDe.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        lblTieuDe.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblTieuDe);
        panel.add(Box.createVerticalStrut(8));
        
        for (String dong : noiDung) {
            JLabel lblNoiDung = new JLabel("<html>" + dong + "</html>");
            lblNoiDung.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lblNoiDung.setForeground(MauGiaoDien.MAU_CHU_PHU);
            lblNoiDung.setAlignmentX(Component.LEFT_ALIGNMENT);
            lblNoiDung.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
            panel.add(lblNoiDung);
        }
        
        return panel;
    }

    private void hienThiPopupThongBao(JButton btn) {
        popupThongBao = taoPopupThongBao();
        popupThongBao.show(btn, -350, btn.getHeight() + 5);
    }

    private JPopupMenu taoPopupThongBao() {
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 0, 0, 30), 1),
            BorderFactory.createLineBorder(Color.WHITE, 2)
        ));
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setPreferredSize(new Dimension(400, 500));
        
        JPanel headerPanel = taoHeaderPopup(
            "Thông báo hệ thống",
            "Thông báo theo vai trò: " + ((taiKhoanDangNhap != null) ? taiKhoanDangNhap.getVaiTro() : "Chưa đăng nhập"),
            MauGiaoDien.MAU_CHINH
        );
        headerPanel.setPreferredSize(new Dimension(400, 60));
        mainPanel.add(headerPanel);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentPanel.add(taoTabThongBao());
        
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setPreferredSize(new Dimension(400, 445));
        
        mainPanel.add(scrollPane);
        popup.add(mainPanel);
        
        return popup;
    }

    private JPanel taoTabThongBao() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        
        String vaiTro = (taiKhoanDangNhap != null) ? taiKhoanDangNhap.getVaiTro() : null;
        boolean laQuanLy = "Nhân viên quản lý".equals(vaiTro);
        int tongThongBao = 0;
        
        try {
            int soThuocHetHan = thongBaoDAO.demThuocHetHan();
            int soThuocSapHetHan = thongBaoDAO.demThuocSapHetHan(90);
            int soPhieuDatTruoc = thongBaoDAO.demPhieuDatTruocDenHan();
            int soThuocTonThap = thongBaoDAO.demThuocTonKhoThap(20);
            
            if (laQuanLy && soThuocHetHan > 0) {
                tongThongBao++;
                panel.add(taoThongBaoItem(
                    "Thuốc đã hết hạn",
                    "Có " + soThuocHetHan + " loại thuốc đã hết hạn sử dụng",
                    "Cần tạo phiếu hủy ngay",
                    MauGiaoDien.MAU_DO,
                    () -> xuLyClickThongBao("Thuốc hết hạn")
                ));
                panel.add(Box.createVerticalStrut(5));
            }
            
            if (laQuanLy && soThuocSapHetHan > 0) {
                tongThongBao++;
                panel.add(taoThongBaoItem(
                    "Thuốc sắp hết hạn",
                    "Có " + soThuocSapHetHan + " loại thuốc sẽ hết hạn trong 3 tháng",
                    "Kiểm tra và lên kế hoạch xử lý",
                    MauGiaoDien.MAU_VANG,
                    () -> xuLyClickThongBao("Thuốc sắp hết hạn")
                ));
                panel.add(Box.createVerticalStrut(5));
            }
            
            if (soPhieuDatTruoc > 0) {
                tongThongBao++;
                panel.add(taoThongBaoItem(
                    "Phiếu đặt trước",
                    "Có " + soPhieuDatTruoc + " phiếu đặt trước đến ngày nhận hàng",
                    "Chuẩn bị thuốc cho khách hàng",
                    new Color(13, 110, 253),
                    () -> xuLyClickThongBao("Phiếu đặt trước")
                ));
                panel.add(Box.createVerticalStrut(5));
            }
            
            if (soThuocTonThap > 0) {
                tongThongBao++;
                panel.add(taoThongBaoItem(
                    "Cảnh báo tồn kho",
                    "Có " + soThuocTonThap + " loại thuốc có lượng tồn kho thấp",
                    "Cần kiểm tra và nhập hàng",
                    MauGiaoDien.MAU_VANG,
                    () -> xuLyClickThongBao("Tồn kho thấp")
                ));
                panel.add(Box.createVerticalStrut(5));
            }
            
        } catch (Exception e) {
            System.err.println("Lỗi lấy dữ liệu thông báo: " + e.getMessage());
            e.printStackTrace();
            
            JLabel lblLoi = new JLabel("<html><center>Không thể tải thông báo<br>Vui lòng thử lại sau</center></html>");
            lblLoi.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            lblLoi.setForeground(MauGiaoDien.MAU_DO);
            lblLoi.setAlignmentX(Component.CENTER_ALIGNMENT);
            lblLoi.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            panel.add(lblLoi);
            
            return panel;
        }
        
        if (tongThongBao == 0) {
            panel.add(taoThongBaoTrong());
        }
        
        return panel;
    }

    private JPanel taoThongBaoItem(String tieuDe, String noiDung, String ghiChu, Color mauChu, Runnable action) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(10, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        panel.setMaximumSize(new Dimension(380, 90));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topPanel.setOpaque(false);
        
        JLabel lblTieuDe = new JLabel(tieuDe);
        lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTieuDe.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        topPanel.add(lblTieuDe);
        
        panel.add(topPanel, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        centerPanel.setPreferredSize(new Dimension(350, 60));
        
        JLabel lblNoiDung = new JLabel("<html><div style='width:320px'>" + noiDung + "</div></html>");
        lblNoiDung.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblNoiDung.setForeground(MauGiaoDien.MAU_CHU_PHU);
        lblNoiDung.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(lblNoiDung);
        
        centerPanel.add(Box.createVerticalStrut(5));
        
        JLabel lblGhiChu = new JLabel(ghiChu);
        lblGhiChu.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblGhiChu.setForeground(mauChu);
        lblGhiChu.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(lblGhiChu);
        
        panel.add(centerPanel, BorderLayout.CENTER);
        
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                panel.setBackground(new Color(249, 250, 251));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                panel.setBackground(Color.WHITE);
            }
            
            @Override
            public void mouseClicked(MouseEvent e) {
                if (action != null) {
                    popupThongBao.setVisible(false);
                    action.run();
                }
            }
        });
        
        return panel;
    }

    private JPanel taoThongBaoTrong() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(50, 20, 50, 20));
        
        JLabel lblIcon = new JLabel("✓");
        lblIcon.setFont(new Font("Segoe UI", Font.BOLD, 48));
        lblIcon.setForeground(MauGiaoDien.MAU_XANH_LA);
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblIcon);
        
        panel.add(Box.createVerticalStrut(15));
        
        JLabel lblText = new JLabel("Không có thông báo mới");
        lblText.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblText.setForeground(MauGiaoDien.MAU_CHU_PHU);
        lblText.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblText);
        
        panel.add(Box.createVerticalStrut(5));
        
        JLabel lblSub = new JLabel("Hệ thống đang hoạt động bình thường");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(MauGiaoDien.MAU_CHU_PHU);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblSub);
        
        return panel;
    }

    private void xuLyClickThongBao(String loaiThongBao) {
        String vaiTro = (taiKhoanDangNhap != null) ? taiKhoanDangNhap.getVaiTro() : null;
        boolean laQuanLy = "Nhân viên quản lý".equals(vaiTro);
        
        try {
            switch (loaiThongBao) {
                case "Thuốc hết hạn":
                    if (!laQuanLy) {
                        JOptionPane.showMessageDialog(this,
                            "Chức năng này chỉ dành cho Nhân viên quản lý!",
                            "Không có quyền", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    
                    if (!kiemTraQuyenTruyCap("Tạo phiếu hủy thuốc")) return;
                    
                    capNhatBreadcrumb("Nhân viên", "Tạo phiếu hủy thuốc");
                    xuLyChonSubMenu("Tạo phiếu hủy thuốc");
                    
                    JOptionPane.showMessageDialog(this,
                        "Đang hiển thị form Tạo phiếu hủy thuốc.\nVui lòng chọn các thuốc đã hết hạn để hủy.",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    break;
                    
                case "Thuốc sắp hết hạn":
                    if (!laQuanLy) {
                        JOptionPane.showMessageDialog(this,
                            "Chức năng này chỉ dành cho Nhân viên quản lý!",
                            "Không có quyền", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    
                    if (!kiemTraQuyenTruyCap("Thống kê thuốc")) return;
                    
                    capNhatBreadcrumb("Thuốc", "Thống kê thuốc");
                    xuLyChonSubMenu("Thống kê thuốc");
                    
                    JOptionPane.showMessageDialog(this,
                        "Đang hiển thị Thống kê thuốc.\nVui lòng lọc theo hạn sử dụng để xem thuốc sắp hết hạn.",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    break;
                    
                case "Phiếu đặt trước":
                    if (!kiemTraQuyenTruyCap("Tạo phiếu đặt trước")) return;
                    
                    capNhatBreadcrumb("Nhân viên", "Tạo phiếu đặt trước");
                    xuLyChonSubMenu("Tạo phiếu đặt trước");
                    
                    JOptionPane.showMessageDialog(this,
                        "Đang hiển thị form Tạo phiếu đặt trước.\nVui lòng kiểm tra các phiếu đến hạn nhận hàng hôm nay.",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    break;
                    
                case "Tồn kho thấp":
                    if (!kiemTraQuyenTruyCap("Tìm kiếm thuốc")) return;
                    
                    capNhatBreadcrumb("Thuốc", "Tìm kiếm thuốc");
                    xuLyChonSubMenu("Tìm kiếm thuốc");
                    
                    JOptionPane.showMessageDialog(this,
                        "Đang hiển thị Tìm kiếm thuốc.\nVui lòng lọc theo số lượng tồn kho để xem thuốc sắp hết.",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    break;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Lỗi khi xử lý thông báo: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void capNhatBreadcrumb(String menuCha, String menuCon) {
        if (menuCon == null || menuCon.isEmpty()) {
            lblTieuDeBreadcrumb.setText(menuCha);
        } else {
            lblTieuDeBreadcrumb.setText(menuCha + " > " + menuCon);
        }
    }

    public void quayLaiTrangChu() {
        lblTieuDeBreadcrumb.setText(TEXT_CHAO_MUNG);

        if (btnDangChon != null) {
            capNhatTrangThaiMenuItem(btnDangChon, false);
            btnDangChon = null;
        }

        if (currentSubPopup != null && currentSubPopup.isVisible()) {
            currentSubPopup.setVisible(false);
            currentSubPopup = null;
        }

        pnlBody.removeAll();
        try {
            ImageIcon anhBia = new ImageIcon(getClass().getResource("/images/background.jpg"));
            Image img = anhBia.getImage();
            JLabel lblAnhBia = new JLabel() {
                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (img != null) {
                        g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                    }
                }
            };
            lblAnhBia.setOpaque(false);
            pnlBody.add(lblAnhBia, BorderLayout.CENTER);
        } catch (Exception e) {
            JLabel lblThongBao = new JLabel("Chào mừng đến với PharmaCare", SwingConstants.CENTER);
            lblThongBao.setFont(new Font("Segoe UI", Font.BOLD, 32));
            lblThongBao.setForeground(new Color(107, 114, 128));
            pnlBody.add(lblThongBao, BorderLayout.CENTER);
        }
        pnlBody.revalidate();
        pnlBody.repaint();
    }
    
    private boolean kiemTraQuyenTruyCap(String chucNang) {
        String vaiTro = (taiKhoanDangNhap != null) ? taiKhoanDangNhap.getVaiTro() : null;
        
        if (!QuanLyPhanQuyen.kiemTraQuyenTruyCapSubmenu(vaiTro, chucNang)) {
            JOptionPane.showMessageDialog(this,
                "Bạn không có quyền truy cập chức năng này!\nVui lòng liên hệ quản trị viên.",
                "Không có quyền truy cập",
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        return true;
    }

    private void xuLyChonSubMenu(String subLabelText) throws SQLException {
        if (!kiemTraQuyenTruyCap(subLabelText)) return;
        
        kiemTraPhien();

        switch (subLabelText) {
            case "Tìm kiếm hóa đơn":
                hienThiPanel(new TimKiemHoaDonForm());
                break;
            case "Thống kê doanh thu":
                hienThiPanel(new ThongKeDoanhThuForm());
                break;
            case "Thêm thuốc":
                hienThiPanel(new ThemThuocForm());
                break;
            case "Tìm kiếm thuốc":
                hienThiPanel(new TimKiemThuocForm());
                break;
            case "Thống kê thuốc":
                hienThiPanel(new ThongKeThuocForm());
                break;
            case "Thêm nhóm thuốc":
                hienThiPanel(new ThemNhomThuocForm());
                break;
            case "Thêm đơn vị tính":
                hienThiPanel(new ThemDonViTinhForm());
                break;
            case "Thêm vị trí kệ":
                hienThiPanel(new ThemViTriKeForm());
                break;
            case "Thêm nhân viên":
                hienThiPanel(new ThemNhanVienForm());
                break;
            case "Tìm kiếm nhân viên":
                hienThiPanel(new TimKiemNhanVienForm());
                break;
            case "Tạo hóa đơn":
                hienThiPanel(new TaoHoaDonForm());
                break;
            case "Tạo phiếu hủy thuốc":
                hienThiPanel(new TaoPhieuHuyThuocForm());
                break;
            case "Tạo phiếu đặt trước":
                hienThiPanel(new TaoPhieuDatTruocForm());
                break;
            case "Tạo phiếu đổi thuốc":
                hienThiPanel(new TaoPhieuDoiThuocForm());
                break;
            case "Tạo phiếu hoàn trả thuốc":
                hienThiPanel(new TaoPhieuHoanTraThuocForm());
                break;
            case "Tạo phiếu nhập thuốc":
                hienThiPanel(new TaoPhieuNhapThuocForm());
                break;
            case "Ghi nhận nợ nhà cung cấp":
                hienThiPanel(new GhiNhanNoNhaCungCapForm());
                break;
            case "Xem lịch sử hủy thuốc":
                hienThiPanel(new LichSuPhieuHuyForm());
                break;
            case "Thêm khách hàng":
                hienThiPanel(new ThemKhachHangForm());
                break;
            case "Tìm kiếm khách hàng":
                hienThiPanel(new TimKiemKhachHangForm());
                break;
            case "Xem lịch sử mua thuốc":
                hienThiPanel(new XemLSMuaThuocForm());
                break;
            case "Thêm nhà cung cấp":
                hienThiPanel(new ThemNhaCungCapForm(this));
                break;
            case "Tìm kiếm nhà cung cấp":
                hienThiPanel(new TimKiemNhaCungCapForm());
                break;
            case "Thêm nhà sản xuất":
                hienThiPanel(new ThemNhaSanXuatForm());
                break;
            case "Tìm kiếm nhà sản xuất":
                hienThiPanel(new TimKiemNhaSanXuatForm());
                break;
            case "Thêm tài khoản":
                hienThiPanel(new ThemTaiKhoanForm());
                break;
            default:
                JOptionPane.showMessageDialog(this,
                    "Chức năng chưa được triển khai!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);
                break;
        }
    }

    private JPanel taoHeaderPopup(String tieuDe, String moTa, Color mauNen) {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setPreferredSize(new Dimension(400, 55));
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        headerPanel.setBackground(mauNen);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        
        JPanel headerContent = new JPanel();
        headerContent.setLayout(new BoxLayout(headerContent, BoxLayout.Y_AXIS));
        headerContent.setOpaque(false);
        
        JLabel lblHeader = new JLabel(tieuDe);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerContent.add(lblHeader);
        
        JLabel lblSubHeader = new JLabel(moTa);
        lblSubHeader.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSubHeader.setForeground(new Color(255, 255, 255, 180));
        lblSubHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerContent.add(lblSubHeader);
        
        headerPanel.add(headerContent, BorderLayout.CENTER);
        return headerPanel;
    }

    private void kiemTraPhien() {
        if (QuanLyPhien.layTheBien().kiemTraPhienHetHan()) {
            JOptionPane.showMessageDialog(this, "Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại!", 
                "Hết phiên", JOptionPane.WARNING_MESSAGE);
            xuLyDangXuat();
        } else {
            QuanLyPhien.layTheBien().capNhatHoatDong();
        }
    }

    private void xuLyDangXuat() {
        int xacNhan = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn đăng xuất?", 
            "Xác nhận đăng xuất", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (xacNhan == JOptionPane.YES_OPTION) {
            this.taiKhoanDangNhap = null;
            QuanLyPhien.layTheBien().dangXuat();

            if (thongBaoDAO != null) {
                thongBaoDAO.dongKetNoi();
            }
            
            this.dispose();
            SwingUtilities.invokeLater(() -> new DangNhap().setVisible(true));
        }
    }

    public void hienThiPanel(JPanel panel) {
        pnlBody.removeAll();
        pnlBody.add(panel, BorderLayout.CENTER);
        pnlBody.revalidate();
        pnlBody.repaint();
    }

    public void setTaiKhoanDangNhap(TaiKhoan taiKhoan) {
        this.taiKhoanDangNhap = taiKhoan;

        if (taiKhoan != null) {
            QuanLyPhien.layTheBien().datTaiKhoanDangNhap(taiKhoan);
        }

        capNhatThongTinNguoiDung();
    }

    public TaiKhoan getTaiKhoanDangNhap() {
        if (QuanLyPhien.layTheBien().daDangNhap()) {
            return QuanLyPhien.layTheBien().layTaiKhoanDangNhap();
        }
        return this.taiKhoanDangNhap;
    }

    public JButton getBtnTroGiup() {
        return btnTroGiup;
    }

    public JButton getBtnThongBao() {
        return btnThongBao;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DangNhap().setVisible(true));
    }
}