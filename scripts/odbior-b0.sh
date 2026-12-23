#!/bin/bash
# Uruchamia całe środowisko ręcznego odbioru etapu B0 jednym poleceniem:
#   ./scripts/odbior-b0.sh
# PostgreSQL i Mailpit, osobna baza travel_buddy_b0_manual_1223, backend 8100, frontend 3170, seed, ściągacz 3196.
# Ctrl+C zatrzymuje backend, frontend i ściągacz. Baza, zdjęcia i kontenery zostają, więc ponowny start zachowuje postęp.
# SKIP_BUILD=1 pomija budowanie frontendu (tylko gdy kod frontendu nie zmienił się od ostatniego uruchomienia).
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT=$PWD
TOOLS=$ROOT/../odbior-narzedzia/testerB0
LOGS=$TOOLS/logs
DB=travel_buddy_b0_manual_1223
BACKEND=8100 FRONTEND=3170 TESTER=3196
NAME="Wspólna Droga"
export SEED_PASSWORD='OdbiorB0-Haslo-Testowe!'

say() { printf '\n== %s\n' "$*"; }
fail() { printf '\nBŁĄD: %s\n' "$*" >&2; exit 1; }
pids=()
# Zatrzymuje wyłącznie procesy uruchomione przez ten skrypt, razem z potomnymi.
killtree() { local child; for child in $(pgrep -P "$1" 2>/dev/null || true); do killtree "$child"; done; kill "$1" 2>/dev/null || true; }
cleanup() { trap - EXIT INT TERM; local p; for p in ${pids[@]+"${pids[@]}"}; do killtree "$p"; done; }
trap cleanup EXIT
trap 'echo; echo "Zatrzymuję backend, frontend i ściągacz."; exit 0' INT TERM
# wait_for <adres> <sekundy> <pid> <plik logu>
wait_for() {
  local i
  for ((i = 0; i < $2; i++)); do
    curl -fs -o /dev/null "$1" && return 0
    kill -0 "$3" 2>/dev/null || { tail -20 "$4" >&2; fail "proces zakończył się przed startem, log: $4"; }
    sleep 1
  done
  tail -20 "$4" >&2; fail "$1 nie odpowiada po $2 s, log: $4"
}

[ -f .env ] || fail "brak .env (cp .env.example .env)"
[ -f "$TOOLS/server.mjs" ] || fail "brak ściągacza w $TOOLS"
[ -d frontend/node_modules ] || fail "brak frontend/node_modules (cd frontend && npm ci)"
docker info >/dev/null 2>&1 || fail "Docker nie działa. Uruchom Docker Desktop i spróbuj ponownie."
for port in $BACKEND $FRONTEND $TESTER; do
  if lsof -nP -iTCP:"$port" -sTCP:LISTEN >/dev/null 2>&1; then fail "port $port jest zajęty (lsof -nP -iTCP:$port -sTCP:LISTEN)"; fi
done
mkdir -p "$LOGS"

say "PostgreSQL i Mailpit"
docker compose up -d --wait postgres mailpit
exists=$(docker compose exec -T postgres sh -c "psql -U \"\$POSTGRES_USER\" -d postgres -Atc \"SELECT 1 FROM pg_database WHERE datname='$DB'\"" </dev/null)
if [ "$exists" = 1 ]; then echo "Baza $DB już istnieje, zachowuję jej dane."
else docker compose exec -T postgres sh -c "createdb -U \"\$POSTGRES_USER\" $DB" </dev/null; echo "Utworzono bazę $DB."; fi

if [ "${SKIP_BUILD:-0}" = 1 ] && [ -f frontend/.output/server/index.mjs ]; then say "Pomijam budowanie frontendu"
else say "Buduję frontend (1–2 min), log: $LOGS/build.log"; (cd frontend && npm run build) >"$LOGS/build.log" 2>&1 || { tail -20 "$LOGS/build.log" >&2; fail "build frontendu"; }; fi

say "Backend $BACKEND i frontend $FRONTEND"
# Wymóg potwierdzenia e-maila jest w dev domyślnie wyłączony. Obie flagi funkcji są jawnie wyłączone, jak na start bety.
APP_NAME="$NAME" ./scripts/backend.sh quarkus:dev -Dquarkus.http.port=$BACKEND -Ddebug=false \
  -Dauth.frontend-url=http://localhost:$FRONTEND -Dauth.google.enabled=false \
  -Dauth.email-verification.required=true -Dapp.features.phone-verification=false \
  -Dauth.rate.register-ip=40 -Dauth.rate.login-ip=60 \
  -Dphotos.directory="$ROOT/backend/.travel-buddy-photos-b0" \
  -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/$DB </dev/null >"$LOGS/backend.log" 2>&1 &
backend=$!; pids+=("$backend")
wait_for "http://127.0.0.1:$BACKEND/api/v1/trips" 240 "$backend" "$LOGS/backend.log"
PORT=$FRONTEND NUXT_BACKEND_URL=http://127.0.0.1:$BACKEND NUXT_PUBLIC_SITE_URL=http://localhost:$FRONTEND NUXT_PUBLIC_APP_NAME="$NAME" \
  NUXT_PUBLIC_FEATURES_PHONE_VERIFICATION=false NUXT_PUBLIC_FEATURES_COMPARE_ONLY_PREFERENCES=false \
  node frontend/.output/server/index.mjs </dev/null >"$LOGS/frontend.log" 2>&1 &
frontend=$!; pids+=("$frontend")
wait_for "http://localhost:$FRONTEND/api/v1/trips" 60 "$frontend" "$LOGS/frontend.log"

say "Konta i wyprawy"
SEED_BASE_URL=http://localhost:$FRONTEND SEED_MAILPIT_URL=http://localhost:8025 SEED_IDS_FILE="$TOOLS/ids.json" node scripts/seed-stageb0.mjs

say "Ściągacz"
node "$TOOLS/server.mjs" </dev/null >"$LOGS/tester.log" 2>&1 &
tester=$!; pids+=("$tester")
wait_for "http://localhost:$TESTER/" 15 "$tester" "$LOGS/tester.log"

cat <<INFO

GOTOWE. Zostaw ten terminal otwarty.
  Ściągacz:  http://localhost:$TESTER   (zacznij tutaj)
  Aplikacja: http://localhost:$FRONTEND
  Mailpit:   http://localhost:8025
  Uwagi:     $TOOLS/uwagi-b0.md
Ctrl+C zatrzymuje środowisko. Ponowny start: SKIP_BUILD=1 ./scripts/odbior-b0.sh
INFO
wait
