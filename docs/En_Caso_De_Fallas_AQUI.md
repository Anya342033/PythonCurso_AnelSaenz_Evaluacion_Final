# Guía de Ejecución, Pruebas Funcionales y Solución de Problemas

Este documento detalla el procedimiento paso a paso para levantar y probar cada componente del **Sistema de Renta de Vehículos** (Base de Datos, Backend y Frontend), así como la resolución de incidencias detectadas durante las pruebas funcionales y limitaciones conocidas.

---

## 1. Requisitos Previos del Entorno
* **Docker Desktop** activo y en ejecución (con soporte WSL 2 en Windows).
* **Java JDK 21** instalado y configurado en el `PATH`.
* **Node.js 24 LTS** (o superior) y **Angular CLI** (`npm install -g @angular/cli`).
* Puertos libres en el equipo local: **`5432`** (PostgreSQL), **`8080`** (Spring Boot) y **`4200`** (Angular).

---

## 2. Puesta en Marcha por Capas

### Capa 1: Base de Datos (PostgreSQL 17)
1. Desde la raíz del proyecto, levantar el contenedor oficial:
   ```powershell
   docker compose up -d
   ```
2. Verificar que el contenedor `java-python-final-project` esté activo (`healthy` / `Up`):
   ```powershell
   docker ps
   ```
3. Ejecutar los scripts de creación de tablas (`ddl.sql`) y carga de datos iniciales (`dml.sql`):
   ```powershell
   Get-Content .\database\ddl.sql | docker exec -i java-python-final-project psql -U postgres -d postgres
   Get-Content .\database\dml.sql | docker exec -i java-python-final-project psql -U postgres -d postgres
   ```

### Capa 2: Backend (API REST Spring Boot)
1. Entrar a la carpeta del backend:
   ```powershell
   cd backend\rental-backend
   ```
2. Ejecutar las pruebas unitarias (JUnit 5 + Mockito) para validar reglas de negocio y JWT:
   ```powershell
   .\mvnw.cmd test
   ```
3. Iniciar el servidor en el puerto `8080`:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   *(Esperar hasta visualizar el mensaje `Started RentalBackendApplication`).*

### Capa 3: Frontend (Interfaz Web Angular)
1. En una segunda terminal, entrar a la carpeta del frontend:
   ```powershell
   cd frontend\rental-frontend
   ```
2. Instalar dependencias y levantar el servidor web en el puerto `4200`:
   ```powershell
   npm install
   ng serve
   ```

---

## 3. Plan de Pruebas Funcionales (Paso a Paso)

1. **Autenticación (Login JWT):**
   * Abrir `http://localhost:4200` en el navegador.
   * Ingresar número de empleado **`EMP32901`** y contraseña **`password`**.
   * **Resultado esperado:** Acceso al panel principal mostrando el nombre del empleado y el rol `EMPLOYEE`.
2. **Gestión de Clientes (Pestaña *Clientes*):**
   * Llenar nombre completo, dirección, fecha de nacimiento y teléfono, y presionar *Registrar Cliente*.
   * **Resultado esperado:** El cliente aparece al primer clic en la tabla inferior y queda disponible en los selectores de renta y reportes.
3. **Gestión de Vehículos y Mantenimiento (Pestaña *Vehículos*):**
   * Registrar un nuevo vehículo asignando una placa única y una categoría (`Economico`, `Sedan` o `SUV`).
   * Probar el botón *Mantenimiento* / *Habilitar* en un vehículo disponible.
   * **Resultado esperado:** El vehículo cambia entre `AVAILABLE` y `MAINTENANCE`, y los vehículos en mantenimiento dejan de aparecer en el selector de nuevas rentas.
4. **Registro de Renta y Cálculo Automático (Pestaña *Rentas y Devoluciones*):**
   * Seleccionar un cliente, un vehículo disponible, fecha de inicio y fecha de fin (por ejemplo, 3 días de diferencia).
   * Presionar *Confirmar Renta*.
   * **Resultado esperado:** Se calcula automáticamente `días × tarifa diaria`, la renta se crea en estado `ACTIVE` y el vehículo pasa a estado `RENTED`.
5. **Devolución e Inspección Mecánica:**
   * En una renta `ACTIVE`, presionar *Devolver OK* (o *Devolver c/ Falla*) e ingresar una observación.
   * **Resultado esperado:** La renta pasa a `COMPLETED` con fecha de devolución real; si se reportó falla, el vehículo pasa a `MAINTENANCE`, de lo contrario vuelve a `AVAILABLE`.
6. **Consulta de Reportes (Pestaña *Reportes*):**
   * Verificar los 3 reportes: *Vehículos Disponibles*, *Rentas Activas* e *Historial de Rentas por Cliente* seleccionando un cliente del listado.

---

## 4. Incidencias Detectadas en Pruebas y Solución de Problemas

### A. Hallazgos Corregidos Durante las Pruebas Integrales

| Capa | Incidencia Detectada | Causa Raíz | Solución Aplicada |
| :--- | :--- | :--- | :--- |
| **Base de Datos** | Caracteres `???` en nombres de categorías (`Econ??mico`, `Sed??n`) | La terminal PowerShell de Windows envió texto en codificación CP1252 hacia el contenedor PostgreSQL UTF-8. | Se normalizaron los nombres en `dml.sql` y la BD a ASCII estándar (`Economico`, `Sedan`) para asegurar compatibilidad en cualquier terminal. |
| **Base de Datos** | Cliente inicial registrado dos veces en el listado | La tabla `clients` no tiene restricción `UNIQUE` en `full_name`, por lo que al re-ejecutar `dml.sql` tras corregir un `category_id` se duplicó el registro. | Se limpió el registro duplicado con `DELETE FROM clients WHERE id > 1;` y se documentó el comportamiento al re-ejecutar el DML. |
| **Frontend (Angular)** | Los botones (*Registrar Cliente*, *Confirmar Renta*) requerían **doble clic** para reflejar cambios en pantalla | Angular moderno opera sin Zone.js (*Zoneless*), por lo que la vista no detectaba automáticamente el retorno asíncrono de `HttpClient`. | Se inyectó `ChangeDetectorRef` (`this.cdr.detectChanges()`) tras cada respuesta HTTP y notificación para garantizar actualización inmediata al primer clic. |

### B. Posibles Errores de Entorno y Cómo Resolverlos

| Componente | Problema / Síntoma | Causa | Solución |
| :--- | :--- | :--- | :--- |
| **Base de Datos** | `error during connect` al correr `docker compose` | Docker Desktop no está abierto o WSL 2 no está habilitado. | Abrir Docker Desktop y esperar a que indique *Engine running* (en Windows habilitar *Virtual Machine Platform*). |
| **Base de Datos** | Error `violates foreign key constraint` al borrar un cliente | El cliente tiene rentas asociadas en la tabla `rentals`. | Eliminar o reasignar primero sus rentas asociadas antes de eliminar el cliente. |
| **Backend** | `Schema-validation: missing table` al arrancar | No se ejecutaron `ddl.sql` y `dml.sql` antes de iniciar Spring Boot. | Ejecutar ambos scripts `.sql` contra el contenedor PostgreSQL antes de correr `spring-boot:run`. |
| **Backend** | `Port 8080 was already in use` | Ya existe una instancia previa del backend corriendo en segundo plano. | Detener la terminal anterior con `Ctrl + C` o cerrar el proceso Java activo. |
| **Frontend** | `ng` no se reconoce o bloqueo de ejecución en Windows | Política de ejecución de scripts restringida en PowerShell. | Ejecutar `Set-ExecutionPolicy -Scope CurrentUser -ExecutionPolicy RemoteSigned`. |
| **Frontend** | Error `401 Unauthorized` o pantallas vacías | El token JWT expiró o el backend en el puerto `8080` está apagado. | Verificar que Spring Boot esté corriendo y cerrar/iniciar sesión nuevamente. |

### C. Alcance y Limitaciones Conocidas del Prototipo
* **Base de Datos (`dml.sql`):** La tabla `clients` permite homónimos (no tiene `UNIQUE` en nombre), por lo que ejecutar `dml.sql` múltiples veces volverá a insertar el cliente de prueba inicial.
* **Backend:** No incluye interfaz Swagger/OpenAPI integrada; los endpoints están documentados en `docs/DOCUMENTACION_TECNICA.md`. La renovación automática de tokens (Refresh Token) no está implementada (la sesión dura 24 horas).
* **Frontend:** Diseñado para ejecución local (`http://localhost:4200` apuntando a `http://localhost:8080`). No incluye paginación en tablas para volúmenes masivos de registros.

### D. Notas Adicionales de Arquitectura y Entorno
* **Ejecución sin Maven global:** No es necesario tener Apache Maven instalado en las variables de entorno del sistema operativo; el proyecto incluye el ejecutable `.\mvnw.cmd` en `backend/rental-backend/` para compilar y correr pruebas directamente.
* **Alta de nuevos empleados:** El acceso al sistema opera bajo el rol único `EMPLOYEE`. El usuario administrador/operador inicial (`EMP32901`) se carga mediante `dml.sql` con contraseña encriptada en BCrypt; la interfaz web no incluye formulario público de registro de empleados por seguridad.
* **Compatibilidad de versiones:** Desarrollado sobre Java 21, PostgreSQL 17 (mediante el `compose.yaml` oficial) y la versión estable más reciente de Spring Boot y Angular CLI.
