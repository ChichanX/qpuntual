import { Routes } from '@angular/router';
import { LoginComponent } from './pages/login/login';
import { RegisterComponent } from './pages/register/register';
import { DashboardComponent } from './pages/dashboard/dashboard';
import { ServiciosComponent } from './pages/servicios/servicios';
import { ProfesionalesComponent } from './pages/profesionales/profesionales';
import { ClientesComponent } from './pages/clientes/clientes';
import { CitasComponent } from './pages/citas/citas';
import { HorariosComponent } from './pages/horarios/horarios';
import { BloqueosComponent } from './pages/bloqueos/bloqueos';
import { ReservaPublicaComponent } from './pages/reserva-publica/reserva-publica';
import { EstadoReservaComponent } from './pages/estado-reserva/estado-reserva';

export const routes: Routes = [
    { path: '', redirectTo: 'login', pathMatch: 'full' },
    { path: 'login', component: LoginComponent },
    { path: 'register', component: RegisterComponent },
    { path: 'dashboard', component: DashboardComponent },
    { path: 'servicios', component: ServiciosComponent },
    { path: 'profesionales', component: ProfesionalesComponent },
    { path: 'clientes', component: ClientesComponent },
    { path: 'citas', component: CitasComponent },
    { path: 'horarios', component: HorariosComponent },
    { path: 'bloqueos', component: BloqueosComponent },
    { path: 'r/:slug', component: ReservaPublicaComponent },
    { path: 'reserva/:token', component: EstadoReservaComponent },
    { path: '**', redirectTo: 'login' },
];
