# Tra cứu danh sách booking của phòng thất bại

Tags: api, booking, A3

API: GET /api/booking?roomid=
Người xem không phải admin, hoặc mã phòng không hợp lệ.

## Chưa đăng nhập

Tags: S2, P3, security, regression

Người chưa đăng nhập không xem được thông tin của khách.

* yêu cầu tra cứu danh sách booking của phòng có mã "1" nhưng không gửi token
* hệ thống từ chối request do thiếu token hoặc token không hợp lệ

## Token không hợp lệ

Tags: S2, P3, security, regression

Người dùng token giả không xem được thông tin của khách.

* yêu cầu tra cứu danh sách booking của phòng có mã "1" bằng token "abc123"
* hệ thống từ chối request do thiếu token hoặc token không hợp lệ

## Mã phòng không hợp lệ

Tags: S3, P4, validation, regression, bug

Hệ thống báo mã phòng sai, không được báo lỗi hệ thống.

* tra cứu danh sách booking với từng roomid, hệ thống trả đúng status và error

   |roomid|note    |status|error      |
   |------|--------|------|-----------|
   |abc   |Chữ cái |400   |Bad Request|
   |      |Để trống|400   |Bad Request|
