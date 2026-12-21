import { Component, inject, OnInit } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { NegocioService } from '../../services/negocio.service';

@Component({
    selector: 'app-dashboard',
    standalone: true,
    imports: [MatCardModule, MatButtonModule, RouterModule],
    templateUrl: './dashboard.html',
    styleUrl: './dashboard.scss'
})
export class DashboardComponent implements OnInit {
    private auth = inject(AuthService);
    private negocioService = inject(NegocioService);
    nombreNegocio = '';
    email = '';
    linkReserva = '';
    errorLink = '';
    copiado = false;

    ngOnInit() {
        this.nombreNegocio = this.auth.getNombreNegocio() || '';
        this.email = this.auth.getEmail() || '';
        this.auth.nombreNegocio$.subscribe(n => {
            if (n) this.nombreNegocio = n;
        });
        this.cargarLink();
    }

    cargarLink() {
        this.negocioService.miNegocio().subscribe({
            next: (negocio) => {
                this.linkReserva = `${window.location.origin}/r/${negocio.slug}`;
            },
            error: () => {
                this.errorLink = 'No se pudo cargar tu link de reservas. Recarga la página.';
            }
        });
    }

    async copiarLink() {
        if (!this.linkReserva) return;
        try {
            await navigator.clipboard.writeText(this.linkReserva);
            this.copiado = true;
            this.errorLink = '';
            setTimeout(() => this.copiado = false, 2500);
        } catch {
            this.errorLink = 'No se pudo copiar automáticamente. Mantén presionado el link para copiarlo.';
        }
    }

    salir() {
        this.auth.logout();
    }
}