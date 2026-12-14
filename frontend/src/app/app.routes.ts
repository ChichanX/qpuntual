import { Routes } from '@angular/router';
import { LoginComponent } from './pages/login/login';
import { RegisterComponent } from './pages/register/register';
import { DashboardComponent } from './pages/dashboard/dashboard';
import { ServiciosComponent } from './pages/servicios/servicios';
import { ProfesionalesComponent } from './pages/profesionales/profesionales';
import { ClientesComponent } from './pages/clientes/clientes';

export const routes: Routes = [
    { path: '', redirectTo: 'login', pathMatch: 'full' },
    { path: 'login', component: LoginComponent },
    { path: 'register', component: RegisterComponent },
    { path: 'dashboard', component: DashboardComponent },
    { path: 'servicios', component: ServiciosComponent },
    { path: 'profesionales', component: ProfesionalesComponent },
    { path: 'clientes', component: ClientesComponent },
    { path: '**', redirectTo: 'login' },
];