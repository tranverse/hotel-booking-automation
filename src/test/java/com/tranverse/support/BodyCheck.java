package com.tranverse.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.PathNotFoundException;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Kiểm tra một dòng |path|type|expression| của bảng điều kiện. */
public final class BodyCheck {
    private static final Pattern COMPARE = Pattern.compile("(>=|<=|==|!=|>|<)\\s*(.+)", Pattern.DOTALL);
    private static final Pattern SIZE = Pattern.compile("(length|keys)\\s*(>=|<=|==|!=|>|<)\\s*(\\d+)");
    private static final Pattern WORD = Pattern.compile("(not has|has|contains|matches|in)\\s*(.+)", Pattern.DOTALL);

    private BodyCheck() {
    }

    /** Trả về null nếu đạt, ngược lại là lý do không đạt. */
    public static String check(JsonNode body, String path, String type, String expression) {
        boolean definite = JsonPath.isPathDefinite(path);
        JsonNode actual;
        try {
            actual = Json.read(body, path);
        } catch (PathNotFoundException e) {
            actual = null;
        }
        // $.items[?(...)] không khớp phần tử nào: là danh sách rỗng khi đếm số phần tử, còn lại coi như không tồn tại
        boolean counted = type.equals("array") && expression.matches("empty|not empty|length.*");
        if (!definite && actual != null && actual.isEmpty() && !counted) {
            actual = null;
        }
        // $.items[*].status với type khác array: mọi phần tử đều phải đạt
        if (!definite && actual != null && !type.equals("array")) {
            for (JsonNode item : actual) {
                String error = checkOne(item, path, type, expression);
                if (error != null) {
                    return error;
                }
            }
            return null;
        }
        return checkOne(actual, path, type, expression);
    }

    private static String checkOne(JsonNode actual, String path, String type, String expression) {
        String prefix = path + ": ";
        if (expression.equals("not exist")) {
            return actual == null ? null : prefix + "mong đợi không tồn tại, thực tế là " + actual;
        }
        if (actual == null) {
            return prefix + "không tồn tại trong response (mong đợi " + expression + ")";
        }
        if (expression.equals("null")) {
            return actual.isNull() ? null : prefix + "mong đợi null, thực tế là " + actual;
        }
        if (expression.equals("exist") && actual.isNull()) {
            return null;
        }
        if (actual.isNull()) {
            return prefix + "mong đợi " + expression + ", thực tế là null";
        }
        if (!type.isEmpty() && !type.equals(Json.typeOf(actual))) {
            return prefix + "mong đợi kiểu " + type + ", thực tế là " + Json.typeOf(actual) + " " + actual;
        }
        if (expression.equals("exist") || expression.equals("not null")) {
            return null;
        }
        return matches(actual, expression) ? null : prefix + "mong đợi " + expression + ", thực tế là " + actual;
    }

    private static boolean matches(JsonNode actual, String expression) {
        switch (expression) {
            case "true", "false":
                return actual.isBoolean() && actual.booleanValue() == Boolean.parseBoolean(expression);
            case "empty":
                return size(actual, expression) == 0;
            case "not empty":
                return size(actual, expression) > 0;
            default:
        }
        Matcher size = SIZE.matcher(expression);
        if (size.matches()) {
            require(size.group(1).equals("keys") ? actual.isObject() : !actual.isObject(), actual, expression);
            return compare(Integer.compare(size(actual, expression), Integer.parseInt(size.group(3))), size.group(2));
        }
        Matcher compare = COMPARE.matcher(expression);
        if (compare.matches()) {
            JsonNode expected = Json.parse(compare.group(2));
            String operator = compare.group(1);
            if (actual.isNumber() && expected.isNumber()) {
                return compare(decimal(actual).compareTo(decimal(expected)), operator);
            }
            require(operator.equals("==") || operator.equals("!="), actual, expression);
            return actual.equals(expected) == operator.equals("==");
        }
        Matcher word = WORD.matcher(expression);
        if (!word.matches()) {
            throw new IllegalArgumentException("Biểu thức không hỗ trợ: " + expression);
        }
        String argument = word.group(2).trim();
        switch (word.group(1)) {
            case "has", "not has":
                require(actual.isObject(), actual, expression);
                return actual.has(Json.parse(argument).asText()) == word.group(1).equals("has");
            case "matches":
                require(actual.isTextual() && argument.length() >= 2 && argument.startsWith("/")
                        && argument.endsWith("/"), actual, expression);
                return Pattern.compile(argument.substring(1, argument.length() - 1))
                        .matcher(actual.textValue()).find();
            case "contains":
                require(actual.isTextual() || actual.isArray(), actual, expression);
                JsonNode part = Json.parse(argument);
                return actual.isTextual() ? actual.textValue().contains(part.asText()) : contains(actual, part);
            default:
                JsonNode options = Json.parse(argument);
                require(options.isArray(), actual, expression);
                return contains(options, actual);
        }
    }

    private static boolean contains(JsonNode array, JsonNode wanted) {
        for (JsonNode item : array) {
            boolean equal = item.isNumber() && wanted.isNumber()
                    ? decimal(item).compareTo(decimal(wanted)) == 0
                    : item.equals(wanted);
            if (equal) {
                return true;
            }
        }
        return false;
    }

    private static int size(JsonNode node, String expression) {
        require(node.isTextual() || node.isContainerNode(), node, expression);
        return node.isTextual() ? node.textValue().length() : node.size();
    }

    private static BigDecimal decimal(JsonNode node) {
        return node.decimalValue();
    }

    private static boolean compare(int result, String operator) {
        return switch (operator) {
            case ">" -> result > 0;
            case ">=" -> result >= 0;
            case "<" -> result < 0;
            case "<=" -> result <= 0;
            case "==" -> result == 0;
            default -> result != 0;
        };
    }

    private static void require(boolean ok, JsonNode actual, String expression) {
        if (!ok) {
            throw new IllegalArgumentException("Biểu thức \"" + expression + "\" không dùng được với giá trị " + actual);
        }
    }
}
