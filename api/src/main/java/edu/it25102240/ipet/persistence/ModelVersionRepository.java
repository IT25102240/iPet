package edu.it25102240.ipet.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ModelVersionRepository extends JpaRepository<ModelVersion, Integer> {
    Optional<ModelVersion> findFirstByActiveTrue();
}
