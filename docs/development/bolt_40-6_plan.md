---
type: Plan
title: "Bolt 40-6 ステップ計画 - 復元の確認と稽古"
description: "復元の確認に仕訳番号の欠番を足し、稽古を空でない DB で行う。"
tags: [plan, bolt]
status: draft
generated: { by: process:claude-code, at: 2026-12-30T09:00:00Z }
sources:
  - id: iteration
    resource: /development/iteration_plan-7.md
    title: "IT7 の計画"
---

# Bolt 40-6 ステップ計画 - 復元の確認と稽古

- [x] 確認の SQL は、年度ごとの仕訳番号の件数と最大値が、採番の記録と一致することを見る
- [x] 稽古（`npx gulp infra:rehearse`）は、確定した仕訳と残高を入れてから確認し、ダンプから復元する

番号の重複は、一意制約で作れません。
