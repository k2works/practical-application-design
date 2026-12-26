---
type: Playbook
title: "Heroku デモ環境セットアップ手順書"
description: "販売管理システムを demo プロファイル（H2）のまま Heroku へ手元から配備し、関係者が触るデモ環境を作る・更新する・止める手順。"
tags: [operation, playbook, setup, heroku]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-26T06:56:20Z }
sources:
  - id: adr-011
    resource: /adr/011-heroku-demo-environment.md
    title: "ADR-011"
---

# Heroku デモ環境セットアップ手順書

## 概要

| 項目 | 内容 |
| :--- | :--- |
| アプリ名 | `b-sales-management-demo` |
| プロファイル | `demo`（H2 のメモリ DB） |
| dyno | Eco（512 MB）、web 1 つ、region `us`、stack `container` |
| 配備 | 手元の Gulp タスク `deploy:demo` |
| Config Vars | `SPRING_PROFILES_ACTIVE`、`SALES_INITIAL_PASSWORDS_SENMU`、`SALES_INITIAL_PASSWORDS_STAFF`、`JAVA_TOOL_OPTIONS`、`DEMO_REVISION` |
| 費用 | Eco の定額、月 5 USD（アカウントの全 Eco dyno に共通） |

`demo` プロファイルは、架空のサンプル商品を起動のたびに用意します（手元で起動した開発環境も同じです）。安全な設定（初期パスワードをログに出さない、Cookie を HTTPS だけで送る）はプロファイルが持ちます。IT1 で `dev` のまま作った環境は、`deploy:demo:setup` をもう一度実行して `demo` に切り替えます（古い Config Vars は残っても害はありません）。商品を登録しなくても、検索と販売を試せます。定義は `apps/sales-management/src/main/resources/db/seed/dev/` にあります。

`demo` プロファイルだけは、業務を再現した架空のマスタも用意します（`db/seed/demo/`。手元の開発環境の `dev` には入りません）。実在の氏名・電話番号・メールは使っていません（電話は `090-0000-xxxx`、メールは `example.com`）。

| 種類 | 入るもの |
| :--- | :--- |
| 顧客 | 最終消費者 12 人（会員番号つきと電話だけの人。工藤さんと小林さんは同じ電話番号で、重複の候補のデモに使えます）、事業者 2 社 |
| 仕入先 | 3 社 |
| 商品 | 14 品（サンプルの 6 品に、焼き豚・ポークソーセージ・生ハム・詰め合わせ・ミートローフ・ポテトサラダ・豚の角煮・ハンバーグを足したもの）。直営小売の単価つき |
| EC 商品の対応 | 3 件（アプリの起動時に、EC 商品の対応の登録の手続きを通して入ります） |
| EC 注文 | 2 件。1 件は、電話が顧客の青木さんと一致する取込済の注文（顧客統合で、候補に青木さんが出ます）。もう 1 件は、対応表に無い EC 商品を含む保留の注文（EC 商品の対応で登録すると、取込済になります）。注文番号が同じなら取り込まないので、再起動しても増えません |

デモ中に新しく登録する商品と顧客の番号は、入れたものの続きから採番します。

| 商品 | 単価（税抜） |
| :--- | :--- |
| ロースハム | 1,200 円 |
| あらびきウインナー | 580 円 |
| 厚切りベーコン | 650 円 |
| 手作りコロッケ | 120 円 |
| メンチカツ | 180 円 |
| 味付けカルビ | 980 円 |

ログインの画面では、「利用者を選ぶ」から `senmu`（専務）と `staff`（店舗スタッフ）を選べます。選ぶと、ID とパスワードが入ります（最初は `staff`）。

> **注意**：URL は誰でも開けて、入力済みの値のまま**誰でもログインできます**。本物の顧客、従業員、取引のデータを入れないでください。データは再起動（1 日 1 回以上、配備、スリープ）で初期状態に戻ります。

見られるのは、稼働の確認（`/actuator/health`）と、ログイン（`/login`）、店頭販売の画面（`/retail-sales`）と商品登録の画面（`/products/new`）、利用者と権限の画面（`/users`、`/permissions`）です。店舗スタッフは検索と販売の確定を、専務は商品の登録と利用者の管理を試せます（IT2）。IT1 より前に作った環境では Config Vars が足りないため、配備の前に `deploy:demo:setup` をもう一度実行します。

> **注意**：続けて 5 回失敗すると、15 分ロックします。専務は利用者の画面でロックを解除できます。URL を知る人は `senmu` もロックできます。そのときは 15 分待つか、`deploy:demo:restart` で戻します。初期パスワードは、作られた長い値のまま使ってください（よくある弱い値は、起動時に拒否します）。

画面の入力済みをやめるときは、`SALES_LOGIN_PREFILL_GIVEN_PASSWORD` を `false` にします。公開済みのパスワードは、`SALES_INITIAL_PASSWORDS_STAFF` を削除してから `deploy:demo:setup` を実行して作り直します。

## 1. 前提条件

| もの | 確かめ方 |
| :--- | :--- |
| Heroku のアカウントと Eco の契約 | Heroku の Billing で Eco dynos plan が有効 |
| Heroku CLI | `heroku --version` |
| Docker（buildx を含む） | `docker buildx version` |
| Node.js と依存 | リポジトリのルートで `npm install` 済み |

ログインは対話のため、人が通常のターミナルで行います。以降のコマンドは PowerShell で実行します。
アプリの URL は、リポジトリの `README.md` の Demo バッジと、`deploy:demo:status` で確かめます。URL は公開しているため、ログインのパスワードは公開の文書に書きません。

```bash
heroku login
heroku container:login
```

## 2. 初回のセットアップ

リポジトリのルートで実行します。

```bash
npx gulp deploy:demo:setup
```

アプリの作成、Config Vars の設定、初期パスワードの作成、メモリのログの有効化を行います。2 回目以降は作成を飛ばし、設定済みのパスワードは変えません。アプリ名などは `.env` の `DEMO_*` で変えられます。

初期パスワードは画面に出ません。必要なときに、権限のある人が読みます。

```bash
heroku config:get SALES_INITIAL_PASSWORDS_SENMU -a b-sales-management-demo
```

利用者 ID は `senmu`（専務）と `staff`（店舗スタッフ）です。

## 3. 配備

変更をコミットし、`apps/sales-management` で `./gradlew check` が成功することを確かめてから配備します。

```bash
npx gulp deploy:demo
```

`build` → `push` → `release` の順に行います。作業ツリーに変更があると止まります。配備したコミットは、Config Vars の `DEMO_REVISION` に残ります。

## 4. 確認

```bash
npx gulp deploy:demo:status   # dyno、release、プロファイル、コミット、URL、稼働の確認
npx gulp deploy:demo:open     # ブラウザで稼働の確認を開く
npx gulp deploy:demo:logs     # ログ（Ctrl+C で止める）
```

| 確かめること | 期待する結果 |
| :--- | :--- |
| 稼働の確認 | `200` と `"status":"UP"` |
| ログイン | `/retail-sales` を開くと `/login` に移り、入力済みの値のまま `staff` でログインできる |
| プロファイル | `demo` だけ |
| ログ | R14、R15（メモリ不足）が出ていない。`sample#memory_total` が 450 MB 以下 |

## 5. 操作

| コマンド | 内容 |
| :--- | :--- |
| `npx gulp deploy:demo:restart` | 再起動して、データを初期状態に戻す |
| `npx gulp deploy:demo:stop` | dyno を 0 にする（公開と時間の消費を止める） |
| `npx gulp deploy:demo:start` | dyno を 1 に戻す |

### 記録の内容をログで確かめる

記録を参照する画面がないものは、SQL のログを一時的に出して確かめます。監査ログを確かめるときは、下の例の `SALES_DATASOURCE` を `SECURITY_DATASOURCE` に変え、「監査Mapper」の行を読みます。データは H2 のメモリ上にあり、外から接続できないためです。設定と削除のたびに再起動し、データは初期状態に戻ります。

```bash
heroku config:set LOGGING_LEVEL_COM_EXAMPLE_SALESMANAGEMENT_SALES_DATASOURCE=DEBUG -a b-sales-management-demo
# 画面で操作してから、ログを読む（売上の場合は「売上Mapper」の行の Parameters と Updates）
npx gulp deploy:demo:logs
heroku config:unset LOGGING_LEVEL_COM_EXAMPLE_SALESMANAGEMENT_SALES_DATASOURCE -a b-sales-management-demo
```

確かめ終えたら、必ず削除します。

## 6. ロールバック

```bash
heroku releases -a b-sales-management-demo
heroku rollback v<番号> -a b-sales-management-demo
```

## 7. 削除

取り消せないため、タスクにしていません。人が確かめてから実行します。

```bash
heroku apps:destroy -a b-sales-management-demo --confirm b-sales-management-demo
```

## 8. よくあるつまずき

| 症状 | 原因と対処 |
| :--- | :--- |
| `heroku login` が `HEROKU_NONINTERACTIVE_LOGIN` で失敗する | 対話できる端末（PowerShell など）で実行する |
| Git Bash で、タスクが「ログインしていません」で止まる | ログイン済みでも起きることがある。PowerShell で実行する |
| `docker push` が `unsupported` で失敗する | `docker build` で作り直さず、`deploy:demo:build` を使う |
| `push` が認証で失敗する | `heroku container:login` をしていない |
| 起動で `ClassNotFoundException: org.h2.Driver` | `runtime` のイメージを送った。`demo` のステージで作る |
| ログに `Error R14` | `JAVA_TOOL_OPTIONS` のヒープを確かめる |
| 起動の警告に「H2 が Flyway の確認済みの版より新しい」 | 既知の警告。移行は成功する |
