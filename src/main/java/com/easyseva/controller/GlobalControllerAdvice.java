package com.easyseva.controller;

import com.easyseva.dto.SessionUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    @ModelAttribute("currentUser")
    public SessionUser getCurrentUser(HttpSession session) {
        if (session != null) {
            return (SessionUser) session.getAttribute("currentUser");
        }
        return null;
    }
}
