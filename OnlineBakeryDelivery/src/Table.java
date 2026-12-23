import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.ArrayList;

public class Table {
    public final String name;
    public final String[] columns;
    private final File file;
    private final JdbcStore jdbc;
    private final ArrayList<String[]> rows = new ArrayList<String[]>();
    private boolean autoSave = true;

    public Table(String name, String[] columns, File folder) {
        this(name, columns, folder, null);
    }

    public Table(String name, String[] columns, File folder, JdbcStore jdbc) {
        this.name = name;
        this.columns = columns;
        this.file = (folder == null) ? null : new File(folder, name + ".txt");
        this.jdbc = jdbc;
        load();
    }

    public int insert(String... values) {
        if (values.length != columns.length - 1) {
            throw new IllegalArgumentException("Table " + name + " needs " + (columns.length - 1) + " values");
        }
        int id = jdbc == null ? nextId() : jdbc.insert(name, columns, values);
        String[] row = new String[columns.length];
        row[0] = String.valueOf(id);
        for (int i = 0; i < values.length; i++) {
            row[i + 1] = values[i] == null ? "" : values[i];
        }
        rows.add(row);
        if (autoSave && jdbc == null) {
            save();
        }
        return id;
    }

    public boolean update(int id, String column, String value) {
        String[] row = findById(id);
        if (row == null) {
            return false;
        }
        if (jdbc != null) {
            jdbc.update(name, columns, id, column, value);
        }
        row[columnIndex(column)] = value == null ? "" : value;
        if (autoSave && jdbc == null) {
            save();
        }
        return true;
    }

    public boolean delete(int id) {
        String[] row = findById(id);
        if (row == null) {
            return false;
        }
        if (jdbc != null) {
            jdbc.delete(name, columns, id);
        }
        rows.remove(row);
        if (autoSave && jdbc == null) {
            save();
        }
        return true;
    }

    public void setAutoSave(boolean on) {
        autoSave = on;
    }

    public int count() {
        return rows.size();
    }

    public int nextId() {
        int max = 0;
        for (int i = 0; i < rows.size(); i++) {
            max = Math.max(max, Integer.parseInt(rows.get(i)[0]));
        }
        return max + 1;
    }

    public ArrayList<String[]> all() {
        return new ArrayList<String[]>(rows);
    }

    public String[] findById(int id) {
        String key = String.valueOf(id);
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i)[0].equals(key)) {
                return rows.get(i);
            }
        }
        return null;
    }

    public ArrayList<String[]> findAll(String column, String value) {
        int index = columnIndex(column);
        ArrayList<String[]> found = new ArrayList<String[]>();
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i)[index].equals(value)) {
                found.add(rows.get(i));
            }
        }
        return found;
    }

    public String[] findFirst(String column, String value) {
        ArrayList<String[]> found = findAll(column, value);
        return found.isEmpty() ? null : found.get(0);
    }

    public String get(String[] row, String column) {
        return row[columnIndex(column)];
    }

    private int columnIndex(String column) {
        for (int i = 0; i < columns.length; i++) {
            if (columns[i].equals(column)) {
                return i;
            }
        }
        throw new IllegalArgumentException("Table " + name + " has no column " + column);
    }

    private void load() {
        if (jdbc != null) {
            rows.addAll(jdbc.load(name, columns));
            return;
        }
        if (file == null || !file.exists()) {
            return;
        }
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
            try {
                String line = in.readLine();
                while ((line = in.readLine()) != null) {
                    if (line.isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|", -1);
                    if (parts.length == columns.length) {
                        for (int i = 0; i < parts.length; i++) {
                            parts[i] = decode(parts[i]);
                        }
                        rows.add(parts);
                    }
                }
            } finally {
                in.close();
            }
        } catch (IOException e) {
            System.out.println("Table " + name + " could not be read: " + e.getMessage());
        }
    }

    public void refresh() {
        if (jdbc != null) {
            rows.clear();
            load();
        }
    }

    public void save() {
        if (jdbc != null || file == null) {
            return;
        }
        try {
            PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"));
            try {
                out.println(join(columns));
                for (int i = 0; i < rows.size(); i++) {
                    String[] encoded = new String[columns.length];
                    for (int j = 0; j < encoded.length; j++) {
                        encoded[j] = encode(rows.get(i)[j]);
                    }
                    out.println(join(encoded));
                }
            } finally {
                out.close();
            }
        } catch (IOException e) {
            System.out.println("Table " + name + " could not be saved: " + e.getMessage());
        }
    }

    private static String join(String[] parts) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                text.append('|');
            }
            text.append(parts[i]);
        }
        return text.toString();
    }

    private static String encode(String value) {
        return value.replace("\\", "\\\\").replace("|", "\\p").replace("\r", "").replace("\n", "\\n");
    }

    private static String decode(String value) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                text.append(next == 'p' ? '|' : next == 'n' ? '\n' : next);
            } else {
                text.append(c);
            }
        }
        return text.toString();
    }
}
