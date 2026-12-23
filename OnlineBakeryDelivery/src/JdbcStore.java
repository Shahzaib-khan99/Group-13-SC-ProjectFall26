import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;

public class JdbcStore implements AutoCloseable {
    private final Connection connection;
    private boolean transactionActive;

    public JdbcStore(String url, String username, String password, File schemaFile) throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        connection = DriverManager.getConnection(url, username, password);
        try {
            connection.setAutoCommit(true);
            applySchema(schemaFile);
        } catch (Exception e) {
            try {
                connection.close();
            } catch (SQLException closeError) {
                e.addSuppressed(closeError);
            }
            throw e;
        }
    }

    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed() && connection.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    public synchronized void beginTransaction() {
        try {
            if (!transactionActive) {
                connection.setAutoCommit(false);
                transactionActive = true;
            }
        } catch (SQLException e) {
            throw failure("Could not begin database transaction", e);
        }
    }

    public synchronized void commitTransaction() {
        if (!transactionActive) {
            return;
        }
        try {
            connection.commit();
            connection.setAutoCommit(true);
            transactionActive = false;
        } catch (SQLException e) {
            throw failure("Could not commit database transaction", e);
        }
    }

    public synchronized void rollbackTransaction() {
        if (!transactionActive) {
            return;
        }
        try {
            connection.rollback();
            connection.setAutoCommit(true);
            transactionActive = false;
        } catch (SQLException e) {
            throw failure("Could not roll back database transaction", e);
        }
    }

    public synchronized ArrayList<String[]> load(String table, String[] columns) {
        ArrayList<String[]> result = new ArrayList<String[]>();
        String sql = "SELECT " + columnList(columns) + " FROM " + identifier(table) + " ORDER BY "
                + identifier(columns[0]);
        try (Statement statement = connection.createStatement(); ResultSet rows = statement.executeQuery(sql)) {
            while (rows.next()) {
                String[] row = new String[columns.length];
                for (int i = 0; i < columns.length; i++) {
                    Object value = rows.getObject(i + 1);
                    if (value instanceof Timestamp) {
                        row[i] = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format((Date) value);
                    } else {
                        row[i] = value == null ? "" : String.valueOf(value);
                    }
                }
                result.add(row);
            }
        } catch (SQLException e) {
            throw failure("Could not load " + table, e);
        }
        return result;
    }

    public synchronized int insert(String table, String[] columns, String... values) {
        if (values.length != columns.length - 1) {
            throw new IllegalArgumentException("Invalid values for table " + table);
        }
        StringBuilder names = new StringBuilder();
        StringBuilder marks = new StringBuilder();
        for (int i = 1; i < columns.length; i++) {
            if (i > 1) {
                names.append(", ");
                marks.append(", ");
            }
            names.append(identifier(columns[i]));
            marks.append('?');
        }
        String sql = "INSERT INTO " + identifier(table) + " (" + names + ") VALUES (" + marks + ")";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < values.length; i++) {
                statement.setString(i + 1, values[i] == null ? "" : values[i]);
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new SQLException("The database did not return a generated ID.");
        } catch (SQLException e) {
            throw failure("Could not insert into " + table, e);
        }
    }

    public synchronized void update(String table, String[] columns, int id, String column, String value) {
        boolean found = false;
        for (int i = 1; i < columns.length; i++) {
            if (columns[i].equals(column)) {
                found = true;
                break;
            }
        }
        if (!found) {
            throw new IllegalArgumentException("Unknown column " + column + " in " + table);
        }
        String sql = "UPDATE " + identifier(table) + " SET " + identifier(column) + " = ? WHERE "
                + identifier(columns[0]) + " = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value == null ? "" : value);
            statement.setInt(2, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw failure("Could not update " + table, e);
        }
    }

    public synchronized void delete(String table, String[] columns, int id) {
        String sql = "DELETE FROM " + identifier(table) + " WHERE " + identifier(columns[0]) + " = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw failure("Could not delete from " + table, e);
        }
    }

    private void applySchema(File schemaFile) throws Exception {
        if (schemaFile == null || !schemaFile.isFile()) {
            throw new IllegalStateException("database/schema.sql was not found.");
        }
        StringBuilder source = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(schemaFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int comment = line.indexOf("--");
                if (comment >= 0) {
                    line = line.substring(0, comment);
                }
                source.append(line).append('\n');
            }
        }
        String[] statements = source.toString().split(";");
        try (Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                String trimmed = sql.trim();
                if (!trimmed.isEmpty()) {
                    statement.execute(trimmed);
                }
            }
        }
    }

    private static String columnList(String[] columns) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < columns.length; i++) {
            if (i > 0) {
                result.append(", ");
            }
            result.append(identifier(columns[i]));
        }
        return result.toString();
    }

    private static String identifier(String value) {
        if (value == null || !value.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            throw new IllegalArgumentException("Invalid database identifier.");
        }
        return "`" + value + "`";
    }

    private static IllegalStateException failure(String action, SQLException cause) {
        return new IllegalStateException(action + ": " + cause.getMessage(), cause);
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                if (transactionActive) {
                    connection.rollback();
                    transactionActive = false;
                }
                connection.close();
            }
        } catch (SQLException e) {
            throw failure("Could not close database connection", e);
        }
    }
}
