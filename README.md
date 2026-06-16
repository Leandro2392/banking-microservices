# Sistema Bancario - Arquitectura de Microservicios

Sistema bancario desarrollado con arquitectura de microservicios utilizando Spring Boot, implementando gestión de clientes, cuentas y transacciones bancarias con comunicación asíncrona mediante Apache Kafka.

---

## Descripción

Sistema bancario que permite la gestión completa de clientes, cuentas bancarias y movimientos (transacciones), implementado con dos microservicios independientes que se comunican de forma asíncrona.

## Repositorio

**github.com/Leandro2392/banking-microservices**

---

## Arquitectura

### Microservicios

El sistema está compuesto por **2 microservicios independientes**:

### Microservicio 1: Cliente-Persona (Puerto 8081)

### Microservicio 2: Cuenta-Movimientos (Puerto 8082)

---

## Tecnologías Utilizadas

### Backend
- **Java 21** (Amazon Corretto)
- **Spring Boot 3.2.2**
- **Spring Data JPA** (ORM)
- **Spring Validation** (Bean Validation)
- **Spring Security Crypto** (BCrypt)

### Base de Datos
- **PostgreSQL 16** Para uso con Docker
- **H2 Database** Para correr localmente y hacer pruebas

### Mensajería
- **Apache Kafka 7.5.0**
- **Zookeeper** Utilizado para coordinar kafka
- **Kafdrop** Se usa como UI de monitoreo de eventos en kafka

### Contenerización
- **Docker**

### Testing
- **JUnit 5**
- **Mockito**
- **Spring Boot Test**
- **Cucumber**

### Build Tool
- **Maven**

---

## Requisitos Previos

### Opción 1: Ejecución con Docker

- **Docker Desktop** instalado y corriendo

### Opción 2: Ejecución en entorno local

- **Java 21**
- **Maven**
- **H2** Aunque se puede usar Postgres si está en la máquina local

---

## Ejecución del Proyecto

#### Levantar todo el stack

**1. Ubicarse en el directorio del proyecto**

```bash 
cd /banking-microservices
```

**2. Detener contenedores anteriores si es que existen**
```bash 
docker-compose down -v
```

**3. Construir las imágenes Docker**
```bash 
docker-compose build --no-cache
```

**4. Levantar todos los servicios**
```bash 
docker-compose up -d
```

**5. Verificar que todos estén corriendo**
```bash 
docker-compose ps
```
**Servicios que se inician:**
- PostgreSQL (clientes) - Puerto 5432
- PostgreSQL (cuentas) - Puerto 5433
- Zookeeper - Puerto 2181
- Kafka - Puerto 9092
- Kafdrop - Puerto 9000
- MS1 Cliente-Persona - Puerto 8081
- MS2 Cuenta-Movimientos - Puerto 8082

**6. Ver los logs**
```bash 
docker-compose logs -f
```
**7. Esperar 60 seg. aproximadamente para que todos inicien completamente**

**8. Verificar health de los microservicios**
```bash 
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
```

Ambos deben responder {"status":"UP"}

---
**Para Detener Todo**
```bash 
docker-compose down
docker-compose down -v
```
Con -v borra todo (base de datos incluida)