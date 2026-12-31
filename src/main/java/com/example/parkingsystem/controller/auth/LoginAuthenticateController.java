package com.example.parkingsystem.controller.auth;

import com.example.parkingsystem.dto.auth.AdminDTO;
import com.example.parkingsystem.service.auth.AdminService;
import com.example.parkingsystem.service.auth.AttemptLimitService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.log4j.Log4j2;

import java.io.IOException;

@Log4j2
@WebServlet("/login/authenticate")
public class LoginAuthenticateController extends HttpServlet {
    private final AdminService adminService = AdminService.INSTANCE;
    private final AttemptLimitService attemptLimitService = AttemptLimitService.INSTANCE;

    // 아이디와 비밀번호를 확인하고 OTP 단계로 넘어갈 임시 세션 생성
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String adminId = trim(req.getParameter("adminId"));
        String password = req.getParameter("password");
        boolean rememberMe = "true".equals(req.getParameter("rememberMe"));

        if (adminId == null || password == null || password.isBlank()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String attemptKey = "login:" + adminId + ":" + req.getRemoteAddr();

        if (!attemptLimitService.tryAttempt(attemptKey)) {
            log.warn("로그인 시도 횟수 초과 adminId={}", adminId);
            resp.setStatus(429); // Too Many Requests
            return;
        }

        if (!adminService.authenticateAdmin(adminId, password)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        attemptLimitService.reset(attemptKey);

        AdminDTO adminDTO = adminService.getAdminById(adminId);
        if (adminDTO == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        if (!adminDTO.isActive()) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        HttpSession session = req.getSession();
        session.setAttribute("tempAdminId", adminId);
        session.setAttribute("rememberMe", rememberMe); // 쿠키는 OTP 인증 후에 발급
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    private String trim(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
