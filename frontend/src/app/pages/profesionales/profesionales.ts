import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { Profesional, ProfesionalService } from '../../services/profesional.service';

@Component({
    selector: 'app-profesionales',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, RouterModule],
    templateUrl: './profesionales.html',
    styleUrl: './profesionales.scss'
})
export class ProfesionalesComponent implements OnInit {
    profesionales: Profesional[] = [];
    form: FormGroup;
    editingId: string | null = null;
    mensaje: string = '';
    cargando: boolean = false;
    previewFoto: string = '';
    nombreArchivo: string = '';

    constructor(
        private fb: FormBuilder,
        private profesionalService: ProfesionalService,
        private router: Router
    ) {
        this.form = this.fb.group({
            nombre: ['', Validators.required],
            especialidad: ['', Validators.required],
            telefono: [''],
            fotoUrl: ['']
        });
    }

    ngOnInit(): void {
        this.cargar();
    }

    cargar(): void {
        this.cargando = true;
        this.profesionalService.listar().subscribe({
            next: (data) => {
                this.profesionales = data;
                this.cargando = false;
            },
            error: () => {
                this.mensaje = 'No se pudo cargar profesionales. Verifica backend y login.';
                this.cargando = false;
            }
        });
    }

    onFileSelected(event: Event): void {
        const input = event.target as HTMLInputElement;
        const file = input.files?.[0];
        if (!file) return;

        if (!file.type.startsWith('image/')) {
            this.mensaje = 'Solo se permiten imágenes JPG, PNG o WebP.';
            return;
        }

        if (file.size > 1024 * 1024) {
            this.mensaje = 'La foto es muy grande. Elige una de menos de 1 MB.';
            return;
        }

        this.nombreArchivo = file.name;
        const reader = new FileReader();
        reader.onload = () => {
            const base64 = reader.result as string;
            this.previewFoto = base64;
            this.form.patchValue({ fotoUrl: base64 });
            this.mensaje = '';
        };
        reader.readAsDataURL(file);
    }

    guardar(): void {
        if (this.form.invalid) {
            this.mensaje = 'Completa nombre y especialidad.';
            return;
        }
        const data = this.form.value;
        if (this.editingId) {
            this.profesionalService.actualizar(this.editingId, data).subscribe({
                next: () => {
                    this.mensaje = 'Profesional actualizado.';
                    this.cancelarEdicion();
                    this.cargar();
                },
                error: () => this.mensaje = 'Error al actualizar.'
            });
        } else {
            this.profesionalService.crear(data).subscribe({
                next: () => {
                    this.mensaje = 'Profesional creado.';
                    this.cancelarEdicion();
                    this.cargar();
                },
                error: () => this.mensaje = 'Error al crear.'
            });
        }
    }

    editar(p: Profesional): void {
        this.editingId = p.id;
        this.previewFoto = p.fotoUrl || '';
        this.nombreArchivo = p.fotoUrl ? 'Foto actual guardada' : '';
        this.form.patchValue({
            nombre: p.nombre,
            especialidad: p.especialidad,
            telefono: p.telefono,
            fotoUrl: p.fotoUrl
        });
        this.mensaje = '';
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    cancelarEdicion(): void {
        this.editingId = null;
        this.previewFoto = '';
        this.nombreArchivo = '';
        this.form.reset();
    }

    eliminar(id: string): void {
        if (!confirm('¿Eliminar este profesional?')) return;
        this.profesionalService.eliminar(id).subscribe({
            next: () => {
                this.mensaje = 'Profesional eliminado.';
                this.cargar();
            },
            error: () => this.mensaje = 'Error al eliminar.'
        });
    }

    getFoto(p: Profesional): string {
        if (p.fotoUrl) return p.fotoUrl;
        return 'https://ui-avatars.com/api/?name=' + encodeURIComponent(p.nombre) + '&background=2563eb&color=fff';
    }

    volver(): void {
        this.router.navigate(['/dashboard']);
    }
}