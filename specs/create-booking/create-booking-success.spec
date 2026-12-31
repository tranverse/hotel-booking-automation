# Tạo booking thành công

Tags: api, booking, A2

API: POST /api/booking
Đặt phòng còn trống với thông tin hợp lệ, không cần đăng nhập.

## Phòng còn trống và thông tin đầy đủ

Tags: S1, P1, business, smoke, regression

Khách nhận được mã booking. Booking lưu đúng phòng, ngày và họ tên.

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* yêu cầu tạo booking phòng "1" từ "2031-03-10" đến "2031-03-15" cho khách "Linh" "Autotest"
* hệ thống tạo booking thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path                           |type  |expression     |note          |
   |-------------------------------|------|---------------|--------------|
   |$.bookingid                    |number|> 0            |Có mã booking |
   |$.booking.roomid               |number|== 1           |Đúng phòng    |
   |$.booking.firstname            |string|== "Linh"      |Đúng tên      |
   |$.booking.lastname             |string|== "Autotest"  |Đúng họ       |
   |$.booking.bookingdates.checkin |string|== "2031-03-10"|Đúng ngày nhận|
   |$.booking.bookingdates.checkout|string|== "2031-03-15"|Đúng ngày trả |

## Chỉ ở một đêm

Tags: S1, P1, business, regression

Một đêm là thời gian ở ngắn nhất và vẫn đặt được.

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-11"
* yêu cầu tạo booking phòng "1" từ "2031-03-10" đến "2031-03-11" cho khách "Linh" "Autotest"
* hệ thống tạo booking thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path                           |type  |expression     |note          |
   |-------------------------------|------|---------------|--------------|
   |$.bookingid                    |number|> 0            |Có mã booking |
   |$.booking.roomid               |number|== 1           |Đúng phòng    |
   |$.booking.firstname            |string|== "Linh"      |Đúng tên      |
   |$.booking.lastname             |string|== "Autotest"  |Đúng họ       |
   |$.booking.bookingdates.checkin |string|== "2031-03-10"|Đúng ngày nhận|
   |$.booking.bookingdates.checkout|string|== "2031-03-11"|Đúng ngày trả |

## Ngày ở liền trước hoặc liền sau booking đã có

Tags: S2, P2, business, regression, bug

Khách cũ trả phòng ngày nào thì khách mới nhận phòng được ngày đó.

* phòng "1" đã có booking từ "2031-03-10" đến "2031-03-15"
* tạo booking phòng "1" với từng khoảng ngày, hệ thống trả đúng status

   |checkin   |checkout  |note      |status|
   |----------|----------|----------|------|
   |2031-03-08|2031-03-10|Liền trước|201   |
   |2031-03-15|2031-03-17|Liền sau  |201   |

## Họ, tên và số điện thoại dài đúng giới hạn

Tags: S2, P2, validation, regression

Độ dài ngắn nhất và dài nhất cho phép đều đặt được.

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* tạo booking phòng "1" với từng thông tin khách, hệ thống trả đúng status

   |firstname         |lastname                      |phone                |note                        |status|
   |------------------|------------------------------|---------------------|----------------------------|------|
   |Lan               |Mai                           |09012345678          |Ngắn nhất: 3, 3 và 11 ký tự |201   |
   |Abcdefghijklmnopqr|Abcdefghijklmnopqrstuvwxyzabcd|090123456789012345678|Dài nhất: 18, 30 và 21 ký tự|201   |

___

* xóa booking do test tạo ở phòng "1"
