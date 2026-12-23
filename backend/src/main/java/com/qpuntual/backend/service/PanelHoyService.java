package com.qpuntual.backend.service;

import com.qpuntual.backend.dto.PanelHoyResponse;
import com.qpuntual.backend.entity.Cita;
import com.qpuntual.backend.entity.PoliticaAntiNoShow;
import com.qpuntual.backend.entity.Tenant;
import com.qpuntual.backend.repository.CitaRepository;
import com.qpuntual.backend.repository.PoliticaAntiNoShowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PanelHoyService {

    private static final ZoneId ZONA = ZoneId.of("America/Guayaquil");
    private static final String PLANTILLA_RECORDATORIO =
            "Hola {nombre}, te recordamos tu cita de {fecha} a las {hora} en {negocio}: "
                    + "{servicio} con {profesional}. ¿Nos confirmas que vienes? "
                    + "Revisa o cancela tu reserva aqui: {link}";
    private static final String PLANTILLA_CONFIRMACION =
            "Hola {nombre}, tu cita en {negocio} quedo confirmada para {fecha} a las {hora}: "
                    + "{servicio} con {profesional}. Te esperamos. "
                    + "Revisa o cancela tu reserva aqui: {link}";

    private final CitaRepository citaRepository;
    private final PoliticaAntiNoShowRepository politicaRepository;
    private final CitaService citaService;
    private final TenantHelper tenantHelper;

    public PanelHoyService(CitaRepository citaRepository, PoliticaAntiNoShowRepository politicaRepository,
            CitaService citaService, TenantHelper tenantHelper) {
        this.citaRepository = citaRepository;
        this.politicaRepository = politicaRepository;
        this.citaService = citaService;
        this.tenantHelper = tenantHelper;
    }

    public PanelHoyResponse obtener() {
        Tenant tenant = tenantHelper.getTenant();
        citaService.expirarPendientesVencidas(tenant.getId());
        LocalDate hoy = LocalDate.now(ZONA);
        LocalDateTime ahora = LocalDateTime.now(ZONA);
        List<Cita> pendientes = citaRepository
                .findByTenantIdAndEstadoOrderByFechaHoraInicioAsc(tenant.getId(), Cita.Estado.PENDIENTE)
                .stream()
                .filter(c -> c.getFechaHoraInicio().isAfter(ahora))
                .sorted(Comparator
                        .comparing(Cita::getExpiraEn, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Cita::getFechaHoraInicio))
                .toList();
        List<Cita> citasHoy = visibles(citaRepository.findByTenantAndRange(
                tenant.getId(), hoy.atStartOfDay(), hoy.plusDays(1).atStartOfDay()));
        List<Cita> citasManana = visibles(citaRepository.findByTenantAndRange(
                tenant.getId(), hoy.plusDays(1).atStartOfDay(), hoy.plusDays(2).atStartOfDay()));
        Cita proxima = citasHoy.stream()
                .filter(c -> c.getEstado() == Cita.Estado.PENDIENTE || c.getEstado() == Cita.Estado.CONFIRMADA)
                .filter(c -> c.getFechaHoraFin().isAfter(ahora))
                .findFirst().orElse(null);
        PanelHoyResponse.Resumen resumen = new PanelHoyResponse.Resumen(
                pendientes.size(),
                (int) citasHoy.stream().filter(this::activa).count(),
                (int) citasHoy.stream().filter(c -> c.getEstado() == Cita.Estado.CONFIRMADA).count(),
                (int) citasHoy.stream().filter(c -> c.getEstado() == Cita.Estado.PENDIENTE).count(),
                (int) citasHoy.stream()
                        .filter(c -> c.getEstado() == Cita.Estado.CONFIRMADA)
                        .filter(c -> c.getFechaHoraInicio().isAfter(ahora))
                        .filter(c -> c.getRecordatorioAbiertoEn() == null)
                        .count(),
                proxima == null ? null : proxima.getId(),
                proxima == null ? null : proxima.getFechaHoraInicio());
        PoliticaAntiNoShow politica = politicaRepository.findByTenantId(tenant.getId()).orElse(null);
        return new PanelHoyResponse(
                hoy,
                tenant.getNombreNegocio(),
                tenant.getLogoUrl(),
                plantilla(politica == null ? null : politica.getPlantillaRecordatorio(), PLANTILLA_RECORDATORIO),
                plantilla(politica == null ? null : politica.getPlantillaConfirmacion(), PLANTILLA_CONFIRMACION),
                resumen,
                pendientes.stream().map(this::toPanel).toList(),
                citasHoy.stream().map(this::toPanel).toList(),
                citasManana.stream().map(this::toPanel).toList());
    }

    private List<Cita> visibles(List<Cita> citas) {
        return citas.stream()
                .filter(c -> c.getEstado() != Cita.Estado.CANCELADA_POR_CLIENTE
                        && c.getEstado() != Cita.Estado.CANCELADA_POR_NEGOCIO
                        && c.getEstado() != Cita.Estado.EXPIRADA)
                .toList();
    }

    private boolean activa(Cita cita) {
        return cita.getEstado() == Cita.Estado.PENDIENTE || cita.getEstado() == Cita.Estado.CONFIRMADA;
    }

    private String plantilla(String guardada, String defecto) {
        return guardada == null || guardada.isBlank() ? defecto : guardada;
    }

    private PanelHoyResponse.CitaPanel toPanel(Cita cita) {
        return new PanelHoyResponse.CitaPanel(
                cita.getId(), cita.getCliente().getId(), cita.getCliente().getNombre(),
                cita.getCliente().getTelefono(), cita.getCliente().getPuntaje(), cita.getNombreAtendido(),
                cita.getProfesional().getId(), cita.getProfesional().getNombre(),
                cita.getServicio().getId(), cita.getServicio().getNombre(),
                cita.getFechaHoraInicio(), cita.getFechaHoraFin(), cita.getEstado().name(),
                cita.getCanal().name(), cita.getExpiraEn(), cita.getConfirmadaEn(),
                cita.getRecordatorioAbiertoEn(), cita.getGrupoReservaId(), cita.getTokenPublico());
    }
}
