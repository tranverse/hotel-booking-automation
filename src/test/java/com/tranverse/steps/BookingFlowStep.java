package com.tranverse.steps;

import com.fasterxml.jackson.databind.JsonNode;
import com.thoughtworks.gauge.Gauge;
import com.thoughtworks.gauge.Step;
import com.thoughtworks.gauge.Table;
import com.thoughtworks.gauge.TableRow;
import com.tranverse.support.BookingApi;
import com.tranverse.support.RowResults;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Các tình huống của luồng đặt phòng mà gửi request lần lượt không tạo ra được. */
public class BookingFlowStep {

    @Step("hai request cùng lúc tạo booking phòng <roomId> từ <checkin> đến <checkout>, số response theo từng status là <table>")
    public void bookAtTheSameTime(String roomId, String checkin, String checkout, Table table) {
        JsonNode body = BookingApi.body(roomId, checkin, checkout);
        CompletableFuture<Integer> first = CompletableFuture.supplyAsync(() -> BookingApi.create(body).statusCode());
        CompletableFuture<Integer> second = CompletableFuture.supplyAsync(() -> BookingApi.create(body).statusCode());
        List<Integer> statuses = List.of(first.join(), second.join());

        RowResults results = new RowResults();
        for (TableRow row : table.getTableRows()) {
            long count = statuses.stream().filter(status -> status == Integer.parseInt(row.getCell("status"))).count();
            results.add("Số response có status " + row.getCell("status") + ", hai request nhận được " + statuses,
                    row.getCell("count"), String.valueOf(count));
        }
        results.assertAll();
    }

    /** RestAssured không hủy được request đang gửi, nên bước này dùng HttpClient của Java. */
    @Step("tạo booking phòng <roomId> từ <checkin> đến <checkout> nhưng mất kết nối trước khi nhận response")
    public void bookThenDisconnect(String roomId, String checkin, String checkout)
            throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        URI uri = URI.create(BookingApi.url("/api/booking"));
        // Mở sẵn kết nối để request sau được gửi đi ngay
        client.send(HttpRequest.newBuilder(uri).GET().build(), BodyHandlers.ofString());

        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(BookingApi.body(roomId, checkin, checkout).toString()))
                .build();
        CompletableFuture<?> response = client.sendAsync(request, BodyHandlers.ofString());
        BookingApi.pause(50);
        if (!response.cancel(true)) {
            throw new AssertionError("Response về trước khi kịp ngắt kết nối");
        }
        // Chờ server xử lý xong nếu đã nhận được request
        BookingApi.pause(3000);
    }

    @Step("gửi lại request tạo booking phòng <roomId> từ <checkin> đến <checkout>, hệ thống trả status <created> hoặc <conflict>")
    public void bookAgain(String roomId, String checkin, String checkout, String created, String conflict) {
        String actual = String.valueOf(BookingApi.create(BookingApi.body(roomId, checkin, checkout)).statusCode());
        Gauge.writeMessage("Status khi gửi lại: %s", actual);
        if (!List.of(created, conflict).contains(actual)) {
            throw new AssertionError("Expected " + created + " hoặc " + conflict + ", actual " + actual);
        }
    }
}
