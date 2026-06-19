/**
 * ================================================================
 * 第1行：包声明
 * ================================================================
 * package 是Java关键字，意思是"这个文件属于哪个文件夹"
 * rocall 是包名，就像电脑里的文件夹名字
 * 这个文件实际在：src/main/java/rocall/PointServlet.java
 */
package rocall;

/**
 * ================================================================
 * 第3-18行：导入语句（Import）
 * ================================================================
 * import 是"导入"的意思，告诉Java要用到哪些别人写好的工具
 * 就像你要用螺丝刀，得先去工具箱里拿
 * 
 * 导入顺序：JDK核心库 → Servlet API → 第三方库
 */
import java.io.IOException; // 处理输入输出异常（比如文件读写失败）
import java.io.InputStream; // 输入流，用来读取文件内容（Excel文件）
import java.io.BufferedInputStream; // 缓冲输入流，支持标记和重置（用于判断文件格式）
import java.util.ArrayList; // 动态数组，可以自动变长（存学生列表）
import java.util.List; // 列表接口，ArrayList的父接口
import java.util.Random; // 随机数生成器（点名时随机选学生）

import javax.servlet.ServletException; // Servlet异常
import javax.servlet.annotation.MultipartConfig; // 文件上传注解
import javax.servlet.annotation.WebServlet; // Servlet路径注解
import javax.servlet.http.HttpServlet; // HttpServlet父类
import javax.servlet.http.HttpServletRequest; // 请求对象（前端发来的数据）
import javax.servlet.http.HttpServletResponse; // 响应对象（返回给前端的数据）
import javax.servlet.http.HttpSession; // 会话对象（存用户状态）
import javax.servlet.http.Part; // 上传的文件

import org.apache.poi.hssf.usermodel.HSSFWorkbook; // 读取 .xls 格式
import org.apache.poi.poifs.filesystem.FileMagic; // 判断文件类型
import org.apache.poi.ss.usermodel.Cell; // Excel单元格
import org.apache.poi.ss.usermodel.DateUtil; // Excel日期工具
import org.apache.poi.ss.usermodel.Row; // Excel行
import org.apache.poi.ss.usermodel.Sheet; // Excel工作表
import org.apache.poi.ss.usermodel.Workbook; // Excel工作簿（父接口）
import org.apache.poi.xssf.usermodel.XSSFWorkbook; // 读取 .xlsx 格式

/**
 * ================================================================
 * 第20-23行：@WebServlet 注解
 * ================================================================ @WebServlet("/PointServlet")
 * 告诉Tomcat： 当用户访问 /PointServlet 时，由这个类来处理
 * 
 * 相当于在web.xml里配置了<servlet-mapping> 用注解的好处：不用写web.xml，代码更简洁
 */
@WebServlet("/PointServlet")

/**
 * ================================================================
 * 第24-27行：@MultipartConfig 注解
 * ================================================================
 * 
 * @MultipartConfig 告诉Tomcat： 这个Servlet要处理文件上传（接收 multipart/form-data 请求）
 * 
 *                  如果不加这个注解，req.getPart() 会报错，打开excel ，导入数据库是
 *                  时，告诉tomcat需要支持文件的上传 因为Tomcat默认不支持文件上传
 */
@MultipartConfig

/**
 * ================================================================ 第29-34行：类的声明
 * ================================================================ public class
 * PointServlet extends HttpServlet
 * 
 * public → 公开的，其他类可以访问 class → 表示这是一个类 PointServlet → 类名，首字母大写 extends
 * HttpServlet → 继承 HttpServlet 父类
 * 
 * @author Administrator 继承就是"儿子继承父亲"，PointServlet 拥有 HttpServlet 的所有功能
 *         我们只需要重写需要的方法（doGet、doPost、init）
 */
public class PointServlet extends HttpServlet {

	/**
	 * ================================================================ 第36行：序列化版本号
	 * ================================================================ private →
	 * 私有的，只有这个类自己能访问 static → 静态的，属于类本身，不需要创建对象 final → 最终的，一旦赋值就不能修改 long → 长整数类型
	 * 1L → 值是1，L表示这是一个long类型
	 * 
	 * 什么是序列化？ 把对象转换成字节流，可以保存到文件或网络传输
	 * 
	 * 为什么要有这个？ Servlet类可能会被序列化（比如保存到session） 如果没有这个版本号，类修改后可能无法反序列化
	 * 
	 * 新手理解：固定写法，加上就行，不用深究
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * ================================================================ 第39-41行：常量定义
	 * ================================================================
	 * FAIL_THRESHOLD = 3 连续未答对阈值 当连续3个人都没答对时，第4个人从"学霸"里选 你可以改成5或10，看你想多快启用智能点名
	 * 
	 * MAX_CHECK_COLUMNS = 5 判断Excel空行时，检查前5列是否都为空
	 */
	private static final int FAIL_THRESHOLD = 3;
	private static final int MAX_CHECK_COLUMNS = 5;

	/**
	 * ================================================================
	 * 第44-101行：action 参数常量
	 * ================================================================ 这些是前端传过来的
	 * action 参数值 为什么要定义成常量？ 1. 避免硬编码（万一写错了，编译时就能发现） 2. 统一管理，方便修改
	 */
	/**
	 * action 参数值：点名
	 */
	private static final String ACTION_POINT = "point";

	/**
	 * action 参数值：统计信息
	 */
	private static final String ACTION_STATS = "getStats";

	/**
	 * action 参数值：学生人数
	 */
	private static final String ACTION_COUNT = "getCount";

	/**
	 * action 参数值：导入 Excel
	 */
	private static final String ACTION_IMPORT = "importExcel";

	/**
	 * action 参数值：更新回答状态
	 */
	private static final String ACTION_UPDATE = "updateStatus";

	/**
	 * action 参数值：清空所有
	 */
	private static final String ACTION_CLEAR = "clearAll";

	/**
	 * 状态参数值：正确
	 */
	private static final String STATUS_CORRECT = "correct";

	/**
	 * Session 属性名：当前学生 ID
	 */
	private static final String SESSION_CURRENT_ID = "currentId";

	/**
	 * Session 属性名：连续未答对人数
	 */
	private static final String SESSION_FAIL_COUNT = "failCount";

	/**
	 * 响应 JSON 字段名：成功标识
	 */
	private static final String JSON_SUCCESS = "success";

	/**
	 * 响应 JSON 字段名：消息
	 */
	private static final String JSON_MSG = "msg";

	/**
	 * 响应 JSON 字段名：学生对象
	 */
	private static final String JSON_STUDENT = "student";

	/**
	 * 响应 JSON 字段名：学生列表
	 */
	private static final String JSON_STUDENTS = "students";

	/**
	 * Excel表头关键字常量
	 */
	/**
	 * Excel 表头关键字：姓名列
	 */
	private static final String HEADER_NAME = "姓名";

	/**
	 * Excel 表头关键字：名字列
	 */
	private static final String HEADER_NAME_ALT = "名字";

	/**
	 * Excel 表头关键字：name 列（英文）
	 */
	private static final String HEADER_NAME_EN = "name";

	/**
	 * Excel 表头关键字：学号列
	 */
	private static final String HEADER_ID = "学号";

	/**
	 * Excel 表头关键字：编号列
	 */
	private static final String HEADER_ID_ALT = "编号";

	/**
	 * Excel 表头关键字：id 列（英文）
	 */
	private static final String HEADER_ID_EN = "id";

	/**
	 * Excel 表头关键字：studentid 列（英文全称）
	 */
	private static final String HEADER_ID_EN_FULL = "studentid";

	/**
	 * Excel 表头关键字：班级列
	 */
	private static final String HEADER_CLASS = "班级";

	/**
	 * Excel 表头关键字：班列
	 */
	private static final String HEADER_CLASS_ALT = "班";

	/**
	 * Excel 表头关键字：class 列（英文）
	 */
	private static final String HEADER_CLASS_EN = "class";

	/**
	 * ================================================================
	 * 第103行：创建DAO对象
	 * ================================================================ StudentDAO
	 * dao = new StudentDAO();
	 * 
	 * 创建StudentDAO对象，用来操作数据库
	 * 
	 * 什么是DAO？ DAO = Data Access Object（数据访问对象） 专门负责和数据库打交道的类
	 * 
	 * 为什么要把数据库操作单独放到DAO里？ 1. 代码分工明确：Servlet只管接收请求、返回结果 2. 数据库操作统一管理，方便修改 3.
	 * 可以复用：其他类也可以用这个DAO
	 */
	private final StudentDAO dao = new StudentDAO();

	/**
	 * ================================================================
	 * 第106-115行：init() 初始化方法
	 * ================================================================
	 * 
	 * @Override 表示"重写"父类的方法 父类HttpServlet也有init()方法，我们重写它 就像儿子把父亲的方法重新实现一遍
	 * 
	 *           throws ServletException 表示"可能会抛出Servlet异常" 如果出错了，交给Tomcat处理
	 * 
	 *           什么时候执行？ Tomcat启动时，第一次加载这个Servlet时自动执行
	 * 
	 *           作用： 在Tomcat启动时创建数据库表（如果不存在）
	 * 
	 *           就像饭店开门前，先把桌子摆好
	 */
	@Override
	public void init() throws ServletException {
		// 调用DAO的createTable()方法，创建学生表
		// 如果表已存在，不会重复创建
		dao.createTable();
	}

	/**
	 * ================================================================
	 * 第118-147行：doGet() 处理GET请求
	 * ================================================================ protected →
	 * 受保护的，子类可以访问 final → 参数不可修改 HttpServletRequest req → 请求对象，包含前端传来的所有数据
	 * HttpServletResponse resp → 响应对象，用来返回数据给前端 throws IOException → 可能会抛出IO异常
	 * 
	 * GET请求的特点： 获取数据，不修改数据 1. 参数在URL里，比如：?action=point 2. 用于"获取"数据，不修改数据 3.
	 * 有长度限制（浏览器限制）
	 * 
	 * 支持的action： - point → 点名（返回一个学生） - getStats → 获取统计信息（返回所有学生数据） - getCount →
	 * 获取学生人数（返回人数）
	 */
	@Override
	protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws IOException {

		/**
		 * ================================================================
		 * 第128-130行：设置编码（支持中文）
		 * ================================================================
		 * req.setCharacterEncoding("UTF-8") 设置请求的编码 → 这样前端传过来的中文就不会乱码
		 * 
		 * resp.setCharacterEncoding("UTF-8") 设置响应的编码 → 这样返回给前端的中文就不会乱码
		 * 
		 * resp.setContentType("application/json;charset=UTF-8") →
		 * 告诉前端：返回的是JSON数据，用UTF-8编码
		 */
		req.setCharacterEncoding("UTF-8");
		resp.setCharacterEncoding("UTF-8");
		resp.setContentType("application/json;charset=UTF-8");

		/**
		 * ================================================================
		 * 第133行：获取前端传过来的参数
		 * ================================================================
		 * req.getParameter("action") 获取URL中的action参数 比如前端访问：PointServlet?action=point
		 * 这里 action 就等于 "point"
		 */

		final String action = req.getParameter("action");

		/**
		 * ================================================================
		 * 第136-146行：根据action分发请求
		 * ================================================================
		 * 根据不同的action调用不同的处理方法 这就是"路由"的概念
		 */
		if (ACTION_POINT.equals(action)) {
			handlePoint(req, resp);
			return;
		}

		if (ACTION_STATS.equals(action)) {
			handleStats(resp);
			return;
		}

		if (ACTION_COUNT.equals(action)) {
			handleCount(resp);
		}
	}

	/**
	 * ================================================================
	 * 第150-179行：doPost() 处理POST请求
	 * ================================================================ POST请求的特点：
	 * 1. 参数在请求体里，不在URL里 2. 用于"提交"数据，会修改数据 3. 没有长度限制 4. 适合上传文件、提交表单
	 * 
	 * 支持的action： 修改数据的，用post
	 * 
	 * - importExcel → 导入Excel文件 - updateStatus → 更新回答状态（正确/错误） - clearAll → 清空所有数据
	 */
	@Override
	protected void doPost(final HttpServletRequest req, final HttpServletResponse resp)
			throws IOException, ServletException {

		// 设置编码（支持中文）
		req.setCharacterEncoding("UTF-8");
		resp.setCharacterEncoding("UTF-8");
		resp.setContentType("application/json;charset=UTF-8");

		final String action = req.getParameter("action");

		if (ACTION_IMPORT.equals(action)) {
			handleImportExcel(req, resp);
			return;
		}

		if (ACTION_UPDATE.equals(action)) {
			handleUpdateStatus(req, resp);
			return;
		}

		if (ACTION_CLEAR.equals(action)) {
			handleClearAll(req, resp);
		}
	}

	// ================================================================
	// 业务方法：点名
	// ================================================================

	/**
	 * ================================================================
	 * 第184-205行：handlePoint() 处理点名请求
	 * ================================================================ private →
	 * 私有的，只有这个类内部可以调用 void → 没有返回值（直接通过resp返回数据）
	 * 
	 * 点名策略： 1. 从数据库获取所有学生 2. 获取连续未答对人数（从session中取） 3. 根据连续未答对人数选择点名策略 - 未答对人数 <
	 * 3：公平点名（选被点名次数最少的人） - 未答对人数 >= 3：智能点名（选答对次数最多的人） 4. 把选中的学生ID存到session（回答问题时用）
	 * 5. 返回JSON给前端
	 */
	private void handlePoint(final HttpServletRequest req, final HttpServletResponse resp) throws IOException {

		// ---- 1. 从数据库获取所有学生 ----
		final List<Student> students = dao.getAllStudents();

		// ---- 2. 如果没有学生，返回错误 ----
		if (students.isEmpty()) {
			// buildErrorJson() 构造错误信息的JSON
			resp.getWriter().write(buildErrorJson("没有学生"));
			return;
		}

		// ---- 3. 获取session和连续未答对人数 ----
		// 获取当前用户的会话
		final HttpSession session = req.getSession();
		Integer failCount = (Integer) session.getAttribute(SESSION_FAIL_COUNT);

		// 如果之前没有存过，初始化为0
		if (failCount == null) {
			failCount = 0;
		}

		// ---- 4. 根据策略选择学生 ----
		final Student selected = selectStudent(students, failCount);

		// ---- 5. 把选中的学生ID存到session ----
		// 等会儿回答问题时，知道是谁被点名了
		session.setAttribute(SESSION_CURRENT_ID, selected.id);

		// ---- 6. 返回JSON给前端 ----
		resp.getWriter().write(buildPointJson(selected, failCount));
	}

	/**
	 * ================================================================
	 * 第208-217行：selectStudent() 根据策略选择学生
	 * ================================================================
	 * 
	 * @param students  所有学生列表
	 * @param failCount 连续未答对人数
	 * @return 选中的学生
	 * 
	 *         策略判断： failCount < FAIL_THRESHOLD（3）→ 公平点名 failCount >=
	 *         FAIL_THRESHOLD（3）→ 智能点名
	 */
	private Student selectStudent(final List<Student> students, final int failCount) {

		// 如果连续未答对人数 < 3，用公平点名
		if (failCount < FAIL_THRESHOLD) {
			return selectByLeastCalled(students);
		} else {
			// 否则用智能点名
			return selectByMostCorrect(students);
		}
	}

	/**
	 * ================================================================
	 * 第220-239行：selectByLeastCalled() 公平点名
	 * ================================================================
	 * 作用：选被点名次数最少的人（保证每个人机会均等）
	 * 
	 * 算法： 1. 先找出所有学生中被点名次数的最小值 2. 找出所有点名次数等于最小值的候选人 3. 从候选人中随机选一个
	 */
	private Student selectByLeastCalled(final List<Student> students) {

		// ---- 1. 找被点名次数的最小值 ----
		// 先假设第一个学生是最少的，students 列表的第1行的学生，
		int minCalled = students.get(0).calledCount;

		// 遍历所有学生，找最小值
		for (final Student s : students) {
			if (s.calledCount < minCalled) {
				// 更新最小值
				minCalled = s.calledCount;
			}
		}

		// ---- 2. 找出所有等于最小值的候选人 ----
		final List<Student> candidates = new ArrayList<>();

		for (final Student s : students) {
			if (s.calledCount == minCalled) {
				// 加入候选名单
				candidates.add(s);
			}
		}

		// ---- 3. 从候选人中随机选一个 ----
		// Random().nextInt(candidates.size()) 生成0到(候选人数-1)的随机数
		return candidates.get(new Random().nextInt(candidates.size()));
	}

	/**
	 * ================================================================
	 * 第242-261行：selectByMostCorrect() 智能点名
	 * ================================================================
	 * 作用：选答对次数最多的人（"学霸优先"）
	 * 
	 * 什么时候用？ 连续3个人都没答对时启用
	 * 
	 * 算法： 1. 先找出所有学生中答对次数的最大值 2. 找出所有答对次数等于最大值的候选人 3. 从候选人中随机选一个
	 */
	private Student selectByMostCorrect(final List<Student> students) {

		// ---- 1. 找答对次数的最大值 ----
		int maxCorrect = students.get(0).correctCount;

		for (final Student s : students) {
			if (s.correctCount > maxCorrect) {
				// 更新最大值
				maxCorrect = s.correctCount;
			}
		}

		// ---- 2. 找出所有等于最大值的候选人 ----
		final List<Student> candidates = new ArrayList<>();

		for (final Student s : students) {
			if (s.correctCount == maxCorrect) {
				candidates.add(s);
			}
		}

		// ---- 3. 从候选人中随机选一个 ----
		return candidates.get(new Random().nextInt(candidates.size()));
	}

	/**
	 * ================================================================
	 * 第264-280行：buildErrorJson() 构造错误JSON
	 * ================================================================
	 * 作用：把错误消息包装成JSON格式
	 * 
	 * 返回格式：{"success":false,"msg":"没有学生"}
	 * 
	 * @param msg 错误消息
	 * @return JSON字符串
	 */
	private String buildErrorJson(final String msg) {
		return "{\"" + JSON_SUCCESS + "\":false,\"" + JSON_MSG + "\":\"" + msg + "\"}";
	}

	/**
	 * ================================================================
	 * 第283-298行：buildPointJson() 构造点名结果JSON
	 * ================================================================
	 * 作用：把选中的学生和点名状态包装成JSON格式
	 * 
	 * 返回格式：
	 * {"success":true,"student":{"id":1,"name":"张三",...},"failCount":2,"isSmart":false}
	 * 
	 * @param selected  被选中的学生
	 * @param failCount 连续未答对人数
	 * @return JSON字符串
	 */
	private String buildPointJson(final Student selected, final int failCount) {

		// isSmart = true 表示当前启用了"智能点名"
		final boolean isSmart = (failCount >= FAIL_THRESHOLD);

		return "{\"" + JSON_SUCCESS + "\":true,\"" + JSON_STUDENT + "\":{" + "\"id\":" + selected.id + ","
				+ "\"name\":\"" + selected.name + "\"," + "\"studentId\":\"" + selected.studentId + "\","
				+ "\"className\":\"" + selected.className + "\"," + "\"calledCount\":" + selected.calledCount + ","
				+ "\"correctCount\":" + selected.correctCount + "," + "\"failCount\":" + failCount + ","
				+ "\"isSmart\":" + isSmart + "}}";
	}

	// ================================================================
	// 业务方法：统计信息
	// ================================================================

	/**
	 * ================================================================
	 * 第303-329行：handleStats() 处理统计信息请求
	 * ================================================================
	 * 作用：返回所有学生的数据（姓名、学号、班级、点名次数、答对次数、正确率）
	 * 
	 * 数据格式： {"success":true,"students":[{"name":"张三",...},...]}
	 * 
	 * 前端会把这些数据渲染成表格
	 */
	private void handleStats(final HttpServletResponse resp) throws IOException {

		// ---- 1. 从数据库获取所有学生 ----
		final List<Student> list = dao.getAllStudents();

		// ---- 2. 构建JSON字符串 ----
		final StringBuilder json = new StringBuilder();
		json.append("{\"" + JSON_SUCCESS + "\":true,\"" + JSON_STUDENTS + "\":[");

		// 遍历每个学生，添加到JSON中
		for (int i = 0; i < list.size(); i++) {
			final Student s = list.get(i);

			json.append("{");
			json.append("\"name\":\"").append(s.name).append("\",");
			json.append("\"studentId\":\"").append(s.studentId).append("\",");
			json.append("\"className\":\"").append(s.className).append("\",");
			json.append("\"calledCount\":").append(s.calledCount).append(",");
			json.append("\"correctCount\":").append(s.correctCount).append(",");
			// 调用计算正确率的方法
			json.append("\"ratio\":").append(s.getRatio());
			json.append("}");

			// 如果不是最后一个，加逗号
			if (i < list.size() - 1) {
				json.append(",");
			}
		}

		json.append("]}");

		// ---- 3. 返回JSON给前端 ----
		resp.getWriter().write(json.toString());
	}

	// ================================================================
	// 业务方法：学生人数
	// ================================================================

	/**
	 * ================================================================
	 * 第334-342行：handleCount() 处理学生人数请求
	 * ================================================================ 作用：返回学生总人数
	 * 
	 * 返回格式：{"success":true,"count":5}
	 * 
	 * 前端会在页面顶部显示"共 5 人"
	 */
	private void handleCount(final HttpServletResponse resp) throws IOException {

		final int count = dao.getCount();
		resp.getWriter().write("{\"" + JSON_SUCCESS + "\":true,\"count\":" + count + "}");
	}

	// ================================================================
	// 业务方法：导入Excel
	// ================================================================

	/**
	 * ================================================================
	 * handleImportExcel() 处理Excel导入请求
	 * ================================================================
	 * 作用：接收前端上传的Excel文件，解析后存入数据库
	 * 
	 * 支持两种格式： - .xls（旧版Excel 97-2003）用 HSSFWorkbook 读取 - .xlsx（新版Excel 2007+）用
	 * XSSFWorkbook 读取
	 * 
	 * 流程： 1. 获取上传的文件 2. 判断文件格式（.xls 还是 .xlsx） 3. 用对应的Workbook读取 4. 智能识别表头列位置 5.
	 * 读取数据，创建学生对象 6. 存入数据库 7. 返回成功消息
	 */
	private void handleImportExcel(final HttpServletRequest req, final HttpServletResponse resp)
			throws IOException, ServletException {

		// ---- 1. 获取上传的文件 ----
		// req.getPart("excelFile") 获取前端上传的文件
		// "excelFile" 对应前端 FormData 中 append 的名字
		final Part file = req.getPart("excelFile");

		// ---- 2. 如果没有文件，返回错误 ----
		if (file == null) {
			resp.getWriter().write(buildErrorJson("请选择文件"));
			return;
		}

		try {
			// ---- 3. 解析Excel文件 ----
			final List<Student> students = parseExcelFile(file);

			// ---- 4. 导入数据库 ----
			importStudents(students, resp);

		} catch (final IllegalArgumentException e) {
			// ---- 5. 表头格式错误：返回友好提示 ----
			// 捕获 IllegalArgumentException（表头格式错误）
			// 直接返回错误信息，不打印堆栈
			resp.getWriter().write(buildErrorJson(e.getMessage()));

		} catch (final Exception e) {
			// ---- 6. 其他错误：返回错误信息 ----
			e.printStackTrace();
			resp.getWriter().write(buildErrorJson("导入失败：" + e.getMessage()));
		}
	}

	/**
	 * ================================================================
	 * parseExcelFile() 解析Excel文件
	 * ================================================================
	 * 作用：读取Excel文件，把数据转换成学生列表
	 * 
	 * @param file 上传的文件
	 * @return 学生列表
	 * @throws IOException IO异常
	 * 
	 *                     核心逻辑： 1. 判断文件是 .xls 还是 .xlsx 2. 用对应的Workbook读取 3.
	 *                     获取第一个工作表 4. 识别表头列位置 5. 读取数据行
	 */
	private List<Student> parseExcelFile(final Part file) throws IOException {

		// ---- 1. 判断文件格式 ----
		// 用BufferedInputStream包装，支持mark()和reset()
		final InputStream is = new BufferedInputStream(file.getInputStream());
		// FileMagic.valueOf() 读取文件头，判断文件类型
		// OLE2 → .xls格式，OOXML → .xlsx格式
		final boolean isOldExcel = (FileMagic.valueOf(is) == FileMagic.OLE2);
		is.close(); // 关闭流

		// 重新获取输入流（因为上面已经读过了）
		final InputStream inputStream = new BufferedInputStream(file.getInputStream());
		final Workbook workbook;

		// ---- 2. 根据格式选择不同的Workbook ----
		if (isOldExcel) {
			// .xls用这个
			workbook = new HSSFWorkbook(inputStream);
		} else {
			// .xlsx用这个
			workbook = new XSSFWorkbook(inputStream);
		}

		// ---- 3. 获取第一个工作表 ----
		final Sheet sheet = workbook.getSheetAt(0);
		final Row headerRow = sheet.getRow(0);

		// 如果没有表头，说明文件是空的
		if (headerRow == null) {
			workbook.close();
			inputStream.close();
			throw new IllegalArgumentException("Excel文件为空，请检查文件内容");
		}

		// ---- 4. 识别表头列位置 ----
		final ColumnIndexes indexes = detectColumnIndexes(headerRow);

		// ---- 5. 读取数据行 ----
		final List<Student> students = readStudentData(sheet, indexes);

		// ---- 6. 关闭资源 ----
		workbook.close();
		inputStream.close();

		return students;
	}

	/**
	 * ================================================================
	 * 第409-414行：ColumnIndexes 内部类
	 * ================================================================ 作用：封装列索引
	 * 
	 * 为什么要有这个类？ 把三个列索引打包成一个对象，方便传递
	 * 
	 * 默认值：0=姓名，1=学号，2=班级
	 */
	private static class ColumnIndexes {
		private int nameIndex = 0;
		private int idIndex = 1;
		private int classIndex = 2;
	}

	/**
	 * ================================================================
	 * 第417-438行：isNameHeader() 判断是否是姓名列
	 * ================================================================ 支持的表头文字： -
	 * "姓名" - "名字" - "name"（不区分大小写）
	 * 
	 * @param header 表头文本
	 * @return 是姓名列返回true，否则false
	 */
	private boolean isNameHeader(final String header) {

		if (header == null) {
			return false;
		}

		// 去掉字符串首尾的空格

		final String trimmed = header.trim();

		if (trimmed.contains(HEADER_NAME)) {
			return true;
		}

		if (trimmed.contains(HEADER_NAME_ALT)) {
			return true;
		}

		if (trimmed.equalsIgnoreCase(HEADER_NAME_EN)) {
			return true;
		}

		return false;
	}

	/**
	 * ================================================================
	 * 第441-462行：isIdHeader() 判断是否是学号列
	 * ================================================================ 支持的表头文字： -
	 * "学号" - "编号" - "id"（不区分大小写） - "studentid"（不区分大小写）
	 */
	private boolean isIdHeader(final String header) {

		if (header == null) {
			return false;
		}

		final String trimmed = header.trim();

		if (trimmed.contains(HEADER_ID)) {
			return true;
		}

		if (trimmed.contains(HEADER_ID_ALT)) {
			return true;
		}

		if (trimmed.equalsIgnoreCase(HEADER_ID_EN)) {
			return true;
		}

		if (trimmed.equalsIgnoreCase(HEADER_ID_EN_FULL)) {
			return true;
		}

		return false;
	}

	/**
	 * ================================================================
	 * 第465-486行：isClassHeader() 判断是否是班级列
	 * ================================================================ 支持的表头文字： -
	 * "班级" - "班" - "class"（不区分大小写）
	 */
	private boolean isClassHeader(final String header) {

		if (header == null) {
			return false;
		}

		final String trimmed = header.trim();

		if (trimmed.contains(HEADER_CLASS)) {
			return true;
		}

		if (trimmed.contains(HEADER_CLASS_ALT)) {
			return true;
		}

		if (trimmed.equalsIgnoreCase(HEADER_CLASS_EN)) {
			return true;
		}

		return false;
	}

	/**
	 * ================================================================
	 * detectColumnIndexes() 智能识别表头
	 * ================================================================
	 * 作用：遍历表头行，找出"姓名""学号""班级"分别在第几列
	 * 
	 * 支持的格式： - 姓名 | 学号 | 班级（标准格式） - 学号 | 姓名 | 班级（顺序不同也能识别） - name | id |
	 * class（英文也能识别）
	 * 
	 * @param headerRow 表头行
	 * @return 列索引封装对象
	 * @throws IllegalArgumentException 如果表头格式不正确
	 */
	private ColumnIndexes detectColumnIndexes(final Row headerRow) {

		final ColumnIndexes indexes = new ColumnIndexes();

		boolean nameFound = false;
		boolean idFound = false;
		boolean classFound = false;

		// 遍历每一列
		for (int i = 0; i < headerRow.getLastCellNum(); i++) {
			final Cell cell = headerRow.getCell(i);

			// 如果单元格是空的，跳过这一列
			if (cell == null) {
				continue;
			}

			final String header = cell.getStringCellValue().trim();

			// 判断是否是姓名列
			if (!nameFound) {
				if (isNameHeader(header)) {
					indexes.nameIndex = i;
					nameFound = true;
					continue;
				}
			}

			// 判断是否是学号列
			if (!idFound) {
				if (isIdHeader(header)) {
					indexes.idIndex = i;
					idFound = true;
					continue;
				}
			}

			// 判断是否是班级列
			if (!classFound) {
				if (isClassHeader(header)) {
					indexes.classIndex = i;
					classFound = true;
				}
			}
		}

		// ===== 严格校验：检查是否全部找到 =====
		// 如果有任何一列没找到，提示用户具体缺少哪一列
		final StringBuilder errorMsg = new StringBuilder();

		if (!nameFound) {
			errorMsg.append("缺少\"姓名\"列（支持：姓名、名字、name）");
		}
		if (!idFound) {
			if (errorMsg.length() > 0) {
				errorMsg.append("；");
			}
			errorMsg.append("缺少\"学号\"列（支持：学号、编号、id、studentid）");
		}
		if (!classFound) {
			if (errorMsg.length() > 0) {
				errorMsg.append("；");
			}
			errorMsg.append("缺少\"班级\"列（支持：班级、班、class）");
		}

		// 如果有任何一列没找到，抛出异常
		if (errorMsg.length() > 0) {
			throw new IllegalArgumentException("Excel表头格式不正确，请确保包含以下三列：\n" + errorMsg.toString());
		}

		return indexes;
	}

	/**
	 * ================================================================
	 * 方法名：readStudentData
	 * 作用：从 Excel 工作表中读取所有数据行，转换成学生对象列表
	 * ================================================================
	 * 
	 * 大白话：遍历 Excel 的每一行（从第2行开始），
	 *         把每行的数据（姓名、学号、班级）提取出来，
	 *         创建成 Student 对象，放到列表里返回。
	 * 
	 * 校验规则：
	 *   - 姓名：不能为空（否则跳过）
	 *   - 学号：不能为空，且必须为纯数字（否则抛出异常，停止导入）
	 *   - 班级：可以为空（不影响）
	 * 
	 * @param sheet   Excel 工作表对象（就是 Excel 里的一个标签页）
	 * @param indexes 列索引对象（记录了"姓名""学号""班级"分别在哪些列）
	 * @return 学生列表（List<Student>）
	 * @throws IllegalArgumentException 如果学号格式错误（不是纯数字）
	 */
	private List<Student> readStudentData(final Sheet sheet, final ColumnIndexes indexes) {

	    // ================================================================
	    // 第1步：创建一个空列表，用来存放所有读到的学生
	    // ================================================================
	    // List<Student> 表示这个列表里装的都是 Student 对象
	    // ArrayList 是"动态数组"，可以自动变长，不用提前指定大小
	    final List<Student> students = new ArrayList<>();

	    // ================================================================
	    // 第2步：从第2行开始遍历（i = 1）
	    // ================================================================
	    // 为什么从第2行开始？
	    //   第0行是表头（姓名、学号、班级）
	    //   数据从第1行开始（Excel的行号从0开始）
	    // 
	    // sheet.getLastRowNum() 获取最后一行的行号（不是总行数！）
	    //   比如有10行数据，getLastRowNum() 返回 9（因为从0开始）
	    //   所以循环条件是 i <= sheet.getLastRowNum()
	    for (int i = 1; i <= sheet.getLastRowNum(); i++) {

	        // ================================================================
	        // 第3步：获取当前行
	        // ================================================================
	        // sheet.getRow(i) 获取第 i 行（从0开始）
	        // 比如 i=1 表示第2行（数据开始行）
	        final Row row = sheet.getRow(i);

	        // 如果 row 为 null，说明这一行是空的（没有数据）
	        // 直接跳过，继续下一行
	        if (row == null) {
	            continue;
	        }

	        // ================================================================
	        // 第4步：判断是否是空行
	        // ================================================================
	        // isEmptyRow(row) 检查这一行是否全是空单元格
	        // 如果是空行，直接跳过，不处理
	        if (isEmptyRow(row)) {
	            continue;
	        }

	        // ================================================================
	        // 第5步：尝试从这一行构建学生对象
	        // ================================================================
	        try {
	            // buildStudentFromRow(row, indexes) 把这一行的数据变成 Student 对象
	            // 如果姓名或学号为空，返回 null
	            // 如果学号格式错误（不是纯数字），抛出 IllegalArgumentException
	            final Student student = buildStudentFromRow(row, indexes);

	            // 如果 student 不是 null，且姓名不为空，加入列表
	            if (student != null && !student.name.trim().isEmpty()) {
	                students.add(student);
	            }

	        // ================================================================
	        // 第6步：捕获异常
	        // ================================================================

	        // ---- 6.1 捕获学号格式错误异常 ----
	        // 当学号不是纯数字时，buildStudentFromRow 会抛出 IllegalArgumentException
	        // 这里捕获后，重新抛出（向上传递），让上层方法处理
	        // 这样用户就能看到"学号必须为纯数字"的错误提示
	        } catch (final IllegalArgumentException e) {
	            // 重新抛出异常，停止导入
	            // 不会继续处理后面的行，整个导入过程终止
	            throw e;

	        // ---- 6.2 捕获其他异常 ----
	        // 除了学号格式错误之外的其他异常（比如单元格读取失败）
	        // 直接跳过这一行，继续处理下一行
	        // 这样不会因为某一行数据有问题而导致整个导入失败
	        } catch (final Exception ignored) {
	            // 跳过这一行，继续下一行
	            // ignored 表示"忽略这个异常"，不打印也不处理
	            continue;
	        }
	    }

	    // ================================================================
	    // 第7步：返回所有读到的学生
	    // ================================================================
	    // 如果所有行都处理完了，返回 students 列表
	    // 如果列表为空，说明没有读到任何有效数据
	    return students;
	}

	/**
	 * ================================================================
	 * 第577-596行：isEmptyRow() 判断是否空行
	 * ================================================================
	 * 作用：检查一行中前5列是否都为空
	 * 
	 * @param row 行对象
	 * @return 空行返回true，否则false
	 */
	private boolean isEmptyRow(final Row row) {

		// 检查前5列
		for (int j = 0; j < MAX_CHECK_COLUMNS; j++) {
			final Cell cell = row.getCell(j);

			// 如果有任何一列有内容，说明不是空行
			if (cell != null && !cell.toString().trim().isEmpty()) {
				return false;
			}
		}

		return true;
	}

	/**
	 * 判断字符串是否全是数字
	 * 
	 * 使用正则表达式：^ 表示开头，$ 表示结尾，\\d+ 表示一个或多个数字
	 * 
	 * @param str 要检查的字符串
	 * @return 全是数字返回 true，否则 false
	 */
	private boolean isNumeric(final String str) {
		if (str == null || str.isEmpty()) {
			return false;
		}
		return str.matches("^\\d+$");
	}

	/**
	 * 从行数据构建学生对象
	 * 
	 * 校验规则： - 姓名：不能为空 - 学号：不能为空，且必须为纯数字 - 班级：可以为空
	 * 
	 * @param row     行对象
	 * @param indexes 列索引
	 * @return 学生对象（如果校验失败返回 null 或抛出异常）
	 */
	private Student buildStudentFromRow(final Row row, final ColumnIndexes indexes) {

		// ---- 1. 读取姓名 ----
		final Cell nameCell = row.getCell(indexes.nameIndex);
		final String name = (nameCell == null) ? "" : getCellValue(nameCell);

		// 姓名不能为空
		if (name.trim().isEmpty()) {
			return null;
		}

		// ---- 2. 读取学号 ----
		final Cell idCell = row.getCell(indexes.idIndex);
		String sid = "";
		if (idCell != null) {
			sid = getCellValue(idCell);
		}

		// 学号不能为空
		if (sid.trim().isEmpty()) {
			return null;
		}

		// ===== 学号必须是纯数字 =====
		if (!isNumeric(sid.trim())) {
			// 抛出异常，提示用户具体哪一行出错
			throw new IllegalArgumentException("学号必须为纯数字，当前值：" + sid.trim() + "（第" + (row.getRowNum() + 1) + "行）");
		}

		// ---- 3. 读取班级（可以为空） ----
		final Cell classCell = row.getCell(indexes.classIndex);
		final String cls = (classCell == null) ? "" : getCellValue(classCell);

		// ---- 4. 创建学生对象 ----
		final Student student = new Student();
		student.name = name.trim();
		student.studentId = sid.trim();
		student.className = cls.trim();

		return student;
	}

	/**
	 * ================================================================
	 * 第628-647行：importStudents() 导入到数据库
	 * ================================================================
	 * 作用：把解析好的学生列表存入数据库
	 * 
	 * 流程： 1. 如果没有数据，返回错误 2. 先清空旧数据 3. 再导入新数据 4. 返回成功消息
	 */
	private void importStudents(final List<Student> students, final HttpServletResponse resp) throws IOException {

		// 如果没有数据，返回错误
		if (students.isEmpty()) {
			resp.getWriter().write(buildErrorJson("没有读取到有效数据"));
			return;
		}

		// 先清空旧数据，再导入新数据
		dao.clearAll();
		dao.addStudents(students);

		// 返回成功消息
		resp.getWriter()
				.write("{\"" + JSON_SUCCESS + "\":true,\"" + JSON_MSG + "\":\"成功导入 " + students.size() + " 名学生\"}");
	}

	// ================================================================
	// 业务方法：更新回答状态
	// ================================================================

	/**
	 * 处理回答状态更新请求
	 * 
	 * 作用：老师点击"正确"或"错误"后，记录结果并自动点名下一个
	 * 
	 * 更新规则： 1. 被点名次数 +1（不管答对还是答错） 2. 答对时：答对次数 +1，连续未答对计数清零 3. 答错时： -
	 * 如果当前是智能点名模式（failCount >= 3）：连续未答对计数 重置为0 → 防止"学霸"被无限点名，给其他学生机会 -
	 * 如果当前是公平点名模式（failCount < 3）：连续未答对计数 +1
	 * 
	 * @param req  请求对象（包含学生ID和回答状态）
	 * @param resp 响应对象（返回下一个学生数据）
	 * @throws IOException IO异常
	 */
	private void handleUpdateStatus(final HttpServletRequest req, final HttpServletResponse resp) throws IOException {

		// ================================================================
		// 第1步：从请求中获取参数
		// ================================================================
		// 获取学生ID（前端传的是字符串，转成整数）
		final int id = Integer.parseInt(req.getParameter("id"));
		// 获取回答状态：前端传 "correct" 或 "wrong"
		final boolean correct = STATUS_CORRECT.equals(req.getParameter("status"));

		// ================================================================
		// 第2步：更新数据库
		// ================================================================
		// 被点名次数 +1
		// 如果答对：答对次数 +1
		// 如果答错：答对次数不变
		dao.updateStudent(id, correct);

		// ================================================================
		// 第3步：更新连续未答对人数（Session中）
		// ================================================================
		// Session 是服务器用来"记住"每个用户状态的"小本本"
		final HttpSession session = req.getSession();
		Integer failCount = (Integer) session.getAttribute(SESSION_FAIL_COUNT);

		// 如果是第一次，初始化为0
		if (failCount == null) {
			failCount = 0;
		}

		// 判断当前是否是"智能点名模式"（连续未答对人数 >= 3）
		final boolean isSmartMode = (failCount >= FAIL_THRESHOLD);

		// ================================================================
		// 第4步：根据回答结果更新连续未答对人数
		// ================================================================
		if (correct) {

			// ----- 情况1：答对了 -----
			// 有人答对了，连续未答对被打断，重置为0
			session.setAttribute(SESSION_FAIL_COUNT, 0);
			failCount = 0;

		} else {

			// ----- 情况2：答错了 -----

			if (isSmartMode) {
				// ============================================================
				// 智能点名模式下答错：重置为 0！
				// ============================================================
				// 为什么不继续 +1？
				// 连续3人答错 → 选"学霸王五"
				// 如果王五答错了还继续 +1，failCount=4
				// 还是智能点名模式，又会选王五
				// → 王五被无限点名！
				//
				// 所以重置为0，回到"公平点名"模式
				// 给其他学生机会
				// ============================================================
				session.setAttribute(SESSION_FAIL_COUNT, 0);
				failCount = 0;

			} else {
				// ============================================================
				// 公平点名模式下答错：+1
				// ============================================================
				// 又一个人没答对，连续未答对人数增加
				// 当达到3时，触发"智能点名"
				failCount = failCount + 1;
				session.setAttribute(SESSION_FAIL_COUNT, failCount);
			}
		}

		// ================================================================
		// 第5步：自动点名下一个
		// ================================================================
		final List<Student> students = dao.getAllStudents();

		if (students.isEmpty()) {
			resp.getWriter().write(buildErrorJson("没有学生"));
			return;
		}

		// 根据更新后的 failCount 选择点名策略
		// failCount < 3 → 公平点名（选点名最少的人）
		// failCount >= 3 → 智能点名（选答对最多的人）
		final Student selected = selectStudent(students, failCount);

		// 保存当前学生ID到Session（下次回答时用）
		session.setAttribute(SESSION_CURRENT_ID, selected.id);

		// ================================================================
		// 第6步：返回下一个学生的JSON给前端
		// ================================================================
		resp.getWriter().write(buildPointJson(selected, failCount));
	}

	// ================================================================
	// 业务方法：清空数据
	// ================================================================

	/**
	 * ================================================================
	 * 第715-729行：handleClearAll() 处理清空请求
	 * ================================================================ 作用：删除所有学生数据
	 * 
	 * 会清除： 1. 数据库中的所有学生 2. session中的当前学生ID 3. session中的连续未答对计数
	 */
	private void handleClearAll(final HttpServletRequest req, final HttpServletResponse resp) throws IOException {

		// ---- 1. 清空数据库 ----
		dao.clearAll();

		// ---- 2. 清除session数据 ----
		final HttpSession session = req.getSession();
		session.removeAttribute(SESSION_CURRENT_ID);
		session.removeAttribute(SESSION_FAIL_COUNT);

		// ---- 3. 返回成功消息 ----
		resp.getWriter().write("{\"" + JSON_SUCCESS + "\":true,\"" + JSON_MSG + "\":\"已清空所有数据\"}");
	}

	// ================================================================
	// 工具方法：获取单元格值
	// ================================================================

	/**
	 * ================================================================
	 * 第734-776行：getCellValue() 获取单元格的值
	 * ================================================================
	 * 作用：兼容各种单元格类型，把任何类型的单元格都转成字符串
	 * 
	 * 支持的单元格类型： - STRING（文本）→ 直接返回 - NUMERIC（数字）→ 如果是整数去掉小数，如果是日期格式化为yyyy-MM-dd -
	 * BOOLEAN（布尔）→ 返回 true/false - FORMULA（公式）→ 尝试计算结果
	 * 
	 * @param cell 单元格对象
	 * @return 单元格的字符串值
	 */
	private String getCellValue(final Cell cell) {

		// 如果单元格为空，返回空字符串
		if (cell == null) {
			return "";
		}

		// 根据单元格类型分别处理
		switch (cell.getCellType()) {

		case STRING:
			// 文本类型：直接返回，去掉首尾空格
			return cell.getStringCellValue().trim();

		case NUMERIC:
			// 数字类型：判断是否是日期
			if (DateUtil.isCellDateFormatted(cell)) {
				// 是日期：格式化为 yyyy-MM-dd
				return new java.text.SimpleDateFormat("yyyy-MM-dd").format(cell.getDateCellValue());
			}

			// 普通数字：去掉小数（如果是整数）
			final double num = cell.getNumericCellValue();

			// 如果是整数（比如 123.0），转成 long 再转 String
			if (num == (long) num) {
				return String.valueOf((long) num);
			}

			// 如果是小数（比如 3.14），直接转 String
			return String.valueOf(num);

		case BOOLEAN:
			// 布尔类型：返回 true/false
			return String.valueOf(cell.getBooleanCellValue());

		case FORMULA:
			// 公式类型：尝试获取计算结果
			try {
				final double formulaResult = cell.getNumericCellValue();

				if (formulaResult == (long) formulaResult) {
					return String.valueOf((long) formulaResult);
				}

				return String.valueOf(formulaResult);

			} catch (final Exception e) {
				// 如果公式返回的不是数字，尝试获取文本
				return cell.getStringCellValue();
			}

		default:
			// 其他类型（比如空白），返回空字符串
			return "";
		}
	}
}