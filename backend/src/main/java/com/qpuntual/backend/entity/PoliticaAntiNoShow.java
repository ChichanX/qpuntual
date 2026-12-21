package com.qpuntual.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.UUID;

@Entity
@Table(name = "politicas_anti_no_show", uniqueConstraints = @UniqueConstraint(columnNames = "tenant_id"))
public class PoliticaAntiNoShow {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false, unique = true)
    private Tenant tenant;

    @Column(name = "puntaje_inicial", nullable = false)
    private int puntajeInicial = 100;

    @Column(name = "bonificacion_asistencia", nullable = false)
    private int bonificacionAsistencia = 5;

    @Column(name = "penalizacion_no_show", nullable = false)
    private int penalizacionNoShow = 25;

    @Column(name = "penalizacion_cancelado", nullable = false)
    private int penalizacionCancelado = 10;

    @Column(name = "umbral_confiable", nullable = false)
    private int umbralConfiable = 90;

    @Column(name = "umbral_aceptable", nullable = false)
    private int umbralAceptable = 70;

    @Column(name = "umbral_riesgo", nullable = false)
    private int umbralRiesgo = 50;

    @Column(name = "umbral_muy_riesgoso", nullable = false)
    private int umbralMuyRiesgoso = 30;

    @Column(name = "horas_limite_cancelacion_cliente", nullable = false, columnDefinition = "integer default 12")
    private int horasLimiteCancelacionCliente = 12;

    @Column(name = "permite_cancelar_cliente", nullable = false, columnDefinition = "boolean default true")
    private boolean permiteCancelarCliente = true;

    @Column(name = "max_pendientes_por_telefono", nullable = false, columnDefinition = "integer default 4")
    private int maxPendientesPorTelefono = 4;

    @Column(name = "max_activas_por_telefono", nullable = false, columnDefinition = "integer default 6")
    private int maxActivasPorTelefono = 6;

    @Column(name = "max_citas_por_telefono_dia", nullable = false, columnDefinition = "integer default 4")
    private int maxCitasPorTelefonoDia = 4;

    @Column(name = "horas_vencimiento_pendiente", nullable = false, columnDefinition = "integer default 24")
    private int horasVencimientoPendiente = 24;

    @Column(name = "plantilla_recordatorio", columnDefinition = "TEXT")
    private String plantillaRecordatorio;

    @Column(name = "plantilla_confirmacion", columnDefinition = "TEXT")
    private String plantillaConfirmacion;

    public PoliticaAntiNoShow() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public void setTenant(Tenant tenant) {
        this.tenant = tenant;
    }

    public int getPuntajeInicial() {
        return puntajeInicial;
    }

    public void setPuntajeInicial(int puntajeInicial) {
        this.puntajeInicial = puntajeInicial;
    }

    public int getBonificacionAsistencia() {
        return bonificacionAsistencia;
    }

    public void setBonificacionAsistencia(int bonificacionAsistencia) {
        this.bonificacionAsistencia = bonificacionAsistencia;
    }

    public int getPenalizacionNoShow() {
        return penalizacionNoShow;
    }

    public void setPenalizacionNoShow(int penalizacionNoShow) {
        this.penalizacionNoShow = penalizacionNoShow;
    }

    public int getPenalizacionCancelado() {
        return penalizacionCancelado;
    }

    public void setPenalizacionCancelado(int penalizacionCancelado) {
        this.penalizacionCancelado = penalizacionCancelado;
    }

    public int getUmbralConfiable() {
        return umbralConfiable;
    }

    public void setUmbralConfiable(int umbralConfiable) {
        this.umbralConfiable = umbralConfiable;
    }

    public int getUmbralAceptable() {
        return umbralAceptable;
    }

    public void setUmbralAceptable(int umbralAceptable) {
        this.umbralAceptable = umbralAceptable;
    }

    public int getUmbralRiesgo() {
        return umbralRiesgo;
    }

    public void setUmbralRiesgo(int umbralRiesgo) {
        this.umbralRiesgo = umbralRiesgo;
    }

    public int getUmbralMuyRiesgoso() {
        return umbralMuyRiesgoso;
    }

    public void setUmbralMuyRiesgoso(int umbralMuyRiesgoso) {
        this.umbralMuyRiesgoso = umbralMuyRiesgoso;
    }

    public int getHorasLimiteCancelacionCliente() {
        return horasLimiteCancelacionCliente;
    }

    public void setHorasLimiteCancelacionCliente(int horasLimiteCancelacionCliente) {
        this.horasLimiteCancelacionCliente = horasLimiteCancelacionCliente;
    }

    public boolean isPermiteCancelarCliente() {
        return permiteCancelarCliente;
    }

    public void setPermiteCancelarCliente(boolean permiteCancelarCliente) {
        this.permiteCancelarCliente = permiteCancelarCliente;
    }

    public int getMaxPendientesPorTelefono() { return maxPendientesPorTelefono; }
    public void setMaxPendientesPorTelefono(int maxPendientesPorTelefono) { this.maxPendientesPorTelefono = maxPendientesPorTelefono; }
    public int getMaxActivasPorTelefono() { return maxActivasPorTelefono; }
    public void setMaxActivasPorTelefono(int maxActivasPorTelefono) { this.maxActivasPorTelefono = maxActivasPorTelefono; }
    public int getMaxCitasPorTelefonoDia() { return maxCitasPorTelefonoDia; }
    public void setMaxCitasPorTelefonoDia(int maxCitasPorTelefonoDia) { this.maxCitasPorTelefonoDia = maxCitasPorTelefonoDia; }
    public int getHorasVencimientoPendiente() { return horasVencimientoPendiente; }
    public void setHorasVencimientoPendiente(int horasVencimientoPendiente) { this.horasVencimientoPendiente = horasVencimientoPendiente; }
    public String getPlantillaRecordatorio() { return plantillaRecordatorio; }
    public void setPlantillaRecordatorio(String plantillaRecordatorio) { this.plantillaRecordatorio = plantillaRecordatorio; }
    public String getPlantillaConfirmacion() { return plantillaConfirmacion; }
    public void setPlantillaConfirmacion(String plantillaConfirmacion) { this.plantillaConfirmacion = plantillaConfirmacion; }
}
