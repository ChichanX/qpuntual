# REGLAS QPUNTUAL - Fuente de verdad obligatoria

Este archivo manda sobre cualquier código nuevo. Si un código nuevo contradice este archivo, el código está mal, no el archivo.
CONTEXT.md dice en qué día vamos. REGLAS.md dice cómo se llama todo.

## 1. Stack fijo, no cambiar sin actualizar este archivo
- Java 21.0.3
- Node 22.20.0, npm 10.9.3
- Angular CLI 20.3.0
- Spring Boot 4.0.10
- PostgreSQL
- Backend: Java Spring Boot
- Frontend: Angular 20 PWA + Angular Material + Tailwind
- Repo: C:\Apps\qpuntual con carpetas backend/ y frontend/

## 2. Estructura Backend - No inventar carpetas
Ruta base: backend/src/main/java/com/qpuntual/backend/

- entity/ -> Todas las entidades JPA. PROHIBIDO crear carpeta model/
- repository/ -> Interfaces JpaRepository
- service/ -> Lógica de negocio + TenantHelper
- controller/ -> Endpoints REST
- dto/ -> Requests y Responses, con records
- security/ -> JWT, filtros, SecurityConfig
- config/ -> Configuración

Ejemplo real que ya existe:
- entity/Rol.java, entity/Tenant.java, entity/Usuario.java
- repository/UsuarioRepository.java

## 3. Estructura Frontend
Ruta base: frontend/src/app/

- pages/<nombre>/ -> Una carpeta por pantalla: login, register, dashboard, servicios, profesionales
- services/<nombre>.service.ts -> Llamadas HTTP: servicio.service.ts, profesional.service.ts
- guards/ -> Guards de auth
- models/ -> Interfaces TypeScript

### Código deprecado prohibido
- 【entity-Meta¦canonical_name=Meta】 no entrega código que el IDE o el framework marquen como deprecado. Si VS Code lo tacha o lo marca deprecated, ese código no se pega.
- Angular 20: prohibido usar *ngIf, *ngFor y *ngSwitch en código nuevo. Se usa @if, @for siempre con track, y @switch.
- Si un archivo existente usa sintaxis vieja, el código nuevo igual va en sintaxis moderna. Prohibido copiar el estilo deprecado por consistencia. La migración de lo viejo queda anotada en CONTEXT.md con fecha o día asignado.
- Aplica igual en backend Java y Spring, en TypeScript y en APIs del navegador. Ejemplo ya corregido: document.execCommand está deprecado, no se usa.
- Si no existe reemplazo viable, 【entity-Meta¦canonical_name=Meta】 lo dice antes de entregar el código, se anota la excepción y su corrección pendiente en CONTEXT.md. Nunca se pega en silencio.
- Si el usuario detecta algo deprecado en código entregado, se corrige en el momento, no se deja para después sin anotarlo.

## 4. Nomenclatura - Decisión cerrada

### Clases y tablas: Español, singular para la clase, plural para la tabla
- Clase: Usuario, Servicio, Profesional, Cita, Cliente
- Tabla: usuarios, servicios, profesionales, citas, clientes
- Clase en PascalCase, tabla en snake_case plural

### Campos de negocio: Español, camelCase en Java
- nombre, descripcion, duracionMinutos, especialidad, telefono, fotoUrl, precio, activo

### Campos técnicos y de auth: Inglés, porque Spring y JWT hablan inglés
- En Java: email, password, role, token
- PROHIBIDO en Java: correo, clave
- En pantalla sí mostramos: Correo, Contraseña

### Métodos de repositorio JPA: Inglés, derivados del nombre del campo
- findByEmail(String email)
- existsByEmail(String email)
- findByTenantId(UUID tenantId)
- findByIdAndTenantId(UUID id, UUID tenantId)
- PROHIBIDO: findByCorreo, findByClave

### Variables locales
- Negocio: español, camelCase: nombre, profesional
- Técnico: inglés: email, tenantId, tenant

## 5. IDs y Tenant - Decisión cerrada

- Todos los IDs son UUID, no Long.
- Ejemplo: UsuarioRepository extends JpaRepository<Usuario, UUID>
- Todas las entidades tienen: @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
- Todas las entidades multi-tenant tienen relación, no Long suelto:
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "tenant_id", nullable = false)
  private Tenant tenant;
- Para filtrar por tenant: repository.findByTenantId(tenantHelper.getTenantId())
- Para obtener el tenant del usuario logueado: tenantHelper.getTenant() y tenantHelper.getTenantId()
- PROHIBIDO: private Long tenantId; en entidades, y PROHIBIDO: usuario.getTenantId()

## 6. Reglas para Meta al dar código

1. Antes de dar código, leer REGLAS.md y CONTEXT.md.
2. Nunca inventar una carpeta, un método o un campo que no esté en REGLAS.md o en una captura del usuario.
3. Si el usuario muestra una captura donde un método se llama findByEmail, usar findByEmail, nunca findByCorreo.
4. Dar archivos completos, con package correcto y con imports correctos, no snippets.
5. Si un archivo ya existe, decir la ruta exacta que ya existe, no una ruta nueva.
6. Si hay duda sobre un campo de Usuario o Tenant, pedir la captura de ese archivo antes de dar el código, no adivinar.

## 7. Prohibido

- Crear carpeta model/
- Usar findByCorreo, getTenantId(), Long para IDs
- Cambiar Java 21 a otra versión sin actualizar este archivo
- Activar null analysis en VS Code
- Instalar extensión de modernización de 【entity-Copilot¦canonical_name=Copilot】

## 8. Frontend - Auth y Storage - Decisión cerrada

- Archivo único de auth: frontend/src/app/services/auth.service.ts, clase AuthService
- PROHIBIDO crear otro servicio de auth o guardar el token con otro nombre.
- tokenKey = 'qpuntual_token'. PROHIBIDO usar 'token' solo en ningún archivo.
- Llaves exactas en localStorage:
    - qpuntual_token -> JWT
    - qpuntual_negocio -> nombre del negocio
    - qpuntual_email -> email del usuario logueado
    - qpuntual_rol -> rol del usuario
- Para obtener el token en cualquier otro servicio, SIEMPRE usar:
  this.authService.getToken()
  PROHIBIDO usar localStorage.getItem('token') o localStorage.getItem('qpuntual_token') directo fuera de AuthService.
- AuthResponse que devuelve el backend:
  token: string, tenantId: string, nombre: string, email: string, rol: string, nombreNegocio: string
- RegisterRequest: nombreNegocio, slug, nombreAdmin, email, password, telefono
- LoginRequest: email, password
- Logout: localStorage.clear() + navegar a /login, solo en AuthService.

## 9. Frontend - API y Componentes - Decisión cerrada

- URL base backend: http://localhost:8080/api
- Endpoints: /api/auth, /api/servicios, /api/profesionales, /api/citas, etc.
- Todos los servicios HTTP van en frontend/src/app/services/, un archivo por entidad: auth.service.ts, servicio.service.ts, profesional.service.ts
- Todos los servicios HTTP deben inyectar AuthService y usar getToken() para el header Authorization: Bearer <token>
- Componentes: standalone: true, con imports [CommonModule, ReactiveFormsModule, RouterModule]
- Formularios: ReactiveFormsModule con FormGroup. El formControlName en el HTML debe ser idéntico al nombre en el FormGroup, si no, no funciona.
- Páginas: frontend/src/app/pages/<nombre>/<nombre>.ts + <nombre>.html + <nombre>.scss
  PROHIBIDO usar <nombre>.component.ts, <nombre>.component.html o <nombre>.component.css
  Ejemplo real que ya existe: pages/dashboard/dashboard.ts, dashboard.html, dashboard.scss
  templateUrl: './dashboard.html', styleUrl: './dashboard.scss'
- En dashboard y en cualquier componente, para leer datos de sesión, usar AuthService.getNombreNegocio(), AuthService.getEmail(), AuthService.getToken(). PROHIBIDO usar localStorage.getItem() directo fuera de AuthService.
- En pantalla mostramos en español: Correo, Contraseña, Servicios, Profesionales. En código usamos: email, password, servicio, profesional.

## 10. Fotos - Decisión cerrada

- Las fotos de profesionales se guardan como Data URL base64 en la base, no como path de archivo.
- Ejemplo: data:image/jpeg;base64,[STRIPPED]...
- Campo en backend: @Column(name = "foto_url", columnDefinition = "TEXT") private String fotoUrl;
- PROHIBIDO usar varchar(255) para fotos, se cortan y quedan rotas.
- Frontend: FileReader.readAsDataURL(file) para convertir el archivo a base64.
- Formatos permitidos: JPG, PNG, WebP, GIF. Recomendado JPG para fotos de personas.
- Tamaño máximo: 1 MB por foto. Validar en onFileSelected antes de guardar.
- El campo se llama fotoUrl porque en el futuro puede guardar una URL https://... y el frontend seguirá funcionando sin cambios, solo hace <img [src]="fotoUrl">.
- No se guarda nunca el path local C:\... del usuario, el navegador no lo permite por seguridad.

## 11. Inputs de archivo y botones - Decisión cerrada

- PROHIBIDO usar <input type="file"> visible con su estilo por defecto del navegador. Se ve como texto, no parece botón y no cambia el cursor.
- Siempre usar: <input #fotoInput type="file" class="hidden"> + un <button> de verdad que hace fotoInput.click().
- Todo botón o elemento clicable debe tener cursor-pointer, hover y active. Si no se ve como botón, está mal.
- Todo elemento clicable debe verse como tal: color de fondo, borde, padding y texto claro como "Elegir foto", "Cambiar foto", "Guardar cambios".
- La foto redonda también debe ser clicable para cambiar la foto.

## 12. Estilos y nombres de archivos frontend - Decisión cerrada

- Estilos SIEMPRE en .scss. PROHIBIDO .css en componentes.
- Global: app.scss y styles.scss. No se cambian a .css.
- Un archivo .css renombrado a .scss funciona sin cambiar su contenido, porque SCSS es CSS + superpoderes.
- Páginas SIEMPRE: nombre.ts + nombre.html + nombre.scss
- PROHIBIDO: nombre.component.ts, nombre.component.html, nombre.component.scss
- En el .ts: templateUrl: './nombre.html', styleUrl: './nombre.scss'
- Si Copilot marca error en styleUrl, primero verificar que el archivo exista con esa misma extensión, no cambiar el .ts a ciegas.

## 13. Clientes + Score anti-no-show - Decisión cerrada

- Clase: Cliente, tabla: clientes. Español, singular para clase, plural para tabla.
- Ruta backend: entity/Cliente.java, repository/ClienteRepository.java, service/ClienteService.java, controller/ClienteController.java
- DTOs: dto/ClienteRequest.java, dto/ClienteResponse.java, dto/RegistrarEventoRequest.java. Todos con records.

### Campos de Cliente - No inventar otros
- nombre: String, obligatorio, @Column nullable = false
- telefono: String, obligatorio, @Column nullable = false. Es el número para wa.me en Día 8.
- email: String, opcional
- notas: String, opcional, @Column columnDefinition = "TEXT"
- activo: boolean, default true
- totalCitas: int, default 0
- citasCompletadas: int, default 0
- citasNoShow: int, default 0
- citasCanceladas: int, default 0
- puntaje: int, default 100, rango 0-100

### Score - Fórmula cerrada V1
- Cliente nuevo siempre empieza en 100.
- Historial = contadores dentro de Cliente. PROHIBIDO crear tabla historial separada en V1.
- Eventos solo por endpoint registrar-evento, nunca editando puntaje a mano:
    - ASISTIO: totalCitas +1, citasCompletadas +1, puntaje +5, máximo 100
    - NO_SHOW: totalCitas +1, citasNoShow +1, puntaje -25, mínimo 0
    - CANCELADO: totalCitas +1, citasCanceladas +1, puntaje -10, mínimo 0
- Nivel calculado del puntaje, no se guarda en base:
    - >= 80 = CONFIABLE
    - 50-79 = RIESGO
    - < 50 = ALTO_RIESGO

### Endpoints - Decisión cerrada
- POST /api/clientes -> crear, devuelve 201, puntaje 100, nivel CONFIABLE
- GET /api/clientes -> lista solo activo = true, ordenada por nombre
- GET /api/clientes/{id} -> ficha, incluye contadores, puntaje y nivel
- PUT /api/clientes/{id} -> editar nombre, telefono, email, notas. No edita puntaje ni contadores.
- DELETE /api/clientes/{id} -> NO borra físico. Pone activo = false para no perder historial. Devuelve 204.
- POST /api/clientes/{id}/registrar-evento -> body { "tipo": "ASISTIO" | "NO_SHOW" | "CANCELADO" }

### Repository - Métodos exactos
- findByTenantIdAndActivoTrueOrderByNombreAsc(UUID tenantId)
- findByIdAndTenantId(UUID id, UUID tenantId)
- PROHIBIDO: findByCorreo, getTenantId(), Long para IDs, private Long tenantId en entidad.

## 14. Frontend Clientes - Decisión cerrada
- Rutas frontend: pages/clientes/clientes.ts + clientes.html + clientes.scss, services/cliente.service.ts, services/politica-anti-no-show.service.ts, models/cliente.model.ts, models/politica-anti-no-show.model.ts
- Ruta: /clientes con authGuard. Componente: ClientesComponent, standalone true, imports [CommonModule, ReactiveFormsModule, RouterModule]
- FormGroup clientes: formControlName idénticos a FormGroup: nombre, telefono, email, notas. PROHIBIDO usar otro nombre.
- Pantalla muestra: tarjeta política actual solo lectura, buscador por nombre o teléfono, lista con avatar inicial, nombre, teléfono, puntaje con color, nivel con badge de color, acción recomendada, contadores Total / Asistió / No-show / Canceló.
- Ficha al tocar cliente: puntaje grande con color, nivel, acción, 4 contadores, botones Asistió / No-show / Canceló, Editar, Desactivar, Cerrar.
- Colores nivel: CONFIABLE verde, ACEPTABLE azul, RIESGO amarillo, MUY_RIESGOSO naranja, BLOQUEADO rojo.
- Pantalla de editar política NO es Día 3. Va en Día 10 Pulir. En Día 3 la política solo se ve y se edita por Postman.

## 15. Dashboard Hub - Decisión cerrada
- Dashboard es el hub de acceso a todas las pantallas, no una pantalla de prueba que se bota.
- Regla: Cuando se crea una pantalla nueva, en el mismo día se agrega su tarjeta en dashboard.html, su ruta en app.routes.ts, y su link de volver en la pantalla nueva. PROHIBIDO dejar una pantalla solo accesible por URL.
- Diseño actual se congela: max-w-md mx-auto, bg-gray-50 p-4, mat-card rounded-2xl shadow p-5, grid grid-cols-2 gap-3, tarjetas bg-white rounded-2xl shadow p-4 text-center. No se cambia hasta Día 10 Pulir.
- Tarjetas: emoji grande + nombre + 1 línea pequeña de qué hace. Todas con cursor-pointer hover:shadow-lg hover:bg-slate-50 active:scale-[0.98] transition select-none touch-manipulation.
- Tarjeta Próximamente: bg-slate-100, text-gray-400, opacity-60, sin routerLink, solo muestra qué viene en el siguiente día. Se usa para no perder de vista el avance.
- Panel Hoy: Se queda vacío con texto placeholder hasta Día 4. En Día 10 se llena con citas del día, clientes en riesgo y resumen. PROHIBIDO llenarlo antes de tener API Citas.

## 16. Citas - Parametrización cerrada V1 - Día 4

### Tablas V1 - No crear más tablas para esto
- HorarioProfesional: 1 fila por profesional por día de semana. Campos: profesionalId, diaSemana 1 Lunes a 7 Domingo, activo boolean, horaInicio, horaFin, horaInicioAlmuerzo nullable, horaFinAlmuerzo nullable, intervaloMinutos 15 / 30 / 60.
- Si no hay fila o activo = false, ese día es libre y NO aparece para reservar.
- Almuerzo: Si horaInicioAlmuerzo es null, ese profesional no tiene almuerzo ese día. Si tiene valor, ese bloque no es reservable.
- Bloqueo: 1 sola tabla para todo. Campos: tipo PROFESIONAL o TENANT, profesionalId null si es TENANT, fechaInicio, fechaFin, horaInicio null = todo el día, horaFin null = todo el día, motivo VACACIONES / PERMISO / CAPACITACION / ARREGLO_LOCAL / CALAMIDAD / OTRO, notas.
- PROHIBIDO crear BloqueoProfesional y BloqueoTenant separados. Es una sola tabla.
- Cita: Campos: clienteId, profesionalId, servicioId, fechaHoraInicio, fechaHoraFin, estado PENDIENTE / CONFIRMADA / COMPLETADA / NO_SHOW / CANCELADA_POR_CLIENTE / CANCELADA_POR_NEGOCIO, canal ADMIN / ONLINE, motivoCancelacion texto libre.
- Duración: fechaHoraFin - fechaHoraInicio = Servicio.duracionMinutos. PROHIBIDO usar intervalo del profesional como duración de cita. Intervalo solo es la rejilla.

### Disponibilidad - Algoritmo cerrado, 5 preguntas en orden
1. ¿Trabaja ese día? Si HorarioProfesional activo = false, no hay cupo.
2. ¿Hay Bloqueo TENANT en esa fecha / hora? Si sí, no hay cupo.
3. ¿Hay Bloqueo PROFESIONAL en esa fecha / hora? Si sí, no hay cupo.
4. ¿Está dentro de horaInicio - horaFin y fuera de almuerzo? Si no, no hay cupo.
5. ¿Choca con otra Cita en PENDIENTE o CONFIRMADA? Si sí, no hay cupo.
- PROHIBIDO overbooking en V1.

### Cancelación - Decisión cerrada
- Admin / dueño puede cancelar siempre, sin penalización para cliente, estado CANCELADA_POR_NEGOCIO.
- Cliente puede cancelar solo si faltan más de horasLimiteCancelacionCliente = 12 horas, estado CANCELADA_POR_CLIENTE, sí baja puntaje -10 como en Sección 13.
- Cliente con menos de 12 horas: NO se muestra botón de cancelar, se muestra texto Llama al negocio.
- Campos en PoliticaAntiNoShow: horasLimiteCancelacionCliente = 12, permiteCancelarCliente = true. PROHIBIDO crear tabla nueva para esto.

### UX Configuración - Para que no sea tela araña
- Al crear profesional, crear horario por defecto automático, no formulario en blanco: L-V 09:00-18:00 almuerzo 13:00-14:00 intervalo 30, Sábado 09:00-13:00 sin almuerzo, Domingo activo = false.
- Botón obligatorio: Copiar Lunes a Martes-Viernes y Copiar a días laborables. Un clic, no 5 formularios.
- Día libre con switch Trabaja este día SI / NO. NO se borra la fila, solo activo = false.
- Bloqueo con botón Marcar no disponible: elige fecha, elige Todo el día o Solo unas horas, elige motivo de lista, guardar.
- PROHIBIDO pedir horaInicio y horaFin obligatorios si es todo el día.

## 17. FUTURO - NO ES OLVIDO, ES DESPUÉS DE V1 - PROHIBIDO HACER EN DÍA 4
- Esta lista es compromiso, no se bota. Se hace después de V1 vendible, en Día 10 Pulir o V2.
- Turnos rotativos y horarios que cambian cada semana.
- Bloqueo recurrente, Ej: todos los primeros lunes del mes, todos los domingos.
- Múltiples sucursales por tenant.
- Calendario drag and drop para mover citas con el mouse.
- Panel Hoy completo en Dashboard: citas del día, pendientes, confirmadas, clientes en riesgo.
- Pantalla de editar Política Anti-No-Show en frontend. Hoy solo por Postman.
- PROHIBIDO hacer cualquiera de estos en Día 4. Si alguien lo pide en Día 4, se responde: está en Sección 17, va después de V1.
- Las tablas de Sección 16 ya están pensadas para agregar esto sin refactorizar: Bloqueo puede agregar campo recurrencia después, Horario puede agregar fechaVigencia después, sin romper lo de V1.

## 18. Dia 4 manana - Backend Horario + Bloqueo + Cita + Errores - Decision cerrada

### Archivos exactos
- entity/HorarioProfesional.java, entity/Bloqueo.java, entity/Cita.java
- repository/HorarioProfesionalRepository.java, repository/BloqueoRepository.java, repository/CitaRepository.java
- service/HorarioService.java, service/BloqueoService.java, service/CitaService.java
- controller/HorarioController.java, controller/BloqueoController.java, controller/CitaController.java
- config/ApiExceptionHandler.java y dto/ErrorResponse.java para errores de toda la API
- PoliticaAntiNoShow suma solo 2 campos: horasLimiteCancelacionCliente int default 12, permiteCancelarCliente boolean default true. Getter exacto: isPermiteCancelarCliente(). PROHIBIDO crear tabla nueva para esto.

### Endpoints exactos
- GET /api/horarios/profesional/{profesionalId} -> horario de 7 dias, crea defaults si no existen
- PUT /api/horarios/profesional/{profesionalId} -> body con lista dias
- POST /api/bloqueos -> 201. GET /api/bloqueos -> lista del tenant. DELETE /api/bloqueos/{id} -> 204, borrado fisico del bloqueo
- GET /api/citas/disponibilidad con parametros profesionalId, servicioId y fecha en formato YYYY-MM-DD
- POST /api/citas -> 201. GET /api/citas con fecha y profesionalId opcionales. GET /api/citas/{id}
- POST /api/citas/{id}/cancelar -> body quien ADMIN o CLIENTE, motivoCancelacion
- POST /api/citas/{id}/reprogramar -> body fechaHoraInicio
- POST /api/citas/{id}/completar y POST /api/citas/{id}/no-show
- Todo filtrado por tenant con TenantHelper. PROHIBIDO devolver datos de otro tenant.

### Horario y disponibilidad
- Defaults al primer GET: L-V 09:00-18:00 almuerzo 13:00-14:00 intervalo 30, Sabado 09:00-13:00 sin almuerzo, Domingo activo false. No se crea el horario dentro de ProfesionalService en V1.
- intervaloMinutos solo puede ser 15, 30 o 60 y solo marca la rejilla de inicios. La duracion real es Servicio.duracionMinutos.
- Un slot existe solo si inicio mas duracion del servicio es menor o igual a horaFin. horaFin es hora de cierre, no hora de ultima entrada.
- Disponibilidad aplica en orden las 5 preguntas de la seccion 16. Sin cupo se devuelve lista slots vacia con 200, no error.
- Choque solo contra citas PENDIENTE o CONFIRMADA. Cita cancelada libera el slot. PROHIBIDO overbooking en V1.

### Bloqueo
- Una sola tabla bloqueos. tipo PROFESIONAL exige profesionalId. tipo TENANT lleva profesionalId null.
- horaInicio y horaFin null significa todo el dia. Si va una hora, van las dos y horaInicio menor que horaFin.
- motivo solo de la lista de la seccion 16: VACACIONES, PERMISO, CAPACITACION, ARREGLO_LOCAL, CALAMIDAD, OTRO.

### Cita, estados y puntaje
- canal ADMIN nace CONFIRMADA. canal ONLINE nace PENDIENTE.
- Solo una cita PENDIENTE o CONFIRMADA se puede cancelar, reprogramar, completar o marcar no-show. Estado cerrado devuelve 409.
- Cancelar ADMIN: CANCELADA_POR_NEGOCIO, sin tocar puntaje ni contadores del cliente.
- Cancelar CLIENTE: solo si permiteCancelarCliente es true y falta mas de horasLimiteCancelacionCliente. Si no, 409 con mensaje Llama al negocio para cancelar. Si si cancela: CANCELADA_POR_CLIENTE, totalCitas mas 1, citasCanceladas mas 1, puntaje menos penalizacionCancelado de la politica.
- Completar: COMPLETADA, totalCitas mas 1, citasCompletadas mas 1, puntaje mas bonificacionAsistencia, maximo 100.
- No-show: NO_SHOW, totalCitas mas 1, citasNoShow mas 1, puntaje menos penalizacionNoShow, minimo 0.
- Reprogramar valida disponibilidad excluyendo la propia cita y recalcula fechaHoraFin con Servicio.duracionMinutos.

### Errores API - Formato unico obligatorio
- Toda respuesta de error de controllers lleva: status, error, mensaje, path. Ejemplo: status 409, error CONFLICT, mensaje Ese horario ya esta ocupado, path /api/citas.
- El frontend muestra el campo mensaje al usuario. PROHIBIDO mostrar solo el codigo 403 o 409 sin mensaje.
- 400: falta parametro, parametro mal formado, JSON o fecha mal formada, datos invalidos. 401: token invalido o vencido. 403: sin permiso. 404: ruta o recurso no encontrado. 405: metodo no permitido. 409: choque de horario, bloqueo, almuerzo, fuera de horario o cita ya cerrada. 500: error interno, se revisa consola del backend.
- El manejador unico es config/ApiExceptionHandler.java. PROHIBIDO crear un formato de error distinto por controller.
- Pendiente conocido: el rechazo sin token o con token vencido ocurre en Seguridad antes de controllers y todavia puede salir 403 vacio. Se corrige con SecurityConfig.java a la vista.

### Repository - Nombres cortos obligatorios
- PROHIBIDO crear metodos derivados con nombre gigante. Se cortan al copiar y rompen el archivo.
- Si la consulta es larga, nombre corto en ingles mas @Query. Ejemplos cerrados: BloqueoRepository.findOnDate, CitaRepository.findByTenantAndRange, CitaRepository.findOverlapping.
- Si en un archivo pegado aparece texto STRIPPED, ese archivo esta mal. Parar, no compilar y pedir el archivo corregido.

## 19. Dia 4 tarde - Frontend Agenda Citas - Decision cerrada

### Archivos y rutas exactas
- pages/citas/citas.ts con CitasComponent, ruta /citas
- pages/horarios/horarios.ts con HorariosComponent, ruta /horarios
- pages/bloqueos/bloqueos.ts con BloqueosComponent, ruta /bloqueos
- models/horario.model.ts, models/bloqueo.model.ts, models/cita.model.ts
- services/horario.service.ts, services/bloqueo.service.ts, services/cita.service.ts
- Dashboard solo activa tarjeta Citas. PROHIBIDO agregar tarjetas Horarios y Dias libres al Dashboard. Se entra desde arriba de la agenda.
- Reutilizar ServicioService.listar, ProfesionalService.listar y ClienteService.listar. PROHIBIDO inventar getServicios, getProfesionales o getClientes.
- Interface Servicio vive en servicio.service.ts. Interface Profesional vive en profesional.service.ts. Interface Cliente vive en models/cliente.model.ts.

### Lenguaje de pantalla para el dueno
- En pantalla se dice: Citas del dia, Horas libres, Dias libres, Agendar cita, Asistio, No vino, Cambiar hora, Marcar no disponible.
- PROHIBIDO mostrar al usuario las palabras Disponibilidad, Bloqueos o No-show como titulo o boton. Esos nombres quedan solo en codigo interno.
- Botones grandes, minimo 48px, con palabra clara y cursor-pointer. Nada de iconitos solos sin texto en acciones importantes.

### Agenda del dia
- PROHIBIDO calendario de mes y columnas por profesional en celular. La agenda es lista del dia con tira de 7 fechas, boton Hoy y Otra fecha con calendario nativo.
- Citas abre siempre en Hoy y filtro Todos. Filtro de profesional siempre con foto o iniciales.
- Siguientes primero, pasadas atenuadas abajo, canceladas ocultas con Ver canceladas.
- Tarjeta de cita muestra hora inicio y fin, cliente, servicio, profesional, foto, estado, telefono y puntaje si el cliente esta en la lista cargada.

### Horas libres y agendar
- Horas libres pide servicio primero, porque la duracion manda. Luego muestra profesional con foto y horas en botones.
- Tocar una hora libre abre Agendar con servicio, profesional, fecha y hora preseleccionados. Solo falta cliente y confirmar.
- Agendar es acordeon de 4 pasos en una sola pantalla: servicio, profesional y hora, cliente, confirmar. PROHIBIDO volver a formulario con selects y fecha escrita a mano.
- Cliente nuevo dentro de Agendar pide solo nombre y telefono. Email y notas van null.
- Aviso de puntaje antes de confirmar: menor a 50 rojo, de 50 a 69 amarillo, con accionRecomendada del cliente.
- Boton Confirmar se desactiva mientras guarda. Si backend responde 409 porque la hora se ocupo, se refrescan las horas, se vuelve al paso 2 y no se pierde servicio ni cliente elegido.
- Agendar y Detalle quedan como modal pegado a la parte inferior. Cristian probo el flujo completo y asi funciona. PROHIBIDO cambiarlo a pantalla completa sin que el lo pida. Solo se revisa en Dia 10 Pulir si en celular real molesta.

### Detalle de cita
- Tocar la tarjeta abre detalle con Llamar, Cambiar hora y Cancelar cita.
- Asistio y No vino solo aparecen desde 30 minutos antes de la cita, para no danar puntaje por accidente.
- Cambiar hora se hace tocando fecha y hora libre, nunca escribiendo fecha y hora.
- Cancelar pide confirmacion y motivo en botones: Cliente pidio, Negocio cerrado, Otro.
- Boton WhatsApp no va hasta Dia 8. PROHIBIDO poner botones falsos.

### Horarios y Dias libres en pantalla
- Horarios elige profesional por foto. Intervalo general 15, 30 o 60 se aplica a todos los dias al guardar.
- Boton Copiar lunes a martes-viernes copia activo, desde, hasta y almuerzo.
- Dias libres permite Todo el negocio o un profesional, un dia o varios dias, todo el dia o solo unas horas.
- Motivos en botones con texto humano: Vacaciones, Permiso, Capacitacion, Arreglo del local, Calamidad, Otro.
- Lista de Dias libres muestra solo proximos y eliminar pide confirmacion en la misma tarjeta.

### Pendientes que no se deben olvidar
- Los services apuntan a localhost:8080. Para celular fisico hay que centralizar la direccion de la API con la IP de la compu antes de probar. PROHIBIDO cambiar un solo service y dejar los demas en localhost.
- Panel Hoy completo va en Dia 10 Pulir. En Dashboard solo queda el texto avisando eso.

## 20. Dia 5 manana - Reserva publica backend - Decision cerrada

### Archivos y rutas exactas
- dto/NegocioPublicoResponse.java: nombreNegocio, slug, telefono
- dto/ServicioPublicoResponse.java: id, nombre, descripcion, duracionMinutos int, precio BigDecimal
- dto/ProfesionalPublicoResponse.java: id, nombre, especialidad, fotoUrl
- dto/ReservaPublicaResponse.java: negocio, servicios, profesionales
- dto/ReservaPublicaRequest.java: servicioId, profesionalId, fechaHoraInicio, clienteNombre, clienteTelefono
- dto/ReservaPublicaCreadaResponse.java: citaId, estado, negocioNombre, servicioNombre, profesionalNombre, fechaHoraInicio, fechaHoraFin, clienteNombre
- dto/MiNegocioResponse.java: nombreNegocio, slug, telefono
- service/ReservaPublicaService.java
- controller/ReservaPublicaController.java con ruta /api/public/reserva
- controller/NegocioController.java con ruta /api/mi-negocio
- PROHIBIDO crear tabla nueva para reserva publica en V1.

### Endpoints - Decision cerrada
- GET /api/public/reserva/{slug} -> publico sin login. Negocio, servicios activos y profesionales activos con foto, en una sola llamada.
- GET /api/public/reserva/{slug}/disponibilidad?profesionalId=&servicioId=&fecha=YYYY-MM-DD -> publico sin login. Devuelve DisponibilidadResponse igual que admin.
- POST /api/public/reserva/{slug}/citas -> publico sin login. Devuelve 201 ReservaPublicaCreadaResponse con estado PENDIENTE.
- GET /api/mi-negocio -> con token. Devuelve nombreNegocio, slug y telefono del tenant logueado.
- POST /api/citas/{id}/confirmar -> con token. Solo pasa PENDIENTE a CONFIRMADA. Si no esta pendiente responde 409.
- Link publico final: qpuntual.app/r/{slug}. Ruta frontend local: /r/{slug}. PROHIBIDO inventar otra ruta.

### Seguridad publica - No negociable
- En SecurityConfig solo son publicos /api/auth/**, /api/public/**, /actuator/health y /actuator/info. Todo lo demas pide token.
- Sin token responde 401 JSON y sin permiso responde 403 JSON, siempre con status, error, mensaje y path. PROHIBIDO volver a dejar error vacio.
- El slug manda el tenant. Se busca en minusculas y sin espacios. Slug inexistente o tenant activo false responde 404 Negocio no encontrado.
- Servicio y profesional deben pertenecer a ese tenant y estar activos. Si no, 404. PROHIBIDO confiar en IDs que manda el frontend.
- Lo publico solo expone nombreNegocio, slug, telefono del negocio, servicios activos y profesionales activos con foto.
- PROHIBIDO exponer en lo publico: email del negocio, tenantId, lista de clientes, puntaje, contadores, notas ni datos de otro tenant.
- ReservaPublicaController no lleva @CrossOrigin. Manda el CORS global de SecurityConfig.
- CORS de desarrollo permite localhost:4200, 127.0.0.1:4200 e IP privada de la compu en puerto 4200 para probar en celular. Antes de deploy se cambia al dominio real.

### Reutilizacion de CitaService - Decision cerrada
- CitaService tiene disponibilidad(Tenant tenant, UUID profesionalId, UUID servicioId, LocalDate fecha) y crear(Tenant tenant, CitaRequest request).
- Los metodos admin disponibilidad(...) y crear(...) delegan usando tenantHelper.getTenant().
- PROHIBIDO duplicar en ReservaPublicaService la logica de horario, almuerzo, bloqueos o choque de citas. Esa logica vive solo en CitaService.motivoNoDisponible.
- El POST publico vuelve a validar disponibilidad dentro de CitaService.crear. Si la hora se ocupo responde 409.

### Cliente publico - Decision cerrada
- Solo se pide clienteNombre y clienteTelefono. Sin cuenta, sin email, sin contrasena.
- Nombre se limpia de espacios y debe tener minimo 3 caracteres.
- Telefono se normaliza a formato 09xxxxxxxx. Se acepta 0991234567, +593991234567, con espacios y 991234567. Otro formato responde 400.
- Cliente se busca por telefono normalizado dentro del mismo tenant, usando ClienteRepository.findByTenantId.
- Si ya existe se reutiliza, conserva puntaje e historial, se actualiza nombre y telefono normalizado, y si estaba desactivado se reactiva.
- Si no existe se crea con email null, notas null, activo true y puntajeInicial de PoliticaAntiNoShow. Si no hay politica, 100.
- Si el puntaje es menor a umbralMuyRiesgoso de la politica, o menor a 30 si no hay politica, no reserva online. Responde 409 Para reservar, llama o escribe al negocio. PROHIBIDO mostrarle su puntaje o nivel.
- Maximo 3 citas futuras activas por cliente en el mismo negocio, contando PENDIENTE y CONFIRMADA. Si ya tiene 3 responde 409.

### Reglas de reserva online
- Cita online siempre canal ONLINE y estado PENDIENTE.
- Anticipacion minima 1 hora. Disponibilidad publica no ofrece slots que empiecen antes de ahora mas 60 minutos, y el POST tambien lo valida.
- Ventana maxima 60 dias. Fecha pasada responde 400. Fecha mayor a 60 dias responde 400.
- Duracion sigue saliendo de Servicio.duracionMinutos. Intervalo del profesional solo es la rejilla.
- Sin cancelacion publica en Dia 5. Eso necesita link con token seguro y va despues. Hoy el cliente llama o escribe al negocio.
- PROHIBIDO agregar captcha, codigo por telefono, pago o email obligatorio en Dia 5.