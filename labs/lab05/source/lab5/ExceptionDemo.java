package lab5;

public class ExceptionDemo {
    public static int returnWithFinally() {
        try {
            System.out.println("try：准备 return 7");
            return 7;
        } finally {
            System.out.println("finally：在方法真正返回之前执行");
        }
    }

    public static void main(String[] args) {
        try {
            Integer.parseInt("abc");
        } catch (NumberFormatException e) {
            System.out.println("已捕获 NumberFormatException：abc 无法转成整数");
        }
        try {
            int[] values = {10, 20};
            System.out.println(values[2]);
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("已捕获 ArrayIndexOutOfBoundsException：数组下标越界");
        }
        try {
            int divisor = 0;
            System.out.println(10 / divisor);
        } catch (ArithmeticException e) {
            System.out.println("已捕获 ArithmeticException：整数除数为 0");
        }
        try {
            String text = null;
            System.out.println(text.length());
        } catch (NullPointerException e) {
            System.out.println("已捕获 NullPointerException：对 null 调用方法");
        }
        System.out.println("四种异常处理后，程序继续运行。");
        int result = returnWithFinally();
        System.out.println("调用方收到返回值：" + result);
    }
}
