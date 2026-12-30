---
type: Retrospective
title: "IT6 ふりかえり"
description: "IT6（需要計画）の KPT。"
tags: [development, retrospective]
status: draft
sources:
  - id: plan
    resource: /development/iteration_plan-6.md
    title: "IT6 Bolt 計画"
generated: { by: claude-code/2.1.352, at: 2026-12-30T04:42:15Z }
---

# IT6 ふりかえり

## Keep

- 外部の見本がない部分は、仮定を表にして先に書き、読み方を 1 か所（予測ファイル）にまとめた。
- 別の視点のレビューで、テストが通っていた数え方の欠陥を締める前に直せた。

## Problem

- 能力の数え方は、月をまたぐロットの扱いを決めずに実装し、レビューで作り直した。
- 資材の所要のテストが、実行する曜日で失敗する状態で IT5 を締めていた。
- レビューは 1 視点だけで、E2E と画面の画像は足していない。

## Try

- 数を差し引く仕組みは、実装の前に「前の月」「後の月」「ほかの顧客」の例をテストに書く。
- 日付に依存するテストは、今日の日付に頼らず日付を指定する。
