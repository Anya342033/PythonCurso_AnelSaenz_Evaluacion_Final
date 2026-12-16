# Sistema de Renta de Vehiculos

Aplicacion Full-Stack para la gestion integral de renta de vehiculos, clientes, inventario de flotilla, devoluciones con inspeccion mecanica y reportes operativos.

## Tecnologias Utilizadas
* **Base de Datos:** PostgreSQL 17 (Docker Compose)
* **Backend:** Java 21, Spring Boot, Spring Security + JWT, Spring Data JPA, Maven
* **Frontend:** Angular, TypeScript, HTML5, CSS3
* **Pruebas:** JUnit 5 y Mockito

## Estructura del Repositorio
* `compose.yaml`: Configuracion oficial de Docker para PostgreSQL 17.
* `database/`: Scripts `ddl.sql` (esquema de tablas) y `dml.sql` (datos iniciales).
* `backend/rental-backend/`: API REST en Spring Boot + pruebas unitarias.
* `frontend/rental-frontend/`: Interfaz web en Angular.
* `docs/`: Documentacion tecnica, diagramas y algoritmos (`DOCUMENTACION_TECNICA.md`).

---

## Instrucciones de Ejecucion Paso a Paso

### 1. Levantar la Base de Datos (PostgreSQL 17)
Desde la raiz del proyecto, inicia el contenedor de Docker y carga los scripts SQL:

```powershell
docker compose up -d
Get-Content .\database\ddl.sql | docker exec -i java-python-final-project psql -U postgres -d postgres
Get-Content .\database\dml.sql | docker exec -i java-python-final-project psql -U postgres -d postgres
```

### 2. Ejecutar el Backend (Spring Boot)
En una terminal, entra a la carpeta del backend y arranca el servidor (puerto `8080`):

```powershell
cd backend\rental-backend
.\mvnw.cmd spring-boot:run
```

Para ejecutar las pruebas unitarias:
```powershell
.\mvnw.cmd test
```

### 3. Ejecutar el Frontend (Angular)
En otra terminal, entra a la carpeta del frontend, instala dependencias y levanta la aplicacion (puerto `4200`):

```powershell
cd frontend\rental-frontend
npm install
ng serve
```

### 4. Acceso al Sistema
Abre tu navegador en `http://localhost:4200` e inicia sesion con las credenciales iniciales del empleado:
* **Numero de Empleado:** `EMP32901`
* **Contrasena:** `password`
