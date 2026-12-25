---
type: Playbook
title: "Heroku デモ環境セットアップ手順書"
description: "会計システムを demo プロファイル（H2）で Heroku へ手元から配備し、関係者が触るデモ環境を作る・更新する・止める手順。"
tags: [operation, playbook, setup, heroku]
status: draft
generated: { by: claude-code/claude-opus-5-6, at: 2026-12-25T10:36:27Z }
sources:
  - id: adr-011
    resource: /adr/011-heroku-demo-environment.md
    title: "ADR-011"
---

# Heroku デモ環境セットアップ手順書

## 概要

| 項目 | 内容 |
| :--- | :--- |
| アプリ名 | `d-accounting-demo` |
| プロファイル | `demo`（H2 のメモリ DB） |
| dyno | Eco（512 MB）、web 1 つ、region `us`、stack `container` |
| 配備 | 手元の Gulp タスク `deploy:demo` |
| Config Vars | `SPRING_PROFILES_ACTIVE`、`ACCOUNTING_INITIAL_PASSWORDS_KEIRI`、`ACCOUNTING_INITIAL_PASSWORDS_SEKININ`、`JAVA_TOOL_OPTIONS`、`DEMO_REVISION` |
| 費用 | Eco の定額（アカウントの全 Eco dyno に共通）。稼働時間の枠も、ほかのデモ環境と共有する |

利用者 ID は `keiri`（経理担当者）と `sekinin`（管理部門の責任者）です。

> **注意**：URL は誰でも開け、`keiri` の利用者 ID とパスワードはログインの画面に入力済みなので、誰でもログインして操作できます。本物の取引のデータを入れないでください。データは再起動（1 日 1 回以上、配備、スリープ）で初期状態に戻ります。

## 1. 前提条件

| もの | 確かめ方 |
| :--- | :--- |
| Heroku のアカウントと Eco の契約 | Heroku の Billing で Eco dynos plan が有効 |
| Heroku CLI | `heroku --version` |
| Docker（buildx を含む） | `docker buildx version` |
| Node.js と依存 | リポジトリのルートで `npm install` 済み |

ログインは対話のため、人が通常のターミナルで行います。

```bash
heroku login
heroku container:login
```

## 2. 初回のセットアップ

リポジトリのルートで実行します。

```bash
npx gulp deploy:demo:setup
```

アプリの作成、Config Vars の設定、初期パスワードの作成、メモリのログの有効化を行います。2 回目以降は作成を飛ばし、設定済みのパスワードは変えません。

初期パスワードは、タスクの出力には出ません。`keiri` の値はログインの画面に入力されます。`sekinin` の値は画面に出ないので、必要なときに、権限のある人が読みます。公開の文書には書きません。

```bash
heroku config:get ACCOUNTING_INITIAL_PASSWORDS_SEKININ -a d-accounting-demo
```

## 3. 配備

変更をコミットし、`apps/accounting` で `./gradlew check` が成功することを確かめてから配備します。

```bash
npx gulp deploy:demo
```

`build` → `push` → `release` の順に行います。作業ツリーに変更があると止まります。配備したコミットは、Config Vars の `DEMO_REVISION` に残ります。

## 4. 確認

```bash
npx gulp deploy:demo:status   # dyno、release、プロファイル、コミット、URL、稼働の確認
npx gulp deploy:demo:logs     # ログ（Ctrl+C で止める）
```

| 確かめること | 期待する結果 |
| :--- | :--- |
| 稼働の確認 | `200` と `"status":"UP"` |
| ログイン | `/journals/new` を開くと `/login` に移り、入力済みのまま「ログイン」を押すと入れる |
| プロファイル | `demo` だけ |
| ログ | R14、R15（メモリ不足）が出ていない |

## 5. 操作

| コマンド | 内容 |
| :--- | :--- |
| `npx gulp deploy:demo:restart` | 再起動して、データを初期状態に戻す |
| `npx gulp deploy:demo:stop` | dyno を 0 にする（公開と時間の消費を止める） |
| `npx gulp deploy:demo:start` | dyno を 1 に戻す |

## 6. ロールバック

```bash
heroku releases -a d-accounting-demo
heroku rollback v<番号> -a d-accounting-demo
```

## 7. 削除

取り消せないため、タスクにしていません。人が確かめてから実行します。

```bash
heroku apps:destroy -a d-accounting-demo --confirm d-accounting-demo
```

## 8. よくあるつまずき

| 症状 | 原因と対処 |
| :--- | :--- |
| タスクが「ログインしていません」で止まる | Git Bash では、ログイン済みでも起きることがある。PowerShell で実行する |
| `docker push` が `unsupported` で失敗する | `docker build` で作り直さず、`deploy:demo:build` を使う |
| `push` が認証で失敗する | `heroku container:login` をしていない |
| 起動で `ClassNotFoundException: org.h2.Driver` | `runtime` のイメージを送った。`demo` のステージで作る |
| ログに `Error R14` | `JAVA_TOOL_OPTIONS` のヒープを確かめる |
