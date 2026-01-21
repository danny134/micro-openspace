package com.openspace.manager.repository;

import com.openspace.manager.model.Office;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfficeRepository extends JpaRepository<Office, Long> {
    java.util.List<Office> findByCompanyId(Long companyId);
}
