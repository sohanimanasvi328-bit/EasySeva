package com.easyseva.service;

import com.easyseva.model.ServiceProvider;
import com.easyseva.repository.ServiceProviderRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ServiceProviderService {

    private final ServiceProviderRepository repository;

    public ServiceProviderService(ServiceProviderRepository repository) {
        this.repository = repository;
    }

    public List<ServiceProvider> getAllProviders() {
        return repository.findAll();
    }

    public Optional<ServiceProvider> getProviderById(Long id) {
        return repository.findById(id);
    }

    public ServiceProvider saveProvider(ServiceProvider provider) {
        return repository.save(provider);
    }

    public List<ServiceProvider> getVerifiedProvidersByCategory(String category) {
        if (category == null || category.isBlank() || category.equalsIgnoreCase("all")) {
            return repository.findByVerifiedTrue();
        }
        return repository.findByCategoryIgnoreCaseAndVerifiedTrue(category.trim());
    }

    public List<ServiceProvider> searchProviders(String query) {
        if (query == null || query.isBlank()) {
            return repository.findByVerifiedTrue();
        }
        return repository.searchProviders(query.trim());
    }

    public List<ServiceProvider> findNearbyProviders(
            String category,
            double userLatitude,
            double userLongitude,
            double radiusKm) {

        List<ServiceProvider> candidates;

        if (category == null || category.isBlank() || category.equalsIgnoreCase("all")) {
            candidates = repository.findByVerifiedTrueAndLatitudeIsNotNullAndLongitudeIsNotNull();
        } else {
            candidates = repository.findByCategoryIgnoreCaseAndVerifiedTrueAndLatitudeIsNotNullAndLongitudeIsNotNull(
                    category.trim()
            );
        }

        List<ServiceProvider> nearbyList = new ArrayList<>();

        for (ServiceProvider provider : candidates) {
            if (provider.getLatitude() != null && provider.getLongitude() != null) {
                double distance = calculateDistance(
                        userLatitude,
                        userLongitude,
                        provider.getLatitude(),
                        provider.getLongitude()
                );

                if (distance <= radiusKm) {
                    provider.setDistanceKm(distance);
                    nearbyList.add(provider);
                }
            }
        }

        nearbyList.sort((p1, p2) -> Double.compare(p1.getDistanceKm(), p2.getDistanceKm()));

        return nearbyList;
    }

    public double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {

        final double EARTH_RADIUS_KM = 6371.0;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}
