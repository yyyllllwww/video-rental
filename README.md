# 短视频拍摄设备租赁与排期系统

> Java EE 课程个人项目。技术栈严格遵循课程基线：**JavaEE 8（`javax.*`）+ Servlet 4.0 + JSP + JSTL 1.2 + Tomcat 9 + JDK 8 + MySQL 8 + Maven 3.8+**。不使用 `jakarta.*`，不使用 Tomcat 10+。

## 一、项目简介

短视频拍摄设备租赁与排期系统：按分类浏览相机、镜头、灯光、收音、稳定器、配件等拍摄设备，选择设备与租期下单，系统自动做排期冲突检查并计算总价，支持订单查询与取消。

## 二、技术栈

| 层次 | 技术 |
| --- | --- |
| 表现层 | JSP + JSTL 1.2（`http://java.sun.com/jsp/jstl/core`） |
| 控制层 | Servlet 4.0（`@WebServlet`，`javax.servlet.*`） |
| 业务层 | Service（RentalService / UserService） |
| 数据层 | DAO + JDBC `PreparedStatement` |
| 数据库 | MySQL 8 |
| 容器 | Apache Tomcat 9.0.x |
| JDK | JDK 8 |
| 构建 | Maven 3.8+，打包 WAR |

## 三、核心功能

- 设备浏览：按分类筛选、关键词搜索、价格排序、仅看可租。
- 登录会话：登录写入 `HttpSession`，未登录访问下单页被 `LoginFilter` 拦截，注销调用 `session.invalidate()`。
- 租赁下单：选设备与日期，JS 实时算总价。
- 业务规则（真实生效）：
  - 维修中的设备不可租；
  - 结束日期不能早于开始日期；
  - 同一设备租期重叠（未取消订单）即冲突，提示换时间；
  - 总价 = 天数（含首尾）× 日租金。
- 订单管理：查看、按状态/关键词筛选、取消（取消后时间段重新放出）。
- 排期查看：按设备查看已订时间段。

## 四、本地开发启动方式

1. 安装 JDK 8、Maven 3.8+、Tomcat 9、MySQL 8。
2. 导入数据库（见 `DEPLOY.md` 的建库命令）。
3. 修改 `src/main/resources/db.properties` 中的数据库连接参数。
4. 在项目根目录执行：
   ```bash
   mvn clean package
   ```
5. 将 `target/video-rental.war` 复制到 Tomcat 的 `webapps` 目录，启动 Tomcat。
6. 浏览器访问 `http://localhost:8080/video-rental/`。

演示账号：`admin / 123456`（数据来自 MySQL 的 `app_user` 表）。

## 五、部署方式入口

完整、可复现的部署步骤见 [DEPLOY.md](DEPLOY.md)。

## 六、配对部署验证

本项目已在 Windows 11 本机环境中依据 `DEPLOY.md` 完成非 IDE 命令行部署验证（Tomcat 9.0.123 + MySQL 8.4.9 独立实例，端口 3307）。配对双向部署的实际结果与证据见实验六、实验七报告；截至本次提交，搭档独立部署本项目的确认材料尚未获得，因此在报告中如实记为“未确认”，不作已成功表述。

## 七、路由

| 路径 | 说明 |
| --- | --- |
| `/` | 首页（统计数据） |
| `/hello` | Servlet 生命周期示例 |
| `/equipment` | 设备列表、筛选、新增 |
| `/login` `/logout` | 登录与注销 |
| `/rent` | 下单（需登录）与取消 |
| `/orders` | 订单列表与统计 |
| `/schedule` | 排期查看 |
