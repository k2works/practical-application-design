---
type: Plan
title: "Bolt 1-3 ステップ計画 - CI と受け入れ・E2E テストの骨組み"
description: "Phase 0 の Bolt 1-3。Cucumber と Playwright の雛形を H2 の上に作り、GitHub Actions でテスト、静的解析、PostgreSQL の検証、設計ドキュメントの生成を実行する手順。"
tags: [plan, bolt]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-14T00:00:00Z }
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画"
  - id: strategy
    resource: /development/development_strategy.md
    title: "開発戦略"
  - id: test-strategy
    resource: /design/test_strategy.md
    title: "テスト戦略"
  - id: adr-010
    resource: /adr/010-h2-for-development-acceptance-and-e2e.md
    title: "ADR-010"
---

# Bolt 1-3 ステップ計画 - CI と受け入れ・E2E テストの骨組み

## ゴール

日本語の Gherkin のシナリオと Playwright の E2E が、手元では Java だけで動く。GitHub Actions で同じテストが実行され、失敗するシナリオは失敗として出る。

| 項目 | 内容 |
| :--- | :--- |
| 時期 | 2027 年 1 月（Phase 0） |
| 時間 | 半日以内（超える場合は、CI を `1-3-1` に分ける） |
| ゲート | 密（ステップごとに人が確認する） |
| 承認が必要な操作 | ライブラリの追加、CI の追加、ブランチの push |

## 範囲

| 含める | 含めない（担当） |
| :--- | :--- |
| Web と Actuator の starter（稼働の確認だけを公開する） | 画面、Thymeleaf、認証（IT1） |
| Cucumber、Playwright の雛形と、それぞれ 1 本の確認用のテスト | デモ項目のシナリオ（IT1 の Bolt 3-1） |
| CI（テスト、静的解析、`postgresTest`、JIG と SchemaSpy の成果物） | ステージングへのデプロイ（2-2） |
| 依存の脆弱性の検査 | コンテナイメージの作成（2-2） |

夜間の実行（変異テスト、残りの E2E）は、定期実行が `main` でしか動かないため、`main` に取り込むときに追加します。

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. 依存の追加 ※承認
  - [x] 1.1 Web と Actuator の starter（Spring Boot に従う）、Cucumber 8.1.0、JUnit Platform Suite、Playwright for Java 1.65.2 を足す
  - [x] 1.2 Cucumber と Playwright が Java 25 と JUnit 6 で動くことを確かめる
- [x] 2. 受け入れテスト（Cucumber）
  - [x] 2.1 稼働の確認のシナリオを日本語で書き、ステップ定義が無くて失敗することを確認する
  - [x] 2.2 ステップ定義と Spring の連携を作り、成功させる（`test` に含める）
- [x] 3. E2E（Playwright）
  - [x] 3.1 タブレットの寸法で稼働の確認を開くテストを書き、失敗を確認する
  - [x] 3.2 `e2eTest` タスクとブラウザの取得のタスクを作り、Chromium と WebKit で成功させる
- [x] 4. CI ※CI の追加
  - [x] 4.1 `.github/workflows/sales-management-ci.yml` を作る
  - [x] 4.2 依存の脆弱性の検査と、依存の自動更新（Dependabot）を設定する
  - [x] 4.3 PMD の補助クラスパスの警告を解消する
- [?] 5. CI の確認と記録 ※push の承認
  - [x] 5.1 確認用のブランチを push し、CI が成功することを確かめる
  - [x] 5.2 失敗するシナリオを足して push し、CI が失敗することを確かめて、戻す
  - [x] 5.3 確認用のブランチを削除し、開発戦略にコマンドを追記して、結果を本書に記録する

コミットは、ステップ 1〜2、3、4、5 の単位で分けます。

## CI の構成

| ジョブ | 内容 | 失敗したとき |
| :--- | :--- | :--- |
| `check` | テスト（受け入れを含む）と静的解析 | マージしない |
| `postgres` | `postgresTest` | 同上 |
| `e2e` | ブラウザを取得して `e2eTest` | 同上 |
| `docs` | `jigReports`、`schemaSpy`。成果物として保存する | 同上 |

- 実行の条件は、`apps/sales-management/` かワークフロー自身を変えた push と pull request です。
- 実行環境は `ubuntu-latest`、JDK 25 です。日本語のクラス名とファイル名のため、UTF-8 のロケールを指定します。
- 権限は `contents: read` だけにします。秘密情報は使いません。
- 外部の Action は、コミットの SHA で固定します。

## 完了の判定

- [x] `./gradlew check` と `./gradlew e2eTest` が、Docker を使わずに成功する
- [x] CI の全ジョブが成功する
- [x] 失敗するシナリオを push すると、CI が失敗する（TSK-04 の CI の分）
- [x] JIG と SchemaSpy の成果物を CI から取り出せる

## 結果（2026-12-14 実施）

| 確認 | 結果 |
| :--- | :--- |
| Cucumber 8.1.0、Playwright 1.65.2 | Java 25 と JUnit 6 で動く（Windows と Linux） |
| 受け入れと E2E の失敗の確認 | ステップ定義が無い状態と、Web サーバーが無い状態で失敗し、足すと成功した |
| Docker を使えない状態の `check` と `e2eTest` | 成功した |
| CI の全ジョブ | 成功した（確認用ブランチ `ci/bolt-1-3`） |
| 失敗するシナリオの push | 「テストと静的解析」が失敗した |
| CI の成果物 | JIG の HTML と、3 つの表の SchemaSpy の図を取り出せた |
| 脆弱性の検査 | 実行時の依存 68 件で、指摘はなかった |

確認用ブランチは削除しました。

**計画との違い**

- CI のジョブに、脆弱性の検査を足して 5 つにしました。検査は OSV-Scanner を使います。実行時の依存の一覧は CI で出力し、リポジトリには置きません。
- Gradle の依存のキャッシュは `actions/setup-java` に任せ、外部の Action を増やしませんでした。
- 受け入れテストの結果は、HTML のレポートとして CI の成果物に保存します。
- 依存の自動更新は、`main` に取り込むまで動きません（未確認）。

## 判断してほしい点

| # | 内容 | 提案 |
| :--- | :--- | :--- |
| 1 | CI の確認には push が必要 | 確認用のブランチ `ci/bolt-1-3` を作って push し、確認後に削除する。`case-1/take-1` は push しない |
| 2 | ブラウザの E2E を `check` に含めるか | 含めない。`e2eTest` に分ける（ブラウザの取得が要り、時間がかかる）。CI ではマージ前に実行する |
| 3 | 依存の自動更新（Dependabot） | 設定する（ADR-007）。ただし、既定のブランチ `main` に取り込むまでは動かない |

`case-1/take-1` を push すると、既存のワークフローが設計書のサイト（GitHub Pages）を公開します。今回の確認では push しないので、公開は起きません。

## AI の仮定

| # | 仮定 | 違う場合の影響 |
| :--- | :--- | :--- |
| 1 | GitHub Actions を使える（リポジトリで有効になっている） | CI の確認ができない |
| 2 | フィーチャーファイルは `src/test/resources/features/`、ステップ定義は `steps` パッケージ（開発戦略） | 配置 |
| 3 | 確認用のシナリオは、稼働の確認だけにする | IT1 のシナリオと重ならない |

## リスク

| リスク | 対策 |
| :--- | :--- |
| Cucumber が JUnit 6 で動かない | ステップ 1.2 で最初に確かめる。動かなければ版を相談する |
| Linux で、日本語の名前のクラスやファイルが扱えない | 手元は Windows だけで確認している。ステップ 5.1 で確かめる |
| ブラウザの取得で CI が遅い | ブラウザをキャッシュする |
| `schemaSpy` の出力が `root` の所有になり、削除や保存に失敗する | ステップ 5.1 で確かめる |
