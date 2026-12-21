package com.qpuntual.backend.repository;

import com.qpuntual.backend.entity.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CitaRepository extends JpaRepository<Cita, UUID> {

    Optional<Cita> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<Cita> findByTokenPublico(String tokenPublico);

    Optional<Cita> findByTenantIdAndClaveIdempotencia(UUID tenantId, String claveIdempotencia);

    List<Cita> findByTenantIdOrderByFechaHoraInicioAsc(UUID tenantId);

    List<Cita> findByTenantIdAndClienteIdOrderByFechaHoraInicioAsc(UUID tenantId, UUID clienteId);

    List<Cita> findByTenantIdAndEstadoOrderByFechaHoraInicioAsc(UUID tenantId, Cita.Estado estado);

    List<Cita> findByTenantIdAndGrupoReservaIdOrderByFechaHoraInicioAsc(UUID tenantId, UUID grupoReservaId);

    List<Cita> findByTenantIdAndEstadoAndExpiraEnBefore(UUID tenantId, Cita.Estado estado, LocalDateTime ahora);

    long countByTenantIdAndClienteIdAndCanalAndCreatedAtAfter(UUID tenantId, UUID clienteId, Cita.Canal canal,
            LocalDateTime desde);

    long countByTenantIdAndIpHashAndCreatedAtAfter(UUID tenantId, String ipHash, LocalDateTime desde);

    @Query("select c from Cita c where c.tenant.id = :tenantId and c.fechaHoraInicio >= :desde and c.fechaHoraInicio < :hasta order by c.fechaHoraInicio asc")
    List<Cita> findByTenantAndRange(@Param("tenantId") UUID tenantId,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta);

    // Expired pending appointments never block availability, even before cleanup runs.
    @Query("select c from Cita c where c.profesional.id = :profesionalId "
            + "and (c.estado = com.qpuntual.backend.entity.Cita.Estado.CONFIRMADA "
            + "or (c.estado = com.qpuntual.backend.entity.Cita.Estado.PENDIENTE "
            + "and (c.expiraEn is null or c.expiraEn > :ahora))) "
            + "and c.fechaHoraInicio < :fin and c.fechaHoraFin > :inicio")
    List<Cita> findOverlapping(@Param("profesionalId") UUID profesionalId,
            @Param("fin") LocalDateTime fin,
            @Param("inicio") LocalDateTime inicio,
            @Param("ahora") LocalDateTime ahora);
}
