# 段は 2 つ。app は本番とステージング、demo はデモ環境（Heroku、ADR-009）。
# テストは CI と手元の check で行い、ここでは作るだけにする。

FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
# 依存の解決を先に行い、ソースだけの変更ではキャッシュを使う。
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN ./gradlew --no-daemon dependencies --configuration productionRuntimeClasspath > /dev/null
COPY config config
COPY src src
RUN ./gradlew --no-daemon bootJar copyDemoLibs copyMigrationLibs \
    && cp build/libs/*.jar app.jar \
    && java -Djarmode=tools -jar app.jar extract --destination extracted

FROM postgres:18 AS demo
COPY --from=eclipse-temurin:25-jre /opt/java/openjdk /opt/java/openjdk
ENV JAVA_HOME=/opt/java/openjdk PATH="/opt/java/openjdk/bin:${PATH}" LANG=C.UTF-8
# コンテナの中だけで使う DB。Heroku は任意の利用者で動かすので、誰でも書ける場所に置く。再起動で初期状態に戻る。
ENV PGDATA=/tmp/pgdata POSTGRES_DB=prodmgmt POSTGRES_USER=prodmgmt_owner POSTGRES_PASSWORD=prodmgmt_owner
ENV SPRING_PROFILES_ACTIVE=demo
COPY src/test/resources/db-local/ /docker-entrypoint-initdb.d/
WORKDIR /app
COPY --from=build /workspace/extracted/ ./
COPY --from=build /workspace/build/demo-lib/ demo-lib/
COPY --chmod=755 demo/start.sh /app/start.sh
USER postgres
EXPOSE 8080
ENTRYPOINT []
CMD ["/app/start.sh"]

# 本番とステージング。通常はアプリケーションを起動し、移行のときだけ命令を /app/migrate.sh に替える（インフラ設計 10.4）。
FROM eclipse-temurin:25-jre AS app
ENV LANG=C.UTF-8
WORKDIR /app
COPY --from=build /workspace/extracted/ ./
COPY --from=build /workspace/build/migration-lib/ migration-lib/
COPY --chmod=755 container/migrate.sh ./
# 書けるのは /tmp だけ。ECS で一時領域を重ねても、誰でも書ける権限を保つために VOLUME にする。
VOLUME ["/tmp"]
# root で動かさない。ファイルは書き換えられない。
USER 10001:10001
EXPOSE 8080
CMD ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
