package com.qpuntual.backend.service;

import com.qpuntual.backend.dto.AuthResponse;
import com.qpuntual.backend.dto.LoginRequest;
import com.qpuntual.backend.dto.RegisterRequest;
import com.qpuntual.backend.entity.Rol;
import com.qpuntual.backend.entity.Tenant;
import com.qpuntual.backend.entity.Usuario;
import com.qpuntual.backend.repository.TenantRepository;
import com.qpuntual.backend.repository.UsuarioRepository;
import com.qpuntual.backend.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final TenantRepository tenantRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(TenantRepository tenantRepository, UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.tenantRepository = tenantRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (usuarioRepository.existsByEmail(req.email())) {
            throw new RuntimeException("El email ya esta registrado");
        }
        if (tenantRepository.existsBySlug(req.slug())) {
            throw new RuntimeException("El slug ya esta en uso, elige otro");
        }
        Tenant tenant = new Tenant();
        tenant.setNombreNegocio(req.nombreNegocio());
        tenant.setSlug(req.slug());
        tenant.setEmail(req.email());
        tenant.setTelefono(req.telefono());
        tenant.setActivo(true);
        tenant = tenantRepository.save(tenant);

        Usuario usuario = new Usuario();
        usuario.setTenant(tenant);
        usuario.setNombre(req.nombreAdmin());
        usuario.setEmail(req.email());
        usuario.setPasswordHash(passwordEncoder.encode(req.password()));
        usuario.setRol(Rol.ADMIN_NEGOCIO);
        usuario.setActivo(true);
        usuario = usuarioRepository.save(usuario);

        String token = jwtService.generarToken(usuario.getId(), tenant.getId(), usuario.getEmail(),
                usuario.getRol().name());
        return new AuthResponse(token, tenant.getId().toString(), usuario.getNombre(), usuario.getEmail(),
                usuario.getRol().name(), tenant.getNombreNegocio());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        Usuario usuario = usuarioRepository.findByEmail(req.email())
                .orElseThrow(() -> new RuntimeException("Email o password incorrectos"));
        if (!passwordEncoder.matches(req.password(), usuario.getPasswordHash())) {
            throw new RuntimeException("Email o password incorrectos");
        }
        String token = jwtService.generarToken(usuario.getId(), usuario.getTenant().getId(), usuario.getEmail(),
                usuario.getRol().name());
        return new AuthResponse(token, usuario.getTenant().getId().toString(), usuario.getNombre(), usuario.getEmail(),
                usuario.getRol().name(), usuario.getTenant().getNombreNegocio());
    }
}