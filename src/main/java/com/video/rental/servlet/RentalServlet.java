package com.video.rental.servlet;

import com.video.rental.dao.InMemoryStore;
import com.video.rental.model.Equipment;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

/** 下单与取消：下单前先做排期冲突校验，冲突时回到表单并提示原因。 */
@WebServlet("/rent")
public class RentalServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String id = req.getParameter("equipmentId");
        if (id != null && !id.isEmpty()) {
            Equipment e = InMemoryStore.getInstance().getEquipment(Long.parseLong(id));
            req.setAttribute("equipment", e);
        }
        req.setAttribute("equipments", InMemoryStore.getInstance().listEquipments(null, null));
        req.getRequestDispatcher("/rent.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if ("cancel".equals(action)) {
            InMemoryStore.getInstance().cancelOrder(Long.parseLong(req.getParameter("orderId")));
            resp.sendRedirect(req.getContextPath() + "/orders");
            return;
        }
        try {
            InMemoryStore.getInstance().createOrder(
                    Long.parseLong(req.getParameter("equipmentId")),
                    req.getParameter("userName"),
                    req.getParameter("phone"),
                    LocalDate.parse(req.getParameter("startDate")),
                    LocalDate.parse(req.getParameter("endDate")));
            resp.sendRedirect(req.getContextPath() + "/orders");
        } catch (IllegalArgumentException ex) {
            req.setAttribute("error", ex.getMessage());
            req.setAttribute("equipments", InMemoryStore.getInstance().listEquipments(null, null));
            req.getRequestDispatcher("/rent.jsp").forward(req, resp);
        }
    }
}
