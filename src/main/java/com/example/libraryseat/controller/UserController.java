package com.example.libraryseat.controller;

import com.example.libraryseat.model.UserRole;
import com.example.libraryseat.service.AppUserService;
import com.example.libraryseat.web.LoginUser;
import com.example.libraryseat.web.SessionKeys;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
public class UserController {

    private final AppUserService appUserService;

    public UserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @GetMapping
    public String list(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:/";
        }
        model.addAttribute("users", appUserService.listAll());
        model.addAttribute("roles", UserRole.values());
        return "users/list";
    }

    @PostMapping
    public String create(@RequestParam String username,
                         @RequestParam String realName,
                         @RequestParam String password,
                         @RequestParam(required = false) String studentNo,
                         @RequestParam UserRole role,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:/";
        }
        try {
            appUserService.create(username, realName, password, studentNo, role);
            redirectAttributes.addFlashAttribute("success", "用户创建成功");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/users";
    }

    private boolean requireAdmin(HttpSession session, RedirectAttributes redirectAttributes) {
        LoginUser currentUser = (LoginUser) session.getAttribute(SessionKeys.CURRENT_USER);
        if (currentUser != null && currentUser.isAdmin()) {
            return true;
        }
        redirectAttributes.addFlashAttribute("error", "只有管理员可以管理用户");
        return false;
    }
}
