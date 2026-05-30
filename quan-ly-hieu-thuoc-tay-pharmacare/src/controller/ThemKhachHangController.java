package controller;

import dao.KhachHangDAO;
import entity.KhachHang;
import gui.forms.ThemKhachHangForm;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.JFileChooser;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

// Apache POI
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Controller xử lý nghiệp vụ Khách Hàng - MVC Pattern
 */
public class ThemKhachHangController {

    private static final Logger LOGGER = Logger.getLogger(ThemKhachHangController.class.getName());

    // ==================== CONSTANTS REGEX ====================
    // Tên có dấu hoặc không dấu, mỗi từ viết hoa chữ cái đầu
    private static final String REGEX_TEN_CO_DAU =
        "([A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]" +
        "[a-zàáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ]+)" +
        "(\\s[A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]" +
        "[a-zàáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ]*)*";

    private static final String REGEX_TEN_KHONG_DAU = "^[A-Z][a-z]+(\\s[A-Z][a-z]*)*$";

    // SĐT VN: 10 số, bắt đầu bằng 0
    private static final String REGEX_SDT = "^0\\d{9}$";

    // Email chuẩn cơ bản
//    private static final String REGEX_EMAIL = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    
    private static final String REGEX_EMAIL = "^[A-Za-z0-9+_.-]+@(gmail|iuh|outlook)\\.(com|vn|edu\\.vn)$";

    // Mã khách hàng chuẩn KH00000001 (10 ký tự: "KH" + 8 số)
    private static final String REGEX_MA_KH = "^KH\\d{8}$";

    private boolean dangHienThiKhachHangDaXoa = false;

    // Giới hạn độ dài
    private static final int TEN_MIN_LENGTH = 2;
    private static final int TEN_MAX_LENGTH = 200;
    private static final int EMAIL_MAX_LENGTH = 100;
    private static final int DIA_CHI_MAX_LENGTH = 300;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Tier
    private static final int DIEM_KIM_CUONG = 10000;
    private static final int DIEM_VANG = 5000;
    private static final int DIEM_BAC = 2000;

    private final KhachHangDAO dao;
    private final ThemKhachHangForm view;

	 // ==== CỘT EXCEL ====
	 // A: Mã KH
	 // B: Họ tên
	 // C: SĐT
	 // D: Giới tính
	 // E: Ngày tham gia
	 // F: Ngày sinh
	 // G: Điểm tích lũy
	 // H: Hạng
	 // I: Email
	 // J: Địa chỉ
	 private static final int COL_MA          = 0;
	 private static final int COL_HOTEN       = 1;
	 private static final int COL_SDT         = 2;
	 private static final int COL_GIOITINH    = 3;
	 private static final int COL_NGAYTG      = 4;
	 private static final int COL_NGAYSINH    = 5;
	 private static final int COL_DIEM        = 6;
	 private static final int COL_HANG        = 7;
	 private static final int COL_EMAIL       = 8;
	 private static final int COL_DIACHI      = 9;


    // ==================== CONSTRUCTOR ====================
    public ThemKhachHangController(ThemKhachHangForm view) {
        this.view = view;
        this.dao = new KhachHangDAO();
    }

    // ==================== GETTER DAO CHO VIEW ====================
    public KhachHangDAO getDao() {
        return dao;
    }

    // ==================== VALIDATION SUPPORT ====================

    public static class KetQuaKiemTra {
        public final boolean hopLe;
        public final String thongBaoLoi;
        public final String truongLoi;

        public static KetQuaKiemTra thanhCong() {
            return new KetQuaKiemTra(true, null, null);
        }

        public static KetQuaKiemTra thatBai(String loi, String truong) {
            return new KetQuaKiemTra(false, loi, truong);
        }

        private KetQuaKiemTra(boolean hopLe, String thongBaoLoi, String truongLoi) {
            this.hopLe = hopLe;
            this.thongBaoLoi = thongBaoLoi;
            this.truongLoi = truongLoi;
        }
    }

    /**
     * Kiểm tra toàn bộ form hiện tại của view
     */
    public KetQuaKiemTra kiemTraDuLieuForm() {
        String maKH = view.getTxtMaKhachHang().getText().trim();
        String tenKH = view.getTxtTenKhachHang().getText().trim();
        String sdt = view.getTxtSoDienThoai().getText().trim();
        String email = view.getTxtEmail().getText().trim();
        String diaChi = view.getTxtDiaChi().getText().trim();
        String gioiTinh = view.getRdoNam().isSelected() ? "Nam" :
                          view.getRdoNu().isSelected() ? "Nữ" : "";
        java.util.Date ngaySinh = view.getTxtNgaySinh().getDate();
        java.util.Date ngayThamGia = view.getTxtNgayThamGia().getDate();

        return kiemTraDuLieu(maKH, tenKH, sdt, email, diaChi, gioiTinh, ngaySinh, ngayThamGia);
    }

    /**
     * Validate 1 khách hàng (dùng chung cho form và import excel)
     */
    private KetQuaKiemTra kiemTraDuLieu(String maKH,
                                        String tenKH,
                                        String sdt,
                                        String email,
                                        String diaChi,
                                        String gioiTinh,
                                        java.util.Date ngaySinh,
                                        java.util.Date ngayThamGia) {

        // (a) Mã KH (nếu có, ví dụ từ Excel nhập tay)
        if (maKH != null && !maKH.isEmpty()) {
            if (!maKH.matches(REGEX_MA_KH)) {
                return KetQuaKiemTra.thatBai(
                    "Mã KH không hợp lệ! Định dạng phải như KH00000001",
                    "maKH"
                );
            }
        }

        // (b) Tên KH
        KetQuaKiemTra ketQua = kiemTraTenKhachHang(tenKH);
        if (!ketQua.hopLe) return ketQua;

        // (c) SĐT
        ketQua = kiemTraSoDienThoai(sdt);
        if (!ketQua.hopLe) return ketQua;

        // (d) Email
        ketQua = kiemTraEmail(email);
        if (!ketQua.hopLe) return ketQua;

        // (e) Địa chỉ
        ketQua = kiemTraDiaChi(diaChi);
        if (!ketQua.hopLe) return ketQua;

        // (f) Giới tính
        ketQua = kiemTraGioiTinh(gioiTinh);
        if (!ketQua.hopLe) return ketQua;

        // (g) Ngày sinh
        ketQua = kiemTraNgaySinh(ngaySinh);
        if (!ketQua.hopLe) return ketQua;

        // (h) Ngày tham gia
        ketQua = kiemTraNgayThamGia(ngayThamGia, tenKH);
        if (!ketQua.hopLe) return ketQua;

        // (i) Check trùng DB
        String maLoaiTru = (maKH != null && !maKH.isEmpty()) ? maKH : "";
        return kiemTraTrungLapDB(sdt, email, maLoaiTru);
    }

    // ==================== VALIDATION METHODS ====================

    private KetQuaKiemTra kiemTraTenKhachHang(String tenKH) {
        if (tenKH.isEmpty()) {
            return KetQuaKiemTra.thatBai("Vui lòng nhập tên khách hàng!", "tenKH");
        }

        if (tenKH.length() < TEN_MIN_LENGTH || tenKH.length() > TEN_MAX_LENGTH) {
            return KetQuaKiemTra.thatBai(
                "Tên phải từ " + TEN_MIN_LENGTH + "-" + TEN_MAX_LENGTH + " ký tự!",
                "tenKH"
            );
        }

        if (!tenKH.matches(REGEX_TEN_CO_DAU) && !tenKH.matches(REGEX_TEN_KHONG_DAU)) {
            return KetQuaKiemTra.thatBai("Tên phải viết HOA chữ cái đầu mỗi từ!", "tenKH");
        }

        return KetQuaKiemTra.thanhCong();
    }

    private KetQuaKiemTra kiemTraSoDienThoai(String sdt) {
        if (sdt.isEmpty()) {
            return KetQuaKiemTra.thatBai("Vui lòng nhập số điện thoại!", "sdt");
        }

        // Chuẩn hoá: bỏ space, ., -
        String sdtChuan = sdt.replaceAll("[\\s.-]", "");
        if (!sdtChuan.matches(REGEX_SDT)) {
            return KetQuaKiemTra.thatBai("SĐT phải có 10 số, bắt đầu bằng 0!", "sdt");
        }

        return KetQuaKiemTra.thanhCong();
    }

    private KetQuaKiemTra kiemTraEmail(String email) {
        if (email.isEmpty()) {
            return KetQuaKiemTra.thanhCong(); // Email optional
        }

        if (!email.matches(REGEX_EMAIL)) {
            return KetQuaKiemTra.thatBai("Email không đúng định dạng!", "email");
        }

        if (email.length() > EMAIL_MAX_LENGTH) {
            return KetQuaKiemTra.thatBai("Email quá dài!", "email");
        }

        return KetQuaKiemTra.thanhCong();
    }

    private KetQuaKiemTra kiemTraDiaChi(String diaChi) {
        if (diaChi.isEmpty()) {
            return KetQuaKiemTra.thatBai("Vui lòng nhập địa chỉ!", "diaChi");
        }

        if (diaChi.length() > DIA_CHI_MAX_LENGTH) {
            return KetQuaKiemTra.thatBai("Địa chỉ quá dài!", "diaChi");
        }

        return KetQuaKiemTra.thanhCong();
    }

    private KetQuaKiemTra kiemTraGioiTinh(String gioiTinh) {
        if (gioiTinh == null || gioiTinh.isEmpty()) {
            return KetQuaKiemTra.thatBai("Vui lòng chọn giới tính!", "gioiTinh");
        }

        if (!(gioiTinh.equalsIgnoreCase("Nam") || gioiTinh.equalsIgnoreCase("Nữ"))) {
            return KetQuaKiemTra.thatBai("Giới tính phải là Nam hoặc Nữ!", "gioiTinh");
        }

        return KetQuaKiemTra.thanhCong();
    }

    private KetQuaKiemTra kiemTraNgaySinh(java.util.Date ngaySinh) {
        if (ngaySinh == null) {
            return KetQuaKiemTra.thanhCong(); // không bắt buộc
        }

        java.util.Date today = new java.util.Date();
        if (ngaySinh.after(today)) {
            return KetQuaKiemTra.thatBai("Ngày sinh không thể là tương lai!", "ngaySinh");
        }

        return KetQuaKiemTra.thanhCong();
    }

    private KetQuaKiemTra kiemTraNgayThamGia(java.util.Date ngayThamGia, String tenKH) {
        if (ngayThamGia == null) {
            // auto set hôm nay nếu thiếu
            java.util.Date today = new java.util.Date();
            view.getTxtNgayThamGia().setDate(today);
            ngayThamGia = today;
        }

        java.util.Date today = new java.util.Date();
        if (ngayThamGia.after(today)) {
            return KetQuaKiemTra.thatBai("Ngày tham gia không thể là tương lai!", "ngayThamGia");
        }

        return KetQuaKiemTra.thanhCong();
    }

    private KetQuaKiemTra kiemTraTrungLapDB(String sdt, String email, String maLoaiTru) {
        try {
            String sdtChuan = sdt.replaceAll("[\\s.-]", "");
            if (dao.kiemTraSoDienThoaiTonTai(sdtChuan, maLoaiTru)) {
                return KetQuaKiemTra.thatBai("SĐT '" + sdtChuan + "' đã tồn tại!", "sdt");
            }

            if (!email.isEmpty() && dao.kiemTraEmailTonTai(email, maLoaiTru)) {
                return KetQuaKiemTra.thatBai("Email '" + email + "' đã tồn tại!", "email");
            }

            return KetQuaKiemTra.thanhCong();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi kiểm tra trùng lặp", e);
            return KetQuaKiemTra.thatBai("Lỗi kiểm tra trùng lặp: " + e.getMessage(), null);
        }
    }

    // ==================== EVENT HANDLERS ====================

    public void xuLyLuu() throws SQLException {
        KhachHang kh = taoDoiTuongTuForm();
        String maHienTai = kh.getMa();

        if (dao.kiemTraMaTonTai(maHienTai)) {
            JOptionPane.showMessageDialog(view, "Mã khách hàng đã tồn tại",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        KetQuaKiemTra ketQua = kiemTraDuLieuForm();
        if (!ketQua.hopLe) {
            JOptionPane.showMessageDialog(view, ketQua.thongBaoLoi, "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            view.focusTruongLoi(ketQua.truongLoi);
            return;
        }

        try {
            // Đảm bảo có mã unique
            if (maHienTai == null || maHienTai.trim().isEmpty() || dao.kiemTraMaTonTai(maHienTai)) {
                String maMoi = dao.taoMaKhachHangTuDong();
                kh.setMa(maMoi);
                view.getTxtMaKhachHang().setText(maMoi);
            }

            boolean thanhCong = dao.themKhachHang(kh);

            if (thanhCong) {
                view.xoaForm();
                taiDuLieuLenBang();
            } else {
                JOptionPane.showMessageDialog(view, "Thêm thất bại!",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi thêm khách hàng", e);
            if (e.getMessage() != null && e.getMessage().contains("đã tồn tại")) {
                try {
                    String maMoi = dao.taoMaKhachHangTuDong();
                    view.getTxtMaKhachHang().setText(maMoi);
                    JOptionPane.showMessageDialog(view,
                            "Mã bị trùng! Đã tạo mã mới: " + maMoi + "\nVui lòng thử lại.",
                            "Thông báo", JOptionPane.WARNING_MESSAGE);
                } catch (SQLException ex) {
                    LOGGER.log(Level.SEVERE, "Lỗi tạo mã mới", ex);
                    JOptionPane.showMessageDialog(view,
                            "Lỗi khi tạo mã mới: " + ex.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(view,
                        "Lỗi khi thêm khách hàng: " + e.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void xuLyLuuVaThemMoi() throws SQLException {
        KetQuaKiemTra ketQua = kiemTraDuLieuForm();
        if (!ketQua.hopLe) {
            JOptionPane.showMessageDialog(view, ketQua.thongBaoLoi, "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            view.focusTruongLoi(ketQua.truongLoi);
            return;
        }
        xuLyLuu();
        view.getTxtTenKhachHang().requestFocus();
    }

    public void xuLyCapNhat() {
        List<String> danhSachMa = view.layDanhSachMaDaChon();

        if (danhSachMa.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn 1 dòng để cập nhật",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        } else if (danhSachMa.size() != 1) {
            JOptionPane.showMessageDialog(view,
                    "Cập nhật chỉ áp dụng cho 1 khách hàng!\nVui lòng bỏ chọn các dòng khác.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maKH = danhSachMa.get(0);
        KetQuaKiemTra ketQua = kiemTraDuLieuForm();

        if (!ketQua.hopLe) {
            JOptionPane.showMessageDialog(view, ketQua.thongBaoLoi, "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            view.focusTruongLoi(ketQua.truongLoi);
            return;
        }

        KhachHang kh = taoDoiTuongTuForm();
        kh.setMa(maKH);

        try {
            boolean thanhCong = dao.capNhatKhachHang(kh);

            if (thanhCong) {
                JOptionPane.showMessageDialog(view,
                        "Cập nhật thành công!\nMã: " + maKH,
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
                taiDuLieuLenBang();
                view.setCheckboxValueTheoMa(maKH, true);
                view.setMaKhachHangDangChon(maKH);
            } else {
                JOptionPane.showMessageDialog(view,
                        "Cập nhật thất bại!\nMã: " + maKH,
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi cập nhật khách hàng: " + maKH, e);
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi cập nhật khách hàng: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
        view.xoaForm();
    }

    public void xuLyXoa() {
        List<String> danhSachMa = view.layDanhSachMaDaChon();

        if (danhSachMa.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn khách hàng cần xóa!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int ketQua = JOptionPane.showConfirmDialog(view,
                "Bạn có chắc chắn muốn xóa " + danhSachMa.size() + " khách hàng?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);

        if (ketQua == JOptionPane.YES_OPTION) {
            try {
                int soXoaThanhCong = dao.xoaNhieuKhachHang(danhSachMa);

                if (soXoaThanhCong > 0) {
                    JOptionPane.showMessageDialog(view,
                            "✅ Đã xóa " + soXoaThanhCong + " khách hàng!",
                            "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    view.xoaForm();
                    taiDuLieuLenBang();
                } else {
                    JOptionPane.showMessageDialog(view, "❌ Xóa thất bại!",
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Lỗi xóa khách hàng", e);
                JOptionPane.showMessageDialog(view,
                        "Lỗi khi xóa khách hàng: " + e.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

public void timKiem(String tuKhoa) {
    DefaultTableModel model = view.getMauBang();

    if (model == null) {
        JOptionPane.showMessageDialog(null, "Lỗi: Không thể truy cập bảng dữ liệu!",
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    model.setRowCount(0);

    try {
        List<KhachHang> ketQua;
        String tuKhoaChuan = (tuKhoa == null) ? "" : tuKhoa.trim();

        if (tuKhoaChuan.isEmpty()) {
            // Nếu không có từ khóa -> load tất cả
            ketQua = dao.layTatCaKhachHang();
        } else {
            // Tìm kiếm theo từ khóa
            ketQua = dao.timKiemKhachHang(tuKhoaChuan);
            
            // Chỉ hiển thị thông báo khi có từ khóa nhưng không tìm thấy
            if (ketQua == null || ketQua.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "Không tìm thấy khách hàng nào phù hợp với từ khóa: \"" + tuKhoaChuan + "\"",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }

        // Hiển thị kết quả
        if (ketQua != null && !ketQua.isEmpty()) {
            for (KhachHang kh : ketQua) {
                String ngayThamGia = kh.getNgayThamGia() != null ?
                        kh.getNgayThamGia().format(DATE_FORMATTER) : "";
                String ngaySinh = kh.getNgaySinh() != null ?
                        kh.getNgaySinh().format(DATE_FORMATTER) : "";

                model.addRow(new Object[]{
                    false,
                    kh.getMa() != null ? kh.getMa() : "",
                    kh.getHoTen() != null ? kh.getHoTen() : "",
                    kh.getSdt() != null ? kh.getSdt() : "",
                    kh.getGioiTinh() != null ? kh.getGioiTinh() : "",
                    ngayThamGia,
                    ngaySinh,
                    kh.getDiemTichLuy(),
                    kh.getHang() != null ? kh.getHang() : "",
                    kh.getEmail() != null ? kh.getEmail() : "",
                    kh.getDiaChi() != null ? kh.getDiaChi() : ""
                });
            }
        }
    } catch (SQLException e) {
        LOGGER.log(Level.SEVERE, "Lỗi tìm kiếm khách hàng", e);
        JOptionPane.showMessageDialog(null,
                "Lỗi khi tìm kiếm khách hàng: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

    /**
     * Xử lý click bảng - logic checkbox + đổ form
     */
    public void xuLyClickBang() {
        int dong = view.getTblKhachHang().getSelectedRow();

        if (dong >= 0) {
            Boolean currentCheck = (Boolean) view.getMauBang().getValueAt(dong, 0);

            if (!currentCheck) {
                // chọn dòng
                view.setCheckboxValue(dong, true);
                view.getTxtMaKhachHang().setEditable(false);

                String maKH = (String) view.getMauBang().getValueAt(dong, 1);
                view.setMaKhachHangDangChon(maKH);

                if (dangHienThiKhachHangDaXoa) {
                    hienThiKhachHangDaXoaLenForm(maKH);
                } else {
                    hienThiKhachHangLenForm(maKH);
                }
            } else {
                // bỏ chọn
                view.setCheckboxValue(dong, false);

                int dongGanNhat = view.timDongDuocChonGanNhat();

                if (dongGanNhat != -1) {
                    String maKH = (String) view.getMauBang().getValueAt(dongGanNhat, 1);
                    view.setMaKhachHangDangChon(maKH);

                    if (dangHienThiKhachHangDaXoa) {
                        hienThiKhachHangDaXoaLenForm(maKH);
                    } else {
                        hienThiKhachHangLenForm(maKH);
                    }
                } else {
                    view.xoaFormKhongXoaCheckbox();
                }
            }
        }
    }

    // Khôi phục KH đã xóa (multiple)
    public void xuLyKhoiPhuc() {
        List<String> danhSachMa = view.layDanhSachMaDaChon();

        if (danhSachMa.isEmpty()) {
            JOptionPane.showMessageDialog(view,
                "Vui lòng chọn khách hàng cần khôi phục!",
                "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int ketQua = JOptionPane.showConfirmDialog(view,
            "Bạn có chắc chắn muốn khôi phục " + danhSachMa.size() + " khách hàng?",
            "Xác nhận khôi phục", JOptionPane.YES_NO_OPTION);

        if (ketQua == JOptionPane.YES_OPTION) {
            try {
                int soKhoiPhucThanhCong = dao.khoiPhucNhieuKhachHang(danhSachMa);

                if (soKhoiPhucThanhCong > 0) {
                    JOptionPane.showMessageDialog(view,
                        " Đã khôi phục " + soKhoiPhucThanhCong + " khách hàng!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);

                    view.xoaForm();
                    taiDuLieuLenBang();
                } else {
                    JOptionPane.showMessageDialog(view,
                        "❌ Khôi phục thất bại!",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Lỗi khôi phục khách hàng", e);
                JOptionPane.showMessageDialog(view,
                    "Lỗi khi khôi phục khách hàng: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void hienThiKhachHangLenForm(String maKH) {
        try {
            KhachHang kh = dao.layKhachHangTheoMa(maKH);

            if (kh != null) {
                view.hienThiKhachHangLenForm(kh);
            } else {
                JOptionPane.showMessageDialog(view,
                        "Không tìm thấy khách hàng với mã: " + maKH,
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi lấy thông tin khách hàng: " + maKH, e);
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi lấy thông tin khách hàng: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hienThiKhachHangDaXoaLenForm(String maKH) {
        try {
            KhachHang kh = dao.layKhachHangDaXoaTheoMa(maKH);

            if (kh != null) {
                view.hienThiKhachHangLenForm(kh);
            } else {
                JOptionPane.showMessageDialog(view,
                        "Không tìm thấy khách hàng đã xóa với mã: " + maKH,
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi lấy thông tin khách hàng đã xóa: " + maKH, e);
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi lấy thông tin khách hàng đã xóa: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Hiển thị danh sách KH đã xóa
    public void hienThiDanhSachKhachHangDaXoa() {
        dangHienThiKhachHangDaXoa = true;
        DefaultTableModel model = view.getMauBang();
        if (model == null) {
            JOptionPane.showMessageDialog(null,
                "Lỗi: Không thể truy cập bảng dữ liệu!",
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        model.setRowCount(0);

        try {
            List<KhachHang> danhSach = dao.layDanhSachKhachHangDaXoa();

            if (danhSach == null || danhSach.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Không có khách hàng nào đã bị xóa!",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            for (KhachHang kh : danhSach) {
                String ngayThamGiaStr = kh.getNgayThamGia() != null ?
                    kh.getNgayThamGia().format(DATE_FORMATTER) : "";
                String ngaySinhStr = kh.getNgaySinh() != null ?
                    kh.getNgaySinh().format(DATE_FORMATTER) : "";

                model.addRow(new Object[]{
                    false,
                    kh.getMa() != null ? kh.getMa() : "",
                    kh.getHoTen() != null ? kh.getHoTen() : "",
                    kh.getSdt() != null ? kh.getSdt() : "",
                    kh.getGioiTinh() != null ? kh.getGioiTinh() : "",
                    ngayThamGiaStr,
                    ngaySinhStr,
                    kh.getDiemTichLuy(),
                    kh.getHang() != null ? kh.getHang() : "",
                    kh.getEmail() != null ? kh.getEmail() : "",
                    kh.getDiaChi() != null ? kh.getDiaChi() : ""
                });
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi hiển thị danh sách khách hàng đã xóa", e);
            JOptionPane.showMessageDialog(null,
                "Lỗi khi hiển thị danh sách khách hàng đã xóa: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void taoMaTuDong() {
        try {
            String maMoi = dao.taoMaKhachHangTuDong();
            view.getTxtMaKhachHang().setText(maMoi);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi tạo mã tự động", e);
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi tạo mã tự động: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void taiDuLieuLenBang() {
        dangHienThiKhachHangDaXoa = false;
        if (view == null || dao == null) {
            JOptionPane.showMessageDialog(null, "Lỗi: Controller hoặc DAO chưa được khởi tạo!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        DefaultTableModel model = view.getMauBang();

        if (model == null) {
            JOptionPane.showMessageDialog(null, "Lỗi: Không thể truy cập bảng dữ liệu!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        model.setRowCount(0);

        try {
            // đảm bảo bảng tồn tại
            if (!dao.kiemTraBangTonTai()) {
                dao.taoBangKhachHang();
                JOptionPane.showMessageDialog(null,
                        "Bảng KhachHang chưa tồn tại trong cơ sở dữ liệu! Đã tạo bảng mới.",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            }

            List<KhachHang> danhSach = dao.layTatCaKhachHang();

            if (danhSach == null || danhSach.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "Không có dữ liệu khách hàng để hiển thị!",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            for (KhachHang kh : danhSach) {
                String ngayThamGiaStr = kh.getNgayThamGia() != null ?
                        kh.getNgayThamGia().format(DATE_FORMATTER) : "";
                String ngaySinhStr = kh.getNgaySinh() != null ?
                        kh.getNgaySinh().format(DATE_FORMATTER) : "";

                model.addRow(new Object[]{
                    false,
                    kh.getMa() != null ? kh.getMa() : "",
                    kh.getHoTen() != null ? kh.getHoTen() : "",
                    kh.getSdt() != null ? kh.getSdt() : "",
                    kh.getGioiTinh() != null ? kh.getGioiTinh() : "",
                    ngayThamGiaStr,
                    ngaySinhStr,
                    kh.getDiemTichLuy(),
                    kh.getHang() != null ? kh.getHang() : "",
                    kh.getEmail() != null ? kh.getEmail() : "",
                    kh.getDiaChi() != null ? kh.getDiaChi() : ""
                });
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi tải dữ liệu khách hàng", e);
            JOptionPane.showMessageDialog(null,
                    "Lỗi khi tải dữ liệu khách hàng: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void xuLyThoat() {
        int xacNhan = JOptionPane.showConfirmDialog(view,
                "Bạn có chắc chắn muốn thoát?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);

        if (xacNhan == JOptionPane.YES_OPTION) {
            try {
                dao.dongKetNoi();
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Lỗi đóng kết nối", e);
                JOptionPane.showMessageDialog(view,
                        "Lỗi khi đóng kết nối: " + e.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
            view.setVisible(false);
        }
    }
    
    // =================================================================
    // XUẤT EXCEL
    // =================================================================
    public void xuatExcelTuBang() {
        // Kiểm tra xem có dòng nào được chọn không
        List<String> danhSachMaDaChon = view.layDanhSachMaDaChon();
        
        if (danhSachMaDaChon.isEmpty()) {
            JOptionPane.showMessageDialog(
                view,
                "Vui lòng chọn ít nhất một khách hàng để xuất file!",
                "Thông báo",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        
        try {
            // Lấy danh sách khách hàng được chọn
            List<KhachHang> danhSachKhachHang = new ArrayList<>();
            
            for (String maKH : danhSachMaDaChon) {
                KhachHang kh = dao.layKhachHangTheoMa(maKH);
                if (kh != null) {
                    danhSachKhachHang.add(kh);
                }
            }
            
            if (danhSachKhachHang.isEmpty()) {
                JOptionPane.showMessageDialog(
                    view,
                    "Không tìm thấy thông tin khách hàng!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }
            
            // Chọn nơi lưu file
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Lưu file Excel");
            fileChooser.setFileFilter(new FileNameExtensionFilter("Excel Files (*.xlsx)", "xlsx"));
            fileChooser.setSelectedFile(new File("DanhSachKhachHang.xlsx"));
            
            int userSelection = fileChooser.showSaveDialog(view);
            
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                
                // Đảm bảo file có đuôi .xlsx
                if (!fileToSave.getName().toLowerCase().endsWith(".xlsx")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".xlsx");
                }
                
                // Tạo workbook và sheet
                try (XSSFWorkbook workbook = new XSSFWorkbook()) {
                    Sheet sheet = workbook.createSheet("Khách Hàng");
                    
                    // Tạo header
                    Row headerRow = sheet.createRow(0);
                    String[] headers = {
                        "Mã khách hàng", "Tên khách hàng", "Số điện thoại", 
                        "Giới tính", "Ngày tham gia", "Ngày sinh", 
                        "Điểm tích lũy", "Hạng", "Email", "Địa chỉ"
                    };
                    
                    // Style cho header
                    CellStyle headerStyle = workbook.createCellStyle();
                    Font headerFont = workbook.createFont();
                    headerFont.setBold(true);
                    headerStyle.setFont(headerFont);
                    headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                    headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                    
                    for (int i = 0; i < headers.length; i++) {
                        Cell cell = headerRow.createCell(i);
                        cell.setCellValue(headers[i]);
                        cell.setCellStyle(headerStyle);
                    }
                    
                    // Ghi dữ liệu
                    int rowNum = 1;
                    for (KhachHang kh : danhSachKhachHang) {
                        Row row = sheet.createRow(rowNum++);
                        
                        row.createCell(0).setCellValue(kh.getMa() != null ? kh.getMa() : "");
                        row.createCell(1).setCellValue(kh.getHoTen() != null ? kh.getHoTen() : "");
                        row.createCell(2).setCellValue(kh.getSdt() != null ? kh.getSdt() : "");
                        row.createCell(3).setCellValue(kh.getGioiTinh() != null ? kh.getGioiTinh() : "");
                        row.createCell(4).setCellValue(kh.getNgayThamGia() != null ? 
                            kh.getNgayThamGia().format(DATE_FORMATTER) : "");
                        row.createCell(5).setCellValue(kh.getNgaySinh() != null ? 
                            kh.getNgaySinh().format(DATE_FORMATTER) : "");
                        row.createCell(6).setCellValue(kh.getDiemTichLuy());
                        row.createCell(7).setCellValue(kh.getHang() != null ? kh.getHang() : "");
                        row.createCell(8).setCellValue(kh.getEmail() != null ? kh.getEmail() : "");
                        row.createCell(9).setCellValue(kh.getDiaChi() != null ? kh.getDiaChi() : "");
                    }
                    
                    // Auto size columns
                    for (int i = 0; i < headers.length; i++) {
                        sheet.autoSizeColumn(i);
                    }
                    
                    // Ghi file
                    try (FileOutputStream fileOut = new FileOutputStream(fileToSave)) {
                        workbook.write(fileOut);
                    }
                    
                    JOptionPane.showMessageDialog(
                        view,
                        "Xuất file thành công!\nĐã xuất " + danhSachKhachHang.size() + " khách hàng\nFile: " + fileToSave.getAbsolutePath(),
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi xuất Excel", ex);
            JOptionPane.showMessageDialog(
                view,
                "Xuất Excel thất bại: " + ex.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // ==================== IMPORT EXCEL ====================

    // Đọc text cell an toàn
    private String safeCell(Cell cell) {
        if (cell == null) return "";
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue().trim();
    }

    // Đọc LocalDate từ cell có thể là Date kiểu Excel hoặc text dd/MM/yyyy
    private LocalDate parseDateExcel(Cell cell) {
        if (cell == null) return null;

        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            Date d = cell.getDateCellValue();
            return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }

        // fallback string
        String raw = safeCell(cell);
        if (raw.isEmpty()) return null;
        try {
            return LocalDate.parse(raw, DATE_FORMATTER);
        } catch (DateTimeParseException ex) {
            // không parse được -> coi như null
            return null;
        }
    }

    private Integer parseIntExcel(Cell cell) {
        if (cell == null) return null;

        if (cell.getCellType() == CellType.NUMERIC) {
            return (int) cell.getNumericCellValue();
        }

        String raw = safeCell(cell);
        if (raw.isEmpty()) return null;
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * IMPORT KH từ Excel (.xlsx)
     * A: Mã KH (có thể trống -> tự sinh)
     * B: Họ tên
     * C: SĐT
     * D: Giới tính ("Nam"/"Nữ")
     * E: Ngày sinh
     * F: Ngày tham gia
     * G: Email
     * H: Địa chỉ
     * I: Điểm tích lũy
     * J: Hạng
     *
     * Dòng 0 = header, data từ dòng 1
     */
    public void nhapExcelKhachHang() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn file Excel danh sách Khách Hàng");
        chooser.setFileFilter(new FileNameExtensionFilter("Excel Files (*.xlsx)", "xlsx"));

        int result = chooser.showOpenDialog(view);
        if (result != JFileChooser.APPROVE_OPTION) {
            return; // cancel
        }

        File file = chooser.getSelectedFile();
        if (file == null || !file.exists()) {
            JOptionPane.showMessageDialog(view,
                "File không hợp lệ hoặc không tồn tại!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        int tongDongDoc = 0;
        int soDongThemThanhCong = 0;
        List<String> loiDong = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                JOptionPane.showMessageDialog(view,
                    "File không có sheet dữ liệu!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;

                tongDongDoc++;

                // Đọc từng cell theo đúng thứ tự cột mới
                String maKHExcel    = safeCell(row.getCell(COL_MA));
                String hoTen        = safeCell(row.getCell(COL_HOTEN));
                String sdtRaw       = safeCell(row.getCell(COL_SDT));
                String gioiTinh     = safeCell(row.getCell(COL_GIOITINH));
                LocalDate ngayTG    = parseDateExcel(row.getCell(COL_NGAYTG));
                LocalDate ngaySinh  = parseDateExcel(row.getCell(COL_NGAYSINH));
                Integer diemTLInt   = parseIntExcel(row.getCell(COL_DIEM));
                String hangExcel    = safeCell(row.getCell(COL_HANG));
                String email        = safeCell(row.getCell(COL_EMAIL));
                String diaChi       = safeCell(row.getCell(COL_DIACHI));

                // Chuẩn hoá SĐT
                String sdt = sdtRaw.replaceAll("[\\s.-]", "");

                // --- 1. Xử lý mã KH ---
                String maFinal;
                if (maKHExcel.isEmpty()) {
                    // Thiếu mã -> xin mã mới từ DAO
                    String maMoi = dao.taoMaKhachHangTuDong();
                    if (maMoi == null || maMoi.isEmpty()) {
                        loiDong.add("Dòng " + (rowIndex + 1) + ": Không tạo được mã KH tự động");
                        continue;
                    }
                    maFinal = maMoi;
                } else {
                    // Có mã -> check format KH########
                    if (!maKHExcel.matches(REGEX_MA_KH)) {
                        loiDong.add("Dòng " + (rowIndex + 1) +
                            ": Mã KH không hợp lệ (" + maKHExcel + "). Phải dạng KH00000001");
                        continue;
                    }
                    // Check trùng mã đã tồn tại active
                    if (dao.kiemTraMaTonTai(maKHExcel)) {
                        loiDong.add("Dòng " + (rowIndex + 1) +
                            ": Mã KH đã tồn tại (" + maKHExcel + ")");
                        continue;
                    }
                    maFinal = maKHExcel;
                }

                // --- 2. Validate logic chung ---
                // cần java.util.Date để reuse kiemTraDuLieu()
                Date utilNgayTG = (ngayTG != null)
                    ? Date.from(ngayTG.atStartOfDay(ZoneId.systemDefault()).toInstant())
                    : null;
                Date utilNgaySinh = (ngaySinh != null)
                    ? Date.from(ngaySinh.atStartOfDay(ZoneId.systemDefault()).toInstant())
                    : null;

                KetQuaKiemTra kq = kiemTraDuLieu(
                    maFinal,
                    hoTen,
                    sdt,
                    email,
                    diaChi,
                    gioiTinh,
                    utilNgaySinh,
                    utilNgayTG
                );

                if (!kq.hopLe) {
                    loiDong.add("Dòng " + (rowIndex + 1) + ": " + kq.thongBaoLoi);
                    continue;
                }

                // Double-check trùng theo SĐT/Email
                KetQuaKiemTra kqTrung = kiemTraTrungLapDB(sdt, email, maFinal);
                if (!kqTrung.hopLe) {
                    loiDong.add("Dòng " + (rowIndex + 1) + ": " + kqTrung.thongBaoLoi);
                    continue;
                }

                // --- 3. Điểm TL & Hạng ---
                int diemTL = (diemTLInt != null && diemTLInt >= 0) ? diemTLInt : 0;
                String hangFinal = !hangExcel.isEmpty() ? hangExcel : xacDinhHang(diemTL);

                // --- 4. Build object ---
                KhachHang kh = new KhachHang();
                kh.setMa(maFinal);
                kh.setHoTen(hoTen);
                kh.setSdt(sdt);
                kh.setGioiTinh(gioiTinh.isEmpty() ? "Nam" : gioiTinh); // nếu file bỏ trống thì default "Nam"
                kh.setEmail(email);
                kh.setDiaChi(diaChi);

                kh.setDiemTichLuy(diemTL);
                kh.setHang(hangFinal);

                kh.setNgaySinh(ngaySinh);

                // nếu ngày tham gia null -> set LocalDate.now()
                kh.setNgayThamGia(ngayTG != null ? ngayTG : LocalDate.now());

                // --- 5. Insert DB ---
                boolean ok = dao.themKhachHang(kh);
                if (ok) {
                    soDongThemThanhCong++;
                } else {
                    loiDong.add("Dòng " + (rowIndex + 1) + ": Thêm DB thất bại");
                }
            }


        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                view,
                "Lỗi đọc file Excel: " + ex.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // reload bảng sau import
        taiDuLieuLenBang();
        view.xoaForm();

        // báo cáo kết quả
        StringBuilder sb = new StringBuilder();
        sb.append("Tổng dòng đọc: ").append(tongDongDoc).append("\n");
        sb.append("Thêm thành công: ").append(soDongThemThanhCong).append("\n");
        sb.append("Bị bỏ qua: ").append(tongDongDoc - soDongThemThanhCong).append("\n\n");

        if (!loiDong.isEmpty()) {
            sb.append("Chi tiết lỗi:\n");
            for (String err : loiDong) {
                sb.append("• ").append(err).append("\n");
            }
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(new java.awt.Dimension(500, 270));

        JOptionPane.showMessageDialog(
            view,
            scroll,
            "Kết quả nhập Excel",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ==================== UTILITY METHODS ====================

    private KhachHang taoDoiTuongTuForm() {
        KhachHang kh = new KhachHang();

        kh.setMa(view.getTxtMaKhachHang().getText().trim());
        kh.setHoTen(view.getTxtTenKhachHang().getText().trim());
        kh.setSdt(view.getTxtSoDienThoai().getText().trim().replaceAll("[\\s.-]", ""));
        kh.setEmail(view.getTxtEmail().getText().trim());
        kh.setDiaChi(view.getTxtDiaChi().getText().trim());
        kh.setGioiTinh(
            view.getRdoNam().isSelected() ? "Nam" :
            view.getRdoNu().isSelected() ? "Nữ" : ""
        );

        // Ngày sinh
        java.util.Date ngaySinh = view.getTxtNgaySinh().getDate();
        if (ngaySinh != null) {
            kh.setNgaySinh(
                ngaySinh.toInstant()
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate()
            );
        }

        // Ngày tham gia
        java.util.Date ngayThamGia = view.getTxtNgayThamGia().getDate();
        if (ngayThamGia != null) {
            kh.setNgayThamGia(
                ngayThamGia.toInstant()
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate()
            );
        } else {
            kh.setNgayThamGia(LocalDate.now());
        }

        kh.setDiemTichLuy(0);
        kh.setHang(xacDinhHang(0));

        return kh;
    }

    /**
     * Xác định hạng khách hàng dựa trên điểm tích lũy
     */
    private String xacDinhHang(int diemTichLuy) {
        if (diemTichLuy >= DIEM_KIM_CUONG) {
            return "Kim Cương";
        } else if (diemTichLuy >= DIEM_VANG) {
            return "Vàng";
        } else if (diemTichLuy >= DIEM_BAC) {
            return "Bạc";
        } else {
            return "Đồng";
        }
    }
}
