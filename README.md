# Sistema de Gestión Académica y Administrativa

Proyecto full-stack desarrollado bajo el flujo **Git Flow** para demostrar el ciclo completo de control de versiones y herramientas de desarrollo.

## Arquitectura del Repositorio

- `backend/`: API REST en **Java 21 + Spring Boot 3.4 + PostgreSQL** con arquitectura modular por capas, autenticación JWT, BCrypt, Flyway, MapStruct, Caffeine, OpenAPI/Swagger y pruebas automatizadas.
- `frontend/`: Aplicación web en **React + Vite** conectada vía JWT al backend (siguiente etapa tras validar el backend).

## Módulos del Backend

1. **Autenticación y Seguridad:** Login con BCrypt + JWT y control de acceso por roles (`ADMIN`, `OPERADOR`).
2. **Usuarios:** Gestión CRUD, asignación de roles y control de estado.
3. **Alumnos:** Registro, búsqueda, filtros paginados, edición y desactivación/eliminación.
4. **Auditoría:** Trazabilidad cronológica de acciones (`LOGIN`, `CREAR`, `EDITAR`, `ELIMINAR`).
5. **Dashboard:** Resumen de usuarios activos, alumnos activos/inactivos y acciones recientes (con caché Caffeine).

## Configuración por Variables de Entorno

Copiar `backend/.env.example` a `backend/.env` (archivo ignorado por Git) y definir:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `ADMIN_INITIAL_PASSWORD`
