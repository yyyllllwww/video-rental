package com.video.rental.servlet;

import com.video.rental.model.Equipment;
import com.video.rental.service.RentalService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

/** 下单与取消 Controller：业务校验交给 Service，冲突时回表单提示。 */
@WebServlet("/rent")
public class RentalServlet extends HttpServlet {
    private final RentalService service = new RentalService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String id = req.getParameter("equipmentId");
        if (id != null && !id.isEmpty()) {
            Equipment e = service.getEquipment(Long.parseLong(id));
            req.setAttribute("equipment", e);
        }
        req.setAttribute("equipments", service.listEquipments(null, null, false, null));
        req.getRequestDispatcher("/rent.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if ("cancel".equals(action)) {
            service.cancelOrder(Long.parseLong(req.getParameter("orderId")));
            resp.sendRedirect(req.getContextPath() + "/orders?msg=cancelled");
            return;
        }
        try {
            service.createOrder(Long.parseLong(req.getParameter("equipmentId")),
                    req.getParameter("userName"), req.getParameter("phone"),
                    LocalDate.parse(req.getParameter("startDate")),
                    LocalDate.parse(req.getParameter("endDate")));
            resp.sendRedirect(req.getContextPath() + "/orders?msg=created");
        } catch (IllegalArgumentException ex) {
            req.setAttribute("error", ex.getMessage());
            req.setAttribute("equipments", service.listEquipments(null, null, false, null));
            req.getRequestDispatcher("/rent.jsp").forward(req, resp);
        }
    }
}
