package com.qpuntual.backend.repository;

import com.qpuntual.backend.entity.Cliente;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, UUID> {

    List<Cliente> findByTenantId(UUID tenantId);

    List<Cliente> findByTenantIdAndActivoTrueOrderByNombreAsc(UUID tenantId);

    Optional<Cliente> findByIdAndTenantId(UUID id, UUID tenantId);
}