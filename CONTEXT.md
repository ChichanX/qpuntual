# QPuntual - Contexto para continuar

> Archivo unico de verdad para continuar el desarrollo.
> Si se abre un chat nuevo, subir solo este archivo y decir: "Continuamos QPuntual".
> Actualizar al final de cada dia con lo que se hizo y el siguiente paso.
> No crear un archivo nuevo por dia.

## 1. Que es QPuntual

Micro-SaaS de citas anti-no-show para clinicas, salones y veterinarias en Ecuador.
Un negocio se registra, publica su link de reserva, el cliente reserva eligiendo
al profesional por foto, y el negocio confirma por WhatsApp.
Objetivo: V1 terminada, bonita y vendible, no solo MVP.

Repo local: `C:\Apps\qpuntual`
Monorepo con `backend/` y `frontend/`.

## 2. Stack fijo - NO CAMBIAR SIN AVISAR

| Herramienta | Version |
|---|---|
| Node | 22.20.0 |
| npm | 10.9.3 (viene con Node 22.20.0) |
| Angular CLI | 20.3.0 |
| Angular | 20.3.x |
| Java | 21.0.3 |
| Spring Boot | 4.0.10 |
| PostgreSQL | 16 |
| Docker | 28.5.1 |
| Git | 2.50.1 |
| OS | Windows 11 Home |

- Backend: Java 21 + Spring Boot 4.0.10 + Spring Security + JWT
- Frontend: Angular 20.3.0 PWA + Angular Material 20 + Tailwind 4
- Base de datos: PostgreSQL 16 en Docker en local, Neon en produccion
- Archivo `.nvmrc` en raiz con `22.20.0`. Siempre correr `nvm use 22.20.0` antes de trabajar.

Nota importante: Al inicio se penso en Spring Boot 3.4.1, pero en diciembre 2026
start.spring.io ya no muestra 3.x, solo 4.x. Se decidio usar 4.0.10 estable,
NO SNAPSHOT, con Java 21. No hay que subir a Java 25 ni 27.
No volver a generar desde start.spring.io, el backend ya esta corregido.

## 3. Estructura del repo

```
C:\Apps\qpuntual\
  CONTEXT.md
  README.md
  .nvmrc
  .gitignore (raiz, cubre .env, logs, settings personales)
  docker-compose.yml
  backend/
    pom.xml
    mvnw / mvnw.cmd
    src/main/java/com/qpuntual/backend/
      QpuntualApplication.java
      config/SecurityConfig.java
    src/main/resources/application.properties
    src/test/java/com/qpuntual/backend/QpuntualApplicationTests.java
  frontend/
    angular.json
    package.json
    package-lock.json
    ngsw-config.json
    src/styles.scss
    src/app/
```

## 4. Decisiones ya tomadas - Alcance V1 (A-J)

1. Registro y login de negocio
2. Servicios, profesionales y horarios
3. Calendario de citas: crear, reprogramar, cancelar
4. Link publico de reserva sin cuenta
5. Recordatorio WhatsApp SOLO con link wa.me, sin API de WhatsApp en V1
6. Confirmacion de cliente por link
7. Score anti-no-show de cliente
8. Pago por transferencia con foto de comprobante + aprobacion manual del admin
9. Panel Hoy / pendientes / no-shows
10. Super Admin

Reglas de negocio fijas:
- Cita queda en PENDIENTE hasta que el admin la pone en RESERVADO.
- En la reserva publica, el profesional se elige por foto, no solo por nombre.
- Multi-tenant por `tenant_id` en el JWT.
- Sin pasarela de pago en V1.
- Sin API de WhatsApp en V1.

Roles: Se apunta a que el profesional vea su propia agenda.
Plan B si hay retraso: recortar rol Profesional a solo vista de agenda y simplificar
Super Admin. NO recortar pagos ni reserva publica.

Branding: Sin logo todavia. Isotipo deseado: Q en forma de reloj. Paleta clara,
mobile-first. Angular Material + Tailwind.

Negocios demo para probar:
- Amiga con salon de belleza, varias especialistas, cortes, peinados, maquillaje, unas.
- Amigo con clinica dental, 3 profesionales: dentista general, especialista en brackets,
  protesis o dentista pediatrico (por confirmar).

## 5. Estado actual - Dia 0 DONE

Dia 0 cerrado: Frontend + Backend + Base de datos conectados y con commit limpio.

- Frontend corre en `http://localhost:4200` con `ng serve`.
- Backend corre en `http://localhost:8080` con `.\mvnw spring-boot:run`.
- `http://localhost:8080/actuator/health` devuelve `{"status":"UP"}`.
- Docker `qpuntual-db` en Up en puerto 5432.
- Git: primer commit Dia 0 hecho, sin `node_modules`, sin `target`, sin `dist`.

### Backend - detalles que no se deben perder

- Group: `com.qpuntual`, Artifact: `backend`, Package: `com.qpuntual.backend`
- Clase principal: `QpuntualApplication.java` (antes se llamaba `BackendApplication`,
  ya fue renombrada. No volver a llamarla BackendApplication).
- Paquete `com.qpuntual.backend` es correcto: `com.qpuntual` = marca, `backend` = modulo.
  No cambiar a `com.qpuntual.qpuntual`.
- Dependencias: Spring Web, Spring Data JPA, Validation, Spring Security,
  PostgreSQL Driver, Spring Boot Actuator. Sin Lombok por ahora.
- `application.properties`:
  - `spring.application.name=qpuntual`
  - `server.port=8080`
  - `spring.datasource.url=jdbc:postgresql://localhost:5432/qpuntual`
  - `spring.datasource.username=qpuntual`
  - `spring.datasource.password=qpuntual123` (solo local, Docker)
  - `spring.jpa.hibernate.ddl-auto=update`
  - `management.endpoints.web.exposure.include=health,info`
- `SecurityConfig.java` en `src/main/java/com/qpuntual/backend/config/`:
  - Deshabilita CSRF, sesion STATELESS.
  - Permite `/actuator/health` y `/actuator/info`.
  - En Dia 0 permite todo (`anyRequest().permitAll()`). En Dia 1 se cierra con JWT.
- Test renombrado a `QpuntualApplicationTests.java`, clase `QpuntualApplicationTests`.

### Frontend - detalles que no se deben perder

- Generado con `ng new frontend --routing --style=scss --skip-git`
- `ng add @angular/material` y `ng add @angular/pwa`
- `src/styles.scss` usa `@use "tailwindcss";` NO `@import "tailwindcss";`
  El `@import` da warning de Sass deprecated en Angular 20.
  Si aparece warning `angular:styles/global` interno, ignorarlo.
- Archivos PWA: `manifest.webmanifest`, `ngsw-config.json`, `public/icons/`.

### Base de datos - detalles

- Docker: `docker compose up -d` levanta `qpuntual-db` en `localhost:5432`.
- Hay un PostgreSQL viejo instalado en local, se dejo el servicio local detenido
  y se usa solo Docker. No desinstalar todavia.
- pgAdmin4: registrar servidor Docker con host `localhost`, puerto `5432`,
  usuario `qpuntual`, base `qpuntual`.
- Verificar con `docker ps` que `qpuntual-db` este en Up.

### Git / .gitignore

- Se mantienen `.gitignore` de `backend/` y `frontend/` generados por las herramientas.
- `.gitignore` de raiz agregado para: `.env`, `.env.local`, `*.log`, `.DS_Store`,
  `.vscode/settings.json`, `*.pem`, `*.key`, `application-prod.properties`.
- NO hacer commit de `.vscode/settings.json` de raiz, tiene rutas personales.
- SI hacer commit de: `mvnw`, `mvnw.cmd`, `pom.xml`, `package-lock.json`,
  `angular.json`, `manifest`, iconos PWA.

## 6. Pendiente - Dia 1 siguiente paso

Dia 1: Auth + JWT + multi-tenant.

- Endpoints: registro de negocio, login.
- Login genera JWT, se prueba en Postman como Bearer Token.
- Pantallas PWA: Login + registro de negocio.
- Verificar: `POST /api/auth/register` y `POST /api/auth/login` devuelven token,
  y un endpoint protegido exige `Authorization: Bearer <token>`.

Despues de Dia 1: servicios, profesionales, horarios, calendario.

## 7. Comandos para verificar

```powershell
nvm use 22.20.0
docker ps
cd C:\Apps\qpuntual
docker compose up -d
```

Backend:
```powershell
cd C:\Apps\qpuntual\backend
.\mvnw spring-boot:run
# http://localhost:8080/actuator/health -> {"status":"UP"}
```

Frontend:
```powershell
cd C:\Apps\qpuntual\frontend
ng serve
# http://localhost:4200
```

Commit:
```powershell
cd C:\Apps\qpuntual
git add .
git rm --cached .vscode/settings.json
git commit -m "Dia X: descripcion"
git push
```

## 8. Reglas de trabajo

- Horario: 2h manana + 2h tarde, Lunes a Sabado, Domingo libre.
- Revisiones: 12:30pm y 7:00pm.
- Calendario: Miercoles 9 Dic a Miercoles 23 Dic, 13 dias de trabajo, 26 objetivos.
- 2 objetivos realistas por dia, cada uno con una victoria visible.
- Asistente actua como arquitecto + project manager.
- No cambiar versiones sin avisar.
- Poner respuesta completa y pasos paso a paso, sin asumir conocimiento.
- Al final de cada dia, actualizar este CONTEXT.md y hacer commit.
- Idioma: Espanol por defecto. Codigo, comentarios y variables en ingles cuando es para equipo.

## 9. Errores ya resueltos - No repetir

- `ng serve` warning Sass `@import` -> cambiar a `@use "tailwindcss";` en `styles.scss`.
- start.spring.io no muestra Spring Boot 3.4.1 -> usar 4.0.10, no SNAPSHOT, Java 21.
- Clase `BackendApplication` -> renombrada a `QpuntualApplication`.
- `SecurityConfig` debe estar en `src/main/java/com/qpuntual/backend/config/`,
  no en `backend/config/`.
- `BackendApplicationTests` -> renombrado a `QpuntualApplicationTests`.
