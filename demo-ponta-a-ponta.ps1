# Sequencia de chamadas ponta a ponta - Rota Vital (Parte 17)
# Suba a API antes com: .\mvnw.cmd spring-boot:run

$url = "http://localhost:8080"

Write-Host "1) Cadastrar bolsa valida O-"
$bolsaValida = Invoke-RestMethod -Method Post -Uri "$url/estoque/bolsas" `
-ContentType "application/json" `
-Body '{"tipoSanguineo":"O-","validade":"2026-12-20"}'
$bolsaValida

Write-Host "2) Criar requisicao com a bolsa valida"
$reqValida = Invoke-RestMethod -Method Post -Uri "$url/requisicoes" `
-ContentType "application/json" `
-Body (@{ hospitalId = "hosp-recife-1"; bolsasPedidas = @($bolsaValida.id) } | ConvertTo-Json)
$reqValida

Write-Host "3) Atender requisicao (reserva bolsa e emite guia)"
$atendimentoOk = Invoke-RestMethod -Method Post -Uri "$url/requisicoes/$($reqValida.id)/atender"
$atendimentoOk

Write-Host "4) Conferir guias emitidas e estatisticas"
Invoke-RestMethod -Method Get -Uri "$url/expedicao/guias"
Invoke-RestMethod -Method Get -Uri "$url/estatisticas/sequencial?tamanho=100"

Write-Host "5) Cadastrar bolsa vencida e testar recusa"
$bolsaVencida = Invoke-RestMethod -Method Post -Uri "$url/estoque/bolsas" `
  -ContentType "application/json" `
  -Body '{"tipoSanguineo":"O-","validade":"2026-01-01"}'
$bolsaVencida

$reqRecusada = Invoke-RestMethod -Method Post -Uri "$url/requisicoes" `
  -ContentType "application/json" `
  -Body (@{ hospitalId = "hosp-recife-1"; bolsasPedidas = @($bolsaVencida.id) } | ConvertTo-Json)

try {
  Invoke-RestMethod -Method Post -Uri "$url/requisicoes/$($reqRecusada.id)/atender"
} catch {
  Write-Host "Recusa esperada (HTTP 422):"
  $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
  $reader.BaseStream.Position = 0
  $reader.DiscardBufferedData()
  $reader.ReadToEnd() | ConvertFrom-Json
}