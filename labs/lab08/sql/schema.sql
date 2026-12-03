-- 由管理员在专用实验实例执行；不包含密码，不接触其他数据库。
CREATE DATABASE IF NOT EXISTS datainsight CHARACTER SET utf8mb4;
USE datainsight;
CREATE TABLE IF NOT EXISTS score_record (
    id BIGINT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    score INT
) ENGINE=InnoDB;
-- 专用于验证自动提交和事务回滚，不影响正式样例数据。
CREATE TABLE IF NOT EXISTS tx_probe (
    id BIGINT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    score INT
) ENGINE=InnoDB;
