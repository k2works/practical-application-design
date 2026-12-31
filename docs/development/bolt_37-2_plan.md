---
type: Plan
title: "Bolt 37-2 ステップ計画 - バックアップと復旧訓練の準備"
description: "バックアップの定義、復元の確認 SQL、手順書。RDS の訓練はステージングができてから。"
tags: [plan, bolt]
status: stable
generated: { by: process:claude-code, at: 2026-12-30T09:00:00Z }
sources:
  - id: iteration
    resource: /development/iteration_plan-6.md
    title: "IT6 の計画"
---

# Bolt 37-2 ステップ計画 - バックアップと復旧訓練の準備

- [x] 日次・月次・年次と大阪への複製の定義（`modules/backup`）
- [x] 復元の確認 `ops/sql/verify_restore.sql` と、壊れた DB を見つけるテスト
- [x] [バックアップと復旧訓練の手順書](../operation/backup_restore_runbook.md)
- [ ] ステージングでの復旧訓練（RTO と RPO の実測。環境の適用が先）
