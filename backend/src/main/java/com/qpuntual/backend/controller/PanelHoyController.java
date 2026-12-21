package com.qpuntual.backend.controller;

import com.qpuntual.backend.dto.PanelHoyResponse;
import com.qpuntual.backend.service.PanelHoyService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/panel-hoy")
@CrossOrigin(origins = "http://localhost:4200")
public class PanelHoyController {

    private final PanelHoyService panelHoyService;

    public PanelHoyController(PanelHoyService panelHoyService) {
        this.panelHoyService = panelHoyService;
    }

    @GetMapping
    public PanelHoyResponse obtener() {
        return panelHoyService.obtener();
    }
}
