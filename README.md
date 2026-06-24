# Store Orders API

API REST reactiva para administrar productos y pedidos. Implementa **Spring WebFlux + Project Reactor + Spring Data R2DBC + H2**, documentación OpenAPI/Swagger y una estrategia segura de concurrencia para el stock.

## Regla de descuentos

Al confirmar el pedido:

- Total bruto **mayor a S/ 1000.00**: 10% de descuento.
- Más de 5 productos diferentes: 5% adicional.
- Si ambas reglas aplican, el descuento es acumulado: **15% del total bruto**.

El proyecto interpreta "supera los 1000" como `> 1000`, no `>= 1000`.

## Requisitos

- Java 21.
- Maven 3.9+.

## Ejecución

```bash
mvn clean test
mvn spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
