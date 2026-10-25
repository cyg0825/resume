import java.io.BufferedWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * H2 文件库 → MySQL 方言 SQL 导出器。单文件源码模式运行，不依赖本项目任何模块：
 *   java -cp h2.jar H2ToMysql.java --db data/resume.mv.db --out resume_mysql.sql
 */
public class H2ToMysql {

    static final List<String> WARN = new ArrayList<>();
    static final int MAX_STATEMENT_BYTES = 8 << 20;
    static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");

    public static void main(String[] args) throws Exception {
        Map<String, String> opt = parse(args);
        if (opt.containsKey("help") || opt.get("db") == null) {
            System.out.println("用法: --db <resume.mv.db> [--out <file.sql>] [--schema public] [--tables a,b]"
                    + " [--batch 100] [--collation utf8mb4_general_ci] [--user sa] [--password \"\"] [--in-place]");
            System.exit(opt.get("db") == null ? 2 : 0);
        }

        Path db = Paths.get(opt.get("db")).toAbsolutePath();
        if (!Files.isRegularFile(db)) fail("找不到 H2 数据文件: " + db);
        Path source = db;
        Path tmp = null;
        if (!opt.containsKey("in-place")) {
            // H2 文件库是独占锁，后端在跑时开不了原文件；拷一份读的是最近一次 checkpoint。
            tmp = Files.createTempDirectory("h2mysql");
            source = tmp.resolve(db.getFileName().toString());
            Files.copy(db, source, StandardCopyOption.REPLACE_EXISTING);
        }

        String schema = opt.getOrDefault("schema", "public");
        String collation = opt.getOrDefault("collation", "utf8mb4_general_ci");
        int batch = Integer.parseInt(opt.getOrDefault("batch", "100"));
        String h2Url = "jdbc:h2:file:" + stripExt(source)
                + ";ACCESS_MODE_DATA=r;MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=USER";

        Path out = Paths.get(opt.getOrDefault("out", "h2_to_mysql.sql")).toAbsolutePath();
        if (out.getParent() != null) Files.createDirectories(out.getParent());
        long t0 = System.currentTimeMillis();
        Map<String, Integer> counts = new LinkedHashMap<>();

        try (Connection c = DriverManager.getConnection(h2Url, opt.getOrDefault("user", "sa"),
                opt.getOrDefault("password", ""));
             Writer w = new BufferedWriter(Files.newBufferedWriter(out, StandardCharsets.UTF_8))) {

            w.write("-- H2 → MySQL 导出，源文件 " + db.getFileName() + "\n");
            w.write("-- 生成于 " + LocalDateTime.now().withNano(0)
                    + "；目标库需事先存在，本脚本不含 CREATE DATABASE / USE\n");
            w.write("SET NAMES utf8mb4;\n");
            w.write("SET FOREIGN_KEY_CHECKS = 0;\n\n");

            for (String table : listTables(c, schema, opt.get("tables"))) {
                List<Col> cols = columns(c, schema, table);
                List<String> pk = pkColumns(c, schema, table);
                List<Object[]> rows = readRows(c, table, pk);
                analyze(table, cols, rows);

                w.write(ddl(table, cols, pk, uniques(c, schema, table), regularIndexes(c, schema, table),
                        collation));
                writeInserts(w, table, cols, rows, batch);
                counts.put(table, rows.size());
                w.write("\n");
            }

            w.write("SET FOREIGN_KEY_CHECKS = 1;\n");
            for (String msg : WARN) w.write("-- WARN " + msg + "\n");
        } finally {
            if (tmp != null) deleteTree(tmp);
        }

        int total = counts.values().stream().mapToInt(Integer::intValue).sum();
        System.out.println("表 " + counts.size() + " 张，行 " + total + "，耗时 "
                + (System.currentTimeMillis() - t0) + "ms → " + out
                + "（" + Files.size(out) + " 字节）");
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            System.out.printf("   %-16s %d%n", e.getKey(), e.getValue());
        }
        for (String msg : WARN) System.out.println("   WARN " + msg);
    }

    static class Col {
        String name, dataType, def, mysqlType;
        boolean nullable, identity, textFamily;
        long declaredLen, maxBytes;
        int numPrecision, numScale, declaredSecs, fracDigits;
    }

    /** 列类型不能只照抄 H2 元数据：CLOB 在 MySQL 分 text/mediumtext/longtext，按真实字节数选。 */
    static void analyze(String table, List<Col> cols, List<Object[]> rows) {
        for (int i = 0; i < cols.size(); i++) {
            Col col = cols.get(i);
            long maxBytes = 0;
            int frac = 0;
            boolean binary = false;
            for (Object[] row : rows) {
                Object v = row[i];
                if (v == null) continue;
                if (v instanceof byte[] bytes) {
                    binary = true;
                    maxBytes = Math.max(maxBytes, bytes.length);
                    continue;
                }
                int nanos = v instanceof java.sql.Timestamp ts ? ts.getNanos()
                        : v instanceof LocalDateTime ldt ? ldt.getNano() : 0;
                if (nanos != 0) frac = Math.max(frac, nanos % 1_000_000 != 0 ? 6 : 3);
                String s = v instanceof java.sql.Clob clob ? readClob(clob) : String.valueOf(v);
                maxBytes = Math.max(maxBytes, s.getBytes(StandardCharsets.UTF_8).length);
            }
            col.maxBytes = maxBytes;
            col.fracDigits = Math.min(6, Math.max(frac, col.declaredSecs));
            col.mysqlType = mysqlType(col, table, binary);
            col.textFamily = col.mysqlType.endsWith("text") || col.mysqlType.endsWith("blob");
        }
    }

    static String mysqlType(Col col, String table, boolean binary) {
        if (binary) return blobName(col.maxBytes);
        switch (col.dataType) {
            case "bigint":
                return "bigint";
            case "integer":
            case "int":
                return "int";
            case "smallint":
                return "smallint";
            case "tinyint":
                return "tinyint";
            case "boolean":
                return "tinyint(1)";
            case "double precision":
                return "double";
            case "real":
            case "float":
                return "float";
            case "numeric":
            case "decimal":
                return col.numPrecision > 0 && col.numPrecision <= 65
                        ? "decimal(" + col.numPrecision + "," + col.numScale + ")" : "decimal(38,10)";
            case "date":
                return "date";
            case "time":
                return "time";
            case "timestamp":
                return col.fracDigits > 0 ? "datetime(" + col.fracDigits + ")" : "datetime";
            case "character varying":
            case "character large object":
            case "varchar":
            case "text":
                // H2 的 MODE=MySQL 把 text 报成 character varying(1000000000)，靠长度阈值区分
                if (col.declaredLen > 0 && col.declaredLen <= 20000) return "varchar(" + col.declaredLen + ")";
                return textName(col.maxBytes);
            default:
                WARN.add("未映射的 H2 类型 " + col.dataType + "（" + table + "." + col.name + "），原样写入 DDL，"
                        + "加载到 MySQL 可能报错");
                return col.dataType;
        }
    }

    static String textName(long bytes) {
        return bytes <= 65_535 ? "text" : bytes <= 16_777_215 ? "mediumtext" : "longtext";
    }

    static String blobName(long bytes) {
        return bytes <= 65_535 ? "blob" : bytes <= 16_777_215 ? "mediumblob" : "longblob";
    }

    static List<String> listTables(Connection c, String schema, String filter) throws Exception {
        List<String> out = new ArrayList<>();
        List<String> want = new ArrayList<>();
        if (filter != null) for (String t : filter.split(",")) want.add(t.trim().toLowerCase());
        try (ResultSet rs = c.createStatement().executeQuery(
                "select table_name from information_schema.tables where table_schema='" + esc(schema)
                        + "' and table_type='BASE TABLE' order by table_name")) {
            while (rs.next()) {
                String t = rs.getString(1).toLowerCase();
                if (want.isEmpty() || want.contains(t)) out.add(t);
            }
        }
        if (out.isEmpty()) fail("schema [" + schema + "] 下没有基表，检查 --schema / --tables");
        return out;
    }

    static List<Col> columns(Connection c, String schema, String table) throws Exception {
        List<Col> out = new ArrayList<>();
        String sql = "select column_name,data_type,is_nullable,column_default,character_maximum_length,"
                + "numeric_precision,numeric_scale,datetime_precision,is_identity from information_schema.columns"
                + " where table_schema='" + esc(schema) + "' and table_name='" + esc(table)
                + "' order by ordinal_position";
        try (ResultSet rs = c.createStatement().executeQuery(sql)) {
            while (rs.next()) {
                Col col = new Col();
                col.name = rs.getString("column_name").toLowerCase();
                col.dataType = rs.getString("data_type").toLowerCase();
                col.nullable = "YES".equalsIgnoreCase(rs.getString("is_nullable"));
                col.def = rs.getString("column_default");
                col.declaredLen = rs.getLong("character_maximum_length");
                col.numPrecision = rs.getInt("numeric_precision");
                col.numScale = rs.getInt("numeric_scale");
                col.declaredSecs = rs.getInt("datetime_precision");
                col.identity = "YES".equalsIgnoreCase(rs.getString("is_identity"));
                out.add(col);
            }
        }
        return out;
    }

    static List<String> pkColumns(Connection c, String schema, String table) throws Exception {
        List<List<String>> groups = constraintGroups(c, schema, table, "PRIMARY KEY");
        return groups.isEmpty() ? List.of() : groups.get(0);
    }

    static List<List<String>> uniques(Connection c, String schema, String table) throws Exception {
        return constraintGroups(c, schema, table, "UNIQUE");
    }

    static List<List<String>> constraintGroups(Connection c, String schema, String table, String type)
            throws Exception {
        Map<String, List<String>> byName = new TreeMap<>();
        String sql = "select tc.constraint_name,ku.column_name from information_schema.table_constraints tc"
                + " join information_schema.key_column_usage ku"
                + " on ku.constraint_name=tc.constraint_name and ku.table_name=tc.table_name"
                + " where tc.table_schema='" + esc(schema) + "' and tc.table_name='" + esc(table)
                + "' and tc.constraint_type='" + type + "' order by tc.constraint_name,ku.ordinal_position";
        try (ResultSet rs = c.createStatement().executeQuery(sql)) {
            while (rs.next()) {
                byName.computeIfAbsent(rs.getString(1).toLowerCase(), k -> new ArrayList<>())
                        .add(rs.getString(2).toLowerCase());
            }
        }
        return new ArrayList<>(byName.values());
    }

    static Map<String, List<String>> regularIndexes(Connection c, String schema, String table)
            throws Exception {
        Map<String, List<String>> byName = new TreeMap<>();
        String sql = "select i.index_name,ic.column_name from information_schema.indexes i"
                + " join information_schema.index_columns ic"
                + " on ic.index_name=i.index_name and ic.table_name=i.table_name"
                + " where i.table_schema='" + esc(schema) + "' and i.table_name='" + esc(table)
                + "' and i.index_type_name='INDEX' order by i.index_name,ic.ordinal_position";
        try (ResultSet rs = c.createStatement().executeQuery(sql)) {
            while (rs.next()) {
                byName.computeIfAbsent(rs.getString(1).toLowerCase(), k -> new ArrayList<>())
                        .add(rs.getString(2).toLowerCase());
            }
        }
        return new TreeMap<>(byName);
    }

    static List<Object[]> readRows(Connection c, String table, List<String> pk) throws Exception {
        String order = pk.isEmpty() ? "" : " order by " + join(pk, "`");
        List<Object[]> rows = new ArrayList<>();
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("select * from `" + table + "`" + order)) {
            ResultSetMetaData md = rs.getMetaData();
            int n = md.getColumnCount();
            while (rs.next()) {
                Object[] row = new Object[n];
                for (int i = 1; i <= n; i++) row[i - 1] = rs.getObject(i);
                rows.add(row);
            }
        }
        return rows;
    }

    static String ddl(String table, List<Col> cols, List<String> pk, List<List<String>> uniques,
            Map<String, List<String>> indexes, String collation) {
        StringBuilder sb = new StringBuilder();
        sb.append("DROP TABLE IF EXISTS `").append(table).append("`;\n");
        sb.append("CREATE TABLE `").append(table).append("` (\n");
        List<String> parts = new ArrayList<>();
        for (Col col : cols) parts.add("  " + columnDef(col, pk));
        if (!pk.isEmpty()) parts.add("  PRIMARY KEY (" + join(pk, "`") + ")");
        for (List<String> u : uniques) parts.add("  UNIQUE (" + join(u, "`") + ")");
        sb.append(String.join(",\n", parts)).append("\n) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=")
                .append(collation).append(";\n");
        for (Map.Entry<String, List<String>> e : indexes.entrySet()) {
            sb.append("CREATE INDEX `").append(e.getKey()).append("` ON `").append(table).append("` (")
                    .append(join(e.getValue(), "`")).append(");\n");
        }
        return sb.toString();
    }

    static String columnDef(Col col, List<String> pk) {
        StringBuilder sb = new StringBuilder("`").append(col.name).append("` ").append(col.mysqlType);
        if (col.identity) {
            if (pk.contains(col.name)) {
                sb.append(" NOT NULL AUTO_INCREMENT");
            } else {
                WARN.add("identity 列 " + col.name + " 不在主键上，MySQL 不允许 AUTO_INCREMENT，已降级为普通列");
                sb.append(col.nullable ? " NULL" : " NOT NULL");
            }
            return sb.toString();
        }
        sb.append(col.nullable ? " NULL" : " NOT NULL");
        String mysqlDefault = translateDefault(col);
        if (mysqlDefault != null) sb.append(" DEFAULT ").append(mysqlDefault);
        return sb.toString();
    }

    /**
     * H2 的 COLUMN_DEFAULT 回传的是它自己的字面量形态：ASCII 串带单引号、非 ASCII 串写成 U&'\4e2a...'，
     * 直接拼进 MySQL 会成语法垃圾，必须先解码成明文再按 MySQL 转义。
     * TEXT/BLOB 家族一律不写默认值——MySQL 对这类列的 DEFAULT 直接报错 1101。
     */
    static String translateDefault(Col col) {
        if (col.textFamily) return null;
        String d = col.def;
        if (d == null) return col.nullable ? "NULL" : null;
        if ("NULL".equalsIgnoreCase(d)) return col.nullable ? "NULL" : null;
        if (d.toUpperCase().startsWith("CURRENT_TIMESTAMP")) {
            return "CURRENT_TIMESTAMP" + (col.fracDigits > 0 ? "(" + col.fracDigits + ")" : "");
        }
        if (isNumeric(col.dataType) && d.matches("[-+0-9.eE]+")) return d;
        String raw = d.trim();
        if (raw.startsWith("U&'") && raw.endsWith("'")) {
            raw = decodeUnicodeLiteral(raw.substring(3, raw.length() - 1));
        } else if (raw.length() >= 2 && raw.startsWith("'") && raw.endsWith("'")) {
            raw = raw.substring(1, raw.length() - 1).replace("''", "'");
        } else {
            WARN.add("列 " + col.name + " 的默认值形态无法识别（" + d + "），DDL 里省略该默认值");
            return null;
        }
        return quote(raw, null);
    }

    static String decodeUnicodeLiteral(String body) {
        StringBuilder sb = new StringBuilder(body.length());
        for (int i = 0; i < body.length(); i++) {
            char ch = body.charAt(i);
            if (ch == '\'') {
                sb.append('\'');
                if (i + 1 < body.length() && body.charAt(i + 1) == '\'') i++;
                continue;
            }
            if (ch != '\\') {
                sb.append(ch);
                continue;
            }
            if (i + 1 < body.length() && body.charAt(i + 1) == '\\') {
                sb.append('\\');
                i++;
            } else if (i + 4 < body.length() && body.substring(i + 1, i + 5).matches("[0-9a-fA-F]{4}")) {
                sb.append((char) Integer.parseInt(body.substring(i + 1, i + 5), 16));
                i += 4;
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    static void writeInserts(Writer w, String table, List<Col> cols, List<Object[]> rows, int batch)
            throws Exception {
        if (rows.isEmpty()) return;
        String head = "INSERT INTO `" + table + "` (" + join(cols.stream().map(x -> x.name).toList(), "`")
                + ") VALUES\n";
        StringBuilder sb = new StringBuilder(head);
        int inStmt = 0;
        for (Object[] row : rows) {
            if (inStmt > 0) sb.append(",\n");
            sb.append(valueTuple(row, cols));
            inStmt++;
            if (inStmt >= batch || sb.length() > MAX_STATEMENT_BYTES) {
                w.write(sb.toString());
                w.write(";\n");
                sb = new StringBuilder(head);
                inStmt = 0;
            }
        }
        if (inStmt > 0) {
            w.write(sb.toString());
            w.write(";\n");
        }
    }

    static String valueTuple(Object[] row, List<Col> cols) {
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < row.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(literal(row[i], cols.get(i)));
        }
        return sb.append(')').toString();
    }

    static String literal(Object v, Col col) {
        if (v == null) return "NULL";
        if (v instanceof Boolean b) return b ? "1" : "0";
        if (v instanceof byte[] bytes) return hex(bytes);
        if (v instanceof java.sql.Timestamp ts) return "'" + fmt(ts.toLocalDateTime(), col.fracDigits) + "'";
        if (v instanceof LocalDateTime ldt) return "'" + fmt(ldt, col.fracDigits) + "'";
        if (v instanceof java.sql.Date d) return "'" + d.toLocalDate() + "'";
        if (v instanceof LocalDate d) return "'" + d + "'";
        if (v instanceof java.time.LocalTime t) return "'" + t + "'";
        if (v instanceof Number) return v.toString();
        return quote(v instanceof java.sql.Clob clob ? readClob(clob) : String.valueOf(v), col);
    }

    static String fmt(LocalDateTime ldt, int digits) {
        String frac = digits > 0 && ldt.getNano() != 0
                ? String.format("%09d", ldt.getNano()).substring(0, digits).replaceAll("0+$", "") : "";
        return ldt.format(TS_FMT) + (frac.isEmpty() ? "" : "." + frac);
    }

    static String quote(String s, Col col) {
        StringBuilder sb = new StringBuilder(s.length() + 8).append('\'');
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '\'' -> sb.append("''");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case 0x00 -> {
                    if (col != null) WARN.add("列 " + col.name + " 含 NUL 字符，已按 \\0 转义写出");
                    sb.append("\\0");
                }
                case 0x1A -> sb.append("\\Z");
                default -> sb.append(ch);
            }
        }
        return sb.append('\'').toString();
    }

    static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(2 + bytes.length * 2).append("0x");
        for (byte b : bytes) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    static String readClob(java.sql.Clob clob) {
        try {
            return clob.getSubString(1, (int) clob.length());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    static boolean isNumeric(String h2Type) {
        return switch (h2Type) {
            case "bigint", "integer", "int", "smallint", "tinyint", "numeric", "decimal", "double precision",
                    "real", "float" -> true;
            default -> false;
        };
    }

    static String join(List<String> items, String wrap) {
        StringBuilder sb = new StringBuilder();
        for (String s : items) {
            if (sb.length() > 0) sb.append(",");
            sb.append(wrap).append(s).append(wrap);
        }
        return sb.toString();
    }

    static String esc(String s) {
        return s.replace("'", "''");
    }

    static String stripExt(Path p) {
        String name = p.getFileName().toString();
        return p.getParent().resolve(name.replaceFirst("\\.(mv|h2)\\.db$", "")).toString();
    }

    static void deleteTree(Path root) {
        try (var walk = Files.walk(root)) {
            walk.sorted((a, b) -> b.getNameCount() - a.getNameCount()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (Exception ignored) {
                }
            });
        } catch (Exception ignored) {
        }
    }

    static void fail(String msg) {
        System.err.println("错误: " + msg);
        System.exit(1);
    }

    static Map<String, String> parse(String[] args) {
        Map<String, String> opt = new LinkedHashMap<>();
        for (int i = 0; i < args.length; i++) {
            if (!args[i].startsWith("--")) continue;
            String body = args[i].substring(2);
            int eq = body.indexOf('=');
            if (eq >= 0) {
                opt.put(body.substring(0, eq), body.substring(eq + 1));
            } else if (i + 1 < args.length && !args[i + 1].startsWith("--")) {
                opt.put(body, args[++i]);
            } else {
                opt.put(body, "");
            }
        }
        return opt;
    }
}
