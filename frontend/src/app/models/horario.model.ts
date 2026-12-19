export interface HorarioDia {
    diaSemana: number;
    activo: boolean;
    horaInicio: string;
    horaFin: string;
    horaInicioAlmuerzo: string | null;
    horaFinAlmuerzo: string | null;
    intervaloMinutos: number;
}

export interface HorarioProfesional {
    profesionalId: string;
    dias: HorarioDia[];
}

export interface ActualizarHorarioRequest {
    dias: HorarioDia[];
}