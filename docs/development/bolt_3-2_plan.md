---
type: Plan
title: "Bolt 3-2 ステップ計画 - ログインとセッション"
description: "IT1 の Bolt 3-2（US-22 の一部）。Spring Security を入れ、ログイン画面、停止者の拒否、CSRF、セッションを作り、未ログインで店頭販売を開けないようにする手順。"
tags: [plan, bolt]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-14T00:00:00Z }
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画"
  - id: non-functional
    resource: /design/non_functional.md
    title: "非機能要件"
  - id: frontend
    resource: /design/architecture_frontend.md
    title: "フロントエンドアーキテクチャ"
---

# Bolt 3-2 ステップ計画 - ログインとセッション

## ゴール

ログインしないと業務の画面と API を使えません。専務と店舗スタッフが、初期パスワードでログインできます。

| 項目 | 内容 |
| :--- | :--- |
| 時期 | IT1 の 2/1（半日以内。超える場合は、画面の枠を `3-2-1` に分ける） |
| ゲート | 密 |
| 承認が必要な操作 | 認証、ライブラリの追加、新規ファイル |

## 範囲

| 含める | 含めない（担当） |
| :--- | :--- |
| ログイン、ログアウト、停止者の拒否（US-22） | 初回パスワード設定、5 回失敗のロック、監査の記録（IT2） |
| 未ログインの遮断、CSRF、セッション | 役割による操作の制限（US-24、IT2） |
| ログイン画面（S-01）と、中身の無い店頭販売の画面 | 店頭販売の島（6-4） |

## 作り方（承認の対象）

| 項目 | 内容 |
| :--- | :--- |
| ライブラリ | `spring-boot-starter-security`、`spring-boot-starter-thymeleaf`、`spring-security-test`（版は Spring Boot に従う）。Bootstrap は画面を作り込むときに入れる |
| 認証 | フォームログイン。利用者を読む処理は `security.datasource`、「ログインできる利用者か」の判断は `security.domain` |
| パスワード | bcrypt（Bolt 1-4 で保存した形式） |
| 未ログイン | 画面は `/login` へ移す。`/api/**` は 401 を返す（移さない） |
| 公開する URL | `/login`、静的ファイル、`/actuator/health` だけ。ほかはすべて認証が必要 |
| CSRF | 有効。画面はフォームのトークン、API はヘッダー |
| セッション | サーバーのメモリ。ログインで ID を変える。Cookie は `HttpOnly`、`SameSite=Lax`、`Secure`（`dev` の手元では外す） |
| 有効期間 | 無操作 8 時間。端末の種類で分ける（事務は 30 分）のは IT2 |
| 失敗の表示 | 理由（ID が無い、パスワード違い、停止）を区別せず、同じ文を出す |

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. 認証 ※認証とライブラリの承認
  - [x] 1.1 ログインできる、違うパスワードと停止者は拒否される、のテストを書き、失敗を確認する
  - [x] 1.2 利用者の読み込みと Spring Security の設定を作る
- [x] 2. 遮断と画面 ※承認
  - [x] 2.1 未ログインは画面が `/login` へ移り、API が 401、トークンの無い更新が 403、のテストを書く
  - [x] 2.2 ログイン画面と、空の店頭販売の画面を作る
  - [x] 2.3 未ログインのシナリオの `@wip` を外し、ログインの E2E（タブレットの大きさ）を 1 本足す
- [x] 3. 完了の確認と記録 ※承認
  - [x] 3.1 `check`、`postgresTest`、`e2eTest` を実行する
  - [x] 3.2 手順書に画面の確かめ方を足し、結果を本書に記録する

コミットは、ステップごとに分けます。push とデモ環境への配備はしません（指示があれば行います）。

## 完了の判定

- [x] 未ログインで `/retail-sales` を開くと、ログイン画面になる（デモ項目の 3 つ目）
- [x] 専務と店舗スタッフがログインでき、停止された利用者はログインできない
- [x] トークンの無い更新は拒否される
- [x] パスワードがログに出ない

## 結果（2026-12-14 実施）

| 確認 | 結果 |
| :--- | :--- |
| `check`、`e2eTest`、`postgresTest` | 成功した。E2E は Chromium と WebKit でログインとログアウトを通した |
| デモ用のイメージを手元で起動 | 未ログインは `/login` へ移り、API は 401。Cookie は `Secure; HttpOnly; SameSite=Lax`。ログにパスワードは出ない |
| `acceptanceWip` | 残る 2 シナリオはログインを通り、商品の登録（404）で失敗する |
| CI と Heroku への配備 | していない |

**計画との違い**

- テストの依存は、`spring-security-test` ではなく `spring-boot-starter-security-test` と `spring-boot-starter-webmvc-test` にしました（Spring Boot 4 の分け方）。
- ログアウトの後の画面（`/login?logout`）が開けない不具合を E2E で見つけ、テストを足して直しました。
- デモ環境の Config Vars に、`SALES_SESSION_COOKIE_SECURE` と `SERVER_FORWARD_HEADERS_STRATEGY` を足しました。配備の前に `deploy:demo:setup` が要ります。
- 画面の利用者の表示は、氏名ではなくログイン ID です。

## AI の仮定

| # | 仮定 | 違う場合の影響 |
| :--- | :--- | :--- |
| 1 | ログインの後は、店頭販売の画面へ移る | 遷移 |
| 2 | ロックと監査が無い間、デモ環境には長いランダムな初期パスワードだけを置く（今の設定のまま） | ロックを IT1 に前倒しする |

## リスク

| リスク | 対策 |
| :--- | :--- |
| デモ環境にログイン画面を出すと、総当たりを受ける（ロックは IT2） | 仮定 2。弱いパスワードに変えない。不安なら、IT2 まで配備しないか止める |
| 半日で終わらない | 画面の枠を `3-2-1` に分ける |
| 追加する依存に脆弱性がある | CI の依存の検査で確かめる |
