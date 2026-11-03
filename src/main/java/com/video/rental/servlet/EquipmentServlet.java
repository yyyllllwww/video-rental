package com.video.rental.servlet;

import com.video.rental.dao.InMemoryStore;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 设备列表：支持按分类筛选、按名称/品牌搜索。 */
@WebServlet("/equipment")
public class EquipmentServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String category = req.getParameter("category");
        String keyword = req.getParameter("keyword");
        String sort = req.getParameter("sort");
        java.util.List<com.video.rental.model.Equipment> list = InMemoryStore.getInstance().listEquipments(category, keyword, sort);
        boolean availableOnly = "1".equals(req.getParameter("availableOnly"));
        if (availableOnly) { list = list.stream().filter(e -> "可租".equals(e.getStatus())).collect(java.util.stream.Collectors.toList()); }
        req.setAttribute("equipments", list);
        req.setAttribute("availableOnly", availableOnly);
        req.setAttribute("sort", sort == null ? "" : sort);
        req.setAttribute("category", category == null ? "" : category);
        req.setAttribute("keyword", keyword == null ? "" : keyword);
        req.getRequestDispatcher("/equipment.jsp").forward(req, resp);
    }

    /** 新增设备（课程演示：表单提交后回到设备列表）。 */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String name = req.getParameter("name");
        String category = req.getParameter("category");
        String brand = req.getParameter("brand");
        double price = Double.parseDouble(req.getParameter("dailyPrice"));
        InMemoryStore.getInstance().addEquipment(name, category, brand, price, "可租",
                req.getParameter("description"));
        resp.sendRedirect(req.getContextPath() + "/equipment");
    }
}
