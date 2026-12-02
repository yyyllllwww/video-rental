package com.video.rental.servlet;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 实验一：Servlet 生命周期与请求响应模型示例。
 * 映射路径 /hello；在 init/service/doGet/destroy 中记录日志，观察生命周期。
 */
@WebServlet(urlPatterns = "/hello", loadOnStartup = 1)
public class HelloServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private String serverTimePattern;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        serverTimePattern = "yyyy-MM-dd HH:mm:ss";
        System.out.println("[HelloServlet] init() 调用：Servlet 实例初始化完成");
    }

    /** 重写 service 观察每次请求都会经过 service 分发。 */
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        System.out.println("[HelloServlet] service() 调用：" + req.getMethod() + " " + req.getRequestURI());
        super.service(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");
        String name = req.getParameter("name");
        if (name == null || name.trim().isEmpty()) {
            name = "JavaEE 8 学习者";
        }
        String now = new SimpleDateFormat(serverTimePattern).format(new Date());
        System.out.println("[HelloServlet] doGet() 调用：name=" + name);

        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html lang='zh-CN'><head><meta charset='UTF-8'><title>Hello Servlet</title></head><body>");
        out.println("<h1>Hello, " + name + "！</h1>");
        out.println("<p>当前服务器时间：" + now + "</p>");
        out.println("<p>这是一段自定义信息：本响应由 JavaEE8 (javax.servlet) Servlet 生成，运行在 Tomcat9 上，中文编码为 UTF-8。</p>");
        out.println("<p><a href='equipment'>返回设备列表</a></p>");
        out.println("</body></html>");
    }

    @Override
    public void destroy() {
        System.out.println("[HelloServlet] destroy() 调用：Servlet 实例被销毁");
    }
}
