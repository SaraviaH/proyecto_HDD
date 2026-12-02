# Registro de Seguimiento de Incidentes (Issue Tracking)

Documentación del ciclo de gestión de incidentes del **Sistema de Gestión Académica y Administrativa** siguiendo el flujo `Registro → Clasificación → Diagnóstico → Resolución → Cierre`.

| ID | Título del Incidente | Módulo | Prioridad | Estado | Rama / Solución | Versión |
| :---: | :--- | :--- | :---: | :---: | :--- | :---: |
| **INC-001** | Error `function lower(bytea) does not exist` en `GET /api/alumnos` al enviar filtros nulos en PostgreSQL 17 | Backend (`Alumnos`) | **Crítico** | Cerrado | `hotfix/v1.0.1` (`e85d905`): migración a `JpaSpecificationExecutor` (`AlumnoSpecifications.java`) | `v1.0.1` |
| **INC-002** | Error `prepared statement "S_2" already exists` al usar *connection pooler* PostgreSQL (*transaction pooling*) | Base de Datos / HikariCP | **Alto** | Cerrado | `hotfix/v1.0.1` (`e85d905`): parámetro `prepareThreshold: 0` en `application.yml` | `v1.0.1` |
| **INC-003** | Bloqueo de binario nativo `.node` de Rollup por política Windows Application Control en compilación Vite | Frontend (`Build`) | **Medio** | Cerrado | `feature/frontend-base` (`abac86b`): override oficial `@rollup/wasm-node` en `package.json` | `v1.1.0` |

## Plantillas en GitHub
- Reporte de incidente / bug: `.github/ISSUE_TEMPLATE/incidente_bug.md`
- Solicitud de funcionalidad: `.github/ISSUE_TEMPLATE/nueva_funcionalidad.md`
- Revisión de Pull Request: `.github/PULL_REQUEST_TEMPLATE.md`
