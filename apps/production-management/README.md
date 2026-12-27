# C 社 生産管理システム

受注、生産計画、製造実績、検査、在庫、出荷、進捗と指標を扱う Web アプリケーションです（Java 25、Spring Boot、PostgreSQL）。

## 用意するもの

- JDK 25
- Docker（手元の DB とテストに使います）

## 画面を動かす

このディレクトリで実行し、`http://localhost:8080/` を開きます。

```powershell
./gradlew bootTestRun
```

使い捨ての DB を使うので、終了するとデータは消えます。ログインの画面には、管理者（`admin`）の値が入力してあります。

## テスト

```powershell
./gradlew check
```

E2E は、最初の 1 回だけ `./gradlew installBrowsers` でブラウザを取得してから、`./gradlew e2eTest` を実行します。画面の応答時間は、`./gradlew performanceTest` で 5 年分のデータ量を入れて測ります。ほかのコマンドは、[開発戦略のコマンド表](../../docs/development/development_strategy.md#コマンド)にあります。

## 関連する文書

- [開発の文書](../../docs/development/index.md)
- [Heroku デモ環境セットアップ手順書](../../docs/operation/heroku_demo_setup.md)
- [AWS 本番環境セットアップ手順書](../../docs/operation/aws_production_setup.md)
