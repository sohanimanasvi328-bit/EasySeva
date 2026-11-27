package com.easyseva.controller;

import com.easyseva.dto.CustomerRegisterRequest;
import com.easyseva.dto.LoginRequest;
import com.easyseva.dto.ProviderRegisterRequest;
import com.easyseva.dto.SessionUser;
import com.easyseva.model.ServiceCategory;
import com.easyseva.model.ServiceProvider;
import com.easyseva.model.User;
import com.easyseva.repository.ServiceCategoryRepository;
import com.easyseva.service.UserService;
import com.easyseva.util.SecurityUtils;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class AuthController {

    private final UserService userService;
    private final ServiceCategoryRepository categoryRepository;

    public AuthController(UserService userService, ServiceCategoryRepository categoryRepository) {
        this.userService = userService;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/login")
    public String showLoginForm(@RequestParam(required = false) String redirect,
                                Model model,
                                HttpSession session) {
        if (session.getAttribute("currentUser") != null) {
            SessionUser current = (SessionUser) session.getAttribute("currentUser");
            return current.isProvider() ? "redirect:/provider/dashboard" : "redirect:/customer/dashboard";
        }

        model.addAttribute("loginRequest", new LoginRequest());
        model.addAttribute("redirect", redirect);
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(@Valid @ModelAttribute("loginRequest") LoginRequest loginRequest,
                               BindingResult bindingResult,
                               @RequestParam(required = false) String redirect,
                               HttpSession session,
                               Model model) {
        if (bindingResult.hasErrors()) {
            return "login";
        }

        try {
            User user = userService.authenticate(loginRequest.getEmail(), loginRequest.getPassword());
            SessionUser sessionUser = new SessionUser(user.getId(), user.getName(), user.getEmail(), user.getRole());
            session.setAttribute("currentUser", sessionUser);

            String defaultTarget = sessionUser.isProvider() ? "/provider/dashboard" : "/customer/dashboard";
            String safeRedirect = SecurityUtils.getSafeRedirectUrl(redirect, defaultTarget);
            return "redirect:" + safeRedirect;
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/?loggedOut=true";
    }

    @GetMapping("/register")
    public String registerSelection() {
        return "register-select";
    }

    @GetMapping("/register/customer")
    public String showCustomerRegisterForm(@RequestParam(required = false) String redirect, Model model) {
        model.addAttribute("customerRequest", new CustomerRegisterRequest());
        model.addAttribute("redirect", redirect);
        return "register-customer";
    }

    @PostMapping("/register/customer")
    public String processCustomerRegister(@Valid @ModelAttribute("customerRequest") CustomerRegisterRequest customerRequest,
                                          BindingResult bindingResult,
                                          @RequestParam(required = false) String redirect,
                                          HttpSession session,
                                          Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("redirect", redirect);
            return "register-customer";
        }

        try {
            User user = userService.registerCustomer(customerRequest);
            SessionUser sessionUser = new SessionUser(user.getId(), user.getName(), user.getEmail(), user.getRole());
            session.setAttribute("currentUser", sessionUser);

            String safeRedirect = SecurityUtils.getSafeRedirectUrl(redirect, "/customer/dashboard?welcome=true");
            return "redirect:" + safeRedirect;
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "register-customer";
        }
    }

    @GetMapping("/register/provider")
    public String showProviderRegisterForm(Model model) {
        List<ServiceCategory> categories = categoryRepository.findAllByOrderByDisplayOrderAsc();
        model.addAttribute("categories", categories);
        model.addAttribute("providerRequest", new ProviderRegisterRequest());
        return "register-provider";
    }

    @PostMapping("/register/provider")
    public String processProviderRegister(@Valid @ModelAttribute("providerRequest") ProviderRegisterRequest providerRequest,
                                          BindingResult bindingResult,
                                          HttpSession session,
                                          Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryRepository.findAllByOrderByDisplayOrderAsc());
            return "register-provider";
        }

        try {
            ServiceProvider provider = userService.registerProvider(providerRequest);
            SessionUser sessionUser = new SessionUser(
                    provider.getUser().getId(),
                    provider.getName(),
                    provider.getUser().getEmail(),
                    provider.getUser().getRole()
            );
            session.setAttribute("currentUser", sessionUser);
            return "redirect:/provider/dashboard?welcome=true";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("categories", categoryRepository.findAllByOrderByDisplayOrderAsc());
            return "register-provider";
        }
    }
}
