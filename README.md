# QPuntual

Micro-SaaS de citas anti-no-show para clínicas, salones y veterinarias.
Un negocio se registra, publica su link de reserva, el cliente reserva
eligiendo al profesional por foto, y el negocio confirma por WhatsApp.

## Stack

- Backend: Java 21 + Spring Boot 3.4.1 + Spring Security + JWT
- Frontend: Angular 20.3.0 PWA + Angular Material 20 + Tailwind 4
- Base de datos: PostgreSQL 16 en Docker en local, Neon en producción
- Repo: monorepo con `backend/` y `frontend/`

## Versiones fijadas - NO CAMBIAR SIN AVISAR

| Herramienta | Versión |
|---|---|
| Node | 22.20.0 |
| npm | 10.9.3 |
| Angular CLI | 20.3.0 |
| Angular | 20.3.x |
| Java | 21.0.3 |
| Spring Boot | 4.0.10 |
| PostgreSQL | 16 |
| Docker | 28.5.1 |
| Git | 2.50.1 |
| OS | Windows 11 Home |

## Cómo correr en local

Siempre primero, en PowerShell:

```powershell
nvm use 22.20.0