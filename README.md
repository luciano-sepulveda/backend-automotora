# Automotora Back

Backend modular para una automotora, construido con Java 17, Spring Boot 3.3 y Maven. Cada servicio es una aplicación Spring independiente y el BFF es el único punto de entrada HTTP previsto para clientes.

## Módulos

- `bff-service` (8080): proxy de `/api/vehiculos/**` y `/api/ventas/**`, reenvía `Authorization`.
- `vehiculos-service` (8081): CRUD de vehículos.
- `ventas-service` (8082): CRUD de ventas, publica eventos en RabbitMQ y los consume para reenviarlos a SQS.
- `rabbit-admin-service` (8083): administración de colas, exchanges y bindings, restringida a JWT con rol `ADMIN`.
- `kafka-admin-service` (8084): administración del clúster Kafka y consumer groups, restringida a JWT con rol `ADMIN`.

Los servicios siguen siendo módulos independientes. La mensajería no cambia las entidades ni la configuración de seguridad de los servicios existentes.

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
| `RABBITMQ_HOST` / `RABBITMQ_PORT` | Conexión AMQP (por defecto `localhost:5672`) |
| `RABBITMQ_USERNAME` / `RABBITMQ_PASSWORD` | Credenciales RabbitMQ (por defecto `guest`/`guest`) |
| `RABBITMQ_MANAGEMENT_URL` | API de administración RabbitMQ (por defecto `http://localhost:15672`) |
| `SQS_ENDPOINT` | Endpoint ElasticMQ (por defecto `http://localhost:9324`) |
| `SQS_QUEUE_NAME` | Cola SQS (por defecto `ventas-mini`) |
| `KAFKA_BOOTSTRAP_SERVERS` | Brokers Kafka separados por coma (por defecto `localhost:9092,localhost:9093`) |

No almacenar estos valores en el repositorio. La configuración de MySQL usa `ddl-auto=update`; para producción se recomienda migrar a Flyway/Liquibase.

## Compilar

Desde la raíz:

```shell
mvn clean package -DskipTests
```

Pruebas de mensajería y del servicio administrativo:

```shell
mvn -pl ventas-service,vehiculos-service,rabbit-admin-service,kafka-admin-service -am test
```

También se puede compilar cada módulo desde su carpeta:

```shell
mvn -f bff-service/pom.xml clean package -DskipTests
mvn -f vehiculos-service/pom.xml clean package -DskipTests
mvn -f ventas-service/pom.xml clean package -DskipTests
```

## Ejecutar

Iniciar `vehiculos-service`, `ventas-service` y después `bff-service`. Para desarrollo local, el BFF enruta a `localhost:8081` y `localhost:8082`; los tres servicios validan los JWT emitidos por Cognito. Los endpoints de actuator exponen únicamente health.

## Mensajería local y DLQ

Requisitos de desarrollo: Docker Compose y PowerShell 7 (`pwsh`). Desde la raíz:

1. Inicia RabbitMQ y ElasticMQ:

   ```shell
   docker compose -f docker-compose.yml up -d
   ```

   RabbitMQ Management está en <http://localhost:15672> (`guest`/`guest`); ElasticMQ escucha en `localhost:9324`. El archivo `elasticmq/custom.conf` crea la cola `ventas-mini`.
2. Configura la política de dead-letter después de que RabbitMQ esté listo:

   ```powershell
   ./scripts/configurar-rabbitmq.ps1
   ```

   La política aplica a la cola `ventas` y enruta los mensajes rechazados hacia `ventas.dlq` por `ventas.dlx`.
3. Ejecuta `ventas-service` (además de las variables de DB y Cognito indicadas arriba). `POST /api/ventas` persiste la venta y publica su `VentaEventDTO` JSON; el consumidor válido la envía a `ventas-mini`. Los mensajes inválidos se rechazan sin requeue y se registran desde la DLQ.
4. Prueba la ruta NACK/DLQ con `./scripts/probar-nack-rabbitmq.ps1`; publica `venta-nack.json` y lee los mensajes muertos de RabbitMQ. `venta-prueba.json` es un ejemplo válido.

No se declara ningún argumento `x-dead-letter` en la cola principal: el enrutamiento DLX se gestiona por la política del script. Las colas y exchanges de ventas se declaran de forma durable por la aplicación.

El servicio administrativo requiere las mismas variables Cognito/JWT y rol `ADMIN`. Sus rutas protegidas son `GET/POST /api/queues`, `DELETE /api/queues/{name}`, `POST /api/exchanges`, `DELETE /api/exchanges/{name}`, y `POST/DELETE /api/bindings`. La lista de colas se consulta a la API HTTP de RabbitMQ Management.

Hay un clúster alternativo de tres nodos en `docker-compose-rabbit-cluster.yml`. No lo uses como reemplazo transparente del compose principal sin configurar `RABBITMQ_PORT=5673` y `RABBITMQ_MANAGEMENT_URL=http://localhost:15673` para los servicios; para levantarlo en paralelo, sus puertos host son distintos. Verifica sus nodos con `docker exec rabbit1 rabbitmqctl cluster_status`.

## Kafka

Kafka se ejecuta de forma independiente de RabbitMQ. Los dos brokers usan listeners internos para los contenedores (`kafka1:29092`, `kafka2:29092`) y externos para aplicaciones locales (`localhost:9092`, `localhost:9093`). Se conserva el estado en volúmenes Docker.

1. Crea la red externa una vez, si todavía no existe, e inicia ZooKeeper y los brokers:

   ```shell
   docker network create automotora-net
   docker compose -f docker-compose-kafka.yml up -d
   ```

2. Inicia Kafka UI por separado en <http://localhost:8090>:

   ```shell
   docker compose -f docker-compose-kafka-ui.yml up -d
   ```

3. Ejecuta `ventas-service` y `vehiculos-service` con sus requisitos habituales (MySQL y Cognito). Ambos declaran `ventas.eventos` (3 particiones, RF 2, retención de 7 días) y `vehiculos.stock` (3 particiones, RF 2, compactado), además de `ventas.eventos.DLT`. `POST /api/ventas` sigue publicando el evento RabbitMQ existente y también publica el evento Kafka con `vehiculoId` como clave. El consumidor `vehiculos-stock-group` marca el vehículo vendido y genera el evento de stock; `ventas-analytics-group` lo consume. `auditoria-group` recibe en paralelo los eventos de venta.
4. Ejecuta `kafka-admin-service` con `COGNITO_ISSUER` y `COGNITO_CLIENT_ID`. Sus rutas `/api/kafka/**` requieren JWT con rol `ADMIN`:

   - `POST /api/kafka/topics` crea un tópico con nombre, particiones, replication factor y configuración.
   - `GET /api/kafka/topics` lista y `GET /api/kafka/topics/{topic}` describe tópico/particiones/configuración.
   - `DELETE /api/kafka/topics/{topic}` elimina.
   - `PUT /api/kafka/topics/{topic}/partitions` aumenta particiones; el body es `{"partitions": 6}`.
   - `PUT /api/kafka/topics/{topic}/config` aplica cambios incrementales, por ejemplo `{"configs":{"retention.ms":"604800000","cleanup.policy":"delete"}}`.
   - `GET /api/kafka/consumer-groups` lista grupos; `GET /api/kafka/consumer-groups/{id}` incluye offsets y lag por partición.

El listener de ventas aplica tres reintentos con pausa de un segundo y publica los mensajes irrecuperables en `ventas.eventos.DLT`; los errores `IllegalArgumentException` (incluidos payloads inválidos) no se reintentan. RabbitMQ y su configuración existente no dependen de Kafka.
