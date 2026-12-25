# デモ環境（Heroku）のイメージ（ADR-009）。テストは CI と手元の check で行い、ここでは作るだけにする。
# 本番のイメージは 19-2 で、このファイルに段を足して作る。

FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
# 依存の解決を先に行い、ソースだけの変更ではキャッシュを使う。
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN ./gradlew --no-daemon dependencies --configuration productionRuntimeClasspath > /dev/null
COPY config config
COPY src src
RUN ./gradlew --no-daemon bootJar copyDemoLibs \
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
