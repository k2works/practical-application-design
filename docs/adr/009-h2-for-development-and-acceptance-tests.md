---
type: ADR
title: "ADR-009: 開発環境と受け入れ・E2E テストは H2 で動かし、DB に固有の検証は PostgreSQL で行う"
description: "手元の開発と受け入れ・E2E テストは Docker を使わず Java だけで動くよう H2 を使い、権限・トリガー・行ロックなどの PostgreSQL に固有の検証は Testcontainers のテストで行う。本番は PostgreSQL のまま変えない。"
tags: [adr, database, test]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-25T00:00:00Z }
sources:
  - id: tech-stack
    resource: /design/tech_stack.md
    title: "技術スタック選定"
  - id: data-model
    resource: /design/data-model.md
    title: "データモデル設計"
  - id: architecture-infrastructure
    resource: /design/architecture_infrastructure.md
    title: "インフラストラクチャアーキテクチャ"
---

# ADR-009: 開発環境と受け入れ・E2E テストは H2 で動かし、DB に固有の検証は PostgreSQL で行う

手元の起動と、ユニット・アーキテクチャ・受け入れ・E2E のテストは H2 で動かす。確定仕訳の不変をはじめ、PostgreSQL に固有の振る舞いは Testcontainers のテストで検証する。

日付: 2026-12-25

## ステータス

提案中（承認ゲートはイテレーション末にまとめて承認する）

## コンテキスト

本システムのデータベースは、外部キー・CHECK 制約・一意制約・権限・トリガーが設計の要である（[ADR-005](005-database-design-follows-practical-database-design-part3.md)）。特に、確定した仕訳を追記のみにする保護は、PostgreSQL の権限とトリガーで行う（[ADR-002](002-correct-confirmed-journals-by-reversal.md)、[データモデル設計](../design/data-model.md) 7.5）。これらは H2 では再現できない。

一方、開発者は 2 名で、手元の起動と受け入れ・E2E のたびに Docker を要求すると、環境構築と実行の費用が小さな体制に重い。開発の速さと、本番に近い検証の両方が要る。case-1 の同種の決定（ADR-010）と同じ方針をとる。

## 決定

| 対象 | DB |
| :--- | :--- |
| 手元の起動（`bootRun`、`dev` プロファイル） | H2（メモリ、PostgreSQL 互換モード） |
| ユニット、アーキテクチャ、受け入れ（Cucumber）、E2E（Playwright）、MockMvc の結合 | H2 |
| 権限・トリガー・行ロックなど PostgreSQL に固有の検証（`postgresTest`） | PostgreSQL（Testcontainers） |
| ステージング、本番 | PostgreSQL |

- H2 と、起動時の Flyway は、本番の成果物に入れない（`testAndDevelopmentOnly`）
- マイグレーションは 1 組とし、H2 と PostgreSQL の両方で流せる SQL を基本にする。ENUM の定義などベンダー固有のものは `vendor/` に分ける。PostgreSQL だけのもの（トリガー、`afterMigrate` の権限）は別の場所に置く
- **H2 ではトリガーを使わない**。確定仕訳の不変、追記のみの権限は、PostgreSQL の統合テストで確かめる。ドメインとリポジトリの規律は H2 のテストでも確かめる
- CI は `check`（H2）と `postgresTest`（Testcontainers）の両方を実行する。ステージング（PostgreSQL）で主要な E2E を流す
- **夜間に、Cucumber の API シナリオを PostgreSQL でも 1 回実行する**（受け入れ・E2E が H2 だけで通ることを、本番で動く保証にしない）
- **性能の検証は PostgreSQL ＋ 75 万行（NFR-P-22）の合成データで行う**。H2 の測定値を性能の根拠にしない。合成データの作成の仕組みは Phase 1 で用意する（test_strategy の TS-02）
- **第 2 の防御として、リポジトリの更新・削除の SQL を条件付きにする**。仕訳の下書きの更新・削除は「`WHERE 仕訳状態 = '下書き' AND バージョン = ?`」を必ず付け、**影響行数が 1 であることを検査する**（0 行なら、確定済みか版違いとして業務の例外にする）。H2 ではトリガーが働かないため、DB が拒否できない分を、アプリケーションが「確定した仕訳に更新を当てない」ことで補う。検査はアーキテクチャテストと H2 の結合テストで行う（test_strategy 7.1）
- Mapper の SQL は、本番（PostgreSQL）の文を既定とし、必要な場合に限って H2 向けを `databaseId` で書き分ける。書き分けた文は `postgresTest` でも確かめる（仮定：case-1 と同じ基準。実装時に必要性を確かめる）

### 代替案

| 代替案 | 採らない理由 |
| :--- | :--- |
| すべてのテストを Testcontainers（PostgreSQL） | 手元に Docker が必要になり、受け入れ・E2E が遅くなる |
| 組み込みの PostgreSQL を使う | OS ごとのバイナリに依存し、H2 ほど軽くない |
| すべて H2（PostgreSQL の検証をしない） | 権限・トリガー・排他の欠陥を本番で初めて知ることになる。確定仕訳の不変が検証できない |

## 影響

### ポジティブ

- JDK だけで、起動と受け入れ・E2E テストができる
- テストの開始と実行が速い

### ネガティブ

- 受け入れ・E2E が H2 で成功しても、PostgreSQL で失敗することがある。確定仕訳の不変などの重要な性質は `postgresTest` とステージングでしか確かめられない
- 両方で動く SQL に制限される。ベンダー固有の定義が増えるとマイグレーションの管理が複雑になる
- 同時実行の保証（仕訳番号の採番の行ロックなど）は H2 では働かない
- H2 と PostgreSQL は、分離レベル・MVCC の挙動、日本語の照合順序、`TIMESTAMP WITH TIME ZONE`、JSON／JSONB、制約違反の例外から 409／422 への変換、`DECIMAL` の桁あふれの扱いが異なる。これらは `postgresTest` と夜間の PostgreSQL 実行で検知する（test_strategy 7.1）

## コンプライアンス

- `./gradlew check` が、Docker を使えない状態で成功する
- 本番の jar に H2 と Flyway が入っていない
- 確定仕訳に対する UPDATE・DELETE の拒否と、追記のみの表の権限が、`postgresTest` で検査されている
- 追記のみ・更新のみの表の印と権限が「設計の一覧との一致」で検出される（データモデル設計 7.5）
- 夜間の PostgreSQL での API シナリオの実行が成功している。リポジトリの条件付き更新・削除の影響行数の検査がある
- H2 と PostgreSQL の違いによる不具合が出たとき、または書き分けた文が増えたときに、方針を見直す

## 備考

- 著者: k2works
- 関連ドキュメント: [技術スタック選定](../design/tech_stack.md) 5・8 章、[データモデル設計](../design/data-model.md)（7.5・7.6・未決事項 10）、[インフラストラクチャアーキテクチャ](../design/architecture_infrastructure.md) 9 章
- 関連 ADR: [ADR-002](002-correct-confirmed-journals-by-reversal.md)、[ADR-005](005-database-design-follows-practical-database-design-part3.md)、[ADR-006](006-java-spring-boot-mybatis-postgresql.md)
- case-1 の ADR-010 に相当する
