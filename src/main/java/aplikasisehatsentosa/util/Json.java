package aplikasisehatsentosa.util;

import aplikasisehatsentosa.controller.ObatController;
import aplikasisehatsentosa.model.Obat;
import aplikasisehatsentosa.model.Pasien;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class Json {
    public static String stringify(Object o) {
        if (o == null) return "null";
        if (o instanceof String s) return "\"" + escape(s) + "\"";
        if (o instanceof Number || o instanceof Boolean) return o.toString();
        if (o instanceof LocalDate d) return "\"" + d.toString() + "\"";
        if (o instanceof LocalDateTime dt) return "\"" + dt.toString() + "\"";
        if (o instanceof Map<?, ?> map) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (var e : map.entrySet()) {
                if (!first) sb.append(",");
                first = false;
                sb.append(stringify(String.valueOf(e.getKey()))).append(":").append(stringify(e.getValue()));
            }
            sb.append("}");
            return sb.toString();
        }
        if (o instanceof Iterable<?> it) {
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (Object el : it) {
                if (!first) sb.append(",");
                first = false;
                sb.append(stringify(el));
            }
            sb.append("]");
            return sb.toString();
        }
        if (o instanceof Obat obat) return stringify(obat.toMap());
        if (o instanceof Pasien pasien) return stringify(pasien.toMap());
        if (o instanceof ObatController.PageResult<?> pageResult) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("rows", pageResult.rows);
            map.put("total", pageResult.total);
            return stringify(map);
        }
        return "\"" + escape(String.valueOf(o)) + "\"";
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static Map<String, String> parseFlatObject(String json) {
        Map<String, String> out = new HashMap<>();
        if (json == null) return out;
        json = json.trim();
        if (!(json.startsWith("{") && json.endsWith("}"))) return out;
        json = json.substring(1, json.length() - 1).trim();
        if (json.isEmpty()) return out;

        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inStr = false;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) inStr = !inStr;
            if (c == ',' && !inStr) {
                parts.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        parts.add(cur.toString());

        for (String p : parts) {
            int idx = p.indexOf(':');
            if (idx < 0) continue;
            String k = stripQuotes(p.substring(0, idx).trim());
            String v = stripQuotes(p.substring(idx + 1).trim());
            out.put(k, v);
        }
        return out;
    }

    private static String stripQuotes(String s) {
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1)
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\")
                    .replace("\\n", "\n")
                    .replace("\\r", "\r")
                    .replace("\\t", "\t");
        }
        return s;
    }

    public static Obat parseObat(String json) {
        Map<String, String> map = parseFlatObject(json);
        Obat obat = new Obat();
        obat.id = map.containsKey("id") ? Long.parseLong(map.get("id")) : 0;
        obat.name = map.get("name");
        obat.unit = map.get("unit");
        obat.price = map.containsKey("price") ? new BigDecimal(map.get("price")) : null;
        obat.stock = map.containsKey("stock") ? Integer.parseInt(map.get("stock")) : 0;
        obat.minStock = map.containsKey("minStock") ? Integer.parseInt(map.get("minStock")) : 0;
        obat.expiryDate = map.containsKey("expiryDate") ? LocalDate.parse(map.get("expiryDate")) : null;
        obat.status = map.get("status");
        obat.createdAt = map.containsKey("createdAt") ? LocalDateTime.parse(map.get("createdAt")) : null;
        return obat;
    }

    public static Pasien parsePasien(String json) {
        Map<String, String> map = parseFlatObject(json);
        Pasien pasien = new Pasien();
        pasien.id = map.containsKey("id") ? Long.parseLong(map.get("id")) : 0;
        pasien.fullName = map.get("fullName");
        pasien.phone = map.get("phone");
        pasien.address = map.get("address");
        pasien.createdAt = map.containsKey("createdAt") ? LocalDateTime.parse(map.get("createdAt")) : null;
        return pasien;
    }

    public static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }
}
