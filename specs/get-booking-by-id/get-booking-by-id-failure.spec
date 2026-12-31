# Tra cứu booking thất bại

Tags: api, booking, A3

API: GET /api/booking/{id}
Booking không có trên hệ thống, hoặc người xem không phải admin.

## Booking không tồn tại

Tags: S3, P4, business, regression

Hệ thống báo không tìm thấy booking.

* Admin đã đăng nhập và có quyền tra cứu booking
* yêu cầu tra cứu booking có mã "999999999" bằng token "${:SC_token}"
* hệ thống thông báo không tìm thấy dữ liệu

## Chưa đăng nhập

Tags: S2, P3, security, regression

* Booking cần tra cứu đã tồn tại trên hệ thống
* yêu cầu tra cứu booking có mã "${:SC_bookingId}" nhưng không gửi token
* hệ thống từ chối request do thiếu token hoặc token không hợp lệ

## Token không hợp lệ

Tags: S2, P3, security, regression

Người dùng token giả không xem được thông tin của khách.

* Booking cần tra cứu đã tồn tại trên hệ thống
* yêu cầu tra cứu booking có mã "${:SC_bookingId}" bằng token "abc123"
* hệ thống từ chối request do thiếu token hoặc token không hợp lệ

## Mã booking không phải là số

Tags: S3, P4, validation, regression

Hệ thống báo không tìm thấy booking.

* Admin đã đăng nhập và có quyền tra cứu booking
* yêu cầu tra cứu booking có mã "abc" bằng token "${:SC_token}"
* hệ thống thông báo không tìm thấy dữ liệu
* kiểm tra body response thỏa các điều kiện trong bảng

   |path   |type  |expression    |
   |-------|------|--------------|
   |$.error|string|== "Not Found"|

## Sai HTTP Method

Tags: S3, P4, validation, regression

Không thể tạo booking bằng đường dẫn này, nên hệ thống từ chối khi gửi bằng POST.

* Booking cần tra cứu đã tồn tại trên hệ thống
* yêu cầu tra cứu booking có mã "${:SC_bookingId}" method POST
* hệ thống từ chối request do sai HTTP method
* kiểm tra body response thỏa các điều kiện trong bảng

   |path   |type  |expression             |
   |-------|------|-----------------------|
   |$.error|string|== "Method Not Allowed"|

___

* xóa booking do test tạo ở phòng "1"