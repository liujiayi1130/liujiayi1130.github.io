<%-- 
    ================================================================
    第1行：JSP指令（Page Directive）
    ================================================================
    contentType="text/html;charset=UTF-8"  
        → 告诉浏览器：返回的是HTML页面，用UTF-8编码（支持中文）
    language="java"  
        → 这个页面里写的代码是Java语言
    pageEncoding="UTF-8"  
        → 这个文件本身的编码是UTF-8（支持中文）
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>

<%-- 
    <!DOCTYPE html> 告诉浏览器：这是一个HTML5页面
    浏览器会根据这个来正确显示页面
--%>
<!DOCTYPE html>

<%-- 
    <html> 是HTML的根标签，所有内容都在里面
    <head> 是头部，放页面的"设置信息"（标题、样式等）
    这些内容不会直接显示在页面上，是给浏览器看的
--%>
<html>
<head>
    <%-- 
        告诉浏览器用UTF-8来显示这个页面（支持中文）
    --%>
    <meta charset="UTF-8">
    
    <%-- 
        打开页面时，浏览器标签上会显示"点名系统"
    --%>
    <title>点名系统</title>
    
    <%-- 
        <style> 标签里写CSS代码，控制页面"长什么样"
        颜色、大小、边框、间距等都由CSS控制
    --%>
    <style>
        /* 
            body 是整个页面的"身体"
            所有内容都在body里显示
            font-family: "Microsoft YaHei"  → 字体用微软雅黑（好看）
            background: #f5f5f5  → 背景色是浅灰色
            padding: 10px  → 页面边缘留白10像素
        */
        body { font-family: "Microsoft YaHei"; background: #f5f5f5; padding: 10px; }
        
        /* 
            .box 是一个"类选择器"
            意思是：所有 class="box" 的标签，都用这个样式
            max-width: 700px  → 最大宽度700像素（太宽了不好看）
            margin: 0 auto  → 上下0，左右自动（居中效果）
            background: white  → 白色背景
            padding: 15px  → 内部留白15像素
            border-radius: 5px  → 圆角5像素（边角变圆）
        */
        .box { max-width: 700px; margin: 0 auto; background: white; padding: 15px; border-radius: 5px; }
        
        /* 
            h1 是"一级标题"
            text-align: center  → 文字居中
            font-size: 20px  → 字号20像素
            border-bottom: 2px solid #4CAF50  → 底部绿色边框
            padding-bottom: 8px  → 底部留白8像素
        */
        h1 { text-align: center; font-size: 20px; border-bottom: 2px solid #4CAF50; padding-bottom: 8px; }
        
        /* 
            .part 是每个功能块
            background: #fafafa  → 浅灰色背景
            padding: 10px  → 内部留白10像素
            margin-bottom: 10px  → 底部间距10像素
            border: 1px solid #eee  → 灰色边框
            border-radius: 4px  → 圆角4像素
        */
        .part { background: #fafafa; padding: 10px; margin-bottom: 10px; border: 1px solid #eee; border-radius: 4px; }
        
        /* .part h3 是每个功能块的小标题 */
        .part h3 { margin: 0 0 6px 0; font-size: 14px; color: #555; }
        
        /* 
            button 是按钮的公共样式
            padding: 4px 12px  → 上下4像素，左右12像素
            border: none  → 无边框
            border-radius: 3px  → 圆角3像素
            cursor: pointer  → 鼠标悬停变小手
            font-size: 13px  → 字号13像素
            margin: 2px  → 外边距2像素
        */
        button { padding: 4px 12px; border: none; border-radius: 3px; cursor: pointer; font-size: 13px; margin: 2px; }
        
        /* 
            .g 是绿色按钮（导入、正确）
            background: #4CAF50  → 绿色背景
            color: white  → 白色文字
        */
        .g { background: #4CAF50; color: white; }
        
        /* .r 是红色按钮（清空、错误） */
        .r { background: #f44336; color: white; }
        
        /* .b 是蓝色按钮（点名） */
        .b { background: #2196F3; color: white; }
        
        /* .o 是橙色按钮（查看统计） */
        .o { background: #ff9800; color: white; }
        
        /* 
            button:disabled 是按钮被禁用时的样式
            background: #ccc  → 灰色背景
            color: #888  → 灰色文字
            cursor: not-allowed  → 鼠标变禁止图标
        */
        button:disabled { background: #ccc; color: #888; cursor: not-allowed; }
        
        /* 
            input 是文件选择框
            padding: 4px 6px  → 内部留白
            border: 1px solid #ddd  → 灰色边框
            border-radius: 3px  → 圆角3像素
            font-size: 13px  → 字号13像素
        */
        input { padding: 4px 6px; border: 1px solid #ddd; border-radius: 3px; font-size: 13px; }
        
        /* 
            .row 是"一行"布局
            display: flex  → 弹性布局（让元素在一行排列）
            gap: 5px  → 元素间距5像素
            align-items: center  → 垂直居中
            flex-wrap: wrap  → 一行放不下时自动换行
        */
        .row { display: flex; gap: 5px; align-items: center; flex-wrap: wrap; }
        
        /* .tip 是提示文字（小字） */
        .tip { font-size: 11px; color: #999; margin-top: 3px; }
        
        /* .count 是显示人数的文字 */
        .count { color: #888; font-size: 13px; }
        
        /* 
            .show 是点名显示区
            text-align: center  → 居中
            padding: 15px  → 内部留白15像素
            background: white  → 白色背景
            border: 2px dashed #ddd  → 虚线边框
            min-height: 100px  → 最小高度100像素（防止太矮）
        */
        .show { text-align: center; padding: 15px; background: white; border: 2px dashed #ddd; min-height: 100px; }
        
        /* .show .name 是显示名字的（大号） */
        .show .name { font-size: 32px; font-weight: bold; color: #333; }
        
        /* .show .info 是显示学号班级的 */
        .show .info { font-size: 14px; color: #666; }
        
        /* .show .num 是显示统计数字的 */
        .show .num { font-size: 12px; color: #999; }
        
        /* .btns 是按钮组（居中） */
        .btns { text-align: center; margin-top: 10px; }
        .btns button { padding: 6px 24px; font-size: 14px; }
        
        /* 
            table 是统计表格
            width: 100%  → 占满整个宽度
            border-collapse: collapse  → 合并边框（去掉双线）
            margin-top: 6px  → 顶部间距6像素
            font-size: 12px  → 字号12像素
        */
        table { width: 100%; border-collapse: collapse; margin-top: 6px; font-size: 12px; }
        
        /* th（表头）和 td（单元格）的样式 */
        th, td { padding: 4px 6px; text-align: left; border-bottom: 1px solid #eee; }
        th { background: #4CAF50; color: white; }
        
        /* 
            .msg 是消息提示框
            padding: 5px  → 内部留白5像素
            margin: 6px 0  → 上下6像素
            border-radius: 3px  → 圆角3像素
            display: none  → 默认隐藏（看不见）
            font-size: 13px  → 字号13像素
        */
        .msg { padding: 5px; margin: 6px 0; border-radius: 3px; display: none; font-size: 13px; }
        
        /* .msg.ok 是成功消息（绿色） */
        .msg.ok { background: #d4edda; color: #155724; display: block; }
        
        /* .msg.err 是错误消息（红色） */
        .msg.err { background: #f8d7da; color: #721c24; display: block; }
        
        /* .hide 是隐藏类（display: none 表示不显示） */
        .hide { display: none; }
        
        /* .right 是右浮动（让按钮靠右） */
        .right { float: right; }
    </style>
</head>

<%-- 
    <body> 是页面身体，所有显示的内容都在这里
    用户看到的页面就是 body 里的内容
--%>
<body>

<%-- 
    .box 是最大的容器，所有内容都在里面
    通过CSS控制它居中、白色背景、圆角等
--%>
<div class="box">

    <%-- h1 是页面标题 --%>
    <h1>📚 教师课堂点名系统</h1>
    
    <%-- 
        id="msg" 的消息框
        一开始是隐藏的（display:none）
        当有消息时，JavaScript会修改它的class，让它显示出来
    --%>
    <div id="msg" class="msg"></div>

    <%-- ================================================================ --%>
    <%-- 第一部分：导入学生 --%>
    <%-- ================================================================ --%>
    <div class="part">
        <%-- 小标题 --%>
        <h3>📥 导入学生(Excel)</h3>
        
        <%-- 
            .row 是一行，让文件选择框和按钮排在一行
            flex布局让它们水平排列
        --%>
        <div class="row">
            <%-- 
                input type="file" 是文件选择框
                id="fileInput"  JavaScript通过这个id找到它
                accept=".xlsx,.xls"  只允许选Excel文件
            --%>
            <input type="file" id="fileInput" accept=".xlsx,.xls">
            
            <%-- 
                onclick="importExcel()" 点击时调用 importExcel() 函数
                绿色按钮 .g
            --%>
            <button class="g" onclick="importExcel()">导入</button>
            
            <%-- onclick="clearAll()" 点击时调用 clearAll() 函数 --%>
            <button class="r" onclick="clearAll()">清空</button>
            
            <%-- 
                id="count" 显示人数
                JavaScript会通过 id 找到它，修改里面的文字
            --%>
            <span class="count" id="count">0 人</span>
        </div>
        
        <%-- 提示文字 --%>
        <div class="tip">姓名 | 学号 | 班级（表头跳过）</div>
    </div>

    <%-- ================================================================ --%>
    <%-- 第二部分：点名 --%>
    <%-- ================================================================ --%>
    <div class="part">
        <h3>🎯 点名</h3>
        
        <%-- 
            .show 是点名显示区
            id="display"  JavaScript通过id找到它，修改里面的内容
            一开始显示"点"点名"开始"
        --%>
        <div class="show" id="display">
            <div style="color:#aaa;font-size:14px;">点"点名"开始</div>
        </div>
        
        <%-- 按钮组 --%>
        <div class="btns">
            <%-- 点名按钮：蓝色 --%>
            <button class="b" onclick="startPoint()">点名</button>
            
            <%-- 
                正确按钮：绿色，默认禁用（disabled）
                id="btnOk"  JavaScript通过id控制启用/禁用
                点击时调用 answer('correct')
            --%>
            <button class="g" onclick="answer('correct')" id="btnOk" disabled>正确</button>
            
            <%-- 
                错误按钮：红色，默认禁用（disabled）
                id="btnNo"  JavaScript通过id控制启用/禁用
                点击时调用 answer('wrong')
            --%>
            <button class="r" onclick="answer('wrong')" id="btnNo" disabled>错误</button>
        </div>
    </div>

    <%-- ================================================================ --%>
    <%-- 第三部分：统计 --%>
    <%-- ================================================================ --%>
    <div class="part">
        <h3>
            📊 统计
            <%-- 查看统计按钮：橙色，点击调用 showStats() --%>
            <button class="o" onclick="showStats()" class="right">查看</button>
        </h3>
        
        <%-- 
            统计表格，默认隐藏（class="hide"）
            id="statsDiv"  JavaScript通过id控制显示/隐藏
        --%>
        <div id="statsDiv" class="hide">
            <table>
                <%-- 表头 --%>
                <thead>
                    <tr>
                        <th>姓名</th><th>学号</th><th>班级</th>
                        <th>点名</th><th>答对</th><th>正确率</th>
                    </tr>
                </thead>
                <%-- 
                    表格身体，id="statsBody"
                    JavaScript会把数据动态插入到这里
                --%>
                <tbody id="statsBody"></tbody>
            </table>
        </div>
    </div>

</div>

<%-- 
    <script> 标签里写JavaScript代码,不能设定断点
    JavaScript作用：和服务器通信、更新页面显示
    控制页面做什么
--%>
<script>

// ================================================================
// 1. showMsg(text, type) - 显示消息
// ================================================================
/**
 * 作用：在页面顶部显示提示消息
 * 
 * @param text  要显示的文字（比如"导入成功"）
 * @param type  类型：'ok' 成功（绿色），'err' 错误（红色）
 * 
 * 原理：
 *   1. 找到 id="msg" 的元素
 *   2. 设置它的文字内容
 *   3. 设置它的class（ok或err），让CSS控制颜色
 *   4. 2秒后自动隐藏
 */
function showMsg(text, type) {
    // document.getElementById('msg') 通过id找到消息框 ，是html元素的对象，自动识别？
    var m = document.getElementById('msg');
    
    // 设置文字内容
    m.textContent = text;
    
    // 设置class（'msg ok' 或 'msg err'）
    // 这样CSS就知道显示什么颜色了
    m.className = 'msg ' + type;
    
    // setTimeout 是定时器，2秒后执行
    // function() { m.className = 'msg'; } 把class设回'msg'
    // 这样消息就消失了（因为 .msg 默认 display:none）
    setTimeout(function() { 
        m.className = 'msg'; 
    }, 2000);
}


// ================================================================
// 2. getCount() - 获取学生人数
// ================================================================
/**
 * 作用：从服务器获取学生总人数，更新页面显示
 * 
 * 什么时候调用？
 *   1. 页面加载时（window.onload = getCount）
 *   2. 导入成功后
 *   3. 清空成功后
 * 
 * 原理：
 *   1. 向服务器发送请求：PointServlet?action=getCount
 *   2. 服务器返回JSON：{"success":true,"count":5}
 *   3. 解析JSON，取出count
 *   4. 更新页面上的显示
 * 
 * fetch 是"获取"的意思，向服务器发请求
 * then 是"然后"，拿到数据后做什么
 */
function getCount() {
    // 发送GET请求到服务器
    fetch('PointServlet?action=getCount')
        // 第一次then：把返回的数据转成JSON对象
        .then(function(r) { 
        	
        	/** 例如:
        	原始数据（字符串）
        	'{"success":true,"count":5}'

        	// r.json() 解析后（对象）
        	{ success: true, count: 5 }
        	*/
        	
            return r.json(); 
        })
        // 第二次then：处理JSON数据
        .then(function(d) {
            // 如果成功，更新页面显示
            if (d.success) {
                // 找到 id="count" 的元素，设置文字
                document.getElementById('count').textContent = d.count + ' 人';
            }
        });
}


// ================================================================
// 3. importExcel() - 导入Excel文件
// ================================================================
/**
 * 作用：把用户选择的Excel文件上传到服务器
 * 
 * 流程：
 *   1. 获取用户选择的文件
 *   2. 如果没有选文件，提示错误
 *   3. 创建FormData，把文件放进去
 *   4. 发送POST请求到服务器
 *   5. 服务器解析Excel，存到数据库
 *   6. 显示成功/失败消息
 *   7. 成功后更新人数
 */
function importExcel() {
    // ---- 1. 获取用户选择的文件 ----
    // document.getElementById('fileInput') 找到文件选择框
    // .files[0] 获取用户选择的第一个文件
    var f = document.getElementById('fileInput').files[0];
    
    // ---- 2. 如果没有选文件，提示错误 ----
    if (!f) { 
        showMsg('请选文件', 'err'); 
        return;  // 结束函数，不再往下执行
    }
    // ===== 加这行测试！ =====
    //  alert('文件已选择：' + f.name + '，准备发送请求！');
    // =========================
    // ---- 3. 创建FormData（用于上传文件） ----
    // FormData 是表单数据，可以包含文件和普通参数
    var fd = new FormData();
    fd.append('excelFile', f);       // 添加文件
    fd.append('action', 'importExcel'); // 告诉服务器要干什么
    
    // ---- 4. 发送POST请求 ----
    // method: 'POST' 用POST方式
    // body: fd 上传的数据
    fetch('PointServlet', { method: 'POST', body: fd })
        // 把返回的数据转成JSON
        .then(function(r) { return r.json(); })
        // 处理返回的数据
        .then(function(d) {
        	
        	
            // 显示消息（成功或失败）
            showMsg(d.msg, d.success ? 'ok' : 'err');
            
            // 如果成功，更新人数，清空文件选择框
            if (d.success) { 
                getCount();  // 更新人数
                document.getElementById('fileInput').value = '';  // 清空文件框
            }
        });
}


// ================================================================
// 4. clearAll() - 清空所有数据
// ================================================================
/**
 * 作用：删除所有学生数据
 * 
 * 流程：
 *   1. 弹窗确认（防止误操作）
 *   2. 发送POST请求到服务器
 *   3. 服务器清空数据库
 *   4. 更新页面
 */
function clearAll() {
    // ---- 1. 确认弹窗 ----
    // confirm() 弹出一个确认框
    // 用户点"确定"返回true，点"取消"返回false
    if (!confirm('确定清空？')) return;
    
    // ---- 2. 准备数据 ----
    var fd = new FormData();
    fd.append('action', 'clearAll');
    
    // ---- 3. 发送请求 ----
    fetch('PointServlet', { method: 'POST', body: fd })
        .then(function(r) { return r.json(); })
        .then(function(d) {
            // 显示消息
            showMsg(d.msg, 'ok');
            
            // 更新人数
            getCount();
            
            // ---- 4. 重置页面 ----
            // 清空点名显示区
            document.getElementById('display').innerHTML = 
                '<div style="color:#aaa;font-size:14px;">已清空</div>';
            
            // 禁用正确/错误按钮
            document.getElementById('btnOk').disabled = true;
            document.getElementById('btnNo').disabled = true;
            
            // 隐藏统计表格
            document.getElementById('statsDiv').className = 'hide';
        });
}


// ================================================================
// 5. startPoint() - 点名
// ================================================================
/**
 * 作用：向服务器请求点名，显示被点到的学生
 * 
 * 流程：
 *   1. 向服务器发送请求：PointServlet?action=point
 *   2. 服务器公平选择一个学生（点名最少的优先）
 *   3. 返回JSON数据
 *   4. 更新页面显示
 *   5. 启用"正确""错误"按钮
 */
function startPoint() {
    // 发送GET请求
    fetch('PointServlet?action=point')
        .then(function(r) { return r.json(); })
        .then(function(d) {
            // 如果成功
            if (d.success) {
                // ---- 1. 取出学生数据 ----
                var s = d.student;
                
                // ---- 2. 更新显示 ----
                // dataset.id 是自定义属性，存储当前学生ID
                // 等会儿回答问题时要用到
                document.getElementById('display').innerHTML = 
                    '<div class="name">' + s.name + '</div>' +
                    '<div class="info">' + s.studentId + '　' + s.className + '</div>' +
                    '<div class="num">已点' + s.calledCount + ' 答对' + s.correctCount + '</div>';
                
                // 保存学生ID到 dataset（自定义数据）
                document.getElementById('display').dataset.id = s.id;
                
                // ---- 3. 启用正确/错误按钮 ----
                // 只有点名成功后，学生回答完，才能点正确/错误
                document.getElementById('btnOk').disabled = false;
                document.getElementById('btnNo').disabled = false;
            } else {
                // 如果没有学生，显示错误
                showMsg(d.msg, 'err');
            }
        });
}


// ================================================================
// 6. answer(status) - 回答（正确/错误）
// ================================================================
/**
 * 作用：记录学生回答结果，自动显示下一个学生
 * 
 * @param status  'correct' 正确 或 'wrong' 错误
 * 
 * 流程：
 *   1. 获取当前学生的ID
 *   2. 如果没有ID，提示"先点名"
 *   3. 发送POST请求到服务器
 *   4. 服务器更新数据库（点名+1，答对+1或不变）
 *   5. 服务器自动点名下一个学生
 *   6. 显示下一个学生
 * 
 * 这就是"自动滚动"的功能！
 */
function answer(status) {
    // ---- 1. 获取当前学生ID ----
    // dataset.id 是之前保存的当前学生ID
    var id = document.getElementById('display').dataset.id;
    
    // ---- 2. 如果没有ID，提示错误 ----
    if (!id) { 
        showMsg('先点名', 'err'); 
        return; 
    }
    
    // ---- 3. 准备数据 ----
    var fd = new FormData();
    fd.append('action', 'updateStatus');
    fd.append('id', id);
    fd.append('status', status);
    
    // ---- 4. 发送请求 ----
    fetch('PointServlet', { method: 'POST', body: fd })
        .then(function(r) { return r.json(); })
        .then(function(d) {
            // 如果成功
            if (d.success) {
                // ---- 5. 显示下一个学生 ----
                // 服务器返回了下一个学生的数据
                var s = d.student;
                
                document.getElementById('display').innerHTML = 
                    '<div class="name">' + s.name + '</div>' +
                    '<div class="info">' + s.studentId + '　' + s.className + '</div>' +
                    '<div class="num">已点' + s.calledCount + ' 答对' + s.correctCount + '</div>';
                
                // 更新当前学生ID
                document.getElementById('display').dataset.id = s.id;
            }
        });
}


// ================================================================
// 7. showStats() - 显示/隐藏统计信息
// ================================================================
/**
 * 作用：显示或隐藏统计表格
 * 
 * 第一次点击"查看"：从服务器获取数据，显示表格
 * 第二次点击"查看"：隐藏表格
 * 
 * 就像一个开关：显示 ↔ 隐藏
 * 
 * 数据来源：直接从MySQL数据库查询，永远是最新的
 */
function showStats() {
    // ---- 1. 找到统计表格 ----
    var div = document.getElementById('statsDiv');
    
    // ---- 2. 如果表格是隐藏的，显示它 ----
    if (div.className === 'hide') {
        // 发送请求到服务器
        fetch('PointServlet?action=getStats')
            .then(function(r) { return r.json(); })
            .then(function(d) {
                if (d.success) {
                    // ---- 3. 生成表格行 ----
                    var body = document.getElementById('statsBody');
                    body.innerHTML = '';  // 清空旧数据
                    
                    // 遍历每个学生，生成一行
                    d.students.forEach(function(s) {
                        body.innerHTML += '<tr><td>' + s.name + '</td><td>' + s.studentId + 
                            '</td><td>' + s.className + '</td><td>' + s.calledCount + 
                            '</td><td>' + s.correctCount + '</td><td>' + s.ratio.toFixed(1) + '%</td></tr>';
                    });
                    
                    // ---- 4. 显示表格 ----
                    div.className = '';
                }
            });
    } else {
        // ---- 5. 如果表格是显示的，隐藏它 ----
        div.className = 'hide';
    }
}


// ================================================================
// 8. window.onload - 页面加载时自动执行
// ================================================================
/**
 * window.onload 是页面加载事件
 * 
 * 当页面完全加载后，自动执行这个函数
 * 
 * 作用：页面一打开就自动获取学生人数
 * 
 * 大白话：页面加载好了，自动去问服务器"有多少学生？"
 * 服务器回答后，显示在页面上
 */
window.onload = getCount;

</script>

</body>
</html>