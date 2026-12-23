import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { API_URL } from './api.config';

export interface LogoNegocio {
    logoUrl: string | null;
}

@Injectable({ providedIn: 'root' })
export class NegocioLogoService {
    private apiUrl = `${API_URL}/mi-negocio/logo`;

    constructor(private http: HttpClient, private authService: AuthService) { }

    private getHeaders() {
        return { headers: new HttpHeaders({ Authorization: `Bearer ${this.authService.getToken()}` }) };
    }

    obtener(): Observable<LogoNegocio> {
        return this.http.get<LogoNegocio>(this.apiUrl, this.getHeaders());
    }

    actualizar(logoUrl: string): Observable<LogoNegocio> {
        return this.http.put<LogoNegocio>(this.apiUrl, { logoUrl }, this.getHeaders());
    }

    eliminar(): Observable<LogoNegocio> {
        return this.http.delete<LogoNegocio>(this.apiUrl, this.getHeaders());
    }
}
