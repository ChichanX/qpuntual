import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api.config';
import {
    DisponibilidadPublica,
    ReservaPublica,
    ReservaPublicaCreada,
    ReservaPublicaEstado,
    ReservaPublicaRequest
} from '../models/reserva-publica.model';

@Injectable({ providedIn: 'root' })
export class ReservaPublicaService {
    private http = inject(HttpClient);
    private apiUrl = `${API_URL}/public/reserva`;

    obtener(slug: string): Observable<ReservaPublica> {
        return this.http.get<ReservaPublica>(`${this.apiUrl}/${encodeURIComponent(slug)}`);
    }

    disponibilidad(slug: string, profesionalId: string, servicioId: string, fecha: string): Observable<DisponibilidadPublica> {
        const params = new HttpParams()
            .set('profesionalId', profesionalId)
            .set('servicioId', servicioId)
            .set('fecha', fecha);
        return this.http.get<DisponibilidadPublica>(`${this.apiUrl}/${encodeURIComponent(slug)}/disponibilidad`, { params });
    }

    crear(slug: string, request: ReservaPublicaRequest): Observable<ReservaPublicaCreada> {
        return this.http.post<ReservaPublicaCreada>(`${this.apiUrl}/${encodeURIComponent(slug)}/citas`, request);
    }

    estado(tokenPublico: string): Observable<ReservaPublicaEstado> {
        return this.http.get<ReservaPublicaEstado>(`${this.apiUrl}/estado/${encodeURIComponent(tokenPublico)}`);
    }

    cancelar(tokenPublico: string): Observable<ReservaPublicaEstado> {
        return this.http.post<ReservaPublicaEstado>(
            `${this.apiUrl}/estado/${encodeURIComponent(tokenPublico)}/cancelar`, {});
    }
}
