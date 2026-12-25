---
type: Plan
title: "Bolt 1-1-3 ステップ計画 - 受け入れテスト・E2E の雛形と CI"
description: "Cucumber と Playwright の雛形を PostgreSQL の上に作り、デモ項目のシナリオを置き、GitHub Actions でテスト、静的解析、設計ドキュメントの生成、脆弱性の検査を実行する手順。承認の対象となるワークフローの案を含む。"
tags: [development, bolt, ai-dlc, ci, test]
status: draft
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画 - ウォーキングスケルトン"
  - id: test-strategy
    resource: /design/test_strategy.md
    title: "テスト戦略"
  - id: development-strategy
    resource: /development/development_strategy.md
    title: "開発戦略"
generated: { by: claude-code/2.1.352, at: 2026-12-25T08:13:14Z }
---

# Bolt 1-1-3 ステップ計画 - 受け入れテスト・E2E の雛形と CI

2026-12-25 に、シナリオの文、CI の案、「判断してほしい点」の提案を含めて、人が承認しました。

## ゴール

日本語のシナリオとブラウザのテストが手元で動き、GitHub Actions でも同じ検査が動く。失敗するシナリオを push すると、CI が失敗する。

| 項目 | 内容 |
| :--- | :--- |
| 時間 | 1 枠（半日）。超える場合は、CI を `1-1-3-1` に分ける |
| ゲート | 密 |
| 承認が必要な操作 | ライブラリの追加、CI の追加、確認用ブランチの push と削除 |

## 範囲

| 含める | 含めない（担当の Bolt） |
| :--- | :--- |
| Web と Actuator の starter（外に出すのは稼働の確認だけ） | 画面、Thymeleaf、認証（1-1-4 から） |
| Cucumber と Playwright の雛形と、稼働を確かめるテストを 1 本ずつ | E2E の E-2（1-6-2） |
| デモ項目のシナリオ（`@wip` を付け、通常の実行から除く） | ステップ定義（各機能の Bolt で足し、通ったら `@wip` を外す） |
| CI（4 つのジョブ） | ステージングへの配備（19-4）、夜間の実行（`main` に取り込むとき） |

## シナリオの文（合意の対象）

次のファイルを正とします。

- [受注から納品までの一周](../../apps/production-management/src/test/resources/features/受注から納品までの一周.feature)
- [ログイン](../../apps/production-management/src/test/resources/features/ログイン.feature)

IT1 の計画のデモ項目から、次の 3 点を直しました。業務の内容は同じです。

- 二重記録のシナリオに、抜けていた前提（ロットを作り、計画を確定している）を足した。
- 「在庫が 100 個になり、明細が引当済になる」のような 2 つの確認を、1 行ずつに分けた。
- 計画の確定に要る US-14・15 のタグを足した。

## CI の構成

[production-management-ci.yml](../../.github/workflows/production-management-ci.yml) を正とします。

| ジョブ | 内容 |
| :--- | :--- |
| `check` | テスト（DB の権限、受け入れを含む）と静的解析 |
| `e2e` | ブラウザ（Chromium）のテスト |
| `docs` | JIG と SchemaSpy の生成。成果物として保存する |
| `vulnerabilities` | 実行時の依存に、既知の脆弱性がないかを検査する |

- `apps/production-management/` か、このワークフローを変えたときだけ動きます。
- 権限は読み取りだけで、秘密情報は使いません。外部の Action は、コミットの SHA で固定します。
- テスト戦略 第 12 章は段階の順に実行する図ですが、4 つのジョブを並行に動かします。待ち時間が短く、どれが失敗してもマージしない点は同じです。

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. 依存の追加
  - [x] 1.1 Web と Actuator の starter、Cucumber 8.1.0、JUnit Platform Suite、Playwright for Java 1.66.1 を足す
  - [x] 1.2 Java 25 と JUnit 6 で動くことを確かめる
- [x] 2. 受け入れテスト
  - [x] 2.1 稼働の確認のシナリオを書き、ステップ定義がなくて失敗することを確かめる（Red）
  - [x] 2.2 ステップ定義を作り、アプリケーション用の DB 利用者で動かして成功させる（Green）
  - [x] 2.3 デモ項目のシナリオを `@wip` で置く。`acceptanceWip` では失敗し、`check` では除かれることを確かめる
- [x] 3. E2E
  - [x] 3.1 共用タブレットの寸法で稼働の確認を開くテストを書き、失敗を確かめる
  - [x] 3.2 `e2eTest` と `installBrowsers` のタスクを作り、成功させる
- [x] 4. CI のワークフローを作る
- [x] 5. CI の確認と記録（2026-12-25 に承認）
  - [x] 5.1 確認用のブランチ `ci/bolt-1-1-3` を push し、全ジョブが成功することを確かめる
  - [x] 5.2 失敗するシナリオを足して push し、CI が失敗することを確かめる
  - [x] 5.3 確認用のブランチを削除し、開発戦略にコマンドを足して、結果をこの文書に書く

## 完了の判定

- [x] `./gradlew check` と `./gradlew e2eTest` が成功する（Docker が必要）
- [x] CI の全ジョブが成功する
- [x] 失敗するシナリオを push すると、CI が失敗する
- [x] JIG と SchemaSpy の成果物を、CI から取り出せる

## 結果（2026-12-25 実施）

| 確認 | 結果 |
| :--- | :--- |
| Cucumber 8.1.0、Playwright 1.66.1 | Java 25 と JUnit 6 で動く（Windows と Linux） |
| 受け入れテスト | ステップ定義がないと失敗し、足すと成功した |
| `acceptanceWip` | デモ項目の 3 本が、ステップ定義がなくて失敗する。`check` では除かれる |
| ブラウザの E2E | 成功。稼働の確認を閉じると失敗する |
| CI の全ジョブ | 成功（確認用ブランチ、約 2 分） |
| 失敗するシナリオの push | 「テストと静的解析」が失敗した |
| CI の成果物 | JIG の HTML と、SchemaSpy の図を取り出せた |
| 脆弱性の検査 | 指摘なし。Tomcat は 11.0.30 で、先に分かっていた脆弱性の修正を含む |
| SonarQube | Quality Gate は合格。Bug、Vulnerability、Code Smell は 0 件。Security Hotspot が 1 件残る（「判断してほしい点」の 2） |

確認用ブランチは削除しました。

**計画との違い**

- ブラウザの E2E は、最初から成功しました。外に出す範囲を先に決めていたためです。代わりに、稼働の確認を閉じると失敗することを確かめました。
- Playwright は、既定では使わないブラウザまで自動で取得します。`e2eTest` では止め、取得を `installBrowsers`（Chromium だけ）に限りました。

## 判断してほしい点

| # | 内容 | 提案 | 理由 |
| :--- | :--- | :--- | :--- |
| 1 | CI の失敗の確かめ方 | 確認用のブランチ `ci/bolt-1-1-3` を push し、終わったら削除する | `case-2/take-1` に、わざと失敗させるコミットを残さない |
| 2 | 依存の改ざんの検証ファイル（SonarQube の指摘） | 今は入れず、自動配備を作る 19-4 の計画で決める | ライブラリを足すたびに更新が要る。依存が増える Bolt 1 の間は、手間が大きい |
| 3 | 依存の自動更新（Dependabot） | `main` に取り込むときに足す | `main` に入るまで動かない。事例 1 のブランチに同じファイルがあり、今足すと取り込みでぶつかる |
| 4 | WebKit（iPad など）の E2E | 入れない | MVP の後に回すと決めている |

## AI の仮定

| 仮定 | 違う場合の影響 |
| :--- | :--- |
| GitHub Actions の Linux の環境で、Testcontainers と Docker Compose が動く | `check` と `docs` のジョブの作り直し（ステップ 5.1 で分かる） |

## リスク

| リスク | 対策 |
| :--- | :--- |
| Linux で、日本語のクラス名やファイル名が扱えない | UTF-8 のロケールを指定する。ステップ 5.1 で確かめる |
| 認証がない間に、Web の口ができる | 出すのは稼働の確認だけにする。どの環境にも配備しない |
| 脆弱性の検査が、使っていない依存で止まる | 除外は理由を付けて人が承認する。黙って外さない |
