package entity;

import java.util.Objects;

/**
 * Entity class đại diện cho đơn vị tính
 * tyLeQuyDoi: 1 đơn vị này = bao nhiêu đơn vị cơ sở
 * Ví dụ: 1 Hộp = 100 Viên => tyLeQuyDoi = 100
 * 
 * QUY TẮC QUAN TRỌNG:
 * - Mỗi loại thuốc (viên, siro, kem) phải có MỘT đơn vị cơ sở với tyLeQuyDoi = 1
 * - Đơn vị cơ sở là đơn vị nhỏ nhất không thể chia nhỏ hơn
 * - Bảng Thuoc.maDonViTinh LUÔN trỏ đến đơn vị cơ sở
 * - Bảng ChiTiet có thể dùng bất kỳ đơn vị nào
 */
public class DonViTinh {
    private String ma;
    private String tenDonViTinh;
    private int tyLeQuyDoi;

    // Constructors
    public DonViTinh() {
    }

    public DonViTinh(String ma, String tenDonViTinh) {
		super();
		this.ma = ma;
		this.tenDonViTinh = tenDonViTinh;
    }

	public DonViTinh(String ma, String tenDonViTinh, int tyLeQuyDoi) {
        this.ma = ma;
        this.tenDonViTinh = tenDonViTinh;
        this.tyLeQuyDoi = tyLeQuyDoi;
    }

    // Getters and Setters
    public String getMa() {
        return ma;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public String getTenDonViTinh() {
        return tenDonViTinh;
    }

    public void setTenDonViTinh(String tenDonViTinh) {
        this.tenDonViTinh = tenDonViTinh;
    }

    public int getTyLeQuyDoi() {
        return tyLeQuyDoi;
    }

    public void setTyLeQuyDoi(int tyLeQuyDoi) {
        if (tyLeQuyDoi < 1) {
            throw new IllegalArgumentException("Tỷ lệ quy đổi phải >= 1");
        }
        this.tyLeQuyDoi = tyLeQuyDoi;
    }

    /**
     * Kiểm tra có phải đơn vị cơ sở không (tyLeQuyDoi = 1)
     */
    public boolean laDonViCoSo() {
        return tyLeQuyDoi == 1;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DonViTinh that = (DonViTinh) o;
        return Objects.equals(ma, that.ma);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ma);
    }

    @Override
    public String toString() {
        // Hiển thị cho ComboBox
        if (tyLeQuyDoi == 1) {
            return tenDonViTinh; // "Viên"
        } else {
            return String.format("%s (1=%d)", tenDonViTinh, tyLeQuyDoi); // "Hộp (1=100)"
        }
    }
    
    /**
     * Chỉ lấy tên đơn vị (không có tỷ lệ)
     */
    public String layTenDonGian() {
        return tenDonViTinh;
    }
}