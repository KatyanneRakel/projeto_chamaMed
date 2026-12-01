#!/usr/bin/env bash

set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
RUN_ID="$(date +%s)$$"
HTTP_CODE=""
HTTP_BODY=""
TEST_COUNT=0
PASS_COUNT=0

if [[ -t 1 && -z "${NO_COLOR:-}" ]]; then
    COLOR_CYAN=$'\033[1;36m'
    COLOR_GREEN=$'\033[1;32m'
    COLOR_RED=$'\033[1;31m'
    COLOR_YELLOW=$'\033[1;33m'
    COLOR_BOLD=$'\033[1m'
    COLOR_RESET=$'\033[0m'
else
    COLOR_CYAN=""
    COLOR_GREEN=""
    COLOR_RED=""
    COLOR_YELLOW=""
    COLOR_BOLD=""
    COLOR_RESET=""
fi

print_body() {
    if [[ -z "$HTTP_BODY" ]]; then
        printf '    (sem corpo)\n'
    elif pretty_body="$(python3 -m json.tool <<< "$HTTP_BODY" 2>/dev/null)"; then
        while IFS= read -r line; do
            printf '    %s\n' "$line"
        done <<< "$pretty_body"
    else
        printf '    %s\n' "$HTTP_BODY"
    fi
}

request() {
    local label="$1"
    local method="$2"
    local path="$3"
    local expected_code="$4"
    local data="${5:-}"
    local response

    if [[ -n "$data" ]]; then
        if ! response=$(curl -sS -X "$method" "$BASE_URL$path" \
            -H 'Content-Type: application/json' \
            -d "$data" \
            -w $'\n%{http_code}'); then
            printf '%b[FAIL]%b Não foi possível acessar %s\n' \
                "$COLOR_RED" "$COLOR_RESET" "$BASE_URL" >&2
            exit 1
        fi
    else
        if ! response=$(curl -sS -X "$method" "$BASE_URL$path" \
            -w $'\n%{http_code}'); then
            printf '%b[FAIL]%b Não foi possível acessar %s\n' \
                "$COLOR_RED" "$COLOR_RESET" "$BASE_URL" >&2
            exit 1
        fi
    fi

    HTTP_CODE="${response##*$'\n'}"
    HTTP_BODY="${response%$'\n'*}"

    TEST_COUNT=$((TEST_COUNT + 1))
    printf '\n%b----------------------------------------%b\n' "$COLOR_CYAN" "$COLOR_RESET"
    printf '%bTESTE %02d%b - %s\n' \
        "$COLOR_BOLD$COLOR_CYAN" "$TEST_COUNT" "$COLOR_RESET" "$label"
    printf '  Método: %s\n  Rota:   %s\n' "$method" "$path"
    printf '  HTTP esperado: %s\n  HTTP recebido: %s\n' "$expected_code" "$HTTP_CODE"
    printf '  Resposta:\n'
    print_body

    if [[ "$HTTP_CODE" != "$expected_code" ]]; then
        printf '  %b[FAIL]%b Esperado HTTP %s, recebido HTTP %s\n' \
            "$COLOR_RED" "$COLOR_RESET" "$expected_code" "$HTTP_CODE" >&2
        exit 1
    fi
    PASS_COUNT=$((PASS_COUNT + 1))
    printf '  %b[PASS]%b %s\n' "$COLOR_GREEN" "$COLOR_RESET" "$label"
}

json_field() {
    python3 -c \
        'import json, sys; print(json.load(sys.stdin).get(sys.argv[1], ""))' \
        "$1" <<< "$2"
}

check_value() {
    local label="$1"
    local actual="$2"
    local expected="$3"

    if [[ "$actual" != "$expected" ]]; then
        printf '  %b[FAIL]%b %s - esperado "%s", recebido "%s"\n' \
            "$COLOR_RED" "$COLOR_RESET" "$label" "$expected" "$actual" >&2
        exit 1
    fi
    PASS_COUNT=$((PASS_COUNT + 1))
    printf '  %b[PASS]%b %s: %s\n' \
        "$COLOR_GREEN" "$COLOR_RESET" "$label" "$expected"
}

SPECIALTY_NAME="Teste fila $RUN_ID"
CPF="999$RUN_ID"

request "Criar especialidade" POST "/especialidades" 201 \
    "{\"nome\":\"$SPECIALTY_NAME\"}"
SPECIALTY_ID="$(json_field id "$HTTP_BODY")"
if [[ -z "$SPECIALTY_ID" ]]; then
    echo "FAIL: a resposta da especialidade não contém id" >&2
    exit 1
fi

request "Criar paciente" POST "/pacientes" 201 \
    "{\"nome\":\"Paciente Teste\",\"cpf\":\"$CPF\",\"dataNasc\":\"1990-01-01\",\"telefone\":\"11999999999\"}"
PATIENT_ID="$(json_field id "$HTTP_BODY")"
if [[ -z "$PATIENT_ID" ]]; then
    echo "FAIL: a resposta do paciente não contém id" >&2
    exit 1
fi

request "Emitir ficha geral" POST "/fichas" 201 \
    "{\"pacienteId\":$PATIENT_ID,\"especialidadeId\":$SPECIALTY_ID,\"prioridade\":\"ATENDIMENTO_GERAL\"}"
GENERAL_TICKET_ID="$(json_field id "$HTTP_BODY")"

request "Emitir ficha preferencial" POST "/fichas" 201 \
    "{\"pacienteId\":$PATIENT_ID,\"especialidadeId\":$SPECIALTY_ID,\"prioridade\":\"ATENDIMENTO_PREFERENCIAL\"}"
PREFERRED_TICKET_ID="$(json_field id "$HTTP_BODY")"

request "Consultar fila e conferir prioridade" GET \
    "/fichas/fila/$SPECIALTY_ID" 200
FIRST_PRIORITY="$(python3 -c \
    'import json, sys; data = json.load(sys.stdin); print(data[0]["prioridade"] if data else "")' \
    <<< "$HTTP_BODY")"
check_value "Ficha preferencial aparece primeiro" "$FIRST_PRIORITY" "ATENDIMENTO_PREFERENCIAL"

request "Recusar conclusão de ficha aguardando" PATCH \
    "/fichas/$GENERAL_TICKET_ID/concluir" 409

request "Chamar próxima ficha" POST \
    "/fichas/chamar-proxima/$SPECIALTY_ID" 200
CALLED_TICKET_ID="$(json_field id "$HTTP_BODY")"
CALLED_PRIORITY="$(json_field prioridade "$HTTP_BODY")"
CALLED_STATUS="$(json_field status "$HTTP_BODY")"
check_value "A ficha preferencial correta foi chamada" "$CALLED_TICKET_ID" "$PREFERRED_TICKET_ID"
check_value "A ficha chamada é a preferencial" "$CALLED_PRIORITY" "ATENDIMENTO_PREFERENCIAL"
check_value "Status após chamada" "$CALLED_STATUS" "CHAMADA"

request "Recusar segunda chamada enquanto há ficha ativa" POST \
    "/fichas/chamar-proxima/$SPECIALTY_ID" 409

request "Concluir ficha chamada" PATCH \
    "/fichas/$CALLED_TICKET_ID/concluir" 200
check_value "Status após conclusão" "$(json_field status "$HTTP_BODY")" "CONCLUIDA"

request "Chamar a ficha geral" POST \
    "/fichas/chamar-proxima/$SPECIALTY_ID" 200
GENERAL_CALLED_ID="$(json_field id "$HTTP_BODY")"
check_value "A ficha geral correta foi chamada" "$GENERAL_CALLED_ID" "$GENERAL_TICKET_ID"
check_value "A próxima ficha é a geral" \
    "$(json_field prioridade "$HTTP_BODY")" "ATENDIMENTO_GERAL"

request "Cancelar ficha chamada" PATCH \
    "/fichas/$GENERAL_CALLED_ID/cancelar" 200 \
    '{"justificar":"Cancelamento de teste automático"}'
check_value "Status após cancelamento" "$(json_field status "$HTTP_BODY")" "CANCELADA"

request "Consultar fila vazia" GET "/fichas/fila/$SPECIALTY_ID" 200
EMPTY_QUEUE_SIZE="$(python3 -c 'import json, sys; print(len(json.load(sys.stdin)))' <<< "$HTTP_BODY")"
check_value "Quantidade de fichas aguardando" "$EMPTY_QUEUE_SIZE" "0"

request "Recusar chamada com fila vazia" POST \
    "/fichas/chamar-proxima/$SPECIALTY_ID" 404

printf '\n%b========================================%b\n' "$COLOR_CYAN" "$COLOR_RESET"
printf '%bRESUMO%b\n' "$COLOR_BOLD" "$COLOR_RESET"
printf 'Testes HTTP: %d\nVerificações aprovadas: %d\n' "$TEST_COUNT" "$PASS_COUNT"
printf '%b[SUCESSO]%b Todos os testes da fila passaram.\n' \
    "$COLOR_GREEN" "$COLOR_RESET"
