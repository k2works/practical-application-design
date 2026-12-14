---
type: Plan
title: "Bolt 1-1 ステップ計画 - ビルドとアーキテクチャテストの骨組み"
description: "Phase 0 の最初の Bolt。Gradle・Java 25・Spring Boot の骨組み、ArchUnit、品質ツールを用意し、ドメイン層の依存違反でビルドが失敗する状態にする手順。"
tags: [plan, bolt]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-14T00:00:00Z }
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画"
  - id: architecture-backend
    resource: /design/architecture_backend.md
    title: "バックエンドアーキテクチャ"
  - id: test-strategy
    resource: /design/test_strategy.md
    title: "テスト戦略"
  - id: tech-stack
    resource: /design/tech_stack.md
    title: "技術スタック選定"
---

# Bolt 1-1 ステップ計画 - ビルドとアーキテクチャテストの骨組み

## ゴール

`./gradlew check` が Java 25 で成功し、ドメイン層の依存違反を入れると失敗する。

| 項目 | 内容 |
| :--- | :--- |
| 時期 | 2027 年 1 月（Phase 0） |
| 時間 | 半日以内 |
| ゲート | 密（ステップごとに人が確認する） |
| 承認が必要な操作 | ディレクトリの追加、ライブラリとビルドプラグインの追加 |

## 範囲

| 含める | 含めない（担当の Bolt） |
| :--- | :--- |
| Gradle の構成、起動クラス、パッケージの骨組み | DB、Flyway、Testcontainers（1-2） |
| ArchUnit、Checkstyle、PMD、SpotBugs、JaCoCo、PIT の組み込み | GitHub Actions、Cucumber、Playwright（1-3） |
| コマンドの記録 | 画面、認証、業務のコード（IT1） |

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. 版と配置の確定 ※承認
  - [x] 1.1 Gradle、Spring Boot 4.1 以降、各ツールについて、Java 25 に対応する版を公式の情報で確認する
  - [x] 1.2 版の一覧を示し、追加するライブラリとプラグインの承認を得る
- [x] 2. ビルドの骨組み ※新規ディレクトリ
  - [x] 2.1 `apps/sales-management/` に Gradle（Kotlin DSL）のビルド定義と Wrapper を作る
  - [x] 2.2 Java のツールチェーンを 25、文字コードを UTF-8 にし、版は `gradle/libs.versions.toml` にまとめる
  - [x] 2.3 起動クラスを作り、コンテキストが起動するテストを書いて失敗を確認し、成功させる
  - [x] 2.4 `.gitignore` に `.gradle/` を足す
- [x] 3. アーキテクチャテスト（Red → Green）
  - [x] 3.1 違反する見本（テスト専用のパッケージ）を作り、「ドメインは他の層とフレームワークを参照しない」を検出するテストを書く
  - [x] 3.2 層の依存の向き（プレゼンテーション → アプリケーション → ドメイン）
  - [x] 3.3 モジュール間の参照と循環
  - [x] 3.4 命名と禁止事項（`XxxUtil`、リポジトリの `save`・`select`）
  - [x] 3.5 本体のパッケージに適用して成功させる
- [x] 4. 品質ツール
  - [x] 4.1 日本語のクラス名とメソッド名を含む見本で、Checkstyle・PMD・SpotBugs が誤検知しないことを確認する
  - [x] 4.2 JaCoCo のレポートを出す。カバレッジの下限は、ドメインのコードができる IT1 で有効にする
  - [x] 4.3 PIT はドメインのパッケージだけを対象にした別のタスクにする（`check` に含めない）
- [x] 5. 完了の確認と記録 ※承認
  - [x] 5.1 ドメインに Spring の参照を一時的に入れ、`./gradlew check` が失敗することを確認して戻す
  - [x] 5.2 [開発戦略](development_strategy.md)にビルドと品質チェックのコマンドを追記する
  - [x] 5.3 結果（使った版、通らなかったツール）を本書に記録し、設計と違う点は `docs/design/` を直す

- [x] 6. 設計ドキュメントの生成（追加。[開発戦略](development_strategy.md)）
  - [x] 6.1 JIG 2026.11.1 を組み込み、ドメインの認識範囲を構成に合わせる
  - [x] 6.2 SchemaSpy 7.0.2 を使い捨ての DB（PostgreSQL 18、Flyway 12.11.0）で実行する `schemaSpy` タスクを作る
  - [x] 6.3 一時的なドメインの型と日本語名の表で生成を確かめ、表が無いと失敗することを確かめる

コミットは、ステップ 2・3・4・5・6 の単位で分けます。

## 版の一覧（ステップ 1、2026-12-14 確認）

| 対象 | 版 | 確認元・備考 |
| :--- | :--- | :--- |
| Java | 25（手元は 25.0.2） | — |
| Gradle（Wrapper） | 9.9.4 | services.gradle.org の最新版 |
| Spring Boot（Gradle プラグインと BOM） | 4.2.0 | OSS サポートは 2027-12-31 まで（4.1 は 2027-07-31） |
| JUnit Jupiter | 6.1.3 | Spring Boot の BOM に従う。設計書の「JUnit 5」と異なる |
| AssertJ | 3.27.7 | 同上 |
| ArchUnit（`archunit-junit5`） | 1.5.1 | Maven Central |
| Checkstyle | 14.5.0 | Maven Central |
| PMD | 7.30.0 | Maven Central |
| SpotBugs（本体／Gradle プラグイン） | 4.10.5／6.5.15 | Maven Central、Gradle Plugin Portal |
| JaCoCo | 0.8.16 | Maven Central |
| PIT（本体／JUnit プラグイン／Gradle プラグイン） | 1.30.2／1.2.3／1.19.0 | JUnit プラグインが JUnit 6 で動くかは、ステップ 4.3 で確かめる |

この Bolt で追加する依存は、`spring-boot-starter`、`spring-boot-starter-test`、ArchUnit です。Web などの starter は、使う Bolt で足します。

Bolt 1-2 で使う `mybatis-spring-boot-starter` は 4.1.0 が最新で、Spring Boot 4.1.0 を基準にしています。4.2.0 で問題があれば、4.1.3 に下げます。

Wrapper は、公式の Gradle 9.9.4 をスクラッチの場所に取得し、チェックサムを確かめてから生成します。手元の Gradle は変更しません。

## 結果（2026-12-14 実施）

版の一覧のとおりの版で、すべてのツールが Java 25.0.2 で動きました。外したツールはありません。

| 確認 | 結果 |
| :--- | :--- |
| `clean check` | 成功 |
| ドメインから Spring を参照 | アーキテクチャテストが失敗し、ビルドが止まる |
| Checkstyle、PMD、SpotBugs | 違反を含む一時的なクラスを検出した |
| PIT と JaCoCo | 一時的なドメインのクラスで、変異 2 件をすべて検出（JUnit 6.1.3 で動作） |

**決めたこと**

- 本体に適用する規則は、対象のクラスが無くても成功させます（`allowEmptyShould`）。規則が効くことは、違反の見本（`architecture/sample/`）で確かめます。本体のクラスは、決めたコンテキストと層に置くことを検査し、名前の違いで規則から外れないようにします。
- ドメインは、Java 標準、ドメイン、共有カーネルだけを参照します。
- SpotBugs の命名の検査は、日本語の名前を誤検知するため除外します。
- テストコードの PMD は、ArchUnit の書き方と合わない 2 つの規則を外します。

**後の Bolt に残すもの**

| 内容 | 担当 |
| :--- | :--- |
| 他のコンテキストのドメインを直接つかまない検査（公開するインターフェースの決め方が先） | Bolt 4-1 |
| テーブルの所有と、追記のみの表への更新文の検査 | Bolt 1-2 |
| カバレッジの下限の有効化 | IT1 |
| PMD の補助クラスパスの警告（`jrt-fs.jar`）の解消 | Bolt 1-3 |

## 完了の判定

- [x] `./gradlew check` が成功する
- [x] ドメイン層の依存違反を入れると `./gradlew check` が失敗する
- [x] ビルドと品質チェックが Java 25 で動く（TSK-04 のうち、この Bolt の分）

## 骨組み

```text
apps/sales-management/
  settings.gradle.kts、build.gradle.kts、gradle/
  src/main/java/com/example/salesmanagement/
    SalesManagementApplication.java
    shared/        共有カーネル
    product/       商品
    customer/      顧客
    retail/        店頭販売
    proposal/      提案・案内
    sales/         売上
    security/      利用者・監査
      （各パッケージは domain、application、presentation、datasource）
  src/test/java/com/example/salesmanagement/
    architecture/  アーキテクチャテストと違反の見本
```

空のパッケージは、`package-info.java` だけを置きます。ArchUnit は対象が空だと失敗するため、規則が対象を持たない間の扱いは 3.5 で決めて記録します。

## AI の仮定

| # | 仮定 | 違う場合の影響 |
| :--- | :--- | :--- |
| 1 | アプリケーションは `apps/sales-management/` に置く（`apps/` は現在空） | CI、Dockerfile のパス |
| 2 | 基底パッケージは `com.example.salesmanagement`。正式な組織ドメインがあれば置き換える | 全ファイル。作る前に決める |
| 3 | パッケージ名は英語、クラス名とメソッド名は日本語の業務用語（ドメインモデル） | 命名規則の設定 |
| 4 | モジュールは 1 つの Gradle プロジェクトにし、境界は ArchUnit で守る | ビルド定義の分割 |
| 5 | 画面の依存（Thymeleaf、Security）は、使う Bolt で足す | 依存の追加時期 |

## リスク

| リスク | 対策 |
| :--- | :--- |
| 手元の Gradle は 8.11.1 で、Java 25 上の実行に対応していない | Wrapper は Gradle 9.1 以降にする。生成の方法（Gradle の更新か、公式の配布物）はステップ 1 で決める |
| 静的解析が Java 25 に未対応 | 対応していないツールは外して記録し、対応後に足す。ArchUnit の失敗は先送りしない |
| 半日で終わらない | ステップ 4 を `1-1-1` として分ける |

手元の JDK は OpenJDK 25.0.2、Docker は 29.10.1 であることを確認しています。
