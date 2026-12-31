package com.app.security;

import java.security.Principal;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import com.app.domain.User;

/** 검사용 로그인 정보. 실제 요청에서는 Spring Security가 request.getUserPrincipal()로 넘겨준다. */
public final class TestLogin {

    private TestLogin() {
    }

    public static Principal of(Object id) {
        return of(id, true);
    }

    /** 숫자가 아닌 id는 LoginUser가 아닌 잘못된 로그인 정보로 만든다. */
    public static Principal of(Object id, boolean authenticated) {
        if (id == null) return null;
        Object principal = id;
        if (id instanceof Number number) {
            User user = new User();
            user.setUserId(number.longValue());
            user.setLoginId("fixture" + id);
            principal = new LoginUser(user);
        }
        return authenticated
                ? UsernamePasswordAuthenticationToken.authenticated(principal, null, java.util.List.of())
                : UsernamePasswordAuthenticationToken.unauthenticated(principal, null);
    }
}
