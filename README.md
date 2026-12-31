# Hotel Booking API Automation

Kiểm thử tự động các API đặt phòng của [automationintesting.online](https://automationintesting.online) bằng Gauge và Java.

**Xem kết quả:**

- [Gauge report](https://tranverse.github.io/hotel-booking-automation/test-report/html-report/index.html)
- [Kết quả kiểm thử chi tiết](https://docs.google.com/spreadsheets/d/1DIxhXns1Wu4Lz376dxCnRF4T2tYvd_2a/edit?gid=2104428430#gid=2104428430)

## 1. Phạm vi kiểm thử

Bộ test có 47 scenario, gồm 6 API và một quy trình đặt phòng.

| Chức năng | API | Số scenario |
|---|---|---|
| Tra cứu phòng | `GET /api/room/{id}` | 4 |
| Tra cứu lịch đặt | `GET /api/booking/summary?roomid=` | 4 |
| Kiểm tra phòng không khả dụng | `GET /api/booking/unavailable?checkin=&checkout=` | 7 |
| Tạo booking | `POST /api/booking` | 16 |
| Tra cứu booking theo mã | `GET /api/booking/{id}` | 6 |
| Đối chiếu booking theo phòng | `GET /api/booking?roomid=` | 6 |
| Quy trình đặt phòng | Kết hợp các API trên | 4 |

Mỗi chức năng có một thư mục trong `specs/`, gồm một spec cho trường hợp thành công và một spec cho trường hợp thất bại.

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
| Chạy một file spec | `gauge run specs/get-room/get-room-success.spec` |
| Chạy các scenario chính | `gauge run --tags "smoke" specs` |
| Chạy lại scenario bị failed | `gauge run --failed` |

**Bước 3.** Xem report của lần chạy vừa rồi tại `reports/html-report/index.html`.
