---
type: Report
title: "IT19 ふりかえり"
description: "IT19（歳暮の一言の直しと表示時間の測定）の Keep・Problem・Try と、次への引き継ぎ。"
tags: [retrospective, it19]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-19T00:56:44Z }
sources:
  - id: iteration-plan-19
    resource: /development/iteration_plan-19.md
    title: "IT19 Bolt 計画"
  - id: it19-review
    resource: /review/sales-management_it19_review_20261219.md
    title: "IT19 コードレビュー"
verified:
  - { by: human:k2works, at: 2026-12-19T01:51:17Z }
---

# IT19 ふりかえり

## Keep

- 両方の Bolt で、計画の文書を先に書いた（T64・T84）。
- 測定のデータを作る SQL を文書に残した（T87）。
- 既にある compose ファイルを使い、測定のためのコードをリポジトリに足さなかった。
- 否定のテストは、条件を壊して赤を確かめた。

## Problem

- 文が 2 通りになったのに、否定のテストを長い文のままにした。
- 測定の文書に、手順のコマンドと、値が成り立つ条件を書いていなかった。
- 計画の承認の前に、79-1 の実装に入った（ゴールの指示で進め、承認はあとで受けた）。

## Try

| # | 改善 | いつ |
| :--- | :--- | :--- |
| T88 | 画面の文を増やすときは、否定のテストを、文でなく要素の有無にする | 画面の Bolt |
| T89 | 測定の値を書くときは、何で決まるかと、言えないことを並べて書く | 測定の Bolt |

T74（専務に確認用の一覧を渡す）と T75（IDE のネイティブ実行で案内のテストを確かめる）は、人の作業で、**まだ実施していない**。

## 次への引き継ぎ

- US-21 の返済は、専務の回答と開発者の判断を待つものが残るだけになった。次は、専務の回答の取り込みか、別のストーリーかを決める。
- 画面の文の提案 P2〜P7。
- 卸売を始める前の、表示時間の測り直し。
