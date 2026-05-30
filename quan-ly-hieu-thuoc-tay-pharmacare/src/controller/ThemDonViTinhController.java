package controller;

import dao.DonViTinhDAO;
import entity.DonViTinh;
import gui.forms.ThemDonViTinhForm;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.List;

public class ThemDonViTinhController {
    private ThemDonViTinhForm view;
    private DonViTinhDAO donViTinhDAO;
    private String maDonViTinhDangChon;
    
    // Regex 1: Chỉ chữ KHÔNG DẤU (A-Z, a-z)
    private String regexKhongDau = "([A-Z][a-z]+)(\\s[A-Z][a-z]+)*";

    // Regex 2: Hỗ trợ tiếng Việt CÓ DẤU
    private String regexCoDau = "([A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]" +
            "[a-zàáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ]+)" +
            "(\\s[A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]" +
            "[a-zàáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ]+)*";

    public ThemDonViTinhController(ThemDonViTinhForm view) {
        this.view = view;
        this.donViTinhDAO = new DonViTinhDAO();
        this.maDonViTinhDangChon = null;
    }

    // =====================================================
    // KIỂM TRA DỮ LIỆU
    // =====================================================

    private boolean kiemTraDuLieu() {
        // Kiểm tra tên đơn vị tính
        String tenDVT = view.getTxtTenDonViTinh().getText().trim();
        if (tenDVT.isEmpty()) {
            JOptionPane.showMessageDialog(view,
                    "Vui lòng nhập tên đơn vị tính!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            view.getTxtTenDonViTinh().requestFocus();
            return false;
        }

        // Kiểm tra định dạng tên
        if (!tenDVT.matches(regexKhongDau) && !tenDVT.matches(regexCoDau)) {
            JOptionPane.showMessageDialog(view,
                    "Tên đơn vị tính không hợp lệ!\n" +
                            "Mỗi từ phải bắt đầu bằng chữ hoa, theo sau là chữ thường.\n" +
                            "(Ví dụ: Kg, Lon, Lốc, Hộp Nhỏ)",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            view.getTxtTenDonViTinh().requestFocus();
            return false;
        }

        // Kiểm tra độ dài tên
        if (tenDVT.length() > 100) {
            JOptionPane.showMessageDialog(view,
                    "Tên đơn vị tính quá dài! (Tối đa 100 ký tự)",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            view.getTxtTenDonViTinh().requestFocus();
            return false;
        }

        // Kiểm tra tỷ lệ quy đổi
        String tyLeQuyDoiStr = view.getTxtTyLeQuyDoi().getText().trim();
        if (!tyLeQuyDoiStr.isEmpty()) {
            try {
                int tyLeQuyDoi = Integer.parseInt(tyLeQuyDoiStr);

                if (tyLeQuyDoi <= 0) {
                    JOptionPane.showMessageDialog(view,
                            "Tỷ lệ quy đổi phải lớn hơn 0!",
                            "Thông báo",
                            JOptionPane.WARNING_MESSAGE);
                    view.getTxtTyLeQuyDoi().requestFocus();
                    return false;
                }

                if (tyLeQuyDoi >= 200) {
                    JOptionPane.showMessageDialog(view,
                            "Tỷ lệ quy đổi phải nhỏ hơn 200!",
                            "Thông báo",
                            JOptionPane.WARNING_MESSAGE);
                    view.getTxtTyLeQuyDoi().requestFocus();
                    return false;
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(view,
                        "Tỷ lệ quy đổi phải là số nguyên!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
                view.getTxtTyLeQuyDoi().requestFocus();
                return false;
            }
        } else {
            JOptionPane.showMessageDialog(view,
                    "Tỷ lệ quy đổi không được trống",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            view.getTxtTyLeQuyDoi().requestFocus();
            return false;
        }

        return true;
    }

    // =====================================================
    // LOAD / HIỂN THỊ DỮ LIỆU LÊN BẢNG
    // =====================================================

    public void taiDuLieuLenBang() {
        try {
            List<DonViTinh> danhSach = donViTinhDAO.layTatCaDonViTinh();
            taiBangTuDanhSach(danhSach);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi tải dữ liệu: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Hiển thị danh sách đơn vị tính lên bảng
     */
    private void taiBangTuDanhSach(List<DonViTinh> danhSach) {
        DefaultTableModel mauBang = view.getMauBang();
        mauBang.setRowCount(0); // clear bảng

        for (DonViTinh dvt : danhSach) {
            mauBang.addRow(new Object[]{
                    false,
                    dvt.getMa(),
                    dvt.getTenDonViTinh() != null ? dvt.getTenDonViTinh() : "",
                    dvt.getTyLeQuyDoi()
            });
        }
    }

    // =====================================================
    // TÌM KIẾM REALTIME (GÕ TỚI ĐÂU LỌC TỚI ĐÓ)
    // =====================================================

    /**
     * Tìm kiếm đơn vị tính theo từ khóa realtime
     * Hỗ trợ tìm theo: Mã, Tên đơn vị tính, Tỷ lệ quy đổi
     * 
     * @param tuKhoa Từ khóa tìm kiếm
     */
    public void timKiem(String tuKhoa) {
        List<DonViTinh> ketQua;

        if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
            // Ô tìm kiếm rỗng -> hiển thị toàn bộ danh sách
            ketQua = donViTinhDAO.layTatCaDonViTinh();
        } else {
            // Có từ khóa -> tìm kiếm trong database
            ketQua = donViTinhDAO.timKiemDonViTinh(tuKhoa.trim());
        }

        // Hiển thị kết quả lên bảng
        taiBangTuDanhSach(ketQua);

        // KHÔNG reset form, KHÔNG đổi focus nữa
        // -> chỉ clear trạng thái chọn dòng vì sau khi lọc bảng thì index cũ có thể không còn hợp lệ
        maDonViTinhDangChon = null;
    }



    // =====================================================
    // LƯU / CẬP NHẬT / XÓA
    // =====================================================

    public void xuLyLuu() {
        if (!kiemTraDuLieu()) {
            return;
        }

        try {
            String tenDVT = view.getTxtTenDonViTinh().getText().trim();
            if (!tenDVT.isEmpty() && donViTinhDAO.kiemTraTenTonTai(tenDVT, null)) {
                JOptionPane.showMessageDialog(view,
                        "Tên đơn vị tính đã tồn tại trong hệ thống!\nVui lòng nhập tên khác.",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
                view.getTxtTenDonViTinh().requestFocus();
                return;
            }

            DonViTinh dvt = new DonViTinh();

            // luôn xin mã mới từ DB để tránh trùng
            String maDVT = donViTinhDAO.taoMaDonViTinhTuDong();
            dvt.setMa(maDVT);

            dvt.setTenDonViTinh(tenDVT);

            String tyLeQuyDoiStr = view.getTxtTyLeQuyDoi().getText().trim();
            if (!tyLeQuyDoiStr.isEmpty()) {
                try {
                    Integer tyLeQuyDoi = Integer.parseInt(tyLeQuyDoiStr);
                    dvt.setTyLeQuyDoi(tyLeQuyDoi);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(view,
                            "Tỷ lệ quy đổi phải là số nguyên!",
                            "Thông báo",
                            JOptionPane.WARNING_MESSAGE);
                    view.getTxtTyLeQuyDoi().requestFocus();
                    return;
                }
            }

            boolean thanhCong = donViTinhDAO.themDonViTinh(dvt);
            if (thanhCong) {
                JOptionPane.showMessageDialog(view,
                        "Thêm đơn vị tính thành công!\nMã đơn vị tính: " + maDVT,
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);

                // reload full list
                taiDuLieuLenBang();

                // clear form + tạo mã mới khác
                xoaForm();
            } else {
                JOptionPane.showMessageDialog(view,
                        "Thêm đơn vị tính thất bại!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi thêm đơn vị tính: " + e.getMessage(),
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
            if (!view.getTxtTenDonViTinh().getText().trim().isEmpty()) {
                view.getTxtTenDonViTinh().requestFocus();
                view.getTxtTenDonViTinh().selectAll();
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi thêm đơn vị tính: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void xuLyXoa() {
        List<String> danhSachMaXoa = new ArrayList<>();
        DefaultTableModel mauBang = view.getMauBang();

        for (int i = 0; i < mauBang.getRowCount(); i++) {
            Boolean isChecked = (Boolean) mauBang.getValueAt(i, 0);
            if (isChecked != null && isChecked) {
                String maDVT = (String) mauBang.getValueAt(i, 1);
                danhSachMaXoa.add(maDVT);
            }
        }

        if (danhSachMaXoa.isEmpty()) {
            if (maDonViTinhDangChon == null || maDonViTinhDangChon.isEmpty()) {
                JOptionPane.showMessageDialog(view,
                        "Vui lòng chọn đơn vị tính cần xóa!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            danhSachMaXoa.add(maDonViTinhDangChon);
        }

        String thongBao = danhSachMaXoa.size() == 1
                ? "Bạn có chắc chắn muốn xóa đơn vị tính này?"
                : "Bạn có chắc chắn muốn xóa " + danhSachMaXoa.size() + " đơn vị tính?";

        int xacNhan = JOptionPane.showConfirmDialog(view,
                thongBao,
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int soLuongXoaThanhCong = 0;
            int soLuongXoaThatBai = 0;

            if (danhSachMaXoa.size() > 1) {
                soLuongXoaThanhCong = donViTinhDAO.xoaNhieuDonViTinh(danhSachMaXoa);
                soLuongXoaThatBai = danhSachMaXoa.size() - soLuongXoaThanhCong;
            } else {
                boolean thanhCong = donViTinhDAO.xoaDonViTinh(danhSachMaXoa.get(0));
                soLuongXoaThanhCong = thanhCong ? 1 : 0;
                soLuongXoaThatBai = thanhCong ? 0 : 1;
            }

            if (soLuongXoaThanhCong > 0) {
                String thongBaoKetQua = "Đã xóa " + soLuongXoaThanhCong + " đơn vị tính thành công!";
                if (soLuongXoaThatBai > 0) {
                    thongBaoKetQua += "\n" + soLuongXoaThatBai + " đơn vị tính xóa thất bại (có thể đang được sử dụng)!";
                }
                JOptionPane.showMessageDialog(view,
                        thongBaoKetQua,
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);

                // reload list
                taiDuLieuLenBang();

                // reset form
                xoaForm();
            } else {
                JOptionPane.showMessageDialog(view,
                        "Xóa đơn vị tính thất bại! Đơn vị tính có thể đang được sử dụng trong hệ thống.",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            System.err.println("Lỗi khi xóa đơn vị tính: " + e.getMessage());
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi xóa đơn vị tính: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void xuLyCapNhat() {
        if (maDonViTinhDangChon == null || maDonViTinhDangChon.isEmpty()) {
            JOptionPane.showMessageDialog(view,
                    "Vui lòng chọn đơn vị tính cần cập nhật!",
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
                    "Vui lòng chọn đơn vị tính cần cập nhật!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (soDongDuocChon > 1) {
            JOptionPane.showMessageDialog(view,
                    "Chỉ được chọn DUY NHẤT 1 đơn vị tính để cập nhật!\n" +
                            "Hiện tại bạn đang chọn " + soDongDuocChon + " đơn vị tính.",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!kiemTraDuLieu()) {
            return;
        }

        int xacNhan = JOptionPane.showConfirmDialog(view,
                "Bạn có chắc chắn muốn cập nhật thông tin đơn vị tính này?",
                "Xác nhận cập nhật",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            DonViTinh dvtHienTai = donViTinhDAO.layDonViTinhTheoMa(maDonViTinhDangChon);
            if (dvtHienTai == null) {
                JOptionPane.showMessageDialog(view,
                        "Không tìm thấy đơn vị tính trong hệ thống!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            DonViTinh dvt = new DonViTinh();
            dvt.setMa(maDonViTinhDangChon);
            dvt.setTenDonViTinh(view.getTxtTenDonViTinh().getText().trim());

            String tyLeQuyDoiText = view.getTxtTyLeQuyDoi().getText().trim();
            if (!tyLeQuyDoiText.isEmpty()) {
                try {
                    int tyLeQuyDoi = Integer.parseInt(tyLeQuyDoiText);
                    dvt.setTyLeQuyDoi(tyLeQuyDoi);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(view,
                            "Tỷ lệ quy đổi phải là số nguyên!",
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            boolean thanhCong = donViTinhDAO.capNhatDonViTinh(dvt);
            if (thanhCong) {
                JOptionPane.showMessageDialog(view,
                        "Cập nhật thông tin đơn vị tính thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);

                // reload và reset
                taiDuLieuLenBang();
                xoaForm();
                maDonViTinhDangChon = null;
            } else {
                JOptionPane.showMessageDialog(view,
                        "Cập nhật thất bại! Vui lòng thử lại.",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi cập nhật đơn vị tính: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================
    // MÃ TỰ ĐỘNG
    // =====================================================

    public String taoMaDonViTinhTuDong() {
        try {
            return donViTinhDAO.taoMaDonViTinhTuDong();
        } catch (Exception e) {
            e.printStackTrace();
            return "DVT000001";
        }
    }

    public void taoMaTuDong() {
        String maMoi = "DVT0000001";
        int soThuTu = 1;

        while (donViTinhDAO.kiemTraMaTonTai(maMoi)) {
            soThuTu++;
            maMoi = String.format("DVT%07d", soThuTu);
        }

        view.getTxtMaDonViTinh().setText(maMoi);
    }

    // =====================================================
    // FORM / CLICK BẢNG
    // =====================================================

    /**
     * Làm mới form + tạo mã mới + clear tìm kiếm + bỏ chọn checkbox
     * -> dùng cho nút "Làm mới"
     */
    public void xoaForm() {
        // Clear ô tìm kiếm => bảng sẽ tự lọc lại full nhờ DocumentListener realtime
        if (view.getTxtTimKiem() != null) {
            view.datPlaceholderTimKiem();
        }

        // Tạo mã mới khác mã cũ
        view.getTxtMaDonViTinh().setText(donViTinhDAO.taoMaDonViTinhTuDong());

        // Xóa dữ liệu nhập
        view.getTxtTenDonViTinh().setText("");
        view.getTxtTyLeQuyDoi().setText("");

        // Bỏ tick tất cả checkbox
        DefaultTableModel mauBang = view.getMauBang();
        for (int i = 0; i < mauBang.getRowCount(); i++) {
            mauBang.setValueAt(false, i, 0);
        }
        
        // Bỏ tick checkbox header và repaint
        if (view.getChkChonTatCa() != null) {
            view.getChkChonTatCa().setSelected(false);
            // QUAN TRỌNG: Repaint header để hiển thị thay đổi
            view.getTblDonViTinh().getTableHeader().repaint();
        }

        // Clear trạng thái dòng đang chọn
        maDonViTinhDangChon = null;

        // Focus lại tên
        view.getTxtTenDonViTinh().requestFocus();

        // Bảng sau khi xóaForm phải quay lại full list nếu DocumentListener chưa kịp chạy
        taiDuLieuLenBang();
    }
    
    private void capNhatTrangThaiCheckboxHeader() {
        DefaultTableModel mauBang = view.getMauBang();
        if (mauBang.getRowCount() == 0) {
            view.getChkChonTatCa().setSelected(false);
            return;
        }
        
        boolean tatCaDaChon = true;
        for (int i = 0; i < mauBang.getRowCount(); i++) {
            Boolean daChon = (Boolean) mauBang.getValueAt(i, 0);
            if (daChon == null || !daChon) {
                tatCaDaChon = false;
                break;
            }
        }
        view.getChkChonTatCa().setSelected(tatCaDaChon);
    }


    public void xoaFormKhongXoaCheckbox() {
        view.getTxtMaDonViTinh().setText(donViTinhDAO.taoMaDonViTinhTuDong());
        view.getTxtTenDonViTinh().setText("");
        view.getTxtTyLeQuyDoi().setText("");
        maDonViTinhDangChon = null;
        view.getTxtTenDonViTinh().requestFocus();
    }

    public void xuLyClickBang() {
        int dong = view.getTblDonViTinh().getSelectedRow();
        DefaultTableModel mauBang = view.getMauBang();
        if (dong >= 0) {
            Boolean currentCheck = (Boolean) mauBang.getValueAt(dong, 0);
            if (!currentCheck) {
                mauBang.setValueAt(true, dong, 0);
                String maDVT = (String) mauBang.getValueAt(dong, 1);
                maDonViTinhDangChon = maDVT;
                try {
                    DonViTinh dvt = donViTinhDAO.layDonViTinhTheoMa(maDVT);
                    if (dvt != null) {
                        view.getTxtMaDonViTinh().setText(dvt.getMa());
                        view.getTxtTenDonViTinh().setText(dvt.getTenDonViTinh() != null ? dvt.getTenDonViTinh() : "");
                        view.getTxtTyLeQuyDoi().setText(String.valueOf(dvt.getTyLeQuyDoi()));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(view,
                            "Lỗi khi tải thông tin đơn vị tính: " + e.getMessage(),
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                }
            } else {
                mauBang.setValueAt(false, dong, 0);
                int dongGanNhat = timDongDuocChonGanNhat();
                if (dongGanNhat != -1) {
                    String maDVT = (String) mauBang.getValueAt(dongGanNhat, 1);
                    maDonViTinhDangChon = maDVT;
                    try {
                        DonViTinh dvt = donViTinhDAO.layDonViTinhTheoMa(maDVT);
                        if (dvt != null) {
                            view.getTxtMaDonViTinh().setText(dvt.getMa());
                            view.getTxtTenDonViTinh().setText(dvt.getTenDonViTinh() != null ? dvt.getTenDonViTinh() : "");
                            view.getTxtTyLeQuyDoi().setText(String.valueOf(dvt.getTyLeQuyDoi()));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(view,
                                "Lỗi khi tải thông tin đơn vị tính: " + e.getMessage(),
                                "Lỗi",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    xoaFormKhongXoaCheckbox();
                }
            }
            // Cập nhật trạng thái checkbox header sau khi click
            capNhatTrangThaiCheckboxHeader();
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
    // CLEANUP
    // =====================================================
    @Override
    protected void finalize() throws Throwable {
        donViTinhDAO.closeConnection();
        super.finalize();
    }
}