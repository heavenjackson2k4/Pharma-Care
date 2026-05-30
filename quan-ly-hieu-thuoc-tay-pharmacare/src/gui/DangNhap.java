package gui;

import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.*;
import java.io.Serializable;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;

import controller.DangNhapController;
import controller.QuenMatKhauController;
import entity.TaiKhoan;
import utils.MauGiaoDien;
import utils.QuanLyPhien;
import utils.TaiIconSVG;

public class DangNhap extends JFrame implements Serializable {
	private static final long serialVersionUID = 1L;

	// Components
	private JPanel pnlBenPhai;
	private JPanel pnlFormDangNhap;
	private JPanel pnlFormThietLapMatKhau;
	private JPanel pnlFormNhapMaPIN;
	private JPanel pnlFormTaoMatKhauMoi;

	private OTextBoGoc txtTenNguoiDung;
	private OMatKhauBoGoc txtMatKhau;
	private OTextBoGoc txtEmail;
	private OTextBoGoc[] txtMaPIN;
	private OMatKhauBoGoc txtMatKhauMoi;
	private OMatKhauBoGoc txtXacNhanMatKhau;

	private JLabel lblTimer;
	private JLabel lblEmailTaiKhoan;
	private Timer demNguocTimer;
	private int thoiGianConLai = 60;
	private JButton btnDangNhap;
	private JButton btnQuenMatKhau;
	private DangNhapController controller;
	private QuenMatKhauController controllerQuenMatKhau;

	public DangNhap() {
		khoiTao();
		controller = new DangNhapController();
		controllerQuenMatKhau = new QuenMatKhauController();
		ganSuKien();
	}

	private void ganSuKien() {
		btnDangNhap.addActionListener(e -> xuLyDangNhap());

		// Form thiết lập mật khẩu
		JButton btnGuiMaPIN = timNutTrongPanel(pnlFormThietLapMatKhau, "Yêu cầu mã PIN");
		if (btnGuiMaPIN != null) {
			btnGuiMaPIN.addActionListener(e -> xuLyYeuCauMaPIN());
		}

		// Form nhập mã PIN
		JButton btnXacThuc = timNutTrongPanel(pnlFormNhapMaPIN, "Xác thực");
		if (btnXacThuc != null) {
			btnXacThuc.addActionListener(e -> xuLyXacThucMaPIN());
		}

		// Form tạo mật khẩu mới
		JButton btnThietLap = timNutTrongPanel(pnlFormTaoMatKhauMoi, "Thiết lập");
		if (btnThietLap != null) {
			btnThietLap.addActionListener(e -> xuLyThietLapMatKhauMoi());
		}
		
		// Lắng nghe Enter trên txtMatKhau
	    txtMatKhau.addKeyListener(new KeyAdapter() {
	        @Override
	        public void keyPressed(KeyEvent e) {
	            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
	                xuLyDangNhap();
	            }
	        }
	    });
	}

	private void xuLyDangNhap() {
		String tenNguoiDung = txtTenNguoiDung.getText().trim();
		String matKhau = String.valueOf(txtMatKhau.getPassword());

		// Kiểm tra placeholder
		if ("Nhập số điện thoại hoặc email".equals(tenNguoiDung) || tenNguoiDung.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập tên người dùng!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			txtTenNguoiDung.requestFocus();
			return;
		}

		if ("Nhập mật khẩu".equals(matKhau) || matKhau.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập mật khẩu!", "Thông báo", JOptionPane.WARNING_MESSAGE);
			txtMatKhau.requestFocus();
			return;
		}

		TaiKhoan taiKhoan = controller.xuLyDangNhap(txtTenNguoiDung, txtMatKhau, this);

		if (taiKhoan != null) {
			QuanLyPhien.layTheBien().datTaiKhoanDangNhap(taiKhoan);

			System.out.println("✓ Đăng nhập thành công!");
			System.out.println("  Người dùng: " + taiKhoan.getTenNguoiDung());
			System.out.println("  Nhân viên: " + taiKhoan.getNhanVien().getHoTen());
			System.out.println("  Vai trò: " + taiKhoan.getVaiTro());

			this.dispose();

			SwingUtilities.invokeLater(() -> {
				TrangChinh trangChinh = new TrangChinh(taiKhoan);
				trangChinh.setVisible(true);
			});
		} else {
			txtMatKhau.setText("");
			txtMatKhau.setEchoChar('•');
			txtMatKhau.requestFocus();
		}
	}

	private void khoiTao() {
		setIconImage(Toolkit.getDefaultToolkit().getImage(TrangChinh.class.getResource("/images/logo.png")));
		setTitle("Hệ thống quản lý nhà thuốc PharmaCare");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setExtendedState(JFrame.MAXIMIZED_BOTH);
		setLocationRelativeTo(null);

		JPanel pnlChinh = new JPanel(new GridLayout(1, 2));
		pnlChinh.setBackground(new Color(227, 236, 241));
		setContentPane(pnlChinh);

		JPanel pnlBenTrai = taoPanelBenTrai();

		JPanel pnlPhai = new JPanel(new BorderLayout());
		pnlPhai.setBackground(new Color(227, 236, 241));

		pnlBenPhai = new JPanel();
		pnlBenPhai.setBackground(new Color(227, 236, 241));
		pnlBenPhai.setLayout(new BoxLayout(pnlBenPhai, BoxLayout.Y_AXIS));

		// Tạo tất cả các form
		pnlFormDangNhap = taoPanelFormDangNhap();
		pnlFormThietLapMatKhau = taoPanelFormThietLapMatKhau();
		pnlFormNhapMaPIN = taoPanelFormNhapMaPIN();
		pnlFormTaoMatKhauMoi = taoPanelFormTaoMatKhauMoi();

		// Hiển thị form đăng nhập ban đầu
		pnlBenPhai.add(Box.createVerticalGlue());
		pnlBenPhai.add(pnlFormDangNhap);
		pnlBenPhai.add(Box.createVerticalGlue());

		pnlPhai.add(pnlBenPhai, BorderLayout.CENTER);

		pnlChinh.add(pnlBenTrai);
		pnlChinh.add(pnlPhai);
	}

	// ==================== PANEL BÊN TRÁI ====================

	private JPanel taoPanelBenTrai() {
		JPanel pnl = new JPanel(new BorderLayout());
		pnl.setBackground(new Color(227, 236, 241));

		// Logo container
		JPanel pnlLogo = new JPanel(new BorderLayout());
		pnlLogo.setBackground(new Color(227, 236, 241));
		pnlLogo.setBorder(new EmptyBorder(60, 80, 0, 0));

		JPanel logoWrapper = new JPanel();
		logoWrapper.setLayout(new BoxLayout(logoWrapper, BoxLayout.X_AXIS));
		logoWrapper.setBackground(new Color(227, 236, 241));

		// Logo icon
		ImageIcon iconLogo = TaiIconSVG.taiIconSVG("/icons/logo_xanh.svg", 46, 46);
		if (iconLogo != null) {
			JLabel lblIconLogo = new JLabel(iconLogo);
			logoWrapper.add(lblIconLogo);
			logoWrapper.add(Box.createHorizontalStrut(10));
		}

		// Logo text
		JLabel lblLogo = new JLabel("PharmaCare");
		lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 32));
		lblLogo.setForeground(MauGiaoDien.MAU_CHINH);
		logoWrapper.add(lblLogo);

		pnlLogo.add(logoWrapper, BorderLayout.WEST);

		// Image container
		JPanel pnlHinhAnh = new JPanel();
		pnlHinhAnh.setBackground(new Color(227, 236, 241));
		pnlHinhAnh.setLayout(new BoxLayout(pnlHinhAnh, BoxLayout.Y_AXIS));

		try {
			ImageIcon icon = new ImageIcon(getClass().getResource("/images/login-background.png"));
			Image image = icon.getImage().getScaledInstance(650, 650, Image.SCALE_SMOOTH);
			ImageIcon scaledIcon = new ImageIcon(image);
			JLabel lblHinhAnh = new JLabel(scaledIcon);
			lblHinhAnh.setAlignmentX(Component.CENTER_ALIGNMENT);
			lblHinhAnh.setAlignmentY(Component.CENTER_ALIGNMENT);
			pnlHinhAnh.add(Box.createVerticalGlue());
			pnlHinhAnh.add(lblHinhAnh);
			pnlHinhAnh.add(Box.createVerticalGlue());
		} catch (Exception e) {
			e.printStackTrace();
			JLabel lblLoi = new JLabel("Không thể tải hình ảnh");
			lblLoi.setForeground(MauGiaoDien.MAU_CHU_PHU);
			lblLoi.setAlignmentX(Component.CENTER_ALIGNMENT);
			pnlHinhAnh.add(lblLoi);
		}

		pnl.add(pnlLogo, BorderLayout.NORTH);
		pnl.add(pnlHinhAnh, BorderLayout.CENTER);
		return pnl;
	}

	// ==================== FORM ĐĂNG NHẬP ====================

	private JPanel taoPanelFormDangNhap() {
		JPanel pnl = taoKhungForm();

		pnl.add(taoLabel("Đăng nhập", 32, true, SwingConstants.CENTER, 500, 40));

		JLabel lblPhuDe = taoLabel("Nhân viên của PharmaCare", 15, false, SwingConstants.CENTER, 500, 25);
		lblPhuDe.setForeground(MauGiaoDien.MAU_CHU_PHU);
		pnl.add(lblPhuDe);

		pnl.add(taoKhoangCach(500, 20));

		pnl.add(taoLabel("Tên người dùng", 20, true, SwingConstants.LEFT, 380, 20));

		txtTenNguoiDung = new OTextBoGoc(8);
		txtTenNguoiDung.setText("Nhập số điện thoại hoặc email");
		txtTenNguoiDung.setForeground(MauGiaoDien.MAU_CHU_PHU);
		txtTenNguoiDung.setPreferredSize(new Dimension(380, 50));
		txtTenNguoiDung.setBorder(new EmptyBorder(15, 18, 15, 18));
		ganSuKienPlaceholder(txtTenNguoiDung, "Nhập số điện thoại hoặc email");
		pnl.add(txtTenNguoiDung);

		pnl.add(taoKhoangCach(500, 5));

		pnl.add(taoLabel("Mật khẩu", 20, true, SwingConstants.LEFT, 380, 20));

		txtMatKhau = new OMatKhauBoGoc(8);
		txtMatKhau.setText("Nhập mật khẩu");
		txtMatKhau.setForeground(MauGiaoDien.MAU_CHU_PHU);
		txtMatKhau.setPreferredSize(new Dimension(380, 50));
		txtMatKhau.setBorder(new EmptyBorder(15, 18, 15, 18));
		txtMatKhau.setEchoChar((char) 0);
		ganSuKienPlaceholderMatKhau(txtMatKhau, "Nhập mật khẩu");
		pnl.add(txtMatKhau);

		pnl.add(taoKhoangCach(500, 10));

		btnDangNhap = taoNutChinh("Đăng nhập", 380, 50);
		pnl.add(btnDangNhap);

		btnQuenMatKhau = taoNutLienKet("Thiết lập mật khẩu");
		btnQuenMatKhau.addActionListener(e -> hienThiFormThietLapMatKhau());
		pnl.add(btnQuenMatKhau);

		return pnl;
	}

	// ==================== FORM THIẾT LẬP MẬT KHẨU ====================

	private JPanel taoPanelFormThietLapMatKhau() {
		JPanel pnl = taoKhungForm();

		pnl.add(taoLabel("Thiết lập mật khẩu", 32, true, SwingConstants.CENTER, 500, 40));

		JLabel lblPhuDe = taoLabel("Đừng lo lắng, chúng tôi sẽ gửi mã PIN cho bạn", 15, false, SwingConstants.CENTER,
				500, 25);
		lblPhuDe.setForeground(MauGiaoDien.MAU_CHU_PHU);
		pnl.add(lblPhuDe);

		pnl.add(taoKhoangCach(500, 40));

		pnl.add(taoLabel("Email", 20, true, SwingConstants.LEFT, 380, 20));

		txtEmail = new OTextBoGoc(8);
		txtEmail.setText("Nhập email");
		txtEmail.setForeground(MauGiaoDien.MAU_CHU_PHU);
		txtEmail.setPreferredSize(new Dimension(380, 50));
		txtEmail.setBorder(new EmptyBorder(15, 18, 15, 18));
		ganSuKienPlaceholder(txtEmail, "Nhập email");
		pnl.add(txtEmail);

		pnl.add(taoKhoangCach(500, 30));

		JButton btnGuiMaPIN = taoNutChinh("Yêu cầu mã PIN", 380, 50);
		pnl.add(btnGuiMaPIN);

		pnl.add(taoKhoangCach(500, 80));

		JButton btnQuayLai = taoNutLienKet("Quay lại để đăng nhập");
		btnQuayLai.addActionListener(e -> hienThiFormDangNhap());
		pnl.add(btnQuayLai);

		return pnl;
	}

	// ==================== FORM NHẬP MÃ PIN ====================

	private JPanel taoPanelFormNhapMaPIN() {
		JPanel pnl = taoKhungForm();

		pnl.add(taoLabel("Thiết lập mật khẩu", 32, true, SwingConstants.CENTER, 500, 40));

		JLabel lblPhuDe = taoLabel("Chúng tôi đã gửi mã đến email của bạn", 15, false, SwingConstants.CENTER, 500, 25);
		lblPhuDe.setForeground(MauGiaoDien.MAU_CHU_PHU);
		pnl.add(lblPhuDe);

		pnl.add(taoKhoangCach(500, 20));

		// Tiêu đề và timer
		JPanel pnlTieuDeVaTimer = new JPanel(new BorderLayout());
		pnlTieuDeVaTimer.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlTieuDeVaTimer.setPreferredSize(new Dimension(380, 30));

		JLabel lblMaPIN = taoLabel("Nhập mã PIN", 20, true, SwingConstants.LEFT, 0, 20);

		lblTimer = new JLabel("Mã hết hạn sau: 01:00");
		lblTimer.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		lblTimer.setForeground(MauGiaoDien.MAU_CHU_PHU);

		pnlTieuDeVaTimer.add(lblMaPIN, BorderLayout.WEST);
		pnlTieuDeVaTimer.add(lblTimer, BorderLayout.EAST);
		pnl.add(pnlTieuDeVaTimer);

		// Các ô nhập PIN
		JPanel pnlNhapPIN = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
		pnlNhapPIN.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlNhapPIN.setPreferredSize(new Dimension(500, 60));

		txtMaPIN = new OTextBoGoc[6];
		for (int i = 0; i < 6; i++) {
			final int index = i;
			txtMaPIN[i] = new OTextBoGoc(8);
			txtMaPIN[i].setFont(new Font("Segoe UI", Font.BOLD, 24));
			txtMaPIN[i].setPreferredSize(new Dimension(55, 55));
			txtMaPIN[i].setHorizontalAlignment(JTextField.CENTER);

			txtMaPIN[i].addKeyListener(new KeyAdapter() {
				@Override
				public void keyTyped(KeyEvent e) {
					char c = e.getKeyChar();

					if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE) {
						e.consume();
						return;
					}

					if (txtMaPIN[index].getText().length() >= 1 && Character.isDigit(c)) {
						txtMaPIN[index].setText("");
					}
				}

				@Override
				public void keyPressed(KeyEvent e) {
					if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
						if (txtMaPIN[index].getText().isEmpty() && index > 0) {
							txtMaPIN[index - 1].requestFocus();
							txtMaPIN[index - 1].setText("");
							SwingUtilities.invokeLater(() -> {
								txtMaPIN[index - 1].setCaretPosition(txtMaPIN[index - 1].getText().length());
							});
						}
					} else if (e.getKeyCode() == KeyEvent.VK_LEFT && index > 0) {
						txtMaPIN[index - 1].requestFocus();
						txtMaPIN[index - 1].setCaretPosition(txtMaPIN[index - 1].getText().length());
					} else if (e.getKeyCode() == KeyEvent.VK_RIGHT && index < 5) {
						txtMaPIN[index + 1].requestFocus();
						txtMaPIN[index + 1].setCaretPosition(0);
					}
				}

				@Override
				public void keyReleased(KeyEvent e) {
					if (txtMaPIN[index].getText().length() == 1 && index < 5) {
						txtMaPIN[index + 1].requestFocus();
						txtMaPIN[index + 1].selectAll();
					}
				}
			});

			// Xử lý paste
			txtMaPIN[i].addKeyListener(new KeyAdapter() {
				@Override
				public void keyPressed(KeyEvent e) {
					if ((e.isControlDown() || e.isMetaDown()) && e.getKeyCode() == KeyEvent.VK_V) {
						try {
							String clipboard = (String) Toolkit.getDefaultToolkit().getSystemClipboard()
									.getData(DataFlavor.stringFlavor);

							String digits = clipboard.replaceAll("[^0-9]", "");
							if (digits.length() >= 6) {
								digits = digits.substring(0, 6);
							}

							for (int j = 0; j < digits.length() && j < 6; j++) {
								txtMaPIN[j].setText(String.valueOf(digits.charAt(j)));
							}

							if (digits.length() < 6) {
								txtMaPIN[digits.length()].requestFocus();
							} else {
								txtMaPIN[5].requestFocus();
							}

							e.consume();
						} catch (Exception ex) {
							// Ignore paste error
						}
					}
				}
			});

			pnlNhapPIN.add(txtMaPIN[i]);
		}
		pnl.add(pnlNhapPIN);

		JButton btnKhongNhanDuocMa = taoNutLienKet("Không nhận được mã? Gửi lại");
		btnKhongNhanDuocMa.addActionListener(e -> xuLyGuiLaiMaPIN());
		pnl.add(btnKhongNhanDuocMa);

		pnl.add(taoKhoangCach(500, 30));

		JPanel pnlCacNut = new JPanel(new GridLayout(1, 2, 15, 0));
		pnlCacNut.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlCacNut.setPreferredSize(new Dimension(380, 50));
		pnlCacNut.setMaximumSize(new Dimension(380, 50));

		JButton btnThayDoiEmail = taoNutChinh("Thay đổi email", 182, 50);
		btnThayDoiEmail.setFont(new Font("Segoe UI", Font.BOLD, 14));
		btnThayDoiEmail.addActionListener(e -> {
			dungDemNguoc();
			hienThiFormThietLapMatKhau();
		});

		JButton btnXacThuc = taoNutChinh("Xác thực", 182, 50);
		btnXacThuc.setFont(new Font("Segoe UI", Font.BOLD, 14));
		btnXacThuc.addActionListener(e -> xuLyXacThucMaPIN());

		pnlCacNut.add(btnThayDoiEmail);
		pnlCacNut.add(btnXacThuc);
		pnl.add(pnlCacNut);

		return pnl;
	}

	// ==================== FORM TẠO MẬT KHẨU MỚI ====================

	private JPanel taoPanelFormTaoMatKhauMoi() {
		JPanel pnl = taoKhungForm();

		pnl.add(taoLabel("Thiết lập mật khẩu", 32, true, SwingConstants.CENTER, 500, 40));

		JLabel lblPhuDe = new JLabel(
				"<html><center>Mật khẩu có tối thiểu 8 ký tự bao gồm số, chữ hoa,<br>chữ thường và ký tự đặc biệt.</center></html>");
		lblPhuDe.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblPhuDe.setForeground(MauGiaoDien.MAU_CHU_PHU);
		lblPhuDe.setPreferredSize(new Dimension(500, 40));
		lblPhuDe.setHorizontalAlignment(SwingConstants.CENTER);
		pnl.add(lblPhuDe);

		pnl.add(taoKhoangCach(500, 10));

		lblEmailTaiKhoan = taoLabel("Tài khoản: ", 16, true, SwingConstants.LEFT, 380, 25);
		pnl.add(lblEmailTaiKhoan);

		pnl.add(taoKhoangCach(500, 2));

		pnl.add(taoLabel("Nhập mật khẩu mới", 20, true, SwingConstants.LEFT, 380, 20));

		JPanel pnlMatKhauMoi = new JPanel(new BorderLayout());
		pnlMatKhauMoi.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlMatKhauMoi.setPreferredSize(new Dimension(380, 50));

		txtMatKhauMoi = new OMatKhauBoGoc(8);
		txtMatKhauMoi.setText("Nhập mật khẩu mới");
		txtMatKhauMoi.setForeground(MauGiaoDien.MAU_CHU_PHU);
		txtMatKhauMoi.setBorder(new EmptyBorder(15, 18, 15, 45));
		txtMatKhauMoi.setEchoChar((char) 0);
		ganSuKienPlaceholderMatKhau(txtMatKhauMoi, "Nhập mật khẩu mới");

		JLabel lblBieuTuongMat1 = taoNutHienThiMatKhau(txtMatKhauMoi);

		pnlMatKhauMoi.add(txtMatKhauMoi, BorderLayout.CENTER);
		pnlMatKhauMoi.add(lblBieuTuongMat1, BorderLayout.EAST);
		pnl.add(pnlMatKhauMoi);

		pnl.add(taoKhoangCach(500, 2));

		pnl.add(taoLabel("Xác nhận mật khẩu mới", 20, true, SwingConstants.LEFT, 380, 20));

		JPanel pnlXacNhanMatKhau = new JPanel(new BorderLayout());
		pnlXacNhanMatKhau.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnlXacNhanMatKhau.setPreferredSize(new Dimension(380, 50));

		txtXacNhanMatKhau = new OMatKhauBoGoc(8);
		txtXacNhanMatKhau.setText("Xác nhận mật khẩu mới");
		txtXacNhanMatKhau.setForeground(MauGiaoDien.MAU_CHU_PHU);
		txtXacNhanMatKhau.setBorder(new EmptyBorder(15, 18, 15, 45));
		txtXacNhanMatKhau.setEchoChar((char) 0);
		ganSuKienPlaceholderMatKhau(txtXacNhanMatKhau, "Xác nhận mật khẩu mới");

		JLabel lblBieuTuongMat2 = taoNutHienThiMatKhau(txtXacNhanMatKhau);

		pnlXacNhanMatKhau.add(txtXacNhanMatKhau, BorderLayout.CENTER);
		pnlXacNhanMatKhau.add(lblBieuTuongMat2, BorderLayout.EAST);
		pnl.add(pnlXacNhanMatKhau);

		pnl.add(taoKhoangCach(500, 10));

		JButton btnThietLap = taoNutChinh("Thiết lập", 380, 50);
		pnl.add(btnThietLap);

		return pnl;
	}

	// ==================== PHƯƠNG THỨC HỖ TRỢ ====================

	private JPanel taoKhungForm() {
		JPanel pnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setPreferredSize(new Dimension(600, 650));
		pnl.setMaximumSize(new Dimension(600, 650));
		pnl.setMinimumSize(new Dimension(480, 580));
		pnl.setBorder(BorderFactory.createCompoundBorder(new VienBoGoc(20, MauGiaoDien.MAU_VIEN_NHE, 1),
				new EmptyBorder(50, 50, 50, 50)));
		pnl.setAlignmentX(Component.CENTER_ALIGNMENT);
		return pnl;
	}

	private JLabel taoLabel(String text, int coChu, boolean dam, int canh, int rong, int cao) {
		JLabel lbl = new JLabel(text);
		lbl.setFont(new Font("Segoe UI", dam ? Font.BOLD : Font.PLAIN, coChu));
		lbl.setForeground(MauGiaoDien.MAU_CHU_CHINH);
		lbl.setPreferredSize(new Dimension(rong, cao));
		lbl.setHorizontalAlignment(canh);
		return lbl;
	}

	private JPanel taoKhoangCach(int rong, int cao) {
		JPanel pnl = new JPanel();
		pnl.setBackground(MauGiaoDien.MAU_NEN_TRANG);
		pnl.setPreferredSize(new Dimension(rong, cao));
		return pnl;
	}

	private JButton taoNutChinh(String text, int rong, int cao) {
		JButton btn = new NutBoGoc(text, 8);
		btn.setForeground(MauGiaoDien.MAU_NEN_TRANG);
		btn.setBackground(MauGiaoDien.MAU_CHINH);
		btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
		btn.setPreferredSize(new Dimension(rong, cao));
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		return btn;
	}

	private JButton taoNutLienKet(String text) {
		JButton btn = new JButton(text);
		btn.setForeground(MauGiaoDien.MAU_CHINH);
		btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btn.setBorderPainted(false);
		btn.setContentAreaFilled(false);
		btn.setFocusPainted(false);
		btn.setPreferredSize(new Dimension(380, 30));
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		return btn;
	}

	private void ganSuKienPlaceholder(OTextBoGoc txt, String placeholder) {
		txt.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				if (txt.getText().equals(placeholder)) {
					txt.setText("");
					txt.setForeground(MauGiaoDien.MAU_CHU_CHINH);
				}
			}

			@Override
			public void focusLost(FocusEvent e) {
				if (txt.getText().trim().isEmpty()) {
					txt.setText(placeholder);
					txt.setForeground(MauGiaoDien.MAU_CHU_PHU);
				}
			}
		});
	}

	private void ganSuKienPlaceholderMatKhau(OMatKhauBoGoc txt, String placeholder) {
		txt.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				if (String.valueOf(txt.getPassword()).equals(placeholder)) {
					txt.setText("");
					txt.setForeground(MauGiaoDien.MAU_CHU_CHINH);
					txt.setEchoChar('●');
				}
			}

			@Override
			public void focusLost(FocusEvent e) {
				if (String.valueOf(txt.getPassword()).isEmpty()) {
					txt.setText(placeholder);
					txt.setForeground(MauGiaoDien.MAU_CHU_PHU);
					txt.setEchoChar((char) 0);
				}
			}
		});
	}

	private JLabel taoNutHienThiMatKhau(OMatKhauBoGoc txtMatKhau) {
		JLabel lbl = new JLabel("");
		lbl.setFont(new Font("Segoe UI", Font.PLAIN, 18));
		lbl.setBorder(new EmptyBorder(0, 0, 0, 15));
		lbl.setCursor(new Cursor(Cursor.HAND_CURSOR));

		final boolean[] hienThi = { false };
		lbl.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				hienThi[0] = !hienThi[0];
				if (hienThi[0]) {
					txtMatKhau.setEchoChar((char) 0);
				} else {
					String pass = String.valueOf(txtMatKhau.getPassword());
					if (!pass.equals("Nhập mật khẩu mới") && !pass.equals("Xác nhận mật khẩu mới")
							&& !pass.equals("Nhập mật khẩu")) {
						txtMatKhau.setEchoChar('●');
					}
				}
			}
		});
		return lbl;
	}

	// ==================== QUẢN LÝ HIỂN THỊ FORM ====================

	public void hienThiFormDangNhap() {
		dungDemNguoc();
		pnlBenPhai.removeAll();
		pnlBenPhai.add(Box.createVerticalGlue());
		pnlBenPhai.add(pnlFormDangNhap);
		pnlBenPhai.add(Box.createVerticalGlue());
		pnlBenPhai.revalidate();
		pnlBenPhai.repaint();
	}

	public void hienThiFormThietLapMatKhau() {
		dungDemNguoc();
		pnlBenPhai.removeAll();
		pnlBenPhai.add(Box.createVerticalGlue());
		pnlBenPhai.add(pnlFormThietLapMatKhau);
		pnlBenPhai.add(Box.createVerticalGlue());
		pnlBenPhai.revalidate();
		pnlBenPhai.repaint();
	}

	public void hienThiFormNhapMaPIN() {
		pnlBenPhai.removeAll();
		pnlBenPhai.add(Box.createVerticalGlue());
		pnlBenPhai.add(pnlFormNhapMaPIN);
		pnlBenPhai.add(Box.createVerticalGlue());
		pnlBenPhai.revalidate();
		pnlBenPhai.repaint();
		resetMaPIN();
	}

	public void hienThiFormTaoMatKhauMoi() {
		dungDemNguoc();
		pnlBenPhai.removeAll();
		pnlBenPhai.add(Box.createVerticalGlue());
		pnlBenPhai.add(pnlFormTaoMatKhauMoi);
		pnlBenPhai.add(Box.createVerticalGlue());
		pnlBenPhai.revalidate();
		pnlBenPhai.repaint();
	}

	// ==================== QUẢN LÝ TIMER ====================

	public void batDauDemNguoc() {
		dungDemNguoc();
		demNguocTimer = new Timer(1000, e -> {
			thoiGianConLai--;
			capNhatHienThiTimer();
			if (thoiGianConLai <= 0) {
				dungDemNguoc();
			}
		});
		demNguocTimer.start();
	}

	public void dungDemNguoc() {
		if (demNguocTimer != null) {
			demNguocTimer.stop();
			demNguocTimer = null;
		}
	}

	private void capNhatHienThiTimer() {
		if (lblTimer != null) {
			int phut = thoiGianConLai / 60;
			int giay = thoiGianConLai % 60;

			if (thoiGianConLai <= 60) {
				lblTimer.setForeground(new Color(220, 53, 69));
			} else {
				lblTimer.setForeground(MauGiaoDien.MAU_CHU_PHU);
			}

			lblTimer.setText(String.format("Mã hết hạn sau: %02d:%02d", phut, giay));
		}
	}

	// ==================== GETTER METHODS ====================

	public OTextBoGoc getTxtTenNguoiDung() {
		return txtTenNguoiDung;
	}

	public OMatKhauBoGoc getTxtMatKhau() {
		return txtMatKhau;
	}

	public OTextBoGoc getTxtEmail() {
		return txtEmail;
	}

	public OTextBoGoc[] getTxtMaPIN() {
		return txtMaPIN;
	}

	public OMatKhauBoGoc getTxtMatKhauMoi() {
		return txtMatKhauMoi;
	}

	public OMatKhauBoGoc getTxtXacNhanMatKhau() {
		return txtXacNhanMatKhau;
	}

	// ==================== PHƯƠNG THỨC CÔNG KHAI ====================

	public void capNhatEmailTaiKhoan(String email) {
		if (lblEmailTaiKhoan != null) {
			lblEmailTaiKhoan.setText("Tài khoản: " + email);
		}
	}

	public void xoaFormDangNhap() {
		txtTenNguoiDung.setText("Nhập số điện thoại hoặc email");
		txtTenNguoiDung.setForeground(MauGiaoDien.MAU_CHU_PHU);
		txtMatKhau.setText("Nhập mật khẩu");
		txtMatKhau.setForeground(MauGiaoDien.MAU_CHU_PHU);
		txtMatKhau.setEchoChar((char) 0);
	}

	// ==================== INNER CLASSES ====================

	static class VienBoGoc extends AbstractBorder {
		private static final long serialVersionUID = 1L;
		private int banKinh;
		private Color mau;
		private int doDai;

		public VienBoGoc(int banKinh, Color mau, int doDai) {
			this.banKinh = banKinh;
			this.mau = mau;
			this.doDai = doDai;
		}

		@Override
		public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(mau);
			for (int i = 0; i < doDai; i++) {
				g2.drawRoundRect(x + i, y + i, width - 1 - 2 * i, height - 1 - 2 * i, banKinh, banKinh);
			}
			g2.dispose();
		}

		@Override
		public Insets getBorderInsets(Component c) {
			return new Insets(doDai, doDai, doDai, doDai);
		}

		@Override
		public boolean isBorderOpaque() {
			return false;
		}
	}

	static class OTextBoGoc extends JTextField {
		private static final long serialVersionUID = 1L;
		private int banKinh;

		public OTextBoGoc(int banKinh) {
			super();
			this.banKinh = banKinh;
			setOpaque(false);
			setFont(new Font("Segoe UI", Font.PLAIN, 14));
			setBackground(Color.WHITE);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(getBackground());
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), banKinh, banKinh);
			super.paintComponent(g2);
			g2.dispose();
		}

		@Override
		protected void paintBorder(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			if (hasFocus()) {
				g2.setColor(MauGiaoDien.MAU_CHINH);
			} else {
				g2.setColor(new Color(200, 200, 200));
			}
			g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, banKinh, banKinh);
			g2.dispose();
		}
	}

	static class OMatKhauBoGoc extends JPasswordField {
		private static final long serialVersionUID = 1L;
		private int banKinh;

		public OMatKhauBoGoc(int banKinh) {
			super();
			this.banKinh = banKinh;
			setOpaque(false);
			setFont(new Font("Segoe UI", Font.PLAIN, 14));
			setBackground(Color.WHITE);
			setEchoChar('•');
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(getBackground());
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), banKinh, banKinh);
			super.paintComponent(g2);
			g2.dispose();
		}

		@Override
		protected void paintBorder(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			if (hasFocus()) {
				g2.setColor(MauGiaoDien.MAU_CHINH);
			} else {
				g2.setColor(new Color(200, 200, 200));
			}
			g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, banKinh, banKinh);
			g2.dispose();
		}
	}

	static class NutBoGoc extends JButton {
		private static final long serialVersionUID = 1L;
		private int banKinh;

		public NutBoGoc(String text, int banKinh) {
			super(text);
			this.banKinh = banKinh;
			setOpaque(false);
			setFocusPainted(false);
			setBorderPainted(false);
			setContentAreaFilled(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			if (getModel().isPressed()) {
				g2.setColor(MauGiaoDien.MAU_CHINH.darker());
			} else if (getModel().isRollover()) {
				g2.setColor(MauGiaoDien.MAU_CHINH.brighter());
			} else {
				g2.setColor(getBackground());
			}

			g2.fillRoundRect(0, 0, getWidth(), getHeight(), banKinh, banKinh);
			super.paintComponent(g2);
			g2.dispose();
		}
	}

	// ==================== XỬ LÝ QUÊN MẬT KHẨU ====================

	private JButton timNutTrongPanel(JPanel panel, String textNut) {
		for (Component comp : panel.getComponents()) {
			if (comp instanceof JButton) {
				JButton btn = (JButton) comp;
				if (textNut.equals(btn.getText())) {
					return btn;
				}
			} else if (comp instanceof JPanel) {
				JButton found = timNutTrongPanel((JPanel) comp, textNut);
				if (found != null) {
					return found;
				}
			}
		}
		return null;
	}

	private void xuLyYeuCauMaPIN() {
		String email = txtEmail.getText().trim();

		if ("Nhập email".equals(email) || email.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập email!", "Thông báo", JOptionPane.WARNING_MESSAGE);
			txtEmail.requestFocus();
			return;
		}

		boolean thanhCong = controllerQuenMatKhau.yeuCauMaPIN(email, this);

		if (thanhCong) {
			hienThiFormNhapMaPIN();
			thoiGianConLai = 600;
			batDauDemNguoc();

			if (txtMaPIN != null && txtMaPIN.length > 0) {
				txtMaPIN[0].requestFocus();
			}
		}
	}

	private void xuLyXacThucMaPIN() {
		String[] cacChuSo = new String[6];
		for (int i = 0; i < 6; i++) {
			cacChuSo[i] = txtMaPIN[i].getText().trim();
		}

		boolean hopLe = controllerQuenMatKhau.xacThucMaPIN(cacChuSo, this);

		if (hopLe) {
			dungDemNguoc();
			String email = controllerQuenMatKhau.getEmailDangXuLy();
			capNhatEmailTaiKhoan(email);
			hienThiFormTaoMatKhauMoi();

			if (txtMatKhauMoi != null) {
				txtMatKhauMoi.requestFocus();
			}
		} else {
			resetMaPIN();
		}
	}

	private void xuLyGuiLaiMaPIN() {
		String email = controllerQuenMatKhau.getEmailDangXuLy();

		if (email == null || email.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin email!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			return;
		}

		int xacNhan = JOptionPane.showConfirmDialog(this, "Bạn có muốn gửi lại mã PIN đến email:\n" + email + "?",
				"Xác nhận gửi lại mã", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

		if (xacNhan == JOptionPane.YES_OPTION) {
			boolean thanhCong = controllerQuenMatKhau.yeuCauMaPIN(email, this);

			if (thanhCong) {
				thoiGianConLai = 600;
				batDauDemNguoc();
				resetMaPIN();

				JOptionPane.showMessageDialog(this, "Mã PIN mới đã được gửi đến email của bạn!", "Thành công",
						JOptionPane.INFORMATION_MESSAGE);
			}
		}
	}

	private void xuLyThietLapMatKhauMoi() {
		String matKhauMoi = String.valueOf(txtMatKhauMoi.getPassword());
		String xacNhanMatKhau = String.valueOf(txtXacNhanMatKhau.getPassword());

		if ("Nhập mật khẩu mới".equals(matKhauMoi) || matKhauMoi.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập mật khẩu mới!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			txtMatKhauMoi.requestFocus();
			return;
		}

		if ("Xác nhận mật khẩu mới".equals(xacNhanMatKhau) || xacNhanMatKhau.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng xác nhận mật khẩu!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			txtXacNhanMatKhau.requestFocus();
			return;
		}

		boolean thanhCong = controllerQuenMatKhau.thietLapMatKhauMoi(matKhauMoi, xacNhanMatKhau, this);

		if (thanhCong) {
			controllerQuenMatKhau.reset();

			txtEmail.setText("Nhập email");
			txtEmail.setForeground(MauGiaoDien.MAU_CHU_PHU);

			for (OTextBoGoc txt : txtMaPIN) {
				txt.setText("");
			}

			txtMatKhauMoi.setText("Nhập mật khẩu mới");
			txtMatKhauMoi.setForeground(MauGiaoDien.MAU_CHU_PHU);
			txtMatKhauMoi.setEchoChar((char) 0);

			txtXacNhanMatKhau.setText("Xác nhận mật khẩu mới");
			txtXacNhanMatKhau.setForeground(MauGiaoDien.MAU_CHU_PHU);
			txtXacNhanMatKhau.setEchoChar((char) 0);

			hienThiFormDangNhap();
		}
	}

	private void resetMaPIN() {
		if (txtMaPIN != null) {
			for (OTextBoGoc txt : txtMaPIN) {
				txt.setText("");
			}
			txtMaPIN[0].requestFocus();
		}
	}

	// ==================== MAIN ====================
//    
//    public static void main(String[] args) {
//        SwingUtilities.invokeLater(() -> {
//            try {
//                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//            
//            DangNhap frame = new DangNhap();
//            frame.setVisible(true);
//        });
//    }
}