package controller;

import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import dao.PhieuHuyThuocDAO;
import entity.PhieuHuyThuoc;
import gui.forms.LichSuPhieuHuyForm;

/**
 * Controller cho màn Lịch sử phiếu hủy
 * Gần giống TimKiemHoaDonController nhưng chỉ có:
 * - Ô tìm kiếm (từ khóa)
 * - Khoảng thời gian (từ ngày / đến ngày)
 */
public class LichSuPhieuHuyController {

    private static final String PLACEHOLDER_SEARCH = "Nhập mã phiếu hủy, nhân viên, lý do, địa điểm";
    private static final String DINH_DANG_TIEN = "#,###";
    private static final String DINH_DANG_NGAY_GIO = "HH:mm dd/MM/yyyy";
    private static final String DINH_DANG_NGAY = "dd/MM/yyyy";

    private final LichSuPhieuHuyForm view;
    private final PhieuHuyThuocDAO phieuHuyDAO;
    private final TableRowSorter<DefaultTableModel> sorter;

    private final DecimalFormat dfTien = new DecimalFormat(DINH_DANG_TIEN);
    private final SimpleDateFormat sdfNgayGio = new SimpleDateFormat(DINH_DANG_NGAY_GIO);
    private final SimpleDateFormat sdfNgay = new SimpleDateFormat(DINH_DANG_NGAY);

    public LichSuPhieuHuyController(LichSuPhieuHuyForm view) {
        this.view = view;
        this.phieuHuyDAO = new PhieuHuyThuocDAO();

        // Sorter dùng cho lọc cục bộ trên JTable
        this.sorter = new TableRowSorter<>(view.getMoHinhBangPhieuHuy());
        view.getBangPhieuHuy().setRowSorter(this.sorter);

        // Khởi tạo dữ liệu lần đầu
        loadTatCaPhieuHuyToTable();

        // Đăng ký các sự kiện
        dangKySuKienSearchText();
        ganSuKienLocTheoNgay();
        ganSuKienLamMoi();
    }

    // ===================== LOAD FULL =====================

    private void loadTatCaPhieuHuyToTable() {
        if (phieuHuyDAO == null) return;

        List<PhieuHuyThuoc> ds = phieuHuyDAO.layTatCaPhieuHuy();
        doDuLieuLenBang(ds);

        // Bỏ mọi filter cục bộ
        sorter.setRowFilter(null);
    }

    // ===================== SEARCH REALTIME (CỤC BỘ) =====================

    private void dangKySuKienSearchText() {
        final JTextField txt = view.getTxtTimKiem();

        // Xử lý placeholder
        txt.setText(PLACEHOLDER_SEARCH);
        txt.setForeground(Color.GRAY);

        txt.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txt.getText().equals(PLACEHOLDER_SEARCH)) {
                    txt.setText("");
                    txt.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txt.getText().trim().isEmpty()) {
                    txt.setText(PLACEHOLDER_SEARCH);
                    txt.setForeground(Color.GRAY);
                }
            }
        });

        // Lọc realtime trên bảng hiện tại (RowSorter)
        txt.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                locPhieuHuyTheoTuKhoaCucBo();
            }
        });
    }

    /**
     * Lọc cục bộ trên JTable bằng RowFilter (không gọi DB)
     * Dùng khi gõ trong ô tìm kiếm
     */
    private void locPhieuHuyTheoTuKhoaCucBo() {
        String keyword = view.getTxtTimKiem().getText().trim();

        // Bỏ qua placeholder
        if (keyword.isEmpty() || keyword.equals(PLACEHOLDER_SEARCH)) {
            sorter.setRowFilter(null);
            return;
        }

        try {
            // Tùy vào cấu trúc cột:
            // 0: checkbox
            // 1: Mã phiếu hủy
            // 2: Nhân viên hủy
            // 3: Thời gian lập
            // 4: Giá trị hủy
            // 5: Phương thức
            // 6: Địa điểm
            // 7: Ngày duyệt
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + keyword,
                    1, // mã phiếu hủy
                    2, // nhân viên
                    5, // phương thức
                    6  // địa điểm
            ));
        } catch (Exception ex) {
            sorter.setRowFilter(null);
        }
    }

    // ===================== LỌC NÂNG CAO (KHOẢNG NGÀY) =====================

    private void ganSuKienLocTheoNgay() {
        if (view.getDateFrom() != null) {
            view.getDateFrom().addPropertyChangeListener("date", e -> thucHienLocTheoNgay());
        }
        if (view.getDateTo() != null) {
            view.getDateTo().addPropertyChangeListener("date", e -> thucHienLocTheoNgay());
        }
    }

    /**
     * Lọc theo khoảng ngày lập phiếu, có thể kết hợp từ khóa (gửi xuống DB)
     */
    private void thucHienLocTheoNgay() {
        if (phieuHuyDAO == null) return;

        // Lấy từ khóa (nếu không phải placeholder thì gửi xuống DB)
        String tuKhoa = view.getTxtTimKiem().getText().trim();
        if (tuKhoa.equals(PLACEHOLDER_SEARCH)) {
            tuKhoa = null;
        }

        // Khoảng ngày
        Date dateFromPicked = view.getDateFrom() != null ? view.getDateFrom().getDate() : null;
        LocalDate ngayTu = null;
        if (dateFromPicked != null) {
            ngayTu = dateFromPicked.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }

        Date dateToPicked = view.getDateTo() != null ? view.getDateTo().getDate() : null;
        LocalDate ngayDen = null;
        if (dateToPicked != null) {
            ngayDen = dateToPicked.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }

        // Gọi DAO lọc theo DB
        List<PhieuHuyThuoc> ketQua = phieuHuyDAO.timKiemPhieuHuy(tuKhoa, ngayTu, ngayDen);
        doDuLieuLenBang(ketQua);

        // Tắt filter cục bộ (để dữ liệu hiển thị đúng kết quả DB)
        sorter.setRowFilter(null);
    }

    // ===================== LÀM MỚI =====================

    private void ganSuKienLamMoi() {
        if (view.getBtnLamMoi() != null) {
            view.getBtnLamMoi().addActionListener(e -> lamMoiDuLieu());
        }
    }

    /**
     * Public để form có thể gọi khi bấm F5/phím tắt
     */
    public void lamMoiDuLieu() {
        // 1. Reset ô tìm kiếm về placeholder
        view.getTxtTimKiem().setText(PLACEHOLDER_SEARCH);
        view.getTxtTimKiem().setForeground(Color.GRAY);

        // 2. Clear 2 ô ngày
        if (view.getDateFrom() != null) {
            view.getDateFrom().setDate(null);
        }
        if (view.getDateTo() != null) {
            view.getDateTo().setDate(null);
        }

        // 3. Bỏ mọi filter RowSorter
        sorter.setRowFilter(null);

        // 4. Load lại toàn bộ danh sách full từ DB
        loadTatCaPhieuHuyToTable();

        // 5. Ẩn panel chi tiết nếu đang mở
        if (view.getPnlChiTietPhieuHuy() != null) {
            view.getPnlChiTietPhieuHuy().setVisible(false);
        }
        if (view.getPnlBaoNoiDungChinh() != null) {
            view.getPnlBaoNoiDungChinh().revalidate();
            view.getPnlBaoNoiDungChinh().repaint();
        }
    }

    // ===================== ĐỔ DỮ LIỆU BẢNG =====================

    /**
     * Đổ dữ liệu danh sách phiếu hủy lên bảng
     */
    private void doDuLieuLenBang(List<PhieuHuyThuoc> ds) {
        DefaultTableModel model = view.getMoHinhBangPhieuHuy();
        model.setRowCount(0);

        if (ds == null) return;

        int stt = 1;
        
        for (PhieuHuyThuoc ph : ds) {
            // Mã phiếu hủy
            String maPH = ph.getMa();

            // Nhân viên hủy
            String tenNV = "";
            if (ph.getNhanVien() != null && ph.getNhanVien().getHoTen() != null) {
                tenNV = ph.getNhanVien().getHoTen();
            }

            // Thời gian lập phiếu (LocalDateTime -> String)
            String thoiGianLapStr = "";
            if (ph.getThoiGianLap() != null) {
                Date date = Date.from(ph.getThoiGianLap().atZone(ZoneId.systemDefault()).toInstant());
                thoiGianLapStr = sdfNgayGio.format(date);
            }

            // Ngày duyệt (LocalDate -> String)
            String ngayDuyetStr = "";
            if (ph.getNgayDuyet() != null) {
                Date d = Date.from(ph.getNgayDuyet().atStartOfDay(ZoneId.systemDefault()).toInstant());
                ngayDuyetStr = sdfNgay.format(d);
            }

            // Giá trị hủy (tổng tiền hủy)
            double tongGiaTri = phieuHuyDAO.tinhTongGiaTriHuy(maPH);
            String giaTriHuy = dfTien.format(tongGiaTri) + " đ";

            // Phương thức + địa điểm
            String phuongThuc = ph.getPhuongThuc() != null ? ph.getPhuongThuc() : "";
            String diaDiem = ph.getDiaDiem() != null ? ph.getDiaDiem() : "";

            model.addRow(new Object[]{
            		stt++,  // 0: STT
                    maPH,           // 1: Mã phiếu hủy
                    tenNV,          // 2: Nhân viên hủy
                    thoiGianLapStr, // 3: Thời gian lập
                    giaTriHuy,      // 4: Giá trị hủy
                    phuongThuc,     // 5: Phương thức
                    diaDiem,        // 6: Địa điểm
                    ngayDuyetStr    // 7: Ngày duyệt
            });
        }
    }

    // ===================== GETTERS =====================

    public PhieuHuyThuocDAO getPhieuHuyThuocDAO() {
        return phieuHuyDAO;
    }
}
