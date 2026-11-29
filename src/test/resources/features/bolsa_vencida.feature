# language: pt
Funcionalidade: Reserva de bolsas de sangue

  Cenário: Bolsa vencida não pode ser reservada
    Dado que hoje é "2026-11-28"
    E existe uma bolsa de sangue "O-" com validade ontem
    Quando eu tentar reservar 1 bolsa "O-"
    Então a reserva é recusada com o motivo "Bolsa vencida"
    E a bolsa continua sem reserva