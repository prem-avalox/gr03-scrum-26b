# Estrategia Formal de Ramificación y Flujo Git (`gr03-scrum-26b`)

Este repositorio adopta formalmente el flujo **Git Flow Simplificado con Feature-Branch Workflow orientado a Scrum**, combinando la disciplina de ramas de **Vincent Driessen (*Git Flow*)** con entregas cortas por Sprint e integración mediante **Pull Requests** (*GitHub Flow*).

> **¿Por qué usar ramas `feature/*` es formal?**  
> El patrón *Feature Branching* es un estándar formal de la industria reconocido tanto en **Git Flow** como en **GitHub Flow** y **Azure Repos / GitHub**. Aísla el trabajo por Historia de Usuario o tarea técnica, impide romper la rama principal con código incompleto y habilita auditoría por **Pull Request**, cumpliendo directamente con el **Definition of Done (DoD)**.

---

## 1. Tipos de Ramas Oficiales

### Ramas permanentes
| Rama | Propósito | Regla de protección |
| :--- | :--- | :--- |
| **`main`** | Almacena exclusivamente incrementos **100 % terminados (*Done*)** y potencialmente entregables en *Sprint Review*. | **Prohibido hacer `push` directo.** Solo recibe *merges* mediante Pull Request aprobado (desde `release/*`, `hotfix/*` o `develop`). |
| **`develop`** | Rama de integración continua del Sprint en curso donde convergen las historias completadas antes del cierre de Sprint. | **Prohibido hacer `push` directo.** Recibe *merges* desde ramas `feature/*`, `bugfix/*` o `docs/*` vía Pull Request revisado. |

### Ramas temporales (efímeras)
| Prefijo | Origen | Destino (vía PR) | Formato obligatorio | Ejemplo |
| :--- | :--- | :--- | :--- | :--- |
| **`feature/`** | `develop` | `develop` | `feature/<HU-o-ID>-<slug-kebab-case>` | `feature/HU-01-bonificar-veracidad` |
| **`bugfix/`** | `develop` | `develop` | `bugfix/<ID>-<slug-kebab-case>` | `bugfix/HU-02-truncar-saldo-cero` |
| **`docs/`** | `develop` | `develop` | `docs/<slug-kebab-case>` | `docs/planificacion-sprint-1` |
| **`release/`** | `develop` | `main` y `develop` | `release/sprint-<N>-v<X.Y.Z>` | `release/sprint-1-v2.0.0` |
| **`hotfix/`** | `main` | `main` y `develop` | `hotfix/<ID>-<slug-kebab-case>` | `hotfix/HF-01-bloqueo-reporte` |

*(Si en un Sprint corto se decide trabajar bajo **GitHub Flow puro**, las ramas `feature/*` salen directamente de `main` y regresan a `main` por PR manteniendo exactamente las mismas reglas de nomenclatura, revisión y pruebas en verde).*

---

## 2. Ciclo de Vida de una Historia de Usuario (Ejemplo en Scrum)

1. **Actualizar rama base:**
   ```bash
   git checkout develop
   git pull origin develop
   ```
2. **Crear rama de la historia o tarea del Sprint Backlog:**
   ```bash
   git checkout -b feature/HU-01-bonificar-veracidad
   ```
3. **Trabajar con *commits* atómicos (Conventional Commits):**
   ```bash
   git add <archivos>
   git commit -m "feat(reputacion): implementar bonificacion de +50 puntos en GestorReputacion"
   ```
   Tipos permitidos: `feat`, `test`, `refactor`, `fix`, `docs`, `build`, `chore`.
4. **Publicar la rama y abrir Pull Request (PR):**
   ```bash
   git push -u origin feature/HU-01-bonificar-veracidad
   ```
   - Enlazar el código de la Historia/Tarea (`HU-01`, `T01..T07`) en la descripción del PR.
   - Solicitar revisión de **al menos 1 integrante distinto al autor**.
5. **Validar Definition of Done (DoD) y fusionar:**
   - Compilación sin errores, pruebas unitarias/integración en verde y PR aprobado.
   - Hacer *Merge* en GitHub y eliminar la rama temporal `feature/*`.
6. **Cierre de Sprint (*Sprint Review*):**
   - Integrar `develop` $\rightarrow$ `release/sprint-1-v2.0.0` $\rightarrow$ `main` y etiquetar la versión:
     ```bash
     git tag -a v2.0.0-sprint1 -m "Incremento Sprint 1 - Release 2.0 AlerFire"
     git push origin v2.0.0-sprint1
     ```

---

## 3. Reglas de Higiene del Repositorio

- **Nunca subir** binarios compilados (`target/`), contraseñas, tokens PAT ni archivos temporales del sistema (`.DS_Store`).
- **Una historia = una rama `feature/*`** (o sub-ramas `feature/HU-01-T02-...` si varios Developers colaboran en paralelo sobre la misma historia, integrando primero en la rama de la historia o `develop`).
- **Ningún código entra al incremento** sin revisión cruzada en GitHub.
