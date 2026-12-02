<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>设备列表</title><link rel="stylesheet" href="css/style.css"></head>
<body>
<header><h1>📷 设备列表</h1><p>点分类快速筛选</p><nav><a href="index.jsp">🏠 首页</a><a href="equipment">📷 设备列表</a><a href="rent">🛒 我要租设备</a><a href="orders">📋 我的订单</a><a href="schedule">🗓️ 排期查看</a></nav></header>
<main>
<div class="chips">
  <a href="equipment" class="${empty category ? 'active' : ''}">全部</a>
  <a href="equipment?category=相机" class="${category == '相机' ? 'active' : ''}">📷 相机</a>
  <a href="equipment?category=镜头" class="${category == '镜头' ? 'active' : ''}">📸 镜头</a>
  <a href="equipment?category=灯光" class="${category == '灯光' ? 'active' : ''}">💡 灯光</a>
  <a href="equipment?category=收音" class="${category == '收音' ? 'active' : ''}">🎙️ 收音</a>
  <a href="equipment?category=稳定器" class="${category == '稳定器' ? 'active' : ''}">🎥 稳定器</a>
  <a href="equipment?category=配件" class="${category == '配件' ? 'active' : ''}">🧰 配件</a>
</div>
<form class="panel" method="get" action="equipment">
  关键词：<input name="keyword" value="${keyword}" placeholder="搜名称、品牌，如：索尼、大疆">
  <input type="hidden" name="category" value="${category}">
  排序：<select name="sort">
    <option value="" ${empty sort ? 'selected' : ''}>默认（编号）</option>
    <option value="priceAsc" ${sort == 'priceAsc' ? 'selected' : ''}>价格从低到高</option>
    <option value="priceDesc" ${sort == 'priceDesc' ? 'selected' : ''}>价格从高到低</option>
  </select>
  <label><input type="checkbox" name="availableOnly" value="1" ${availableOnly ? 'checked' : ''}> 仅看可租</label>
  <button type="submit">筛选</button>
</form>
<c:if test="${empty equipments}"><p class="error">没有找到符合条件的设备，换个关键词或分类试试。</p></c:if>
<div class="grid">
  <c:forEach var="e" items="${equipments}">
    <div class="card cat-${e.category}">
      <img class="thumb" src="images/${e.image}" alt="${e.name}">
      <h3>${e.name}</h3>
      <p><span class="badge badge-cat">${e.category}</span> ${e.brand}</p>
      <p>${e.description}</p>
      <p class="price">¥${e.dailyPrice} / 天
        <c:choose><c:when test="${e.status == '可租'}"><span class="badge badge-ok">✅ 可租</span></c:when>
        <c:otherwise><span class="badge badge-bad">🔧 维修中</span></c:otherwise></c:choose></p>
      <p><a class="btn" href="rent?equipmentId=${e.id}">租这台 →</a> <a href="schedule?equipmentId=${e.id}">看排期</a></p>
    </div>
  </c:forEach>
</div>
<h3>➕ 新增设备（演示）</h3>
<form class="panel" method="post" action="equipment">
  名称：<input name="name" required> 分类：<input name="category" required placeholder="相机 / 镜头 / 灯光…">
  品牌：<input name="brand"> 日租金：<input name="dailyPrice" type="number" step="0.01" required>
  描述：<input name="description">
  <button type="submit">添加</button>
</form>
</main>
<footer>维修中的设备下单时会被系统拦下。</footer>
</body></html>
