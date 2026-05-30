package controller;

import dao.NhomThuocDAO;
import entity.NhomThuoc;
import gui.forms.ThemNhomThuocForm;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ThemNhomThuocController {
    private final ThemNhomThuocForm view;
    private final NhomThuocDAO nhomThuocDAO;

    // Mã nhóm thuốc hiện đang "được chọn để cập nhật"
    private String maNhomThuocDangChon = null;

    // Regex
    private final String regexKhongDau = "^[A-Z][A-Za-z ]*$";
    private final String regexCoDau =
            "^[A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠ" +
            "ÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]" +
            "[A-Za-zÀÁÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠ" +
            "ỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ" +
            "àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễ" +
            "ìíịỉĩòóọỏõôồốộổỗơờớợởỡ" +
            "ùúụủũưừứựửữỳýỵỷỹđ ]*$";

    // Placeholder search (phải giống với bên Form)
    private final String placeholderTimKiem = "Tìm theo mã, tên nhóm thuốc";

    // =====================================================
    // CONSTRUCTOR
    // =====================================================
    public ThemNhomThuocController(ThemNhomThuocForm view) {
        this.view = view;
        this.nhomThuocDAO = new NhomThuocDAO();

        // Load dữ liệu ban đầu
        khoiTaoDuLieu();
    }

    // =====================================================
    // KHỞI TẠO BAN ĐẦU
    // =====================================================
    public void khoiTaoDuLieu() {
        try {
            taoMaTuDong();
            List<NhomThuoc> ds = nhomThuocDAO.layTatCaNhomThuoc();
            taiBangTuDanhSach(ds);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi khởi tạo dữ liệu nhóm thuốc: " + e.getMessage());
        }
    }

    // =====================================================
    // VALIDATE INPUT
    // =====================================================
    private boolean kiemTraDuLieuThemMoi() {
        String ma = view.getTxtMaNhom().getText().trim();
        String ten = view.getTxtTenNhom().getText().trim();

        if (!kiemTraTenNhomThuoc(ten, null)) {
            return false;
        }

        if (ma.isEmpty()) {
            showWarning("Mã nhóm không được để trống!");
            view.getTxtMaNhom().requestFocus();
            return false;
        }
        if (!nhomThuocDAO.kiemTraMaHopLe(ma)) {
            showWarning("Mã nhóm không hợp lệ! Định dạng phải giống NT00000001.");
            view.getTxtMaNhom().requestFocus();
            return false;
        }
        if (nhomThuocDAO.kiemTraMaTonTai(ma)) {
            showWarning("Mã nhóm '" + ma + "' đã tồn tại!");
            view.getTxtMaNhom().requestFocus();
            return false;
        }

        return true;
    }

    private boolean kiemTraDuLieuCapNhat() {
        if (maNhomThuocDangChon == null || maNhomThuocDangChon.isEmpty()) {
            showWarning("Không xác định được nhóm thuốc cần cập nhật!");
            return false;
        }

        String maForm = view.getTxtMaNhom().getText().trim();
        if (!maForm.equals(maNhomThuocDangChon)) {
            showWarning("Không thể đổi mã nhóm thuốc!\nMã gốc: " + maNhomThuocDangChon);
            view.getTxtMaNhom().setText(maNhomThuocDangChon);
            return false;
        }

        String ten = view.getTxtTenNhom().getText().trim();
        if (!kiemTraTenNhomThuoc(ten, maNhomThuocDangChon)) {
            return false;
        }

        return true;
    }

    private boolean kiemTraTenNhomThuoc(String tenNhom, String maLoaiTru) {
        if (tenNhom == null || tenNhom.trim().isEmpty()) {
            showWarning("Vui lòng nhập tên nhóm thuốc!");
            view.getTxtTenNhom().requestFocus();
            return false;
        }

        if (tenNhom.length() > 100) {
            showWarning("Tên nhóm thuốc quá dài! (Tối đa 100 ký tự)");
            view.getTxtTenNhom().requestFocus();
            return false;
        }

        if (!tenNhom.matches(regexKhongDau) && !tenNhom.matches(regexCoDau)) {
            showWarning(
                "Tên nhóm thuốc không hợp lệ!\n" +
                "- Từ đầu tiên phải bắt đầu bằng chữ hoa.\n" +
                "Ví dụ hợp lệ: 'Thuốc Giảm Đau', 'Thuoc Giam Dau', 'Kháng Sinh', 'Khang Sinh'."
            );
            view.getTxtTenNhom().requestFocus();
            return false;
        }

        if (nhomThuocDAO.kiemTraTenTonTai(tenNhom, maLoaiTru)) {
            showWarning("Tên nhóm '" + tenNhom + "' đã tồn tại trong hệ thống!");
            view.getTxtTenNhom().requestFocus();
            return false;
        }

        return true;
    }

    // =====================================================
    // TÌM KIẾM
    // =====================================================
    public void xuLyTimKiem() {
        String tuKhoa = view.getTxtTimKiem().getText();

        // Nếu đang hiển thị placeholder thì coi như ô tìm kiếm rỗng
        if (tuKhoa != null && tuKhoa.trim().equals(placeholderTimKiem)) {
            tuKhoa = "";
        }

        List<NhomThuoc> ds;
        if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
            ds = nhomThuocDAO.layTatCaNhomThuoc();
        } else {
            ds = nhomThuocDAO.timKiemNhomThuoc(tuKhoa.trim());
        }

        taiBangTuDanhSach(ds);
    }

    // =====================================================
    // LOAD BẢNG
    // =====================================================
    private void taiBangTuDanhSach(List<NhomThuoc> danhSach) {
        DefaultTableModel mauBang = view.getMauBang();
        mauBang.setRowCount(0);

        for (NhomThuoc nhomThuoc : danhSach) {
            mauBang.addRow(new Object[]{
                    false,
                    nhomThuoc.getMa(),
                    nhomThuoc.getTenNhomThuoc() != null ? nhomThuoc.getTenNhomThuoc() : ""
            });
        }
    }

    public void taiDuLieuLenBang() {
        List<NhomThuoc> ds = nhomThuocDAO.layTatCaNhomThuoc();
        taiBangTuDanhSach(ds);
    }

    // =====================================================
    // CLICK BẢNG
    // =====================================================
    public void xuLyClickBang() throws SQLException {
        int dong = view.getTblNhomThuoc().getSelectedRow();
        if (dong < 0) return;

        DefaultTableModel mauBang = view.getMauBang();
        Boolean currentCheck = (Boolean) mauBang.getValueAt(dong, 0);
        if (currentCheck == null) currentCheck = false;

        if (!currentCheck) {
            // chọn dòng này
            mauBang.setValueAt(true, dong, 0);

            String maNhom = (String) mauBang.getValueAt(dong, 1);
            maNhomThuocDangChon = maNhom;

            NhomThuoc nhomThuoc = nhomThuocDAO.layNhomThuocTheoMa(maNhom);
            if (nhomThuoc != null) {
                view.getTxtMaNhom().setText(nhomThuoc.getMa());
                view.getTxtTenNhom().setText(
                        nhomThuoc.getTenNhomThuoc() != null ? nhomThuoc.getTenNhomThuoc() : ""
                );
            }

        } else {
            // bỏ chọn dòng này
            mauBang.setValueAt(false, dong, 0);

            int dongGanNhat = timDongDuocChonGanNhat();
            if (dongGanNhat != -1) {
                String maNhom = (String) mauBang.getValueAt(dongGanNhat, 1);
                maNhomThuocDangChon = maNhom;

                NhomThuoc nhomThuoc = nhomThuocDAO.layNhomThuocTheoMa(maNhom);
                if (nhomThuoc != null) {
                    view.getTxtMaNhom().setText(nhomThuoc.getMa());
                    view.getTxtTenNhom().setText(
                            nhomThuoc.getTenNhomThuoc() != null ? nhomThuoc.getTenNhomThuoc() : ""
                    );
                }
            } else {
                xoaFormKhongXoaCheckbox();
            }
        }
    }

    private int timDongDuocChonGanNhat() {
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
    // LƯU (THÊM MỚI)
    // =====================================================
    public void xuLyLuu() {
        if (maNhomThuocDangChon != null && !maNhomThuocDangChon.isEmpty()) {
            showWarning(
                "Bạn đang ở chế độ cập nhật!\n" +
                "Vui lòng dùng 'Cập nhật' hoặc bấm 'Làm mới' để thêm mới."
            );
            return;
        }

        if (!kiemTraDuLieuThemMoi()) {
            return;
        }

        String maNhom = view.getTxtMaNhom().getText().trim();
        String tenNhom = view.getTxtTenNhom().getText().trim();

        NhomThuoc nhomThuoc = new NhomThuoc();
        nhomThuoc.setMa(maNhom);
        nhomThuoc.setTenNhomThuoc(tenNhom);

        boolean ok = nhomThuocDAO.themNhomThuoc(nhomThuoc);
        if (ok) {
            showInfo("Thêm nhóm thuốc thành công!\nMã: " + maNhom);

            taiDuLieuLenBang();
            xoaFormSauLuu();
        } else {
            showError("Thêm nhóm thuốc thất bại!");
        }
    }

    public void xuLyLuuVaThemMoi() {
        xuLyLuu();
        view.getTxtTenNhom().requestFocus();
        view.getTxtTenNhom().selectAll();
    }

    // =====================================================
    // CẬP NHẬT
    // =====================================================
    public void xuLyCapNhat() {
        if (maNhomThuocDangChon == null || maNhomThuocDangChon.isEmpty()) {
            showWarning("Vui lòng chọn nhóm thuốc cần cập nhật!");
            return;
        }

        int soDongDuocChon = demSoDongDuocChon();
        if (soDongDuocChon == 0) {
            showWarning("Vui lòng chọn nhóm thuốc cần cập nhật!");
            return;
        }
        if (soDongDuocChon > 1) {
            showWarning(
                "Chỉ được chọn DUY NHẤT 1 nhóm thuốc để cập nhật!\n" +
                "Hiện tại bạn đang chọn " + soDongDuocChon + " nhóm thuốc."
            );
            return;
        }

        if (!kiemTraDuLieuCapNhat()) {
            return;
        }

        int xacNhan = JOptionPane.showConfirmDialog(
                view,
                "Bạn có chắc chắn muốn cập nhật thông tin nhóm thuốc này?",
                "Xác nhận cập nhật",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            NhomThuoc nhomHienTai = nhomThuocDAO.layNhomThuocTheoMa(maNhomThuocDangChon);
            if (nhomHienTai == null) {
                showError("Không tìm thấy nhóm thuốc trong hệ thống!");
                return;
            }

            NhomThuoc nhomThuoc = new NhomThuoc();
            nhomThuoc.setMa(maNhomThuocDangChon);
            nhomThuoc.setTenNhomThuoc(view.getTxtTenNhom().getText().trim());

            boolean ok = nhomThuocDAO.capNhatNhomThuoc(nhomThuoc);
            if (ok) {
                showInfo("Cập nhật thông tin nhóm thuốc thành công!");
                taiDuLieuLenBang();
                xoaFormSauLuu();
                maNhomThuocDangChon = null;
            } else {
                showError("Cập nhật thất bại! Vui lòng thử lại.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi khi cập nhật nhóm thuốc: " + e.getMessage());
        }
    }

    // =====================================================
    // XÓA
    // =====================================================
    public void xuLyXoa() {
        List<String> dsMaCanXoa = layDanhSachMaDuocChon();

        if (dsMaCanXoa.isEmpty()) {
            if (maNhomThuocDangChon == null || maNhomThuocDangChon.isEmpty()) {
                showWarning("Vui lòng chọn nhóm thuốc cần xóa!");
                return;
            }
            dsMaCanXoa.add(maNhomThuocDangChon);
        }

        String thongBao = (dsMaCanXoa.size() == 1)
                ? "Bạn có chắc chắn muốn xóa nhóm thuốc này?"
                : "Bạn có chắc chắn muốn xóa " + dsMaCanXoa.size() + " nhóm thuốc?";

        int xacNhan = JOptionPane.showConfirmDialog(
                view,
                thongBao,
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int soLuongXoaThanhCong;
            int soLuongXoaThatBai;

            if (dsMaCanXoa.size() > 1) {
                soLuongXoaThanhCong = nhomThuocDAO.xoaNhieuNhomThuoc(dsMaCanXoa);
                soLuongXoaThatBai = dsMaCanXoa.size() - soLuongXoaThanhCong;
            } else {
                boolean thanhCong = nhomThuocDAO.xoaNhomThuoc(dsMaCanXoa.get(0));
                soLuongXoaThanhCong = thanhCong ? 1 : 0;
                soLuongXoaThatBai = thanhCong ? 0 : 1;
            }

            if (soLuongXoaThanhCong > 0) {
                String msg = "Đã xóa " + soLuongXoaThanhCong + " nhóm thuốc thành công!";
                if (soLuongXoaThatBai > 0) {
                    msg += "\n" + soLuongXoaThatBai + " nhóm thuốc xóa thất bại (có thể đang được sử dụng)!";
                }
                showInfo(msg);

                taiDuLieuLenBang();
                xoaFormSauLuu();
            } else {
                showError("Xóa nhóm thuốc thất bại! Có thể nhóm đang được sử dụng trong hệ thống.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi khi xóa nhóm thuốc: " + e.getMessage());
        }
    }

    // =====================================================
    // FORM / TRẠNG THÁI
    // =====================================================
    public void taoMaTuDong() {
        try {
            String maMoi = nhomThuocDAO.taoMaNhomThuocTuDong();
            view.getTxtMaNhom().setText(maMoi);
        } catch (SQLException e) {
            e.printStackTrace();
            view.getTxtMaNhom().setText("NT00000001");
        }
    }

    public void xoaForm() throws SQLException {
        maNhomThuocDangChon = null;

        // Làm trống ô tìm kiếm (Form sẽ set placeholder lại sau)
        view.getTxtTimKiem().setText("");

        // load lại full danh sách ban đầu
        taiDuLieuLenBang();

        // tạo mã tự động mới và clear field nhập
        taoMaTuDong();
        view.getTxtTenNhom().setText("");

        // bỏ tick tất cả checkbox trong bảng
        DefaultTableModel mauBang = view.getMauBang();
        for (int i = 0; i < mauBang.getRowCount(); i++) {
            mauBang.setValueAt(false, i, 0);
        }

        // ===== FIX: UNCHECK HEADER + REPAINT =====
        if (view.getChkHeaderAll() != null) {
            view.getChkHeaderAll().setSelected(false);
            if (view.getTblNhomThuoc() != null &&
                view.getTblNhomThuoc().getTableHeader() != null) {
                view.getTblNhomThuoc().getTableHeader().repaint();
            }
        }
        if (view.getTblNhomThuoc() != null) {
            view.getTblNhomThuoc().repaint();
        }
        // ===== HẾT FIX =====

        view.getTxtTenNhom().requestFocus();
    }

    public void xoaFormKhongXoaCheckbox() {
        taoMaTuDong();
        view.getTxtTenNhom().setText("");

        maNhomThuocDangChon = null;
        view.getTxtTenNhom().requestFocus();
    }

    private void xoaFormSauLuu() {
        DefaultTableModel mauBang = view.getMauBang();

        taoMaTuDong();
        view.getTxtTenNhom().setText("");

        for (int i = 0; i < mauBang.getRowCount(); i++) {
            mauBang.setValueAt(false, i, 0);
        }

        // ===== FIX: UNCHECK HEADER + REPAINT SAU LƯU/XÓA/CẬP NHẬT =====
        if (view.getChkHeaderAll() != null) {
            view.getChkHeaderAll().setSelected(false);
            if (view.getTblNhomThuoc() != null &&
                view.getTblNhomThuoc().getTableHeader() != null) {
                view.getTblNhomThuoc().getTableHeader().repaint();
            }
        }
        if (view.getTblNhomThuoc() != null) {
            view.getTblNhomThuoc().repaint();
        }
        // ===== HẾT FIX =====

        maNhomThuocDangChon = null;
        view.getTxtTenNhom().requestFocus();
    }

    // =====================================================
    // TIỆN ÍCH ĐẾM / LẤY DANH SÁCH CHỌN
    // =====================================================
    private int demSoDongDuocChon() {
        DefaultTableModel mauBang = view.getMauBang();
        int count = 0;
        for (int i = 0; i < mauBang.getRowCount(); i++) {
            Boolean daChon = (Boolean) mauBang.getValueAt(i, 0);
            if (daChon != null && daChon) {
                count++;
            }
        }
        return count;
    }

    private List<String> layDanhSachMaDuocChon() {
        DefaultTableModel mauBang = view.getMauBang();
        List<String> ds = new ArrayList<>();
        for (int i = 0; i < mauBang.getRowCount(); i++) {
            Boolean daChon = (Boolean) mauBang.getValueAt(i, 0);
            if (daChon != null && daChon) {
                String maNhom = (String) mauBang.getValueAt(i, 1);
                ds.add(maNhom);
            }
        }
        return ds;
    }

    // =====================================================
    // POPUP TIỆN ÍCH
    // =====================================================
    private void showInfo(String message) {
        JOptionPane.showMessageDialog(view, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(view, message, "Thông báo", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    protected void finalize() throws Throwable {
        nhomThuocDAO.closeConnection();
        super.finalize();
    }
}
