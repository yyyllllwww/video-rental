# 短视频拍摄设备租赁与排期系统（v3 升级版，在 v2 基础上）

> v3 相对 v2：设备卡片、排期卡片、下单页和首页都加了实物图（`src/main/webapp/images/`，本地图片，离线演示也能显示）；精简了首页和各页的多余说明文字；新增“仅看可租”筛选。图片按分类配（相机/镜头/灯光/收音/稳定器/配件），是分类代表实物图，不是每个具体型号的官方产品图。


> v2 相对 v1 的升级：首页 Hero + 数据统计 + 热门套餐；设备从表格改成彩色卡片，分类图标、状态徽章、价格排序；下单页选日期实时算总价；订单页有总数/进行中/已取消/总金额统计和状态、关键词筛选；排期页每台设备单独展示已订时间段；设备从 8 台扩到 12 台。技术栈不变，仍是 Jakarta Servlet + JSP + JSTL，Tomcat 10+，JDK 17。

## v2 新增功能

- 首页：Hero 介绍、设备/分类/订单统计、3 个热门拍摄套餐（Vlog 460 元/天、访谈 430 元/天、航拍+地面 290 元/天）
- 设备列表：卡片式展示，分类配色和图标，✅可租 / 🔧维修中徽章，支持价格从低到高、从高到低排序，关键词可搜名称、品牌、描述
- 下单页：选好设备和日期后，JS 实时显示天数和总价，结束早于开始会直接提示
- 订单页：总数、进行中、已取消、在租总金额统计；按状态和关键词筛选
- 排期页：每台设备一张卡片，列出已订时间段，没有已订的显示“随时可租”，下面仍保留订单明细表
- 设备扩充：新增佳能 R6 Mark II、大疆 RS 4、罗德 Wireless GO II、索尼 85mm 人像镜头，共 12 台

Java EE 课程项目：Jakarta Servlet + JSP + JSTL，Maven 打包为 WAR，运行于 Tomcat 10+，JDK 17。

## 功能

- 设备浏览：按分类（相机 / 镜头 / 灯光 / 收音 / 稳定器 / 配件）筛选，按名称、品牌搜索
- 设备管理（演示）：新增设备
- 租赁下单：选设备、选日期，系统自动做排期冲突检查
- 价格计算：总价 = 天数（含首尾两天）× 日租金
- 订单管理：查看订单、取消订单，取消后时间段重新放出
- 排期查看：按设备查看已被预订的日期段，避免撞期

## 核心业务逻辑

排期冲突判断（`InMemoryStore.hasConflict`）：同一设备、未取消的订单，
只要新时间段与已有时间段有重叠就冲突，即：新开始 < 已有结束（按包含日期处理）
且 已有开始 < 新结束。

## 在 IDEA 里运行（推荐，不用单独装 Tomcat）

1. 用 IDEA 打开本文件夹，等 Maven 依赖下载完成（首次联网需要几分钟）。
2. 在 IDEA 终端运行：

```bash
mvn tomcat10:run
```

3. 浏览器打开 http://localhost:8080/

也可以把 `mvn package` 打出的 `target/video-rental.war` 部署到本地 Tomcat 10+ 的 webapps 目录。

## 路由

- `/` 首页
- `/equipment` 设备列表、筛选、新增设备
- `/rent` 下单、取消订单
- `/orders` 订单列表
- `/schedule` 排期查看

## 数据说明

当前为内存数据层（`InMemoryStore`），重启后数据会重置，方便课程演示和答辩。
换 MySQL 时按 `src/main/resources/schema.sql` 建表，并把数据层换成 JDBC 实现，
Servlet 与 JSP 不用改。

## 推到 GitHub（在你自己的电脑上）

```bash
cd video-rental
git init
git add .
git commit -m "Java EE course project: video equipment rental and scheduling system"
git branch -M main
git remote add origin https://github.com/<你的用户名>/<仓库名>.git
git push -u origin main
```

把 `<你的用户名>` 和 `<仓库名>` 换成你在 GitHub 上新建的仓库信息。
