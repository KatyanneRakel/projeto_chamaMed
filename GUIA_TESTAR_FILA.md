# Testar a fila pela linha de comando

O script `testar-fila.sh` chama a API, mostra as respostas formatadas e marca
cada etapa como `PASS` ou `FAIL`. Os resultados usam cores quando o terminal
suporta.

## Preparar a aplicação

No primeiro terminal, na raiz do projeto:

```bash
mvn spring-boot:run
```

Deixe a aplicação rodando. Abra outro terminal na mesma pasta. O script usa
`http://localhost:8080` por padrão. O banco é em memória e os dados somem quando
a aplicação é encerrada.

## Executar o fluxo completo

```bash
./testar-fila.sh
```

O teste cria uma especialidade, um paciente e fichas; depois verifica ordem de
prioridade, chamada, conclusão, cancelamento e fila vazia.

## Executar uma operação individual

Passe o comando desejado e os dados necessários. Os JSONs devem ficar entre
aspas simples.

### Criar especialidade

```bash
./testar-fila.sh adicionar_especialidade '{"nome":"Clínica Geral"}'
```

### Criar paciente

```bash
./testar-fila.sh adicionar_paciente '{"nome":"Maria Costa","cpf":"52998224725","dataNasc":"2000-12-01","telefone":"11987654321"}'
```

O CPF precisa ser único no banco atual. A data deve estar no formato
`AAAA-MM-DD`.

### Adicionar ficha à fila

Use os IDs de paciente e especialidade exibidos pelas respostas anteriores.
A prioridade aceita `ATENDIMENTO_GERAL` ou `ATENDIMENTO_PREFERENCIAL`.

```bash
./testar-fila.sh adicionar_ficha '{"pacienteId":1,"especialidadeId":1,"prioridade":"ATENDIMENTO_GERAL"}'
```

### Consultar a fila

```bash
./testar-fila.sh consultar_fila 1
```

O número é o ID da especialidade. A resposta lista as fichas aguardando.

### Chamar a próxima ficha

```bash
./testar-fila.sh chamar_proxima 1
```

Uma chamada bem-sucedida retorna a ficha com status `CHAMADA`. Se já houver uma
chamada ativa nessa especialidade, a API responde `409`.

### Concluir uma ficha

```bash
./testar-fila.sh concluir_ficha 3
```

O número é o ID da ficha. Somente uma ficha chamada pode ser concluída.

### Cancelar uma ficha

```bash
./testar-fila.sh cancelar_ficha 3 '{"justificar":"Paciente desistiu"}'
```

O número é o ID da ficha. O cancelamento aceita fichas aguardando ou chamadas.

## Conferir respostas de erro

O último argumento opcional define o status HTTP esperado. Isso permite testar
um erro previsto como resultado correto:

```bash
./testar-fila.sh chamar_proxima 1 409
./testar-fila.sh concluir_ficha 3 409
./testar-fila.sh chamar_proxima 1 404
```

Use `409` para conflito, por exemplo ao tentar concluir uma ficha aguardando
ou chamar outra enquanto já há uma ativa. Use `404` para chamar uma fila vazia.

## Usar outra URL

Se a aplicação estiver em outra porta, informe `BASE_URL`:

```bash
BASE_URL=http://localhost:8081 ./testar-fila.sh
BASE_URL=http://localhost:8081 ./testar-fila.sh consultar_fila 1
```

Para ver todos os comandos:

```bash
./testar-fila.sh ajuda
```
