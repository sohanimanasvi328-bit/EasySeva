package com.easyseva.config;

import com.easyseva.model.ServiceCategory;
import com.easyseva.repository.ServiceCategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ServiceCategoryRepository categoryRepository;

    public DataInitializer(ServiceCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        seedCategories();
    }

    private void seedCategories() {
        // Remove Transport Service if present from earlier seed
        if (categoryRepository.existsById("transport")) {
            categoryRepository.deleteById("transport");
        }

        if (categoryRepository.count() > 0) {
            return;
        }

        List<ServiceCategory> categories = List.of(
                new ServiceCategory("healthcare", "Healthcare", "Hospitals, clinics, diagnostic labs and emergency care.", "🏥", 1),
                new ServiceCategory("education", "Education", "Schools, colleges, tuition centres and skill academies.", "🎓", 2),
                new ServiceCategory("electrician", "Electrician", "Wiring, appliance repair, switchboard fitting and power setups.", "⚡", 3),
                new ServiceCategory("plumber", "Plumbing", "Pipe leakages, water pump installations, and sanitary repairs.", "🔧", 4),
                new ServiceCategory("government", "Government Services", "Jan Seva Kendra, Aadhaar, PAN and civic citizen services.", "🏛️", 5),
                new ServiceCategory("accommodation", "Accommodation", "Hostels, PG stays, guest houses and verified rentals.", "🏠", 6),
                new ServiceCategory("cleaning", "Cleaning & Hygiene", "Home deep cleaning, water tank cleaning and pest control.", "🧹", 7)
        );

        categoryRepository.saveAll(categories);
    }
}
