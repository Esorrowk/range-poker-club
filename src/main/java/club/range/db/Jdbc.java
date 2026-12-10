package club.range.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Небольшой помощник для JDBC: убирает повторяющийся код
 * (открытие соединения, PreparedStatement, закрытие ресурсов).
 * Все параметры передаются через PreparedStatement — это защищает от SQL-инъекций.
 */
public final class Jdbc {

    private Jdbc() { }

    /** Преобразует строку ResultSet в объект. */
    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    public static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        return withConnection(c -> {
            try (PreparedStatement ps = prepare(c, sql, false, params);
                 ResultSet rs = ps.executeQuery()) {
                List<T> list = new ArrayList<>();
                while (rs.next()) list.add(mapper.map(rs));
                return list;
            }
        });
    }

    public static <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = query(sql, mapper, params);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public static int queryInt(String sql, Object... params) {
        return queryOne(sql, rs -> rs.getInt(1), params).orElse(0);
    }

    public static long queryLong(String sql, Object... params) {
        return queryOne(sql, rs -> rs.getLong(1), params).orElse(0L);
    }

    /** INSERT/UPDATE/DELETE — возвращает число изменённых строк. */
    public static int update(String sql, Object... params) {
        return withConnection(c -> {
            try (PreparedStatement ps = prepare(c, sql, false, params)) {
                return ps.executeUpdate();
            }
        });
    }

    /** INSERT — возвращает сгенерированный id. */
    public static int insert(String sql, Object... params) {
        return withConnection(c -> {
            try (PreparedStatement ps = prepare(c, sql, true, params)) {
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    return keys.next() ? keys.getInt(1) : 0;
                }
            }
        });
    }

    // ---------------------------------------------------------------

    @FunctionalInterface
    private interface ConnWork<T> {
        T run(Connection c) throws SQLException;
    }

    private static <T> T withConnection(ConnWork<T> work) {
        Connection tx = Database.current();
        try {
            if (tx != null) return work.run(tx);      // внутри транзакции
            try (Connection c = Database.open()) {
                return work.run(c);
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    private static PreparedStatement prepare(Connection c, String sql, boolean keys, Object... params)
            throws SQLException {
        PreparedStatement ps = keys
                ? c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
                : c.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps;
    }
}
