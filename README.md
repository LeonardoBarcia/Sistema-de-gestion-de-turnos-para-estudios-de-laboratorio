# Sistema de Gestión de Turnos para Estudios de Laboratorio

Aplicación web Full Stack desarrollada como proyecto académico para la instancia de examen final de la Tecnicatura Universitaria en Programación de la Universidad Tecnológica Nacional – Facultad Regional Córdoba (UTN FRC).

El sistema permite gestionar la disponibilidad y asignación de turnos para pacientes en un laboratorio, mediante una API REST desarrollada con Java y Spring Boot y una interfaz web construida con Angular.

El desarrollo se realizó sobre una estructura inicial proporcionada por la cátedra, implementando funcionalidades específicas de gestión, consulta y programación de turnos.

---

## Objetivo del proyecto

Implementar funcionalidades para administrar turnos de un laboratorio, contemplando la disponibilidad de extractores, la asignación de pacientes y estudios, y las restricciones establecidas en las reglas de negocio.

El sistema contempla la programación diaria de turnos en intervalos de 15 minutos, dentro de una franja horaria determinada, y permite consultar y asignar los turnos disponibles desde una interfaz web.

## Tecnologías utilizadas

### Backend

- Java 17
- Spring Boot 3.5.3
- Spring Web
- Spring Data JPA
- Hibernate
- Maven
- H2 Database
- ModelMapper
- Lombok
- Jakarta Validation
- Springdoc OpenAPI / Swagger
- JUnit 5
- Mockito
- MockMvc

### Frontend

- Angular 18.2
- TypeScript 5.5
- RxJS 7.8
- Angular Router
- Angular Forms
- HttpClient
- Tailwind CSS v4

## Arquitectura

El backend está organizado mediante una arquitectura por capas, separando las responsabilidades de cada componente.

```text
BE/
└── src/main/java/
    └── ar/edu/utn/frc/tup/piii/
        ├── configs/
        ├── controllers/
        ├── dtos/
        │   └── common/
        ├── entities/
        ├── repositories/
        └── services/
            └── impl/
```

### Responsabilidades

- **Controllers:** reciben las solicitudes HTTP y gestionan las respuestas de la API.
- **Services:** contienen la lógica de aplicación y las reglas de negocio.
- **Repositories:** administran el acceso y la persistencia de datos mediante Spring Data JPA.
- **Entities:** representan las entidades del dominio.
- **DTOs:** permiten estructurar los datos intercambiados entre el backend y el frontend.
- **Configs:** centralizan configuraciones de la aplicación.

Se utiliza inyección de dependencias y separación entre interfaces e implementaciones de servicios.

El manejo centralizado de excepciones permite devolver respuestas estructuradas mediante el objeto `ErrorApi`.

### Frontend

La aplicación Angular utiliza componentes standalone, servicios para la comunicación con la API REST y formularios template-driven.

La comunicación con el backend se realiza mediante `HttpClient` y Observables de RxJS.

---

## Funcionalidades implementadas

### 1. Programación diaria de turnos

Permite generar automáticamente los turnos disponibles para una fecha determinada.

Características:

- Generación de turnos para los extractores registrados.
- Intervalos de 15 minutos.
- Horario comprendido entre las 07:00 y las 10:45.
- Estado inicial `DISPONIBLE`.
- Validación para evitar programar nuevamente una fecha que ya cuenta con turnos.

### 2. Consulta y filtrado de turnos

Implementación de un endpoint para consultar turnos mediante diferentes criterios de búsqueda.

Filtros disponibles:

- Extractor.
- Paciente.
- Fecha.
- Estudio.

La consulta aplica un único criterio de búsqueda según una prioridad establecida en el controlador.

### 3. Asignación de turnos a pacientes

Permite asignar un turno disponible a un paciente y asociarlo con un estudio.

Validaciones implementadas:

- Un paciente no puede tener más de un turno por día.
- El turno debe existir previamente.
- El turno debe encontrarse disponible.
- Una vez asignado, el estado cambia a `OCUPADO`.

### 4. Interfaz de usuario

El frontend permite interactuar con las funcionalidades del sistema.

Se desarrollaron componentes para:

- Consultar turnos disponibles.
- Filtrar turnos por extractor.
- Seleccionar un turno.
- Registrar una asignación mediante un formulario.
- Cargar dinámicamente pacientes, estudios y extractores.
- Consultar turnos ocupados.
- Filtrar turnos mediante diferentes criterios.
- Programar los turnos correspondientes a una fecha.

---

## Reglas de negocio

El sistema contempla las siguientes condiciones establecidas en el enunciado:

| Regla | Descripción |
|---|---|
| Horario | De 07:00 a 10:45 |
| Duración | Intervalos de 15 minutos |
| Capacidad por extractor | 16 turnos diarios |
| Capacidad general | 48 turnos diarios |
| Pacientes | Un turno por paciente por día |
| Disponibilidad | Solo se pueden asignar turnos previamente programados y disponibles |
| Estados | DISPONIBLE y OCUPADO |

**Nota:** algunas restricciones del enunciado no cuentan con una validación explícita en la implementación actual. Se detallan en la sección de limitaciones.

---

## Endpoints de la API

Base URL local:

```text
http://localhost:8080
```

### Turnos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/v1/turnos` | Consulta y filtra turnos |
| PUT | `/api/v1/turnos` | Asigna un turno a un paciente |
| POST | `/api/v1/turnos/programar?fecha=YYYY-MM-DD` | Programa los turnos de una fecha |

### Otros endpoints disponibles

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/v1/extractores` | Lista extractores |
| GET | `/api/v1/extractores/{id}/turnos` | Consulta turnos de un extractor |
| GET | `/api/v1/pacientes` | Lista pacientes |
| GET | `/api/v1/pacientes/{id}/turnos` | Consulta turnos de un paciente |
| GET | `/api/v1/estudios` | Lista estudios |
| GET | `/ping` | Verifica disponibilidad de la API |

### Ejemplo: consulta de turnos

```http
GET /api/v1/turnos?extractor_id=1
```

También se pueden utilizar los parámetros `paciente_id`, `fecha` y `estudio_id`.

Cuando se envían varios filtros, el controlador aplica solamente el primero según el orden de prioridad definido en la implementación.

### Ejemplo: asignación de un turno

```http
PUT /api/v1/turnos
Content-Type: application/json
```

```json
{
  "paciente_id": 1,
  "estudio_id": 1,
  "extractor_id": 1,
  "fechaHora": "2025-07-05T07:00:00",
  "observaciones": "Primera consulta"
}
```

El cuerpo representa los datos necesarios para asociar un paciente y un estudio a un turno previamente programado.

---

## Base de datos

Para el entorno académico se utiliza **H2 Database**, configurada en memoria.

Los datos iniciales se cargan mediante `data.sql`.

Entre las entidades principales se encuentran:

- `TurnoEntity`
- `PacienteEntity`
- `ExtractorEntity`
- `EstudioEntity`
- `DisponibilidadTurnosEntity`

La persistencia se gestiona mediante Spring Data JPA y Hibernate.

---

## Instalación y ejecución

### Requisitos previos

- JDK 17 o superior.
- Maven.
- Node.js y npm.
- Navegador web moderno.

### 1. Clonar el repositorio

```bash
git clone https://github.com/LeonardoBarcia/Sistema-de-gestion-de-turnos-para-estudios-de-laboratorio.git
```

### 2. Ejecutar el backend

Desde la carpeta del backend:

```bash
cd BE
mvn spring-boot:run
```

La API estará disponible en:

```text
http://localhost:8080
```

### 3. Ejecutar el frontend

Desde otra terminal:

```bash
cd FE
npm ci
npm start
```

Angular iniciará el servidor de desarrollo en:

```text
http://localhost:4200
```

La URL del backend está configurada en:

```text
FE/src/app/services/config-api.ts
```

Actualmente apunta a `http://localhost:8080`.

**Nota:** Tailwind CSS se incorpora mediante CDN, por lo que requiere conexión a internet para cargar sus estilos.

---

## Testing

Se incorporaron pruebas utilizando herramientas del ecosistema Spring Boot:

- JUnit 5.
- Mockito.
- MockMvc.

Actualmente existen pruebas de controlador para las consultas de turnos y pruebas parciales de servicios.

**Estado actual:**

- `TurnoControllerTest`: contiene cuatro pruebas implementadas para consultas GET.
- `TurnoServiceTest`: cuenta con escenarios pendientes de implementación.
- Existen pruebas incompletas que deben finalizarse antes de considerar completa la suite.

No se dispone de una medición de cobertura de código.

---

## Limitaciones y aspectos pendientes

El proyecto conserva el alcance de la entrega académica original. Durante la revisión se identificaron aspectos que podrían mejorarse:

### Backend

- La validación de disponibilidad del extractor compara por día y no por franja horaria, restringiendo incorrectamente la asignación a un único turno diario por extractor.
- La validación de existencia de pacientes, extractores y estudios devuelve respuestas 404 con mensajes propios, en lugar del código 400 y mensaje solicitado en el enunciado.
- No existe una comprobación explícita de los límites de 48 turnos diarios y 16 por extractor.
- Las anotaciones de Jakarta Validation están presentes en los DTOs, pero no se activa su validación mediante `@Valid` en el controlador.
- Los tests de servicios y algunos escenarios de controlador permanecen incompletos.

### Frontend

- La lista y el filtro de turnos disponibles no se ocultan al abrir el formulario de alta.
- No se realiza una redirección automática después de registrar un turno.
- Los mensajes de éxito y error del alta se gestionan mediante consola y no mediante notificaciones visibles en pantalla.

Estos puntos representan oportunidades de mejora y refactorización.

---

## Alcance académico y participación

Este proyecto fue realizado como instancia de examen final de Programación III, en la Tecnicatura Universitaria en Programación de la UTN – Facultad Regional Córdoba, el 5 de julio de 2025.

Se trabajó sobre una estructura inicial y componentes proporcionados por la cátedra, implementando funcionalidades adicionales tanto en el backend como en el frontend.

Entre los principales aportes realizados se encuentran:

- Implementación de la lógica de asignación de turnos en `TurnoServiceImpl`.
- Desarrollo de la programación automática de turnos diarios.
- Implementación de consultas y filtros en `TurnoController`.
- Desarrollo de componentes Angular para consultar, filtrar y asignar turnos.
- Incorporación de pruebas parciales para el controlador.

El proyecto permitió aplicar conocimientos de desarrollo backend con Java y Spring Boot, persistencia con JPA, diseño de APIs REST, programación frontend con Angular y pruebas automatizadas.

---

## Autor

**Leonardo Barcia**

Estudiante de la Tecnicatura Universitaria en Programación.

Universidad Tecnológica Nacional – Facultad Regional Córdoba.

- GitHub: [LeonardoBarcia](https://github.com/LeonardoBarcia)


