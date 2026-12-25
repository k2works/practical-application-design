#!/bin/sh
# デモ環境の起動。使い捨ての PostgreSQL を同じコンテナで動かし、使えるようになってからアプリケーションを起動する。
set -eu

docker-entrypoint.sh postgres \
  -c listen_addresses=127.0.0.1 -c shared_buffers=32MB -c max_connections=20 &

# 初期化の間は TCP で待ち受けないので、TCP でつながれば準備ができている。
tries=0
until pg_isready -q -h 127.0.0.1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"; do
  tries=$((tries + 1))
  if [ "$tries" -gt 40 ]; then
    echo "PostgreSQL が起動しません" >&2
    exit 1
  fi
  sleep 1
done

exec java -Dserver.port="${PORT:-8080}" -cp "/app/app.jar:/app/demo-lib/*" \
  com.example.productionmanagement.ProductionManagementApplication
