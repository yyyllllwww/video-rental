package com.video.rental.servlet;

import com.video.rental.model.Equipment;
import com.video.rental.service.RentalService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 设备列表 Controller：取参数、调 Service、转发 JSP。 */
@WebServlet("/equipment")
public class EquipmentServlet extends HttpServlet {
    private final RentalService service = new RentalService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String category = req.getParameter("category");
        String keyword = req.getParameter("keyword");
        String sort = req.getParameter("sort");
        boolean availableOnly = "1".equals(req.getParameter("availableOnly"));
        List<Equipment> list = service.listEquipments(category, keyword, availableOnly, sort);

        req.setAttribute("equipments", list);
        req.setAttribute("availableOnly", availableOnly);
        req.setAttribute("sort", sort == null ? "" : sort);
        req.setAttribute("category", category == null ? "" : category);
        req.setAttribute("keyword", keyword == null ? "" : keyword);
        req.setAttribute("msg", req.getParameter("msg"));
        req.getRequestDispatcher("/equipment.jsp").forward(req, resp);
    }

    /** 新增设备：校验失败时把错误带回列表页。 */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            service.addEquipment(req.getParameter("name"), req.getParameter("category"),
                    req.getParameter("brand"), Double.parseDouble(req.getParameter("dailyPrice")),
                    req.getParameter("description"));
            resp.sendRedirect(req.getContextPath() + "/equipment?msg=added");
        } catch (IllegalArgumentException ex) {
            req.setAttribute("error", ex.getMessage());
            doGet(req, resp);
        }
    }
}
