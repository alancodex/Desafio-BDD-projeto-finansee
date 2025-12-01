# language: pt
Funcionalidade: Registro de Receita

  Como um usuário do Finansee
  Eu quero registrar uma nova receita
  Para manter meu controle financeiro atualizado

  Cenário: Registro de Receita com Sucesso
    Dado que o usuário "teste@email.com" está autenticado
    E que o usuário tem um saldo inicial de 500.00
    Quando o usuário registra uma nova receita com os seguintes dados:
      | valor | descricao | data | categoria |
      | 150.00 | Salário - Adiantamento | 2025-11-30 | Salário |
    Então a receita deve ser registrada com sucesso
    E o novo saldo do usuário deve ser 650.00
    E o sistema deve retornar o status HTTP 201 (Created)

  Cenário: Tentativa de Registro com Valor Negativo
    Dado que o usuário "teste@email.com" está autenticado
    Quando o usuário tenta registrar uma nova receita com valor negativo:
      | valor | descricao | data | categoria |
      | -100.00 | Reembolso | 2025-11-30 | Outros |
    Então o sistema deve retornar o status HTTP 400 (Bad Request)
    E o sistema deve exibir uma mensagem de erro de validação

  Cenário: Tentativa de Registro sem Autenticação
    Dado que o usuário não está autenticado
    Quando o usuário tenta registrar uma nova receita
    Então o sistema deve retornar o status HTTP 403 (Forbidden)
