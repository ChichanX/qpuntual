import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { PoliticaAntiNoShow } from '../models/politica-anti-no-show.model';
import { API_URL } from './api.config';

@Injectable({
    providedIn: 'root'
})
export class PoliticaAntiNoShowService {
    private http = inject(HttpClient);
    private authService = inject(AuthService);
    private apiUrl = `${API_URL}/politica-anti-no-show`;

    private getHeaders(): HttpHeaders {
        return new HttpHeaders({
            Authorization: `Bearer ${this.authService.getToken()}`
        });
    }

    obtener(): Observable<PoliticaAntiNoShow> {
        return this.http.get<PoliticaAntiNoShow>(this.apiUrl, { headers: this.getHeaders() });
    }
}