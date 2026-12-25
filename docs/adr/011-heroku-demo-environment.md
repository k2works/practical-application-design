---
type: ADR
title: "ADR-011: 関係者が触るデモ環境は Heroku に作る"
description: "demo プロファイル（H2）のアプリケーションを、手元から Heroku へ配備する決定。本番の構成は変えない。"
tags: [adr, infrastructure, operation]
status: draft
generated: { by: claude-code/claude-opus-5-6, at: 2026-12-25T10:36:27Z }
sources:
  - id: adr-009
    resource: /adr/009-h2-for-development-and-acceptance-tests.md
    title: "ADR-009"
---

# ADR-011: 関係者が触るデモ環境は Heroku に作る

日付: 2026-12-25

## ステータス

承認済み（開発者の指示。case-1/take-1 と同様の構成にする）

## コンテキスト

関係者がブラウザで触って確かめる場が要ります。AWS にはまだ環境を作りません。販売管理（case-1/take-1）では、同じ目的で Heroku を使っています。

## 決定

- デモ環境を Heroku（Container Registry、Eco dyno 1 つ、region `us`）に作ります。アプリ名は `d-accounting-demo` です。
- アプリケーションは `demo` プロファイル（H2 のメモリ DB）で動かします。本番の成果物に H2 と Flyway を足したイメージを使います。
- 配備は手元の Gulp タスク（`deploy:demo`）で行います。GitHub に Heroku の鍵を置きません。
- 初期パスワードはランダムに作り、Heroku の Config Vars だけに置きます。
- 関係者がすぐ試せるように、ログインの画面に `keiri`（経理担当者）の利用者 ID と初期パスワードを入力しておきます（2026-12-25 に開発者が決定。販売管理のデモと同じ方式）。入力するのは `demo` と `dev` のプロファイルだけです。`sekinin`（責任者）のパスワードは画面に出しません。

## 影響

**良い影響**

- AWS の準備を待たずに、関係者に見せられます。

**悪い影響と対策**

| 影響 | 対策 |
| :--- | :--- |
| URL を知る人は、誰でも `keiri` でログインして操作できる | 本物の取引のデータを入れない。データは再起動で初期状態に戻る。止めるときは `deploy:demo:stop` |
| ログインの失敗によるロックがまだ無い（IT2 で作る） | `sekinin` の初期パスワードは、作られた長い値のまま使う |
| データは再起動で消える | デモ用と割り切る |
| H2 で動いても PostgreSQL で動かないことがある | CI の `postgresTest` を続ける（ADR-009） |
| push で自動配備されない | 配備の手順を[手順書](../operation/heroku_demo_setup.md)に定める |

## コンプライアンス

- デモ環境のプロファイルは `demo` だけにする（安全な設定は `DemoProfileTest` で確かめる）
- 本番の成果物（`runtime` のイメージ）に H2 が無い
- 明示して許した環境のほかは、ログインの画面にパスワードを出さない（`デモ環境の入力済みTest`、`公開する環境の未入力Test`）
- パスワードと Heroku の鍵が、リポジトリとログに無い
