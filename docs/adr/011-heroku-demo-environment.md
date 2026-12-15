---
type: ADR
title: "ADR-011: 関係者が触るデモ環境は Heroku に作り、AWS は準備にとどめる"
description: "IT1 のステージングの代わりに、demo プロファイル（H2）の Heroku のデモ環境を手元から配備する。AWS は Terraform を書くまでにとどめ、リソースは作らない。本番の構成（ADR-009）は変えない。"
tags: [adr, infrastructure, operation]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-14T00:00:00Z }
sources:
  - id: adr-009
    resource: /adr/009-aws-single-configuration-with-terraform.md
    title: "ADR-009"
  - id: adr-010
    resource: /adr/010-h2-for-development-acceptance-and-e2e.md
    title: "ADR-010"
---

# ADR-011: 関係者が触るデモ環境は Heroku に作り、AWS は準備にとどめる

日付: 2026-12-14

## ステータス

承認済み（開発者の指示による）

## コンテキスト

IT1 の計画では、AWS のステージングで動かすことを完了条件にしていました。AWS のアカウントと費用の上限が未定で、今は AWS にリソースを作りません。一方で、関係者がブラウザで触って確かめる場は要ります。

## 決定

- デモ環境を Heroku（Container Registry、Eco dyno 1 つ、region `us`）に作ります。
- アプリケーションは `demo` プロファイル（H2 のメモリ DB）で動かします。IT1 では `dev` で動かしていましたが、公開するデモの安全を環境変数の指定に頼らないように、IT2 で分けました（Bolt 19-1、IT2 の決定 Q8）。本番の成果物に H2 と Flyway を足したイメージを使います。
- 配備は手元の Gulp タスク（`deploy:demo`）で行います。GitHub に Heroku の鍵を置きません。
- 初期パスワードはランダムに作り、Heroku の Config Vars だけに置きます。
- AWS は Terraform（`ops/terraform/`）を書くまでにとどめます。本番の構成は [ADR-009](009-aws-single-configuration-with-terraform.md) のままです。

- ログインの画面には、`staff` の ID と初期パスワードを入力しておきます（2026-12-15 の開発者の指示。[Bolt 20](../development/bolt_20_plan.md)）。

## 影響

**良い影響**

- AWS の準備を待たずに、関係者に見せられます。費用は月 5 USD です。

**悪い影響と対策**

| 影響 | 対策 |
| :--- | :--- |
| URL は誰でも開ける | 本物の顧客や取引のデータを入れない。不要なときは止める |
| 入力済みの値で、誰でもログインできる | 入力しておくのは `staff` だけ。データは架空で、再起動で初期状態に戻る |
| データは再起動で消える | デモ用と割り切る。永続化が要るときは DB を見直す |
| H2 で動いても PostgreSQL で動かないことがある | CI の `postgresTest` を続ける（ADR-010） |
| 本番と同じ構成での確認ができない | 本番の前に AWS のステージングを作る |
| push で自動配備されない | 配備の手順を手順書に定める |

## 代替案

| 案 | 採らない理由 |
| :--- | :--- |
| AWS のステージングを先に作る | アカウントと費用の上限が未定 |
| CI から自動で配備する | 鍵の管理と更新が要る。今は手元の配備で足りる |

## コンプライアンス

- デモ環境のプロファイルは `demo` だけにする
- 本番の成果物（`runtime` のイメージ）に H2 が無い
- パスワードと Heroku の鍵が、リポジトリとログに無い
- 本番は `SALES_LOGIN_PREFILL_GIVEN_PASSWORD` を指定しない
