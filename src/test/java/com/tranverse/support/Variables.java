package com.tranverse.support;

import com.thoughtworks.gauge.datastore.ScenarioDataStore;
import com.thoughtworks.gauge.datastore.SpecDataStore;
import com.thoughtworks.gauge.datastore.SuiteDataStore;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Biến trong spec: :SC_ sống trong scenario, :SP_ trong spec, :ST_ trong cả suite.
 * Tên không có tiền tố (vd :baseUrl) đọc từ env/*.properties.
 */
public final class Variables {
    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{(:\\w+)}");
    private static final Pattern BARE = Pattern.compile(":(SC|SP|ST)_\\w+");

    private Variables() {
    }

    public static void save(String name, Object value) {
        if (!BARE.matcher(name).matches()) {
            throw new IllegalArgumentException("Tên biến phải bắt đầu bằng :SC_, :SP_ hoặc :ST_, đang là: " + name);
        }
        switch (name.substring(1, 3)) {
            case "SC" -> ScenarioDataStore.put(name, value);
            case "SP" -> SpecDataStore.put(name, value);
            default -> SuiteDataStore.put(name, value);
        }
    }

    /** Thay mọi ${:bien} trong text; text chỉ gồm một biến :SC_/:SP_/:ST_ cũng được thay. */
    public static String resolve(String text) {
        if (text == null) {
            return null;
        }
        if (BARE.matcher(text).matches()) {
            return get(text);
        }
        return PLACEHOLDER.matcher(text).replaceAll(m -> Matcher.quoteReplacement(get(m.group(1))));
    }

    private static String get(String name) {
        Object value;
        if (name.startsWith(":SC_")) {
            value = ScenarioDataStore.get(name);
        } else if (name.startsWith(":SP_")) {
            value = SpecDataStore.get(name);
        } else if (name.startsWith(":ST_")) {
            value = SuiteDataStore.get(name);
        } else {
            value = System.getenv(name.substring(1));
        }
        if (value == null) {
            throw new IllegalStateException("Biến " + name + " chưa có giá trị");
        }
        return value.toString();
    }
}
