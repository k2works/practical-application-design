---
type: Plan
title: "Bolt 36-1 ステップ計画 - IT5 のデモ項目のシナリオ（@wip）"
description: "IT5 の Bolt 36-1。提案の記録、売上の集計、後入力のデモ項目を、実装より先にシナリオとして書く。"
tags: [plan, bolt]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-16T04:06:57Z }
sources:
  - id: iteration-plan-5
    resource: /development/iteration_plan-5.md
    title: "IT5 Bolt 計画"
---

# Bolt 36-1 ステップ計画 - IT5 のデモ項目のシナリオ（@wip）

## ゴール

IT5 のデモ項目 3 つを、受け入れシナリオとして先に書く。実装前は「未実装」で失敗し、`check` と CI からは `@wip` で外す。実装が揃った Bolt で、`@wip` を外す。

| 項目 | 内容 |
| :--- | :--- |
| 確認 | まとめて |
| 成果物 | `src/test/resources/features/店頭販売/デモ項目_IT5.feature`（3 シナリオ） |

## ステップ

- [x] 1. 計画を書く
- [x] 2. シナリオを書く（提案と反応、日次の売上と取消、後入力）
- [x] 3. `acceptanceWip` で、3 件が未実装のため失敗し、`check` に入らないことを確かめる
- [x] 4. US-47 を `user_story.md` に反映する（承認の後、先に済み）。システムユースケース UC-04 への後入力の反映は、36-2 で行う

## 結果（2026-12-16）

| 確認 | 結果 |
| :--- | :--- |
| `acceptanceWip` | 3 シナリオが失敗（ステップ定義がない）。`test` は成功 |
| 外す時期 | 提案 → 37-2、売上 → 38-2、後入力 → 36-3 |
