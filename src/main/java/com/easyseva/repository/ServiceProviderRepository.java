package com.easyseva.repository;

import com.easyseva.model.ServiceProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Long> {

    Optional<ServiceProvider> findByUserId(Long userId);

    List<ServiceProvider> findByCategoryIgnoreCaseAndVerifiedTrue(String category);

    List<ServiceProvider> findByCategoryIgnoreCaseAndVerifiedTrueAndLatitudeIsNotNullAndLongitudeIsNotNull(String category);

    List<ServiceProvider> findByVerifiedTrueAndLatitudeIsNotNullAndLongitudeIsNotNull();

    List<ServiceProvider> findByVerifiedTrue();

    @Query("SELECT p FROM ServiceProvider p WHERE p.verified = true AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           " LOWER(p.description) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           " LOWER(p.address) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           " LOWER(p.category) LIKE LOWER(CONCAT('%', :q, '%')))")
    List<ServiceProvider> searchProviders(@Param("q") String query);
}
