#!/usr/bin/env bash
set -euo pipefail

BASE_URL="http://localhost:8080"

assert_status() {
  local nome="$1"
  local esperado="$2"
  local obtido="$3"
  local corpo="$4"
  if [ "$obtido" -ne "$esperado" ]; then
    echo "FALHA [$nome]: esperado HTTP $esperado, obtido HTTP $obtido | Corpo: $corpo"
    exit 1
  fi
  echo "OK [$nome]: HTTP $obtido | Corpo: $corpo"
}

assert_contains() {
  local nome="$1"
  local trecho="$2"
  local corpo="$3"
  if [[ "$corpo" != *"$trecho"* ]]; then
    echo "FALHA [$nome]: corpo nao contem '$trecho' | Corpo: $corpo"
    exit 1
  fi
}

echo "=== Iniciando Testes de API REST contra $BASE_URL ==="

# 1. Cadastrar Produto (POST /loja/produto)
RESP=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/loja/produto" \
  -H "Content-Type: application/json" \
  -d '{"codigo": 123, "preco": 59.90}')
BODY=$(echo "$RESP" | sed '$d')
CODE=$(echo "$RESP" | tail -n1)
assert_status "POST /loja/produto (criar 123)" 201 "$CODE" "$BODY"
assert_contains "POST /loja/produto (criar 123)" '"estoque":0' "$BODY"

# Cadastrar segundo produto (456)
RESP=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/loja/produto" \
  -H "Content-Type: application/json" \
  -d '{"codigo": 456, "preco": 69.90}')
BODY=$(echo "$RESP" | sed '$d')
CODE=$(echo "$RESP" | tail -n1)
assert_status "POST /loja/produto (criar 456)" 201 "$CODE" "$BODY"

# 2. Consultar Estoque (GET /loja/produto/{codigo}/estoque)
RESP=$(curl -s -w "\n%{http_code}" "$BASE_URL/loja/produto/123/estoque")
BODY=$(echo "$RESP" | sed '$d')
CODE=$(echo "$RESP" | tail -n1)
assert_status "GET /loja/produto/123/estoque" 200 "$CODE" "$BODY"
assert_contains "GET /loja/produto/123/estoque" '"estoque":0' "$BODY"

# 3. Entrada de Estoque (PUT /loja/produto/{codigo}/entrada)
RESP=$(curl -s -w "\n%{http_code}" -X PUT "$BASE_URL/loja/produto/123/entrada" \
  -H "Content-Type: application/json" \
  -d '{"quantidade": 15}')
BODY=$(echo "$RESP" | sed '$d')
CODE=$(echo "$RESP" | tail -n1)
assert_status "PUT /loja/produto/123/entrada" 200 "$CODE" "$BODY"
assert_contains "PUT /loja/produto/123/entrada" '"estoque":15' "$BODY"

RESP=$(curl -s -w "\n%{http_code}" -X PUT "$BASE_URL/loja/produto/456/entrada" \
  -H "Content-Type: application/json" \
  -d '{"quantidade": 8}')
BODY=$(echo "$RESP" | sed '$d')
CODE=$(echo "$RESP" | tail -n1)
assert_status "PUT /loja/produto/456/entrada" 200 "$CODE" "$BODY"

# 4. Saida de Estoque (PUT /loja/produto/{codigo}/saida)
RESP=$(curl -s -w "\n%{http_code}" -X PUT "$BASE_URL/loja/produto/123/saida" \
  -H "Content-Type: application/json" \
  -d '{"quantidade": 5}')
BODY=$(echo "$RESP" | sed '$d')
CODE=$(echo "$RESP" | tail -n1)
assert_status "PUT /loja/produto/123/saida" 200 "$CODE" "$BODY"
assert_contains "PUT /loja/produto/123/saida" '"estoque":10' "$BODY"

# Saida com estoque insuficiente deve retornar 409 Conflict
RESP=$(curl -s -w "\n%{http_code}" -X PUT "$BASE_URL/loja/produto/123/saida" \
  -H "Content-Type: application/json" \
  -d '{"quantidade": 50}')
BODY=$(echo "$RESP" | sed '$d')
CODE=$(echo "$RESP" | tail -n1)
assert_status "PUT /loja/produto/123/saida (insuficiente)" 409 "$CODE" "$BODY"
assert_contains "PUT /loja/produto/123/saida (insuficiente)" 'Estoque insuficiente para o produto 123' "$BODY"

# 5. Venda (POST /loja/venda)
RESP=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/loja/venda" \
  -H "Content-Type: application/json" \
  -d '{"itens": [{"codigo": 123, "quantidade": 2}, {"codigo": 456, "quantidade": 1}]}')
BODY=$(echo "$RESP" | sed '$d')
CODE=$(echo "$RESP" | tail -n1)
assert_status "POST /loja/venda" 201 "$CODE" "$BODY"
assert_contains "POST /loja/venda" '"total":189.70' "$BODY"

# 6. Hotfix: Venda com mesmo produto repetido excedendo estoque (produto 123 esta com estoque 8)
RESP=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/loja/venda" \
  -H "Content-Type: application/json" \
  -d '{"itens": [{"codigo": 123, "quantidade": 5}, {"codigo": 123, "quantidade": 5}]}')
BODY=$(echo "$RESP" | sed '$d')
CODE=$(echo "$RESP" | tail -n1)
assert_status "POST /loja/venda (produto repetido excedendo estoque)" 409 "$CODE" "$BODY"
assert_contains "POST /loja/venda (produto repetido excedendo estoque)" 'Estoque insuficiente para o produto 123' "$BODY"

# Confirma que o estoque do produto 123 nao foi alterado (continua 8)
RESP=$(curl -s -w "\n%{http_code}" "$BASE_URL/loja/produto/123/estoque")
BODY=$(echo "$RESP" | sed '$d')
CODE=$(echo "$RESP" | tail -n1)
assert_status "GET /loja/produto/123/estoque (apos rejeicao hotfix)" 200 "$CODE" "$BODY"
assert_contains "GET /loja/produto/123/estoque (apos rejeicao hotfix)" '"estoque":8' "$BODY"

# 7. Nova funcionalidade (v1.1): Cadastro com estoque inicial opcional
RESP=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/loja/produto" \
  -H "Content-Type: application/json" \
  -d '{"codigo": 700, "preco": 59.90, "tipo": "NORMAL", "estoque": 20}')
BODY=$(echo "$RESP" | sed '$d')
CODE=$(echo "$RESP" | tail -n1)
assert_status "POST /loja/produto (com estoque inicial 20)" 201 "$CODE" "$BODY"
assert_contains "POST /loja/produto (com estoque inicial 20)" '"estoque":20' "$BODY"

# Estoque inicial negativo deve retornar 400 Bad Request
RESP=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/loja/produto" \
  -H "Content-Type: application/json" \
  -d '{"codigo": 701, "preco": 59.90, "tipo": "NORMAL", "estoque": -5}')
BODY=$(echo "$RESP" | sed '$d')
CODE=$(echo "$RESP" | tail -n1)
assert_status "POST /loja/produto (estoque inicial negativo)" 400 "$CODE" "$BODY"

echo "=== Todos os testes de API REST passaram com sucesso! ==="