package com.darwinruiz.shoplite.filters;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Requisito: bloquear todo lo no público si no existe una sesión con auth=true.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        String uri = req.getRequestURI();

        // Definir páginas públicas, accesibles sin autenticación
        boolean isPublicPage =
                uri.endsWith("index.jsp") ||
                        uri.endsWith("login.jsp") ||
                        uri.equals(req.getContextPath() + "/") ||
                        uri.endsWith("/auth/login") ||
                        uri.contains("/css/") ||
                        uri.contains("/js/") ||
                        uri.contains("/images/");

        if (isPublicPage) {
            // Permitir acceso a páginas públicas
            chain.doFilter(request, response);
            return;
        }

        // Para páginas privadas, validar sesión y atributo "auth"
        if (session != null && Boolean.TRUE.equals(session.getAttribute("auth"))) {
            chain.doFilter(request, response);
        } else {
            // Si no está autenticado, redirigir a login.jsp
            res.sendRedirect(req.getContextPath() + "/login.jsp");
        }
    }
}