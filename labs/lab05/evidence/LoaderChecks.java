package lab5;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import lab5.InvalidDataException.Reason;

public class LoaderChecks {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static InvalidDataException rejects(String line, Reason reason) {
        try { RobustLoader.parseLine(line); }
        catch (InvalidDataException e) {
            check(e.getReason() == reason, "失败分类错误");
            check(e.getMessage().startsWith(reason.getLabel()), "缺少中文原因");
            return e;
        }
        throw new AssertionError("非法行未被拒绝");
    }

    public static void main(String[] args) throws InvalidDataException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try (PrintStream capture = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            ExceptionDemo.main(new String[0]);
        } finally {
            System.setOut(original);
        }
        String output = buffer.toString(StandardCharsets.UTF_8);
        for (String type : new String[]{"NumberFormatException",
                "ArrayIndexOutOfBoundsException", "ArithmeticException", "NullPointerException"}) {
            check(output.contains("已捕获 " + type), "缺少异常演示");
        }
        check(output.indexOf("try：") < output.indexOf("finally："), "finally 顺序");
        check(output.indexOf("finally：") < output.indexOf("调用方收到返回值：7"), "返回顺序");
        System.out.println("[通过] 四种异常被分别捕获；finally 在返回前执行");

        DataRecord zero = RobustLoader.parseLine(" 1 , 张三 , 0 ");
        check(zero.getId() == 1 && zero.getName().equals("张三") && zero.getScore() == 0,
                "去空格与零分");
        check(RobustLoader.parseLine("2,李四,100").getScore() == 100, "100 分边界");
        rejects("3,王五,-1", Reason.OUT_OF_RANGE);
        rejects("4,赵六,101", Reason.OUT_OF_RANGE);
        System.out.println("[通过] 去除字段空格；0/100 合法，-1/101 越界");

        for (String line : new String[]{null, "", "   ", "1,张三", "1,张三,", "1,,80", ",张三,80"}) {
            rejects(line, Reason.MISSING_FIELD);
        }
        rejects("1,张三,80,extra", Reason.WRONG_FIELD_COUNT);
        System.out.println("[通过] null、空行、缺少字段、末尾空字段及多余字段");

        InvalidDataException badScore = rejects("1,张三,abc", Reason.NON_NUMERIC_SCORE);
        InvalidDataException badId = rejects("abc,张三,80", Reason.INVALID_ID);
        check(badScore.getCause() instanceof NumberFormatException, "成绩异常链");
        check(badId.getCause() instanceof NumberFormatException, "学号异常链");
        System.out.println("[通过] 错误学号独立分类，保留底层 NumberFormatException");

        LoadResult sample = RobustLoader.loadData(DemoData.sample());
        check(sample.getSuccessCount() == 2 && sample.getFailureCount() == 3, "示例总数");
        check(sample.getReasonCount(Reason.MISSING_FIELD) == 1
                && sample.getReasonCount(Reason.NON_NUMERIC_SCORE) == 1
                && sample.getReasonCount(Reason.OUT_OF_RANGE) == 1, "示例分类");
        check(sample.getRecords().get(1).getScore() == 92, "异常后继续加载");
        check(sample.getErrors().get(0).startsWith("第 2 行跳过"), "行号");
        System.out.println("[通过] 课程示例成功 2、失败 3，三类错误各 1 次");

        LoadResult extended = RobustLoader.loadData(DemoData.extended());
        check(extended.getSuccessCount() == 5 && extended.getFailureCount() == 10, "扩展总数");
        int[] expected = {5, 1, 2, 1, 1};
        int sum = 0;
        for (Reason reason : Reason.values()) {
            int count = extended.getReasonCount(reason);
            check(count == expected[reason.ordinal()], "扩展分类");
            sum += count;
        }
        check(sum == extended.getFailureCount(), "分类总和");
        check(extended.getRecords().get(4).getName().equals("恢复正常"), "最后一行仍加载");
        System.out.println("[通过] 扩展数据成功 5、失败 10，分类总和一致，末行正常加载");

        LoadResult empty = RobustLoader.loadData(new String[0]);
        LoadResult bad = RobustLoader.loadData(new String[]{null, "1,张三,abc"});
        check(empty.getSuccessCount() == 0 && empty.getFailureCount() == 0, "空数组");
        check(bad.getSuccessCount() == 0 && bad.getFailureCount() == 2, "全部非法");
        System.out.println("[通过] 空数组与全非法数据集正常返回");
        System.out.println("全部 7 组验证通过。");
    }
}
