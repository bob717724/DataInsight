package lab5;

public final class DemoData {
    private DemoData() { }

    public static String[] sample() {
        return new String[] {
            "2023001,张三,88", "2023004,赵六,abc",
            "2023005,钱七,", "2023006,孙八,150", "2023002,李四,92"
        };
    }

    public static String[] extended() {
        return new String[] {
            " 2023010 , 周九 , 0 ", "2023011,吴十,100",
            "2023012,郑十一,60", "2023013,王十二,59",
            null, "", "2023014,缺分,", "2023015,,80", ",缺学号,80",
            "2023016,非数,abc", "2023017,负分,-1", "2023018,高分,101",
            "abc,坏学号,80", "2023019,多字段,80,extra", "2023020,恢复正常,90"
        };
    }
}
