# Tra cứu lịch đặt phòng thất bại

Tags: api, booking, A2

API: GET /api/booking/summary?roomid=

## Không gửi mã phòng

Tags: S3, P3, validation, regression

Hệ thống báo lỗi vì không biết cần xem lịch của phòng nào.

* yêu cầu tra cứu lịch đặt nhưng không gửi mã phòng
* hệ thống từ chối request do dữ liệu không hợp lệ
* kiểm tra body response thỏa các điều kiện trong bảng

   |path   |type  |expression      |
   |-------|------|----------------|
   |$.error|string|== "Bad Request"|

## Mã phòng không hợp lệ

Tags: S3, P3, validation, regression, bug

Hệ thống báo mã phòng sai, không được báo lỗi hệ thống.

* tra cứu lịch đặt với từng roomid, hệ thống trả đúng status và error

   |roomid|note    |status|error      |
   |------|--------|------|-----------|
   |abc   |Chữ cái |400   |Bad Request|
   |      |Để trống|400   |Bad Request|

## Sai HTTP Method

Tags: S3, P3, validation, regression

API này chỉ dùng để xem, nên hệ thống từ chối khi gửi bằng POST.

* yêu cầu tra cứu lịch đặt của phòng có mã "1" method POST
* hệ thống từ chối request do sai HTTP method
* kiểm tra body response thỏa các điều kiện trong bảng

   |path   |type  |expression             |
   |-------|------|-----------------------|
   |$.error|string|== "Method Not Allowed"|
