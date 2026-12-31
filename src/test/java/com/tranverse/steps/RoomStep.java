package com.tranverse.steps;

import com.thoughtworks.gauge.Step;
import com.thoughtworks.gauge.Table;
import com.thoughtworks.gauge.TableRow;
import com.tranverse.support.BookingApi;
import com.tranverse.support.RowResults;
import io.restassured.response.Response;

import java.util.Map;
import java.util.function.Function;

/** Gửi từng mã phòng trong bảng, so status và error với kết quả mong đợi. */
public class RoomStep {

    @Step("tra cứu phòng với từng roomId, hệ thống trả đúng status và error <table>")
    public void getRoom(Table table) {
        verifyEachRoom(table, "roomId", roomId -> BookingApi.get("/api/room/" + roomId, Map.of()));
    }

    @Step("tra cứu lịch đặt với từng roomid, hệ thống trả đúng status và error <table>")
    public void getSummary(Table table) {
        verifyEachRoom(table, "roomid", roomId -> BookingApi.get("/api/booking/summary", Map.of("roomid", roomId)));
    }

    @Step("tra cứu danh sách booking với từng roomid, hệ thống trả đúng status và error <table>")
    public void getBookings(Table table) {
        String token = BookingApi.login();
        verifyEachRoom(table, "roomid", roomId -> BookingApi.get("/api/booking", Map.of("roomid", roomId), token));
    }

    private static void verifyEachRoom(Table table, String column, Function<String, Response> send) {
        RowResults results = new RowResults();
        for (TableRow row : table.getTableRows()) {
            String roomId = row.getCell(column);
            results.add(
                    column + " = " + roomId + " (" + row.getCell("note") + ")",
                    row.getCell("status") + " - " + row.getCell("error"),
                    BookingApi.statusAndError(send.apply(roomId)));
        }
        results.assertAll();
    }
}
