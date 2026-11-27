package com.easyseva.controller;

import com.easyseva.model.ServiceCategory;
import com.easyseva.repository.ServiceCategoryRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final ServiceCategoryRepository categoryRepository;

    public HomeController(ServiceCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<ServiceCategory> categories = categoryRepository.findAllByOrderByDisplayOrderAsc();
        model.addAttribute("categories", categories);
        return "index";
    }
}
