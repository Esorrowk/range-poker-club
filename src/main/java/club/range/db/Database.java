package club.range.db;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Точка доступа к базе данных SQLite.
 * <p>
 * Хранит путь к файлу БД, создаёт схему при первом запуске
 * и поддерживает транзакции через {@link #inTransaction(TxWork)}:
 * внутри транзакции все DAO автоматически используют одно соединение.
 */
public final class Database {

    private static String url;
    private static final ThreadLocal<Connection> TX = new ThreadLocal<>();

    private Database() { }

    /** Инициализация: создание файла БД, таблиц и демо-данных. */
    public static synchronized void init(String dbPath) {
        try {
            Class.forName("org.sqlite.JDBC");
            Path path = Path.of(dbPath).toAbsolutePath();
            Files.createDirectories(path.getParent());
            boolean fresh = !Files.exists(path);
            url = "jdbc:sqlite:" + path;
            runSchema();
            if (fresh || isEmpty()) {
                DemoData.load();
            }
            System.out.println("[RANGE] База данных: " + path);
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось инициализировать БД", e);
        }
    }

    /** Новое соединение с включёнными внешними ключами. */
    public static Connection open() throws SQLException {
        Connection c = DriverManager.getConnection(url);
        try (Statement st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA busy_timeout = 5000");
        }
        return c;
    }

    /** Соединение текущей транзакции или null, если транзакции нет. */
    static Connection current() {
        return TX.get();
    }

    /** Работа внутри транзакции. */
    @FunctionalInterface
    public interface TxWork<T> {
        T run() throws Exception;
    }

    /**
     * Выполняет действия в одной транзакции: либо все изменения
     * сохраняются (commit), либо при ошибке все откатываются (rollback).
     */
    public static <T> T inTransaction(TxWork<T> work) {
        if (TX.get() != null) {               // вложенный вызов — используем внешнюю транзакцию
            try {
                return work.run();
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new DataException(e);
            }
        }
        try (Connection c = open()) {
            c.setAutoCommit(false);
            TX.set(c);
            try {
                T result = work.run();
                c.commit();
                return result;
            } catch (Exception e) {
                c.rollback();
                if (e instanceof RuntimeException re) throw re;
                throw new DataException(e);
            } finally {
                TX.remove();
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    private static void runSchema() throws Exception {
        String sql;
        try (InputStream in = Database.class.getResourceAsStream("/schema.sql");
             BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            sql = r.lines()
                    .filter(line -> !line.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"));
        }
        try (Connection c = open(); Statement st = c.createStatement()) {
            for (String part : sql.split(";")) {
                if (!part.isBlank()) st.execute(part);
            }
        }
    }

    private static boolean isEmpty() {
        return Jdbc.queryInt("SELECT COUNT(*) FROM users") == 0;
    }
}
