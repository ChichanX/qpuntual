import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { Cliente } from '../models/cliente.model';
import { API_URL } from './api.config';

@Injectable({
    providedIn: 'root'
})
export class ClienteService {
    private http = inject(HttpClient);
    private authService = inject(AuthService);
    private baseUrl = `${API_URL}/clientes`;

    private getHeaders(): HttpHeaders {
        return new HttpHeaders({
            Authorization: `Bearer ${this.authService.getToken()}`
        });
    }

    listar(): Observable<Cliente[]> {
        return this.http.get<Cliente[]>(this.baseUrl, { headers: this.getHeaders() });
    }

    obtenerPorId(id: string): Observable<Cliente> {
        return this.http.get<Cliente>(`${this.baseUrl}/${id}`, { headers: this.getHeaders() });
    }

    crear(data: { nombre: string; telefono: string; email: string | null; notas: string | null }): Observable<Cliente> {
        return this.http.post<Cliente>(this.baseUrl, data, { headers: this.getHeaders() });
    }

    actualizar(id: string, data: { nombre: string; telefono: string; email: string | null; notas: string | null }): Observable<Cliente> {
        return this.http.put<Cliente>(`${this.baseUrl}/${id}`, data, { headers: this.getHeaders() });
    }

    desactivar(id: string): Observable<void> {
        return this.http.delete<void>(`${this.baseUrl}/${id}`, { headers: this.getHeaders() });
    }

    registrarEvento(id: string, tipo: string): Observable<Cliente> {
        return this.http.post<Cliente>(`${this.baseUrl}/${id}/registrar-evento`, { tipo }, { headers: this.getHeaders() });
    }
}