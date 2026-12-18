package com.qpuntual.backend.repository;

import com.qpuntual.backend.entity.HorarioProfesional;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HorarioProfesionalRepository extends JpaRepository<HorarioProfesional, UUID> {
    List<HorarioProfesional> findByProfesionalIdAndTenantIdOrderByDiaSemanaAsc(UUID profesionalId, UUID tenantId);

    Optional<HorarioProfesional> findByProfesionalIdAndDiaSemanaAndTenantId(UUID profesionalId, int diaSemana,
            UUID tenantId);
}