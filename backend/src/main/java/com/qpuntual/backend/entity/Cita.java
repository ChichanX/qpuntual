package com.qpuntual.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "citas", uniqueConstraints = {
        @UniqueConstraint(columnNames = "token_publico"),
        @UniqueConstraint(columnNames = { "tenant_id", "clave_idempotencia" })
})
public class Cita {

    public enum Estado {
        PENDIENTE, CONFIRMADA, COMPLETADA, NO_SHOW, CANCELADA_POR_CLIENTE, CANCELADA_POR_NEGOCIO, EXPIRADA
    }

    public enum Canal {
        ADMIN, ONLINE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profesional_id", nullable = false)
    private Profesional profesional;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    @Column(name = "fecha_hora_inicio", nullable = false)
    private LocalDateTime fechaHoraInicio;

    @Column(name = "fecha_hora_fin", nullable = false)
    private LocalDateTime fechaHoraFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Canal canal;

    @Column(name = "motivo_cancelacion", columnDefinition = "TEXT")
    private String motivoCancelacion;

    @Column(name = "nombre_atendido")
    private String nombreAtendido;

    @Column(name = "token_publico", length = 64)
    private String tokenPublico;

    @Column(name = "expira_en")
    private LocalDateTime expiraEn;

    @Column(name = "confirmada_en")
    private LocalDateTime confirmadaEn;

    @Column(name = "recordatorio_abierto_en")
    private LocalDateTime recordatorioAbiertoEn;

    @Column(name = "clave_idempotencia", length = 80)
    private String claveIdempotencia;

    @Column(name = "grupo_reserva_id")
    private UUID grupoReservaId;

    @Column(name = "ip_hash", length = 64)
    private String ipHash;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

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

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Profesional getProfesional() {
        return profesional;
    }

    public void setProfesional(Profesional profesional) {
        this.profesional = profesional;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public void setServicio(Servicio servicio) {
        this.servicio = servicio;
    }

    public LocalDateTime getFechaHoraInicio() {
        return fechaHoraInicio;
    }

    public void setFechaHoraInicio(LocalDateTime fechaHoraInicio) {
        this.fechaHoraInicio = fechaHoraInicio;
    }

    public LocalDateTime getFechaHoraFin() {
        return fechaHoraFin;
    }

    public void setFechaHoraFin(LocalDateTime fechaHoraFin) {
        this.fechaHoraFin = fechaHoraFin;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public Canal getCanal() {
        return canal;
    }

    public void setCanal(Canal canal) {
        this.canal = canal;
    }

    public String getMotivoCancelacion() {
        return motivoCancelacion;
    }

    public void setMotivoCancelacion(String motivoCancelacion) {
        this.motivoCancelacion = motivoCancelacion;
    }

    public String getNombreAtendido() { return nombreAtendido; }
    public void setNombreAtendido(String nombreAtendido) { this.nombreAtendido = nombreAtendido; }
    public String getTokenPublico() { return tokenPublico; }
    public void setTokenPublico(String tokenPublico) { this.tokenPublico = tokenPublico; }
    public LocalDateTime getExpiraEn() { return expiraEn; }
    public void setExpiraEn(LocalDateTime expiraEn) { this.expiraEn = expiraEn; }
    public LocalDateTime getConfirmadaEn() { return confirmadaEn; }
    public void setConfirmadaEn(LocalDateTime confirmadaEn) { this.confirmadaEn = confirmadaEn; }
    public LocalDateTime getRecordatorioAbiertoEn() { return recordatorioAbiertoEn; }
    public void setRecordatorioAbiertoEn(LocalDateTime recordatorioAbiertoEn) { this.recordatorioAbiertoEn = recordatorioAbiertoEn; }
    public String getClaveIdempotencia() { return claveIdempotencia; }
    public void setClaveIdempotencia(String claveIdempotencia) { this.claveIdempotencia = claveIdempotencia; }
    public UUID getGrupoReservaId() { return grupoReservaId; }
    public void setGrupoReservaId(UUID grupoReservaId) { this.grupoReservaId = grupoReservaId; }
    public String getIpHash() { return ipHash; }
    public void setIpHash(String ipHash) { this.ipHash = ipHash; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
