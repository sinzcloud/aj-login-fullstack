package com.example.ajlogin.config;

import com.example.ajlogin.entity.SysUser;
import com.example.ajlogin.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InitData implements CommandLineRunner {
    private final SysUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.password:123456}")
    private String adminPassword;

    @Value("${app.admin.nickname:管理员}")
    private String adminNickname;

    @Value("${app.admin.force-reset-password:true}")
    private boolean forceResetPassword;

    @Override
    public void run(String... args) {
        SysUser user = userRepository.findByUsername(adminUsername).orElseGet(() -> {
            SysUser newUser = new SysUser();
            newUser.setUsername(adminUsername);
            newUser.setPassword(passwordEncoder.encode(adminPassword));
            newUser.setNickname(adminNickname);
            newUser.setStatus(1);
            return userRepository.save(newUser);
        });

        boolean changed = false;
        if (forceResetPassword && !passwordEncoder.matches(adminPassword, user.getPassword())) {
            user.setPassword(passwordEncoder.encode(adminPassword));
            changed = true;
        }
        if (!adminNickname.equals(user.getNickname())) {
            user.setNickname(adminNickname);
            changed = true;
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            user.setStatus(1);
            changed = true;
        }
        if (changed) {
            userRepository.save(user);
        }
    }
}
