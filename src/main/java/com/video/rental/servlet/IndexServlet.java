package com.video.rental.servlet;

import com.video.rental.service.RentalService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 首页 Controller：把统计数据算好后交给 JSP 用 JSTL 展示，JSP 中不再写 Java 脚本片段。 */
@WebServlet("/home")
public class IndexServlet extends HttpServlet {
    private final RentalService service = new RentalService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("eqCount", service.listEquipments(null, null, false, null).size());
        req.setAttribute("orderCount", service.listOrders().size());
        req.setAttribute("catCount", 6);
        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }
}
