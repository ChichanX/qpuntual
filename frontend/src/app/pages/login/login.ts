import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
    selector: 'app-login',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, RouterLink],
    templateUrl: './login.html',
    styleUrl: './login.scss'
})
export class LoginComponent {
    private fb = inject(FormBuilder);
    private auth = inject(AuthService);
    private router = inject(Router);
    cargando = false;
    error = '';
    form = this.fb.group({
        email: ['', [Validators.required, Validators.email]],
        password: ['', [Validators.required]]
    });

    entrar() {
        if (this.form.invalid) return;
        this.cargando = true;
        this.error = '';
        this.auth.login(this.form.value as any).subscribe({
            next: () => {
                this.cargando = false;
                this.router.navigate(['/dashboard']);
            },
            error: () => {
                this.cargando = false;
                this.error = 'Email o clave incorrectos. Revisa y vuelve a intentar.';
            }
        });
    }
}