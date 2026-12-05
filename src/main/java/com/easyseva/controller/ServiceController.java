package com.easyseva.controller;

import com.easyseva.dto.GeocodeCandidate;
import com.easyseva.dto.PlaceSearchResult;
import com.easyseva.model.ServiceCategory;
import com.easyseva.repository.ServiceCategoryRepository;
import com.easyseva.service.CombinedDiscoveryService;
import com.easyseva.service.GeoapifyPlacesService;
import com.easyseva.service.GooglePlacesService;
import com.easyseva.service.GoogleRoutesService;
import com.easyseva.service.LocationGeocodingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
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

    private final CombinedDiscoveryService combinedDiscoveryService;
    private final ServiceCategoryRepository categoryRepository;
    private final LocationGeocodingService geocodingService;
    private final GooglePlacesService googlePlacesService;
    private final GeoapifyPlacesService geoapifyPlacesService;
    private final GoogleRoutesService googleRoutesService;

    @Value("${easyseva.google.maps.api-key:}")
    private String googleMapsApiKey;

    public ServiceController(CombinedDiscoveryService combinedDiscoveryService,
                             ServiceCategoryRepository categoryRepository,
                             LocationGeocodingService geocodingService,
                             GooglePlacesService googlePlacesService,
                             GeoapifyPlacesService geoapifyPlacesService,
                             GoogleRoutesService googleRoutesService) {
        this.combinedDiscoveryService = combinedDiscoveryService;
        this.categoryRepository = categoryRepository;
        this.geocodingService = geocodingService;
        this.googlePlacesService = googlePlacesService;
        this.geoapifyPlacesService = geoapifyPlacesService;
        this.googleRoutesService = googleRoutesService;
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
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double accuracy,
            @RequestParam(required = false) Long locationTimestamp,
            @RequestParam(defaultValue = "10") Double radius,
            @RequestParam(defaultValue = "all") String source,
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
            if (location != null && !location.isBlank()) {
                target.append(first ? "?" : "&").append("location=").append(URLEncoder.encode(location, StandardCharsets.UTF_8));
                first = false;
            }
            if (source != null && !source.isBlank() && !"all".equalsIgnoreCase(source)) {
                target.append(first ? "?" : "&").append("source=").append(URLEncoder.encode(source, StandardCharsets.UTF_8));
                first = false;
            }
            if (latitude != null && longitude != null) {
                target.append(first ? "?" : "&").append("latitude=").append(latitude).append("&longitude=").append(longitude).append("&radius=").append(radius);
                if (accuracy != null) {
                    target.append("&accuracy=").append(accuracy);
                }
                if (locationTimestamp != null) {
                    target.append("&locationTimestamp=").append(locationTimestamp);
                }
            }
            return "redirect:/?requireAuth=true&redirect=" + URLEncoder.encode(target.toString(), StandardCharsets.UTF_8);
        }

        // Resolve manual city/locality name if coordinates were not explicitly passed
        String resolvedLocationLabel = location != null ? location.trim() : "";
        if ((latitude == null || longitude == null) && !resolvedLocationLabel.isBlank()) {
            List<GeocodeCandidate> candidates = geocodingService.searchIndianLocations(resolvedLocationLabel);
            if (!candidates.isEmpty()) {
                latitude = candidates.get(0).getLatitude();
                longitude = candidates.get(0).getLongitude();
                if (candidates.get(0).getDisplayName() != null && !candidates.get(0).getDisplayName().isBlank()) {
                    resolvedLocationLabel = candidates.get(0).getDisplayName();
                }
            }
        }

        List<PlaceSearchResult> providers = combinedDiscoveryService.discover(
                category, q, latitude, longitude, radius, source
        );
        boolean isGpsActive = (latitude != null && longitude != null);

        List<ServiceCategory> categories = categoryRepository.findAllByOrderByDisplayOrderAsc();

        model.addAttribute("providers", providers);
        model.addAttribute("categories", categories);
        model.addAttribute("category", (category != null && !category.isBlank()) ? category : "all");
        model.addAttribute("searchQuery", q != null ? q : "");
        model.addAttribute("locationLabel", resolvedLocationLabel);
        model.addAttribute("latitude", latitude);
        model.addAttribute("longitude", longitude);
        model.addAttribute("accuracy", accuracy);
        model.addAttribute("locationTimestamp", locationTimestamp);
        model.addAttribute("radius", radius);
        model.addAttribute("sourceFilter", (source != null && !source.isBlank()) ? source.toLowerCase() : "all");
        model.addAttribute("isGpsActive", isGpsActive);
        model.addAttribute("googleConfigured", googlePlacesService.isConfigured());
        model.addAttribute("geoapifyConfigured", geoapifyPlacesService.isConfigured());
        model.addAttribute("googleMapsApiKey", (googleMapsApiKey != null && !googleMapsApiKey.isBlank()) ? googleMapsApiKey : null);
        model.addAttribute("googleRoutesConfigured", googleRoutesService.isConfigured());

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

        return showProviders(category, null, null, latitude, longitude, null, null, radius, "all", session, model);
    }
}
