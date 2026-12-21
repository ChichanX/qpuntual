import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { Bloqueo, BloqueoRequest } from '../models/bloqueo.model';
import { API_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class BloqueoService {
    private apiUrl = `${API_URL}/bloqueos`;

    constructor(private http: HttpClient, private authService: AuthService) { }

    private getHeaders() {
        return { headers: new HttpHeaders({ Authorization: `Bearer ${this.authService.getToken()}` }) };
    }

    listarBloqueos(): Observable<Bloqueo[]> {
        return this.http.get<Bloqueo[]>(this.apiUrl, this.getHeaders());
    }

    crearBloqueo(request: BloqueoRequest): Observable<Bloqueo> {
        return this.http.post<Bloqueo>(this.apiUrl, request, this.getHeaders());
    }

    eliminarBloqueo(id: string): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${id}`, this.getHeaders());
    }
}