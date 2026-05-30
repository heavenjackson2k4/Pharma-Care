package gui.forms;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import javax.swing.table.DefaultTableCellRenderer;
import controller.ThemNhaCungCapController;
import db.KetNoiDataBase;
import gui.TrangChinh;
import utils.TaiIconSVG;
import utils.MauGiaoDien;

public class ThemNhaCungCapForm extends JPanel {
    private static final long serialVersionUID = 1L;
    
    // ==================== COMPONENTS FORM ====================
    private JTextField txtMaNhaCungCap;
    private JTextField txtTenNhaCungCap;
    private JTextField txtSoDienThoai;
    private JTextField txtMaSoThue;
    private JTextField txtEmail;
    private JTextField txtDiaChiChiTiet;
    
    private JButton btnXoa;
    private JButton btnThemMoi;
    private JButton btnCapNhat;
    private JButton btnXoaTrang;
    private JButton btnKhoiPhuc;
    
    // ==================== COMPONENTS BẢNG ====================
    private JTextField txtTimKiem;
    private JButton btnNhapTuFile;
    private JButton btnXuatFile;
    private JButton btnXemDanhSachAn;
    private JTable tblNhaCungCap;
    private DefaultTableModel mauBang;
    private JCheckBox chkChonTatCaHeader;
    
    private Connection ketNoi;
    private ThemNhaCungCapController controller;
    private TrangChinh trangChinh;
    private boolean dangXemDanhSachAn = false;

    // ==================== CONSTRUCTOR ====================
    public ThemNhaCungCapForm() {
        khoiTao();
        khoiTaoKetNoi();
        controller = new ThemNhaCungCapController(this);
        ganSuKien();
        controller.taoMaTuDong();
        controller.taiDuLieuLenBang();
    }
    
    public ThemNhaCungCapForm(TrangChinh trangChinh) {
        this.trangChinh = trangChinh;
        khoiTao();
        khoiTaoKetNoi();
        controller = new ThemNhaCungCapController(this);
        ganSuKien();
        controller.taoMaTuDong();
        controller.taiDuLieuLenBang();
    }
    
    // ==================== GETTERS ====================
    public JTextField getTxtMaNhaCungCap() { return txtMaNhaCungCap; }
    public JTextField getTxtTenNhaCungCap() { return txtTenNhaCungCap; }
    public JTextField getTxtSoDienThoai() { return txtSoDienThoai; }
    public JTextField getTxtMaSoThue() { return txtMaSoThue; }
    public JTextField getTxtEmail() { return txtEmail; }
    public JTextField getTxtDiaChiChiTiet() { return txtDiaChiChiTiet; }
    public JButton getBtnCapNhat() { return btnCapNhat; }
    public JButton getBtnXoa() { return btnXoa; }
    public JTable getTblNhaCungCap() { return tblNhaCungCap; }
    public DefaultTableModel getMauBang() { return mauBang; }
    public JCheckBox getChkChonTatCaHeader() { return chkChonTatCaHeader; }
    public boolean isDangXemDanhSachAn() { return dangXemDanhSachAn; }
    
    // ==================== KHỞI TẠO ====================
    private void khoiTao() {
        setLayout(new BorderLayout());
        setBackground(MauGiaoDien.MAU_NEN_TRANG);
        
        JPanel pnlChinh = new JPanel(new BorderLayout());
        pnlChinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlChinh.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        JPanel pnlNoiDungChinh = new JPanel(new BorderLayout(0, 20));
        pnlNoiDungChinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlNoiDungChinh.add(taoPanelForm(), BorderLayout.NORTH);
        pnlNoiDungChinh.add(taoPanelBang(), BorderLayout.CENTER);
        
        pnlChinh.add(pnlNoiDungChinh, BorderLayout.CENTER);
        add(pnlChinh, BorderLayout.CENTER);
    }
    
    private void khoiTaoKetNoi() {
        try {
            ketNoi = KetNoiDataBase.layTheHien().ketNoi();
            if (ketNoi == null) {
                JOptionPane.showMessageDialog(this, 
                    "Không thể kết nối đến database!", 
                    "Lỗi", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Lỗi kết nối database: " + e.getMessage(), 
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ==================== GÁN SỰ KIỆN ====================
    private void ganSuKien() {
    	btnCapNhat.addActionListener(e -> {
    	    try {
    	        controller.xuLyCapNhat();
    	    } catch (SQLException ex) {
    	        ex.printStackTrace();
    	    }
    	});
        
        btnThemMoi.addActionListener(e -> {
            try {
            	controller.xuLyThemMoi();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });
        
        btnKhoiPhuc.setEnabled(false);
        capNhatTrangThaiNut(btnKhoiPhuc, false);
        btnKhoiPhuc.addActionListener(e -> controller.xuLyKhoiPhuc());
        
        btnXoa.addActionListener(e -> controller.xuLyXoa());
        btnXoaTrang.addActionListener(e -> controller.xoaForm());
        btnNhapTuFile.addActionListener(e -> controller.nhapExcelNhaCungCap());
        btnXuatFile.addActionListener(e -> controller.xuatExcelTuBang());
        btnXemDanhSachAn.addActionListener(e -> xuLyChuyenDoiDanhSach());
        
        // Tìm kiếm real-time
        txtTimKiem.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { timKiemRealTime(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { timKiemRealTime(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { timKiemRealTime(); }
            
            private void timKiemRealTime() {
                String tuKhoa = txtTimKiem.getText();
                if (dangXemDanhSachAn) {
                    controller.timKiemDanhSachDaXoa(tuKhoa);
                } else {
                    controller.timKiem(tuKhoa);
                }
            }
        });
        
        // Click vào bảng
        tblNhaCungCap.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int hang = tblNhaCungCap.getSelectedRow();
                if (hang >= 0) {
                    controller.xuLyClickBang();
                }
            }
        });
        
        // Sự kiện click vào header để chọn tất cả
        JTableHeader header = tblNhaCungCap.getTableHeader();
        header.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int col = tblNhaCungCap.columnAtPoint(e.getPoint());
                if (col == 0) {
                    boolean hienTai = chkChonTatCaHeader.isSelected();
                    boolean moi = !hienTai;
                    chkChonTatCaHeader.setSelected(moi);
                    
                    for (int i = 0; i < mauBang.getRowCount(); i++) {
                        mauBang.setValueAt(moi, i, 0);
                    }
                    header.repaint();
                }
            }
        });

        // Đồng bộ trạng thái checkbox header khi thay đổi checkbox dòng
        mauBang.addTableModelListener(new javax.swing.event.TableModelListener() {
            @Override
            public void tableChanged(javax.swing.event.TableModelEvent e) {
                if (e.getColumn() == 0 || e.getColumn() == javax.swing.event.TableModelEvent.ALL_COLUMNS) {
                    int rowCount = mauBang.getRowCount();
                    if (rowCount == 0) {
                        chkChonTatCaHeader.setSelected(false);
                        header.repaint();
                        return;
                    }
                    
                    boolean tatCaDaChon = true;
                    for (int i = 0; i < rowCount; i++) {
                        Object val = mauBang.getValueAt(i, 0);
                        boolean checked = (val instanceof Boolean) ? (Boolean) val : false;
                        if (!checked) {
                            tatCaDaChon = false;
                            break;
                        }
                    }
                    
                    chkChonTatCaHeader.setSelected(tatCaDaChon);
                    header.repaint();
                }
            }
        });
        
        // Thêm phím tắt cho các nút
        dangKyPhimTat();
    }
    
    private void dangKyPhimTat() {
        // Lấy InputMap và ActionMap của panel
        InputMap inputMap = this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = this.getActionMap();
        
        // F9 - Cập nhật (Lưu)
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F9, 0), "capNhat");
        actionMap.put("capNhat", new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent e) {
                if (btnCapNhat.isEnabled()) {
                    btnCapNhat.doClick();
                }
            }
        });

        // Ctrl+S - Cập nhật (Lưu)
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "capNhatCtrl");
        actionMap.put("capNhatCtrl", new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent e) {
                if (btnCapNhat.isEnabled()) {
                    btnCapNhat.doClick();
                }
            }
        });
        
        // Ctrl+N - Thêm mới
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "themMoi");
        actionMap.put("themMoi", new AbstractAction() {
			private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent e) {
                if (btnThemMoi.isEnabled()) {
                	btnThemMoi.doClick();
                }
            }
        });
        
        // Delete - Xóa
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "xoa");
        actionMap.put("xoa", new AbstractAction() {
			private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent e) {
                if (btnXoa.isEnabled()) {
                    btnXoa.doClick();
                }
            }
        });
        
        // F5 - Làm mới
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "lamMoi");
        actionMap.put("lamMoi", new AbstractAction() {
			private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent e) {
                if (btnXoaTrang.isEnabled()) {
                    btnXoaTrang.doClick();
                }
            }
        });
        
        // Ctrl+F - Focus vào ô tìm kiếm
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "timKiem");
        actionMap.put("timKiem", new AbstractAction() {
			private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent e) {
                txtTimKiem.requestFocus();
                txtTimKiem.selectAll();
            }
        });
        
        // Ctrl+I - Nhập từ file
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK), "nhapFile");
        actionMap.put("nhapFile", new AbstractAction() {
			private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent e) {
                if (btnNhapTuFile.isEnabled()) {
                    btnNhapTuFile.doClick();
                }
            }
        });
        
        // Ctrl+E - Xuất file
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK), "xuatFile");
        actionMap.put("xuatFile", new AbstractAction() {
			private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent e) {
                if (btnXuatFile.isEnabled()) {
                    btnXuatFile.doClick();
                }
            }
        });
    }
    
    private void xuLyChuyenDoiDanhSach() {
        if (!dangXemDanhSachAn) {
        	dangXemDanhSachAn = true;
        	
            controller.hienThiNhaCungCapDaXoa();
            btnXemDanhSachAn.setText("Danh sách hoạt động");
            ImageIcon iconHienThi = TaiIconSVG.taiIconSVG("/icons/hien_thi.svg", 16, 16, MauGiaoDien.MAU_CHU_CHINH);
            if (iconHienThi != null) {
                btnXemDanhSachAn.setIcon(iconHienThi);
            }
            
            // Enable nút khôi phục
            btnKhoiPhuc.setEnabled(true);
            capNhatTrangThaiNut(btnKhoiPhuc, true);
            
            btnThemMoi.setEnabled(false);
            capNhatTrangThaiNut(btnThemMoi, false);
            btnXoa.setEnabled(false);
            capNhatTrangThaiNut(btnXoa, false);
            btnCapNhat.setEnabled(false);
            capNhatTrangThaiNut(btnCapNhat, false);
            
            //  Reset ô tìm kiếm
            txtTimKiem.setText("Tìm kiếm theo mã, tên, SĐT, MST, email, địa chỉ...");
            txtTimKiem.setForeground(new Color(150, 150, 150));
        } else {
        	dangXemDanhSachAn = false;
        	
            controller.taiDuLieuLenBang();
            btnXemDanhSachAn.setText("Danh sách ẩn");
            ImageIcon iconAn = TaiIconSVG.taiIconSVG("/icons/an.svg", 16, 16, MauGiaoDien.MAU_CHU_CHINH);
            if (iconAn != null) {
                btnXemDanhSachAn.setIcon(iconAn);
            }
            
            // Disable nút khôi phục
            btnKhoiPhuc.setEnabled(false);
            capNhatTrangThaiNut(btnKhoiPhuc, false);
            
            btnThemMoi.setEnabled(true);
            capNhatTrangThaiNut(btnThemMoi, true);
            btnXoa.setEnabled(true);
            capNhatTrangThaiNut(btnXoa, true);
            btnCapNhat.setEnabled(true);
            capNhatTrangThaiNut(btnCapNhat, true);
            
            // Reset ô tìm kiếm
            txtTimKiem.setText("Tìm kiếm theo mã, tên, SĐT, MST, email, địa chỉ...");
            txtTimKiem.setForeground(new Color(150, 150, 150));
            
            controller.xoaForm();
        }
    }
    
    public void capNhatTrangThaiNut(JButton btn, boolean enabled) {
        if (enabled) {
            // Khôi phục màu gốc dựa vào loại nút
            if (btn == btnKhoiPhuc) {
                btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
                btn.setForeground(MauGiaoDien.MAU_CHINH);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(MauGiaoDien.MAU_CHINH, 1),
                    new EmptyBorder(6, 15, 6, 15)
                ));
                ImageIcon icon = TaiIconSVG.taiIconSVG("/icons/khoi_phuc.svg", 16, 16, MauGiaoDien.MAU_CHINH);
                if (icon != null) {
                    btn.setIcon(icon);
                }
            } else if (btn == btnXoa) {
                btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
                btn.setForeground(MauGiaoDien.MAU_DO);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(MauGiaoDien.MAU_DO, 1),
                    new EmptyBorder(6, 15, 6, 15)
                ));
                ImageIcon icon = TaiIconSVG.taiIconSVG("/icons/xoa.svg", 16, 16, MauGiaoDien.MAU_DO);
                if (icon != null) {
                    btn.setIcon(icon);
                }
            } else if (btn == btnCapNhat) {
                btn.setBackground(MauGiaoDien.MAU_CHINH);
                btn.setForeground(MauGiaoDien.MAU_NEN_TRANG);
                btn.setBorder(new EmptyBorder(6, 15, 6, 15));
                ImageIcon icon = TaiIconSVG.taiIconSVG("/icons/luu.svg", 16, 16, MauGiaoDien.MAU_NEN_TRANG);
                if (icon != null) {
                    btn.setIcon(icon);
                }
            } else if (btn == btnThemMoi) {
                btn.setBackground(MauGiaoDien.MAU_XANH_LA);
                btn.setForeground(MauGiaoDien.MAU_NEN_TRANG);
                btn.setBorder(new EmptyBorder(6, 15, 6, 15));
                ImageIcon icon = TaiIconSVG.taiIconSVG("/icons/them.svg", 16, 16, MauGiaoDien.MAU_NEN_TRANG);
                if (icon != null) {
                    btn.setIcon(icon);
                }
            }
        } else {
            // Áp dụng màu disabled
            btn.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
            btn.setForeground(MauGiaoDien.MAU_CHU_DISABLED);
            
            // Xác định loại nút để set border phù hợp
            if (btn == btnCapNhat || btn == btnThemMoi) {
                // Nút màu đầy - không có viền khi enable
                btn.setBorder(new EmptyBorder(6, 15, 6, 15));
            } else {
                // Nút có viền
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_DISABLED, 1),
                    new EmptyBorder(6, 15, 6, 15)
                ));
            }
            
            // Cập nhật icon với màu disabled
            String iconPath = null;
            if (btn == btnKhoiPhuc) {
                iconPath = "/icons/khoi_phuc.svg";
            } else if (btn == btnXoa) {
                iconPath = "/icons/xoa.svg";
            } else if (btn == btnCapNhat) {
                iconPath = "/icons/luu.svg";
            } else if (btn == btnThemMoi) {
                iconPath = "/icons/them.svg";
            }
            
            if (iconPath != null) {
                ImageIcon icon = TaiIconSVG.taiIconSVG(iconPath, 16, 16, MauGiaoDien.MAU_CHU_DISABLED);
                if (icon != null) {
                    btn.setIcon(icon);
                }
            }
        }
    }
    
    // ==================== TẠO PANEL FORM ====================
    private JPanel taoPanelForm() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
            new EmptyBorder(25, 25, 25, 25)
        ));
        
        JPanel pnlNoiDung = new JPanel(new BorderLayout(30, 0));
        pnlNoiDung.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        
        JPanel pnlFormChinh = new JPanel(new BorderLayout());
        pnlFormChinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlFormChinh.add(taoPanelCacTruong(), BorderLayout.CENTER);
        pnlFormChinh.add(taoPanelCacNut(), BorderLayout.SOUTH);
        
        pnlNoiDung.add(pnlFormChinh, BorderLayout.CENTER);
        pnl.add(pnlNoiDung, BorderLayout.CENTER);
        
        return pnl;
    }
    
    private JPanel taoPanelCacTruong() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Hàng 1: Mã NCC và Tên NCC
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        pnl.add(taoLabel("Mã nhà cung cấp", 14, true), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.5;
        txtMaNhaCungCap = taoTextField("", false);
        pnl.add(txtMaNhaCungCap, gbc);
        
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0; gbc.insets = new Insets(0, 40, 15, 10);
        pnl.add(taoLabel("Tên nhà cung cấp *", 14, true), gbc);
        
        gbc.gridx = 3; gbc.gridy = 0; gbc.weightx = 0.5; gbc.insets = new Insets(0, 0, 15, 0);
        txtTenNhaCungCap = taoTextField("", true);
        pnl.add(txtTenNhaCungCap, gbc);
        
        // Hàng 2: Số điện thoại và Mã số thuế
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; gbc.insets = new Insets(0, 0, 15, 10);
        pnl.add(taoLabel("Số điện thoại *", 14, true), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.5;
        txtSoDienThoai = taoTextField("", true);
        pnl.add(txtSoDienThoai, gbc);
        
        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0; gbc.insets = new Insets(0, 40, 15, 10);
        pnl.add(taoLabel("Mã số thuế *", 14, true), gbc);
        
        gbc.gridx = 3; gbc.gridy = 1; gbc.weightx = 0.5; gbc.insets = new Insets(0, 0, 15, 0);
        txtMaSoThue = taoTextField("", true);
        pnl.add(txtMaSoThue, gbc);
        
        // Hàng 3: Địa chỉ chi tiết và Email
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; gbc.insets = new Insets(0, 0, 15, 10);
        pnl.add(taoLabel("Địa chỉ chi tiết *", 14, true), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.5; gbc.insets = new Insets(0, 0, 15, 10);
        txtDiaChiChiTiet = taoTextField("", true);
        pnl.add(txtDiaChiChiTiet, gbc);
        
        gbc.gridx = 2; gbc.gridy = 2; gbc.weightx = 0; gbc.insets = new Insets(0, 40, 15, 10);
        pnl.add(taoLabel("Email", 14, true), gbc);
        
        gbc.gridx = 3; gbc.gridy = 2; gbc.weightx = 0.5; gbc.insets = new Insets(0, 0, 15, 0);
        txtEmail = taoTextField("", true);
        pnl.add(txtEmail, gbc);
        
        return pnl;
    }

    private JPanel taoPanelCacNut() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setBorder(new EmptyBorder(20, 0, 0, 0));
        
        btnXoaTrang = taoNutVien("Làm mới (F5)", MauGiaoDien.MAU_XANH_LAM, "/icons/cap_nhat.svg");
        btnXoa = taoNutVien("Xóa (Del)", MauGiaoDien.MAU_DO, "/icons/xoa.svg");
        btnThemMoi = taoNutMauDay("Thêm mới (Ctrl+N)", MauGiaoDien.MAU_XANH_LA, "/icons/them.svg");
        btnCapNhat = taoNutMauDay("Cập nhật (F9)", MauGiaoDien.MAU_CHINH, "/icons/cap_nhat.svg");
        btnKhoiPhuc = taoNutVien("Khôi phục", MauGiaoDien.MAU_CHINH, "/icons/khoi_phuc.svg");
        
        pnl.add(btnXoaTrang);
        pnl.add(btnXoa);
        pnl.add(btnThemMoi);
        pnl.add(btnCapNhat);
        pnl.add(btnKhoiPhuc);
        
        return pnl;
    }
    
    // ==================== TẠO PANEL BẢNG ====================
    private JPanel taoPanelBang() {
        JPanel pnl = new JPanel(new BorderLayout(0, 15));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.add(taoPanelThanhCongCu(), BorderLayout.NORTH);
        
        taoBang();
        JScrollPane scrTable = new JScrollPane(tblNhaCungCap);
        scrTable.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
        scrTable.getViewport().setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.add(scrTable, BorderLayout.CENTER);
        
        return pnl;
    }
    
    private JPanel taoPanelThanhCongCu() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        
        // Panel tìm kiếm bên trái
        JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        
        JPanel pnlTimKiemWrapper = new JPanel(new BorderLayout());
        pnlTimKiemWrapper.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlTimKiemWrapper.setPreferredSize(new Dimension(800, 35));
        pnlTimKiemWrapper.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1));
        
        txtTimKiem = new JTextField(40);
        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtTimKiem.setBorder(new EmptyBorder(5, 12, 5, 5));
        txtTimKiem.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        txtTimKiem.setText("Tìm kiếm theo mã, tên, SĐT, MST, email, địa chỉ...");
        txtTimKiem.setForeground(new Color(150, 150, 150));
        
        txtTimKiem.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (txtTimKiem.getText().equals("Tìm kiếm theo mã, tên, SĐT, MST, email, địa chỉ...")) {
                    txtTimKiem.setText("");
                    txtTimKiem.setForeground(MauGiaoDien.MAU_CHU_CHINH);
                }
            }
            
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (txtTimKiem.getText().isEmpty()) {
                    txtTimKiem.setText("Tìm kiếm theo mã, tên, SĐT, MST, email, địa chỉ...");
                    txtTimKiem.setForeground(new Color(150, 150, 150));
                }
            }
        });
        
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
        
        // Panel các nút bên phải
        JPanel pnlCacNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlCacNut.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        
        btnNhapTuFile = taoNutThanhCongCu("Nhập từ file (Ctrl+I)", "/icons/nhap_file.svg");
        btnXuatFile = taoNutThanhCongCu("Xuất file (Ctrl+E)", "/icons/xuat_file.svg");
        btnXemDanhSachAn = taoNutThanhCongCu("Danh sách ẩn", "/icons/an.svg");
        
        pnlCacNut.add(btnNhapTuFile);
        pnlCacNut.add(btnXuatFile);
        pnlCacNut.add(btnXemDanhSachAn);
        
        pnl.add(pnlTimKiem, BorderLayout.WEST);
        pnl.add(pnlCacNut, BorderLayout.EAST);
        
        return pnl;
    }
    
    private void taoBang() {
        String[] tieuDe = {"", "Mã nhà cung cấp", "Tên nhà cung cấp", "Số điện thoại", 
                          "Mã số thuế", "Email", "Địa chỉ"};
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
        
        tblNhaCungCap = new JTable(mauBang);
        tblNhaCungCap.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblNhaCungCap.setRowHeight(55);
        tblNhaCungCap.setShowGrid(true);
        tblNhaCungCap.setGridColor(MauGiaoDien.MAU_LUOI);
        tblNhaCungCap.setSelectionBackground(MauGiaoDien.MAU_CHON);
        tblNhaCungCap.setSelectionForeground(Color.BLACK);
        tblNhaCungCap.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        tblNhaCungCap.getTableHeader().setReorderingAllowed(false);
        tblNhaCungCap.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblNhaCungCap.setRowSelectionAllowed(true);
        tblNhaCungCap.setColumnSelectionAllowed(false);
        tblNhaCungCap.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        TableColumnModel mauCot = tblNhaCungCap.getColumnModel();
        int[] chieuRongCot = {40, 150, 320, 130, 130, 200, 435};
        for (int i = 0; i < tblNhaCungCap.getColumnCount(); i++) {
            mauCot.getColumn(i).setPreferredWidth(chieuRongCot[i]);
            mauCot.getColumn(i).setMinWidth(chieuRongCot[i]);
            mauCot.getColumn(i).setMaxWidth(chieuRongCot[i]);
            
            if (i == 0) {
                chkChonTatCaHeader = new JCheckBox();
                chkChonTatCaHeader.setHorizontalAlignment(SwingConstants.CENTER);
                chkChonTatCaHeader.setOpaque(false);
                
                mauCot.getColumn(0).setHeaderRenderer(new DefaultTableCellRenderer() {
                    private static final long serialVersionUID = 1L;
                    @Override
                    public Component getTableCellRendererComponent(JTable bang, Object gia,
                            boolean chon, boolean coTieuDiem, int hang, int cot) {
                        JPanel panel = new JPanel(new GridBagLayout());
                        panel.setOpaque(true);
                        panel.setBackground(MauGiaoDien.MAU_CHINH);
                        
                        chkChonTatCaHeader.setOpaque(false);
                        chkChonTatCaHeader.setForeground(MauGiaoDien.MAU_NEN_TRANG);
                        
                        panel.add(chkChonTatCaHeader);
                        return panel;
                    }
                });
            } else {
                mauCot.getColumn(i).setHeaderRenderer(new DefaultTableCellRenderer() {
                    private static final long serialVersionUID = 1L;
                    @Override
                    public Component getTableCellRendererComponent(JTable bang, Object gia,
                            boolean chon, boolean coTieuDiem, int hang, int cot) {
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
        }
        
        tblNhaCungCap.setDefaultRenderer(Object.class, new BangCellRenderer());
        
        JTableHeader tbhHeader = tblNhaCungCap.getTableHeader();
        tbhHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tbhHeader.setBackground(MauGiaoDien.MAU_CHINH);
        tbhHeader.setForeground(MauGiaoDien.MAU_NEN_TRANG);
        tbhHeader.setPreferredSize(new Dimension(tbhHeader.getPreferredSize().width, 45));
        tbhHeader.setOpaque(true);
    }

    // ==================== INNER CLASS RENDERER ====================
    private class BangCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        
        @Override
        public Component getTableCellRendererComponent(JTable bang, Object gia,
                boolean chon, boolean coTieuDiem, int hang, int cot) {
            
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
            lbl.setForeground(chon ? Color.BLACK : bang.getForeground());
            
            pnl.add(lbl, BorderLayout.CENTER);
            return pnl;
        }
    }

    // ==================== CÁC PHƯƠNG THỨC HỖ TRỢ ====================
    private JLabel taoLabel(String vanBan, int coChu, boolean dac) {
        JLabel lbl = new JLabel(vanBan);
        lbl.setFont(new Font("Segoe UI", dac ? Font.BOLD : Font.PLAIN, coChu));
        lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
        lbl.setPreferredSize(new Dimension(196, 35));
        return lbl;
    }
    
    private JTextField taoTextField(String vanBan, boolean coTheChinhSua) {
        JTextField txt = new JTextField(vanBan);
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txt.setPreferredSize(new Dimension(260, 35));
        txt.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN, 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        txt.setEditable(coTheChinhSua);
        if (!coTheChinhSua) {
            txt.setBackground(MauGiaoDien.MAU_NEN_DISABLED);
        }
        return txt;
    }
    private JButton taoNutVien(String vanBan, Color mauVien, String duongDanIcon) {
        JButton btn = new JButton(vanBan);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        btn.setForeground(mauVien);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(mauVien, 1),
            new EmptyBorder(6, 15, 6, 15)
        ));
        btn.setPreferredSize(new Dimension(155, 35));
        btn.setMinimumSize(new Dimension(155, 35));
        btn.setMaximumSize(new Dimension(155, 35));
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
        btn.setPreferredSize(new Dimension(190, 35));
        btn.setMinimumSize(new Dimension(190, 35));
        btn.setMaximumSize(new Dimension(190, 35));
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
            new EmptyBorder(6, 15, 6, 15)
        ));
        btn.setPreferredSize(new Dimension(170, 35));
        btn.setMinimumSize(new Dimension(170, 35));
        btn.setMaximumSize(new Dimension(170, 35));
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
}