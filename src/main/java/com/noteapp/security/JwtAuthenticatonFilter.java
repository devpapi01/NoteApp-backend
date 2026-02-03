package com.noteapp.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class JwtAuthenticatonFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticatonFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/auth/") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/api-docs") ||
                path.startsWith("/v3/api-docs")||
                path.contains("/allpl");
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
    String authHeader= request.getHeader("Authorization");


    if(authHeader!=null && authHeader.startsWith("Bearer ")){
        String token = authHeader.substring(7);
        if (jwtUtil.isTokenValid(token) && !jwtUtil.isTokenExpired(token)){
            Long userId= jwtUtil.extractUserId(token);
            String email = jwtUtil.extractEmail(token);
            UsernamePasswordAuthenticationToken authentication=new UsernamePasswordAuthenticationToken(userId, null,new ArrayList<>());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            request.setAttribute("userId", userId);
            request.setAttribute("userEmail", email);
            SecurityContextHolder.getContext().setAuthentication((authentication));
        }
    }
    filterChain.doFilter(request,response);
    }
}
