# Automotora Back

Backend modular para una automotora, construido con Java 17, Spring Boot 3.3 y Maven. Cada servicio es una aplicación Spring independiente y el BFF es el único punto de entrada HTTP previsto para clientes.

## Módulos

- `bff-service` (8080): proxy de `/api/vehiculos/**` y `/api/ventas/**`, reenvía `Authorization`.
- `vehiculos-service` (8081): CRUD de vehículos.
- `ventas-service` (8082): CRUD de ventas.

Los módulos no comparten clases ni dependencias entre sí. Para agregar mensajería en el futuro se pueden incorporar nuevos servicios/módulos y dependencias RabbitMQ o Kafka sin acoplar los servicios actuales.

## Requisitos

- JDK 17
- Maven 3.9+
- MySQL compatible, por ejemplo AWS RDS

## Variables de entorno

Configurar las variables antes de ejecutar cualquiera de los servicios:

| Variable | Descripción |
| --- | --- |
| `DB_URL` | URL JDBC completa de MySQL, por ejemplo `jdbc:mysql://host:3306/automotora` |
| `DB_USER` | Usuario de la base de datos |
| `DB_PASS` | Contraseña de la base de datos |
| `COGNITO_ISSUER` | Issuer del User Pool, por ejemplo `https://cognito-idp.us-east-1.amazonaws.com/<poolId>` |
| `COGNITO_CLIENT_ID` | App client ID admitido |
| `API_GATEWAY_ORIGIN` | Origen de API Gateway permitido por CORS (opcional; por defecto `https://*.execute-api.us-east-1.amazonaws.com`) |
| `VEHICULOS_SERVICE_URL` | URL base del servicio de vehículos (opcional; por defecto `http://localhost:8081`) |
| `VENTAS_SERVICE_URL` | URL base del servicio de ventas (opcional; por defecto `http://localhost:8082`) |

No almacenar estos valores en el repositorio. La configuración de MySQL usa `ddl-auto=update`; para producción se recomienda migrar a Flyway/Liquibase.

## Compilar

Desde la raíz:

```shell
mvn clean package -DskipTests
```

También se puede compilar cada módulo desde su carpeta:

```shell
mvn -f bff-service/pom.xml clean package -DskipTests
mvn -f vehiculos-service/pom.xml clean package -DskipTests
mvn -f ventas-service/pom.xml clean package -DskipTests
```

## Ejecutar

Iniciar `vehiculos-service`, `ventas-service` y después `bff-service`. Para desarrollo local, el BFF enruta a `localhost:8081` y `localhost:8082`; los tres servicios validan los JWT emitidos por Cognito. Los endpoints de actuator exponen únicamente health.
