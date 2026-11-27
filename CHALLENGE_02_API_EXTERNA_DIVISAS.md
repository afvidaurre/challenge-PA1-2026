# Challenge 02 — Integración con API Externa de Cotización de Divisas
## Asignatura: Programación Avanzada I
### Universidad Nacional de Chilecito — Ing. y Lic. en Sistemas

---

# 1. Resumen del Dominio y Arquitectura

## Objetivo
Diseñar e implementar un microservicio en **Java 21** y **Spring Boot** aplicando **Clean Architecture (Hexagonal)**, **Principios SOLID** y **Test-Driven Development (TDD)** en todas sus capas.

El sistema gestiona la administración de cursos e inscripciones de estudiantes, integrando la persistencia relacional con **Spring Data JPA** y un adaptador secundario que consume una **API REST externa de cotización de divisas** (ej. tipo de cambio USD a ARS / EUR). La aplicación permite que estudiantes internacionales consulten y abonen aranceles en moneda extranjera garantizando el cálculo en el dominio puro mediante un puerto de tipo de cambio.

## Estructura Modular Obligatoria (Maven Multi-módulo)
- **`core`**: Contiene entidades de dominio (`Curso`, `Inscripcion`), Value Objects (`Moneda`, `Cotizacion`), casos de uso y puertos (`CursoRepositoryPort`, `InscripcionRepositoryPort`, `ExchangeRateServicePort`). Totalmente libre de dependencias de Spring y JPA.
- **`adapter`**: Infraestructura con controladores REST, DTOs, entidades JPA relacionales, y la implementación del cliente HTTP (`RestClient` o `RestTemplate`) para el consumo de la API de cotizaciones.

---

# 2. Modelo de Dominio Común y Reglas de Negocio

## Entidad `Curso`
- `id`: `UUID`
- `codigo`: `String` (Formato: 3 letras mayúsculas, guion, 3 números, ej. `ENG-202`)
- `titulo`: `String` (Mínimo 5 caracteres)
- `cupoMaximo`: `Integer` (Mayor a 0)
- `fechaInicio`: `LocalDate`
- `estado`: `EstadoCurso` (`BORRADOR`, `PUBLICADO`, `EN_CURSO`, `FINALIZADO`, `CANCELADO`)
- `arancel`: `BigDecimal` (En moneda base ARS, mayor o igual a 0)

## Entidad `Inscripcion`
- `id`: `UUID`
- `curso`: `Curso` (`@ManyToOne`)
- `estudianteEmail`: `String`
- `estudianteNombre`: `String`
- `fechaInscripcion`: `LocalDateTime`
- `estado`: `EstadoInscripcion` (`PENDIENTE_PAGO`, `CONFIRMADA`, `CANCELADA`)
- `montoAbonado`: `BigDecimal` (En moneda base)
- `monedaPago`: `String` (e.g. `ARS`, `USD`, `EUR`)

### Reglas de Dominio:
1. Las inscripciones se crean vinculadas a un curso en estado `PUBLICADO` y con cupo disponible.
2. Si el arancel se liquida en moneda extranjera, el dominio debe recibir la tasa de cambio vigente provista por el caso de uso y calcular el equivalente en la moneda base antes de validar si el monto cubre el costo.
3. Si la cotización provista no es positiva o está vencida, debe lanzarse `CotizacionInvalidaException`.

---

# 3. Pautas Globales de Evaluación y Git Workflow

- **Desarrollo Individual**: Evaluación unipersonal.
- **TDD Estricto**: Todo caso de uso y método de dominio debe contar primero con su prueba unitaria fallando antes de escribir la lógica.
- **Git Branching**:
  - Ramas principales: `main` y `develop`.
  - Ramas por caso de uso: `feature/<nombre-usecase>`.
  - Merges hacia `develop` respaldados con mensajes de commit claros que muestren la secuencia de TDD.
- **Desacoplamiento Estricto**: El cliente HTTP de la API externa vive en `adapter`. El core solo define `ExchangeRateServicePort`.

---

# 4. Feature Especial: Consumo de API Externa de Divisas (`ExchangeRateServicePort`)

En el módulo `core`, se define el puerto:
```java
public interface ExchangeRateServicePort {
    BigDecimal obtenerTasaCambio(String monedaOrigen, String monedaDestino);
}
```

En el módulo `adapter`, se implementará el adaptador `ExchangeRateApiAdapter`:
- Consume una API pública de cotización (o una simulación con WireMock / MockRestServiceServer).
- Maneja escenarios de timeout y errores HTTP (4xx, 5xx) transformándolos en `ServicioCotizacionNoDisponibleException` (HTTP 503).
- Implementa una política de caché básica en memoria (o fallback de última cotización conocida) para evitar saturar el servicio externo.

---

# 5. Casos de Uso a Implementar

### 1. `CrearCursoUseCase`
- Valida reglas de negocio del curso y unicidad de código. Persiste en estado `BORRADOR`.

### 2. `PublicarCursoUseCase`
- Cambia el estado del curso a `PUBLICADO` asegurando que tenga arancel y cupo válido.

### 3. `InscribirEstudianteMonedaExtranjeraUseCase`
- Recibe los datos del estudiante, el `cursoId` y la moneda elegida (ej. `USD`).
- Consulta la cotización actual mediante `ExchangeRateServicePort.obtenerTasaCambio("USD", "ARS")`.
- Calcula el arancel convertido requerido y genera la inscripción en estado `PENDIENTE_PAGO`.

### 4. `ConfirmarPagoEnDivisaUseCase` (Feature Especial)
- Busca la inscripción.
- Recibe el monto pagado en divisa extranjera.
- Obtiene la tasa de cambio al momento del pago mediante `ExchangeRateServicePort`.
- Convierte el monto a moneda base en el dominio y valida si cubre el arancel del curso.
- Si es correcto, transiciona la inscripción a `CONFIRMADA`.

### 5. `ConsultarCotizacionCursoUseCase`
- Permite consultar cuánto cuesta un curso en una divisa específica (`USD`, `EUR`) calculándolo dinámicamente con la cotización en tiempo real.

---

# 6. Endpoints REST

- `POST /api/cursos`: Registra curso (`201 Created`).
- `PUT /api/cursos/{id}/publicar`: Publica curso (`200 OK`).
- `POST /api/cursos/{cursoId}/inscripciones/divisa`: Registra inscripción especificando moneda (`201 Created`).
- `POST /api/inscripciones/{id}/pago-divisa`: Procesa y confirma pago con moneda extranjera (`200 OK`).
- `GET /api/cursos/{cursoId}/precio?moneda=USD`: Retorna el valor del arancel convertido al cambio oficial del día (`200 OK`).

---

# 7. Criterios de Aceptación y Testing Guidance

- Pruebas unitarias de casos de uso con JUnit 5 mockeando `ExchangeRateServicePort` (simulando tasas de cambio normales, excepciones de timeout y caídas del servicio externo).
- Pruebas unitarias en el dominio verificando redondeo y cálculos monetarios seguros (`BigDecimal.setScale(2, RoundingMode.HALF_UP)`).
- Pruebas en el adaptador HTTP utilizando `@RestClientTest` o `WireMock` para verificar la serialización/deserialización del JSON de la API externa.
