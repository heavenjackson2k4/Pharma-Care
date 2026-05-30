package gui.forms;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

import controller.XemLichSuMuaThuocController;
import entity.KhachHang;
import utils.MauGiaoDien;

import java.awt.*;

public class XemLSMuaThuocForm extends JPanel {
    private static final long serialVersionUID = 1L;
    
    // ==================== KHAI BÁO MÀU SẮC ====================
    private static final Color MAU_CHON_XANH = new Color(230, 245, 255);
    private static final Color MAU_CHON_LA = new Color(230, 255, 240);
    
    // ==================== COMPONENTS - TÌM KIẾM ====================
    private JTextField txtTimKiemSDT;
    private JLabel lblTenKhachHang;
    private JLabel lblDiemTichLuy;
    
    // ==================== COMPONENTS - BẢNG ====================
    private JTable tablePhieu;
    private DefaultTableModel modelPhieu;
    private JScrollPane scrollPhieu;
    
    private JTable tableChiTietPhieu;
    private DefaultTableModel modelChiTiet;
    private JScrollPane scrollChiTiet;
    
    // ==================== CONTROLLER & DATA ====================
    private XemLichSuMuaThuocController controller;
    private KhachHang khachHangDaChon;
    
    // ==================== CONSTRUCTOR ====================
    public XemLSMuaThuocForm() {
        khoiTao();
        controller = new XemLichSuMuaThuocController(this);
        themSuKienChonPhieu();
    }
    
    // ==================== KHỞI TẠO GIAO DIỆN ====================
    private void khoiTao() {
        setLayout(new BorderLayout());
        setBackground(MauGiaoDien.MAU_NEN_TRANG);
        
        JPanel pnlChinh = new JPanel(new BorderLayout(10, 10));
        pnlChinh.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlChinh.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Tạo các panel
        JPanel pnlTimKiem = taoPanelTimKiem();
        JPanel pnlNoiDung = taoPanelNoiDung();
        
        JPanel pnlBody = new JPanel(new BorderLayout(0, 10));
        pnlBody.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlBody.add(pnlTimKiem, BorderLayout.NORTH);
        pnlBody.add(pnlNoiDung, BorderLayout.CENTER);
        
        pnlChinh.add(pnlBody, BorderLayout.CENTER);
        add(pnlChinh, BorderLayout.CENTER);
    }
    
    // ==================== PANEL TÌM KIẾM ====================
    private JPanel taoPanelTimKiem() {
        JPanel pnl = new JPanel(new BorderLayout(10, 10));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        // Panel tìm kiếm với thông tin khách hàng ngang hàng
        JPanel pnlTimKiemTop = taoPanelTimKiemTop();
        
        pnl.add(pnlTimKiemTop, BorderLayout.NORTH);
        
        return pnl;
    }
    
    private JPanel taoPanelTimKiemTop() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        
        // Phần tìm kiếm
        JLabel lblTimKiem = new JLabel("Tìm kiếm khách hàng:");
        lblTimKiem.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        txtTimKiemSDT = new JTextField("Nhập số điện thoại khách hàng...");
        txtTimKiemSDT.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtTimKiemSDT.setForeground(MauGiaoDien.MAU_CHU_PHU);
        txtTimKiemSDT.setPreferredSize(new Dimension(300, 35));
        txtTimKiemSDT.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
        
        // Phần thông tin khách hàng ngang hàng
        JPanel pnlThongTinKH = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlThongTinKH.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnlThongTinKH.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(MauGiaoDien.MAU_XANH_LAM, 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
        
        JLabel lblTen = new JLabel("Tên:");
        lblTen.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        lblTenKhachHang = new JLabel("---");
        lblTenKhachHang.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTenKhachHang.setForeground(MauGiaoDien.MAU_XANH_LAM);
        
        JLabel lblDiem = new JLabel("  |  Điểm:");
        lblDiem.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        lblDiemTichLuy = new JLabel("--- điểm");
        lblDiemTichLuy.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDiemTichLuy.setForeground(MauGiaoDien.MAU_XANH_LA);
        
        pnlThongTinKH.add(lblTen);
        pnlThongTinKH.add(lblTenKhachHang);
        pnlThongTinKH.add(lblDiem);
        pnlThongTinKH.add(lblDiemTichLuy);
        
        pnl.add(lblTimKiem);
        pnl.add(txtTimKiemSDT);
        pnl.add(pnlThongTinKH);
        
        return pnl;
    }
    
    // ==================== PANEL NỘI DUNG CHÍNH ====================
    private JPanel taoPanelNoiDung() {
        JPanel pnl = new JPanel(new BorderLayout(0, 10));
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        
        JPanel pnlPhieu = taoPanelBangPhieu();
        JPanel pnlChiTiet = taoPanelBangChiTiet();
        
        pnl.add(pnlPhieu, BorderLayout.NORTH);
        pnl.add(pnlChiTiet, BorderLayout.CENTER);
        
        return pnl;
    }
    
    // ==================== PANEL DANH SÁCH PHIẾU ====================
    private JPanel taoPanelBangPhieu() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
            "Danh sách phiếu (Hóa đơn, Phiếu đặt trước, Phiếu đổi, Phiếu hoàn trả)",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 13)
        ));
        
        String[] tieuDe = {
            "STT", "Mã phiếu", "Ngày lập", "Nhân viên tạo phiếu", "Tên khách hàng"
        };
        
        modelPhieu = new DefaultTableModel(tieuDe, 0) {
			private static final long serialVersionUID = 1L;

			@Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablePhieu = taoBang(modelPhieu, MauGiaoDien.MAU_XANH_LAM, MAU_CHON_XANH);
        
        // Căn giữa cột STT
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tablePhieu.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        
        // Độ rộng cột
        int[] chieuRongCot = {50, 150, 150, 200, 250};
        TableColumnModel colModel = tablePhieu.getColumnModel();
        for (int i = 0; i < chieuRongCot.length; i++) {
            colModel.getColumn(i).setPreferredWidth(chieuRongCot[i]);
        }
        
        scrollPhieu = new JScrollPane(tablePhieu);
        scrollPhieu.setPreferredSize(new Dimension(0, 250));
        scrollPhieu.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
        
        pnl.add(scrollPhieu, BorderLayout.CENTER);
        
        return pnl;
    }
    
    private JPanel taoPanelBangChiTiet() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
        pnl.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(MauGiaoDien.MAU_VIEN_NHE, 1),
            "Chi tiết phiếu",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 13)
        ));
        
        // Các cột chung cho tất cả loại phiếu
        String[] tieuDe = {
            "STT", "Mã thuốc", "Tên thuốc", "Số lô", 
            "Hạn sử dụng", "Đơn vị tính", "Số lượng", "Đơn giá", "Thành tiền"
        };
        
        modelChiTiet = new DefaultTableModel(tieuDe, 0) {
			private static final long serialVersionUID = 1L;

			@Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableChiTietPhieu = taoBang(modelChiTiet, MauGiaoDien.MAU_XANH_LA, MAU_CHON_LA);
        
        // Căn giữa
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tableChiTietPhieu.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tableChiTietPhieu.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        tableChiTietPhieu.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
        
        // Căn phải các cột tiền
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        tableChiTietPhieu.getColumnModel().getColumn(7).setCellRenderer(rightRenderer);
        tableChiTietPhieu.getColumnModel().getColumn(8).setCellRenderer(rightRenderer);
        
        // Độ rộng cột
        int[] chieuRongCot = {50, 100, 200, 100, 120, 80, 80, 100, 120};
        TableColumnModel colModel = tableChiTietPhieu.getColumnModel();
        for (int i = 0; i < chieuRongCot.length; i++) {
            colModel.getColumn(i).setPreferredWidth(chieuRongCot[i]);
        }
        
        scrollChiTiet = new JScrollPane(tableChiTietPhieu);
        scrollChiTiet.setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_VIEN_NHE, 1));
        
        pnl.add(scrollChiTiet, BorderLayout.CENTER);
        
        return pnl;
    }
    
    // ==================== SỰ KIỆN CHỌN PHIẾU ====================
    private void themSuKienChonPhieu() {
        tablePhieu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tablePhieu.getSelectedRow();
                if (selectedRow >= 0) {
                    // Gọi controller để load chi tiết phiếu
                    String maPhieu = tablePhieu.getValueAt(selectedRow, 1).toString();
                    controller.hienThiChiTietPhieuTheoMa(maPhieu);
                }
            }
        });
    }
    
    // ==================== PHƯƠNG THỨC HỖ TRỢ CHI TIẾT ĐỘNG ====================
    /**
     * Thêm cột "Liều dùng" cho phiếu đặt trước
     * Gọi phương thức này khi hiển thị chi tiết phiếu đặt trước
     */
    public void themCotLieuDung() {
        if (modelChiTiet.getColumnCount() == 9) { // Chưa có cột liều dùng
            modelChiTiet.addColumn("Liều dùng");
            
            // Cập nhật độ rộng cột
            int[] chieuRongCotMoi = {50, 100, 180, 100, 120, 80, 80, 100, 120, 150};
            TableColumnModel colModel = tableChiTietPhieu.getColumnModel();
            for (int i = 0; i < chieuRongCotMoi.length && i < colModel.getColumnCount(); i++) {
                colModel.getColumn(i).setPreferredWidth(chieuRongCotMoi[i]);
            }
        }
    }
    
    /**
     * Xóa cột "Liều dùng" cho các loại phiếu khác
     * Gọi phương thức này khi hiển thị chi tiết hóa đơn, phiếu đổi, phiếu hoàn trả
     */
    public void xoaCotLieuDung() {
        if (modelChiTiet.getColumnCount() == 10) { // Đang có cột liều dùng
            // Tạo lại model với các cột chuẩn
            String[] tieuDe = {
                "STT", "Mã thuốc", "Tên thuốc", "Số lô", 
                "Hạn sử dụng", "Đơn vị tính", "Số lượng", "Đơn giá", "Thành tiền"
            };
            
            modelChiTiet.setColumnIdentifiers(tieuDe);
            modelChiTiet.setRowCount(0);
            
            // Cập nhật độ rộng cột
            int[] chieuRongCot = {50, 100, 200, 100, 120, 80, 80, 100, 120};
            TableColumnModel colModel = tableChiTietPhieu.getColumnModel();
            for (int i = 0; i < chieuRongCot.length; i++) {
                colModel.getColumn(i).setPreferredWidth(chieuRongCot[i]);
            }
        }
    }
    
    // ==================== TẠO COMPONENTS ====================
    private JButton taoNutMauDay(String vanBan, Color mauNen) {
        JButton btn = new JButton(vanBan);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(mauNen);
        btn.setForeground(MauGiaoDien.MAU_NEN_TRANG);
        btn.setPreferredSize(new Dimension(120, 35));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(5, 15, 5, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
    
    private JTable taoBang(DefaultTableModel model, Color mauHeader, Color mauChon) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(35);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(mauChon);
        table.setSelectionForeground(Color.BLACK);
        table.setShowGrid(true);
        table.setGridColor(new Color(240, 240, 240));
        table.getTableHeader().setReorderingAllowed(false);
        
        // Header
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(mauHeader);
        table.getTableHeader().setForeground(MauGiaoDien.MAU_NEN_TRANG);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        
        return table;
    }
    
    // ==================== GETTERS ====================
    public JTextField getTxtTimKiemSDT() {
        return txtTimKiemSDT;
    }
    

    
    public JTable getTablePhieu() {
        return tablePhieu;
    }
    
    public DefaultTableModel getModelPhieu() {
        return modelPhieu;
    }
    
    public JTable getTableChiTietPhieu() {
        return tableChiTietPhieu;
    }
    
    public DefaultTableModel getModelChiTiet() {
        return modelChiTiet;
    }
    
    public JLabel getLblTenKhachHang() {
        return lblTenKhachHang;
    }
    
    public JLabel getLblDiemTichLuy() {
        return lblDiemTichLuy;
    }
    
    public KhachHang getKhachHangDaChon() {
        return khachHangDaChon;
    }
    
    public void setKhachHangDaChon(KhachHang khachHang) {
        this.khachHangDaChon = khachHang;
    }
}