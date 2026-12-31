# Tra cứu thông tin phòng thất bại

Tags: api, room, A2

API: GET /api/room/{id}
Tra cứu một phòng không có trên hệ thống hoặc gửi request sai.

## Phòng không tồn tại

Tags: S3, P3, business, regression, bug

Hệ thống báo không tìm thấy phòng, không được báo lỗi hệ thống.

* yêu cầu tra cứu thông tin phòng có mã "9999"
* hệ thống thông báo không tìm thấy dữ liệu

## Mã phòng không hợp lệ

Tags: S3, P3, validation, regression

Hệ thống báo lỗi khi mã phòng không phải là số nguyên dương hoặc quá lớn.

* tra cứu phòng với từng roomId, hệ thống trả đúng status và error

   |roomId    |note                   |status|error      |
   |----------|-----------------------|------|-----------|
   |abc       |Chữ cái                |404   |Not Found  |
   |-1        |Số âm                  |404   |Not Found  |
   |2147483648|Vượt giới hạn số nguyên|400   |Bad Request|

## Sai HTTP Method

Tags: S3, P3, validation, regression

API này chỉ dùng để xem, nên hệ thống từ chối khi gửi bằng POST.

* yêu cầu tra cứu thông tin phòng có mã "1" bằng sai HTTP method
* hệ thống từ chối request do sai HTTP method
* kiểm tra body response thỏa các điều kiện trong bảng

   |path   |type  |expression             |
   |-------|------|-----------------------|
   |$.error|string|== "Method Not Allowed"|
