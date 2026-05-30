package gui.forms;

import controller.TimKiemKhachHangController;
import utils.TaiIconSVG;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TimKiemKhachHangForm extends JPanel {

    private JTable bangKhachHang;
    private DefaultTableModel moHinhBangKH;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField txtTimKiem;
    private JButton btnXuatFile;

    private JCheckBox chkSelectAllHeader; // checkbox "chọn tất cả" ở header cột 0

    private TimKiemKhachHangController controller;

    public TimKiemKhachHangForm() {
        khoiTaoUI();
        controller = new TimKiemKhachHangController(this);
    }

    private void khoiTaoUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(249, 250, 251));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        setPreferredSize(new Dimension(1920, 1080));

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(new Color(249, 250, 251));

        root.add(taoThanhTimKiem());
        root.add(taoBangKhachHang());

        add(root, BorderLayout.CENTER);
    }

    // Thanh tìm kiếm / lọc
    private JPanel taoThanhTimKiem() {
        Color mauChon = new Color(80, 81, 219);
        Color mauHover = new Color(245, 247, 255);
        Color mauNen = Color.WHITE;
        Color mauVien = new Color(220, 220, 220);
        Color mauChuMacDinh = new Color(124, 129, 139);

        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(mauNen);
        pnl.setPreferredSize(new Dimension(1780, 70));
        pnl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(mauVien),
                new EmptyBorder(10, 20, 10, 20)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        left.setBackground(mauNen);

        JLabel lblIconSearch = new JLabel(TaiIconSVG.taiIconSVG(
                "/icons/tim_kiem.svg", 20, 20, mauChuMacDinh
        ));

        txtTimKiem = new JTextField("Nhập thông tin tìm kiếm...");
        txtTimKiem.setPreferredSize(new Dimension(380, 35));
        txtTimKiem.setForeground(Color.GRAY);
        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtTimKiem.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(mauVien),
                new EmptyBorder(5, 8, 5, 8)
        ));

        left.add(lblIconSearch);
        left.add(txtTimKiem);

        // Phải: nút Xuất file (đã bỏ btnXemLuoi)
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        right.setBackground(mauNen);

        btnXuatFile = taoNutSVG("Xuất file", "/icons/xuat_file.svg",
                mauNen, mauVien, mauHover, mauChon);
        
        // ✅ Thêm tooltip hướng dẫn
        btnXuatFile.setToolTipText("Xuất các khách hàng đã chọn ra file Excel");

        right.add(btnXuatFile);

        pnl.add(left, BorderLayout.WEST);
        pnl.add(right, BorderLayout.EAST);

        return pnl;
    }
    
    private JButton taoNutSVG(String text, String svgPath,
            Color mauNen, Color mauVien, Color mauHover, Color mauChon) {
        Color mauMacDinh = new Color(124, 129, 139);

        JButton btn = new JButton(text, TaiIconSVG.taiIconSVG(svgPath, 20, 20, mauMacDinh));

        btn.setPreferredSize(new Dimension(120, 35));
        btn.setBackground(mauNen);
        btn.setBorder(BorderFactory.createLineBorder(mauVien));
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(8);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(mauHover); }
            @Override public void mouseExited (java.awt.event.MouseEvent e) { btn.setBackground(mauNen); }
            @Override public void mousePressed(java.awt.event.MouseEvent e) { btn.setBackground(mauChon.darker()); }
            @Override public void mouseReleased(java.awt.event.MouseEvent e){ btn.setBackground(mauHover); }
        });
        
        return btn;
    }

    // Bảng khách hàng
    private JPanel taoBangKhachHang() {
        JPanel pnlBang = new JPanel(new BorderLayout());
        pnlBang.setBackground(Color.WHITE);
        pnlBang.setPreferredSize(new Dimension(1780, 650));
        pnlBang.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        String[] tieuDeCot = {
                "",                // 0 checkbox
                "Mã KH",           // 1
                "Tên khách hàng",  // 2
                "Giới tính",       // 3
                "Ngày tham gia",   // 4
                "Ngày sinh",       // 5
                "Số điện thoại",   // 6
                "Email",           // 7
                "Hạng",            // 8
                "Điểm tích lũy",   // 9
                "Địa chỉ",         //10
        };

        moHinhBangKH = new DefaultTableModel(tieuDeCot, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // chỉ tick ở cột 0
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class;
                return String.class;
            }
        };

        bangKhachHang = new JTable(moHinhBangKH);
        bangKhachHang.setRowHeight(50);
        bangKhachHang.setFont(new Font("Arial", Font.PLAIN, 13));
        bangKhachHang.setGridColor(new Color(230, 230, 230));
        bangKhachHang.setShowGrid(true);
        bangKhachHang.setIntercellSpacing(new Dimension(1, 1));
        bangKhachHang.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        sorter = new TableRowSorter<>(moHinhBangKH);
        bangKhachHang.setRowSorter(sorter);

        JTableHeader header = bangKhachHang.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(new Color(80, 81, 219));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 45));
        header.setReorderingAllowed(false);

        // set độ rộng từng cột
        int[] doRongCot = {
                50,   // 0 checkbox
                120,  // 1 mã KH
                220,  // 2 tên KH
                80,   // 3 giới tính
                130,  // 4 ngày tham gia
                130,  // 5 ngày sinh
                140,  // 6 sđt
                200,  // 7 email
                100,  // 8 hạng
                120,  // 9 điểm tích lũy
                400,  //10 địa chỉ
        };

        TableColumnModel colModel = bangKhachHang.getColumnModel();
        for (int i = 0; i < doRongCot.length; i++) {
            TableColumn col = colModel.getColumn(i);
            col.setPreferredWidth(doRongCot[i]);
            if (i == 0 ) {
                col.setMaxWidth(doRongCot[i]);
            }
        }

        // renderer căn giữa cho 1 số cột
        DefaultTableCellRenderer canGiua = new DefaultTableCellRenderer();
        canGiua.setHorizontalAlignment(JLabel.CENTER);

        colModel.getColumn(1).setCellRenderer(canGiua);  // Mã KH
        colModel.getColumn(3).setCellRenderer(canGiua);  // Giới tính
        colModel.getColumn(4).setCellRenderer(canGiua);  // Ngày tham gia
        colModel.getColumn(5).setCellRenderer(canGiua);  // Ngày sinh
        colModel.getColumn(6).setCellRenderer(canGiua);  // SĐT
        colModel.getColumn(8).setCellRenderer(canGiua);  // Hạng
        colModel.getColumn(9).setCellRenderer(canGiua);  // Điểm tích lũy


        // renderer padding + màu chọn
        DefaultTableCellRenderer cellRendererPadding = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column
                );
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                lbl.setOpaque(true);

                if (isSelected) {
                    lbl.setBackground(new Color(232, 240, 254));
                    lbl.setForeground(Color.BLACK);
                } else {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(Color.BLACK);
                }
                return lbl;
            }
        };

        // áp padding renderer cho tất cả cột text (1..11)
        for (int i = 1; i < colModel.getColumnCount(); i++) {
            colModel.getColumn(i).setCellRenderer(cellRendererPadding);
        }

        // ===== HEADER CHECKBOX ở cột 0 =====
        chkSelectAllHeader = new JCheckBox();
        chkSelectAllHeader.setHorizontalAlignment(SwingConstants.CENTER);
        chkSelectAllHeader.setOpaque(false);

        colModel.getColumn(0).setHeaderRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                JPanel panel = new JPanel(new GridBagLayout());
                panel.setOpaque(true);
                panel.setBackground(new Color(80, 81, 219));

                chkSelectAllHeader.setOpaque(false);
                chkSelectAllHeader.setForeground(Color.WHITE);

                panel.add(chkSelectAllHeader);
                return panel;
            }
        });

        // Header text renderer cho cột 1..11
        DefaultTableCellRenderer headerTextRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column
                );
                lbl.setBackground(new Color(80, 81, 219));
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Arial", Font.BOLD, 13));
                lbl.setHorizontalAlignment(JLabel.LEFT);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return lbl;
            }
        };
        for (int i = 1; i < colModel.getColumnCount(); i++) {
            colModel.getColumn(i).setHeaderRenderer(headerTextRenderer);
        }

        // màu when select row
        bangKhachHang.setSelectionBackground(new Color(232, 240, 254));
        bangKhachHang.setSelectionForeground(Color.BLACK);

        JScrollPane cuonBang = new JScrollPane(bangKhachHang);
        cuonBang.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        cuonBang.getViewport().setBackground(Color.WHITE);

        // ✅ BỎ PANEL PHÂN TRANG - chỉ hiển thị bảng
        pnlBang.add(cuonBang, BorderLayout.CENTER);

        // CLICK HEADER CỘT 0 => CHỌN / BỎ CHỌN TẤT CẢ
        JTableHeader headerTable = bangKhachHang.getTableHeader();
        headerTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int col = bangKhachHang.columnAtPoint(e.getPoint());
                if (col == 0) {
                    boolean hienTai = chkSelectAllHeader.isSelected();
                    boolean moi = !hienTai;
                    chkSelectAllHeader.setSelected(moi);

                    DefaultTableModel model = (DefaultTableModel) bangKhachHang.getModel();
                    for (int i = 0; i < model.getRowCount(); i++) {
                        model.setValueAt(moi, i, 0);
                    }

                    headerTable.repaint();
                }
            }
        });

        return pnlBang;
    }

    // ✅ THÊM METHOD LẤY DANH SÁCH DÒNG ĐƯỢC CHỌN
    /**
     * Lấy danh sách các dòng đã được tick checkbox
     * @return List chứa index của các dòng được chọn
     */
    public java.util.List<Integer> layDanhSachDongDuocChon() {
        java.util.List<Integer> danhSachDong = new java.util.ArrayList<>();
        
        for (int i = 0; i < moHinhBangKH.getRowCount(); i++) {
            Boolean isChecked = (Boolean) moHinhBangKH.getValueAt(i, 0);
            if (isChecked != null && isChecked) {
                danhSachDong.add(i);
            }
        }
        
        return danhSachDong;
    }

    // getters cho Controller
    public JTable getBangKhachHang() {
        return bangKhachHang;
    }

    public DefaultTableModel getMoHinhBangKH() {
        return moHinhBangKH;
    }

    public TableRowSorter<DefaultTableModel> getSorter() {
        return sorter;
    }

    public JTextField getTxtTimKiem() {
        return txtTimKiem;
    }
    
    public JCheckBox getChkSelectAllHeader() {
        return chkSelectAllHeader;
    }
    
    public JButton getBtnXuatFile() {
        return btnXuatFile;
    }
}