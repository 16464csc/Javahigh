package org.example.nowspringboot1.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.nowspringboot1.entities.Student;
import org.example.nowspringboot1.service.IStudentService;
import org.example.nowspringboot1.util.SecurityContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    @Autowired
    private IStudentService studentService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        try {
            String token = request.getHeader("X-Token");
            if (token != null && !token.isEmpty()) {
                Student student = studentService.getStudentByToken(token);
                if (student != null) {
                    SecurityContext.setCurrentUser(student);
                }
            }
            chain.doFilter(request, response);
        } finally {
            SecurityContext.clear();
        }
    }
}
