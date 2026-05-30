package controller;

import dao.ThuocDAO;
import entity.*;
import gui.forms.ThemThuocForm;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JFileChooser;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.Component;
import java.awt.Window;
import javax.swing.SwingUtilities;

import java.io.File;
import java.io.FileInputStream;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// Apache POI
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ThemThuocController {
    private ThemThuocForm view;
    private ThuocDAO thuocDAO;
    private String maThuocDangChon;
    private javax.swing.Timer tkDebounce;
    private static final int DEBOUNCE_DELAY = 300;

    private boolean dangXemDaXoa = false;

    // ✅ Chuỗi placeholder dùng chung
    private static final String PLACEHOLDER_TIM_KIEM = "Tìm kiếm theo tên, mã thuốc, hoạt chất...";

    // ✅ Regex cho các trường nhập liệu
    private static final String REGEX_TEN_THUOC =
            "^[A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]" +
                    "[A-Za-zÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ" +
                    "àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ0-9 .%/()\\-]*$";

    private static final String REGEX_HOAT_CHAT =
            "^[A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]" +
                    "[A-Za-zÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ" +
                    "àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ0-9 .,/%()\\-+x×\\*]*$";

    private static final String REGEX_DANG_BAO_CHE =
            "^[A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]" +
                    "[A-Za-zÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ" +
                    "àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ0-9 .,/%()\\-]*$";

    private static final String REGEX_QUY_CACH_DONG_GOI =
            "^[A-ZÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]" +
                    "[A-Za-zÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ" +
                    "àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ0-9 .,/%()\\-+x×\\*]*$";

    // ✅ Định dạng tiền hiển thị trên bảng
    private static final String DINH_DANG_TIEN = "#,### đ";

    private String dinhDangTien(double soTien) {
        DecimalFormat df = new DecimalFormat(DINH_DANG_TIEN);
        return df.format(soTien);
    }

    public ThemThuocController(ThemThuocForm view) {
        this.view = view;
        this.thuocDAO = new ThuocDAO();
        this.maThuocDangChon = null;
        khoiTaoTimKiemLive();
    }

    public void khoiTaoDuLieu() {
        try {
            khoiTaoComboBoxNhomThuoc();
            khoiTaoComboBoxNhaSanXuat();
            khoiTaoComboBoxDonViTinh();
            khoiTaoComboBoxViTriKe();
            taoMaTuDong();
            taiDuLieuLenBang();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi khi khởi tạo dữ liệu: " + e.getMessage());
        }
    }

    private void khoiTaoComboBoxNhomThuoc() {
        JComboBox<NhomThuoc> cbo = view.getCboNhomThuoc();
        cbo.removeAllItems();
        List<NhomThuoc> ds = thuocDAO.layDanhSachNhomThuoc();
        ds.forEach(cbo::addItem);
        cbo.setRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof NhomThuoc) {
                    setText(((NhomThuoc) value).getTenNhomThuoc());
                }
                return this;
            }
        });
    }

    private void khoiTaoComboBoxNhaSanXuat() {
        JComboBox<NhaSanXuat> cbo = view.getCboNhaSX();
        cbo.removeAllItems();
        List<NhaSanXuat> ds = thuocDAO.layDanhSachNhaSanXuat();
        ds.forEach(cbo::addItem);
        cbo.setRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof NhaSanXuat) {
                    setText(((NhaSanXuat) value).getTenNhaSX());
                }
                return this;
            }
        });
    }

    private void khoiTaoComboBoxDonViTinh() {
        JComboBox<DonViTinh> cbo = view.getCboDonViTinh();
        cbo.removeAllItems();
        List<DonViTinh> ds = thuocDAO.layDanhSachDonViTinh();
        ds.forEach(cbo::addItem);
        cbo.setRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof DonViTinh) {
                    setText(((DonViTinh) value).getTenDonViTinh());
                }
                return this;
            }
        });
    }

    private void khoiTaoComboBoxViTriKe() {
        JComboBox<ViTriKe> cbo = view.getCboViTriKe();
        cbo.removeAllItems();
        List<ViTriKe> ds = thuocDAO.layDanhSachViTriKe();
        ds.forEach(cbo::addItem);
        cbo.setRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ViTriKe) {
                    ViTriKe vtk = (ViTriKe) value;
                    setText(vtk.getHang() + "-" + vtk.getCot());
                }
                return this;
            }
        });
    }

    // Xử lý click bảng: cho phép tick nhiều checkbox, click ô khác để load form
    public void xuLyClickBang() {
        int dong = view.getTblThuoc().getSelectedRow();
        int cot = view.getTblThuoc().getSelectedColumn();
        DefaultTableModel mauBang = view.getMauBang();

        if (dong < 0) return;

        // Toggle checkbox khi click vào dòng
        // Nếu click vào cột checkbox (cột 0) -> để JTable tự xử lý
        if (cot == 0) {
            return; // Không làm gì thêm
        }

        // Nếu click vào cột khác (1-16) -> toggle checkbox của dòng đó
        Boolean currentValue = (Boolean) mauBang.getValueAt(dong, 0);
        boolean newValue = (currentValue == null || !currentValue);
        mauBang.setValueAt(newValue, dong, 0);

        // Load thông tin thuốc lên form
        String maThuoc = (String) mauBang.getValueAt(dong, 1);
        if (maThuoc == null || maThuoc.trim().isEmpty()) {
            return;
        }

        maThuocDangChon = maThuoc;
        hienThiThongTinThuoc(maThuoc);
    }

    private void hienThiThongTinThuoc(String maThuoc) {
        try {
            Thuoc thuoc = thuocDAO.layThuocTheoMa(maThuoc);
            if (thuoc != null) {
                view.getTxtMaThuoc().setText(thuoc.getMa());
                view.getTxtTenThuoc().setText(thuoc.getTenThuoc());
                view.getTxtHoatChat().setText(thuoc.getHoatChat());
                view.getTxtHamLuong().setText(thuoc.getHamLuong());
                view.getTxtDangBaoChe().setText(thuoc.getDangBaoChe());
                view.getTxtQuyCachDongGoi().setText(thuoc.getQuyCachDongGoi());
                view.getTxtSoDK().setText(thuoc.getSoDangKy());
                setSelectedItemByObject(view.getCboNhaSX(), thuoc.getNhaSanXuat());
                view.getTxtSoLo().setText(thuoc.getSoLo());

                if (thuoc.getHanSuDung() != null) {
                    view.getTxtHanSuDung().setDate(java.sql.Date.valueOf(thuoc.getHanSuDung()));
                } else {
                    view.getTxtHanSuDung().setDate(null);
                }

                setSelectedItemByObject(view.getCboDonViTinh(), thuoc.getDonViTinh());
                view.getTxtSoLuong().setText(String.valueOf(thuoc.getSoLuong()));
                // TextField: giữ số thô, không định dạng tiền
                view.getTxtGiaNhap().setText(String.valueOf(thuoc.getGiaNhap()));
                view.getTxtGiaBan().setText(String.valueOf(thuoc.getGiaBan()));
                setSelectedItemByObject(view.getCboViTriKe(), thuoc.getViTriKe());
                setSelectedItemByObject(view.getCboNhomThuoc(), thuoc.getNhomThuoc());

                if (thuoc.getUrlAnhThuoc() != null && !thuoc.getUrlAnhThuoc().trim().isEmpty()) {
                    view.hienThiAnhThuoc(thuoc.getUrlAnhThuoc());
                } else {
                    view.hienThiAnhThuoc((String) null);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi khi tải thông tin thuốc: " + e.getMessage());
        }
    }

    private <T> void setSelectedItemByObject(JComboBox<T> comboBox, T object) {
        if (object == null) {
            comboBox.setSelectedIndex(-1);
            return;
        }
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            T item = comboBox.getItemAt(i);
            if (item != null && isObjectEqual(item, object)) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }
        comboBox.setSelectedIndex(-1);
    }

    private <T> boolean isObjectEqual(T item1, T item2) {
        if (item1 instanceof NhomThuoc && item2 instanceof NhomThuoc) {
            return ((NhomThuoc) item1).getMa().equals(((NhomThuoc) item2).getMa());
        } else if (item1 instanceof NhaSanXuat && item2 instanceof NhaSanXuat) {
            return ((NhaSanXuat) item1).getMa().equals(((NhaSanXuat) item2).getMa());
        } else if (item1 instanceof DonViTinh && item2 instanceof DonViTinh) {
            return ((DonViTinh) item1).getMa().equals(((DonViTinh) item2).getMa());
        } else if (item1 instanceof ViTriKe && item2 instanceof ViTriKe) {
            return ((ViTriKe) item1).getMa().equals(((ViTriKe) item2).getMa());
        }
        return false;
    }

    // ================== VALIDATION ==================

    private boolean kiemTraDuLieuThemMoi() throws SQLException {
        String maThuoc = view.getTxtMaThuoc().getText().trim();
        if (maThuoc.isEmpty()) {
            showWarning("Vui lòng nhập mã thuốc!");
            view.getTxtMaThuoc().requestFocus();
            return false;
        }

        if (thuocDAO.kiemTraMaTonTai(maThuoc)) {
            showWarning("Mã thuốc '" + maThuoc + "' đã tồn tại trong hệ thống!");
            view.getTxtMaThuoc().requestFocus();
            return false;
        }

        if (!kiemTraTenThuoc(view.getTxtTenThuoc().getText().trim())) return false;
        if (!kiemTraHoatChat(view.getTxtHoatChat().getText().trim())) return false;

        if (!kiemTraDangBaoChe(view.getTxtDangBaoChe().getText().trim())) return false;
        if (!kiemTraQuyCachDongGoi(view.getTxtQuyCachDongGoi().getText().trim())) return false;
        if (!kiemTraTruongBatBuoc("số đăng ký", view.getTxtSoDK().getText().trim(), view.getTxtSoDK())) return false;

        if (view.getCboNhaSX().getSelectedItem() == null || view.getCboNhaSX().getSelectedIndex() == -1) {
            showWarning("Vui lòng chọn nhà sản xuất!");
            view.getCboNhaSX().requestFocus();
            return false;
        }
        if (!kiemTraTruongBatBuoc("số lô", view.getTxtSoLo().getText().trim(), view.getTxtSoLo())) return false;

        if (!kiemTraHanSuDungForm()) return false;

        if (view.getCboDonViTinh().getSelectedItem() == null || view.getCboDonViTinh().getSelectedIndex() == -1) {
            showWarning("Vui lòng chọn đơn vị tính!");
            view.getCboDonViTinh().requestFocus();
            return false;
        }

        if (view.getCboNhomThuoc().getSelectedItem() == null || view.getCboNhomThuoc().getSelectedIndex() == -1) {
            showWarning("Vui lòng chọn nhóm thuốc!");
            view.getCboNhomThuoc().requestFocus();
            return false;
        }

        if (!kiemTraSoLuongForm()) return false;
        if (!kiemTraGiaNhapForm()) return false;
        if (!kiemTraGiaBanForm()) return false;

        if (!kiemTraTruongBatBuoc("hàm lượng", view.getTxtHamLuong().getText().trim(), view.getTxtHamLuong()))
            return false;

        return true;
    }

    private boolean kiemTraDuLieuCapNhat() throws SQLException {
        String maThuoc = view.getTxtMaThuoc().getText().trim();
        if (maThuoc.isEmpty()) {
            showWarning("Mã thuốc không được rỗng!");
            view.getTxtMaThuoc().requestFocus();
            return false;
        }

        if (!kiemTraTenThuoc(view.getTxtTenThuoc().getText().trim())) return false;
        if (!kiemTraHoatChat(view.getTxtHoatChat().getText().trim())) return false;
        if (!kiemTraDangBaoChe(view.getTxtDangBaoChe().getText().trim())) return false;
        if (!kiemTraQuyCachDongGoi(view.getTxtQuyCachDongGoi().getText().trim())) return false;
        if (!kiemTraTruongBatBuoc("số đăng ký", view.getTxtSoDK().getText().trim(), view.getTxtSoDK())) return false;

        if (view.getCboNhaSX().getSelectedItem() == null || view.getCboNhaSX().getSelectedIndex() == -1) {
            showWarning("Vui lòng chọn nhà sản xuất!");
            view.getCboNhaSX().requestFocus();
            return false;
        }
        if (!kiemTraTruongBatBuoc("số lô", view.getTxtSoLo().getText().trim(), view.getTxtSoLo())) return false;

        if (!kiemTraHanSuDungForm()) return false;

        if (view.getCboDonViTinh().getSelectedItem() == null || view.getCboDonViTinh().getSelectedIndex() == -1) {
            showWarning("Vui lòng chọn đơn vị tính!");
            view.getCboDonViTinh().requestFocus();
            return false;
        }

        if (view.getCboNhomThuoc().getSelectedItem() == null || view.getCboNhomThuoc().getSelectedIndex() == -1) {
            showWarning("Vui lòng chọn nhóm thuốc!");
            view.getCboNhomThuoc().requestFocus();
            return false;
        }

        if (!kiemTraSoLuongForm()) return false;
        if (!kiemTraGiaNhapForm()) return false;
        if (!kiemTraGiaBanForm()) return false;

        if (!kiemTraTruongBatBuoc("hàm lượng", view.getTxtHamLuong().getText().trim(), view.getTxtHamLuong()))
            return false;

        return true;
    }

    private boolean kiemTraTenThuoc(String tenThuoc) {
        if (tenThuoc.isEmpty()) {
            showWarning("Vui lòng nhập tên thuốc!");
            view.getTxtTenThuoc().requestFocus();
            return false;
        }

        if (tenThuoc.length() > 100) {
            showWarning("Tên thuốc quá dài! (Tối đa 100 ký tự)");
            view.getTxtTenThuoc().requestFocus();
            return false;
        }

        if (tenThuoc.matches("^\\d+$")) {
            showWarning("Tên thuốc không được chỉ toàn số!");
            view.getTxtTenThuoc().requestFocus();
            return false;
        }

        char kyTuDau = tenThuoc.charAt(0);

        if (!Character.isLetter(kyTuDau)) {
            showWarning("Tên thuốc phải bắt đầu bằng chữ cái!\nKý tự đầu tiên hiện tại: '" + kyTuDau + "'");
            view.getTxtTenThuoc().requestFocus();
            return false;
        }

        if (!Character.isUpperCase(kyTuDau)) {
            showWarning("Chữ cái đầu tiên của tên thuốc phải viết HOA!\n" +
                    "Bạn đã nhập: '" + kyTuDau + "' (chữ thường)\n" +
                    "Vui lòng sửa thành: '" + Character.toUpperCase(kyTuDau) + "'");
            view.getTxtTenThuoc().requestFocus();
            return false;
        }

        if (!tenThuoc.matches(REGEX_TEN_THUOC)) {
            showWarning("Tên thuốc chứa ký tự không hợp lệ!\n" +
                    "Chỉ được dùng: chữ cái, số, khoảng trắng và các ký tự . , % / - ( )");
            view.getTxtTenThuoc().requestFocus();
            return false;
        }

        return true;
    }

    private boolean kiemTraHoatChat(String hoatChat) {
        if (hoatChat.isEmpty()) {
            showWarning("Vui lòng nhập hoạt chất!");
            view.getTxtHoatChat().requestFocus();
            return false;
        }

        if (hoatChat.length() > 100) {
            showWarning("Hoạt chất quá dài! (Tối đa 100 ký tự)");
            view.getTxtHoatChat().requestFocus();
            return false;
        }

        if (hoatChat.matches("^\\d+$")) {
            showWarning("Hoạt chất không được chỉ toàn số!");
            view.getTxtHoatChat().requestFocus();
            return false;
        }

        char c0 = hoatChat.charAt(0);
        if (!Character.isLetter(c0)) {
            showWarning("Hoạt chất phải bắt đầu bằng chữ cái!");
            view.getTxtHoatChat().requestFocus();
            return false;
        }

        if (!Character.isUpperCase(c0)) {
            showWarning("Chữ đầu của hoạt chất phải viết HOA!");
            view.getTxtHoatChat().requestFocus();
            return false;
        }

        if (!hoatChat.matches(REGEX_HOAT_CHAT)) {
            showWarning("Hoạt chất chứa ký tự không hợp lệ!\nChỉ dùng chữ, số, khoảng trắng và . , % / - ( ) + x × *");
            view.getTxtHoatChat().requestFocus();
            return false;
        }

        return true;
    }

    private boolean kiemTraDangBaoChe(String dangBaoChe) {
        if (dangBaoChe.isEmpty()) {
            showWarning("Vui lòng nhập dạng bào chế!");
            view.getTxtDangBaoChe().requestFocus();
            return false;
        }

        if (dangBaoChe.length() > 100) {
            showWarning("Dạng bào chế quá dài! (Tối đa 100 ký tự)");
            view.getTxtDangBaoChe().requestFocus();
            return false;
        }

        if (dangBaoChe.matches("^\\d+$")) {
            showWarning("Dạng bào chế không được chỉ toàn số!");
            view.getTxtDangBaoChe().requestFocus();
            return false;
        }

        char c0 = dangBaoChe.charAt(0);
        if (!Character.isLetter(c0)) {
            showWarning("Dạng bào chế phải bắt đầu bằng chữ cái!");
            view.getTxtDangBaoChe().requestFocus();
            return false;
        }

        if (!Character.isUpperCase(c0)) {
            showWarning("Chữ đầu của dạng bào chế phải viết HOA!");
            view.getTxtDangBaoChe().requestFocus();
            return false;
        }

        if (!dangBaoChe.matches(REGEX_DANG_BAO_CHE)) {
            showWarning("Dạng bào chế chứa ký tự không hợp lệ!\nChỉ dùng chữ, số, khoảng trắng và . , % / - ( )");
            view.getTxtDangBaoChe().requestFocus();
            return false;
        }

        return true;
    }

    private boolean kiemTraQuyCachDongGoi(String qc) {
        if (qc.isEmpty()) {
            showWarning("Vui lòng nhập quy cách đóng gói!");
            view.getTxtQuyCachDongGoi().requestFocus();
            return false;
        }

        if (qc.length() > 100) {
            showWarning("Quy cách đóng gói quá dài! (Tối đa 100 ký tự)");
            view.getTxtQuyCachDongGoi().requestFocus();
            return false;
        }

        if (qc.matches("^\\d+$")) {
            showWarning("Quy cách đóng gói không được chỉ toàn số!");
            view.getTxtQuyCachDongGoi().requestFocus();
            return false;
        }

        char c0 = qc.charAt(0);
        if (!Character.isLetter(c0)) {
            showWarning("Quy cách đóng gói phải bắt đầu bằng chữ cái!");
            view.getTxtQuyCachDongGoi().requestFocus();
            return false;
        }

        if (!Character.isUpperCase(c0)) {
            showWarning("Chữ đầu của quy cách đóng gói phải viết HOA!");
            view.getTxtQuyCachDongGoi().requestFocus();
            return false;
        }

        if (!qc.matches(REGEX_QUY_CACH_DONG_GOI)) {
            showWarning("Quy cách đóng gói chứa ký tự không hợp lệ!\nChỉ dùng chữ, số, khoảng trắng và . , % / - ( ) + x × *");
            view.getTxtQuyCachDongGoi().requestFocus();
            return false;
        }

        return true;
    }

    private boolean kiemTraHanSuDungForm() {
        if (view.getTxtHanSuDung().getDate() == null) {
            showWarning("Vui lòng chọn hạn sử dụng!");
            view.getTxtHanSuDung().requestFocus();
            return false;
        }

        Date hanSuDungDate = view.getTxtHanSuDung().getDate();
        LocalDate hanSuDung = hanSuDungDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        LocalDate ngayHienTai = LocalDate.now();
        LocalDate ngayToiThieu = ngayHienTai.plusDays(90);

        if (hanSuDung.isBefore(ngayToiThieu)) {
            long soNgayConLai = ChronoUnit.DAYS.between(ngayHienTai, hanSuDung);
            if (soNgayConLai < 0) {
                showWarning("Hạn sử dụng đã hết hạn!\nVui lòng chọn ngày trong tương lai.");
            } else {
                showWarning(
                        "Hạn sử dụng phải còn ít nhất 90 ngày!\n" +
                                "Hiện tại chỉ còn " + soNgayConLai + " ngày.\n" +
                                "Vui lòng chọn ngày từ " +
                                ngayToiThieu.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
                                " trở đi."
                );
            }
            view.getTxtHanSuDung().requestFocus();
            return false;
        }

        return true;
    }

    private boolean kiemTraTruongBatBuoc(String tenTruong, String giaTri, JTextField textField) {
        if (giaTri.isEmpty()) {
            showWarning("Vui lòng nhập " + tenTruong + "!");
            textField.requestFocus();
            return false;
        }
        if (giaTri.length() > 100) {
            showWarning(vietHoaChuCaiDau(tenTruong) + " quá dài! (Tối đa 100 ký tự)");
            textField.requestFocus();
            return false;
        }
        return true;
    }

    private boolean kiemTraSoLuongForm() {
        String soLuongStr = view.getTxtSoLuong().getText().trim();
        
        if (soLuongStr.isEmpty()) {
            showWarning("Vui lòng nhập số lượng!");
            view.getTxtSoLuong().requestFocus();
            return false;
        }

        try {
            int soLuong = Integer.parseInt(soLuongStr);
            
            if (soLuong < 0) {
                showWarning("Số lượng không được âm!");
                view.getTxtSoLuong().requestFocus();
                return false;
            }
            
        } catch (NumberFormatException e) {
            showWarning("Số lượng không hợp lệ! Vui lòng nhập số nguyên.");
            view.getTxtSoLuong().requestFocus();
            return false;
        }
        
        return true;
    }

    private boolean kiemTraGiaNhapForm() {
        String giaNhapStr = view.getTxtGiaNhap().getText().trim();
        if (giaNhapStr.isEmpty()) {
            showWarning("Vui lòng nhập giá nhập!");
            view.getTxtGiaNhap().requestFocus();
            return false;
        }

        try {
            double giaNhap = Double.parseDouble(giaNhapStr);
            if (giaNhap < 0) {
                showWarning("Giá nhập không được âm!");
                view.getTxtGiaNhap().requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showWarning("Giá nhập không hợp lệ! Vui lòng nhập số thực không âm.");
            view.getTxtGiaNhap().requestFocus();
            return false;
        }
        return true;
    }

    private boolean kiemTraGiaBanForm() {
        String giaBanStr = view.getTxtGiaBan().getText().trim();
        if (giaBanStr.isEmpty()) {
            showWarning("Vui lòng nhập giá bán!");
            view.getTxtGiaBan().requestFocus();
            return false;
        }

        try {
            double giaBan = Double.parseDouble(giaBanStr);
            if (giaBan < 0) {
                showWarning("Giá bán không được âm!");
                view.getTxtGiaBan().requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showWarning("Giá bán không hợp lệ! Vui lòng nhập số thực không âm.");
            view.getTxtGiaBan().requestFocus();
            return false;
        }
        return true;
    }

    // ================== CRUD ==================
    public void xuLyLuu() {
        try {
            if (maThuocDangChon != null && !maThuocDangChon.isEmpty()) {
                showWarning("Bạn đang ở chế độ cập nhật!\nVui lòng dùng 'Cập nhật' hoặc Làm mới để thêm mới.");
                return;
            }

            if (!kiemTraDuLieuThemMoi()) {
                return;
            }

            Thuoc thuoc = taoThuocTuForm();
            if (thuocDAO.themThuoc(thuoc)) {
                showInfo("Thêm thuốc thành công!\nMã thuốc: " + thuoc.getMa());
                taiDuLieuLenBang();
                xoaForm();
            } else {
                showError("Thêm thuốc thất bại!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi khi lưu thuốc: " + e.getMessage());
        }
    }

    public void xuLyLuuVaThemMoi() {
        try {
            if (maThuocDangChon != null && !maThuocDangChon.isEmpty()) {
                showWarning("Chức năng này chỉ dùng để thêm thuốc mới!\nVui lòng làm mới hoặc dùng 'Cập nhật'.");
                return;
            }

            if (!kiemTraDuLieuThemMoi()) {
                return;
            }

            Thuoc thuoc = taoThuocTuForm();
            if (thuocDAO.themThuoc(thuoc)) {
                showInfo("Thêm thuốc thành công!\nMã thuốc: " + thuoc.getMa());
                taiDuLieuLenBang();
                xoaForm();
                view.getTxtTenThuoc().requestFocus();
            } else {
                showError("Thêm thuốc thất bại!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi khi thêm thuốc: " + e.getMessage());
        }
    }

    public void xuLyCapNhat() {
        // ✅ Không bắt buộc phải tick checkbox, chỉ cần click chọn dòng (maThuocDangChon)
        if (maThuocDangChon == null || maThuocDangChon.isEmpty()) {
            showWarning("Vui lòng chọn thuốc cần cập nhật (click vào dòng trong bảng)!");
            return;
        }

        try {
            if (!kiemTraDuLieuCapNhat()) {
                return;
            }

            int xacNhan = JOptionPane.showConfirmDialog(
                    view,
                    "Bạn có chắc chắn muốn cập nhật thông tin thuốc:\nMã: " + maThuocDangChon +
                            "\nTên: " + view.getTxtTenThuoc().getText().trim() + "?",
                    "Xác nhận cập nhật",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (xacNhan != JOptionPane.YES_OPTION) {
                return;
            }

            Thuoc thuocHienTai = thuocDAO.layThuocTheoMa(maThuocDangChon);
            if (thuocHienTai == null) {
                showError("Không tìm thấy thuốc trong hệ thống!");
                return;
            }

            Thuoc thuoc = taoThuocTuForm();
            thuoc.setMa(maThuocDangChon);

            if (thuocDAO.capNhatThuoc(thuoc)) {
                showInfo("Cập nhật thông tin thuốc thành công!\nMã thuốc: " + thuoc.getMa());
                taiDuLieuLenBang(dangXemDaXoa); // load theo trạng thái hiện tại
                xoaForm();
                maThuocDangChon = null;
            } else {
                showError("Cập nhật thất bại! Vui lòng thử lại.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi khi cập nhật thuốc: " + e.getMessage());
        }
    }

    public void xuLyXoa() {
        List<String> danhSachMaXoa = layDanhSachMaThuocDuocChon();

        if (danhSachMaXoa.isEmpty()) {
            showWarning("Vui lòng tick chọn thuốc cần xóa!");
            return;
        }

        // ✅ Kiểm tra số lượng tồn trước khi xóa
        try {
            List<String> thuocCoSoLuongTon = new ArrayList<>();
            for (String maThuoc : danhSachMaXoa) {
                Thuoc thuoc = thuocDAO.layThuocTheoMa(maThuoc);
                if (thuoc != null && thuoc.getSoLuong() > 0) {
                    thuocCoSoLuongTon.add(thuoc.getTenThuoc() + " (SL: " + thuoc.getSoLuong() + ")");
                }
            }

            if (!thuocCoSoLuongTon.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                sb.append("Không thể xóa thuốc còn số lượng tồn!\n\n");
                sb.append("Các thuốc sau còn số lượng tồn:\n");
                int limit = Math.min(thuocCoSoLuongTon.size(), 10);
                for (int i = 0; i < limit; i++) {
                    sb.append("• ").append(thuocCoSoLuongTon.get(i)).append("\n");
                }
                if (thuocCoSoLuongTon.size() > limit) {
                    sb.append("... và ").append(thuocCoSoLuongTon.size() - limit).append(" thuốc khác\n");
                }
                sb.append("\nVui lòng xuất hết thuốc trước khi xóa!");
                showWarning(sb.toString());
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi khi kiểm tra số lượng tồn: " + e.getMessage());
            return;
        }

        String thongBao = danhSachMaXoa.size() == 1
                ? "Bạn có chắc chắn muốn xóa thuốc này?"
                : "Bạn có chắc chắn muốn xóa " + danhSachMaXoa.size() + " thuốc?";

        int xacNhan = JOptionPane.showConfirmDialog(
                view, thongBao, "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE
        );

        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int soLuongXoaThanhCong = 0;
            int soLuongXoaThatBai = 0;

            if (danhSachMaXoa.size() > 1) {
                soLuongXoaThanhCong = thuocDAO.xoaNhieuThuoc(danhSachMaXoa);
                soLuongXoaThatBai = danhSachMaXoa.size() - soLuongXoaThanhCong;
            } else {
                boolean thanhCong = thuocDAO.xoaThuoc(danhSachMaXoa.get(0));
                soLuongXoaThanhCong = thanhCong ? 1 : 0;
                soLuongXoaThatBai = thanhCong ? 0 : 1;
            }

            if (soLuongXoaThanhCong > 0) {
                String thongBaoKetQua = "Đã xóa " + soLuongXoaThanhCong + " thuốc thành công!";
                if (soLuongXoaThatBai > 0) {
                    thongBaoKetQua += "\n" + soLuongXoaThatBai + " thuốc xóa thất bại!";
                }
                showInfo(thongBaoKetQua);
                taiDuLieuLenBang(dangXemDaXoa);
                xoaForm();
            } else {
                showError("Xóa thuốc thất bại!");
            }
        } catch (Exception e) {
            System.err.println("Lỗi khi xóa thuốc: " + e.getMessage());
            showError("Lỗi khi xóa thuốc: " + e.getMessage());
        }
    }

    public void xuLyChuyenDoiDanhSach() {
        if (dangXemDaXoa) {
            taiDuLieuLenBang(false);
            view.getBtnXemLuoi().setText("Danh sách ẩn (Ctrl+H)");
            view.getBtnKhoiPhuc().setEnabled(false);
            dangXemDaXoa = false;
        } else {
            hienThiThuocDaXoa();
            view.getBtnXemLuoi().setText("Danh sách hoạt động (Ctrl+H)");
            view.getBtnKhoiPhuc().setEnabled(true);
            dangXemDaXoa = true;
        }

        // ✅ Chỉ xóa form, bỏ tick checkbox, nhưng giữ nguyên chế độ danh sách hiện tại
        xoaFormKhongDoiDanhSachVaTimKiem();
    }

    public void hienThiThuocDaXoa() {
        try {
            DefaultTableModel mauBang = view.getMauBang();
            mauBang.setRowCount(0);

            DateTimeFormatter dinhDangNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            List<Thuoc> danhSach = thuocDAO.layDanhSachThuocDaXoa();

            for (Thuoc thuoc : danhSach) {
                LocalDate HSD = thuoc.getHanSuDung();
                String HSDStr = HSD != null ? HSD.format(dinhDangNgay) : "Chưa xác định";

                mauBang.addRow(new Object[]{
                        false,
                        thuoc.getMa(),
                        thuoc.getTenThuoc(),
                        thuoc.getNhomThuoc() != null ? thuoc.getNhomThuoc().getTenNhomThuoc() : "",
                        dinhDangTien(thuoc.getGiaNhap()),
                        dinhDangTien(thuoc.getGiaBan()),
                        thuoc.getNhaSanXuat() != null ? thuoc.getNhaSanXuat().getTenNhaSX() : "",
                        thuoc.getSoLo(),
                        HSDStr,
                        thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getTenDonViTinh() : "",
                        thuoc.getSoLuong(),
                        thuoc.getViTriKe() != null ? thuoc.getViTriKe().getHang() + " - " + thuoc.getViTriKe().getCot() : "",
                        "Đã xóa"
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi khi tải danh sách thuốc đã xóa: " + e.getMessage());
        }
    }

    public void hienThiThuocChuaXoa() {
        try {
            DefaultTableModel mauBang = view.getMauBang();
            mauBang.setRowCount(0);

            DateTimeFormatter dinhDangNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            List<Thuoc> danhSach = thuocDAO.layDanhSachThuocChuaXoa();

            for (Thuoc thuoc : danhSach) {
                LocalDate HSD = thuoc.getHanSuDung();
                String HSDStr = HSD != null ? HSD.format(dinhDangNgay) : "Chưa xác định";

                mauBang.addRow(new Object[]{
                        false,
                        thuoc.getMa(),
                        thuoc.getTenThuoc(),
                        thuoc.getNhomThuoc() != null ? thuoc.getNhomThuoc().getTenNhomThuoc() : "",
                        dinhDangTien(thuoc.getGiaNhap()),
                        dinhDangTien(thuoc.getGiaBan()),
                        thuoc.getNhaSanXuat() != null ? thuoc.getNhaSanXuat().getTenNhaSX() : "",
                        thuoc.getSoLo(),
                        HSDStr,
                        thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getTenDonViTinh() : "",
                        thuoc.getSoLuong(),
                        thuoc.getViTriKe() != null ? thuoc.getViTriKe().getHang() + " - " + thuoc.getViTriKe().getCot() : "",
                        "Hoạt động"
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi khi tải danh sách thuốc chưa xóa: " + e.getMessage());
        }
    }

    public void xuLyKhoiPhuc() {
        List<String> danhSachMaKhoiPhuc = layDanhSachMaThuocDuocChon();

        if (danhSachMaKhoiPhuc.isEmpty()) {
            showWarning("Vui lòng tick chọn thuốc cần khôi phục!");
            return;
        }

        String thongBao = danhSachMaKhoiPhuc.size() == 1
                ? "Bạn có chắc chắn muốn khôi phục thuốc này?"
                : "Bạn có chắc chắn muốn khôi phục " + danhSachMaKhoiPhuc.size() + " thuốc?";

        int xacNhan = JOptionPane.showConfirmDialog(
                view,
                thongBao,
                "Xác nhận khôi phục",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int soLuongKhoiPhuc = 0;
            for (String ma : danhSachMaKhoiPhuc) {
                if (thuocDAO.khoiPhucThuoc(ma)) {
                    soLuongKhoiPhuc++;
                }
            }

            if (soLuongKhoiPhuc > 0) {
                showInfo("Đã khôi phục " + soLuongKhoiPhuc + " thuốc thành công!");
                hienThiThuocDaXoa();
            } else {
                showError("Không thể khôi phục thuốc!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi khi khôi phục thuốc: " + e.getMessage());
        }
    }

    public void taiDuLieuLenBang(boolean includeDeleted) {
        try {
            DefaultTableModel mauBang = view.getMauBang();
            mauBang.setRowCount(0);

            DateTimeFormatter dinhDangNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            List<Thuoc> danhSach = thuocDAO.layTatCaThuoc(includeDeleted);

            for (Thuoc thuoc : danhSach) {
                LocalDate HSD = thuoc.getHanSuDung();
                String HSDStr = HSD != null ? HSD.format(dinhDangNgay) : "Chưa xác định";

                mauBang.addRow(new Object[]{
                        false,
                        thuoc.getMa(),
                        thuoc.getTenThuoc(),
                        thuoc.getNhomThuoc() != null ? thuoc.getNhomThuoc().getTenNhomThuoc() : "",
                        dinhDangTien(thuoc.getGiaNhap()),
                        dinhDangTien(thuoc.getGiaBan()),
                        thuoc.getNhaSanXuat() != null ? thuoc.getNhaSanXuat().getTenNhaSX() : "",
                        thuoc.getSoLo(),
                        HSDStr,
                        thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getTenDonViTinh() : "",
                        thuoc.getSoLuong(),
                        thuoc.getViTriKe() != null ? thuoc.getViTriKe().getHang() + " - " + thuoc.getViTriKe().getCot() : "",
                        thuoc.isTrangThai() ? "Hoạt động" : "Đã xóa"
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi khi tải dữ liệu: " + e.getMessage());
        }
    }

    public void taiDuLieuLenBang() {
        taiDuLieuLenBang(false);
    }

    private Thuoc taoThuocTuForm() throws Exception {
        Thuoc thuoc = new Thuoc();
        thuoc.setMa(view.getTxtMaThuoc().getText().trim());
        thuoc.setNhomThuoc((NhomThuoc) view.getCboNhomThuoc().getSelectedItem());
        thuoc.setViTriKe((ViTriKe) view.getCboViTriKe().getSelectedItem());
        thuoc.setTenThuoc(view.getTxtTenThuoc().getText().trim());
        thuoc.setHoatChat(view.getTxtHoatChat().getText().trim());
        thuoc.setHamLuong(view.getTxtHamLuong().getText().trim());
        thuoc.setDangBaoChe(view.getTxtDangBaoChe().getText().trim());
        thuoc.setQuyCachDongGoi(view.getTxtQuyCachDongGoi().getText().trim());
        thuoc.setSoDangKy(view.getTxtSoDK().getText().trim());
        thuoc.setNhaSanXuat((NhaSanXuat) view.getCboNhaSX().getSelectedItem());
        thuoc.setSoLo(view.getTxtSoLo().getText().trim());

        Date hanSuDungDate = view.getTxtHanSuDung().getDate();
        if (hanSuDungDate != null) {
            thuoc.setHanSuDung(
                    hanSuDungDate.toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
            );
        } else {
            throw new Exception("Hạn sử dụng không được để trống!");
        }

        thuoc.setDonViTinh((DonViTinh) view.getCboDonViTinh().getSelectedItem());
        thuoc.setSoLuong(Integer.parseInt(view.getTxtSoLuong().getText().trim()));
        thuoc.setGiaNhap(Double.parseDouble(view.getTxtGiaNhap().getText().trim()));
        thuoc.setGiaBan(Double.parseDouble(view.getTxtGiaBan().getText().trim()));

        thuoc.setUrlAnhThuoc(view.getUrlAnhThuoc());

        return thuoc;
    }

    public void taoMaTuDong() {
        try {
            String maMoi = thuocDAO.taoMaThuocTuDong();
            view.getTxtMaThuoc().setText(maMoi);
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Lỗi khi tạo mã tự động: " + e.getMessage());
            view.getTxtMaThuoc().setText("TH00000001");
        }
    }

    // ✅ Dừng trạng thái editing trong bảng để tránh giữ lại 1 checkbox khi nhấn F5
    private void dungEditingBangNeuCo() {
        if (view.getTblThuoc() != null && view.getTblThuoc().isEditing()) {
            try {
                view.getTblThuoc().getCellEditor().stopCellEditing();
            } catch (Exception ex) {
                // bỏ qua
            }
        }
    }

    public void xoaForm() {
        try {
            // ✅ Dừng editing trong bảng trước khi thao tác model
            dungEditingBangNeuCo();

            DefaultTableModel mauBang = view.getMauBang();
            view.getTxtMaThuoc().setText(thuocDAO.taoMaThuocTuDong());
            xoaCacTruongNhapLieu();

            // ✅ Bỏ check tất cả checkbox trong bảng
            for (int i = 0; i < mauBang.getRowCount(); i++) {
                mauBang.setValueAt(false, i, 0);
            }

            // ✅ Bỏ luôn tick checkbox header
            if (view.getChkHeaderAll() != null) {
                view.getChkHeaderAll().setSelected(false);
            }
            if (view.getTblThuoc() != null) {
                view.getTblThuoc().getTableHeader().repaint();
            }

            maThuocDangChon = null;

            // ✅ Reset luôn thanh tìm kiếm nhưng GIỮ placeholder
            resetThanhTimKiem();

            view.getTxtTenThuoc().requestFocus();
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Lỗi khi xóa form: " + e.getMessage());
        }
    }

    // ✅ Xóa form nhưng KHÔNG reset thanh tìm kiếm, KHÔNG đổi danh sách
    private void xoaFormKhongDoiDanhSachVaTimKiem() {
        try {
            // ✅ Dừng editing trong bảng
            dungEditingBangNeuCo();

            DefaultTableModel mauBang = view.getMauBang();

            // Tạo lại mã thuốc mới
            view.getTxtMaThuoc().setText(thuocDAO.taoMaThuocTuDong());

            // Xóa các trường nhập liệu
            xoaCacTruongNhapLieu();

            // Bỏ check tất cả checkbox trong bảng
            for (int i = 0; i < mauBang.getRowCount(); i++) {
                mauBang.setValueAt(false, i, 0);
            }

            // ✅ Bỏ tick checkbox header (vì mình đã bỏ check các dòng)
            if (view.getChkHeaderAll() != null) {
                view.getChkHeaderAll().setSelected(false);
            }
            if (view.getTblThuoc() != null) {
                view.getTblThuoc().getTableHeader().repaint();
            }

            // Reset trạng thái thuốc đang chọn
            maThuocDangChon = null;

            // Focus lại tên thuốc
            view.getTxtTenThuoc().requestFocus();
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Lỗi khi xóa form: " + e.getMessage());
        }
    }

    public void xoaFormKhongXoaCheckbox() {
        try {
            dungEditingBangNeuCo();
            view.getTxtMaThuoc().setText(thuocDAO.taoMaThuocTuDong());
            xoaCacTruongNhapLieu();
            maThuocDangChon = null;
            view.getTxtTenThuoc().requestFocus();
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Lỗi khi xóa form: " + e.getMessage());
        }
    }

    private void xoaCacTruongNhapLieu() {
        view.getTxtTenThuoc().setText("");
        view.getTxtHoatChat().setText("");
        view.getTxtHamLuong().setText("");
        view.getTxtDangBaoChe().setText("");
        view.getTxtQuyCachDongGoi().setText("");
        view.getTxtSoDK().setText("");
        view.getCboNhaSX().setSelectedIndex(-1);
        view.getTxtSoLo().setText("");
        view.getTxtHanSuDung().setDate(null);
        view.getCboDonViTinh().setSelectedIndex(-1);
        view.getTxtSoLuong().setText("");
        view.getTxtGiaNhap().setText("");
        view.getTxtGiaBan().setText("");
        view.getCboViTriKe().setSelectedIndex(-1);
        view.getCboNhomThuoc().setSelectedIndex(-1);
        view.setUrlAnhThuoc(null);
        view.hienThiAnhThuoc((String) null);
    }

    private List<String> layDanhSachMaThuocDuocChon() {
        List<String> danhSachMa = new ArrayList<>();
        DefaultTableModel mauBang = view.getMauBang();
        for (int i = 0; i < mauBang.getRowCount(); i++) {
            Boolean isChecked = (Boolean) mauBang.getValueAt(i, 0);
            if (isChecked != null && isChecked) {
                String maThuoc = (String) mauBang.getValueAt(i, 1);
                danhSachMa.add(maThuoc);
            }
        }
        return danhSachMa;
    }

    // ✅ Xuất Excel: chỉ xuất các dòng được tick
    public void xuatExcelTuBang() {
        try {
            DefaultTableModel model = view.getMauBang();
            int colCount = model.getColumnCount();

            List<Integer> selectedRows = new ArrayList<>();
            for (int i = 0; i < model.getRowCount(); i++) {
                Boolean isChecked = (Boolean) model.getValueAt(i, 0);
                if (isChecked != null && isChecked) {
                    selectedRows.add(i);
                }
            }

            if (selectedRows.isEmpty()) {
                showWarning("Vui lòng tích chọn ít nhất một thuốc cần xuất file!");
                return;
            }

            DefaultTableModel exportModel = new DefaultTableModel();
            Object[] headers = new Object[colCount];
            for (int c = 0; c < colCount; c++) {
                headers[c] = model.getColumnName(c);
            }
            exportModel.setColumnIdentifiers(headers);

            for (int rowIndex : selectedRows) {
                Object[] rowData = new Object[colCount];
                for (int c = 0; c < colCount; c++) {
                    rowData[c] = model.getValueAt(rowIndex, c);
                }
                exportModel.addRow(rowData);
            }

            JTable exportTable = new JTable(exportModel);

            utils.NhapXuatFileExcel.xuatBangRaExcel(
                    view,
                    exportTable,
                    "Thuoc"
            );

            showInfo("Đã xuất " + selectedRows.size() + " thuốc ra file Excel!");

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

    public void nhapExcelThuoc() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn file Excel danh sách thuốc");
        chooser.setFileFilter(new FileNameExtensionFilter("Excel (.xlsx)", "xlsx"));

        int kq = chooser.showOpenDialog(view);
        if (kq != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (file == null || !file.exists()) {
            showError("File không hợp lệ hoặc không tồn tại!");
            return;
        }

        List<String> danhSachThongBao = new ArrayList<>();
        int soDongThanhCong = 0;
        int soDongBoQua = 0;

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                showError("File Excel rỗng hoặc không có sheet!");
                return;
            }

            final int offset = 0;

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;

                String maThuocExcel   = layChuoiTuO(row, offset + 1).trim();
                String maNhomThuoc    = layChuoiTuO(row, offset + 2).trim();
                String maViTriKe      = layChuoiTuO(row, offset + 3).trim();
                String tenThuoc       = layChuoiTuO(row, offset + 4).trim();
                String hoatChat       = layChuoiTuO(row, offset + 5).trim();
                String hamLuong       = layChuoiTuO(row, offset + 6).trim();
                String dangBaoChe     = layChuoiTuO(row, offset + 7).trim();
                String quyCachDongGoi = layChuoiTuO(row, offset + 8).trim();
                String soDangKy       = layChuoiTuO(row, offset + 9).trim();
                String maNhaSX        = layChuoiTuO(row, offset + 10).trim();
                String soLo           = layChuoiTuO(row, offset + 11).trim();

                Cell cellHanSuDung    = row.getCell(offset + 12);
                String hanSuDungStr   = layChuoiTuO(row, offset + 12).trim();
                LocalDate hanSuDung   = parseNgayExcelThuoc(cellHanSuDung, hanSuDungStr);

                String maDonViTinh    = layChuoiTuO(row, offset + 13).trim();
                Integer soLuong       = laySoNguyenTuO(row, offset + 14);
                Double giaNhap        = laySoThucTuO(row, offset + 15);
                Double giaBan         = laySoThucTuO(row, offset + 16);

                // Bỏ qua dòng trống
                if (tenThuoc.isEmpty() && hoatChat.isEmpty() && soDangKy.isEmpty() && soLo.isEmpty()) {
                    continue;
                }

                Thuoc t = new Thuoc();

                // ✅ XỬ LÝ MÃ THUỐC
                String maInsert;
                try {
                    if (maThuocExcel.isEmpty()) {
                        maInsert = thuocDAO.taoMaThuocTuDong();
                    } else {
                        if (!isMaThuocHopLeFormatTH(maThuocExcel)) {
                            maInsert = thuocDAO.taoMaThuocTuDong();
                            danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": Mã thuốc '" + maThuocExcel + 
                                              "' không đúng định dạng TH########. Đã tự động sinh mã mới: " + maInsert);
                        } else {
                            if (thuocDAO.kiemTraMaTonTai(maThuocExcel)) {
                                maInsert = thuocDAO.taoMaThuocTuDong();
                                danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": Mã thuốc '" + maThuocExcel + 
                                                  "' đã tồn tại. Đã tự động sinh mã mới: " + maInsert);
                            } else {
                                maInsert = maThuocExcel;
                            }
                        }
                    }
                } catch (SQLException sqlEx) {
                    danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": LỖI khi tạo mã thuốc tự động");
                    soDongBoQua++;
                    continue;
                }

                t.setMa(maInsert);

                // Xử lý các trường khác
                if (!maNhomThuoc.isEmpty()) {
                    NhomThuoc nhom = new NhomThuoc();
                    nhom.setMa(maNhomThuoc);
                    t.setNhomThuoc(nhom);
                } else {
                    t.setNhomThuoc(null);
                }

                if (!maViTriKe.isEmpty()) {
                    ViTriKe vtk = new ViTriKe();
                    vtk.setMa(maViTriKe);
                    t.setViTriKe(vtk);
                } else {
                    t.setViTriKe(null);
                }

                t.setTenThuoc(tenThuoc);
                t.setHoatChat(hoatChat);
                t.setHamLuong(hamLuong);
                t.setDangBaoChe(dangBaoChe);
                t.setQuyCachDongGoi(quyCachDongGoi);
                t.setSoDangKy(soDangKy);

                if (!maNhaSX.isEmpty()) {
                    NhaSanXuat nsx = new NhaSanXuat();
                    nsx.setMa(maNhaSX);
                    t.setNhaSanXuat(nsx);
                } else {
                    t.setNhaSanXuat(null);
                }

                t.setSoLo(soLo);
                t.setHanSuDung(hanSuDung);

                if (!maDonViTinh.isEmpty()) {
                    DonViTinh dvt = new DonViTinh();
                    dvt.setMa(maDonViTinh);
                    t.setDonViTinh(dvt);
                } else {
                    t.setDonViTinh(null);
                }

                t.setSoLuong(soLuong != null ? soLuong : -1);
                t.setGiaNhap(giaNhap != null ? giaNhap : -1);
                t.setGiaBan(giaBan != null ? giaBan : -1);

                // VALIDATION
                if (tenThuoc.isEmpty()) {
                    danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": 'Tên thuốc' không được để trống");
                    soDongBoQua++;
                    continue;
                }

                if (hoatChat.isEmpty()) {
                    danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": 'Hoạt chất' không được để trống");
                    soDongBoQua++;
                    continue;
                }

                if (hanSuDung == null) {
                    danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": 'Hạn sử dụng' không đọc được");
                    soDongBoQua++;
                    continue;
                } else {
                    LocalDate minValid = LocalDate.now().plusDays(90);
                    if (hanSuDung.isBefore(minValid)) {
                        danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": 'Hạn sử dụng' phải còn ít nhất 90 ngày");
                        soDongBoQua++;
                        continue;
                    }
                }

                if (t.getDonViTinh() == null || t.getDonViTinh().getMa() == null || t.getDonViTinh().getMa().isEmpty()) {
                    danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": 'Đơn vị tính' chưa có mã");
                    soDongBoQua++;
                    continue;
                }

                if (t.getSoLuong() <= 0) {
                    danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": 'Số lượng' phải > 0");
                    soDongBoQua++;
                    continue;
                }

                if (t.getGiaNhap() < 0 || t.getGiaBan() < 0) {
                    danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": 'Giá' không hợp lệ");
                    soDongBoQua++;
                    continue;
                }

                if (soLo.isEmpty() || soDangKy.isEmpty()) {
                    danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": 'Số lô/Số ĐK' không được trống");
                    soDongBoQua++;
                    continue;
                }

                if (t.getNhaSanXuat() == null || t.getNhaSanXuat().getMa() == null || t.getNhaSanXuat().getMa().isEmpty()) {
                    danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": 'Nhà SX' chưa có mã");
                    soDongBoQua++;
                    continue;
                }

                if (t.getNhomThuoc() == null || t.getNhomThuoc().getMa() == null || t.getNhomThuoc().getMa().isEmpty()) {
                    danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": 'Nhóm thuốc' chưa có mã");
                    soDongBoQua++;
                    continue;
                }

                // Thêm vào database
                boolean ok = thuocDAO.themThuoc(t);
                if (ok) {
                    soDongThanhCong++;
                } else {
                    danhSachThongBao.add("Hàng " + (rowIndex + 1) + ": LỖI khi lưu vào database");
                    soDongBoQua++;
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            showError("Lỗi đọc file Excel thuốc: " + ex.getMessage());
            return;
        }

        // Refresh bảng
        try {
            taiDuLieuLenBang(dangXemDaXoa);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ✅ HIỂN THỊ KẾT QUẢ - ĐÃ SỬA
        if (soDongBoQua == 0) {
            showInfo("✅ Import hoàn tất.\n\nThành công: " + soDongThanhCong + " dòng");
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Import hoàn tất.\n\n")
              .append("✔ Thành công: ").append(soDongThanhCong).append(" dòng\n")
              .append("✘ Bỏ qua: ").append(soDongBoQua).append(" dòng\n\n");

            int gioiHan = Math.min(danhSachThongBao.size(), 10);
            for (int i = 0; i < gioiHan; i++) {
                sb.append("- ").append(danhSachThongBao.get(i)).append("\n");
            }
            if (danhSachThongBao.size() > gioiHan) {
                sb.append("... và ").append(danhSachThongBao.size() - gioiHan).append(" thông báo khác");
            }

            showWarning(sb.toString());
        }
    }

    private boolean isMaThuocHopLeFormatTH(String ma) {
        if (ma == null) return false;
        return ma.matches("^TH\\d{8}$");
    }

    private LocalDate parseNgayExcelThuoc(Cell cell, String textBackup) {
        try {
            if (cell != null && cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                Date d = cell.getDateCellValue();
                return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            }
        } catch (Exception ignored) {}

        try {
            if (cell != null && cell.getCellType() == CellType.FORMULA) {
                double numeric = cell.getNumericCellValue();
                Date d = DateUtil.getJavaDate(numeric);
                if (d != null) {
                    return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                }
            }
        } catch (Exception ignored) {}

        if (textBackup != null && !textBackup.trim().isEmpty()) {
            String txt = textBackup.trim();

            try {
                DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                return LocalDate.parse(txt, f);
            } catch (Exception ignored) {}

            try {
                DateTimeFormatter f = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                return LocalDate.parse(txt, f);
            } catch (Exception ignored) {}

            try {
                return LocalDate.parse(txt);
            } catch (Exception ignored) {}
        }

        return null;
    }

    private String layChuoiTuO(Row row, int colIndex) {
        if (row == null) return "";
        Cell cell = row.getCell(colIndex);
        if (cell == null) return "";

        try {
            switch (cell.getCellType()) {
                case STRING:
                    return cell.getStringCellValue() != null ? cell.getStringCellValue().trim() : "";

                case NUMERIC:
                    if (DateUtil.isCellDateFormatted(cell)) {
                        Date d = cell.getDateCellValue();
                        LocalDate ld = d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                        return ld.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                    } else {
                        double v = cell.getNumericCellValue();
                        long asLong = (long) v;
                        if (Math.abs(v - asLong) < 0.0000001) {
                            return String.valueOf(asLong);
                        } else {
                            return String.valueOf(v);
                        }
                    }

                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());

                case FORMULA:
                    try {
                        return cell.getStringCellValue().trim();
                    } catch (Exception e1) {
                        try {
                            double v2 = cell.getNumericCellValue();
                            long asLong2 = (long) v2;
                            if (Math.abs(v2 - asLong2) < 0.0000001) {
                                return String.valueOf(asLong2);
                            } else {
                                return String.valueOf(v2);
                            }
                        } catch (Exception e2) {
                            return "";
                        }
                    }

                default:
                    return "";
            }
        } catch (Exception ex) {
            return "";
        }
    }

    private Integer laySoNguyenTuO(Row row, int colIndex) {
        String raw = layChuoiTuO(row, colIndex);
        if (raw.isEmpty()) return null;
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double laySoThucTuO(Row row, int colIndex) {
        String raw = layChuoiTuO(row, colIndex);
        if (raw.isEmpty()) return null;
        try {
            return Double.parseDouble(raw.replace(",", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ✅ Tìm kiếm live với debounce
    private void khoiTaoTimKiemLive() {
        tkDebounce = new javax.swing.Timer(DEBOUNCE_DELAY, e -> thucHienTimKiem());
        tkDebounce.setRepeats(false);

        view.getTxtTimKiem().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                khoiDongTimKiemDebounce();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                khoiDongTimKiemDebounce();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                khoiDongTimKiemDebounce();
            }
        });
    }

    private void khoiDongTimKiemDebounce() {
        if (tkDebounce.isRunning()) {
            tkDebounce.restart();
        } else {
            tkDebounce.start();
        }
    }

    private void thucHienTimKiem() {
        String raw = view.getTxtTimKiem().getText();
        if (raw == null) raw = "";
        String tuKhoa = raw.trim();

        // ✅ Nếu đang là placeholder thì coi như rỗng
        if (PLACEHOLDER_TIM_KIEM.equals(raw)) {
            tuKhoa = "";
        }

        try {
            DefaultTableModel mauBang = view.getMauBang();
            mauBang.setRowCount(0);

            List<Thuoc> danhSach;

            if (tuKhoa.isEmpty()) {
                danhSach = thuocDAO.layTatCaThuoc(false);
                dangXemDaXoa = false;
                view.getBtnXemLuoi().setText("Danh sách ẩn (Ctrl+H)");
                view.getBtnKhoiPhuc().setEnabled(false);
            } else {
                danhSach = thuocDAO.timKiemThuocDonGian(tuKhoa);
                dangXemDaXoa = false;
            }

            hienThiDanhSachThuocLenBang(danhSach);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Lỗi tìm kiếm live: " + e.getMessage());
        }
    }

    private void hienThiDanhSachThuocLenBang(List<Thuoc> danhSach) {
        DefaultTableModel mauBang = view.getMauBang();
        DateTimeFormatter dinhDangNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (Thuoc thuoc : danhSach) {
            LocalDate HSD = thuoc.getHanSuDung();
            String HSDStr = HSD != null ? HSD.format(dinhDangNgay) : "Chưa xác định";

            mauBang.addRow(new Object[]{
                    false,
                    thuoc.getMa(),
                    thuoc.getTenThuoc(),
                    thuoc.getNhomThuoc() != null ? thuoc.getNhomThuoc().getTenNhomThuoc() : "",
                    dinhDangTien(thuoc.getGiaNhap()),
                    dinhDangTien(thuoc.getGiaBan()),
                    thuoc.getNhaSanXuat() != null ? thuoc.getNhaSanXuat().getTenNhaSX() : "",
                    thuoc.getSoLo(),
                    HSDStr,
                    thuoc.getDonViTinh() != null ? thuoc.getDonViTinh().getTenDonViTinh() : "",
                    thuoc.getSoLuong(),
                    thuoc.getViTriKe() != null ? thuoc.getViTriKe().getHang() + " - " + thuoc.getViTriKe().getCot() : "",
                    thuoc.isTrangThai() ? "Hoạt động" : "Đã xóa"
            });
        }
    }

    public void themPlaceholderTimKiem() {
        JTextField txtTimKiem = view.getTxtTimKiem();
        txtTimKiem.setText(PLACEHOLDER_TIM_KIEM);
        txtTimKiem.setForeground(new java.awt.Color(150, 150, 150));

        txtTimKiem.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (txtTimKiem.getText().equals(PLACEHOLDER_TIM_KIEM)) {
                    txtTimKiem.setText("");
                    txtTimKiem.setForeground(new java.awt.Color(0, 0, 0));
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (txtTimKiem.getText().isEmpty()) {
                    txtTimKiem.setText(PLACEHOLDER_TIM_KIEM);
                    txtTimKiem.setForeground(new java.awt.Color(150, 150, 150));
                }
            }
        });
    }

    // ✅ Reset ô tìm kiếm về placeholder (không mất)
    private void resetThanhTimKiem() {
        JTextField txtTimKiem = view.getTxtTimKiem();
        if (txtTimKiem != null) {
            txtTimKiem.setText(PLACEHOLDER_TIM_KIEM);
            txtTimKiem.setForeground(new java.awt.Color(150, 150, 150));
            thucHienTimKiem();
        }
    }

    // ✅ Nút Thoát
    public void xuLyThoat() {
        Window w = SwingUtilities.getWindowAncestor(view);
        if (w != null) {
            w.dispose();
        }
    }

    private String vietHoaChuCaiDau(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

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
        if (tkDebounce != null) {
            tkDebounce.stop();
        }
        thuocDAO.closeConnection();
        super.finalize();
    }
}
