package com.openspace.manager.repository;

import com.openspace.manager.model.Desk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DeskRepository extends JpaRepository<Desk, Long> {
    Optional<Desk> findByCode(String code);
}
