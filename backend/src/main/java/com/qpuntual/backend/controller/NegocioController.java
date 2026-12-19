package com.qpuntual.backend.controller;

import com.qpuntual.backend.dto.MiNegocioResponse;
import com.qpuntual.backend.entity.Tenant;
import com.qpuntual.backend.service.TenantHelper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mi-negocio")
public class NegocioController {

    private final TenantHelper tenantHelper;

    public NegocioController(TenantHelper tenantHelper) {
        this.tenantHelper = tenantHelper;
    }

    @GetMapping
    public MiNegocioResponse miNegocio() {
        Tenant tenant = tenantHelper.getTenant();
        return new MiNegocioResponse(tenant.getNombreNegocio(), tenant.getSlug(), tenant.getTelefono());
    }
}