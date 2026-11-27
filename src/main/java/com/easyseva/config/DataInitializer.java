package com.easyseva.config;

import com.easyseva.model.ServiceCategory;
import com.easyseva.model.ServiceProvider;
import com.easyseva.model.User;
import com.easyseva.repository.ServiceCategoryRepository;
import com.easyseva.repository.ServiceProviderRepository;
import com.easyseva.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ServiceCategoryRepository categoryRepository;
    private final ServiceProviderRepository providerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(ServiceCategoryRepository categoryRepository,
                           ServiceProviderRepository providerRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.categoryRepository = categoryRepository;
        this.providerRepository = providerRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedCategories();
        seedInitialProviders();
    }

    private void seedCategories() {
        if (categoryRepository.count() > 0) {
            return;
        }

        List<ServiceCategory> categories = List.of(
                new ServiceCategory("healthcare", "Healthcare", "Hospitals, clinics, diagnostic labs and emergency care.", "🏥", 1),
                new ServiceCategory("education", "Education", "Schools, colleges, tuition centres and skill academies.", "🎓", 2),
                new ServiceCategory("electrician", "Electrician", "Wiring, appliance repair, switchboard fitting and power setups.", "⚡", 3),
                new ServiceCategory("plumber", "Plumbing", "Pipe leakages, water pump installations, and sanitary repairs.", "🔧", 4),
                new ServiceCategory("government", "Government Services", "Jan Seva Kendra, Aadhaar, PAN and civic citizen services.", "🏛️", 5),
                new ServiceCategory("transport", "Transport", "Local cabs, auto rickshaw services, travel desks and couriers.", "🚌", 6),
                new ServiceCategory("accommodation", "Accommodation", "Hostels, PG stays, guest houses and verified rentals.", "🏠", 7),
                new ServiceCategory("cleaning", "Cleaning & Hygiene", "Home deep cleaning, water tank cleaning and pest control.", "🧹", 8)
        );

        categoryRepository.saveAll(categories);
    }

    private void seedInitialProviders() {
        if (providerRepository.count() > 0) {
            return;
        }

        // Create provider users and genuine service provider profiles in Ahmedabad area
        createProvider(
                "dr.patel@apollo.com",
                "Apollo Clinic & Diagnostic Centre",
                "healthcare",
                "Multi-speciality outpatient clinic offering consultations, diagnostic pathology, emergency first aid, and pharmacy.",
                "+91 79 2640 1234",
                "917926401234",
                "Opp. Municipal Market, C.G. Road, Navrangpura, Ahmedabad - 380009",
                23.0304,
                72.5567,
                "Open Mon-Sat 08:00 AM - 09:00 PM",
                4.8,
                42,
                "https://www.apolloclinic.com",
                "https://www.apolloclinic.com/online-consultation"
        );

        createProvider(
                "shreeji.electric@gmail.com",
                "Shreeji Electrical Works & Repairs",
                "electrician",
                "Certified electricians for residential & commercial wiring, inverter installation, MCB tripping, and 24/7 breakdown assistance.",
                "+91 98250 12345",
                "919825012345",
                "14, Stadium Commerce Centre, Navrangpura, Ahmedabad - 380009",
                23.0381,
                72.5539,
                "Available Now (24/7 Emergency Support)",
                4.9,
                29,
                null,
                null
        );

        createProvider(
                "super.plumber@gmail.com",
                "Gujarat Super Plumbers",
                "plumber",
                "Expert plumbing services: pipeline repair, bathroom fitting, overhead water tank installation, and high-pressure drainage clearing.",
                "+91 98790 54321",
                "919879054321",
                "Shop 5, Prernatirth Derasar Road, Satellite, Ahmedabad - 380015",
                23.0276,
                72.5186,
                "Open Daily 08:30 AM - 08:30 PM",
                4.7,
                38,
                null,
                null
        );

        createProvider(
                "ashram.janseva@gujarat.gov.in",
                "Jan Seva Kendra - Ashram Road",
                "government",
                "Official civic facilitation centre for caste certificates, income certificates, Aadhaar updating, and revenue department services.",
                "+91 79 2658 9876",
                null,
                "Old Collector Office Compound, Ashram Road, Ahmedabad - 380006",
                23.0425,
                72.5714,
                "Mon-Fri 10:30 AM - 05:30 PM (Govt Hours)",
                4.3,
                115,
                "https://digitalgujarat.gov.in",
                null
        );

        createProvider(
                "shriram.stay@gmail.com",
                "Shri Ram Guest House & Executive Stay",
                "accommodation",
                "Comfortable AC/Non-AC rooms, daily & monthly accommodation, high-speed WiFi, hot water, and home-cooked meals.",
                "+91 98240 67890",
                "919824067890",
                "Near Town Hall, Ellisbridge, Ahmedabad - 380006",
                23.0225,
                72.5714,
                "24/7 Front Desk & Check-in",
                4.5,
                53,
                "https://shriramstay.example.com",
                null
        );

        createProvider(
                "career.academy@gmail.com",
                "Ahmedabad Career & Learning Hub",
                "education",
                "Coaching centre for competitive examinations, computer courses, spoken English, and foundation classes for school students.",
                "+91 98980 11223",
                "919898011223",
                "3rd Floor, Sunrise Complex, Drive-in Road, Gurukul, Ahmedabad - 380052",
                23.0512,
                72.5312,
                "Mon-Sat 08:00 AM - 08:00 PM",
                4.8,
                67,
                "https://ahmedabadcareer.example.com",
                null
        );

        createProvider(
                "cleanpro.ahmedabad@gmail.com",
                "CleanPro Deep Cleaning & Sanitization",
                "cleaning",
                "Professional sofa & carpet cleaning, kitchen deep cleaning, water tank disinfection, and residential pest control treatments.",
                "+91 98251 99887",
                "919825199887",
                "Block C, Vastrapur Lake Commercial Complex, Vastrapur, Ahmedabad - 380015",
                23.0350,
                72.5290,
                "Available Now (Booking by call/WhatsApp)",
                4.9,
                48,
                "https://cleanpro-service.example.com",
                null
        );
    }

    private void createProvider(String email,
                                String name,
                                String category,
                                String description,
                                String phone,
                                String whatsapp,
                                String address,
                                Double lat,
                                Double lng,
                                String availability,
                                Double rating,
                                Integer reviewCount,
                                String websiteUrl,
                                String externalBookingUrl) {

        User user = new User();
        user.setEmail(email.toLowerCase());
        user.setName(name);
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode("Provider@123"));
        user.setRole("PROVIDER");
        user.setApproved(true);
        User savedUser = userRepository.save(user);

        ServiceProvider provider = new ServiceProvider();
        provider.setUser(savedUser);
        provider.setName(name);
        provider.setCategory(category.toLowerCase());
        provider.setDescription(description);
        provider.setPhone(phone);
        provider.setWhatsappNumber(whatsapp);
        provider.setAddress(address);
        provider.setLatitude(lat);
        provider.setLongitude(lng);
        provider.setAvailability(availability);
        provider.setRating(rating);
        provider.setReviewCount(reviewCount);
        provider.setWebsiteUrl(websiteUrl);
        provider.setExternalBookingUrl(externalBookingUrl);
        provider.setVerified(true);

        providerRepository.save(provider);
    }
}
