package com.video.rental.servlet;

import com.video.rental.dao.InMemoryStore;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 订单列表页。 */
@WebServlet("/orders")
public class OrderServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        InMemoryStore.getInstance().seedDemoOrderIfEmpty();
        String status = req.getParameter("status");
        String keyword = req.getParameter("keyword");
        java.util.List<com.video.rental.model.RentalOrder> orders = InMemoryStore.getInstance().listOrders();
        if (status != null && !status.isEmpty()) {
            orders = orders.stream().filter(o -> status.equals(o.getStatus())).collect(java.util.stream.Collectors.toList());
        }
        if (keyword != null && !keyword.isEmpty()) {
            orders = orders.stream().filter(o -> o.getEquipmentName().contains(keyword) || o.getUserName().contains(keyword)).collect(java.util.stream.Collectors.toList());
        }
        java.util.List<com.video.rental.model.RentalOrder> all = InMemoryStore.getInstance().listOrders();
        double revenue = all.stream().filter(o -> "已预订".equals(o.getStatus())).mapToDouble(com.video.rental.model.RentalOrder::getTotalPrice).sum();
        long active = all.stream().filter(o -> "已预订".equals(o.getStatus())).count();
        long cancelled = all.stream().filter(o -> "已取消".equals(o.getStatus())).count();
        req.setAttribute("orders", orders);
        req.setAttribute("status", status == null ? "" : status);
        req.setAttribute("keyword", keyword == null ? "" : keyword);
        req.setAttribute("totalOrders", all.size());
        req.setAttribute("activeOrders", active);
        req.setAttribute("cancelledOrders", cancelled);
        req.setAttribute("revenue", revenue);
        req.getRequestDispatcher("/orders.jsp").forward(req, resp);
    }
}
