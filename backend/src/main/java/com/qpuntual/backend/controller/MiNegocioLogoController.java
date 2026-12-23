package com.qpuntual.backend.controller;

import com.qpuntual.backend.dto.LogoNegocioRequest;
import com.qpuntual.backend.dto.LogoNegocioResponse;
import com.qpuntual.backend.service.MiNegocioLogoService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mi-negocio/logo")
public class MiNegocioLogoController {

    private final MiNegocioLogoService logoService;

    public MiNegocioLogoController(MiNegocioLogoService logoService) {
        this.logoService = logoService;
    }

    @GetMapping
    public LogoNegocioResponse obtener() {
        return logoService.obtener();
    }

    @PutMapping
    public LogoNegocioResponse actualizar(@RequestBody LogoNegocioRequest request) {
        return logoService.actualizar(request);
    }

    @DeleteMapping
    public LogoNegocioResponse eliminar() {
        return logoService.eliminar();
    }
}
