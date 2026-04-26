package com.demo.app.repository;

import com.demo.app.entity.License;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LicenseRepository extends JpaRepository<License, Long> {
    Optional<License> findByLicenseKey(String licenseKey);
    List<License> findByUserId(Long userId);
    List<License> findByUserIdAndActiveTrue(Long userId);
}
