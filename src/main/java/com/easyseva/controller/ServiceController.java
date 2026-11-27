package com.easyseva.controller;

import com.easyseva.model.ServiceCategory;
import com.easyseva.model.ServiceProvider;
import com.easyseva.repository.ServiceCategoryRepository;
import com.easyseva.service.ServiceProviderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
public class ServiceController {

    private final ServiceProviderService providerService;
    private final ServiceCategoryRepository categoryRepository;

    public ServiceController(ServiceProviderService providerService,
                             ServiceCategoryRepository categoryRepository) {
        this.providerService = providerService;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/services")
    public String services(@RequestParam(required = false) String location, Model model) {
        List<ServiceCategory> categories = categoryRepository.findAllByOrderByDisplayOrderAsc();

        model.addAttribute("services", categories);
        model.addAttribute("pageTitle", "Explore Local Services");
        model.addAttribute("location", location);

        return "services";
    }

    @GetMapping("/services/{id}")
    public String serviceDetails(@PathVariable String id, Model model) {
        ServiceCategory category = categoryRepository.findById(id).orElse(null);

        if (category == null) {
            return "redirect:/services";
        }

        model.addAttribute("service", category);
        return "service-details";
    }

    @GetMapping("/providers")
    public String showProviders(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(defaultValue = "10") Double radius,
            HttpSession session,
            Model model) {

        // Check authentication
        if (session == null || session.getAttribute("currentUser") == null) {
            StringBuilder target = new StringBuilder("/providers");
            boolean first = true;
            if (category != null && !category.isBlank()) {
                target.append(first ? "?" : "&").append("category=").append(URLEncoder.encode(category, StandardCharsets.UTF_8));
                first = false;
            }
            if (q != null && !q.isBlank()) {
                target.append(first ? "?" : "&").append("q=").append(URLEncoder.encode(q, StandardCharsets.UTF_8));
                first = false;
            }
            if (latitude != null && longitude != null) {
                target.append(first ? "?" : "&").append("latitude=").append(latitude).append("&longitude=").append(longitude).append("&radius=").append(radius);
            }
            return "redirect:/?requireAuth=true&redirect=" + URLEncoder.encode(target.toString(), StandardCharsets.UTF_8);
        }

        List<ServiceProvider> providers;
        boolean isGpsActive = (latitude != null && longitude != null);

        if (isGpsActive) {
            providers = providerService.findNearbyProviders(category, latitude, longitude, radius);
        } else if (q != null && !q.isBlank()) {
            providers = providerService.searchProviders(q);
        } else if (category != null && !category.isBlank() && !category.equalsIgnoreCase("all")) {
            providers = providerService.getVerifiedProvidersByCategory(category);
        } else {
            providers = providerService.getAllProviders();
        }

        List<ServiceCategory> categories = categoryRepository.findAllByOrderByDisplayOrderAsc();

        model.addAttribute("providers", providers);
        model.addAttribute("categories", categories);
        model.addAttribute("category", (category != null && !category.isBlank()) ? category : "all");
        model.addAttribute("searchQuery", q != null ? q : "");
        model.addAttribute("latitude", latitude);
        model.addAttribute("longitude", longitude);
        model.addAttribute("radius", radius);
        model.addAttribute("isGpsActive", isGpsActive);

        return "providers";
    }

    @GetMapping("/providers/nearby")
    public String showNearbyProviders(
            @RequestParam(required = false) String category,
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "10") double radius,
            HttpSession session,
            Model model) {

        return showProviders(category, null, latitude, longitude, radius, session, model);
    }
}
