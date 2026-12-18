---
type: Report
title: "IT17 ふりかえり"
description: "IT17（US-21 の返済：型の整理、集計の統合、テストの弱さ、画面の注記の整理）の Keep・Problem・Try と、IT18 への引き継ぎ。"
tags: [retrospective, it17]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-18T05:56:27Z }
sources:
  - id: iteration-plan-17
    resource: /development/iteration_plan-17.md
    title: "IT17 Bolt 計画"
  - id: it17-review
    resource: /review/sales-management_it17_review_20261218.md
    title: "IT17 コードレビュー"
verified:
  - { by: human:k2works, at: 2026-12-18T07:03:59Z }
---

# IT17 ふりかえり

## Keep

- 4 つの Bolt とも、計画書を実装より先に作った（T65）。
- 返済を、型 → SQL → テスト → 画面の順に分け、1 Bolt が 1 つの意図に収まった。
- 不変条件を足したら、業務で起きない値を作っていたテストが見つかった。
- 条件を壊して赤を確かめた（`>= 2`、`< 開始`、販路）（T70）。
- 索引の判断を、推測でなく実測の表にした。

## Problem

- 画面に出す文（D2）を、マニュアルの既存の文と突き合わせずに計画に書いた。12 月の比べ先が食い違い、承認のあとでレビューに指摘された。
- 重ならない日付の補助を、一部のテストにだけ使った。間隔の 40 日は、月の期間では足りなかった。
- レビュー対応で自分が足したテストが、Sonar の指摘で Quality Gate を落とした。push のあとに気づいた。
- 行のレコードを `public` にし忘れて、H2 のテストが落ちた。

## Try

| # | 改善 | いつ |
| :--- | :--- | :--- |
| T81 | 画面に足す文を計画に書く前に、マニュアルの同じ話題を検索して、食い違いがないことを確かめる | 計画を作るとき |
| T82 | テストの補助を作るときは、同じ種類のテストを全部検索して、一度に移す。移さないものは理由を書く | 補助を作る Bolt |
| T83 | レビュー対応の push の前にも、SonarQube の Quality Gate を流す | クローズ |

T74（専務に確認用の一覧を渡す）と T75（IDE のネイティブ実行で案内のテストを確かめる）は、人の作業で、**まだ実施していない**。

## IT18 への引き継ぎ

- 第一候補は、「2 回以上」「初めて」の前の期間との差（IT16 H5）。Q45・Q46 の返事を受けてから作る。内訳に紐づけ済みの人数を持たせる型の直し（M9）と一緒に。
- 「初めて」の SQL の書き方を実行計画で比べる（M8）。
- 使い始めの日を画面に出す（H2）。
- 低の持ち越し（[レビュー](../review/sales-management_it17_review_20261218.md)）。
