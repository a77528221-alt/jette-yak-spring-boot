package com.app.controller;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.app.dto.LoginRequest;
import com.app.dto.LoginResponse;
import com.app.dto.EmailCodeRequest;
import com.app.dto.EmailVerifyRequest;
import com.app.dto.PasswordResetRequest;
import com.app.domain.User;
import com.app.mapper.UserMapper;
import com.app.service.EmailVerificationService;
import com.app.push.PushSubscriptionService;
import com.app.security.LoginUser;
import com.app.security.PasswordConfig;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * DB 계정 확인, 로그인 세션 발급, 이메일 인증과 비밀번호 재설정 담당
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LogManager.getLogger(AuthController.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SecurityContextRepository securityContextRepository;

    @Autowired
    private EmailVerificationService emailVerificationService;

    @Autowired
    private PushSubscriptionService pushSubscriptionService;

    private static final String EMAIL_PATTERN = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";
    private static final long PASSWORD_RESET_VERIFICATION_EXPIRY_MILLIS = 5 * 60 * 1000L;
    private static final String PASSWORD_RESET_SESSION_KEY = "verifiedPasswordReset";

    /** 화면이 저장·수정 요청을 보내기 전에 XSRF-TOKEN 쿠키를 받는 주소. 쿠키는 SecurityConfig가 붙인다. */
    @GetMapping("/csrf")
    public ResponseEntity<Void> csrf() {
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        Authentication login;
        try {
            // 회원 찾기(LoginUserService)와 비밀번호 비교(PasswordConfig)는 Spring Security가 처리
            login = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.getUsername(), request.getPassword()));
        } catch (InternalAuthenticationServiceException e) {
            // DB 장애를 비밀번호 오류로 안내하지 않도록 구분
            log.error("로그인 처리 실패", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401)
                    .body(new LoginResponse(request.getUsername(), "아이디 또는 비밀번호가 올바르지 않습니다."));
        }

        User user = userMapper.findByLoginId(login.getName());
        if (passwordEncoder.upgradeEncoding(user.getPasswordHash()) && PasswordConfig.fits(request.getPassword())) {
            // 예전 SHA-256 비밀번호를 BCrypt로 바꿔 저장
            userMapper.updatePasswordHash(user.getLoginId(), passwordEncoder.encode(request.getPassword()));
        }
        startLogin(login, httpRequest, httpResponse);
        return ResponseEntity.ok(loginResponse(user, "로그인 성공"));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        endLogin(request);
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok().header("Cache-Control","no-store").body(Map.of("message","로그아웃되었습니다."));
    }

    @PostMapping("/demo")
    public ResponseEntity<LoginResponse> demoLogin(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        User user = userMapper.findByLoginId("test12");
        if (user == null) {
            return ResponseEntity.status(404).body(new LoginResponse(null, "체험용 계정을 찾을 수 없습니다."));
        }
        if (Integer.valueOf(1).equals(user.getIsAdmin())) {
            return ResponseEntity.status(403).body(new LoginResponse(null, "체험용 계정을 사용할 수 없습니다."));
        }

        // 체험 로그인은 비밀번호를 묻지 않으므로 로그인 정보를 직접 만든다.
        LoginUser loginUser = new LoginUser(user);
        loginUser.eraseCredentials();
        startLogin(UsernamePasswordAuthenticationToken.authenticated(loginUser, null, loginUser.getAuthorities()),
                httpRequest, httpResponse);
        return ResponseEntity.ok(loginResponse(user, "체험 로그인 성공"));
    }

    /** 새 세션을 만들어 로그인 정보를 저장한다. 세션 번호가 바뀌어야 남이 알던 번호로 들어올 수 없다. */
    private void startLogin(Authentication login, HttpServletRequest request, HttpServletResponse response) {
        endLogin(request);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(login);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }

    /** 이 기기의 복약 알림을 해제하고 세션을 없앤다. 다른 기기의 알림은 유지 */
    private void endLogin(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session == null) return;
        pushSubscriptionService.removeForSession(request);
        session.invalidate();
    }

    private static LoginResponse loginResponse(User user, String message) {
        LoginResponse response = new LoginResponse(
                user.getUserId(),
                user.getLoginId(),
                user.getNickname(),
                user.getEmail(),
                user.getRole() == null ? "USER" : user.getRole(),
                Integer.valueOf(1).equals(user.getIsAdmin()),
                message
        );
        response.setBirthdate(user.getBirthdate() == null ? null : user.getBirthdate().toString());
        return response;
    }

    @PostMapping("/find-id/send-code")
    public ResponseEntity<?> sendFindIdCode(@RequestBody EmailCodeRequest request) {
        String email = request.getEmail() == null ? "" : request.getEmail().trim();
        if (!email.matches(EMAIL_PATTERN)) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", "올바른 이메일 형식을 입력해 주세요."));
        }
        if (userMapper.findByEmail(email) == null) {
            return ResponseEntity.status(404).body(java.util.Map.of("message", "등록된 이메일을 찾을 수 없습니다."));
        }

        try {
            emailVerificationService.clearVerification(email);
            emailVerificationService.sendCode(email);
            return ResponseEntity.ok(java.util.Map.of("message", "인증번호를 이메일로 보냈습니다."));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(java.util.Map.of("message", "인증번호 발송에 실패했습니다."));
        }
    }

    @PostMapping("/find-id/verify-code")
    public ResponseEntity<?> verifyFindIdCode(@RequestBody EmailVerifyRequest request) {
        String email = request.getEmail() == null ? "" : request.getEmail().trim();
        if (!email.matches(EMAIL_PATTERN) || !emailVerificationService.verifyCode(email, request.getCode())) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", "인증번호가 올바르지 않거나 만료되었습니다."));
        }

        User user = userMapper.findByEmail(email);
        if (user == null) {
            return ResponseEntity.status(404).body(java.util.Map.of("message", "등록된 이메일을 찾을 수 없습니다."));
        }
        return ResponseEntity.ok(java.util.Map.of("username", user.getLoginId()));
    }

    @PostMapping("/reset-password/send-code")
    public ResponseEntity<?> sendPasswordResetCode(@RequestBody PasswordResetRequest request, HttpServletRequest httpRequest) {
        User user = findUserByUsernameAndEmail(request.getUsername(), request.getEmail());
        if (user == null) {
            return ResponseEntity.status(404).body(java.util.Map.of("message", "아이디와 이메일이 일치하는 계정을 찾을 수 없습니다."));
        }

        try {
            String email = request.getEmail().trim();
            var existingSession = httpRequest.getSession(false);
            if (existingSession != null) existingSession.removeAttribute(PASSWORD_RESET_SESSION_KEY);
            emailVerificationService.clearVerification(email);
            emailVerificationService.sendCode(email);
            return ResponseEntity.ok(java.util.Map.of("message", "인증번호를 등록된 이메일로 보냈습니다."));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(java.util.Map.of("message", "인증번호 발송에 실패했습니다."));
        }
    }

    @PostMapping("/reset-password/verify-code")
    public ResponseEntity<?> verifyPasswordResetCode(@RequestBody PasswordResetRequest request, HttpServletRequest httpRequest) {
        User user = findUserByUsernameAndEmail(request.getUsername(), request.getEmail());
        String email = request.getEmail() == null ? "" : request.getEmail().trim();
        if (user == null || !emailVerificationService.verifyCode(email, request.getCode())) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", "인증번호가 올바르지 않거나 만료되었습니다."));
        }
        // 인증한 브라우저 세션에서만 비밀번호를 바꿀 수 있도록 인증 완료 상태를 보관합니다.
        httpRequest.getSession(true).setAttribute(PASSWORD_RESET_SESSION_KEY,
                new PasswordResetVerification(user.getLoginId(), email,
                        System.currentTimeMillis() + PASSWORD_RESET_VERIFICATION_EXPIRY_MILLIS));
        return ResponseEntity.ok(java.util.Map.of("message", "이메일 인증이 완료되었습니다."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody PasswordResetRequest request, HttpServletRequest httpRequest) {
        User user = findUserByUsernameAndEmail(request.getUsername(), request.getEmail());
        String email = request.getEmail() == null ? "" : request.getEmail().trim();
        var session = httpRequest.getSession(false);
        Object verified = session == null ? null : session.getAttribute(PASSWORD_RESET_SESSION_KEY);
        PasswordResetVerification verification = verified instanceof PasswordResetVerification ? (PasswordResetVerification)verified : null;
        if (user == null || verification == null || System.currentTimeMillis() > verification.expiresAt
                || !user.getLoginId().equals(verification.loginId) || !email.equalsIgnoreCase(verification.email)) {
            if (session != null) session.removeAttribute(PASSWORD_RESET_SESSION_KEY);
            return ResponseEntity.status(403).body(java.util.Map.of("message", "이메일 인증 후 비밀번호를 재설정할 수 있습니다."));
        }
        if (request.getNewPassword() == null || request.getNewPassword().length() < 8) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", "새 비밀번호는 8자 이상이어야 합니다."));
        }
        if (!PasswordConfig.fits(request.getNewPassword())) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", PasswordConfig.TOO_LONG));
        }

        userMapper.updatePasswordHash(user.getLoginId(), passwordEncoder.encode(request.getNewPassword()));
        session.removeAttribute(PASSWORD_RESET_SESSION_KEY);
        emailVerificationService.clearVerification(email);
        return ResponseEntity.ok(java.util.Map.of("message", "비밀번호가 재설정되었습니다."));
    }

    private User findUserByUsernameAndEmail(String username, String email) {
        if (username == null || username.isBlank() || email == null || !email.trim().matches(EMAIL_PATTERN)) {
            return null;
        }
        User user = userMapper.findByLoginId(username.trim());
        return user != null && user.getEmail() != null && user.getEmail().equalsIgnoreCase(email.trim()) ? user : null;
    }

    private static class PasswordResetVerification {
        private final String loginId;
        private final String email;
        private final long expiresAt;

        private PasswordResetVerification(String loginId, String email, long expiresAt) {
            this.loginId = loginId;
            this.email = email;
            this.expiresAt = expiresAt;
        }
    }
}
