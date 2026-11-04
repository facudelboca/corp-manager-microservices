# CorpManager - Sistema de Microservicios Corporativos

Este proyecto es una plataforma empresarial distribuida diseñada para simular la gestión integral de una corporación moderna. Implementa una arquitectura guiada por el dominio (**Domain-Driven Design - DDD**) y orientada a eventos (**Event-Driven Architecture - EDA**) con **Spring Cloud**, **RabbitMQ** y **Docker**.

---

## 💡 Justificación de la Arquitectura y Bounded Contexts

¿Cómo se estructuran los servicios para evitar acoplamiento y garantizar alta cohesión?

1. **`auth-service` (Servicio de Identidad y Accesos - IAM - Puerto `8085`)**:
   * *Propósito:* Centraliza el registro, inicio de sesión y emisión de tokens JWT. Desacopla la seguridad de la lógica de negocio.
2. **`organization-service` (Estructura Organizacional y RRHH - Puerto `8083`)**:
   * *Propósito:* Fusiona de forma cohesiva la gestión de **Departamentos** y **Empleados** en un mismo Bounded Context. Al dar de alta o modificar empleados, emite eventos de dominio (`EmployeeEvent`) hacia RabbitMQ.
3. **`project-service` (Gestión de Proyectos y Tareas - Puerto `8084`)**:
   * *Propósito:* Gestiona proyectos, asignación de tareas y cálculos de progreso. 
   * *Proyección Local:* Consume eventos de RabbitMQ para mantener sincronizada una copia de lectura local (`ProjectMember`), eliminando llamadas HTTP síncronas bloqueantes y logrando tolerancia a fallos.
4. **`notification-service` (Centro de Notificaciones y Alertas - Puerto `8086`)**:
   * *Propósito:* Escucha eventos de dominio en segundo plano y despacha notificaciones (emails de bienvenida, alertas de asignación) con registro de historial.
5. **`api-gateway` (Edge Service - Puerto `8060`)**:
   * *Propósito:* Puerta de enlace perimetral única. Enruta el tráfico externo, valida tokens JWT y oculta la topología interna de la red.
6. **`service-registry` (Eureka Server - Puerto `8761`)**:
   * *Propósito:* Directorio dinámico de descubrimiento de microservicios y balanceo de carga.
7. **`config-server` (Configuración Centralizada - Puerto `8088`)**:
   * *Propósito:* Almacena y distribuye las propiedades y credenciales de todos los entornos (local, Docker).

---

## 🛠️ Stack Tecnológico

* **Lenguaje**: Java 21 (LTS)
* **Framework Backend**: Spring Boot 3.4.3
* **Ecosistema Cloud**: Spring Cloud 2024.0.0 (Moorgate)
  * **Service Registry**: Netflix Eureka Server (`service-registry`)
  * **Config Server**: Servidor de propiedades centralizado (`config-server`)
  * **API Gateway**: Spring Cloud Gateway con filtros de autenticación JWT
  * **Tracing Distribuido**: Micrometer Tracing con Brave & Zipkin Reporter
  * **Resiliencia**: Resilience4j (Circuit Breaker, Rate Limiter, Retry, Bulkhead)
* **Mensajería Asíncrona**: RabbitMQ (AMQP) con Topic Exchanges y Jackson JSON Converter
* **Persistencia**: Spring Data JPA, Hibernate, PostgreSQL 16 (Multi-database)
* **Seguridad**: Spring Security & JWT (JSON Web Tokens)
* **Pruebas**: JUnit 5, Mockito & MockMvc
* **DevOps**: Docker, Docker Compose (Contenedores automatizados)
* **Frontend**: HTML5, Vanilla CSS Premium (Glassmorphic Dark Theme), Vanilla JS (Fetch API) & Chart.js

---

## 📐 Arquitectura del Sistema

```mermaid
graph TD
    Client[Dashboard UI / Frontend] <-->|HTTP / JWT| Gateway[API Gateway - Port 8060]
    
    Gateway <--> Registry[Service Registry Eureka - Port 8761]
    Gateway <--> Auth[Auth Service - Port 8085]
    Gateway <--> Org[Organization Service - Port 8083]
    Gateway <--> Project[Project Service - Port 8084]
    Gateway <--> Notification[Notification Service - Port 8086]
    
    Org -->|Publica Eventos: EmployeeCreated| Broker[RabbitMQ - Exchange: organization.exchange]
    Broker -->|Cola: project.employee.queue| Project
    Broker -->|Cola: notification.employee.queue| Notification
    
    Auth <--> DB[(PostgreSQL: auth_db)]
    Org <--> DB2[(PostgreSQL: organization_db)]
    Project <--> DB3[(PostgreSQL: project_db)]
    
    Config[Config Server - Port 8088] -.-> Gateway
    Config -.-> Auth
    Config -.-> Org
    Config -.-> Project
    Config -.-> Notification
```

---

## ⚡ Optimización de Memoria y Rendimiento
Para ejecutar el stack completo en entornos con recursos limitados (16GB de RAM o menos), se aplican optimizaciones en `compose.yaml`:
1. **Límite de Heap Java (`-Xmx192m`)**: Cada microservicio tiene restringido su consumo máximo de memoria Heap a 192 MB.
2. **Serial Garbage Collector (`-XX:+UseSerialGC`)**: Recolector ligero que reduce la huella de memoria y uso de CPU en contenedores pequeños.

---

## 🚀 Cómo Ejecutar el Proyecto en un Solo Comando

### Requisitos Previos:
* Java 21 instalado.
* Maven 3.9+ instalado (o utilizar el wrapper del sistema).
* Docker Desktop instalado y corriendo.

### Paso 1: Compilar todos los microservicios
Desde la raíz del proyecto, ejecuta:
```bash
# En Windows (PowerShell/CMD) o Linux/macOS
mvn clean package -DskipTests
```

### Paso 2: Levantar el ecosistema en Docker Compose
```bash
docker compose up --build
```
*Este comando:*
1. Levantará **PostgreSQL** e inicializará automáticamente `auth_db`, `organization_db` y `project_db`.
2. Levantará **RabbitMQ** con panel de gestión en `http://localhost:15672` (`guest:guest`).
3. Iniciará **Eureka Registry**, **Config Server**, **API Gateway**, **Auth**, **Organization**, **Project** y **Notification Service**.

### Paso 3: Acceder al Dashboard y Servicios
* 🌐 **API Gateway / Frontend**: `http://localhost:8060/index.html`
* 🔍 **Eureka Dashboard**: `http://localhost:8761`
* 🐰 **RabbitMQ Management**: `http://localhost:15672`
* ⚙️ **Config Server**: `http://localhost:8088`

---

## 🧪 Pruebas Automatizadas

Para validar que la lógica de negocio y las integraciones no se rompan, puedes ejecutar los tests unitarios y de integración:
```bash
mvn test
```
*Ejemplo:* El microservicio `project-service` incluye pruebas con **MockMvc** y **Mockito** para verificar que el cálculo de estadísticas de progreso de tareas mediante **Java Streams** sea exacto y devuelva respuestas JSON consistentes.

---

## 👤 Autor

Desarrollado y mantenido por **[Facundo Del Boca](https://github.com/facudelboca)**.
