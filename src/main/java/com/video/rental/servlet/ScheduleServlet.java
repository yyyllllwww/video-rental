package com.video.rental.servlet;

import com.video.rental.service.RentalService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 排期页 Controller：查看每台设备在哪些日期段已被预订。 */
@WebServlet("/schedule")
public class ScheduleServlet extends HttpServlet {
    private final RentalService service = new RentalService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String id = req.getParameter("equipmentId");
        req.setAttribute("equipments", service.listEquipments(null, null, false, null));
        req.setAttribute("allOrders", service.listOrders());
        if (id != null && !id.isEmpty()) {
            long equipmentId = Long.parseLong(id);
            req.setAttribute("orders", service.listOrdersByEquipment(equipmentId));
            req.setAttribute("selectedId", equipmentId);
        } else {
            req.setAttribute("orders", service.listOrders());
        }
        req.getRequestDispatcher("/schedule.jsp").forward(req, resp);
    }
}
