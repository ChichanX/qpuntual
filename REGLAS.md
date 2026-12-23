# REGLAS QPUNTUAL - Fuente de verdad obligatoria

Este archivo manda sobre cualquier código nuevo. Si un código nuevo contradice este archivo, el código está mal, no el archivo.
CONTEXT.md dice en qué día vamos. REGLAS.md dice cómo se llama todo y qué decisiones no se rompen.

## 1. Stack fijo, no cambiar sin actualizar este archivo

- Java 21.0.3.
- Node 22.20.0, npm 10.9.3.
- Angular CLI 20.3.0.
- Spring Boot 4.0.10.
- PostgreSQL en Docker.
- Backend: Java Spring Boot.
- Frontend: Angular 20 standalone, mobile-first, Tailwind. Angular Material no se usa para inputs.
- Repo: C:\Apps\qpuntual con carpetas backend/ y frontend/.
- spring.jpa.hibernate.ddl-auto=update en desarrollo. Columnas nuevas se crean al reiniciar backend.

## 2. Estructura Backend - No inventar carpetas

Ruta base: backend/src/main/java/com/qpuntual/backend/

- entity/ -> Entidades JPA. PROHIBIDO crear carpeta model/.
- repository/ -> Interfaces JpaRepository.
- service/ -> Lógica de negocio + TenantHelper.
- controller/ -> Endpoints REST.
- dto/ -> Requests y Responses con records.
- security/ -> JWT y filtros.
- config/ -> Configuración y SecurityConfig según exista en el repo.

Ejemplo real:
- entity/Tenant.java, entity/Usuario.java, entity/Cliente.java, entity/Cita.java, entity/PoliticaAntiNoShow.java.
- controller/ReservaPublicaController.java, controller/PanelHoyController.java, controller/MiNegocioLogoController.java.
- service/ReservaPublicaService.java, service/PanelHoyService.java, service/MiNegocioLogoService.java.

## 3. Estructura Frontend

Ruta base: frontend/src/app/

- pages/<nombre>/ -> Una carpeta por pantalla.
- services/<nombre>.service.ts -> Llamadas HTTP y lógica local pequeña.
- guards/ -> Guards de auth.
- models/ -> Interfaces TypeScript.
- services/api.config.ts -> API_URL centralizado. PROHIBIDO hardcodear http://localhost:8080/api en servicios.

Pantallas actuales:
- login, register, dashboard, servicios, profesionales, clientes, citas, horarios, bloqueos, reserva-publica, estado-reserva.

Servicios confirmados:
- auth.service.ts, negocio.service.ts, panel-hoy.service.ts, cita.service.ts, reserva-publica.service.ts, mis-reservas.service.ts, negocio-logo.service.ts.
- Antes de crear un servicio nuevo, revisar si ya existe uno para esa entidad.

## 4. Nomenclatura - Decisión cerrada

### Clases y tablas

- Clase en español singular PascalCase: Usuario, Servicio, Profesional, Cita, Cliente, Tenant.
- Tabla en snake_case plural: usuarios, servicios, profesionales, citas, clientes, tenants.
- Tenant se mantiene en inglés porque es término técnico multi-tenant ya usado en todo el código.

### Campos de negocio

- Español camelCase en Java y TypeScript: nombre, descripcion, duracionMinutos, especialidad, telefono, fotoUrl, logoUrl, precio, activo, nombreNegocio, nombreAtendido.
- Columnas snake_case: foto_url, logo_url, nombre_negocio, nombre_atendido, token_publico, grupo_reserva_id, clave_idempotencia, recordatorio_abierto_en.

### Campos técnicos y auth

- En Java y TypeScript: email, password, rol, token, tenantId, slug, ipHash.
- PROHIBIDO en código: correo, clave como nombre de campo auth.
- En pantalla sí mostramos: Correo, Contraseña.

### Métodos de repositorio JPA

- Inglés derivado del campo: findByEmail, existsByEmail, findByTenantId, findByIdAndTenantId, findBySlug, findByTokenPublico.
- PROHIBIDO: findByCorreo, findByClave.

### Variables locales

- Negocio en español camelCase: nombre, profesional, reserva, logoNegocio.
- Técnico en inglés cuando ya es convención: email, tenantId, tenant, token.

## 5. IDs y Tenant - Decisión cerrada

- Todos los IDs son UUID, no Long.
- Entidades: @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;.
- Entidades multi-tenant tienen relación Tenant, no Long suelto:
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "tenant_id", nullable = false)
  private Tenant tenant;
- Para filtrar por tenant: repository.findByTenantId(tenantHelper.getTenantId()).
- Para obtener tenant logueado: tenantHelper.getTenant() y tenantHelper.getTenantId().
- PROHIBIDO: private Long tenantId en entidades y usuario.getTenantId() si no existe en el código real.
- Toda consulta del negocio debe filtrar por tenant. Nunca devolver datos de otro negocio por id suelto.
- Endpoints públicos por slug o token deben validar tenant activo y pertenencia de servicio/profesional/cliente a ese tenant.

## 6. Reglas para Meta al dar código

1. Antes de dar código, leer REGLAS.md y CONTEXT.md.
2. Nunca inventar carpeta, método, campo o endpoint que no esté en estos archivos o en código mostrado por Cristian.
3. Si un archivo real puede haber cambiado, pedir ese archivo exacto antes de reemplazarlo.
4. Dar archivos completos, con package e imports correctos, no snippets, cuando el cambio toca archivos existentes.
5. Si un archivo ya existe, usar la ruta exacta existente. No crear duplicado con otro nombre.
6. Comentarios de código solo en inglés.
7. Nada de código deprecated. En Angular usar @if y @for, no *ngIf ni *ngFor en código nuevo.
8. Discutir decisión de producto antes de codificar cuando el bloque lo requiere. Después decidir una sola forma y ejecutarla.
9. Cada bloque debe decir cómo aplicarlo, qué reiniciar y cómo probarlo en celular o Postman.
10. No prometer que WhatsApp envió un mensaje. wa.me solo abre WhatsApp con texto listo.

## 7. Prohibido

- Crear carpeta model/ en backend.
- Usar findByCorreo, Long para IDs o tenantId suelto en entidades.
- Cambiar versiones sin actualizar CONTEXT.md y REGLAS.md.
- Usar provideAnimationsAsync o provideAnimations.
- Usar Angular Material para inputs.
- Hardcodear localhost en servicios frontend.
- Guardar paths locales C:\... como foto o logo.
- Exponer id interno de cita como link público. Link público usa tokenPublico.
- Hacer overbooking en V1.
- Meter funciones de FUTURO en el objetivo del día sin anotarlas y pedir decisión.

## 8. Frontend - Auth y Storage - Decisión cerrada

- Archivo único de auth: frontend/src/app/services/auth.service.ts, clase AuthService.
- PROHIBIDO crear otro servicio de auth o guardar token con otro nombre.
- tokenKey = qpuntual_token.
- Llaves de sesión en localStorage:
  - qpuntual_token -> JWT.
  - qpuntual_negocio -> nombre del negocio.
  - qpuntual_email -> email del usuario logueado.
  - qpuntual_rol -> rol del usuario.
- Llaves del cliente público en localStorage:
  - qpuntual_mis_reservas_{slug} -> reservas guardadas de ese negocio en ese celular.
  - qpuntual_cliente_{slug} -> nombre y teléfono recordados para ese negocio.
- Para obtener token en otros servicios, siempre this.authService.getToken().
- PROHIBIDO localStorage.getItem('token') y PROHIBIDO leer qpuntual_token directo fuera de AuthService.
- AuthResponse: token, tenantId, nombre, email, rol, nombreNegocio.
- RegisterRequest: nombreNegocio, slug, nombreAdmin, email, password, telefono.
- LoginRequest: email, password.
- Logout correcto desde Día 6: borrar solo llaves de sesión. PROHIBIDO localStorage.clear() porque borra reservas guardadas del cliente en el mismo celular.
- localStorage es por origen. localhost, IP local y dominio producción son orígenes distintos.

## 9. Frontend - API y Componentes - Decisión cerrada

- API base única: frontend/src/app/services/api.config.ts.
- En desarrollo local: API_URL = http://${window.location.hostname}:8080/api.
- En deploy se cambia a configuración por entorno. No dispersar URLs por servicios.
- Todos los servicios HTTP autenticados inyectan AuthService y mandan Authorization: Bearer <token>.
- Servicios públicos de reserva no mandan token.
- Componentes standalone: true.
- Imports según pantalla: CommonModule, ReactiveFormsModule, RouterModule.
- Formularios ReactiveFormsModule cuando aplica. formControlName idéntico al FormGroup.
- Páginas: pages/<nombre>/<nombre>.ts + <nombre>.html + <nombre>.scss.
- PROHIBIDO <nombre>.component.ts, <nombre>.component.html y <nombre>.component.css.
- En TS: templateUrl: './<nombre>.html', styleUrl: './<nombre>.scss'.
- Para datos de sesión usar AuthService.getNombreNegocio(), getEmail(), getToken(), getRol(). No leer localStorage directo fuera de AuthService, salvo servicios de cliente público con sus llaves propias.
- Pantalla en español. Código de negocio en español. Auth y técnico en inglés según sección 4.

## 10. Fotos y logo - Decisión cerrada V1

- Foto de profesional y logo de negocio se guardan como Data URL base64 en base de datos, no como path.
- Profesional: @Column(name = "foto_url", columnDefinition = "TEXT") private String fotoUrl;.
- Tenant: @Column(name = "logo_url", columnDefinition = "TEXT") private String logoUrl;.
- PROHIBIDO varchar(255) para foto o logo.
- Frontend muestra con <img [src]="fotoUrl"> o <img [src]="logoUrl">. En futuro puede ser URL https y la pantalla no cambia.
- Foto profesional: JPG, PNG, WebP o GIF según regla anterior, máximo 1 MB validado antes de guardar.
- Logo negocio: PNG, JPG o WebP, archivo original máximo 10 MB. Angular lo reduce a máximo 512 px, luego 384 o 256 si pesa demasiado, y lo exporta WebP calidad 0.88 cuando el navegador puede.
- Backend logo valida prefijo data:image/png, data:image/jpeg o data:image/webp en base64 y máximo 900000 caracteres.
- Logo se sube, cambia y quita desde Panel Hoy. Endpoints: GET, PUT y DELETE /api/mi-negocio/logo.
- Logo se ve en Panel Hoy, reserva pública, estado de reserva y QR descargable. Sin logo, iniciales del negocio.
- Almacenamiento externo de archivos es FUTURO, no V1 inmediata.

## 11. Inputs de archivo y botones - Decisión cerrada

- PROHIBIDO input type=file visible con estilo por defecto.
- Usar input hidden + button real o label clicable que se vea como botón.
- Todo botón o elemento clicable: cursor-pointer, hover y active.
- Todo deshabilitado: opacity-60, disabled:cursor-not-allowed o pointer-events-none según el caso.
- Texto claro: Elegir foto, Cambiar foto, Subir logo, Cambiar logo, Guardar cambios.
- Foto redonda del profesional y vista previa del logo deben verse como elementos tocables cuando abren selector.

## 12. Estilos y nombres frontend - Decisión cerrada

- Estilos siempre .scss. PROHIBIDO .css en componentes.
- Global: app.scss y styles.scss.
- Páginas siempre nombre.ts + nombre.html + nombre.scss.
- PROHIBIDO nombre.component.*.
- Si Copilot marca error en styleUrl, verificar primero que exista el .scss con ese nombre.
- Mobile-first, max-w-md, tarjetas blancas rounded-3xl shadow, fondo claro.
- Inputs Tailwind con label arriba. Nada de label flotante Material.

## 13. Clientes + Score anti-no-show - Decisión cerrada

- Clase Cliente, tabla clientes.
- Rutas: entity/Cliente.java, repository/ClienteRepository.java, service/ClienteService.java, controller/ClienteController.java.
- DTOs con records: ClienteRequest, ClienteResponse, RegistrarEventoRequest.
- Campos Cliente: tenant, nombre, telefono, email, notas, activo, totalCitas, citasCompletadas, citasNoShow, citasCanceladas, puntaje, telefonoNormalizado, telefonoVerificado, telefonoVerificadoEn.
- telefonoNormalizado es la llave práctica del cliente público dentro del tenant.
- Historial V1 = contadores en Cliente. PROHIBIDO tabla historial separada en V1.
- Nunca editar puntaje a mano desde pantalla. Solo por eventos y reglas de cita.
- DELETE cliente pone activo=false. No borrado físico.
- Desactivar cliente nunca es automático por score.

### Política anti-no-show

- Clase PoliticaAntiNoShow, una por tenant.
- Campos: tenant, puntajeInicial=100, bonificacionAsistencia=5, penalizacionNoShow=25, penalizacionCancelado=10, umbralConfiable=90, umbralAceptable=70, umbralRiesgo=50, umbralMuyRiesgoso=30, horasLimiteCancelacionCliente=12, permiteCancelarCliente=true, maxPendientesPorTelefono=4, maxActivasPorTelefono=6, maxCitasPorTelefonoDia=4, horasVencimientoPendiente=24, plantillaRecordatorio, plantillaConfirmacion.
- Niveles: >=90 CONFIABLE, 70-89 ACEPTABLE, 50-69 RIESGO, 30-49 MUY_RIESGOSO, 0-29 BLOQUEADO.
- Colores: CONFIABLE verde, ACEPTABLE azul, RIESGO amarillo, MUY_RIESGOSO naranja, BLOQUEADO rojo.
- Cambiar política no recalcula puntajes viejos.
- Pantalla editable de política y plantillas va en Día 8. Antes de eso no inventar otra pantalla paralela.

### Endpoints clientes

- POST /api/clientes.
- GET /api/clientes.
- GET /api/clientes/{id}.
- PUT /api/clientes/{id}. No edita puntaje ni contadores.
- DELETE /api/clientes/{id}. Desactiva.
- POST /api/clientes/{id}/registrar-evento con tipo ASISTIO, NO_SHOW o CANCELADO.

## 14. Frontend Clientes - Decisión cerrada

- Ruta /clientes.
- Archivos: pages/clientes/clientes.ts, clientes.html, clientes.scss; models/cliente.model.ts; models/politica-anti-no-show.model.ts.
- FormGroup: nombre, telefono, email, notas. formControlName idénticos.
- Pantalla: política actual, buscador por nombre o teléfono, lista con avatar inicial, puntaje, nivel, acción recomendada y contadores.
- Ficha: puntaje grande, nivel, acción, contadores, Asistió, No-show, Canceló, Editar, Desactivar, Cerrar.
- No mostrar controles técnicos que el dueño no entiende. Score se explica como confianza del cliente.

## 15. Dashboard Panel Hoy - Decisión cerrada

- /dashboard es Panel Hoy y hub de acceso. No es pantalla de prueba.
- Toda pantalla nueva del negocio se agrega al dashboard con tarjeta y ruta el mismo día.
- Panel Hoy muestra: logo o iniciales, nombre negocio, fecha, pendientes por confirmar, resumen, citas hoy, citas mañana, logo del negocio, QR de reservas y accesos a Citas, Clientes, Servicios, Profesionales, Horarios y Días libres.
- GET /api/panel-hoy devuelve fecha, negocioNombre, negocioLogoUrl, plantillaRecordatorio, plantillaConfirmacion, resumen, pendientes, citasHoy y citasManana.
- CitaPanel incluye tokenPublico para armar link de estado en mensajes WhatsApp.
- Pendientes se confirman o rechazan desde Panel Hoy. Grupo familiar se confirma junto cuando comparten grupoReservaId.
- Recordatorio WhatsApp solo para cita CONFIRMADA futura. Al abrirlo se marca recordatorioAbiertoEn, pero no se afirma que el cliente lo recibió.
- Panel se refresca cada 30 segundos y al volver a la pestaña. Avisar nuevas pendientes con alerta visual, vibración o Notification si el dueño activó avisos.
- Guía de configuración inicial Día 6 va en Panel Hoy, corta y accionable. No crear onboarding largo separado sin decisión nueva.

## 16. Citas, horarios y bloqueos - Parametrización cerrada V1

### HorarioProfesional

- Una fila por profesional por día de semana.
- Campos: profesional, diaSemana 1 lunes a 7 domingo, activo, horaInicio, horaFin, horaInicioAlmuerzo nullable, horaFinAlmuerzo nullable, intervaloMinutos 15, 30 o 60.
- Sin fila o activo=false: ese día no se reserva.
- Almuerzo null: no hay almuerzo ese día.
- Defaults al crear profesional: lunes a viernes 09:00-18:00, almuerzo 13:00-14:00, intervalo 30; sábado 09:00-13:00 sin almuerzo; domingo libre.
- UX obligatoria: copiar lunes a martes-viernes, switch Trabaja este día, no borrar fila para día libre.

### Bloqueo

- Una sola tabla Bloqueo para PROFESIONAL y TENANT.
- Campos: tenant, tipo, profesional nullable si TENANT, fechaInicio, fechaFin, horaInicio nullable, horaFin nullable, motivo, notas.
- Hora null significa todo el día.
- Motivos: VACACIONES, PERMISO, CAPACITACION, ARREGLO_LOCAL, CALAMIDAD, OTRO.
- PROHIBIDO crear BloqueoProfesional y BloqueoTenant separados.

### Cita

- Campos: tenant, cliente, profesional, servicio, fechaHoraInicio, fechaHoraFin, estado, canal, motivoCancelacion, nombreAtendido, tokenPublico, expiraEn, confirmadaEn, recordatorioAbiertoEn, claveIdempotencia, grupoReservaId, ipHash, createdAt.
- Estados: PENDIENTE, CONFIRMADA, COMPLETADA, NO_SHOW, CANCELADA_POR_CLIENTE, CANCELADA_POR_NEGOCIO, EXPIRADA.
- Canal: ADMIN, ONLINE.
- ADMIN nace CONFIRMADA. ONLINE nace PENDIENTE con expiraEn.
- fechaHoraFin = fechaHoraInicio + Servicio.duracionMinutos.
- Intervalo profesional solo define rejilla. PROHIBIDO usar intervalo como duración.
- Disponibilidad en orden: trabaja, bloqueo tenant, bloqueo profesional, horario y almuerzo, choque con cita PENDIENTE o CONFIRMADA.
- PROHIBIDO overbooking V1.
- Admin cancela siempre como CANCELADA_POR_NEGOCIO.
- Cliente cancela por token solo si política lo permite y faltan más de horasLimiteCancelacionCliente.
- Pendiente vencida pasa a EXPIRADA antes de listar, confirmar o reservar. No confirmar una expirada.

## 17. Reserva pública y estado - Decisión cerrada

- Ruta pública: /r/:slug.
- Ruta estado: /reserva/:token.
- API pública base: /api/public/reserva.
- GET /api/public/reserva/{slug} devuelve negocio con nombreNegocio, slug, telefono, logoUrl; servicios activos; profesionales activos con fotoUrl.
- Slug inexistente o tenant inactivo: 404 Negocio no encontrado.
- Disponibilidad pública filtra slots con al menos 60 minutos de anticipación.
- Reserva pública máximo 60 días adelante.
- Cliente se resuelve por tenant + telefonoNormalizado. Si no existe, se crea con puntajeInicial.
- nombreAtendido opcional para reservar para otra persona. Si viene, mínimo 2 caracteres.
- grupoReservaId agrupa familia. claveIdempotencia evita duplicados por doble toque.
- Límites anti-abuso por política: maxPendientesPorTelefono, maxActivasPorTelefono, maxCitasPorTelefonoDia. Además duplicada misma hora para misma persona y ráfagas por cliente/IP.
- Respuesta creada incluye tokenPublico para ir a /reserva/{token}.
- Estado por token devuelve negocioNombre, negocioTelefono, negocioSlug, negocioLogoUrl, servicio, profesional, fechas, cliente, nombreAtendido, expiraEn, puedeCancelar y clienteTelefono.
- Cancelar por token usa POST /api/public/reserva/estado/{tokenPublico}/cancelar y respeta política.
- Pantalla pública debe ser entendible sin cuenta y sin explicación larga: logo, servicio, profesional con foto, fecha, hora, nombre, teléfono, para quién es la cita si aplica.

## 18. Recuperación de reserva y QR - Decisión cerrada

- Al crear reserva pública, guardar en localStorage qpuntual_mis_reservas_{slug}.
- Al abrir /reserva/{token}, también guardar o actualizar esa reserva para ese slug.
- Al volver a /r/{slug}, mostrar Mis reservas con estado refrescado desde backend.
- Quitar reservas canceladas, expiradas o pasadas de la lista guardada.
- Botón Quitar de aquí solo quita del celular. No cancela la cita.
- Guardar en mi WhatsApp abre wa.me al propio número del cliente con link de estado. El cliente debe tocar enviar.
- Datos del cliente se recuerdan por slug en qpuntual_cliente_{slug} para reservar otra cita familiar más rápido.
- QR se genera desde link público absoluto del origen actual.
- En localhost, avisar que QR solo sirve en esa computadora. Para celular usar IP de red o dominio real.
- Compartir imagen QR usa Web Share si el navegador puede. Si no, descarga imagen.
- Por chat WhatsApp se manda link tocable, no solo imagen.
- Imagen QR descargable incluye logo si existe, nombre negocio, QR, link corto y marca QPuntual.

## 19. WhatsApp wa.me - Decisión cerrada

- V1 no usa API oficial de WhatsApp.
- Todo mensaje se abre con wa.me y texto prellenado. El humano toca enviar.
- Confirmación, recordatorio y pendiente incluyen link /reserva/{token} cuando hay tokenPublico.
- Grupo familiar confirmado: un solo mensaje con cada cita y su link.
- Plantillas en PoliticaAntiNoShow: plantillaConfirmacion y plantillaRecordatorio.
- Variables permitidas: {nombre}, {negocio}, {fecha}, {hora}, {servicio}, {profesional}, {link}.
- Si plantilla guardada no trae {link}, agregar link al final. No dejar al cliente sin forma de revisar estado.
- Teléfono para wa.me debe ir normalizado con código país cuando aplique. No armar wa.me con teléfono crudo sin revisar formato.
- No decir "mensaje enviado" si solo se abrió WhatsApp. Decir "abrimos WhatsApp con el mensaje listo".

## 20. V1 versus FUTURO - No mezclar

### V1 falta

- Guía configuración inicial Día 6.
- Prueba integral negocio nuevo Día 6.
- Anticipo transferencia con comprobante y aprobación manual Día 7.
- Política y plantillas editables Día 8.
- Super Admin mínimo y PWA Día 9.
- Deploy real Día 10.
- Pruebas demo y material venta Días 11 y 12.

### FUTURO después de V1 vendible

- API oficial WhatsApp y automatización real.
- Pasarela de pago, OCR y conciliación.
- Storage externo de archivos.
- Turnos rotativos, bloqueos recurrentes, múltiples sucursales.
- Drag and drop de calendario.
- Login profesional limitado.
- Reportes avanzados y reactivación de clientes.
- Lista de espera y encuesta post-cita.
- Si una idea futura aparece en medio de un objetivo, anotarla en CONTEXT.md FUTURO y seguir. No implementarla ese día.

## 21. Entrega de bloques y cierre de día

- Cada bloque se entrega como archivos completos en ZIP con rutas desde raíz del repo y TXT de respaldo cuando aplique.
- Instrucción de extracción: Expand-Archive en C:\Apps\qpuntual con -Force.
- Decir qué archivos son nuevos, qué reiniciar y prueba exacta paso a paso.
- No dar por probado algo que Cristian no confirmó. Marcar como entregado, aplicado o confirmado según corresponda.
- Al cerrar día: actualizar CONTEXT.md ULTIMO ESTADO, actualizar REGLAS.md si nació una regla, commit y mensaje claro.
- Chat nuevo empieza adjuntando CONTEXT.md y REGLAS.md y diciendo el día y objetivo desde ULTIMO ESTADO.
