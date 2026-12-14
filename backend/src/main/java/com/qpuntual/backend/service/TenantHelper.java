package com.qpuntual.backend.service;

import com.qpuntual.backend.entity.Tenant;
import com.qpuntual.backend.entity.Usuario;
import com.qpuntual.backend.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class TenantHelper {

    private final UsuarioRepository usuarioRepository;

    public TenantHelper(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Tenant getTenant() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return usuario.getTenant();
    }

    public UUID getTenantId() {
        return getTenant().getId();
    }
}