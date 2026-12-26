#!/bin/sh
# 移行用タスク。引数に init（DB の利用者を用意する）と migrate（表と権限を移行する）を渡す。
set -eu
exec java -Dlogback.configurationFile=logback-migration.xml -cp "/app/app.jar:/app/migration-lib/*" \
  com.example.productionmanagement.migration.MigrationTask "$@"
