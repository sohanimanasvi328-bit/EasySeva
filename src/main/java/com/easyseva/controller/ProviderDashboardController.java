package com.easyseva.controller;

import com.easyseva.dto.SessionUser;
import com.easyseva.model.ServiceCategory;
import com.easyseva.model.ServiceProvider;
import com.easyseva.repository.ServiceCategoryRepository;
import com.easyseva.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/provider")
public class ProviderDashboardController {

    private final UserService userService;
    private final ServiceCategoryRepository categoryRepository;

    public ProviderDashboardController(UserService userService, ServiceCategoryRepository categoryRepository) {
        this.userService = userService;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        SessionUser currentUser = (SessionUser) session.getAttribute("currentUser");
        if (currentUser == null || !currentUser.isProvider()) {
            return "redirect:/login?redirect=/provider/dashboard";
        }

        Optional<ServiceProvider> providerOpt = userService.findProviderByUserId(currentUser.getId());
        if (providerOpt.isEmpty()) {
            model.addAttribute("errorMessage", "Provider profile not found.");
            return "redirect:/login";
        }

        List<ServiceCategory> categories = categoryRepository.findAllByOrderByDisplayOrderAsc();

        model.addAttribute("provider", providerOpt.get());
        model.addAttribute("categories", categories);
        return "provider-dashboard";
    }

    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute ServiceProvider updatedProvider,
                                HttpSession session,
                                Model model) {
        SessionUser currentUser = (SessionUser) session.getAttribute("currentUser");
        if (currentUser == null || !currentUser.isProvider()) {
            return "redirect:/login";
        }

        userService.updateProviderProfile(currentUser.getId(), updatedProvider);
        return "redirect:/provider/dashboard?updated=true";
    }
}
