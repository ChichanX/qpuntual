import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api.config';
import { AuthService } from './auth.service';
import { PanelHoy } from '../models/panel-hoy.model';

@Injectable({ providedIn: 'root' })
export class PanelHoyService {
    private http = inject(HttpClient);
    private auth = inject(AuthService);
    private apiUrl = `${API_URL}/panel-hoy`;

    obtener(): Observable<PanelHoy> {
        const headers = new HttpHeaders({ Authorization: `Bearer ${this.auth.getToken()}` });
        return this.http.get<PanelHoy>(this.apiUrl, { headers });
    }
}
