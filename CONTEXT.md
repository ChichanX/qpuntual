# QPuntual - CONTEXT.md
# Único archivo de contexto para continuar en cualquier chat.
# Al empezar un chat nuevo, adjuntar CONTEXT.md y REGLAS.md y decir:
# "Hola Meta, lee CONTEXT.md y REGLAS.md. Seguimos en el Día 6 desde ULTIMO ESTADO. Actúa como arquitecto, project manager, dueño de negocio con citas y experto Angular. Decide tú y no me des opciones innecesarias."

## ULTIMO ESTADO - LEER PRIMERO (actualizar al final de cada día)

- Fecha de cierre: Martes 22 Dic 2026, noche.
- Hasta donde llegamos: Día 5 CERRADO. Mañana empieza Día 6 en chat nuevo.
- Confirmado funcionando por Cristian: reserva pública, Panel Hoy, confirmación, QR, recuperación de reserva en el celular y mensajes WhatsApp con link de estado.
- Bloque logo del negocio: código completo entregado en bloque-logo-negocio.zip. Al arrancar Día 6, confirmar primero la prueba visual del logo si todavía no quedó probada: Panel Hoy, página pública, estado de reserva y QR descargable.
- Commit: confirmar que quedaron commiteados recuperación de reserva, logo, CONTEXT.md y REGLAS.md. Mensaje sugerido: "Dia 5: Panel Hoy, QR, recuperacion de reserva y logo del negocio".
- No empezar pago por transferencia, Super Admin ni deploy antes de cerrar el Objetivo 1 y 2 del Día 6, salvo que aparezca un bloqueo real en la prueba de negocio nuevo.

### Siguiente paso exacto: Día 6

Objetivo 1, mañana: Guía de configuración inicial en Panel Hoy.
- Detectar si al negocio le falta lo mínimo para recibir reservas: al menos 1 servicio activo, 1 profesional activo y horario configurado para ese profesional.
- Mostrar checklist corto y accionable en el Panel Hoy, con botón directo a Servicios, Profesionales u Horarios según lo que falte.
- Logo y QR son recomendados, no bloqueantes. No convertir la guía en un asistente largo ni en otra pantalla si se puede resolver en el Panel Hoy.
- Cuando todo lo obligatorio esté listo, la guía desaparece o queda colapsada como "Tu negocio ya puede recibir reservas". Decidir la forma más simple antes de codificar.
- Incluir corrección pequeña: AuthService.logout() no debe usar localStorage.clear(), porque borraría qpuntual_mis_reservas_{slug} y qpuntual_cliente_{slug}. Debe borrar solo qpuntual_token, qpuntual_negocio, qpuntual_email y qpuntual_rol.
- Termina con pantalla visible en celular y commit.

Objetivo 2, tarde: Prueba integral como negocio nuevo desde cero.
- Registrar un negocio nuevo de prueba, configurar servicio, profesional con foto, horario, logo y QR.
- Desde otro celular o ventana limpia, abrir link público, reservar, guardar en WhatsApp propio, cerrar y volver a entrar para ver "Tu próxima reserva".
- Confirmar desde Panel Hoy, abrir WhatsApp de confirmación con link /reserva/{token}, revisar estado, enviar recordatorio y probar cancelación del cliente si aplica.
- Corregir solo bloqueos reales de esa prueba. Anotar mejoras no bloqueantes en FUTURO, no meterlas el mismo día.
- Termina con lista de bloqueos corregidos o "sin bloqueos" y commit.

### Qué está funcionando hoy

- Auth JWT: registro de negocio, login, sesión en localStorage y tenant por JWT.
- Servicios: CRUD del negocio.
- Profesionales: CRUD con foto. La foto se guarda como Data URL base64 en foto_url TEXT y se muestra redonda.
- Clientes y score anti-no-show parametrizable por tenant, con contadores e historial resumido en Cliente.
- Horarios por profesional: días, hora inicio/fin, almuerzo e intervalo 15/30/60.
- Bloqueos: una sola tabla para PROFESIONAL y TENANT, todo el día o parcial.
- Citas del negocio: crear, listar, reprogramar, cancelar, completar, no-show, confirmar y rechazar.
- Reserva pública sin cuenta en /r/{slug}: logo o iniciales, servicios, profesionales con foto, fecha, horarios disponibles, datos del cliente y reserva para otra persona/familia.
- Reserva online nace PENDIENTE. El negocio confirma o rechaza desde Panel Hoy. Si vence, pasa a EXPIRADA y libera el cupo.
- Estado público en /reserva/{token}: ver estado, actualizar, guardar en WhatsApp propio, contactar negocio y cancelar si la política lo permite.
- Panel Hoy en /dashboard: pendientes por confirmar, citas de hoy, citas de mañana, resumen, próxima cita, confirmación individual y por grupo familiar, rechazo, recordatorio WhatsApp y aviso de nuevas reservas cada 30 segundos.
- WhatsApp V1 solo con wa.me: confirmación, recordatorio, reserva pendiente, enviar link de reservas y guardar link en chat propio. Los mensajes de cita incluyen link de estado.
- QR de reservas: se genera desde el link público, se puede tocar, copiar link, enviar link por WhatsApp, descargar imagen y compartir imagen.
- Recuperación de reserva: al reservar o abrir el estado, la cita queda guardada en ese celular por negocio. Al volver al link público aparece "Tu próxima reserva" o "Mis reservas en este negocio" con estado actualizado.
- Logo del negocio: subir, cambiar y quitar desde Panel Hoy. Se reduce a máximo 512 px antes de guardar. Se ve en Panel Hoy, reserva pública, estado y QR descargable. Si no hay logo, se ven iniciales.
- Prueba en celular por IP de red: frontend en 192.168.100.33:4200 y backend en la misma IP puerto 8080 mediante API_URL dinámico.

## Proyecto

QPuntual es un Micro-SaaS de agendamiento anti-no-show para clínicas, salones de belleza y veterinarias en Ecuador.
El negocio crea su cuenta, configura servicios, profesionales y horarios. El cliente reserva por link público o QR sin crear cuenta. La reserva queda pendiente hasta que el negocio confirma. El cliente puede revisar su estado por link, guardar el link en su WhatsApp y recibir confirmación o recordatorio por wa.me.
Meta: V1 terminada, bonita y vendible, no solo MVP. Lo que vende es que sea muy fácil de usar en el celular y que el dueño no dependa de un programador para configurar su negocio.

## Stack y versiones FIJAS - NO CAMBIAR sin avisar

- Java 21.0.3, Spring Boot 4.0.10, PostgreSQL.
- Node 22.20.0, npm 10.9.3, Angular CLI 20.3.0.
- Docker 28.5.1, Git 2.50.1, Windows 11 Home, VS Code, Postman.
- Repo: qpuntual, una sola repo con backend/ y frontend/.
- Ruta local: C:\Apps\qpuntual.
- Siempre correr antes de ng: nvm use 22.20.0.
- Puertos: frontend 4200, backend 8080, Postgres en Docker.
- Postgres local instalado se dejó apagado, no desinstalado. Se usa Postgres en Docker.
- application.properties tiene spring.jpa.hibernate.ddl-auto=update. Las columnas nuevas se crean al reiniciar backend.
- Frontend API base centralizada en frontend/src/app/services/api.config.ts: API_URL = http://${window.location.hostname}:8080/api. No volver a hardcodear localhost en servicios.

## Arquitectura y decisiones que NO se cambian

- Multi-tenant por tenant en JWT. Cada negocio ve solo sus datos.
- Backend es API REST. Frontend es Angular standalone, mobile-first, pensado como PWA.
- Roles V1: Dueño del negocio como foco principal. Profesional con login y Super Admin quedan para bloques posteriores de V1 o futuro según plan.
- WhatsApp V1: SOLO link wa.me con mensaje listo. NO API oficial de WhatsApp en V1.
- Pagos V1 pendientes de implementar: transferencia con foto de comprobante y aprobación manual, sin pasarela y sin OCR.
- Selección de profesional: mostrar FOTO del profesional, no solo nombre, porque el cliente reconoce la cara.
- Cliente público no crea cuenta. Se identifica por teléfono normalizado dentro de cada tenant.
- Reserva online no se confirma sola en V1 actual: nace PENDIENTE y el negocio confirma. Esto protege al negocio de reservas falsas o choques operativos.
- La configuración debe ser parametrizable por el negocio, pero simple. Nada de convertir horarios o política en tela de araña.
- Trabajo por bloques: máximo 2 objetivos grandes por día, cada uno termina con algo visible o probado y commit. Si hay desmotivación, partir en bloques de unas 2 horas con victoria visible.
- Antes de codificar una decisión de producto, discutir y decidir. Meta actúa como arquitecto, project manager, dueño de negocio con citas y experto Angular. Decide, no entrega menú de opciones.

## Pantallas y rutas frontend actuales

- /login: LoginComponent.
- /register: RegisterComponent.
- /dashboard: DashboardComponent, Panel Hoy + logo + QR + accesos.
- /servicios: ServiciosComponent.
- /profesionales: ProfesionalesComponent.
- /clientes: ClientesComponent.
- /citas: CitasComponent.
- /horarios: HorariosComponent.
- /bloqueos: BloqueosComponent.
- /r/:slug: ReservaPublicaComponent, pública sin login.
- /reserva/:token: EstadoReservaComponent, pública sin login.
- Ruta vacía y comodín redirigen a /login.
- Nota: revisar guards antes de tocar rutas protegidas. No asumir que una ruta está protegida solo porque existe pantalla de login.

## Endpoints backend confirmados

- Auth: POST /api/auth/register, POST /api/auth/login, GET /api/auth/me.
- Mi negocio: GET /api/mi-negocio devuelve nombreNegocio, slug y telefono.
- Logo: GET /api/mi-negocio/logo, PUT /api/mi-negocio/logo, DELETE /api/mi-negocio/logo.
- Panel Hoy: GET /api/panel-hoy.
- Citas negocio: GET /api/citas/disponibilidad, POST /api/citas, GET /api/citas, GET /api/citas/{id}, POST /api/citas/{id}/cancelar, POST /api/citas/{id}/reprogramar, POST /api/citas/{id}/completar, POST /api/citas/{id}/no-show, POST /api/citas/{id}/confirmar, POST /api/citas/grupo/{grupoReservaId}/confirmar, POST /api/citas/{id}/rechazar, POST /api/citas/{id}/recordatorio-abierto.
- Reserva pública: GET /api/public/reserva/{slug}, GET /api/public/reserva/{slug}/disponibilidad, POST /api/public/reserva/{slug}/citas, GET /api/public/reserva/estado/{tokenPublico}, POST /api/public/reserva/estado/{tokenPublico}/cancelar.
- Clientes: POST /api/clientes, GET /api/clientes, GET /api/clientes/{id}, PUT /api/clientes/{id}, DELETE /api/clientes/{id}, POST /api/clientes/{id}/registrar-evento.
- Servicios, profesionales, horarios, bloqueos y política anti-no-show ya tienen API. Antes de modificarlos, revisar controller/service real en el repo y no inventar rutas.

## Reglas de negocio ya implementadas

- Cita estados: PENDIENTE, CONFIRMADA, COMPLETADA, NO_SHOW, CANCELADA_POR_CLIENTE, CANCELADA_POR_NEGOCIO, EXPIRADA.
- Cita canal: ADMIN u ONLINE.
- Cita creada por negocio nace CONFIRMADA. Cita online nace PENDIENTE.
- Duración de cita viene de Servicio.duracionMinutos. Intervalo del profesional solo es rejilla de horarios.
- Disponibilidad pregunta en orden: trabaja ese día, bloqueo TENANT, bloqueo PROFESIONAL, dentro de horario y fuera de almuerzo, choque con otra cita activa.
- No hay overbooking en V1.
- Reserva pública: mínimo 1 hora de anticipación y máximo 60 días adelante.
- Teléfono público se normaliza a formato Ecuador para identificar cliente y armar wa.me. Ejemplo visible: 0991234567.
- Cliente nuevo público se crea solo con nombre y teléfono, con puntajeInicial de la política del tenant.
- nombreAtendido permite reservar para hijo, familiar u otra persona sin crear otra cuenta.
- grupoReservaId agrupa reservas familiares hechas en el mismo flujo. El Panel Hoy puede confirmar el grupo junto y avisar con todos los links.
- claveIdempotencia evita duplicar reserva si el cliente toca dos veces o se reintenta el envío.
- tokenPublico es el link privado de estado. No exponer id interno como link público.
- Pendiente online vence según horasVencimientoPendiente de la política, por defecto 24, sin pasar de 1 hora antes de la cita y con mínimo 30 minutos desde la creación.
- Límites anti-abuso por teléfono y conexión ya existen en reserva pública: pendientes, activas, citas por día, duplicada a la misma hora y ráfagas por hora/día/IP hash.
- Cancelación cliente por token solo si permiteCancelarCliente y faltan más de horasLimiteCancelacionCliente, por defecto 12. Si no, se muestra llamar al negocio.
- Score parametrizable por tenant: puntajeInicial, bonificacionAsistencia, penalizacionNoShow, penalizacionCancelado, umbralConfiable, umbralAceptable, umbralRiesgo, umbralMuyRiesgoso.
- Niveles por defecto: 90+ CONFIABLE, 70-89 ACEPTABLE, 50-69 RIESGO, 30-49 MUY_RIESGOSO, 0-29 BLOQUEADO.
- Si el dueño cambia la política, no se recalculan puntajes viejos. Solo eventos nuevos usan política nueva.
- DELETE cliente desactiva activo=false, no borra físico. Desactivar nunca es automático.
- Plantillas WhatsApp de confirmación y recordatorio viven en PoliticaAntiNoShow. Variables actuales: {nombre}, {negocio}, {fecha}, {hora}, {servicio}, {profesional}, {link}. Si una plantilla vieja no trae {link}, el frontend agrega el link de estado al final.
- QPuntual no puede saber si el dueño pulsó Enviar en WhatsApp. Solo registra recordatorio abierto cuando corresponde. No prometer envío automático.

## Diseño / Plantilla Frontend - REGLAS OBLIGATORIAS

- Mobile-first, limpio, paleta clara. Fondo slate-100 o gray-50, tarjetas blancas rounded-3xl shadow, max-w-md centrada.
- NO usar Angular Material para inputs. Inputs 100% Tailwind.
- Label arriba del input, nunca flotante adentro.
- Label: block text-sm font-medium text-slate-700 mb-1.
- Input: w-full rounded-xl border border-slate-300 px-4 py-3 text-base text-slate-900 outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-100.
- Botón principal azul, grande, cursor-pointer, hover, active:scale y disabled claro.
- Todo lo clicable lleva cursor-pointer. Todo lo deshabilitado lleva disabled:cursor-not-allowed u opacity-60 según el caso.
- En Tailwind 4 el botón por defecto no trae manito. Poner cursor-pointer a mano.
- El formControlName del HTML debe ser exactamente igual al nombre en el FormGroup del TS.
- Control flow Angular moderno: @if, @for. No volver a *ngIf ni *ngFor en código nuevo.
- Nada de código deprecated. provideAnimationsAsync y provideAnimations están prohibidos en este proyecto.
- Comentarios de código solo en inglés. Pantalla y mensajes al usuario en español.
- Archivos completos cuando Cristian pide código. No snippets sueltos si el cambio toca un archivo existente.

## Lecciones / Errores ya resueltos - NO REPETIR

- Material + Tailwind 4 pelean por el borde del input. Solución: Tailwind puro para inputs.
- provideAnimationsAsync está deprecated en Angular 20.3 y provideAnimations también. Solución: ningún provider de animaciones en app.config.ts.
- tsconfig.app.json daba error rootDir. Solución: "rootDir": "./src" en compilerOptions de tsconfig.app.json. No tocar tsconfig.json por esto.
- styles.scss: primero @use "tailwindcss"; después Material y mat.theme si sigue presente. No romper el orden sin probar.
- Foto profesional no es path. Es Data URL base64 guardado en TEXT.
- Input file visible se ve como texto y no parece botón. Siempre oculto con botón o label real clicable.
- Estilos siempre .scss. Si Copilot marca error en styleUrl, verificar que exista el archivo .scss antes de cambiar el TS.
- API_URL debe salir de window.location.hostname para que el celular por IP llegue al backend. localhost en el celular apunta al celular, no a la compu.
- localStorage es por origen. Reservar en 192.168.100.33:4200 y abrir localhost:4200 no comparte "Mis reservas". En producción con dominio real desaparece.
- QR por chat de WhatsApp: mandar link tocable. La imagen QR sola no se puede tocar para abrir la página. Imagen QR sirve para local, estados, redes e impresión.
- Logout con localStorage.clear() es peligroso ahora que existen reservas guardadas del cliente. Corregir en Día 6 Objetivo 1.

## Estado por días

- Día 0 HECHO: entorno, frontend 4200, backend 8080, Postgres Docker, CONTEXT.md.
- Día 1 HECHO: Auth JWT, login, register, dashboard inicial, plantilla Tailwind.
- Día 2 HECHO: Servicios y Profesionales con foto, pantallas CRUD, dashboard hub, .scss estandarizado.
- Día 3 HECHO: Clientes, score anti-no-show parametrizable, pantalla clientes con ficha y eventos.
- Día 4 HECHO: Horarios, bloqueos, citas del negocio, disponibilidad, cancelación y parametrización simple.
- Día 5 HECHO: Reserva pública sin cuenta, estado por token, Panel Hoy, confirmación/rechazo, recordatorio WhatsApp, QR, recuperación de reserva en celular, mensajes con link y logo del negocio entregado.
- Día 6 SIGUIENTE: guía de configuración inicial y prueba integral como negocio nuevo.

## Plan detallado próximos días

- Día 6: Configuración inicial guiada + prueba negocio nuevo desde cero.
  Objetivo 1: checklist en Panel Hoy y corrección logout.
  Objetivo 2: prueba integral en celular y corrección de bloqueos.
- Día 7: Anticipo por transferencia.
  Objetivo 1: decidir regla exacta y backend de comprobante: cuándo se pide anticipo, monto o porcentaje, estado de pago, subir foto, aprobar/rechazar.
  Objetivo 2: pantalla cliente para subir comprobante y Panel Hoy para aprobar.
- Día 8: Política anti-no-show editable en frontend.
  Objetivo 1: pantalla simple para puntajes, umbrales, cancelación, vencimiento y límites.
  Objetivo 2: plantillas WhatsApp editables con variables y vista previa.
- Día 9: Super Admin mínimo + PWA.
  Objetivo 1: listar negocios, activar/desactivar tenant y ver datos básicos sin tocar datos internos del negocio.
  Objetivo 2: manifest, iconos, nombre instalable y prueba como app en celular.
- Día 10: Deploy.
  Objetivo 1: backend + Postgres con variables de entorno, CORS producción y HTTPS.
  Objetivo 2: frontend público, dominio o subdominio, link real y QR real.
- Día 11: Pruebas con negocios demo.
  Objetivo 1: salón de belleza.
  Objetivo 2: clínica dental o veterinaria. Corregir bloqueos reales.
- Día 12: Checklist final V1 + material de venta.
  Objetivo 1: checklist completo, datos demo limpios y respaldo.
  Objetivo 2: capturas, guion demo y mensaje de venta sin vender a la fuerza a conocidos.

## V1 - Lo que falta para vender

- Guía de configuración inicial para dueño nuevo.
- Prueba integral negocio nuevo sin ayuda de programador.
- Anticipo por transferencia con comprobante y aprobación manual.
- Política anti-no-show y plantillas WhatsApp editables desde frontend.
- Super Admin mínimo.
- PWA instalable con iconos.
- Deploy real con HTTPS, dominio, variables de entorno y CORS de producción.
- Prueba con al menos un negocio demo real.
- Material simple de venta y demo.

## FUTURO - NO ES OLVIDO, ES DESPUÉS DE V1

- API oficial de WhatsApp y mensajes automáticos reales.
- Pasarela de pago, OCR de comprobantes y conciliación automática.
- Almacenamiento externo de archivos para fotos, logos y comprobantes. Hoy V1 usa Data URL base64 reducido.
- Turnos rotativos y horarios que cambian cada semana.
- Bloqueos recurrentes.
- Múltiples sucursales por tenant.
- Calendario drag and drop.
- Login de profesional con agenda propia limitada.
- Reportes avanzados, clientes en riesgo y métricas de no-show.
- Recordatorios automáticos programados sin que el dueño toque WhatsApp.
- Lista de espera cuando un horario se libera.
- Encuesta post-cita y reactivación de clientes.
- Todo esto no se mete en Día 6. Si aparece, se anota aquí y se sigue con el objetivo del día.

## Negocios demo

- Amiga con salón de belleza, varias especialistas, servicios cortes, peinados, maquillaje, uñas.
- Amigo con clínica dental, 3 profesionales. Confirmar especialidades al probar.
- Para vender, no presionar conocidos. Usar sus negocios como ejemplo demo y estados de WhatsApp cuando aplique.

## Hosting elegido

- Inicio gratis o muy barato sin clientes: Cloudflare Pages para frontend, Render para backend y Neon para Postgres.
- Revisar precios y límites reales el día del deploy antes de prometer costo cero.
- En producción, API_URL ya no puede depender de puerto 8080 en el mismo hostname si frontend y backend quedan en dominios distintos. Resolver con configuración por entorno en Día 10.

## Comandos útiles

- Frontend: cd C:\Apps\qpuntual\frontend; nvm use 22.20.0; ng serve --host 0.0.0.0.
- Celular en red local: abrir http://192.168.100.33:4200/r/salon-belleza-demo si esa sigue siendo la IP de la compu.
- Backend: correr Spring Boot con Java 21. Solo Postgres en Docker.
- Extraer bloque entregado: cd C:\Apps\qpuntual; Expand-Archive .\bloque.zip -DestinationPath . -Force.
- Commit: cd C:\Apps\qpuntual; git add .; git commit -m "mensaje"; git push.
- Reiniciar TS en VS Code: Ctrl + Shift + P, TypeScript: Restart TS Server.

## Reglas para el asistente en nuevo chat

- Leer CONTEXT.md y REGLAS.md antes de proponer código.
- No volver a preguntar máquina, versiones, scope, WhatsApp, pagos, diseño ni negocios demo. Todo está aquí.
- Actuar como arquitecto, project manager, dueño de negocio con citas y experto Angular.
- Discutir decisión de producto antes de codificar cuando el bloque lo requiere. Después decidir y entregar archivos completos.
- Cada objetivo termina con algo probado y commit. Nada de código a medias.
- Si falta un archivo real para no inventar campos o métodos, pedir ese archivo exacto o un TXT con los archivos necesarios.
- Al final de cada día, actualizar ULTIMO ESTADO, marcar día hecho, mover pendientes a V1 o FUTURO y hacer commit de CONTEXT.md y REGLAS.md.
