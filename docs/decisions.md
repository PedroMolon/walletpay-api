## Decisões de Modelagem:

### BigDecimal:
Representa números decimais com precisão arbitrária, evitando os erros de arredondamento comuns nos tipos primitivos float e double.

### UUID:
Para gerar identificadores únicos, garantindo que cada registro tenha um identificador exclusivo.

### Transação Imutável
Se um valor foi lançado errado, você não faz UPDATE nem DELETE. Você cria uma nova transação que c ompensa a errada (um estorno). Assim o histórico fica auditável e o saldo sempre pode ser reconstruído a partir das transações.
