package com.example.libraryseat.web;

import com.example.libraryseat.model.AppUser;
import com.example.libraryseat.model.UserRole;
import java.io.Serializable;

public class LoginUser implements Serializable {

    private Long id;
    private String username;
    private String realName;
    private String studentNo;
    private UserRole role;

    public static LoginUser from(AppUser user) {
        LoginUser loginUser = new LoginUser();
        loginUser.setId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setRealName(user.getRealName());
        loginUser.setStudentNo(user.getStudentNo());
        loginUser.setRole(user.getRole());
        return loginUser;
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public boolean isStudent() {
        return role == UserRole.STUDENT;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }
}
