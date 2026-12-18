package com.qpuntual.backend.repository;

import com.qpuntual.backend.entity.Bloqueo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BloqueoRepository extends JpaRepository<Bloqueo, UUID> {

    List<Bloqueo> findByTenantIdOrderByFechaInicioAsc(UUID tenantId);

    Optional<Bloqueo> findByIdAndTenantId(UUID id, UUID tenantId);

    @Query("select b from Bloqueo b where b.tenant.id = :tenantId and b.fechaInicio <= :fecha and b.fechaFin >= :fecha")
    List<Bloqueo> findOnDate(@Param("tenantId") UUID tenantId, @Param("fecha") LocalDate fecha);
}