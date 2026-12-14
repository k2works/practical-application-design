---
type: Plan
title: "Bolt 2-2 ステップ計画 - Heroku のデモ環境"
description: "Phase 0 の Bolt 2-2。AWS への配備の代わりに、dev プロファイル（H2）のまま Heroku の Container Registry へ手元から配備し、関係者が触れるデモ環境を作る。"
tags: [plan, bolt, operation, heroku]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-14T00:00:00Z }
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画"
  - id: adr-010
    resource: /adr/010-h2-for-development-acceptance-and-e2e.md
    title: "ADR-010"
---

# Bolt 2-2 ステップ計画 - Heroku のデモ環境

## ゴール

Heroku の URL で、デモ環境の稼働の確認が開ける。配備、状態の確認、停止を、手元の Gulp タスクでできる。

| 項目 | 内容 |
| :--- | :--- |
| 時間 | 半日以内 |
| ゲート | 密 |
| 承認が必要な操作 | 新しいファイル、Heroku のアプリの作成（費用）、配備（公開） |
| 人が行う操作 | `heroku login`、`heroku container:login`、Eco の契約の確認 |

参考は、別のリポジトリの Heroku デモ環境の手順書（cargo-tracker）です。

## 構成

| 項目 | 内容 |
| :--- | :--- |
| アプリ名 | `b-sales-management-demo`（使われていれば相談する） |
| dyno | Eco、web 1 つ、region `us`、stack `container` |
| プロファイル | `dev`（H2 のメモリ DB。再起動でデータは初期状態に戻る） |
| イメージ | `apps/sales-management/Dockerfile` の `demo` ステージ。`runtime`（本番の成果物）に H2 と Flyway を足す |
| Config Vars | `SPRING_PROFILES_ACTIVE`、`SALES_INITIAL_PASSWORDS_RANDOM=false`、`SALES_INITIAL_PASSWORDS_SENMU`、`SALES_INITIAL_PASSWORDS_STAFF`、`JAVA_TOOL_OPTIONS` |
| 初期パスワード | 作成のタスクがランダムに作り、Config Vars だけに置く。画面とログに出さない |
| 費用 | Eco の定額、月 5 USD（アカウントの全 Eco dyno に共通） |

**公開の範囲**：URL は誰でも開けます。今あるのは `/actuator/health` だけで、ログインの画面は IT1 の Bolt 3-2 で作ります。本物の顧客や取引のデータは入れません。

## 作るもの

| ファイル | 内容 |
| :--- | :--- |
| `apps/sales-management/Dockerfile`、`.dockerignore` | `build`、`runtime`、`demo` の 3 ステージ |
| `apps/sales-management/build.gradle.kts` | デモ用の依存を写すタスク |
| `ops/scripts/deploy_demo.js`、`gulpfile.js`、`.env.example` | `deploy:demo`、`:setup`、`:build`、`:push`、`:release`、`:status`、`:logs`、`:restart`、`:stop`、`:start`、`:open` |
| `docs/operation/heroku_demo_setup.md` | 手順書 |
| `docs/adr/011-*.md` | デモ環境を Heroku にし、AWS は準備にとどめる決定 |

配備は、作業ツリーに変更がないコミットからだけ行い、そのコミットを `DEMO_REVISION` に残します。`apps` の削除はタスクにせず、手順書に書いて人が行います。

## ステップ

- [x] 1. イメージ ※承認
  - [x] 1.1 Dockerfile を作り、`runtime` に H2 が無いことを確かめる
  - [x] 1.2 `demo` を手元で起動し、`PORT` で待ち受けて `/actuator/health` が `UP` になることを確かめる
- [x] 2. タスクと手順書
  - [x] 2.1 Gulp タスクを作る
  - [x] 2.2 手順書と ADR-011 を書き、IT1 Bolt 計画などのステージングの記述を直す
- [x] 3. 作成と配備 ※費用と公開の承認、ログインは人
  - [x] 3.1 `deploy:demo:setup` でアプリを作る
  - [x] 3.2 `deploy:demo` で配備し、URL の稼働の確認とメモリの値を確かめる
  - [x] 3.3 停止と再開を確かめる
- [?] 4. 記録 ※承認
  - [x] 4.1 結果を本書と手順書に記録する

コミットは、ステップ 1、2、3〜4 の単位で分けます。push はしません。

## 完了の判定

- [x] デモ環境の `/actuator/health` が `UP` を返す
- [x] `runtime` のイメージに H2 が無い
- [x] パスワードと Heroku のキーが、リポジトリとログに無い
- [x] 停止と再開ができる

## 結果（2026-12-14 実施）

| 確認 | 結果 |
| :--- | :--- |
| アプリ | `b-sales-management-demo` を作成した（Eco、region `us`） |
| 配備 | コミット `73a623c` を配備した |
| 稼働の確認 | `200`、`"status":"UP"`。プロファイルは `dev` だけ |
| メモリ | `memory_total` 約 262 MB（上限 512 MB） |
| 停止と再開 | 停止中は `503`、再開の後は `UP` |
| パスワード | ログに出ていない。値は Config Vars だけにある |

**計画との違いと未確認**

- Git Bash では Heroku CLI が未ログインと判定されたため、タスクは PowerShell で実行しました。
- `deploy:demo:restart`、`deploy:demo:logs`、`deploy:demo:open` は実行していません（ログは `heroku logs` で確かめました）。
- push と CI での確認はしていません。

## AI の仮定

| # | 仮定 | 違う場合の影響 |
| :--- | :--- | :--- |
| 1 | デモ環境は、IT1 の完了条件の「ステージング」の代わりにする | IT1 Bolt 計画の書き換え |
| 2 | 配備は手元から行い、CI の成功は条件にしない（push しないため）。手元の `check` の成功を手順にする | 自動配備を足す場合は Environment と secret が要る |

## リスク

| リスク | 対策 |
| :--- | :--- |
| 512 MB でメモリが足りない | ヒープを 300 MB に制限し、配備の後に値を確かめる |
| H2 で動いても PostgreSQL で動かない | `postgresTest` を CI で続ける（ADR-010） |
| アプリ名が使えない | 作成の前に相談する |
