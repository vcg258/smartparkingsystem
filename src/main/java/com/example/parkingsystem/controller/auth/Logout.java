package com.example.parkingsystem.controller.auth;


import com.example.parkingsystem.dto.auth.AdminDTO;
import com.example.parkingsystem.service.auth.AdminService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import lombok.extern.log4j.Log4j2;

import java.io.IOException;

@Log4j2
@WebServlet("/logout")
public class Logout extends HttpServlet {
    private final AdminService adminService = AdminService.INSTANCE;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);

        // 유효성
        if (session != null) {
            String adminId = (String) session.getAttribute("adminId");
            log.info("{} 로그아웃", adminId);
            clearUuid(adminId);
            session.removeAttribute("adminId");
            session.invalidate();
        }
        Cookie[] cookie = req.getCookies();
        if (cookie != null) {
            for (Cookie c : cookie) {
                if ("rememberMe".equals(c.getName())) {
                    // 세션이 먼저 만료됐어도 자동 로그인 토큰 삭제
                    AdminDTO adminDTO = adminService.getAdminByUuid(c.getValue());
                    if (adminDTO != null) {
                        clearUuid(adminDTO.getAdminId());
                    }
                    c.setPath("/"); // 발급할 때와 경로가 같아야 삭제됨
                }
                c.setMaxAge(0);
                resp.addCookie(c);
            }
        }
        resp.sendRedirect(req.getContextPath() + "/login");
    }

    // DB의 자동 로그인 토큰 삭제
    private void clearUuid(String adminId) {
        if (adminId != null) {
            adminService.modifyUUID(AdminDTO.builder().adminId(adminId).build());
        }
    }
}
