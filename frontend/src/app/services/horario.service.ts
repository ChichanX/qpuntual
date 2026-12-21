import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { ActualizarHorarioRequest, HorarioProfesional } from '../models/horario.model';
import { API_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class HorarioService {
    private apiUrl = `${API_URL}/horarios`;

    constructor(private http: HttpClient, private authService: AuthService) { }

    private getHeaders() {
        return { headers: new HttpHeaders({ Authorization: `Bearer ${this.authService.getToken()}` }) };
    }

    obtenerHorario(profesionalId: string): Observable<HorarioProfesional> {
        return this.http.get<HorarioProfesional>(`${this.apiUrl}/profesional/${profesionalId}`, this.getHeaders());
    }

    actualizarHorario(profesionalId: string, request: ActualizarHorarioRequest): Observable<HorarioProfesional> {
        return this.http.put<HorarioProfesional>(`${this.apiUrl}/profesional/${profesionalId}`, request, this.getHeaders());
    }
}