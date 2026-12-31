# 実行用のイメージ。テストは CI と手元の check で行い、ここでは bootJar だけを作る。
#   runtime: 本番の成果物（bootJar）だけ。H2 と起動時の Flyway を含まない（ADR-009）
#   demo:    runtime に H2 と Flyway を足す。Heroku のデモ環境を demo プロファイルで動かす（ADR-011）

FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
# 依存の解決を先に行い、ソースだけの変更ではキャッシュを使う
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN ./gradlew --no-daemon dependencies --configuration productionRuntimeClasspath > /dev/null
COPY config config
COPY src src
# 起動を速くし、demo でクラスパスに足せるように、app.jar と lib/ に展開する
RUN ./gradlew --no-daemon bootJar copyDemoLibs \
    && cp build/libs/*.jar app.jar \
    && java -Djarmode=tools -jar app.jar extract --destination extracted

FROM eclipse-temurin:25-jre AS runtime
WORKDIR /app
RUN useradd --system --uid 10001 --no-create-home app
COPY --from=build /workspace/extracted/ ./
USER app
# Heroku は待ち受けのポートを PORT で渡す。JVM の設定は JAVA_TOOL_OPTIONS で環境ごとに渡す。
ENV EXTRA_CLASSPATH=""
EXPOSE 8080
CMD ["sh", "-c", "exec java -Dserver.port=${PORT:-8080} -cp \"/app/app.jar${EXTRA_CLASSPATH}\" com.example.accounting.AccountingApplication"]

# 本番とステージングのスキーマ変更は、アプリケーションと分けた一度きりのタスクで行う（インフラ設計 IA10）。
# 接続先は FLYWAY_URL、FLYWAY_USER（所有者）、FLYWAY_PASSWORD で渡す。
FROM flyway/flyway:12.11.0 AS migration
COPY src/main/resources/db /flyway/db
ENTRYPOINT ["flyway", \
    "-locations=filesystem:/flyway/db/migration,filesystem:/flyway/db/vendor/postgresql,filesystem:/flyway/db/callback/postgresql", \
    "-placeholders.appUser=accounting_app"]
CMD ["migrate"]

FROM runtime AS demo
COPY --from=build /workspace/build/demo-lib/ /app/demo-lib/
ENV EXTRA_CLASSPATH=":/app/demo-lib/*"
