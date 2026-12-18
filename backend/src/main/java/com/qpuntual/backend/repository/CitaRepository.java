package com.qpuntual.backend.repository;

import com.qpuntual.backend.entity.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CitaRepository extends JpaRepository<Cita, UUID> {

    Optional<Cita> findByIdAndTenantId(UUID id, UUID tenantId);

    List<Cita> findByTenantIdOrderByFechaHoraInicioAsc(UUID tenantId);

    @Query("select c from Cita c where c.tenant.id = :tenantId and c.fechaHoraInicio >= :desde and c.fechaHoraInicio < :hasta order by c.fechaHoraInicio asc")
    List<Cita> findByTenantAndRange(@Param("tenantId") UUID tenantId,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta);

    @Query("select c from Cita c where c.profesional.id = :profesionalId and c.estado in :estados and c.fechaHoraInicio < :fin and c.fechaHoraFin > :inicio")
    List<Cita> findOverlapping(@Param("profesionalId") UUID profesionalId,
            @Param("estados") Collection<Cita.Estado> estados,
            @Param("fin") LocalDateTime fin,
            @Param("inicio") LocalDateTime inicio);
}