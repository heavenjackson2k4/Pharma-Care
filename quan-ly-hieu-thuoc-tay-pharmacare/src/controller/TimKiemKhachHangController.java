package controller;

import dao.KhachHangDAO;
import entity.KhachHang;
import gui.forms.TimKiemKhachHangForm;

import javax.swing.*;
import javax.swing.RowFilter;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimKiemKhachHangController {

    private final TimKiemKhachHangForm view;
    private final KhachHangDAO khachHangDAO;
    
    // Cache trạng thái khách hàng (Mã KH -> trangThai)
    private final Map<String, Boolean> cacheTrangThai = new HashMap<>();

    public TimKiemKhachHangController(TimKiemKhachHangForm view) {
        this.view = view;
        this.khachHangDAO = new KhachHangDAO();

        khoiTaoController();
    }

    private void khoiTaoController() {
        loadKhachHangToTable();
        dangKySuKienTimKiem();
        dangKySuKienXuatExcel();
        dongBoHeaderKhiRowThayDoi();
        dangKySuKienClickDong();
    }

    // format LocalDate -> dd/MM/yyyy
    private String fmt(LocalDate d) {
        if (d == null) return "";
        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return d.format(df);
    }

    // 1. Load TẤT CẢ khách hàng (bao gồm cả đã xóa) vào bảng
    private void loadKhachHangToTable() {
        new SwingWorker<List<KhachHang>, Void>() {
            @Override
            protected List<KhachHang> doInBackground() {
                return layToanBoKhachHang();
            }

            @Override
            protected void done() {
                try {
                    List<KhachHang> ds = get();
                    DefaultTableModel model = view.getMoHinhBangKH();
                    model.setRowCount(0);
                    
                    // Xóa cache cũ và load mới
                    cacheTrangThai.clear();

                    /*
                     * THỨ TỰ CỘT:
                     * 0: checkbox
                     * 1: Mã KH
                     * 2: Tên khách hàng
                     * 3: Giới tính
                     * 4: Ngày tham gia
                     * 5: Ngày sinh
                     * 6: Số điện thoại
                     * 7: Email
                     * 8: Hạng
                     * 9: Điểm tích lũy
                     *10: Địa chỉ
                     *11: ":" (action)
                     */
                    for (KhachHang kh : ds) {
                        // Lưu trạng thái vào cache
                        cacheTrangThai.put(kh.getMa(), kh.isTrangThai());
                        
                        model.addRow(new Object[]{
                                Boolean.FALSE,                 // 0 checkbox
                                kh.getMa(),                    // 1 Mã KH
                                kh.getHoTen(),                 // 2 Tên KH
                                kh.getGioiTinh(),              // 3 Giới tính
                                fmt(kh.getNgayThamGia()),      // 4 Ngày tham gia
                                fmt(kh.getNgaySinh()),         // 5 Ngày sinh
                                kh.getSdt(),                   // 6 SĐT
                                kh.getEmail(),                 // 7 Email
                                kh.getHang(),                  // 8 Hạng
                                String.valueOf(kh.getDiemTichLuy()), // 9 Điểm tích lũy
                                kh.getDiaChi(),                //10 Địa chỉ
                                ":"                            //11 action
                        });
                    }

                    // reset checkbox header
                    view.getChkSelectAllHeader().setSelected(false);

                    // cập nhật sorter và áp dụng filter mặc định (chỉ hiện đang hoạt động)
                    TableRowSorter<DefaultTableModel> sorter = view.getSorter();
                    if (sorter != null) {
                        sorter.modelStructureChanged();
                        apDungFilterTrangThai(true);
                    }

                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(
                        view,
                        "Lỗi load dữ liệu: " + ex.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    /**
     * Lấy toàn bộ khách hàng (bao gồm cả đã xóa)
     * CHỈ GỌI 1 LẦN KHI LOAD FORM
     */
    private List<KhachHang> layToanBoKhachHang() {
        List<KhachHang> ds = new ArrayList<>();
        String sql = "SELECT ma, hoTen, sdt, gioiTinh, ngayThamGia, ngaySinh, " +
                     "diemTichLuy, hang, email, diaChi, trangThai " +
                     "FROM KhachHang ORDER BY ma ASC";
        
        try (Connection conn = db.KetNoiDataBase.layKetNoi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                KhachHang kh = new KhachHang();
                kh.setMa(rs.getString("ma"));
                kh.setHoTen(rs.getNString("hoTen"));
                kh.setSdt(rs.getString("sdt"));
                kh.setGioiTinh(rs.getNString("gioiTinh"));
                
                java.sql.Date sqlNgayThamGia = rs.getDate("ngayThamGia");
                if (sqlNgayThamGia != null) {
                    kh.setNgayThamGia(sqlNgayThamGia.toLocalDate());
                }
                
                java.sql.Date sqlNgaySinh = rs.getDate("ngaySinh");
                if (sqlNgaySinh != null) {
                    kh.setNgaySinh(sqlNgaySinh.toLocalDate());
                }
                
                kh.setDiemTichLuy(rs.getInt("diemTichLuy"));
                kh.setHang(rs.getString("hang"));
                kh.setEmail(rs.getString("email"));
                kh.setDiaChi(rs.getNString("diaChi"));
                kh.setTrangThai(rs.getBoolean("trangThai"));
                ds.add(kh);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ds;
    }

    /**
     * Áp dụng filter theo trạng thái - SỬ DỤNG CACHE, KHÔNG QUERY DATABASE
     */
    private void apDungFilterTrangThai(boolean chiHienDangHoatDong) {
        TableRowSorter<DefaultTableModel> sorter = view.getSorter();
        DefaultTableModel model = view.getMoHinhBangKH();
        
        if (chiHienDangHoatDong) {
            RowFilter<DefaultTableModel, Object> filterTrangThai = new RowFilter<DefaultTableModel, Object>() {
                @Override
                public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
                    int row = (int) entry.getIdentifier();
                    String maKH = (String) model.getValueAt(row, 1);
                    // Đọc từ cache (đã load 1 lần duy nhất khi mở form)
                    return cacheTrangThai.getOrDefault(maKH, true);
                }
            };
            sorter.setRowFilter(filterTrangThai);
        } else {
            sorter.setRowFilter(null);
        }
    }

    // 2. Tìm kiếm realtime theo từ khoá + tiêu chí combobox
    private void dangKySuKienTimKiem() {
        final JTextField txtTimKiem = view.getTxtTimKiem();

        // placeholder logic
        txtTimKiem.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtTimKiem.getText().equals("Nhập thông tin tìm kiếm...")) {
                    txtTimKiem.setText("");
                    txtTimKiem.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtTimKiem.getText().isEmpty()) {
                    txtTimKiem.setForeground(Color.GRAY);
                    txtTimKiem.setText("Nhập thông tin tìm kiếm...");
                }
            }
        });

        txtTimKiem.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                locKhachHang();
            }
        });
    }

    private void locKhachHang() {
        JTextField txtTimKiem = view.getTxtTimKiem();
        TableRowSorter<DefaultTableModel> sorter = view.getSorter();
        DefaultTableModel model = view.getMoHinhBangKH();

        String keyword = txtTimKiem.getText().trim();
        if (keyword.equals("Nhập thông tin tìm kiếm...")) {
            keyword = "";
        }

        if (keyword.isEmpty()) {
            // Không có từ khóa -> chỉ hiện khách hàng đang hoạt động
            apDungFilterTrangThai(true);
            return;
        }

        // Có từ khóa -> tìm kiếm trong TẤT CẢ cột (trừ checkbox và action)
        final String finalKeyword = keyword;

        try {
            // Tìm trong các cột: 1-10 (bỏ cột 0: checkbox và cột 11: action)
            RowFilter<DefaultTableModel, Object> keywordFilter = RowFilter.regexFilter(
                "(?i)" + finalKeyword,
                1,  // mã KH
                2,  // tên KH
                3,  // giới tính
                4,  // ngày tham gia
                5,  // ngày sinh
                6,  // sđt
                7,  // email
                8,  // hạng
                9,  // điểm tích lũy
                10  // địa chỉ
            );
            
            // Filter theo trạng thái (chỉ hiện khách hàng đang hoạt động)
            RowFilter<DefaultTableModel, Object> statusFilter = new RowFilter<DefaultTableModel, Object>() {
                @Override
                public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
                    int row = (int) entry.getIdentifier();
                    String maKH = (String) model.getValueAt(row, 1);
                    // Đọc từ cache (KHÔNG query database)
                    return cacheTrangThai.getOrDefault(maKH, true);
                }
            };
            
            // Kết hợp cả 2 filter
            RowFilter<DefaultTableModel, Object> combinedFilter = 
                RowFilter.andFilter(java.util.Arrays.asList(keywordFilter, statusFilter));
            sorter.setRowFilter(combinedFilter);
            
        } catch (Exception ex) {
            sorter.setRowFilter(null);
        }
    }
    
    // =================================================================
    // XUẤT EXCEL THEO CHECKBOX
    // =================================================================
    public void xuatExcelTuBang() {
        try {
            DefaultTableModel model = view.getMoHinhBangKH();
            JTable bangGoc = view.getBangKhachHang();
            
            // Đếm số dòng được chọn (chỉ đếm trong các dòng đang hiển thị)
            int soLuongDongChon = 0;
            for (int i = 0; i < bangGoc.getRowCount(); i++) {
                int modelRow = bangGoc.convertRowIndexToModel(i);
                Object val = model.getValueAt(modelRow, 0);
                boolean checked = (val instanceof Boolean) ? (Boolean) val : false;
                if (checked) {
                    soLuongDongChon++;
                }
            }
            
            // Nếu chưa chọn dòng nào thì thông báo
            if (soLuongDongChon == 0) {
                JOptionPane.showMessageDialog(
                    view,
                    "Vui lòng chọn ít nhất một khách hàng để xuất file!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            
            // Tạo bảng tạm
            DefaultTableModel modelTam = new DefaultTableModel();
            
            // Copy cấu trúc cột (bỏ cột checkbox và cột ":")
            for (int i = 1; i < bangGoc.getColumnCount() - 1; i++) {
                modelTam.addColumn(bangGoc.getColumnName(i));
            }
            
            // Xuất các dòng đã chọn
            for (int i = 0; i < bangGoc.getRowCount(); i++) {
                int modelRow = bangGoc.convertRowIndexToModel(i);
                Object val = model.getValueAt(modelRow, 0);
                boolean checked = (val instanceof Boolean) ? (Boolean) val : false;
                
                if (checked) {
                    Object[] rowData = new Object[bangGoc.getColumnCount() - 2];
                    for (int j = 1; j < bangGoc.getColumnCount() - 1; j++) {
                        rowData[j - 1] = model.getValueAt(modelRow, j);
                    }
                    modelTam.addRow(rowData);
                }
            }
            
            JTable bangTam = new JTable(modelTam);
            
            // Copy định dạng cột
            for (int i = 0; i < bangTam.getColumnCount(); i++) {
                TableColumn colTam = bangTam.getColumnModel().getColumn(i);
                TableColumn colGoc = bangGoc.getColumnModel().getColumn(i + 1);
                colTam.setPreferredWidth(colGoc.getPreferredWidth());
            }
            
            // Xuất Excel
            String tenFile = "KhachHang_DaChon";
            utils.NhapXuatFileExcel.xuatBangRaExcel(view, bangTam, tenFile);
            
            JOptionPane.showMessageDialog(
                view,
                "Đã xuất thành công " + soLuongDongChon + " khách hàng!",
                "Thành công",
                JOptionPane.INFORMATION_MESSAGE
            );
            
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                view,
                "Xuất Excel thất bại: " + ex.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    private void dangKySuKienXuatExcel() {
        view.getBtnXuatFile().addActionListener(e -> xuatExcelTuBang());
    }

    // 3. Đồng bộ checkbox header
    private void dongBoHeaderKhiRowThayDoi() {
        final DefaultTableModel model = view.getMoHinhBangKH();
        final JCheckBox chkAll = view.getChkSelectAllHeader();
        final JTableHeader header = view.getBangKhachHang().getTableHeader();

        model.addTableModelListener(new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent e) {
                if (e.getColumn() == 0 || e.getColumn() == TableModelEvent.ALL_COLUMNS) {
                    int rowCount = model.getRowCount();
                    if (rowCount == 0) {
                        chkAll.setSelected(false);
                        header.repaint();
                        return;
                    }

                    boolean allSelected = true;
                    for (int i = 0; i < rowCount; i++) {
                        Object val = model.getValueAt(i, 0);
                        boolean checked = (val instanceof Boolean) ? (Boolean) val : false;
                        if (!checked) {
                            allSelected = false;
                            break;
                        }
                    }

                    chkAll.setSelected(allSelected);
                    header.repaint();
                }
            }
        });
    }

    // 4. Click vào bất kỳ ô nào trong dòng thì tích/bỏ tích checkbox
    private void dangKySuKienClickDong() {
        JTable table = view.getBangKhachHang();
        
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                
                if (row >= 0) {
                    // Chuyển đổi row index từ view sang model (quan trọng khi có filter/sort)
                    int modelRow = table.convertRowIndexToModel(row);
                    DefaultTableModel model = view.getMoHinhBangKH();
                    
                    // Nếu click vào cột action (cột cuối - dấu ":") thì không làm gì
                    if (col == table.getColumnCount() - 1) {
                        return;
                    }
                    
                    // Lấy giá trị checkbox hiện tại
                    Object currentValue = model.getValueAt(modelRow, 0);
                    boolean isChecked = (currentValue instanceof Boolean) ? (Boolean) currentValue : false;
                    
                    // Đảo trạng thái checkbox
                    model.setValueAt(!isChecked, modelRow, 0);
                    
                    // Repaint để cập nhật giao diện
                    table.repaint();
                }
            }
        });
    }
}