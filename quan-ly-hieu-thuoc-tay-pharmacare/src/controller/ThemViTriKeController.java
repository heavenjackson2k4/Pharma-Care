package controller;

import dao.ViTriKeDAO;
import entity.ViTriKe;
import gui.forms.ThemViTriKeForm;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.HeadlessException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ThemViTriKeController {
    private ThemViTriKeForm view;
    private ViTriKeDAO viTriKeDAO;
    private String maViTriKeDangChon;

    // Hàng: chỉ chữ cái IN HOA, 1-2 ký tự (A, B, AA, AB, ...)
    private String regexHang = "^[A-Z]{1,2}$";

    // Placeholder tìm kiếm – phải giống với Form
    private final String placeholderTimKiem = "Tìm theo mã, hàng, cột";

    public ThemViTriKeController(ThemViTriKeForm view) {
        this.view = view;
        this.viTriKeDAO = new ViTriKeDAO();
        this.maViTriKeDangChon = null;
    }

    // =====================================================
    // KIỂM TRA DỮ LIỆU NHẬP FORM
    // =====================================================
    private boolean kiemTraDuLieu() {
        // ===== Kiểm tra mã vị trí kệ =====
        String ma = view.getTxtMaViTriKe().getText().trim();
        if (ma.isEmpty()) {
            JOptionPane.showMessageDialog(view,
                    "Vui lòng nhập mã vị trí kệ!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            view.getTxtMaViTriKe().requestFocus();
            return false;
        }

        if (ma.length() > 10) {
            JOptionPane.showMessageDialog(view,
                    "Mã vị trí kệ tối đa 10 ký tự!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            view.getTxtMaViTriKe().requestFocus();
            return false;
        }

        // ===== Kiểm tra Hàng =====
        String hang = view.getTxtHang().getText().trim();
        if (hang.isEmpty()) {
            JOptionPane.showMessageDialog(view,
                    "Vui lòng nhập hàng!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            view.getTxtHang().requestFocus();
            return false;
        }

        if (!hang.matches(regexHang)) {
            JOptionPane.showMessageDialog(view,
                    "Hàng không hợp lệ!\n" +
                            "- Chỉ cho phép chữ cái IN HOA (A-Z)\n" +
                            "- Độ dài 1 đến 2 ký tự.\n" +
                            "Ví dụ hợp lệ: A, B, AA, AB",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            view.getTxtHang().requestFocus();
            return false;
        }

        // ===== Kiểm tra Cột =====
        String cotText = view.getTxtCot().getText().trim();
        if (cotText.isEmpty()) {
            JOptionPane.showMessageDialog(view,
                    "Vui lòng nhập cột!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            view.getTxtCot().requestFocus();
            return false;
        }

        int cotSo;
        try {
            cotSo = Integer.parseInt(cotText); // chỉ cho số nguyên
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view,
                    "Cột không hợp lệ! Chỉ cho phép số.",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            view.getTxtCot().requestFocus();
            return false;
        }

        if (cotSo < 1 || cotSo > 20) {
            JOptionPane.showMessageDialog(view,
                    "Cột không hợp lệ!\n" +
                            "- Chỉ cho phép số từ 1 đến 20.\n" +
                            "Ví dụ hợp lệ: 1, 2, 10, 20",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            view.getTxtCot().requestFocus();
            return false;
        }

        // ===== Kiểm tra mã đã tồn tại =====
        try {
            if (viTriKeDAO.kiemTraMaTonTai(ma) && !ma.equals(maViTriKeDangChon)) {
                JOptionPane.showMessageDialog(view,
                        "Mã vị trí kệ đã tồn tại trong hệ thống!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
                view.getTxtMaViTriKe().requestFocus();
                return false;
            }
        } catch (HeadlessException | SQLException e) {
            e.printStackTrace();
        }

        // ===== KIỂM TRA VỊ TRÍ (HÀNG + CỘT) ĐÃ TỒN TẠI =====
        try {
            ViTriKe viTriTrung = viTriKeDAO.kiemTraViTriTonTai(hang, cotText);
            if (viTriTrung != null) {
                // Nếu đang cập nhật và vị trí trùng chính là bản ghi đang chọn thì cho phép
                if (maViTriKeDangChon != null && viTriTrung.getMa().equals(maViTriKeDangChon)) {
                    // Không làm gì, cho phép cập nhật
                } else {
                    // Vị trí đã tồn tại và không phải bản ghi đang cập nhật
                    JOptionPane.showMessageDialog(view,
                            "Vị trí (Hàng: " + hang + ", Cột: " + cotText + ") đã tồn tại!\n" +
                                    "Mã vị trí kệ: " + viTriTrung.getMa() + "\n" +
                                    "Vui lòng chọn vị trí khác.",
                            "Thông báo",
                            JOptionPane.WARNING_MESSAGE);
                    view.getTxtHang().requestFocus();
                    return false;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi kiểm tra vị trí: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    // =====================================================
    // LOAD DỮ LIỆU LÊN BẢNG
    // =====================================================

    public void taiDuLieuLenBang() {
        try {
            List<ViTriKe> danhSach = viTriKeDAO.layTatCaViTriKe();
            taiBangTuDanhSach(danhSach);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi tải dữ liệu: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void taiBangTuDanhSach(List<ViTriKe> danhSach) {
        DefaultTableModel mauBang = view.getMauBang();
        mauBang.setRowCount(0);

        for (ViTriKe vtk : danhSach) {
            mauBang.addRow(new Object[]{
                    false,
                    vtk.getMa(),
                    vtk.getHang(),
                    vtk.getCot()
            });
        }

        // Sau khi load bảng, đảm bảo header "chọn tất cả" ở trạng thái untick
        capNhatTrangThaiHeaderAll();
    }

    // =====================================================
    // TÌM KIẾM REALTIME
    // =====================================================

    public void timKiem(String tuKhoa) {
        JTable tbl = view.getTblViTriKe();
        if (tbl.isEditing()) {
            try {
                tbl.getCellEditor().stopCellEditing();
            } catch (Exception ignore) {}
        }

        // Nếu đang hiển thị placeholder -> coi như ô tìm kiếm rỗng
        if (tuKhoa != null && tuKhoa.trim().equals(placeholderTimKiem)) {
            tuKhoa = "";
        }

        List<ViTriKe> ketQua;
        try {
            if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
                ketQua = viTriKeDAO.layTatCaViTriKe();
            } else {
                ketQua = viTriKeDAO.timKiemViTriKe(tuKhoa.trim());
            }
        } catch (SQLException e) {
            e.printStackTrace();
            ketQua = new ArrayList<>();
        }

        taiBangTuDanhSach(ketQua);
        maViTriKeDangChon = null;
    }

    // =====================================================
    // LƯU / THÊM MỚI
    // =====================================================
    public void xuLyLuu() {
        if (!kiemTraDuLieu()) {
            return;
        }

        try {
            ViTriKe vtk = new ViTriKe();
            vtk.setMa(view.getTxtMaViTriKe().getText().trim());
            vtk.setHang(view.getTxtHang().getText().trim());
            vtk.setCot(view.getTxtCot().getText().trim());

            boolean thanhCong = viTriKeDAO.themViTriKe(vtk);
            if (thanhCong) {
                JOptionPane.showMessageDialog(view,
                        "Thêm vị trí kệ thành công!\nMã vị trí kệ: " + vtk.getMa(),
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);
                taiDuLieuLenBang();
                xoaForm();
            } else {
                JOptionPane.showMessageDialog(view,
                        "Thêm vị trí kệ có mã: " + vtk.getMa() + " thất bại",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi thêm vị trí kệ: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void xuLyLuuVaThemMoi() {
        if (!kiemTraDuLieu()) {
            return;
        }
        try {
            xuLyLuu();
            if (!view.getTxtMaViTriKe().getText().trim().isEmpty()) {
                view.getTxtMaViTriKe().requestFocus();
                view.getTxtMaViTriKe().selectAll();
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi thêm vị trí kệ: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================
    // XÓA
    // =====================================================
    public void xuLyXoa() {
        List<String> danhSachMaXoa = new ArrayList<>();
        DefaultTableModel mauBang = view.getMauBang();

        for (int i = 0; i < mauBang.getRowCount(); i++) {
            Boolean isChecked = (Boolean) mauBang.getValueAt(i, 0);
            if (isChecked != null && isChecked) {
                String maVTK = (String) mauBang.getValueAt(i, 1);
                danhSachMaXoa.add(maVTK);
            }
        }

        if (danhSachMaXoa.isEmpty()) {
            if (maViTriKeDangChon == null || maViTriKeDangChon.isEmpty()) {
                JOptionPane.showMessageDialog(view,
                        "Vui lòng chọn vị trí kệ cần xóa!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            danhSachMaXoa.add(maViTriKeDangChon);
        }

        String thongBao = danhSachMaXoa.size() == 1
                ? "Bạn có chắc chắn muốn xóa vị trí kệ này?"
                : "Bạn có chắc chắn muốn xóa " + danhSachMaXoa.size() + " vị trí kệ?";

        int xacNhan = JOptionPane.showConfirmDialog(view,
                thongBao,
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int soLuongXoaThanhCong = viTriKeDAO.xoaNhieuViTriKe(danhSachMaXoa);
            int soLuongXoaThatBai = danhSachMaXoa.size() - soLuongXoaThanhCong;

            if (soLuongXoaThanhCong > 0) {
                String thongBaoKetQua = "Đã xóa " + soLuongXoaThanhCong + " vị trí kệ thành công!";
                if (soLuongXoaThatBai > 0) {
                    thongBaoKetQua += "\n" + soLuongXoaThatBai + " vị trí kệ xóa thất bại (có thể đang được sử dụng)!";
                }
                JOptionPane.showMessageDialog(view,
                        thongBaoKetQua,
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);
                taiDuLieuLenBang();
                xoaForm();
            } else {
                JOptionPane.showMessageDialog(view,
                        "Xóa vị trí kệ thất bại! Vị trí kệ có thể đang được sử dụng trong hệ thống.",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khi xóa vị trí kệ: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi xóa vị trí kệ: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================
    // CẬP NHẬT
    // =====================================================
    public void xuLyCapNhat() {
        if (maViTriKeDangChon == null || maViTriKeDangChon.isEmpty()) {
            JOptionPane.showMessageDialog(view,
                    "Vui lòng chọn vị trí kệ cần cập nhật!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        DefaultTableModel mauBang = view.getMauBang();
        int soDongDuocChon = 0;

        for (int i = 0; i < mauBang.getRowCount(); i++) {
            Boolean daChon = (Boolean) mauBang.getValueAt(i, 0);
            if (daChon != null && daChon) {
                soDongDuocChon++;
            }
        }

        if (soDongDuocChon == 0) {
            JOptionPane.showMessageDialog(view,
                    "Vui lòng chọn vị trí kệ cần cập nhật!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (soDongDuocChon > 1) {
            JOptionPane.showMessageDialog(view,
                    "Chỉ được chọn DUY NHẤT 1 vị trí kệ để cập nhật!\n" +
                            "Hiện tại bạn đang chọn " + soDongDuocChon + " vị trí kệ.",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!kiemTraDuLieu()) {
            return;
        }

        int xacNhan = JOptionPane.showConfirmDialog(view,
                "Bạn có chắc chắn muốn cập nhật thông tin vị trí kệ này?",
                "Xác nhận cập nhật",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            ViTriKe vtk = new ViTriKe();
            vtk.setMa(maViTriKeDangChon);
            vtk.setHang(view.getTxtHang().getText().trim());
            vtk.setCot(view.getTxtCot().getText().trim());

            boolean thanhCong = viTriKeDAO.capNhatViTriKe(vtk);
            if (thanhCong) {
                JOptionPane.showMessageDialog(view,
                        "Cập nhật thông tin vị trí kệ thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);
                taiDuLieuLenBang();
                xoaForm();
                maViTriKeDangChon = null;
            } else {
                JOptionPane.showMessageDialog(view,
                        "Cập nhật thất bại! Vui lòng thử lại.",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi cập nhật vị trí kệ: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================
    // MÃ TỰ ĐỘNG
    // =====================================================
    public String taoMaViTriKeTuDong() {
        try {
            String maMoi = viTriKeDAO.taoMaViTriKeTuDong();
            if (view != null && view.getTxtMaViTriKe() != null) {
                view.getTxtMaViTriKe().setText(maMoi);
            }
            return maMoi;
        } catch (Exception e) {
            e.printStackTrace();
            String macDinh = "VTK000001";
            if (view != null && view.getTxtMaViTriKe() != null) {
                view.getTxtMaViTriKe().setText(macDinh);
            }
            return macDinh;
        }
    }

    // =====================================================
    // FORM
    // =====================================================
    /**
     * Xóa form nhập liệu + reset tìm kiếm (giữ placeholder) + bỏ tick bảng +
     * reload lại full list giống hành vi "Làm mới".
     */
    public void xoaForm() {
        // Reset ô tìm kiếm về placeholder
        if (view.getTxtTimKiem() != null) {
            view.getTxtTimKiem().setText(placeholderTimKiem);
            view.getTxtTimKiem().setForeground(new Color(150, 150, 150));
        }

        // tạo mã mới
        view.getTxtMaViTriKe().setText(taoMaViTriKeTuDong());

        // xóa dữ liệu nhập
        view.getTxtHang().setText("");
        view.getTxtCot().setText("");

        // clear trạng thái dòng đang chọn
        maViTriKeDangChon = null;

        // đảm bảo bảng quay lại full list
        taiDuLieuLenBang();

        // bỏ tick header + repaint
        capNhatTrangThaiHeaderAll();

        // focus lại vào ô mã (hoặc ô Hàng tùy bạn)
        view.getTxtMaViTriKe().requestFocus();
    }

    public void xoaFormKhongXoaCheckbox() {
        view.getTxtMaViTriKe().setText(taoMaViTriKeTuDong());
        view.getTxtHang().setText("");
        view.getTxtCot().setText("");
        maViTriKeDangChon = null;
        view.getTxtMaViTriKe().requestFocus();
    }

    // =====================================================
    // CLICK BẢNG
    // =====================================================
    public void xuLyClickBang() {
        int dong = view.getTblViTriKe().getSelectedRow();
        DefaultTableModel mauBang = view.getMauBang();

        if (dong >= 0) {
            Boolean currentCheck = (Boolean) mauBang.getValueAt(dong, 0);
            if (currentCheck == null) currentCheck = false;

            if (!currentCheck) {
                // Nếu dòng chưa được tick => tick và đổ dữ liệu lên form
                mauBang.setValueAt(true, dong, 0);
                String maVTK = (String) mauBang.getValueAt(dong, 1);
                maViTriKeDangChon = maVTK;

                try {
                    ViTriKe vtk = viTriKeDAO.layViTriKeTheoMa(maVTK);
                    if (vtk != null) {
                        view.getTxtMaViTriKe().setText(vtk.getMa());
                        view.getTxtHang().setText(vtk.getHang());
                        view.getTxtCot().setText(vtk.getCot());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(view,
                            "Lỗi khi tải thông tin vị trí kệ: " + e.getMessage(),
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                }
            } else {
                // Nếu dòng đã tick => bỏ tick
                mauBang.setValueAt(false, dong, 0);

                int dongGanNhat = timDongDuocChonGanNhat();
                if (dongGanNhat != -1) {
                    String maVTK = (String) mauBang.getValueAt(dongGanNhat, 1);
                    maViTriKeDangChon = maVTK;

                    try {
                        ViTriKe vtk = viTriKeDAO.layViTriKeTheoMa(maVTK);
                        if (vtk != null) {
                            view.getTxtMaViTriKe().setText(vtk.getMa());
                            view.getTxtHang().setText(vtk.getHang());
                            view.getTxtCot().setText(vtk.getCot());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(view,
                                "Lỗi khi tải thông tin vị trí kệ: " + e.getMessage(),
                                "Lỗi",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    // không còn dòng nào tick -> reset form (nhưng không đụng checkbox khác)
                    xoaFormKhongXoaCheckbox();
                }
            }

            // Sau mỗi lần click dòng → cập nhật trạng thái header "chọn tất cả"
            capNhatTrangThaiHeaderAll();
        }
    }

    public int timDongDuocChonGanNhat() {
        DefaultTableModel mauBang = view.getMauBang();
        for (int i = mauBang.getRowCount() - 1; i >= 0; i--) {
            Boolean daChon = (Boolean) mauBang.getValueAt(i, 0);
            if (daChon != null && daChon) {
                return i;
            }
        }
        return -1;
    }

    // =====================================================
    // HEADER "CHỌN TẤT CẢ"
    // =====================================================
    private void capNhatTrangThaiHeaderAll() {
        if (view.getChkHeaderAll() == null) return;

        DefaultTableModel mauBang = view.getMauBang();
        boolean allChecked = true;
        boolean anyChecked = false;

        for (int i = 0; i < mauBang.getRowCount(); i++) {
            Boolean daChon = (Boolean) mauBang.getValueAt(i, 0);
            if (daChon != null && daChon) {
                anyChecked = true;
            } else {
                allChecked = false;
            }
        }

        // Nếu tất cả tick và có ít nhất một dòng → header tick
        view.getChkHeaderAll().setSelected(allChecked && anyChecked);

        if (view.getTblViTriKe() != null && view.getTblViTriKe().getTableHeader() != null) {
            view.getTblViTriKe().getTableHeader().repaint();
        }
        if (view.getTblViTriKe() != null) {
            view.getTblViTriKe().repaint();
        }
    }

    // =====================================================
    // DỌN KẾT NỐI
    // =====================================================
    @Override
    protected void finalize() throws Throwable {
        viTriKeDAO.closeConnection();
        super.finalize();
    }
}