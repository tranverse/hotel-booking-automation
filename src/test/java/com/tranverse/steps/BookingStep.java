package com.tranverse.steps;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.thoughtworks.gauge.Step;
import com.thoughtworks.gauge.Table;
import com.thoughtworks.gauge.TableRow;
import com.tranverse.support.BookingApi;
import com.tranverse.support.Json;
import com.tranverse.support.RowResults;
import io.restassured.response.Response;

import java.util.List;

/** Tạo booking với từng dòng dữ liệu trong bảng. Dòng nào tạo được booking thì xóa ngay. */
public class BookingStep {
    private static final String CHECKIN = "2031-03-10";
    private static final String CHECKOUT = "2031-03-15";
    private static final String NOT_SENT = "không gửi";

    @Step("tạo booking phòng <roomId> với từng khoảng ngày, hệ thống trả đúng status <table>")
    public void verifyDates(String roomId, Table table) {
        RowResults results = new RowResults();
        for (TableRow row : table.getTableRows()) {
            String checkin = row.getCell("checkin");
            String checkout = row.getCell("checkout");
            Response response = BookingApi.createThenDelete(BookingApi.body(roomId, checkin, checkout));
            results.add(checkin + " đến " + checkout + " (" + row.getCell("note") + ")",
                    row.getCell("status"), String.valueOf(response.statusCode()));
        }
        results.assertAll();
    }

    @Step("tạo booking phòng <roomId> với từng thông tin khách, hệ thống trả đúng status <table>")
    public void verifyValidGuests(String roomId, Table table) {
        RowResults results = new RowResults();
        for (TableRow row : table.getTableRows()) {
            JsonNode body = BookingApi.body(roomId, CHECKIN, CHECKOUT);
            for (String field : List.of("firstname", "lastname", "phone")) {
                Json.set(body, "$." + field, Json.typed("string", row.getCell(field)));
            }
            Response response = BookingApi.createThenDelete(body);
            results.add(row.getCell("note"), row.getCell("status"), String.valueOf(response.statusCode()));
        }
        results.assertAll();
    }

    /**
     * Mỗi dòng gửi một request đầy đủ thông tin, chỉ thay một field.
     * Cột value: "không gửi" là bỏ field khỏi request, để trống là gửi chuỗi rỗng.
     * Cột fieldErrors: để trống là không kiểm tra.
     */
    @Step("tạo booking phòng <roomId> với từng thông tin không hợp lệ, hệ thống trả đúng status và error <table>")
    public void verifyInvalidFields(String roomId, Table table) {
        RowResults results = new RowResults();
        for (TableRow row : table.getTableRows()) {
            String field = row.getCell("field");
            String value = row.getCell("value");
            JsonNode body = BookingApi.body(roomId, CHECKIN, CHECKOUT);
            change(body, field, value);
            Response response = BookingApi.createThenDelete(body);

            String expected = row.getCell("status") + " - " + row.getCell("error");
            String actual = BookingApi.statusAndError(response);
            String expectedDetail = row.getCell("fieldErrors");
            String actualDetail = BookingApi.field(response, "$.fieldErrors");
            results.add(field + " = " + value + " (" + row.getCell("note") + ")",
                    expected + " - " + expectedDetail,
                    actual + " - " + actualDetail,
                    actual.equals(expected) && actualDetail.contains(expectedDetail));
        }
        results.assertAll();
    }

    private static void change(JsonNode body, String field, String value) {
        if (value.equals(NOT_SENT)) {
            int dot = field.lastIndexOf('.');
            JsonNode parent = dot < 0 ? body : body.path(field.substring(0, dot));
            ((ObjectNode) parent).remove(field.substring(dot + 1));
            return;
        }
        boolean number = field.equals("roomid") && value.matches("-?\\d+");
        Json.set(body, "$." + field, Json.typed(number ? "number" : "string", value));
    }
}
