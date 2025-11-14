package app.inventory.web;

import app.inventory.dao.ItemDao;
import app.inventory.model.Item;
import app.inventory.util.HttpUtil;
import app.inventory.util.Json;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

public class InventoryHandler implements HttpHandler {

    private final ItemDao dao;

    public InventoryHandler(ItemDao dao) {
        this.dao = dao;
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
            String path = ex.getRequestURI().getPath(); // /items, /items/{id}, /items/{id}/adjust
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
                if (id == null) { HttpUtil.sendJson(ex, 400, Map.of("error","BAD_REQUEST","message","ID tidak valid")); return; }
                switch (method) {
                    case "GET"    -> handleGet(ex, id);
                    case "PUT"    -> handleUpdate(ex, id);
                    case "DELETE" -> handleDelete(ex, id);
                    default       -> ex.sendResponseHeaders(405, -1);
                }
                return;
            }

            if (parts.length == 4 && "adjust".equalsIgnoreCase(parts[3])) {
                if (!"POST".equals(method)) { ex.sendResponseHeaders(405, -1); return; }
                Long id = HttpUtil.parseLong(parts[2]);
                if (id == null) { HttpUtil.sendJson(ex, 400, Map.of("error","BAD_REQUEST","message","ID tidak valid")); return; }
                handleAdjust(ex, id);
                return;
            }

            ex.sendResponseHeaders(404, -1);

        } catch (IllegalArgumentException iae) {
            HttpUtil.sendJson(ex, 400, Map.of("error", "BAD_REQUEST", "message", iae.getMessage()));
        } catch (SQLException sqle) {
            sqle.printStackTrace();
            HttpUtil.sendJson(ex, 500, Map.of("error","SQL_ERROR","message", sqle.getMessage()));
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
        String category = Optional.ofNullable(q.get("category")).orElse("");
        int page = HttpUtil.parseInt(q.get("page"), 0);
        int size = Math.max(1, HttpUtil.parseInt(q.get("size"), 10));

        ItemDao.PageResult<Item> pr = dao.search(search, category, page, size);
        List<Map<String,Object>> rows = new ArrayList<>();
        for (Item it : pr.rows) rows.add(it.toMap());

        Map<String,Object> resp = new LinkedHashMap<>();
        resp.put("content", rows);
        resp.put("page", page);
        resp.put("size", size);
        resp.put("totalElements", pr.total);
        resp.put("totalPages", (int)Math.ceil(pr.total / (double)size));
        HttpUtil.sendJson(ex, 200, resp);
    }

    private void handleCreate(HttpExchange ex) throws Exception {
        var data = Json.parseFlatObject(HttpUtil.body(ex));
        String err = validateItemInput(data.get("sku"), data.get("name"), data.get("category"),
                                       data.get("quantity"), data.get("unitPrice"));
        if (err != null) { HttpUtil.sendJson(ex, 400, Map.of("error","VALIDATION","message",err)); return; }
        if (dao.existsSku(data.get("sku"), null)) {
            HttpUtil.sendJson(ex, 400, Map.of("error","BAD_REQUEST","message","SKU sudah digunakan")); return;
        }

        Item it = new Item();
        it.sku = data.get("sku").trim();
        it.name = data.get("name").trim();
        it.category = data.get("category").trim();
        it.quantity = Integer.parseInt(data.get("quantity"));
        it.unitPrice = new BigDecimal(data.get("unitPrice"));

        dao.insert(it);
        HttpUtil.sendJson(ex, 201, it.toMap());
    }

    private void handleGet(HttpExchange ex, long id) throws Exception {
        Item it = dao.findById(id);
        if (it == null) { HttpUtil.sendJson(ex, 404, Map.of("error","NOT_FOUND","message","Item tidak ditemukan")); return; }
        HttpUtil.sendJson(ex, 200, it.toMap());
    }

    private void handleUpdate(HttpExchange ex, long id) throws Exception {
        Item existing = dao.findById(id);
        if (existing == null) { HttpUtil.sendJson(ex, 404, Map.of("error","NOT_FOUND","message","Item tidak ditemukan")); return; }

        var data = Json.parseFlatObject(HttpUtil.body(ex));
        String err = validateItemInput(data.get("sku"), data.get("name"), data.get("category"),
                                       data.get("quantity"), data.get("unitPrice"));
        if (err != null) { HttpUtil.sendJson(ex, 400, Map.of("error","VALIDATION","message",err)); return; }
        if (dao.existsSku(data.get("sku"), id)) {
            HttpUtil.sendJson(ex, 400, Map.of("error","BAD_REQUEST","message","SKU sudah digunakan")); return;
        }

        Item newVal = new Item();
        newVal.sku = data.get("sku").trim();
        newVal.name = data.get("name").trim();
        newVal.category = data.get("category").trim();
        newVal.quantity = Integer.parseInt(data.get("quantity"));
        newVal.unitPrice = new BigDecimal(data.get("unitPrice"));

        Item updated = dao.update(id, newVal);
        if (updated == null) { HttpUtil.sendJson(ex, 404, Map.of("error","NOT_FOUND","message","Item tidak ditemukan")); return; }
        HttpUtil.sendJson(ex, 200, updated.toMap());
    }

    private void handleDelete(HttpExchange ex, long id) throws Exception {
        boolean ok = dao.delete(id);
        if (!ok) { HttpUtil.sendJson(ex, 404, Map.of("error","NOT_FOUND","message","Item tidak ditemukan")); return; }
        HttpUtil.sendJson(ex, 200, Map.of("status","DELETED"));
    }

    private void handleAdjust(HttpExchange ex, long id) throws Exception {
        Item existing = dao.findById(id);
        if (existing == null) { HttpUtil.sendJson(ex, 404, Map.of("error","NOT_FOUND","message","Item tidak ditemukan")); return; }

        var data = Json.parseFlatObject(HttpUtil.body(ex));
        String deltaStr = data.get("delta");
        if (HttpUtil.isBlank(deltaStr)) { HttpUtil.sendJson(ex, 400, Map.of("error","VALIDATION","message","delta wajib diisi")); return; }

        int delta;
        try { delta = Integer.parseInt(deltaStr); }
        catch (Exception e) { HttpUtil.sendJson(ex, 400, Map.of("error","VALIDATION","message","delta harus integer")); return; }

        try {
            Item adjusted = dao.adjust(id, delta);
            if (adjusted == null) { HttpUtil.sendJson(ex, 404, Map.of("error","NOT_FOUND","message","Item tidak ditemukan")); return; }
            HttpUtil.sendJson(ex, 200, adjusted.toMap());
        } catch (IllegalArgumentException iae) {
            HttpUtil.sendJson(ex, 400, Map.of("error","BAD_REQUEST","message", iae.getMessage()));
        }
    }

    private String validateItemInput(String sku, String name, String category, String quantity, String unitPrice) {
        if (HttpUtil.isBlank(sku)) return "sku tidak boleh kosong";
        if (HttpUtil.isBlank(name)) return "name tidak boleh kosong";
        if (HttpUtil.isBlank(category)) return "category tidak boleh kosong";
        int q;
        try { q = Integer.parseInt(quantity); } catch (Exception e) { return "quantity harus integer >= 0"; }
        if (q < 0) return "quantity harus >= 0";
        try {
            var up = new BigDecimal(unitPrice);
            if (up.signum() < 0) return "unitPrice harus >= 0";
        } catch (Exception e) { return "unitPrice harus numerik"; }
        return null;
    }
}
