package com.qpuntual.backend.service;

import com.qpuntual.backend.dto.*;
import com.qpuntual.backend.entity.HorarioProfesional;
import com.qpuntual.backend.entity.Profesional;
import com.qpuntual.backend.repository.HorarioProfesionalRepository;
import com.qpuntual.backend.repository.ProfesionalRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class HorarioService {

    private final HorarioProfesionalRepository horarioRepository;
    private final ProfesionalRepository profesionalRepository;
    private final TenantHelper tenantHelper;

    public HorarioService(HorarioProfesionalRepository horarioRepository, ProfesionalRepository profesionalRepository,
            TenantHelper tenantHelper) {
        this.horarioRepository = horarioRepository;
        this.profesionalRepository = profesionalRepository;
        this.tenantHelper = tenantHelper;
    }

    public HorarioProfesionalResponse obtener(UUID profesionalId) {
        Profesional profesional = validarProfesional(profesionalId);
        return toResponse(profesional.getId(), obtenerOCrearEntidades(profesional));
    }

    public HorarioProfesionalResponse actualizar(UUID profesionalId, ActualizarHorarioRequest request) {
        if (request == null || request.dias() == null || request.dias().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes enviar los dias del horario");
        }
        Profesional profesional = validarProfesional(profesionalId);
        obtenerOCrearEntidades(profesional);
        for (HorarioDiaRequest dia : request.dias()) {
            validarDia(dia);
            HorarioProfesional horario = horarioRepository
                    .findByProfesionalIdAndDiaSemanaAndTenantId(profesionalId, dia.diaSemana(),
                            tenantHelper.getTenantId())
                    .orElseThrow(
                            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dia de horario no encontrado"));
            horario.setActivo(dia.activo());
            if (dia.horaInicio() != null)
                horario.setHoraInicio(dia.horaInicio());
            if (dia.horaFin() != null)
                horario.setHoraFin(dia.horaFin());
            horario.setHoraInicioAlmuerzo(dia.horaInicioAlmuerzo());
            horario.setHoraFinAlmuerzo(dia.horaFinAlmuerzo());
            if (dia.intervaloMinutos() != null)
                horario.setIntervaloMinutos(dia.intervaloMinutos());
            horarioRepository.save(horario);
        }
        return toResponse(profesional.getId(), horarioRepository
                .findByProfesionalIdAndTenantIdOrderByDiaSemanaAsc(profesionalId, tenantHelper.getTenantId()));
    }

    public List<HorarioProfesional> obtenerOCrearEntidades(Profesional profesional) {
        UUID tenantId = profesional.getTenant().getId();
        List<HorarioProfesional> existentes = horarioRepository
                .findByProfesionalIdAndTenantIdOrderByDiaSemanaAsc(profesional.getId(), tenantId);
        if (existentes.size() == 7)
            return existentes;
        for (int dia = 1; dia <= 7; dia++) {
            int diaActual = dia;
            boolean existe = existentes.stream().anyMatch(h -> h.getDiaSemana() == diaActual);
            if (!existe)
                horarioRepository.save(crearDefault(profesional, dia));
        }
        return horarioRepository.findByProfesionalIdAndTenantIdOrderByDiaSemanaAsc(profesional.getId(), tenantId);
    }

    private HorarioProfesional crearDefault(Profesional profesional, int diaSemana) {
        HorarioProfesional horario = new HorarioProfesional();
        horario.setTenant(profesional.getTenant());
        horario.setProfesional(profesional);
        horario.setDiaSemana(diaSemana);
        horario.setIntervaloMinutos(30);
        if (diaSemana >= 1 && diaSemana <= 5) {
            horario.setActivo(true);
            horario.setHoraInicio(LocalTime.of(9, 0));
            horario.setHoraFin(LocalTime.of(18, 0));
            horario.setHoraInicioAlmuerzo(LocalTime.of(13, 0));
            horario.setHoraFinAlmuerzo(LocalTime.of(14, 0));
        } else if (diaSemana == 6) {
            horario.setActivo(true);
            horario.setHoraInicio(LocalTime.of(9, 0));
            horario.setHoraFin(LocalTime.of(13, 0));
        } else {
            horario.setActivo(false);
            horario.setHoraInicio(LocalTime.of(9, 0));
            horario.setHoraFin(LocalTime.of(18, 0));
        }
        return horario;
    }

    private Profesional validarProfesional(UUID profesionalId) {
        Profesional profesional = profesionalRepository.findById(profesionalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado"));
        if (profesional.getTenant() == null || !profesional.getTenant().getId().equals(tenantHelper.getTenantId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado");
        }
        return profesional;
    }

    private void validarDia(HorarioDiaRequest dia) {
        if (dia.diaSemana() < 1 || dia.diaSemana() > 7) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "diaSemana debe ser de 1 a 7");
        }
        if (dia.intervaloMinutos() != null && dia.intervaloMinutos() != 15 && dia.intervaloMinutos() != 30
                && dia.intervaloMinutos() != 60) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "intervaloMinutos debe ser 15, 30 o 60");
        }
        if (dia.activo()) {
            if (dia.horaInicio() == null || dia.horaFin() == null || !dia.horaInicio().isBefore(dia.horaFin())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "horaInicio debe ser menor que horaFin");
            }
        }
        boolean tieneInicioAlmuerzo = dia.horaInicioAlmuerzo() != null;
        boolean tieneFinAlmuerzo = dia.horaFinAlmuerzo() != null;
        if (tieneInicioAlmuerzo != tieneFinAlmuerzo) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Almuerzo necesita hora de inicio y fin, o ninguna");
        }
        if (tieneInicioAlmuerzo && !dia.horaInicioAlmuerzo().isBefore(dia.horaFinAlmuerzo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "horaInicioAlmuerzo debe ser menor que horaFinAlmuerzo");
        }
    }

    private HorarioProfesionalResponse toResponse(UUID profesionalId, List<HorarioProfesional> horarios) {
        List<HorarioDiaResponse> dias = horarios.stream()
                .map(h -> new HorarioDiaResponse(h.getDiaSemana(), h.isActivo(), h.getHoraInicio(), h.getHoraFin(),
                        h.getHoraInicioAlmuerzo(), h.getHoraFinAlmuerzo(), h.getIntervaloMinutos()))
                .toList();
        return new HorarioProfesionalResponse(profesionalId, dias);
    }
}