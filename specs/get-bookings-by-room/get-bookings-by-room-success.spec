# Đối chiếu booking theo phòng thành công

Tags: api, booking, A3

API: GET /api/booking?roomid=
Admin xem danh sách booking của một phòng và đối chiếu với booking đã đặt.

* Admin đã đăng nhập và có quyền tra cứu booking

## Phòng đã có booking

Tags: S2, P3, business, smoke, regression

* phòng "1" đã có booking từ "2031-03-10" đến "2031-03-15", lưu bookingId vào ":SC_bookingId"
* yêu cầu tra cứu danh sách booking của phòng có mã "1" bằng token "${:SC_token}"
* hệ thống trả về response thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path                                                                |type  |expression     |note                           |
   |--------------------------------------------------------------------|------|---------------|-------------------------------|
   |$.bookings[?(@.bookingid == ${:SC_bookingId})]                      |array |length == 1    |Booking xuất hiện đúng một lần |
   |$.bookings[?(@.bookingid == ${:SC_bookingId})].firstname            |string|== "Linh"      |Đúng tên                       |
   |$.bookings[?(@.bookingid == ${:SC_bookingId})].lastname             |string|== "Autotest"  |Đúng họ                        |
   |$.bookings[?(@.bookingid == ${:SC_bookingId})].depositpaid          |bool  |== false       |Chưa đặt cọc                   |
   |$.bookings[?(@.bookingid == ${:SC_bookingId})].bookingdates.checkin |string|== "2031-03-10"|Đúng ngày nhận                 |
   |$.bookings[?(@.bookingid == ${:SC_bookingId})].bookingdates.checkout|string|== "2031-03-15"|Đúng ngày trả                  |
   |$.bookings[?(@.roomid != 1)]                                        |array |empty          |Không có booking của phòng khác|

## Phòng có nhiều booking

Tags: S2, P3, business, regression

Danh sách có đủ các booking đã đặt, không thiếu booking nào.

* phòng "1" đã có booking từ "2031-03-10" đến "2031-03-15", lưu bookingId vào ":SC_bookingId1"
* yêu cầu tạo booking phòng "1" từ "2031-03-20" đến "2031-03-22" cho khách "Linh" "Autotest"
* hệ thống tạo booking thành công
* lưu giá trị body "$.bookingid" vào ":SC_bookingId2"
* yêu cầu tra cứu danh sách booking của phòng có mã "1" bằng token "${:SC_token}"
* hệ thống trả về response thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path                                           |type |expression |note               |
   |-----------------------------------------------|-----|-----------|-------------------|
   |$.bookings[?(@.bookingid == ${:SC_bookingId1})]|array|length == 1|Có booking thứ nhất|
   |$.bookings[?(@.bookingid == ${:SC_bookingId2})]|array|length == 1|Có booking thứ hai |

## Không gửi mã phòng

Tags: S3, P4, business, regression

* phòng "1" đã có booking từ "2031-03-10" đến "2031-03-15", lưu bookingId vào ":SC_bookingId1"
* phòng "2" đã có booking từ "2031-03-10" đến "2031-03-15", lưu bookingId vào ":SC_bookingId2"
* yêu cầu tra cứu danh sách booking của tất cả phòng bằng token "${:SC_token}"
* hệ thống trả về response thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path                                           |type |expression |note              |
   |-----------------------------------------------|-----|-----------|------------------|
   |$.bookings[?(@.bookingid == ${:SC_bookingId1})]|array|length == 1|Có booking phòng 1|
   |$.bookings[?(@.bookingid == ${:SC_bookingId2})]|array|length == 1|Có booking phòng 2|

___

* xóa booking do test tạo ở phòng "1"
* xóa booking do test tạo ở phòng "2"