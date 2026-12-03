package lab8;

import java.sql.BatchUpdateException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/** 仅在本机专用实验库验证；注入演示只有 SELECT，不执行动态写入。 */
public final class SecurityDemo {
    public static void main(String[] args) throws SQLException {
        demonstrateInjection();
        demonstrateTransaction(false);
        demonstrateTransaction(true);
    }
    private static void demonstrateInjection() throws SQLException {
        String input = "' OR '1'='1";
        String unsafe = "SELECT COUNT(*) FROM score_record WHERE name='" + input + "'";
        System.out.println("[只读注入演示] 姓名输入：" + input);
        System.out.println("不安全 SQL：" + unsafe);
        try (Connection conn = JdbcStore.connect()) {
            int unsafeCount;
            try (Statement statement = conn.createStatement();
                 ResultSet rows = statement.executeQuery(unsafe)) {
                rows.next();
                unsafeCount = rows.getInt(1);
                System.out.println("拼接 SQL 返回 " + unsafeCount + " 条");
            }
            try (PreparedStatement statement = conn.prepareStatement(
                    "SELECT COUNT(*) FROM score_record WHERE name=?")) {
                statement.setString(1, input);
                try (ResultSet rows = statement.executeQuery()) {
                    rows.next();
                    int safeCount = rows.getInt(1);
                    System.out.println("绑定参数返回 " + safeCount + " 条，输入作为姓名整体处理");
                    if (unsafeCount != 6 || safeCount != 0) {
                        throw new IllegalStateException("请先 reset 并运行 demo 导入六条样例记录");
                    }
                }
            }
        }
    }
    private static void demonstrateTransaction(boolean transaction) throws SQLException {
        try (Connection conn = JdbcStore.connect()) {
            try (Statement statement = conn.createStatement()) {
                statement.executeUpdate("DELETE FROM tx_probe");
            }
            conn.setAutoCommit(!transaction);
            List<DataRecord> inputs = List.of(new DataRecord(7001, "第一条", 88),
                    new DataRecord(7001, "重复主键", 92), new DataRecord(7002, "第三条", 76));
            try (PreparedStatement statement = conn.prepareStatement(
                    "INSERT INTO tx_probe(id,name,score) VALUES (?,?,?)")) {
                for (DataRecord input : inputs) {
                    JdbcStore.bind(statement, input);
                    statement.addBatch();
                }
                statement.executeBatch();
                throw new IllegalStateException("应在第二条遇到重复主键");
            } catch (BatchUpdateException ex) {
                if (!"23000".equals(ex.getSQLState()) || ex.getErrorCode() != 1062) throw ex;
                if (transaction) conn.rollback();
                System.out.printf("[%s] 第二条重复主键：SQLState=%s 错误码=%d%n",
                        transaction ? "事务 rollback" : "自动提交", ex.getSQLState(), ex.getErrorCode());
            } catch (SQLException ex) {
                if (transaction) conn.rollback();
                throw ex;
            }
            // 使用另一个连接验证持久化结果，避免只看到当前事务的未提交视图。
            try (Connection check = JdbcStore.connect();
                 PreparedStatement query = check.prepareStatement("SELECT COUNT(*) FROM tx_probe");
                 ResultSet rows = query.executeQuery()) {
                rows.next();
                int persisted = rows.getInt(1);
                System.out.println("另一连接查询 tx_probe：保留 " + persisted + " 条");
                if (persisted != (transaction ? 0 : 1)) {
                    throw new IllegalStateException("事务结果不符合预期，请检查驱动批处理选项");
                }
            }
        }
    }
    private SecurityDemo() { }
}
