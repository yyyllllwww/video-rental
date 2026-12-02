# DEPLOY.md — 短视频拍摄设备租赁与排期系统部署手册

> 目标：让一个没有参与开发的人，也能从零复现部署。全程使用课程基线 **JavaEE8 + Tomcat9 + JDK8 + MySQL8**，不涉及 JakartaEE / Tomcat10。

## 1. 环境前提

- 操作系统：Windows 10/11（Linux/macOS 命令类似）
- JDK：8（验证命令 `java -version`，应显示 1.8.x）
- Maven：3.8+（验证命令 `mvn -v`）
- Tomcat：9.0.x（验证 `bin/version.bat`，应显示 `Apache Tomcat/9.0.x`）
- MySQL：8.x（本机演示实例端口 3307，见下文）
- 浏览器：Edge / Chrome

## 2. 构建命令

在项目根目录执行：

```bash
mvn clean package
```

成功后生成 `target/video-rental.war`。若首次构建依赖下载失败，确认 Maven 可访问中央仓库；本机也可加 `-o` 使用已缓存依赖离线构建。

## 3. 数据库初始化

用 MySQL 客户端执行项目内的 `src/main/resources/schema.sql`：

```bash
mysql --default-character-set=utf8mb4 -h 127.0.0.1 -P 3307 -u root -p < src/main/resources/schema.sql
```

脚本会创建 `video_rental` 库、`equipment` / `rental_order` / `app_user` 三张表，并写入 12 台设备、2 条订单、2 个用户（`admin/123456`、`demo/demo123`）。

创建应用账号（最小权限）：

```sql
CREATE USER IF NOT EXISTS 'vrent'@'127.0.0.1' IDENTIFIED BY 'Vrent@123456';
GRANT ALL PRIVILEGES ON video_rental.* TO 'vrent'@'127.0.0.1';
FLUSH PRIVILEGES;
```

## 4. 配置数据库连接

编辑 `src/main/resources/db.properties`（这是实验五的加固点：密码、端口外置，代码中无硬编码）：

```properties
jdbc.url=jdbc:mysql://127.0.0.1:3307/video_rental?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
jdbc.username=vrent
jdbc.password=Vrent@123456
```

改完配置后需重新执行 `mvn clean package`。

## 5. 启动命令

```bash
# 命令行启动 Tomcat9（脱离 IDE）
cd <Tomcat9目录>/bin
catalina.bat run
```

观察日志出现 `部署已在...内完成` 即部署成功。也可把 `target/video-rental.war` 复制到 `<Tomcat9>/webapps/` 后由 Tomcat 自动部署。

## 6. 验证访问方式

- 浏览器访问 `http://<主机IP>:8080/video-rental/`，应看到首页统计（12 台设备、6 大分类）。
- 验证 Servlet：`http://<主机IP>:8080/video-rental/hello?name=Tom`。
- 登录：`admin / 123456`；登录后访问 `/rent` 下单页不再被拦截。
- 数据库核对：
  ```bash
  mysql -h 127.0.0.1 -P 3307 -u vrent -p -D video_rental -e "SELECT * FROM rental_order;"
  ```

## 7. 常见问题

- **404 / 静态资源无样式**：确认 WAR 包名是 `video-rental.war`，上下文路径为 `/video-rental`；首页由 `/home` Servlet 提供，不要手写根路径映射 `/`（会吞掉静态资源）。
- **中文乱码**：确认 `EncodingFilter` 生效，且数据库连接串含 `characterEncoding=utf8`。
- **数据库连接被拒**：确认 MySQL 端口与 `db.properties` 一致；账号 `vrent` 是否允许从应用所在主机连接。
- **Tomcat 版本不对**：本应用使用 `javax.servlet.*`，必须部署在 Tomcat 9；部署到 Tomcat 10+ 会因 `jakarta.*` 缺失而失败。
- **端口冲突**：8080 被占用时修改 `<Tomcat9>/conf/server.xml` 的 Connector port。
- **WAR 未解压**：检查 Tomcat 是否有写入 webapps 目录的权限。
