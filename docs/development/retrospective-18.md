---
type: Report
title: "IT18 ふりかえり"
description: "IT18（US-21 の返済：使い始めの日の表示、SQL の比較、低の指摘）の Keep・Problem・Try と、次への引き継ぎ。"
tags: [retrospective, it18]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-18T11:39:26Z }
sources:
  - id: iteration-plan-18
    resource: /development/iteration_plan-18.md
    title: "IT18 Bolt 計画"
  - id: it18-review
    resource: /review/sales-management_it18_review_20261218.md
    title: "IT18 コードレビュー"
verified:
  - { by: human:k2works, at: 2026-12-18T11:51:43Z }
---

# IT18 ふりかえり

## Keep

- 画面の文を短くする Bolt は、前後の文を並べて、着手の前に承認を受けた。
- SQL の差し替えは、同じデータで 2 つの書き方を測ってから決めた。
- 足したテストは、条件を壊して赤を確かめた。
- レビュー対応の push の前に、Quality Gate を流した（T83）。

## Problem

- Bolt 76-1 で、計画の文書より先に、測定と SQL の差し替えを始めた（T64 を守れていない）。
- ファイルの置換のスクリプトが、意図より広く置き換えて、import の重複を 2 回作った。`check` で止まったが、手戻りになった。
- `DISTINCT` のように、結果を変えうる語を足したのに、それを外すと失敗する例を書いていなかった。
- IT17 の実測の値が再現できなかった。測ったデータの作り方を記録していなかった。

## Try

| # | 改善 | いつ |
| :--- | :--- | :--- |
| T84 | 測定や試しの作業も Bolt の中の作業なので、始める前に計画の文書を書く | Bolt の着手 |
| T85 | 置換は、一致が 1 件であることを確かめてから書き換える | 編集のたび |
| T86 | SQL を書き換えるときは、足した語ごとに、外すと失敗する例があるかを確かめる | SQL の Bolt |
| T87 | 実測には、データを作る SQL も残す | 実測の Bolt |

T74（専務に確認用の一覧を渡す）と T75（IDE のネイティブ実行で案内のテストを確かめる）は、人の作業で、**まだ実施していない**。

## 次への引き継ぎ

- 第一候補は、前の期間との差（IT16 H5）と型の直し（IT17 M9）。Q45・Q46 の返事を受けてから。
- 画面の文の提案 P1〜P5（[レビュー](../review/sales-management_it18_review_20261218.md)）は、開発者の判断のあと。
- 画面 1 回分の表示時間の測定。
