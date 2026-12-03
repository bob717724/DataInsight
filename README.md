# DataInsight

Java 应用程序开发课程实验项目，使用 JDK 17。

| 实验 | 内容 | 源码目录 |
| --- | --- | --- |
| 一 | 开发环境、数据类型与成绩计算 | [src](src) |
| 二 | 分支、循环与成绩统计 | [src](src) |
| 三 | DataRecord、Dataset 与对象建模 | [labs/lab03](labs/lab03) |
| 四 | 继承、多态、接口与分析器扩展 | [labs/lab04](labs/lab04) |
| 五 | 异常处理与成绩数据加载 | [labs/lab05](labs/lab05) |
| 六 | CSV 解析、集合与分组统计 | [labs/lab06](labs/lab06) |
| 七 | 多线程并行分析、线程安全与 TCP 聊天室 | [labs/lab07](labs/lab07) |
| 八 | TCP 并发、JDBC 与综合分析 | [labs/lab08](labs/lab08) |

各实验独立编译。在仓库根目录运行以下命令可验证实验一至三。

```sh
mkdir -p build/lab01-lab02 build/lab03
javac -encoding UTF-8 -d build/lab01-lab02 src/*.java
java -cp build/lab01-lab02 DataInsight
java -cp build/lab01-lab02 ScoreCalc
java -cp build/lab01-lab02 GradeDemo
java -cp build/lab01-lab02 LoopDemo
java -cp build/lab01-lab02 ScoreStatistics
java -cp build/lab01-lab02 ClassStatistics
javac -encoding UTF-8 -d build/lab03 labs/lab03/source/*.java labs/lab03/evidence/ModelChecks.java
java -cp build/lab03 DataInsight
java -cp build/lab03 ModelChecks
```

实验四至七的脚本会自动切换到各自的实验目录。

```sh
sh labs/lab04/run.sh base
sh labs/lab04/run.sh full
sh labs/lab05/run.sh
sh labs/lab06/run.sh
sh labs/lab07/run.sh
sh labs/lab07/chat.sh check
```

实验七可在不同终端运行 `sh labs/lab07/chat.sh server 9000` 和
`sh labs/lab07/chat.sh client 127.0.0.1 9000 alice`。启动其他客户端时使用不同昵称。
首行传昵称，输入 `/users` 查看在线名单，输入 `/quit` 退出。

实验八可以直接运行模型检查及本机网络验证。

```sh
sh labs/lab08/run.sh check
sh labs/lab08/run.sh network
```

运行 JDBC 综合演示需要 MySQL 8 和 [Connector/J 8.0.33](https://repo.maven.apache.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar)。将驱动放入 `labs/lab08/lib/`，按 [驱动说明](labs/lab08/lib/驱动说明.txt) 核对。先在专用实验库执行 [schema.sql](labs/lab08/sql/schema.sql)，在本机环境设置 `DB_URL`、`DB_USER` 和 `DB_PASSWORD`，然后运行 `sh labs/lab08/run.sh demo`。执行 `sh labs/lab08/run.sh query` 可复查已提交的记录。
