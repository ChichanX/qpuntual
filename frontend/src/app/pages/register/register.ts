import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
    selector: 'app-register',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, RouterLink],
    templateUrl: './register.html',
    styleUrl: './register.scss'
})
export class RegisterComponent {
    private fb = inject(FormBuilder);
    private auth = inject(AuthService);
    private router = inject(Router);
    cargando = false;
    error = '';
    form = this.fb.group({
        nombreNegocio: ['', [Validators.required]],
        slug: ['', [Validators.required, Validators.pattern(/^[a-z0-9-]+$/)]],
        nombreAdmin: ['', [Validators.required]],
        email: ['', [Validators.required, Validators.email]],
        password: ['', [Validators.required, Validators.minLength(8)]],
        telefono: ['']
    });

    registrar() {
        if (this.form.invalid) return;
        this.cargando = true;
        this.error = '';
        this.auth.register(this.form.value as any).subscribe({
            next: () => {
                this.cargando = false;
                this.router.navigate(['/dashboard']);
            },
            error: (e) => {
                this.cargando = false;
                this.error = 'No se pudo crear. Si el correo o el slug ya existen, usa otros.';
            }
        });
    }
}