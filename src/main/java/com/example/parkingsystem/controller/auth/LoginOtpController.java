package com.example.parkingsystem.controller.auth;

import com.example.parkingsystem.dto.auth.AdminDTO;
import com.example.parkingsystem.service.auth.AdminService;
import com.example.parkingsystem.service.auth.ValidationService;
import com.example.parkingsystem.service.setting.PaymentInfoService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.log4j.Log4j2;

import java.io.IOException;
import java.util.UUID;

@WebServlet("/login/otp")
@Log4j2
public class LoginOtpController extends HttpServlet {
    private final AdminService adminService = AdminService.INSTANCE;
    private final ValidationService validationService = ValidationService.INSTANCE;
    private final PaymentInfoService paymentInfoService = PaymentInfoService.INSTANCE;

    // OTP 인증이 끝나면 임시 세션을 실제 로그인 세션으로 전환
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        String otpCode = trim(req.getParameter("otpCode"));
        log.info("로그인 OTP 검증 요청");

        if (session == null || otpCode == null) {
            log.warn("로그인 OTP 검증 실패: 세션 또는 코드 누락");
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String tempAdminId = (String) session.getAttribute("tempAdminId");
        if (tempAdminId == null) {
            log.warn("로그인 OTP 검증 실패: 임시 세션 없음");
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String otpResult = validationService.verifyOtp(tempAdminId, otpCode, req.getRemoteAddr());
        switch (otpResult) {
            case "Success" -> {
                log.info("로그인 OTP 검증 성공 tempAdminId={}", tempAdminId);
                completeLogin(req, resp, session, tempAdminId);
            }
            case "Expired" -> {
                log.warn("로그인 OTP 만료 tempAdminId={}", tempAdminId);
                resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
            case "Locked" -> {
                log.warn("로그인 OTP 시도 횟수 초과 tempAdminId={}", tempAdminId);
                resp.setStatus(429); // Too Many Requests
            }
            case "Fail" -> {
                log.warn("로그인 OTP 불일치 tempAdminId={}", tempAdminId);
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            }
            default -> {
                log.warn("로그인 OTP 검증 오류 tempAdminId={}", tempAdminId);
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            }
        }
    }

    // 비밀번호 재설정 대상 계정은 메인 대신 마이페이지로 바로 이동
    // 정책이 없는 경우 202로 응답 -> JS에서 setting 페이지로 이동
    private void completeLogin(HttpServletRequest req, HttpServletResponse resp, HttpSession session, String adminId)
            throws IOException {
        req.changeSessionId(); // 로그인 전 세션 ID 재사용 방지
        session.setAttribute("adminId", adminId);
        session.removeAttribute("tempAdminId");

        if (Boolean.TRUE.equals(session.getAttribute("rememberMe"))) {
            issueRememberMeCookie(resp, adminId);
        }
        session.removeAttribute("rememberMe");

        adminService.renewalLog(adminId, req.getRemoteAddr());

        AdminDTO admin = adminService.getAdminById(adminId);
        if (admin != null && admin.isPasswordReset()) {
            resp.sendRedirect(req.getContextPath() + "/main/mypage");
            return;
        }

        // 정책이 없으면 202 반환 -> JS에서 /setting?noPolicy=true 로 이동
        if (paymentInfoService.getInfo() == null) {
            log.info("로그인 후 정책 없음, setting 페이지로 리다이렉트 adminId={}", adminId);
            resp.setStatus(HttpServletResponse.SC_ACCEPTED); // 202
            return;
        }

        resp.setStatus(HttpServletResponse.SC_OK); // 200
    }

    // 로그인 상태 유지를 선택한 경우 UUID 쿠키를 발급
    private void issueRememberMeCookie(HttpServletResponse resp, String adminId) {
        String uuid = UUID.randomUUID().toString();

        AdminDTO adminDTO = AdminDTO.builder()
                .adminId(adminId)
                .uuid(uuid)
                .build();

        adminService.modifyUUID(adminDTO);

        Cookie cookie = new Cookie("rememberMe", uuid);
        cookie.setMaxAge(60 * 30);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setAttribute("SameSite", "Lax");
        resp.addCookie(cookie);
    }

    private String trim(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
