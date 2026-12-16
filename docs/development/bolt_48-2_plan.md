---
type: Plan
title: "Bolt 48-2 ステップ計画 - 土台の返済"
description: "IT8 の Bolt 48-2。集計の分離レベルを PostgreSQL で確かめ、日時の書式・取消日時の範囲条件・税込の式の重複を返す。"
tags: [plan, bolt]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-16T13:43:57Z }
sources:
  - id: iteration-plan-8
    resource: /development/iteration_plan-8.md
    title: "IT8 Bolt 計画"
  - id: review
    resource: /review/sales-management_it7_review_20261217.md
    title: "IT7 コードレビュー"
verified:
  - { by: human:k2works, at: 2026-12-16T21:44:02Z }
---

# Bolt 48-2 ステップ計画 - 土台の返済

## ゴール

IT7 のレビューで持ち越した低優先の指摘を返し、集計の分離レベルが PostgreSQL で効いていることを確かめる（T35）。振る舞いは変えない。

| 項目 | 内容 |
| :--- | :--- |
| 確認 | まとめて（goal の実行中のため、IT8 の承認は最後にまとめて受ける）。スキーマの変更なし |
| 対象 | (1) 集計の照会が、PostgreSQL の実際の接続で REPEATABLE READ になっている。(2) CSV の日時の書式を `CSVの文字` に 1 つにする。(3) 取消日時の絞り込みを、索引が効く半開区間にする。(4) 税込の式を SQL の部品にまとめる |
| 範囲外 | 日付の読みの共通化（画面ごとにエラー文言が違うため、まとめない。判断として残す） |
| 完了の確認 | PostgreSQL のテストが通る。既存のテストがすべて通る。CSV の出力は変わらない |

## ステップ

- [x] 1. テスト（赤）：PostgreSQL で、集計の照会の中の接続が `repeatable read` であることを確かめるテスト（現状でも通る見込み。保証を確かめる目的のため、赤にならない場合は注記する）
- [x] 2. 日時の書式を `CSVの文字.日時` にまとめ、監査ログと販売ごとの明細の CSV が使う（既存のテストが保護する）
- [x] 3. 取消日時の範囲を `>= 開始` かつ `< 終了の翌日` にする。境界（終了日の 23:59:59 と翌日 0:00）のテストを PostgreSQL に足す
- [x] 4. 税込の式を `<sql>` の部品にする
- [x] 5. ゲートと Sonar
- [x] 6. マニュアル・付録 B の確認（T33）：変更なしの見込み

## 結果

- 集計の照会が PostgreSQL の実際の接続で `repeatable read` になることを、売上リポジトリへの spy で `SHOW transaction_isolation` を読んで確かめるテストにした。分離レベルを外すと落ちることも確かめた（変更は元に戻した）。
- 日時の書式を `CSVの文字.日時` にまとめた。監査ログの応答の Javadoc を、画面・API は T 区切り、CSV は空白区切りに直した。
- 取消日時を半開区間（`>= 開始` かつ `< 終了の翌日`）にし、23:59:59 は入り、翌日 0:00 は入らない境界を PostgreSQL のテストにした。`<` は XML で `&lt;` と書く必要があり、最初に書き忘れて全テストが起動しなかった（修正済み）。
- 税込の式を `<sql id="税込の金額">` の部品にした。
- 日付の読みの共通化は、画面ごとにエラーの文言が違うため、しなかった（判断として残す）。
- ゲートと Sonar の Quality Gate は PASS。マニュアルと付録 B は変更なし（振る舞いが変わらないため）。
