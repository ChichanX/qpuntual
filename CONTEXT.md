# QPuntual - CONTEXT.md
# Único archivo de contexto para continuar en cualquier chat.
# Al empezar un chat nuevo, decir: "Lee CONTEXT.md, seguimos en el siguiente paso que dice ULTIMO ESTADO"

## ULTIMO ESTADO - LEER PRIMERO (actualizar al final de cada día)
- Hasta donde llegamos: Día 1 TERMINADO y con commit pendiente de hacer.
- Qué está funcionando: Backend Auth JWT + Login/Register con plantilla Tailwind ya bonita en celular. Sin errores en VS Code.
- Siguiente paso exacto: Hacer commit del Día 1 y empezar Día 2 Mañana: Servicios + Profesionales con foto.
- Última actualización: 11 Dic 2026 noche. Día 1 cerrado.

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
- Día 2 PENDIENTE: Siguiente paso.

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

## Reglas para el asistente en nuevo chat
- NO volver a preguntar: máquina, versiones, tiempo, scope A-J, roles, WhatsApp, pagos, diseño, negocios demo. Todo ya está arriba.
- Actuar como arquitecto + project manager + experto Angular. Dar pasos detallados, sin opciones que no se encuentran, con archivo exacto, código completo para copiar y pegar.
- Cada objetivo termina con algo probado: Postman en la mañana, pantalla visible en celular en la tarde, y commit.
- Si hay error de frontend, revisar primero: nombres iguales en .html y .ts, plantilla Tailwind, cursor-pointer, y que no se esté usando Material para inputs.
- Al final de cada día, actualizar solo ULTIMO ESTADO y marcar el día como HECHO en este archivo, y hacer commit del archivo.