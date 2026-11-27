package com.easyseva;

import com.easyseva.dto.CustomerRegisterRequest;
import com.easyseva.dto.ProviderRegisterRequest;
import com.easyseva.model.ServiceProvider;
import com.easyseva.model.User;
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
        // Navrangpura center coordinates
        double userLat = 23.0350;
        double userLng = 72.5500;

        List<ServiceProvider> nearby = providerService.findNearbyProviders("all", userLat, userLng, 10.0);

        assertFalse(nearby.isEmpty(), "Should find nearby providers within 10km");

        // Verify distance is calculated and attached
        for (ServiceProvider p : nearby) {
            assertNotNull(p.getDistanceKm(), "Provider distance must be calculated and attached");
            assertTrue(p.getDistanceKm() <= 10.0, "Distance must be within 10 km radius");
        }

        // Verify sorted nearest to farthest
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
}
