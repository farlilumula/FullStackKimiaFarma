package aplikasisehatsentosa.controller;

import aplikasisehatsentosa.config.Db;
import aplikasisehatsentosa.model.Obat;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;


public class ObatController {

    public static class PageResult<T> {
        public final List<T> rows;
        public final long total;
        public PageResult(List<T> rows, long total) { this.rows = rows; this.total = total; }
    }

    private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object param = params.get(i);
            if (param instanceof String) {
                ps.setString(i + 1, (String) param);
            } else if (param instanceof Integer) {
                ps.setInt(i + 1, (Integer) param);
            } else if (param instanceof Long) {
                ps.setLong(i + 1, (Long) param);
            } else {
                ps.setObject(i + 1, param);
            }
        }
    }

    public Obat insert(Obat it) throws SQLException {
        String sql = """
                INSERT INTO medicines (name, unit, price, stock, min_stock, expiry_date, status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id, status, EXTRACT(EPOCH FROM created_at)*1000 AS created_ms
                """;

        try (Connection c = Db.getConnection();
             PreparedStatement pstmt = c.prepareStatement(sql)) {
            pstmt.setString(1, it.name);
            pstmt.setString(2, it.unit);
            pstmt.setBigDecimal(3, it.price);
            pstmt.setInt(4, it.stock);
            pstmt.setInt(5, it.minStock);
            pstmt.setObject(6, it.expiryDate);
            pstmt.setString(7, it.status);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    it.id = rs.getLong("id");
                    it.status = rs.getString("status");
                    it.createdAt = LocalDateTime.ofEpochSecond(
                            rs.getLong("created_ms") / 1000, 0, ZoneOffset.UTC);
                    return it;
                }
            }
        }
        throw new SQLException("Insert gagal");
    }

    public Obat findById(long id) throws SQLException {
        String sql = """
        SELECT id, name, unit, price, stock, min_stock, expiry_date, status,
               EXTRACT(EPOCH FROM created_at)*1000 AS created_ms
        FROM medicines WHERE id = ?
        """;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }


    public Obat update(long id, Obat newVal) throws SQLException {
        String sql = """
        UPDATE medicines
           SET name=?, unit=?, price=?, stock=?, min_stock=?, expiry_date=?, status=?
         WHERE id=?
         RETURNING id, name, unit, price, stock, min_stock, expiry_date, status,
                   EXTRACT(EPOCH FROM created_at)*1000 AS created_ms
        """;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newVal.name);
            ps.setString(2, newVal.unit);
            ps.setBigDecimal(3, newVal.price);
            ps.setInt(4, newVal.stock);
            ps.setInt(5, newVal.minStock);
            ps.setObject(6, newVal.expiryDate);
            ps.setString(7, newVal.status);
            ps.setLong(8, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public boolean delete(long id) throws SQLException {
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM medicines WHERE id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsName(String name, Long excludeId) throws SQLException {
        String sql = "SELECT 1 FROM medicines WHERE LOWER(name)=LOWER(?)" +
                (excludeId != null ? " AND id<>?" : "") + " LIMIT 1";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            if (excludeId != null) ps.setLong(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Obat adjust(long id, int delta) throws SQLException {
        try (Connection c = Db.getConnection()) {
            c.setAutoCommit(false);
            try {
                // Ambil current stock
                int curStock = 0;
                try (PreparedStatement ps = c.prepareStatement("SELECT stock FROM medicines WHERE id=? FOR UPDATE")) {
                    ps.setLong(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return null; }
                        curStock = rs.getInt(1);
                    }
                }
                int newStock = curStock + delta;
                if (newStock < 0) {
                    c.rollback();
                    throw new IllegalArgumentException("Stok tidak boleh negatif");
                }
                // Update
                try (PreparedStatement ps = c.prepareStatement("""
                UPDATE medicines SET stock=?
                 WHERE id=?
                 RETURNING id, name, unit, price, stock, min_stock, expiry_date, status,
                           EXTRACT(EPOCH FROM created_at)*1000 AS created_ms
                """)) {
                    ps.setInt(1, newStock);
                    ps.setLong(2, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            Obat out = map(rs);
                            c.commit();
                            return out;
                        }
                    }
                }
                c.rollback();
                return null;
            } catch (RuntimeException | SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public PageResult<Obat> search(String q, String unit, int page, int size) throws SQLException {
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            where.append(" AND LOWER(name) LIKE LOWER(?) ");
            String like = "%" + q.trim() + "%";
            params.add(like);
        }
        if (unit != null && !unit.isBlank()) {
            where.append(" AND LOWER(unit) = LOWER(?) ");
            params.add(unit.trim());
        }

        long total;
        String sqlCount = "SELECT COUNT(*) FROM medicines " + where;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlCount)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                total = rs.getLong(1);
            }
        }

        String sql = """
        SELECT id, name, unit, price, stock, min_stock, expiry_date, status,
               EXTRACT(EPOCH FROM created_at)*1000 AS created_ms
          FROM medicines
        """ + where + " ORDER BY id ASC LIMIT ? OFFSET ?";

        List<Obat> rows = new ArrayList<>();
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            List<Object> p2 = new ArrayList<>(params);
            p2.add(size);
            p2.add(page * (long)size);
            bind(ps, p2);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) rows.add(map(rs));
            }
        }
        return new PageResult<>(rows, total);
    }


    private Obat map(ResultSet rs) throws SQLException {
        Obat obat = new Obat();
        obat.id = rs.getLong("id");
        obat.name = rs.getString("name");
        obat.unit = rs.getString("unit");
        obat.price = rs.getBigDecimal("price");
        obat.stock = rs.getInt("stock");
        obat.minStock = rs.getInt("min_stock");
        obat.expiryDate = rs.getObject("expiry_date", LocalDate.class);
        obat.status = rs.getString("status");
        obat.createdAt = LocalDateTime.ofEpochSecond(
                rs.getLong("created_ms") / 1000, 0, ZoneOffset.UTC);
        return obat;
    }
}
