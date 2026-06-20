// ================================================================
// 第1行：包声明
// ================================================================
// 这个文件实际在：src/main/java/rocall/Student.java
package rocall;
/**
 * Student 学生类
 */
/**
* @author liujiayi
*/

public class Student {
    /**
     * id：学生的唯一编号
     * 类型：int（整数）
     * 在数据库里是主键（Primary Key），自动递增
     */
    public int id;
    /**
     * name：学生姓名
     * 类型：String（字符串，也就是文本）
     */
    public String name;
    /**
     * studentId：学号
     * 类型：String（字符串）,必须是全数字
     */
    public String studentId;
    
    /**
     * className：班级名称
     * 类型：String（字符串）
     * 作用：存储学生所在的班级，比如"软件1班"
     */
    public String className;
    
    /**
     * calledCount：被点名次数
     * 类型：int（整数）
     * 初始值：0（由数据库默认值控制）
     * 每次点名后，这个数字会 +1
     */
    public int calledCount;
    
    /**
     * correctCount：答对次数
     * 类型：int（整数）
     * 初始值：0（由数据库默认值控制）
     * 只有老师点击"正确"时，这个数字才会 +1
     */
    public int correctCount;
    
    /**
     * getRatio 计算正确率
     * 公式：
     *   正确率 = 答对次数 ÷ 被点名次数 × 100%
     * 
     * @return 正确率（百分比），类型是 double（双精度小数）
     *         比如：60.0 表示 60%
     */
    public double getRatio() {
        // ===== 特殊情况处理 =====
        // 如果一次都没被点名（calledCount == 0）
        // 那么被点名次数是0，不能除以0（数学上不允许）
        // 所以直接返回0，表示正确率为0%
        if (calledCount == 0) {
            return 0;
        }
        return (double) correctCount / calledCount * 100;
    }
}