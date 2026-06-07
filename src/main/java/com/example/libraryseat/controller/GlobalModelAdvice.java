package com.example.libraryseat.controller;

import com.example.libraryseat.web.SessionKeys;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute("currentUser")
    public Object currentUser(HttpSession session) {
        return session.getAttribute(SessionKeys.CURRENT_USER);
    }
}
