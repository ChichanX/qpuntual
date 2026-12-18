package com.qpuntual.backend.service;

import com.qpuntual.backend.dto.BloqueoRequest;
import com.qpuntual.backend.dto.BloqueoResponse;
import com.qpuntual.backend.entity.Bloqueo;
import com.qpuntual.backend.entity.Profesional;
import com.qpuntual.backend.repository.BloqueoRepository;
import com.qpuntual.backend.repository.ProfesionalRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class BloqueoService {

    private final BloqueoRepository bloqueoRepository;
    private final ProfesionalRepository profesionalRepository;
    private final TenantHelper tenantHelper;

    public BloqueoService(BloqueoRepository bloqueoRepository, ProfesionalRepository profesionalRepository,
            TenantHelper tenantHelper) {
        this.bloqueoRepository = bloqueoRepository;
        this.profesionalRepository = profesionalRepository;
        this.tenantHelper = tenantHelper;
    }

    public BloqueoResponse crear(BloqueoRequest request) {
        if (request == null || request.tipo() == null || request.fechaInicio() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tipo y fechaInicio son obligatorios");
        }
        Bloqueo.Tipo tipo = parseTipo(request.tipo());
        Bloqueo.Motivo motivo = request.motivo() == null ? Bloqueo.Motivo.OTRO : parseMotivo(request.motivo());
        if (request.fechaFin() != null && request.fechaFin().isBefore(request.fechaInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fechaFin no puede ser menor que fechaInicio");
        }
        boolean tieneHoraInicio = request.horaInicio() != null;
        boolean tieneHoraFin = request.horaFin() != null;
        if (tieneHoraInicio != tieneHoraFin) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Bloqueo parcial necesita horaInicio y horaFin, o ninguna para todo el dia");
        }
        if (tieneHoraInicio && !request.horaInicio().isBefore(request.horaFin())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "horaInicio debe ser menor que horaFin");
        }
        Bloqueo bloqueo = new Bloqueo();
        bloqueo.setTenant(tenantHelper.getTenant());
        bloqueo.setTipo(tipo);
        if (tipo == Bloqueo.Tipo.PROFESIONAL) {
            if (request.profesionalId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "profesionalId es obligatorio para bloqueo PROFESIONAL");
            }
            bloqueo.setProfesional(validarProfesional(request.profesionalId()));
        }
        bloqueo.setFechaInicio(request.fechaInicio());
        bloqueo.setFechaFin(request.fechaFin() == null ? request.fechaInicio() : request.fechaFin());
        bloqueo.setHoraInicio(request.horaInicio());
        bloqueo.setHoraFin(request.horaFin());
        bloqueo.setMotivo(motivo);
        bloqueo.setNotas(request.notas());
        return toResponse(bloqueoRepository.save(bloqueo));
    }

    public List<BloqueoResponse> listar() {
        return bloqueoRepository.findByTenantIdOrderByFechaInicioAsc(tenantHelper.getTenantId())
                .stream().map(this::toResponse).toList();
    }

    public void eliminar(UUID id) {
        Bloqueo bloqueo = bloqueoRepository.findByIdAndTenantId(id, tenantHelper.getTenantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bloqueo no encontrado"));
        bloqueoRepository.delete(bloqueo);
    }

    private Profesional validarProfesional(UUID profesionalId) {
        Profesional profesional = profesionalRepository.findById(profesionalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado"));
        if (profesional.getTenant() == null || !profesional.getTenant().getId().equals(tenantHelper.getTenantId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado");
        }
        return profesional;
    }

    private Bloqueo.Tipo parseTipo(String tipo) {
        try {
            return Bloqueo.Tipo.valueOf(tipo.trim().toUpperCase());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tipo debe ser PROFESIONAL o TENANT");
        }
    }

    private Bloqueo.Motivo parseMotivo(String motivo) {
        try {
            return Bloqueo.Motivo.valueOf(motivo.trim().toUpperCase());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "motivo no valido");
        }
    }

    private BloqueoResponse toResponse(Bloqueo bloqueo) {
        UUID profesionalId = bloqueo.getProfesional() == null ? null : bloqueo.getProfesional().getId();
        String profesionalNombre = bloqueo.getProfesional() == null ? null : bloqueo.getProfesional().getNombre();
        return new BloqueoResponse(bloqueo.getId(), bloqueo.getTipo().name(), profesionalId, profesionalNombre,
                bloqueo.getFechaInicio(), bloqueo.getFechaFin(), bloqueo.getHoraInicio(), bloqueo.getHoraFin(),
                bloqueo.getMotivo().name(), bloqueo.getNotas());
    }
}