---
type: Retrospective
title: "IT7 ふりかえり"
description: "IT7（金型製作）の KPT。"
tags: [development, retrospective]
status: draft
sources:
  - id: plan
    resource: /development/iteration_plan-7.md
    title: "IT7 Bolt 計画"
generated: { by: claude-code/2.1.352, at: 2026-12-30T05:27:48Z }
---

# IT7 ふりかえり

## Keep

- 状態の遷移と工程の順を案件の集約にまとめ、画面を開いた後の変更は版で断った。
- レビューで、直せないデータになる欠陥を締める前に直せた。

## Problem

- 4 つの Bolt をまとめて実装し、失敗の確認を先にするテスト駆動の順を守らなかった。
- 実績の訂正を考えずに「記録済みは変えない」としていた。
- 案件の画面の表示の処理を作り忘れ、テストで見つけた。

## Try

- 次のイテレーションは Bolt ごとに、テストを先に書いてから実装する。
- 入力を記録する操作は、誤って入れたときの直し方を受入条件に書く。
