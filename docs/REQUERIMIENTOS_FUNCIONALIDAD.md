# Descripción de Funcionalidad y Requerimientos

## 1. Descripción General de Funcionalidad
El **Sistema de Renta de Vehículos** permite a los empleados de la agencia administrar de forma centralizada el ciclo operativo completo de alquiler automotriz:
1. **Control de Acceso:** Inicio de sesión seguro mediante credenciales de empleado y generación de token JWT bajo el rol único `EMPLOYEE`.
2. **Administración de Flotilla:** Registro de vehículos clasificados por categoría (`Economico`, `Sedan`, `SUV`) con tarifas diarias diferenciadas y gestión de estados (`AVAILABLE`, `RENTED`, `MAINTENANCE`).
3. **Administración de Clientes:** Registro y consulta de clientes que solicitan el servicio.
4. **Operación de Renta y Devolución:** Asignación de vehículos disponibles por un periodo determinado con cálculo automático de importe, bloqueo automático durante la renta activa y recepción con inspección mecánica (enviando a mantenimiento si se detectan fallas).
5. **Reportes Operativos:** Consulta inmediata de vehículos disponibles, rentas activas e historial detallado por cliente.

---

## 2. Requerimientos Funcionales (RF)

| Código | Nombre | Descripción Detallada |
| :--- | :--- | :--- |
| **RF-01** | **Autenticación mediante JWT** | El sistema debe permitir el inicio de sesión con número de empleado (`employeeNumber`) y contraseña encriptada, emitiendo un token JWT válido con rol `EMPLOYEE` para acceder a los módulos protegidos. |
| **RF-02** | **Gestión de Clientes** | El empleado debe poder registrar nuevos clientes (nombre completo, dirección, fecha de nacimiento y teléfono) y consultar el listado completo. |
| **RF-03** | **Gestión de Categorías y Vehículos** | El sistema debe clasificar los vehículos por categoría y tarifa diaria, permitiendo dar de alta nuevas unidades con placa única y consultar su estado actual. |
| **RF-04** | **Control de Disponibilidad y Mantenimiento** | El empleado debe poder cambiar manualmente el estado de un vehículo entre `AVAILABLE` y `MAINTENANCE`. Si un vehículo tiene fallas mecánicas (`MAINTENANCE`) o está rentado (`RENTED`), el sistema debe bloquear su asignación a una nueva renta. |
| **RF-05** | **Registro de Renta y Cálculo de Tarifa** | El sistema debe permitir asociar un cliente, un vehículo disponible, un empleado y un rango de fechas (`startDate` a `endDate`), calculando automáticamente el costo total (`días × tarifa diaria`, mínimo 1 día) y cambiando el estado del vehículo a `RENTED`. |
| **RF-06** | **Devolución e Inspección Mecánica** | Al finalizar una renta activa (`ACTIVE`), el sistema debe registrar la fecha real de devolución, observaciones y marcar la renta como `COMPLETED`. Si se reportan fallas mecánicas, el vehículo pasará a `MAINTENANCE`; de lo contrario volverá a `AVAILABLE`. |
| **RF-07** | **Reportes Básicos Operativos** | El sistema debe generar 3 reportes en tiempo real: (1) Vehículos disponibles para renta, (2) Rentas activas en curso y (3) Historial de rentas filtrado por cliente. |

---

## 3. Requerimientos No Funcionales (RNF)

| Código | Categoría | Descripción |
| :--- | :--- | :--- |
| **RNF-01** | **Seguridad** | Las contraseñas deben almacenarse encriptadas mediante algoritmo **BCrypt** y todos los endpoints de negocio deben validar el encabezado `Authorization: Bearer <token>` mediante filtro de Spring Security. |
| **RNF-02** | **Arquitectura y Buenas Prácticas** | Separación clara de responsabilidades en capas (`entity`, `repository`, `security`, `controller`) en el backend Java 21 / Spring Boot y componentes desacoplados en el frontend Angular. |
| **RNF-03** | **Persistencia y Portabilidad** | Base de datos relacional **PostgreSQL 17** ejecutada localmente mediante el contenedor oficial de **Docker Compose** (`compose.yaml`), respaldada por scripts reproducibles `ddl.sql` y `dml.sql`. |
| **RNF-04** | **Calidad y Pruebas** | Validación automatizada de reglas críticas de negocio (cálculo de tarifas, bloqueo por mantenimiento y generación/validación de JWT) mediante pruebas unitarias con **JUnit 5 y Mockito**. |
| **RNF-05** | **Control de Versiones y Documentación** | Código fuente alojado en repositorio público de GitHub con historial de cambios, guía de ejecución (`README.md`), documentación técnica previa y guía de resolución de fallos. |
