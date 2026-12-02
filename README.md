# Sistema de Gestión Académica y Administrativa

Proyecto full-stack desarrollado bajo el flujo **Git Flow** para demostrar el ciclo completo de control de versiones y herramientas de desarrollo.

## Arquitectura del Repositorio

- `backend/`: API REST en **Java 21 + Spring Boot 3.4 + PostgreSQL** con arquitectura modular por capas, autenticación JWT, BCrypt, Flyway, MapStruct, Caffeine, OpenAPI/Swagger y pruebas automatizadas.
- `frontend/`: Aplicación web en **React 19 + Vite 6** enlazada directamente al backend vía proxy (`/api` → `http://localhost:8080`) y autenticación JWT por roles (`ADMIN` / `OPERADOR`).

## Módulos del Sistema

1. **Autenticación y Seguridad:** Login con BCrypt + JWT y control de acceso por roles (`ADMIN`, `OPERADOR`).
2. **Dashboard:** Totales de usuarios activos, alumnos activos/inactivos y últimas acciones registradas (con caché Caffeine).
3. **Alumnos:** Registro, búsqueda, filtros dinámicos, paginación, edición, desactivación y eliminación definitiva (solo `ADMIN` en estado `INACTIVO`).
4. **Usuarios (`ADMIN`):** Gestión CRUD paginada, asignación de roles y activación/desactivación de cuentas.
5. **Auditoría (`ADMIN`):** Historial cronológico paginado y filtrable de operaciones (`LOGIN`, `CREAR`, `EDITAR`, `ELIMINAR`).

## Cómo Ejecutar el Proyecto

### 1. Backend (`backend/`)
1. Copiar `backend/.env.example` a `backend/.env` (archivo excluido de Git) y definir:
   - `DB_URL`
   - `DB_USERNAME`
   - `DB_PASSWORD`
   - `JWT_SECRET`
   - `ADMIN_INITIAL_PASSWORD`
2. Exportar las variables de entorno y ejecutar:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
3. Documentación Swagger disponible en `http://localhost:8080/swagger-ui.html`.

### 2. Frontend (`frontend/`)
```bash
cd frontend
npm install
npm run dev
```
Aplicación disponible en `http://localhost:5173`.
