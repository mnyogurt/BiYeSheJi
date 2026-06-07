package com.example.libraryseat.service;

import com.example.libraryseat.model.AppUser;
import com.example.libraryseat.model.UserRole;
import com.example.libraryseat.repository.AppUserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;
    private final AuthService authService;

    public AppUserService(AppUserRepository appUserRepository, AuthService authService) {
        this.appUserRepository = appUserRepository;
        this.authService = authService;
    }

    public List<AppUser> listAll() {
        return appUserRepository.findAll();
    }

    @Transactional
    public void create(String username, String realName, String password, String studentNo, UserRole role) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(realName) || !StringUtils.hasText(password)) {
            throw new IllegalArgumentException("账号、姓名和密码不能为空");
        }
        if (role == UserRole.STUDENT && !StringUtils.hasText(studentNo)) {
            throw new IllegalArgumentException("学生账号必须填写学号");
        }
        if (appUserRepository.existsByUsername(username.trim())) {
            throw new IllegalArgumentException("登录账号已存在");
        }

        AppUser user = new AppUser();
        user.setUsername(username.trim());
        user.setRealName(realName.trim());
        user.setPasswordHash(authService.hashPassword(password));
        user.setStudentNo(StringUtils.hasText(studentNo) ? studentNo.trim() : null);
        user.setRole(role);
        appUserRepository.save(user);
    }
}
