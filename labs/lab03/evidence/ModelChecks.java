public class ModelChecks {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void close(double actual, double expected) {
        check(Math.abs(actual - expected) < 1e-9, "数值不符: " + actual);
    }

    private static void expect(Class<? extends RuntimeException> type,
                               Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            check(type.isInstance(e), "异常类型不符");
            return;
        }
        throw new AssertionError("预期出现 " + type.getSimpleName());
    }

    public static void main(String[] args) {
        DataRecord first = new DataRecord(1L, "甲", 88);
        DataRecord second = new DataRecord(2L, "乙");
        check(first.getId() == 1L && first.getName().equals("甲"), "全参构造");
        check(second.getScore() == 0, "默认成绩");
        first.setId(10L);
        first.setName("甲同学");
        check(first.getId() == 10L && first.getName().equals("甲同学"), "访问器");
        check(DataRecord.getCount() == 2, "构造委托重复计数");
        System.out.println("[通过] 两种构造方法、访问器及对象计数");

        first.setScore(-1);
        first.setScore(101);
        check(first.getScore() == 88, "非法修改应保留旧值");
        DataRecord invalid = new DataRecord(3L, "丙", 120);
        check(invalid.getScore() == 0, "非法初始成绩应保留默认 0");
        System.out.println("[通过] -1、101、120 校验与原值保留");

        for (int s = 0; s <= 100; s++) {
            second.setScore(s);
            String expected = s < 60 ? "D" : s < 80 ? "C" : s < 90 ? "B" : "A";
            check(second.grade().equals(expected), "等级: " + s);
            check(second.isPass() == (s >= 60), "及格: " + s);
        }
        System.out.println("[通过] 0 至 100 全部整数成绩的等级与及格判断");

        int[] scores = {88, 92, 76, 59, 0, 95};
        DataRecord[] sample = new DataRecord[scores.length];
        for (int i = 0; i < scores.length; i++) {
            sample[i] = new DataRecord(100L + i, "样例", scores[i]);
        }
        Dataset data = new Dataset(sample);
        close(data.average(), 410.0 / 6);
        check(data.max() == 95 && data.min() == 0 && data.passCount() == 4, "样例统计");
        close(data.passRate(), 400.0 / 6);
        check(data.size() == 6, "数据量");
        System.out.println("[通过] 主程序样例的全部统计指标");

        Dataset one = new Dataset(new DataRecord[]{new DataRecord(20L, "单人", 60)});
        close(one.average(), 60);
        close(one.passRate(), 100);
        check(one.min() == 60 && one.max() == 60 && one.passCount() == 1, "单元素");
        Dataset zero = new Dataset(new DataRecord[]{invalid});
        close(zero.average(), 0);
        close(zero.passRate(), 0);
        check(zero.min() == 0 && zero.max() == 0, "零分记录");
        System.out.println("[通过] 单元素、60 分及格边界与零分数据集");

        Dataset empty = new Dataset(new DataRecord[0]);
        check(empty.size() == 0 && empty.passCount() == 0, "空集计数");
        expect(IllegalStateException.class, () -> empty.average());
        expect(IllegalStateException.class, () -> empty.max());
        expect(IllegalStateException.class, () -> empty.min());
        expect(IllegalStateException.class, () -> empty.passRate());
        expect(IllegalArgumentException.class, () -> new Dataset(null));
        expect(IllegalArgumentException.class, () -> new Dataset(new DataRecord[]{null}));
        check(Dataset.getCount() == 4, "失败构造不应计数");
        System.out.println("[通过] 空集保护、null 拒绝及数据集计数");

        int before = DataRecord.getCount();
        DataRecord a = new DataRecord(30L, "引用测试", 88);
        DataRecord b = a;
        check(DataRecord.getCount() == before + 1, "复制引用不创建对象");
        b.setScore(95);
        check(a == b && a.getScore() == 95, "共享对象修改");
        b = new DataRecord(31L, "新对象", 60);
        check(a != b && a.getScore() == 95 && b.getScore() == 60, "重新赋值");
        System.out.println("[通过] 共享引用修改与引用重新赋值的区别");

        DataRecord original = sample[0];
        sample[0] = new DataRecord(40L, "替换槽位", 0);
        close(data.average(), 410.0 / 6);
        original.setScore(100);
        close(data.average(), 422.0 / 6);
        System.out.println("[通过] 数组槽位隔离及记录对象共享语义");
        System.out.println("全部 8 组验证通过。");
    }
}
