package com.tranverse.support;

import com.thoughtworks.gauge.Gauge;

import java.util.ArrayList;
import java.util.List;

/** Kết quả của các dòng trong một bảng dữ liệu. Chạy hết các dòng rồi mới báo lỗi. */
public final class RowResults {
    private final List<String> failures = new ArrayList<>();

    /** Ghi một dòng vào report, đạt khi expected bằng actual. */
    public void add(String data, String expected, String actual) {
        add(data, expected, actual, expected.equals(actual));
    }

    public void add(String data, String expected, String actual, boolean passed) {
        String result = """

                Data:     %s
                Expected: %s
                Actual:   %s
                Result:   %s
                """.formatted(data, expected, actual, passed ? "PASS" : "FAIL");
        Gauge.writeMessage("%s", result);
        if (!passed) {
            failures.add(result);
        }
    }

    public void assertAll() {
        if (!failures.isEmpty()) {
            throw new AssertionError(String.join("", failures));
        }
    }
}
