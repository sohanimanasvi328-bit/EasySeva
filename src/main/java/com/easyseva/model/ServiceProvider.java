package com.easyseva.model;

import jakarta.persistence.*;

@Entity
@Table(name = "service_providers")
public class ServiceProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private String name;

    private String category;

    @Column(length = 1500)
    private String description;

    private String phone;

    private String address;

    private Double latitude;

    private Double longitude;

    private Boolean verified = true;

    private String availability = "Available Now";

    private Double rating;

    private Integer reviewCount;

    private String websiteUrl;

    private String whatsappNumber;

    private String externalBookingUrl;

    @Transient
    private Double distanceKm;

    public ServiceProvider() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Boolean getVerified() {
        return verified;
    }

    public void setVerified(Boolean verified) {
        this.verified = verified;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Integer getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(Integer reviewCount) {
        this.reviewCount = reviewCount;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public String getWhatsappNumber() {
        return whatsappNumber;
    }

    public void setWhatsappNumber(String whatsappNumber) {
        this.whatsappNumber = whatsappNumber;
    }

    public String getExternalBookingUrl() {
        return externalBookingUrl;
    }

    public void setExternalBookingUrl(String externalBookingUrl) {
        this.externalBookingUrl = externalBookingUrl;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    // Helper methods for presentation
    public String getFormattedDistance() {
        if (distanceKm == null) {
            return null;
        }
        return String.format("%.1f", distanceKm);
    }

    public String getCleanPhone() {
        if (phone == null) return "";
        return phone.replaceAll("[^0-9+]", "");
    }

    public String getCleanWhatsapp() {
        String num = whatsappNumber != null && !whatsappNumber.isBlank() ? whatsappNumber : phone;
        if (num == null) return "";
        String clean = num.replaceAll("[^0-9]", "");
        // If 10 digits (India local), prepend 91
        if (clean.length() == 10) {
            clean = "91" + clean;
        }
        return clean;
    }

    public String getGoogleMapsUrl() {
        if (latitude != null && longitude != null) {
            return "https://www.google.com/maps/dir/?api=1&destination=" + latitude + "," + longitude;
        }
        if (address != null && !address.isBlank()) {
            return "https://www.google.com/maps/search/?api=1&query=" + java.net.URLEncoder.encode(address, java.nio.charset.StandardCharsets.UTF_8);
        }
        return "#";
    }
}
