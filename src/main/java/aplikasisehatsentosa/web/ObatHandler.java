package aplikasisehatsentosa.web;

import aplikasisehatsentosa.controller.ObatController;
import aplikasisehatsentosa.model.Obat;
import aplikasisehatsentosa.util.HttpUtil;
import aplikasisehatsentosa.util.Json;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class ObatHandler implements HttpHandler {
    private final ObatController controller;

    public ObatHandler(ObatController controller) {
        this.controller = controller;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
                HttpUtil.addCors(ex.getResponseHeaders());
                ex.sendResponseHeaders(204, -1);
                return;
            }
            String method = ex.getRequestMethod();
            String path = ex.getRequestURI().getPath(); // /obat, /obat/{id}, /obat/{id}/adjust
            String[] parts = path.split("/");

            if (parts.length == 2) {
                switch (method) {
                    case "GET"  -> handleList(ex);
                    case "POST" -> handleCreate(ex);
                    default     -> ex.sendResponseHeaders(405, -1);
                }
                return;
            }

            if (parts.length == 3) {
                Long id = HttpUtil.parseLong(parts[2]);
                if (id == null) {
                    HttpUtil.sendJson(ex, 400, Map.of("error", "BAD_REQUEST", "message", "ID tidak valid"));
                    return;
                }
                switch (method) {
                    case "GET"    -> handleGet(ex, id);
                    case "PUT"    -> handleUpdate(ex, id);
                    case "DELETE" -> handleDelete(ex, id);
                    default       -> ex.sendResponseHeaders(405, -1);
                }
                return;
            }

            if (parts.length == 4 && "adjust".equalsIgnoreCase(parts[3])) {
                if (!"POST".equals(method)) {
                    ex.sendResponseHeaders(405, -1);
                    return;
                }
                Long id = HttpUtil.parseLong(parts[2]);
                if (id == null) {
                    HttpUtil.sendJson(ex, 400, Map.of("error", "BAD_REQUEST", "message", "ID tidak valid"));
                    return;
                }
                handleAdjust(ex, id);
                return;
            }

            ex.sendResponseHeaders(404, -1);

        } catch (IllegalArgumentException iae) {
            HttpUtil.sendJson(ex, 400, Map.of("error", "BAD_REQUEST", "message", iae.getMessage()));
        } catch (SQLException sqle) {
            sqle.printStackTrace();
            HttpUtil.sendJson(ex, 500, Map.of("error", "SQL_ERROR", "message", sqle.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendJson(ex, 500, Map.of("error", "INTERNAL_ERROR", "message", "Terjadi kesalahan server"));
        } finally {
            ex.close();
        }
    }

    private void handleList(HttpExchange ex) throws Exception {
        var q = HttpUtil.query(ex.getRequestURI());
        String search = Optional.ofNullable(q.get("q")).orElse("").trim();
        String unit = Optional.ofNullable(q.get("unit")).orElse("");
        int page = HttpUtil.parseInt(q.get("page"), 0);
        int size = Math.max(1, HttpUtil.parseInt(q.get("size"), 10));

        ObatController.PageResult<Obat> pr = controller.search(search, unit, page, size);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Obat it : pr.rows) rows.add(it.toMap());

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("content", rows);
        resp.put("page", page);
        resp.put("size", size);
        resp.put("totalElements", pr.total);
        resp.put("totalPages", (int) Math.ceil(pr.total / (double) size));
        HttpUtil.sendJson(ex, 200, resp);
    }

    private void handleCreate(HttpExchange ex) throws Exception {
        var data = Json.parseFlatObject(HttpUtil.body(ex));
        String err = validateObatInput(data.get("name"), data.get("unit"), data.get("price"),
                data.get("stock"), data.get("minStock"), data.get("expiryDate"), data.get("status"));
        if (err != null) {
            HttpUtil.sendJson(ex, 400, Map.of("error", "VALIDATION", "message", err));
            return;
        }
        if (controller.existsName(data.get("name"), null)) {
            HttpUtil.sendJson(ex, 400, Map.of("error", "BAD_REQUEST", "message", "Nama obat sudah digunakan"));
            return;
        }

        Obat obat = new Obat();
        obat.name = data.get("name").trim();
        obat.unit = data.get("unit").trim();
        obat.price = HttpUtil.parseBigDecimal(data.get("price"));
        obat.stock = Integer.parseInt(data.get("stock"));
        obat.minStock = Integer.parseInt(data.get("minStock"));
        obat.expiryDate = HttpUtil.parseLocalDate(data.get("expiryDate"));
        obat.status = data.get("status").trim();

        obat = controller.insert(obat);
        HttpUtil.sendJson(ex, 201, obat.toMap());
    }

    private void handleGet(HttpExchange ex, long id) throws Exception {
        Obat obat = controller.findById(id);
        if (obat == null) {
            HttpUtil.sendJson(ex, 404, Map.of("error", "NOT_FOUND", "message", "Obat tidak ditemukan"));
            return;
        }
        HttpUtil.sendJson(ex, 200, obat.toMap());
    }

    private void handleUpdate(HttpExchange ex, long id) throws Exception {
        Obat existing = controller.findById(id);
        if (existing == null) {
            HttpUtil.sendJson(ex, 404, Map.of("error", "NOT_FOUND", "message", "Obat tidak ditemukan"));
            return;
        }

        var data = Json.parseFlatObject(HttpUtil.body(ex));
        String err = validateObatInput(data.get("name"), data.get("unit"), data.get("price"),
                data.get("stock"), data.get("minStock"), data.get("expiryDate"), data.get("status"));
        if (err != null) {
            HttpUtil.sendJson(ex, 400, Map.of("error", "VALIDATION", "message", err));
            return;
        }
        if (controller.existsName(data.get("name"), id)) {
            HttpUtil.sendJson(ex, 400, Map.of("error", "BAD_REQUEST", "message", "Nama obat sudah digunakan"));
            return;
        }

        Obat newVal = new Obat();
        newVal.name = data.get("name").trim();
        newVal.unit = data.get("unit").trim();
        newVal.price = HttpUtil.parseBigDecimal(data.get("price"));
        newVal.stock = Integer.parseInt(data.get("stock"));
        newVal.minStock = Integer.parseInt(data.get("minStock"));
        newVal.expiryDate = HttpUtil.parseLocalDate(data.get("expiryDate"));
        newVal.status = data.get("status").trim();

        Obat updated = controller.update(id, newVal);
        if (updated == null) {
            HttpUtil.sendJson(ex, 404, Map.of("error", "NOT_FOUND", "message", "Obat tidak ditemukan"));
            return;
        }
        HttpUtil.sendJson(ex, 200, updated.toMap());
    }

    private void handleDelete(HttpExchange ex, long id) throws Exception {
        boolean ok = controller.delete(id);
        if (!ok) {
            HttpUtil.sendJson(ex, 404, Map.of("error", "NOT_FOUND", "message", "Obat tidak ditemukan"));
            return;
        }
        HttpUtil.sendJson(ex, 200, Map.of("status", "DELETED"));
    }

    private void handleAdjust(HttpExchange ex, long id) throws Exception {
        Obat existing = controller.findById(id);
        if (existing == null) {
            HttpUtil.sendJson(ex, 404, Map.of("error", "NOT_FOUND", "message", "Obat tidak ditemukan"));
            return;
        }

        var data = Json.parseFlatObject(HttpUtil.body(ex));
        String deltaStr = data.get("delta");
        if (HttpUtil.isBlank(deltaStr)) {
            HttpUtil.sendJson(ex, 400, Map.of("error", "VALIDATION", "message", "delta wajib diisi"));
            return;
        }

        int delta;
        try {
            delta = Integer.parseInt(deltaStr);
        } catch (Exception e) {
            HttpUtil.sendJson(ex, 400, Map.of("error", "VALIDATION", "message", "delta harus integer"));
            return;
        }

        try {
            Obat adjusted = controller.adjust(id, delta);
            if (adjusted == null) {
                HttpUtil.sendJson(ex, 404, Map.of("error", "NOT_FOUND", "message", "Obat tidak ditemukan"));
                return;
            }
            HttpUtil.sendJson(ex, 200, adjusted.toMap());
        } catch (IllegalArgumentException iae) {
            HttpUtil.sendJson(ex, 400, Map.of("error", "BAD_REQUEST", "message", iae.getMessage()));
        }
    }

    private String validateObatInput(String name, String unit, String price, String stock, String minStock,
                                     String expiryDate, String status) {
        if (HttpUtil.isBlank(name)) return "name tidak boleh kosong";
        if (HttpUtil.isBlank(unit)) return "unit tidak boleh kosong";
        if (HttpUtil.isBlank(price)) return "price tidak boleh kosong";
        try {
            BigDecimal p = new BigDecimal(price);
            if (p.signum() < 0) return "price harus >= 0";
        } catch (Exception e) {
            return "price harus numerik";
        }
        if (HttpUtil.isBlank(stock)) return "stock tidak boleh kosong";
        try {
            int s = Integer.parseInt(stock);
            if (s < 0) return "stock harus >= 0";
        } catch (Exception e) {
            return "stock harus integer >= 0";
        }
        if (HttpUtil.isBlank(minStock)) return "minStock tidak boleh kosong";
        try {
            int ms = Integer.parseInt(minStock);
            if (ms < 0) return "minStock harus >= 0";
        } catch (Exception e) {
            return "minStock harus integer >= 0";
        }
        if (HttpUtil.isBlank(expiryDate)) return "expiryDate tidak boleh kosong";
        try {
            LocalDate.parse(expiryDate);
        } catch (Exception e) {
            return "expiryDate harus dalam format YYYY-MM-DD";
        }
        if (HttpUtil.isBlank(status)) return "status tidak boleh kosong";
        return null;
    }
}
