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