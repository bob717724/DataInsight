package lab8;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

public final class JdbcStore {
    public static Connection connect() throws SQLException {
        String url = required("DB_URL");
        Properties properties = new Properties();
        properties.setProperty("user", required("DB_USER"));
        properties.setProperty("password", required("DB_PASSWORD"));
        properties.setProperty("rewriteBatchedStatements", "false");
        properties.setProperty("continueBatchOnError", "false");
        return DriverManager.getConnection(url, properties);
    }
    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || (!name.equals("DB_PASSWORD") && value.isBlank())) {
            throw new IllegalStateException("请设置环境变量 " + name);
        }
        return value;
    }
    /** 只能通过显式 reset 命令调用；用户应指定专用实验数据库。 */
    public static void reset() throws SQLException {
        try (Connection conn = connect(); Statement sql = conn.createStatement()) {
            sql.executeUpdate("CREATE TABLE IF NOT EXISTS score_record "
                    + "(id BIGINT PRIMARY KEY, name VARCHAR(50) NOT NULL, score INT) ENGINE=InnoDB");
            sql.executeUpdate("CREATE TABLE IF NOT EXISTS tx_probe "
                    + "(id BIGINT PRIMARY KEY, name VARCHAR(50) NOT NULL, score INT) ENGINE=InnoDB");
            sql.executeUpdate("DELETE FROM score_record");
            sql.executeUpdate("DELETE FROM tx_probe");
        }
        System.out.println("已初始化并清空专用实验库中的 score_record、tx_probe");
    }
    public static void insertBatch(List<DataRecord> rows) throws SQLException {
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement insert = conn.prepareStatement(
                    "INSERT INTO score_record(id,name,score) VALUES (?,?,?)")) {
                for (DataRecord row : rows) {
                    bind(insert, row);
                    insert.addBatch();
                }
                insert.executeBatch();
                conn.commit();
                System.out.println("PreparedStatement 批量插入 " + rows.size() + " 条，commit 成功");
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }
    static void bind(PreparedStatement statement, DataRecord row) throws SQLException {
        statement.setLong(1, row.id());
        statement.setString(2, row.name());
        statement.setInt(3, row.score());
    }
    public static void queryReport() throws SQLException {
        try (Connection conn = connect()) {
            System.out.println("MySQL " + conn.getMetaData().getDatabaseProductVersion());
            try (PreparedStatement query = conn.prepareStatement(
                    "SELECT id,name,score FROM score_record ORDER BY id");
                 ResultSet rows = query.executeQuery()) {
                System.out.println("id | name | score");
                while (rows.next()) {
                    System.out.printf("%d | %s | %d%n", rows.getLong("id"),
                            rows.getString("name"), rows.getInt("score"));
                }
            }
            try (PreparedStatement query = conn.prepareStatement(
                    "SELECT COUNT(*) c,SUM(score) s,AVG(score) a,"
                    + "SUM(CASE WHEN score>=60 THEN 1 ELSE 0 END) p FROM score_record");
                 ResultSet row = query.executeQuery()) {
                row.next();
                long count = row.getLong("c");
                if (count == 0) System.out.println("全体统计：无有效记录");
                else System.out.printf(Locale.ROOT,
                        "全体统计：有效 %d 总分 %d 平均 %.2f 及格 %d 及格率 %.2f%%%n",
                        count, row.getLong("s"), row.getDouble("a"), row.getLong("p"),
                        row.getLong("p") * 100.0 / count);
            }
            try (PreparedStatement query = conn.prepareStatement(
                    "SELECT COUNT(*) c,AVG(score) a FROM score_record WHERE score>=?")) {
                query.setInt(1, 60);
                try (ResultSet row = query.executeQuery()) {
                    row.next();
                    if (row.getLong("c") == 0) System.out.println("及格子集：0 人，平均分无定义");
                    else System.out.printf(Locale.ROOT, "及格子集：%d 人，平均 %.2f%n",
                            row.getLong("c"), row.getDouble("a"));
                }
            }
        }
    }
    public static void main(String[] args) throws SQLException { queryReport(); }
    private JdbcStore() { }
}
