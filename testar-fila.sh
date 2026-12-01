#!/usr/bin/env bash

set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
RUN_SUFFIX="$(printf '%03d' "$(( $$ % 1000 ))")"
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

usage() {
    cat <<'HELP'
Uso:
  ./testar-fila.sh                         Executa o teste completo
  ./testar-fila.sh ajuda                  Mostra esta ajuda

Comandos individuais:
  adicionar_especialidade '<JSON>' [HTTP]
  adicionar_paciente '<JSON>' [HTTP]
  adicionar_ficha '<JSON>' [HTTP]
  consultar_fila <id_especialidade> [HTTP]
  chamar_proxima <id_especialidade> [HTTP]
  concluir_ficha <id_ficha> [HTTP]
  cancelar_ficha <id_ficha> '<JSON>' [HTTP]

Exemplos:
  ./testar-fila.sh adicionar_especialidade '{"nome":"clinica Geral"}'
  ./testar-fila.sh adicionar_paciente '{"nome":"Maria Costa","cpf":"52998224725","dataNasc":"2000-12-01","telefone":"11987654321"}'
  ./testar-fila.sh adicionar_ficha '{"pacienteId":1,"especialidadeId":1,"prioridade":"ATENDIMENTO_GERAL"}'
  ./testar-fila.sh consultar_fila 1
  ./testar-fila.sh chamar_proxima 1
  ./testar-fila.sh chamar_proxima 1 409
  ./testar-fila.sh concluir_ficha 3
  ./testar-fila.sh cancelar_ficha 3 '{"justificar":"Paciente desistiu"}'

O último argumento HTTP é opcional. Se omitido, o script espera o status normal
de sucesso do comando. Use, por exemplo, 409 para testar um conflito esperado.
O servidor deve estar rodando. A URL padrão é http://localhost:8080; altere-a
definindo BASE_URL antes de chamar o script.
HELP
}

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
    local received_color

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
    printf '  HTTP esperado: %b%s%b\n' "$COLOR_YELLOW" "$expected_code" "$COLOR_RESET"

    if [[ "$HTTP_CODE" == "$expected_code" ]]; then
        received_color="$COLOR_GREEN"
    else
        received_color="$COLOR_RED"
    fi
    printf '  HTTP recebido: %b%s%b\n' "$received_color" "$HTTP_CODE" "$COLOR_RESET"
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

require_arguments() {
    local command_name="$1"
    local minimum="$2"
    local maximum="$3"
    shift 3

    if [[ "$#" -lt "$minimum" || "$#" -gt "$maximum" ]]; then
        printf '%b[ERRO]%b Argumentos inválidos para "%s".\n\n' \
            "$COLOR_RED" "$COLOR_RESET" "$command_name" >&2
        usage >&2
        exit 2
    fi
}

print_summary() {
    printf '\n%b========================================%b\n' "$COLOR_CYAN" "$COLOR_RESET"
    printf '%bRESUMO%b\n' "$COLOR_BOLD" "$COLOR_RESET"
    printf 'Requisições: %d\nVerificações aprovadas: %d\n' "$TEST_COUNT" "$PASS_COUNT"
    printf '%b[SUCESSO]%b Operação concluída.\n' "$COLOR_GREEN" "$COLOR_RESET"
}

run_full_suite() {
    local specialty_name="clinica Geral $RUN_SUFFIX"
    local cpf="52998224$RUN_SUFFIX"
    local specialty_id
    local patient_id
    local general_ticket_id
    local preferred_ticket_id
    local called_ticket_id
    local called_priority
    local called_status
    local general_called_id
    local first_priority
    local empty_queue_size

    request "Adicionar especialidade" POST "/especialidades" 201 \
        "{\"nome\":\"$specialty_name\"}"
    specialty_id="$(json_field id "$HTTP_BODY")"
    if [[ -z "$specialty_id" ]]; then
        printf '%b[FAIL]%b Resposta da especialidade sem id.\n' "$COLOR_RED" "$COLOR_RESET" >&2
        exit 1
    fi

    request "Adicionar paciente" POST "/pacientes" 201 \
        "{\"nome\":\"Maria Costa\",\"cpf\":\"$cpf\",\"dataNasc\":\"2000-12-01\",\"telefone\":\"11987654321\"}"
    patient_id="$(json_field id "$HTTP_BODY")"
    if [[ -z "$patient_id" ]]; then
        printf '%b[FAIL]%b Resposta do paciente sem id.\n' "$COLOR_RED" "$COLOR_RESET" >&2
        exit 1
    fi

    request "Adicionar ficha geral" POST "/fichas" 201 \
        "{\"pacienteId\":$patient_id,\"especialidadeId\":$specialty_id,\"prioridade\":\"ATENDIMENTO_GERAL\"}"
    general_ticket_id="$(json_field id "$HTTP_BODY")"

    request "Adicionar ficha preferencial" POST "/fichas" 201 \
        "{\"pacienteId\":$patient_id,\"especialidadeId\":$specialty_id,\"prioridade\":\"ATENDIMENTO_PREFERENCIAL\"}"
    preferred_ticket_id="$(json_field id "$HTTP_BODY")"

    request "Consultar fila e conferir prioridade" GET \
        "/fichas/fila/$specialty_id" 200
    first_priority="$(python3 -c \
        'import json, sys; data = json.load(sys.stdin); print(data[0]["prioridade"] if data else "")' \
        <<< "$HTTP_BODY")"
    check_value "Ficha preferencial aparece primeiro" \
        "$first_priority" "ATENDIMENTO_PREFERENCIAL"

    request "Recusar conclusão de ficha aguardando" PATCH \
        "/fichas/$general_ticket_id/concluir" 409

    request "Chamar próxima ficha" POST \
        "/fichas/chamar-proxima/$specialty_id" 200
    called_ticket_id="$(json_field id "$HTTP_BODY")"
    called_priority="$(json_field prioridade "$HTTP_BODY")"
    called_status="$(json_field status "$HTTP_BODY")"
    check_value "Ficha preferencial correta chamada" \
        "$called_ticket_id" "$preferred_ticket_id"
    check_value "Prioridade chamada" "$called_priority" "ATENDIMENTO_PREFERENCIAL"
    check_value "Status após chamada" "$called_status" "CHAMADA"

    request "Recusar segunda chamada enquanto há ficha ativa" POST \
        "/fichas/chamar-proxima/$specialty_id" 409

    request "Concluir ficha chamada" PATCH \
        "/fichas/$called_ticket_id/concluir" 200
    check_value "Status após conclusão" \
        "$(json_field status "$HTTP_BODY")" "CONCLUIDA"

    request "Chamar ficha geral" POST \
        "/fichas/chamar-proxima/$specialty_id" 200
    general_called_id="$(json_field id "$HTTP_BODY")"
    check_value "Ficha geral correta chamada" "$general_called_id" "$general_ticket_id"
    check_value "Prioridade da próxima ficha" \
        "$(json_field prioridade "$HTTP_BODY")" "ATENDIMENTO_GERAL"

    request "Cancelar ficha chamada" PATCH \
        "/fichas/$general_called_id/cancelar" 200 \
        '{"justificar":"Paciente desistiu"}'
    check_value "Status após cancelamento" \
        "$(json_field status "$HTTP_BODY")" "CANCELADA"

    request "Consultar fila vazia" GET "/fichas/fila/$specialty_id" 200
    empty_queue_size="$(python3 -c \
        'import json, sys; print(len(json.load(sys.stdin)))' <<< "$HTTP_BODY")"
    check_value "Quantidade de fichas aguardando" "$empty_queue_size" "0"

    request "Recusar chamada com fila vazia" POST \
        "/fichas/chamar-proxima/$specialty_id" 404
}

COMMAND="${1:-testar_tudo}"
if [[ "$#" -gt 0 ]]; then
    shift
fi

case "$COMMAND" in
    testar_tudo|suite)
        require_arguments "$COMMAND" 0 0 "$@"
        run_full_suite
        ;;
    ajuda|help|-h|--help)
        usage
        exit 0
        ;;
    adicionar_especialidade)
        require_arguments "$COMMAND" 1 2 "$@"
        request "Adicionar especialidade" POST "/especialidades" "${2:-201}" "$1"
        ;;
    adicionar_paciente)
        require_arguments "$COMMAND" 1 2 "$@"
        request "Adicionar paciente" POST "/pacientes" "${2:-201}" "$1"
        ;;
    adicionar_ficha|adicionar_a_fila)
        require_arguments "$COMMAND" 1 2 "$@"
        request "Adicionar ficha à fila" POST "/fichas" "${2:-201}" "$1"
        ;;
    consultar_fila)
        require_arguments "$COMMAND" 1 2 "$@"
        request "Consultar fila" GET "/fichas/fila/$1" "${2:-200}"
        ;;
    chamar_proxima)
        require_arguments "$COMMAND" 1 2 "$@"
        request "Chamar próxima ficha" POST "/fichas/chamar-proxima/$1" "${2:-200}"
        ;;
    concluir_ficha)
        require_arguments "$COMMAND" 1 2 "$@"
        request "Concluir ficha" PATCH "/fichas/$1/concluir" "${2:-200}"
        ;;
    cancelar_ficha)
        require_arguments "$COMMAND" 2 3 "$@"
        request "Cancelar ficha" PATCH "/fichas/$1/cancelar" "${3:-200}" "$2"
        ;;
    *)
        printf '%b[ERRO]%b Comando desconhecido: %s\n\n' \
            "$COLOR_RED" "$COLOR_RESET" "$COMMAND" >&2
        usage >&2
        exit 2
        ;;
esac

print_summary
