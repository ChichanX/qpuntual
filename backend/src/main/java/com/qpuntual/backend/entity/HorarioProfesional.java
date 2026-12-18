package com.qpuntual.backend.entity;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "horarios_profesionales", uniqueConstraints = @UniqueConstraint(columnNames = { "profesional_id",
        "dia_semana" }))
public class HorarioProfesional {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profesional_id", nullable = false)
    private Profesional profesional;

    @Column(name = "dia_semana", nullable = false)
    private int diaSemana;

    @Column(nullable = false)
    private boolean activo;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(name = "hora_inicio_almuerzo")
    private LocalTime horaInicioAlmuerzo;

    @Column(name = "hora_fin_almuerzo")
    private LocalTime horaFinAlmuerzo;

    @Column(name = "intervalo_minutos", nullable = false)
    private int intervaloMinutos;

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

    public Profesional getProfesional() {
        return profesional;
    }

    public void setProfesional(Profesional profesional) {
        this.profesional = profesional;
    }

    public int getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(int diaSemana) {
        this.diaSemana = diaSemana;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }

    public LocalTime getHoraInicioAlmuerzo() {
        return horaInicioAlmuerzo;
    }

    public void setHoraInicioAlmuerzo(LocalTime horaInicioAlmuerzo) {
        this.horaInicioAlmuerzo = horaInicioAlmuerzo;
    }

    public LocalTime getHoraFinAlmuerzo() {
        return horaFinAlmuerzo;
    }

    public void setHoraFinAlmuerzo(LocalTime horaFinAlmuerzo) {
        this.horaFinAlmuerzo = horaFinAlmuerzo;
    }

    public int getIntervaloMinutos() {
        return intervaloMinutos;
    }

    public void setIntervaloMinutos(int intervaloMinutos) {
        this.intervaloMinutos = intervaloMinutos;
    }
}