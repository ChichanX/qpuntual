package com.qpuntual.backend.service;

import com.qpuntual.backend.dto.ProfesionalRequest;
import com.qpuntual.backend.entity.Profesional;
import com.qpuntual.backend.repository.ProfesionalRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class ProfesionalService {

    private final ProfesionalRepository repository;
    private final TenantHelper tenantHelper;

    public ProfesionalService(ProfesionalRepository repository, TenantHelper tenantHelper) {
        this.repository = repository;
        this.tenantHelper = tenantHelper;
    }

    public List<Profesional> listar() {
        return repository.findByTenantId(tenantHelper.getTenantId());
    }

    public Profesional crear(ProfesionalRequest req) {
        Profesional p = new Profesional();
        p.setTenant(tenantHelper.getTenant());
        p.setNombre(req.nombre());
        p.setEspecialidad(req.especialidad());
        p.setTelefono(req.telefono());
        p.setFotoUrl(req.fotoUrl());
        p.setActivo(true);
        return repository.save(p);
    }

    public Profesional actualizar(UUID id, ProfesionalRequest req) {
        UUID tenantId = tenantHelper.getTenantId();
        Profesional p = repository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Profesional no encontrado"));
        p.setNombre(req.nombre());
        p.setEspecialidad(req.especialidad());
        p.setTelefono(req.telefono());
        p.setFotoUrl(req.fotoUrl());
        return repository.save(p);
    }

    public void eliminar(UUID id) {
        UUID tenantId = tenantHelper.getTenantId();
        Profesional p = repository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Profesional no encontrado"));
        repository.delete(p);
    }
}