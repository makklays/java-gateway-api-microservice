# Java API Gateway Microservice
**Author:** Alexander Kuziv  
**Project:** <a href="https://github.com/makklays/secure-credit-hub">Secure Credit Hub</a>

<p align="left">
    <img src="./src/main/resources/static/images/schema-gateway-api.png" />
</p>
<p align="left">
    <img src="./src/main/resources/static/images/api2.jpeg" width="400" />
    <img src="./src/main/resources/static/images/api1.jpeg" width="400" />
</p>

### Overview

This microservice acts as the API Gateway for the system, routing and managing requests 
to downstream microservices such as User, Credit Card, and Order services. Built with 
Spring Cloud Gateway and WebFlux, it supports asynchronous routing, request filtering, 
and resiliency features like rate limiting, retries, and circuit breakers. It centralizes 
authentication, logging, and monitoring for all API traffic.

### Features
- **RESTful API**: Exposes endpoints for easy integration with other services and microservices.
- **Data Validation**: Ensures that credit card data is valid before processing.
- **Error Handling**: Provides meaningful error messages for invalid operations.
- **Logging**: Implements logging for monitoring and debugging purposes.
- **Security**: Implements basic security measures to protect sensitive credit card information.
- **Testing**: Includes unit and integration tests to ensure reliability and correctness.
- **Documentation**: Comprehensive API documentation for developers.
- **Containerization**: Docker support for easy deployment in various environments.
- **Versioning**: API versioning to manage changes and updates effectively.
- **User Authentication**: Integrates with authentication microservice to secure access to microservice of credit card.
- **Asynchronous Processing**: Uses WebFlux and supports asynchronous operations for improved responsiveness.
- **Rate Limiting**: Protects the microservice from abuse by limiting the number of requests from clients.

### Technologies Used
- Java
- Spring Boot
- Spring REST 
- Spring Security
- Spring WebFlux
- Spring Boot Actuator
- RabbitMQ/Kafka
- Resilience4j
- JWT
- Maven
- Swagger/OpenAPI
- Logback/SLF4J
- Micrometer
- Prometheus/Grafana
- Docker
- Spring Cloud Gateway

### Getting Started
#### Prerequisites
- Java Development Kit (JDK) 17 or higher
- Maven 3.9 or higher
- Kafka server (docker container is recommended)
- Docker & Docker Compose
- Kubernetes / Minikube (for local cluster orchestration)
- Git
- IDE (e.g., IntelliJ IDEA)
- cURL, Postman, or Swagger UI for API testing
- Monitoring tools (Prometheus, Grafana) 

---

### Screenshots

|             Registration (`201 Create`)              |               Login (`200 OK`)                |
|:----------------------------------------------------:|:---------------------------------------------:|
| <img src="./screens/registration.png" width="420" /> | <img src="./screens/login.png" width="420" /> |

|               Refresh token (`200 OK`)                |
|:-----------------------------------------------------:|
| <img src="./screens/refresh-token.png" width="420" /> |

|         Role Check from JWT (`200 OK`)            |    Gateway Connectivity Test (`200 OK`)      |
|:-------------------------------------------------:|:--------------------------------------------:|
| <img src="./screens/check-role.png" width="420" /> | <img src="./screens/test.png" width="420" /> |
