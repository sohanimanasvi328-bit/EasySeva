package com.easyseva.controller;

import com.easyseva.dto.CustomerRegisterRequest;
import com.easyseva.dto.LoginRequest;
import com.easyseva.dto.SessionUser;
import com.easyseva.model.User;
import com.easyseva.service.UserService;
import com.easyseva.util.SecurityUtils;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final UserService userService;

    public AuthApiController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getAuthStatus(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        SessionUser user = (SessionUser) session.getAttribute("currentUser");
        if (user != null) {
            response.put("authenticated", true);
            response.put("user", user);
        } else {
            response.put("authenticated", false);
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginRequest request,
            BindingResult bindingResult,
            @RequestParam(required = false) String redirect,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        if (bindingResult.hasErrors()) {
            FieldError error = bindingResult.getFieldError();
            response.put("success", false);
            response.put("message", error != null ? error.getDefaultMessage() : "Invalid credentials.");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            User user = userService.authenticate(request.getEmail(), request.getPassword());
            SessionUser sessionUser = new SessionUser(user.getId(), user.getName(), user.getEmail(), user.getRole());
            session.setAttribute("currentUser", sessionUser);

            String defaultTarget = sessionUser.isProvider() ? "/provider/dashboard" : "/providers";
            String safeRedirect = SecurityUtils.getSafeRedirectUrl(redirect, defaultTarget);

            response.put("success", true);
            response.put("redirect", safeRedirect);
            response.put("user", sessionUser);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/register-customer")
    public ResponseEntity<Map<String, Object>> registerCustomer(
            @Valid @RequestBody CustomerRegisterRequest request,
            BindingResult bindingResult,
            @RequestParam(required = false) String redirect,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        if (bindingResult.hasErrors()) {
            FieldError error = bindingResult.getFieldError();
            response.put("success", false);
            response.put("message", error != null ? error.getDefaultMessage() : "Please verify your input fields.");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            User user = userService.registerCustomer(request);
            SessionUser sessionUser = new SessionUser(user.getId(), user.getName(), user.getEmail(), user.getRole());
            session.setAttribute("currentUser", sessionUser);

            String safeRedirect = SecurityUtils.getSafeRedirectUrl(redirect, "/providers");

            response.put("success", true);
            response.put("redirect", safeRedirect);
            response.put("user", sessionUser);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
