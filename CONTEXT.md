# QPuntual - CONTEXT.md
# Único archivo de contexto para continuar en cualquier chat.
# Al empezar un chat nuevo, decir: "Lee CONTEXT.md, seguimos en el siguiente paso que dice ULTIMO ESTADO"

## ULTIMO ESTADO - LEER PRIMERO (actualizar al final de cada día)
- Hasta donde llegamos: Día 1 TERMINADO y con commit pendiente de hacer.
- Qué está funcionando: Backend Auth JWT + Login/Register con plantilla Tailwind ya bonita en celular. Sin errores en VS Code.
- Qué está funcionando: Backend Auth + Servicios + Profesionales con foto + Clientes con score parametrizable. Frontend Login/Register/Dashboard/Servicios/Profesionales/Clientes.
- Backend Horario + Bloqueo + Cita base funcionando y probado en Postman. Falta Dia 4 tarde frontend.
- Hasta donde llegamos: Dia 4 tarde frontend implementado. Dashboard ya tiene tarjeta Citas activa. Agenda, Horas libres, Agendar, Detalle, Horarios y Dias libres creados.
- Prueba reportada por Cristian: flujo Agendar cita completo OK. El modal queda pegado a la parte inferior y asi se puede seguir todo el flujo. Decision: NO aplicar la propuesta de pantalla completa. Solo se revisa en Dia 10 Pulir si en celular real molesta.
- Backend de reserva publica implementado y probado en Postman. Las 9 pruebas salieron como se esperaba.
- Dia 5 Mañana TERMINADO


Lo que está funcionando:
- Backend Día 3 mañana OK: Clientes API + Política Anti-No-Show por tenant. 6 pruebas Postman OK.
- Frontend Día 3 tarde OK: Pantalla Clientes con lista, buscador, ficha con puntaje grande, nivel con color, acción recomendada, contadores y botones Asistió / No-show / Canceló.
- Backend Día 2 mañana OK: Servicios y Profesionales API con foto, 4 pruebas Postman OK, tablas creadas.
- Frontend Día 2 tarde OK: Pantallas Servicios y Profesionales crean, editan y eliminan. Dashboard con RouterModule y AuthService corregido.
- Foto de profesional se guarda y se muestra. En la lista abajo se ve la foto redonda de Mario Pérez.
- Dashboard: Es el hub de acceso, no solo pantalla de prueba. Cada pantalla nueva que se crea, se agrega su tarjeta en Dashboard antes de cerrar el día. Hoy tiene: Servicios, Profesionales, Clientes activos, Citas en gris como Próximamente Día 4. Panel Hoy sigue vacío hasta Día 4. Diseño actual se mantiene, no se rediseña hasta Día 10 Pulir.
- GET y PUT horario por profesional con defaults automaticos, crear/listar/eliminar bloqueos PROFESIONAL y TENANT, disponibilidad por profesional/servicio/fecha, crear/listar/ver citas, cancelar, reprogramar, completar y no-show.
- Pruebas Postman Dia 4 manana: 9 pruebas OK. Reprueba de choque OK: segundo POST misma hora da 409 con mensaje claro. Reprueba sin ID en URL OK: da 404 con mensaje claro.
- Citas abre en Hoy, con tira de 7 fechas, boton Hoy y Otra fecha con calendario nativo del celular.
- Pestanas Citas del dia y Horas libres. Filtro por profesional con foto, empezando en Todos.
- Agenda muestra siguientes primero, pasadas atenuadas abajo y canceladas ocultas con Ver canceladas. Tarjeta muestra hora inicio y fin, cliente, servicio, profesional, foto, estado, telefono y puntaje.
- Horas libres: primero se elige servicio, luego se ve cada profesional con foto y sus horas en botones. Tocar una hora abre Agendar con servicio, profesional, fecha y hora ya elegidos.
- Agendar cita en acordeon de 4 pasos: servicio, profesional y hora, cliente, confirmar. Cliente nuevo se crea ahi mismo solo con nombre y telefono. Si el puntaje es bajo sale aviso de riesgo antes de confirmar.
- Detalle de cita al tocar la tarjeta: Llamar, Cambiar hora tocando una hora libre, Cancelar con motivo en botones. Asistio y No vino solo aparecen desde 30 minutos antes de la cita.
- Horarios: profesional por foto, 7 dias con Trabaja, desde, hasta, almuerzo, intervalo general 15, 30 o 60 y boton Copiar lunes a martes-viernes.
- Dias libres: Todo el negocio o un profesional, un dia o varios dias, todo el dia o solo unas horas, motivo en botones y lista de proximos con eliminar confirmado.
- GET /api/public/reserva/{slug} sin login devuelve negocio, servicios activos y profesionales activos con fotoUrl, solo de ese tenant.
- GET /api/public/reserva/{slug}/disponibilidad?profesionalId=&servicioId=&fecha=YYYY-MM-DD sin login devuelve horas libres, sin ofrecer horas que empiecen en menos de 1 hora.
- POST /api/public/reserva/{slug}/citas sin login crea la cita canal ONLINE y estado PENDIENTE. Devuelve 201.
- Si la hora ya fue tomada responde 409 Ese horario ya esta ocupado. El POST vuelve a validar disponibilidad, no confia en el frontend.
- Cliente publico se reconoce por telefono dentro del negocio. 0991234567 y +593991234567 son el mismo cliente, no se duplica y conserva puntaje e historial.
- Cliente nuevo se crea solo con nombre y telefono, con puntajeInicial de la politica del negocio.
- Telefono invalido responde 400. Slug inexistente o negocio inactivo responde 404 Negocio no encontrado.
- GET /api/mi-negocio con token devuelve nombreNegocio, slug y telefono del negocio logueado, para armar y copiar su link en la tarde.
- POST /api/citas/{id}/confirmar con token pasa una cita PENDIENTE a CONFIRMADA. En agenda ya se ve la cita online pendiente y se puede confirmar por Postman.
- Sin token en ruta protegida ya responde 401 JSON con status, error, mensaje y path. Quedo cerrado el pendiente del 403 vacio.


Lo que se decidió :
1. Score parametrizable por tenant, no fijo. Política con 8 números: puntajeInicial, bonificacionAsistencia, penalizacionNoShow, penalizacionCancelado, umbralConfiable, umbralAceptable, umbralRiesgo, umbralMuyRiesgoso.
2. Escalafón 5 niveles: >=90 CONFIABLE Reserva normal, 70-89 ACEPTABLE Recordatorio extra, 50-69 RIESGO Pedir anticipo, 30-49 MUY_RIESGOSO Solo con anticipo completo, 0-29 BLOQUEADO No reserva online solo por llamada.
3. Historial = contadores en Cliente, sin tabla historial separada en V1.
4. DELETE cliente = desactivar activo = false, no borrado físico. Desactivar nunca es automático.
5. Si el dueño cambia la política, no se recalculan puntajes viejos. Solo eventos nuevos usan política nueva.
6. Pantalla Clientes muestra política actual solo lectura. Pantalla de editar política va en Día 10 Pulir, no en Día 3.
7. Foto se guarda como Data URL base64 en TEXT, no como path. Ejemplo: data:image/jpeg;base64,...
8. Botón de foto corregido: input feo del navegador oculto, botón real azul con cursor-pointer, hover y active.
9. Estilos estandarizados a .scss en todo el frontend. PROHIBIDO .css en componentes y PROHIBIDO nombre.component.ts.
Decisión Día 4 congelada 14 Dic:
- Mañana hacemos SOLO: HorarioProfesional semanal por profesional con almuerzo, día libre e intervalo 15/30/60. Bloqueo único para PROFESIONAL y TENANT por fecha. Cita base con estados PENDIENTE, CONFIRMADA, COMPLETADA, NO_SHOW, CANCELADA_POR_CLIENTE, CANCELADA_POR_NEGOCIO. Cancelación admin siempre, cliente solo si faltan más de 12 horas.
- Duración de cita viene de Servicio.duracionMinutos. Profesional solo pone rejilla con intervaloMinutos.
- Disponibilidad con 5 preguntas en orden: 1. ¿Trabaja ese día? 2. ¿Bloqueo TENANT? 3. ¿Bloqueo PROFESIONAL? 4. ¿Dentro de horario y fuera de almuerzo? 5. ¿Choca con otra cita?
- UX: Al crear profesional, defaults L-V 09:00-18:00 almuerzo 13:00-14:00 intervalo 30, Sábado 09:00-13:00 sin almuerzo, Domingo libre. Botón Copiar Lunes a Martes-Viernes. Día libre con switch Trabaja SI/NO. Bloqueo con botón Marcar no disponible, todo el día o parcial, motivo de lista.
10. Horario por defecto se crea solo en el primer GET horario o primera disponibilidad: L-V 09:00-18:00 almuerzo 13:00-14:00 intervalo 30, Sabado 09:00-13:00 sin almuerzo, Domingo activo false. No se toco ProfesionalService.
11. Duracion de cita viene de Servicio.duracionMinutos. Intervalo del profesional solo es la rejilla de inicios.
12. Slot solo se crea si el servicio completo termina antes o justo en horaFin. Ejemplo cierre 17:00 y servicio 60 min: ultimo slot 16:00, no existe 16:30. horaFin es cierre, no ultima entrada.
13. Disponibilidad aplica las 5 preguntas de REGLAS seccion 16 en orden: trabaja ese dia, bloqueo TENANT, bloqueo PROFESIONAL, dentro de horario y fuera de almuerzo, no choca con cita PENDIENTE o CONFIRMADA.
14. Cita canal ADMIN nace CONFIRMADA. Cita canal ONLINE nace PENDIENTE. La pantalla publica ONLINE es Dia 5, hoy solo quedo el backend listo.
15. Cancelar ADMIN: estado CANCELADA_POR_NEGOCIO, no toca puntaje ni contadores del cliente.
16. Cancelar CLIENTE: solo si permiteCancelarCliente es true y faltan mas de horasLimiteCancelacionCliente, hoy 12. Estado CANCELADA_POR_CLIENTE y si baja puntaje segun politica. Si faltan 12 horas o menos, error 409 con mensaje Llama al negocio para cancelar.
17. Completar registra ASISTIO y no-show registra NO_SHOW en contadores y puntaje del cliente usando la politica del tenant. Una cita ya cerrada no se puede volver a completar, cancelar ni reprogramar, para no duplicar puntaje.
18. Reprogramar valida disponibilidad excluyendo la propia cita, mantiene el estado y recalcula fechaHoraFin con la duracion del servicio.
19. Errores API con formato unico claro desde hoy: status, error, mensaje, path. El frontend muestra mensaje.
- Archivos tocados Dia 4 manana:
- Backend entity: HorarioProfesional.java, Bloqueo.java, Cita.java nuevos. PoliticaAntiNoShow.java actualizado con horasLimiteCancelacionCliente y permiteCancelarCliente.
- Backend repository: HorarioProfesionalRepository.java, BloqueoRepository.java, CitaRepository.java nuevos.
- Backend dto: HorarioDiaRequest, ActualizarHorarioRequest, HorarioDiaResponse, HorarioProfesionalResponse, BloqueoRequest, BloqueoResponse, CitaRequest, CitaResponse, CancelarCitaRequest, ReprogramarCitaRequest, SlotDisponibleResponse, DisponibilidadResponse, ErrorResponse.
- Backend service: HorarioService.java, BloqueoService.java, CitaService.java nuevos.
- Backend controller: HorarioController.java, BloqueoController.java, CitaController.java nuevos.
- Backend config: ApiExceptionHandler.java nuevo, manejador global de errores.
- Errores ya resueltos Dia 4 manana, no repetir:
- Nombres de metodo repository derivados gigantes se cortaron al copiar y aparecio texto STRIPPED en BloqueoRepository y CitaRepository. Solucion: nombre corto mas @Query. Si vuelve a aparecer STRIPPED, parar y no dejarlo en el codigo.
- Duration no tiene isAfter. Para comparar duraciones se usa compareTo.
- El choque de cita daba 403 en vez de 409 porque la respuesta de error pasaba por la ruta interna de error sin usuario JWT y Seguridad la tapaba. Solucion: ApiExceptionHandler responde directo con JSON claro.
- Que no exista slot 16:30 con cierre 17:00 no es error si el servicio dura mas de 30 minutos. Ver decision 3.

Archivos tocados o creados:
- Backend: entity/Cliente.java, entity/PoliticaAntiNoShow.java, repository/ClienteRepository.java, repository/PoliticaAntiNoShowRepository.java, dto/ClienteRequest.java, dto/ClienteResponse.java, dto/RegistrarEventoRequest.java, dto/PoliticaAntiNoShowRequest.java, dto/PoliticaAntiNoShowResponse.java, service/ClienteService.java, service/PoliticaAntiNoShowService.java, controller/ClienteController.java, controller/PoliticaAntiNoShowController.java
- Frontend: models/cliente.model.ts, models/politica-anti-no-show.model.ts, services/cliente.service.ts, services/politica-anti-no-show.service.ts, pages/clientes/clientes.ts, clientes.html, clientes.scss, app.routes.ts con ruta /clientes
- REGLAS.md -> agregadas secciones 13 y 14 Clientes + Score
- CONTEXT.md -> este bloque actualizado.
- frontend/src/app/pages/profesionales/profesionales.html -> botón Elegir foto / Cambiar foto con input hidden + botón real, foto redonda clicable.
- frontend/src/app/pages/profesionales/profesionales.ts -> agregado nombreArchivo, validación tipo image/ y tamaño max 1 MB en onFileSelected, previewFoto y fotoUrl con base64.
- REGLAS.md -> agregadas secciones 10 Fotos, 11 Inputs de archivo, 12 Estilos y nombres.
- CONTEXT.md -> este bloque actualizado.
- Frontend models: horario.model.ts, bloqueo.model.ts, cita.model.ts
- Frontend services: horario.service.ts, bloqueo.service.ts, cita.service.ts
- Frontend pages: citas/citas.ts, citas/citas.html, citas/citas.scss, horarios/horarios.ts, horarios/horarios.html, horarios/horarios.scss, bloqueos/bloqueos.ts, bloqueos/bloqueos.html, bloqueos/bloqueos.scss
- Frontend actualizados: app.routes.ts con rutas citas, horarios y bloqueos. dashboard.html con Citas activa y Panel Hoy movido a Dia 10.
- Backend dto: NegocioPublicoResponse.java, ServicioPublicoResponse.java, ProfesionalPublicoResponse.java, ReservaPublicaResponse.java, ReservaPublicaRequest.java, ReservaPublicaCreadaResponse.java, MiNegocioResponse.java
- Backend service: ReservaPublicaService.java
- Backend controller: ReservaPublicaController.java, NegocioController.java
- repository/ClienteRepository.java: agregado findByTenantId(UUID tenantId)
- service/CitaService.java: nuevos metodos disponibilidad(Tenant, ...) y crear(Tenant, ...). Admin sigue entrando con tenant del token. Agregado confirmar(UUID id)
- controller/CitaController.java: agregado POST /{id}/confirmar
- config/SecurityConfig.java: /api/public/** publico, CORS para localhost e IP local de la compu en puerto 4200, errores 401 y 403 en JSON


Reglas nuevas que no se deben romper:
- Foto: @Column TEXT en foto_url, nunca varchar(255). Formatos JPG, PNG, WebP, GIF. Recomendado JPG. Max 1 MB.
- Input file: nunca visible con estilo por defecto. Siempre input hidden + button con cursor-pointer, hover, active.
- Estilos: siempre .scss. Páginas siempre nombre.ts + nombre.html + nombre.scss. En .ts: templateUrl './nombre.html', styleUrl './nombre.scss'.
- Si Copilot marca error en styleUrl, primero verificar que el archivo exista con esa extensión.
- Clientes: nunca editar puntaje a mano, solo por registrar-evento. Nunca borrar físico, solo desactivar. Nunca bloqueo automático. 
- Datos exactos que no se deben volver a inventar: ServicioService.listar, ProfesionalService.listar y ClienteService.listar. La interface Servicio vive en servicio.service.ts y Profesional vive en profesional.service.ts. Cliente vive en models/cliente.model.ts. Cliente nuevo rapido usa ClienteService.crear con nombre, telefono, email null y notas null.
- Link final: qpuntual.app/r/{slug}. En local la ruta frontend sera /r/{slug}. El dominio llega en deploy, la ruta no cambia.
- Cita online siempre nace PENDIENTE. El dueno confirma o cancela. Nadie se auto-confirma.
- Cliente publico solo pone nombre y telefono. Sin cuenta, sin email, sin contrasena.
- Anticipacion minima online 1 hora. Ventana maxima 60 dias. Maximo 3 citas futuras activas por telefono en el mismo negocio.
- Cliente con puntaje menor a umbralMuyRiesgoso no reserva online, solo por llamada o escribiendo al negocio. No se le muestra su puntaje.
- Lo publico nunca expone email del negocio, tenantId, lista de clientes ni puntajes.


Pendiente inmediato:
    1. Falta Dia 5 tarde: pantalla publica /r/{slug} sin login, elegir servicio, profesional por foto, fecha, hora, nombre y telefono, y pantalla de reserva recibida.
    2. Falta boton Confirmar cita en el detalle de agenda cuando la cita esta PENDIENTE, usando POST /api/citas/{id}/confirmar que ya existe.
    3. Falta mostrar y copiar el link publico del negocio usando GET /api/mi-negocio.
    4. Para probar en celular fisico hay que centralizar la direccion de la API con la IP de la compu. PROHIBIDO cambiar un solo service y dejar los demas en localhost.
    5. app.routes.ts sigue sin guard. El backend protege la API con token. Revisar guard antes de vender o en Dia 10 Pulir.
    6. Antes de deploy, CORS debe quedar solo con el dominio real. Los patrones de IP local son solo para desarrollo.
- Siguiente objetivo exacto: Dia 5 tarde frontend reserva publica /r/{slug} + boton Confirmar en agenda + copiar link del negocio. Verificacion en celular en incognito, sin loguearse, viendo la foto del profesional.
- Futuro que NO se hizo hoy: cancelacion publica con link y token, captcha, codigo por telefono, pago por transferencia, boton WhatsApp Dia 8, Panel Hoy completo Dia 10, dominio y deploy.

### Deuda técnica detectada Día 5 tarde: código deprecado, corregir antes de vender la V1
- Angular 20 marca *ngIf como deprecado, reemplazo @if, eliminación prevista en v22. Lo mismo aplica a *ngFor y *ngSwitch, reemplazos @for y @switch.
- Las pantallas ya hechas usan *ngIf y *ngFor en varias plantillas: citas, horarios, bloqueos, clientes, servicios, profesionales, reserva pública y otras. Compila y funciona hoy, pero hay que migrarlas todas a @if, @for con track y @switch, y quitar CommonModule donde solo se usaba para eso.
- Ya corregido en Día 5 tarde: tarjeta Mi link de reservas en dashboard y botón Confirmar cita en citas.html van con @if. También se quitó document.execCommand de copiarLink por deprecado.
- La migración total se hace en Día 10 Pulir o en un bloque de limpieza dedicado antes del despliegue, no mezclada con las pruebas del Día 5. Al terminar, buscar *ngIf, *ngFor y *ngSwitch en frontend/src y debe dar 0 resultados.

## Proyecto
QPuntual es un Micro-SaaS de agendamiento anti-no-show para clínicas, salones de belleza y veterinarias en Ecuador.
El negocio crea su cuenta, configura servicios, profesionales y horarios. El cliente reserva por link público sin crear cuenta, confirma por link, recibe recordatorio por 【entity-WhatsApp¦canonical_name=WhatsApp】 y paga por transferencia con foto de comprobante. El negocio aprueba y la cita queda RESERVADO, si no queda PENDIENTE.
Meta: V1 terminada, bonita y vendible, no solo MVP. Lo que vende es que sea muy fácil de usar en el celular.

## Stack y versiones FIJAS - NO CAMBIAR sin avisar
- Java 21.0.3, Spring Boot 4.0.10, PostgreSQL 16
- Node 22.20.0, npm 10.9.3, Angular CLI 20.3.0
- Docker 28.5.1, Git 2.50.1, Windows 11 Home, VS Code, Postman
- Repo: qpuntual, una sola repo con backend/ y frontend/
- Ruta local: C:\Apps\qpuntual
- Siempre correr antes de ng: nvm use 22.20.0
- Puertos: frontend 4200, backend 8080, Postgres en Docker
- Postgres local instalado se dejó apagado, no desinstalado. Se usa Postgres en Docker. Usuario y clave de Postgres local se olvidaron, por eso se usa Docker.

## Arquitectura y decisiones que NO se cambian
- Multi-tenant por tenant_id en JWT. Cada negocio ve solo sus datos.
- Backend es API REST para probar en Postman. Frontend es PWA Angular.
- Roles V1: Dueño del negocio (admin), Profesional (ver su agenda, a futuro), Super Admin. V1 se enfoca en Dueño.
- V1 scope A-J todo incluido: A registro negocio + login, B servicios/profesionales/horarios, C calendario negocio crear/reprogramar/cancelar, D link público sin cuenta, E recordatorio 【entity-WhatsApp¦canonical_name=WhatsApp】, F confirmación cliente por link, G score anti-no-show, H pago transferencia con foto + aprobación manual, I panel Hoy, J Super Admin.
- 【entity-WhatsApp¦canonical_name=WhatsApp】 V1: SOLO link wa.me con mensaje, NO API oficial de 【entity-WhatsApp¦canonical_name=WhatsApp】.
- Pagos V1: SOLO transferencia con foto, SIN pasarela, SIN OCR. El admin verifica en panel y pone RESERVADO. Si no, queda PENDIENTE.
- Selección de profesional: mostrar FOTO del profesional, no solo nombre, porque el cliente reconoce cara, no nombre.
- Horario de trabajo: 2h mañana + 2h tarde, Lunes a Sábado, Domingo libre. Revisión mañana 12:30pm, tarde 19:00.
- Calendario: Mié 9 Dic a Mié 23 Dic, 13 días de trabajo, 26 objetivos. Domingos 13 y 20 libres.
- Regla de cada objetivo: Mañana = lógica/backend y termina con endpoint probado en Postman. Tarde = pantalla/PWA y termina con algo visible en el celular. Cada objetivo termina con commit en Git, sin código a medias.

## Diseño / Plantilla Frontend - REGLAS OBLIGATORIAS
- Sin logo todavía. Isotipo debe ser Q como reloj.
- Mobile-first, limpio, paleta clara. Fondo de página slate-100, tarjeta blanca rounded-2xl shadow-lg, max-w-md centrada.
- NO usar Angular Material para inputs. Los inputs son 100% Tailwind.
- Plantilla fija para todos los inputs: Label ARRIBA del input, nunca flotante adentro. Label: block text-sm font-medium text-slate-700 mb-1. Input: w-full rounded-xl border border-slate-300 px-4 py-3 text-base text-slate-900 outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-100.
- Botón principal: w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 rounded-xl cursor-pointer disabled:cursor-not-allowed disabled:bg-slate-300 disabled:text-slate-500 active:scale-[0.98] transition select-none touch-manipulation.
- Links: cursor-pointer hover:underline, color text-blue-600 font-semibold.
- Regla experta: Todo lo clicable lleva cursor-pointer. Todo lo deshabilitado lleva disabled:cursor-not-allowed. En Tailwind 4 el botón por defecto NO trae manito, hay que ponerlo a mano.
- Regla experta Angular: El nombre en formControlName del .html TIENE que ser exactamente igual al nombre en el FormGroup del .ts. Si no coinciden, el input se ve con texto pero el form queda vacío, inválido y el botón queda gris para siempre.

## Lecciones / Errores ya resueltos - NO REPETIR
- Material + Tailwind 4 pelean por el borde del input. Material hace el borde con 3 pedazos y Tailwind lo resetea a 0. Por eso salía rayita vertical en la mitad y label montado. Solución: dejar Material para inputs y usar Tailwind puro.
- provideAnimationsAsync está deprecated en Angular 20.3. provideAnimations también está deprecated desde 20.2 porque @angular/animations quedó deprecated y ahora se usa CSS + animate.enter / animate.leave. Solución en QPuntual: NO poner ningún provider de animaciones en app.config.ts. El label flotante no lo necesitaba, era CSS + tema.
- tsconfig.app.json daba error: "rootDir must be explicitly set". Solución: agregar "rootDir": "./src" en compilerOptions de tsconfig.app.json. No tocar tsconfig.json.
- styles.scss correcto: primero @use "tailwindcss"; después @use '@angular/material' as mat; después @include mat.theme con primary azure-palette. Si no se pone @include mat.theme, el mat-card sale transparente y el botón sin color.

## Estado por días
- Día 0 HECHO: Entorno listo. Frontend 4200, backend 8080 con actuator/health UP, Postgres Docker Up, commit limpio, CONTEXT.md creado.
- Día 1 HECHO: Backend Auth JWT + Frontend Login/Register/Dashboard.
    - Backend: POST /api/auth/register, POST /api/auth/login, GET /api/auth/me verificados en Postman. Tablas tenants y usuarios creadas.
    - Frontend: AuthService, login, register, dashboard, authGuard. Plantilla Tailwind aplicada. Inputs con label arriba, botón azul, cursor-pointer.
    - Bugs de Día 1 ya corregidos: tema Material, animaciones deprecated quitadas, tsconfig rootDir, nombres formControlName iguales en .html y .ts.
    - Commit pendiente: "Dia 1: Auth JWT + login register + plantilla Tailwind"
- Día 2 HECHO:
  - Aclarado almacenamiento de fotos: FileReader.readAsDataURL convierte la foto a base64, backend la guarda en foto_url TEXT, frontend la muestra con <img [src]="fotoUrl">. No se guarda path C:\... por seguridad del navegador.
  - Corregido UX de foto: antes se veía "Seleccionar archivo Ningún archivo seleccionado" como texto. Ahora botón azul "Elegir foto / Cambiar foto" con cursor de manito y nombre del archivo abajo.
  - Estandarizado frontend a .scss: profesionales.css debe renombrarse a profesionales.scss para que coincida con styleUrl en profesionales.ts línea 12. Se elimina uso de .css y de .component.ts.

## Plan detallado futuros días
- Día 2 - Servicios + Profesionales con foto.
  Mañana: API servicios y profesionales, con foto, CRUD, multi-tenant. Probar en Postman.
  Tarde: Pantallas Servicios y Profesionales con tarjeta con foto, nombre, especialidad. Verificar crear profesional con foto visible en celular.
- Día 3 - Clientes + Score anti-no-show.
  Mañana: API clientes, historial, score.
  Tarde: Pantalla Clientes con score visible, lista y ficha.
- Día 4 - Citas negocio.
  Mañana: API citas crear/reprogramar/cancelar, estados PENDIENTE/RESERVADO/CANCELADO.
  Tarde: Calendario del negocio en celular, crear cita, reprogramar, cancelar.
- Día 5 - Reserva pública sin cuenta.
  Mañana: API pública por slug, sin login, listar servicios y profesionales.
  Tarde: Pantalla pública de reserva, elegir servicio, profesional con foto, fecha y hora. Probar link en celular.
- Día 6 - Panel Hoy + Confirmación por link.
  Mañana: API panel Hoy y confirmación por token/link.
  Tarde: Pantalla Hoy del negocio y pantalla de confirmación para el cliente.
- Día 7 - Pago por transferencia.
  Mañana: API subir foto de comprobante, listar pendientes de aprobación.
  Tarde: Pantalla cliente subir foto, pantalla negocio aprobar y poner RESERVADO/PENDIENTE.
- Día 8 - Recordatorio WhatsApp wa.me.
  Mañana: Generar link wa.me con mensaje de recordatorio y confirmación.
  Tarde: Botón WhatsApp en cita y en panel Hoy, probar en celular que abre WhatsApp.
- Día 9 - Super Admin.
  Mañana: API Super Admin listar negocios, ver estado.
  Tarde: Pantalla Super Admin.
- Día 10 - Pulir PWA + pantallas móviles.
  Mañana: Revisar todas las pantallas en celular, consistencia de plantilla.
  Tarde: Instalar PWA, iconos, probar como app.
- Día 11 - Deploy.
  Mañana: Deploy backend + DB.
  Tarde: Deploy frontend PWA y probar link público real.
- Día 12 - Pruebas con negocios demo.
  Mañana y tarde: Probar con salón y clínica, corregir errores reales.
- Día 13 - Checklist final V1 + material de venta.
  Mañana: Checklist V1 completo.
  Tarde: Capturas y demo para vender.
- Día 14 - Cierre V1 vendible Mié 23 Dic 19:00.

## Negocios demo
- Amiga con salón de belleza, varias especialistas, servicios cortes, peinados, maquillaje, uñas.
- Amigo con clínica dental, 3 profesionales: dentista general, especialista en brackets, prótesis o dentista infantil, no está seguro cuál es el tercero. Confirmar al probar.

## Hosting elegido
- Inicio gratis/muy barato sin clientes: Cloudflare Pages para frontend + Render para backend + Neon para Postgres.
- Comparados: Railway, Fly.io, DigitalOcean, Hetzner + Coolify, Oracle Always Free. Se eligió Cloudflare + Render + Neon por precio al crecer, respaldo y soporte para este stack.

## Comandos útiles
- Frontend: cd C:\Apps\qpuntual\frontend, nvm use 22.20.0, ng serve
- Backend: correr Spring Boot con Java, solo Postgres en Docker
- Commit: cd C:\Apps\qpuntual, git add ., git commit -m "mensaje", git push
- Reiniciar TS en VS Code: Ctrl + Shift + P, TypeScript: Restart TS Server

## FUTURO - NO ES OLVIDO, ES DESPUÉS DE V1:
- Turnos rotativos, horarios que cambian cada semana
- Bloqueo recurrente tipo todos los primeros lunes del mes
- Múltiples sucursales
- Calendario drag and drop para mover citas
- Panel Hoy completo en Dashboard con citas del día y clientes en riesgo, va en Día 10 Pulir
- Pantalla de editar Política Anti-No-Show, va en Día 10 Pulir, hoy solo por Postman
- Todo esto NO se hace en Día 4, para no convertir la configuración en tela araña. Tablas ya quedan listas para agregarlo sin refactorizar.

## Reglas para el asistente en nuevo chat
- NO volver a preguntar: máquina, versiones, tiempo, scope A-J, roles, WhatsApp, pagos, diseño, negocios demo. Todo ya está arriba.
- Actuar como arquitecto + project manager + experto Angular. Dar pasos detallados, sin opciones que no se encuentran, con archivo exacto, código completo para copiar y pegar.
- Cada objetivo termina con algo probado: Postman en la mañana, pantalla visible en celular en la tarde, y commit.
- Si hay error de frontend, revisar primero: nombres iguales en .html y .ts, plantilla Tailwind, cursor-pointer, y que no se esté usando Material para inputs.
- Al final de cada día, actualizar solo ULTIMO ESTADO y marcar el día como HECHO en este archivo, y hacer commit del archivo.