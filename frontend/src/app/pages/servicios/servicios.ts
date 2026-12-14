import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { Servicio, ServicioService } from '../../services/servicio.service';

@Component({
    selector: 'app-servicios',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, RouterModule],
    templateUrl: './servicios.html',
    styleUrl: './servicios.scss'
})
export class ServiciosComponent implements OnInit {
    servicios: Servicio[] = [];
    form: FormGroup;
    editingId: string | null = null;
    mensaje: string = '';
    cargando: boolean = false;

    constructor(
        private fb: FormBuilder,
        private servicioService: ServicioService,
        private router: Router
    ) {
        this.form = this.fb.group({
            nombre: ['', Validators.required],
            descripcion: [''],
            duracionMinutos: [30, Validators.required],
            precio: [0, Validators.required]
        });
    }

    ngOnInit(): void {
        this.cargar();
    }

    cargar(): void {
        this.cargando = true;
        this.servicioService.listar().subscribe({
            next: (data) => {
                this.servicios = data;
                this.cargando = false;
            },
            error: () => {
                this.mensaje = 'No se pudo cargar servicios. Verifica que el backend esté corriendo y que estés logueado.';
                this.cargando = false;
            }
        });
    }

    guardar(): void {
        if (this.form.invalid) {
            this.mensaje = 'Completa nombre, duración y precio.';
            return;
        }
        const data = this.form.value;
        if (this.editingId) {
            this.servicioService.actualizar(this.editingId, data).subscribe({
                next: () => {
                    this.mensaje = 'Servicio actualizado.';
                    this.cancelarEdicion();
                    this.cargar();
                },
                error: () => this.mensaje = 'Error al actualizar.'
            });
        } else {
            this.servicioService.crear(data).subscribe({
                next: () => {
                    this.mensaje = 'Servicio creado.';
                    this.form.reset({ duracionMinutos: 30, precio: 0 });
                    this.cargar();
                },
                error: () => this.mensaje = 'Error al crear.'
            });
        }
    }

    editar(s: Servicio): void {
        this.editingId = s.id;
        this.form.patchValue({
            nombre: s.nombre,
            descripcion: s.descripcion,
            duracionMinutos: s.duracionMinutos,
            precio: s.precio
        });
        this.mensaje = '';
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    cancelarEdicion(): void {
        this.editingId = null;
        this.form.reset({ duracionMinutos: 30, precio: 0 });
    }

    eliminar(id: string): void {
        if (!confirm('¿Eliminar este servicio?')) return;
        this.servicioService.eliminar(id).subscribe({
            next: () => {
                this.mensaje = 'Servicio eliminado.';
                this.cargar();
            },
            error: () => this.mensaje = 'Error al eliminar.'
        });
    }

    volver(): void {
        this.router.navigate(['/dashboard']);
    }
}