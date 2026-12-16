# Sistema de Renta de Vehículos

## 1. Explicación General del Sistema
Solución web Full-Stack diseñada para administrar el ciclo completo de renta temporal de vehículos de una agencia: registro de clientes, control de inventario y disponibilidad de flotilla por categorías, formalización de contratos de renta con cálculo automático de tarifas, registro de devoluciones con inspección mecánica y generación de reportes operativos. El acceso está protegido mediante autenticación **JWT** bajo el rol único **`EMPLOYEE`**.

## 2. Herramientas y Versiones Utilizadas
* **Base de Datos:** PostgreSQL 17 (ejecutado mediante el `compose.yaml` oficial en Docker Desktop).
* **Backend:** Java 21, Spring Boot, Spring Security + JWT (`jjwt 0.12.6`), Spring Data JPA / Hibernate, Maven Wrapper (`mvnw`).
* **Frontend:** Angular (Standalone Components), TypeScript, HTML5, CSS3.
* **Pruebas Unitarias:** JUnit 5 y Mockito.
* **Control de Versiones:** Git y GitHub.

## 3. Arquitectura y Patrones de Diseño Utilizados
El sistema implementa una **Arquitectura en Capas (Layered Architecture)** desacoplada entre cliente y servidor mediante API REST:

* **Patrón MVC / REST Controller (`controller`):** Separa la exposición de endpoints HTTP del acceso a datos.
* **Patrón Repository (`repository`):** Abstracción de persistencia mediante interfaces `JpaRepository` de Spring Data JPA.
* **Patrón Filter / Chain of Responsibility (`JwtFilter` + `SecurityConfig`):** Intercepta cada petición HTTP para validar el token Bearer JWT y asignar la autoridad `ROLE_EMPLOYEE`.
* **Inyección de Dependencias (IoC / DI):** Aplicada tanto en Spring Boot (`@RequiredArgsConstructor`) como en Angular (`HttpClient`, `ChangeDetectorRef`).
* **Patrón Singleton:** Utilizado por el contenedor de Spring para los beans de configuración, utilidades JWT (`JwtUtil`) y repositorios.

```mermaid
flowchart LR
    A[Frontend Angular :4200] -->|HTTP + Bearer JWT| B[SecurityFilterChain / JwtFilter]
    B --> C[REST Controllers]
    C --> D[Spring Data JPA Repositories]
    D --> E[(PostgreSQL 17 Docker :5432)]
```

## 4. Estructura del Repositorio
* `compose.yaml`: Configuración oficial de Docker para PostgreSQL 17.
* `database/`: Scripts `ddl.sql` (esquema relacional) y `dml.sql` (datos iniciales y empleado `EMP32901`).
* `backend/rental-backend/`: Código fuente Java/Spring Boot y pruebas unitarias.
* `frontend/rental-frontend/`: Código fuente de la aplicación web en Angular.
* `docs/`:
  * `DOCUMENTACION_TECNICA.md`: Requerimientos funcionales/no funcionales, modelo E-R, diagramas de flujo y pseudocódigo.
  * `En_Caso_De_Fallas_AQUI.md`: Guía paso a paso de pruebas, incidencias resueltas y solución de errores.
  * `REQUERIMIENTOS_FUNCIONALIDAD.md`: Descripción general de funcionalidad y matriz de requerimientos funcionales y no funcionales.


---

## 5. Instrucciones de Configuración y Ejecución

### Paso 1: Base de Datos (PostgreSQL 17 en Docker)
Desde la raíz del proyecto, levantar el contenedor y cargar el esquema y datos iniciales:
```powershell
docker compose up -d
Get-Content .\database\ddl.sql | docker exec -i java-python-final-project psql -U postgres -d postgres
Get-Content .\database\dml.sql | docker exec -i java-python-final-project psql -U postgres -d postgres
```

### Paso 2: Backend (Java 21 + Spring Boot)
En una terminal, entrar a `backend\rental-backend`, ejecutar las pruebas unitarias y arrancar el servidor (`http://localhost:8080`):
```powershell
cd backend\rental-backend
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

### Paso 3: Frontend (Angular)
En una segunda terminal, entrar a `frontend\rental-frontend`, instalar dependencias y arrancar el servidor web (`http://localhost:4200`):
```powershell
cd frontend\rental-frontend
npm install
ng serve
```

### Paso 4: Credenciales de Acceso
Abrir `http://localhost:4200` en el navegador e iniciar sesión con:
* **Número de Empleado:** `EMP32901`
* **Contraseña:** `password`
