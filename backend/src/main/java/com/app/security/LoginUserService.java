package com.app.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.app.domain.User;
import com.app.mapper.UserMapper;

/** Spring Security가 로그인할 때 아이디로 회원을 찾는 곳 */
@Service
public class LoginUserService implements UserDetailsService {

    private final UserMapper users;

    public LoginUserService(UserMapper users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String loginId) {
        User user = users.findByLoginId(loginId);
        if (user == null || user.getPasswordHash() == null) {
            throw new UsernameNotFoundException("회원을 찾을 수 없습니다.");
        }
        return new LoginUser(user);
    }
}
