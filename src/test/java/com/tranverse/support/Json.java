package com.tranverse.support;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.spi.json.JacksonJsonNodeJsonProvider;
import com.jayway.jsonpath.spi.mapper.JacksonMappingProvider;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Đọc, dựng và ghi JSON theo JSONPath. */
public final class Json {
    static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    private static final Configuration CONFIG = Configuration.builder()
            .jsonProvider(new JacksonJsonNodeJsonProvider(MAPPER))
            .mappingProvider(new JacksonMappingProvider(MAPPER))
            .build();
    private static final Pattern TOKEN = Pattern.compile("\\.([^.\\[\\]]+)|\\[(\\d+)]");

    private Json() {
    }

    public static JsonNode parse(String text) {
        try {
            JsonNode node = MAPPER.readTree(text);
            if (node == null || node.isMissingNode()) {
                throw new IllegalArgumentException("Nội dung rỗng, không phải JSON");
            }
            return node;
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Không phải JSON hợp lệ: " + text, e);
        }
    }

    public static JsonNode readFile(String path) {
        try {
            return parse(Files.readString(Path.of(path)));
        } catch (IOException e) {
            throw new UncheckedIOException("Không đọc được file " + path, e);
        }
    }

    /** Ném PathNotFoundException nếu path không tồn tại. */
    public static JsonNode read(JsonNode root, String path) {
        return JsonPath.using(CONFIG).parse(root).read(path);
    }

    public static String asText(JsonNode node) {
        return node.isTextual() ? node.textValue() : node.toString();
    }

    /** Đổi giá trị trong bảng sang JSON theo cột type. */
    public static JsonNode typed(String type, String value) {
        JsonNode node = switch (type) {
            case "string" -> MAPPER.getNodeFactory().textNode(value);
            case "number" -> MAPPER.getNodeFactory().numberNode(new BigDecimal(value));
            case "null" -> MAPPER.nullNode();
            case "bool", "array", "object" -> parse(value);
            default -> throw new IllegalArgumentException("Type không hỗ trợ: \"" + type
                    + "\" (dùng string, number, bool, array, object, null)");
        };
        if (!type.equals(typeOf(node))) {
            throw new IllegalArgumentException("Giá trị " + value + " không phải kiểu " + type);
        }
        return node;
    }

    static String typeOf(JsonNode node) {
        return switch (node.getNodeType()) {
            case STRING -> "string";
            case NUMBER -> "number";
            case BOOLEAN -> "bool";
            case ARRAY -> "array";
            case OBJECT -> "object";
            default -> "null";
        };
    }

    /** Gán giá trị vào path dạng $.a.b[0].c, tự tạo object/array còn thiếu. */
    public static JsonNode set(JsonNode root, String path, JsonNode value) {
        List<Object> keys = keys(path);
        if (keys.isEmpty()) {
            return value;
        }
        JsonNode result = root != null ? root : container(keys.get(0));
        JsonNode current = result;
        for (int i = 0; i < keys.size(); i++) {
            Object key = keys.get(i);
            boolean last = i == keys.size() - 1;
            JsonNode child = child(current, key);
            if (last) {
                child = value;
            } else if (child == null || child.isNull()) {
                child = container(keys.get(i + 1));
            }
            put(current, key, child, path);
            current = child;
        }
        return result;
    }

    private static List<Object> keys(String path) {
        if (!path.startsWith("$")) {
            throw new IllegalArgumentException("Path phải bắt đầu bằng $: " + path);
        }
        List<Object> keys = new ArrayList<>();
        Matcher matcher = TOKEN.matcher(path);
        int end = 1;
        while (matcher.find() && matcher.start() == end) {
            keys.add(matcher.group(1) != null ? matcher.group(1) : Integer.valueOf(matcher.group(2)));
            end = matcher.end();
        }
        if (end != path.length()) {
            throw new IllegalArgumentException("Path không hợp lệ: " + path);
        }
        return keys;
    }

    private static JsonNode container(Object key) {
        return key instanceof Integer ? MAPPER.createArrayNode() : MAPPER.createObjectNode();
    }

    private static JsonNode child(JsonNode parent, Object key) {
        return key instanceof Integer index ? parent.get(index) : parent.get((String) key);
    }

    private static void put(JsonNode parent, Object key, JsonNode value, String path) {
        if (key instanceof Integer index && parent instanceof ArrayNode array) {
            while (array.size() <= index) {
                array.addNull();
            }
            array.set(index, value);
        } else if (key instanceof String name && parent instanceof ObjectNode object) {
            object.set(name, value);
        } else {
            throw new IllegalArgumentException("Path " + path + " mâu thuẫn với các dòng phía trên trong bảng");
        }
    }
}
