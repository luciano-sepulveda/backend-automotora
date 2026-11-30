$ErrorActionPreference = 'Stop'

docker inspect rabbitmq *> $null
if ($LASTEXITCODE -ne 0) {
    throw 'No se encuentra el contenedor rabbitmq. Inicia docker compose.yml primero.'
}

# Las comillas simples de PowerShell preservan intacto el JSON de la política.
docker exec rabbitmq rabbitmqctl set_policy ventas-dlx '^ventas$' '{"dead-letter-exchange":"ventas.dlx","dead-letter-routing-key":"ventas.dlq"}' --apply-to queues --priority 10
if ($LASTEXITCODE -ne 0) { throw 'No se pudo aplicar la política dead-letter.' }

docker exec rabbitmq rabbitmqadmin --username=guest --password=guest declare exchange name=ventas.dlx type=direct durable=true
if ($LASTEXITCODE -ne 0) { throw 'No se pudo declarar el exchange ventas.dlx.' }

docker exec rabbitmq rabbitmqadmin --username=guest --password=guest declare queue name=ventas.dlq durable=true
if ($LASTEXITCODE -ne 0) { throw 'No se pudo declarar la cola ventas.dlq.' }

docker exec rabbitmq rabbitmqadmin --username=guest --password=guest declare binding source=ventas.dlx destination=ventas.dlq destination_type=queue routing_key=ventas.dlq
if ($LASTEXITCODE -ne 0) { throw 'No se pudo enlazar ventas.dlq con ventas.dlx.' }

Write-Host 'Política DLX, exchange, cola y binding configurados.'
