---
type: Plan
title: "開発戦略 - C 社 生産管理システム Phase 1（MVP）"
description: "Phase 1 の 30 Bolt を序盤・中盤・終盤の局面に分け、TDD の入口、受け入れの方法、承認ゲートの密度、コードから生成する文書を定める。"
tags: [development, strategy, tdd, ai-dlc]
status: draft
sources:
  - id: release-plan
    resource: /development/release_plan.md
    title: "リリース計画 - C 社 生産管理システム Phase 1（MVP）"
  - id: test-strategy
    resource: /design/test_strategy.md
    title: "テスト戦略"
  - id: coding-guide
    resource: /reference/コーディングとテストガイド_AI-DLC版.md
    title: "コーディングとテストガイド（AI-DLC 版）"
generated: { by: claude-code/2.1.352, at: 2026-12-25T11:24:37Z }
---

# 開発戦略 - C 社 生産管理システム Phase 1（MVP）

## 概要

局面ごとに「テストの入口をどこに置き、層をどの順で通すか」を決めます。ほかの内容は、次の文書を正とします。

| 内容 | 正となる文書 |
| :--- | :--- |
| 範囲、日程、Bolt の並び | [リリース計画](release_plan.md) |
| テストの種類、対応表、品質ゲート | [テスト戦略](../design/test_strategy.md) |
| TDD の手順、承認ゲート | [コーディングとテストガイド（AI-DLC 版）](../reference/コーディングとテストガイド_AI-DLC版.md) |

Bolt はイテレーション（2 週間）で束ねます。デモ項目は `iteration_plan-<番号>.md`、ステップは `bolt_<番号>_plan.md` に書きます。文書、ツール、アプリケーションの構成は、事例 1（`case-1/take-1`）に合わせます。違うところは [IT1 の計画](iteration_plan-1.md)にまとめています。

## 戦略の全体像

| 局面 | Bolt | テストの入口 | 理由 |
| :--- | :--- | :--- | :--- |
| 序盤 | 1 | E-2 のシナリオから内側へ（アウトサイドイン） | 画面・API・表のどれもまだない。薄く一周させて、構成が成り立つかを先に確かめる |
| 中盤 | 2〜18 | ドメインから外側へ（インサイドアウト） | 中核は、引当・ロットの対応数量・遅れ判定・状態遷移という業務ルール。画面から作ると、判断がサービスや画面に漏れる |
| 終盤 | 21〜29 | 業務の場面から内側へ（アウトサイドイン） | できているドメインを、訂正・計画変更・印刷・棚卸などの場面でつなぐ |

- 中盤でも、マスタと利用者の Bolt（2〜5）は規則が少ないので、ドメインのテストは薄くし、結合テストを主にします。
- 現場の画面（Bolt 12、13）は、ドメインを固めた後、**作業員の操作の流れ**から画面を作ります。3 操作・30 秒を測るためです。
- 環境とデータ移行の Bolt（19、20、30）は TDD の局面に入れません。スクリプトの検証と訓練で確かめます。

## 変えない規律

- 失敗するテストを先に書き、失敗を確認してから最小限を実装します。先回りして実装しません。
- 1 コミット 1 変更とし、構造の変更と振る舞いの変更を分けます。
- アーキテクチャテストを常に成功させます。
- テスト名は業務の言葉で書き、ストーリー ID のタグを付けます。
- 期待値は業務の例から手で作り、実装の出力を写しません。
- 人が変更を全行読みます。

## コマンド

`apps/production-management/` で実行します。使えるようになった Bolt で追記します。`installBrowsers` と `jigReports` のほかは、Docker が動いている必要があります。

| コマンド | 内容 |
| :--- | :--- |
| `./gradlew test` | テストとカバレッジのレポート |
| `./gradlew check` | テストと静的解析（Checkstyle、PMD、SpotBugs）。コミットの前に成功させる |
| `./gradlew acceptanceWip` | 未完成（`@wip`）の受け入れシナリオだけを実行する。失敗する間は、次に作るものを示す |
| `./gradlew installBrowsers` | E2E 用のブラウザ（Chromium）を取得する（最初の 1 回と、Playwright の版を上げたとき） |
| `./gradlew e2eTest` | ブラウザの E2E |
| `./gradlew bootTestRun` | 手元で画面を見る（`http://localhost:8080/`）。使い捨ての DB を使い、終了すると消える。ログインの画面には、管理者の値が入力してある。ログイン ID は `admin`、パスワードは [ProductionDatabase](../../apps/production-management/src/test/java/com/example/productionmanagement/database/ProductionDatabase.java) の `ADMIN_PASSWORD` |
| `./gradlew schemaSpy` | ER 図と表の説明の生成（`build/schemaspy/`）。使い捨ての DB を作り、終わると片付ける |
| `./gradlew jigReports` | 用語集とドメインモデルの生成（`build/jig/`） |

### Bolt ごとの品質チェック（SonarQube）

Bolt の完了の承認を求める前に、手元の SonarQube（`sonar-local` のタスク）で解析します。Quality Gate の結果と、直さない指摘の理由を、Bolt のステップ計画の「結果」に残します。実行できないときは「未実施」と理由を書きます。

最初に 1 回、人がトークンを用意します。`http://localhost:9000` で発行し、リポジトリのルートの `.env` に `SONAR_TOKEN=...` と書きます（`.env` はコミットしません）。

## 承認ゲートの密度

| 対象 | ゲート |
| :--- | :--- |
| Bolt 1、Unit E・F の Bolt（11〜17） | ステップごと |
| そのほかの Bolt | 仮に、計画と完了の 2 回。Bolt 1 の終わりに見直す |
| スキーマ、認証・認可、外部連携、ライブラリの追加、AWS、データ移行 | **常に**、着手の前 |

テストの失敗と、確かめていない仮定が見つかったときも、必ず止まって人に聞きます。

## 受け入れの方法

- 各 Bolt のデモ項目を、受け入れテストにします。すべて通らなければ Bolt を終えません。
- 受け入れテストは **BDD を採用**し、日本語の Gherkin を Cucumber-JVM で実行します。入口は API です。シナリオの文は、実装の前に人と合意します。
- ステップ定義は薄く保ち、業務の判断を書きません。
- まだ通らないシナリオには `@wip` を付け、通常の実行から除きます。Bolt の終わりには残しません。
- ブラウザを使う E2E は、テスト戦略 第 10 章の E-1〜E-7 に限ります。

## ドキュメントの同期

Living Documentation を**採用**し、これから書くコードから適用します。

| 知識 | 置き場所 |
| :--- | :--- |
| 構造、依存関係、用語、API の仕様 | コードから生成する。手で一覧を作らない |
| 意図、根拠、却下した案 | `docs/design/` と ADR |
| 受入条件とテストの対応 | ストーリー ID のタグから生成する |
| 表の定義 | マイグレーションが正。実装で変わったら、データモデル設計も同じ Bolt で直す |

型の役割は jMolecules の注釈で表し、アーキテクチャテストで検査します。用語集とドメインモデルは [JIG](../reference/JIG導入ガイド.md)、ER 図と表定義は [SchemaSpy](../reference/SchemaSpy導入ガイド.md) で生成します。生成物はコミットせず、CI の成果物にします。

## 局面が変わるときに確かめること

- 序盤 → 中盤：E-2 が CI で通る。枠の見積もりとゲートの密度を見直した。
- 中盤 → 終盤：シナリオ 1（E-1）を一周できる。残りの枠を見て、リリース計画 第 6 節の順で削るかを決めた。
- どちらも、設計文書とコードの差を直した。
