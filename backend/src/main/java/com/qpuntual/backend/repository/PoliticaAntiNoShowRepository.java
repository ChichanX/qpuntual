package com.qpuntual.backend.repository;

import com.qpuntual.backend.entity.PoliticaAntiNoShow;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PoliticaAntiNoShowRepository extends JpaRepository<PoliticaAntiNoShow, UUID> {

    Optional<PoliticaAntiNoShow> findByTenantId(UUID tenantId);
}