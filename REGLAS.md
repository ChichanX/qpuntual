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