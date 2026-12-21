export interface NegocioPublico {
    nombreNegocio: string;
    slug: string;
    telefono: string | null;
}

export interface ServicioPublico {
    id: string;
    nombre: string;
    descripcion: string | null;
    duracionMinutos: number;
    precio: number;
}

export interface ProfesionalPublico {
    id: string;
    nombre: string;
    especialidad: string | null;
    fotoUrl: string | null;
}

export interface ReservaPublica {
    negocio: NegocioPublico;
    servicios: ServicioPublico[];
    profesionales: ProfesionalPublico[];
}

export interface SlotPublico {
    horaInicio: string;
    fechaHoraInicio: string;
    fechaHoraFin: string;
}

export interface DisponibilidadPublica {
    profesionalId: string;
    servicioId: string;
    fecha: string;
    slots: SlotPublico[];
}

export interface ReservaPublicaRequest {
    servicioId: string;
    profesionalId: string;
    fechaHoraInicio: string;
    clienteNombre: string;
    clienteTelefono: string;
}

export interface ReservaPublicaCreada {
    citaId: string;
    estado: string;
    negocioNombre: string;
    servicioNombre: string;
    profesionalNombre: string;
    fechaHoraInicio: string;
    fechaHoraFin: string;
    clienteNombre: string;
}

export interface MiNegocio {
    nombreNegocio: string;
    slug: string;
    telefono: string | null;
}