package com.qpuntual.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "telefono", nullable = false)
    private String telefono;

    @Column(name = "email")
    private String email;

    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Column(name = "total_citas", nullable = false)
    private int totalCitas = 0;

    @Column(name = "citas_completadas", nullable = false)
    private int citasCompletadas = 0;

    @Column(name = "citas_no_show", nullable = false)
    private int citasNoShow = 0;

    @Column(name = "citas_canceladas", nullable = false)
    private int citasCanceladas = 0;

    @Column(name = "puntaje", nullable = false)
    private int puntaje = 100;

    @Column(name = "telefono_normalizado", length = 15)
    private String telefonoNormalizado;

    @Column(name = "telefono_verificado", nullable = false, columnDefinition = "boolean default false")
    private boolean telefonoVerificado = false;

    @Column(name = "telefono_verificado_en")
    private LocalDateTime telefonoVerificadoEn;

    public Cliente() {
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

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public int getTotalCitas() {
        return totalCitas;
    }

    public void setTotalCitas(int totalCitas) {
        this.totalCitas = totalCitas;
    }

    public int getCitasCompletadas() {
        return citasCompletadas;
    }

    public void setCitasCompletadas(int citasCompletadas) {
        this.citasCompletadas = citasCompletadas;
    }

    public int getCitasNoShow() {
        return citasNoShow;
    }

    public void setCitasNoShow(int citasNoShow) {
        this.citasNoShow = citasNoShow;
    }

    public int getCitasCanceladas() {
        return citasCanceladas;
    }

    public void setCitasCanceladas(int citasCanceladas) {
        this.citasCanceladas = citasCanceladas;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public void setPuntaje(int puntaje) {
        this.puntaje = puntaje;
    }

    public String getTelefonoNormalizado() { return telefonoNormalizado; }
    public void setTelefonoNormalizado(String telefonoNormalizado) { this.telefonoNormalizado = telefonoNormalizado; }
    public boolean isTelefonoVerificado() { return telefonoVerificado; }
    public void setTelefonoVerificado(boolean telefonoVerificado) { this.telefonoVerificado = telefonoVerificado; }
    public LocalDateTime getTelefonoVerificadoEn() { return telefonoVerificadoEn; }
    public void setTelefonoVerificadoEn(LocalDateTime telefonoVerificadoEn) { this.telefonoVerificadoEn = telefonoVerificadoEn; }
}
