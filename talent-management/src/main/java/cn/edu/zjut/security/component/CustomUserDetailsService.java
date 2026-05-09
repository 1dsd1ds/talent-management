package cn.edu.zjut.security.component;

import cn.edu.zjut.entity.User;
import cn.edu.zjut.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        // 检查用户状态
        if ("inactive".equals(user.getStatus())) {
            throw new UsernameNotFoundException("用户已被禁用: " + username);
        }

        // 获取用户权限（根据角色）
        List<SimpleGrantedAuthority> authorities = getUserAuthorities(user);

        // 返回Spring Security的UserDetails对象
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPasswordHash(),
                authorities
        );
    }

    /**
     * 根据用户角色获取权限
     */
    private List<SimpleGrantedAuthority> getUserAuthorities(User user) {
        String role = user.getRole();

        // 为角色添加ROLE_前缀
        String authority = "ROLE_" + role.toUpperCase();

        return Collections.singletonList(new SimpleGrantedAuthority(authority));
    }
}