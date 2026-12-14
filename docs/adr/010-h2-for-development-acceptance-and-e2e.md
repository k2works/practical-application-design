---
type: ADR
title: "ADR-010: 開発環境と受け入れ・E2E テストは H2 で動かし、DB に固有の検証は PostgreSQL で行う"
description: "手元の開発と受け入れ・E2E テストは、Docker を使わず Java だけで動くように H2 を使う。権限や排他制約などの PostgreSQL に固有の振る舞いは、Testcontainers のテストで検証する。本番は PostgreSQL のまま変えない。"
tags: [adr, database, test]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-14T00:00:00Z }
sources:
  - id: tech-stack
    resource: /design/tech_stack.md
    title: "技術スタック選定"
  - id: test-strategy
    resource: /design/test_strategy.md
    title: "テスト戦略"
---

# ADR-010: 開発環境と受け入れ・E2E テストは H2 で動かし、DB に固有の検証は PostgreSQL で行う

日付: 2026-12-14

## ステータス

承認済み（開発者の指示による）。[ADR-007](007-java-spring-boot-mybatis-postgresql.md) の「H2 は採らない」を、開発とテストの範囲で置き換えます。

## コンテキスト

ADR-007 では、外部キー・排他制約・権限が設計の要で H2 では再現できないため、H2 を採らないとしました。その結果、手元で動かすにもテストにも Docker が必要になります。開発環境は、Java だけで動くようにして、Docker への依存を減らします。

## 決定

| 対象 | DB |
| :--- | :--- |
| 手元の起動（`bootRun`、`dev` プロファイル） | H2（メモリ、PostgreSQL 互換モード） |
| ユニット、アーキテクチャ、受け入れ、E2E（`test`、`check`） | H2 |
| 権限、制約などの PostgreSQL に固有の検証（`postgresTest`） | PostgreSQL（Testcontainers） |
| ステージング、本番 | PostgreSQL |

- H2 と、起動時の Flyway は、本番の成果物に入れません（`testAndDevelopmentOnly`）。
- 移行ファイルは 1 組にします。PostgreSQL だけで動くもの（`afterMigrate` の権限など）は、別の場所（`db/callback/postgresql/` など）に置きます。
- CI は `check` と `postgresTest` の両方を実行します。

## 影響

**良い影響**

- JDK だけで、起動と受け入れ・E2E テストができます。
- テストが速く始まります。

**悪い影響と対策**

| 影響 | 対策 |
| :--- | :--- |
| 受け入れ・E2E が成功しても、PostgreSQL で失敗することがある | マッパーの SQL は `postgresTest` でも検証する。ステージング（PostgreSQL）で主要な E2E を流す |
| 権限と排他制約は H2 では働かない | `postgresTest` で検証し、CI で必ず実行する |
| 両方で動く SQL に制限される | ENUM、排他制約など、片方で動かない定義が必要になった時点で、ベンダー別の移行ファイルに分ける |

## 代替案

| 案 | 採らない理由 |
| :--- | :--- |
| すべて Testcontainers（ADR-007 のまま） | 手元に Docker が必要になる |
| 組み込みの PostgreSQL を使う | OS ごとのバイナリに依存する。H2 ほど軽くない |

## コンプライアンス

- `./gradlew check` が、Docker を使えない状態で成功する
- 本番の jar に H2 と Flyway が入っていない
