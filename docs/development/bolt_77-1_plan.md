---
type: Plan
title: "Bolt 77-1 ステップ計画 - テストと型の低の持ち越し（IT17）"
description: "IT18 の Bolt 77-1。IT17 のレビューの、テストと型の低の指摘を返す。画面の表示は変えない。"
tags: [plan, bolt]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-18T11:11:00Z }
sources:
  - id: iteration-plan-18
    resource: /development/iteration_plan-18.md
    title: "IT18 Bolt 計画"
  - id: review-17
    resource: /review/sales-management_it17_review_20261218.md
    title: "IT17 コードレビュー"
verified:
  - { by: human:k2works, at: 2026-12-18T11:51:43Z }
---

# Bolt 77-1 ステップ計画 - テストと型の低

## ゴール

次の変更を楽にするために、低の指摘を返す。画面の表示は変えない。

## 決め

| # | 指摘 | 直し方 | 確かめ方 |
| :--- | :--- | :--- | :--- |
| 1 | 歳暮の一言を出す判定がテンプレートにある | 応答の `december` を `seasonNote`（12 月を含み、表に行がある）にする | 応答のテスト（先に赤） |
| 2 | ドメインの Javadoc に画面の言葉がある | 顧客別の集計の型と `集計期間` の Javadoc を、業務の言葉にする | 差分の目視 |
| 3 | 応答の引数が多い | 紐づけ率の 4 つを `紐づけ率の表示` にまとめる（11 個を 8 個に） | 画面のテストを書き換えずに緑 |
| 4 | 販路を書き換える SQL がテストに重複 | `販売の仕込み.卸売にする` にまとめる | 既存のテストが緑 |
| 5 | PostgreSQL に「顧客がいない」内訳の例がない | `PostgresSalesSummaryTest` に足す | `postgresTest` |
| 6 | 12 月・11 月の日付が手書き（T82） | `重ならない日付.次の(月)` を足し、手書きの 3 件を移す | 画面のテストが緑 |

2 つの集計の型の重複は、直しません（同じ形の 3 つ目が来たら）。

## ステップ

- [x] 1. 計画を書く（本書）
- [x] 2. 赤：`seasonNote` の応答のテスト
- [x] 3. 緑と、表の 2〜6
- [x] 4. `check`・`postgresTest` を通し、結果を記入してコミットする

## 結果

2026-12-18 に完了。`check`・`postgresTest`・`e2eTest` 成功、SonarQube の Quality Gate は PASS。

| 表の行 | 結果 |
| :--- | :--- |
| 1 | `顧客別の応答Test`（歳暮の一言は、12 月を含む期間で表に行があるときだけ出す）。赤はコンパイルの失敗で確かめた |
| 2 | 8 つのドメインの型の Javadoc を直した |
| 3 | `紐づけ率の表示` にまとめた。画面テストは書き換えていない。応答のテストは `rate().countChange()` に直した |
| 4 | `販売の仕込み.卸売にする` |
| 5 | `PostgresSalesSummaryTest`（顧客がいない期間の内訳は、どちらも 0 人） |
| 6 | `重ならない日付.次の(月)`。12 月の 2 件と 11 月の 1 件を移した |

T75（IDE のネイティブ実行で案内のテストを確かめる）は、人の作業で、未実施です。
