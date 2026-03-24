# Copilot Instructions - AnalisisAlgoritmos

## Contexto del proyecto
- Backend con Spring Boot 3.4.x y Java 21.
- Build con Gradle Kotlin DSL (`build.gradle.kts`).
- Paquete de codigo actual: `uq.edu`.
- Persistencia con Spring Data JPA + PostgreSQL.
- Mapeo Entity/DTO con MapStruct (`@Mapper(componentModel = "spring")`).
- Reduccion de boilerplate con Lombok.

## Estructura y arquitectura
- Arquitectura por capas en `src/main/java/uq/edu`:
  - `config`, `controller`, `dto`, `entity`, `implement`, `mapper`, `repository`, `service`, `sorting`.
- Interfaces de negocio en `uq.edu.service`.
- Implementaciones en `uq.edu.implement` con sufijo `Impl`.
- Repositorios en `uq.edu.repository` extendiendo `JpaRepository`.
- Algoritmos de ordenamiento manuales en `uq.edu.sorting`.

## Convenciones de codigo
- Mantener cambios pequenos y localizados; evitar refactors grandes no solicitados.
- Mantener inyeccion por constructor con `@RequiredArgsConstructor`.
- No duplicar logica ni agregar comentarios triviales.
- Mantener nombres de endpoints y estilo REST consistentes con los controladores actuales.
- No cambiar APIs publicas existentes salvo peticion explicita.

## Entidades, DTOs y mappers
- DTOs en `uq.edu.dto`; entidades JPA en `uq.edu.entity`.
- En JPA, respetar columnas actuales, `precision/scale` de `BigDecimal`, y `GenerationType.IDENTITY`.
- En MapStruct, mantener mapeos explicitos de relaciones (`asset.id <-> assetId`).
- No editar archivos generados (`*MapperImpl.java`).

## Integracion Yahoo Finance
- Mantener uso de `RestTemplate` provisto por `AppConfig`.
- Preservar headers de navegador configurados para evitar bloqueos del proveedor.
- Validar respuestas nulas/incompletas antes de persistir.
- Convertir timestamps epoch a `LocalDateTime` en UTC.
- Estado actual de API:
  - `POST /api/yahoo-finance/sync/{symbol}`.
  - `POST /api/yahoo-finance/sync-all` (usa `syncAllAssets()` y el arreglo interno de simbolos).

## Modulo de ordenamiento (analisis de algoritmos)
- `TimSort` esta en `uq.edu.sorting.TimSort`.
- Actualmente opera sobre `List<HistoricalPriceResponseDTO>`.
- Regla de orden: `timestamp` ascendente; en empate, `close` ascendente (con `null` al final).
- No usar `Collections.sort`, `Arrays.sort` ni librerias externas para resolver ordenamiento.
- Mantener implementacion manual (runs naturales, insertion sort para runs cortos y merge manual).

## Pruebas
- Agregar/actualizar pruebas en `src/test/java` cuando cambie logica de negocio o algoritmos.
- Mantener compatibilidad con `./gradlew test`.
- Para pruebas de TimSort que dependan de datos existentes, usar `historicalPriceService.getAll()` cuando se solicite no crear registros.

## Seguridad y configuracion
- No hardcodear secretos nuevos en codigo, tests ni commits.
- Para nueva configuracion, usar `application.properties` con nombres claros.
- Evitar exponer informacion sensible en respuestas o logs.

## Archivos a no tocar salvo necesidad explicita
- `build/`, `bin/`, `generated-sources/`, `generated-test-sources/`.
- Codigo generado por herramientas (MapStruct/Gradle).
