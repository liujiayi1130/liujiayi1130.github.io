/**
 * 包名：rocall
 * 遵循阿里巴巴规范，包名全部小写
 */
package rocall;
/**
 * 数据库连接对象，用于建立 Java 程序与 MySQL 数据库之间的通信
 */
import java.sql.Connection;
/**
 * 连接数据库，建立与 MySQL 的通信
 */
import java.sql.DriverManager;
/**
 * 执行 SQL 语句的 JDBC 接口，用于执行不带参数的 SQL 语句
 */
import java.sql.Statement;

/**
 * 执行带参数的预编译 SQL 语句，可有效防止 SQL 注入攻击
 */
import java.sql.PreparedStatement;

/**
 * 存储数据库查询结果集，用于遍历读取数据
 */
import java.sql.ResultSet;

/**
 * 处理 JDBC 操作中的数据库异常
 */
import java.sql.SQLException;

/**
 * 存储学生对象的动态数组，支持自动扩容
 */
import java.util.ArrayList;

/**
 * 集合框架中的列表接口，定义列表的基本操作规范
 */
import java.util.List;

/**
 * StudentDAO 数据库操作类
 *DAO = Data Access Object（数据访问对象）
 * 负责和数据库通信
 * 功能：
 *   创建表 → 程序启动时自动建表
 *   批量导入学生 → 把Excel数据存入数据库
 *   查询所有学生 → 获取学生列表用于点名
 *   更新学生状态 → 记录点名结果（正确/错误）
 *   清空数据 → 删除所有学生
 *   统计人数 → 获取学生总数
 * 把数据库操作和业务逻辑分开，代码更清晰</li>
 * 类的创建者
 * @author liujiayi
 */
public class StudentDAO {
    /**
     * 数据库连接 URL
     * 
     *   jdbc:mysql:→ JDBC连接MySQL的固定前缀
     *   localhost:→ 数据库在本机
     *   3306: → MySQL的默认端口号
     *   pointdb:→ 数据库名称（需要用Navicat 15 for MySQL提前创建）
     *   ?useSSL=false:不使用SSL加密（学习环境
     *   &allowPublicKeyRetrieval=true:→ MySQL 8.0需要，允许获取公钥
     *   &serverTimezone=UTC:→ 设置时区，避免时间错误
     */
    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/pointdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    /**
     * root 是MySQL的超级管理员账号
     */
    private static final String DB_USER = "root";

    /**
     * 数据库密码
     * 你在安装MySQL时设置的密码
     * 如果你设置的密码不是123456，需要改成你自己的
     */
    private static final String DB_PASSWORD = "123456";

    /**
     * MySQL JDBC 驱动类名
     * 这个类在 mysql-connector-java-8.0.28.jar 里
     */
    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    /**
     * 创建学生表的 SQL 语句,这个表也可以先手动创建，也可以类自动创建
     *
     * 表结构（6列）：
     * 
     *   id: INT PRIMARY KEY AUTO_INCREMENT → 主键，自动编号
     *   name VARCHAR(50) → 姓名，最多50个字符
     *   student_id VARCHAR(20) → 学号，最多20个字符
     *   class_name  VARCHAR(50) → 班级，最多50个字符
     *   called_count INT DEFAULT 0 → 被点名次数，默认0
     *   correct_count INT DEFAULT 0 → 答对次数，默认0
     */
    private static final String SQL_CREATE_TABLE =
            "CREATE TABLE IF NOT EXISTS students ("
            + "id INT PRIMARY KEY AUTO_INCREMENT, "
            + "name VARCHAR(50), "
            + "student_id VARCHAR(20), "
            + "class_name VARCHAR(50), "
            + "called_count INT DEFAULT 0, "
            + "correct_count INT DEFAULT 0)";

    /**
     * 插入学生数据的 SQL 语句
     * INSERT INTO 是"插入数据"的命令
     * students 是表名
     * (name, student_id, class_name) 指定要插入哪些列
     * VALUES (?, ?, ?)? 是占位符， 表示要插入的值
     *   防止SQL注入攻击（安全)
     *   预编译SQL，性能更好
     */
    private static final String SQL_INSERT =
            "INSERT INTO students (name, student_id, class_name) VALUES (?, ?, ?)";

    /**
     * 查询所有学生的 SQL 语句
     * SELECT * FROM students → 查询students表的所有列
     * ORDER BY called_count ASC → 按called_count升序排列
     * ASC = Ascending（升序，从小到大）
     * 排在最前面的就是被点名次数最少的
     */
    private static final String SQL_SELECT_ALL =
            "SELECT * FROM students ORDER BY called_count ASC";

    /**
     * 更新学生状态的 SQL 语句
     * UPDATE students → 更新students表
     * SET called_count = called_count + 1 → 点名次数加1
     * correct_count = correct_count + ? → 答对次数加?（1或0）
     * WHERE id = ? → 只更新id等于指定值的行
     * called_count = called_count + 1 是"自增"
     * 意思是：原来的值 + 1，再赋给called_count
     */
    private static final String SQL_UPDATE_STATUS =
            "UPDATE students SET called_count = called_count + 1, "
            + "correct_count = correct_count + ? WHERE id = ?";
    /**
     * 清空学生表的 SQL 语句
     * TRUNCATE TABLE 是"清空表"的命令,若用delete的话需要一行一行删除，速度慢Navicat 15 for MySQL
     * 删除所有行，但表结构还在
     */
    private static final String SQL_TRUNCATE =
            "TRUNCATE TABLE students";

    /**
     * 统计学生人数的 SQL 语句
     * SELECT COUNT(*) FROM students → 统计students表的行数
     * COUNT(*) 是SQL的聚合函数，计算总行数
     */
    private static final String SQL_COUNT =
            "SELECT COUNT(*) FROM students";

    /**
     * 获取数据库连接
     * 步骤：
     *   加载MySQL驱动 → 告诉Java"我要用MySQL"
     *   通过DriverManager获取连接 → 用url、账号、密码去连接数据库
     * @return Connection 数据库连接对象
     * @throws ClassNotFoundException 驱动类未找到（没有加jar包）
     * @throws SQLException 数据库连接失败（数据库没开/密码错了/网络断了）
     */
    private Connection getConnection() throws ClassNotFoundException, SQLException {
        // 第1步：加载MySQL驱动
        Class.forName(JDBC_DRIVER);

        // 第2步：建立连接
        // 连接成功就返回一个Connection对象
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * 创建学生表
     * 在Tomcat启动时，PointServlet的init()方法会调用这个方法
     * 这个方法会自动创建，不用手动去MySQL里建表
     * 如果表已经存在了怎么办？
     * "IF NOT EXISTS" 表示"如果表不存在才创建"
     * 如果已经存在，就不做任何事
     */
    public void createTable() {
        // try-with-resources：自动关闭资源
        // 格式：try (定义资源) { 使用资源 }
        // 资源使用完后会自动调用close()，不用手动写
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // 执行SQL语句
            // stmt.execute() 可以执行任何SQL（建表、插入、更新、删除）
            stmt.execute(SQL_CREATE_TABLE);
        } catch (ClassNotFoundException | SQLException e) {
            // 如果出错，打印错误信息
            // e.printStackTrace() 会把错误堆栈打印到控制台
            // 方便开发者调试，知道哪里出错了
            e.printStackTrace();
        }
    }
    /**
     * 批量导入学生数据
     * 把从Excel读到的学生列表存到数据库
     * 先把所有数据准备好，一次性提交给数据库
     * @param students 学生列表（从Excel读到的）
     */
    public void addStudents(final List<Student> students) {
        // 如果列表为空或null，直接返回，不执行任何操作
        if (students == null || students.isEmpty()) {
            return;
        }
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            // 遍历每个学生
            // for-each循环：从students里一个一个拿出Student对象
            // student 是每次循环取出的当前学生
            for (final Student student : students) {
                // 注意：索引从1开始，不是0！
                ps.setString(1, student.name);
                ps.setString(2, student.studentId);
                ps.setString(3, student.className);
                // addBatch() 把这条SQL加到"批处理队列"
                ps.addBatch();
            }
            // 执行批处理 executeBatch() 一次性执行所有SQL
            ps.executeBatch();
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取所有学生列表
     * 从数据库查出所有学生
     * 按点名次数从少到多排序（公平点名用）
     * 步骤：
     *   连接数据库
     *   执行SELECT查询
     *   把每行数据转成Student对象
     *   把所有Student对象放入列表
     *   返回列表
     *
     * @return 学生列表（List&lt;Student&gt;）
     */
    public List<Student> getAllStudents() {
        // 创建空列表，用来存放查到的学生
        // ArrayList 是动态数组，可以自动扩容
        final List<Student> students = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL_SELECT_ALL)) {
            // 遍历结果集
            // rs.next() 的作用：
            //   1. 移动到下一行
            //   2. 如果有下一行返回true，没有返回false
            while (rs.next()) {
                // 创建Student对象
                final Student student = new Student();
                // 从结果集取数据
                // rs.getInt("id") → 取当前行的"id"列，转成int
                // rs.getString("name") → 取当前行的"name"列，转成String
                // 注意：列名要和数据库里的一致！
                student.id = rs.getInt("id");
                student.name = rs.getString("name");
                student.studentId = rs.getString("student_id");
                student.className = rs.getString("class_name");
                student.calledCount = rs.getInt("called_count");
                student.correctCount = rs.getInt("correct_count");
                // 加入列表
                students.add(student);
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        // 返回查到的所有学生
        return students;
    }
    /**
     * 更新学生点名状态
     *   每次点名后调用，记录点名结果
     *   被点名次数 +1（不管答对还是答错
     *   如果答对了，答对次数 +1
     * @param id      学生ID（用来定位要更新哪个学生）
     * @param correct 是否答对（true=答对，false=答错）
     */
    public void updateStudent(final int id, final boolean correct) {

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATUS)) {
            // 设置占位符的值
            // SQL_UPDATE_STATUS 中的第1个? → correct ? 1 : 0
            //   如果 correct 是 true，填1（答对了）
            //   如果 correct 是 false，填0（答错了）
            ps.setInt(1, correct ? 1 : 0);
            //SQL_UPDATE_STATUS中的 第2个? → 学生ID，要更新的学生
            ps.setInt(2, id);
            // 执行更新
            // 返回受影响的行数
            ps.executeUpdate();

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 清空所有学生数据
     * 删除所有学生数据，但保留表结构
     * 速度更快且重置自增 ID为0
     */
    public void clearAll() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            // 执行清空操作
            stmt.execute(SQL_TRUNCATE);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }
    /**
     * 获取学生总人数
     * 作用：统计students表有多少行（多少学生）
     * @return 学生人数（int）
     */
    public int getCount() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL_COUNT)) {
            // 移动到第一行（只有一行）
            if (rs.next()) {
                // 取出计数
                // rs.getInt(1) 取第一列的值
                // 只有一列，就是 COUNT(*) 的结果
                return rs.getInt(1);
            }

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        // 如果出错，返回0
        return 0;
    }
}