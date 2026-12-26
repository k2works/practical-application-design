---
type: Guide
title: "Heroku デモ環境セットアップ手順書"
description: "C 社 生産管理システムのデモ環境を Heroku に作り、配備し、確かめ、止める手順。"
tags: [operation, heroku, demo]
status: draft
generated: { by: claude-code/2.1.352, at: 2026-12-26T04:59:08Z }
---

# Heroku デモ環境セットアップ手順書

決定と理由は [ADR-009](../adr/009-heroku-demo-environment.md) にあります。

> **状態**：2026-12-25 に作成し、配備しました。アプリの URL は、リポジトリの `README.md` の Demo バッジと `deploy:demo:status` で確かめます。

## 概要

| 項目 | 内容 |
| :--- | :--- |
| アプリ名 | `c-production-management-demo` |
| プロファイル | `demo` |
| DB | 同じコンテナの PostgreSQL 18。再起動で初期状態に戻る |
| dyno | Eco（512 MB）、web 1 つ、region `us`、stack `container` |
| 配備 | 手元の Gulp タスク `deploy:demo` |
| Config Vars | `SPRING_PROFILES_ACTIVE`、`PRODMGMT_INITIAL_PASSWORD_ADMIN`、`JAVA_TOOL_OPTIONS`、`DEMO_REVISION` |
| 費用 | Eco の定額（アカウントの全 Eco dyno に共通）。時間の枠も共通 |

> **注意**：URL は誰でも開けて、入力済みの値のまま**誰でも管理者としてログインできます**。本物の取引先、従業員、取引のデータを入れないでください。

## 1. 前提条件

| もの | 確かめ方 |
| :--- | :--- |
| Heroku のアカウントと Eco の契約 | Heroku の Billing で Eco dynos plan が有効 |
| Heroku CLI | `heroku --version` |
| Docker（buildx を含む） | `docker buildx version` |
| Node.js と依存 | リポジトリのルートで `npm install` 済み |

ログインは対話のため、人が PowerShell で行います。以降のコマンドも PowerShell で実行します。Git Bash では、ログイン済みでも「ログインしていません」で止まることがあります。

```powershell
heroku login
heroku container:login
```

## 2. 初回のセットアップ

リポジトリのルートで実行します。アプリの作成、Config Vars の設定、初期パスワードの作成を行います。2 回目以降は作成を飛ばし、設定済みのパスワードは変えません。

```powershell
npx gulp deploy:demo:setup
```

ログインの画面には、ログイン ID（`admin`）と初期パスワードを入力してあります。値だけが必要なときは、権限のある人が次で読みます。

```powershell
heroku config:get PRODMGMT_INITIAL_PASSWORD_ADMIN -a c-production-management-demo
```

## 3. 配備

変更をコミットし、`apps/production-management` で `./gradlew check` が成功することを確かめてから配備します。作業ツリーに変更があると止まります。

```powershell
npx gulp deploy:demo
```

## 4. 確認

```powershell
npx gulp deploy:demo:status
```

| 確かめること | 期待する結果 |
| :--- | :--- |
| 稼働の確認 | `200` と `"status":"UP"` |
| ログイン | `/masters/products` を開くと `/login` に移り、入力済みの値のまま `admin` でログインできる |
| 製品の登録 | 登録すると、製品コードが付いて一覧に出る |
| 受注の登録 | 架空の顧客（卸売 A 社か B 社）を選んで登録すると、受注番号が付く |
| ロットの作成 | 「受注残・不足数」に受注の不足数が出て、ロットを作ると 0 になる |
| 計画の確定 | ロットに予定日と設備を入れて週の計画を確定すると、第 1 版が残り、ロットが「指示済」になる |
| 工程の実績 | 生産指示から 3 つの工程の完了を順に登録すると、前の工程が終わるまで次は入力できず、最後にロットが「仕上完了」になる |
| 検査と製品在庫 | 「検査」から合格数を登録すると、「製品在庫」の在庫数と引当済に載り、「受注残・不足数」からその製品が消える |
| ログ（`deploy:demo:logs`） | R14、R15（メモリ不足）が出ていない |

最初の配備（2026-12-25）では、稼働の確認、未ログインの遮断、誤ったパスワードの拒否、移行の成功を確かめました。メモリは起動の後で約 360 MB でした。同じ日の 2 回目の配備で、入力済みの値のままログインし、製品を登録できることを確かめました。2026-12-26 の配備では、受注を登録すると受注番号が付くことと、過去の納品指定日を断ることを確かめました。同じ日の 2 回目の配備では、100 個の受注の不足数が 100 と表示され、ロットを作ると、番号と 3 つの工程が付いて不足数が 0 になることを確かめました。3 回目の配備では、3 つの工程に予定日と設備を入れて計画を確定すると、第 1 版が残り、ロットが「指示済」になることを確かめました。4 回目の配備では、3 つの工程の完了を順に登録し、ロットが「仕上完了」になることを確かめました。5 回目の配備では、100 個を合格にすると、製品在庫が 100 個、引当済が 100 個になり、不足数の一覧からその製品が消えることを確かめました。6 回目の配備では、製品の登録から納品までを通し、納期を過ぎる出荷日に警告が出ることと、納品すると製品在庫が 0 個になり、受注残から消えることを確かめました。Bolt 2-1 の配備では、入力済みの値でログインできることと、パスワードの画面が開くことを確かめました。続けて 5 回間違えると、管理者は 1 分間ログインできません。Bolt 2-2 の配備では、「利用者」の一覧、登録、変更の画面が開くことと、入力済みの管理者の変更が断られることを確かめました。登録した利用者は、再起動すると消えます。

### 業務データと、操作の例

起動のたびに、架空の業務データを入れます（[Bolt 1-7](../development/bolt_1-7_plan.md)）。日付は起動した日を基準にするので、いつ開いても今日の作業があります。操作を試した後は、`npx gulp deploy:demo:restart` で初めの状態に戻ります。

入力済みの管理者（`admin`）は、すべての業務を使えます。ログイン ID だけを替えると、役割ごとの画面になります。パスワードは入力済みのまま使えます。

| ログイン ID | 役割 | 試せること |
| :--- | :--- | :--- |
| `sales` | 営業 | 受注の登録 |
| `planner` | 生産管理課 | ロットの作成、計画の確定、出荷の指示、納品実績の登録 |
| `factory` | 製造課 | 今日の生産指示と、工程の完了の登録 |
| `inspector` | 品質管理課 | 検査の登録 |
| `president` | 社長 | 使える画面はまだない（進捗と指標は、後の Bolt で作る） |

`admin` のまま、次の順に開くと、受注から納品までを見せられます。

| 順 | 画面 | 見るもの | 操作 |
| :--- | :--- | :--- | :--- |
| 1 | 受注残・不足数 | 5 つの製品が不足している。X 社の 2 つは小さな数量で納期が近い | ロットを作り、不足数が 0 になる |
| 2 | 生産計画 | 先週は第 2 版まである。X 社の割り込みで確定し直した | 来週を開き、計画を確定する |
| 3 | 生産指示 | 今日の作業が 4 つある | 完了を登録する |
| 4 | 検査 | 2 つのロットが検査を待っている | 合格数を登録し、製品在庫が増える |
| 5 | 出荷指示 | 2 件が出荷を待っている。1 件は今日出しても納期を過ぎる | 警告を確かめて、出荷を指示する |
| 6 | 納品実績 | 出荷を指示したものが並ぶ | 納品を登録し、製品在庫が減る |

## 5. 操作

| コマンド | 内容 |
| :--- | :--- |
| `npx gulp deploy:demo:restart` | 再起動して、データを初期状態に戻す |
| `npx gulp deploy:demo:stop` | dyno を 0 にする（公開と時間の消費を止める） |
| `npx gulp deploy:demo:start` | dyno を 1 に戻す |
| `npx gulp deploy:demo:open` | ブラウザで稼働の確認を開く |

## 6. ロールバック

```powershell
heroku releases -a c-production-management-demo
heroku rollback v<番号> -a c-production-management-demo
```

## 7. 削除

取り消せないため、タスクにしていません。人が確かめてから実行します。

```powershell
heroku apps:destroy -a c-production-management-demo --confirm c-production-management-demo
```
