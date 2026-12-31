package com.app.security;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 로그인한 사용자. 로그인하면 Spring Security가 세션에 보관한다.
 * 가족 안의 역할(보호자·피보호자)은 바뀔 수 있어 여기에 담지 않고, 필요할 때 DB에서 확인한다. (UserAccess)
 */
public class LoginUser extends User {

    private static final String ADMIN = "ROLE_ADMIN";

    private final long userId;

    public LoginUser(com.app.domain.User user) {
        super(user.getLoginId(), user.getPasswordHash() == null ? "" : user.getPasswordHash(), roles(user));
        this.userId = user.getUserId();
    }

    private static List<GrantedAuthority> roles(com.app.domain.User user) {
        return Integer.valueOf(1).equals(user.getIsAdmin())
                ? AuthorityUtils.createAuthorityList("ROLE_USER", ADMIN)
                : AuthorityUtils.createAuthorityList("ROLE_USER");
    }

    public long getUserId() {
        return userId;
    }

    public boolean isAdmin() {
        return AuthorityUtils.authorityListToSet(getAuthorities()).contains(ADMIN);
    }

    /** 이 요청을 보낸 로그인 사용자. 로그인하지 않았으면 null */
    public static LoginUser from(HttpServletRequest request) {
        if (request != null && request.getUserPrincipal() instanceof Authentication login
                && login.isAuthenticated() && login.getPrincipal() instanceof LoginUser user && user.userId > 0) {
            return user;
        }
        return null;
    }

    /** 로그인 사용자의 번호. 로그인하지 않았으면 null */
    public static Long idFrom(HttpServletRequest request) {
        LoginUser user = from(request);
        return user == null ? null : user.userId;
    }

    public static boolean isAdmin(HttpServletRequest request) {
        LoginUser user = from(request);
        return user != null && user.isAdmin();
    }
}
