param(
    [int]$EsperaSegundos = 5
)

$ErrorActionPreference = 'Stop'
$mensajePath = Join-Path $PSScriptRoot '..\venta-nack.json'
if (-not (Test-Path $mensajePath)) {
    throw "No se encontró el fixture inválido: $mensajePath"
}

$payload = (Get-Content -Raw -Path $mensajePath).Trim()
$null = $payload | ConvertFrom-Json

docker exec rabbitmq rabbitmqadmin --username=guest --password=guest publish exchange=ventas.exchange routing_key=ventas "payload=$payload"
if ($LASTEXITCODE -ne 0) {
    throw 'No se pudo publicar el mensaje inválido. Verifica que ventas.exchange exista.'
}

Write-Host "Esperando $EsperaSegundos segundos para que ventas-service rechace el mensaje..."
Start-Sleep -Seconds $EsperaSegundos

Write-Host 'Mensajes disponibles en ventas.dlq:'
docker exec rabbitmq rabbitmqadmin --username=guest --password=guest get queue=ventas.dlq requeue=false count=10
if ($LASTEXITCODE -ne 0) {
    throw 'No se pudo leer ventas.dlq. Revisa la política y el binding DLX.'
}
