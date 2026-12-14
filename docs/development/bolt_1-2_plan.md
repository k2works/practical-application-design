---
type: Plan
title: "Bolt 1-2 ステップ計画 - DB の利用者の分離と追記のみの保護"
description: "Phase 0 の Bolt 1-2。Testcontainers と Flyway を組み込み、移行用とアプリケーション用の DB 利用者を分けて、追記のみの表の更新が拒否される状態にする手順。"
tags: [plan, bolt]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-14T00:00:00Z }
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画"
  - id: data-model
    resource: /design/data-model.md
    title: "データモデル設計"
  - id: architecture-infrastructure
    resource: /design/architecture_infrastructure.md
    title: "インフラストラクチャアーキテクチャ"
  - id: test-strategy
    resource: /design/test_strategy.md
    title: "テスト戦略"
---

# Bolt 1-2 ステップ計画 - DB の利用者の分離と追記のみの保護

## ゴール

アプリケーション用の DB 利用者では、追記のみの表を更新も削除もできない。これをテストで確かめる。

| 項目 | 内容 |
| :--- | :--- |
| 時期 | 2027 年 1 月（Phase 0） |
| 時間 | 半日以内 |
| ゲート | 密（ステップごとに人が確認する） |
| 承認が必要な操作 | スキーマの追加、DB の利用者と権限、ライブラリの追加 |

## 範囲

| 含める | 含めない（担当の Bolt） |
| :--- | :--- |
| 移行用とアプリケーション用の DB 利用者（手元とテスト） | ステージングと本番の利用者の作成（2-1、2-2） |
| Flyway、`afterMigrate` の権限、Testcontainers | 部門、社員、利用者、商品などの表と初期データ（1-4） |
| 変更履歴データ、採番マスタ、採番履歴データ | 監査ログデータ（利用者マスタへの外部キーがあるため 1-4） |
| MyBatis の starter の動作確認 | リポジトリとマッパー（IT1） |

参照用の DB 利用者（任意）は作りません。

## スキーマ（承認の対象）

すべての表に、監査カラム（`作成日時`・`作成者`・`更新日時`・`更新者`）を持ちます。

| 表 | 主な列 | 権限の印 | アプリケーションの権限 |
| :--- | :--- | :--- | :--- |
| 変更履歴データ | `ID`、`テーブル名`、`レコードID`、`操作種別`、`変更日時`、`変更者`、`変更前データ`、`変更後データ`（JSONB）、`変更理由` | `[append-only]` | SELECT、INSERT |
| 採番マスタ | `採番コード`、`採番名`、`プレフィックス`、`採番形式`、`桁数`、`現在値`、`最終採番日`、`リセット対象` | なし | SELECT、INSERT、UPDATE、DELETE |
| 採番履歴データ | `ID`、`採番コード`（FK）、`採番年月`、`最終番号` | `[no-delete]` | SELECT、INSERT、UPDATE |

採番の 2 表は、参照資料（第 11 章）の定義に監査カラムの `作成者`・`更新者` を足します。採番の初期データは 1-4 で入れます。

| DB の利用者 | 名前 | 使う場所 |
| :--- | :--- | :--- |
| 所有者（移行用） | `sales_owner` | Flyway だけ |
| アプリケーション用 | `sales_app` | アプリケーション |

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. 依存の追加 ※承認
  - [x] 1.1 `mybatis-spring-boot-starter` 4.1.0、PostgreSQL の JDBC ドライバ、Flyway、Testcontainers（版は Spring Boot の BOM）を足す
  - [x] 1.2 アプリケーションの起動時の Flyway を無効にする
  - [x] 1.3 起動のテストを、コンテナの PostgreSQL 18 にアプリケーション用の利用者で接続する形に直し、Spring Boot 4.2.0 で動くことを確かめる
- [x] 2. 権限のテスト（Red）
  - [x] 2.1 コンテナに 2 つの利用者を作り、所有者で Flyway を実行するテストの土台を作る
  - [x] 2.2 変更履歴データに、アプリケーション用の利用者で INSERT できる
  - [x] 2.3 同じ利用者の UPDATE、DELETE、TRUNCATE が拒否される
  - [x] 2.4 採番履歴データは UPDATE でき、DELETE が拒否される
  - [x] 2.5 表の作成と変更が拒否される
  - [x] 2.6 権限の印が、設計の一覧（データモデル 7.5）と一致する
- [x] 3. マイグレーション（Green） ※スキーマの承認
  - [x] 3.1 `VyyyyMMddHHmmss__create_common.sql` で 3 つの表を作り、表と列に `COMMENT` を付ける
  - [x] 3.2 `callback/afterMigrate__grant_app_user.sql` で権限を付け、印の付いた表から外す
  - [x] 3.3 2 回目の移行が成功することを確かめる
- [x] 4. SchemaSpy
  - [x] 4.1 使い捨ての DB にも同じ利用者とプレースホルダーを設定する
  - [x] 4.2 `./gradlew schemaSpy` で図と列の説明を確かめる
- [?] 5. 完了の確認と記録 ※承認
  - [x] 5.1 印を 1 つ外すとテストが失敗することを確かめて戻す
  - [x] 5.2 開発戦略に、`check` に Docker が必要になることを追記する
  - [x] 5.3 設計と違う点を `docs/design/` に反映し、結果を本書に記録する

- [x] 6. 開発環境の H2 対応（追加の指示。[ADR-010](../adr/010-h2-for-development-acceptance-and-e2e.md)）
  - [x] 6.1 Docker なしで H2 に移行して起動するテストを書き、失敗を確認する
  - [x] 6.2 `dev` プロファイルを作り、PostgreSQL が必要なテストを `postgresTest` に分ける
  - [x] 6.3 Docker を使えない状態の `check` の成功と、本番の jar に H2 がないことを確かめる

コミットは、ステップ 1、2〜3、4・6、5 の単位で分けます。ステップ 2 の失敗するテストは、単独ではコミットしません。

## 完了の判定

- [x] `./gradlew check` が成功する（Docker を使えない状態）
- [x] `./gradlew postgresTest` が成功する
- [x] アプリケーション用の利用者で、追記のみの表の UPDATE・DELETE・TRUNCATE が拒否される
- [x] 空の DB に全マイグレーションが通り、繰り返し実行できる
- [x] `./gradlew schemaSpy` で、3 つの表の図と説明が出る

## 結果（2026-12-14 実施）

| 確認 | 結果 |
| :--- | :--- |
| Spring Boot 4.2.0 と MyBatis の starter 4.1.0 | 起動と接続を確認した |
| 権限のテスト | マイグレーションを書く前は 9 件が失敗し、書いた後に成功した |
| 権限の印を 1 つ外す | 4 件のテストが失敗する |
| H2（PostgreSQL 互換モード） | 同じ移行ファイルが通る（`JSONB` を含む） |
| 本番の jar | H2、Flyway、Testcontainers が入っていない |

**計画との違い**

- アプリケーションの起動時の Flyway は、自動実行の依存を本番に入れず、設定でも無効にしました。
- 追加の指示で、開発環境と受け入れ・E2E は H2 にしました。`check` は Docker が不要になり、PostgreSQL の検証は `postgresTest` に分けました。
- テストの固定パスワード（SpotBugs）と、複数の検証（PMD）の指摘は、テストに限って除外しました。
- 受け入れ・E2E の仕組み（Cucumber、Playwright）はまだ無いので、Bolt 1-3 で H2 の上に作ります。

## 判断してほしい点

| # | 内容 | 提案 |
| :--- | :--- | :--- |
| 1 | この Bolt で作る表 | 外部キーで他の表に依存しない 3 表だけにする。監査ログデータは 1-4 |
| 2 | データモデル 7.6 は、マスタ、販売、提案、共通の順に移行ファイルを並べている | 版番号は作成日時なので、共通の表を先に作り、7.6 の例を直す |
| 3 | Bolt 1-1 で、この Bolt に回した「テーブルの所有と、更新文の検査」 | 検査する SQL がまだ無いので、最初のマッパーを作る Bolt 4-1 に移す |

## AI の仮定

| # | 仮定 | 違う場合の影響 |
| :--- | :--- | :--- |
| 1 | DB の利用者名は `sales_owner` と `sales_app` | 環境の設定、秘密情報の名前 |
| 2 | パスワードはリポジトリに置かない。手元とテストの使い捨ての DB だけは固定値を使う | 設定の持ち方 |
| 3 | 権限の印は、表のコメントの末尾に付ける（データモデル 7.5） | `afterMigrate` の書き方 |

## リスク

| リスク | 対策 |
| :--- | :--- |
| MyBatis の starter が Spring Boot 4.2.0 で動かない | ステップ 1.3 で最初に確かめる。動かなければ Spring Boot を 4.1.3 に下げるか相談する |
| `check` に Docker が必要になる | CI（1-3）は Docker が使える実行環境にする |
| 半日で終わらない | ステップ 4 を `1-2-1` として分ける |
