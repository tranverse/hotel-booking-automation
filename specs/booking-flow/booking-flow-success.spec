# Quy trình đặt phòng thành công

Tags: integration, booking, A2

Xem phòng, chọn ngày rồi đặt phòng. Sau đó admin kiểm tra lại booking.

## Đặt phòng còn trống qua đủ các bước

Tags: S1, P1, smoke, regression

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"

Bước 1. Xem thông tin phòng 1.

* yêu cầu tra cứu thông tin phòng có mã "1"
* hệ thống trả về response thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path    |type  |expression|note              |
   |--------|------|----------|------------------|
   |$.roomid|number|== 1      |Đúng phòng đã chọn|

Bước 2. Chọn ngày, phòng 1 chưa bị đặt.

* yêu cầu tìm phòng đã bị đặt từ "2031-03-10" đến "2031-03-15"
* hệ thống trả về response thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path               |type |expression|note                            |
   |-------------------|-----|----------|--------------------------------|
   |$[?(@.roomid == 1)]|array|empty     |Không có phòng 1 trong danh sách|

Bước 3. Đặt phòng và nhận được mã booking.

* yêu cầu tạo booking phòng "1" từ "2031-03-10" đến "2031-03-15" cho khách "Linh" "Autotest"
* hệ thống tạo booking thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path       |type  |expression|note         |
   |-----------|------|----------|-------------|
   |$.bookingid|number|> 0       |Có mã booking|

* lưu giá trị body "$.bookingid" vào ":SC_bookingId"

Bước 4. Lịch đặt của phòng 1 có thêm booking này.

* lịch đặt của phòng "1" có đúng một booking từ "2031-03-10" đến "2031-03-15"

Bước 5. Chọn lại cùng ngày, phòng 1 đã bị đặt.

* yêu cầu tìm phòng đã bị đặt từ "2031-03-10" đến "2031-03-15"
* hệ thống trả về response thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path               |type |expression|note                      |
   |-------------------|-----|----------|--------------------------|
   |$[?(@.roomid == 1)]|array|not empty |Có phòng 1 trong danh sách|

Bước 6. Admin đăng nhập, xem booking theo mã và thấy đúng thông tin đã đặt.

* đăng nhập tài khoản admin, lưu token vào ":SC_token"
* yêu cầu tra cứu booking có mã "${:SC_bookingId}" bằng token "${:SC_token}"
* hệ thống trả về response thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path                   |type  |expression         |note           |
   |-----------------------|------|-------------------|---------------|
   |$.bookingid            |number|== ${:SC_bookingId}|Đúng mã booking|
   |$.roomid               |number|== 1               |Đúng phòng     |
   |$.firstname            |string|== "Linh"          |Đúng tên       |
   |$.lastname             |string|== "Autotest"      |Đúng họ        |
   |$.depositpaid          |bool  |== false           |Chưa đặt cọc   |
   |$.bookingdates.checkin |string|== "2031-03-10"    |Đúng ngày nhận |
   |$.bookingdates.checkout|string|== "2031-03-15"    |Đúng ngày trả  |

Bước 7. Admin xem danh sách booking của phòng 1 và thấy booking này.

* yêu cầu tra cứu danh sách booking của phòng có mã "1" bằng token "${:SC_token}"
* hệ thống trả về response thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path                                          |type |expression |note                           |
   |----------------------------------------------|-----|-----------|-------------------------------|
   |$.bookings[?(@.bookingid == ${:SC_bookingId})]|array|length == 1|Booking xuất hiện đúng một lần |
   |$.bookings[?(@.roomid != 1)]                  |array|empty      |Không có booking của phòng khác|

## Mất kết nối rồi đặt lại

Tags: S1, P1, regression

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* tạo booking phòng "1" từ "2031-03-10" đến "2031-03-15" nhưng mất kết nối trước khi nhận response
* gửi lại request tạo booking phòng "1" từ "2031-03-10" đến "2031-03-15", hệ thống trả status "201" hoặc "409"
* lịch đặt của phòng "1" có đúng một booking từ "2031-03-10" đến "2031-03-15"

___

* xóa booking do test tạo ở phòng "1"