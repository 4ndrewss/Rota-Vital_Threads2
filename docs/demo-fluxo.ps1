$base = "http://localhost:8081"
$json = "application/json"

function Mostrar($texto, $obj) {
	Write-Host ""
	Write-Host $texto -ForegroundColor Cyan
	Write-Host ($obj | ConvertTo-Json -Depth 5)
}

$b1 = Invoke-RestMethod -Method Post -Uri "$base/estoque/bolsas" -ContentType $json -Body '{"tipoSanguineo":"O+","validade":"2030-12-31"}'
Mostrar "1) Bolsa valida O+ cadastrada" $b1

$r1 = Invoke-RestMethod -Method Post -Uri "$base/requisicoes" -ContentType $json -Body '{"hospitalId":"HOSP-01","tipoSanguineo":"O+","quantidade":1}'
Mostrar "2) Requisicao criada (esperado: PENDENTE)" $r1

$a1 = Invoke-RestMethod -Method Post -Uri "$base/requisicoes/$($r1.id)/atender"
Mostrar "3) Atender (esperado: ATENDIDA)" $a1

$g = Invoke-RestMethod -Uri "$base/guias"
Mostrar "4) Guias emitidas (esperado: ao menos uma)" $g

$b2 = Invoke-RestMethod -Method Post -Uri "$base/estoque/bolsas" -ContentType $json -Body '{"tipoSanguineo":"A+","validade":"2020-01-01"}'
Mostrar "5) Bolsa VENCIDA A+ cadastrada" $b2

$r2 = Invoke-RestMethod -Method Post -Uri "$base/requisicoes" -ContentType $json -Body '{"hospitalId":"HOSP-01","tipoSanguineo":"A+","quantidade":1}'
Mostrar "6) Requisicao criada (esperado: PENDENTE)" $r2

$a2 = Invoke-RestMethod -Method Post -Uri "$base/requisicoes/$($r2.id)/atender"
Mostrar "7) Atender (esperado: continua PENDENTE, bolsa vencida recusada)" $a2

$e = Invoke-RestMethod -Uri "$base/estatisticas/sequencial?tamanho=1000"
Mostrar "8) Estatistica (calculada sobre dados gerados)" @{ tempoGastoMs = $e.tempoGastoMs; totalHospitais = $e.totalHospitais }