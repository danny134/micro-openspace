package com.openspace.manager.repository;

import com.openspace.manager.model.Floor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FloorRepository extends JpaRepository<Floor, Long> {
    java.util.List<Floor> findByOfficeId(Long officeId);
}
