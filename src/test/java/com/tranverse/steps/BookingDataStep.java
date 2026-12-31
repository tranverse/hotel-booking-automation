package com.tranverse.steps;

import com.fasterxml.jackson.databind.JsonNode;
import com.thoughtworks.gauge.Step;
import com.thoughtworks.gauge.datastore.ScenarioDataStore;
import com.tranverse.support.BookingApi;
import com.tranverse.support.Json;

import java.time.LocalDate;
import java.util.Map;

/** Các step chuẩn bị, đối chiếu và dọn dữ liệu booking. */
public class BookingDataStep {
    /** Trang demo dùng chung, nên chỉ so lịch đặt gần những ngày đang test. */
    private static final int DAYS_AROUND = 7;

    @Step("phòng <roomId> còn trống từ <checkin> đến <checkout>")
    public void roomIsFree(String roomId, String checkin, String checkout) {
        BookingApi.deleteTestBookings(roomId);
        JsonNode bookings = schedule(roomId, checkin, checkout);
        if (!bookings.isEmpty()) {
            throw new AssertionError("Phòng " + roomId + " đã có booking của người khác: " + bookings);
        }
        rememberSchedule(roomId, checkin, checkout);
    }

    @Step("ghi nhớ lịch đặt của phòng <roomId> từ <checkin> đến <checkout>")
    public void rememberSchedule(String roomId, String checkin, String checkout) {
        String from = LocalDate.parse(checkin).minusDays(DAYS_AROUND).toString();
        String to = LocalDate.parse(checkout).plusDays(DAYS_AROUND).toString();
        ScenarioDataStore.put("schedule.from", from);
        ScenarioDataStore.put("schedule.to", to);
        ScenarioDataStore.put("schedule.before", schedule(roomId, from, to));
    }

    /** So với lịch đặt ở bước chuẩn bị "phòng ... còn trống" hoặc "phòng ... đã có booking". */
    @Step("lịch đặt của phòng <roomId> không thay đổi")
    public void scheduleIsUnchanged(String roomId) {
        Object before = ScenarioDataStore.get("schedule.before");
        JsonNode after = schedule(roomId, (String) ScenarioDataStore.get("schedule.from"),
                (String) ScenarioDataStore.get("schedule.to"));
        if (!after.equals(before)) {
            throw new AssertionError("Lịch đặt của phòng " + roomId + " đã thay đổi."
                    + "\nExpected: " + before + "\nActual:   " + after);
        }
    }

    @Step("xóa booking do test tạo ở phòng <roomId>")
    public void deleteTestBookings(String roomId) {
        BookingApi.deleteTestBookings(roomId);
    }

    /** Các booking của phòng có ít nhất một đêm nằm giữa hai ngày này. */
    private static JsonNode schedule(String roomId, String from, String to) {
        String body = BookingApi.get("/api/booking/summary", Map.of("roomid", roomId)).asString();
        return Json.read(Json.parse(body), "$.bookings[?(@.bookingDates.checkin < '" + to
                + "' && @.bookingDates.checkout > '" + from + "')]");
    }
}
