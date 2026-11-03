package com.video.rental.servlet;

import com.video.rental.dao.InMemoryStore;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 排期页：可按设备筛选，查看某设备在哪些日期段已被预订。 */
@WebServlet("/schedule")
public class ScheduleServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        InMemoryStore.getInstance().seedDemoOrderIfEmpty();
        String id = req.getParameter("equipmentId");
        req.setAttribute("equipments", InMemoryStore.getInstance().listEquipments(null, null));
        req.setAttribute("allOrders", InMemoryStore.getInstance().listOrders());
        if (id != null && !id.isEmpty()) {
            long equipmentId = Long.parseLong(id);
            req.setAttribute("orders", InMemoryStore.getInstance().listOrdersByEquipment(equipmentId));
            req.setAttribute("selectedId", equipmentId);
        } else {
            req.setAttribute("orders", InMemoryStore.getInstance().listOrders());
        }
        req.getRequestDispatcher("/schedule.jsp").forward(req, resp);
    }
}
