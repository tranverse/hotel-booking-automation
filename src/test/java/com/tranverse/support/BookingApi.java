package com.tranverse.support;

import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

/**
 * Gọi API cho các step viết bằng Java: chuẩn bị dữ liệu, dọn dữ liệu và chạy bảng nhiều dòng.
 * Spec gọi API trực tiếp thì dùng các step trong ApiStep.
 */
public final class BookingApi {
    private static final String TEMPLATE = "data/booking.json";
    private static final int LOGIN_ATTEMPTS = 5;

    private BookingApi() {
    }

    public static Response get(String path, Map<String, String> queryParams) {
        return request().queryParams(queryParams).get(url(path));
    }

    public static Response get(String path, Map<String, String> queryParams, String token) {
        return request().cookie("token", token).queryParams(queryParams).get(url(path));
    }

    /** Body mẫu trong data/booking.json, thay phòng và ngày. */
    public static JsonNode body(String roomId, String checkin, String checkout) {
        JsonNode body = Json.readFile(TEMPLATE);
        Json.set(body, "$.roomid", Json.typed("number", roomId));
        Json.set(body, "$.bookingdates.checkin", Json.typed("string", checkin));
        Json.set(body, "$.bookingdates.checkout", Json.typed("string", checkout));
        return body;
    }

    public static Response create(JsonNode body) {
        return request().contentType(ContentType.JSON).body(body.toString()).post(url("/api/booking"));
    }

    /** Request không hợp lệ mà vẫn tạo được booking thì xóa ngay, để không ảnh hưởng dòng sau trong bảng. */
    public static Response createThenDelete(JsonNode body) {
        Response response = create(body);
        if (response.statusCode() == 201) {
            delete(field(response, "$.bookingid"), login());
        }
        return response;
    }

    /** Chỉ xóa booking mang đúng họ tên trong data/booking.json, không xóa booking của người khác. */
    public static void deleteTestBookings(String roomId) {
        String token = login();
        JsonNode guest = Json.readFile(TEMPLATE);
        JsonNode body = Json.parse(get("/api/booking", Map.of("roomid", roomId), token).asString());
        for (JsonNode booking : body.path("bookings")) {
            if (booking.path("firstname").equals(guest.path("firstname"))
                    && booking.path("lastname").equals(guest.path("lastname"))) {
                delete(booking.path("bookingid").asText(), token);
            }
        }
    }

    /** Tài khoản đọc từ biến môi trường, không ghi trong code. Trang demo đôi lúc trả 502 nên thử lại vài lần. */
    public static String login() {
        String username = System.getenv("ADMIN_USERNAME");
        String password = System.getenv("ADMIN_PASSWORD");
        if (username == null || password == null) {
            throw new IllegalStateException("Chưa đặt biến môi trường ADMIN_USERNAME và ADMIN_PASSWORD");
        }
        Response response = null;
        for (int attempt = 1; attempt <= LOGIN_ATTEMPTS; attempt++) {
            response = request().contentType(ContentType.JSON)
                    .body(Map.of("username", username, "password", password))
                    .post(url("/api/auth/login"));
            if (response.statusCode() < 500) {
                break;
            }
            pause(3000);
        }
        String token = response.cookie("token");
        if (token == null) {
            throw new AssertionError("Đăng nhập thất bại, status " + response.statusCode());
        }
        return token;
    }

    /** Giá trị một field trong body, hoặc "không có" nếu body rỗng hay không có field đó. */
    public static String field(Response response, String path) {
        try {
            return Json.asText(Json.read(Json.parse(response.asString()), path));
        } catch (RuntimeException e) {
            return "không có";
        }
    }

    /** Dạng "400 - Bad Request", để so với cột status và error trong bảng. */
    public static String statusAndError(Response response) {
        return response.statusCode() + " - " + field(response, "$.error");
    }

    public static String url(String path) {
        return Variables.resolve("${:baseUrl}") + path;
    }

    public static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static void delete(String bookingId, String token) {
        int status = request().cookie("token", token).delete(url("/api/booking/" + bookingId)).statusCode();
        if (status / 100 != 2) {
            throw new AssertionError("Không xóa được booking " + bookingId + ", status " + status);
        }
    }

    private static RequestSpecification request() {
        return RestAssured.given();
    }
}
