import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { Router } from '@angular/router';
import { API_URL } from './api.config';

export interface AuthResponse {
    token: string;
    tenantId: string;
    nombre: string;
    email: string;
    rol: string;
    nombreNegocio: string;
}

export interface RegisterRequest {
    nombreNegocio: string;
    slug: string;
    nombreAdmin: string;
    email: string;
    password: string;
    telefono: string;
}

export interface LoginRequest {
    email: string;
    password: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
    private http = inject(HttpClient);
    private router = inject(Router);
    private apiUrl = `${API_URL}/auth`;
    private tokenKey = 'qpuntual_token';
    private nombreNegocioSubject = new BehaviorSubject<string>(localStorage.getItem('qpuntual_negocio') || '');
    nombreNegocio$ = this.nombreNegocioSubject.asObservable();

    register(data: RegisterRequest): Observable<AuthResponse> {
        return this.http.post<AuthResponse>(`${this.apiUrl}/register`, data).pipe(
            tap(res => this.guardarSesion(res))
        );
    }

    login(data: LoginRequest): Observable<AuthResponse> {
        return this.http.post<AuthResponse>(`${this.apiUrl}/login`, data).pipe(
            tap(res => this.guardarSesion(res))
        );
    }

    private guardarSesion(res: AuthResponse) {
        localStorage.setItem(this.tokenKey, res.token);
        localStorage.setItem('qpuntual_negocio', res.nombreNegocio);
        localStorage.setItem('qpuntual_email', res.email);
        localStorage.setItem('qpuntual_rol', res.rol);
        this.nombreNegocioSubject.next(res.nombreNegocio);
    }

    logout() {
        localStorage.clear();
        this.nombreNegocioSubject.next('');
        this.router.navigate(['/login']);
    }

    getToken(): string | null {
        return localStorage.getItem(this.tokenKey);
    }

    getNombreNegocio(): string | null {
        return localStorage.getItem('qpuntual_negocio');
    }

    getEmail(): string | null {
        return localStorage.getItem('qpuntual_email');
    }

    getRol(): string | null {
        return localStorage.getItem('qpuntual_rol');
    }

    estaLogueado(): boolean {
        return !!this.getToken();
    }
}