package com.qpuntual.backend.service;

import com.qpuntual.backend.dto.ServicioRequest;
import com.qpuntual.backend.entity.Servicio;
import com.qpuntual.backend.repository.ServicioRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioService {

    private final ServicioRepository repository;
    private final TenantHelper tenantHelper;

    public ServicioService(ServicioRepository repository, TenantHelper tenantHelper) {
        this.repository = repository;
        this.tenantHelper = tenantHelper;
    }

    public List<Servicio> listar() {
        return repository.findByTenantId(tenantHelper.getTenantId());
    }

    public Servicio crear(ServicioRequest req) {
        Servicio s = new Servicio();
        s.setTenant(tenantHelper.getTenant());
        s.setNombre(req.nombre());
        s.setDescripcion(req.descripcion());
        s.setDuracionMinutos(req.duracionMinutos());
        s.setPrecio(req.precio());
        s.setActivo(true);
        return repository.save(s);
    }

    public Servicio actualizar(UUID id, ServicioRequest req) {
        UUID tenantId = tenantHelper.getTenantId();
        Servicio s = repository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));
        s.setNombre(req.nombre());
        s.setDescripcion(req.descripcion());
        s.setDuracionMinutos(req.duracionMinutos());
        s.setPrecio(req.precio());
        return repository.save(s);
    }

    public void eliminar(UUID id) {
        UUID tenantId = tenantHelper.getTenantId();
        Servicio s = repository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));
        repository.delete(s);
    }
}