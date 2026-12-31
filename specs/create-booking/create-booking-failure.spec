# Tạo booking thất bại

Tags: api, booking, A2

API: POST /api/booking
Đặt phòng không còn trống hoặc nhập thông tin không hợp lệ. Hệ thống không tạo booking và lịch đặt giữ nguyên.

## Phòng đã có người đặt

Tags: S1, P1, business, smoke, regression

* phòng "1" đã có booking từ "2031-03-10" đến "2031-03-15"
* tạo booking phòng "1" với từng khoảng ngày, hệ thống trả đúng status

   |checkin   |checkout  |note                   |status|
   |----------|----------|-----------------------|------|
   |2031-03-10|2031-03-15|Trùng toàn bộ          |409   |
   |2031-03-08|2031-03-12|Trùng những đêm đầu    |409   |
   |2031-03-13|2031-03-17|Trùng những đêm cuối   |409   |
   |2031-03-11|2031-03-13|Nằm trong booking đã có|409   |
   |2031-03-08|2031-03-17|Bao trùm booking đã có |409   |

* lịch đặt của phòng "1" không thay đổi

## Phòng không tồn tại

Tags: S2, P2, business, regression, bug

Hệ thống báo không tìm thấy phòng và không tạo booking.

* yêu cầu tạo booking phòng "9999" từ "2031-03-10" đến "2031-03-15" cho khách "Linh" "Autotest"
* hệ thống thông báo không tìm thấy dữ liệu

## Ngày trả phòng trùng hoặc trước ngày nhận phòng

Tags: S2, P2, business, clarify

Khách phải ở ít nhất một đêm, nên hệ thống báo ngày không hợp lệ.

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* tạo booking phòng "1" với từng khoảng ngày, hệ thống trả đúng status

   |checkin   |checkout  |note              |status|
   |----------|----------|------------------|------|
   |2031-03-10|2031-03-10|Cùng ngày         |400   |
   |2031-03-10|2031-03-08|Trả trước khi nhận|400   |

* lịch đặt của phòng "1" không thay đổi

## Ngày nhận phòng đã qua

Tags: S3, P3, business, clarify

* phòng "1" còn trống từ "2020-03-10" đến "2020-03-12"
* yêu cầu tạo booking phòng "1" từ "2020-03-10" đến "2020-03-12" cho khách "Linh" "Autotest"
* hệ thống từ chối request do dữ liệu không hợp lệ
* lịch đặt của phòng "1" không thay đổi

## Thiếu thông tin bắt buộc

Tags: S2, P2, validation, regression, bug

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* tạo booking phòng "1" với từng thông tin không hợp lệ, hệ thống trả đúng status và error

   |field                |value    |note               |status|error      |fieldErrors                       |
   |---------------------|---------|-------------------|------|-----------|----------------------------------|
   |firstname            |không gửi|Thiếu tên          |400   |BAD_REQUEST|Firstname should not be blank     |
   |lastname             |không gửi|Thiếu họ           |400   |BAD_REQUEST|Lastname should not be blank      |
   |email                |không gửi|Thiếu email        |400   |BAD_REQUEST|must not be empty                 |
   |phone                |không gửi|Thiếu số điện thoại|400   |BAD_REQUEST|must not be empty                 |
   |roomid               |không gửi|Thiếu mã phòng     |400   |BAD_REQUEST|must be greater than or equal to 1|
   |bookingdates.checkin |không gửi|Thiếu ngày nhận    |400   |BAD_REQUEST|must not be null                  |
   |bookingdates.checkout|không gửi|Thiếu ngày trả     |400   |BAD_REQUEST|must not be null                  |

* lịch đặt của phòng "1" không thay đổi

## Thiếu cả ngày nhận phòng và ngày trả phòng

Tags: S3, P3, validation, regression, bug

Hệ thống báo thiếu ngày, không được báo lỗi hệ thống.

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* tạo booking phòng "1" với từng thông tin không hợp lệ, hệ thống trả đúng status và error

   |field       |value    |note             |status|error      |fieldErrors     |
   |------------|---------|-----------------|------|-----------|----------------|
   |bookingdates|không gửi|Thiếu cả hai ngày|400   |BAD_REQUEST|must not be null|

* lịch đặt của phòng "1" không thay đổi

## Thiếu thông tin đặt cọc

Tags: S3, P3, validation, regression, bug

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* tạo booking phòng "1" với từng thông tin không hợp lệ, hệ thống trả đúng status và error

   |field      |value    |note                   |status|error      |fieldErrors                    |
   |-----------|---------|-----------------------|------|-----------|-------------------------------|
   |depositpaid|không gửi|Thiếu thông tin đặt cọc|400   |BAD_REQUEST|Deposit paid should not be null|

* lịch đặt của phòng "1" không thay đổi

## Thông tin khách sai độ dài hoặc định dạng

Tags: S3, P3, validation, regression

Hệ thống cho biết giới hạn hoặc định dạng đúng.

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* tạo booking phòng "1" với từng thông tin không hợp lệ, hệ thống trả đúng status và error

   |field    |value                          |note     |status|error      |fieldErrors                        |
   |---------|-------------------------------|---------|------|-----------|-----------------------------------|
   |firstname|Ab                             |2 ký tự  |400   |BAD_REQUEST|size must be between 3 and 18      |
   |firstname|Abcdefghijklmnopqrs            |19 ký tự |400   |BAD_REQUEST|size must be between 3 and 18      |
   |lastname |Ab                             |2 ký tự  |400   |BAD_REQUEST|size must be between 3 and 30      |
   |lastname |Abcdefghijklmnopqrstuvwxyzabcde|31 ký tự |400   |BAD_REQUEST|size must be between 3 and 30      |
   |phone    |0901234567                     |10 chữ số|400   |BAD_REQUEST|size must be between 11 and 21     |
   |phone    |0901234567890123456789         |22 chữ số|400   |BAD_REQUEST|size must be between 11 and 21     |
   |email    |linh.example.com               |Thiếu @  |400   |BAD_REQUEST|must be a well-formed email address|

* lịch đặt của phòng "1" không thay đổi

## Mã phòng không hợp lệ

Tags: S3, P3, validation, regression

Hệ thống báo lỗi khi mã phòng không phải là số nguyên dương hoặc quá lớn.

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* tạo booking phòng "1" với từng thông tin không hợp lệ, hệ thống trả đúng status và error

   |field |value     |note                   |status|error      |fieldErrors                       |
   |------|----------|-----------------------|------|-----------|----------------------------------|
   |roomid|-1        |Số âm                  |400   |BAD_REQUEST|must be greater than or equal to 1|
   |roomid|abc       |Chữ cái                |400   |Bad Request|                                  |
   |roomid|2147483648|Vượt giới hạn số nguyên|400   |Bad Request|                                  |

* lịch đặt của phòng "1" không thay đổi

## Ngày sai định dạng

Tags: S3, P3, validation, regression

Hệ thống báo yêu cầu không hợp lệ.

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* tạo booking phòng "1" với từng thông tin không hợp lệ, hệ thống trả đúng status và error

   |field                |value     |note                |status|error      |fieldErrors|
   |---------------------|----------|--------------------|------|-----------|-----------|
   |bookingdates.checkin |10/03/2031|Ngày nhận viết ngược|400   |Bad Request|           |
   |bookingdates.checkout|abc       |Ngày trả là chữ cái |400   |Bad Request|           |

* lịch đặt của phòng "1" không thay đổi

## Sai Content-Type

Tags: S3, P3, validation, regression

Hệ thống chỉ nhận dữ liệu dạng JSON.

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* yêu cầu tạo booking phòng "1" từ "2031-03-10" đến "2031-03-15" với Content-Type sai
* hệ thống từ chối request do sai Content-Type
* kiểm tra body response thỏa các điều kiện trong bảng

   |path   |type  |expression                 |
   |-------|------|---------------------------|
   |$.error|string|== "Unsupported Media Type"|

* lịch đặt của phòng "1" không thay đổi

## Sai HTTP Method

Tags: S3, P3, validation, regression

Đặt phòng chỉ dùng POST, nên hệ thống từ chối khi gửi bằng PUT.

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* yêu cầu tạo booking phòng "1" từ "2031-03-10" đến "2031-03-15" bằng sai HTTP method
* hệ thống từ chối request do sai HTTP method
* kiểm tra body response thỏa các điều kiện trong bảng

   |path   |type  |expression             |
   |-------|------|-----------------------|
   |$.error|string|== "Method Not Allowed"|

* lịch đặt của phòng "1" không thay đổi

___

* xóa booking do test tạo ở phòng "1"
* xóa booking do test tạo ở phòng "9999"
