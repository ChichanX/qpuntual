import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Profesional, ProfesionalService } from '../../services/profesional.service';
import { HorarioService } from '../../services/horario.service';
import { HorarioDia } from '../../models/horario.model';

@Component({
    selector: 'app-horarios',
    standalone: true,
    imports: [CommonModule, FormsModule],
    templateUrl: './horarios.html',
    styleUrl: './horarios.scss'
})
export class HorariosComponent implements OnInit {
    profesionales: Profesional[] = [];
    profesionalId = '';
    dias: HorarioDia[] = [];
    intervaloGeneral = 30;
    cargando = true;
    guardando = false;
    mensaje = '';
    error = '';

    private nombresDia: { [key: number]: string } = {
        1: 'Lunes',
        2: 'Martes',
        3: 'Miércoles',
        4: 'Jueves',
        5: 'Viernes',
        6: 'Sábado',
        7: 'Domingo'
    };

    constructor(
        private router: Router,
        private profesionalService: ProfesionalService,
        private horarioService: HorarioService
    ) { }

    ngOnInit(): void {
        this.profesionalService.listar().subscribe({
            next: (profesionales) => {
                this.profesionales = profesionales.filter(p => p.activo);
                if (this.profesionales.length > 0) {
                    this.seleccionarProfesional(this.profesionales[0]);
                } else {
                    this.cargando = false;
                }
            },
            error: (err) => {
                this.cargando = false;
                this.error = err?.error?.mensaje || 'No se pudieron cargar los profesionales.';
            }
        });
    }

    get profesionalSeleccionado(): Profesional | null {
        return this.profesionales.find(p => p.id === this.profesionalId) || null;
    }

    seleccionarProfesional(profesional: Profesional): void {
        this.profesionalId = profesional.id;
        this.cargando = true;
        this.mensaje = '';
        this.error = '';
        this.horarioService.obtenerHorario(profesional.id).subscribe({
            next: (horario) => {
                this.dias = horario.dias.sort((a, b) => a.diaSemana - b.diaSemana);
                this.intervaloGeneral = this.dias[0]?.intervaloMinutos || 30;
                this.cargando = false;
            },
            error: (err) => {
                this.cargando = false;
                this.error = err?.error?.mensaje || 'No se pudo cargar el horario.';
            }
        });
    }

    nombreDia(diaSemana: number): string {
        return this.nombresDia[diaSemana] || '';
    }

    tieneAlmuerzo(dia: HorarioDia): boolean {
        return !!dia.horaInicioAlmuerzo && !!dia.horaFinAlmuerzo;
    }

    cambiarAlmuerzo(dia: HorarioDia, event: Event): void {
        const marcado = (event.target as HTMLInputElement).checked;
        dia.horaInicioAlmuerzo = marcado ? '13:00' : null;
        dia.horaFinAlmuerzo = marcado ? '14:00' : null;
    }

    copiarLunes(): void {
        const lunes = this.dias.find(d => d.diaSemana === 1);
        if (!lunes) return;
        this.dias = this.dias.map(d => {
            if (d.diaSemana < 2 || d.diaSemana > 5) return d;
            return {
                ...d,
                activo: lunes.activo,
                horaInicio: lunes.horaInicio,
                horaFin: lunes.horaFin,
                horaInicioAlmuerzo: lunes.horaInicioAlmuerzo,
                horaFinAlmuerzo: lunes.horaFinAlmuerzo
            };
        });
        this.mensaje = 'Lunes copiado a martes, miércoles, jueves y viernes. Toca Guardar horario.';
    }

    guardar(): void {
        if (!this.profesionalId || this.guardando) return;
        this.guardando = true;
        this.mensaje = '';
        this.error = '';
        const dias = this.dias.map(d => ({ ...d, intervaloMinutos: this.intervaloGeneral }));
        this.horarioService.actualizarHorario(this.profesionalId, { dias }).subscribe({
            next: (horario) => {
                this.dias = horario.dias.sort((a, b) => a.diaSemana - b.diaSemana);
                this.guardando = false;
                this.mensaje = 'Horario guardado. Las horas libres ya usan este horario.';
            },
            error: (err) => {
                this.guardando = false;
                this.error = err?.error?.mensaje || 'No se pudo guardar el horario.';
            }
        });
    }

    iniciales(nombre: string): string {
        return nombre.split(' ').filter(Boolean).slice(0, 2).map(p => p[0]).join('').toUpperCase();
    }

    volver(): void {
        this.router.navigate(['/citas']);
    }
}