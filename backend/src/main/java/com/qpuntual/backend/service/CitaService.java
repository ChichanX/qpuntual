package com.qpuntual.backend.service;

import com.qpuntual.backend.dto.*;
import com.qpuntual.backend.entity.*;
import com.qpuntual.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CitaService {

    private final CitaRepository citaRepository;
    private final ClienteRepository clienteRepository;
    private final ProfesionalRepository profesionalRepository;
    private final ServicioRepository servicioRepository;
    private final BloqueoRepository bloqueoRepository;
    private final PoliticaAntiNoShowRepository politicaRepository;
    private final HorarioService horarioService;
    private final TenantHelper tenantHelper;

    public CitaService(CitaRepository citaRepository, ClienteRepository clienteRepository,
            ProfesionalRepository profesionalRepository, ServicioRepository servicioRepository,
            BloqueoRepository bloqueoRepository, PoliticaAntiNoShowRepository politicaRepository,
            HorarioService horarioService, TenantHelper tenantHelper) {
        this.citaRepository = citaRepository;
        this.clienteRepository = clienteRepository;
        this.profesionalRepository = profesionalRepository;
        this.servicioRepository = servicioRepository;
        this.bloqueoRepository = bloqueoRepository;
        this.politicaRepository = politicaRepository;
        this.horarioService = horarioService;
        this.tenantHelper = tenantHelper;
    }

    public DisponibilidadResponse disponibilidad(UUID profesionalId, UUID servicioId, LocalDate fecha) {
        return disponibilidad(tenantHelper.getTenant(), profesionalId, servicioId, fecha);
    }

    public DisponibilidadResponse disponibilidad(Tenant tenant, UUID profesionalId, UUID servicioId,
            LocalDate fecha) {
        if (tenant == null || profesionalId == null || servicioId == null || fecha == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "profesionalId, servicioId y fecha son obligatorios");
        }
        Profesional profesional = validarProfesional(profesionalId, tenant.getId());
        Servicio servicio = validarServicio(servicioId, tenant.getId());
        int diaSemana = fecha.getDayOfWeek().getValue();
        HorarioProfesional horario = horarioService.obtenerOCrearEntidades(profesional).stream()
                .filter(h -> h.getDiaSemana() == diaSemana).findFirst().orElse(null);
        List<SlotDisponibleResponse> slots = new ArrayList<>();
        if (horario == null || !horario.isActivo()) {
            return new DisponibilidadResponse(profesionalId, servicioId, fecha, slots);
        }
        LocalTime cursor = horario.getHoraInicio();
        while (!cursor.plusMinutes(servicio.getDuracionMinutos()).isAfter(horario.getHoraFin())) {
            LocalDateTime inicio = LocalDateTime.of(fecha, cursor);
            LocalDateTime fin = inicio.plusMinutes(servicio.getDuracionMinutos());
            if (motivoNoDisponible(tenant.getId(), profesional, inicio, fin, null) == null) {
                slots.add(new SlotDisponibleResponse(cursor.toString(), inicio, fin));
            }
            cursor = cursor.plusMinutes(horario.getIntervaloMinutos());
        }
        return new DisponibilidadResponse(profesionalId, servicioId, fecha, slots);
    }

    public CitaResponse crear(CitaRequest request) {
        return crear(tenantHelper.getTenant(), request);
    }

    public CitaResponse crear(Tenant tenant, CitaRequest request) {
        if (tenant == null || request == null || request.clienteId() == null || request.profesionalId() == null
                || request.servicioId() == null || request.fechaHoraInicio() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "clienteId, profesionalId, servicioId y fechaHoraInicio son obligatorios");
        }
        if (!request.fechaHoraInicio().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cita debe ser en el futuro");
        }
        String claveIdempotencia = limpiarTexto(request.claveIdempotencia());
        if (claveIdempotencia != null) {
            var existente = citaRepository.findByTenantIdAndClaveIdempotencia(tenant.getId(), claveIdempotencia);
            if (existente.isPresent()) {
                return toResponse(existente.get());
            }
        }
        expirarPendientesVencidas(tenant.getId());
        Cliente cliente = validarCliente(request.clienteId(), tenant.getId());
        if (!cliente.isActivo()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cliente desactivado");
        }
        Profesional profesional = validarProfesional(request.profesionalId(), tenant.getId());
        Servicio servicio = validarServicio(request.servicioId(), tenant.getId());
        LocalDateTime fin = request.fechaHoraInicio().plusMinutes(servicio.getDuracionMinutos());
        String motivo = motivoNoDisponible(tenant.getId(), profesional, request.fechaHoraInicio(), fin, null);
        if (motivo != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, motivo);
        }
        Cita.Canal canal = request.canal() == null ? Cita.Canal.ADMIN : parseCanal(request.canal());
        Cita cita = new Cita();
        cita.setTenant(tenant);
        cita.setCliente(cliente);
        cita.setProfesional(profesional);
        cita.setServicio(servicio);
        cita.setFechaHoraInicio(request.fechaHoraInicio());
        cita.setFechaHoraFin(fin);
        cita.setCanal(canal);
        cita.setNombreAtendido(limpiarTexto(request.nombreAtendido()));
        cita.setTokenPublico(UUID.randomUUID().toString().replace("-", ""));
        cita.setClaveIdempotencia(claveIdempotencia);
        cita.setGrupoReservaId(request.grupoReservaId());
        cita.setIpHash(limpiarTexto(request.ipHash()));
        cita.setCreatedAt(LocalDateTime.now());
        if (canal == Cita.Canal.ONLINE) {
            cita.setEstado(Cita.Estado.PENDIENTE);
            cita.setExpiraEn(calcularExpiraEn(tenant.getId(), request.fechaHoraInicio()));
        } else {
            cita.setEstado(Cita.Estado.CONFIRMADA);
            cita.setConfirmadaEn(LocalDateTime.now());
        }
        return toResponse(citaRepository.save(cita));
    }

    public List<CitaResponse> listar(LocalDate fecha, UUID profesionalId) {
        expirarPendientesVencidas(tenantHelper.getTenantId());
        List<Cita> citas;
        if (fecha != null) {
            citas = citaRepository.findByTenantAndRange(
                    tenantHelper.getTenantId(), fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay());
        } else {
            citas = citaRepository.findByTenantIdOrderByFechaHoraInicioAsc(tenantHelper.getTenantId());
        }
        return citas.stream()
                .filter(c -> profesionalId == null || c.getProfesional().getId().equals(profesionalId))
                .map(this::toResponse).toList();
    }

    public CitaResponse obtener(UUID id) {
        expirarPendientesVencidas(tenantHelper.getTenantId());
        return toResponse(validarCita(id));
    }

    public CitaResponse confirmar(UUID id) {
        expirarPendientesVencidas(tenantHelper.getTenantId());
        Cita cita = validarCita(id);
        if (cita.getEstado() == Cita.Estado.EXPIRADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Esta reserva ya vencio. Pide al cliente que reserve de nuevo");
        }
        if (cita.getEstado() != Cita.Estado.PENDIENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se puede confirmar una cita pendiente");
        }
        cita.setEstado(Cita.Estado.CONFIRMADA);
        cita.setConfirmadaEn(LocalDateTime.now());
        cita.setExpiraEn(null);
        return toResponse(citaRepository.save(cita));
    }

    public List<CitaResponse> confirmarGrupo(UUID grupoReservaId) {
        if (grupoReservaId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "grupoReservaId es obligatorio");
        }
        expirarPendientesVencidas(tenantHelper.getTenantId());
        List<Cita> citas = citaRepository.findByTenantIdAndGrupoReservaIdOrderByFechaHoraInicioAsc(
                tenantHelper.getTenantId(), grupoReservaId);
        if (citas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Grupo de reserva no encontrado");
        }
        LocalDateTime ahora = LocalDateTime.now();
        for (Cita cita : citas) {
            if (cita.getEstado() == Cita.Estado.PENDIENTE) {
                cita.setEstado(Cita.Estado.CONFIRMADA);
                cita.setConfirmadaEn(ahora);
                cita.setExpiraEn(null);
            }
        }
        return citaRepository.saveAll(citas).stream().map(this::toResponse).toList();
    }

    public CitaResponse rechazar(UUID id, CancelarCitaRequest request) {
        expirarPendientesVencidas(tenantHelper.getTenantId());
        Cita cita = validarCita(id);
        if (cita.getEstado() != Cita.Estado.PENDIENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se puede rechazar una cita pendiente");
        }
        cita.setEstado(Cita.Estado.CANCELADA_POR_NEGOCIO);
        cita.setExpiraEn(null);
        String motivo = request == null ? null : limpiarTexto(request.motivoCancelacion());
        cita.setMotivoCancelacion(motivo == null ? "Reserva rechazada por el negocio" : motivo);
        return toResponse(citaRepository.save(cita));
    }

    public CitaResponse marcarRecordatorioAbierto(UUID id) {
        Cita cita = validarCita(id);
        if (cita.getEstado() != Cita.Estado.CONFIRMADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Solo se recuerda una cita confirmada");
        }
        cita.setRecordatorioAbiertoEn(LocalDateTime.now());
        return toResponse(citaRepository.save(cita));
    }

    public int expirarPendientesVencidas(UUID tenantId) {
        List<Cita> vencidas = citaRepository.findByTenantIdAndEstadoAndExpiraEnBefore(
                tenantId, Cita.Estado.PENDIENTE, LocalDateTime.now());
        for (Cita cita : vencidas) {
            cita.setEstado(Cita.Estado.EXPIRADA);
        }
        citaRepository.saveAll(vencidas);
        return vencidas.size();
    }

    public Cita cancelarPorTokenPublico(String tokenPublico) {
        Cita cita = citaRepository.findByTokenPublico(tokenPublico == null ? "" : tokenPublico.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
        expirarPendientesVencidas(cita.getTenant().getId());
        cita = citaRepository.findById(cita.getId()).orElseThrow();
        if (cita.getEstado() != Cita.Estado.PENDIENTE && cita.getEstado() != Cita.Estado.CONFIRMADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta reserva ya esta cerrada");
        }
        PoliticaAntiNoShow politica = politica(cita.getTenant().getId());
        boolean permite = politica == null || politica.isPermiteCancelarCliente();
        int horasLimite = politica == null ? 12 : politica.getHorasLimiteCancelacionCliente();
        Duration falta = Duration.between(LocalDateTime.now(), cita.getFechaHoraInicio());
        if (!permite || falta.compareTo(Duration.ofHours(horasLimite)) <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Llama al negocio para cancelar");
        }
        cita.setEstado(Cita.Estado.CANCELADA_POR_CLIENTE);
        cita.setExpiraEn(null);
        cita.setMotivoCancelacion("Cancelada por el cliente desde su link");
        registrarEventoCliente(cita.getCliente(), "CANCELADO");
        return citaRepository.save(cita);
    }

    public CitaResponse cancelar(UUID id, CancelarCitaRequest request) {
        Cita cita = validarCita(id);
        validarEstadoCancelable(cita);
        String quien = request == null || request.quien() == null ? "ADMIN" : request.quien().trim().toUpperCase();
        if (!quien.equals("ADMIN") && !quien.equals("CLIENTE")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quien debe ser ADMIN o CLIENTE");
        }
        if (quien.equals("CLIENTE")) {
            PoliticaAntiNoShow politica = politica();
            boolean permite = politica == null || politica.isPermiteCancelarCliente();
            int horasLimite = politica == null ? 12 : politica.getHorasLimiteCancelacionCliente();
            if (!permite) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Llama al negocio para cancelar");
            }
            Duration falta = Duration.between(LocalDateTime.now(), cita.getFechaHoraInicio());
            if (falta.compareTo(Duration.ofHours(horasLimite)) <= 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Llama al negocio para cancelar");
            }
            cita.setEstado(Cita.Estado.CANCELADA_POR_CLIENTE);
            registrarEventoCliente(cita.getCliente(), "CANCELADO");
        } else {
            cita.setEstado(Cita.Estado.CANCELADA_POR_NEGOCIO);
        }
        cita.setMotivoCancelacion(request == null ? null : request.motivoCancelacion());
        return toResponse(citaRepository.save(cita));
    }

    public CitaResponse reprogramar(UUID id, ReprogramarCitaRequest request) {
        if (request == null || request.fechaHoraInicio() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fechaHoraInicio es obligatoria");
        }
        if (!request.fechaHoraInicio().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cita debe ser en el futuro");
        }
        Cita cita = validarCita(id);
        validarEstadoCancelable(cita);
        LocalDateTime fin = request.fechaHoraInicio().plusMinutes(cita.getServicio().getDuracionMinutos());
        String motivo = motivoNoDisponible(cita.getTenant().getId(), cita.getProfesional(),
                request.fechaHoraInicio(), fin, cita.getId());
        if (motivo != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, motivo);
        }
        cita.setFechaHoraInicio(request.fechaHoraInicio());
        cita.setFechaHoraFin(fin);
        if (cita.getEstado() == Cita.Estado.PENDIENTE) {
            cita.setExpiraEn(calcularExpiraEn(cita.getTenant().getId(), request.fechaHoraInicio()));
        }
        return toResponse(citaRepository.save(cita));
    }

    public CitaResponse completar(UUID id) {
        Cita cita = validarCita(id);
        validarEstadoCancelable(cita);
        cita.setEstado(Cita.Estado.COMPLETADA);
        registrarEventoCliente(cita.getCliente(), "ASISTIO");
        return toResponse(citaRepository.save(cita));
    }

    public CitaResponse noShow(UUID id) {
        Cita cita = validarCita(id);
        validarEstadoCancelable(cita);
        cita.setEstado(Cita.Estado.NO_SHOW);
        registrarEventoCliente(cita.getCliente(), "NO_SHOW");
        return toResponse(citaRepository.save(cita));
    }

    private String motivoNoDisponible(UUID tenantId, Profesional profesional, LocalDateTime inicio,
            LocalDateTime fin, UUID excluirCitaId) {
        if (!fin.toLocalDate().equals(inicio.toLocalDate())) {
            return "La cita no puede terminar otro dia";
        }
        int diaSemana = inicio.getDayOfWeek().getValue();
        HorarioProfesional horario = horarioService.obtenerOCrearEntidades(profesional).stream()
                .filter(h -> h.getDiaSemana() == diaSemana).findFirst().orElse(null);
        if (horario == null || !horario.isActivo()) {
            return "El profesional no trabaja ese dia";
        }
        LocalDate fecha = inicio.toLocalDate();
        List<Bloqueo> bloqueos = bloqueoRepository.findOnDate(tenantId, fecha);
        for (Bloqueo bloqueo : bloqueos) {
            boolean aplica = bloqueo.getTipo() == Bloqueo.Tipo.TENANT
                    || (bloqueo.getProfesional() != null
                            && bloqueo.getProfesional().getId().equals(profesional.getId()));
            if (!aplica)
                continue;
            if (bloqueo.getHoraInicio() == null) {
                return bloqueo.getTipo() == Bloqueo.Tipo.TENANT ? "El negocio esta cerrado ese dia"
                        : "El profesional no esta disponible ese dia";
            }
            if (inicio.toLocalTime().isBefore(bloqueo.getHoraFin())
                    && fin.toLocalTime().isAfter(bloqueo.getHoraInicio())) {
                return "Hay un bloqueo en ese horario";
            }
        }
        if (inicio.toLocalTime().isBefore(horario.getHoraInicio()) || fin.toLocalTime().isAfter(horario.getHoraFin())) {
            return "Fuera del horario del profesional";
        }
        if (horario.getHoraInicioAlmuerzo() != null && horario.getHoraFinAlmuerzo() != null
                && inicio.toLocalTime().isBefore(horario.getHoraFinAlmuerzo())
                && fin.toLocalTime().isAfter(horario.getHoraInicioAlmuerzo())) {
            return "Ese horario es almuerzo";
        }
        List<Cita> choques = citaRepository.findOverlapping(
                profesional.getId(), fin, inicio, LocalDateTime.now());
        boolean choca = choques.stream().anyMatch(c -> excluirCitaId == null || !c.getId().equals(excluirCitaId));
        if (choca)
            return "Ese horario ya esta ocupado";
        return null;
    }

    private void validarEstadoCancelable(Cita cita) {
        if (cita.getEstado() != Cita.Estado.PENDIENTE && cita.getEstado() != Cita.Estado.CONFIRMADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La cita ya esta cerrada: " + cita.getEstado().name());
        }
    }

    private void registrarEventoCliente(Cliente cliente, String tipo) {
        PoliticaAntiNoShow politica = politica(cliente.getTenant().getId());
        int bonificacion = politica == null ? 5 : politica.getBonificacionAsistencia();
        int penalizacionNoShow = politica == null ? 25 : politica.getPenalizacionNoShow();
        int penalizacionCancelado = politica == null ? 10 : politica.getPenalizacionCancelado();
        cliente.setTotalCitas(cliente.getTotalCitas() + 1);
        if (tipo.equals("ASISTIO")) {
            cliente.setCitasCompletadas(cliente.getCitasCompletadas() + 1);
            cliente.setPuntaje(Math.min(100, cliente.getPuntaje() + bonificacion));
        } else if (tipo.equals("NO_SHOW")) {
            cliente.setCitasNoShow(cliente.getCitasNoShow() + 1);
            cliente.setPuntaje(Math.max(0, cliente.getPuntaje() - penalizacionNoShow));
        } else if (tipo.equals("CANCELADO")) {
            cliente.setCitasCanceladas(cliente.getCitasCanceladas() + 1);
            cliente.setPuntaje(Math.max(0, cliente.getPuntaje() - penalizacionCancelado));
        }
        clienteRepository.save(cliente);
    }

    private PoliticaAntiNoShow politica() {
        return politica(tenantHelper.getTenantId());
    }

    private PoliticaAntiNoShow politica(UUID tenantId) {
        return politicaRepository.findByTenantId(tenantId).orElse(null);
    }

    private Cliente validarCliente(UUID id, UUID tenantId) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
        if (cliente.getTenant() == null || !cliente.getTenant().getId().equals(tenantId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado");
        }
        return cliente;
    }

    private Profesional validarProfesional(UUID id, UUID tenantId) {
        Profesional profesional = profesionalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado"));
        if (profesional.getTenant() == null || !profesional.getTenant().getId().equals(tenantId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado");
        }
        return profesional;
    }

    private Servicio validarServicio(UUID id, UUID tenantId) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        if (servicio.getTenant() == null || !servicio.getTenant().getId().equals(tenantId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado");
        }
        return servicio;
    }

    private Cita validarCita(UUID id) {
        return citaRepository.findByIdAndTenantId(id, tenantHelper.getTenantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada"));
    }

    private Cita.Canal parseCanal(String canal) {
        try {
            return Cita.Canal.valueOf(canal.trim().toUpperCase());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "canal debe ser ADMIN u ONLINE");
        }
    }

    private LocalDateTime calcularExpiraEn(UUID tenantId, LocalDateTime fechaHoraInicio) {
        PoliticaAntiNoShow politica = politica(tenantId);
        int horas = politica == null || politica.getHorasVencimientoPendiente() <= 0
                ? 24
                : politica.getHorasVencimientoPendiente();
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime limite = ahora.plusHours(horas);
        LocalDateTime antesDeLaCita = fechaHoraInicio.minusHours(1);
        LocalDateTime expira = limite.isBefore(antesDeLaCita) ? limite : antesDeLaCita;
        LocalDateTime minimo = ahora.plusMinutes(30);
        return expira.isBefore(minimo) ? minimo : expira;
    }

    private String limpiarTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim().replaceAll("\\s+", " ");
    }

    private CitaResponse toResponse(Cita cita) {
        return new CitaResponse(cita.getId(), cita.getCliente().getId(), cita.getCliente().getNombre(),
                cita.getCliente().getTelefono(), cita.getCliente().getPuntaje(),
                cita.getProfesional().getId(), cita.getProfesional().getNombre(), cita.getServicio().getId(),
                cita.getServicio().getNombre(),
                cita.getFechaHoraInicio(), cita.getFechaHoraFin(), cita.getEstado().name(), cita.getCanal().name(),
                cita.getMotivoCancelacion(), cita.getNombreAtendido(), cita.getExpiraEn(), cita.getConfirmadaEn(),
                cita.getRecordatorioAbiertoEn(), cita.getGrupoReservaId());
    }
}
