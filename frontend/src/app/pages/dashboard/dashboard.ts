import { Component, OnDestroy, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { NegocioService } from '../../services/negocio.service';
import { PanelHoyService } from '../../services/panel-hoy.service';
import { CitaService } from '../../services/cita.service';
import { NegocioLogoService } from '../../services/negocio-logo.service';
import { CitaPanel, PanelHoy } from '../../models/panel-hoy.model';
import QRCode from 'qrcode';

@Component({
    selector: 'app-dashboard',
    standalone: true,
    imports: [CommonModule, RouterModule],
    templateUrl: './dashboard.html',
    styleUrl: './dashboard.scss'
})
export class DashboardComponent implements OnInit, OnDestroy {
    private auth = inject(AuthService);
    private negocioService = inject(NegocioService);
    private panelService = inject(PanelHoyService);
    private citaService = inject(CitaService);
    private negocioLogoService = inject(NegocioLogoService);

    nombreNegocio = '';
    email = '';
    linkReserva = '';
    slugNegocio = '';
    errorLink = '';
    copiado = false;
    qrDataUrl = '';
    generandoQr = false;
    compartiendoQr = false;
    logoNegocio = '';
    subiendoLogo = false;
    mensajeLogo = '';
    errorLogo = '';

    panel: PanelHoy | null = null;
    cargandoPanel = true;
    actualizando = false;
    errorPanel = '';
    mensaje = '';
    ultimaActualizacion: Date | null = null;
    ultimaConfirmada: CitaPanel | null = null;
    ultimasConfirmadas: CitaPanel[] = [];
    avisoConfirmacionAbierto = false;
    avisosActivados = false;

    private intervalo: ReturnType<typeof setInterval> | null = null;
    private pendientesAnteriores: number | null = null;
    private tituloOriginal = '';
    private accionesEnCurso = new Set<string>();

    private alVolver = (): void => {
        if (document.visibilityState === 'visible') {
            this.cargarPanel(false);
        }
    };

    ngOnInit(): void {
        this.tituloOriginal = document.title;
        this.nombreNegocio = this.auth.getNombreNegocio() || '';
        this.email = this.auth.getEmail() || '';
        this.auth.nombreNegocio$.subscribe(n => {
            if (n) this.nombreNegocio = n;
        });
        this.avisosActivados = 'Notification' in window && Notification.permission === 'granted';
        this.cargarLink();
        this.cargarPanel(true);
        this.intervalo = setInterval(() => {
            if (document.visibilityState === 'visible') {
                this.cargarPanel(false);
            }
        }, 30000);
        document.addEventListener('visibilitychange', this.alVolver);
        window.addEventListener('focus', this.alVolver);
    }

    ngOnDestroy(): void {
        if (this.intervalo) clearInterval(this.intervalo);
        document.removeEventListener('visibilitychange', this.alVolver);
        window.removeEventListener('focus', this.alVolver);
        document.title = this.tituloOriginal;
    }

    cargarPanel(primeraVez: boolean): void {
        if (this.actualizando) return;
        this.actualizando = true;
        if (primeraVez) this.cargandoPanel = true;
        this.panelService.obtener().subscribe({
            next: (panel) => {
                const pendientes = panel.resumen.pendientesConfirmar;
                if (this.pendientesAnteriores !== null && pendientes > this.pendientesAnteriores) {
                    this.avisarNuevaReserva(pendientes);
                }
                this.pendientesAnteriores = pendientes;
                this.panel = panel;
                this.nombreNegocio = panel.negocioNombre || this.nombreNegocio;
                this.logoNegocio = panel.negocioLogoUrl || '';
                this.errorPanel = '';
                this.cargandoPanel = false;
                this.actualizando = false;
                this.ultimaActualizacion = new Date();
                document.title = pendientes > 0
                    ? `(${pendientes}) Por confirmar · QPuntual`
                    : this.tituloOriginal;
            },
            error: (err) => {
                this.cargandoPanel = false;
                this.actualizando = false;
                this.errorPanel = err?.error?.mensaje
                    || 'No se pudo cargar el Panel Hoy. Revisa que el backend esté encendido.';
            }
        });
    }

    async activarAvisos(): Promise<void> {
        if (!('Notification' in window)) {
            this.mensaje = 'Este navegador no permite avisos. La alerta roja aparecerá aquí cada 30 segundos.';
            return;
        }
        const permiso = await Notification.requestPermission();
        this.avisosActivados = permiso === 'granted';
        this.mensaje = this.avisosActivados
            ? 'Avisos activados. Te avisaremos cuando entre una reserva nueva.'
            : 'No se activaron los avisos. La alerta roja seguirá apareciendo aquí.';
    }

    confirmar(cita: CitaPanel): void {
        if (this.ocupada(cita.id)) return;
        this.accionesEnCurso.add(cita.id);
        this.mensaje = '';
        this.citaService.confirmarCita(cita.id).subscribe({
            next: () => {
                this.accionesEnCurso.delete(cita.id);
                this.ultimaConfirmada = this.esFutura(cita) ? { ...cita, estado: 'CONFIRMADA' } : null;
                this.ultimasConfirmadas = this.ultimaConfirmada ? [this.ultimaConfirmada] : [];
                this.avisoConfirmacionAbierto = false;
                this.mensaje = this.esFutura(cita)
                    ? `Cita de ${this.nombreAtendido(cita)} confirmada.`
                    : `Cita de ${this.nombreAtendido(cita)} marcada como confirmada.`;
                this.cargarPanel(false);
            },
            error: (err) => {
                this.accionesEnCurso.delete(cita.id);
                this.errorPanel = err?.error?.mensaje || 'No se pudo confirmar la cita.';
                this.cargarPanel(false);
            }
        });
    }

    confirmarGrupo(cita: CitaPanel): void {
        if (!cita.grupoReservaId || this.ocupada(cita.id)) return;
        this.accionesEnCurso.add(cita.id);
        this.mensaje = '';
        this.citaService.confirmarGrupo(cita.grupoReservaId).subscribe({
            next: (citas) => {
                this.accionesEnCurso.delete(cita.id);
                const grupo = (this.panel?.pendientes || [])
                    .filter(c => c.grupoReservaId === cita.grupoReservaId && this.esFutura(c));
                this.ultimasConfirmadas = grupo.map(c => ({ ...c, estado: 'CONFIRMADA' as const }));
                this.ultimaConfirmada = this.ultimasConfirmadas[0]
                    || (this.esFutura(cita) ? { ...cita, estado: 'CONFIRMADA' } : null);
                if (this.ultimasConfirmadas.length === 0 && this.ultimaConfirmada) {
                    this.ultimasConfirmadas = [this.ultimaConfirmada];
                }
                this.avisoConfirmacionAbierto = false;
                this.mensaje = `${citas.length} citas del grupo confirmadas.`;
                this.cargarPanel(false);
            },
            error: (err) => {
                this.accionesEnCurso.delete(cita.id);
                this.errorPanel = err?.error?.mensaje || 'No se pudo confirmar el grupo.';
                this.cargarPanel(false);
            }
        });
    }

    rechazar(cita: CitaPanel): void {
        if (this.ocupada(cita.id)) return;
        const ok = window.confirm(
            `¿Rechazar la reserva de ${this.nombreAtendido(cita)} del ${this.fechaCorta(cita.fechaHoraInicio)} a las ${this.hora(cita.fechaHoraInicio)}? El horario quedará libre.`);
        if (!ok) return;
        this.accionesEnCurso.add(cita.id);
        this.mensaje = '';
        this.citaService.rechazarCita(cita.id).subscribe({
            next: () => {
                this.accionesEnCurso.delete(cita.id);
                this.ultimaConfirmada = null;
                this.ultimasConfirmadas = [];
                this.avisoConfirmacionAbierto = false;
                this.mensaje = 'Reserva rechazada. El horario ya está libre.';
                this.cargarPanel(false);
            },
            error: (err) => {
                this.accionesEnCurso.delete(cita.id);
                this.errorPanel = err?.error?.mensaje || 'No se pudo rechazar la reserva.';
                this.cargarPanel(false);
            }
        });
    }

    marcarAvisoConfirmacionAbierto(): void {
        // wa.me cannot tell QPuntual whether the user pressed Send in WhatsApp.
        this.avisoConfirmacionAbierto = true;
    }

    cerrarMensaje(): void {
        this.mensaje = '';
        this.ultimaConfirmada = null;
        this.ultimasConfirmadas = [];
        this.avisoConfirmacionAbierto = false;
    }

    cerrarError(): void {
        this.errorPanel = '';
    }

    enviarRecordatorio(cita: CitaPanel): void {
        if (!this.panel) return;
        const url = this.whatsappUrl(cita.clienteTelefono,
            this.aplicarPlantilla(this.panel.plantillaRecordatorio, cita));
        window.open(url, '_blank');
        this.citaService.marcarRecordatorioAbierto(cita.id).subscribe({
            next: () => this.cargarPanel(false),
            error: () => {
                this.mensaje = 'WhatsApp se abrió, pero no se pudo marcar el recordatorio como enviado.';
            }
        });
    }

    whatsappPendiente(cita: CitaPanel): string {
        const link = this.linkEstadoCita(cita);
        const texto = `Hola ${cita.clienteNombre}, soy de ${this.nombreNegocio}. `
            + `Recibimos tu reserva para ${this.nombreAtendido(cita)}: ${cita.servicioNombre} `
            + `con ${cita.profesionalNombre} el ${this.fechaCorta(cita.fechaHoraInicio)} `
            + `a las ${this.hora(cita.fechaHoraInicio)}. Te confirmamos en un momento.`
            + (link ? `\nRevisa el estado aquí: ${link}` : '');
        return this.whatsappUrl(cita.clienteTelefono, texto);
    }

    whatsappConfirmacion(cita: CitaPanel): string {
        if (!this.panel) return '#';
        if (this.ultimasConfirmadas.length > 1) {
            const lineas = this.ultimasConfirmadas.map(c => {
                const link = this.linkEstadoCita(c);
                return `- ${this.nombreAtendido(c)}: ${c.servicioNombre} con ${c.profesionalNombre} `
                    + `el ${this.fechaCorta(c.fechaHoraInicio)} a las ${this.hora(c.fechaHoraInicio)}.`
                    + (link ? ` ${link}` : '');
            }).join('\n');
            const texto = `Hola ${cita.clienteNombre}, tus citas en ${this.nombreNegocio} quedaron confirmadas:\n`
                + `${lineas}\nSi necesitas cancelar alguna, entra a su link.`;
            return this.whatsappUrl(cita.clienteTelefono, texto);
        }
        return this.whatsappUrl(cita.clienteTelefono,
            this.aplicarPlantilla(this.panel.plantillaConfirmacion, cita));
    }

    cantidadGrupo(cita: CitaPanel): number {
        if (!this.panel || !cita.grupoReservaId) return 1;
        return this.panel.pendientes.filter(c => c.grupoReservaId === cita.grupoReservaId).length;
    }

    esFutura(cita: CitaPanel): boolean {
        return new Date(cita.fechaHoraInicio).getTime() > Date.now();
    }

    ocupada(id: string): boolean {
        return this.accionesEnCurso.has(id);
    }

    nombreAtendido(cita: CitaPanel): string {
        return cita.nombreAtendido || cita.clienteNombre;
    }

    esParaOtraPersona(cita: CitaPanel): boolean {
        return !!cita.nombreAtendido
            && cita.nombreAtendido.trim().toLowerCase() !== cita.clienteNombre.trim().toLowerCase();
    }

    venceLabel(cita: CitaPanel): string {
        if (!cita.expiraEn) return 'Sin vencimiento';
        const minutos = Math.round((new Date(cita.expiraEn).getTime() - Date.now()) / 60000);
        if (minutos <= 0) return 'Vence ahora';
        if (minutos < 60) return `Vence en ${minutos} min`;
        const horas = Math.floor(minutos / 60);
        const resto = minutos % 60;
        return resto === 0 ? `Vence en ${horas} h` : `Vence en ${horas} h ${resto} min`;
    }

    vencePronto(cita: CitaPanel): boolean {
        if (!cita.expiraEn) return false;
        return new Date(cita.expiraEn).getTime() - Date.now() < 60 * 60000;
    }

    fechaHoyLabel(): string {
        const texto = new Date().toLocaleDateString('es-EC',
            { weekday: 'long', day: 'numeric', month: 'long' });
        return texto.charAt(0).toUpperCase() + texto.slice(1);
    }

    fechaCorta(fechaHora: string): string {
        const texto = new Date(fechaHora).toLocaleDateString('es-EC',
            { weekday: 'short', day: 'numeric', month: 'short' });
        return texto.replace('.', '');
    }

    hora(fechaHora: string): string {
        return fechaHora.substring(11, 16);
    }

    horaActualizacion(): string {
        if (!this.ultimaActualizacion) return '';
        return this.ultimaActualizacion.toLocaleTimeString('es-EC',
            { hour: '2-digit', minute: '2-digit', second: '2-digit' });
    }

    estadoLabel(cita: CitaPanel): string {
        if (cita.estado === 'PENDIENTE') return 'Por confirmar';
        if (cita.estado === 'CONFIRMADA') return 'Confirmada';
        if (cita.estado === 'COMPLETADA') return 'Completada';
        if (cita.estado === 'NO_SHOW') return 'No vino';
        return cita.estado;
    }

    scoreLabel(cita: CitaPanel): string {
        if (cita.clientePuntaje >= 90) return 'Confiable';
        if (cita.clientePuntaje >= 70) return 'Aceptable';
        if (cita.clientePuntaje >= 50) return 'Riesgo';
        return 'Muy riesgoso';
    }

    scoreClase(cita: CitaPanel): string {
        if (cita.clientePuntaje >= 90) return 'bg-green-100 text-green-800';
        if (cita.clientePuntaje >= 70) return 'bg-blue-100 text-blue-800';
        if (cita.clientePuntaje >= 50) return 'bg-amber-100 text-amber-800';
        return 'bg-red-100 text-red-800';
    }

    inicialesNegocio(): string {
        const palabras = (this.nombreNegocio || 'Mi negocio').trim().split(/\s+/).filter(Boolean);
        return palabras.slice(0, 2).map(p => p.charAt(0).toUpperCase()).join('') || 'Q';
    }

    async seleccionarLogo(event: Event): Promise<void> {
        const input = event.target as HTMLInputElement;
        const archivo = input.files?.[0];
        input.value = '';
        if (!archivo || this.subiendoLogo) return;
        this.mensajeLogo = '';
        this.errorLogo = '';
        if (!['image/png', 'image/jpeg', 'image/webp'].includes(archivo.type)) {
            this.errorLogo = 'Elige una imagen PNG, JPG o WebP.';
            return;
        }
        if (archivo.size > 10 * 1024 * 1024) {
            this.errorLogo = 'La imagen es demasiado grande. Elige una de menos de 10 MB.';
            return;
        }
        this.subiendoLogo = true;
        try {
            const logoUrl = await this.procesarLogo(archivo);
            this.negocioLogoService.actualizar(logoUrl).subscribe({
                next: (respuesta) => {
                    this.logoNegocio = respuesta.logoUrl || '';
                    if (this.panel) this.panel.negocioLogoUrl = respuesta.logoUrl;
                    this.subiendoLogo = false;
                    this.mensajeLogo = '✓ Logo guardado. Ya se ve en tu página de reservas.';
                },
                error: (err) => {
                    this.subiendoLogo = false;
                    this.errorLogo = err?.error?.mensaje || 'No se pudo guardar el logo. Intenta otra vez.';
                }
            });
        } catch {
            this.subiendoLogo = false;
            this.errorLogo = 'No pudimos preparar esa imagen. Prueba con otro logo más simple.';
        }
    }

    quitarLogo(): void {
        if (!this.logoNegocio || this.subiendoLogo) return;
        const ok = window.confirm('¿Quitar el logo de tu negocio? Se verá solo el nombre con sus iniciales.');
        if (!ok) return;
        this.subiendoLogo = true;
        this.mensajeLogo = '';
        this.errorLogo = '';
        this.negocioLogoService.eliminar().subscribe({
            next: () => {
                this.logoNegocio = '';
                if (this.panel) this.panel.negocioLogoUrl = null;
                this.subiendoLogo = false;
                this.mensajeLogo = 'Logo quitado.';
            },
            error: (err) => {
                this.subiendoLogo = false;
                this.errorLogo = err?.error?.mensaje || 'No se pudo quitar el logo.';
            }
        });
    }

    private async procesarLogo(archivo: File): Promise<string> {
        const url = URL.createObjectURL(archivo);
        try {
            const imagen = await this.cargarImagen(url);
            if (!imagen.naturalWidth || !imagen.naturalHeight) throw new Error('invalid-image');
            for (const maximo of [512, 384, 256]) {
                const escala = Math.min(1, maximo / Math.max(imagen.naturalWidth, imagen.naturalHeight));
                const canvas = document.createElement('canvas');
                canvas.width = Math.max(1, Math.round(imagen.naturalWidth * escala));
                canvas.height = Math.max(1, Math.round(imagen.naturalHeight * escala));
                const ctx = canvas.getContext('2d');
                if (!ctx) throw new Error('no-canvas');
                ctx.drawImage(imagen, 0, 0, canvas.width, canvas.height);
                const dataUrl = canvas.toDataURL('image/webp', 0.88);
                if (dataUrl.length <= 850_000) return dataUrl;
            }
            throw new Error('logo-too-heavy');
        } finally {
            URL.revokeObjectURL(url);
        }
    }

    cargarLink(): void {
        this.negocioService.miNegocio().subscribe({
            next: (negocio) => {
                this.slugNegocio = negocio.slug;
                this.linkReserva = `${window.location.origin}/r/${negocio.slug}`;
                void this.generarQr();
            },
            error: () => {
                this.errorLink = 'No se pudo cargar tu link de reservas. Recarga la página.';
            }
        });
    }

    async generarQr(): Promise<void> {
        if (!this.linkReserva) return;
        this.generandoQr = true;
        try {
            this.qrDataUrl = await QRCode.toDataURL(this.linkReserva, {
                width: 720,
                margin: 2,
                errorCorrectionLevel: 'M',
                color: { dark: '#111827', light: '#ffffff' }
            });
        } catch {
            this.errorLink = 'No se pudo generar el código QR. Puedes seguir copiando el link.';
        } finally {
            this.generandoQr = false;
        }
    }

    esLocalhost(): boolean {
        return window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1';
    }

    linkCorto(): string {
        return this.linkReserva.replace(/^https?:\/\//, '');
    }

    whatsappLinkReserva(): string {
        const texto = `Hola, reserva tu cita en ${this.nombreNegocio} aquí: ${this.linkReserva}\nSin crear cuenta, en menos de 1 minuto.`;
        return `https://wa.me/?text=${encodeURIComponent(texto)}`;
    }

    async descargarQr(): Promise<void> {
        const blob = await this.crearImagenQr();
        if (!blob) return;
        const url = URL.createObjectURL(blob);
        const enlace = document.createElement('a');
        enlace.href = url;
        enlace.download = `qr-reservas-${this.slugNegocio || 'qpuntual'}.png`;
        enlace.click();
        setTimeout(() => URL.revokeObjectURL(url), 1000);
    }

    async compartirQr(): Promise<void> {
        if (this.compartiendoQr) return;
        this.compartiendoQr = true;
        try {
            const blob = await this.crearImagenQr();
            if (!blob) return;
            const archivo = new File([blob], `qr-reservas-${this.slugNegocio || 'qpuntual'}.png`,
                { type: 'image/png' });
            const texto = `Reserva tu cita en ${this.nombreNegocio}: ${this.linkReserva}`;
            if (navigator.canShare?.({ files: [archivo] })) {
                await navigator.share({
                    title: `Reservas ${this.nombreNegocio}`,
                    text: texto,
                    files: [archivo]
                });
            } else {
                await this.descargarQr();
                this.mensaje = 'Tu navegador no permite compartir la imagen directo. La descargamos para que la envíes por WhatsApp junto con el link.';
                this.ultimaConfirmada = null;
                this.ultimasConfirmadas = [];
                this.avisoConfirmacionAbierto = false;
            }
        } catch (error) {
            // AbortError means the user closed the share sheet; that is not an error to show.
            if (!(error instanceof DOMException && error.name === 'AbortError')) {
                this.errorLink = 'No se pudo compartir la imagen QR. Descárgala y envíala manualmente.';
            }
        } finally {
            this.compartiendoQr = false;
        }
    }

    private async crearImagenQr(): Promise<Blob | null> {
        if (!this.qrDataUrl) await this.generarQr();
        if (!this.qrDataUrl) return null;

        let logo: HTMLImageElement | null = null;
        if (this.logoNegocio) {
            try {
                logo = await this.cargarImagen(this.logoNegocio);
            } catch {
                logo = null;
            }
        }

        const canvas = document.createElement('canvas');
        canvas.width = 1080;
        canvas.height = 1350;
        const ctx = canvas.getContext('2d');
        if (!ctx) return null;

        const altoEncabezado = logo ? 370 : 250;
        ctx.fillStyle = '#ffffff';
        ctx.fillRect(0, 0, canvas.width, canvas.height);
        ctx.fillStyle = '#2563eb';
        ctx.fillRect(0, 0, canvas.width, altoEncabezado);

        ctx.textAlign = 'center';
        ctx.fillStyle = '#ffffff';
        if (logo) {
            ctx.fillStyle = '#ffffff';
            ctx.fillRect(430, 28, 220, 220);
            this.dibujarImagenContenida(ctx, logo, 445, 43, 190, 190);
            ctx.fillStyle = '#ffffff';
            ctx.font = '700 54px Arial, sans-serif';
            ctx.fillText(this.recortarTexto(this.nombreNegocio || 'Mi negocio', 28), 540, 305);
            ctx.font = '400 36px Arial, sans-serif';
            ctx.fillText('Reserva tu cita en menos de 1 minuto', 540, 350);
        } else {
            ctx.font = '700 58px Arial, sans-serif';
            ctx.fillText(this.recortarTexto(this.nombreNegocio || 'Mi negocio', 28), 540, 105);
            ctx.font = '400 38px Arial, sans-serif';
            ctx.fillText('Reserva tu cita en menos de 1 minuto', 540, 175);
        }

        const qr = await this.cargarImagen(this.qrDataUrl);
        if (logo) {
            ctx.drawImage(qr, 215, 425, 650, 650);
        } else {
            ctx.drawImage(qr, 180, 320, 720, 720);
        }

        ctx.fillStyle = '#111827';
        ctx.font = '700 44px Arial, sans-serif';
        ctx.fillText('Escanea el código con tu cámara', 540, logo ? 1145 : 1125);
        ctx.fillStyle = '#2563eb';
        ctx.font = '700 34px Arial, sans-serif';
        ctx.fillText(this.recortarTexto(this.linkCorto(), 44), 540, logo ? 1205 : 1195);
        ctx.fillStyle = '#9ca3af';
        ctx.font = '400 30px Arial, sans-serif';
        ctx.fillText('Reservas con QPuntual', 540, logo ? 1280 : 1275);

        return new Promise(resolve => canvas.toBlob(resolve, 'image/png'));
    }

    private dibujarImagenContenida(ctx: CanvasRenderingContext2D, imagen: HTMLImageElement,
        x: number, y: number, ancho: number, alto: number): void {
        const escala = Math.min(ancho / imagen.naturalWidth, alto / imagen.naturalHeight);
        const anchoFinal = imagen.naturalWidth * escala;
        const altoFinal = imagen.naturalHeight * escala;
        ctx.drawImage(imagen, x + (ancho - anchoFinal) / 2, y + (alto - altoFinal) / 2,
            anchoFinal, altoFinal);
    }

    private cargarImagen(src: string): Promise<HTMLImageElement> {
        return new Promise((resolve, reject) => {
            const imagen = new Image();
            imagen.onload = () => resolve(imagen);
            imagen.onerror = reject;
            imagen.src = src;
        });
    }

    private recortarTexto(texto: string, maximo: number): string {
        return texto.length <= maximo ? texto : texto.substring(0, maximo - 1) + '…';
    }


    async copiarLink(): Promise<void> {
        if (!this.linkReserva) return;
        try {
            await navigator.clipboard.writeText(this.linkReserva);
            this.copiado = true;
            this.errorLink = '';
            setTimeout(() => this.copiado = false, 2500);
        } catch {
            this.errorLink = 'No se pudo copiar automáticamente. Mantén presionado el link para copiarlo.';
        }
    }

    salir(): void {
        this.auth.logout();
    }

    private avisarNuevaReserva(pendientes: number): void {
        if ('vibrate' in navigator) navigator.vibrate([200, 100, 200]);
        if ('Notification' in window && Notification.permission === 'granted') {
            try {
                new Notification('Nueva reserva en QPuntual', {
                    body: `Tienes ${pendientes} reserva(s) por confirmar en ${this.nombreNegocio}.`
                });
            } catch {
                // The red in-app alert still works when browser notifications are blocked.
            }
        }
    }

    private aplicarPlantilla(plantilla: string, cita: CitaPanel): string {
        const link = this.linkEstadoCita(cita);
        let texto = plantilla;
        if (link) {
            texto = texto.includes('{link}')
                ? texto.replaceAll('{link}', link)
                : `${texto}\nRevisa o cancela tu reserva aquí: ${link}`;
        } else {
            texto = texto.replace(/[^.\n]*\{link\}[^.\n]*\.?/g, '').trim();
        }
        return texto
            .replaceAll('{nombre}', this.nombreAtendido(cita))
            .replaceAll('{fecha}', this.fechaCorta(cita.fechaHoraInicio))
            .replaceAll('{hora}', this.hora(cita.fechaHoraInicio))
            .replaceAll('{negocio}', this.nombreNegocio)
            .replaceAll('{servicio}', cita.servicioNombre)
            .replaceAll('{profesional}', cita.profesionalNombre);
    }

    private linkEstadoCita(cita: CitaPanel): string {
        return cita.tokenPublico ? `${window.location.origin}/reserva/${cita.tokenPublico}` : '';
    }

    private whatsappUrl(telefono: string, texto: string): string {
        let digitos = (telefono || '').replace(/\D/g, '');
        if (digitos.length === 10 && digitos.startsWith('0')) digitos = '593' + digitos.substring(1);
        if (digitos.length === 9 && digitos.startsWith('9')) digitos = '593' + digitos;
        return `https://wa.me/${digitos}?text=${encodeURIComponent(texto)}`;
    }
}
