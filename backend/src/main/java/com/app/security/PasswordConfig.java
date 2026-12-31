package com.app.security;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.MessageDigestPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    public static final String TOO_LONG = "비밀번호는 72바이트(영문 72자, 한글 24자) 이하로 입력해 주세요.";

    /**
     * 새 비밀번호는 BCrypt로 저장한다. ("{bcrypt}$2a$..." 모양)
     * 앞에 {bcrypt}가 없는 값은 예전 SHA-256 비밀번호로 보고 비교한다. 로그인에 성공하면 BCrypt로 바꿔 저장한다.
     */
    @Bean
    @SuppressWarnings("deprecation") // 예전 비밀번호를 확인할 때만 사용
    public PasswordEncoder passwordEncoder() {
        var encoder = new DelegatingPasswordEncoder("bcrypt", Map.of("bcrypt", new BCryptPasswordEncoder()));
        encoder.setDefaultPasswordEncoderForMatches(new MessageDigestPasswordEncoder("SHA-256"));
        return encoder;
    }

    /** BCrypt는 72바이트까지만 받는다. */
    public static boolean fits(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
