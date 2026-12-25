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
generated: { by: claude-code/2.1.352, at: 2026-12-25T07:29:28Z }
---

# Bolt 1-1-3 ステップ計画 - 受け入れテスト・E2E の雛形と CI

**承認待ちです。** 承認をいただくまで、実装しません。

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

置き場所は `src/test/resources/features/` です。実装したら、ファイルを正とします。

### 受注から納品までの一周

```gherkin
# language: ja
@demo-IT1 @wip
機能: 月次依頼の製品を、受注から納品まで一周する

  背景:
    前提 生産管理課の利用者がログインしている
    かつ プレス加工製品「ブラケット A」を登録している
    かつ 「ブラケット A」100 個の月次依頼を受注として登録している

  @US-36 @US-01 @US-06 @US-13 @US-14 @US-15 @US-17 @US-22 @US-23 @US-26 @US-29 @US-31
  シナリオ: 不足分を生産して納品する
    もし 不足数 100 個のロットを作り、対象週の計画を確定する
    かつ プレス加工、組付、仕上の実績を順に 100 個で登録する
    かつ 検査で 100 個を合格にする
    ならば 製品在庫は 100 個である
    かつ 受注明細は「引当済」である
    もし 出荷を指示し、納品実績を登録する
    ならば 製品在庫は 0 個である
    かつ 受注明細は「納品済」である

  @US-22
  シナリオ: 実績の応答が届かなくても二重に記録しない
    前提 不足数 100 個のロットを作り、対象週の計画を確定している
    かつ プレス加工の実績を 100 個で登録したが、応答が端末に届かなかった
    もし 同じ内容をもう一度送る
    ならば プレス加工の実績は 1 件だけ記録されている
```

### ログイン

```gherkin
# language: ja
@demo-IT1 @wip
機能: ログインした人だけが使える

  @US-36
  シナリオ: ログインしないと使えない
    もし ログインせずに受注の画面を開く
    ならば ログインの画面が表示される
```

IT1 の計画のデモ項目から、次の 3 点を直しました。業務の内容は同じです。

- 二重記録のシナリオに、抜けていた前提（ロットを作り、計画を確定している）を足した。
- 「在庫が 100 個になり、明細が引当済になる」のような 2 つの確認を、1 行ずつに分けた。
- 計画の確定に要る US-14・15 のタグを足した。

## CI の案（承認の対象）

ファイルは `.github/workflows/production-management-ci.yml` です。

| ジョブ | 内容 |
| :--- | :--- |
| `check` | テスト（DB の権限、受け入れを含む）と静的解析 |
| `e2e` | ブラウザ（Chromium）のテスト |
| `docs` | JIG と SchemaSpy の生成。成果物として保存する |
| `vulnerabilities` | 実行時の依存に、既知の脆弱性がないかを検査する |

- `apps/production-management/` か、このワークフローを変えたときだけ動きます。
- 権限は読み取りだけで、秘密情報は使いません。外部の Action は、コミットの SHA で固定します。
- テスト戦略 第 12 章は段階の順に実行する図ですが、4 つのジョブを並行に動かします。待ち時間が短く、どれが失敗してもマージしない点は同じです。

```yaml
name: Production Management CI

on:
  push:
    paths:
      - 'apps/production-management/**'
      - '.github/workflows/production-management-ci.yml'
  pull_request:
    paths:
      - 'apps/production-management/**'
      - '.github/workflows/production-management-ci.yml'

permissions:
  contents: read

concurrency:
  group: production-management-ci-${{ github.ref }}
  cancel-in-progress: true

env:
  # 日本語のクラス名とフィーチャーファイル名を扱う。
  LANG: C.UTF-8
  LC_ALL: C.UTF-8

defaults:
  run:
    working-directory: apps/production-management

jobs:
  check:
    name: テストと静的解析
    runs-on: ubuntu-latest
    timeout-minutes: 20
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
      - uses: actions/setup-java@d1374f8ac74474200d16ef8ecee22c7ae7a51880 # v6.3.0
        with:
          distribution: temurin
          java-version: '25'
          cache: gradle
      - run: ./gradlew check --no-daemon
      - uses: actions/upload-artifact@cf430e030ddbb5b0abf93d22962f4752f3646cd9 # v7.0.2
        if: always()
        with:
          name: test-reports
          path: |
            apps/production-management/build/reports/
            apps/production-management/build/test-results/

  e2e:
    name: E2E
    runs-on: ubuntu-latest
    timeout-minutes: 20
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
      - uses: actions/setup-java@d1374f8ac74474200d16ef8ecee22c7ae7a51880 # v6.3.0
        with:
          distribution: temurin
          java-version: '25'
          cache: gradle
      - uses: actions/cache@55cc8345863c7cc4c66a329aec7e433d2d1c52a9 # v6.1.0
        with:
          path: ~/.cache/ms-playwright
          key: playwright-${{ runner.os }}-${{ hashFiles('apps/production-management/gradle/libs.versions.toml') }}
      - run: ./gradlew installBrowsers -PwithDeps --no-daemon
      - run: ./gradlew e2eTest --no-daemon

  docs:
    name: 設計ドキュメントの生成
    runs-on: ubuntu-latest
    timeout-minutes: 20
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
      - uses: actions/setup-java@d1374f8ac74474200d16ef8ecee22c7ae7a51880 # v6.3.0
        with:
          distribution: temurin
          java-version: '25'
          cache: gradle
      - run: ./gradlew jigReports schemaSpy --no-daemon
      - uses: actions/upload-artifact@cf430e030ddbb5b0abf93d22962f4752f3646cd9 # v7.0.2
        with:
          name: design-documents
          path: |
            apps/production-management/build/jig/
            apps/production-management/build/schemaspy/
          if-no-files-found: error

  vulnerabilities:
    name: 依存の脆弱性の検査
    runs-on: ubuntu-latest
    timeout-minutes: 10
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
      - uses: actions/setup-java@d1374f8ac74474200d16ef8ecee22c7ae7a51880 # v6.3.0
        with:
          distribution: temurin
          java-version: '25'
          cache: gradle
      - run: ./gradlew dependencies --configuration runtimeClasspath --write-locks --no-daemon
      - uses: google/osv-scanner-action/osv-scanner-action@b063649de1d90608953d3544d68935524358a428 # v2.8.1
        with:
          scan-args: |-
            --lockfile=apps/production-management/gradle.lockfile
```

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [ ] 1. 依存の追加
  - [ ] 1.1 Web と Actuator の starter、Cucumber 8.1.0、JUnit Platform Suite、Playwright for Java 1.66.1 を足す
  - [ ] 1.2 Java 25 と JUnit 6 で動くことを確かめる
- [ ] 2. 受け入れテスト
  - [ ] 2.1 稼働の確認のシナリオを書き、ステップ定義がなくて失敗することを確かめる（Red）
  - [ ] 2.2 ステップ定義を作り、アプリケーション用の DB 利用者で動かして成功させる（Green）
  - [ ] 2.3 デモ項目のシナリオを `@wip` で置く。`acceptanceWip` では失敗し、`check` では除かれることを確かめる
- [ ] 3. E2E
  - [ ] 3.1 共用タブレットの寸法で稼働の確認を開くテストを書き、失敗を確かめる
  - [ ] 3.2 `e2eTest` と `installBrowsers` のタスクを作り、成功させる
- [ ] 4. CI のワークフローを作る
- [ ] 5. CI の確認と記録
  - [ ] 5.1 確認用のブランチ `ci/bolt-1-1-3` を push し、全ジョブが成功することを確かめる
  - [ ] 5.2 失敗するシナリオを足して push し、CI が失敗することを確かめる
  - [ ] 5.3 確認用のブランチを削除し、開発戦略にコマンドを足して、結果をこの文書に書く

## 完了の判定

- [ ] `./gradlew check` と `./gradlew e2eTest` が成功する（Docker が必要）
- [ ] CI の全ジョブが成功する
- [ ] 失敗するシナリオを push すると、CI が失敗する
- [ ] JIG と SchemaSpy の成果物を、CI から取り出せる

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
