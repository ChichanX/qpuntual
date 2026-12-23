package com.qpuntual.backend.service;

import com.qpuntual.backend.dto.LogoNegocioRequest;
import com.qpuntual.backend.dto.LogoNegocioResponse;
import com.qpuntual.backend.entity.Tenant;
import com.qpuntual.backend.repository.TenantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class MiNegocioLogoService {

    private static final int MAX_LOGO_CHARS = 900_000;
    private static final String LOGO_PATTERN =
            "^data:image/(png|jpeg|webp);base64,[A-Za-z0-9+/=]+$";

    private final TenantRepository tenantRepository;
    private final TenantHelper tenantHelper;

    public MiNegocioLogoService(TenantRepository tenantRepository, TenantHelper tenantHelper) {
        this.tenantRepository = tenantRepository;
        this.tenantHelper = tenantHelper;
    }

    public LogoNegocioResponse obtener() {
        Tenant tenant = tenantHelper.getTenant();
        return new LogoNegocioResponse(tenant.getLogoUrl());
    }

    public LogoNegocioResponse actualizar(LogoNegocioRequest request) {
        if (request == null || request.logoUrl() == null || request.logoUrl().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Elige una imagen para el logo");
        }
        String logoUrl = request.logoUrl().trim();
        if (logoUrl.length() > MAX_LOGO_CHARS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El logo es demasiado pesado. Prueba con una imagen mas simple");
        }
        if (!logoUrl.matches(LOGO_PATTERN)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El logo debe ser una imagen PNG, JPG o WebP");
        }
        Tenant tenant = tenantHelper.getTenant();
        tenant.setLogoUrl(logoUrl);
        tenantRepository.save(tenant);
        return new LogoNegocioResponse(tenant.getLogoUrl());
    }

    public LogoNegocioResponse eliminar() {
        Tenant tenant = tenantHelper.getTenant();
        tenant.setLogoUrl(null);
        tenantRepository.save(tenant);
        return new LogoNegocioResponse(null);
    }
}
