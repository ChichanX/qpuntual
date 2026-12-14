export interface PoliticaAntiNoShow {
    id: string;
    puntajeInicial: number;
    bonificacionAsistencia: number;
    penalizacionNoShow: number;
    penalizacionCancelado: number;
    umbralConfiable: number;
    umbralAceptable: number;
    umbralRiesgo: number;
    umbralMuyRiesgoso: number;
}