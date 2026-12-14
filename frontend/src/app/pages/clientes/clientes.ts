import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { ClienteService } from '../../services/cliente.service';
import { PoliticaAntiNoShowService } from '../../services/politica-anti-no-show.service';
import { Cliente } from '../../models/cliente.model';
import { PoliticaAntiNoShow } from '../../models/politica-anti-no-show.model';

@Component({
    selector: 'app-clientes',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, RouterModule],
    templateUrl: './clientes.html',
    styleUrl: './clientes.scss'
})
export class ClientesComponent implements OnInit {
    private fb = inject(FormBuilder);
    private clienteService = inject(ClienteService);
    private politicaService = inject(PoliticaAntiNoShowService);

    clientes: Cliente[] = [];
    politica: PoliticaAntiNoShow | null = null;
    clienteSeleccionado: Cliente | null = null;
    mostrandoFormulario = false;
    editandoId: string | null = null;
    busqueda = '';
    cargando = false;
    mensaje = '';

    form: FormGroup = this.fb.group({
        nombre: ['', [Validators.required]],
        telefono: ['', [Validators.required]],
        email: [''],
        notas: ['']
    });

    ngOnInit(): void {
        this.cargarTodo();
    }

    get clientesFiltrados(): Cliente[] {
        const texto = this.busqueda.trim().toLowerCase();
        if (!texto) {
            return this.clientes;
        }
        return this.clientes.filter(c =>
            c.nombre.toLowerCase().includes(texto) ||
            c.telefono.toLowerCase().includes(texto)
        );
    }

    cargarTodo(): void {
        this.cargando = true;
        this.politicaService.obtener().subscribe({
            next: (politica) => {
                this.politica = politica;
            },
            error: () => {
                this.mensaje = 'No se pudo cargar la política';
            }
        });
        this.clienteService.listar().subscribe({
            next: (clientes) => {
                this.clientes = clientes;
                this.cargando = false;
            },
            error: () => {
                this.mensaje = 'No se pudo cargar los clientes';
                this.cargando = false;
            }
        });
    }

    onBuscar(event: Event): void {
        const input = event.target as HTMLInputElement;
        this.busqueda = input.value;
    }

    nuevoCliente(): void {
        this.editandoId = null;
        this.clienteSeleccionado = null;
        this.mostrandoFormulario = true;
        this.mensaje = '';
        this.form.reset({ nombre: '', telefono: '', email: '', notas: '' });
    }

    editarCliente(cliente: Cliente): void {
        this.editandoId = cliente.id;
        this.clienteSeleccionado = null;
        this.mostrandoFormulario = true;
        this.mensaje = '';
        this.form.setValue({
            nombre: cliente.nombre,
            telefono: cliente.telefono,
            email: cliente.email ?? '',
            notas: cliente.notas ?? ''
        });
    }

    cancelarFormulario(): void {
        this.mostrandoFormulario = false;
        this.editandoId = null;
        this.form.reset({ nombre: '', telefono: '', email: '', notas: '' });
    }

    guardar(): void {
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            return;
        }
        const data = {
            nombre: this.form.value.nombre,
            telefono: this.form.value.telefono,
            email: this.form.value.email ? this.form.value.email : null,
            notas: this.form.value.notas ? this.form.value.notas : null
        };
        if (this.editandoId) {
            this.clienteService.actualizar(this.editandoId, data).subscribe({
                next: (actualizado) => {
                    this.clientes = this.clientes.map(c => c.id === actualizado.id ? actualizado : c);
                    this.cancelarFormulario();
                    this.mensaje = 'Cliente actualizado';
                },
                error: () => {
                    this.mensaje = 'No se pudo actualizar el cliente';
                }
            });
        } else {
            this.clienteService.crear(data).subscribe({
                next: (creado) => {
                    this.clientes = [creado, ...this.clientes];
                    this.cancelarFormulario();
                    this.mensaje = 'Cliente creado con puntaje 100';
                },
                error: () => {
                    this.mensaje = 'No se pudo crear el cliente';
                }
            });
        }
    }

    seleccionarCliente(cliente: Cliente): void {
        this.clienteSeleccionado = cliente;
        this.mostrandoFormulario = false;
        this.mensaje = '';
    }

    cerrarFicha(): void {
        this.clienteSeleccionado = null;
    }

    registrarEvento(tipo: string): void {
        if (!this.clienteSeleccionado) {
            return;
        }
        const id = this.clienteSeleccionado.id;
        this.clienteService.registrarEvento(id, tipo).subscribe({
            next: (actualizado) => {
                this.clientes = this.clientes.map(c => c.id === actualizado.id ? actualizado : c);
                this.clienteSeleccionado = actualizado;
                this.mensaje = 'Evento registrado: ' + tipo;
            },
            error: () => {
                this.mensaje = 'No se pudo registrar el evento';
            }
        });
    }

    desactivarCliente(): void {
        if (!this.clienteSeleccionado) {
            return;
        }
        const confirmar = confirm('¿Desactivar a ' + this.clienteSeleccionado.nombre + '? No se borrará su historial.');
        if (!confirmar) {
            return;
        }
        const id = this.clienteSeleccionado.id;
        this.clienteService.desactivar(id).subscribe({
            next: () => {
                this.clientes = this.clientes.filter(c => c.id !== id);
                this.clienteSeleccionado = null;
                this.mensaje = 'Cliente desactivado';
            },
            error: () => {
                this.mensaje = 'No se pudo desactivar el cliente';
            }
        });
    }

    getColorNivel(nivel: string): string {
        if (nivel === 'CONFIABLE') {
            return 'bg-green-100 text-green-800';
        }
        if (nivel === 'ACEPTABLE') {
            return 'bg-blue-100 text-blue-800';
        }
        if (nivel === 'RIESGO') {
            return 'bg-yellow-100 text-yellow-800';
        }
        if (nivel === 'MUY_RIESGOSO') {
            return 'bg-orange-100 text-orange-800';
        }
        return 'bg-red-100 text-red-800';
    }

    getColorPuntaje(puntaje: number): string {
        if (puntaje >= 90) {
            return 'text-green-600';
        }
        if (puntaje >= 70) {
            return 'text-blue-600';
        }
        if (puntaje >= 50) {
            return 'text-yellow-600';
        }
        if (puntaje >= 30) {
            return 'text-orange-600';
        }
        return 'text-red-600';
    }

    getInicial(nombre: string): string {
        if (!nombre) {
            return '?';
        }
        return nombre.charAt(0).toUpperCase();
    }
}