 
  # 📚 基于有状态的课堂点名系统

> 一个基于 Java Web 的课堂点名系统，支持公平点名与智能点名双策略，自动记录学生表现。

## 🎯 项目简介

本系统是一个有状态的课堂点名工具，采用 MVC 架构和 DAO 设计模式开发。系统能够公平地随机点名，记录每个学生的被点名次数和答对次数，
并支持从 Excel 文件批量导入学生名单。

### 核心功能

| 功能 | 说明 |
|------|------|
| 📥 **导入学生** | 支持从 `.xls` / `.xlsx` 文件批量导入学生名单，自动识别表头列位置 |
| ⚖️ **公平点名** | 优先选择被点名次数最少的学生，保证每个学生机会均等 |
| 🧠 **智能点名** | 连续 3 人答错后，自动切换到鼓励策略，选择答对次数最多的学生 |
| 🔄 **自动滚动** | 点击"正确"或"错误"后，自动显示下一位学生，无需反复点击 |
| 📊 **统计信息** | 展示每位学生的被点名次数、答对次数及正确率 |
| 🗑️ **清空数据** | 清空所有学生数据（二次确认，防止误操作） |

## 🛠️ 技术栈

| 技术 | 说明 |
|------|------|
| **后端** | Java Servlet 4.0 + JDBC |
| **前端** | JSP + HTML5 + CSS3 + JavaScript |
| **数据库** | MySQL 8.0 |
| **服务器** | Apache Tomcat 9.0 |
| **Excel 解析** | Apache POI 5.2.3 |
| **数据通信** | Fetch API + JSON |

## 📁 项目结构
rocall2/
├── src/main/java/rocall/
│ ├── Student.java // 学生数据模型
│ ├── StudentDAO.java // 数据库操作（DAO模式）
│ └── PointServlet.java // 控制器（Servlet）
├── src/main/webapp/
│ ├── WEB-INF/
│ │ ├── lib/ // jar 包目录
│ │ └── web.xml // 部署描述文件
│ └── index.jsp // 主页面


## 🚀 部署方法

### 环境要求

- JDK 17
- Apache Tom cat 9.0
- MySQL 8.0
- Eclipse 2026 或更高版本（或任意 IDE）

### 第1步：创建数据库

在 MySQL 中执行以下命令：

```sql
CREATE DATABASE IF NOT EXISTS pointdb DEFAULT CHARSET=utf8mb4;
第2步：导入项目到 Eclipse
Eclipse → File → Import → Existing Projects into WorkSpace 
选择项目根目录（rocall2 文件夹）

点击 Finish

第3步：配置 Tomcat
Eclipse → Window → Preferences → Server → Runtime Environments

添加 Apache Tomcat v9.0

选择 Tomcat 安装目录

点击 Finish

第4步：修改数据库配置
打开 StudentDAO.java，根据你的 MySQL 配置修改：

java
String url = "jdbc:mysql://localhost:3306/pointdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
String user = "root";
String password = "123456";  // 改成你的 MySQL 密码

第5步：添加 jar 包
将所有 jar 包放入 src/main/webapp/WEB-INF/lib/ 目录（项目已包含，无需额外下载）。

第6步：部署并启动
右键项目 → Run As → Run on Server

选择 Tomcat v9.0 Server

点击 Finish

第7步：访问系统
打开浏览器，访问：
http://localhost:8080/rocall2/

📖 使用说明
1. 导入学生
准备 Excel 文件（.xls 或 .xlsx），格式如下：

姓名	学号	班级
张三	2024001	软件1班
李四	2024002	软件1班
表头支持多种写法：姓名/名字/name、学号/编号/id、班级/班/class

点击 选择文件 → 选择 Excel 文件

点击 导入 按钮

看到 "成功导入 X 名学生" 提示即完成

2. 点名操作
点击 点名 按钮，系统显示一位学生

老师判断学生回答是否正确

点击 正确 或 错误

系统自动记录结果并显示下一位学生

3. 查看统计
点击 查看统计 按钮，查看所有学生的数据表格（含正确率）。

4. 清空数据
点击 清空 按钮 → 确认后删除所有学生数据。

WAR 包离线部署

第1步：生成 WAR 包

在 Eclipse 中：

右键项目 → Export → Web → WAR file
                        
选择保存位置（如桌面）

文件名：rocall2.war

点击 Finish

第2步：复制到 Tomcat

将 rocall2.war 复制到 Tomcat 的 webapps 目录下：

D:\javalab\apache-tomcat-9.0.118\webapps\
第3步：启动 Tomcat

双击运行：

D:\javalab\apache-tomcat-9.0.118\bin\startup.bat
Tomcat 会自动解压 WAR 包，生成 rocall2 文件夹。

第4步：访问

http://localhost:8080/rocall2/
第5步（可选）：关闭 Tomcat


项目地址：https://github.com/liujiayi1130/liujiayi1130.github.io



