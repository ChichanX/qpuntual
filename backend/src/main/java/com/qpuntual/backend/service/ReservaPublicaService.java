package com.qpuntual.backend.service;

import com.qpuntual.backend.dto.*;
import com.qpuntual.backend.entity.*;
import com.qpuntual.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.text.Normalizer;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ReservaPublicaService {

    private final TenantRepository tenantRepository;
    private final ServicioRepository servicioRepository;
    private final ProfesionalRepository profesionalRepository;
    private final ClienteRepository clienteRepository;
    private final CitaRepository citaRepository;
    private final PoliticaAntiNoShowRepository politicaRepository;
    private final CitaService citaService;

    public ReservaPublicaService(TenantRepository tenantRepository, ServicioRepository servicioRepository,
            ProfesionalRepository profesionalRepository, ClienteRepository clienteRepository,
            CitaRepository citaRepository, PoliticaAntiNoShowRepository politicaRepository,
            CitaService citaService) {
        this.tenantRepository = tenantRepository;
        this.servicioRepository = servicioRepository;
        this.profesionalRepository = profesionalRepository;
        this.clienteRepository = clienteRepository;
        this.citaRepository = citaRepository;
        this.politicaRepository = politicaRepository;
        this.citaService = citaService;
    }

    public ReservaPublicaResponse obtener(String slug) {
        Tenant tenant = tenantPorSlug(slug);
        List<ServicioPublicoResponse> servicios = servicioRepository.findByTenantId(tenant.getId()).stream()
                .filter(s -> Boolean.TRUE.equals(s.getActivo()))
                .sorted(Comparator.comparing(Servicio::getNombre, String.CASE_INSENSITIVE_ORDER))
                .map(s -> new ServicioPublicoResponse(s.getId(), s.getNombre(), s.getDescripcion(),
                        s.getDuracionMinutos() == null ? 0 : s.getDuracionMinutos(), s.getPrecio()))
                .toList();
        List<ProfesionalPublicoResponse> profesionales = profesionalRepository.findByTenantId(tenant.getId()).stream()
                .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                .sorted(Comparator.comparing(Profesional::getNombre, String.CASE_INSENSITIVE_ORDER))
                .map(p -> new ProfesionalPublicoResponse(p.getId(), p.getNombre(), p.getEspecialidad(),
                        p.getFotoUrl()))
                .toList();
        return new ReservaPublicaResponse(
                new NegocioPublicoResponse(tenant.getNombreNegocio(), tenant.getSlug(), tenant.getTelefono(),
                        tenant.getLogoUrl()),
                servicios, profesionales);
    }

    public DisponibilidadResponse disponibilidad(String slug, UUID profesionalId, UUID servicioId, LocalDate fecha) {
        Tenant tenant = tenantPorSlug(slug);
        if (fecha == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha es obligatoria");
        }
        if (fecha.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha ya paso");
        }
        if (fecha.isAfter(LocalDate.now().plusDays(60))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Solo puedes reservar hasta 60 dias adelante");
        }
        validarProfesionalPublico(tenant, profesionalId);
        validarServicioPublico(tenant, servicioId);
        DisponibilidadResponse respuesta = citaService.disponibilidad(tenant, profesionalId, servicioId, fecha);
        LocalDateTime minimo = LocalDateTime.now().plusMinutes(60);
        List<SlotDisponibleResponse> slots = respuesta.slots().stream()
                .filter(slot -> !slot.fechaHoraInicio().isBefore(minimo))
                .toList();
        return new DisponibilidadResponse(respuesta.profesionalId(), respuesta.servicioId(), respuesta.fecha(),
                slots);
    }

    public ReservaPublicaCreadaResponse crear(String slug, ReservaPublicaRequest request, String ipHash) {
        Tenant tenant = tenantPorSlug(slug);
        if (request == null || request.servicioId() == null || request.profesionalId() == null
                || request.fechaHoraInicio() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "servicioId, profesionalId y fechaHoraInicio son obligatorios");
        }
        String claveIdempotencia = limpiarTexto(request.claveIdempotencia());
        if (claveIdempotencia != null) {
            var existente = citaRepository.findByTenantIdAndClaveIdempotencia(tenant.getId(), claveIdempotencia);
            if (existente.isPresent()) {
                return toCreadaResponse(existente.get());
            }
        }
        String nombre = request.clienteNombre() == null ? ""
                : request.clienteNombre().trim().replaceAll("\\s+", " ");
        if (nombre.length() < 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escribe tu nombre");
        }
        String nombreAtendido = limpiarTexto(request.nombreAtendido());
        if (nombreAtendido != null && nombreAtendido.length() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escribe para quien es la cita");
        }
        String telefono = normalizarTelefono(request.clienteTelefono());
        LocalDateTime ahora = LocalDateTime.now();
        if (request.fechaHoraInicio().isBefore(ahora.plusMinutes(60))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Reserva con al menos 1 hora de anticipacion o llama al negocio");
        }
        if (request.fechaHoraInicio().isAfter(ahora.plusDays(60))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Solo puedes reservar hasta 60 dias adelante");
        }
        validarProfesionalPublico(tenant, request.profesionalId());
        Servicio servicio = validarServicioPublico(tenant, request.servicioId());
        citaService.expirarPendientesVencidas(tenant.getId());
        Cliente cliente = resolverCliente(tenant, nombre, telefono);
        validarLimites(tenant, cliente, nombre, nombreAtendido, request.fechaHoraInicio(),
                request.fechaHoraInicio().plusMinutes(servicio.getDuracionMinutos()), ipHash);
        UUID grupoReservaId = request.grupoReservaId() == null ? UUID.randomUUID() : request.grupoReservaId();
        CitaResponse cita = citaService.crear(tenant, new CitaRequest(cliente.getId(), request.profesionalId(),
                request.servicioId(), request.fechaHoraInicio(), "ONLINE", nombreAtendido,
                claveIdempotencia == null ? UUID.randomUUID().toString() : claveIdempotencia,
                grupoReservaId, ipHash));
        Cita guardada = citaRepository.findById(cita.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "No se pudo crear la reserva"));
        return toCreadaResponse(guardada);
    }

    public ReservaPublicaEstadoResponse obtenerEstado(String tokenPublico) {
        Cita cita = citaPorToken(tokenPublico);
        return toEstadoResponse(cita);
    }

    public ReservaPublicaEstadoResponse cancelarPorToken(String tokenPublico) {
        return toEstadoResponse(citaService.cancelarPorTokenPublico(tokenPublico));
    }

    private Tenant tenantPorSlug(String slug) {
        if (slug == null || slug.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Negocio no encontrado");
        }
        Tenant tenant = tenantRepository.findBySlug(slug.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Negocio no encontrado"));
        if (!Boolean.TRUE.equals(tenant.getActivo())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Negocio no encontrado");
        }
        return tenant;
    }

    private Servicio validarServicioPublico(Tenant tenant, UUID servicioId) {
        if (servicioId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Elige un servicio");
        }
        Servicio servicio = servicioRepository.findByIdAndTenantId(servicioId, tenant.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        if (!Boolean.TRUE.equals(servicio.getActivo())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado");
        }
        return servicio;
    }

    private Profesional validarProfesionalPublico(Tenant tenant, UUID profesionalId) {
        if (profesionalId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Elige un profesional");
        }
        Profesional profesional = profesionalRepository.findByIdAndTenantId(profesionalId, tenant.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado"));
        if (!Boolean.TRUE.equals(profesional.getActivo())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado");
        }
        return profesional;
    }

    private Cliente resolverCliente(Tenant tenant, String nombre, String telefono) {
        Cliente cliente = clienteRepository
                .findFirstByTenantIdAndTelefonoNormalizadoAndActivoTrue(tenant.getId(), telefono)
                .orElseGet(() -> clienteRepository
                        .findFirstByTenantIdAndTelefonoNormalizado(tenant.getId(), telefono).orElse(null));
        if (cliente == null) {
            List<Cliente> coincidencias = clienteRepository.findByTenantId(tenant.getId()).stream()
                    .filter(c -> normalizarSeguro(c.getTelefono()).equals(telefono))
                    .toList();
            cliente = coincidencias.stream().filter(Cliente::isActivo).findFirst()
                    .orElse(coincidencias.isEmpty() ? null : coincidencias.get(0));
        }
        PoliticaAntiNoShow politica = politicaRepository.findByTenantId(tenant.getId()).orElse(null);
        if (cliente == null) {
            cliente = new Cliente();
            cliente.setTenant(tenant);
            cliente.setNombre(nombre);
            cliente.setTelefono(telefono);
            cliente.setTelefonoNormalizado(telefono);
            cliente.setEmail(null);
            cliente.setNotas(null);
            cliente.setActivo(true);
            cliente.setPuntaje(politica == null ? 100 : politica.getPuntajeInicial());
            return clienteRepository.save(cliente);
        }
        int umbralBloqueado = politica == null ? 30 : politica.getUmbralMuyRiesgoso();
        if (cliente.getPuntaje() < umbralBloqueado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Para reservar, llama o escribe al negocio");
        }
        cliente.setNombre(nombre);
        cliente.setTelefono(telefono);
        cliente.setTelefonoNormalizado(telefono);
        cliente.setActivo(true);
        return clienteRepository.save(cliente);
    }

    private void validarLimites(Tenant tenant, Cliente cliente, String nombre, String nombreAtendido,
            LocalDateTime inicio, LocalDateTime fin, String ipHash) {
        PoliticaAntiNoShow politica = politicaRepository.findByTenantId(tenant.getId()).orElse(null);
        int maxPendientes = politica == null || politica.getMaxPendientesPorTelefono() <= 0
                ? 4 : politica.getMaxPendientesPorTelefono();
        int maxActivas = politica == null || politica.getMaxActivasPorTelefono() <= 0
                ? 6 : politica.getMaxActivasPorTelefono();
        int maxPorDia = politica == null || politica.getMaxCitasPorTelefonoDia() <= 0
                ? 4 : politica.getMaxCitasPorTelefonoDia();
        LocalDateTime ahora = LocalDateTime.now();
        List<Cita> citasCliente = citaRepository
                .findByTenantIdAndClienteIdOrderByFechaHoraInicioAsc(tenant.getId(), cliente.getId());
        List<Cita> activasFuturas = citasCliente.stream()
                .filter(c -> c.getEstado() == Cita.Estado.PENDIENTE || c.getEstado() == Cita.Estado.CONFIRMADA)
                .filter(c -> c.getFechaHoraInicio().isAfter(ahora))
                .toList();
        long pendientes = activasFuturas.stream()
                .filter(c -> c.getEstado() == Cita.Estado.PENDIENTE).count();
        if (pendientes >= maxPendientes) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya tienes " + maxPendientes + " reservas esperando confirmacion. "
                            + "Espera que el negocio confirme o llamalo si necesitas mas");
        }
        if (activasFuturas.size() >= maxActivas) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya tienes varias citas activas. Llama al negocio para reservar otra");
        }
        long mismoDia = activasFuturas.stream()
                .filter(c -> c.getFechaHoraInicio().toLocalDate().equals(inicio.toLocalDate()))
                .count();
        if (mismoDia >= maxPorDia) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya tienes " + maxPorDia + " citas ese dia. Llama al negocio si necesitas otra");
        }
        String atendidoNuevo = normalizarNombre(nombreAtendido == null ? nombre : nombreAtendido);
        boolean duplicada = activasFuturas.stream()
                .filter(c -> inicio.isBefore(c.getFechaHoraFin()) && fin.isAfter(c.getFechaHoraInicio()))
                .anyMatch(c -> normalizarNombre(
                        c.getNombreAtendido() == null ? c.getCliente().getNombre() : c.getNombreAtendido())
                        .equals(atendidoNuevo));
        if (duplicada) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Este numero ya tiene una cita a esa hora. Revisa tu link de reserva o llama al negocio");
        }
        long creadasUltimaHora = citaRepository.countByTenantIdAndClienteIdAndCanalAndCreatedAtAfter(
                tenant.getId(), cliente.getId(), Cita.Canal.ONLINE, ahora.minusHours(1));
        long creadasUltimoDia = citaRepository.countByTenantIdAndClienteIdAndCanalAndCreatedAtAfter(
                tenant.getId(), cliente.getId(), Cita.Canal.ONLINE, ahora.minusDays(1));
        if (creadasUltimaHora >= 6 || creadasUltimoDia >= 10) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Hiciste varias reservas seguidas. Espera un momento o llama al negocio");
        }
        if (ipHash != null && !ipHash.isBlank()) {
            long creadasIp = citaRepository.countByTenantIdAndIpHashAndCreatedAtAfter(
                    tenant.getId(), ipHash, ahora.minusHours(1));
            if (creadasIp >= 20) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                        "Hay demasiadas reservas desde esta conexion. Llama al negocio para reservar");
            }
        }
    }

    private Cita citaPorToken(String tokenPublico) {
        Cita cita = citaRepository.findByTokenPublico(tokenPublico == null ? "" : tokenPublico.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
        citaService.expirarPendientesVencidas(cita.getTenant().getId());
        return citaRepository.findById(cita.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
    }

    private ReservaPublicaCreadaResponse toCreadaResponse(Cita cita) {
        return new ReservaPublicaCreadaResponse(cita.getId(), cita.getEstado().name(),
                cita.getTenant().getNombreNegocio(), cita.getTenant().getTelefono(),
                cita.getServicio().getNombre(), cita.getProfesional().getNombre(),
                cita.getFechaHoraInicio(), cita.getFechaHoraFin(), cita.getCliente().getNombre(),
                cita.getNombreAtendido(), cita.getTokenPublico(), cita.getExpiraEn(), cita.getGrupoReservaId());
    }

    private ReservaPublicaEstadoResponse toEstadoResponse(Cita cita) {
        PoliticaAntiNoShow politica = politicaRepository.findByTenantId(cita.getTenant().getId()).orElse(null);
        boolean permite = politica == null || politica.isPermiteCancelarCliente();
        int horasLimite = politica == null ? 12 : politica.getHorasLimiteCancelacionCliente();
        boolean activa = cita.getEstado() == Cita.Estado.PENDIENTE
                || cita.getEstado() == Cita.Estado.CONFIRMADA;
        boolean puedeCancelar = activa && permite
                && Duration.between(LocalDateTime.now(), cita.getFechaHoraInicio())
                        .compareTo(Duration.ofHours(horasLimite)) > 0;
        return new ReservaPublicaEstadoResponse(cita.getId(), cita.getEstado().name(),
                cita.getTenant().getNombreNegocio(), cita.getTenant().getTelefono(),
                cita.getServicio().getNombre(), cita.getProfesional().getNombre(),
                cita.getFechaHoraInicio(), cita.getFechaHoraFin(), cita.getCliente().getNombre(),
                cita.getNombreAtendido(), cita.getExpiraEn(), puedeCancelar,
                cita.getTenant().getSlug(), cita.getCliente().getTelefono(),
                cita.getTenant().getLogoUrl());
    }

    private String limpiarTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim().replaceAll("\\s+", " ");
    }

    private String normalizarNombre(String nombre) {
        if (nombre == null) {
            return "";
        }
        String sinAcentos = Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.trim().toLowerCase().replaceAll("\\s+", " ");
    }

    private String normalizarTelefono(String telefono) {
        if (telefono == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Escribe un telefono valido, ejemplo 0991234567");
        }
        String digitos = telefono.replaceAll("\\D", "");
        if (digitos.startsWith("593") && digitos.length() == 12) {
            digitos = "0" + digitos.substring(3);
        } else if (digitos.length() == 9 && digitos.startsWith("9")) {
            digitos = "0" + digitos;
        }
        if (digitos.length() != 10 || !digitos.startsWith("09")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Escribe un telefono valido, ejemplo 0991234567");
        }
        return digitos;
    }

    private String normalizarSeguro(String telefono) {
        try {
            return normalizarTelefono(telefono);
        } catch (Exception e) {
            return "";
        }
    }
}
