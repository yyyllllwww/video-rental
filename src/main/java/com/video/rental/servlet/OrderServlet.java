package com.video.rental.servlet;

import com.video.rental.model.RentalOrder;
import com.video.rental.service.RentalService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 订单列表 Controller：从数据库读取，按状态和关键词筛选并统计。 */
@WebServlet("/orders")
public class OrderServlet extends HttpServlet {
    private final RentalService service = new RentalService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String status = req.getParameter("status");
        String keyword = req.getParameter("keyword");
        List<RentalOrder> all = service.listOrders();
        List<RentalOrder> orders = all;
        if (status != null && !status.isEmpty()) {
            orders = orders.stream().filter(o -> status.equals(o.getStatus()))
                    .collect(java.util.stream.Collectors.toList());
        }
        if (keyword != null && !keyword.isEmpty()) {
            final String kw = keyword;
            orders = orders.stream().filter(o -> o.getEquipmentName().contains(kw) || o.getUserName().contains(kw))
                    .collect(java.util.stream.Collectors.toList());
        }
        double revenue = all.stream().filter(o -> "已预订".equals(o.getStatus()))
                .mapToDouble(RentalOrder::getTotalPrice).sum();
        long active = all.stream().filter(o -> "已预订".equals(o.getStatus())).count();
        long cancelled = all.stream().filter(o -> "已取消".equals(o.getStatus())).count();

        req.setAttribute("orders", orders);
        req.setAttribute("status", status == null ? "" : status);
        req.setAttribute("keyword", keyword == null ? "" : keyword);
        req.setAttribute("totalOrders", all.size());
        req.setAttribute("activeOrders", active);
        req.setAttribute("cancelledOrders", cancelled);
        req.setAttribute("revenue", revenue);
        req.setAttribute("msg", req.getParameter("msg"));
        req.getRequestDispatcher("/orders.jsp").forward(req, resp);
    }
}
