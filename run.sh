#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

liberar_x11() {
    if command -v xhost >/dev/null 2>&1; then
        xhost +local:docker >/dev/null
        echo "[run.sh] X11 liberado para containers locais (xhost +local:docker)."
    else
        echo "[run.sh] aviso: xhost não encontrado — a UI Swing pode não abrir."
    fi
}

case "${1:-all}" in
    all)
        echo "[run.sh] subindo banco + pgAdmin..."
        docker compose up -d db pgadmin
        liberar_x11
        echo "[run.sh] iniciando UI (build se necessário)..."
        docker compose --profile app up --build app
        ;;
    app)
        liberar_x11
        docker compose --profile app up --build app
        ;;
    stop)
        echo "[run.sh] encerrando containers (dados preservados)..."
        docker compose --profile app down
        ;;
    clean)
        echo "[run.sh] encerrando e removendo volume do banco..."
        docker compose --profile app down -v
        ;;
    *)
        echo "Uso: $0 [all|app|stop|clean]" >&2
        exit 1
        ;;
esac
