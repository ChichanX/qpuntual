// ProfesionalRepository.java
package com.qpuntual.backend.repository;

import com.qpuntual.backend.entity.Profesional;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProfesionalRepository extends JpaRepository<Profesional, UUID> {
    List<Profesional> findByTenantId(UUID tenantId);

    Optional<Profesional> findByIdAndTenantId(UUID id, UUID tenantId);
}