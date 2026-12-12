import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { AuthService } from '../../services/auth.service';

@Component({
    selector: 'app-dashboard',
    standalone: true,
    imports: [CommonModule, MatCardModule, MatButtonModule],
    templateUrl: './dashboard.html',
    styleUrl: './dashboard.scss'
})
export class DashboardComponent implements OnInit {
    private auth = inject(AuthService);
    nombreNegocio = '';
    email = '';
    ngOnInit() {
        this.nombreNegocio = localStorage.getItem('qpuntual_negocio') || '';
        this.email = localStorage.getItem('qpuntual_email') || '';
    }
    salir() {
        this.auth.logout();
    }
}