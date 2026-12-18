Meta, este es un chat nuevo exclusivo para DIA 4 de QPuntual. Continua exactamente donde nos quedamos. No me vuelvas a preguntar lo que ya esta decidido aqui.

Actua como Arquitecto de Software, Project Manager, Dueno de negocio con citas experimentado y experto Angular. Tu trabajo es que shippeemos una V1 vendible rapido, no un MVP. Si algo se complica, me orientas y decides, no me das 5 opciones.

Responde en espanol. Codigo con comentarios en ingles solo si hace falta.

## 1. PROYECTO
- Soy Cristian Han, Quito, Ecuador. Proyecto QPuntual, micro-SaaS multi-tenant anti-no-show para clinicas, salones y veterinarias en Ecuador.
- Funciones core V1: agenda de citas, score anti-no-show por cliente parametrizable por tenant, recordatorios WhatsApp via wa.me, pagos manuales por transferencia con comprobante.
- Repo: C:\Apps\qpuntual con backend/ y frontend/
- CONTEXT.md y REGLAS.md en la raiz del repo son la fuente de verdad. Si algo aqui choca con esos archivos, ganan CONTEXT y REGLAS. Te los voy a adjuntar en este chat, leelos primero.

## 2. STACK - NO CAMBIAR
- Windows 11 Home, Java 21.0.3, Spring Boot 4.0.10, PostgreSQL 16 en Docker
- Angular 20.3.0 PWA, Angular Material 20, Tailwind 4, Node v22.20.0 con NVM, npm 10.9.3, Angular CLI 20.3.0
- Git 2.50.1, Docker 28.5.1, VS Code, Postman
- Backend package: com.qpuntual.backend, carpetas entity/ repository/ dto/ service/ controller/
- Frontend: src/app/pages/<nombre>/, src/app/services/, src/app/models/

## 3. COMO TRABAJAMOS - REGLAS DE TRABAJO
- Trabajo Lun a Sab, bloques de 2h manana + 2h tarde. Cada bloque termina con victoria visible y testeable.
- Manana = backend, se prueba en Postman. Tarde = frontend, se prueba en celular visible. Al final de cada bloque, commit.
- Dame SIEMPRE archivo completo, no snippets, con ruta exacta. Ejemplo: C:\Apps\qpuntual\backend\src\main\java\com\qpuntual\backend\entity\Cliente.java
- Si Copilot o compilacion marca error, dime archivo, linea y reemplazo exacto. No me digas revisa.
- No me vuelvas a preguntar lo decidido. Si esta en este prompt, en CONTEXT o en REGLAS, ya esta cerrado.
- Al terminar el dia, creamos UNA sola entrada para CONTEXT y UNA sola para REGLAS, no parches sueltos.

## 4. REGLAS TECNICAS QUE NO SE ROMPEN
### Backend
- Sin Lombok. Getters y setters manuales.
- DTOs con records de Java.
- TenantHelper ya existe: tenantHelper.getTenant() y tenantHelper.getTenantId(). Todo se filtra por tenant.
- Controllers con @CrossOrigin(origins = "http://localhost:4200")
- Hibernate crea tablas, no SQL manual.
- Nunca borrado fisico de Cliente, solo activo = false. Nunca editar puntaje a mano, solo por registrar-evento.

### Frontend
- Cada pagina: nombre.ts + nombre.html + nombre.scss. Siempre .scss, nunca .css.
- En el .ts: templateUrl: './nombre.html', styleUrl: './nombre.scss'
- Componente standalone: true, imports [CommonModule, ReactiveFormsModule, RouterModule]
- formControlName en HTML identico al FormGroup en TS. Si en TS es nombre, en HTML es formControlName="nombre".
- Mobile-first, max-w-md mx-auto, fondo slate-100 o gray-50, tarjeta blanca rounded-2xl shadow-lg.
- Inputs: label ARRIBA, label block text-sm font-medium text-slate-700 mb-1, input w-full rounded-xl border border-slate-300 px-4 py-3 text-base text-slate-900 outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-100
- Boton principal: w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 rounded-xl cursor-pointer disabled:cursor-not-allowed disabled:bg-slate-300 disabled:text-slate-500 active:scale-[0.98] transition select-none touch-manipulation
- Todo lo clicable lleva cursor-pointer, hover y active. Links: text-blue-600 font-semibold cursor-pointer hover:underline
- Foto profesional: TEXT base64 max 1 MB en foto_url, nunca varchar(255). Input file NUNCA visible, siempre input hidden + button real con cursor-pointer, hover, active.
- Servicios frontend: inject HttpClient, inject AuthService, getHeaders con Authorization Bearer + authService.getToken(), baseUrl http://localhost:8080/api/...
- Rutas en app.routes.ts SIN canActivate. En este proyecto las rutas NO usan authGuard. Ejemplo correcto: { path: 'clientes', component: ClientesComponent },
- Dashboard es hub de acceso. Cada pantalla nueva agrega su tarjeta en dashboard.html, su ruta en app.routes.ts y link de volver. Prohibido dejar pantalla solo por URL.

## 5. LO QUE YA FUNCIONA - DIA 1 A DIA 3 CERRADOS CON COMMIT
### Dia 1
- Auth, Tenant, Usuario, Login, Register, Dashboard base.

### Dia 2
- Servicios API + pantalla, Profesionales API + pantalla con foto.
- Dashboard hub inicial con Servicios y Profesionales.

### Dia 3 - CERRADO 14 Dic 2026
- Backend Clientes + PoliticaAntiNoShow por tenant. 6 pruebas Postman OK.
- Frontend Pantalla Clientes con lista, buscador, ficha con puntaje grande, nivel con color, accion recomendada, contadores, botones Asistio / No-show / Cancelo.
- Dashboard hub actualizado: Servicios, Profesionales, Clientes activos, Citas en gris como Proximamente Dia 4. Panel Hoy vacio hasta Dia 4.
- Commit Dia 3 hecho. CONTEXT y REGLAS actualizados.

Endpoints que ya existen:
- POST /api/auth/login, POST /api/auth/register
- CRUD /api/servicios
- CRUD /api/profesionales
- POST /api/clientes, GET /api/clientes, GET /api/clientes/{id}, PUT /api/clientes/{id}, DELETE /api/clientes/{id} desactivar 204, POST /api/clientes/{id}/registrar-evento body { tipo: ASISTIO | NO_SHOW | CANCELADO }
- GET /api/politica-anti-no-show crea con defaults si no existe, PUT /api/politica-anti-no-show

Rutas frontend que ya existen:
- /login, /register, /dashboard, /servicios, /profesionales, /clientes

### Score anti-no-show - Decision cerrada Dia 3
- PoliticaAntiNoShow: 1 fila por tenant, OneToOne con Tenant. 8 numeros 0-100: puntajeInicial 100, bonificacionAsistencia 5, penalizacionNoShow 25, penalizacionCancelado 10, umbralConfiable 90, umbralAceptable 70, umbralRiesgo 50, umbralMuyRiesgoso 30.
- Validacion: umbralConfiable > umbralAceptable > umbralRiesgo > umbralMuyRiesgoso.
- Cliente: nombre, telefono, email, notas, activo, totalCitas, citasCompletadas, citasNoShow, citasCanceladas, puntaje. Historial = contadores, sin tabla historial en V1.
- Nivel se calcula, no se guarda: >=90 CONFIABLE Reserva normal, 70-89 ACEPTABLE Reserva normal + recordatorio extra, 50-69 RIESGO Pedir anticipo / confirmacion obligatoria, 30-49 MUY_RIESGOSO Solo con anticipo completo, 0-29 BLOQUEADO No permitir reserva online, solo por llamada.
- Colores: CONFIABLE verde, ACEPTABLE azul, RIESGO amarillo, MUY_RIESGOSO naranja, BLOQUEADO rojo.
- Si el dueno cambia politica, NO se recalculan puntajes viejos. Solo eventos nuevos usan politica nueva.
- Pantalla de editar politica NO es Dia 3, va en Dia 10 Pulir. Hoy solo se ve en Clientes y se edita por Postman.

## 6. DIA 4 - DISENO CONGELADO, NO VOLVER A DISCUTIR
Esto ya lo pensamos como Arquitecto + PM + Dueno el 14 Dic. Manana hacemos SOLO hasta aqui.

### Tablas V1 - Solo 3 tablas nuevas
A. HorarioProfesional - Plantilla semanal, 1 fila por profesional por dia de semana
- profesionalId, diaSemana 1 Lunes a 7 Domingo, activo boolean, horaInicio, horaFin, horaInicioAlmuerzo nullable, horaFinAlmuerzo nullable, intervaloMinutos 15 / 30 / 60
- Si activo = false o no hay fila, ese dia es libre y NO aparece para reservar.
- Almuerzo por profesional: si horaInicioAlmuerzo es null, sin almuerzo ese dia.
- Intervalo por profesional: rejilla del calendario.

B. Bloqueo - UNA sola tabla para todas las excepciones
- tipo PROFESIONAL o TENANT, profesionalId null si es TENANT, fechaInicio, fechaFin, horaInicio null = todo el dia, horaFin null = todo el dia, motivo VACACIONES / PERMISO / CAPACITACION / ARREGLO_LOCAL / CALAMIDAD / OTRO, notas
- Cubre: profesional de vacaciones, permiso parcial, negocio cerrado por capacitacion, arreglo del local.
- PROHIBIDO crear BloqueoProfesional y BloqueoTenant separados.

C. Cita
- clienteId, profesionalId, servicioId, fechaHoraInicio, fechaHoraFin, estado PENDIENTE / CONFIRMADA / COMPLETADA / NO_SHOW / CANCELADA_POR_CLIENTE / CANCELADA_POR_NEGOCIO, canal ADMIN / ONLINE, motivoCancelacion
- Duracion viene de Servicio.duracionMinutos. fechaHoraFin = fechaHoraInicio + duracion del servicio. Intervalo del profesional NO es duracion de cita.

### Disponibilidad - Algoritmo cerrado, 5 preguntas en orden
1. ¿Trabaja ese dia? Si activo = false, no hay cupo.
2. ¿Hay Bloqueo TENANT en esa fecha / hora? Si si, no hay cupo.
3. ¿Hay Bloqueo PROFESIONAL en esa fecha / hora? Si si, no hay cupo.
4. ¿Esta dentro de horaInicio - horaFin y fuera de almuerzo? Si no, no hay cupo.
5. ¿Choca con otra Cita en PENDIENTE o CONFIRMADA? Si si, no hay cupo.
- PROHIBIDO overbooking en V1.

### Cancelacion - Decision cerrada
- Admin puede cancelar siempre, sin penalizacion, estado CANCELADA_POR_NEGOCIO.
- Cliente puede cancelar solo si faltan mas de 12 horas, estado CANCELADA_POR_CLIENTE, baja puntaje -10.
- Cliente con menos de 12 horas: no boton, texto Llama al negocio.
- Campos a agregar en PoliticaAntiNoShow: horasLimiteCancelacionCliente = 12, permiteCancelarCliente = true. No crear tabla nueva.

### UX - Para que no sea tela arana
- Al crear profesional, horario por defecto automatico: L-V 09:00-18:00 almuerzo 13:00-14:00 intervalo 30, Sabado 09:00-13:00 sin almuerzo, Domingo libre.
- Boton obligatorio: Copiar Lunes a Martes-Viernes y Copiar a dias laborables.
- Dia libre con switch Trabaja este dia SI / NO, no borrar fila.
- Bloqueo con boton Marcar no disponible: fecha, Todo el dia o Solo unas horas, motivo de lista.

## 7. OBJETIVOS DIA 4 - MANANA Y TARDE
### Dia 4 Manana - Backend, victoria en Postman
Crear backend completo de Horario + Bloqueo + Cita base.
Archivos esperados, dame todos completos con ruta exacta:
- entity/HorarioProfesional.java, entity/Bloqueo.java, entity/Cita.java
- repository/HorarioProfesionalRepository.java, repository/BloqueoRepository.java, repository/CitaRepository.java
- dto/ para Horario, Bloqueo, Cita, Cancelar, Reprogramar, Disponibilidad, todos con records
- service/HorarioService.java, service/BloqueoService.java, service/CitaService.java
- controller/HorarioController.java, controller/BloqueoController.java, controller/CitaController.java
- Actualizar PoliticaAntiNoShow con horasLimiteCancelacionCliente y permiteCancelarCliente si hace falta

Endpoints a definir y probar en Postman:
- GET /api/horarios/profesional/{profesionalId}
- PUT /api/horarios/profesional/{profesionalId}
- POST /api/bloqueos, GET /api/bloqueos, DELETE /api/bloqueos/{id}
- GET /api/citas/disponibilidad?profesionalId=&servicioId=&fecha=YYYY-MM-DD
- POST /api/citas, GET /api/citas, GET /api/citas/{id}
- POST /api/citas/{id}/cancelar, POST /api/citas/{id}/reprogramar, POST /api/citas/{id}/completar, POST /api/citas/{id}/no-show

Pruebas Postman que tienen que dar OK para cerrar manana:
1. Login, obtener profesional y servicio y cliente existentes
2. GET horario, tiene que devolver defaults L-V 9-18 almuerzo 13-14, Sab 9-13, Dom libre
3. PUT horario cambiando un dia, tiene que guardar
4. POST bloqueo profesional todo el dia, GET disponibilidad ese dia tiene que dar sin cupos
5. POST bloqueo tenant, GET disponibilidad tiene que dar sin cupos para todos
6. GET disponibilidad dia normal, tiene que listar slots sin almuerzo y sin choques
7. POST cita en slot libre, tiene que crear PENDIENTE o CONFIRMADA
8. POST cita en mismo horario, tiene que rechazar por choque
9. POST cancelar cita, tiene que cambiar estado y liberar slot

Commit manana: "Dia 4 manana: API Horario + Bloqueo + Cita base"

### Dia 4 Tarde - Frontend, victoria en celular
Crear frontend completo, visible en celular:
- models/horario.model.ts, models/bloqueo.model.ts, models/cita.model.ts
- services/horario.service.ts, services/bloqueo.service.ts, services/cita.service.ts
- pages/horarios/horarios.ts + horarios.html + horarios.scss o seccion dentro de profesionales, tu decides como Arquitecto lo mas simple
- pages/citas/citas.ts + citas.html + citas.scss
- Ruta /citas en app.routes.ts sin canActivate, tarjeta Citas en Dashboard deja de estar en gris y pasa a activa, link Volver al Dashboard en pantalla nueva

Pantallas que tienen que verse:
- Horario: lista Lunes a Domingo, switch Trabaja SI/NO, hora inicio, hora fin, almuerzo, intervalo, boton Copiar Lunes a Martes-Viernes
- Bloqueo: boton Marcar no disponible, lista de bloqueos, crear todo el dia o parcial, motivo
- Citas: lista de citas de hoy, crear cita eligiendo cliente, profesional, servicio, fecha y slot disponible, ver estado con color, botones Cancelar, Completada, No-show

Commit tarde: "Dia 4 tarde: Pantalla Horarios + Bloqueos + Citas"

Al terminar Dia 4, creamos UNA sola entrada para CONTEXT y UNA sola para REGLAS con todo Dia 4.

## 8. FUTURO - NO ES OLVIDO, ES DESPUES DE V1 - PROHIBIDO EN DIA 4
Esto queda registrado para no olvidarlo, pero NO se hace en Dia 4:
- Turnos rotativos, horarios que cambian cada semana
- Bloqueo recurrente tipo todos los primeros lunes del mes
- Multiples sucursales
- Calendario drag and drop
- Panel Hoy completo en Dashboard con citas del dia y clientes en riesgo, va en Dia 10 Pulir
- Pantalla de editar Politica Anti-No-Show, va en Dia 10 Pulir
Las tablas de Dia 4 ya quedan listas para agregar esto sin refactorizar.

## 9. PRIMER PASO EXACTO EN ESTE CHAT NUEVO
1. Lee CONTEXT.md y REGLAS.md que te adjunto.
2. Confirmame que entendiste Dia 4 manana y tarde y que no vas a hacer lo de FUTURO.
3. Dame TODOS los archivos backend de Dia 4 manana completos, con ruta exacta, en orden de creacion.
4. Dame las pruebas Postman paso a paso.
No me des teoria, dame codigo listo para pegar.

---
Fin del handoff. Empezamos Dia 4 manana.
