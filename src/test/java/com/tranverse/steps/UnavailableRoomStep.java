package com.tranverse.steps;

import com.thoughtworks.gauge.Step;
import com.thoughtworks.gauge.Table;
import com.thoughtworks.gauge.TableRow;
import com.tranverse.support.BookingApi;
import com.tranverse.support.RowResults;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Tìm phòng đã bị đặt với từng khoảng ngày trong bảng. */
public class UnavailableRoomStep {

    @Step("tìm phòng đã đặt với từng khoảng ngày, kết quả có phòng <roomId> <table>")
    public void verifyRoomIsListed(String roomId, Table table) {
        verifyRoom(roomId, table, true);
    }

    @Step("tìm phòng đã đặt với từng khoảng ngày, kết quả không có phòng <roomId> <table>")
    public void verifyRoomIsNotListed(String roomId, Table table) {
        verifyRoom(roomId, table, false);
    }

    @Step("tìm phòng đã đặt với từng khoảng ngày, hệ thống trả đúng status và error <table>")
    public void verifyInvalidDates(Table table) {
        RowResults results = new RowResults();
        for (TableRow row : table.getTableRows()) {
            results.add(describe(row),
                    row.getCell("status") + " - " + row.getCell("error"),
                    BookingApi.statusAndError(search(row)));
        }
        results.assertAll();
    }

    private static void verifyRoom(String roomId, Table table, boolean listed) {
        RowResults results = new RowResults();
        for (TableRow row : table.getTableRows()) {
            Response response = search(row);
            boolean passed = false;
            if (response.statusCode() == 200) {
                List<Integer> roomIds = response.jsonPath().getList("roomid", Integer.class);
                passed = roomIds.contains(Integer.valueOf(roomId)) == listed;
            }
            results.add(describe(row),
                    "200 - " + (listed ? "có" : "không có") + " phòng " + roomId,
                    response.statusCode() + " - " + response.asString(),
                    passed);
        }
        results.assertAll();
    }

    /** Ô để trống nghĩa là không gửi ngày đó. */
    private static Response search(TableRow row) {
        Map<String, String> dates = new HashMap<>();
        for (String name : List.of("checkin", "checkout")) {
            if (!row.getCell(name).isBlank()) {
                dates.put(name, row.getCell(name));
            }
        }
        return BookingApi.get("/api/booking/unavailable", dates);
    }

    private static String describe(TableRow row) {
        return row.getCell("checkin") + " đến " + row.getCell("checkout") + " (" + row.getCell("note") + ")";
    }
}
