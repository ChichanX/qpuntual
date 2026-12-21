import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { API_URL } from './api.config';

export interface Profesional {
    id: string;
    nombre: string;
    especialidad: string;
    telefono: string;
    fotoUrl: string;
    activo: boolean;
}

export interface ProfesionalRequest {
    nombre: string;
    especialidad: string;
    telefono: string;
    fotoUrl: string;
}

@Injectable({
    providedIn: 'root'
})
export class ProfesionalService {
    private http = inject(HttpClient);
    private authService = inject(AuthService);
    private apiUrl = `${API_URL}/profesionales`;

    private getHeaders(): HttpHeaders {
        const token = this.authService.getToken() || '';
        return new HttpHeaders({ Authorization: `Bearer ${token}` });
    }

    listar(): Observable<Profesional[]> {
        return this.http.get<Profesional[]>(this.apiUrl, { headers: this.getHeaders() });
    }

    crear(data: ProfesionalRequest): Observable<Profesional> {
        return this.http.post<Profesional>(this.apiUrl, data, { headers: this.getHeaders() });
    }

    actualizar(id: string, data: ProfesionalRequest): Observable<Profesional> {
        return this.http.put<Profesional>(`${this.apiUrl}/${id}`, data, { headers: this.getHeaders() });
    }

    eliminar(id: string): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${id}`, { headers: this.getHeaders() });
    }
}