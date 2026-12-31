# Hotel Booking API Automation

Kiểm thử tự động các API đặt phòng của [automationintesting.online](https://automationintesting.online) bằng Gauge và Java.

## 1. Phạm vi kiểm thử

| Chức năng | API | Nội dung kiểm thử | Thư mục trong `specs/` |
|---|---|---|---|
| Tra cứu phòng | `GET /api/room/{id}` | Thông tin phòng, phòng không tồn tại, mã phòng không hợp lệ | `get-room` |
| Tra cứu lịch đặt | `GET /api/booking/summary?roomid=` | Ngày đã có người đặt, thiếu hoặc sai mã phòng | `get-booking-summary` |
| Kiểm tra phòng không khả dụng | `GET /api/booking/unavailable?checkin=&checkout=` | Trùng ngày, không trùng ngày, thiếu hoặc sai ngày | `get-unavailable-rooms` |
| Tạo booking | `POST /api/booking` | Đặt thành công, trùng lịch, thiếu hoặc sai thông tin | `create-booking` |
| Tra cứu booking theo mã | `GET /api/booking/{id}` | Thông tin booking, booking không tồn tại, quyền truy cập | `get-booking-by-id` |
| Đối chiếu booking theo phòng | `GET /api/booking?roomid=` | Danh sách booking của phòng, quyền truy cập, sai mã phòng | `get-bookings-by-room` |
| Quy trình đặt phòng | Kết hợp các API trên | Xem phòng, chọn ngày, đặt phòng, đối chiếu booking | `booking-flow` |

Mỗi chức năng có một spec cho trường hợp thành công và một spec cho trường hợp thất bại.

## 2. Cài đặt

**Bước 1.** Cài các công cụ:

- JDK 17 trở lên
- Maven
- [Gauge](https://docs.gauge.org/getting_started/installing-gauge.html)

**Bước 2.** Cài plugin cho Gauge:

```
gauge install java
gauge install html-report
```

**Bước 3.** Tải mã nguồn:

```
git clone https://github.com/tranverse/hotel-booking-automation.git
cd hotel-booking-automation
```

**Bước 4.** Tải thư viện Java. Cần chạy một lần trước khi chạy test:

```
mvn test-compile
```

## 3. Thực thi

**Bước 1.** Đặt tài khoản admin của trang demo (Windows PowerShell). Cần đặt lại khi mở cửa sổ mới:

```
$env:ADMIN_USERNAME="<tài khoản>"
$env:ADMIN_PASSWORD="<mật khẩu>"
```

**Bước 2.** Chạy test:

| Mục đích | Lệnh |
|---|---|
| Chạy toàn bộ | `gauge run specs` |
| Chạy một chức năng | `gauge run specs/create-booking` |
| Chạy các scenario chính | `gauge run --tags "smoke" specs` |
| Chạy lại scenario bị failed | `gauge run --failed` |

**Bước 3.** **Xem kết quả:** [Gauge report](https://tranverse.github.io/hotel-booking-automation/test-report/html-report/index.html).
