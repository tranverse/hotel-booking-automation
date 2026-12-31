# Tìm phòng đã bị đặt thành công

Tags: api, booking, A2

API: GET /api/booking/unavailable?checkin=&checkout=

## Trùng toàn bộ ngày với booking đã có

Tags: S2, P2, business, smoke, regression

Phòng 1 đã có người đặt đúng những ngày này, nên nằm trong danh sách.

* phòng "1" đã có booking từ "2031-03-10" đến "2031-03-15"
* yêu cầu tìm phòng đã bị đặt từ "2031-03-10" đến "2031-03-15"
* hệ thống trả về response thành công
* kiểm tra body response thỏa các điều kiện trong bảng

   |path               |type |expression|
   |-------------------|-----|----------|
   |$[?(@.roomid == 1)]|array|not empty |

## Trùng một phần ngày với booking đã có

Tags: S2, P2, business, regression, bug

Chỉ cần trùng một đêm thì phòng 1 cũng phải nằm trong danh sách.

* phòng "1" đã có booking từ "2031-03-10" đến "2031-03-15"
* tìm phòng đã đặt với từng khoảng ngày, kết quả có phòng "1"

   |checkin   |checkout  |note                   |
   |----------|----------|-----------------------|
   |2031-03-08|2031-03-12|Trùng những đêm đầu    |
   |2031-03-13|2031-03-17|Trùng những đêm cuối   |
   |2031-03-11|2031-03-13|Nằm trong booking đã có|
   |2031-03-08|2031-03-17|Bao trùm booking đã có |

## Không trùng đêm nào với booking đã có

Tags: S2, P2, business, regression

Khách cũ trả phòng ngày nào thì khách mới nhận phòng được ngày đó, nên phòng 1 không nằm trong danh sách.

* phòng "1" đã có booking từ "2031-03-10" đến "2031-03-15"
* tìm phòng đã đặt với từng khoảng ngày, kết quả không có phòng "1"

   |checkin   |checkout  |note      |
   |----------|----------|----------|
   |2031-03-08|2031-03-10|Liền trước|
   |2031-03-15|2031-03-17|Liền sau  |

___

* xóa booking do test tạo ở phòng "1"
