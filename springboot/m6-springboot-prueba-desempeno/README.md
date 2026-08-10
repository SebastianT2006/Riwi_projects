# TalentBoard

TalentBoard es una aplicación para gestionar el proceso de reclutamiento. Permite a los candidatos aplicar a vacantes, a los reclutadores publicar y administrar vacantes, y a los administradores gestionar usuarios y entrevistas.

## Descripción del proyecto

TalentBoard es un sistema de gestión de reclutamiento que incluye:
- Registro y autenticación de usuarios con JWT.
- Publicación y edición de vacantes por reclutadores.
- Aplicación de candidatos a vacantes.
- Gestión de entrevistas y resultados.
- Control de permisos por roles (ADMIN, RECRUITER, CANDIDATE).


## Estructura del proyecto
```
.
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── README.md
├── .gitignore
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── talentboard
│   │   │           ├── TalentBoardApplication.java
│   │   │           ├── config
│   │   │           │   ├── JwtConfig.java
│   │   │           │   └── SecurityConfig.java
│   │   │           ├── controller
│   │   │           │   ├── ApplicationController.java
│   │   │           │   ├── AuthController.java
│   │   │           │   ├── InterviewController.java
│   │   │           │   ├── UserController.java
│   │   │           │   └── VacancyController.java
│   │   │           ├── dto
│   │   │           │   ├── application
│   │   │           │   ├── auth
│   │   │           │   ├── interview
│   │   │           │   └── vacancy
│   │   │           ├── entity
│   │   │           │   ├── Application.java
│   │   │           │   ├── Interview.java
│   │   │           │   ├── User.java
│   │   │           │   └── Vacancy.java
│   │   │           ├── enums
│   │   │           │   ├── ApplicationStatus.java
│   │   │           │   ├── InterviewResult.java
│   │   │           │   ├── InterviewType.java
│   │   │           │   ├── Role.java
│   │   │           │   ├── VacancyStatus.java
│   │   │           │   └── WorkMode.java
│   │   │           ├── exception
│   │   │           │   ├── BusinessException.java
│   │   │           │   ├── GlobalExceptionHandler.java
│   │   │           │   └── ResourceNotFoundException.java
│   │   │           ├── repository
│   │   │           │   ├── ApplicationRepository.java
│   │   │           │   ├── InterviewRepository.java
│   │   │           │   ├── UserRepository.java
│   │   │           │   └── VacancyRepository.java
│   │   │           ├── security
│   │   │           │   └── ...
│   │   │           └── service
│   │   │               └── ...
│   │   └── resources
│   │       ├── application.yml
│   │       ├── db
│   │       │   └── migration
│   │       │       ├── V1__create_users.sql
│   │       │       ├── V2__create_vacancies.sql
│   │       │       ├── V3__create_applications.sql
│   │       │       ├── V4__create_interviews.sql
│   │       │       └── V5__seed_data.sql
│   │       └── static
│   │           ├── index.html
│   │           ├── css
│   │           │   └── styles.css
│   │           └── js
│   │               └── app.js
└── target
    └── ...
```

## Tecnologías utilizadas

- Java 21
- Spring Boot 3.3
- Spring Security
- JWT con `jjwt`
- Spring Data JPA + Hibernate
- PostgreSQL 16
- Flyway para migraciones de base de datos
- Lombok
- Bean Validation
- SpringDoc OpenAPI
- Docker y Docker Compose

## Instrucciones de instalación

### Opción 1: Con Docker

1. Copia el archivo de ejemplo de variables de entorno:
   ```bash
   cp .env.example .env
   ```
2. Construye y levanta los servicios:
   ```bash
   docker-compose up --build
   ```

### Opción 2: Localmente

1. Asegúrate de tener PostgreSQL en ejecución.
2. Copia el archivo de configuración de entorno:
   ```bash
   cp .env.example .env
   ```
3. Ajusta los valores de conexión si es necesario.
4. Ejecuta la aplicación con Maven:
   ```bash
   mvn spring-boot:run
   ```

## Instrucciones de ejecución

- Con Docker: la aplicación quedará disponible en `http://localhost:8080`.
- Localmente: también estará disponible en `http://localhost:8080`.
- La documentación de la API se puede consultar en:
  ```text
  http://localhost:8080/swagger-ui.html
  ```

## Variables de entorno requeridas

El archivo `.env.example` incluye las variables necesarias:

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/talentboard
SPRING_DATASOURCE_USERNAME=talentboard
SPRING_DATASOURCE_PASSWORD=talentboard
JWT_SECRET=your-super-secret-key-change-in-production-min-32-chars
JWT_EXPIRATION=86400000
```

### Descripción de las variables

- `SPRING_DATASOURCE_URL`: URL de conexión a la base de datos PostgreSQL.
- `SPRING_DATASOURCE_USERNAME`: usuario de la base de datos.
- `SPRING_DATASOURCE_PASSWORD`: contraseña de la base de datos.
- `JWT_SECRET`: clave secreta para firmar tokens JWT.
- `JWT_EXPIRATION`: tiempo de expiración de tokens en milisegundos.

## Credenciales de prueba

Estas credenciales están disponibles por defecto en la base de datos de desarrollo:

| Role      | Email                        | Password    |
|-----------|------------------------------|-------------|
| Admin     | admin@talentboard.com        | password123 |
| Recruiter | recruiter@talentboard.com    | password123 |
| Candidate | candidate@talentboard.com    | password123 |

## Evidencias relevantes del funcionamiento

- El proyecto se puede iniciar con `docker-compose up --build`.
- La aplicación compila correctamente con Maven:
  ```bash
  mvn clean compile
  ```
- La API está documentada con Swagger y se accede en `http://localhost:8080/swagger-ui.html`.
- El sistema utiliza autenticación JWT y controla el acceso según roles.

> Nota: para un despliegue real, se recomienda cambiar `JWT_SECRET` por una clave segura y no usar las credenciales de prueba en producción.
