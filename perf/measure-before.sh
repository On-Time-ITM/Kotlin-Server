#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8081}"
DB_CONT="${DB_CONT:-ontime-perf-mysql}"
DB_PASS="${DB_PASS:-ontime}"
OUT_DIR="/Users/saeyeonn/Desktop/Project/ontime/perf/results"
mkdir -p "$OUT_DIR"
TS="$(date +%Y%m%d-%H%M%S)"
OUT="$OUT_DIR/measure-before-$TS.md"

seed_user_if_needed() {
  if ! docker exec "$DB_CONT" mysql -N -uroot -p"$DB_PASS" -D ontime -e "SELECT 1 FROM users WHERE phone_number='010-7000-0001' LIMIT 1;" 2>/dev/null | rg -q '1'; then
    curl --max-time 3 -s -X POST "$BASE_URL/api/v1/auth/signup" -H 'Content-Type: application/json' -d '{"phoneNumber":"010-7000-0001","password":"Abcd1234!","name":"host1"}' >/dev/null || true
  fi
}

measure_single() {
  local name="$1"
  local method="$2"
  local url="$3"
  local body="${4:-}"
  local tmp_h="$OUT_DIR/$name-$TS.h"
  local tmp_b="$OUT_DIR/$name-$TS.b"

  if [ -n "$body" ]; then
    code_size=$(curl --max-time 5 -s -o "$tmp_b" -D "$tmp_h" -w "%{http_code} %{size_download}" -X "$method" "$url" -H 'Content-Type: application/json' -d "$body")
  else
    code_size=$(curl --max-time 5 -s -o "$tmp_b" -D "$tmp_h" -w "%{http_code} %{size_download}" -X "$method" "$url")
  fi

  code=$(echo "$code_size" | awk '{print $1}')
  size=$(echo "$code_size" | awk '{print $2}')
  ctype=$(rg -i '^content-type:' "$tmp_h" | awk -F': ' '{print $2}' | tr -d '\r' || true)
  clen=$(rg -i '^content-length:' "$tmp_h" | awk -F': ' '{print $2}' | tr -d '\r' || true)

  echo "- $name: status=$code, size_download=$size, content_type=${ctype:-N/A}, content_length=${clen:-N/A}" >> "$OUT"
}

status_distribution() {
  local name="$1"
  local method="$2"
  local url="$3"
  local body="${4:-}"
  local n="${5:-50}"

  echo "- $name ($n requests):" >> "$OUT"
  for i in $(seq 1 "$n"); do
    if [ -n "$body" ]; then
      curl --max-time 3 -s -o /dev/null -w "%{http_code}\n" -X "$method" "$url" -H 'Content-Type: application/json' -d "$body"
    else
      curl --max-time 3 -s -o /dev/null -w "%{http_code}\n" -X "$method" "$url"
    fi
  done | sort | uniq -c | awk '{printf("  - status %s: %s\n", $2, $1)}' >> "$OUT"
}

seed_user_if_needed

invalid_name=""
rand4="$(awk 'BEGIN{srand(); printf "%04d", int(rand()*10000)}')"
valid_phone="010-8$(date +%H%M)-$rand4"
invalid_phone="010-1-$rand4"

before_invalid_count=$(docker exec "$DB_CONT" mysql -N -uroot -p"$DB_PASS" -D ontime -e "SELECT COUNT(*) FROM users WHERE phone_number='${invalid_phone}';" 2>/dev/null)

cat <<HDR > "$OUT"
# Measure Before ($TS)

## Commands
- script: /Users/saeyeonn/Desktop/Project/ontime/perf/measure-before.sh
- base_url: $BASE_URL
- db_container: $DB_CONT

## Single Request Checks
HDR

measure_single "signup_valid" "POST" "$BASE_URL/api/v1/auth/signup" "{\"phoneNumber\":\"$valid_phone\",\"password\":\"Abcd1234!\",\"name\":\"ok1\"}"
measure_single "signup_invalid_phone" "POST" "$BASE_URL/api/v1/auth/signup" "{\"phoneNumber\":\"$invalid_phone\",\"password\":\"Abcd1234!\",\"name\":\"ok1\"}"
measure_single "signup_missing_name" "POST" "$BASE_URL/api/v1/auth/signup" "{\"phoneNumber\":\"010-9000-0001\",\"password\":\"Abcd1234!\",\"name\":\"$invalid_name\"}"
measure_single "login_seed_user" "POST" "$BASE_URL/api/v1/auth/login" "{\"phoneNumber\":\"010-7000-0001\",\"password\":\"Abcd1234!\"}"
measure_single "meeting_list_missing_user" "GET" "$BASE_URL/api/v1/meeting/list/00000000-0000-0000-0000-000000000001"

after_invalid_count=$(docker exec "$DB_CONT" mysql -N -uroot -p"$DB_PASS" -D ontime -e "SELECT COUNT(*) FROM users WHERE phone_number='${invalid_phone}';" 2>/dev/null)

cat <<DBSEC >> "$OUT"

## Data Validation Effect (DB)
- invalid phone persisted count before: $before_invalid_count
- invalid phone persisted count after : $after_invalid_count
- delta persisted invalid phone rows: $((after_invalid_count-before_invalid_count))

## Status Distribution
DBSEC

status_distribution "meeting_list_missing_user_distribution" "GET" "$BASE_URL/api/v1/meeting/list/00000000-0000-0000-0000-000000000001" "" 20
status_distribution "signup_invalid_phone_distribution" "POST" "$BASE_URL/api/v1/auth/signup" "{\"phoneNumber\":\"$invalid_phone\",\"password\":\"Abcd1234!\",\"name\":\"ok1\"}" 20

validation_dep_count=$( { rg -n "spring-boot-starter-validation" /Users/saeyeonn/Desktop/Project/ontime/build.gradle.kts || true; } | wc -l | tr -d ' ')

cat <<CODESEC >> "$OUT"

## Code-Level Evidence
- spring-boot validation dependency references in build file: $validation_dep_count

CODESEC

echo "$OUT"
