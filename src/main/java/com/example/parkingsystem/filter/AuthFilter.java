package com.example.parkingsystem.filter;


import com.example.parkingsystem.dto.auth.AdminDTO;
import com.example.parkingsystem.service.auth.AdminService;
import com.example.parkingsystem.service.setting.PaymentInfoService;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.log4j.Log4j2;

import java.io.IOException;
import java.net.URI;

@Log4j2
@WebFilter("/*")
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        AdminService adminService = AdminService.INSTANCE;
        String contextPath = req.getContextPath();
        String servletPath = req.getServletPath();

        String loginPath = "/login";
        String passwordPath = "/password";
        String logoutPath = "/logout";
        String mypagePath = "/main/mypage";
        String mypageEmailPath = "/main/mypage/email";

        // 다른 사이트의 iframe 삽입, 파일 형식 추측 금지
        resp.setHeader("X-Frame-Options", "SAMEORIGIN");
        resp.setHeader("X-Content-Type-Options", "nosniff");

        // 다른 사이트에서 보낸 POST 요청 차단 (CSRF 방지)
        if ("POST".equals(req.getMethod()) && !isSameOrigin(req)) {
            log.warn("다른 출처의 POST 요청 차단 servletPath={}", servletPath);
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // 속성 파일 필터 제외 (URI 끝부분은 ;x.css 로 속일 수 있어서 서블릿 경로로 판단)
        if (servletPath.startsWith("/web/static/")) {
            chain.doFilter(request, response);
            return;
        }

        // 세션없이 뒤로가기 금지(캐시 저장금지, 재검증) = JS, CSS는 위에서 이미 통과했으므로 캐시 가능
        if (!servletPath.startsWith(loginPath) && !servletPath.startsWith(passwordPath)) {
            resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            resp.setHeader("Pragma", "no-cache");
            resp.setHeader("Expires", "0");
        }

        // 제외 폴더 지정 (로그인, 비밀번호 재설정, 로그아웃)
        if (servletPath.startsWith(loginPath) || servletPath.startsWith(passwordPath) ||
                servletPath.startsWith(logoutPath) || servletPath.startsWith(mypageEmailPath)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            log.info("인증된 세션이 없음 접근 제한");
            resp.sendRedirect(contextPath + loginPath);
            return;
        }

        String adminId = (String) session.getAttribute("adminId");
        AdminDTO admin = adminService.getAdminById(adminId);

        // 로그인 중에 삭제되거나 중지된 계정은 세션 종료
        if (admin == null || !admin.isActive()) {
            log.warn("사용할 수 없는 계정 접근 제한 adminId={}", adminId);
            session.invalidate();
            resp.sendRedirect(contextPath + loginPath);
            return;
        }

        if (admin.isPasswordReset()) {
            if (!servletPath.startsWith(mypagePath)) {
                log.info("비밀번호 재설정후 최초 로그인 이동제한");
                resp.sendRedirect(contextPath + mypagePath);
                return;
            }
        }

        // 정책이 없으면 setting 페이지 외 모든 접근 차단
        if (PaymentInfoService.INSTANCE.getInfo() == null) {
            if (!servletPath.startsWith("/setting")) {
                log.info("정책 미설정 -> setting 페이지로 강제 이동 adminId={}", adminId);
                resp.sendRedirect(contextPath + "/setting?noPolicy=true");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    // Origin(없으면 Referer)의 호스트가 요청받은 호스트와 같은지 확인
    private boolean isSameOrigin(HttpServletRequest req) {
        String source = req.getHeader("Origin");

        if (source == null) {
            source = req.getHeader("Referer");
        }
        if (source == null) {
            return false;
        }

        try {
            String authority = URI.create(source).getRawAuthority();
            return authority != null && authority.equalsIgnoreCase(req.getHeader("Host"));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
