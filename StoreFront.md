# StoreFront

---

#### Overview

- Application for a single-store D2C e-commerce website, designed with Spring Boot and Angular with a microservices architecture implementing 15-factor cloud native methodology.

- Core Services
    - Product Service → CRUD for products, categories, and inventory reference.
        - Database Design: `products`, `categories`
    - Order Service → Handles customer orders, statuses, and history.
        - Database Design: `orders`, `order_items`
    - User Service → Customer profile, authentication (or part of identity service).
        - Database Design: `users`, `addresses`
    - Payment Service → Handles payments (mock integration for dev).
        - Database Design: `payments`
    - Inventory Service → Stock management.
        - Database Design: `inventory`, `inventory_movement`
    - Optional: Shipping Service, Notification Service.
    
- Services for 15-factor cloud native methodology to cloud-ready
    - One code base, one application
        - Separate code base for each service
    - API First
        - All features are exposed as APIs
    - Dependency Management
        - Using Maven for dependency management
    - Design, Build, Release, Run
    - Configuration, Credentials, and Code
        - Config needs to be loosely coupled, which changes for each environment
        - Externalized Configuration – Use Spring Cloud Config Server/environment variables.
    - Logs
        - Logs need to be aggregated by the logs aggregator
        - Centralized Logging – ELK / Loki + Logstash
        - Distributed Tracing – Spring Cloud Sleuth + Zipkin
    - Disposability [Kubernetes]
    - Backing Services
        - DB, Async communication, etc., as backing services
    - Environment Parity
    - Administrative Process
        - [DB migration, Jobs, Maintenance work as separate services and stop once completed]
    - Port Binding
    - Stateless Process
    - Concurrency
    - Telemetry
        - Metrics & Monitoring – Micrometer + Prometheus + Grafana
    - Authentication and Authorization
        - Security – OAuth2 / JWT-based auth via Spring Security
        - Rate Limiting / Throttling – Bucket4J / Spring Cloud Gateway filters
    
- Supporting Features / Cross-Cutting Concerns
    - Service Discovery – Eureka.
    - API Gateway / Routing – Spring Cloud Gateway → Central routing, auth, rate limit, logging
    - Load Balancing – Ribbon or Spring Cloud LoadBalancer.
    - Circuit Breaker / Fault Tolerance – Resilience4j → Circuit Breaker Dashboard → Monitoring failures.
    - Asynchronous Messaging – Kafka / RabbitMQ for decoupled event-driven flow.
    - Health Checks / Actuator Endpoints – Spring Boot Actuator with custom health indicators.
    - OpenAPI / Swagger Documentation – Springdoc OpenAPI for REST API docs.
    - API Versioning – via URI path or headers.
    - Error Handling – Global exception handler using @ControllerAdvice.
    - Validation – Bean Validation (@Valid/@NotNull, etc.).
    - Caching – Redis or in-memory caching for performance.
    - Transactional Management – Distributed transactions using the Saga pattern (if needed).
    - Testing – Unit tests (JUnit + Mockito), integration tests, contract tests.
    - DevOps / CI-CD readiness – Dockerize services, Kubernetes manifests.
    - Optional Cloud Enhancements
        - Distributed caching with Redis.
        - Cloud secrets management (Vault, AWS Secrets Manager).
        - Autoscaling based on load (if deployed in Kubernetes).
        - Feature flags with Spring Cloud Config or LaunchDarkly.

---

#### Color Pallets

- Header : #764ba2

---

#### **Deployment Plan**

- Eureka
    - JVM flags
        
        ```bash
        -XX:+UseG1GC
        -XX:MaxRAMPercentage=75
        -XX:+HeapDumpOnOutOfMemoryError
        ```
        
    - Disable Eureka in Production
        
        ```bash
        eureka:
          dashboard:
            enabled: false
        ```
        
    - Securing Eureka
        - Secure Eureka with **Basic Auth**
        - Restrict the Actuator to the internal network
        - NEVER expose Eureka publicly
    - Eureka is legacy; for cloud-native apps, use Kubernetes → **no Eureka needed** (use DNS + service mesh).