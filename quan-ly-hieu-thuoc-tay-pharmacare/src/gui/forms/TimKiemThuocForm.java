package gui.forms;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import com.toedter.calendar.JDateChooser;

import controller.TimKiemThuocController;
import controller.TimKiemThuocController.ComboItem;
import utils.MauGiaoDien;
import utils.TaiIconSVG;

public class TimKiemThuocForm extends JPanel {
    private static final long serialVersionUID = 1L;

    // ==================== THANH CÔNG CỤ ====================
    private JTextField txtTimKiem;
    private JButton btnScan;
    private JButton btnXuatFile;
    private JPanel pnlGoiY;
    private JScrollPane scrGoiY;

    // ==================== BỘ LỌC ====================
    private JComboBox<ComboItem> cboNhomThuoc;
    private JComboBox<ComboItem> cboHangSX;
    private JDateChooser dcHanSuDung;
    private JTextField txtKhoangGiaTu;
    private JTextField txtKhoangGiaDen;
    private JComboBox<String> cboTrangThai;
    private JButton btnLoc;
    private JButton btnDong;
    private JButton btnBoLoc;
    private JPanel pnlBoLocContainer;
    private boolean boLocDangHienThi = false;

    // ==================== BẢNG KẾT QUẢ ====================
    private JTable tblThuoc;
    private DefaultTableModel mauBang;

    public TimKiemThuocForm() throws java.sql.SQLException {
        khoiTao();
        ganSuKienCapNhatHeaderCheckbox();
        new TimKiemThuocController(this);
    }

    private void ganSuKienCapNhatHeaderCheckbox() {
        if (tblThuoc != null && mauBang != null) {
            mauBang.addTableModelListener(e -> {
                if (e.getColumn() == 0) {
                    tblThuoc.getTableHeader().repaint();
                }
            });
        }
    }

    // ==================== KHỞI TẠO GIAO DIỆN ====================
    private void khoiTao() {
        setLayout(new BorderLayout());
        setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);

        JPanel pnlChinh = new JPanel(new BorderLayout(0, 20));
        pnlChinh.setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);
        pnlChinh.setBorder(new EmptyBorder(5, 5, 5, 5));

        JPanel pnlTop = new JPanel();
        pnlTop.setLayout(new BoxLayout(pnlTop, BoxLayout.Y_AXIS));
        pnlTop.setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);

        JPanel pnlThanhCongCu = taoPanelThanhCongCu();
        pnlTop.add(pnlThanhCongCu);

        pnlBoLocContainer = new JPanel(new BorderLayout());
        pnlBoLocContainer.setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);
        pnlBoLocContainer.add(Box.createVerticalStrut(15), BorderLayout.NORTH);
        JPanel pnlBoLoc = taoPanelBoLoc();
        pnlBoLocContainer.add(pnlBoLoc, BorderLayout.CENTER);
        pnlBoLocContainer.setVisible(false);
        pnlTop.add(pnlBoLocContainer);

        pnlChinh.add(pnlTop, BorderLayout.NORTH);

        JPanel pnlBang = taoPanelBang();
        pnlChinh.add(pnlBang, BorderLayout.CENTER);

        add(pnlChinh, BorderLayout.CENTER);
    }

    // ==================== THANH CÔNG CỤ ====================
    private JPanel taoPanelThanhCongCu() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);

        JPanel pnlTimKiemContainer = new JPanel();
        pnlTimKiemContainer.setLayout(null);
        pnlTimKiemContainer.setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);
        pnlTimKiemContainer.setPreferredSize(new Dimension(750, 42));

        JPanel pnlTimKiemWrapper = new JPanel(new BorderLayout());
        pnlTimKiemWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlTimKiemWrapper.setBounds(0, 0, 500, 42);
        pnlTimKiemWrapper.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));

        txtTimKiem = new JTextField();
        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtTimKiem.setBorder(new EmptyBorder(5, 15, 5, 5));
        txtTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        // màu chữ sẽ được controller set lại theo placeholder

        JLabel lblIconTim = new JLabel();
        ImageIcon iconTim = TaiIconSVG.taiIconSVG("/icons/tim_kiem.svg", 20, 20, new Color(150, 150, 150));
        if (iconTim != null) {
            lblIconTim.setIcon(iconTim);
        }
        lblIconTim.setBorder(new EmptyBorder(0, 10, 0, 10));

        btnScan = new JButton();
        ImageIcon iconScan = TaiIconSVG.taiIconSVG("/icons/quet_ma.svg", 18, 18, MauGiaoDien.MAU_CHU_CHINH);
        if (iconScan != null) {
            btnScan.setIcon(iconScan);
        }
        btnScan.setPreferredSize(new Dimension(40, 35));
        btnScan.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        btnScan.setBorder(null);
        btnScan.setFocusPainted(false);
        btnScan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnScan.setContentAreaFilled(false);

        pnlTimKiemWrapper.add(lblIconTim, BorderLayout.WEST);
        pnlTimKiemWrapper.add(txtTimKiem, BorderLayout.CENTER);

        pnlTimKiemContainer.add(pnlTimKiemWrapper);

        // Dropdown gợi ý
        pnlGoiY = new JPanel();
        pnlGoiY.setLayout(new BoxLayout(pnlGoiY, BoxLayout.Y_AXIS));
        pnlGoiY.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        scrGoiY = new JScrollPane(pnlGoiY);
        scrGoiY.setBounds(0, 43, 500, 0);
        scrGoiY.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 1, 1, MauGiaoDien.MAU_VIEN),
                new EmptyBorder(5, 0, 5, 0)));
        scrGoiY.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrGoiY.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrGoiY.setVisible(false);

        pnlTimKiemContainer.add(scrGoiY);

        txtTimKiem.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String tuKhoa = txtTimKiem.getText().trim();
                if (!tuKhoa.isEmpty()) {
                    hienThiGoiY(tuKhoa);
                } else {
                    anGoiY();
                }
            }
        });
        txtTimKiem.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                Timer timer = new Timer(200, evt -> anGoiY());
                timer.setRepeats(false);
                timer.start();
            }
        });

        // Cụm nút bên phải
        JPanel pnlCacNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlCacNut.setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);

        btnXuatFile = taoNutThanhCongCu("Xuất file", "/icons/xuat_file.svg");

        btnBoLoc = new JButton();
        ImageIcon iconBoLoc = TaiIconSVG.taiIconSVG("/icons/bo_loc.svg", 20, 20, MauGiaoDien.MAU_CHU_CHINH);
        if (iconBoLoc != null) {
            btnBoLoc.setIcon(iconBoLoc);
        }
        btnBoLoc.setPreferredSize(new Dimension(42, 42));
        btnBoLoc.setMinimumSize(new Dimension(42, 42));
        btnBoLoc.setMaximumSize(new Dimension(42, 42));
        btnBoLoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        btnBoLoc.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
        btnBoLoc.setFocusPainted(false);
        btnBoLoc.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBoLoc.addActionListener(e -> hienThiAnBoLoc());

        pnlCacNut.add(btnXuatFile);
        pnlCacNut.add(btnBoLoc);

        pnl.add(pnlTimKiemContainer, BorderLayout.WEST);
        pnl.add(pnlCacNut, BorderLayout.EAST);

        return pnl;
    }

    // ==================== PANEL BỘ LỌC ====================
    private JPanel taoPanelBoLoc() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
                new EmptyBorder(20, 20, 20, 20)));

        JPanel pnlTieuDe = new JPanel(new BorderLayout());
        pnlTieuDe.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JLabel lblTieuDe = new JLabel("Bộ lọc");
        lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTieuDe.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        lblTieuDe.setBorder(new EmptyBorder(0, 0, 15, 0));

        JSeparator separator = new JSeparator();
        separator.setForeground(MauGiaoDien.MAU_VIEN_NHE);

        JPanel pnlTieuDeWrapper = new JPanel(new BorderLayout());
        pnlTieuDeWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlTieuDeWrapper.add(lblTieuDe, BorderLayout.NORTH);
        pnlTieuDeWrapper.add(separator, BorderLayout.CENTER);

        pnlTieuDe.add(pnlTieuDeWrapper, BorderLayout.CENTER);

        JPanel pnlCacTruong = new JPanel(new GridLayout(1, 5, 15, 0));
        pnlCacTruong.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlCacTruong.setBorder(new EmptyBorder(20, 0, 15, 0));

        // Nhóm thuốc
        JPanel pnlNhomThuoc = taoPanelTruongLocDung("Nhóm thuốc");
        cboNhomThuoc = new JComboBox<>();
        cboNhomThuoc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboNhomThuoc.setPreferredSize(new Dimension(0, 35));
        cboNhomThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        cboNhomThuoc.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
        cboNhomThuoc.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlNhomThuoc.add(cboNhomThuoc);
        pnlCacTruong.add(pnlNhomThuoc);

        // Hãng SX
        JPanel pnlHangSX = taoPanelTruongLocDung("Hãng SX");
        cboHangSX = new JComboBox<>();
        cboHangSX.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboHangSX.setPreferredSize(new Dimension(0, 35));
        cboHangSX.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        cboHangSX.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
        cboHangSX.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlHangSX.add(cboHangSX);
        pnlCacTruong.add(pnlHangSX);

        // Hạn sử dụng
        JPanel pnlHanSuDung = taoPanelTruongLocDung("Hạn sử dụng");
        dcHanSuDung = new JDateChooser();
        dcHanSuDung.setDateFormatString("dd/MM/yyyy");
        dcHanSuDung.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dcHanSuDung.setPreferredSize(new Dimension(0, 35));
        dcHanSuDung.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        dcHanSuDung.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
        dcHanSuDung.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlHanSuDung.add(dcHanSuDung);
        pnlCacTruong.add(pnlHanSuDung);

        // Khoảng giá
        JPanel pnlKhoangGia = taoPanelTruongLocDung("Khoảng giá");
        JPanel pnlKhoangGiaInput = new JPanel(new GridLayout(1, 2, 8, 0));
        pnlKhoangGiaInput.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlKhoangGiaInput.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtKhoangGiaTu = taoTextFieldGia("1");
        txtKhoangGiaDen = taoTextFieldGia("10000000");

        pnlKhoangGiaInput.add(txtKhoangGiaTu);
        pnlKhoangGiaInput.add(txtKhoangGiaDen);
        pnlKhoangGia.add(pnlKhoangGiaInput);
        pnlCacTruong.add(pnlKhoangGia);

        // Trạng thái
        JPanel pnlTrangThai = taoPanelTruongLocDung("Trạng thái");
        cboTrangThai = new JComboBox<>(new String[]{"Tất cả", "Còn hạn", "Hết hạn", "Sắp hết hạn"});
        cboTrangThai.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboTrangThai.setPreferredSize(new Dimension(0, 35));
        cboTrangThai.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        cboTrangThai.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
        cboTrangThai.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlTrangThai.add(cboTrangThai);
        pnlCacTruong.add(pnlTrangThai);

        // Cụm nút dưới
        JPanel pnlNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlNut.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        btnLoc = new JButton("Lọc (F9)");
        btnLoc.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLoc.setBackground(MauGiaoDien.MAU_CHINH);
        btnLoc.setForeground(MauGiaoDien.MAU_NEN_TRANG);
        btnLoc.setPreferredSize(new Dimension(120, 35));
        btnLoc.setBorder(new EmptyBorder(6, 15, 6, 15));
        btnLoc.setFocusPainted(false);
        btnLoc.setCursor(new Cursor(Cursor.HAND_CURSOR));

        ImageIcon iconLoc = TaiIconSVG.taiIconSVG("/icons/bo_loc.svg", 16, 16, MauGiaoDien.MAU_NEN_TRANG);
        if (iconLoc != null) {
            btnLoc.setIcon(iconLoc);
            btnLoc.setIconTextGap(8);
        }

        btnDong = new JButton("Làm mới");
        btnDong.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnDong.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        btnDong.setForeground(new Color(108, 117, 125));
        btnDong.setPreferredSize(new Dimension(100, 35));
        btnDong.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(108, 117, 125), 1),
                new EmptyBorder(6, 15, 6, 15)));
        btnDong.setFocusPainted(false);
        btnDong.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Không add ActionListener ở đây, controller sẽ gắn logic reset + toggle

        pnlNut.add(btnLoc);
        pnlNut.add(btnDong);

        pnl.add(pnlTieuDe, BorderLayout.NORTH);
        pnl.add(pnlCacTruong, BorderLayout.CENTER);
        pnl.add(pnlNut, BorderLayout.SOUTH);

        return pnl;
    }

    private JPanel taoPanelTruongLocDung(String tieuDe) {
        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JLabel lbl = new JLabel(tieuDe);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 0, 8, 0));

        pnl.add(lbl);

        return pnl;
    }

    // TextField giá: placeholder = chuỗi số, giới hạn 1..10.000.000, KHÔNG format tiền
    private JTextField taoTextFieldGia(String placeholder) {
        JTextField txt = new JTextField(placeholder);
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txt.setForeground(new Color(150, 150, 150));
        txt.setHorizontalAlignment(JTextField.RIGHT);
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
                new EmptyBorder(6, 10, 6, 10)));
        txt.setAlignmentX(Component.LEFT_ALIGNMENT);

        ((javax.swing.text.AbstractDocument) txt.getDocument())
                .setDocumentFilter(new javax.swing.text.DocumentFilter() {
                    @Override
                    public void insertString(FilterBypass fb, int offset, String string,
                                             javax.swing.text.AttributeSet attr) throws javax.swing.text.BadLocationException {
                        if (string == null) return;

                        if (string.matches("\\d*")) {
                            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                            String newText = currentText.substring(0, offset) + string + currentText.substring(offset);

                            try {
                                if (newText.isEmpty()
                                        || Long.parseLong(newText.replaceAll("[^0-9]", "")) <= 10000000) {
                                    super.insertString(fb, offset, string, attr);
                                } else {
                                    Toolkit.getDefaultToolkit().beep();
                                }
                            } catch (NumberFormatException e) {
                                Toolkit.getDefaultToolkit().beep();
                            }
                        }
                    }

                    @Override
                    public void replace(FilterBypass fb, int offset, int length, String text,
                                        javax.swing.text.AttributeSet attrs) throws javax.swing.text.BadLocationException {
                        if (text == null) {
                            super.replace(fb, offset, length, text, attrs);
                            return;
                        }

                        if (text.matches("\\d*")) {
                            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                            String newText = currentText.substring(0, offset) + text
                                    + currentText.substring(offset + length);

                            try {
                                if (newText.isEmpty()
                                        || Long.parseLong(newText.replaceAll("[^0-9]", "")) <= 10000000) {
                                    super.replace(fb, offset, length, text, attrs);
                                } else {
                                    Toolkit.getDefaultToolkit().beep();
                                }
                            } catch (NumberFormatException e) {
                                Toolkit.getDefaultToolkit().beep();
                            }
                        }
                    }

                    @Override
                    public void remove(FilterBypass fb, int offset, int length)
                            throws javax.swing.text.BadLocationException {
                        super.remove(fb, offset, length);
                    }
                });

        txt.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txt.getText().equals(placeholder)) {
                    txt.setText("");
                    txt.setForeground(MauGiaoDien.MAU_CHU_CHINH);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                String text = txt.getText().trim();

                if (text.isEmpty()) {
                    txt.setText(placeholder);
                    txt.setForeground(new Color(150, 150, 150));
                    return;
                }

                try {
                    long gia = Long.parseLong(text.replaceAll("[^0-9]", ""));

                    if (gia < 1) {
                        JOptionPane.showMessageDialog(txt,
                                "Giá tối thiểu là 1đ",
                                "Lỗi nhập liệu",
                                JOptionPane.ERROR_MESSAGE);
                        txt.setText(placeholder);
                        txt.setForeground(new Color(150, 150, 150));
                    } else if (gia > 10000000) {
                        JOptionPane.showMessageDialog(txt,
                                "Giá tối đa là 10.000.000đ",
                                "Lỗi nhập liệu",
                                JOptionPane.ERROR_MESSAGE);
                        txt.setText(placeholder);
                        txt.setForeground(new Color(150, 150, 150));
                    } else {
                        txt.setText(String.valueOf(gia));
                        txt.setForeground(MauGiaoDien.MAU_CHU_CHINH);
                    }
                } catch (NumberFormatException ex) {
                    txt.setText(placeholder);
                    txt.setForeground(new Color(150, 150, 150));
                }
            }
        });

        return txt;
    }

    private void hienThiAnBoLoc() {
        boLocDangHienThi = !boLocDangHienThi;
        pnlBoLocContainer.setVisible(boLocDangHienThi);
        revalidate();
        repaint();
    }

    // ==================== GỢI Ý TÌM KIẾM DROPDOWN ====================
    private void hienThiGoiY(String tuKhoa) {
        pnlGoiY.removeAll();

        // demo dữ liệu
        String[][] duLieuGoiY = {
                {"Panadol Extra", "PRDET", "ĐVT: Hộp", "SL tồn: 4", "145.000"},
                {"Panadol Extra", "PRDET", "ĐVT: Hộp", "SL tồn: 4", "145.000"},
        };

        for (String[] item : duLieuGoiY) {
            JPanel pnlItem = taoPanelGoiYItem(item[0], item[1], item[2], item[3], item[4]);
            pnlGoiY.add(pnlItem);
        }

        int chieuCao = Math.min(duLieuGoiY.length * 75 + 10, 300);
        scrGoiY.setBounds(135, 43, 500, chieuCao);
        scrGoiY.setVisible(true);

        pnlGoiY.revalidate();
        pnlGoiY.repaint();
    }

    private void anGoiY() {
        scrGoiY.setVisible(false);
        scrGoiY.setBounds(135, 43, 500, 0);
    }

    private JPanel taoPanelGoiYItem(String tenThuoc, String ma, String donVi, String soLuong, String gia) {
        JPanel pnl = new JPanel(new BorderLayout(10, 0));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, MauGiaoDien.MAU_VIEN_NHE),
                new EmptyBorder(10, 15, 10, 15)));
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));
        pnl.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblIcon = new JLabel();
        ImageIcon iconAnh = TaiIconSVG.taiIconSVG("/icons/may_anh.svg", 38, 38, new Color(200, 200, 200));
        if (iconAnh != null) {
            lblIcon.setIcon(iconAnh);
        }
        lblIcon.setPreferredSize(new Dimension(50, 50));
        lblIcon.setBackground(new Color(250, 250, 250));
        lblIcon.setOpaque(true);
        lblIcon.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
        lblIcon.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel pnlThongTin = new JPanel();
        pnlThongTin.setLayout(new BoxLayout(pnlThongTin, BoxLayout.Y_AXIS));
        pnlThongTin.setBackground(MauGiaoDien.MAU_NEN_TRANG);

        JLabel lblTenThuoc = new JLabel(tenThuoc);
        lblTenThuoc.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTenThuoc.setForeground(new Color(71, 88, 255));
        lblTenThuoc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel pnlChiTiet = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlChiTiet.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlChiTiet.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblMa = new JLabel(ma);
        lblMa.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMa.setForeground(new Color(150, 150, 150));

        JLabel lblDonVi = new JLabel(donVi);
        lblDonVi.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDonVi.setForeground(new Color(150, 150, 150));

        JLabel lblSoLuong = new JLabel(soLuong);
        lblSoLuong.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSoLuong.setForeground(new Color(150, 150, 150));

        pnlChiTiet.add(lblMa);
        pnlChiTiet.add(lblDonVi);
        pnlChiTiet.add(lblSoLuong);

        pnlThongTin.add(lblTenThuoc);
        pnlThongTin.add(Box.createVerticalStrut(5));
        pnlThongTin.add(pnlChiTiet);

        JLabel lblGia = new JLabel(gia);
        lblGia.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblGia.setForeground(MauGiaoDien.MAU_CHU_CHINH);

        pnl.add(lblIcon, BorderLayout.WEST);
        pnl.add(pnlThongTin, BorderLayout.CENTER);
        pnl.add(lblGia, BorderLayout.EAST);

        pnl.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                pnl.setBackground(MauGiaoDien.MAU_CHON);
                pnlThongTin.setBackground(MauGiaoDien.MAU_CHON);
                pnlChiTiet.setBackground(MauGiaoDien.MAU_CHON);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
                pnlThongTin.setBackground(MauGiaoDien.MAU_NEN_TRANG);
                pnlChiTiet.setBackground(MauGiaoDien.MAU_NEN_TRANG);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                txtTimKiem.setText(tenThuoc);
                anGoiY();
            }
        });

        return pnl;
    }

    // ==================== BẢNG KẾT QUẢ ====================
    private JPanel taoPanelBang() {
        JPanel pnl = new JPanel(new BorderLayout(0, 15));
        pnl.setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);

        taoBang();

        JScrollPane scrTable = new JScrollPane(tblThuoc);
        scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
        scrTable.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);
        scrTable.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrTable.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        pnl.add(scrTable, BorderLayout.CENTER);

        return pnl;
    }

    private void taoBang() {
        String[] tieuDe = {
                "",              // 0 checkbox
                "Mã thuốc",      // 1
                "Nhóm thuốc",    // 2
                "Vị trí kệ",     // 3
                "Tên thuốc",     // 4
                "Hoạt chất",     // 5
                "Hàm lượng",     // 6
                "Dạng bào chế",  // 7
                "Quy cách đóng gói", // 8
                "Số ĐK",         // 9
                "Nhà SX",        // 10
                "Số lô",         // 11
                "Hạn sử dụng",   // 12
                "ĐVT",           // 13
                "Số lượng",      // 14
                "Giá nhập",      // 15
                "Giá bán"        // 16
        };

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
        tblThuoc.setRowHeight(60);
        tblThuoc.setShowGrid(true);
        tblThuoc.setGridColor(MauGiaoDien.MAU_LUOI);
        tblThuoc.setSelectionBackground(MauGiaoDien.MAU_CHON);
        tblThuoc.setSelectionForeground(Color.BLACK);
        tblThuoc.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        tblThuoc.getTableHeader().setReorderingAllowed(false);

        TableColumnModel mauCot = tblThuoc.getColumnModel();
        int[] chieuRongCot = {
                40,   // checkbox
                100,  // Mã thuốc
                160,  // Nhóm thuốc
                120,  // Vị trí kệ
                180,  // Tên thuốc
                220,  // Hoạt chất
                100,  // Hàm lượng
                120,  // Dạng bào chế
                150,  // Quy cách đóng gói
                110,  // Số ĐK
                200,  // Nhà SX
                100,  // Số lô
                110,  // Hạn sử dụng
                80,   // ĐVT
                80,   // Số lượng
                90,   // Giá nhập
                90    // Giá bán
        };

        for (int i = 0; i < tblThuoc.getColumnCount(); i++) {
            mauCot.getColumn(i).setPreferredWidth(chieuRongCot[i]);
            mauCot.getColumn(i).setMinWidth(chieuRongCot[i]);
            mauCot.getColumn(i).setMaxWidth(chieuRongCot[i]);
        }

        tblThuoc.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tblThuoc.setDefaultRenderer(Object.class, new KhoRenderBang());

        JTableHeader tbhHeader = tblThuoc.getTableHeader();
        tbhHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tbhHeader.setBackground(MauGiaoDien.MAU_CHINH);
        tbhHeader.setForeground(MauGiaoDien.MAU_NEN_TRANG);
        tbhHeader.setPreferredSize(new Dimension(tbhHeader.getPreferredSize().width, 45));
        tbhHeader.setOpaque(true);
        tbhHeader.setCursor(new Cursor(Cursor.HAND_CURSOR));

        tbhHeader.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable bang, Object gia, boolean chon, boolean coTieuDiem,
                                                           int hang, int cot) {
                if (cot == 0) {
                    JPanel pnl = new JPanel(new BorderLayout());
                    pnl.setBackground(MauGiaoDien.MAU_CHINH);
                    pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

                    JCheckBox chkHeader = new JCheckBox();
                    chkHeader.setBackground(MauGiaoDien.MAU_CHINH);
                    chkHeader.setFocusPainted(false);
                    chkHeader.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    chkHeader.setOpaque(false);

                    boolean tatCaDaChon = true;
                    DefaultTableModel model = (DefaultTableModel) bang.getModel();

                    if (model.getRowCount() == 0) {
                        tatCaDaChon = false;
                    } else {
                        for (int i = 0; i < model.getRowCount(); i++) {
                            Boolean checked = (Boolean) model.getValueAt(i, 0);
                            if (checked == null || !checked) {
                                tatCaDaChon = false;
                                break;
                            }
                        }
                    }

                    chkHeader.setSelected(tatCaDaChon);
                    pnl.add(chkHeader, BorderLayout.WEST);

                    return pnl;
                } else {
                    Component c = super.getTableCellRendererComponent(bang, gia, chon, coTieuDiem, hang, cot);
                    c.setBackground(MauGiaoDien.MAU_CHINH);
                    c.setForeground(MauGiaoDien.MAU_NEN_TRANG);
                    c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                    ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                    return c;
                }
            }
        });
    }
    
    private JButton taoNutThanhCongCu(String vanBan, String duongDanIcon) {
        JButton btn = new JButton(vanBan);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        btn.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
                new EmptyBorder(8, 15, 8, 15)));
        btn.setPreferredSize(new Dimension(130, 42));
        btn.setMinimumSize(new Dimension(130, 42));
        btn.setMaximumSize(new Dimension(130, 42));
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

    // ==================== RENDERER Ô BẢNG ====================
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
            pnl.setBackground(chon ? MauGiaoDien.MAU_CHON : MauGiaoDien.MAU_NEN_TRANG);

            String vanBan = gia != null ? gia.toString() : "";
            String vanBanHienThi = vanBan;

            if (!vanBan.isEmpty()) {
                int chieuRongCot = bang.getColumnModel().getColumn(cot).getWidth();
                int chieuRongCoDung = chieuRongCot - 20;
                FontMetrics fm = getFontMetrics(new Font("Segoe UI", Font.PLAIN, 13));

                String[] tuDung = vanBan.split("\\s+");
                StringBuilder dong1 = new StringBuilder();
                StringBuilder dong2 = new StringBuilder();
                StringBuilder dongHienTai = dong1;
                int soDong = 1;

                for (String tu : tuDung) {
                    String dongKiem = (dongHienTai.length() == 0) ? tu : (dongHienTai + " " + tu);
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
            lbl.setForeground(chon ? Color.BLACK : bang.getForeground());

            pnl.add(lbl, BorderLayout.CENTER);
            return pnl;
        }
    }

    // ================ GETTER / SUPPORT ================
    public JButton getBtnDong() {
        return btnDong;
    }

    public void toggleBoLoc() {
        boLocDangHienThi = !boLocDangHienThi;
        pnlBoLocContainer.setVisible(boLocDangHienThi);
        revalidate();
        repaint();
    }

    public JTextField getTxtTimKiem() {
        return txtTimKiem;
    }

    public JComboBox<ComboItem> getCboNhomThuoc() {
        return cboNhomThuoc;
    }

    public JComboBox<ComboItem> getCboHangSX() {
        return cboHangSX;
    }

    public JDateChooser getDateHanSuDung() {
        return dcHanSuDung;
    }

    public JTextField getTxtKhoangGiaTu() {
        return txtKhoangGiaTu;
    }

    public JTextField getTxtKhoangGiaDen() {
        return txtKhoangGiaDen;
    }

    public JComboBox<String> getCboTrangThai() {
        return cboTrangThai;
    }

    public JButton getBtnLoc() {
        return btnLoc;
    }

    public DefaultTableModel getModelBang() {
        return mauBang;
    }

    public JTable getTblThuoc() {
        return tblThuoc;
    }

    public JButton getBtnXuatFile() {
        return btnXuatFile;
    }
}
