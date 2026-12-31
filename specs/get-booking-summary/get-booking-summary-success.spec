# Tra cứu lịch đặt phòng thành công

Tags: api, booking, A2

API: GET /api/booking/summary?roomid=
Xem những ngày phòng đã có người đặt, không cần đăng nhập.

## Phòng đã có booking

Tags: S1, P1, business, smoke, regression

Lịch đặt có đúng ngày nhận phòng và ngày trả phòng của booking đó, chỉ một lần.

* phòng "1" đã có booking từ "2031-03-10" đến "2031-03-15"
* yêu cầu tra cứu lịch đặt của phòng có mã "1"
* hệ thống trả về response thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path                                                                                            |type |expression |note                                  |
   |------------------------------------------------------------------------------------------------|-----|-----------|--------------------------------------|
   |$.bookings[?(@.bookingDates.checkin == '2031-03-10' && @.bookingDates.checkout == '2031-03-15')]|array|length == 1|Có đúng một booking vào những ngày này|
___

* xóa booking do test tạo ở phòng "1"
