export interface Cliente {
    id: string;
    nombre: string;
    telefono: string;
    email: string | null;
    notas: string | null;
    activo: boolean;
    totalCitas: number;
    citasCompletadas: number;
    citasNoShow: number;
    citasCanceladas: number;
    puntaje: number;
    nivel: string;
    accionRecomendada: string;
}