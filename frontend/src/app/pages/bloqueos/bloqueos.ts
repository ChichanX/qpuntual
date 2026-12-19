import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Profesional, ProfesionalService } from '../../services/profesional.service';
import { BloqueoService } from '../../services/bloqueo.service';
import { Bloqueo, MotivoBloqueo, TipoBloqueo } from '../../models/bloqueo.model';

@Component({
    selector: 'app-bloqueos',
    standalone: true,
    imports: [CommonModule, FormsModule],
    templateUrl: './bloqueos.html',
    styleUrl: './bloqueos.scss'
})
export class BloqueosComponent implements OnInit {
    profesionales: Profesional[] = [];
    bloqueos: Bloqueo[] = [];
    cargando = true;
    guardando = false;
    mensaje = '';
    error = '';
    confirmarEliminarId = '';

    tipo: TipoBloqueo = 'TENANT';
    profesionalId = '';
    fechaInicio = this.formatearFecha(new Date());
    fechaFin = this.fechaInicio;
    variosDias = false;
    todoElDia = true;
    horaInicio = '09:00';
    horaFin = '10:00';
    motivo: MotivoBloqueo = 'VACACIONES';
    notas = '';

    motivos: { valor: MotivoBloqueo; label: string }[] = [
        { valor: 'VACACIONES', label: 'Vacaciones' },
        { valor: 'PERMISO', label: 'Permiso' },
        { valor: 'CAPACITACION', label: 'Capacitación' },
        { valor: 'ARREGLO_LOCAL', label: 'Arreglo del local' },
        { valor: 'CALAMIDAD', label: 'Calamidad' },
        { valor: 'OTRO', label: 'Otro' }
    ];

    private diasCortos = ['Dom', 'Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb'];
    private meses = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic'];

    constructor(
        private router: Router,
        private profesionalService: ProfesionalService,
        private bloqueoService: BloqueoService
    ) { }

    ngOnInit(): void {
        this.cargar();
    }

    cargar(): void {
        this.cargando = true;
        forkJoin({
            profesionales: this.profesionalService.listar(),
            bloqueos: this.bloqueoService.listarBloqueos()
        }).subscribe({
            next: (data) => {
                this.profesionales = data.profesionales.filter(p => p.activo);
                this.bloqueos = data.bloqueos.sort((a, b) => a.fechaInicio.localeCompare(b.fechaInicio));
                if (!this.profesionalId && this.profesionales.length > 0) {
                    this.profesionalId = this.profesionales[0].id;
                }
                this.cargando = false;
            },
            error: (err) => {
                this.cargando = false;
                this.error = err?.error?.mensaje || 'No se pudieron cargar los días libres.';
            }
        });
    }

    get proximos(): Bloqueo[] {
        const hoy = this.formatearFecha(new Date());
        return this.bloqueos.filter(b => b.fechaFin >= hoy);
    }

    guardar(): void {
        if (this.guardando) return;
        this.error = '';
        this.mensaje = '';
        if (this.tipo === 'PROFESIONAL' && !this.profesionalId) {
            this.error = 'Elige el profesional.';
            return;
        }
        const fin = this.variosDias ? this.fechaFin : this.fechaInicio;
        if (fin < this.fechaInicio) {
            this.error = 'La fecha final no puede ser antes que la inicial.';
            return;
        }
        if (!this.todoElDia && this.horaInicio >= this.horaFin) {
            this.error = 'La hora final debe ser después de la hora inicial.';
            return;
        }
        this.guardando = true;
        this.bloqueoService.crearBloqueo({
            tipo: this.tipo,
            profesionalId: this.tipo === 'PROFESIONAL' ? this.profesionalId : null,
            fechaInicio: this.fechaInicio,
            fechaFin: fin,
            horaInicio: this.todoElDia ? null : this.horaInicio,
            horaFin: this.todoElDia ? null : this.horaFin,
            motivo: this.motivo,
            notas: this.notas.trim() ? this.notas.trim() : null
        }).subscribe({
            next: () => {
                this.guardando = false;
                this.notas = '';
                this.mensaje = 'Día libre guardado. Esas horas ya no se ofrecen.';
                this.cargar();
            },
            error: (err) => {
                this.guardando = false;
                this.error = err?.error?.mensaje || 'No se pudo guardar el día libre.';
            }
        });
    }

    eliminar(id: string): void {
        this.bloqueoService.eliminarBloqueo(id).subscribe({
            next: () => {
                this.confirmarEliminarId = '';
                this.mensaje = 'Día libre eliminado. Las horas vuelven a estar disponibles.';
                this.cargar();
            },
            error: (err) => {
                this.error = err?.error?.mensaje || 'No se pudo eliminar.';
            }
        });
    }

    motivoLabel(motivo: MotivoBloqueo): string {
        return this.motivos.find(m => m.valor === motivo)?.label || motivo;
    }

    fechaLabel(fecha: string): string {
        const d = new Date(`${fecha}T12:00:00`);
        return `${this.diasCortos[d.getDay()]} ${d.getDate()} ${this.meses[d.getMonth()]}`;
    }

    rangoLabel(bloqueo: Bloqueo): string {
        const fechas = bloqueo.fechaInicio === bloqueo.fechaFin
            ? this.fechaLabel(bloqueo.fechaInicio)
            : `${this.fechaLabel(bloqueo.fechaInicio)} a ${this.fechaLabel(bloqueo.fechaFin)}`;
        if (!bloqueo.horaInicio || !bloqueo.horaFin) return `${fechas} · Todo el día`;
        return `${fechas} · ${bloqueo.horaInicio.substring(0, 5)} a ${bloqueo.horaFin.substring(0, 5)}`;
    }

    iniciales(nombre: string): string {
        return nombre.split(' ').filter(Boolean).slice(0, 2).map(p => p[0]).join('').toUpperCase();
    }

    private formatearFecha(d: Date): string {
        const mes = String(d.getMonth() + 1).padStart(2, '0');
        const dia = String(d.getDate()).padStart(2, '0');
        return `${d.getFullYear()}-${mes}-${dia}`;
    }

    volver(): void {
        this.router.navigate(['/citas']);
    }
}