<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>登录 - 短视频拍摄设备租赁与排期系统</title><link rel="stylesheet" href="css/style.css"></head>
<body>
<header><h1>🔐 用户登录</h1><p>下单前请先登录，会话由 HttpSession 维护</p><nav><a href="index.jsp">🏠 首页</a></nav></header>
<main>
<c:if test="${not empty error}"><p class="error">⚠️ ${error}</p></c:if>
<c:if test="${param.msg == 'needLogin'}"><p class="error">请先登录后再下单。</p></c:if>
<form class="panel" method="post" action="login">
  <p>用户名：<input name="username" required placeholder="演示账号：admin"></p>
  <p>密码：<input name="password" type="password" required placeholder="演示密码：123456"></p>
  <button type="submit">登录</button>
</form>
<p><small>演示账号：admin / 123456，或 demo / demo123。数据来自 MySQL 的 app_user 表。</small></p>
</main>
</body></html>
