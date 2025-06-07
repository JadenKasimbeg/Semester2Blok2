package com.election.backendjava.Config;

import com.election.backendjava.Utils.JwtUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtFilter implements Filter {

    private final JwtUtil jwtUtil;

    // Constructor injectie van JwtUtil om tokens te valideren
    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // Cast naar HttpServletRequest en HttpServletResponse om HTTP-specifieke methodes te gebruiken
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Haal de Authorization header op (waar meestal "Bearer <token>" in staat)
        String authHeader = httpRequest.getHeader("Authorization");

        // Controleer of header bestaat en begint met "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                // Strip "Bearer " van de header om alleen het token te krijgen
                String token = authHeader.substring(7);

                // Valideer het token met de JwtUtil
                // Als token ongeldig is, wordt er een exception gegooid
                jwtUtil.validateTokenAndGetEmail(token);

            } catch (Exception e) {
                // Ongeldig token: stuur 401 Unauthorized terug en stop verdere verwerking
                httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT");
                return;
            }
        } else if (
            // Als het een POST request is naar "/posts" zonder Authorization header
                httpRequest.getMethod().equals("POST") &&
                        httpRequest.getRequestURI().startsWith("/posts")
        ) {
            // Verplicht JWT token bij POST /posts, stuur 401 als header mist
            httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authorization header missing");
            return;
        }

        // Als alles goed is, laat het request door naar de volgende filter of controller
        chain.doFilter(request, response);
    }
}
