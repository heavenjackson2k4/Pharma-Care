package gui.forms;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.InputEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.toedter.calendar.JDateChooser;

import controller.ThemThuocController;
import db.KetNoiDataBase;
import entity.DonViTinh;
import entity.NhaSanXuat;
import entity.NhomThuoc;
import entity.ViTriKe;
import utils.MauGiaoDien;
import utils.TaiIconSVG;

public class ThemThuocForm extends JPanel {
    private static final long serialVersionUID = 1L;

    private JLabel lblAnhDaiDien;
    private JButton btnChonAnh;

    private JTextField txtMaThuoc, txtTenThuoc, txtHoatChat, txtSoDK;
    private JTextField txtDangBaoChe, txtQuyCachDongGoi, txtSoLo;
    private JTextField txtGiaNhap, txtGiaBan, txtSoLuong;
    private JTextField txtHamLuong;

    JComboBox<NhomThuoc> cboNhomThuoc;
    JComboBox<NhaSanXuat> cboNhaSX;
    JComboBox<DonViTinh> cboDonViTinh;
    private JComboBox<ViTriKe> cboViTriKe;

    private JButton btnXoa;
    private JButton btnCapNhat;
    private JButton btnLuuVaThemMoi;
    private JButton btnXoaTrang;
    private JButton btnKhoiPhuc;

    private JTextField txtTimKiem;
    private JButton btnNhapTuFile;
    private JButton btnXuatFile;
    private JButton btnXemLuoi;

    private JTable tblThuoc;
    private DefaultTableModel mauBang;
    private JDateChooser txtHanSuDung;
    private Connection ketNoi;
    private ThemThuocController controller;

    // ====== ẢNH THUỐC ======
    private byte[] anhThuoc;
    private ImageIcon iconAnhMacDinh;
    private String urlAnhThuoc;

    // Checkbox đầu cột
    private JCheckBox chkHeaderAll;

    public ThemThuocForm() {
        khoiTaoKetNoi();
        khoiTao();
        controller = new ThemThuocController(this);
        controller.khoiTaoDuLieu();
        controller.themPlaceholderTimKiem();
        ganSuKien();
    }

    private void khoiTaoKetNoi() {
        try {
            ketNoi = KetNoiDataBase.layTheHien().ketNoi();
            if (ketNoi != null) {
                System.out.println("Kết nối database thành công từ form!");
            } else {
                JOptionPane.showMessageDialog(this, "Không thể kết nối đến database!", "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi kết nối database: " + e.getMessage(), "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void khoiTao() {
        setLayout(new BorderLayout());
        setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JPanel pnlChinh = new JPanel(new BorderLayout());
        pnlChinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlChinh.setBorder(new EmptyBorder(5, 5, 5, 5));

        JPanel pnlNoiDungChinh = new JPanel(new BorderLayout(0, 20));
        pnlNoiDungChinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JPanel pnlForm = taoPanelForm();
        pnlNoiDungChinh.add(pnlForm, BorderLayout.NORTH);

        JPanel pnlBang = taoPanelBang();
        pnlNoiDungChinh.add(pnlBang, BorderLayout.CENTER);

        pnlChinh.add(pnlNoiDungChinh, BorderLayout.CENTER);

        add(pnlChinh, BorderLayout.CENTER);
    }

    private JPanel taoPanelForm() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
                new EmptyBorder(25, 25, 25, 25)));

        JPanel pnlNoiDung = new JPanel(new BorderLayout(30, 0));
        pnlNoiDung.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JPanel pnlAnh = taoPanelAnh();
        pnlNoiDung.add(pnlAnh, BorderLayout.WEST);

        JPanel pnlFormChinh = new JPanel(new BorderLayout());
        pnlFormChinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JPanel pnlCacTruong = taoPanelCacTruong();
        pnlFormChinh.add(pnlCacTruong, BorderLayout.CENTER);

        JPanel pnlCacNut = taoPanelCacNut();
        pnlFormChinh.add(pnlCacNut, BorderLayout.SOUTH);

        pnlNoiDung.add(pnlFormChinh, BorderLayout.CENTER);
        pnl.add(pnlNoiDung, BorderLayout.CENTER);

        return pnl;
    }

    private JPanel taoPanelAnh() {
        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setPreferredSize(new Dimension(180, 200));

        lblAnhDaiDien = new JLabel();
        lblAnhDaiDien.setPreferredSize(new Dimension(180, 160));
        lblAnhDaiDien.setMaximumSize(new Dimension(180, 160));
        lblAnhDaiDien.setBackground(new Color(250, 250, 250));
        lblAnhDaiDien.setOpaque(true);
        lblAnhDaiDien.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
        lblAnhDaiDien.setHorizontalAlignment(SwingConstants.CENTER);
        lblAnhDaiDien.setAlignmentX(Component.LEFT_ALIGNMENT);

        ImageIcon iconCamera = TaiIconSVG.taiIconSVG("/icons/may_anh.svg", 38, 38, new Color(200, 200, 200));
        iconAnhMacDinh = iconCamera;
        if (iconCamera != null) {
            lblAnhDaiDien.setIcon(iconCamera);
        }

        btnChonAnh = taoNutThanhCongCu("Chọn ảnh", null);
        btnChonAnh.setPreferredSize(new Dimension(180, 35));
        btnChonAnh.setMaximumSize(new Dimension(180, 35));
        btnChonAnh.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnl.add(lblAnhDaiDien);
        pnl.add(Box.createVerticalStrut(5));
        pnl.add(btnChonAnh);

        return pnl;
    }

    private JPanel taoPanelCacTruong() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Hàng 1 - Mã thuốc | Tên thuốc | Hoạt chất
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        pnl.add(taoLabel("Mã thuốc", 14, false), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        txtMaThuoc = taoTextField("", false);
        pnl.add(txtMaThuoc, gbc);

        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 15, 15, 10);
        pnl.add(taoLabel("Tên thuốc *", 14, true), gbc);

        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 15, 10);
        txtTenThuoc = taoTextField("", true);
        pnl.add(txtTenThuoc, gbc);

        gbc.gridx = 4;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 15, 15, 10);
        pnl.add(taoLabel("Hoạt chất *", 14, true), gbc);

        gbc.gridx = 5;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 15, 0);
        txtHoatChat = taoTextField("", true);
        pnl.add(txtHoatChat, gbc);

        // Hàng 2 - Dạng bào chế | Quy cách đóng gói | Số ĐK
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 0, 15, 10);
        pnl.add(taoLabel("Dạng bào chế *", 14, true), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        txtDangBaoChe = taoTextField("", true);
        pnl.add(txtDangBaoChe, gbc);

        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 15, 15, 10);
        pnl.add(taoLabel("Quy cách đóng gói *", 14, true), gbc);

        gbc.gridx = 3;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 15, 10);
        txtQuyCachDongGoi = taoTextField("", true);
        pnl.add(txtQuyCachDongGoi, gbc);

        gbc.gridx = 4;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 15, 15, 10);
        pnl.add(taoLabel("Số ĐK *", 14, true), gbc);

        gbc.gridx = 5;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 15, 0);
        txtSoDK = taoTextField("", true);
        pnl.add(txtSoDK, gbc);

        // Hàng 3 - Vị trí kệ | Nhà sản xuất | Số lô
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 0, 15, 10);
        pnl.add(taoLabel("Vị trí kệ", 14, false), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        cboViTriKe = taoComboBoxVTK();
        pnl.add(cboViTriKe, gbc);

        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 15, 15, 10);
        pnl.add(taoLabel("Nhà sản xuất *", 14, true), gbc);

        gbc.gridx = 3;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 15, 10);
        cboNhaSX = taoComboBoxNSX();
        pnl.add(cboNhaSX, gbc);

        gbc.gridx = 4;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 15, 15, 10);
        pnl.add(taoLabel("Số lô *", 14, true), gbc);

        gbc.gridx = 5;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 15, 0);
        txtSoLo = taoTextField("", true);
        pnl.add(txtSoLo, gbc);

        // Hàng 4 - Hạn sử dụng | Đơn vị tính | Nhóm thuốc
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 0, 15, 10);
        pnl.add(taoLabel("Hạn sử dụng *", 14, true), gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        txtHanSuDung = taoDateField();
        pnl.add(txtHanSuDung, gbc);

        gbc.gridx = 2;
        gbc.gridy = 3;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 15, 15, 10);
        pnl.add(taoLabel("Đơn vị tính *", 14, true), gbc);

        gbc.gridx = 3;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 15, 10);
        cboDonViTinh = taoComboBoxDVT();
        pnl.add(cboDonViTinh, gbc);

        gbc.gridx = 4;
        gbc.gridy = 3;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 15, 15, 10);
        pnl.add(taoLabel("Nhóm thuốc *", 14, true), gbc);

        gbc.gridx = 5;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 15, 0);
        cboNhomThuoc = taoComboBoxNT();
        pnl.add(cboNhomThuoc, gbc);

        // Hàng 5 - Số lượng | Giá nhập | Giá bán
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 0, 15, 10);
        pnl.add(taoLabel("Số lượng *", 14, true), gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 1.0;
        txtSoLuong = taoTextField("", true);
        pnl.add(txtSoLuong, gbc);

        gbc.gridx = 2;
        gbc.gridy = 4;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 15, 15, 10);
        pnl.add(taoLabel("Giá nhập *", 14, true), gbc);

        gbc.gridx = 3;
        gbc.gridy = 4;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 15, 10);
        txtGiaNhap = taoTextField("", true);
        pnl.add(txtGiaNhap, gbc);

        gbc.gridx = 4;
        gbc.gridy = 4;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 15, 15, 10);
        pnl.add(taoLabel("Giá bán *", 14, true), gbc);

        gbc.gridx = 5;
        gbc.gridy = 4;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 15, 0);
        txtGiaBan = taoTextField("", true);
        pnl.add(txtGiaBan, gbc);

        // Hàng 6 - Hàm lượng
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 0, 0, 10);
        pnl.add(taoLabel("Hàm lượng *", 14, true), gbc);

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.weightx = 1.0;
        txtHamLuong = taoTextField("", true);
        pnl.add(txtHamLuong, gbc);

        return pnl;
    }

    private JDateChooser taoDateField() {
        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("dd/MM/yyyy");
        dateChooser.setPreferredSize(new Dimension(0, 35));
        dateChooser.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
                new EmptyBorder(0, 8, 0, 0)));
        dateChooser.setBackground(Color.WHITE);

        JTextField txtDate = (JTextField) dateChooser.getDateEditor().getUiComponent();
        txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDate.setBorder(new EmptyBorder(6, 2, 6, 5));
        txtDate.setForeground(new Color(100, 100, 100));
        txtDate.setBackground(Color.WHITE);

        JButton btnCalendar = (JButton) dateChooser.getCalendarButton();
        btnCalendar.setPreferredSize(new Dimension(35, 35));
        btnCalendar.setBorder(null);
        btnCalendar.setBackground(Color.WHITE);
        btnCalendar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCalendar.setFocusPainted(false);

        return dateChooser;
    }

    private JPanel taoPanelCacNut() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setBorder(new EmptyBorder(20, 0, 0, 0));

        // Làm mới: viền xanh lam
        btnXoaTrang = taoNutVien("Làm mới (F5)", MauGiaoDien.MAU_XANH_LAM, "/icons/cap_nhat.svg");

        // Xóa: viền đỏ
        btnXoa = taoNutVien("Xóa (Del)", MauGiaoDien.MAU_DO, "/icons/xoa.svg");

        // Thêm mới: màu xanh lá giống form nhà cung cấp
        btnLuuVaThemMoi = taoNutMauDay("Thêm mới (Ctrl+N)", MauGiaoDien.MAU_XANH_LA, "/icons/them.svg");

        // Cập nhật: nút màu đầy, màu chính, icon giống nút Lưu (/icons/luu.svg)
        btnCapNhat = taoNutMauDay("Cập nhật (F9/Ctrl+S)", MauGiaoDien.MAU_CHINH, "/icons/luu.svg");

        // Khôi phục: viền màu chính (kiểu giống form nhà cung cấp)
        btnKhoiPhuc = taoNutVien("Khôi phục (Ctrl+R)", MauGiaoDien.MAU_CHINH, "/icons/khoi_phuc.svg");

        // Thứ tự: Làm mới, Xóa, Thêm, Cập nhật, Khôi phục
        pnl.add(btnXoaTrang);
        pnl.add(btnXoa);
        pnl.add(btnLuuVaThemMoi);
        pnl.add(btnCapNhat);
        pnl.add(btnKhoiPhuc);

        return pnl;
    }

    private JPanel taoPanelBang() {
        JPanel pnl = new JPanel(new BorderLayout(0, 15));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JPanel pnlThanhCongCu = taoPanelThanhCongCu();
        pnl.add(pnlThanhCongCu, BorderLayout.NORTH);

        taoBang();
        JScrollPane scrTable = new JScrollPane(tblThuoc);
        scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
        scrTable.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);

        pnl.add(scrTable, BorderLayout.CENTER);

        return pnl;
    }

    private JPanel taoPanelThanhCongCu() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JPanel pnlTimKiemWrapper = new JPanel(new BorderLayout());
        pnlTimKiemWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlTimKiemWrapper.setPreferredSize(new Dimension(450, 35));
        pnlTimKiemWrapper.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));

        txtTimKiem = new JTextField(40);
        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtTimKiem.setBorder(new EmptyBorder(5, 12, 5, 5));
        txtTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JButton btnTimKiemIcon = new JButton();
        ImageIcon iconTim = TaiIconSVG.taiIconSVG("/icons/tim_kiem.svg", 18, 18, new Color(150, 150, 150));
        if (iconTim != null) {
            btnTimKiemIcon.setIcon(iconTim);
        }
        btnTimKiemIcon.setPreferredSize(new Dimension(40, 35));
        btnTimKiemIcon.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        btnTimKiemIcon.setBorder(null);
        btnTimKiemIcon.setFocusPainted(false);
        btnTimKiemIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTimKiemIcon.setOpaque(false);
        btnTimKiemIcon.setContentAreaFilled(false);
        btnTimKiemIcon.setBorderPainted(false);

        pnlTimKiemWrapper.add(txtTimKiem, BorderLayout.CENTER);
        pnlTimKiemWrapper.add(btnTimKiemIcon, BorderLayout.EAST);

        pnlTimKiem.add(pnlTimKiemWrapper);

        JPanel pnlCacNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlCacNut.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        btnNhapTuFile = taoNutThanhCongCu("Nhập từ file", "/icons/nhap_file.svg");
        btnXuatFile = taoNutThanhCongCu("Xuất file", "/icons/xuat_file.svg");
        btnXemLuoi = taoNutThanhCongCu("Danh sách ẩn", "/icons/an.svg");

        pnlCacNut.add(btnNhapTuFile);
        pnlCacNut.add(btnXuatFile);
        pnlCacNut.add(btnXemLuoi);

        pnl.add(pnlTimKiem, BorderLayout.WEST);
        pnl.add(pnlCacNut, BorderLayout.EAST);

        return pnl;
    }

    private void taoBang() {
        String[] tieuDe = { "", "Mã thuốc", "Tên thuốc", "Nhóm thuốc", "Giá nhập", "Giá bán", "Nhà SX", "Số lô",
                "Hạn SD", "ĐVT", "Số lượng", "Vị trí kệ", "Trạng thái" };

        mauBang = new DefaultTableModel(tieuDe, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int hang, int cot) {
                return cot == 0;
            }

            @Override
            public Class<?> getColumnClass(int chiSo) {
                return chiSo == 0 ? Boolean.class : String.class;
            }
        };

        tblThuoc = new JTable(mauBang);
        tblThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblThuoc.setRowHeight(55);
        tblThuoc.setShowGrid(true);
        tblThuoc.setGridColor(MauGiaoDien.MAU_LUOI);
        tblThuoc.setSelectionBackground(MauGiaoDien.MAU_CHON);
        tblThuoc.setSelectionForeground(Color.BLACK);
        tblThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        tblThuoc.getTableHeader().setReorderingAllowed(false);

        TableColumnModel mauCot = tblThuoc.getColumnModel();

        int[] chieuRongCot = { 40, 100, 200, 150, 110, 110, 200, 100, 100, 80, 90, 95, 100 };

        for (int i = 0; i < tblThuoc.getColumnCount(); i++) {
            mauCot.getColumn(i).setPreferredWidth(chieuRongCot[i]);
            mauCot.getColumn(i).setMinWidth(chieuRongCot[i]);
            mauCot.getColumn(i).setMaxWidth(chieuRongCot[i]);
        }

        tblThuoc.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // Header checkbox
        chkHeaderAll = new JCheckBox();
        chkHeaderAll.setHorizontalAlignment(SwingConstants.CENTER);
        chkHeaderAll.setBackground(MauGiaoDien.MAU_CHINH);
        chkHeaderAll.setOpaque(true);

        chkHeaderAll.addActionListener(e -> {
            boolean selected = chkHeaderAll.isSelected();
            for (int i = 0; i < mauBang.getRowCount(); i++) {
                mauBang.setValueAt(selected, i, 0);
            }
        });

        mauCot.getColumn(0).setHeaderRenderer(new CheckBoxHeaderRenderer(chkHeaderAll));

        for (int i = 1; i < tblThuoc.getColumnCount(); i++) {
            mauCot.getColumn(i).setHeaderRenderer(new DefaultTableCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getTableCellRendererComponent(JTable bang, Object gia, boolean chon,
                        boolean coTieuDiem, int hang, int cot) {
                    Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
                    c.setBackground(MauGiaoDien.MAU_CHINH);
                    c.setForeground(MauGiaoDien.MAU_NEN_TRANG);
                    c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                    ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                    return c;
                }
            });
        }

        tblThuoc.setDefaultRenderer(Object.class, new KhoRenderBang());

        JTableHeader pheader = tblThuoc.getTableHeader();
        pheader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pheader.setBackground(MauGiaoDien.MAU_CHINH);
        pheader.setForeground(MauGiaoDien.MAU_NEN_TRANG);
        pheader.setPreferredSize(new Dimension(pheader.getPreferredSize().width, 45));
        pheader.setOpaque(true);

        pheader.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int column = pheader.columnAtPoint(e.getPoint());
                if (column == 0) {
                    chkHeaderAll.doClick();
                    pheader.repaint();
                }
            }
        });
    }

    private class CheckBoxHeaderRenderer implements javax.swing.table.TableCellRenderer {
        private JCheckBox checkBox;

        public CheckBoxHeaderRenderer(JCheckBox checkBox) {
            this.checkBox = checkBox;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBackground(MauGiaoDien.MAU_CHINH);
            panel.add(checkBox);
            return panel;
        }
    }

    private void ganSuKien() {
        btnChonAnh.addActionListener(e -> chonAnh());

        btnLuuVaThemMoi.addActionListener(e -> controller.xuLyLuuVaThemMoi());
        btnCapNhat.addActionListener(e -> controller.xuLyCapNhat());
        btnXoa.addActionListener(e -> controller.xuLyXoa());
        btnXuatFile.addActionListener(e -> controller.xuatExcelTuBang());
        btnNhapTuFile.addActionListener(e -> controller.nhapExcelThuoc());
        btnXoaTrang.addActionListener(e -> controller.xoaForm());
        btnKhoiPhuc.setEnabled(false);
        btnKhoiPhuc.addActionListener(e -> controller.xuLyKhoiPhuc());
        btnXemLuoi.addActionListener(e -> controller.xuLyChuyenDoiDanhSach());

        tblThuoc.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                controller.xuLyClickBang();
            }
        });

        // ================== PHÍM TẮT ==================

        // F9 / Ctrl+S: Cập nhật
        KeyStroke f9 = KeyStroke.getKeyStroke(KeyEvent.VK_F9, 0);
        KeyStroke ctrlS = KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK);
        InputMap imCapNhat = btnCapNhat.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap amCapNhat = btnCapNhat.getActionMap();
        imCapNhat.put(f9, "capNhatAction");
        imCapNhat.put(ctrlS, "capNhatAction");
        amCapNhat.put("capNhatAction", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                controller.xuLyCapNhat();
            }
        });

        // Ctrl+N: Thêm mới
        KeyStroke ctrlN = KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK);
        InputMap imThemMoi = btnLuuVaThemMoi.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap amThemMoi = btnLuuVaThemMoi.getActionMap();
        imThemMoi.put(ctrlN, "themMoiAction");
        amThemMoi.put("themMoiAction", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                controller.xuLyLuuVaThemMoi();
            }
        });

        // F5: Làm mới
        KeyStroke f5 = KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0);
        InputMap imLamMoi = btnXoaTrang.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap amLamMoi = btnXoaTrang.getActionMap();
        imLamMoi.put(f5, "lamMoiAction");
        amLamMoi.put("lamMoiAction", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                controller.xoaForm();
            }
        });

        // Delete: Xóa
        KeyStroke delete = KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0);
        InputMap imXoa = btnXoa.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap amXoa = btnXoa.getActionMap();
        imXoa.put(delete, "xoaAction");
        amXoa.put("xoaAction", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                controller.xuLyXoa();
            }
        });

        // Ctrl+H: Ẩn/hiện danh sách
        KeyStroke ctrlH = KeyStroke.getKeyStroke(KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK);
        InputMap imXemLuoi = btnXemLuoi.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap amXemLuoi = btnXemLuoi.getActionMap();
        imXemLuoi.put(ctrlH, "xemLuoiAction");
        amXemLuoi.put("xemLuoiAction", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                controller.xuLyChuyenDoiDanhSach();
            }
        });

        // Ctrl+R: Khôi phục
        KeyStroke ctrlR = KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK);
        InputMap imKhoiPhuc = btnKhoiPhuc.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap amKhoiPhuc = btnKhoiPhuc.getActionMap();
        imKhoiPhuc.put(ctrlR, "khoiPhucAction");
        amKhoiPhuc.put("khoiPhucAction", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                controller.xuLyKhoiPhuc();
            }
        });

        // Ctrl+F: Focus ô tìm kiếm
        KeyStroke ctrlF = KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK);
        InputMap imTimKiem = txtTimKiem.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap amTimKiem = txtTimKiem.getActionMap();
        imTimKiem.put(ctrlF, "focusSearch");
        amTimKiem.put("focusSearch", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                txtTimKiem.requestFocusInWindow();
                txtTimKiem.selectAll();
            }
        });

        // Ctrl+I: Nhập từ file
        KeyStroke ctrlI = KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK);
        InputMap imNhapFile = btnNhapTuFile.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap amNhapFile = btnNhapTuFile.getActionMap();
        imNhapFile.put(ctrlI, "nhapFileAction");
        amNhapFile.put("nhapFileAction", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                controller.nhapExcelThuoc();
            }
        });

        // Ctrl+E: Xuất file
        KeyStroke ctrlE = KeyStroke.getKeyStroke(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK);
        InputMap imXuatFile = btnXuatFile.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap amXuatFile = btnXuatFile.getActionMap();
        imXuatFile.put(ctrlE, "xuatFileAction");
        amXuatFile.put("xuatFileAction", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                controller.xuatExcelTuBang();
            }
        });
    }

    private void chonAnh() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn ảnh thuốc");
        chooser.setFileFilter(new FileNameExtensionFilter("Hình ảnh", "jpg", "jpeg", "png", "gif"));

        int kq = chooser.showOpenDialog(this);
        if (kq != JFileChooser.APPROVE_OPTION)
            return;

        File file = chooser.getSelectedFile();
        if (file == null || !file.exists()) {
            JOptionPane.showMessageDialog(this, "File ảnh không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Thư mục lưu ảnh cố định trong project
            File thuMuc = new File("images/thuoc");
            if (!thuMuc.exists()) {
                thuMuc.mkdirs();
            }

            // Lấy phần mở rộng file
            String tenGoc = file.getName();
            String ext = "";
            int dot = tenGoc.lastIndexOf('.');
            if (dot >= 0) {
                ext = tenGoc.substring(dot); // .jpg / .png ...
            }

            // Dùng mã thuốc hiện tại để đặt tên file → gắn kết 1-1
            String maThuoc = txtMaThuoc.getText().trim();
            if (maThuoc.isEmpty()) {
                maThuoc = "THUOC_" + System.currentTimeMillis();
            }
            String tenFileMoi = maThuoc + ext;

            File fileDich = new File(thuMuc, tenFileMoi);

            // Copy file người dùng chọn vào thư mục ứng dụng
            Files.copy(file.toPath(), fileDich.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            // Lưu đường dẫn tương đối để cất vào DB
            this.urlAnhThuoc = "images/thuoc/" + tenFileMoi;

            // Đọc bytes để hiển thị lên label
            byte[] data = Files.readAllBytes(fileDich.toPath());
            hienThiAnhTuBytes(data);

        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Không thể đọc / lưu file ảnh: " + ex.getMessage(), "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hienThiAnhTuBytes(byte[] duLieu) {
        if (duLieu == null || duLieu.length == 0) {
            anhThuoc = null;
            lblAnhDaiDien.setIcon(iconAnhMacDinh);
            return;
        }
        anhThuoc = duLieu;
        ImageIcon rawIcon = new ImageIcon(duLieu);
        Image img = rawIcon.getImage();
        int w = lblAnhDaiDien.getWidth() > 0 ? lblAnhDaiDien.getWidth() : 180;
        int h = lblAnhDaiDien.getHeight() > 0 ? lblAnhDaiDien.getHeight() : 160;
        Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
        lblAnhDaiDien.setIcon(new ImageIcon(scaled));
    }

    public void hienThiAnhThuoc(byte[] duLieu) {
        hienThiAnhTuBytes(duLieu);
    }

    public void hienThiAnhThuoc(String duongDan) {
        if (duongDan == null || duongDan.trim().isEmpty()) {
            this.urlAnhThuoc = null;
            hienThiAnhTuBytes(null);
            return;
        }
        this.urlAnhThuoc = duongDan;
        try {
            File f = new File(duongDan);
            if (f.exists()) {
                byte[] data = Files.readAllBytes(f.toPath());
                hienThiAnhTuBytes(data);
            } else {
                hienThiAnhTuBytes(null);
            }
        } catch (IOException e) {
            e.printStackTrace();
            hienThiAnhTuBytes(null);
        }
    }

    public byte[] getAnhThuoc() {
        return anhThuoc;
    }

    public String getUrlAnhThuoc() {
        return urlAnhThuoc;
    }

    public void setUrlAnhThuoc(String urlAnhThuoc) {
        this.urlAnhThuoc = urlAnhThuoc;
    }

    public DefaultTableModel getMauBang() {
        return mauBang;
    }

    public JTable getTblThuoc() {
        return tblThuoc;
    }

    public JTextField getTxtMaThuoc() {
        return txtMaThuoc;
    }

    public JTextField getTxtTenThuoc() {
        return txtTenThuoc;
    }

    public JTextField getTxtHoatChat() {
        return txtHoatChat;
    }

    public JTextField getTxtHamLuong() {
        return txtHamLuong;
    }

    public JTextField getTxtDangBaoChe() {
        return txtDangBaoChe;
    }

    public JTextField getTxtQuyCachDongGoi() {
        return txtQuyCachDongGoi;
    }

    public JTextField getTxtSoDK() {
        return txtSoDK;
    }

    public JTextField getTxtSoLo() {
        return txtSoLo;
    }

    public JDateChooser getTxtHanSuDung() {
        return txtHanSuDung;
    }

    public JTextField getTxtSoLuong() {
        return txtSoLuong;
    }

    public JTextField getTxtGiaNhap() {
        return txtGiaNhap;
    }

    public JTextField getTxtGiaBan() {
        return txtGiaBan;
    }

    public JTextField getTxtTimKiem() {
        return txtTimKiem;
    }

    public JComboBox<ViTriKe> getCboViTriKe() {
        return cboViTriKe;
    }

    public JComboBox<NhomThuoc> getCboNhomThuoc() {
        return cboNhomThuoc;
    }

    public JComboBox<NhaSanXuat> getCboNhaSX() {
        return cboNhaSX;
    }

    public JComboBox<DonViTinh> getCboDonViTinh() {
        return cboDonViTinh;
    }

    public JButton getBtnXoaTrang() {
        return btnXoaTrang;
    }

    public JButton getBtnXoa() {
        return btnXoa;
    }

    public JButton getBtnCapNhat() {
        return btnCapNhat;
    }

    public JButton getBtnLuuVaThemMoi() {
        return btnLuuVaThemMoi;
    }

    public JButton getBtnNhapTuFile() {
        return btnNhapTuFile;
    }

    public JButton getBtnXuatFile() {
        return btnXuatFile;
    }

    public JButton getBtnXemLuoi() {
        return btnXemLuoi;
    }

    public JButton getBtnKhoiPhuc() {
        return btnKhoiPhuc;
    }

    // Getter cho checkbox header để controller có thể reset
    public JCheckBox getChkHeaderAll() {
        return chkHeaderAll;
    }

    private JLabel taoLabel(String text, int coChu, boolean dac) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", dac ? Font.BOLD : Font.PLAIN, coChu));
        lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        lbl.setPreferredSize(new Dimension(130, 35));
        return lbl;
    }

    private JTextField taoTextField(String vanBan, boolean coTheChinhSua) {
        JTextField txt = new JTextField(vanBan);
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txt.setPreferredSize(new Dimension(0, 35));
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
                new EmptyBorder(6, 10, 6, 10)));
        txt.setEditable(coTheChinhSua);
        if (!coTheChinhSua) {
            txt.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
        }
        return txt;
    }

    private JComboBox<NhaSanXuat> taoComboBoxNSX() {
        JComboBox<NhaSanXuat> cbo = new JComboBox<>();
        cbo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbo.setPreferredSize(new Dimension(0, 35));
        cbo.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        cbo.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
        return cbo;
    }

    private JComboBox<DonViTinh> taoComboBoxDVT() {
        JComboBox<DonViTinh> cbo = new JComboBox<>();
        cbo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbo.setPreferredSize(new Dimension(0, 35));
        cbo.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        cbo.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
        return cbo;
    }

    private JComboBox<NhomThuoc> taoComboBoxNT() {
        JComboBox<NhomThuoc> cbo = new JComboBox<>();
        cbo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbo.setPreferredSize(new Dimension(0, 35));
        cbo.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        cbo.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
        return cbo;
    }

    private JComboBox<ViTriKe> taoComboBoxVTK() {
        JComboBox<ViTriKe> cbo = new JComboBox<>();
        cbo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbo.setPreferredSize(new Dimension(0, 35));
        cbo.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        cbo.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
        return cbo;
    }

    private JButton taoNutVien(String vanBan, Color mauVien, String duongDanIcon) {
        JButton btn = new JButton(vanBan);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        btn.setForeground(mauVien);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(mauVien, 1),
                new EmptyBorder(6, 15, 6, 15)));
        btn.setPreferredSize(new Dimension(190, 35));
        btn.setMinimumSize(new Dimension(190, 35));
        btn.setMaximumSize(new Dimension(230, 35));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);

        if (duongDanIcon != null) {
            ImageIcon icon = TaiIconSVG.taiIconSVG(duongDanIcon, 16, 16, mauVien);
            if (icon != null) {
                btn.setIcon(icon);
                btn.setIconTextGap(8);
            }
        }

        return btn;
    }

    private JButton taoNutMauDay(String vanBan, Color mauNen, String duongDanIcon) {
        JButton btn = new JButton(vanBan);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(mauNen);
        btn.setForeground(MauGiaoDien.MAU_NEN_TRANG);
        btn.setBorder(new EmptyBorder(6, 15, 6, 15));
        btn.setPreferredSize(new Dimension(230, 35));
        btn.setMinimumSize(new Dimension(230, 35));
        btn.setMaximumSize(new Dimension(240, 35));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);

        if (duongDanIcon != null) {
            ImageIcon icon = TaiIconSVG.taiIconSVG(duongDanIcon, 16, 16, MauGiaoDien.MAU_NEN_TRANG);
            if (icon != null) {
                btn.setIcon(icon);
                btn.setIconTextGap(8);
            }
        }

        return btn;
    }

    private JButton taoNutThanhCongCu(String vanBan, String duongDanIcon) {
        JButton btn = new JButton(vanBan);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        btn.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
                new EmptyBorder(6, 15, 6, 15)));
        btn.setPreferredSize(new Dimension(170, 35));
        btn.setMinimumSize(new Dimension(150, 35));
        btn.setMaximumSize(new Dimension(200, 35));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (duongDanIcon != null) {
            ImageIcon icon = TaiIconSVG.taiIconSVG(duongDanIcon, 16, 16, MauGiaoDien.MAU_CHU_CHINH);
            if (icon != null) {
                btn.setIcon(icon);
                btn.setIconTextGap(8);
            }
        }

        return btn;
    }

    private class KhoRenderBang extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable bang, Object gia, boolean chon, boolean coTieuDiem,
                int hang, int cot) {

            if (cot == 0) {
                return super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
            }

            JPanel pnl = new JPanel(new BorderLayout());
            pnl.setOpaque(true);
            pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            if (chon) {
                pnl.setBackground(MauGiaoDien.MAU_CHON);
            } else {
                pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
            }

            String vanBan = gia != null ? gia.toString() : "";
            String vanBanHienThi = vanBan;

            if (!vanBan.isEmpty()) {
                int chieuRongCot = bang.getColumnModel().getColumn(cot).getWidth();
                int chieuRongCoDung = chieuRongCot - 15;

                FontMetrics fm = getFontMetrics(new Font("Segoe UI", Font.PLAIN, 13));

                String[] tuDung = vanBan.split("\\s+");
                StringBuilder dong1 = new StringBuilder();
                StringBuilder dong2 = new StringBuilder();
                StringBuilder dongHienTai = dong1;
                int soDong = 1;

                for (String tu : tuDung) {
                    String dongKiem = dongHienTai.length() == 0 ? tu : dongHienTai + " " + tu;
                    int chieuRongDong = fm.stringWidth(dongKiem);

                    if (chieuRongDong <= chieuRongCoDung) {
                        if (dongHienTai.length() > 0) {
                            dongHienTai.append(" ");
                        }
                        dongHienTai.append(tu);
                    } else {
                        if (soDong == 1) {
                            soDong = 2;
                            dongHienTai = dong2;
                            dongHienTai.append(tu);
                        } else {
                            String dong2Str = dong2.toString();
                            while (fm.stringWidth(dong2Str + "...") > chieuRongCoDung && dong2Str.length() > 0) {
                                int viTriCuoi = dong2Str.lastIndexOf(' ');
                                if (viTriCuoi > 0) {
                                    dong2Str = dong2Str.substring(0, viTriCuoi);
                                } else {
                                    dong2Str = dong2Str.substring(0, Math.max(0, dong2Str.length() - 1));
                                }
                            }
                            vanBanHienThi = dong1.toString().trim() + "\n" + dong2Str.trim() + "...";
                            break;
                        }
                    }
                }

                if (soDong <= 2 && !vanBanHienThi.contains("...")) {
                    vanBanHienThi = dong1.toString().trim();
                    if (dong2.length() > 0) {
                        vanBanHienThi += "\n" + dong2.toString().trim();
                    }
                }
            }

            String htmlVanBan = vanBanHienThi.replace("\n", "<br>");
            JLabel lbl = new JLabel("<html>" + htmlVanBan + "</html>");
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lbl.setVerticalAlignment(SwingConstants.TOP);

            if (chon) {
                lbl.setForeground(Color.BLACK);
            } else {
                lbl.setForeground(bang.getForeground());
            }

            pnl.add(lbl, BorderLayout.CENTER);

            return pnl;
        }
    }
}
