#!/bin/bash
# Uruchamia całe środowisko wspólnego ręcznego odbioru etapów beta (B0, B1, kolejne) jednym poleceniem:
#   ./scripts/odbior-beta.sh
# PostgreSQL i Mailpit, osobna baza travel_buddy_beta_manual, backend 8100, frontend 3170, seed, ściągacz 3196.
# Ctrl+C zatrzymuje backend, frontend i ściągacz. Baza, zdjęcia, postęp, uwagi i kontenery zostają.
# Frontend buduje się tylko wtedy, gdy zmienił się jego kod.
# Zmienne BETA_* i MAILPIT_* służą do próby technicznej na innej bazie i portach. Autor ich nie potrzebuje.
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT=$PWD
TOOLS=$ROOT/../odbior-narzedzia/testerBeta
DATA=${BETA_DATA:-$TOOLS}
LOGS=$DATA/logs
DB=${BETA_DB:-travel_buddy_beta_manual}
PHOTOS=${BETA_PHOTOS:-$ROOT/backend/.travel-buddy-photos-beta}
BACKEND=${BETA_BACKEND_PORT:-8100} FRONTEND=${BETA_FRONTEND_PORT:-3170} TESTER=${BETA_TESTER_PORT:-3196}
MAILPIT=${MAILPIT_URL:-http://localhost:8025} SMTP=${MAILPIT_SMTP_PORT:-1025}
NAME="Wspólna Droga"
export SEED_PASSWORD='OdbiorBeta-Haslo-Testowe!'

say() { printf '\n== %s\n' "$*"; }
fail() { printf '\nBŁĄD: %s\n' "$*" >&2; exit 1; }
pids=()
# Zatrzymuje wyłącznie procesy uruchomione przez ten skrypt, razem z potomnymi, i czeka, aż zwolnią porty.
tree() { local child; for child in $(pgrep -P "$1" 2>/dev/null || true); do tree "$child"; done; echo "$1"; }
cleanup() {
  trap - EXIT; trap '' INT TERM
  local p all='' i alive
  for p in ${pids[@]+"${pids[@]}"}; do all="$all $(tree "$p")"; done
  [ -n "$all" ] || return 0
  kill $all 2>/dev/null || true
  for ((i = 0; i < 40; i++)); do
    alive=''; for p in $all; do if kill -0 "$p" 2>/dev/null; then alive="$alive $p"; fi; done
    [ -n "$alive" ] || return 0
    sleep 0.5
  done
  kill -9 $alive 2>/dev/null || true
}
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
mkdir -p "$LOGS" "$PHOTOS"

say "PostgreSQL i Mailpit"
docker compose up -d --wait postgres mailpit
exists=$(docker compose exec -T postgres sh -c "psql -U \"\$POSTGRES_USER\" -d postgres -Atc \"SELECT 1 FROM pg_database WHERE datname='$DB'\"" </dev/null)
if [ "$exists" = 1 ]; then echo "Baza $DB już istnieje, zachowuję jej dane."
else docker compose exec -T postgres sh -c "createdb -U \"\$POSTGRES_USER\" $DB" </dev/null; echo "Utworzono bazę $DB."; fi

build_needed() {
  [ -f frontend/.output/server/index.mjs ] || return 0
  [ -n "$(find frontend/app frontend/i18n frontend/server frontend/shared frontend/public frontend/nuxt.config.ts frontend/package-lock.json \
    -type f -newer frontend/.output/server/index.mjs 2>/dev/null | head -1)" ]
}
if build_needed; then say "Buduję frontend (1–2 min), log: $LOGS/build.log"; (cd frontend && npm run build) >"$LOGS/build.log" 2>&1 || { tail -20 "$LOGS/build.log" >&2; fail "build frontendu"; }
else say "Frontend jest aktualny, pomijam budowanie"; fi

say "Backend $BACKEND i frontend $FRONTEND"
# Wymóg potwierdzenia e-maila jest w dev domyślnie wyłączony. Obie flagi funkcji są jawnie wyłączone, jak na start bety.
APP_NAME="$NAME" ./scripts/backend.sh quarkus:dev -Dquarkus.http.port=$BACKEND -Ddebug=false \
  -Dauth.frontend-url=http://localhost:$FRONTEND -Dauth.google.enabled=false \
  -Dauth.email-verification.required=true -Dapp.features.phone-verification=false \
  -Dauth.rate.register-ip=40 -Dauth.rate.login-ip=60 \
  -Dphotos.directory="$PHOTOS" -Dquarkus.mailer.port=$SMTP \
  -Dquarkus.datasource.jdbc.url=jdbc:postgresql://127.0.0.1:5433/$DB </dev/null >"$LOGS/backend.log" 2>&1 &
backend=$!; pids+=("$backend")
wait_for "http://127.0.0.1:$BACKEND/api/v1/trips" 240 "$backend" "$LOGS/backend.log"
PORT=$FRONTEND HOST=127.0.0.1 NUXT_BACKEND_URL=http://127.0.0.1:$BACKEND NUXT_PUBLIC_SITE_URL=http://localhost:$FRONTEND NUXT_PUBLIC_APP_NAME="$NAME" \
  NUXT_PUBLIC_FEATURES_PHONE_VERIFICATION=false NUXT_PUBLIC_FEATURES_COMPARE_ONLY_PREFERENCES=false \
  node frontend/.output/server/index.mjs </dev/null >"$LOGS/frontend.log" 2>&1 &
frontend=$!; pids+=("$frontend")
wait_for "http://localhost:$FRONTEND/api/v1/trips" 60 "$frontend" "$LOGS/frontend.log"

say "Konta i wyprawy"
SEED_BASE_URL=http://localhost:$FRONTEND SEED_MAILPIT_URL=$MAILPIT SEED_IDS_FILE="$DATA/ids.json" node scripts/seed-beta.mjs

say "Ściągacz"
TESTER_PORT=$TESTER TESTER_DATA="$DATA" node "$TOOLS/server.mjs" </dev/null >"$LOGS/tester.log" 2>&1 &
tester=$!; pids+=("$tester")
wait_for "http://localhost:$TESTER/" 15 "$tester" "$LOGS/tester.log"

cat <<INFO

GOTOWE. Zostaw ten terminal otwarty.
  Ściągacz:  http://localhost:$TESTER   (zacznij tutaj)
  Aplikacja: http://localhost:$FRONTEND
  Mailpit:   $MAILPIT
  Uwagi:     $DATA/uwagi-beta.md
Ctrl+C zatrzymuje środowisko. Ponowny start tym samym poleceniem zachowuje dane i postęp.
INFO
wait
