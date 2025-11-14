package aplikasisehatsentosa.controller;

import aplikasisehatsentosa.config.Db;
import aplikasisehatsentosa.model.Pasien;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public class PasienController {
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

    public Pasien insert(Pasien it) throws SQLException {
        String sql = """
                INSERT INTO patients (full_name, phone, address)
                VALUES (?, ?, ?)
                RETURNING id, EXTRACT(EPOCH FROM created_at)*1000 AS created_ms
                """;

        try (Connection c = Db.getConnection();
             PreparedStatement pstmt = c.prepareStatement(sql)) {
            pstmt.setString(1, it.fullName);
            pstmt.setString(2, it.phone);
            pstmt.setString(3, it.address);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    it.id = rs.getLong("id");
                    it.createdAt = LocalDateTime.ofEpochSecond(
                            rs.getLong("created_ms") / 1000, 0, ZoneOffset.UTC);
                    return it;
                }
            }
        }
        throw new SQLException("Insert gagal");
    }

    public Pasien findById(long id) throws SQLException {
        String sql = """
                SELECT id, full_name, phone, address,
                       EXTRACT(EPOCH FROM created_at)*1000 AS created_ms
                FROM patients WHERE id = ?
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

    public Pasien update(long id, Pasien newVal) throws SQLException {
        String sql = """
                UPDATE patients
                   SET full_name=?, phone=?, address=?
                 WHERE id=?
                 RETURNING id, full_name, phone, address,
                           EXTRACT(EPOCH FROM created_at)*1000 AS created_ms
                """;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newVal.fullName);
            ps.setString(2, newVal.phone);
            ps.setString(3, newVal.address);
            ps.setLong(4, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public boolean delete(long id) throws SQLException {
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM patients WHERE id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsName(String fullName, Long excludeId) throws SQLException {
        String sql = "SELECT 1 FROM patients WHERE LOWER(full_name)=LOWER(?)" +
                (excludeId != null ? " AND id<>?" : "") + " LIMIT 1";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fullName);
            if (excludeId != null) ps.setLong(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public PageResult<Pasien> search(String q, String phone, int page, int size) throws SQLException {
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            where.append(" AND LOWER(full_name) LIKE LOWER(?) ");
            String like = "%" + q.trim() + "%";
            params.add(like);
        }
        if (phone != null && !phone.isBlank()) {
            where.append(" AND LOWER(phone) = LOWER(?) ");
            params.add(phone.trim());
        }

        long total;
        String sqlCount = "SELECT COUNT(*) FROM patients " + where;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlCount)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                total = rs.getLong(1);
            }
        }

        String sql = """
                SELECT id, full_name, phone, address,
                       EXTRACT(EPOCH FROM created_at)*1000 AS created_ms
                  FROM patients
                """ + where + " ORDER BY id ASC LIMIT ? OFFSET ?";

        List<Pasien> rows = new ArrayList<>();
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

    private Pasien map(ResultSet rs) throws SQLException {
        Pasien pasien = new Pasien();
        pasien.id = rs.getLong("id");
        pasien.fullName = rs.getString("full_name");
        pasien.phone = rs.getString("phone");
        pasien.address = rs.getString("address");
        pasien.createdAt = LocalDateTime.ofEpochSecond(
                rs.getLong("created_ms") / 1000, 0, ZoneOffset.UTC);
        return pasien;
    }
}
