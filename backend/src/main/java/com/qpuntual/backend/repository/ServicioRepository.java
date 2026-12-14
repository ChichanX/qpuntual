// ServicioRepository.java
package com.qpuntual.backend.repository;

import com.qpuntual.backend.entity.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServicioRepository extends JpaRepository<Servicio, UUID> {
    List<Servicio> findByTenantId(UUID tenantId);

    Optional<Servicio> findByIdAndTenantId(UUID id, UUID tenantId);
}