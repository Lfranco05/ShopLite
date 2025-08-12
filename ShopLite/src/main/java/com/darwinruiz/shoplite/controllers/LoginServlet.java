package com.darwinruiz.shoplite.controllers;

import com.darwinruiz.shoplite.models.User;
import com.darwinruiz.shoplite.repositories.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;


/**
 * Requisito: autenticar, regenerar sesión y guardar auth, userEmail, role, TTL.
 */
@WebServlet("/auth/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // Evitar valores nulos o con espacios extras
        if (email != null) email = email.trim();
        if (password != null) password = password.trim();

        UserRepository repo = new UserRepository();
        Optional<User> optionalUser = repo.findByEmail(email);

        // Validar credenciales
        if (optionalUser.isEmpty() || !optionalUser.get().getPassword().equals(password)) {
            // Credenciales inválidas, redirigir con error
            response.sendRedirect(request.getContextPath() + "/login.jsp?err=1");
            return;
        }

        User user = optionalUser.get();

        // Invalidar sesión previa si existe
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }

        // Crear nueva sesión y asignar atributos
        HttpSession session = request.getSession(true);
        session.setAttribute("auth", true);
        session.setAttribute("userEmail", user.getEmail());
        session.setAttribute("role", user.getRole());
        session.setMaxInactiveInterval(30 * 60); // 30 minutos

        // Redirigir a home
        response.sendRedirect(request.getContextPath() + "/home");
    }
}