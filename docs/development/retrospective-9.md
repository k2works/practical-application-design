---
type: Retrospective
title: "IT9 ふりかえり"
description: "IT9（技能マップ、作業標準、OJT）の KPT。"
tags: [development, retrospective]
status: draft
sources:
  - id: plan
    resource: /development/iteration_plan-9.md
    title: "IT9 Bolt 計画"
generated: { by: claude-code/2.1.352, at: 2026-12-30T10:43:27Z }
---

# IT9 ふりかえり

## Keep

- Bolt ごとにテストの失敗を確かめてから実装し、終わりに全部の検査を走らせた。

## Problem

- 断ったときの画面の状態（入力、版）を、テストに書いていなかった。
- 退職した担当者の扱いが、受入条件になかった。

## Try

- 入力の画面は、断った後に何が残るかをテストに書く。
- 人を選ぶ機能は、退職した人の扱いを受入条件に書く。
