package com.consultation.medecin.repository;

import com.consultation.medecin.config.Database;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


final class Jdbc {

    @FunctionalInterface
    interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private Jdbc() {
    }

    static <T> List<T> list(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = prepare(c, sql, params);
             ResultSet rs = ps.executeQuery()) {
            List<T> rows = new ArrayList<>();
            while (rs.next()) {
                rows.add(mapper.map(rs));
            }
            return rows;
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    static <T> Optional<T> one(String sql, RowMapper<T> mapper, Object... params) {
        List<T> rows = list(sql, mapper, params);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    static int returningId(String sql, Object... params) {
        return one(sql, rs -> rs.getInt(1), params)
                .orElseThrow(() -> new IllegalArgumentException("Element introuvable"));
    }

    static int update(String sql, Object... params) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = prepare(c, sql, params)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    static Integer getInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    static Double getDouble(ResultSet rs, String column) throws SQLException {
        double value = rs.getDouble(column);
        return rs.wasNull() ? null : value;
    }

    static LocalDateTime getDateTime(ResultSet rs, String column) throws SQLException {
        Timestamp value = rs.getTimestamp(column);
        return value == null ? null : value.toLocalDateTime();
    }

    private static PreparedStatement prepare(Connection c, String sql, Object... params) throws SQLException {
        PreparedStatement ps = c.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            Object value = params[i];
            int index = i + 1;
            if (value == null) {
                ps.setNull(index, Types.NULL);
            } else if (value instanceof LocalDateTime dateTime) {
                ps.setTimestamp(index, Timestamp.valueOf(dateTime));
            } else if (value instanceof LocalDate date) {
                ps.setDate(index, Date.valueOf(date));
            } else {
                ps.setObject(index, value);
            }
        }
        return ps;
    }

    private static RuntimeException translate(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        return switch (state) {
            case "23503" -> new IllegalArgumentException(
                    "Operation impossible : cet element est lie a d'autres donnees (consultation, ordonnance...)");
            case "23505" -> new IllegalArgumentException("Cet element existe deja");
            case "23514" -> new IllegalArgumentException("Valeur hors limites : " + e.getMessage());
            case "23502" -> new IllegalArgumentException("Champ obligatoire manquant : " + e.getMessage());
            default -> new IllegalStateException("Erreur base de donnees : " + e.getMessage(), e);
        };
    }
}
