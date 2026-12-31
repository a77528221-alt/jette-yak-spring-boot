package com.app.security;

import java.io.IOException;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 누가 어떤 주소를 쓸 수 있는지 한곳에서 정한다.
 * 같은 가족인지, 본인 자료인지는 자료를 봐야 알 수 있어 UserAccess가 이어서 확인한다.
 */
@Configuration
public class SecurityConfig {

    private final ObjectMapper json;

    public SecurityConfig(ObjectMapper json) {
        this.json = json;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityContextRepository loginStore) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                // 서버 안에서 오류 화면이나 다른 화면으로 넘기는 경우
                .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()

                // 관리자만
                .requestMatchers("/api/admin/**", "/medications/**", "/api/community/admin/**").hasRole("ADMIN")

                // 로그인하지 않아도 사용: 로그인·회원가입
                .requestMatchers("/api/auth/**", "/api/users/signup", "/api/users/email/**",
                        "/api/users/check-username", "/api/users/check-email", "/api/users/check-nickname").permitAll()
                // 로그인하지 않아도 사용: 약 검색·안내, 챗봇, 커뮤니티 읽기
                .requestMatchers(HttpMethod.GET, "/main", "/main.html", "/api/users/profile-image/**",
                        "/api/medications/search", "/api/calendar/search-medications", "/api/guides/medications/*",
                        "/api/community/posts", "/api/community/posts/*", "/api/community/medications",
                        "/api/community/attachments/*").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/chat", "/api/chat/catalog", "/api/guides/compare").permitAll()

                // 나머지는 모두 로그인 필요
                .anyRequest().authenticated());

        // 다른 사이트가 로그인한 사용자 몰래 요청을 보내는 공격(CSRF) 막기
        // 서버가 준 XSRF-TOKEN 쿠키 값을 화면이 X-XSRF-TOKEN 헤더로 돌려보내야 저장·수정·삭제 가능
        var csrfHandler = new CsrfTokenRequestAttributeHandler();
        csrfHandler.setCsrfRequestAttributeName(null); // 쿠키를 첫 응답에 바로 보냄
        http.csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(csrfHandler));

        // 로그인 화면으로 이동시키지 않고 JSON으로 응답. 화면마다 message나 error 중 하나를 읽으므로 둘 다 보냄
        http.exceptionHandling(errors -> errors
                .authenticationEntryPoint((request, response, e) -> write(response, 401, "로그인이 필요합니다."))
                .accessDeniedHandler((request, response, e) -> write(response, 403, e instanceof CsrfException
                        ? "화면을 새로고침한 뒤 다시 시도해 주세요." : "관리자만 사용할 수 있습니다.")));

        http.securityContext(context -> context.securityContextRepository(loginStore));
        http.cors(Customizer.withDefaults()); // WebConfig의 CORS 설정 사용
        http.requestCache(AbstractHttpConfigurer::disable);
        http.logout(AbstractHttpConfigurer::disable); // 로그아웃은 알림 해제도 해야 해서 AuthController가 처리
        return http.build();
    }

    /** 로그인 정보는 세션에 보관 */
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    /** 아이디로 회원을 찾고 비밀번호를 비교 */
    @Bean
    public AuthenticationManager authenticationManager(LoginUserService users, PasswordEncoder passwordEncoder) {
        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    private void write(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        json.writeValue(response.getWriter(), Map.of("message", message, "error", message));
    }
}
