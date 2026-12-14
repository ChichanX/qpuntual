package com.qpuntual.backend.service;

import com.qpuntual.backend.dto.ClienteRequest;
import com.qpuntual.backend.dto.ClienteResponse;
import com.qpuntual.backend.entity.Cliente;
import com.qpuntual.backend.entity.PoliticaAntiNoShow;
import com.qpuntual.backend.repository.ClienteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final TenantHelper tenantHelper;
    private final PoliticaAntiNoShowService politicaService;

    public ClienteService(ClienteRepository clienteRepository, TenantHelper tenantHelper,
            PoliticaAntiNoShowService politicaService) {
        this.clienteRepository = clienteRepository;
        this.tenantHelper = tenantHelper;
        this.politicaService = politicaService;
    }

    public List<ClienteResponse> listar() {
        UUID tenantId = tenantHelper.getTenantId();
        PoliticaAntiNoShow politica = politicaService.obtenerOCrear();
        return clienteRepository.findByTenantIdAndActivoTrueOrderByNombreAsc(tenantId)
                .stream()
                .map(cliente -> toResponse(cliente, politica))
                .toList();
    }

    public ClienteResponse obtenerPorId(UUID id) {
        Cliente cliente = buscarPorId(id);
        PoliticaAntiNoShow politica = politicaService.obtenerOCrear();
        return toResponse(cliente, politica);
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest request) {
        PoliticaAntiNoShow politica = politicaService.obtenerOCrear();
        Cliente cliente = new Cliente();
        cliente.setTenant(tenantHelper.getTenant());
        cliente.setNombre(request.nombre().trim());
        cliente.setTelefono(request.telefono().trim());
        cliente.setEmail(request.email() != null ? request.email().trim() : null);
        cliente.setNotas(request.notas());
        cliente.setActivo(true);
        cliente.setTotalCitas(0);
        cliente.setCitasCompletadas(0);
        cliente.setCitasNoShow(0);
        cliente.setCitasCanceladas(0);
        cliente.setPuntaje(politica.getPuntajeInicial());
        Cliente guardado = clienteRepository.save(cliente);
        return toResponse(guardado, politica);
    }

    @Transactional
    public ClienteResponse actualizar(UUID id, ClienteRequest request) {
        Cliente cliente = buscarPorId(id);
        cliente.setNombre(request.nombre().trim());
        cliente.setTelefono(request.telefono().trim());
        cliente.setEmail(request.email() != null ? request.email().trim() : null);
        cliente.setNotas(request.notas());
        Cliente guardado = clienteRepository.save(cliente);
        PoliticaAntiNoShow politica = politicaService.obtenerOCrear();
        return toResponse(guardado, politica);
    }

    @Transactional
    public void desactivar(UUID id) {
        Cliente cliente = buscarPorId(id);
        cliente.setActivo(false);
        clienteRepository.save(cliente);
    }

    @Transactional
    public ClienteResponse registrarEvento(UUID id, String tipo) {
        Cliente cliente = buscarPorId(id);
        PoliticaAntiNoShow politica = politicaService.obtenerOCrear();
        String tipoNormalizado = tipo.trim().toUpperCase();

        if ("ASISTIO".equals(tipoNormalizado)) {
            cliente.setTotalCitas(cliente.getTotalCitas() + 1);
            cliente.setCitasCompletadas(cliente.getCitasCompletadas() + 1);
            cliente.setPuntaje(Math.min(100, cliente.getPuntaje() + politica.getBonificacionAsistencia()));
        } else if ("NO_SHOW".equals(tipoNormalizado)) {
            cliente.setTotalCitas(cliente.getTotalCitas() + 1);
            cliente.setCitasNoShow(cliente.getCitasNoShow() + 1);
            cliente.setPuntaje(Math.max(0, cliente.getPuntaje() - politica.getPenalizacionNoShow()));
        } else if ("CANCELADO".equals(tipoNormalizado)) {
            cliente.setTotalCitas(cliente.getTotalCitas() + 1);
            cliente.setCitasCanceladas(cliente.getCitasCanceladas() + 1);
            cliente.setPuntaje(Math.max(0, cliente.getPuntaje() - politica.getPenalizacionCancelado()));
        } else {
            throw new IllegalArgumentException("Tipo no válido. Usa ASISTIO, NO_SHOW o CANCELADO");
        }

        Cliente guardado = clienteRepository.save(cliente);
        return toResponse(guardado, politica);
    }

    private Cliente buscarPorId(UUID id) {
        return clienteRepository.findByIdAndTenantId(id, tenantHelper.getTenantId())
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado"));
    }

    private ClienteResponse toResponse(Cliente cliente, PoliticaAntiNoShow politica) {
        String nivel = calcularNivel(cliente.getPuntaje(), politica);
        String accion = calcularAccionRecomendada(nivel);
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getTelefono(),
                cliente.getEmail(),
                cliente.getNotas(),
                cliente.isActivo(),
                cliente.getTotalCitas(),
                cliente.getCitasCompletadas(),
                cliente.getCitasNoShow(),
                cliente.getCitasCanceladas(),
                cliente.getPuntaje(),
                nivel,
                accion);
    }

    private String calcularNivel(int puntaje, PoliticaAntiNoShow politica) {
        if (puntaje >= politica.getUmbralConfiable()) {
            return "CONFIABLE";
        }
        if (puntaje >= politica.getUmbralAceptable()) {
            return "ACEPTABLE";
        }
        if (puntaje >= politica.getUmbralRiesgo()) {
            return "RIESGO";
        }
        if (puntaje >= politica.getUmbralMuyRiesgoso()) {
            return "MUY_RIESGOSO";
        }
        return "BLOQUEADO";
    }

    private String calcularAccionRecomendada(String nivel) {
        return switch (nivel) {
            case "CONFIABLE" -> "Reserva normal";
            case "ACEPTABLE" -> "Reserva normal + recordatorio extra";
            case "RIESGO" -> "Pedir anticipo / confirmación obligatoria";
            case "MUY_RIESGOSO" -> "Solo con anticipo completo";
            case "BLOQUEADO" -> "No permitir reserva online, solo por llamada";
            default -> "Reserva normal";
        };
    }
}