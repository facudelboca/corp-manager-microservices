# CorpManager - Sistema de Microservicios Corporativos

Este proyecto es una plataforma empresarial distribuida diseñada para simular la gestión de una corporación moderna. Utiliza una arquitectura de **microservicios con Spring Cloud**, alineada con las mejores prácticas del desarrollo en Java y pensada como un proyecto robusto para portfolio.

---

## 💡 Justificación de la Arquitectura de Microservicios

¿Tiene sentido usar microservicios para gestionar departamentos, empleados y proyectos en una empresa real? **Sí, y aquí está la justificación de negocio:**

1. **`auth-service` (Servicio de Identidad y Accesos - IAM)**:
   * *Justificación:* Centraliza la seguridad. El inicio de sesión y la generación de tokens JWT se aíslan en este servicio para que otros portales de la empresa (Intranet, App móvil, Portal de clientes) compartan la misma base de usuarios y políticas de seguridad sin duplicar lógica.
2. **`employee-service` (Recursos Humanos - Core HR)**:
   * *Justificación:* Los datos personales, salarios e información de contratación son dominio exclusivo de RRHH. Este servicio cuenta con estrictas políticas de privacidad de datos y se actualiza con poca frecuencia.
3. **`department-service` (Estructura Organizacional)**:
   * *Justificación:* Define los centros de costo y las gerencias. Es consumido por compras, contabilidad y RRHH de forma transversal.
4. **`project-service` (Gestión de Proyectos y Tareas - Project Hub)**:
   * *Justificación:* Es la parte más dinámica de la operación diaria. Cientos de empleados actualizan tareas e interactúan con el sistema constantemente. Separar este servicio permite escalarlo de forma independiente en la nube durante picos de tráfico (ej: al cierre de sprints o entregas mensuales) sin afectar el sistema de RRHH o el de autenticación.

---

## 🛠️ Stack Tecnológico

* **Lenguaje**: Java 21 (LTS)
* **Framework Backend**: Spring Boot 3.4.3
* **Ecosistema Cloud**: Spring Cloud 2024.0.0 (Moorgate)
  * **Service Registry**: Eureka Server (`service-registry`)
  * **Config Server**: Servidor de propiedades centralizado (`config-server`)
  * **API Gateway**: Filtro y ruteo centralizado (`api-gateway`)
  * **Interservice Client**: Spring Cloud OpenFeign & WebClient
  * **Resiliencia**: Resilience4j (Circuit Breaker, Rate Limiter, Retry, Bulkhead)
* **Persistencia**: Spring Data JPA, Hibernate, PostgreSQL 16
* **Seguridad**: Spring Security & JWT (JSON Web Tokens)
* **Pruebas**: JUnit 5, Mockito & MockMvc
* **DevOps**: Docker, Docker Compose (Contenedores automatizados)
* **Frontend**: HTML5, Vanilla CSS Premium (Glassmorphic Dark Theme), Vanilla JS (Fetch API) & Chart.js

---

## 🌱 Carga de Datos Semilla (Seed Data)
El proyecto incluye cargadores de datos automáticos en Java (`CommandLineRunner`) que detectan si las bases de datos están vacías al arrancar y las siembran automáticamente con datos de prueba:
* **Departamentos**: *Desarrollo*, *Recursos Humanos*, y *Marketing*.
* **Empleados**: Registros iniciales vinculados por ID de departamento.
* **Proyectos**: Casos prácticos de asignación de tareas vinculados con empleados.

> [!TIP]
> **¿Cómo limpiar e iniciar la base de datos de cero?**  
> Si deseas limpiar la base de datos y que se vuelva a ejecutar la carga de datos semilla, detén los contenedores borrando los volúmenes persistentes ejecutando:  
> `docker compose down -v`

---

## ⚡ Optimización de Memoria y Rendimiento
Para que el entorno completo sea ligero y pueda ejecutarse en computadoras hogareñas o de desarrollo con recursos limitados (16GB de RAM o menos), se aplicaron dos mejoras críticas en el archivo `compose.yaml`:
1. **Límite de Heap Java (`-Xmx192m`)**: Cada microservicio tiene restringido su consumo máximo de memoria Heap a 192 MB, evitando que consuman gigabytes innecesarios.
2. **Serial Garbage Collector (`-XX:+UseSerialGC`)**: Se configuró este recolector ligero en lugar del G1GC tradicional, reduciendo drásticamente la carga de CPU y la huella de memoria en contenedores pequeños.

> [!NOTE]
> Con estas optimizaciones, el conjunto de los 7 contenedores de Spring Boot y PostgreSQL consume un total aproximado de **1.5 GB a 2 GB de RAM**, comparado con los más de 7 GB del stack por defecto.

---

## 📐 Arquitectura del Sistema

```mermaid
graph TD
    Client[Dashboard UI - HTML/CSS/JS] <--> Gateway[API Gateway - Port 8060]
    Gateway <--> Registry[Service Registry Eureka - Port 8761]
    Gateway <--> Auth[Auth Service - Port 8085]
    Gateway <--> Employee[Employee Service - Port 8082]
    Gateway <--> Department[Department Service - Port 8083]
    Gateway <--> Project[Project Service - Port 8084]
    
    Auth <--> DB[(PostgreSQL Container)]
    Employee <--> DB
    Department <--> DB
    Project <--> DB
    
    Project -- FeignClient --> Employee
    Department -- WebClient --> Employee
    
    Config[Config Server - Port 8088] -.-> Gateway
    Config -.-> Auth
    Config -.-> Employee
    Config -.-> Department
    Config -.-> Project
```

---

## 🚀 Cómo Ejecutar el Proyecto en un Solo Comando

Hemos configurado un **POM Reactor (Padre)** y una orquestación completa con **Docker Compose** para que puedas compilar y levantar los 7 servicios en tu computadora sin tener que ejecutarlos uno por uno.

### Requisitos Previos:
* Java 21 instalado.
* Maven 3.9+ instalado (o utilizar los wrappers `mvnw` incluidos).
* Docker Desktop instalado y corriendo.

### Paso 1: Compilar todos los microservicios
Desde la raíz del proyecto, ejecuta el siguiente comando para compilar todos los subproyectos y generar los archivos `.jar` en una sola pasada:
```bash
# En Windows (CMD/PowerShell)
mvn clean package -DskipTests

# En Linux/macOS
./mvnw clean package -DskipTests
```

### Paso 2: Levantar el ecosistema en Docker Compose
Una vez finalizada la compilación con éxito, ejecuta:
```bash
docker compose up --build
```
*Este comando:*
1. Levantará una base de datos **PostgreSQL** común.
2. Ejecutará el script SQL de inicialización creando automáticamente las bases de datos: `auth_db`, `employee_db`, `department_db` y `project_db`.
3. Compilará y ejecutará los contenedores Docker para los 7 servicios (Eureka, Config Server, Gateway, Auth, Employees, Departments y Projects).

### Paso 3: Acceder al Dashboard
Una vez que los contenedores estén activos (puedes verificarlo en la terminal o en la consola de Eureka en `http://localhost:8761`), abre tu navegador web y entra a:
👉 **`http://localhost:8060/index.html`**

---

## 🧪 Pruebas Automatizadas

Para validar que la lógica de negocio y las integraciones no se rompan, puedes ejecutar los tests unitarios y de integración:
```bash
mvn test
```
*Ejemplo:* El microservicio `project-service` incluye pruebas con **MockMvc** y **Mockito** para verificar que el cálculo del progreso de tareas del proyecto mediante **Java Streams** sea exacto y devuelva respuestas en formato JSON correctas.