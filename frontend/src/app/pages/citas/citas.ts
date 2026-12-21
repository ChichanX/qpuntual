import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { Servicio, ServicioService } from '../../services/servicio.service';
import { Profesional, ProfesionalService } from '../../services/profesional.service';
import { ClienteService } from '../../services/cliente.service';
import { Cliente } from '../../models/cliente.model';
import { CitaService } from '../../services/cita.service';
import { Cita, SlotDisponible } from '../../models/cita.model';

interface DiaTira {
    fecha: string;
    dia: string;
    numero: number;
    esHoy: boolean;
}

interface DisponibilidadProfesional {
    profesional: Profesional;
    slots: SlotDisponible[];
}

@Component({
    selector: 'app-citas',
    standalone: true,
    imports: [CommonModule, FormsModule, RouterModule],
    templateUrl: './citas.html',
    styleUrl: './citas.scss'
})
export class CitasComponent implements OnInit {
    servicios: Servicio[] = [];
    profesionales: Profesional[] = [];
    clientes: Cliente[] = [];
    citas: Cita[] = [];

    fechaHoy = this.formatearFecha(new Date());
    fechaSeleccionada = this.fechaHoy;
    diasTira: DiaTira[] = [];
    vista: 'agenda' | 'libres' = 'agenda';
    filtroProfesionalId = 'TODOS';
    mostrarCanceladas = false;

    cargandoCatalogos = true;
    cargandoCitas = false;
    cargandoLibres = false;
    error = '';
    mensaje = '';

    servicioLibreId = '';
    disponibilidadLibre: DisponibilidadProfesional[] = [];

    mostrarAgendar = false;
    paso = 1;
    servicioSel: Servicio | null = null;
    profesionalSel: Profesional | null = null;
    slotSel: SlotDisponible | null = null;
    clienteSel: Cliente | null = null;
    slotsAgendar: SlotDisponible[] = [];
    cargandoSlots = false;
    busquedaCliente = '';
    mostrarNuevoCliente = false;
    nuevoNombre = '';
    nuevoTelefono = '';
    guardando = false;

    citaSel: Cita | null = null;
    procesando = false;
    confirmandoCancelacion = false;
    motivoCancelacionSel = 'Cliente pidió';
    motivosCancelacion = ['Cliente pidió', 'Negocio cerrado', 'Otro'];
    cambiandoHora = false;
    fechaReprogramar = this.fechaHoy;
    diasTiraReprogramar: DiaTira[] = [];
    slotsReprogramar: SlotDisponible[] = [];
    cargandoReprogramar = false;

    private diasCortos = ['Dom', 'Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb'];
    private diasLargos = ['Domingo', 'Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes', 'Sábado'];
    private meses = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic'];

    constructor(
        private router: Router,
        private servicioService: ServicioService,
        private profesionalService: ProfesionalService,
        private clienteService: ClienteService,
        private citaService: CitaService
    ) { }

    ngOnInit(): void {
        this.diasTira = this.generarTira(this.fechaHoy);
        this.cargarCatalogos();
    }

    cargarCatalogos(): void {
        this.cargandoCatalogos = true;
        forkJoin({
            servicios: this.servicioService.listar(),
            profesionales: this.profesionalService.listar(),
            clientes: this.clienteService.listar()
        }).subscribe({
            next: (data) => {
                this.servicios = data.servicios.filter(s => s.activo);
                this.profesionales = data.profesionales.filter(p => p.activo);
                this.clientes = data.clientes.filter(c => c.activo);
                this.servicioLibreId = this.servicios[0]?.id || '';
                this.servicioSel = this.servicios[0] || null;
                if (this.profesionales.length === 1) this.profesionalSel = this.profesionales[0];
                this.cargandoCatalogos = false;
                this.cargarCitas();
            },
            error: (err) => {
                this.cargandoCatalogos = false;
                this.error = this.mensajeError(err, 'No se pudo cargar la agenda. Revisa que el backend esté encendido.');
            }
        });
    }

    cargarCitas(): void {
        this.cargandoCitas = true;
        const profesionalId = this.filtroProfesionalId === 'TODOS' ? undefined : this.filtroProfesionalId;
        this.citaService.listarCitas(this.fechaSeleccionada, profesionalId).subscribe({
            next: (citas) => {
                this.citas = citas.sort((a, b) => a.fechaHoraInicio.localeCompare(b.fechaHoraInicio));
                this.cargandoCitas = false;
            },
            error: (err) => {
                this.cargandoCitas = false;
                this.error = this.mensajeError(err, 'No se pudieron cargar las citas de este día.');
            }
        });
    }

    get citasActivas(): Cita[] {
        return this.citas.filter(c => !this.esCancelada(c));
    }

    get citasSiguientes(): Cita[] {
        const ahora = new Date();
        return this.citasActivas.filter(c => new Date(c.fechaHoraFin) >= ahora);
    }

    get citasPasadas(): Cita[] {
        const ahora = new Date();
        return this.citasActivas.filter(c => new Date(c.fechaHoraFin) < ahora);
    }

    get citasCanceladas(): Cita[] {
        return this.citas.filter(c => this.esCancelada(c));
    }

    get siguienteCita(): Cita | null {
        return this.citasSiguientes.find(c => this.esActiva(c)) || null;
    }

    get totalPendientes(): number {
        return this.citas.filter(c => c.estado === 'PENDIENTE').length;
    }

    get tituloPasadas(): string {
        return this.fechaSeleccionada === this.fechaHoy ? 'Ya pasaron' : 'Historial de ese día';
    }

    seleccionarFecha(fecha: string, regenerarTira = false): void {
        if (!fecha) return;
        this.fechaSeleccionada = fecha;
        if (regenerarTira) this.diasTira = this.generarTira(fecha);
        this.mostrarCanceladas = false;
        this.error = '';
        this.cargarCitas();
        if (this.vista === 'libres') this.cargarLibres();
        if (this.mostrarAgendar) this.cargarSlotsAgendar();
    }

    irHoy(): void {
        this.seleccionarFecha(this.fechaHoy, true);
    }

    seleccionarVista(vista: 'agenda' | 'libres'): void {
        this.vista = vista;
        this.error = '';
        if (vista === 'libres') this.cargarLibres();
    }

    seleccionarFiltro(profesionalId: string): void {
        this.filtroProfesionalId = profesionalId;
        this.cargarCitas();
    }

    seleccionarServicioLibre(servicioId: string): void {
        this.servicioLibreId = servicioId;
        this.cargarLibres();
    }

    cargarLibres(): void {
        if (!this.servicioLibreId || this.profesionales.length === 0) {
            this.disponibilidadLibre = [];
            return;
        }
        this.cargandoLibres = true;
        const peticiones = this.profesionales.map(p =>
            this.citaService.obtenerDisponibilidad(p.id, this.servicioLibreId, this.fechaSeleccionada).pipe(
                map(d => ({ profesional: p, slots: d.slots })),
                catchError(() => of({ profesional: p, slots: [] as SlotDisponible[] }))
            )
        );
        forkJoin(peticiones).subscribe({
            next: (data) => {
                this.disponibilidadLibre = data;
                this.cargandoLibres = false;
            },
            error: (err) => {
                this.cargandoLibres = false;
                this.error = this.mensajeError(err, 'No se pudieron cargar las horas libres.');
            }
        });
    }

    abrirAgendar(): void {
        this.error = '';
        this.mensaje = '';
        this.paso = 1;
        this.slotSel = null;
        this.clienteSel = null;
        this.busquedaCliente = '';
        this.mostrarNuevoCliente = false;
        if (!this.servicioSel) this.servicioSel = this.servicios[0] || null;
        if (this.profesionales.length === 1) this.profesionalSel = this.profesionales[0];
        this.mostrarAgendar = true;
        this.cargarSlotsAgendar();
    }

    abrirAgendarDesdeLibre(profesional: Profesional, slot: SlotDisponible): void {
        this.servicioSel = this.servicios.find(s => s.id === this.servicioLibreId) || null;
        this.profesionalSel = profesional;
        this.slotSel = slot;
        this.clienteSel = null;
        this.busquedaCliente = '';
        this.mostrarNuevoCliente = false;
        this.paso = 3;
        this.mostrarAgendar = true;
        this.cargarSlotsAgendar();
    }

    cerrarAgendar(): void {
        this.mostrarAgendar = false;
    }

    irAPaso(paso: number): void {
        if (paso < this.paso) this.paso = paso;
    }

    seleccionarServicioAgendar(servicio: Servicio): void {
        this.servicioSel = servicio;
        this.slotSel = null;
        this.paso = 2;
        this.cargarSlotsAgendar();
    }

    seleccionarProfesionalAgendar(profesional: Profesional): void {
        this.profesionalSel = profesional;
        this.slotSel = null;
        this.cargarSlotsAgendar();
    }

    cargarSlotsAgendar(): void {
        if (!this.servicioSel || !this.profesionalSel) {
            this.slotsAgendar = [];
            return;
        }
        this.cargandoSlots = true;
        this.citaService.obtenerDisponibilidad(this.profesionalSel.id, this.servicioSel.id, this.fechaSeleccionada).subscribe({
            next: (data) => {
                this.slotsAgendar = data.slots;
                this.cargandoSlots = false;
            },
            error: (err) => {
                this.cargandoSlots = false;
                this.error = this.mensajeError(err, 'No se pudieron cargar las horas libres.');
            }
        });
    }

    seleccionarSlot(slot: SlotDisponible): void {
        this.slotSel = slot;
        this.paso = 3;
    }

    get clientesFiltrados(): Cliente[] {
        const texto = this.normalizar(this.busquedaCliente.trim());
        if (!texto) return this.clientes.slice(0, 5);
        return this.clientes
            .filter(c => this.normalizar(c.nombre).includes(texto) || c.telefono.includes(texto))
            .slice(0, 8);
    }

    seleccionarCliente(cliente: Cliente): void {
        this.clienteSel = cliente;
        this.paso = 4;
    }

    crearClienteRapido(): void {
        const nombre = this.nuevoNombre.trim();
        const telefono = this.nuevoTelefono.trim();
        if (!nombre || telefono.length < 7) {
            this.error = 'Escribe nombre y teléfono del cliente nuevo.';
            return;
        }
        this.guardando = true;
        this.clienteService.crear({ nombre, telefono, email: null, notas: null }).subscribe({
            next: (cliente) => {
                this.clientes = [cliente, ...this.clientes];
                this.clienteSel = cliente;
                this.nuevoNombre = '';
                this.nuevoTelefono = '';
                this.mostrarNuevoCliente = false;
                this.guardando = false;
                this.paso = 4;
            },
            error: (err) => {
                this.guardando = false;
                this.error = this.mensajeError(err, 'No se pudo crear el cliente.');
            }
        });
    }

    confirmarCita(): void {
        if (!this.servicioSel || !this.profesionalSel || !this.slotSel || !this.clienteSel || this.guardando) return;
        this.guardando = true;
        this.error = '';
        this.citaService.crearCita({
            clienteId: this.clienteSel.id,
            profesionalId: this.profesionalSel.id,
            servicioId: this.servicioSel.id,
            fechaHoraInicio: this.slotSel.fechaHoraInicio,
            canal: 'ADMIN'
        }).subscribe({
            next: () => {
                this.guardando = false;
                this.mostrarAgendar = false;
                this.vista = 'agenda';
                this.filtroProfesionalId = 'TODOS';
                this.mensaje = 'Cita agendada. Ya aparece en la agenda.';
                this.cargarCitas();
            },
            error: (err) => {
                this.guardando = false;
                this.error = this.mensajeError(err, 'No se pudo agendar la cita.');
                if (err?.status === 409) {
                    this.slotSel = null;
                    this.paso = 2;
                    this.cargarSlotsAgendar();
                    this.cargarCitas();
                }
            }
        });
    }

    abrirDetalle(cita: Cita): void {
        this.citaSel = cita;
        this.confirmandoCancelacion = false;
        this.cambiandoHora = false;
        this.motivoCancelacionSel = 'Cliente pidió';
        this.error = '';
    }

    cerrarDetalle(): void {
        this.citaSel = null;
        this.confirmandoCancelacion = false;
        this.cambiandoHora = false;
    }

    confirmarPendiente(): void {
        if (!this.citaSel || this.procesando) return;
        this.procesando = true;
        this.citaService.confirmarCita(this.citaSel.id).subscribe({
            next: () => this.despuesDeAccion('Cita confirmada. Ya quedó en firme.'),
            error: (err) => this.errorAccion(err, 'No se pudo confirmar la cita.')
        });
    }

    completar(): void {
        if (!this.citaSel || this.procesando) return;
        this.procesando = true;
        this.citaService.completarCita(this.citaSel.id).subscribe({
            next: () => this.despuesDeAccion('Marcada como asistió. Puntaje actualizado.'),
            error: (err) => this.errorAccion(err, 'No se pudo marcar como asistió.')
        });
    }

    marcarNoShow(): void {
        if (!this.citaSel || this.procesando) return;
        this.procesando = true;
        this.citaService.marcarNoShow(this.citaSel.id).subscribe({
            next: () => this.despuesDeAccion('Marcada como no vino. Puntaje actualizado.'),
            error: (err) => this.errorAccion(err, 'No se pudo marcar como no vino.')
        });
    }

    confirmarCancelacion(): void {
        if (!this.citaSel || this.procesando) return;
        this.procesando = true;
        this.citaService.cancelarCita(this.citaSel.id, {
            quien: 'ADMIN',
            motivoCancelacion: this.motivoCancelacionSel
        }).subscribe({
            next: () => this.despuesDeAccion('Cita cancelada. La hora quedó libre.'),
            error: (err) => this.errorAccion(err, 'No se pudo cancelar la cita.')
        });
    }

    iniciarCambioHora(): void {
        if (!this.citaSel) return;
        this.cambiandoHora = true;
        this.confirmandoCancelacion = false;
        this.fechaReprogramar = this.citaSel.fechaHoraInicio.substring(0, 10);
        this.diasTiraReprogramar = this.generarTira(this.fechaReprogramar);
        this.cargarSlotsReprogramar();
    }

    seleccionarFechaReprogramar(fecha: string): void {
        this.fechaReprogramar = fecha;
        this.cargarSlotsReprogramar();
    }

    cargarSlotsReprogramar(): void {
        if (!this.citaSel) return;
        this.cargandoReprogramar = true;
        this.citaService.obtenerDisponibilidad(this.citaSel.profesionalId, this.citaSel.servicioId, this.fechaReprogramar).subscribe({
            next: (data) => {
                this.slotsReprogramar = data.slots;
                this.cargandoReprogramar = false;
            },
            error: (err) => {
                this.cargandoReprogramar = false;
                this.error = this.mensajeError(err, 'No se pudieron cargar las horas libres.');
            }
        });
    }

    seleccionarSlotReprogramar(slot: SlotDisponible): void {
        if (!this.citaSel || this.procesando) return;
        this.procesando = true;
        const nuevaFecha = this.fechaReprogramar;
        this.citaService.reprogramarCita(this.citaSel.id, { fechaHoraInicio: slot.fechaHoraInicio }).subscribe({
            next: () => {
                this.fechaSeleccionada = nuevaFecha;
                this.diasTira = this.generarTira(nuevaFecha);
                this.despuesDeAccion('Hora cambiada. La cita quedó en el nuevo horario.');
            },
            error: (err) => this.errorAccion(err, 'No se pudo cambiar la hora.')
        });
    }

    private despuesDeAccion(mensaje: string): void {
        this.procesando = false;
        this.cerrarDetalle();
        this.mensaje = mensaje;
        this.cargarCitas();
        if (this.vista === 'libres') this.cargarLibres();
    }

    private errorAccion(err: any, fallback: string): void {
        this.procesando = false;
        this.error = this.mensajeError(err, fallback);
    }

    volver(): void {
        this.router.navigate(['/dashboard']);
    }

    esActiva(cita: Cita): boolean {
        return cita.estado === 'PENDIENTE' || cita.estado === 'CONFIRMADA';
    }

    esCancelada(cita: Cita): boolean {
        return cita.estado === 'CANCELADA_POR_CLIENTE' || cita.estado === 'CANCELADA_POR_NEGOCIO';
    }

    esPasada(cita: Cita): boolean {
        return new Date(cita.fechaHoraFin) < new Date();
    }

    esSiguiente(cita: Cita): boolean {
        return this.siguienteCita?.id === cita.id;
    }

    puedeCerrar(cita: Cita): boolean {
        if (!this.esActiva(cita)) return false;
        const inicio = new Date(cita.fechaHoraInicio).getTime();
        return inicio <= Date.now() + 30 * 60 * 1000;
    }

    hora(fechaHora: string): string {
        return fechaHora.substring(11, 16);
    }

    estadoLabel(cita: Cita): string {
        if (cita.estado === 'CONFIRMADA') return 'Confirmada';
        if (cita.estado === 'PENDIENTE') return 'Pendiente';
        if (cita.estado === 'COMPLETADA') return 'Asistió';
        if (cita.estado === 'NO_SHOW') return 'No vino';
        return 'Cancelada';
    }

    estadoClase(cita: Cita): string {
        if (cita.estado === 'CONFIRMADA') return 'bg-blue-100 text-blue-800';
        if (cita.estado === 'PENDIENTE') return 'bg-amber-100 text-amber-800';
        if (cita.estado === 'COMPLETADA') return 'bg-green-100 text-green-800';
        if (cita.estado === 'NO_SHOW') return 'bg-red-100 text-red-800';
        return 'bg-gray-200 text-gray-600';
    }

    clienteDe(cita: Cita): Cliente | null {
        return this.clientes.find(c => c.id === cita.clienteId) || null;
    }

    puntajeCliente(cita: Cita): number | null {
        const cliente = this.clienteDe(cita);
        return cliente ? cliente.puntaje : null;
    }

    puntajeClase(puntaje: number | null): string {
        if (puntaje === null) return 'bg-gray-100 text-gray-600';
        if (puntaje >= 70) return 'bg-green-100 text-green-800';
        if (puntaje >= 50) return 'bg-amber-100 text-amber-800';
        return 'bg-red-100 text-red-800';
    }

    fotoProfesional(profesionalId: string): string {
        return this.profesionales.find(p => p.id === profesionalId)?.fotoUrl || '';
    }

    iniciales(nombre: string): string {
        return nombre.split(' ').filter(Boolean).slice(0, 2).map(p => p[0]).join('').toUpperCase();
    }

    formatearFechaLarga(fecha: string): string {
        const d = this.parseFecha(fecha);
        return `${this.diasLargos[d.getDay()]} ${d.getDate()} ${this.meses[d.getMonth()]}`;
    }

    private generarTira(fechaBase: string): DiaTira[] {
        const base = this.parseFecha(fechaBase);
        return Array.from({ length: 7 }, (_, i) => {
            const d = new Date(base);
            d.setDate(base.getDate() + i);
            const fecha = this.formatearFecha(d);
            return {
                fecha,
                dia: this.diasCortos[d.getDay()],
                numero: d.getDate(),
                esHoy: fecha === this.fechaHoy
            };
        });
    }

    private parseFecha(fecha: string): Date {
        return new Date(`${fecha}T12:00:00`);
    }

    private formatearFecha(d: Date): string {
        const mes = String(d.getMonth() + 1).padStart(2, '0');
        const dia = String(d.getDate()).padStart(2, '0');
        return `${d.getFullYear()}-${mes}-${dia}`;
    }

    private normalizar(texto: string): string {
        return texto.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
    }

    private mensajeError(err: any, fallback: string): string {
        return err?.error?.mensaje || fallback;
    }
}