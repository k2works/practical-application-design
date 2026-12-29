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

利用者 ID は `keiri`（経理担当者）と `sekinin`（管理部門の責任者）です。照会だけの `zeirishi`（税理士）と `shacho`（社長）は起動時に作り、ログインの画面の「ほかの利用者で試す」から選びます（パスワードは起動のたびに変わります）。

> **注意**：URL は誰でも開け、`keiri`・`zeirishi`・`shacho` の利用者 ID とパスワードはログインの画面で入力できるので、誰でもログインして操作できます。本物の取引のデータを入れないでください。データは再起動（1 日 1 回以上、配備、スリープ）で初期状態に戻ります。

## 1. 前提条件

| もの | 確かめ方 |
| :--- | :--- |
| Heroku のアカウントと Eco の契約 | Heroku の Billing で Eco dynos plan が有効 |
| Heroku CLI | `heroku --version` |
| Docker（buildx を含む） | `docker buildx version` |
| JDK 25 | `java -version`。イメージを作る前に `check` を実行するため |
| テスト用のブラウザ | `apps/accounting` で `./gradlew installBrowsers` 済み（画面のテストを実行する場合） |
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
| デモデータ | 試算表（`/trial-balance`）で 2026 年 4 月から 12 月までを選ぶと、借方と貸方の合計が一致している。ログに「デモデータを登録しました」が出ている |
| ログ | R14、R15（メモリ不足）が出ていない |

## 5. 操作

| コマンド | 内容 |
| :--- | :--- |
| `npx gulp deploy:demo:restart` | 再起動して、データを初期状態に戻す |
| `npx gulp deploy:demo:stop` | dyno を 0 にする（公開と時間の消費を止める） |
| `npx gulp deploy:demo:start` | dyno を 1 に戻す |

### 5.1 入っているデモデータ

起動のたびに、D 社の業務を再現したデータを登録します。画面と同じ処理（下書きの保存、仕訳の確定）を通すので、仕訳番号も残高も、実際の操作でできるものと同じです。データは再起動で初期状態に戻ります（[Bolt 7-1](../development/bolt_7-1_plan.md)）。

| 項目 | 内容 |
| :--- | :--- |
| 会計年度 | 2026 年 4 月から 2027 年 3 月（記帳あり）、2027 年 4 月から 2028 年 3 月（記帳なし。今日が翌年度に入っても入力できるようにする） |
| 勘定科目 | 24 件（現金・預金、売掛金、買掛金、未払金、預り金、仮払・仮受消費税、資本金、売上高、通販売上高、原材料費、外注加工費、給与手当、地代家賃、広告宣伝費、荷造運賃、研究開発費など）。費用には変動費・固定費の区分がある |
| 確定した仕訳 | 117 件。期首残高（資本金と、預金・製品・原材料）、卸売上と売掛金の回収、通販の売上、原料の仕入と買掛金の支払い、給与と預り金の納付、家賃、研究開発費、広告宣伝費と荷造運賃（カード払いと引き落とし）、製造設備の購入と支払い |
| 下書き | なし |
| 取引先 | 2 件（C-001 見本の取り扱い店、S-001 の仕入先）。売掛金と買掛金は取引先が必須。取引先の名前は摘要に書かず、実在の名前は使わない |
| 製品 | なし |

### 5.2 デモの操作例

1. `keiri` でログインし、試算表で 4 月から 12 月までを選ぶ。借方と貸方の合計が一致している
2. 仕訳入力で、起票日を 2026-12-28、摘要を「見本の売上」にし、借方に売掛金 110,000（対象外、取引先は C-001）、貸方に売上高 100,000（課税売上 10 %）と仮受消費税 10,000（対象外）を入れて「保存して確定」を押す。仕訳番号が付き、試算表の 12 月に反映される
3. 貸借をわざと合わせずに確定する。差額が出て、確定できない理由が表示される。試算表の金額は変わらず、下書きが 1 件残る

数字は仮置きです。実在の数字ではなく、税区分は税理士の確認前の仮の値です。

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
| ビルドが `Dependency verification failed` で止まる | 依存を足した・上げたのに、`apps/accounting/gradle/verification-metadata.xml` を更新していない。下の手順で作り直し、差分を確かめてからコミットする |
| 再起動していないのに、入力された値でログインできない | 誰かが `keiri` のパスワードを変えた。`npx gulp deploy:demo:restart` で初期状態に戻す（入力したデータも消える） |
| 画面に入力された値のままでもログインできない | 誰かが続けて 5 回失敗して、ロックされている。15 分待つか、`npx gulp deploy:demo:restart` で初期状態に戻す（入力したデータも消える） |

依存検証（SHA-256）の更新は、依存の追加・更新のたびに行います。

```bash
cd apps/accounting
./gradlew --write-verification-metadata sha256 --continue \
  check e2eTest postgresTest pitest bootJar copyDemoLibs jigReports schemaSpy
```

差分に、頼んでいない依存の追加や、既存の依存のハッシュの変更が無いか見ます。ハッシュが変わっていたら、配布物が差し替えられた可能性があるので、そのままコミットしません。

### 8.1 そのほか

| 症状 | 原因と対処 |
| :--- | :--- |
| タスクが「ログインしていません」で止まる | Git Bash では、ログイン済みでも起きることがある。PowerShell で実行する |
| `docker push` が `unsupported` で失敗する | `docker build` で作り直さず、`deploy:demo:build` を使う |
| `push` が認証で失敗する | `heroku container:login` をしていない |
| 起動で `ClassNotFoundException: org.h2.Driver` | `runtime` のイメージを送った。`demo` のステージで作る |
| ログに `Error R14` | `JAVA_TOOL_OPTIONS` のヒープを確かめる |
