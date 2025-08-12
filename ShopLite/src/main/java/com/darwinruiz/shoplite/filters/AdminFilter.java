package com.darwinruiz.shoplite.filters;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Requisito: permitir /admin solo a usuarios con rol "ADMIN"; los demás ven 403.jsp.
 */
@WebFilter("/admin/*")
public class AdminFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);

        if (session != null
                && Boolean.TRUE.equals(session.getAttribute("auth"))
                && "ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            // Usuario con sesión activa y rol ADMIN, permitir acceso
            chain.doFilter(request, response);
        } else {
            // Usuario no autorizado, enviar a página 403.jsp (Forbidden)
            req.getRequestDispatcher("/403.jsp").forward(req, res);
        }
    }
}