---
type: Retrospective
title: "IT8 ふりかえり"
description: "IT8（製作期間の集計、不良の記録、CSV 出力）の KPT。"
tags: [development, retrospective]
status: draft
sources:
  - id: plan
    resource: /development/iteration_plan-8.md
    title: "IT8 Bolt 計画"
generated: { by: claude-code/2.1.352, at: 2026-12-30T07:10:53Z }
---

# IT8 ふりかえり

## Keep

- Bolt ごとにコミットし、不良の記録と CSV の出力は、テストの失敗を確かめてから実装した。
- レビューの指摘は、再現するテストを書いてから直した。

## Problem

- 静的解析を Bolt ごとに走らせず、最後にまとめて直した。
- 集計と出力で、入力した日と業務の日を取り違えた。
- テストが共有の DB に入れた日付が、ほかのテストの前提を壊した。

## Try

- Bolt の終わりに `./gradlew check` を走らせる。
- 期間で区切る集計は、どの日で区切るかを受入条件に書く。
