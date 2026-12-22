import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { ReservaPublicaService } from '../../services/reserva-publica.service';
import { MisReservasService } from '../../services/mis-reservas.service';
import {
    NegocioPublico,
    ProfesionalPublico,
    ReservaGuardada,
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
    imports: [CommonModule, ReactiveFormsModule, RouterModule],
    templateUrl: './reserva-publica.html',
    styleUrl: './reserva-publica.scss'
})
export class ReservaPublicaComponent implements OnInit {
    private route = inject(ActivatedRoute);
    private reservaService = inject(ReservaPublicaService);
    private misReservasService = inject(MisReservasService);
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
    misReservas: ReservaGuardada[] = [];
    linkEstadoCopiado = false;

    cargando = true;
    cargandoSlots = false;
    guardando = false;
    error = '';
    errorCarga = '';

    datosForm = this.fb.group({
        nombre: [''],
        telefono: [''],
        nombreAtendido: [''],
        recordar: [true]
    });

    private claveIdempotencia = '';
    private grupoReservaId: string | null = null;

    ngOnInit(): void {
        this.slug = this.route.snapshot.paramMap.get('slug') || '';
        this.dias = this.crearDias();
        this.fechaSel = this.dias[0].fecha;
        this.cargarDatosGuardados();
        this.cargarMisReservas();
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
        this.claveIdempotencia = '';
        this.error = '';
        this.paso = 2;
        this.cargarSlots();
    }

    seleccionarProfesional(profesional: ProfesionalPublico): void {
        this.profesionalSel = profesional;
        this.slotSel = null;
        this.claveIdempotencia = '';
        this.error = '';
        this.cargarSlots();
    }

    seleccionarFecha(fecha: string): void {
        this.fechaSel = fecha;
        this.slotSel = null;
        this.claveIdempotencia = '';
        this.error = '';
        this.cargarSlots();
    }

    seleccionarSlot(slot: SlotPublico): void {
        this.slotSel = slot;
        this.claveIdempotencia = this.nuevoId();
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
        if (this.guardando) return;
        if (!this.servicioSel || !this.profesionalSel || !this.slotSel || !this.datosValidos()) {
            this.error = 'Revisa los datos de tu reserva.';
            return;
        }
        if (!this.claveIdempotencia) this.claveIdempotencia = this.nuevoId();
        const nombreAtendido = (this.datosForm.value.nombreAtendido || '').trim();
        this.guardando = true;
        this.error = '';
        this.reservaService.crear(this.slug, {
            servicioId: this.servicioSel.id,
            profesionalId: this.profesionalSel.id,
            fechaHoraInicio: this.slotSel.fechaHoraInicio,
            clienteNombre: (this.datosForm.value.nombre || '').trim(),
            clienteTelefono: (this.datosForm.value.telefono || '').trim(),
            nombreAtendido: nombreAtendido || null,
            claveIdempotencia: this.claveIdempotencia,
            grupoReservaId: this.grupoReservaId
        }).subscribe({
            next: (reserva) => {
                this.guardando = false;
                this.reservaCreada = reserva;
                this.misReservasService.guardarDesdeCreada(this.slug, reserva);
                this.misReservas = this.misReservasService.listar(this.slug);
                this.grupoReservaId = reserva.grupoReservaId;
                this.linkEstadoCopiado = false;
                this.guardarDatosCliente();
                window.scrollTo({ top: 0, behavior: 'smooth' });
            },
            error: (err) => {
                this.guardando = false;
                this.error = err?.error?.mensaje || 'No se pudo reservar. Intenta otra vez.';
                const mensaje = (err?.error?.mensaje || '').toLowerCase();
                if (err?.status === 409 && mensaje.includes('ocupado')) {
                    this.slotSel = null;
                    this.claveIdempotencia = '';
                    this.paso = 2;
                    this.cargarSlots();
                }
            }
        });
    }

    reservarOtra(): void {
        this.reservaCreada = null;
        this.slotSel = null;
        this.claveIdempotencia = '';
        this.error = '';
        // Keep the contact data and family group; only the attended person changes.
        this.datosForm.patchValue({ nombreAtendido: '' });
        this.cargarMisReservas();
        this.paso = this.servicioSel ? 2 : 1;
        this.cargarSlots();
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    linkEstado(): string {
        if (!this.reservaCreada) return '';
        return `${window.location.origin}/reserva/${this.reservaCreada.tokenPublico}`;
    }

    cargarMisReservas(): void {
        this.misReservas = this.misReservasService.listar(this.slug);
        const guardadas = [...this.misReservas];
        guardadas.forEach(reserva => {
            this.reservaService.estado(reserva.tokenPublico).subscribe({
                next: (estado) => {
                    this.misReservasService.guardarDesdeEstado(reserva.tokenPublico, estado);
                    this.misReservas = this.misReservasService.listar(this.slug);
                },
                error: (err) => {
                    if (err?.status === 404) {
                        this.misReservasService.eliminar(this.slug, reserva.tokenPublico);
                        this.misReservas = this.misReservasService.listar(this.slug);
                    }
                }
            });
        });
    }

    quitarReservaGuardada(tokenPublico: string): void {
        this.misReservasService.eliminar(this.slug, tokenPublico);
        this.misReservas = this.misReservasService.listar(this.slug);
    }

    estadoGuardadaLabel(reserva: ReservaGuardada): string {
        return reserva.estado === 'CONFIRMADA' ? '✓ Confirmada' : '⏳ Por confirmar';
    }

    claseEstadoGuardada(reserva: ReservaGuardada): string {
        return reserva.estado === 'CONFIRMADA'
            ? 'bg-green-100 text-green-800'
            : 'bg-amber-100 text-amber-800';
    }

    whatsappGuardarPropio(): string {
        if (!this.reservaCreada) return '#';
        const digitos = this.digitosWhatsapp(this.datosForm.value.telefono || '');
        const quien = this.reservaCreada.nombreAtendido || this.reservaCreada.clienteNombre;
        const texto = `Mi reserva en ${this.reservaCreada.negocioNombre} para ${quien}: `
            + `${this.reservaCreada.servicioNombre} con ${this.reservaCreada.profesionalNombre} `
            + `el ${this.fechaLabel(this.reservaCreada.fechaHoraInicio)} a las ${this.horaLabel(this.reservaCreada.fechaHoraInicio)}.\n`
            + `Revisa el estado aquí: ${this.linkEstado()}`;
        return `https://wa.me/${digitos}?text=${encodeURIComponent(texto)}`;
    }

    async copiarLinkEstado(): Promise<void> {
        try {
            await navigator.clipboard.writeText(this.linkEstado());
            this.linkEstadoCopiado = true;
            setTimeout(() => this.linkEstadoCopiado = false, 2500);
        } catch {
            this.error = 'No se pudo copiar. Mantén presionado el link para copiarlo.';
        }
    }

    whatsappNegocio(): string {
        if (!this.reservaCreada?.negocioTelefono) return '#';
        const digitos = this.digitosWhatsapp(this.reservaCreada.negocioTelefono);
        const quien = this.reservaCreada.nombreAtendido || this.reservaCreada.clienteNombre;
        const texto = `Hola ${this.reservaCreada.negocioNombre}, acabo de reservar por QPuntual `
            + `para ${quien}: ${this.reservaCreada.servicioNombre} con ${this.reservaCreada.profesionalNombre} `
            + `el ${this.fechaLabel(this.reservaCreada.fechaHoraInicio)} a las ${this.horaLabel(this.reservaCreada.fechaHoraInicio)}. `
            + `Mi link de reserva: ${this.linkEstado()}`;
        return `https://wa.me/${digitos}?text=${encodeURIComponent(texto)}`;
    }

    private digitosWhatsapp(telefono: string): string {
        let digitos = (telefono || '').replace(/\D/g, '');
        if (digitos.length === 10 && digitos.startsWith('0')) digitos = '593' + digitos.substring(1);
        if (digitos.length === 9 && digitos.startsWith('9')) digitos = '593' + digitos;
        return digitos;
    }

    venceLabel(): string {
        if (!this.reservaCreada?.expiraEn) return '';
        const minutos = Math.round((new Date(this.reservaCreada.expiraEn).getTime() - Date.now()) / 60000);
        if (minutos <= 0) return 'Esta reserva está por vencer.';
        if (minutos < 60) return `El negocio tiene ${minutos} minutos para confirmarla.`;
        const horas = Math.floor(minutos / 60);
        return `El negocio tiene hasta ${horas} ${horas === 1 ? 'hora' : 'horas'} para confirmarla.`;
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
        const nombreAtendido = (this.datosForm.value.nombreAtendido || '').trim();
        const digitos = (this.datosForm.value.telefono || '').replace(/\D/g, '');
        const telefonoOk =
            (digitos.length === 10 && digitos.startsWith('09')) ||
            (digitos.length === 12 && digitos.startsWith('593')) ||
            (digitos.length === 9 && digitos.startsWith('9'));
        return nombre.length >= 3 && telefonoOk && (nombreAtendido.length === 0 || nombreAtendido.length >= 2);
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

    private cargarDatosGuardados(): void {
        try {
            const guardado = localStorage.getItem(this.claveDatosCliente());
            if (!guardado) return;
            const datos = JSON.parse(guardado) as { nombre?: string; telefono?: string };
            this.datosForm.patchValue({
                nombre: datos.nombre || '',
                telefono: datos.telefono || '',
                recordar: true
            });
        } catch {
            // Saved contact data is optional.
        }
    }

    private guardarDatosCliente(): void {
        try {
            if (this.datosForm.value.recordar) {
                localStorage.setItem(this.claveDatosCliente(), JSON.stringify({
                    nombre: (this.datosForm.value.nombre || '').trim(),
                    telefono: (this.datosForm.value.telefono || '').trim()
                }));
            } else {
                localStorage.removeItem(this.claveDatosCliente());
            }
        } catch {
            // Saved contact data is optional.
        }
    }

    private claveDatosCliente(): string {
        return `qpuntual_cliente_${this.slug}`;
    }

    private nuevoId(): string {
        if ('randomUUID' in crypto) return crypto.randomUUID();
        return `reserva-${Date.now()}-${Math.random().toString(16).slice(2)}`;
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
