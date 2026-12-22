import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { ReservaPublicaService } from '../../services/reserva-publica.service';
import { MisReservasService } from '../../services/mis-reservas.service';
import { ReservaPublicaEstado } from '../../models/reserva-publica.model';

@Component({
    selector: 'app-estado-reserva',
    standalone: true,
    imports: [CommonModule, RouterModule],
    templateUrl: './estado-reserva.html',
    styleUrl: './estado-reserva.scss'
})
export class EstadoReservaComponent implements OnInit {
    private route = inject(ActivatedRoute);
    private reservaService = inject(ReservaPublicaService);
    private misReservasService = inject(MisReservasService);

    token = '';
    reserva: ReservaPublicaEstado | null = null;
    cargando = true;
    cancelando = false;
    error = '';
    mensaje = '';

    ngOnInit(): void {
        this.token = this.route.snapshot.paramMap.get('token') || '';
        this.cargar();
    }

    cargar(): void {
        this.cargando = true;
        this.error = '';
        this.reservaService.estado(this.token).subscribe({
            next: (reserva) => {
                this.reserva = reserva;
                this.misReservasService.guardarDesdeEstado(this.token, reserva);
                this.cargando = false;
            },
            error: (err) => {
                this.cargando = false;
                this.error = err?.error?.mensaje || 'No encontramos esta reserva. Revisa tu link.';
            }
        });
    }

    cancelar(): void {
        if (!this.reserva?.puedeCancelar || this.cancelando) return;
        const ok = window.confirm('¿Seguro que quieres cancelar esta cita? El horario quedará libre.');
        if (!ok) return;
        this.cancelando = true;
        this.error = '';
        this.reservaService.cancelar(this.token).subscribe({
            next: (reserva) => {
                this.reserva = reserva;
                this.misReservasService.eliminar(reserva.negocioSlug, this.token);
                this.cancelando = false;
                this.mensaje = 'Tu cita quedó cancelada.';
            },
            error: (err) => {
                this.cancelando = false;
                this.error = err?.error?.mensaje || 'No se pudo cancelar. Llama al negocio.';
                this.cargar();
            }
        });
    }

    icono(): string {
        if (!this.reserva) return '📅';
        if (this.reserva.estado === 'CONFIRMADA') return '✓';
        if (this.reserva.estado === 'PENDIENTE') return '⏳';
        if (this.reserva.estado === 'EXPIRADA') return '⌛';
        if (this.reserva.estado.startsWith('CANCELADA')) return '✕';
        return '📅';
    }

    titulo(): string {
        if (!this.reserva) return 'Tu reserva';
        if (this.reserva.estado === 'CONFIRMADA') return '¡Cita confirmada!';
        if (this.reserva.estado === 'PENDIENTE') return 'Esperando confirmación';
        if (this.reserva.estado === 'EXPIRADA') return 'Esta reserva venció';
        if (this.reserva.estado === 'CANCELADA_POR_CLIENTE') return 'Cita cancelada';
        if (this.reserva.estado === 'CANCELADA_POR_NEGOCIO') return 'El negocio canceló esta cita';
        if (this.reserva.estado === 'COMPLETADA') return 'Cita completada';
        if (this.reserva.estado === 'NO_SHOW') return 'Cita cerrada';
        return 'Tu reserva';
    }

    explicacion(): string {
        if (!this.reserva) return '';
        if (this.reserva.estado === 'CONFIRMADA') return 'Te esperamos. Si no puedes venir, cancela desde aquí o avisa al negocio.';
        if (this.reserva.estado === 'PENDIENTE') return 'El negocio todavía no confirma. Vuelve a abrir este link en un rato.';
        if (this.reserva.estado === 'EXPIRADA') return 'El horario quedó libre. Reserva de nuevo desde el link del negocio.';
        if (this.reserva.estado.startsWith('CANCELADA')) return 'Este horario ya no está reservado para ti.';
        return '';
    }

    claseIcono(): string {
        if (!this.reserva) return 'bg-blue-100 text-blue-700';
        if (this.reserva.estado === 'CONFIRMADA') return 'bg-green-100 text-green-700';
        if (this.reserva.estado === 'PENDIENTE') return 'bg-amber-100 text-amber-700';
        if (this.reserva.estado.startsWith('CANCELADA')) return 'bg-red-100 text-red-700';
        return 'bg-gray-100 text-gray-700';
    }

    whatsappGuardarPropio(): string {
        if (!this.reserva?.clienteTelefono) return '#';
        const digitos = this.digitosWhatsapp(this.reserva.clienteTelefono);
        const quien = this.reserva.nombreAtendido || this.reserva.clienteNombre;
        const texto = `Mi reserva en ${this.reserva.negocioNombre} para ${quien}: `
            + `${this.reserva.servicioNombre} con ${this.reserva.profesionalNombre} `
            + `el ${this.fechaLabel(this.reserva.fechaHoraInicio)} a las ${this.horaLabel(this.reserva.fechaHoraInicio)}.\n`
            + `Revisa el estado aquí: ${window.location.origin}/reserva/${this.token}`;
        return `https://wa.me/${digitos}?text=${encodeURIComponent(texto)}`;
    }

    whatsappNegocio(): string {
        if (!this.reserva?.negocioTelefono) return '#';
        const digitos = this.digitosWhatsapp(this.reserva.negocioTelefono);
        const texto = `Hola ${this.reserva.negocioNombre}, te escribo por mi reserva del `
            + `${this.fechaLabel(this.reserva.fechaHoraInicio)} a las ${this.horaLabel(this.reserva.fechaHoraInicio)}.`;
        return `https://wa.me/${digitos}?text=${encodeURIComponent(texto)}`;
    }

    private digitosWhatsapp(telefono: string): string {
        let digitos = (telefono || '').replace(/\D/g, '');
        if (digitos.length === 10 && digitos.startsWith('0')) digitos = '593' + digitos.substring(1);
        if (digitos.length === 9 && digitos.startsWith('9')) digitos = '593' + digitos;
        return digitos;
    }

    fechaLabel(fechaHora: string): string {
        const texto = new Date(fechaHora).toLocaleDateString('es-EC',
            { weekday: 'long', day: 'numeric', month: 'long' });
        return texto.charAt(0).toUpperCase() + texto.slice(1);
    }

    horaLabel(fechaHora: string): string {
        return fechaHora.substring(11, 16);
    }
}
