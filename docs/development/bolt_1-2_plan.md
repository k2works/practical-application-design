---
type: Plan
title: "Bolt 1-2 ステップ計画 - DB の利用者の分離と追記のみの保護"
description: "Phase 0 の 2 番目の Bolt。Flyway、H2 と PostgreSQL の両方で動くマイグレーション、移行用とアプリケーション用の DB 利用者を用意し、追記のみの表を権限で守る手順と結果。"
tags: [plan, bolt, database]
status: draft
generated: { by: claude-code/claude-opus-5-6, at: 2026-12-25T07:01:48Z }
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画"
  - id: data-model
    resource: /design/data-model.md
    title: "データモデル設計"
  - id: adr-009
    resource: /adr/009-h2-for-development-and-acceptance-tests.md
    title: "ADR-009"
---

# Bolt 1-2 ステップ計画 - DB の利用者の分離と追記のみの保護

## ゴール

同じマイグレーションが H2 と PostgreSQL の両方で通り、アプリケーション用の DB 利用者では、追記のみの表を更新も削除もできない。

| 項目 | 内容 |
| :--- | :--- |
| 時間 | 半日以内 |
| 承認 | 2026-12-25 に開発者が承認（ライブラリの追加、DB の構成の作成） |

## 範囲

| 含める | 含めない（担当の Bolt） |
| :--- | :--- |
| MyBatis、PostgreSQL のドライバ、Flyway、H2、Testcontainers | リポジトリとマッパー（3 以降） |
| 移行用とアプリケーション用の DB 利用者（手元とテスト） | ステージングと本番の利用者の作成 |
| 変更ログの表（共通の表。権限の検証の対象） | 採番と業務の表、初期データ、監査ログ（1-4 以降） |
| `afterMigrate` による権限の付与、SchemaSpy | 確定した仕訳を守るトリガー（6-2） |

先行案件の Bolt 1-2 は採番の 2 表も作りましたが、本プロジェクトでは IT1 の計画どおり 1-4 で作ります。

| DB の利用者 | 名前 | 使う場所 |
| :--- | :--- | :--- |
| 所有者（移行用） | `accounting_owner` | Flyway だけ |
| アプリケーション用 | `accounting_app` | アプリケーション |

接続先は、環境変数 `ACCOUNTING_DB_URL`、`ACCOUNTING_DB_USER`、`ACCOUNTING_DB_PASSWORD` で渡します。リポジトリに置く固定のパスワードは、テストと SchemaSpy の使い捨ての DB のものだけです。

## ステップ

- [x] 1. 依存の追加と、アプリケーション用の利用者で接続して起動するテスト
- [x] 2. 失敗するテスト（H2 と PostgreSQL に共通の表の契約、権限）
- [x] 3. 区分の型（`vendor/`）、変更ログの表、`afterMigrate` の権限
- [x] 4. `postgresTest` の分離と、`dev` プロファイル（H2）
- [x] 5. SchemaSpy
- [x] 6. 完了の確認と記録

## 結果（2026-12-25 実施）

| 確認 | 結果 |
| :--- | :--- |
| `./gradlew check`（H2） | 成功。テスト 22 件。Docker に接続できない設定でも `test` が成功する |
| `./gradlew postgresTest`（PostgreSQL 18） | 成功。テスト 13 件 |
| 実装の前 | H2 で 1 件、PostgreSQL で 9 件が失敗することを確認した |
| 権限の印（`[append-only]`）を外す | 4 件が失敗する |
| 追記のみの表の UPDATE・DELETE・TRUNCATE、表の作成・変更・削除 | アプリケーション用の利用者では、すべて権限の不足で拒否される |
| 本番の jar | H2、Flyway、Testcontainers のライブラリが入っていない |
| `./gradlew schemaSpy` | 変更ログの図と説明が出る |

**設計を直した点**

- [データモデル設計](../design/data-model.md) 7.6 の例は、区分の型と共通の表が同じ版番号で、Flyway が重複として拒否します。版番号を分け、変更ログを先に作る形に直しました。

## 後の Bolt に残すもの

| 内容 | 担当 |
| :--- | :--- |
| 表を足すたびに、権限の印の一覧（`DatabasePermissionTest`）を更新する | 1-4 以降 |
| テーブルの所有と、更新文の検査（検査する SQL がまだない） | 3 |
| CI での `postgresTest` と SchemaSpy の実行 | 1-3 |
