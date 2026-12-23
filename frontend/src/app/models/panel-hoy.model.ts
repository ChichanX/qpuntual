import { CanalCita, EstadoCita } from './cita.model';

export interface PanelHoy {
    fecha: string;
    negocioNombre: string;
    negocioLogoUrl: string | null;
    plantillaRecordatorio: string;
    plantillaConfirmacion: string;
    resumen: ResumenPanelHoy;
    pendientes: CitaPanel[];
    citasHoy: CitaPanel[];
    citasManana: CitaPanel[];
}

export interface ResumenPanelHoy {
    pendientesConfirmar: number;
    citasHoy: number;
    confirmadasHoy: number;
    pendientesHoy: number;
    recordatoriosPendientesHoy: number;
    proximaCitaId: string | null;
    proximaCitaInicio: string | null;
}

export interface CitaPanel {
    id: string;
    clienteId: string;
    clienteNombre: string;
    clienteTelefono: string;
    clientePuntaje: number;
    nombreAtendido: string | null;
    profesionalId: string;
    profesionalNombre: string;
    servicioId: string;
    servicioNombre: string;
    fechaHoraInicio: string;
    fechaHoraFin: string;
    estado: EstadoCita;
    canal: CanalCita;
    expiraEn: string | null;
    confirmadaEn: string | null;
    recordatorioAbiertoEn: string | null;
    grupoReservaId: string | null;
    tokenPublico: string | null;
}
