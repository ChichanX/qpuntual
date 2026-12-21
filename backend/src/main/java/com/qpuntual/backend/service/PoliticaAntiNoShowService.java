package com.qpuntual.backend.service;

import com.qpuntual.backend.dto.PoliticaAntiNoShowRequest;
import com.qpuntual.backend.dto.PoliticaAntiNoShowResponse;
import com.qpuntual.backend.entity.PoliticaAntiNoShow;
import com.qpuntual.backend.repository.PoliticaAntiNoShowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PoliticaAntiNoShowService {

    private final PoliticaAntiNoShowRepository politicaRepository;
    private final TenantHelper tenantHelper;

    public PoliticaAntiNoShowService(PoliticaAntiNoShowRepository politicaRepository, TenantHelper tenantHelper) {
        this.politicaRepository = politicaRepository;
        this.tenantHelper = tenantHelper;
    }

    @Transactional
    public PoliticaAntiNoShow obtenerOCrear() {
        return politicaRepository.findByTenantId(tenantHelper.getTenantId())
                .orElseGet(() -> {
                    PoliticaAntiNoShow politica = new PoliticaAntiNoShow();
                    politica.setTenant(tenantHelper.getTenant());
                    politica.setPuntajeInicial(100);
                    politica.setBonificacionAsistencia(5);
                    politica.setPenalizacionNoShow(25);
                    politica.setPenalizacionCancelado(10);
                    politica.setUmbralConfiable(90);
                    politica.setUmbralAceptable(70);
                    politica.setUmbralRiesgo(50);
                    politica.setUmbralMuyRiesgoso(30);
                    politica.setMaxPendientesPorTelefono(4);
                    politica.setMaxActivasPorTelefono(6);
                    politica.setMaxCitasPorTelefonoDia(4);
                    politica.setHorasVencimientoPendiente(24);
                    return politicaRepository.save(politica);
                });
    }

    public PoliticaAntiNoShowResponse obtener() {
        PoliticaAntiNoShow politica = obtenerOCrear();
        return toResponse(politica);
    }

    @Transactional
    public PoliticaAntiNoShowResponse actualizar(PoliticaAntiNoShowRequest request) {
        if (!(request.umbralConfiable() > request.umbralAceptable()
                && request.umbralAceptable() > request.umbralRiesgo()
                && request.umbralRiesgo() > request.umbralMuyRiesgoso())) {
            throw new IllegalArgumentException(
                    "Los umbrales deben ser descendentes: Confiable > Aceptable > Riesgo > Muy Riesgoso");
        }
        PoliticaAntiNoShow politica = obtenerOCrear();
        politica.setPuntajeInicial(request.puntajeInicial());
        politica.setBonificacionAsistencia(request.bonificacionAsistencia());
        politica.setPenalizacionNoShow(request.penalizacionNoShow());
        politica.setPenalizacionCancelado(request.penalizacionCancelado());
        politica.setUmbralConfiable(request.umbralConfiable());
        politica.setUmbralAceptable(request.umbralAceptable());
        politica.setUmbralRiesgo(request.umbralRiesgo());
        politica.setUmbralMuyRiesgoso(request.umbralMuyRiesgoso());
        PoliticaAntiNoShow guardada = politicaRepository.save(politica);
        return toResponse(guardada);
    }

    private PoliticaAntiNoShowResponse toResponse(PoliticaAntiNoShow politica) {
        return new PoliticaAntiNoShowResponse(
                politica.getId(),
                politica.getPuntajeInicial(),
                politica.getBonificacionAsistencia(),
                politica.getPenalizacionNoShow(),
                politica.getPenalizacionCancelado(),
                politica.getUmbralConfiable(),
                politica.getUmbralAceptable(),
                politica.getUmbralRiesgo(),
                politica.getUmbralMuyRiesgoso());
    }
}
