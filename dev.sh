#!/usr/bin/env bash
set -euo pipefail

cd -- "$(dirname -- "${BASH_SOURCE[0]}")"

usage() {
    cat <<EOF
Usage: $0 [db] [api] [frontend]

  $0                         Start PostgreSQL, the API, and Astro
  $0 db api                  Start only PostgreSQL and the API
  $0 frontend                Start or reuse Astro
  DATABASE_URL= $0 api        Start the scoring API without PostgreSQL

Dashboard: http://localhost:4321/dashboard/
API:       http://localhost:8080/api/v1/users

Export HTTP_ADDR or DATABASE_URL to override the API defaults.
Set PUBLIC_API_BASE_URL in frontend/.env or export it for Astro.
Database-backed endpoints require the current schema in your PostgreSQL database.
Ctrl-C stops the API and frontend started here. Stop PostgreSQL with docker compose stop db.
EOF
}

if (( $# == 0 )); then
    set -- db api frontend
fi

start_db=false
start_api=false
start_frontend=false
for service in "$@"; do
    case "$service" in
        db) start_db=true ;;
        api) start_api=true ;;
        frontend) start_frontend=true ;;
        -h|--help) usage; exit 0 ;;
        *) usage >&2; exit 2 ;;
    esac
done

pids=()
build_dir=
cleanup() {
    if (( ${#pids[@]} )); then
        kill "${pids[@]}" 2>/dev/null || true
        wait "${pids[@]}" 2>/dev/null || true
    fi
    if [[ -n "$build_dir" ]]; then
        rm -f -- "$build_dir/api"
        rmdir -- "$build_dir"
    fi
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

if $start_frontend; then
    if [[ ! -x frontend/node_modules/.bin/astro ]]; then
        npm --prefix frontend ci
    fi
    # Disable Astro's agent-triggered detach so the launcher owns its child process.
    export ASTRO_DEV_BACKGROUND=1
    frontend_status=$(cd frontend && node node_modules/.bin/astro dev status)
    if [[ "$frontend_status" == *'Dev server running at '* ]]; then
        printf '%s\n' "$frontend_status"
        start_frontend=false
    fi
fi

if $start_api; then
    build_dir=$(mktemp -d)
    (cd backend && go build -o "$build_dir/api" ./cmd/api)
fi

if $start_db; then
    docker compose up -d db
    ready=false
    for (( attempt = 0; attempt < 30; attempt++ )); do
        if docker compose exec -T db pg_isready -q -h 127.0.0.1 -U postgres -d postgres; then
            ready=true
            break
        fi
        sleep 1
    done
    if ! $ready; then
        printf 'PostgreSQL did not become ready. Check docker compose logs db.\n' >&2
        exit 1
    fi
fi

if $start_api; then
    export HTTP_ADDR="${HTTP_ADDR:-:8080}"
    export DATABASE_URL="${DATABASE_URL-postgres://postgres:password@127.0.0.1:5432/postgres?sslmode=disable}"
    (cd backend && exec "$build_dir/api") &
    pids+=("$!")
    printf 'Starting the API on %s\n' "$HTTP_ADDR"
fi

if $start_frontend; then
    (cd frontend && exec node node_modules/.bin/astro dev --port 4321) &
    pids+=("$!")
fi

if (( ${#pids[@]} )); then
    wait -n "${pids[@]}"
fi
