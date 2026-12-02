<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>我的订单</title><link rel="stylesheet" href="css/style.css"></head>
<body>
<header><h1>📋 我的订单</h1><p>已预订、已取消一目了然，收入只算未取消的订单</p><nav><a href="index.jsp">🏠 首页</a><a href="equipment">📷 设备列表</a><a href="rent">🛒 我要租设备</a><a href="orders">📋 我的订单</a><a href="schedule">🗓️ 排期查看</a></nav></header>
<main>
<section class="stats">
  <div class="stat"><b>${totalOrders}</b><span>订单总数</span></div>
  <div class="stat"><b>${activeOrders}</b><span>进行中（已预订）</span></div>
  <div class="stat"><b>${cancelledOrders}</b><span>已取消</span></div>
  <div class="stat"><b>¥${revenue}</b><span>在租订单总金额</span></div>
</section>
<form class="panel" method="get" action="orders">
  状态：<select name="status"><option value="">全部</option><option value="已预订" ${status == '已预订' ? 'selected' : ''}>已预订</option><option value="已取消" ${status == '已取消' ? 'selected' : ''}>已取消</option></select>
  关键词：<input name="keyword" value="${keyword}" placeholder="搜设备名或租用人">
  <button type="submit">筛选</button>
</form>
<c:if test="${empty orders}"><p class="error">没有符合条件的订单。</p></c:if>
<table>
  <tr><th>订单号</th><th>设备</th><th>租用人</th><th>租期</th><th>总价</th><th>状态</th><th>操作</th></tr>
  <c:forEach var="o" items="${orders}">
    <tr>
      <td>${o.id}</td><td>${o.equipmentName}</td><td>${o.userName}</td>
      <td>${o.startDate} 至 ${o.endDate}</td><td>¥${o.totalPrice}</td>
      <td><c:choose><c:when test="${o.status == '已预订'}"><span class="badge badge-booked">📌 已预订</span></c:when><c:otherwise><span class="badge badge-cancel">↩️ 已取消</span></c:otherwise></c:choose></td>
      <td>
        <c:if test="${o.status == '已预订'}">
          <form method="post" action="rent" style="display:inline">
            <input type="hidden" name="action" value="cancel">
            <input type="hidden" name="orderId" value="${o.id}">
            <button type="submit">取消</button>
          </form>
        </c:if>
      </td>
    </tr>
  </c:forEach>
</table>
</main>
</body></html>
