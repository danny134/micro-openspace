# Plan de Evolución a Arquitectura Empresarial Escalable

Este documento detalla la hoja de ruta técnica para transformar el microservicio `manager` en una solución resiliente, escalable y observable, adecuada para un entorno de producción crítica.

## 1. Infraestructura y Dependencias

### 1.1 `docker-compose.yml` Actualizado
Compatible tanto para desarrollo local como para entorno de testeo rápido.

### 1.2 Kubernetes (K8s) Deployments
Para desplegar en producción, se han generado los manifiestos en la carpeta `k8s/`:
- `app-deployment.yaml`: Despliegue de la API (2 réplicas)
- `postgres-deployment.yaml`: Base de datos
- `redis-deployment.yaml`: Caché y lock
- `rabbitmq-deployment.yaml`: Broker de mensajes

### 1.3 Nuevas Dependencias (`pom.xml`)
Se requieren las siguientes librerías del ecosistema Spring Cloud y otros starters.

```xml
<dependencies>
    <!-- Redis (Cache & Locks) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>

    <!-- RabbitMQ (Messaging) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-amqp</artifactId>
    </dependency>

    <!-- Resilience4j (Circuit Breaker, Retry) -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-circuitbreaker-resilience4j</artifactId>
    </dependency>
    <!-- AOP necesario para anotaciones de Resilience4j -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-aop</artifactId>
    </dependency>

    <!-- Observabilidad -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
    <dependency>
        <groupId>io.micrometer</groupId>
        <artifactId>micrometer-registry-prometheus</artifactId>
    </dependency>
    <dependency>
        <groupId>io.micrometer</groupId>
        <artifactId>micrometer-tracing-bridge-brave</artifactId>
    </dependency>
    <dependency>
        <groupId>io.zipkin.reporter2</groupId>
        <artifactId>zipkin-reporter-brave</artifactId>
    </dependency>

    <!-- Flyway (DB Migrations) -->
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-core</artifactId>
    </dependency>
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-database-postgresql</artifactId>
    </dependency>

    <!-- Testcontainers (Integration Testing) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-testcontainers</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>postgresql</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>rabbitmq</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## 2. Implementación de Mejoras

### 2.1 Consistencia y Concurrencia (Distributed Lock & Optimistic Locking)

**Justificación:**
El bloqueo en memoria falla si hay múltiples instancias del servicio. Redis permite un bloqueo distribuido atómico. El Optimistic Locking (`@Version`) es un "cinturón de seguridad" final a nivel de base de datos.
[Se mantiene código original...]

### 2.2 Arquitectura Orientada a Eventos (EDA)
[Se mantiene código original...]

### 2.3 Patrones de Resiliencia (Resilience4j)
[Se mantiene código original...]

### 2.4 Estrategia de Caché (Cache-Aside)
[Se mantiene código original...]

### 2.5 Observabilidad
[Se mantiene código original...]

### 2.6 Migraciones de Base de Datos (Flyway)
Se ha implementado Flyway para gestionar el esquema de la base de datos de manera segura y versionada.
- Script inicial: `V1__init.sql`

### 2.7 Testing de Integración (Testcontainers)
Se han añadido tests de integración que levantan contenedores reales de Postgres, RabbitMQ y Redis para validar casos de uso complejos como la concurrencia.
- Clase base: `AbstractIntegrationTest`
- Test de concurrencia: `BookingConcurrencyTest`
