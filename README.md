# 💊 PharmaCare — Phần Mềm Quản Lý Hiệu Thuốc Tây

> **Đồ án môn Phát Triển Ứng Dụng — IUH 2025 | Nhóm 02**

Phần mềm quản lý hiệu thuốc tây đạt chuẩn GPP, xây dựng bằng Java Swing + JDBC + MySQL theo mô hình MVC. Hỗ trợ đầy đủ nghiệp vụ từ bán thuốc, nhập kho, quản lý khách hàng đến thống kê doanh thu.

---

## 📋 Tổng Quan

PharmaCare được xây dựng để số hóa hoàn toàn hoạt động vận hành của một nhà thuốc, bao gồm:

- Bán thuốc theo đơn và không theo đơn, tuân thủ nguyên tắc **FIFO**
- Quản lý tồn kho theo lô, cảnh báo thuốc **sắp hết hạn (< 3 tháng)**
- Xử lý nghiệp vụ phức tạp: **đổi thuốc, hoàn trả thuốc**, đồng bộ tồn kho realtime
- Tích điểm khách hàng thân thiết, theo dõi lịch sử mua thuốc
- Thống kê doanh thu, báo cáo công nợ nhà cung cấp
- Phân quyền rõ ràng: **Nhân viên bán hàng** vs **Nhân viên quản lý**

---

## 🏗️ Kiến Trúc Hệ Thống

```
┌─────────────────────────────────────────────┐
│                 Java Swing UI               │
│         (Form, Table, Dialog, Chart)        │
└──────────────────┬──────────────────────────┘
                   │ MVC
┌──────────────────▼──────────────────────────┐
│              Controller Layer               │
│   (Business Logic, Validation, Rules)       │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│               DAO Layer (JDBC)              │
│      (SQL Queries, Transaction Mgmt)        │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│          MySQL Database (RDBMS)             │
│   (Thuốc, HóaĐơn, KháchHàng, NhânViên...)  │
└─────────────────────────────────────────────┘
```

---

## ✨ Tính Năng Chính

### 👤 Nhân Viên Bán Hàng
- **Bán thuốc** theo đơn bác sĩ và không theo đơn
- **Lập hóa đơn**, tính tiền, in hóa đơn cho khách
- **Đổi / hoàn trả thuốc** — đồng bộ tồn kho và công nợ tự động
- **Tìm kiếm thuốc** theo tên, mã, hoạt chất
- **Quản lý khách hàng**: thêm mới, tích điểm, xem lịch sử mua

### 🔧 Nhân Viên Quản Lý *(toàn bộ quyền trên + thêm)*
- **Nhập kho**: lập phiếu nhập, ghi nhận công nợ nhà cung cấp tự động
- **Thống kê doanh thu**: theo ngày / tháng / năm, biểu đồ trực quan
- **Thống kê thuốc** bán chạy, bán chậm, sắp hết hạn, hết hàng
- **Quản lý nhân viên, tài khoản, phân quyền**
- **Quản lý nhà cung cấp, nhà sản xuất**
- **Quản lý hủy thuốc** theo quy định GPP

---

## 🗄️ Các Thực Thể Chính

| Thực thể | Mô tả |
|---|---|
| `Thuoc` | Thông tin thuốc: mã, tên, hoạt chất, hàm lượng, dạng bào chế, số lô, HSD |
| `HoaDon` | Hóa đơn bán thuốc, liên kết khách hàng và nhân viên |
| `ChiTietHoaDon` | Chi tiết từng dòng thuốc trong hóa đơn (số lượng, đơn giá) |
| `PhieuHoanTraThuoc` | Phiếu hoàn trả thuốc, liên kết hóa đơn gốc |
| `ChiTietPhieuHoanTraThuoc` | Chi tiết từng dòng thuốc trong phiếu hoàn trả |
| `PhieuNhapHang` | Phiếu nhập kho từ nhà cung cấp |
| `KhachHang` | Thông tin khách hàng thân thiết, điểm tích lũy |
| `NhanVien` | Thông tin nhân viên |
| `NhaCungCap` | Thông tin nhà cung cấp, công nợ |
| `NhaSanXuat` | Thông tin nhà sản xuất |
| `TaiKhoan` | Tài khoản đăng nhập, vai trò (Quản lý / Bán hàng) |

---

## 🛠️ Công Nghệ Sử Dụng

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java |
| Giao diện | Java Swing |
| Kết nối CSDL | JDBC |
| Cơ sở dữ liệu | MySQL / PostgreSQL |
| Kiến trúc | MVC (Model - View - Controller) |
| Quản lý phiên | Session-based (đăng nhập / đăng xuất) |

---

## 📁 Cấu Trúc Thư Mục

```
PharmaCare/
├── src/
│   ├── entity/                  # Các lớp thực thể (Model)
│   │   ├── Thuoc.java
│   │   ├── HoaDon.java
│   │   ├── PhieuHoanTraThuoc.java
│   │   ├── ChiTietPhieuHoanTraThuoc.java
│   │   ├── KhachHang.java
│   │   ├── NhanVien.java
│   │   └── ...
│   ├── dao/                     # Data Access Objects (JDBC)
│   │   ├── PhieuHoanTraThuocDAO.java
│   │   └── ...
│   ├── controller/              # Business Logic
│   │   ├── TaoPhieuHoanTraThuocController.java
│   │   └── ...
│   └── view/                    # Giao diện Java Swing
│       ├── DangNhap.java
│       ├── TrangChinh.java
│       ├── TaoPhieuHoanTraThuocForm.java
│       └── ...
├── database/
│   └── pharmacare.sql           # Script tạo database
└── README.md
```

---

## ⚙️ Hướng Dẫn Cài Đặt

### Yêu cầu
- Java JDK 17+
- MySQL 8.0+
- IDE: IntelliJ IDEA hoặc Eclipse

### Các bước

**1. Clone repo**
```bash
git clone https://github.com/heavenjackson2k4/PharmaCare.git
cd PharmaCare
```

**2. Tạo database**
```sql
-- Chạy file script trong MySQL Workbench hoặc CLI
source database/pharmacare.sql;
```

**3. Cấu hình kết nối**

Cập nhật thông tin database trong file cấu hình JDBC:
```java
String URL = "jdbc:mysql://localhost:3306/pharmacare";
String USER = "your_username";
String PASSWORD = "your_password";
```

**4. Chạy ứng dụng**

Mở project trong IDE và chạy file `DangNhap.java` là điểm khởi động.

### Tài khoản mặc định
| Vai trò | Tài khoản | Mật khẩu |
|---|---|---|
| Quản lý | `admin` | `admin123` |
| Bán hàng | `nhanvien` | `nv123` |

---

## 💡 Điểm Nổi Bật Về Kỹ Thuật

- **Transaction Management**: Nghiệp vụ hoàn trả thuốc xử lý đồng thời cập nhật tồn kho, ghi phiếu hoàn trả và điều chỉnh công nợ trong cùng một transaction — đảm bảo tính toàn vẹn dữ liệu
- **FIFO tự động**: Khi bán thuốc, hệ thống tự động gợi ý lô thuốc có hạn sử dụng gần nhất
- **Phân quyền**: Controller kiểm tra vai trò người dùng trước mỗi tác vụ nhạy cảm
- **Cảnh báo thông minh**: Tự động phát hiện thuốc sắp hết hạn (< 3 tháng) và tồn kho thấp

---

## 👥 Nhóm Thực Hiện

| Họ và tên | MSSV | 
|---|---|
| Phan Thanh Bình | 22674291 |
| Châu Dương Nhựt Phát | 22679241 |
| Đặng Tấn Minh Trí | 22684691 |
| **Võ Trường Thiên** | **22676901** |

*Giảng viên hướng dẫn: Phạm Thanh Hùng — Khoa CNTT, Đại học Công nghiệp TP.HCM*

---

<p align="center">
  <i>Đồ án môn Phát Triển Ứng Dụng · Lớp DHKTPM19BTT · Học kỳ I · 2025</i>
</p>
