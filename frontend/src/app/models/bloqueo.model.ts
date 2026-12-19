export type TipoBloqueo = 'PROFESIONAL' | 'TENANT';
export type MotivoBloqueo = 'VACACIONES' | 'PERMISO' | 'CAPACITACION' | 'ARREGLO_LOCAL' | 'CALAMIDAD' | 'OTRO';

export interface Bloqueo {
    id: string;
    tipo: TipoBloqueo;
    profesionalId: string | null;
    profesionalNombre: string | null;
    fechaInicio: string;
    fechaFin: string;
    horaInicio: string | null;
    horaFin: string | null;
    motivo: MotivoBloqueo;
    notas: string | null;
}

export interface BloqueoRequest {
    tipo: TipoBloqueo;
    profesionalId: string | null;
    fechaInicio: string;
    fechaFin: string;
    horaInicio: string | null;
    horaFin: string | null;
    motivo: MotivoBloqueo;
    notas: string | null;
}