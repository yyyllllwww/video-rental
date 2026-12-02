package com.video.rental.filter;

import com.video.rental.model.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录检查过滤器：保护 /rent（下单）路径。
 * 拦截路径 /rent；放行规则：session 中有 user 属性则放行，否则跳转到 login.jsp。
 * 过滤器链顺序：EncodingFilter(urlPatterns=/*) 先执行编码，再执行本过滤器登录检查。
 */
@WebFilter(urlPatterns = "/rent", filterName = "LoginFilter")
public class LoginFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("[LoginFilter] init()：登录检查过滤器初始化，拦截 /rent");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user == null) {
            if (session == null) {
                session = req.getSession();
            }
            session.setAttribute("redirectAfterLogin", req.getRequestURI());
            resp.sendRedirect(req.getContextPath() + "/login.jsp?msg=needLogin");
            return;
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        System.out.println("[LoginFilter] destroy()：登录检查过滤器销毁");
    }
}
