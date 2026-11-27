package com.easyseva.repository;

import com.easyseva.model.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, String> {
    List<ServiceCategory> findAllByOrderByDisplayOrderAsc();
}
