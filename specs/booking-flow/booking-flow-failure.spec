# Luồng đặt phòng thất bại

Tags: integration, booking, A2

## Gửi cùng một yêu cầu hai lần

Tags: S1, P1, regression

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* yêu cầu tạo booking phòng "1" từ "2031-03-10" đến "2031-03-15" cho khách "Linh" "Autotest"
* hệ thống tạo booking thành công
* yêu cầu tạo booking phòng "1" từ "2031-03-10" đến "2031-03-15" cho khách "Linh" "Autotest"
* hệ thống từ chối tạo booking do trùng lịch
* lịch đặt của phòng "1" có đúng một booking từ "2031-03-10" đến "2031-03-15"

## Hai request cùng lúc đặt một phòng

Tags: S1, P1, regression

* phòng "1" còn trống từ "2031-03-10" đến "2031-03-15"
* hai request cùng lúc tạo booking phòng "1" từ "2031-03-10" đến "2031-03-15", số response theo từng status là

   |status|count|
   |------|-----|
   |201   |1    |
   |409   |1    |

* lịch đặt của phòng "1" có đúng một booking từ "2031-03-10" đến "2031-03-15"

___

* xóa booking do test tạo ở phòng "1"
* xóa booking do test tạo ở phòng "9999"
