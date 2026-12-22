package com.dogununkizlari;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Harici kutuphane gerektirmeyen hafif RFC-8259 JSON cozumleyici ve kacis yardimcisi.
 * Java 11 ve uzeri ile uyumludur.
 */
public final class SimpleJson {
    private final String text;
    private int pos;

    private SimpleJson(String text) {
        this.text = text;
        this.pos = 0;
    }

    public static Object parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("JSON metni null olamaz.");
        }
        SimpleJson parser = new SimpleJson(text);
        parser.skipWhitespace();
        Object value = parser.readValue();
        parser.skipWhitespace();
        if (parser.pos < parser.text.length()) {
            throw new IllegalArgumentException("JSON sonunda beklenmeyen karakter: konum " + parser.pos);
        }
        return value;
    }

    public static String quote(String s) {
        if (s == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder(s.length() + 2);
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                case '<':
                    // HTML icinde </script> kirilmasini onler.
                    sb.append("\\u003c");
                    break;
                case '\u2028':
                    sb.append("\\u2028");
                    break;
                case '\u2029':
                    sb.append("\\u2029");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        sb.append('"');
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> asMap(Object value) {
        if (value instanceof Map) {
            return (Map<String, Object>) value;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public static List<Object> asList(Object value) {
        if (value instanceof List) {
            return (List<Object>) value;
        }
        return null;
    }

    public static String asString(Object value) {
        if (value == null) {
            return null;
        }
        return String.valueOf(value);
    }

    public static int asInt(Object value, int defaultValue) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return (int) Math.round(Double.parseDouble(((String) value).trim()));
            } catch (NumberFormatException ignored) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    public static Integer asIntegerOrNull(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            String trimmed = ((String) value).trim();
            if (trimmed.isEmpty()) {
                return null;
            }
            try {
                return (int) Math.round(Double.parseDouble(trimmed));
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    public static double asDouble(Object value, double defaultValue) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        if (value instanceof String) {
            try {
                return Double.parseDouble(((String) value).trim());
            } catch (NumberFormatException ignored) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    public static boolean asBoolean(Object value, boolean defaultValue) {
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof String) {
            String s = ((String) value).trim().toLowerCase();
            if ("true".equals(s) || "1".equals(s)) {
                return true;
            }
            if ("false".equals(s) || "0".equals(s)) {
                return false;
            }
        }
        return defaultValue;
    }

    private Object readValue() {
        skipWhitespace();
        if (pos >= text.length()) {
            throw error("Beklenmeyen dosya sonu");
        }
        char c = text.charAt(pos);
        switch (c) {
            case '{':
                return readObject();
            case '[':
                return readArray();
            case '"':
                return readString();
            case 't':
                expect("true");
                return Boolean.TRUE;
            case 'f':
                expect("false");
                return Boolean.FALSE;
            case 'n':
                expect("null");
                return null;
            default:
                if (c == '-' || (c >= '0' && c <= '9')) {
                    return readNumber();
                }
                throw error("Gecersiz JSON karakteri: '" + c + "'");
        }
    }

    private Map<String, Object> readObject() {
        expectChar('{');
        Map<String, Object> map = new LinkedHashMap<>();
        skipWhitespace();
        if (peek('}')) {
            pos++;
            return map;
        }
        while (true) {
            skipWhitespace();
            if (!peek('"')) {
                throw error("Nesne anahtari cift tirnak ile baslamali");
            }
            String key = readString();
            skipWhitespace();
            expectChar(':');
            skipWhitespace();
            Object value = readValue();
            map.put(key, value);
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return map;
            }
            expectChar(',');
        }
    }

    private List<Object> readArray() {
        expectChar('[');
        List<Object> list = new ArrayList<>();
        skipWhitespace();
        if (peek(']')) {
            pos++;
            return list;
        }
        while (true) {
            skipWhitespace();
            list.add(readValue());
            skipWhitespace();
            if (peek(']')) {
                pos++;
                return list;
            }
            expectChar(',');
        }
    }

    private String readString() {
        expectChar('"');
        StringBuilder sb = new StringBuilder();
        while (pos < text.length()) {
            char c = text.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\') {
                if (pos >= text.length()) {
                    throw error("Tamamlanmamis kacis dizisi");
                }
                char esc = text.charAt(pos++);
                switch (esc) {
                    case '"':
                        sb.append('"');
                        break;
                    case '\\':
                        sb.append('\\');
                        break;
                    case '/':
                        sb.append('/');
                        break;
                    case 'b':
                        sb.append('\b');
                        break;
                    case 'f':
                        sb.append('\f');
                        break;
                    case 'n':
                        sb.append('\n');
                        break;
                    case 'r':
                        sb.append('\r');
                        break;
                    case 't':
                        sb.append('\t');
                        break;
                    case 'u':
                        if (pos + 4 > text.length()) {
                            throw error("Gecersiz unicode kacis dizisi");
                        }
                        String hex = text.substring(pos, pos + 4);
                        pos += 4;
                        try {
                            sb.append((char) Integer.parseInt(hex, 16));
                        } catch (NumberFormatException e) {
                            throw error("Gecersiz unicode hex: " + hex);
                        }
                        break;
                    default:
                        throw error("Bilinmeyen kacis karakteri: \\" + esc);
                }
            } else if (c < 0x20) {
                throw error("String icinde kacirilmamis kontrol karakteri");
            } else {
                sb.append(c);
            }
        }
        throw error("Kapatilmamis string");
    }

    private Number readNumber() {
        int start = pos;
        if (peek('-')) {
            pos++;
        }
        if (pos >= text.length()) {
            throw error("Gecersiz sayi");
        }
        if (peek('0')) {
            pos++;
        } else if (isDigit(text.charAt(pos))) {
            while (pos < text.length() && isDigit(text.charAt(pos))) {
                pos++;
            }
        } else {
            throw error("Gecersiz sayi");
        }

        boolean isFloat = false;
        if (peek('.')) {
            isFloat = true;
            pos++;
            if (pos >= text.length() || !isDigit(text.charAt(pos))) {
                throw error("Ondalik noktadan sonra rakam bekleniyor");
            }
            while (pos < text.length() && isDigit(text.charAt(pos))) {
                pos++;
            }
        }
        if (peek('e') || peek('E')) {
            isFloat = true;
            pos++;
            if (peek('+') || peek('-')) {
                pos++;
            }
            if (pos >= text.length() || !isDigit(text.charAt(pos))) {
                throw error("Us degerinde rakam bekleniyor");
            }
            while (pos < text.length() && isDigit(text.charAt(pos))) {
                pos++;
            }
        }

        String num = text.substring(start, pos);
        if (isFloat) {
            return Double.parseDouble(num);
        }
        try {
            return Long.parseLong(num);
        } catch (NumberFormatException e) {
            return Double.parseDouble(num);
        }
    }

    private void skipWhitespace() {
        while (pos < text.length()) {
            char c = text.charAt(pos);
            if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                pos++;
            } else {
                break;
            }
        }
    }

    private boolean peek(char expected) {
        return pos < text.length() && text.charAt(pos) == expected;
    }

    private void expectChar(char expected) {
        if (pos >= text.length() || text.charAt(pos) != expected) {
            throw error("'" + expected + "' bekleniyordu");
        }
        pos++;
    }

    private void expect(String literal) {
        if (!text.startsWith(literal, pos)) {
            throw error("'" + literal + "' bekleniyordu");
        }
        pos += literal.length();
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException(message + " (konum: " + pos + ")");
    }
}
