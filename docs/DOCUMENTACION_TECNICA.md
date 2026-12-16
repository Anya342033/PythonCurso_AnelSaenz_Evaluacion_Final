# Documentación Técnica: Sistema de Renta de Vehiculos

## 1. Análisis del Problema y ALCANCE
El sistema automatiza la operación diaria de una agencia de renta de vehiculos, permitiendo a empleados autenticados gestionar el inventario de flotilla, registrar clientes, formalizar contratos de renta, procesar devoluciones (detectando fallas mecanicas) y consultar reportes operativos.
### Reglas de Negocio Implementadas
1. **Acceso exclusivo mediante JWT:** Solo usuarios con rol `EMPLOYEE` pueden operar el sistema tras autenticarse con su numero de empleado y contraseña encriptada con BCrypt
2. ** Validacion de disponibilidad:** Un vehiculo unicmente puede rentarse si su estado actual es `AVAILABLE`. Si está en `RENTED` o `MAINTENANCE`, la operación es rechazada.
3. **Cálculo automático de tarifa:** El costo total se calcula multiplicando los días transcurridos entre `startDate` y `endDate` (mínimo 1 día) por la tarifa diaria (`dailyRate`) de la categoría asignada.
4. **Flujo de devolución e inspección:** Al devolver un vehículo, si se reportan fallas mecánicas pasa automáticamente a estado `MAINTENANCE`; de lo contrario regresa a `AVAILABLE`.

---

## 2. Modelo Entidad-Relación (Base de Datos PostgreSQL 17)

```mermaid
erDiagram
    EMPLOYEES ||--o{ RENTALS : registra
    CLIENTS ||--o{ RENTALS : solicita
    CATEGORIES ||--o{ VEHICLES : clasifica
    VEHICLES ||--o{ RENTALS : "se asigna a"

    EMPLOYEES {
        int id PK
        string full_name
        string employee_number UK
        date birth_date
        string phone
        string password
        string role
    }
    CLIENTS {
        int id PK
        string full_name
        string address
        date birth_date
        string phone
    }
    CATEGORIES {
        int id PK
        string name UK
        string description
        decimal daily_rate
    }
    VEHICLES {
        int id PK
        string brand
        string model
        int year
        string plate UK
        string color
        string status
        int category_id FK
    }
    RENTALS {
        int id PK
        int client_id FK
        int vehicle_id FK
        int employee_id FK
        date start_date
        date end_date
        date actual_return_date
        decimal total_amount
        string status
        string return_notes
    }
```

---

## 3. Diagrama de Flujo: Proceso de Renta y Devolución

```mermaid
flowchart TD
    A[Inicio: Empleado selecciona Cliente y Vehículo] --> B{¿Vehículo está AVAILABLE?}
    B -- No --> C[Bloquear operación y mostrar error]
    B -- Sí --> D[Calcular días x tarifa diaria de categoría]
    D --> E[Guardar Renta como ACTIVE]
    E --> F[Cambiar estado de Vehículo a RENTED]
    F --> G[Proceso de Devolución]
    G --> H{¿Presenta fallas mecánicas?}
    H -- Sí --> I[Cambiar Vehículo a MAINTENANCE]
    H -- No --> J[Cambiar Vehículo a AVAILABLE]
    I --> K[Marcar Renta como COMPLETED y guardar notas]
    J --> K
```

---

## 4. Algoritmo Principal (Pseudocódigo de Creación de Renta)

```text
ALGORITMO RegistrarRenta(clientId, vehicleId, employeeId, startDate, endDate)
INICIO
    vehiculo <- BuscarVehiculoPorId(vehicleId)
    SI vehiculo == NULO O vehiculo.status != "AVAILABLE" ENTONCES
        RETORNAR Error("Vehículo no disponible para renta")
    FIN SI

    dias <- DiferenciaEnDias(startDate, endDate)
    SI dias <= 0 ENTONCES
        dias <- 1
    FIN SI

    montoTotal <- dias * vehiculo.categoria.tarifaDiaria
    renta <- NuevaRenta(clientId, vehicleId, employeeId, startDate, endDate, montoTotal, "ACTIVE")
    vehiculo.status <- "RENTED"

    Guardar(vehiculo)
    Guardar(renta)
    RETORNAR Exito(renta)
FIN
```

---

## 5. Endpoints de la API REST

| Método | Endpoint | Descripción | Autenticación |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Inicia sesión y devuelve token JWT | Pública |
| `GET` / `POST` | `/api/clients` | Lista y registra clientes | Bearer JWT |
| `GET` | `/api/categories` | Consulta categorías y tarifas | Bearer JWT |
| `GET` / `POST` | `/api/vehicles` | Consulta inventario y registra vehículos | Bearer JWT |
| `PATCH` | `/api/vehicles/{id}/status` | Cambia estado (`AVAILABLE` / `MAINTENANCE`) | Bearer JWT |
| `GET` / `POST` | `/api/rentals` | Lista rentas y crea un nuevo contrato | Bearer JWT |
| `POST` | `/api/rentals/{id}/return` | Procesa devolución e inspección del auto | Bearer JWT |
| `GET` | `/api/reports/available-vehicles` | Reporte de vehículos disponibles | Bearer JWT |
| `GET` | `/api/reports/active-rentals` | Reporte de rentas activas | Bearer JWT |
| `GET` | `/api/reports/client-history/{id}` | Historial de rentas por cliente | Bearer JWT |
Usa el código con precaución.

Paso 2: Crea el README.md Obligatorio en la Raíz del Proyecto

El PDF especifica que el repositorio debe contener un README.md claro en la raíz explicando cómo levantar todo desde cero.
1. Haz clic derecho sobre el espacio vacío en la raíz del panel izquierdo de VS Code (al mismo nivel que compose.yaml) → New File.
2. Llámalo README.md, pega este contenido y guarda con Ctrl + S:
markdown
# Sistema de Renta de Vehículos

Aplicación Full-Stack para la gestión integral de renta de vehículos, clientes, inventario de flotilla, devoluciones con inspección mecánica y reportes operativos.

## Tecnologías Utilizadas
* **Base de Datos:** PostgreSQL 17 (Docker Compose)
* **Backend:** Java 21, Spring Boot, Spring Security + JWT, Spring Data JPA, Maven
* **Frontend:** Angular, TypeScript, HTML5, CSS3
* **Pruebas:** JUnit 5 y Mockito

## Estructura del Repositorio
* `compose.yaml`: Configuración oficial de Docker para PostgreSQL 17.
* `database/`: Scripts `ddl.sql` (esquema de tablas) y `dml.sql` (datos iniciales).
* `backend/rental-backend/`: API REST en Spring Boot + pruebas unitarias.
* `frontend/rental-frontend/`: Interfaz web en Angular.
* `docs/`: Documentación técnica, diagramas y algoritmos (`DOCUMENTACION_TECNICA.md`).

---

## Instrucciones de Ejecución Paso a Paso

### 1. Levantar la Base de Datos (PostgreSQL 17)
Desde la raíz del proyecto, inicia el contenedor de Docker y carga los scripts SQL:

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
En otra terminal, entra a la carpeta del frontend, instala dependencias (si es la primera vez) y levanta la aplicación (puerto `4200`):

```powershell
cd frontend\rental-frontend
npm install
ng serve
```

### 4. Acceso al Sistema
Abre tu navegador en **`http://localhost:4200`** e inicia sesión con las credenciales iniciales del empleado:
* **Número de Empleado:** `EMP32901`
* **Contraseña:** `password`