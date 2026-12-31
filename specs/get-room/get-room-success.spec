# Tra cứu thông tin phòng thành công

Tags: api, room, A2

API: GET /api/room/{id}
Xem thông tin phòng trước khi đặt

## Phòng tồn tại

Tags: S1, P1, business, smoke, regression

Khách thấy đúng phòng đã chọn, có đủ tên, loại phòng, giá, mô tả, tiện nghi và hình ảnh.

* yêu cầu tra cứu thông tin phòng có mã "1"
* hệ thống trả về response thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path         |type  |expression             |
   |-------------|------|-----------------------|
   |$.roomid     |number|== 1                   |
   |$.type       |string|== "Single"            |
   |$.roomPrice  |number|== 100                 |
   |$.features   |array |== ["TV","WiFi","Safe"]|
   |$.accessible |bool  |not null               |
   |$.roomName   |string|not empty              |
   |$.image      |string|not empty              |
   |$.description|string|not empty              |
