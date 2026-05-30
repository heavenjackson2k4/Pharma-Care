package controller;

import dao.NhaSanXuatDAO;
import entity.NhaSanXuat;
import gui.forms.TimKiemNhaSanXuatForm;

import javax.swing.*;
import javax.swing.RowFilter;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;

public class TimKiemNhaSanXuatController {

    private final TimKiemNhaSanXuatForm view;
    private final NhaSanXuatDAO nsxDAO;

    public TimKiemNhaSanXuatController(TimKiemNhaSanXuatForm view) {
        this.view = view;
        this.nsxDAO = new NhaSanXuatDAO();
        khoiTaoController();
    }

    private void khoiTaoController() {
        loadNSXToTable();
        dangKySuKienTimKiem();
        dangKySuKienXuatExcel();
        dongBoHeaderKhiRowThayDoi();
    }

    // ============================================================
    // 1. LOAD DỮ LIỆU NHÀ SẢN XUẤT LÊN BẢNG
    // ============================================================
    private void loadNSXToTable() {
        new SwingWorker<List<NhaSanXuat>, Void>() {
            @Override
            protected List<NhaSanXuat> doInBackground() throws SQLException {
                return nsxDAO.layTatCaNhaSanXuat();
            }

            @Override
            protected void done() {
                try {
                    List<NhaSanXuat> ds = get();
                    DefaultTableModel model = view.getMoHinhBangNSX();
                    model.setRowCount(0);

                    /*
                     * Thứ tự cột khớp với TimKiemNhaSanXuatForm:
                     * 0: checkbox
                     * 1: Mã NSX
                     * 2: Tên nhà sản xuất
                     * 3: Số điện thoại
                     * 4: Quốc gia
                     * 5: Địa chỉ
                     */
                    for (NhaSanXuat nsx : ds) {
                        model.addRow(new Object[]{
                                Boolean.FALSE,          // 0 checkbox
                                nsx.getMa(),            // 1 Mã NSX
                                nsx.getTenNhaSX(),      // 2 Tên NSX
                                nsx.getSdt(),           // 3 Số điện thoại
                                nsx.getQuocGia(),       // 4 Quốc gia
                                nsx.getDiaChi()         // 5 Địa chỉ (BỎ CỘT 6)
                        });
                    }

                    view.getChkSelectAllHeader().setSelected(false);
                    view.getSorter().modelStructureChanged();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }.execute();
    }

    // ============================================================
    // 2. TÌM KIẾM / LỌC REALTIME
    // ============================================================
    private void dangKySuKienTimKiem() {
        final JTextField txtTimKiem = view.getTxtTimKiem();

        txtTimKiem.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtTimKiem.getText().equals("Nhập mã, tên, số điện thoại, quốc gia hoặc địa chỉ...")) {
                    txtTimKiem.setText("");
                    txtTimKiem.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtTimKiem.getText().isEmpty()) {
                    txtTimKiem.setForeground(Color.GRAY);
                    txtTimKiem.setText("Nhập mã, tên, số điện thoại, quốc gia hoặc địa chỉ...");
                }
            }
        });

        txtTimKiem.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                locNSX();
            }
        });
    }

    private void locNSX() {
        JTextField txtTimKiem = view.getTxtTimKiem();
        TableRowSorter<DefaultTableModel> sorter = view.getSorter();

        String keyword = txtTimKiem.getText().trim();
        if (keyword.equals("Nhập mã, tên, số điện thoại, quốc gia hoặc địa chỉ...")) {
            keyword = "";
        }

        /*
         * Mapping cột:
         * 1: Mã NSX
         * 2: Tên NSX
         * 3: Số điện thoại
         * 4: Quốc gia
         * 5: Địa chỉ
         */
        RowFilter<DefaultTableModel, Object> filterKeyword = null;

        try {
            if (!keyword.isEmpty()) {
                // Tìm kiếm trên TẤT CẢ các cột (không cần combo box)
                filterKeyword = RowFilter.regexFilter(
                        "(?i)" + keyword,
                        1, 2, 3, 4, 5  // Tìm trên tất cả cột từ 1 đến 5
                );
            } else {
                filterKeyword = null;
            }
        } catch (Exception ex) {
            filterKeyword = null;
        }

        sorter.setRowFilter(filterKeyword);
    }
    
    // =================================================================
 	 // XUẤT EXCEL
 	 // =================================================================
    public void xuatExcelTuBang() {
        DefaultTableModel model = view.getMoHinhBangNSX();
        JTable bangNSX = view.getBangNSX();
        
        // Đếm số dòng được chọn
        int soDongDuocChon = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean checked = (Boolean) model.getValueAt(i, 0);
            if (checked != null && checked) {
                soDongDuocChon++;
            }
        }
        
        // Kiểm tra có dòng nào được chọn không
        if (soDongDuocChon == 0) {
            JOptionPane.showMessageDialog(
                    view,
                    "Vui lòng chọn ít nhất một dòng để xuất file!\n" +
                    "Tích vào checkbox ở đầu dòng hoặc click vào \"Chọn tất cả\".",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        
        // Tạo bảng tạm chỉ chứa các dòng được chọn (BỎ CỘT CHECKBOX)
        String[] tieuDe = {"Mã NSX", "Tên nhà sản xuất", "Số điện thoại", "Quốc gia", "Địa chỉ"};
        DefaultTableModel modelTemp = new DefaultTableModel(tieuDe, 0);
        
        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean checked = (Boolean) model.getValueAt(i, 0);
            if (checked != null && checked) {
                modelTemp.addRow(new Object[]{
                        model.getValueAt(i, 1),  // Mã NSX
                        model.getValueAt(i, 2),  // Tên NSX
                        model.getValueAt(i, 3),  // SĐT
                        model.getValueAt(i, 4),  // Quốc gia
                        model.getValueAt(i, 5)   // Địa chỉ
                });
            }
        }
        
        // Tạo JTable tạm để xuất
        JTable bangTemp = new JTable(modelTemp);
        
        try {
        	utils.NhapXuatFileExcel.xuatBangRaExcel(
                    view,
                    bangTemp,
                    "NhaSanXuat"
            );
            
            JOptionPane.showMessageDialog(
                    view,
                    "Xuất file Excel thành công!\n" +
                    "Đã xuất " + soDongDuocChon + " dòng.",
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

    // ============================================================
    // 3. ĐỒNG BỘ CHECKBOX HEADER "CHỌN TẤT CẢ"
    // ============================================================
    private void dongBoHeaderKhiRowThayDoi() {
        final DefaultTableModel model = view.getMoHinhBangNSX();
        final JCheckBox chkAll = view.getChkSelectAllHeader();
        final JTableHeader header = view.getBangNSX().getTableHeader();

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
}
