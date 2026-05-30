package utils;

import java.awt.Color;

/**
 * Class quản lý tập trung các màu sắc cho toàn bộ ứng dụng. Tuân theo design
 * system để đảm bảo tính nhất quán
 */
public class MauGiaoDien {

	// ==================== MÀU CHÍNH (PRIMARY) ====================
	public static final Color MAU_CHINH = new Color(79, 70, 229); // #4F46E5 - Xanh tím chủ đạo
	public static final Color MAU_CHINH_DAM = new Color(67, 56, 202); // #4338CA - Hover/Active
	public static final Color MAU_CHINH_NHAT = new Color(129, 140, 248); // #818CF8 - Disabled/Secondary

	// ==================== MÀU NỀN ====================
	public static final Color MAU_NEN_TRANG = new Color(255, 255, 255); // #FFFFFF
	public static final Color MAU_NEN_XAM = new Color(243, 244, 246); // #F3F4F6 - Input background (sáng hơn, mềm hơn)
	public static final Color MAU_NEN_XAM_NHAT = new Color(249, 250, 251); // #F9FAFB - Background body
	public static final Color MAU_NEN_DISABLED = new Color(229, 231, 235); // #E5E7EB - Disabled (rõ hơn)

	// ==================== MÀU TEXT ====================
	public static final Color MAU_CHU_CHINH = new Color(17, 24, 39); // #111827 - Text đen
	public static final Color MAU_CHU_PHU = new Color(107, 114, 128); // #6B7280 - Text xám (đậm hơn một chút)
	public static final Color MAU_CHU_TRANG = new Color(255, 255, 255); // #FFFFFF - Text trên nền tối
	public static final Color MAU_CHU_DISABLED = new Color(156, 163, 175); // #9CA3AF - Disabled (rõ hơn)

	// ==================== MÀU VIỀN (CẢI THIỆN) ====================
	public static final Color MAU_VIEN = new Color(209, 213, 219); // #D1D5DB - Viền mặc định (đậm hơn)
	public static final Color MAU_VIEN_NHE = new Color(229, 231, 235); // #E5E7EB - Viền nhẹ
	public static final Color MAU_VIEN_DAM = new Color(156, 163, 175); // #9CA3AF - Viền đậm cho phân tách rõ
	public static final Color MAU_VIEN_FOCUS = new Color(129, 140, 248); // #818CF8 - Focus state
	public static final Color MAU_VIEN_DISABLED = new Color(229, 231, 235); // #E5E7EB - Disabled (nhất quán với nền)
	public static final Color MAU_VIEN_LOI = new Color(239, 68, 68); // #EF4444 - Viền lỗi (validation)

	// ==================== MÀU TRẠNG THÁI ====================
	public static final Color MAU_DO = new Color(239, 68, 68); // #EF4444 - Danger
	public static final Color MAU_XANH_LA = new Color(34, 197, 94); // #22C55E - Success
	public static final Color MAU_VANG = new Color(245, 158, 11); // #F59E0B - Warning
	public static final Color MAU_XANH_LAM = new Color(13, 110, 253); // #0D6EFD - Info

	// ==================== MÀU PHỤ ====================
	public static final Color MAU_XAM = new Color(108, 117, 125); // #6C757D
	public static final Color MAU_TIM = MAU_CHINH; // Alias

	// ==================== MÀU TƯƠNG TÁC ====================
	public static final Color MAU_CHON = new Color(224, 231, 255); // #E0E7FF - Selection (hài hòa hơn với primary)
	public static final Color MAU_HOVER = new Color(238, 242, 255); // #EEF2FF - Hover (nhẹ nhàng hơn)
	public static final Color MAU_LUOI = new Color(229, 231, 235); // #E5E7EB - Grid lines (nhất quán với viền)

	// Ngăn tạo instance
	private MauGiaoDien() {
	}
}