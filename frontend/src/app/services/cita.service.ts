import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { CancelarCitaRequest, Cita, CitaRequest, Disponibilidad, ReprogramarCitaRequest } from '../models/cita.model';
import { API_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class CitaService {
    private apiUrl = `${API_URL}/citas`;

    constructor(private http: HttpClient, private authService: AuthService) { }

    private getHeaders() {
        return { headers: new HttpHeaders({ Authorization: `Bearer ${this.authService.getToken()}` }) };
    }

    obtenerDisponibilidad(profesionalId: string, servicioId: string, fecha: string): Observable<Disponibilidad> {
        const params = new HttpParams()
            .set('profesionalId', profesionalId)
            .set('servicioId', servicioId)
            .set('fecha', fecha);
        return this.http.get<Disponibilidad>(`${this.apiUrl}/disponibilidad`, { ...this.getHeaders(), params });
    }

    crearCita(request: CitaRequest): Observable<Cita> {
        return this.http.post<Cita>(this.apiUrl, request, this.getHeaders());
    }

    listarCitas(fecha?: string, profesionalId?: string): Observable<Cita[]> {
        let params = new HttpParams();
        if (fecha) params = params.set('fecha', fecha);
        if (profesionalId) params = params.set('profesionalId', profesionalId);
        return this.http.get<Cita[]>(this.apiUrl, { ...this.getHeaders(), params });
    }

    obtenerCita(id: string): Observable<Cita> {
        return this.http.get<Cita>(`${this.apiUrl}/${id}`, this.getHeaders());
    }

    cancelarCita(id: string, request: CancelarCitaRequest): Observable<Cita> {
        return this.http.post<Cita>(`${this.apiUrl}/${id}/cancelar`, request, this.getHeaders());
    }

    reprogramarCita(id: string, request: ReprogramarCitaRequest): Observable<Cita> {
        return this.http.post<Cita>(`${this.apiUrl}/${id}/reprogramar`, request, this.getHeaders());
    }

    confirmarCita(id: string): Observable<Cita> {
        return this.http.post<Cita>(`${this.apiUrl}/${id}/confirmar`, {}, this.getHeaders());
    }

    confirmarGrupo(grupoReservaId: string): Observable<Cita[]> {
        return this.http.post<Cita[]>(`${this.apiUrl}/grupo/${grupoReservaId}/confirmar`, {}, this.getHeaders());
    }

    rechazarCita(id: string): Observable<Cita> {
        return this.http.post<Cita>(`${this.apiUrl}/${id}/rechazar`,
            { quien: 'ADMIN', motivoCancelacion: 'Reserva rechazada por el negocio' }, this.getHeaders());
    }

    marcarRecordatorioAbierto(id: string): Observable<Cita> {
        return this.http.post<Cita>(`${this.apiUrl}/${id}/recordatorio-abierto`, {}, this.getHeaders());
    }

    completarCita(id: string): Observable<Cita> {
        return this.http.post<Cita>(`${this.apiUrl}/${id}/completar`, {}, this.getHeaders());
    }

    marcarNoShow(id: string): Observable<Cita> {
        return this.http.post<Cita>(`${this.apiUrl}/${id}/no-show`, {}, this.getHeaders());
    }
}
