package com.easyseva;

import com.easyseva.dto.CustomerRegisterRequest;
import com.easyseva.dto.PlaceSearchResult;
import com.easyseva.dto.ProviderRegisterRequest;
import com.easyseva.model.ServiceProvider;
import com.easyseva.model.User;
import com.easyseva.service.CombinedDiscoveryService;
import com.easyseva.service.GeoapifyPlacesService;
import com.easyseva.service.GooglePlacesService;
import com.easyseva.service.OpenStreetMapService;
import com.easyseva.service.ServiceProviderService;
import com.easyseva.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class EasySevaIntegrationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private ServiceProviderService providerService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("Should successfully register a new customer with BCrypt encryption")
    void testCustomerRegistration() {
        CustomerRegisterRequest request = new CustomerRegisterRequest();
        request.setName("Rahul Sharma");
        request.setEmail("rahul.test@example.com");
        request.setPhone("+91 9988776655");
        request.setPassword("SecretPass123");
        request.setConfirmPassword("SecretPass123");

        User registered = userService.registerCustomer(request);

        assertNotNull(registered.getId());
        assertEquals("CUSTOMER", registered.getRole());
        assertTrue(passwordEncoder.matches("SecretPass123", registered.getPassword()));

        // Test authentication
        User authenticated = userService.authenticate("rahul.test@example.com", "SecretPass123");
        assertNotNull(authenticated);
        assertEquals("Rahul Sharma", authenticated.getName());
    }

    @Test
    @DisplayName("Should reject customer registration with duplicate email")
    void testDuplicateEmailRejection() {
        CustomerRegisterRequest request1 = new CustomerRegisterRequest();
        request1.setName("User One");
        request1.setEmail("duplicate@example.com");
        request1.setPassword("Pass123");
        request1.setConfirmPassword("Pass123");
        userService.registerCustomer(request1);

        CustomerRegisterRequest request2 = new CustomerRegisterRequest();
        request2.setName("User Two");
        request2.setEmail("duplicate@example.com");
        request2.setPassword("Pass123");
        request2.setConfirmPassword("Pass123");

        assertThrows(IllegalArgumentException.class, () -> userService.registerCustomer(request2));
    }

    @Test
    @DisplayName("Should register a provider and create linked ServiceProvider profile")
    void testProviderRegistration() {
        ProviderRegisterRequest request = new ProviderRegisterRequest();
        request.setName("Apex Dental Care");
        request.setEmail("apex.dental@example.com");
        request.setPhone("+91 79 9900 1122");
        request.setWhatsappNumber("917999001122");
        request.setCategory("healthcare");
        request.setAddress("Shop 101, Alpha Mall, Vastrapur, Ahmedabad");
        request.setLatitude(23.0360);
        request.setLongitude(72.5250);
        request.setAvailability("Mon-Sat 10:00 AM - 08:00 PM");
        request.setWebsiteUrl("https://apexdental.example.com");
        request.setPassword("DentalPass123");
        request.setConfirmPassword("DentalPass123");

        ServiceProvider provider = userService.registerProvider(request);

        assertNotNull(provider.getId());
        assertEquals("Apex Dental Care", provider.getName());
        assertEquals("healthcare", provider.getCategory());
        assertEquals("917999001122", provider.getCleanWhatsapp());
        assertTrue(provider.getGoogleMapsUrl().contains("23.036"));
    }

    @Test
    @DisplayName("Should calculate Haversine distance and sort nearby providers ascending")
    void testLocationBasedProviderMatching() {
        // Register two temporary providers in test transaction (no reliance on dummy DB seeds)
        ProviderRegisterRequest req1 = new ProviderRegisterRequest();
        req1.setName("Near Test Clinic");
        req1.setEmail("near.clinic.test@easyseva.in");
        req1.setPhone("+91 80 1111 2222");
        req1.setCategory("healthcare");
        req1.setAddress("MG Road, Bengaluru");
        req1.setLatitude(12.9750);
        req1.setLongitude(77.6000);
        req1.setPassword("TestPass123");
        req1.setConfirmPassword("TestPass123");
        userService.registerProvider(req1);

        ProviderRegisterRequest req2 = new ProviderRegisterRequest();
        req2.setName("Farther Test Clinic");
        req2.setEmail("far.clinic.test@easyseva.in");
        req2.setPhone("+91 80 3333 4444");
        req2.setCategory("healthcare");
        req2.setAddress("Indiranagar, Bengaluru");
        req2.setLatitude(12.9820);
        req2.setLongitude(77.6400);
        req2.setPassword("TestPass123");
        req2.setConfirmPassword("TestPass123");
        userService.registerProvider(req2);

        double userLat = 12.9716;
        double userLng = 77.5946;

        List<ServiceProvider> nearby = providerService.findNearbyProviders("healthcare", userLat, userLng, 10.0);

        assertFalse(nearby.isEmpty(), "Should find nearby providers within 10km");

        for (ServiceProvider p : nearby) {
            assertNotNull(p.getDistanceKm(), "Provider distance must be calculated and attached");
            assertTrue(p.getDistanceKm() <= 10.0, "Distance must be within 10 km radius");
        }

        for (int i = 0; i < nearby.size() - 1; i++) {
            assertTrue(nearby.get(i).getDistanceKm() <= nearby.get(i + 1).getDistanceKm(),
                    "Providers must be ordered by distance ascending");
        }
    }

    @Test
    @DisplayName("Should generate proper tel:, wa.me, and maps links")
    void testDirectContactLinks() {
        ServiceProvider provider = new ServiceProvider();
        provider.setPhone("+91 98250 12345");
        provider.setWhatsappNumber("9825012345");
        provider.setLatitude(23.0381);
        provider.setLongitude(72.5539);

        assertEquals("+919825012345", provider.getCleanPhone());
        assertEquals("919825012345", provider.getCleanWhatsapp());
        assertTrue(provider.getGoogleMapsUrl().contains("23.0381,72.5539"));
    }

    @Test
    @DisplayName("Should validate and sanitize redirect URLs preventing open redirects")
    void testSafeRedirectUrlSanitization() {
        assertEquals("/providers?category=healthcare",
                com.easyseva.util.SecurityUtils.getSafeRedirectUrl("/providers?category=healthcare", "/providers"));

        assertEquals("/providers",
                com.easyseva.util.SecurityUtils.getSafeRedirectUrl("https://evil.com/phish", "/providers"));

        assertEquals("/providers",
                com.easyseva.util.SecurityUtils.getSafeRedirectUrl("//evil.com", "/providers"));

        assertEquals("/providers",
                com.easyseva.util.SecurityUtils.getSafeRedirectUrl("/\\evil.com", "/providers"));

        assertEquals("/providers",
                com.easyseva.util.SecurityUtils.getSafeRedirectUrl(null, "/providers"));
    }

    @Test
    @DisplayName("Should test AuthApiController login and registration response")
    void testAuthApiController() {
        com.easyseva.controller.AuthApiController controller = new com.easyseva.controller.AuthApiController(userService);
        org.springframework.mock.web.MockHttpSession session = new org.springframework.mock.web.MockHttpSession();

        // Register customer
        CustomerRegisterRequest reg = new CustomerRegisterRequest();
        reg.setName("Popup User");
        reg.setEmail("popup.user@example.com");
        reg.setPassword("PopupPass123");
        reg.setConfirmPassword("PopupPass123");

        org.springframework.validation.BeanPropertyBindingResult bindingResult =
                new org.springframework.validation.BeanPropertyBindingResult(reg, "request");

        var regResponse = controller.registerCustomer(reg, bindingResult, "/providers?category=healthcare", session);
        assertEquals(200, regResponse.getStatusCode().value());
        assertTrue((Boolean) regResponse.getBody().get("success"));
        assertEquals("/providers?category=healthcare", regResponse.getBody().get("redirect"));
        assertNotNull(session.getAttribute("currentUser"));

        // Login with registered user
        com.easyseva.dto.LoginRequest login = new com.easyseva.dto.LoginRequest();
        login.setEmail("popup.user@example.com");
        login.setPassword("PopupPass123");

        org.springframework.validation.BeanPropertyBindingResult loginBinding =
                new org.springframework.validation.BeanPropertyBindingResult(login, "loginRequest");

        var loginResponse = controller.login(login, loginBinding, "/providers?category=electrician", session);
        assertEquals(200, loginResponse.getStatusCode().value());
        assertEquals("/providers?category=electrician", loginResponse.getBody().get("redirect"));
    }

    @Test
    @DisplayName("Should reject placeholder example.com URLs and preserve missing fields as null")
    void testPlaceSearchResultDataQuality() {
        PlaceSearchResult placeholder = new PlaceSearchResult();
        placeholder.setWebsite("https://cleanpro-service.example.com");
        assertNull(placeholder.getSafeWebsite(), "Placeholder .example.com URL must be filtered out");

        placeholder.setWebsite("javascript:alert(1)");
        assertNull(placeholder.getSafeWebsite(), "Non-HTTP schemes must be rejected");

        placeholder.setWebsite("https://www.apolloclinic.com");
        assertEquals("https://www.apolloclinic.com", placeholder.getSafeWebsite());
        assertNull(placeholder.getPhone(), "Missing phone must remain null and not fabricated");
        assertNull(placeholder.getRating(), "Missing rating must remain null and not fabricated");
    }

    @Test
    @DisplayName("Should combine, deduplicate, sort nearest first, and gracefully survive failing external APIs")
    void testCombinedDiscoveryDeduplicationAndResilience() {
        // Seed a registered EasySeva provider in Bengaluru inside this transaction
        ProviderRegisterRequest regReq = new ProviderRegisterRequest();
        regReq.setName("EasySeva Indiranagar Clinic");
        regReq.setEmail("indiranagar.clinic@easyseva.in");
        regReq.setPhone("+91 80 5555 6666");
        regReq.setCategory("healthcare");
        regReq.setAddress("100 Feet Rd, Indiranagar, Bengaluru");
        regReq.setLatitude(12.9784);
        regReq.setLongitude(77.6408);
        regReq.setPassword("TestPass123");
        regReq.setConfirmPassword("TestPass123");
        userService.registerProvider(regReq);

        GooglePlacesService stubGoogle = new GooglePlacesService(org.springframework.web.client.RestClient.create()) {
            @Override
            public List<PlaceSearchResult> searchPlaces(String category, String keyword, double lat, double lng, double radiusKm) {
                // Duplicate of EasySeva DB provider (same area, matching name) -> should dedupe in favor of EasySeva
                PlaceSearchResult dup = new PlaceSearchResult();
                dup.setSourceId("gp_dup_1");
                dup.setName("EasySeva Indiranagar Clinic");
                dup.setCategory("healthcare");
                dup.setLatitude(12.97845);
                dup.setLongitude(77.64085);
                dup.setSourceName(PlaceSearchResult.SOURCE_GOOGLE);
                dup.setVerified(false);

                // Distinct Google listing closer to reference point (12.9720, 77.5950)
                PlaceSearchResult distinct = new PlaceSearchResult();
                distinct.setSourceId("gp_blr_1");
                distinct.setName("Bengaluru Care Clinic");
                distinct.setCategory("healthcare");
                distinct.setLatitude(12.9720);
                distinct.setLongitude(77.5950);
                distinct.setRating(4.6);
                distinct.setSourceName(PlaceSearchResult.SOURCE_GOOGLE);
                distinct.setVerified(false);
                return List.of(dup, distinct);
            }
        };

        GeoapifyPlacesService failingGeoapify = new GeoapifyPlacesService(org.springframework.web.client.RestClient.create()) {
            @Override
            public List<PlaceSearchResult> searchPlaces(String category, String keyword, double lat, double lng, double radiusKm) {
                throw new RuntimeException("Simulated Geoapify timeout");
            }
        };

        OpenStreetMapService stubOsm = new OpenStreetMapService(org.springframework.web.client.RestClient.create()) {
            @Override
            public List<PlaceSearchResult> searchPlaces(String category, String keyword, double lat, double lng, double radiusKm) {
                // Duplicate of Bengaluru Care Clinic at ~20m distance with phone -> enriches phone without verifying
                PlaceSearchResult osmDup = new PlaceSearchResult();
                osmDup.setSourceId("osm_node_99");
                osmDup.setName("Bengaluru Care Clinic");
                osmDup.setCategory("healthcare");
                osmDup.setLatitude(12.9721);
                osmDup.setLongitude(77.5951);
                osmDup.setPhone("+91 80 2222 3333");
                osmDup.setSourceName(PlaceSearchResult.SOURCE_OPENSTREETMAP);
                osmDup.setVerified(false);
                return List.of(osmDup);
            }
        };

        java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newFixedThreadPool(3);
        try {
            CombinedDiscoveryService combined = new CombinedDiscoveryService(
                    providerService, stubGoogle, failingGeoapify, stubOsm, executor);

            List<PlaceSearchResult> blrResults = combined.discover("healthcare", null, 12.9716, 77.5946, 10.0, "all");
            assertEquals(2, blrResults.size(), "Should contain deduplicated Bengaluru Care Clinic + EasySeva Indiranagar Clinic");

            // Nearest should be Bengaluru Care Clinic (~0.06 km), then EasySeva Indiranagar Clinic (~5.0 km)
            PlaceSearchResult nearest = blrResults.get(0);
            assertEquals("Bengaluru Care Clinic", nearest.getName());
            assertEquals(PlaceSearchResult.SOURCE_GOOGLE, nearest.getSourceName());
            assertFalse(nearest.isVerified(), "External listings must never be marked verified");
            assertEquals("+91 80 2222 3333", nearest.getPhone(), "Missing optional field should enrich from duplicate");
            assertEquals(4.6, nearest.getRating());

            PlaceSearchResult dbMerged = blrResults.get(1);
            assertEquals("EasySeva Indiranagar Clinic", dbMerged.getName());
            assertTrue(dbMerged.isEasySevaSource());
            assertTrue(dbMerged.isVerified());
            assertTrue(nearest.getDistanceKm() <= dbMerged.getDistanceKm());
        } finally {
            executor.shutdownNow();
        }
    }
}
