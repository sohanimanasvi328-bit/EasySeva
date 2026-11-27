package com.easyseva.service;

import com.easyseva.dto.CustomerRegisterRequest;
import com.easyseva.dto.ProviderRegisterRequest;
import com.easyseva.model.ServiceProvider;
import com.easyseva.model.User;
import com.easyseva.repository.ServiceProviderRepository;
import com.easyseva.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final ServiceProviderRepository providerRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       ServiceProviderRepository providerRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.providerRepository = providerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean emailExists(String email) {
        if (email == null) return false;
        return userRepository.existsByEmailIgnoreCase(email.trim());
    }

    @Transactional
    public User registerCustomer(CustomerRegisterRequest request) {
        if (emailExists(request.getEmail())) {
            throw new IllegalArgumentException("An account with this email address already exists.");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("CUSTOMER");
        user.setApproved(true);

        return userRepository.save(user);
    }

    @Transactional
    public ServiceProvider registerProvider(ProviderRegisterRequest request) {
        if (emailExists(request.getEmail())) {
            throw new IllegalArgumentException("An account with this email address already exists.");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        // 1. Create and save login User
        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPhone(request.getPhone().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("PROVIDER");
        user.setApproved(true);
        User savedUser = userRepository.save(user);

        // 2. Create and save ServiceProvider profile
        ServiceProvider provider = new ServiceProvider();
        provider.setUser(savedUser);
        provider.setName(request.getName().trim());
        provider.setCategory(request.getCategory().trim().toLowerCase());
        provider.setDescription(request.getDescription() != null ? request.getDescription().trim() : "");
        provider.setPhone(request.getPhone().trim());
        provider.setAddress(request.getAddress().trim());
        provider.setLatitude(request.getLatitude());
        provider.setLongitude(request.getLongitude());
        provider.setAvailability(request.getAvailability() != null && !request.getAvailability().isBlank()
                ? request.getAvailability().trim() : "Available Now");
        provider.setWebsiteUrl(request.getWebsiteUrl() != null && !request.getWebsiteUrl().isBlank()
                ? request.getWebsiteUrl().trim() : null);
        provider.setWhatsappNumber(request.getWhatsappNumber() != null && !request.getWhatsappNumber().isBlank()
                ? request.getWhatsappNumber().trim() : request.getPhone().trim());
        provider.setExternalBookingUrl(request.getExternalBookingUrl() != null && !request.getExternalBookingUrl().isBlank()
                ? request.getExternalBookingUrl().trim() : null);
        provider.setVerified(true);

        return providerRepository.save(provider);
    }

    public User authenticate(String email, String rawPassword) {
        if (email == null || rawPassword == null) {
            throw new IllegalArgumentException("Email and password are required.");
        }
        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(email.trim());
        if (optionalUser.isEmpty()) {
            throw new IllegalArgumentException("Invalid email or password.");
        }
        User user = optionalUser.get();
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }
        return user;
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<ServiceProvider> findProviderByUserId(Long userId) {
        return providerRepository.findByUserId(userId);
    }

    @Transactional
    public ServiceProvider updateProviderProfile(Long userId, ServiceProvider updated) {
        ServiceProvider provider = providerRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("Provider profile not found for user: " + userId));

        provider.setName(updated.getName());
        provider.setCategory(updated.getCategory());
        provider.setDescription(updated.getDescription());
        provider.setPhone(updated.getPhone());
        provider.setAddress(updated.getAddress());
        provider.setLatitude(updated.getLatitude());
        provider.setLongitude(updated.getLongitude());
        provider.setAvailability(updated.getAvailability());
        provider.setWebsiteUrl(updated.getWebsiteUrl());
        provider.setWhatsappNumber(updated.getWhatsappNumber());
        provider.setExternalBookingUrl(updated.getExternalBookingUrl());

        return providerRepository.save(provider);
    }
}
