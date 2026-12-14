import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
    selector: 'app-dashboard',
    standalone: true,
    imports: [CommonModule, MatCardModule, MatButtonModule, RouterModule],
    templateUrl: './dashboard.html',
    styleUrl: './dashboard.scss'
})
export class DashboardComponent implements OnInit {
    private auth = inject(AuthService);
    nombreNegocio = '';
    email = '';

    ngOnInit() {
        this.nombreNegocio = this.auth.getNombreNegocio() || '';
        this.email = this.auth.getEmail() || '';
        this.auth.nombreNegocio$.subscribe(n => {
            if (n) this.nombreNegocio = n;
        });
    }

    salir() {
        this.auth.logout();
    }
}