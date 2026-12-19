export type EstadoCita = 'PENDIENTE' | 'CONFIRMADA' | 'COMPLETADA' | 'NO_SHOW' | 'CANCELADA_POR_CLIENTE' | 'CANCELADA_POR_NEGOCIO';
export type CanalCita = 'ADMIN' | 'ONLINE';

export interface Cita {
    id: string;
    clienteId: string;
    clienteNombre: string;
    clienteTelefono: string;
    profesionalId: string;
    profesionalNombre: string;
    servicioId: string;
    servicioNombre: string;
    fechaHoraInicio: string;
    fechaHoraFin: string;
    estado: EstadoCita;
    canal: CanalCita;
    motivoCancelacion: string | null;
}

export interface CitaRequest {
    clienteId: string;
    profesionalId: string;
    servicioId: string;
    fechaHoraInicio: string;
    canal: CanalCita;
}

export interface CancelarCitaRequest {
    quien: 'ADMIN' | 'CLIENTE';
    motivoCancelacion: string | null;
}

export interface ReprogramarCitaRequest {
    fechaHoraInicio: string;
}

export interface SlotDisponible {
    horaInicio: string;
    fechaHoraInicio: string;
    fechaHoraFin: string;
}

export interface Disponibilidad {
    profesionalId: string;
    servicioId: string;
    fecha: string;
    slots: SlotDisponible[];
}