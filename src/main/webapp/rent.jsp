<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>我要租设备</title><link rel="stylesheet" href="css/style.css"></head>
<body>
<header><h1>🛒 我要租设备</h1><p>选设备、选日期，总价实时算清</p><nav><a href="index.jsp">🏠 首页</a><a href="equipment">📷 设备列表</a><a href="rent">🛒 我要租设备</a><a href="orders">📋 我的订单</a><a href="schedule">🗓️ 排期查看</a></nav></header>
<main>
<c:if test="${not empty error}"><p class="error">⚠️ ${error}</p></c:if>
<c:if test="${not empty equipment}"><p><img class="thumb-sm" src="images/${equipment.image}" alt="${equipment.name}"> ${equipment.name} · ¥${equipment.dailyPrice} / 天</p></c:if>
<form class="panel" method="post" action="rent">
  <p>设备：
    <select id="eq" name="equipmentId" required>
      <c:forEach var="e" items="${equipments}">
        <option value="${e.id}" data-price="${e.dailyPrice}" ${equipment != null && equipment.id == e.id ? 'selected' : ''}>${e.name}（¥${e.dailyPrice}/天，${e.status}）</option>
      </c:forEach>
    </select>
  </p>
  <p>姓名：<input name="userName" required placeholder="租用人姓名"> 电话：<input name="phone" required placeholder="联系电话"></p>
  <p>开始日期：<input id="start" name="startDate" type="date" required> 结束日期：<input id="end" name="endDate" type="date" required></p>
  <div class="calc" id="calc">👆 选好设备和日期后，这里会实时显示天数和总价</div>
  <p><small>总价 = 天数（含首尾）× 日租金；撞期会提示换时间。</small></p>
  <button type="submit">提交预订</button>
</form>
<script>
function calc() {
  var sel = document.getElementById('eq');
  var price = parseFloat(sel.options[sel.selectedIndex].dataset.price || 0);
  var s = document.getElementById('start').value, e = document.getElementById('end').value;
  var box = document.getElementById('calc');
  if (!s || !e) { box.textContent = '👆 请先选好开始和结束日期'; return; }
  var days = Math.round((new Date(e) - new Date(s)) / 86400000) + 1;
  if (days <= 0) { box.textContent = '⚠️ 结束日期不能早于开始日期，请重新选日期'; return; }
  box.textContent = '🧮 共 ' + days + ' 天 × ¥' + price + ' / 天 = ¥' + (days * price);
}
document.getElementById('eq').addEventListener('change', calc);
document.getElementById('start').addEventListener('change', calc);
document.getElementById('end').addEventListener('change', calc);
calc();
</script>
</main>
</body></html>
