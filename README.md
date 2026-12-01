# Automotora Back

Backend modular para una automotora, construido con Java 17, Spring Boot 3.3 y Maven. Cada servicio es una aplicación Spring independiente y el BFF es el único punto de entrada HTTP previsto para clientes.

## Módulos

- `bff-service` (8080): proxy de `/api/vehiculos/**`, `/api/ventas/**`, `/api/queues/**`, `/api/exchanges/**`, `/api/bindings/**` y `/api/kafka/**`, reenvía `Authorization`.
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
| `RABBIT_ADMIN_SERVICE_URL` | URL base de Rabbit Admin (opcional; por defecto `http://localhost:8083`) |
| `KAFKA_ADMIN_SERVICE_URL` | URL base de Kafka Admin (opcional; por defecto `http://localhost:8084`) |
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

### Arranque en Linux

Desde la raíz, crea y configura el archivo `.env` a partir del ejemplo. Luego inicia las dependencias Docker que necesites (RabbitMQ/ElasticMQ y Kafka) y ejecuta:

```shell
cp .env.example .env
# Edita .env con los valores de tu entorno
./scripts/start-backend.sh
```

El script compila los cinco módulos y los inicia en el orden vehículos, ventas, RabbitMQ Admin, Kafka Admin y BFF. Los PID quedan en `logs/pids` y la salida de cada servicio en `logs/<servicio>.log`. Para revisar salud o detener los procesos:

```shell
./scripts/status-backend.sh
./scripts/stop-backend.sh
```

## Mensajería local y DLQ

Requisitos de desarrollo: Docker Compose y `curl`. El clúster RabbitMQ de tres nodos y ElasticMQ se inicia desde la raíz con:

```shell
docker compose -f docker-compose-rabbit-cluster.yml up -d
docker exec rabbit1 rabbitmqctl cluster_status
```

RabbitMQ publica AMQP en `localhost:5672` y Management en <http://localhost:15672> (`guest`/`guest`). `rabbit2` y `rabbit3` usan los puertos host `5674`/`15674` y `5675`/`15675`. ElasticMQ escucha en `localhost:9324`; `elasticmq/custom.conf` crea la cola `ventas-mini`. Para los servicios ejecutados en el host, configura `RABBITMQ_HOST=localhost`, `RABBITMQ_PORT=5672` y `RABBITMQ_MANAGEMENT_URL=http://localhost:15672`.

Ejecuta `ventas-service` con las variables de DB y Cognito indicadas arriba. La aplicación declara de forma durable `ventas.exchange`, la cola `ventas` (incluyendo `x-dead-letter-exchange=ventas.dlx` y `x-dead-letter-routing-key=ventas.dlq`), el exchange/cola de dead-letter y sus bindings. Los mensajes válidos se reenvían a `ventas-mini`; los inválidos se rechazan sin requeue, llegan a `ventas.dlq` y `VentaConsumer` registra su payload y causa en el log.

Para probar la ruta NACK/DLQ desde Linux, publica `venta-nack.json` por la API HTTP de RabbitMQ Management:

```shell
./scripts/probar-nack-rabbitmq.sh
tail -f logs/ventas-service.log
```

Busca `Mensaje muerto recibido` en el log para ver el payload y la causa. Si `ventas-service` está escuchando la DLQ, consume el mensaje tras registrarlo, por lo que este puede dejar de aparecer en el contador de la cola de Management. Para inspeccionarlo como mensaje pendiente en Management, detén los servicios backend con `./scripts/stop-backend.sh`, publica con el script y abre <http://localhost:15672> (`guest`/`guest`); entra en **Queues and Streams**, selecciona `ventas.dlq` y usa **Get messages**. Al volver a iniciar el backend, el consumidor procesará y registrará el mensaje. `venta-prueba.json` es un ejemplo válido.

El servicio administrativo requiere las mismas variables Cognito/JWT y rol `ADMIN`. Sus rutas protegidas son `GET/POST /api/queues`, `DELETE /api/queues/{name}`, `POST /api/exchanges`, `DELETE /api/exchanges/{name}`, y `POST/DELETE /api/bindings`. La lista de colas se consulta a la API HTTP de RabbitMQ Management.

## Kafka

Kafka se ejecuta de forma independiente de RabbitMQ en una red externa `automotora-net`, con un ensemble ZooKeeper de tres nodos y tres brokers Confluent 7.6.1. Los heaps y límites de memoria están acotados para desarrollo en una máquina de 8 GB. Los brokers usan listeners internos (`kafka1:29092`, `kafka2:29092`, `kafka3:29092`) y externos (`localhost:9092`, `localhost:9093`, `localhost:9094`); el valor predeterminado de `spring.kafka.bootstrap-servers` es `localhost:9092,localhost:9093,localhost:9094`. El estado de ZooKeeper y Kafka se conserva en volúmenes Docker.

1. Crea la red externa una sola vez (omite el primer comando si ya existe) e inicia ZooKeeper y los brokers:

   ```shell
   docker network create automotora-net
   docker compose -f docker-compose-kafka.yml up -d
   docker exec kafka1 kafka-topics --bootstrap-server kafka1:29092 --describe
   ```

   Ese comando describe los tópicos del clúster; para comprobar un tópico concreto añade `--topic ventas.eventos`. Los tres brokers se pueden consultar en Kafka UI en <http://localhost:8090>:

   ```shell
   docker compose -f docker-compose-kafka-ui.yml up -d
   ```

3. Ejecuta `ventas-service` y `vehiculos-service` con sus requisitos habituales (MySQL y Cognito). Ambos declaran `ventas.eventos` (3 particiones, RF 3, retención de 7 días) y `vehiculos.stock` (3 particiones, RF 3, compactado), además de `ventas.eventos.DLT` (RF 3). `POST /api/ventas` sigue publicando el evento RabbitMQ existente y también publica el evento Kafka con `vehiculoId` como clave. El consumidor `vehiculos-stock-group` marca el vehículo vendido y genera el evento de stock; `ventas-analytics-group` lo consume. `auditoria-group` recibe en paralelo los eventos de venta.
4. Ejecuta `kafka-admin-service` con `COGNITO_ISSUER` y `COGNITO_CLIENT_ID`. Sus rutas `/api/kafka/**` requieren JWT con rol `ADMIN`. El replication factor aceptado para nuevos tópicos es de 1 a 3:

   - `POST /api/kafka/topics` crea un tópico con nombre, particiones, replication factor y configuración.
   - `GET /api/kafka/topics` lista y `GET /api/kafka/topics/{topic}` describe tópico/particiones/configuración.
   - `DELETE /api/kafka/topics/{topic}` elimina.
   - `PUT /api/kafka/topics/{topic}/partitions` aumenta particiones; el body es `{"partitions": 6}`.
   - `PUT /api/kafka/topics/{topic}/config` aplica cambios incrementales, por ejemplo `{"configs":{"retention.ms":"604800000","cleanup.policy":"delete"}}`.
   - `GET /api/kafka/consumer-groups` lista grupos; `GET /api/kafka/consumer-groups/{id}` incluye offsets y lag por partición.

El listener de ventas aplica tres reintentos con pausa de un segundo y publica los mensajes irrecuperables en `ventas.eventos.DLT`; los errores `IllegalArgumentException` (incluidos payloads inválidos) no se reintentan. RabbitMQ y su configuración existente no dependen de Kafka.
