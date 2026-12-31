# AlerFire — Gestión y Desarrollo bajo Scrum (`gr03-scrum-26b`)

**Asignatura:** Metodologías Ágiles de Desarrollo de Software (`ISWD622`) — Período `2026-B`  
**Institución:** Escuela Politécnica Nacional (EPN) — Facultad de Ingeniería de Sistemas  
**Grupo:** Grupo 03 (`GR2SW`)  
**Docente:** Prof. Julio Sandobalín, Ph.D.

---

## Propósito del Repositorio

Repositorio limpio iniciado desde cero para gestionar el desarrollo incremental de **AlerFire (Release 2.0)** aplicando **Scrum**, integrando:
- **Planificación ágil y seguimiento en Azure DevOps (Azure Boards):** `https://dev.azure.com/Maria-Alquinga/GR03SCRUM26B`
- **Control de versiones e integración mediante Pull Requests en GitHub:** `https://github.com/prem-avalox/gr03-scrum-26b`
- **Estrategia formal de ramificación y Definition of Done (DoD):** documentadas en [`CONTRIBUTING.md`](./CONTRIBUTING.md)

---

## Estructura Base del Proyecto (MVC/BCE + Atomic Design)

```text
src/
├── main/
│   ├── java/ec/edu/epn/alerfire/
│   │   ├── model/       # Entidades JPA y enums (Usuario, Ciudadano, Bombero, Incendio, Ubicacion...)
│   │   ├── dao/         # Acceso a datos con Hibernate
│   │   ├── service/     # Reglas de negocio (TDD)
│   │   ├── servlet/     # Controladores HTTP (Servlets)
│   │   └── util/        # HibernateUtil, AppContextListener
│   ├── resources/       # hibernate.cfg.xml (H2 en archivo)
│   └── webapp/
│       ├── assets/css/  # Tokens y estilos base
│       └── WEB-INF/
│           ├── jspf/    # Diseño Atómico: atoms/, molecules/, organisms/, templates/
│           └── views/pages/
└── test/
    ├── java/ec/edu/epn/alerfire/
    └── resources/       # hibernate.cfg.xml (H2 en memoria para pruebas)
```

### Comandos útiles (Java 17 + Maven)
```bash
mvn clean test          # Compila, ejecuta JUnit 5 y genera reporte JaCoCo en target/site/jacoco/index.html
mvn clean package       # Empaqueta target/alerfire.war
mvn jetty:run           # Levanta servidor local en http://localhost:8080/home
```

---

## Integrantes del Equipo (Grupo 03)

| Integrante | Rol en Scrum | Usuario GitHub | Correo Institucional |
| :--- | :--- | :--- | :--- |
| **Martín Alejandro Dávalos Cedeño** | Product Owner (y apoyo técnico) | `@prem-avalox` | `martin.davalos@epn.edu.ec` |
| **Nayia Danae Cóndor Lema** | Scrum Master (y apoyo técnico) | `@nayiacn` | `nayia.condor@epn.edu.ec` |
| **María Fernanda Alquinga Galarza** | Developer | `@Maria-Alq` | `maria.alquinga@epn.edu.ec` |
| **Anthony Joel Minayo Gualotuña** | Developer | `@AnnthonyThony` | `anthony.minayo@epn.edu.ec` |
| **Adayely Marley Rochina Llumitaxi** | Developer | `@Adayely` | `adayely.rochina@epn.edu.ec` |

---

## Flujo de Trabajo del Sprint

1. Seleccionar una Historia de Usuario (PBI) del **Sprint Backlog** que cumpla el **Definition of Ready (DoR)**.
2. Crear una rama desde `develop` (o `main` según el modo activo en [`CONTRIBUTING.md`](./CONTRIBUTING.md)) siguiendo el formato `feature/HU-XX-descripcion-corta`.
3. Desarrollar aplicando TDD / pruebas unitarias, compilación limpia y *commits* semánticos.
4. Abrir un **Pull Request** solicitando revisión de al menos otro integrante antes de integrar al incremento.
5. Verificar el cumplimiento completo del **Definition of Done (DoD)** previo a la *Sprint Review*.
