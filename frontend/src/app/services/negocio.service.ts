import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api.config';
import { AuthService } from './auth.service';
import { MiNegocio } from '../models/reserva-publica.model';

@Injectable({ providedIn: 'root' })
export class NegocioService {
    private http = inject(HttpClient);
    private authService = inject(AuthService);
    private apiUrl = `${API_URL}/mi-negocio`;

    miNegocio(): Observable<MiNegocio> {
        const headers = new HttpHeaders({
            Authorization: `Bearer ${this.authService.getToken()}`
        });
        return this.http.get<MiNegocio>(this.apiUrl, { headers });
    }
}