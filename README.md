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

---

# 8. Ejecución local con WireMock

## Requisitos

- Java 21.
- IntelliJ IDEA (opcional, recomendado para ejecutar la aplicación).
- Maven Wrapper, incluido en `adapter/mvnw.cmd`.
- WireMock Standalone 3.13.2 para simular el servicio externo.

La simulación local responde a las consultas USD→ARS y EUR→ARS con tasas fijas de demostración. Esas tasas no son cotizaciones reales. Los stubs están versionados en `wiremock/mappings`.

## Iniciar WireMock

Descargá [WireMock Standalone 3.13.2](https://repo.maven.apache.org/maven2/org/wiremock/wiremock-standalone/3.13.2/wiremock-standalone-3.13.2.jar) y, desde la raíz del repositorio, ejecutalo en una terminal:

```powershell
java -jar C:\ruta\a\wiremock-standalone-3.13.2.jar --port 9090 --root-dir .\wiremock
```

Dejá esa terminal abierta. WireMock cargará los archivos `wiremock/mappings/*.json`.

## Ejecutar la aplicación

En IntelliJ IDEA:

1. Abrí **Run → Edit Configurations…**.
2. Seleccioná o creá una configuración **Application** para `ar.edu.undec.adapter.AdapterApplication`.
3. Configurá el JRE con Java 21.
4. Ejecutá la aplicación. Por defecto se conecta a WireMock en `http://localhost:9090`.

La variable `COTIZACIONES_API_BASE_URL` permite sobrescribir esa dirección. En IntelliJ se define en **Environment variables**; para usar el proveedor local, dejala sin configurar o asignale `http://localhost:9090`.

## Ejecutar desde consola en Windows

Desde la raíz del repositorio, en una segunda terminal:

```powershell
.\adapter\mvnw.cmd -f pom.xml -pl adapter -am spring-boot:run
```

Para ejecutar las pruebas de todos los módulos:

```powershell
.\adapter\mvnw.cmd -f pom.xml -pl adapter -am test
```

La simulación de WireMock debe estar iniciada antes de probar manualmente los endpoints que consultan cotizaciones.

---

# 9. Flujo manual de prueba

Antes de comenzar, iniciá WireMock y `AdapterApplication` como se indica en la sección anterior. Dejá ambos procesos funcionando y abrí una nueva PowerShell para los siguientes comandos. La base H2 es en memoria: si reiniciás `AdapterApplication`, tendrás que crear nuevamente los cursos.

## Crear y publicar un curso

El código de curso debe ser único y respetar el formato `ABC-123`. Este ejemplo genera un código de prueba y envía el POST:

```powershell
$codigo = "TST-{0:D3}" -f (Get-Random -Minimum 100 -Maximum 1000)
$cuerpoCurso = @{
    codigo = $codigo
    titulo = "Curso de prueba manual"
    cupoMaximo = 10
    fechaInicio = "2027-05-15"
    arancel = 150000.00
} | ConvertTo-Json

$respuestaCurso = Invoke-WebRequest -UseBasicParsing `
    -Method Post `
    -Uri "http://localhost:8080/api/cursos" `
    -ContentType "application/json" `
    -Body $cuerpoCurso

$respuestaCurso.StatusCode
$respuestaCurso.Headers["Location"]
$cursoId = ([uri]$respuestaCurso.Headers["Location"]).Segments[-1].TrimEnd("/")
$cursoId
```

Se espera `201` y un encabezado `Location` que termina con el ID del curso. Usá ese ID para publicarlo:

```powershell
$respuestaPublicacion = Invoke-WebRequest -UseBasicParsing `
    -Method Put `
    -Uri "http://localhost:8080/api/cursos/$cursoId/publicar"

$respuestaPublicacion.StatusCode
```

Se espera `200`. Solo se puede publicar un curso que esté en estado `BORRADOR`; si ya fue publicado, no repitas el PUT.

## Consultar precios USD y EUR

```powershell
$precioUsd = Invoke-RestMethod "http://localhost:8080/api/cursos/$cursoId/precio?moneda=USD"
$precioEur = Invoke-RestMethod "http://localhost:8080/api/cursos/$cursoId/precio?moneda=EUR"

$precioUsd
$precioEur
```

Con las tasas de demostración actuales (USD→ARS `1000.00`, EUR→ARS `1100.00`) y un arancel de `150000.00`, se esperan `150.00` USD y `136.36` EUR. Son valores simulados, no cotizaciones reales.

## Probar una inscripción

El curso debe estar publicado. El siguiente comando registra una inscripción en USD y espera `201`:

```powershell
$cuerpoInscripcion = @{
    estudianteEmail = "estudiante@example.com"
    estudianteNombre = "Estudiante Ejemplo"
    monedaPago = "USD"
} | ConvertTo-Json

$respuestaInscripcion = Invoke-WebRequest -UseBasicParsing `
    -Method Post `
    -Uri "http://localhost:8080/api/cursos/$cursoId/inscripciones/divisa" `
    -ContentType "application/json" `
    -Body $cuerpoInscripcion

$respuestaInscripcion.StatusCode
```

La respuesta debe ser `201` y contener un encabezado `Location` con el ID de la inscripción. Extraelo y usalo para confirmar el pago. En este ejemplo se paga el precio consultado en USD (`$precioUsd`):

```powershell
$inscripcionId = ([uri]$respuestaInscripcion.Headers["Location"]).Segments[-1].TrimEnd("/")
$inscripcionId

$cuerpoPago = @{
    montoPagadoEnDivisa = $precioUsd
} | ConvertTo-Json

$respuestaPago = Invoke-WebRequest -UseBasicParsing `
    -Method Post `
    -Uri "http://localhost:8080/api/inscripciones/$inscripcionId/pago-divisa" `
    -ContentType "application/json" `
    -Body $cuerpoPago

$respuestaPago.StatusCode
```

Se espera `200`. Si el pago convertido no cubre el arancel, el caso de uso lo rechaza.

