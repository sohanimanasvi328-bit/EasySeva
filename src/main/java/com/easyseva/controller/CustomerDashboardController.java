package com.easyseva.controller;

import com.easyseva.dto.SessionUser;
import com.easyseva.model.ServiceCategory;
import com.easyseva.repository.ServiceCategoryRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/customer")
public class CustomerDashboardController {

    private final ServiceCategoryRepository categoryRepository;

    public CustomerDashboardController(ServiceCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        SessionUser currentUser = (SessionUser) session.getAttribute("currentUser");
        if (currentUser == null || !currentUser.isCustomer()) {
            return "redirect:/login?redirect=/customer/dashboard";
        }

        List<ServiceCategory> categories = categoryRepository.findAllByOrderByDisplayOrderAsc();
        model.addAttribute("categories", categories);
        return "customer-dashboard";
    }
}
