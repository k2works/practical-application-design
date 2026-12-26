#!/bin/sh
# 本番のイメージを、使い捨ての DB で通しに確かめる。CI と手元で使う（Docker が必要）。
# 利用者の用意、移行、アプリケーションの起動の順に、同じイメージで行う。値はすべて、この確認の間だけのもの。
set -eu

image="${1:?イメージの名前を渡してください}"
name="prodmgmt-verify-$$"
trap 'docker rm -f "$name-app" "$name-db" >/dev/null 2>&1 || true; docker network rm "$name" >/dev/null 2>&1 || true' EXIT

docker network create "$name" >/dev/null
docker run -d --name "$name-db" --network "$name" -e POSTGRES_PASSWORD=verify -e POSTGRES_DB=prodmgmt postgres:18 >/dev/null
tries=0
until docker exec "$name-db" pg_isready -q -h 127.0.0.1 -U postgres -d prodmgmt; do
  tries=$((tries + 1))
  [ "$tries" -le 60 ] || { echo "DB が起動しません" >&2; exit 1; }
  sleep 1
done
url="jdbc:postgresql://$name-db:5432/prodmgmt"

echo "== 移行用タスク"
docker run --rm --network "$name" \
  -e PRODMGMT_DB_URL="$url" -e PRODMGMT_DB_MASTER_USER=postgres -e PRODMGMT_DB_MASTER_PASSWORD=verify \
  -e PRODMGMT_DB_OWNER_USER=prodmgmt_owner -e PRODMGMT_DB_OWNER_PASSWORD=verify-owner \
  -e PRODMGMT_DB_USER=prodmgmt_app -e PRODMGMT_DB_PASSWORD=verify-app \
  "$image" /app/migrate.sh init migrate

echo "== アプリケーション（ファイルへの書き込みは /tmp だけ）"
docker run -d --name "$name-app" --network "$name" --read-only --tmpfs /tmp --memory 2g \
  -e PRODMGMT_DB_URL="$url" -e PRODMGMT_DB_USER=prodmgmt_app -e PRODMGMT_DB_PASSWORD=verify-app \
  "$image" >/dev/null
tries=0
until docker run --rm --network "$name" postgres:18 bash -c \
  "exec 3<>/dev/tcp/$name-app/8080 && printf 'GET /actuator/health HTTP/1.0\\r\\nHost: app\\r\\n\\r\\n' >&3 && grep -q '\"UP\"' <&3" 2>/dev/null; do
  tries=$((tries + 1))
  [ "$tries" -le 60 ] || { docker logs "$name-app" >&2; echo "アプリケーションが起動しません" >&2; exit 1; }
  sleep 1
done
echo "== 成功"
