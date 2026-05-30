package controller;

import dao.NhaCungCapDAO;
import entity.NhaCungCap;
import gui.forms.TimKiemNhaCungCapForm;

import javax.swing.*;
import javax.swing.RowFilter;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TimKiemNhaCungCapController {

    private final TimKiemNhaCungCapForm view;
    private final NhaCungCapDAO nccDAO;

    public TimKiemNhaCungCapController(TimKiemNhaCungCapForm view) {
        this.view = view;
        this.nccDAO = new NhaCungCapDAO();

        khoiTaoController();
    }

    private void khoiTaoController() {
        taiDuLieuNhaCungCap();
        dangKySuKienTimKiem();
        dangKySuKienXuatExcel();
        dongBoHeaderKhiRowThayDoi();
    }

    // ============================================================
    // TẢI DỮ LIỆU TỪ DATABASE VÀO BẢNG
    // ============================================================
    private void taiDuLieuNhaCungCap() {
        new SwingWorker<List<NhaCungCap>, Void>() {
            @Override
            protected List<NhaCungCap> doInBackground() throws SQLException {
                return nccDAO.layTatCaNhaCungCapChuaXoa();
            }

            @Override
            protected void done() {
                try {
                    List<NhaCungCap> danhSach = get();
                    DefaultTableModel model = view.getModelBangNCC();
                    model.setRowCount(0);

                    for (NhaCungCap ncc : danhSach) {
                    	model.addRow(new Object[]{
                                Boolean.FALSE,
                                ncc.getMa(),
                                ncc.getTenNCC(),
                                ncc.getSdt(),
                                ncc.getMaSoThue(),
                                ncc.getEmail(),
                                ncc.getDiaChi()
                        });
                    }

                    // Reset trạng thái checkbox "chọn tất cả"
                    view.getChkChonTatCaHeader().setSelected(false);

                    TableRowSorter<DefaultTableModel> sorter = view.getSorter();
                    if (sorter != null) {
                        sorter.modelStructureChanged();
                    }

                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(
                            view,
                            "Lỗi khi tải dữ liệu: " + ex.getMessage(),
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    // Tìm kiếm/Lọc theo từ khóa
    private void dangKySuKienTimKiem() {
        final JTextField txtTimKiem = view.getTxtTimKiem();

        // Xử lý placeholder
        txtTimKiem.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
            	if (txtTimKiem.getText().equals("Tìm kiếm theo mã, tên, SĐT, MST, email, địa chỉ...")) {
                    txtTimKiem.setText("");
                    txtTimKiem.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtTimKiem.getText().isEmpty()) {
                    txtTimKiem.setForeground(Color.GRAY);
                    txtTimKiem.setText("Tìm kiếm theo mã, tên, SĐT, MST, email, địa chỉ...");
                }
            }
        });

        // Tìm kiếm realtime
        txtTimKiem.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                locNhaCungCap();
            }
        });
    }

    private void locNhaCungCap() {
        JTextField txtTimKiem = view.getTxtTimKiem();
        TableRowSorter<DefaultTableModel> sorter = view.getSorter();

        String tuKhoa = txtTimKiem.getText().trim();
        if (tuKhoa.equals("Tìm kiếm theo mã, tên, SĐT, MST, email, địa chỉ...")) {
            tuKhoa = "";
        }

        RowFilter<DefaultTableModel, Object> boLoc = null;

        try {
            if (!tuKhoa.isEmpty()) {
                // Tìm kiếm trên tất cả các cột (1-6)
                boLoc = RowFilter.regexFilter("(?i)" + tuKhoa, 1, 2, 3, 4, 5, 6);
            } else {
                boLoc = null;
            }
        } catch (Exception ex) {
            boLoc = null;
        }

        sorter.setRowFilter(boLoc);
    }

    // Xuất excel
    private void xuatExcelTuBang() {
        DefaultTableModel model = view.getModelBangNCC();
        List<Integer> danhSachDongDuocChon = new ArrayList<>();

        // Lấy danh sách các dòng được check
        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean checked = (Boolean) model.getValueAt(i, 0);
            if (checked != null && checked) {
                danhSachDongDuocChon.add(i);
            }
        }

        if (danhSachDongDuocChon.isEmpty()) {
            JOptionPane.showMessageDialog(
                    view,
                    "Vui lòng chọn ít nhất một nhà cung cấp để xuất!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            // Tạo bảng tạm chỉ chứa các dòng được chọn
            JTable tblTam = new JTable(model);
            DefaultTableModel modelTam = new DefaultTableModel(
                    new String[]{"Mã NCC", "Tên nhà cung cấp", "Số điện thoại", 
                                 "Mã số thuế", "Email", "Địa chỉ"}, 0
            );
            
            for (int rowIndex : danhSachDongDuocChon) {
                modelTam.addRow(new Object[]{
                    model.getValueAt(rowIndex, 1),
                    model.getValueAt(rowIndex, 2),
                    model.getValueAt(rowIndex, 3),
                    model.getValueAt(rowIndex, 4),
                    model.getValueAt(rowIndex, 5),
                    model.getValueAt(rowIndex, 6)
                });
            }
            
            tblTam.setModel(modelTam);
            
            utils.NhapXuatFileExcel.xuatBangRaExcel(
                    view,
                    tblTam,
                    "NhaCungCap"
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

    // Đồng bộ trạng thái header
    private void dongBoHeaderKhiRowThayDoi() {
        final DefaultTableModel model = view.getModelBangNCC();
        final JCheckBox chkAll = view.getChkChonTatCaHeader();
        final JTableHeader header = view.getTblNhaCungCap().getTableHeader();

        model.addTableModelListener(new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent e) {
                // Chỉ quan tâm đến cột checkbox (cột 0)
                if (e.getColumn() == 0 || e.getColumn() == TableModelEvent.ALL_COLUMNS) {

                    int rowCount = model.getRowCount();
                    if (rowCount == 0) {
                        chkAll.setSelected(false);
                        header.repaint();
                        return;
                    }

                    boolean tatCaDaChon = true;
                    for (int i = 0; i < rowCount; i++) {
                        Object val = model.getValueAt(i, 0);
                        boolean checked = (val instanceof Boolean) ? (Boolean) val : false;
                        if (!checked) {
                            tatCaDaChon = false;
                            break;
                        }
                    }

                    chkAll.setSelected(tatCaDaChon);
                    header.repaint();
                }
            }
        });
    }
}