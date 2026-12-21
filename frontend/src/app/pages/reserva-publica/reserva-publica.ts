import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { ReservaPublicaService } from '../../services/reserva-publica.service';
import {
    NegocioPublico,
    ProfesionalPublico,
    ReservaPublicaCreada,
    ServicioPublico,
    SlotPublico
} from '../../models/reserva-publica.model';

interface DiaReserva {
    fecha: string;
    dia: string;
    numero: number;
    mes: string;
    esHoy: boolean;
}

@Component({
    selector: 'app-reserva-publica',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule],
    templateUrl: './reserva-publica.html',
    styleUrl: './reserva-publica.scss'
})
export class ReservaPublicaComponent implements OnInit {
    private route = inject(ActivatedRoute);
    private reservaService = inject(ReservaPublicaService);
    private fb = inject(FormBuilder);

    slug = '';
    negocio: NegocioPublico | null = null;
    servicios: ServicioPublico[] = [];
    profesionales: ProfesionalPublico[] = [];
    dias: DiaReserva[] = [];
    slots: SlotPublico[] = [];

    paso = 1;
    servicioSel: ServicioPublico | null = null;
    profesionalSel: ProfesionalPublico | null = null;
    fechaSel = '';
    slotSel: SlotPublico | null = null;
    reservaCreada: ReservaPublicaCreada | null = null;

    cargando = true;
    cargandoSlots = false;
    guardando = false;
    error = '';
    errorCarga = '';

    datosForm = this.fb.group({
        nombre: [''],
        telefono: ['']
    });

    ngOnInit(): void {
        this.slug = this.route.snapshot.paramMap.get('slug') || '';
        this.dias = this.crearDias();
        this.fechaSel = this.dias[0].fecha;
        this.cargarNegocio();
    }

    cargarNegocio(): void {
        this.cargando = true;
        this.errorCarga = '';
        this.reservaService.obtener(this.slug).subscribe({
            next: (data) => {
                this.negocio = data.negocio;
                this.servicios = data.servicios;
                this.profesionales = data.profesionales;
                if (this.servicios.length === 1) this.servicioSel = this.servicios[0];
                if (this.profesionales.length === 1) this.profesionalSel = this.profesionales[0];
                this.paso = this.servicioSel ? 2 : 1;
                this.cargando = false;
                this.cargarSlots();
            },
            error: (err) => {
                this.cargando = false;
                this.errorCarga = err?.error?.mensaje || 'No encontramos este negocio. Revisa el link.';
            }
        });
    }

    seleccionarServicio(servicio: ServicioPublico): void {
        this.servicioSel = servicio;
        this.slotSel = null;
        this.error = '';
        this.paso = 2;
        this.cargarSlots();
    }

    seleccionarProfesional(profesional: ProfesionalPublico): void {
        this.profesionalSel = profesional;
        this.slotSel = null;
        this.error = '';
        this.cargarSlots();
    }

    seleccionarFecha(fecha: string): void {
        this.fechaSel = fecha;
        this.slotSel = null;
        this.error = '';
        this.cargarSlots();
    }

    seleccionarSlot(slot: SlotPublico): void {
        this.slotSel = slot;
        this.error = '';
        this.paso = 3;
    }

    irAPaso(paso: number): void {
        if (paso === 1) {
            this.paso = 1;
        } else if (paso === 2 && this.servicioSel) {
            this.paso = 2;
            this.cargarSlots();
        } else if (paso === 3 && this.servicioSel && this.profesionalSel && this.slotSel) {
            this.paso = 3;
        } else if (paso === 4 && this.datosValidos()) {
            this.paso = 4;
        }
    }

    continuarDatos(): void {
        if (!this.datosValidos()) {
            this.error = 'Escribe tu nombre y un teléfono válido, ejemplo 0991234567.';
            return;
        }
        this.error = '';
        this.paso = 4;
    }

    reservar(): void {
        if (!this.servicioSel || !this.profesionalSel || !this.slotSel || !this.datosValidos()) {
            this.error = 'Revisa los datos de tu reserva.';
            return;
        }
        this.guardando = true;
        this.error = '';
        this.reservaService.crear(this.slug, {
            servicioId: this.servicioSel.id,
            profesionalId: this.profesionalSel.id,
            fechaHoraInicio: this.slotSel.fechaHoraInicio,
            clienteNombre: (this.datosForm.value.nombre || '').trim(),
            clienteTelefono: (this.datosForm.value.telefono || '').trim()
        }).subscribe({
            next: (reserva) => {
                this.guardando = false;
                this.reservaCreada = reserva;
                window.scrollTo({ top: 0, behavior: 'smooth' });
            },
            error: (err) => {
                this.guardando = false;
                this.error = err?.error?.mensaje || 'No se pudo reservar. Intenta otra vez.';
                if (err?.status === 409) {
                    this.slotSel = null;
                    this.paso = 2;
                    this.cargarSlots();
                }
            }
        });
    }

    reservarOtra(): void {
        this.reservaCreada = null;
        this.slotSel = null;
        this.error = '';
        this.paso = this.servicioSel ? 2 : 1;
        this.cargarSlots();
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    cargarSlots(): void {
        if (!this.servicioSel || !this.profesionalSel || !this.fechaSel) {
            this.slots = [];
            return;
        }
        this.cargandoSlots = true;
        this.reservaService.disponibilidad(this.slug, this.profesionalSel.id, this.servicioSel.id, this.fechaSel).subscribe({
            next: (data) => {
                this.slots = data.slots;
                this.cargandoSlots = false;
            },
            error: (err) => {
                this.slots = [];
                this.cargandoSlots = false;
                this.error = err?.error?.mensaje || 'No se pudieron cargar las horas libres.';
            }
        });
    }

    datosValidos(): boolean {
        const nombre = (this.datosForm.value.nombre || '').trim();
        const digitos = (this.datosForm.value.telefono || '').replace(/\D/g, '');
        const telefonoOk =
            (digitos.length === 10 && digitos.startsWith('09')) ||
            (digitos.length === 12 && digitos.startsWith('593')) ||
            (digitos.length === 9 && digitos.startsWith('9'));
        return nombre.length >= 3 && telefonoOk;
    }

    precioLabel(servicio: ServicioPublico): string {
        const precio = Number(servicio.precio || 0);
        return precio > 0 ? `$${precio.toFixed(2)}` : '';
    }

    iniciales(nombre: string): string {
        return nombre.split(' ').filter(Boolean).slice(0, 2).map(p => p[0]).join('').toUpperCase();
    }

    fechaLabel(fechaHora: string): string {
        const fecha = new Date(fechaHora);
        const texto = fecha.toLocaleDateString('es-EC', { weekday: 'long', day: 'numeric', month: 'long' });
        return texto.charAt(0).toUpperCase() + texto.slice(1);
    }

    horaLabel(fechaHora: string): string {
        return fechaHora.substring(11, 16);
    }

    private crearDias(): DiaReserva[] {
        const dias: DiaReserva[] = [];
        const hoy = new Date();
        for (let i = 0; i < 14; i++) {
            const fecha = new Date(hoy.getFullYear(), hoy.getMonth(), hoy.getDate() + i);
            dias.push({
                fecha: this.formatoFecha(fecha),
                dia: i === 0 ? 'Hoy' : fecha.toLocaleDateString('es-EC', { weekday: 'short' }).replace('.', ''),
                numero: fecha.getDate(),
                mes: fecha.toLocaleDateString('es-EC', { month: 'short' }).replace('.', ''),
                esHoy: i === 0
            });
        }
        return dias;
    }

    private formatoFecha(fecha: Date): string {
        const mes = String(fecha.getMonth() + 1).padStart(2, '0');
        const dia = String(fecha.getDate()).padStart(2, '0');
        return `${fecha.getFullYear()}-${mes}-${dia}`;
    }
}