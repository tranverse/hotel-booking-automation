# Tìm phòng đã đặt thất bại

Tags: api, booking, A2

API: GET /api/booking/unavailable?checkin=&checkout=

## Thiếu ngày nhận phòng hoặc ngày trả phòng

Tags: S3, P3, validation, regression

Hệ thống báo lỗi vì cần đủ cả hai ngày.

* tìm phòng đã đặt với từng khoảng ngày, hệ thống trả đúng status và error

   |checkin   |checkout  |note             |status|error      |
   |----------|----------|-----------------|------|-----------|
   |          |2031-03-15|Thiếu ngày nhận  |400   |Bad Request|
   |2031-03-10|          |Thiếu ngày trả   |400   |Bad Request|
   |          |          |Thiếu cả hai ngày|400   |Bad Request|

## Ngày sai định dạng

Tags: S3, P3, validation, regression, bug

Hệ thống báo ngày sai, không được báo lỗi hệ thống.

* tìm phòng đã đặt với từng khoảng ngày, hệ thống trả đúng status và error

   |checkin   |checkout  |note                |status|error      |
   |----------|----------|--------------------|------|-----------|
   |10-03-2031|2031-03-15|Ngày nhận viết ngược|400   |Bad Request|
   |2031-03-10|abc       |Ngày trả là chữ cái |400   |Bad Request|

## Ngày trả phòng trùng hoặc trước ngày nhận phòng

Tags: S3, P3, business, clarify

Khách phải ở ít nhất một đêm, nên hệ thống báo ngày không hợp lệ.

* tìm phòng đã đặt với từng khoảng ngày, hệ thống trả đúng status và error

   |checkin   |checkout  |note              |status|error      |
   |----------|----------|------------------|------|-----------|
   |2031-03-10|2031-03-10|Cùng ngày         |400   |Bad Request|
   |2031-03-15|2031-03-10|Trả trước khi nhận|400   |Bad Request|

## Sai HTTP Method

Tags: S3, P3, validation, regression

API này chỉ dùng để xem, nên hệ thống từ chối khi gửi bằng POST.

* yêu cầu tìm phòng đã bị đặt từ "2031-03-10" đến "2031-03-15" bằng sai HTTP method
* hệ thống từ chối request do sai HTTP method
* kiểm tra body response thỏa các điều kiện trong bảng

   |path   |type  |expression             |
   |-------|------|-----------------------|
   |$.error|string|== "Method Not Allowed"|
