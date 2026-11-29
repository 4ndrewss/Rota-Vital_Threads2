# language: pt
Funcionalidade: Reserva de bolsas no Estoque

Cenário: Recusar reserva de bolsa O- com validade vencida
Dado que a data de referência é "2026-11-27"
E existe uma bolsa de tipo "O-" com validade "2026-11-26"
Quando tento reservar a bolsa para a requisição "req-vencida"
Então a reserva deve ser recusada com motivo "Bolsa vencida"
E a bolsa deve continuar sem reserva