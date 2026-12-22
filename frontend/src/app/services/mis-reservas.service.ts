import { Injectable } from '@angular/core';
import {
    ReservaGuardada,
    ReservaPublicaCreada,
    ReservaPublicaEstado
} from '../models/reserva-publica.model';

@Injectable({ providedIn: 'root' })
export class MisReservasService {
    private readonly maximoGuardadas = 10;

    listar(slug: string): ReservaGuardada[] {
        if (!slug) return [];
        try {
            const guardado = localStorage.getItem(this.clave(slug));
            if (!guardado) return [];
            const datos = JSON.parse(guardado) as ReservaGuardada[];
            if (!Array.isArray(datos)) return [];
            const validas = datos
                .filter(r => !!r?.tokenPublico && r.slug === slug && this.esActivaFutura(r))
                .sort((a, b) => a.fechaHoraInicio.localeCompare(b.fechaHoraInicio))
                .slice(0, this.maximoGuardadas);
            if (validas.length !== datos.length) this.guardarLista(slug, validas);
            return validas;
        } catch {
            return [];
        }
    }

    guardarDesdeCreada(slug: string, reserva: ReservaPublicaCreada): void {
        this.guardar({
            slug,
            tokenPublico: reserva.tokenPublico,
            negocioNombre: reserva.negocioNombre,
            servicioNombre: reserva.servicioNombre,
            profesionalNombre: reserva.profesionalNombre,
            fechaHoraInicio: reserva.fechaHoraInicio,
            fechaHoraFin: reserva.fechaHoraFin,
            clienteNombre: reserva.clienteNombre,
            nombreAtendido: reserva.nombreAtendido,
            estado: reserva.estado,
            guardadaEn: new Date().toISOString()
        });
    }

    guardarDesdeEstado(tokenPublico: string, reserva: ReservaPublicaEstado): void {
        if (!reserva.negocioSlug || !tokenPublico) return;
        this.guardar({
            slug: reserva.negocioSlug,
            tokenPublico,
            negocioNombre: reserva.negocioNombre,
            servicioNombre: reserva.servicioNombre,
            profesionalNombre: reserva.profesionalNombre,
            fechaHoraInicio: reserva.fechaHoraInicio,
            fechaHoraFin: reserva.fechaHoraFin,
            clienteNombre: reserva.clienteNombre,
            nombreAtendido: reserva.nombreAtendido,
            estado: reserva.estado,
            guardadaEn: new Date().toISOString()
        });
    }

    eliminar(slug: string, tokenPublico: string): void {
        if (!slug || !tokenPublico) return;
        const restantes = this.listar(slug).filter(r => r.tokenPublico !== tokenPublico);
        this.guardarLista(slug, restantes);
    }

    private guardar(reserva: ReservaGuardada): void {
        if (!reserva.slug || !reserva.tokenPublico) return;
        if (!this.esActivaFutura(reserva)) {
            this.eliminar(reserva.slug, reserva.tokenPublico);
            return;
        }
        const restantes = this.listar(reserva.slug)
            .filter(r => r.tokenPublico !== reserva.tokenPublico);
        const lista = [...restantes, reserva]
            .sort((a, b) => a.fechaHoraInicio.localeCompare(b.fechaHoraInicio))
            .slice(0, this.maximoGuardadas);
        this.guardarLista(reserva.slug, lista);
    }

    private guardarLista(slug: string, lista: ReservaGuardada[]): void {
        try {
            if (lista.length === 0) {
                localStorage.removeItem(this.clave(slug));
            } else {
                localStorage.setItem(this.clave(slug), JSON.stringify(lista));
            }
        } catch {
            // Local saving is a convenience; the status link still works without it.
        }
    }

    private esActivaFutura(reserva: ReservaGuardada): boolean {
        const activa = reserva.estado === 'PENDIENTE' || reserva.estado === 'CONFIRMADA';
        const fin = new Date(reserva.fechaHoraFin).getTime();
        return activa && !Number.isNaN(fin) && fin > Date.now();
    }

    private clave(slug: string): string {
        return `qpuntual_mis_reservas_${slug}`;
    }
}
