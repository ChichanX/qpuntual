import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { API_URL } from './api.config';

export interface Servicio {
    id: string;
    nombre: string;
    descripcion: string;
    duracionMinutos: number;
    precio: number;
    activo: boolean;
}

export interface ServicioRequest {
    nombre: string;
    descripcion: string;
    duracionMinutos: number;
    precio: number;
}

@Injectable({
    providedIn: 'root'
})
export class ServicioService {
    private http = inject(HttpClient);
    private authService = inject(AuthService);
    private apiUrl = `${API_URL}/servicios`;

    private getHeaders(): HttpHeaders {
        const token = this.authService.getToken() || '';
        return new HttpHeaders({ Authorization: `Bearer ${token}` });
    }

    listar(): Observable<Servicio[]> {
        return this.http.get<Servicio[]>(this.apiUrl, { headers: this.getHeaders() });
    }

    crear(data: ServicioRequest): Observable<Servicio> {
        return this.http.post<Servicio>(this.apiUrl, data, { headers: this.getHeaders() });
    }

    actualizar(id: string, data: ServicioRequest): Observable<Servicio> {
        return this.http.put<Servicio>(`${this.apiUrl}/${id}`, data, { headers: this.getHeaders() });
    }

    eliminar(id: string): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${id}`, { headers: this.getHeaders() });
    }
}