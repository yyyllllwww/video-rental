<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>短视频拍摄设备租赁与排期系统</title><link rel="stylesheet" href="css/style.css"></head>
<body>
<header><h1>🎬 短视频拍摄设备租赁与排期系统</h1><p>相机、镜头、灯光、收音、稳定器一站式租齐，排期冲突自动帮你避开</p><nav><a href="index.jsp">🏠 首页</a><a href="equipment">📷 设备列表</a><a href="rent">🛒 我要租设备</a><a href="orders">📋 我的订单</a><a href="schedule">🗓️ 排期查看</a><c:choose><c:when test="${sessionScope.user != null}"><a href="logout">🚪 注销(${sessionScope.user.realName})</a></c:when><c:otherwise><a href="login.jsp">🔐 登录</a></c:otherwise></c:choose></nav></header>
<main>
<c:if test="${param.msg == 'logout'}"><p class="error" style="background:#ecfdf5;border-color:#a7f3d0;color:#065f46">已成功注销，会话已清除。</p></c:if>
  <section class="hero">
    <img class="hero-img" src="images/hero.jpg" alt="拍摄现场">
    <h2>拍一条好视频，先从租对设备开始</h2>
    <p>按天租、按需租：选好设备和日期，系统自动查撞期、算总价，取消后时间段立刻放出。</p>
    <p><a class="btn" href="equipment">开始挑设备 →</a> <a class="btn secondary" href="schedule">先看排期 →</a></p>
  </section>
  <section class="stats">
    <div class="stat"><b>${eqCount}</b><span>台在库设备</span></div>
    <div class="stat"><b>${catCount}</b><span>大设备分类</span></div>
    <div class="stat"><b>${orderCount}</b><span>条已有订单</span></div>
    <div class="stat"><b>¥50 起</b><span>最低日租金</span></div>
  </section>
  <h2>🔥 热门拍摄套餐（按天计价，点进去单租也行）</h2>
  <div class="grid">
    <div class="card"><div class="icon">🤳</div><h3>Vlog 轻装套餐</h3><p>A7M4 + RS3 + 罗德指向麦，边走边拍不抖。</p><p class="price">¥460 / 天</p><p><a class="btn" href="equipment?keyword=索尼">去挑同款 →</a></p></div>
    <div class="card"><div class="icon">🎙️</div><h3>访谈影棚套餐</h3><p>A7M4 + 爱图仕 120D + 罗德指向麦，脸亮声清。</p><p class="price">¥430 / 天</p><p><a class="btn" href="equipment?category=灯光">去挑灯光 →</a></p></div>
    <div class="card"><div class="icon">🚁</div><h3>航拍 + 地面套餐</h3><p>Mini 4 Pro + 神牛摄影灯 + 罗德指向麦。</p><p class="price">¥290 / 天</p><p><a class="btn" href="equipment?category=配件">去挑配件 →</a></p></div>
  </div>
  <h2>系统能做什么</h2>
  <div class="grid">
    <div class="card"><div class="icon">🔍</div><h3>按分类、关键词找设备</h3><p>按分类、关键词找设备，还能按价格排序。</p></div>
    <div class="card"><div class="icon">🗓️</div><h3>排期冲突自动检查</h3><p>同一设备、同一时间段只能订一次，撞期直接提示换时间。</p></div>
    <div class="card"><div class="icon">🧮</div><h3>价格实时算清</h3><p>选好日期，总价 = 天数（含首尾）× 日租金，立刻显示。</p></div>
    <div class="card"><div class="icon">↩️</div><h3>订单可取消</h3><p>取消后时间段重新放出，排期页一目了然。</p></div>
  </div>
  <p><small>技术：JavaEE8 Servlet + JSP + JSTL · Tomcat 9 · JDK 8 · MySQL 8</small></p>
</main>
<footer>短视频拍摄设备租赁与排期系统 · Java EE 课程项目 · Servlet + JSP + Tomcat 9</footer>
</body></html>
