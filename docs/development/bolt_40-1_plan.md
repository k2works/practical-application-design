---
type: Plan
title: "Bolt 40-1 ステップ計画 - IT7 のデモ項目と期首残高の訂正"
description: "IT7 のデモ項目のシナリオと、締めた後の期首残高の訂正の金額のテスト。"
tags: [plan, bolt]
status: draft
generated: { by: process:claude-code, at: 2026-12-30T09:00:00Z }
sources:
  - id: iteration
    resource: /development/iteration_plan-7.md
    title: "IT7 の計画"
---

# Bolt 40-1 ステップ計画 - IT7 のデモ項目と期首残高の訂正

- [x] デモ項目のシナリオ（`features/移行と比較/デモ項目.feature`）。期首残高の登録から承認まで画面で操作する
- [x] 前月との比較のシナリオは `@wip`（43-1 で実装する）
- [x] 締めた後の期首残高の訂正で、締めた月が変わらず、次の月の残高が直ることを確かめる（H2 と PostgreSQL）

どちらも、今の実装のままで成功しました。足りなかったのはテストだけです。
