---
type: Report
title: "IT20 コードレビュー - ギフトセット構成の登録"
description: "IT20（Bolt 81-1〜83-1）の 5 視点のレビューの統合結果と、対応の方針。"
tags: [review, it20]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-19T09:30:55Z }
sources:
  - id: iteration-plan-20
    resource: /development/iteration_plan-20.md
    title: "IT20 Bolt 計画"
verified:
  - { by: human:k2works, at: 2026-12-19T10:13:19Z }
---

# IT20 コードレビュー

## レビュー対象

コミット範囲 `8fa7dacb..a44d6909` の `apps/sales-management` と `docs/`。programmer・tester・architect・technical-writer・user-representative の 5 視点。

## 総合評価

受入条件 6 件は形として満たしていました。版の日付が DB の時刻で付くことと、同時の操作で温度帯がずれることの 2 つは、直さないと業務の記録と安全に影響するので、直しました。

## 対応したもの

| # | 指摘（重要度） | 指摘元 | 対応 |
| :--- | :--- | :--- | :--- |
| 1 | 版の作成日時が DB の時刻で、販売日（アプリの時計）と比べている。テストは日付の判定を通らずに緑になる（高） | architect、tester、programmer | アプリの時計で付ける。時計の日付で付くことと、後入力が販売日の版になることをテストにした |
| 2 | 構成の変更と構成商品の温度帯の変更が同時だと、セットの温度帯がずれる（高） | architect、programmer、tester | 温度帯を読む前に商品の行を押さえる。PostgreSQL で同時に動かすテストが、直す前は失敗することを確かめた。同じセットの 2 つの構成商品が同時に変わる場合は、テストがない |
| 3 | 同じ商品が 2 行だと 500 になる（低） | architect、programmer、tester | 業務ルール違反にした |
| 4 | マニュアルが「中身」、画面が「構成」。メッセージの説明がない（高・中） | technical-writer | 画面の言葉にそろえ、説明を足した |
| 5 | 選べない区分の理由が出ない、一覧の単価に桁区切りがない（中・低） | user-representative、technical-writer | 欄の見出しに書き、「3,000 円/セット」にした |
| 6 | 画面テストの確認が緩い。並べ替え、下げる向きの追随、販売終了を含むセットの販売がない（中） | tester | 確認を絞り、テストを足した |

## 対応しなかったもの（次の判断に回す）

| 指摘 | 指摘元 | 理由と行き先 |
| :--- | :--- | :--- |
| 同じ日に構成を変えると、朝に売った分も新しい版になる | user-representative | 承認済みの決め（販売した日の終わりの版）。専務に確かめる |
| 登録と構成の画面で、価格と参考原価を並べて見たい。版の一覧に日時と登録者がほしい | user-representative | 画面の提案。次の計画で判断する |
| 候補の絞り込み（繁忙期の誤入力） | user-representative | 同上。去年の候補の品目数を専務に聞く |
| 構成の適用開始日、去年のセットの複製、職人向けの詰め指示 | user-representative、architect | US-05 の範囲外 |
| 構成は実装では商品の集約の外にあり、設計文書の図と合わない | architect | 図の直しと ADR を、次の設計の見直しで行う |
| 照会と販売の明細のクエリが、構成商品の数だけ増える。区分コードが SQL に直書き。温度帯の決め方が 2 か所にある。一覧の単価が `条件().get(0)` | programmer、architect | 今の件数では支障がない（推定。測っていない）。触るときに直す |
| 版の同時登録の競合（一意制約）を通るテストがない | tester | 行を押さえる順の変更のあとも残る。次に触るときに足す |
