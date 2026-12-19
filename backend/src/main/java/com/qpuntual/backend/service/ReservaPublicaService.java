package com.qpuntual.backend.service;

import com.qpuntual.backend.dto.*;
import com.qpuntual.backend.entity.*;
import com.qpuntual.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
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
                new NegocioPublicoResponse(tenant.getNombreNegocio(), tenant.getSlug(), tenant.getTelefono()),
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

    public ReservaPublicaCreadaResponse crear(String slug, ReservaPublicaRequest request) {
        Tenant tenant = tenantPorSlug(slug);
        if (request == null || request.servicioId() == null || request.profesionalId() == null
                || request.fechaHoraInicio() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "servicioId, profesionalId y fechaHoraInicio son obligatorios");
        }
        String nombre = request.clienteNombre() == null ? ""
                : request.clienteNombre().trim().replaceAll("\\s+", " ");
        if (nombre.length() < 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escribe tu nombre");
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
        validarServicioPublico(tenant, request.servicioId());
        Cliente cliente = resolverCliente(tenant, nombre, telefono);
        validarMaximoCitasFuturas(tenant, cliente);
        CitaResponse cita = citaService.crear(tenant, new CitaRequest(cliente.getId(), request.profesionalId(),
                request.servicioId(), request.fechaHoraInicio(), "ONLINE"));
        return new ReservaPublicaCreadaResponse(cita.id(), cita.estado(), tenant.getNombreNegocio(),
                cita.servicioNombre(), cita.profesionalNombre(), cita.fechaHoraInicio(), cita.fechaHoraFin(),
                nombre);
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
        List<Cliente> coincidencias = clienteRepository.findByTenantId(tenant.getId()).stream()
                .filter(c -> normalizarSeguro(c.getTelefono()).equals(telefono))
                .toList();
        Cliente cliente = coincidencias.stream().filter(Cliente::isActivo).findFirst()
                .orElse(coincidencias.isEmpty() ? null : coincidencias.get(0));
        PoliticaAntiNoShow politica = politicaRepository.findByTenantId(tenant.getId()).orElse(null);
        if (cliente == null) {
            cliente = new Cliente();
            cliente.setTenant(tenant);
            cliente.setNombre(nombre);
            cliente.setTelefono(telefono);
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
        cliente.setActivo(true);
        return clienteRepository.save(cliente);
    }

    private void validarMaximoCitasFuturas(Tenant tenant, Cliente cliente) {
        LocalDateTime ahora = LocalDateTime.now();
        long futuras = citaRepository.findByTenantIdOrderByFechaHoraInicioAsc(tenant.getId()).stream()
                .filter(c -> c.getCliente() != null && c.getCliente().getId().equals(cliente.getId()))
                .filter(c -> c.getEstado() == Cita.Estado.PENDIENTE || c.getEstado() == Cita.Estado.CONFIRMADA)
                .filter(c -> c.getFechaHoraInicio().isAfter(ahora))
                .count();
        if (futuras >= 3) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya tienes citas pendientes. Llama al negocio para reservar otra");
        }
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