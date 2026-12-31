# Tra cứu booking thành công

Tags: api, booking, A3

API: GET /api/booking/{id}
Admin xem lại booking đã có trên hệ thống.
* Admin đã đăng nhập và có quyền tra cứu booking
* Booking cần tra cứu đã tồn tại trên hệ thống

## Booking tồn tại

Tags: S2, P3, business, smoke, regression

Admin xem được đúng phòng, ngày, họ tên và thông tin đặt cọc.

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

___

* xóa booking do test tạo ở phòng "1"