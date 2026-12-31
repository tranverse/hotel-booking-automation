package com.tranverse.steps;

import com.fasterxml.jackson.databind.JsonNode;
import com.jayway.jsonpath.PathNotFoundException;
import com.thoughtworks.gauge.Gauge;
import com.thoughtworks.gauge.Step;
import com.thoughtworks.gauge.Table;
import com.thoughtworks.gauge.TableRow;
import com.thoughtworks.gauge.datastore.ScenarioDataStore;
import com.tranverse.support.BodyCheck;
import com.tranverse.support.Json;
import com.tranverse.support.Variables;
import io.restassured.RestAssured;
import io.restassured.builder.MultiPartSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RedirectConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Bộ step gọi và kiểm tra API, dùng chung cho mọi spec. */
public class ApiStep {
    private static final String REQUEST = "api.request";
    private static final String RESPONSE = "api.response";
    private static final int DEFAULT_TIMEOUT_SECONDS = 30;

    // ① Khởi tạo

    @Step("khởi tạo request")
    public void initRequest() {
        ScenarioDataStore.put(REQUEST, RestAssured.given()
                .config(timeout(RestAssuredConfig.config(), DEFAULT_TIMEOUT_SECONDS)));
    }

    // ② Cấu hình

    @Step("với header <key> bằng <value>")
    public void withHeader(String key, String value) {
        request().header(Variables.resolve(key), Variables.resolve(value));
    }

    @Step("với headers <table>")
    public void withHeaders(Table table) {
        nameValues(table).forEach((name, value) -> request().header(name, value));
    }

    /** API nhận token qua Cookie. */
    @Step("với token <token>")
    public void withToken(String token) {
        request().cookie("token", Variables.resolve(token));
    }

    @Step("với query params <table>")
    public void withQueryParams(Table table) {
        nameValues(table).forEach((name, value) -> request().queryParam(name, value));
    }

    @Step("với json body <table>")
    public void withJsonBody(Table table) {
        setJsonBody(null, table);
    }

    /** File là đường dẫn tính từ thư mục project, chứa body đầy đủ. Bảng chỉ ghi các giá trị cần thay. */
    @Step("với json body từ file <file>, thay các giá trị sau <table>")
    public void withJsonBodyFromFile(String file, Table table) {
        setJsonBody(Json.readFile(file), table);
    }

    private void setJsonBody(JsonNode body, Table table) {
        requireColumns(table, "path", "type", "value");
        for (TableRow row : table.getTableRows()) {
            body = Json.set(body, cell(row, "path"), Json.typed(cell(row, "type"), cell(row, "value")));
        }
        request().contentType("application/json; charset=UTF-8").body(String.valueOf(body));
    }

    /** type = file: value là đường dẫn file tính từ thư mục project; còn lại gửi dạng text. */
    @Step("với form data <table>")
    public void withFormData(Table table) {
        requireColumns(table, "name", "type", "value");
        for (TableRow row : table.getTableRows()) {
            String name = cell(row, "name");
            String value = cell(row, "value");
            if (cell(row, "type").equals("file")) {
                File file = new File(value);
                if (!file.isFile()) {
                    throw new IllegalArgumentException("Không tìm thấy file: " + file.getAbsolutePath());
                }
                request().multiPart(name, file);
            } else {
                request().multiPart(new MultiPartSpecBuilder(value).controlName(name)
                        .charset(StandardCharsets.UTF_8).build());
            }
        }
    }

    @Step("với cấu hình request <table>")
    public void withConfig(Table table) {
        for (Map.Entry<String, String> entry : nameValues(table).entrySet()) {
            RestAssuredConfig config = ((io.restassured.specification.FilterableRequestSpecification) request())
                    .getConfig();
            request().config(switch (entry.getKey()) {
                case "timeout" -> timeout(config, Integer.parseInt(entry.getValue()));
                case "followRedirects" -> config.redirect(RedirectConfig.redirectConfig()
                        .followRedirects(Boolean.parseBoolean(entry.getValue())));
                default -> throw new IllegalArgumentException("Cấu hình không hỗ trợ: " + entry.getKey()
                        + " (dùng timeout, followRedirects)");
            });
        }
    }

    // ③ Gửi

    @Step("gửi request <method> đến <url>")
    public void send(String method, String url) {
        send(method, url, Map.of());
    }

    /** URL chứa {ten}, bảng |name|value| điền giá trị cho từng tên. */
    @Step("gửi request <method> đến <url> với path params <table>")
    public void sendWithPathParams(String method, String url, Table table) {
        send(method, url, nameValues(table));
    }

    private void send(String method, String url, Map<String, String> pathParams) {
        String target = Variables.resolve(url);
        if (target.startsWith("/")) {
            target = Variables.resolve("${:baseUrl}") + target;
        }
        RequestSpecification request = request();
        // Request dùng một lần: step sau bắt đầu request mới, không dính header/body cũ
        ScenarioDataStore.remove(REQUEST);
        ScenarioDataStore.remove(RESPONSE);
        Gauge.writeMessage("%s", method + " " + target + (pathParams.isEmpty() ? "" : " " + pathParams));
        Response response = request.pathParams(pathParams).request(method, target);
        ScenarioDataStore.put(RESPONSE, response);
        Gauge.writeMessage("%s", "→ " + response.statusCode() + " " + maskSecrets(bodyOf(response)));
    }

    // ④ Lưu

    @Step("lưu giá trị <value> vào <variable>")
    public void saveValue(String value, String variable) {
        Variables.save(variable, Variables.resolve(value));
    }

    @Step("lưu giá trị body <json path> vào <variable>")
    public void saveBodyValue(String path, String variable) {
        String jsonPath = Variables.resolve(path);
        try {
            Variables.save(variable, Json.asText(Json.read(jsonBody(), jsonPath)));
        } catch (PathNotFoundException e) {
            throw new AssertionError("Không lưu được " + variable + ": " + jsonPath + " không tồn tại trong response");
        }
    }

    @Step("lưu toàn bộ body vào <variable>")
    public void saveWholeBody(String variable) {
        Variables.save(variable, bodyOf(response()));
    }

    @Step("lưu giá trị body vào biến theo bảng sau <table>")
    public void saveBodyValues(Table table) {
        requireColumns(table, "variable", "path");
        for (TableRow row : table.getTableRows()) {
            saveBodyValue(row.getCell("path"), row.getCell("variable"));
        }
    }

    // ⑤ Kiểm tra

    @Step("kiểm tra status bằng <value>")
    public void checkStatus(String expected) {
        int actual = response().statusCode();
        if (actual != Integer.parseInt(Variables.resolve(expected))) {
            throw new AssertionError("Expected " + expected + ", actual " + actual
                    + ". Body: " + maskSecrets(bodyOf(response())));
        }
    }

    @Step("kiểm tra header <key> chứa <value>")
    public void checkHeaderContains(String key, String value) {
        String actual = response().header(key);
        String expected = Variables.resolve(value);
        if (actual == null || !actual.contains(expected)) {
            throw new AssertionError("Header " + key + " mong đợi chứa \"" + expected + "\", thực tế là "
                    + (actual == null ? "không có header này" : "\"" + actual + "\""));
        }
    }

    @Step("kiểm tra body response thỏa các điều kiện trong bảng <table>")
    public void checkBodyAll(Table table) {
        List<String> errors = bodyErrors(table);
        if (!errors.isEmpty()) {
            throw new AssertionError("Body sai " + errors.size() + "/" + table.getTableRows().size()
                    + " điều kiện:\n" + String.join("\n", errors));
        }
    }

    @Step("kiểm tra body response thỏa một trong các điều kiện trong bảng <table>")
    public void checkBodyAny(Table table) {
        List<String> errors = bodyErrors(table);
        if (errors.size() == table.getTableRows().size()) {
            throw new AssertionError("Body không thỏa điều kiện nào:\n" + String.join("\n", errors));
        }
    }

    // Debug

    @Step("in ra <message>")
    public void print(String message) {
        String text = Variables.resolve(message);
        System.out.print(text);
        Gauge.writeMessage("%s", text);
    }

    private static List<String> bodyErrors(Table table) {
        requireColumns(table, "path", "type", "expression");
        JsonNode body = jsonBody();
        List<String> errors = new ArrayList<>();
        for (TableRow row : table.getTableRows()) {
            String error = BodyCheck.check(body, cell(row, "path"), cell(row, "type"), cell(row, "expression"));
            if (error != null) {
                errors.add(error);
            }
        }
        return errors;
    }

    private RequestSpecification request() {
        if (ScenarioDataStore.get(REQUEST) == null) {
            initRequest();
        }
        return (RequestSpecification) ScenarioDataStore.get(REQUEST);
    }

    private static Response response() {
        Response response = (Response) ScenarioDataStore.get(RESPONSE);
        if (response == null) {
            throw new IllegalStateException("Chưa có response: cần step \"gửi request\" trước");
        }
        return response;
    }

    private static JsonNode jsonBody() {
        return Json.parse(bodyOf(response()));
    }

    /** JSON không khai báo charset là UTF-8, nên tự decode thay vì theo mặc định của RestAssured. */
    private static String bodyOf(Response response) {
        return new String(response.asByteArray(), StandardCharsets.UTF_8);
    }

    private static RestAssuredConfig timeout(RestAssuredConfig config, int seconds) {
        HttpClientConfig http = config.getHttpClientConfig()
                .setParam("http.connection.timeout", seconds * 1000)
                .setParam("http.socket.timeout", seconds * 1000);
        return config.httpClient(http);
    }

    private static String maskSecrets(String body) {
        return body.replaceAll("(?i)(\"[^\"]*(?:token|password)[^\"]*\"\\s*:\\s*)\"[^\"]*\"", "$1\"***\"");
    }

    private static Map<String, String> nameValues(Table table) {
        requireColumns(table, "name", "value");
        Map<String, String> values = new LinkedHashMap<>();
        for (TableRow row : table.getTableRows()) {
            values.put(cell(row, "name"), cell(row, "value"));
        }
        return values;
    }

    private static String cell(TableRow row, String column) {
        return Variables.resolve(row.getCell(column).trim());
    }

    private static void requireColumns(Table table, String... columns) {
        if (!table.getColumnNames().containsAll(List.of(columns))) {
            throw new IllegalArgumentException("Bảng cần các cột " + List.of(columns)
                    + ", đang có " + table.getColumnNames());
        }
    }
}
