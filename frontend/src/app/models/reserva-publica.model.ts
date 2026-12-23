export interface NegocioPublico {
    nombreNegocio: string;
    slug: string;
    telefono: string | null;
    logoUrl: string | null;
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
    nombreAtendido: string | null;
    claveIdempotencia: string;
    grupoReservaId: string | null;
}

export interface ReservaPublicaCreada {
    citaId: string;
    estado: string;
    negocioNombre: string;
    negocioTelefono: string | null;
    servicioNombre: string;
    profesionalNombre: string;
    fechaHoraInicio: string;
    fechaHoraFin: string;
    clienteNombre: string;
    nombreAtendido: string | null;
    tokenPublico: string;
    expiraEn: string | null;
    grupoReservaId: string | null;
}

export interface ReservaPublicaEstado {
    citaId: string;
    estado: string;
    negocioNombre: string;
    negocioTelefono: string | null;
    servicioNombre: string;
    profesionalNombre: string;
    fechaHoraInicio: string;
    fechaHoraFin: string;
    clienteNombre: string;
    nombreAtendido: string | null;
    expiraEn: string | null;
    puedeCancelar: boolean;
    negocioSlug: string;
    clienteTelefono: string;
    negocioLogoUrl: string | null;
}

export interface ReservaGuardada {
    slug: string;
    tokenPublico: string;
    negocioNombre: string;
    servicioNombre: string;
    profesionalNombre: string;
    fechaHoraInicio: string;
    fechaHoraFin: string;
    clienteNombre: string;
    nombreAtendido: string | null;
    estado: string;
    guardadaEn: string;
}

export interface MiNegocio {
    nombreNegocio: string;
    slug: string;
    telefono: string | null;
    logoUrl?: string | null;
}
