<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>排期查看</title><link rel="stylesheet" href="css/style.css"></head>
<body>
<header><h1>🗓️ 排期查看</h1><p>先看哪几天已被订走，再下单</p><nav><a href="index.jsp">🏠 首页</a><a href="equipment">📷 设备列表</a><a href="rent">🛒 我要租设备</a><a href="orders">📋 我的订单</a><a href="schedule">🗓️ 排期查看</a></nav></header>
<main>
<form class="panel" method="get" action="schedule">
  按设备查看：
  <select name="equipmentId">
    <option value="">全部设备</option>
    <c:forEach var="e" items="${equipments}">
      <option value="${e.id}" ${selectedId == e.id ? 'selected' : ''}>${e.name}</option>
    </c:forEach>
  </select>
  <button type="submit">查看</button>
</form>
<h2>📅 每台设备的已订时间段</h2>
<div class="grid">
  <c:forEach var="e" items="${equipments}">
    <div class="card cat-${e.category}">
      <img class="thumb" src="images/${e.image}" alt="${e.name}">
      <h3>${e.name}</h3>
      <p><span class="badge badge-cat">${e.category}</span> <span class="badge badge-ok">¥${e.dailyPrice} / 天</span></p>
      <div class="timeline">
        <c:set var="hasBooked" value="false"/>
        <c:forEach var="o" items="${allOrders}">
          <c:if test="${o.equipmentId == e.id && o.status == '已预订'}">
            <c:set var="hasBooked" value="true"/>
            <span>📌 ${o.startDate} 至 ${o.endDate}（${o.userName}）</span>
          </c:if>
        </c:forEach>
        <c:if test="${!hasBooked}"><span style="background:#ecfdf5;border-color:#a7f3d0;">✅ 目前没有已预订时间段，随时可租</span></c:if>
      </div>
      <p><a class="btn" href="rent?equipmentId=${e.id}">租这台 →</a></p>
    </div>
  </c:forEach>
</div>
<h2>订单明细</h2>
<table>
  <tr><th>订单号</th><th>设备</th><th>租用人</th><th>已预订时间段</th><th>状态</th></tr>
  <c:forEach var="o" items="${orders}">
    <tr><td>${o.id}</td><td>${o.equipmentName}</td><td>${o.userName}</td><td>${o.startDate} 至 ${o.endDate}</td>
    <td><c:choose><c:when test="${o.status == '已预订'}"><span class="badge badge-booked">📌 已预订</span></c:when><c:otherwise><span class="badge badge-cancel">↩️ 已取消</span></c:otherwise></c:choose></td></tr>
  </c:forEach>
</table>
<p><small>已取消的订单不占用排期，可以重新预订同一时间段。</small></p>
</main>
</body></html>
